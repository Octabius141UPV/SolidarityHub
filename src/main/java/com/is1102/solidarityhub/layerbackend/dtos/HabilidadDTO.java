package com.is1102.solidarityhub.layerbackend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HabilidadDTO {
    private Long idHabilidad;
    private String nombre;
    private String descripcion;
    private String tipo;
}
