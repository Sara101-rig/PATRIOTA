package org.example.patriota.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "producto_variante", uniqueConstraints = @UniqueConstraint(name = "uq_producto_talla_color", columnNames = {"producto_id_producto", "talla", "color"}))
public class ProductoVariante {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_variante") private Integer id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id_producto", nullable = false) private Producto producto;
    @Column(nullable = false, length = 20) private String talla;
    @Column(nullable = false, length = 40) private String color;
    @Column(nullable = false) private Integer existencias = 0;
    @Column(nullable = false) private Integer activa = 1;
}
