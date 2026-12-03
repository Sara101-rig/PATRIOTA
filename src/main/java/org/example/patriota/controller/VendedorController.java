package org.example.patriota.controller;

import jakarta.servlet.http.HttpSession;
import org.example.patriota.dto.SeguimientoForm;
import org.example.patriota.service.GestionPedidosService;
import org.example.patriota.service.DashboardResumenService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.example.patriota.entity.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Comparator;

@Controller
@RequestMapping("/vendedor")
public class VendedorController {
    private final GestionPedidosService pedidos;
    private final DashboardResumenService resumen;
    public VendedorController(GestionPedidosService pedidos,DashboardResumenService resumen){this.pedidos=pedidos;this.resumen=resumen;}
    @GetMapping({"/", "/dashboard", "/pedidos"}) public String dashboard(Model model,HttpSession session){
        cargarPanel(model, session, "dashboard");
        return "gestion-pedidos";
    }
    @GetMapping("/mis-pedidos") public String misPedidos(@RequestParam(value="estado",required=false) String estado,Model model,HttpSession session){
        cargarPanel(model, session, "pedidos");
        model.addAttribute("filtroInicial",estado);
        return "gestion-pedidos";
    }
    @GetMapping("/seguimiento") public String seguimiento(Model model,HttpSession session){
        cargarPanel(model, session, "seguimiento");
        return "gestion-pedidos";
    }
    @GetMapping("/clientes") public String clientes(Model model,HttpSession session){
        cargarPanel(model, session, "clientes");
        return "gestion-pedidos";
    }
    @GetMapping("/reportes") public String reportes(){return "redirect:/vendedor/dashboard";}

    @GetMapping("/actualizaciones") @ResponseBody public ResponseEntity<Map<String,Long>> actualizaciones(HttpSession session){
        Integer role=(Integer)session.getAttribute("rolUsuario");
        Integer userId=(Integer)session.getAttribute("usuarioId");
        long total=pedidos.contarVisibles(userId,role!=null&&role==1);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("totalPedidos",total));
    }

    private void cargarPanel(Model model,HttpSession session,String seccion){
        Integer vendedorId=(Integer)session.getAttribute("usuarioId");
        Integer rol=(Integer)session.getAttribute("rolUsuario");
        List<Pedido> lista=rol!=null&&rol==1?pedidos.listar():pedidos.listarParaVendedor(vendedorId);
        model.addAttribute("sellerSection",seccion);
        model.addAttribute("pedidos",lista);
        model.addAttribute("totalPedidos",lista.size());
        model.addAttribute("ventasSemana",resumen.ventasUltimosSieteDias(lista));
        model.addAttribute("porAtender",lista.stream().filter(p->p.getEstadoSeguimiento()==null||p.getEstadoSeguimiento().isBlank()).count());
        model.addAttribute("mayoristasActivos",lista.stream().filter(p->"MAYORISTA".equals(p.getTipoVenta())&& !"ENTREGADO".equals(p.getEstadoSeguimiento())).count());
        model.addAttribute("enviados",lista.stream().filter(p->"ENVIADO".equals(p.getEstadoSeguimiento())).count());
        model.addAttribute("entregados",lista.stream().filter(p->"ENTREGADO".equals(p.getEstadoSeguimiento())).count());
        model.addAttribute("nombreVendedor",session.getAttribute("nombreUsuario"));
        model.addAttribute("apellidoVendedor",session.getAttribute("apellidoUsuario"));
        Map<Integer,ClienteVendedor> clientes=new LinkedHashMap<>();
        for(Pedido pedido:lista){
            var cliente=pedido.getCliente();
            if(cliente==null) continue;
            ClienteVendedor actual=clientes.get(cliente.getIdUsuario());
            if(actual==null){
                clientes.put(cliente.getIdUsuario(),new ClienteVendedor(cliente.getNombre(),cliente.getApellido(),cliente.getCorreo(),pedido.getTelefonoEntrega(),pedido.getCiudadEntrega(),1,pedido.getTotal(),pedido.getFechaPedido()));
            }else{
                actual.setCantidadPedidos(actual.getCantidadPedidos()+1);
                actual.setTotalCompras(actual.getTotalCompras().add(pedido.getTotal()));
                if(pedido.getFechaPedido()!=null&&(actual.getUltimoPedido()==null||pedido.getFechaPedido().isAfter(actual.getUltimoPedido()))) actual.setUltimoPedido(pedido.getFechaPedido());
            }
        }
        model.addAttribute("clientesVendedor",clientes.values().stream().sorted(Comparator.comparing(ClienteVendedor::getUltimoPedido,Comparator.nullsLast(Comparator.reverseOrder()))).toList());
        if(!model.containsAttribute("seguimientoForm"))model.addAttribute("seguimientoForm",new SeguimientoForm());
    }

    public static class ClienteVendedor {
        private final String nombre, apellido, correo, telefono, ciudad;
        private int cantidadPedidos;
        private BigDecimal totalCompras;
        private LocalDateTime ultimoPedido;
        public ClienteVendedor(String nombre,String apellido,String correo,String telefono,String ciudad,int cantidadPedidos,BigDecimal totalCompras,LocalDateTime ultimoPedido){this.nombre=nombre;this.apellido=apellido;this.correo=correo;this.telefono=telefono;this.ciudad=ciudad;this.cantidadPedidos=cantidadPedidos;this.totalCompras=totalCompras;this.ultimoPedido=ultimoPedido;}
        public String getNombre(){return nombre;} public String getApellido(){return apellido;} public String getCorreo(){return correo;} public String getTelefono(){return telefono;} public String getCiudad(){return ciudad;} public int getCantidadPedidos(){return cantidadPedidos;} public void setCantidadPedidos(int cantidadPedidos){this.cantidadPedidos=cantidadPedidos;} public BigDecimal getTotalCompras(){return totalCompras;} public void setTotalCompras(BigDecimal totalCompras){this.totalCompras=totalCompras;} public LocalDateTime getUltimoPedido(){return ultimoPedido;} public void setUltimoPedido(LocalDateTime ultimoPedido){this.ultimoPedido=ultimoPedido;}
    }

    @PostMapping("/pedidos/seguimiento") public String actualizarSeguimiento(@ModelAttribute SeguimientoForm form,@RequestParam(value="programar",required=false) Boolean programar,HttpSession session,RedirectAttributes flash){try{String estado=Boolean.TRUE.equals(programar)?"PENDIENTE":form.getEstado();pedidos.actualizarEnvio(form.getPedido(),(Integer)session.getAttribute("usuarioId"),form.getFechaEntregaEstimada(),form.getConductorEntrega(),estado);flash.addFlashAttribute("mensajePedido","Seguimiento actualizado y visible para el cliente en Mis pedidos.");}catch(Exception e){flash.addFlashAttribute("errorSeguimiento",e.getMessage());}return "redirect:/vendedor/seguimiento";}
}
