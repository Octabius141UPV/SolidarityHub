package com.is1102.solidarityhub.layerbackend.models;


import com.is1102.solidarityhub.layerbackend.dtos.LocalizacionDTO;
import com.is1102.solidarityhub.layerbackend.dtos.RutaDTO;
import lombok.Data;
import software.xdev.vaadin.maps.leaflet.basictypes.LLatLng;
import software.xdev.vaadin.maps.leaflet.layer.LLayerGroup;
import software.xdev.vaadin.maps.leaflet.layer.other.LGeoJSONLayer;
import software.xdev.vaadin.maps.leaflet.layer.ui.LMarker;
import software.xdev.vaadin.maps.leaflet.layer.vector.LPolylineOptions;
import software.xdev.vaadin.maps.leaflet.map.LMap;
import software.xdev.vaadin.maps.leaflet.registry.LDefaultComponentManagementRegistry;

@Data
public class ObjetoRuta {

    private RutaDTO ruta;
    private LGeoJSONLayer geoLayer;
    private LMarker markerI, markerF;
    private LLayerGroup markersLayer;

    public ObjetoRuta(String json, String nombre, Double iniX, Double iniY, Double finX, Double finY) {
        ruta = new RutaDTO();
        ruta.setIdRuta(null);
        ruta.setJsonORS(json);
        ruta.setName(nombre);
        ruta.setInicioX(iniX); ruta.setInicioY(iniY);
        ruta.setFinalX(finX); ruta.setFinalY(finY);

    }

    public ObjetoRuta(String json, String nombre, LocalizacionDTO localizacionInicio, LocalizacionDTO localizacionFinal) {
        ruta = new RutaDTO();
        ruta.setIdRuta(null);
        ruta.setJsonORS(json);
        ruta.setName(nombre);
        ruta.setInicioX(localizacionInicio.getLongitud()); ruta.setInicioY(localizacionInicio.getLatitud());
        ruta.setFinalX(localizacionFinal.getLongitud()); ruta.setFinalY(localizacionFinal.getLatitud());
    }

    public ObjetoRuta(RutaDTO ruta) { this.ruta = ruta; }

    public LLayerGroup initMarkersLayer(LDefaultComponentManagementRegistry registry) {
        this.markersLayer = new LLayerGroup(registry);
        return this.markersLayer;
    }

    public LLayerGroup getMarkersLayer() {
        return this.markersLayer;
    }

    public LGeoJSONLayer createGeoLayer(LDefaultComponentManagementRegistry registry, LMap mapa) {
        initMarkersLayer(registry);
        geoLayer = new LGeoJSONLayer(registry,ruta.getJsonORS()).bindPopup(ruta.getName());
        LPolylineOptions estiloRuta = new LPolylineOptions();
        estiloRuta.setColor("#b6403e");
        estiloRuta.setFillColor("#b6403e");
        geoLayer.setStyle(estiloRuta);
        createMarkerInicio(registry); createMarkerFinal(registry);
        this.geoLayer.addTo(mapa);
        this.markersLayer.addTo(mapa);
        return geoLayer;
    }

    public LMarker createMarkerInicio(LDefaultComponentManagementRegistry registry) {
        LLatLng coordsI = new LLatLng(registry,ruta.getInicioX(), ruta.getInicioY());
        markerI = new LMarker(registry,coordsI);
        markerI.on("click", "e => {document.getElementById('rutas').$server.rellenarCoords(e.latlng.lat,e.latlng.lng)}");
        markerI.bindPopup("Inicio de la ruta " + ruta.getName() + ": " + ruta.getInicioX() + "," + ruta.getInicioY());
        markerI.addTo(this.markersLayer);
        return markerI;
    }
    public LMarker createMarkerFinal(LDefaultComponentManagementRegistry registry) {
        LLatLng coordsF = new LLatLng(registry,ruta.getFinalX(), ruta.getFinalY());
        markerF = new LMarker(registry, coordsF);
        markerF.bindPopup("Final de la ruta " + ruta.getName() + ": " + ruta.getFinalX() + "," + ruta.getFinalY());
        markerF.on("click", "e => {document.getElementById('rutas').$server.rellenarCoords(e.latlng.lat,e.latlng.lng)}");
        markerF.addTo(this.markersLayer);
        return markerF;
    }

    public LMarker getMarkerInicio() {
        return this.markerI;
    }

    public LMarker getMarkerFinal() {
        return this.markerF;
    }

    public LGeoJSONLayer getGeoLayer() {
        return this.geoLayer;
    }

    public RutaDTO getRuta() { return this.ruta; }

    public LocalizacionDTO obtenerLocalizacionInicio() {
        LocalizacionDTO localizacion = new LocalizacionDTO();
        localizacion.setLongitud(ruta.getInicioX());
        localizacion.setLatitud(ruta.getInicioY());
        return localizacion;
    }

    public LocalizacionDTO obtenerLocalizacionFinal() {
        LocalizacionDTO localizacion = new LocalizacionDTO();
        localizacion.setLongitud(ruta.getFinalX());
        localizacion.setLatitud(ruta.getFinalY());
        return localizacion;
    }

    public void eliminarDelMapa(LMap mapa) {
        this.geoLayer.removeFrom(mapa);
        this.markersLayer.removeFrom(mapa);
    }

}
