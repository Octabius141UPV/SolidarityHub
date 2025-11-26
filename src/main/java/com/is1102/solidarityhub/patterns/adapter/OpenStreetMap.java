package com.is1102.solidarityhub.patterns.adapter;

import com.is1102.solidarityhub.layerbackend.models.ObjetoMapa;
import com.vaadin.flow.component.map.configuration.Coordinate;
import com.vaadin.flow.component.map.configuration.feature.MarkerFeature;
import com.vaadin.flow.component.map.configuration.layer.TileLayer;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.map.Map;
import lombok.Getter;

@Getter
class OpenStreetMap implements Mapa {
    private Map mapa;

    public void mostrarMapa(VerticalLayout contenedor){
        mapa = new Map();
        mapa.setCenter(new Coordinate(-0.376288, 39.469907));
        mapa.setZoom(12);
        contenedor.add(mapa);
    }

    public void centrarMapa(Coordinate coordenada, int zoom){
        mapa.setCenter(coordenada);
        mapa.setZoom(zoom);
    }

    public void crearMarcador(Coordinate coords,ObjetoMapa objeto) {
        MarkerFeature marcador = new MarkerFeature(coords);
        mapa.getFeatureLayer().addFeature(marcador);
        objeto.setMarcador(marcador);
    }

    public void limpiarMarcadores() {
        mapa.getFeatureLayer().removeAllFeatures();
    }

    public void anyadirCapa(Object capa){ mapa.addLayer((TileLayer) capa); }

}
