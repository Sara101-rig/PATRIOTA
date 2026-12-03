package org.example.patriota.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name="recuperacion_password")
public class RecuperacionPassword {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_recuperacion") private Integer id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="usuario_id_usuario",nullable=false) private Usuario usuario;
    @Column(name="token_hash",nullable=false,unique=true,length=64) private String tokenHash;
    @Column(name="creado_en",nullable=false) private LocalDateTime creadoEn;
    @Column(name="expira_en",nullable=false) private LocalDateTime expiraEn;
    @Column(name="usado_en") private LocalDateTime usadoEn;
    @Column(name="intentos",nullable=false) private int intentos;
}
