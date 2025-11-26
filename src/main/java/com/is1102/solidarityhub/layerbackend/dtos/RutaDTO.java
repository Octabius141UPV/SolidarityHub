package com.is1102.solidarityhub.layerbackend.dtos;

import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RutaDTO {
    private Long idRuta;

    private String jsonORS;

    private String name;

    private Double inicioX;
    private Double inicioY;
    private Double finalX;
    private Double finalY;
}
