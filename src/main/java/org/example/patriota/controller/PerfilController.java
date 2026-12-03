package org.example.patriota.controller;

import jakarta.servlet.http.HttpSession;
import org.example.patriota.entity.Usuario;
import org.example.patriota.repository.UsuarioRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PerfilController {
    private final UsuarioRepository usuarios;
    public PerfilController(UsuarioRepository usuarios){this.usuarios=usuarios;}
    @GetMapping("/perfil") public String perfil(HttpSession session,Model model){return usuarios.findById((Integer)session.getAttribute("usuarioId")).map(u->{model.addAttribute("usuario",u);model.addAttribute("rolPerfil",session.getAttribute("rolNombre"));return "perfil";}).orElse("redirect:/login");}

    @PostMapping("/perfil") public String actualizar(@RequestParam String nombre,@RequestParam String apellido,
            @RequestParam String telefono,@RequestParam String direccion,HttpSession session,RedirectAttributes flash){
        String n=nombre==null?"":nombre.trim(),a=apellido==null?"":apellido.trim(),t=telefono==null?"":telefono.trim(),d=direccion==null?"":direccion.trim();
        if(n.isBlank()||a.isBlank()||!t.matches("[0-9]{7,10}")||d.isBlank()||n.length()>100||a.length()>100||d.length()>100){
            flash.addFlashAttribute("errorPerfil","Completa todos los datos. El teléfono debe tener entre 7 y 10 dígitos, sin letras ni símbolos.");
            return "redirect:/perfil";
        }
        Integer id=(Integer)session.getAttribute("usuarioId");
        Usuario usuario=usuarios.findById(id).orElse(null);
        if(usuario==null)return "redirect:/login";
        usuario.setNombre(n);usuario.setApellido(a);usuario.setTelefono(t);usuario.setDireccion(d);usuarios.save(usuario);
        session.setAttribute("nombreUsuario",n);session.setAttribute("apellidoUsuario",a);session.setAttribute("usuarioLogueado",n);
        flash.addFlashAttribute("mensajePerfil","Tu información se actualizó correctamente.");
        return "redirect:/perfil";
    }
}
