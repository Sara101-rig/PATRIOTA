package org.example.patriota.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import java.io.IOException;

@Component
public class AutorizacionInterceptor implements HandlerInterceptor {
    @Override public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler)throws IOException{
        String path=request.getRequestURI().substring(request.getContextPath().length());
        if(path.equals("/carrito/agregar")){HttpSession current=request.getSession(false);Object currentUser=current==null?null:current.getAttribute("usuarioId");Object currentRole=current==null?null:current.getAttribute("rolUsuario");if(currentUser instanceof Number&&(!(currentRole instanceof Number)||((Number)currentRole).intValue()!=3)){response.sendError(403,"El carrito está disponible para cuentas de cliente.");return false;}return true;}
        if(!requiereSesion(path))return true;
        HttpSession session=request.getSession(false);Object raw=session==null?null:session.getAttribute("usuarioId");
        if(!(raw instanceof Number)){String destino=path.equals("/carrito")||path.startsWith("/carrito/")?"/login?continuar=carrito":"/login";response.sendRedirect(request.getContextPath()+destino);return false;}
        Object rawRole=session.getAttribute("rolUsuario");int role=rawRole instanceof Number?((Number)rawRole).intValue():-1;
        if(path.equals("/ayuda")&&role!=3){response.sendError(403,"El centro de ayuda es exclusivo para clientes en esta ruta.");return false;}
        if(path.equals("/vendedor/ayuda")&&role!=2){response.sendError(403,"El centro de ayuda de vendedor es exclusivo para ese rol.");return false;}
        if(path.equals("/admin/ayuda")&&role!=1){response.sendError(403,"El centro de ayuda administrativo es exclusivo para administración.");return false;}
        if(path.startsWith("/admin/")&&role!=1){response.sendError(403,"Solo administración puede acceder a esta sección.");return false;}
        if(path.startsWith("/vendedor/")&&role!=1&&role!=2){response.sendError(403,"Esta sección es para ventas y administración.");return false;}
        if(path.startsWith("/vendedor/")&&role==1&&"POST".equalsIgnoreCase(request.getMethod())){response.sendError(403,"Administración puede supervisar pedidos, pero solo la vendedora actualiza su entrega.");return false;}
        if(path.startsWith("/reportes/foto/")&&role!=1&&role!=3){response.sendError(403,"Solo el cliente propietario o administración puede consultar esta evidencia.");return false;}
        if(esSoloCliente(path)&&role!=3){response.sendError(403,"Esta función está disponible para cuentas de cliente.");return false;}
        return true;
    }
    private boolean requiereSesion(String p){return p.equals("/perfil")||p.equals("/logout")||p.equals("/ayuda")||p.equals("/carrito")||(p.startsWith("/carrito/")&&!p.equals("/carrito/agregar"))||p.equals("/pedidos")||p.equals("/mis-pedidos")||p.startsWith("/reportar-falla")||p.startsWith("/reportes/foto/")||p.equals("/mis-reportes")||p.startsWith("/admin/")||p.startsWith("/vendedor/");}
    private boolean esSoloCliente(String p){return p.equals("/ayuda")||p.equals("/carrito")||(p.startsWith("/carrito/")&&!p.equals("/carrito/agregar"))||p.equals("/pedidos")||p.equals("/mis-pedidos")||p.startsWith("/reportar-falla")||p.equals("/mis-reportes");}
}

