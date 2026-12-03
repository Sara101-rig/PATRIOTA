package org.example.patriota.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class PedidoForm {
    @NotBlank @Size(max=150) private String destinatario;
    @NotBlank @Pattern(regexp="[0-9]{7,10}", message="Escribe un teléfono de 7 a 10 dígitos, sin letras ni símbolos.") private String telefono;
    @NotBlank @Size(max=255) private String direccion;
    @NotBlank @Size(max=100) private String ciudad;
    @Size(max=255) private String indicaciones;
}
