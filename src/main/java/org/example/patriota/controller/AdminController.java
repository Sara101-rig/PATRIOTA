package org.example.patriota.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.patriota.dto.*;
import org.example.patriota.entity.Pedido;
import org.example.patriota.entity.ReporteFalla;
import org.example.patriota.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDate;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdminCatalogoService catalogo;private final VendedorService vendedores;private final GestionPedidosService pedidos;private final ReporteFallaService fallas;private final DashboardResumenService resumen;
    public AdminController(AdminCatalogoService catalogo,VendedorService vendedores,GestionPedidosService pedidos,ReporteFallaService fallas,DashboardResumenService resumen){this.catalogo=catalogo;this.vendedores=vendedores;this.pedidos=pedidos;this.fallas=fallas;this.resumen=resumen;}
    @ModelAttribute("fechaNacimientoMaxima") public String fechaNacimientoMaxima(){return LocalDate.now().withDayOfYear(1).minusDays(1).toString();}
    @GetMapping("/panel") public String panel(HttpSession session,Model model){
        model.addAttribute("adminSection","resumen");
        model.addAttribute("adminSectionLabel","Resumen");
        List<Pedido> pedidosAdmin=pedidos.listar();
        List<ReporteFalla> reportesAdmin=fallas.listarTodos();
        model.addAttribute("nombreAdmin",session.getAttribute("nombreUsuario"));
        model.addAttribute("totalProductos",catalogo.listar().size());
        model.addAttribute("totalVendedores",vendedores.listar().size());
        model.addAttribute("mayoristasPendientes",pedidosAdmin.stream().filter(p->"MAYORISTA".equals(p.getTipoVenta())&&"PENDIENTE_COTIZACION".equals(p.getEstadoPedido())).count());
        model.addAttribute("reportesAbiertos",reportesAdmin.stream().filter(r->"RECIBIDO".equals(r.getEstado())||"EN_REVISION".equals(r.getEstado())).count());
        model.addAttribute("ultimosPedidos",pedidosAdmin.stream().limit(5).toList());
        model.addAttribute("ultimosReportes",reportesAdmin.stream().limit(4).toList());
        model.addAttribute("ventasSemana",resumen.ventasUltimosSieteDias(pedidosAdmin));
        model.addAttribute("totalPedidos",pedidosAdmin.size());
        model.addAttribute("pedidosPorAtender",pedidosAdmin.stream().filter(p->p.getEstadoSeguimiento()==null||p.getEstadoSeguimiento().isBlank()).count());
        model.addAttribute("pedidosEnviados",pedidosAdmin.stream().filter(p->"ENVIADO".equals(p.getEstadoSeguimiento())).count());
        model.addAttribute("pedidosEntregados",pedidosAdmin.stream().filter(p->"ENTREGADO".equals(p.getEstadoSeguimiento())).count());
        return "admin-panel";
    }
    @GetMapping("/productos") public String productos(Model model){
        List<org.example.patriota.entity.Producto> productosAdmin=catalogo.listar();
        List<org.example.patriota.entity.CategoriaProducto> categorias=catalogo.categorias();
        model.addAttribute("adminSection","productos");
        model.addAttribute("adminSectionLabel","Productos");
        model.addAttribute("productosAdmin",productosAdmin);
        model.addAttribute("categorias",categorias);
        model.addAttribute("totalProductos",productosAdmin.size());
        // El modelo actual no tiene una propiedad de oferta/descuento por producto.
        model.addAttribute("productosEnOferta",0);
        model.addAttribute("totalCategorias",categorias.size());
        if(!model.containsAttribute("productoForm"))model.addAttribute("productoForm",new AdminProductoForm());
        return "admin-catalogo";
    }
    @PostMapping("/productos") public String guardarProducto(@ModelAttribute AdminProductoForm productoForm,RedirectAttributes flash){try{catalogo.guardar(productoForm);flash.addFlashAttribute("mensajeAdmin","Prenda guardada.");}catch(Exception e){flash.addFlashAttribute("errorAdminCatalogo",e.getMessage());}return "redirect:/admin/productos";}
    @PostMapping("/productos/estado") public String estadoProducto(@RequestParam Integer producto,@RequestParam Integer valor,RedirectAttributes flash){try{catalogo.activar(producto,valor);}catch(Exception e){flash.addFlashAttribute("errorAdminCatalogo",e.getMessage());}return "redirect:/admin/productos";}
    @GetMapping("/vendedores") public String vendedores(Model model){model.addAttribute("adminSection","vendedores");model.addAttribute("adminSectionLabel","Vendedores");model.addAttribute("vendedores",vendedores.listar());if(!model.containsAttribute("vendedorForm"))model.addAttribute("vendedorForm",new VendedorForm());return "admin-vendedores";}
    @PostMapping("/vendedores") public String crearVendedor(@Valid @ModelAttribute VendedorForm vendedorForm,BindingResult errors,RedirectAttributes flash){if(errors.hasErrors()){flash.addFlashAttribute("errorVendedor","Revisa los campos: verifica los datos, la contraseña (mínimo 8 caracteres) y su confirmación.");return "redirect:/admin/vendedores";}try{vendedores.crear(vendedorForm);flash.addFlashAttribute("mensajeAdmin","Cuenta de vendedor creada.");}catch(Exception e){flash.addFlashAttribute("errorVendedor",e.getMessage());}return "redirect:/admin/vendedores";}
    @PostMapping("/vendedores/desactivar") public String desactivarVendedor(@RequestParam Integer id,RedirectAttributes flash){try{vendedores.desactivar(id);flash.addFlashAttribute("mensajeAdmin","Cuenta de vendedor desactivada.");}catch(Exception e){flash.addFlashAttribute("errorVendedor",e.getMessage());}return "redirect:/admin/vendedores";}
    @GetMapping("/comercial") public String comercial(Model model){model.addAttribute("adminSection","mayoristas");model.addAttribute("adminSectionLabel","Mayoristas");BigDecimal discount=pedidos.descuento();model.addAttribute("descuentoMayorista",discount);List<Pedido> pending=pedidos.listar().stream().filter(p->"MAYORISTA".equals(p.getTipoVenta())&&"PENDIENTE_COTIZACION".equals(p.getEstadoPedido())).toList();model.addAttribute("mayoristasPendientes",pending);return "admin-comercial";}
    @PostMapping("/comercial/descuento") public String descuento(@RequestParam BigDecimal descuento,RedirectAttributes flash){try{pedidos.guardarDescuento(descuento);flash.addFlashAttribute("mensajeAdmin","Regla de descuento guardada.");}catch(Exception e){flash.addFlashAttribute("errorComercial",e.getMessage());}return "redirect:/admin/comercial";}
    @PostMapping("/comercial/aprobar") public String aprobar(@RequestParam Integer pedido,HttpSession session,RedirectAttributes flash){try{pedidos.aprobarMayorista(pedido,(Integer)session.getAttribute("usuarioId"));flash.addFlashAttribute("mensajeAdmin","Cotización aprobada.");}catch(Exception e){flash.addFlashAttribute("errorComercial",e.getMessage());}return "redirect:/admin/comercial";}
    @GetMapping("/reportes") public String reportes(Model model){model.addAttribute("adminSection","reportes");model.addAttribute("adminSectionLabel","Reportes de fallas");model.addAttribute("reportesAdmin",fallas.listarTodos());if(!model.containsAttribute("respuestaForm"))model.addAttribute("respuestaForm",new RespuestaFallaForm());return "admin-reportes";}
    @PostMapping("/reportes/responder") public String responder(@ModelAttribute RespuestaFallaForm respuestaForm,HttpSession session,RedirectAttributes flash){try{fallas.responder(respuestaForm.getReporte(),(Integer)session.getAttribute("usuarioId"),respuestaForm.getSolucion(),respuestaForm.getRespuesta());flash.addFlashAttribute("mensajeAdmin","Respuesta guardada.");}catch(Exception e){flash.addFlashAttribute("errorReporteAdmin",e.getMessage());}return "redirect:/admin/reportes";}
}
