package com.is1102.solidarityhub.service;

import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    public int getAfectadosActivos(){
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/afectados/activos", Integer.class).getData();
    }

    public int getAfectadosRegistrados(){
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/afectados/total", new ParameterizedTypeReference<Integer>() {
                }).getData();
    }

    public int getVoluntariosActivos(){
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/voluntarios/activos", new ParameterizedTypeReference<Integer>(){
                }).getData();
    }

    public int getVoluntariosRegistrados(){
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/voluntarios/registrados", new ParameterizedTypeReference<Integer>(){
                }).getData();
    }

    public List<DisponibilidadDTO> getDisponibilidades(){
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/disponibilidades/dtos", new ParameterizedTypeReference<List<DisponibilidadDTO>>() {
                }).getData();
    }

    public Map<String, Integer> getRecursosPorTipo(){
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/gestores/recursos-por-tipo", new ParameterizedTypeReference<Map<String, Integer>>() {
                }).getData();
    }

    public List<String> getHabilidades() {
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/habilidades/nombres", new ParameterizedTypeReference<List<String>>() {}).getData();
    }

    public int getVoluntariosPorHabilidad(String habilidad) {
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/habilidades/count?nombre=" + habilidad, Integer.class).getData();
    }

    public List<TareaDTO> getTareas(){
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/tareas/normales",
                new ParameterizedTypeReference<List<TareaDTO>>() {}).getData();
    }

    public List<NecesidadDTO> getNecesidades(){
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/necesidades/ligeros",
                new ParameterizedTypeReference<List<NecesidadDTO>>() {}).getData();
    }

    public List<LocalizacionDTO> getLocalizaciones(){
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/localizaciones",
                new ParameterizedTypeReference<List<LocalizacionDTO>>() {}).getData();
    }

    public List<Integer> getTareasPorEstado(String lugar) {
        return BackendService.getFromBackend(
                BackendService.BACKEND + "/api/tareas/estados/" + lugar,
                new ParameterizedTypeReference<List<Integer>>() {}).getData();
    }



}
