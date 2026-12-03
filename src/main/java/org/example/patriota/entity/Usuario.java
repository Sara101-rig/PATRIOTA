package org.example.patriota.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "usuario")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;
    @Column(nullable = false, length = 100) private String nombre;
    @Column(nullable = false, length = 100) private String apellido;
    @Column(name = "numero_identidad", nullable = false, length = 100) private String numeroIdentidad;
    @Column(name = "fecha_nacimiento", nullable = false) private LocalDate fechaNacimiento;
    @Column(nullable = false, unique = true, length = 100) private String correo;
    @Column(nullable = false, length = 100) private String telefono;
    @Column(nullable = false, length = 100) private String direccion;
    @Column(nullable = false) private Integer estado;
    @Column(name = "tipo_documento_id_tipo_documento", nullable = false) private Integer tipoDocumentoId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;
    @Column(nullable = false, length = 255) private String contrasena;
    @Column(name = "autorizacion_datos_en") private LocalDateTime autorizacionDatosEn;
    @Column(name = "autorizacion_datos_version", length = 30) private String autorizacionDatosVersion;
}
