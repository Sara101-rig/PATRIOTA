package org.example.patriota.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "categoria_producto")
public class CategoriaProducto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria_producto") private Integer id;
    @Column(nullable = false, length = 100, unique = true) private String nombre;
    @Column(length = 255) private String descripcion;
    @Column(nullable = false) private Integer activa = 1;
}
