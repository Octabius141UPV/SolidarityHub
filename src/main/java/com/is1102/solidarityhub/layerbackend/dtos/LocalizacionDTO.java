package com.is1102.solidarityhub.layerbackend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocalizacionDTO {
    private Long idLocalizacion;
    private Double latitud;
    private Double longitud;
    private String nombreLocalizacion;
    private List<Long> voluntarios;
}
