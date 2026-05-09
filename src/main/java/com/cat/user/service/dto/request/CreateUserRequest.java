package com.cat.user.service.dto.request;

import com.cat.user.service.config.Loggable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest implements Loggable {

    @NotBlank(message = "nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "apellido es obligatorio")
    private String apellido;

    @NotBlank(message = "direccion es obligatorio")
    private String direccion;

    @NotBlank(message = "telefono es obligatorio")
    private String telefono;

    @NotBlank(message = "correo es obligatorio")
    @Email(message = "correo debe ser una dirección de correo válida")
    private String correo;

    @Override
    public String toMaskedString() {
        return "CreateUserRequest{nombre='" + nombre +
                "', apellido='" + apellido +
                "', direccion='" + direccion +
                "', telefono='***', correo='***'}";
    }
}
