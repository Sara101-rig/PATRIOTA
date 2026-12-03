package org.example.patriota.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {
    @GetMapping({"/","/inicio"})
    public String inicio(HttpServletRequest request){
        HttpSession session=request.getSession(false);
        Object rawRole=session==null?null:session.getAttribute("rolUsuario");
        if(rawRole instanceof Number role){
            if(role.intValue()==1)return "redirect:/admin/panel";
            if(role.intValue()==2)return "redirect:/vendedor/dashboard";
        }
        return "inicio";
    }

    @GetMapping("/sobre-nosotros")
    public String sobreNosotros(){return "redirect:/#sobre-nosotros";}

    @GetMapping("/politica-datos")
    public String politicaDatos(){return "politica-datos";}
}
