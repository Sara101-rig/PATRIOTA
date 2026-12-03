package org.example.patriota.dto;
import lombok.Getter;import lombok.Setter;import org.springframework.format.annotation.DateTimeFormat;import java.time.LocalDate;
@Getter @Setter public class SeguimientoForm {
    private Integer pedido;
    @DateTimeFormat(iso=DateTimeFormat.ISO.DATE)
    private LocalDate fechaEntregaEstimada;
    private String conductorEntrega;
    private String estado;
}
