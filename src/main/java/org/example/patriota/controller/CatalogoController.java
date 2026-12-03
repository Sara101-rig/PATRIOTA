package org.example.patriota.controller;

import jakarta.servlet.http.HttpSession;
import org.example.patriota.dto.LineaCarrito;
import org.example.patriota.service.CarritoService;
import org.example.patriota.service.CatalogoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Map;

@Controller
public class CatalogoController {
    private final CatalogoService catalogo;
    private final CarritoService carrito;
    public CatalogoController(CatalogoService catalogo, CarritoService carrito){this.catalogo=catalogo;this.carrito=carrito;}
    @SuppressWarnings("unchecked")
    @GetMapping("/catalogo") public String catalogo(@RequestParam(required=false) String q,Model model,HttpSession session){
        model.addAttribute("productos",catalogo.listar(q));
        model.addAttribute("categorias",catalogo.categorias());
        model.addAttribute("busqueda",q==null?"":q);
        Object raw=session.getAttribute("carritoPatriota");
        Map<Integer,Integer> cantidades=raw instanceof Map<?,?>?(Map<Integer,Integer>)raw:Map.of();
        var lineas=carrito.cargar(cantidades);
        model.addAttribute("cantidadUnidadesCarrito",lineas.stream().mapToInt(LineaCarrito::getCantidad).sum());
        model.addAttribute("totalCarrito",lineas.stream().map(LineaCarrito::getTotal).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add));
        return "catalogo";
    }
}
