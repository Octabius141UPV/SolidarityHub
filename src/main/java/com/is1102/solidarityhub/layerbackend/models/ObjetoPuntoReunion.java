package com.is1102.solidarityhub.layerbackend.models;

import com.is1102.solidarityhub.layerbackend.backend.BackendObject;
import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.GestorLoginDTO;
import com.is1102.solidarityhub.layerbackend.dtos.LocalizacionDTO;
import com.is1102.solidarityhub.layerbackend.dtos.PuntoMapaDTO;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;

import java.util.List;

public class ObjetoPuntoReunion extends ObjetoMapa {

    private PuntoMapaDTO dto;

    public ObjetoPuntoReunion(Double longitud, Double latitud) {
        setTipoGrid("Punto de reunión");
        setLatitud(latitud);
        setLongitud(longitud);
    }

    public ObjetoPuntoReunion(PuntoMapaDTO dto) {
        setTipoGrid("Punto de reunión");
        this.dto = dto;
        LocalizacionDTO localizacionDTO = obtenerLocalizacion();
        if(localizacionDTO != null){
            setLatitud(localizacionDTO.getLatitud());
            setLongitud(localizacionDTO.getLongitud());
        }
        setTextoGrid(dto.getNombre());
    }

    public ObjetoPuntoReunion() {setTipoGrid("Punto de reunión");}

    public List<PuntoMapaDTO> obtenerPuntosReunion() {
        try {
            BackendObject<List<PuntoMapaDTO>> listaPuntosReunion = BackendService.getFromBackend(BackendService.BACKEND+"/api/puntoMapa/all",new ParameterizedTypeReference<List<PuntoMapaDTO>>() {});
            return listaPuntosReunion.getData();
        } catch (Exception ignored) {}
        throw new RuntimeException("Error al obtener la lista de puntos de reunión.");
    }

    public boolean postToBackend(){
        try {
            BackendObject<PuntoMapaDTO> res = BackendService.postToBackend(BackendService.BACKEND + "/api/puntoMapa/crearPuntoMapa", dto, PuntoMapaDTO.class);
            return res.getStatusCode() == HttpStatus.OK;
        } catch (Exception ignored) {}
        return false;
    }

    public LocalizacionDTO obtenerLocalizacion() {
        try {
            BackendObject<LocalizacionDTO> localizacion = BackendService.getFromBackend(BackendService.BACKEND+"/api/localizaciones/"+dto.getIdLocalizacion(),new ParameterizedTypeReference<LocalizacionDTO>() {});
            return localizacion.getData();
        } catch (Exception ignored) {}
        return null;
    }

    public PuntoMapaDTO getDto() {
        return dto;
    }
}


