package com.is1102.solidarityhub.patterns.factory;

import com.is1102.solidarityhub.layerbackend.dtos.NecesidadDTO;
import com.is1102.solidarityhub.layerbackend.dtos.PuntoMapaDTO;
import com.is1102.solidarityhub.layerbackend.models.ObjetoNecesidad;
import com.is1102.solidarityhub.layerbackend.models.ObjetoPuntoReunion;

public class ObjetoPuntoReunionFactory extends ObjetoMapaFactory<PuntoMapaDTO>{
    @Override
    public ObjetoPuntoReunion crearObjeto(Double longitud, Double latitud) {
        return new ObjetoPuntoReunion(longitud, latitud);
    }

    @Override
    public ObjetoPuntoReunion crearObjeto() {
        return new ObjetoPuntoReunion();
    }

    @Override
    public ObjetoPuntoReunion crearObjeto(PuntoMapaDTO dto) {
        return new ObjetoPuntoReunion(dto);
    }
}
