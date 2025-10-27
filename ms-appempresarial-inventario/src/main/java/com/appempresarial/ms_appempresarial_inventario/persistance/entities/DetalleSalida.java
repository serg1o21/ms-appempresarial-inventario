package com.appempresarial.ms_appempresarial_inventario.persistance.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "det_salida")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DetalleSalida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @JoinColumn(name = "salida_id", referencedColumnName = "id")
    @ManyToOne
    private Salida salida;
    @JoinColumn(name = "producto_id", referencedColumnName = "id")
    @ManyToOne
    private Producto producto;
    private int cantidad;
    private double precioUnitario;
}
