package org.example.patriota.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name="reporte_falla")
public class ReporteFalla {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_reporte") private Integer id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="pedido_detalle_id_pedido_detalle",nullable=false) private PedidoDetalle pedidoDetalle;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="cliente_id_usuario",nullable=false) private Usuario cliente;
    @Column(nullable=false,columnDefinition="TEXT") private String descripcion;
    @Column(nullable=false,length=30) private String estado="RECIBIDO";
    @Column(length=20) private String solucion;
    @Column(name="respuesta_administrador",columnDefinition="TEXT") private String respuestaAdministrador;
    @Column(name="reportado_en",nullable=false) private LocalDateTime reportadoEn;
    @Column(name="fecha_limite_respuesta") private LocalDate fechaLimiteRespuesta;
    @Column(name="respondido_en") private LocalDateTime respondidoEn;
    @Column(name="resuelto_en") private LocalDateTime resueltoEn;
    @OneToMany(mappedBy="reporte",cascade=CascadeType.ALL,orphanRemoval=true) private List<ReporteFallaFoto> fotos=new ArrayList<>();
}
