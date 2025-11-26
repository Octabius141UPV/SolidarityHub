package com.is1102.solidarityhub.layerbackend.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.is1102.solidarityhub.layerbackend.models.Urgencia;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NecesidadDTO {
    private Long idNecesidad;
    private String nombre;
    private String descripcion;
    private boolean archivada;
    private Urgencia urgencia;
    private LocalDateTime fechaCreacion;
    private Long idCategoria;
    private Long idTarea;
    private Long idAfectado;
    private Long idLocalizacion;
    private List<Long> idsHabilidades;
}