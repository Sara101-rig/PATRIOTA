package org.example.patriota.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.patriota.dto.PedidoForm;
import org.example.patriota.entity.Pedido;
import org.example.patriota.service.PedidoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Map;

@Controller
public class PedidoController {
    private final PedidoService pedidos;
    public PedidoController(PedidoService pedidos){this.pedidos=pedidos;}
    @GetMapping("/mis-pedidos") public String misPedidos(HttpSession session,Model model){
        var lista=pedidos.listarCliente((Integer)session.getAttribute("usuarioId"));
        model.addAttribute("pedidos",lista);
        model.addAttribute("entregasProgramadas",lista.stream().filter(p->p.getFechaEntregaEstimada()!=null&&p.getConductorEntrega()!=null&&!"ENTREGADO".equals(p.getEstadoSeguimiento())).count());
        return "mis-pedidos";
    }
    @PostMapping("/pedidos") public String crear(@Valid @ModelAttribute("pedidoForm") PedidoForm form,BindingResult errors,HttpSession session,RedirectAttributes flash){
        if(errors.hasErrors()){flash.addFlashAttribute("errorPedido","Completa el nombre, teléfono, dirección y ciudad de entrega.");flash.addFlashAttribute("pedidoForm",form);return "redirect:/carrito";}
        @SuppressWarnings("unchecked") Map<Integer,Integer> items=(Map<Integer,Integer>)session.getAttribute("carritoPatriota");
        try{Pedido pedido=pedidos.crear((Integer)session.getAttribute("usuarioId"),items,form);if(items!=null)items.clear();flash.addFlashAttribute("mensajePedido","Pedido #"+pedido.getId()+" recibido.");return "redirect:/mis-pedidos";}
        catch(Exception e){flash.addFlashAttribute("errorPedido",e.getMessage());flash.addFlashAttribute("pedidoForm",form);return "redirect:/carrito";}
    }
}
