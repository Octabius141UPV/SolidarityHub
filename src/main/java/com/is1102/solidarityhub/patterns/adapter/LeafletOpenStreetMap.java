package com.is1102.solidarityhub.patterns.adapter;

import com.is1102.solidarityhub.layerbackend.models.ObjetoMapa;
import com.vaadin.flow.component.map.Map;
import com.vaadin.flow.component.map.configuration.Coordinate;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import lombok.Getter;
import software.xdev.vaadin.maps.leaflet.MapContainer;
import software.xdev.vaadin.maps.leaflet.basictypes.LLatLng;
import software.xdev.vaadin.maps.leaflet.layer.other.LGeoJSONLayer;
import software.xdev.vaadin.maps.leaflet.layer.raster.LTileLayer;
import software.xdev.vaadin.maps.leaflet.layer.raster.LTileLayerWMS;
import software.xdev.vaadin.maps.leaflet.layer.ui.LMarker;
import software.xdev.vaadin.maps.leaflet.map.LMap;
import software.xdev.vaadin.maps.leaflet.registry.LDefaultComponentManagementRegistry;

import java.util.ArrayList;
import java.util.List;

public class LeafletOpenStreetMap implements Mapa{
    private List<LMarker> marcadores = new ArrayList<>();

    private LMap mapa;
    private LDefaultComponentManagementRegistry reg;
    @Override
    public void mostrarMapa(VerticalLayout contenedor) {
        reg = new LDefaultComponentManagementRegistry(contenedor);
        MapContainer mapContainer = new MapContainer(reg);
        contenedor.add(mapContainer);
        contenedor.setSizeFull();
        mapa = mapContainer.getlMap();
        final LLatLng center = new LLatLng(this.reg, 39.469907, -0.376288);
        mapa.setView(center, 17);
        final LTileLayer tlOSMHOT = new LTileLayer(
                this.reg,
                "https://{s}.tile.openstreetmap.fr/hot/{z}/{x}/{y}.png'",
                19,
                "&copy; <a href=\"https://www.openstreetmap.org/copyright\">OpenStreetMap</a> contributors, Tiles style by"
                        + " <a href=\"https://www.hotosm.org/\" target=\"_blank\">Humanitarian OpenStreetMap Team</a> hosted "
                        + "by <a href=\"https://openstreetmap.fr/\" target=\"_blank\">OpenStreetMap France</a>"
        );
        final LTileLayer tlTopo = new LTileLayer(
                this.reg,
                "https://{s}.tile.opentopomap.org/{z}/{x}/{y}.png",
                16,
                "Map data: &copy; <a href=\"https://www.openstreetmap.org/copyright\">OpenStreetMap</a> contributors, <a "
                        + "href=\"https://viewfinderpanoramas.org\">SRTM</a> | Map style: &copy; <a href=\"https://opentopomap"
                        + ".org\">OpenTopoMap</a> (<a href=\"https://creativecommons.org/licenses/by-sa/3.0/\">CC-BY-SA</a>"
        );
        final LTileLayerWMS tlWMS = new LTileLayerWMS(
                this.reg,
                "https://ows.mundialis.de/services/service?",
                "TOPO-WMS,OSM-Overlay-WMS",
                11,
                "&copy; <a href=\"https://www.openstreetmap.org/copyright\">OpenStreetMap</a> contributors, "
                        + "<a href=\"https://www.terrestris.de/en/demos/\">Terrestris/Mundialis</a>"
        );
        final LTileLayer tlOSM = LTileLayer.createDefaultForOpenStreetMapTileServer(this.reg);
        this.mapa.addLayer(tlOSM);
    }



    @Override
    public void centrarMapa(Coordinate coordenada, int zoom) {
        final LLatLng center = new LLatLng(this.reg, coordenada.getY(), -coordenada.getX());
        mapa.setView(center, 17);
    }

    @Override
    public void crearMarcador(Coordinate coords, ObjetoMapa objeto) {
        LLatLng lCoords = new LLatLng(this.reg, coords.getY(), coords.getX());
        LMarker marker = new LMarker(this.reg,lCoords).bindPopup(coords.getY() + ";" + coords.getX());
        mapa.addLayer(marker);
        marcadores.add(marker);
    }

    @Override
    public void limpiarMarcadores() {
        for (LMarker marker : marcadores) {
            mapa.removeLayer(marker);
        }
        marcadores.clear();
    }

    @Override
    public void anyadirCapa(Object capa) {
        this.mapa.addLayer((LGeoJSONLayer) capa);
    }

    public Map getMapa() {
        return new Map();
    }
}
