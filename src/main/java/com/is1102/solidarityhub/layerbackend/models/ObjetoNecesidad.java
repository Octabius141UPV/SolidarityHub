package com.is1102.solidarityhub.layerbackend.models;

import com.is1102.solidarityhub.layerbackend.backend.BackendObject;
import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.AfectadoDTO;
import com.is1102.solidarityhub.layerbackend.dtos.LocalizacionDTO;
import com.is1102.solidarityhub.layerbackend.dtos.NecesidadDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.core.ParameterizedTypeReference;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class ObjetoNecesidad extends ObjetoMapa {

    private NecesidadDTO dto;

    public ObjetoNecesidad(Double longitud, Double latitud) {
        setTipoGrid("Necesidad");
        setLatitud(latitud);
        setLongitud(longitud);
    }

    public ObjetoNecesidad(NecesidadDTO dto) {
        setTipoGrid("Necesidad");
        this.dto = dto;
        if(dto.getIdLocalizacion() != null){
            LocalizacionDTO localizacionDTO = obtenerLocalizacion();
            setLatitud(localizacionDTO.getLatitud());
            setLongitud(localizacionDTO.getLongitud());
        }
        setTextoGrid(dto.getNombre()+" "+dto.getDescripcion());
    }

    public ObjetoNecesidad() {setTipoGrid("Necesidad");}

    public List<NecesidadDTO> obtenerNecesidades() {
        try {
            BackendObject<List<NecesidadDTO>> listaNecesidades = BackendService.getFromBackend(BackendService.BACKEND+"/api/necesidades/ligeros",new ParameterizedTypeReference<List<NecesidadDTO>>() {});
            return listaNecesidades.getData();
        } catch (Exception ignored) {}
        throw new RuntimeException("Error al obtener la lista de necesidades.");
    }

    LocalizacionDTO obtenerLocalizacion() {
        try {
            BackendObject<LocalizacionDTO> localizacion = BackendService.getFromBackend(BackendService.BACKEND+"/api/localizaciones/"+dto.getIdLocalizacion(),new ParameterizedTypeReference<LocalizacionDTO>() {});
            return localizacion.getData();
        } catch (Exception ignored) {}
        return null;
    }
}
