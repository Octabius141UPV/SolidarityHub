package com.is1102.solidarityhub.layerbackend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoriaDTO {
    private Long idCategoria;
    private String nombre;
    private String descripcion;
    private List<Long> idsNecesidades;
    private List<Long> idsVoluntarios;
}
