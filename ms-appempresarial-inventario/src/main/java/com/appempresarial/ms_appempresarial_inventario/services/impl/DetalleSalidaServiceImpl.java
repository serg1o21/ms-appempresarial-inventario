package com.appempresarial.ms_appempresarial_inventario.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleSalida;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.DetalleSalidaRepository;
import com.appempresarial.ms_appempresarial_inventario.services.DetalleSalidaService;

@Service
public class DetalleSalidaServiceImpl implements DetalleSalidaService {

    private final DetalleSalidaRepository detalleSalidaRepository;

    public DetalleSalidaServiceImpl(DetalleSalidaRepository detalleSalidaRepository) {
        this.detalleSalidaRepository = detalleSalidaRepository;
    }

    @Override
    public DetalleSalida crearDetalleSalida(DetalleSalida detalleSalida) {
        return this.detalleSalidaRepository.save(detalleSalida);
    }

    @Override
    public List<DetalleSalida> listarDetallesSalidasPorSalidaId(int id) {
        return this.detalleSalidaRepository.findBySalidaId(id);
    }

}
