package org.example.patriota.service;

import org.example.patriota.entity.*;
import org.example.patriota.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class GestionPedidosService {
    private final PedidoRepository pedidos;private final PedidoHistorialRepository historial;private final ReglaVentaRepository reglas;private final PedidoDetalleRepository detalles;private final UsuarioRepository usuarios;
    public GestionPedidosService(PedidoRepository pedidos,PedidoHistorialRepository historial,ReglaVentaRepository reglas,PedidoDetalleRepository detalles,UsuarioRepository usuarios){this.pedidos=pedidos;this.historial=historial;this.reglas=reglas;this.detalles=detalles;this.usuarios=usuarios;}
    @Transactional(readOnly=true) public List<Pedido> listar(){return pedidos.findAllByOrderByFechaPedidoDesc();}
    @Transactional(readOnly=true) public List<Pedido> listarParaVendedor(Integer vendedorId){return pedidos.findAllByOrderByFechaPedidoDesc().stream().filter(p->p.getVendedor()==null||p.getVendedor().getIdUsuario().equals(vendedorId)).toList();}
    @Transactional(readOnly=true) public long contarVisibles(Integer usuarioId,boolean administrador){return administrador?pedidos.count():pedidos.contarDisponiblesParaVendedor(usuarioId);}
    @Transactional(readOnly=true) public BigDecimal descuento(){return reglas.findById(1).map(ReglaVenta::getDescuentoMayoristaPorPrenda).orElse(null);}
    @Transactional public void guardarDescuento(BigDecimal valor){if(valor==null||valor.signum()<=0)throw new IllegalArgumentException("El descuento debe ser mayor que cero.");if(valor.scale()>2||valor.precision()>10)throw new IllegalArgumentException("El descuento máximo permitido es $99.999.999,99 y admite hasta dos decimales.");ReglaVenta regla=reglas.findById(1).orElseThrow(()->new IllegalStateException("No existe la configuración de ventas."));regla.setDescuentoMayoristaPorPrenda(valor);}
    @Transactional public void aprobarMayorista(Integer id,Integer adminId){
        Pedido pedido=pedidos.bloquearPorId(id).orElseThrow(()->new IllegalArgumentException("Pedido no encontrado."));if(!"MAYORISTA".equals(pedido.getTipoVenta())||!"PENDIENTE_COTIZACION".equals(pedido.getEstadoPedido()))throw new IllegalArgumentException("La solicitud mayorista ya fue procesada o no existe.");
        BigDecimal porPrenda=reglas.findById(1).map(ReglaVenta::getDescuentoMayoristaPorPrenda).orElse(null);if(porPrenda==null)throw new IllegalStateException("Configura primero el descuento mayorista por prenda.");
        BigDecimal totalDescuento=BigDecimal.ZERO;for(PedidoDetalle d:pedido.getDetalles()){if(porPrenda.compareTo(d.getPrecioUnitario())>0)throw new IllegalArgumentException("El descuento supera el precio unitario de una prenda.");d.setDescuentoUnitario(porPrenda);d.setTotalLinea(d.getPrecioUnitario().subtract(porPrenda).multiply(BigDecimal.valueOf(d.getCantidad())));totalDescuento=totalDescuento.add(porPrenda.multiply(BigDecimal.valueOf(d.getCantidad())));}
        pedido.setDescuentoTotal(totalDescuento);pedido.setTotal(pedido.getSubtotal().subtract(totalDescuento));pedido.setEstadoPedido("RECIBIDO");agregarHistorial(pedido,adminId,"RECIBIDO","Cotización mayorista aprobada por administración.");
    }
    @Transactional public void actualizarEnvio(Integer pedidoId,Integer vendedorId,LocalDate fecha,String conductor,String estado){
        if(!List.of("PENDIENTE","ENVIADO","ENTREGADO").contains(estado))throw new IllegalArgumentException("Estado de seguimiento no válido.");
        Pedido p=pedidos.bloquearPorId(pedidoId).orElseThrow(()->new IllegalArgumentException("Pedido no encontrado."));
        if(p.getVendedor()!=null&&!p.getVendedor().getIdUsuario().equals(vendedorId))throw new IllegalArgumentException("Este pedido está asignado a otro vendedor.");
        if("MAYORISTA".equals(p.getTipoVenta())&&"PENDIENTE_COTIZACION".equals(p.getEstadoPedido()))throw new IllegalArgumentException("Administración debe aprobar primero la cotización mayorista.");
        String actual=p.getEstadoSeguimiento();
        if("ENTREGADO".equals(actual))throw new IllegalArgumentException("El pedido ya fue entregado y no admite más cambios.");
        if("ENTREGADO".equals(estado)&&!"ENVIADO".equals(actual))throw new IllegalArgumentException("Primero marca el pedido como enviado.");
        if(fecha!=null){if(fecha.isBefore(LocalDate.now())&&!fecha.equals(p.getFechaEntregaEstimada()))throw new IllegalArgumentException("La fecha estimada debe ser hoy o una fecha futura.");p.setFechaEntregaEstimada(fecha);}
        if(conductor!=null&&!conductor.isBlank())p.setConductorEntrega(conductor.trim());
        if("PENDIENTE".equals(estado)){
            if(p.getFechaEntregaEstimada()==null)throw new IllegalArgumentException("Indica la fecha estimada para avisar al cliente.");
            if(p.getConductorEntrega()==null||p.getConductorEntrega().isBlank())throw new IllegalArgumentException("Indica quién realizará la entrega para avisar al cliente.");
        }
        if("ENVIADO".equals(estado)){
            if(p.getFechaEntregaEstimada()==null)throw new IllegalArgumentException("Programa primero la fecha estimada de entrega.");
            if(p.getConductorEntrega()==null||p.getConductorEntrega().isBlank())throw new IllegalArgumentException("Registra el nombre del conductor antes de marcar el pedido como enviado.");
            p.setEstadoSeguimiento("ENVIADO");
            if(p.getEnviadoEn()==null)p.setEnviadoEn(LocalDateTime.now());
            p.setEstadoPedido("ENVIADO");
        }
        if("ENTREGADO".equals(estado)){
            p.setEstadoSeguimiento("ENTREGADO");
            if(p.getEntregadoEn()==null)p.setEntregadoEn(LocalDateTime.now());
            p.setEstadoPedido("ENTREGADO");
        }
        if(p.getVendedor()==null)p.setVendedor(usuarios.findById(vendedorId).orElse(null));
        String evento="ENTREGADO".equals(estado)?"ENTREGADO":"ENVIADO".equals(estado)?"ENVIADO":"FECHA_ACTUALIZADA";
        String nota="ENTREGADO".equals(estado)?"Pedido marcado como entregado.":"ENVIADO".equals(estado)?"Pedido enviado. Fecha estimada: "+p.getFechaEntregaEstimada()+". Conductor: "+p.getConductorEntrega()+".":"Fecha y conductor de entrega informados al cliente.";
        agregarHistorial(p,vendedorId,evento,nota);
    }
    private void agregarHistorial(Pedido p,Integer usuarioId,String estado,String nota){PedidoHistorial h=new PedidoHistorial();h.setPedido(p);h.setUsuario(usuarioId==null?null:usuarios.findById(usuarioId).orElse(null));h.setEstado(estado);h.setNota(nota);h.setCreadoEn(LocalDateTime.now());historial.save(h);}
}
