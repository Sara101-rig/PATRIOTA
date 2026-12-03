package org.example.patriota.service;

import org.example.patriota.dto.VendedorForm;
import org.example.patriota.entity.Rol;
import org.example.patriota.entity.Usuario;
import org.example.patriota.repository.RolRepository;
import org.example.patriota.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.time.LocalDate;

@Service
public class VendedorService {
    private final UsuarioRepository usuarios;private final RolRepository roles;
    public VendedorService(UsuarioRepository usuarios,RolRepository roles){this.usuarios=usuarios;this.roles=roles;}
    @Transactional(readOnly=true) public List<Usuario> listar(){return usuarios.findAll().stream().filter(u->u.getRol().getIdRol()==2&&Integer.valueOf(1).equals(u.getEstado())).toList();}
    @Transactional public void desactivar(Integer id){Usuario u=usuarios.findById(id).orElseThrow(()->new IllegalArgumentException("No se encontró la cuenta."));if(!Integer.valueOf(2).equals(u.getRol().getIdRol()))throw new IllegalArgumentException("Solo se pueden desactivar cuentas de vendedor.");u.setEstado(0);usuarios.save(u);}
    @Transactional public Usuario crear(VendedorForm f){if(f.getFechaNacimiento()==null||f.getFechaNacimiento().getYear()>=LocalDate.now().getYear())throw new IllegalArgumentException("El año de nacimiento del vendedor debe ser anterior al año actual.");if(!f.getContrasena().equals(f.getConfirmarContrasena()))throw new IllegalArgumentException("Las contraseñas no coinciden.");if(!f.getNumeroIdentidad().matches("[0-9]{6,10}")||!f.getTelefono().matches("[0-9]{7,10}"))throw new IllegalArgumentException("Verifica el documento y el teléfono: solo se aceptan dígitos y máximo 10.");if(usuarios.existsByCorreoIgnoreCase(f.getCorreo().trim()))throw new IllegalArgumentException("Ya existe una cuenta con ese correo.");Usuario u=new Usuario();u.setNombre(f.getNombre().trim());u.setApellido(f.getApellido().trim());u.setTipoDocumentoId(f.getTipoDocumento());u.setNumeroIdentidad(f.getNumeroIdentidad().trim());u.setFechaNacimiento(f.getFechaNacimiento());u.setCorreo(f.getCorreo().trim());u.setTelefono(f.getTelefono().trim());u.setDireccion(f.getDireccion().trim());u.setEstado(1);u.setContrasena(PasswordService.encode(f.getContrasena()));Rol role=roles.findById(2).orElseThrow(()->new IllegalStateException("No está configurado el rol vendedor con id 2."));u.setRol(role);return usuarios.save(u);}
}
