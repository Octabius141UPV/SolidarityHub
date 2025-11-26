package com.is1102.solidarityhub.patterns.adapter;

import com.is1102.solidarityhub.layerbackend.models.ObjetoMapa;
import com.vaadin.flow.component.map.Map;
import com.vaadin.flow.component.map.configuration.Coordinate;
import com.vaadin.flow.component.map.configuration.feature.MarkerFeature;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public interface Mapa {

    void mostrarMapa(VerticalLayout contenedor);

    void centrarMapa(Coordinate coordenada, int zoom);

    void crearMarcador(Coordinate coords, ObjetoMapa objeto);

    void limpiarMarcadores();

    void anyadirCapa(Object capa);

    Map getMapa();

}
