package org.example.patriota.service;

import org.example.patriota.dto.RegistroForm;
import org.example.patriota.entity.Rol;
import org.example.patriota.entity.Usuario;
import org.example.patriota.repository.RolRepository;
import org.example.patriota.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

@Service
public class CuentaService {
    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    public CuentaService(UsuarioRepository usuarios,RolRepository roles){this.usuarios=usuarios;this.roles=roles;}
    @Transactional
    public Optional<Usuario> autenticar(String correo,String password){
        if(correo==null||password==null)return Optional.empty();
        return usuarios.findByCorreoIgnoreCase(correo.trim()).filter(u->u.getEstado()!=null&&u.getEstado()==1&&PasswordService.verify(password,u.getContrasena())).map(u->{
            if(!PasswordService.isEncoded(u.getContrasena()))u.setContrasena(PasswordService.encode(password)); return u;
        });
    }
    @Transactional
    public Usuario registrar(RegistroForm form){
        if(form==null||!form.isAceptaTratamientoDatos())throw new IllegalArgumentException("Debes aceptar el tratamiento de datos personales para crear tu cuenta.");
        String correo=form.getCorreo().trim().toLowerCase(Locale.ROOT);
        if(!correo.matches("^[^\\s@]+@gmail\\.com$"))throw new IllegalArgumentException("Usa una dirección que termine en @gmail.com.");
        if(!form.getNumeroIdentidad().matches("[0-9]{6,10}"))throw new IllegalArgumentException("El documento debe tener entre 6 y 10 dígitos.");
        if(!form.getTelefono().matches("[0-9]{7,10}"))throw new IllegalArgumentException("El teléfono debe tener entre 7 y 10 dígitos.");
        if(usuarios.existsByCorreoIgnoreCase(correo))throw new IllegalArgumentException("Ya existe una cuenta con ese correo.");
        if(form.getFechaNacimiento()==null||form.getFechaNacimiento().getYear()>=LocalDate.now().getYear())throw new IllegalArgumentException("El año de nacimiento debe ser anterior al año actual.");
        Rol cliente=roles.findById(3).orElseThrow(()->new IllegalStateException("No está configurado el rol Cliente (id 3) en la base existente."));
        Usuario u=new Usuario(); u.setNombre(form.getNombre().trim());u.setApellido(form.getApellido().trim());u.setTipoDocumentoId(form.getTipoDocumento());
        u.setNumeroIdentidad(form.getNumeroIdentidad().trim());u.setFechaNacimiento(form.getFechaNacimiento());u.setCorreo(correo);
        u.setTelefono(form.getTelefono().trim());u.setDireccion(form.getDireccion().trim());u.setContrasena(PasswordService.encode(form.getContrasena()));u.setEstado(1);u.setRol(cliente);
        u.setAutorizacionDatosEn(LocalDateTime.now());u.setAutorizacionDatosVersion("v1-2026-11");
        return usuarios.save(u);
    }
}
