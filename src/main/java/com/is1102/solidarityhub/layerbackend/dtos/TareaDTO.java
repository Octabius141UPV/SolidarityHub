package com.is1102.solidarityhub.layerbackend.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.is1102.solidarityhub.layerbackend.models.Estado;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TareaDTO {
    private Long idTarea;
    private String titulo;
    private String descripcion;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaInicio;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaFin;
    @JsonFormat(pattern = "HH:mm")
    private LocalTime horaEncuentro;
    private String puntoEncuentro;
    private Long idLocalizacion;
    private Boolean turnoManana;
    private Boolean turnoTarde;
    private Estado estado;
    private List<Long> idsVoluntarios;
    private List<Long> idsNecesidades;
}
