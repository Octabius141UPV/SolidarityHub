package com.is1102.solidarityhub.patterns.factory;

import com.is1102.solidarityhub.layerbackend.models.ObjetoAfectado;
import com.is1102.solidarityhub.layerbackend.models.ObjetoMapa;

public abstract class ObjetoMapaFactory<T> {

    public abstract ObjetoMapa crearObjeto(Double longitud, Double latitud);

    public abstract ObjetoMapa crearObjeto();

    public abstract ObjetoMapa crearObjeto(T dto);

}
