package com.appempresarial.ms_appempresarial_inventario.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleEntrada;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.DetalleEntradaRepository;
import com.appempresarial.ms_appempresarial_inventario.services.DetalleEntradaService;

@Service
public class DetalleEntradaServiceImpl implements DetalleEntradaService {

    private final DetalleEntradaRepository detalleEntradaRepository;

    public DetalleEntradaServiceImpl(DetalleEntradaRepository detalleEntradaRepository) {
        this.detalleEntradaRepository = detalleEntradaRepository;
    }

    @Override
    public DetalleEntrada crearDetalleEntrada(DetalleEntrada detalleEntrada) {
        return this.detalleEntradaRepository.save(detalleEntrada);
    }

    @Override
    public List<DetalleEntrada> listarDetallesEntradasPorEntradaId(int id) {
        return this.detalleEntradaRepository.findByEntradaId(id);
    }

}
