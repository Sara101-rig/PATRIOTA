package org.example.patriota.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "producto")
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto") private Integer id;
    @Column(nullable = false, unique = true, length = 30) private String referencia;
    @Column(nullable = false, length = 150) private String nombre;
    @Column(columnDefinition = "TEXT") private String descripcion;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_producto_id") private CategoriaProducto categoria;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal precio;
    @Column(name = "imagen_principal", length = 255) private String imagenPrincipal;
    @Column(name = "imagen_secundaria", length = 255) private String imagenSecundaria;
    @Column(nullable = false) private Integer activo = 1;
    @OneToMany(mappedBy = "producto", fetch = FetchType.LAZY)
    private List<ProductoVariante> variantes = new ArrayList<>();
}
