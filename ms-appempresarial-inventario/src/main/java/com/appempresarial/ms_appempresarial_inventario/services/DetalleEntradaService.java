package com.appempresarial.ms_appempresarial_inventario.services;

import java.util.List;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleEntrada;

public interface DetalleEntradaService {

    DetalleEntrada crearDetalleEntrada(DetalleEntrada detalleEntrada);
    List<DetalleEntrada> listarDetallesEntradasPorEntradaId(int id);
}
