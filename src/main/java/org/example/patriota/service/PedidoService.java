package org.example.patriota.service;

import org.example.patriota.dto.LineaCarrito;
import org.example.patriota.dto.PedidoForm;
import org.example.patriota.entity.*;
import org.example.patriota.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PedidoService {
    private static final int MINIMO_MAYORISTA=6;
    private final PedidoRepository pedidos; private final UsuarioRepository usuarios; private final ProductoVarianteRepository variantes; private final PedidoHistorialRepository historial; private final CarritoService carritoService;
    public PedidoService(PedidoRepository pedidos,UsuarioRepository usuarios,ProductoVarianteRepository variantes,PedidoHistorialRepository historial,CarritoService carritoService){this.pedidos=pedidos;this.usuarios=usuarios;this.variantes=variantes;this.historial=historial;this.carritoService=carritoService;}
    @Transactional(readOnly=true) public List<Pedido> listarCliente(Integer cliente){return pedidos.findByCliente_IdUsuarioOrderByFechaPedidoDesc(cliente);}
    @Transactional(readOnly=true) public List<Pedido> listarTodos(){return pedidos.findAllByOrderByFechaPedidoDesc();}
    @Transactional
    public Pedido crear(Integer clienteId,Map<Integer,Integer> cantidades,PedidoForm form){
        if(cantidades==null||cantidades.isEmpty())throw new IllegalArgumentException("El carrito está vacío.");
        Usuario cliente=usuarios.findById(clienteId).orElseThrow(()->new IllegalStateException("No se encontró la cuenta cliente."));
        List<LineaCarrito> lineas=carritoService.cargar(cantidades);if(lineas.size()!=cantidades.size())throw new IllegalArgumentException("Una prenda del carrito ya no está disponible.");
        int totalUnidades=lineas.stream().mapToInt(LineaCarrito::getCantidad).sum();
        boolean mayorista=totalUnidades>=MINIMO_MAYORISTA;
        BigDecimal subtotal=BigDecimal.ZERO;
        for(LineaCarrito linea:lineas){
            ProductoVariante variante=variantes.buscarActivaConBloqueo(linea.getIdVariante()).orElseThrow(()->new IllegalArgumentException("Una variante dejó de estar disponible."));
            subtotal=subtotal.add(linea.getPrecio().multiply(BigDecimal.valueOf(linea.getCantidad())));
        }
        Pedido pedido=new Pedido();pedido.setCliente(cliente);pedido.setFechaPedido(LocalDateTime.now());pedido.setTipoVenta(mayorista?"MAYORISTA":"DETAL");pedido.setEstadoPedido(mayorista?"PENDIENTE_COTIZACION":"RECIBIDO");pedido.setEstadoSeguimiento(null);pedido.setMetodoPago("CONTRAENTREGA");pedido.setPagoEstado("PENDIENTE");pedido.setSubtotal(subtotal);pedido.setDescuentoTotal(BigDecimal.ZERO);pedido.setCostoEnvio(BigDecimal.ZERO);pedido.setTotal(subtotal);pedido.setDestinatario(form.getDestinatario().trim());pedido.setTelefonoEntrega(form.getTelefono().trim());pedido.setDireccionEntrega(form.getDireccion().trim());pedido.setCiudadEntrega(blankToNull(form.getCiudad()));pedido.setIndicacionesEntrega(blankToNull(form.getIndicaciones()));
        for(LineaCarrito linea:lineas){ProductoVariante v=variantes.getReferenceById(linea.getIdVariante());PedidoDetalle detail=new PedidoDetalle();detail.setVariante(v);detail.setReferencia(linea.getReferencia());detail.setNombreProducto(linea.getNombre());detail.setTalla(linea.getTalla());detail.setColor(linea.getColor());detail.setCantidad(linea.getCantidad());detail.setPrecioUnitario(linea.getPrecio());detail.setDescuentoUnitario(BigDecimal.ZERO);detail.setTotalLinea(linea.getTotal());pedido.agregarDetalle(detail);}
        Pedido saved=pedidos.save(pedido);PedidoHistorial event=new PedidoHistorial();event.setPedido(saved);event.setUsuario(cliente);event.setEstado(saved.getEstadoPedido());event.setNota(mayorista?"Solicitud mayorista recibida; falta confirmar cotización y fecha de entrega.":"Pedido al detal recibido; pago contraentrega.");event.setCreadoEn(LocalDateTime.now());historial.save(event);return saved;
    }
    private String blankToNull(String v){return v==null||v.isBlank()?null:v.trim();}
}
