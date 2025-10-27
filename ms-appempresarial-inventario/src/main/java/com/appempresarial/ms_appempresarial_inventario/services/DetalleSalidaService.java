package com.appempresarial.ms_appempresarial_inventario.services;

import java.util.List;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleSalida;

public interface DetalleSalidaService {

    DetalleSalida crearDetalleSalida(DetalleSalida detalleSalida);

    List<DetalleSalida> listarDetallesSalidasPorSalidaId(int id);
}
