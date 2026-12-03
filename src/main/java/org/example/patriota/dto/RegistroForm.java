package org.example.patriota.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Getter @Setter
public class RegistroForm {
    @NotBlank @Size(max=100) @Pattern(regexp="[A-Za-zÁÉÍÓÚáéíóúÑñ ]+") private String nombre;
    @NotBlank @Size(max=100) @Pattern(regexp="[A-Za-zÁÉÍÓÚáéíóúÑñ ]+") private String apellido;
    @NotNull @Min(1) @Max(4) private Integer tipoDocumento;
    @NotBlank @Size(min=6,max=10) @Pattern(regexp="[0-9]{6,10}", message="Escribe entre 6 y 10 dígitos, sin letras ni símbolos.") private String numeroIdentidad;
    @NotNull @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) @Past private LocalDate fechaNacimiento;
    @NotBlank @Email @Size(max=100) @Pattern(regexp="(?i)^[^\\s@]+@gmail\\.com$", message="Usa una dirección que termine en @gmail.com.") private String correo;
    @NotBlank @Pattern(regexp="[0-9]{7,10}", message="Escribe un teléfono de 7 a 10 dígitos, sin letras ni símbolos.") private String telefono;
    @NotBlank @Size(max=100) private String direccion;
    @NotBlank @Size(min=8,max=100) private String contrasena;
    @AssertTrue(message="Debes aceptar el tratamiento de datos personales para crear tu cuenta.") private boolean aceptaTratamientoDatos;
}
