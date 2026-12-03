package org.example.patriota.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter
public class LineaCarrito {
    private Integer idVariante; private String referencia,nombre,talla,color,imagen; private BigDecimal precio; private Integer cantidad;
    public BigDecimal getTotal(){return precio.multiply(BigDecimal.valueOf(cantidad));}
}
