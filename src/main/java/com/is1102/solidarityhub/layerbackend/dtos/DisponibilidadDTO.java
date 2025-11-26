package com.is1102.solidarityhub.layerbackend.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.is1102.solidarityhub.layerbackend.models.DiaSemana;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DisponibilidadDTO {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long idVoluntario;
    private DiaSemana dia;

    private Boolean manana;
    private Boolean tarde;
}
