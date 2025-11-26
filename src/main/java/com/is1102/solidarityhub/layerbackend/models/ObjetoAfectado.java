package com.is1102.solidarityhub.layerbackend.models;

import com.is1102.solidarityhub.layerbackend.backend.BackendObject;
import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.AfectadoDTO;
import com.is1102.solidarityhub.layerbackend.dtos.LocalizacionDTO;
import com.is1102.solidarityhub.layerbackend.dtos.NecesidadDTO;
import com.is1102.solidarityhub.patterns.adapter.MapaAdaptador;
import com.vaadin.flow.component.map.configuration.Coordinate;
import com.vaadin.flow.component.map.configuration.feature.MarkerFeature;
import lombok.Data;

import lombok.EqualsAndHashCode;
import org.springframework.core.ParameterizedTypeReference;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class ObjetoAfectado extends ObjetoMapa {

    private AfectadoDTO dto;

    public ObjetoAfectado(Double longitud, Double latitud) {
        setTipoGrid("Afectado");
        setLatitud(latitud);
        setLongitud(longitud);
    }

    public ObjetoAfectado(AfectadoDTO dto) {
        setTipoGrid("Afectado");
        this.dto = dto;
        if(dto.getLocalizacion() != null){
            LocalizacionDTO localizacionDTO = obtenerLocalizacion();
            setLatitud(localizacionDTO.getLatitud());
            setLongitud(localizacionDTO.getLongitud());
        }
        setTextoGrid(dto.getNombre()+" "+dto.getApellidos());
    }

    public ObjetoAfectado(AfectadoDTO dto, Double lat, Double lon) {
        setTipoGrid("Afectado");
        this.dto = dto;

        setLatitud(lat);
        setLongitud(lon);

        setTextoGrid(dto.getNombre()+" "+dto.getApellidos());
    }

    public ObjetoAfectado(){setTipoGrid("Afectado");}

    public List<AfectadoDTO> obtenerAfectados() {
        try {
            BackendObject<List<AfectadoDTO>> listaAfectados = BackendService.getFromBackend(BackendService.BACKEND+"/api/afectados/registrados",new ParameterizedTypeReference<List<AfectadoDTO>>() {});
            return listaAfectados.getData();
        } catch (Exception ignored) {}
        throw new RuntimeException("Error al obtener la lista de afectados.");
    }

    public List<NecesidadDTO> obtenerNecesidades(Long id) {
        try {
            BackendObject<List<NecesidadDTO>> listaNecesidades = BackendService.getFromBackend(BackendService.BACKEND+"/api/necesidades/afectado/"+id,new ParameterizedTypeReference<List<NecesidadDTO>>() {});
            return listaNecesidades.getData();
        } catch (Exception ignored) {}
        throw new RuntimeException("Error al obtener la lista de necesidades.");
    }

    LocalizacionDTO obtenerLocalizacion() {
        try {
            BackendObject<LocalizacionDTO> localizacion =
                    BackendService.getFromBackend(BackendService.BACKEND+"/api/localizaciones/"+dto.getLocalizacion(),
                            new ParameterizedTypeReference<LocalizacionDTO>() {});
            return localizacion.getData();
        } catch (Exception ignored) {}
        return null;
    }

    public AfectadoDTO getDTO() {
        return dto;
    }

}
