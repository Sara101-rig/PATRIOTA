package org.example.patriota.dto;
import lombok.Getter;import lombok.Setter;import java.math.BigDecimal;
@Getter @Setter public class AdminProductoForm {private Integer id, categoriaId;private String referencia,nombre,descripcion,imagenPrincipal,imagenSecundaria,talla,color;private BigDecimal precio;}
