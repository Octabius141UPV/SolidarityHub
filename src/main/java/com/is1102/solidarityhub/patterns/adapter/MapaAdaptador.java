package com.is1102.solidarityhub.patterns.adapter;

import com.is1102.solidarityhub.layerbackend.models.ObjetoMapa;
import com.vaadin.flow.component.map.Map;
import com.vaadin.flow.component.map.configuration.Coordinate;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public class MapaAdaptador implements Mapa {
    private Mapa mapa;

    public MapaAdaptador(String tipoMapa){
        if(tipoMapa.equalsIgnoreCase("openstreetmap")){
            this.mapa = new OpenStreetMap();
        //} else if (tipoMapa.equalsIgnoreCase("googlemaps")){
            //this.mapa = new GoogleMaps();
        } else if(tipoMapa.equalsIgnoreCase("leafletopenstreetmap")){
            this.mapa = new LeafletOpenStreetMap();
        }
    }

    public void mostrarMapa(VerticalLayout contenedor){
        mapa.mostrarMapa(contenedor);
    }

    public void centrarMapa(Coordinate coordenada, int zoom){
        mapa.centrarMapa(coordenada, zoom);
    }

    public void crearMarcador(Coordinate coords, ObjetoMapa objeto) {mapa.crearMarcador(coords, objeto);}

    public void limpiarMarcadores() { mapa.limpiarMarcadores(); }

    public void anyadirCapa(Object capa) { mapa.anyadirCapa(capa); }

    public Map getMapa() { return mapa.getMapa(); }
}
