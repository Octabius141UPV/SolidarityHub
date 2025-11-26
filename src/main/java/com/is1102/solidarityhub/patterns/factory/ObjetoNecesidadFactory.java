package com.is1102.solidarityhub.patterns.factory;

import com.is1102.solidarityhub.layerbackend.dtos.NecesidadDTO;
import com.is1102.solidarityhub.layerbackend.models.ObjetoNecesidad;

public class ObjetoNecesidadFactory extends ObjetoMapaFactory<NecesidadDTO>{
    @Override
    public ObjetoNecesidad crearObjeto(Double longitud, Double latitud) {
        return new ObjetoNecesidad(longitud, latitud);
    }

    @Override
    public ObjetoNecesidad crearObjeto() {
        return new ObjetoNecesidad();
    }

    @Override
    public ObjetoNecesidad crearObjeto(NecesidadDTO dto) {
        return new ObjetoNecesidad(dto);
    }
}
