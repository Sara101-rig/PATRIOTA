package org.example.patriota.controller;

import jakarta.servlet.http.HttpSession;
import org.example.patriota.entity.PedidoDetalle;
import org.example.patriota.service.ReporteFallaService;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.nio.file.Path;

@Controller
public class ReporteFallaController {
    private final ReporteFallaService fallas;
    public ReporteFallaController(ReporteFallaService fallas){this.fallas=fallas;}
    @GetMapping("/reportar-falla") public String nueva(@RequestParam Integer pedido,HttpSession session,Model model){Integer cliente=(Integer)session.getAttribute("usuarioId");var lineas=fallas.lineasEntregadas(pedido,cliente);if(lineas.isEmpty())return "redirect:/mis-pedidos";model.addAttribute("lineasEntregadas",lineas);model.addAttribute("pedido",pedido);return "reportar-falla";}
    @PostMapping("/reportar-falla") public String crear(@RequestParam Integer detalle,@RequestParam String descripcion,@RequestParam("foto") MultipartFile foto,HttpSession session,RedirectAttributes flash){try{fallas.crear(detalle,(Integer)session.getAttribute("usuarioId"),descripcion,foto);flash.addFlashAttribute("mensajeFalla","Reporte recibido. La administración responderá dentro de 4 días hábiles.");return "redirect:/mis-reportes";}catch(Exception e){flash.addFlashAttribute("errorFalla",e.getMessage());return "redirect:/mis-pedidos";}}
    @GetMapping("/mis-reportes") public String misReportes(HttpSession session,Model model){model.addAttribute("reportes",fallas.listarCliente((Integer)session.getAttribute("usuarioId")));return "mis-reportes";}
    @GetMapping("/reportes/foto/{id}") @ResponseBody public ResponseEntity<?> foto(@PathVariable Integer id,HttpSession session){boolean admin=Integer.valueOf(1).equals(session.getAttribute("rolUsuario"));ReporteFallaService.FotoAcceso file=fallas.foto(id,(Integer)session.getAttribute("usuarioId"),admin);try{Path path=file.path();UrlResource resource=new UrlResource(path.toUri());MediaType type=MediaType.parseMediaType(file.mime());return ResponseEntity.ok().contentType(type).header(HttpHeaders.CONTENT_DISPOSITION,"inline; filename=\"evidencia\"").body(resource);}catch(Exception e){return ResponseEntity.notFound().build();}}
}
