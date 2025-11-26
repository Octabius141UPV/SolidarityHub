package com.is1102.solidarityhub.layerbackend.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DisponibilidadId {
    private Long idVoluntario;
    private DiaSemana dia;
}
