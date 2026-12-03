package org.example.patriota.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name="reporte_falla_foto")
public class ReporteFallaFoto {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_foto") private Integer id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="reporte_id_reporte",nullable=false) private ReporteFalla reporte;
    @Column(name="ruta_archivo",nullable=false,length=500) private String rutaArchivo;
    @Column(name="tipo_mime",nullable=false,length=100) private String tipoMime;
    @Column(name="subido_en",nullable=false) private LocalDateTime subidoEn;
}
