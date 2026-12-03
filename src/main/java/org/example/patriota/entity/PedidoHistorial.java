package org.example.patriota.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name="pedido_historial")
public class PedidoHistorial {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_historial") private Integer id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="pedido_id_pedido",nullable=false) private Pedido pedido;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="usuario_id_usuario") private Usuario usuario;
    @Column(nullable=false,length=30) private String estado;
    @Column(length=500) private String nota;
    @Column(name="creado_en",nullable=false) private LocalDateTime creadoEn;
}
