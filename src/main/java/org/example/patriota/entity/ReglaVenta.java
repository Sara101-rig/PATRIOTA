package org.example.patriota.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor
@Entity @Table(name="regla_venta")
public class ReglaVenta {
    @Id @Column(name="id_regla") private Integer id;
    @Column(name="cantidad_minima_mayorista",nullable=false) private Integer cantidadMinimaMayorista;
    @Column(name="descuento_mayorista_por_prenda",precision=10,scale=2) private BigDecimal descuentoMayoristaPorPrenda;
}
