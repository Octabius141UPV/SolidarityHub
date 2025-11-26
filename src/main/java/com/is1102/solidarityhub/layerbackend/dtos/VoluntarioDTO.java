package com.is1102.solidarityhub.layerbackend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.is1102.solidarityhub.layerbackend.models.DisponibilidadId;

import java.sql.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VoluntarioDTO {
    private Long idVoluntario;
    private String nombre;
    private String apellidos;
    private Date fecha;
    private String dni;
    private String email;
    private Integer telefono;
    private String direccion;
    private String contrasena;
    private Boolean activo;
    private byte[] imagen;

    private List<Long> idCategorias;
    private List<Long> idHabilidades;
    private List<Long> idTareas;
    private List<DisponibilidadId> idDisponibilidades;
}