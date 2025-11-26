package com.is1102.solidarityhub.layerbackend.models;

import com.is1102.solidarityhub.layerbackend.backend.BackendObject;
import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.LocalizacionDTO;
import com.is1102.solidarityhub.layerbackend.dtos.TareaDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.core.ParameterizedTypeReference;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class ObjetoTarea extends ObjetoMapa {

    private TareaDTO dto;

    public ObjetoTarea(Double longitud, Double latitud) {
        setTipoGrid("Tarea");
        setLatitud(latitud);
        setLongitud(longitud);
    }

    public ObjetoTarea(TareaDTO dto) {
        setTipoGrid("Tarea");
        this.dto = dto;
        LocalizacionDTO localizacionDTO = obtenerLocalizacion();
        if(localizacionDTO != null){
            setLatitud(localizacionDTO.getLatitud());
            setLongitud(localizacionDTO.getLongitud());
        }
        setTextoGrid(dto.getTitulo()+" "+dto.getDescripcion());
    }

    public ObjetoTarea() {setTipoGrid("Tarea");}

    public List<TareaDTO> obtenerTareas() {
        try {
            BackendObject<List<TareaDTO>> listaTareas = BackendService.getFromBackend(
                    BackendService.BACKEND+"/api/tareas/normales",
                    new ParameterizedTypeReference<List<TareaDTO>>() {});
            return listaTareas.getData();
        } catch (Exception ignored) {}
        throw new RuntimeException("Error al obtener la lista de tareas.");
    }

    public LocalizacionDTO obtenerLocalizacion() {
        try {
            BackendObject<LocalizacionDTO> localizacion =
                    BackendService.getFromBackend(BackendService.BACKEND+"/api/localizaciones/"+dto.getIdLocalizacion(),
                            new ParameterizedTypeReference<LocalizacionDTO>() {});return localizacion.getData();
        } catch (Exception ignored) {}
        return null;
    }

    public TareaDTO getDto() {
        return dto;
    }
}