package org.example.patriota.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name="pedido")
public class Pedido {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_pedido") private Integer id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="cliente_id_usuario",nullable=false) private Usuario cliente;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="vendedor_id_usuario") private Usuario vendedor;
    @Column(name="fecha_pedido",nullable=false) private LocalDateTime fechaPedido;
    @Column(name="tipo_venta",nullable=false,length=20) private String tipoVenta;
    @Column(name="estado_pedido",nullable=false,length=30) private String estadoPedido;
    @Column(name="estado_seguimiento",length=20) private String estadoSeguimiento;
    @Column(name="metodo_pago",nullable=false,length=20) private String metodoPago;
    @Column(name="pago_estado",nullable=false,length=20) private String pagoEstado;
    @Column(nullable=false,precision=10,scale=2) private BigDecimal subtotal;
    @Column(name="descuento_total",nullable=false,precision=10,scale=2) private BigDecimal descuentoTotal;
    @Column(name="costo_envio",nullable=false,precision=10,scale=2) private BigDecimal costoEnvio;
    @Column(nullable=false,precision=10,scale=2) private BigDecimal total;
    @Column(name="fecha_entrega_estimada") private LocalDate fechaEntregaEstimada;
    @Column(name="conductor_entrega",length=150) private String conductorEntrega;
    @Column(name="enviado_en") private LocalDateTime enviadoEn;
    @Column(name="entregado_en") private LocalDateTime entregadoEn;
    @Column(nullable=false,length=150) private String destinatario;
    @Column(name="telefono_entrega",nullable=false,length=30) private String telefonoEntrega;
    @Column(name="direccion_entrega",nullable=false,length=255) private String direccionEntrega;
    @Column(name="ciudad_entrega",length=100) private String ciudadEntrega;
    @Column(name="indicaciones_entrega",length=255) private String indicacionesEntrega;
    @Column(columnDefinition="TEXT") private String observaciones;
    @OneToMany(mappedBy="pedido",cascade=CascadeType.ALL,orphanRemoval=true)
    private List<PedidoDetalle> detalles = new ArrayList<>();
    public void agregarDetalle(PedidoDetalle detalle){ detalles.add(detalle); detalle.setPedido(this); }
}
