package org.example.patriota.service;

import jakarta.mail.internet.MimeMessage;
import org.example.patriota.entity.RecuperacionPassword;
import org.example.patriota.entity.Usuario;
import org.example.patriota.repository.RecuperacionPasswordRepository;
import org.example.patriota.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class RecuperacionPasswordService {
    private static final int MAX_INTENTOS_CODIGO = 5;
    private static final int VIGENCIA_MINUTOS = 10;
    private static final int ESPERA_REENVIO_SEGUNDOS = 60;

    private final RecuperacionPasswordRepository recuperaciones;
    private final UsuarioRepository usuarios;
    private final JavaMailSender mailSender;
    private final SecureRandom random = new SecureRandom();

    @Value("${spring.mail.username:}") private String remitente;
    @Value("${spring.mail.password:}") private String secretoHmac;

    public RecuperacionPasswordService(RecuperacionPasswordRepository recuperaciones,
                                      UsuarioRepository usuarios, JavaMailSender mailSender) {
        this.recuperaciones = recuperaciones;
        this.usuarios = usuarios;
        this.mailSender = mailSender;
    }

    /** Devuelve true solo cuando se envió el correo. La interfaz no usa el resultado para revelar si existe la cuenta. */
    @Transactional
    public boolean solicitarCodigo(String correo) {
        if (remitente == null || remitente.isBlank()) {
            throw new IllegalStateException("El correo saliente no está configurado.");
        }
        if (correo == null || correo.isBlank()) return false;
        Optional<Usuario> encontrado = usuarios.findByCorreoIgnoreCase(correo.trim());
        if (encontrado.isEmpty()) return false;

        Usuario usuario = encontrado.get();
        LocalDateTime ahora = LocalDateTime.now();
        List<RecuperacionPassword> pendientes = recuperaciones.buscarPendientesPorCorreo(usuario.getCorreo());
        if (!pendientes.isEmpty() && pendientes.get(0).getCreadoEn().plusSeconds(ESPERA_REENVIO_SEGUNDOS).isAfter(ahora)) {
            return false;
        }

        recuperaciones.invalidarPendientes(usuario.getIdUsuario(), ahora);
        String codigo = String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
        RecuperacionPassword reset = new RecuperacionPassword();
        reset.setUsuario(usuario);
        reset.setTokenHash(hash(codigo));
        reset.setCreadoEn(ahora);
        reset.setExpiraEn(ahora.plusMinutes(VIGENCIA_MINUTOS));
        reset.setIntentos(0);
        recuperaciones.saveAndFlush(reset);

        try {
            enviarCodigo(usuario, codigo);
            return true;
        } catch (Exception ex) {
            // Hace visible el fallo para soporte sin incluir credenciales ni revelar si una cuenta existe.
            throw new IllegalStateException("No se pudo enviar el correo de recuperación. Verifica la configuración SMTP.", ex);
        }
    }

    @Transactional
    public Optional<AutorizacionCambio> verificarCodigo(String correo, String codigo) {
        if (correo == null || correo.isBlank() || codigo == null || !codigo.matches("[0-9]{6}")) return Optional.empty();
        List<RecuperacionPassword> pendientes = recuperaciones.buscarPendientesPorCorreo(correo.trim());
        if (pendientes.isEmpty()) return Optional.empty();
        RecuperacionPassword reset = pendientes.get(0);
        LocalDateTime ahora = LocalDateTime.now();
        if (!reset.getExpiraEn().isAfter(ahora) || reset.getIntentos() >= MAX_INTENTOS_CODIGO) return Optional.empty();

        if (!MessageDigest.isEqual(hash(codigo).getBytes(StandardCharsets.US_ASCII), reset.getTokenHash().getBytes(StandardCharsets.US_ASCII))) {
            reset.setIntentos(reset.getIntentos() + 1);
            if (reset.getIntentos() >= MAX_INTENTOS_CODIGO) reset.setUsadoEn(ahora);
            recuperaciones.save(reset);
            return Optional.empty();
        }
        if (reset.getUsuario().getEstado() == null || reset.getUsuario().getEstado() != 1) return Optional.empty();
        return Optional.of(new AutorizacionCambio(reset.getId(), reset.getUsuario().getIdUsuario()));
    }

    @Transactional
    public boolean cambiarConCodigoVerificado(Integer recuperacionId, Integer usuarioId, String password) {
        if (recuperacionId == null || usuarioId == null || password == null || password.length() < 8 || password.length() > 100) return false;
        RecuperacionPassword reset = recuperaciones.findById(recuperacionId).orElse(null);
        if (reset == null || reset.getUsadoEn() != null || !reset.getExpiraEn().isAfter(LocalDateTime.now())
                || reset.getIntentos() >= MAX_INTENTOS_CODIGO
                || !usuarioId.equals(reset.getUsuario().getIdUsuario())) return false;
        Usuario usuario = reset.getUsuario();
        if (usuario.getEstado() == null || usuario.getEstado() != 1) return false;
        usuario.setContrasena(PasswordService.encode(password));
        reset.setUsadoEn(LocalDateTime.now());
        usuarios.save(usuario);
        recuperaciones.save(reset);
        return true;
    }

    @Transactional(readOnly = true)
    public boolean autorizacionValida(Integer recuperacionId, Integer usuarioId) {
        if (recuperacionId == null || usuarioId == null) return false;
        return recuperaciones.findById(recuperacionId)
                .filter(r -> r.getUsadoEn() == null && r.getExpiraEn().isAfter(LocalDateTime.now())
                        && r.getIntentos() < MAX_INTENTOS_CODIGO
                        && usuarioId.equals(r.getUsuario().getIdUsuario())
                        && r.getUsuario().getEstado() != null && r.getUsuario().getEstado() == 1)
                .isPresent();
    }

    private void enviarCodigo(Usuario usuario, String codigo) throws Exception {
        MimeMessage mensaje = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mensaje, StandardCharsets.UTF_8.name());
        helper.setFrom(remitente, "PATRIOTA");
        helper.setTo(usuario.getCorreo());
        helper.setSubject("Tu código para recuperar PATRIOTA");
        helper.setText("<div style='font-family:Arial,sans-serif;color:#20291c;max-width:560px;margin:auto;padding:28px;background:#f4eddf;border:1px solid #d4bd70;border-radius:18px'>"
                + "<div style='padding:22px;text-align:center;background:#1d281a;border-radius:12px;color:#f8f1df'><b style='font-size:24px;letter-spacing:3px;color:#e0c35e'>PATRIOTA</b><br>Recuperación segura de cuenta</div>"
                + "<p>Hola " + escapar(usuario.getNombre()) + ".</p><p>Ingresa este código en la página para restablecer tu contraseña:</p>"
                + "<p style='margin:24px 0;text-align:center;font-size:34px;font-weight:bold;letter-spacing:10px;color:#26351f'>" + codigo + "</p>"
                + "<p>El código vence en " + VIGENCIA_MINUTOS + " minutos y solo permite un cambio de contraseña. Si no lo solicitaste, ignora este mensaje.</p></div>", true);
        mailSender.send(mensaje);
    }

    private String hash(String token) {
        try {
            if (secretoHmac == null || secretoHmac.isBlank()) throw new IllegalStateException("Falta la clave secreta de recuperación.");
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretoHmac.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(64);
            for (byte value : digest) result.append(String.format(Locale.ROOT, "%02x", value));
            return result.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo procesar el código de recuperación.", ex);
        }
    }

    private String escapar(String valor) {
        if (valor == null) return "";
        return valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    public record AutorizacionCambio(Integer recuperacionId, Integer usuarioId) {}
}
