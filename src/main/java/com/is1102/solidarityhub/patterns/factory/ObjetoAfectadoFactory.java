package com.is1102.solidarityhub.patterns.factory;

import com.is1102.solidarityhub.layerbackend.dtos.AfectadoDTO;
import com.is1102.solidarityhub.layerbackend.models.ObjetoAfectado;

public class ObjetoAfectadoFactory extends ObjetoMapaFactory<AfectadoDTO> {

    @Override
    public ObjetoAfectado crearObjeto(Double longitud, Double latitud) {
        return new ObjetoAfectado(longitud, latitud);
    }

    @Override
    public ObjetoAfectado crearObjeto() {
        return new ObjetoAfectado();
    }

    @Override
    public ObjetoAfectado crearObjeto(AfectadoDTO dto) {
        return new ObjetoAfectado(dto);
    }

}