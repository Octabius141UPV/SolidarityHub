package com.is1102.solidarityhub.layerbackend.models;

import com.is1102.solidarityhub.layerbackend.backend.BackendObject;
import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.AfectadoDTO;
import com.is1102.solidarityhub.layerbackend.dtos.LocalizacionDTO;
import com.is1102.solidarityhub.layerbackend.dtos.TareaDTO;
import com.is1102.solidarityhub.patterns.adapter.MapaAdaptador;
import com.vaadin.flow.component.map.configuration.Coordinate;
import com.vaadin.flow.component.map.configuration.feature.MarkerFeature;
import lombok.Data;
import org.springframework.core.ParameterizedTypeReference;

import java.util.ArrayList;
import java.util.List;


@Data
public abstract class ObjetoMapa {

    private Double longitud;
    private Double latitud;

    private String tipoGrid = "Ninguno";
    private String textoGrid;

    private MarkerFeature marcador;

    public void crearMarcador(MapaAdaptador mapa){
        mapa.crearMarcador(new Coordinate(getLongitud(),getLatitud()),this);
    }

    abstract LocalizacionDTO obtenerLocalizacion();

    public List<Long> obtenerNecesidadesArchivadas() {
        BackendObject<List<Long>> listaArchivadas = BackendService.getFromBackend(BackendService.BACKEND+"/api/necesidades/archivadas",new ParameterizedTypeReference<List<Long>>() {});
        if(listaArchivadas.getData() == null){
            return new ArrayList<>();
        }
        return listaArchivadas.getData();
    }
}
