package com.is1102.solidarityhub.patterns.factory;

import com.is1102.solidarityhub.layerbackend.dtos.LocalizacionDTO;
import com.is1102.solidarityhub.layerbackend.dtos.RutaDTO;
import com.is1102.solidarityhub.layerbackend.models.ObjetoMapa;
import com.is1102.solidarityhub.layerbackend.models.ObjetoRuta;
import software.xdev.vaadin.maps.leaflet.layer.other.LGeoJSONLayer;
import software.xdev.vaadin.maps.leaflet.registry.LDefaultComponentManagementRegistry;

public class ObjetoRutaFactory {

    public ObjetoRuta crearObjeto(RutaDTO ruta) {
        return new ObjetoRuta(ruta);
    }

    public ObjetoRuta crearObjeto(String json, String name, Double iX, Double iY, Double fX, Double fY) {
        return new ObjetoRuta(json, name, iX, iY, fX, fY);
    }

    public ObjetoRuta crearObjeto(String json, String name, LocalizacionDTO localizacionInicial, LocalizacionDTO localizacionFinal) {
        return new ObjetoRuta(json, name, localizacionInicial, localizacionFinal);
    }
}
