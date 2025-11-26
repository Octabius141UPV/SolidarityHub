package com.is1102.solidarityhub.layerbackend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GestorLoginDTO {
    private String usuario;
    private String contrasena;
}

