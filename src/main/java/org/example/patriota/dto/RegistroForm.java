package org.example.patriota.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Getter @Setter
public class RegistroForm {
    @NotBlank @Size(max=100) @Pattern(regexp="(?!.*(.)\\1{3})[A-Za-zÁÉÍÓÚáéíóúÑñ ]+", message="Escribe un nombre válido, sin repetir la misma letra tantas veces.") private String nombre;
    @NotBlank @Size(max=100) @Pattern(regexp="(?!.*(.)\\1{3})[A-Za-zÁÉÍÓÚáéíóúÑñ ]+", message="Escribe un apellido válido, sin repetir la misma letra tantas veces.") private String apellido;
    @NotNull @Min(1) @Max(4) private Integer tipoDocumento;
    @NotBlank @Size(min=6,max=10) @Pattern(regexp="[0-9]{6,10}", message="Escribe entre 6 y 10 dígitos, sin letras ni símbolos.") private String numeroIdentidad;
    @NotNull @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) @Past(message="La fecha de nacimiento debe ser anterior a hoy.") private LocalDate fechaNacimiento;
    @NotBlank @Email @Size(max=100) private String correo;
    @NotBlank @Pattern(regexp="[0-9]{7,10}", message="Escribe un teléfono de 7 a 10 dígitos, sin letras ni símbolos.") private String telefono;
    @NotBlank @Size(max=100) private String direccion;
    @NotBlank @Size(min=8,max=100) @Pattern(regexp="(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s]).{8,100}", message="Usa de 8 a 100 caracteres, al menos una mayúscula y un carácter especial.") private String contrasena;
    @NotBlank @Size(min=8,max=100) private String confirmarContrasena;
    @AssertTrue(message="Debes aceptar el tratamiento de datos personales para crear tu cuenta.") private boolean aceptaTratamientoDatos;
}
