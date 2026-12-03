package org.example.patriota.controller;

import jakarta.servlet.http.HttpSession;
import org.example.patriota.service.RecuperacionPasswordService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
public class RecuperacionPasswordController {
    private static final String SESSION_RESET_ID = "resetPasswordRecoveryId";
    private static final String SESSION_RESET_USER = "resetPasswordUserId";
    private static final String SESSION_RESET_EXPIRY = "resetPasswordExpiresAt";
    private final RecuperacionPasswordService recuperacion;

    public RecuperacionPasswordController(RecuperacionPasswordService recuperacion) {
        this.recuperacion = recuperacion;
    }

    @GetMapping("/recuperar")
    public String formularioRecuperacion() {
        return "recuperar";
    }

    @PostMapping("/recuperar")
    public String solicitar(@RequestParam String correo, HttpSession session, RedirectAttributes flash) {
        try {
            recuperacion.solicitarCodigo(correo);
            flash.addFlashAttribute("codigoSolicitado", true);
            flash.addFlashAttribute("correoRecuperacion", correo.trim());
        } catch (Exception ex) {
            flash.addFlashAttribute("errorCorreo", "No pudimos enviar el código. Verifica la configuración del correo saliente e inténtalo de nuevo.");
        }
        return "redirect:/recuperar";
    }

    @PostMapping("/verificar-codigo")
    public String verificarCodigo(@RequestParam String correo, @RequestParam String codigo,
                                  HttpSession session, RedirectAttributes flash) {
        var autorizacion = recuperacion.verificarCodigo(correo, codigo);
        if (autorizacion.isEmpty()) {
            flash.addFlashAttribute("codigoSolicitado", true);
            flash.addFlashAttribute("correoRecuperacion", correo.trim());
            flash.addFlashAttribute("errorCodigo", "El código no es válido, venció o superó los intentos permitidos. Solicita uno nuevo.");
            return "redirect:/recuperar";
        }
        var permiso = autorizacion.get();
        session.setAttribute(SESSION_RESET_ID, permiso.recuperacionId());
        session.setAttribute(SESSION_RESET_USER, permiso.usuarioId());
        session.setAttribute(SESSION_RESET_EXPIRY, LocalDateTime.now().plusMinutes(10));
        return "redirect:/cambiar-password";
    }

    @GetMapping("/cambiar-password")
    public String formularioCambio(HttpSession session, Model model) {
        Integer recoveryId = (Integer) session.getAttribute(SESSION_RESET_ID);
        Integer userId = (Integer) session.getAttribute(SESSION_RESET_USER);
        LocalDateTime expiry = (LocalDateTime) session.getAttribute(SESSION_RESET_EXPIRY);
        if (recoveryId == null || userId == null || expiry == null || !expiry.isAfter(LocalDateTime.now())
                || !recuperacion.autorizacionValida(recoveryId, userId)) {
            limpiarAutorizacion(session);
            model.addAttribute("enlaceInvalido", true);
            return "cambiar-password";
        }
        model.addAttribute("resetAutorizado", true);
        return "cambiar-password";
    }

    @PostMapping("/cambiar-password")
    public String cambiar(@RequestParam String contrasena, @RequestParam String confirmar,
                          HttpSession session, Model model, RedirectAttributes flash) {
        Integer recoveryId = (Integer) session.getAttribute(SESSION_RESET_ID);
        Integer userId = (Integer) session.getAttribute(SESSION_RESET_USER);
        LocalDateTime expiry = (LocalDateTime) session.getAttribute(SESSION_RESET_EXPIRY);
        if (recoveryId == null || userId == null || expiry == null || !expiry.isAfter(LocalDateTime.now())) {
            limpiarAutorizacion(session);
            model.addAttribute("enlaceInvalido", true);
            return "cambiar-password";
        }
        if (!contrasena.equals(confirmar) || contrasena.length() < 8 || contrasena.length() > 100) {
            model.addAttribute("resetAutorizado", true);
            model.addAttribute("errorCambio", "Las contraseñas deben coincidir y tener entre 8 y 100 caracteres.");
            return "cambiar-password";
        }
        if (!recuperacion.cambiarConCodigoVerificado(recoveryId, userId, contrasena)) {
            limpiarAutorizacion(session);
            model.addAttribute("enlaceInvalido", true);
            return "cambiar-password";
        }
        limpiarAutorizacion(session);
        flash.addFlashAttribute("passwordActualizado", true);
        return "redirect:/login";
    }

    private void limpiarAutorizacion(HttpSession session) {
        session.removeAttribute(SESSION_RESET_ID);
        session.removeAttribute(SESSION_RESET_USER);
        session.removeAttribute(SESSION_RESET_EXPIRY);
    }
}
