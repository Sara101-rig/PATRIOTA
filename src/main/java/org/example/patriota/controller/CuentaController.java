package org.example.patriota.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.patriota.dto.RegistroForm;
import org.example.patriota.entity.Usuario;
import org.example.patriota.service.CuentaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
public class CuentaController {
    private final CuentaService cuentas;
    public CuentaController(CuentaService cuentas){this.cuentas=cuentas;}

    @ModelAttribute("fechaNacimientoMaxima")
    public String fechaNacimientoMaxima(){return LocalDate.now().minusYears(18).toString();}

    @GetMapping("/login") public String login(){return "login";}
    @PostMapping("/login") public String procesarLogin(@RequestParam String correo,@RequestParam("password") String password,@RequestParam(required=false) String continuar,HttpServletRequest request,RedirectAttributes flash){
        return cuentas.autenticar(correo,password).map(usuario->{
            HttpSession old=request.getSession(false);Object carritoGuardado=old==null?null:old.getAttribute("carritoPatriota");if(old!=null)old.invalidate();HttpSession session=request.getSession(true);if(carritoGuardado!=null)session.setAttribute("carritoPatriota",carritoGuardado);
            session.setAttribute("usuarioId",usuario.getIdUsuario());session.setAttribute("correoUsuario",usuario.getCorreo());session.setAttribute("nombreUsuario",usuario.getNombre());session.setAttribute("apellidoUsuario",usuario.getApellido());session.setAttribute("usuarioLogueado",usuario.getNombre());session.setAttribute("rolUsuario",usuario.getRol().getIdRol());session.setAttribute("rolNombre",usuario.getRol().getNombre());
            if(usuario.getRol().getIdRol()==1)return "redirect:/admin/panel";
            if(usuario.getRol().getIdRol()==2)return "redirect:/vendedor/dashboard";
            if("carrito".equals(continuar))return "redirect:/carrito";
            return "redirect:/";
        }).orElseGet(()->{flash.addFlashAttribute("errorLogin","Correo o contraseña incorrectos, o cuenta inactiva.");return "redirect:/login"+("carrito".equals(continuar)?"?continuar=carrito":"");});
    }
    @GetMapping("/registro") public String registro(Model model){if(!model.containsAttribute("registroForm"))model.addAttribute("registroForm",new RegistroForm());return "registro";}
    @PostMapping("/registro") public String procesarRegistro(@Valid @ModelAttribute RegistroForm registroForm,BindingResult result,HttpServletRequest request,RedirectAttributes flash,Model model){
        if(registroForm.getContrasena()!=null&&registroForm.getConfirmarContrasena()!=null&&!registroForm.getContrasena().equals(registroForm.getConfirmarContrasena()))result.rejectValue("confirmarContrasena","Mismatch","Las contraseñas no coinciden.");
        if(result.hasErrors()){model.addAttribute("registroForm",registroForm);return "registro";}
        try {cuentas.registrar(registroForm);HttpSession old=request.getSession(false);if(old!=null)old.invalidate();flash.addFlashAttribute("cuentaCreada","Tu cuenta se creó correctamente. Inicia sesión con tu correo y contraseña.");return "redirect:/login";}
        catch(IllegalArgumentException|IllegalStateException ex){model.addAttribute("errorRegistro",ex.getMessage());return "registro";}
    }
    @PostMapping("/logout") public String logout(HttpServletRequest request){HttpSession session=request.getSession(false);if(session!=null)session.invalidate();return "redirect:/";}
}
