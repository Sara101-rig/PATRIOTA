package org.example.patriota.controller;

import jakarta.servlet.http.HttpSession;
import org.example.patriota.dto.LineaCarrito;
import org.example.patriota.service.CarritoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.util.*;

@Controller
public class CarritoController {
    private final CarritoService carrito;
    public CarritoController(CarritoService carrito){this.carrito=carrito;}
    @SuppressWarnings("unchecked") private Map<Integer,Integer> carrito(HttpSession s){Object raw=s.getAttribute("carritoPatriota");if(raw instanceof Map<?,?>)return (Map<Integer,Integer>)raw;Map<Integer,Integer> map=new LinkedHashMap<>();s.setAttribute("carritoPatriota",map);return map;}
    @GetMapping("/carrito") public String ver(HttpSession session,Model model,@ModelAttribute("pedidoForm") org.example.patriota.dto.PedidoForm form){List<LineaCarrito> items=carrito.cargar(carrito(session));model.addAttribute("lineasCarrito",items);model.addAttribute("totalCarrito",items.stream().map(LineaCarrito::getTotal).reduce(BigDecimal.ZERO,BigDecimal::add));model.addAttribute("cantidadUnidadesCarrito",items.stream().mapToInt(LineaCarrito::getCantidad).sum());return "carrito";}
    @GetMapping("/carrito/actualizar") public String abrirActualizacion(){return "redirect:/carrito";}
    @PostMapping("/carrito/agregar") public Object agregar(@RequestParam Integer variante,@RequestParam Integer cantidad,HttpSession session,RedirectAttributes flash,@RequestHeader(value="X-Requested-With",required=false) String requestedWith){
        boolean ajax="XMLHttpRequest".equalsIgnoreCase(requestedWith);
        if(cantidad==null||cantidad<1||cantidad>99||!carrito.disponible(variante,cantidad)){
            String mensaje="La prenda o cantidad no está disponible.";
            if(ajax)return ResponseEntity.badRequest().body(Map.of("ok",false,"mensaje",mensaje));
            flash.addFlashAttribute("errorCarrito",mensaje);return "redirect:/catalogo";
        }
        Map<Integer,Integer> map=carrito(session);int nuevaCantidad=map.getOrDefault(variante,0)+cantidad;
        if(nuevaCantidad>99||!carrito.disponible(variante,nuevaCantidad)){
            String mensaje="La cantidad supera el máximo permitido.";
            if(ajax)return ResponseEntity.badRequest().body(Map.of("ok",false,"mensaje",mensaje));
            flash.addFlashAttribute("errorCarrito",mensaje);return "redirect:/catalogo";
        }
        map.put(variante,nuevaCantidad);
        if(session.getAttribute("usuarioId")==null){flash.addFlashAttribute("mensajeCarrito","La prenda quedó guardada. Inicia sesión para ver tu carrito.");return "redirect:/login?continuar=carrito";}
        if(ajax){
            List<LineaCarrito> items=carrito.cargar(map);
            BigDecimal total=items.stream().map(LineaCarrito::getTotal).reduce(BigDecimal.ZERO,BigDecimal::add);
            int unidades=items.stream().mapToInt(LineaCarrito::getCantidad).sum();
            List<Map<String,Object>> lineas=items.stream().map(linea->{Map<String,Object> detalle=new LinkedHashMap<>();detalle.put("nombre",linea.getNombre());detalle.put("referencia",linea.getReferencia());detalle.put("talla",linea.getTalla());detalle.put("color",linea.getColor());detalle.put("cantidad",linea.getCantidad());detalle.put("imagen",linea.getImagen());detalle.put("precio",linea.getPrecio());return detalle;}).toList();
            return ResponseEntity.ok(Map.of("ok",true,"unidades",unidades,"total",total,"items",lineas));
        }
        flash.addFlashAttribute("mensajeCarrito","Prenda agregada al carrito.");return "redirect:/carrito";
    }
    @PostMapping("/carrito/actualizar") public String actualizar(@RequestParam Integer variante,@RequestParam String accion,@RequestParam(required=false) Integer cantidad,HttpSession session,RedirectAttributes flash){Map<Integer,Integer> map=carrito(session);if("quitar".equals(accion))map.remove(variante);else if(cantidad==null||cantidad<1||cantidad>99||!carrito.disponible(variante,cantidad))flash.addFlashAttribute("errorCarrito","Revisa la cantidad disponible.");else map.put(variante,cantidad);return "redirect:/carrito";}
}


