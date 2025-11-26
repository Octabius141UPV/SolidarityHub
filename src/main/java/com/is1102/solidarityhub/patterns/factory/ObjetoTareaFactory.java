package com.is1102.solidarityhub.patterns.factory;

import com.is1102.solidarityhub.layerbackend.dtos.TareaDTO;
import com.is1102.solidarityhub.layerbackend.models.ObjetoTarea;

public class ObjetoTareaFactory extends ObjetoMapaFactory<TareaDTO>{
    @Override
    public ObjetoTarea crearObjeto(Double longitud, Double latitud) {
        return new ObjetoTarea(longitud, latitud);
    }

    @Override
    public ObjetoTarea crearObjeto() {
        return new ObjetoTarea();
    }

    @Override
    public ObjetoTarea crearObjeto(TareaDTO dto) {
        return new ObjetoTarea(dto);
    }
}
