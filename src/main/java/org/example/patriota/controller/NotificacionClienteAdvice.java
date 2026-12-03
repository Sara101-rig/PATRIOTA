package org.example.patriota.controller;

import jakarta.servlet.http.HttpSession;
import org.example.patriota.repository.PedidoRepository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NotificacionClienteAdvice {
    private final PedidoRepository pedidos;

    public NotificacionClienteAdvice(PedidoRepository pedidos) {
        this.pedidos = pedidos;
    }

    @ModelAttribute
    public void agregarAvisosDeEntrega(Model model, HttpSession session) {
        Object id = session.getAttribute("usuarioId");
        Object rol = session.getAttribute("rolUsuario");
        if (id instanceof Number && rol instanceof Number && ((Number) rol).intValue() == 3) {
            model.addAttribute("notificacionesEntrega", pedidos.contarEntregasProgramadas(((Number) id).intValue()));
        }
    }
}
