package com.is1102.solidarityhub.layerbackend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PuntoMapaDTO {
    private Long idLocalizacion;
    private String nombre;
    private String descripcion;
}
