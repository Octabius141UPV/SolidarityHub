package com.is1102.solidarityhub.layerbackend.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AfectadoDTO {
    private Long idAfectado;
    private String nombre;
    private String apellidos;
    private Date fecha;
    private String dni;
    private String email;
    private int telefono;
    private String direccion;
    private String contrasena;
    private Boolean activo;
    private String imagenBase64;
    private Long localizacion;
    private List<Long> necesidades;
}
