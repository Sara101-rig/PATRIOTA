package org.example.patriota.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name="pedido_detalle")
public class PedidoDetalle {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_pedido_detalle") private Integer id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="pedido_id_pedido",nullable=false) private Pedido pedido;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="variante_id_variante",nullable=false) private ProductoVariante variante;
    @Column(name="referencia_snapshot",nullable=false,length=30) private String referencia;
    @Column(name="nombre_producto_snapshot",nullable=false,length=150) private String nombreProducto;
    @Column(name="talla_snapshot",nullable=false,length=20) private String talla;
    @Column(name="color_snapshot",nullable=false,length=40) private String color;
    @Column(nullable=false) private Integer cantidad;
    @Column(name="precio_unitario",nullable=false,precision=10,scale=2) private BigDecimal precioUnitario;
    @Column(name="descuento_unitario",nullable=false,precision=10,scale=2) private BigDecimal descuentoUnitario;
    @Column(name="total_linea",nullable=false,precision=10,scale=2) private BigDecimal totalLinea;
}
