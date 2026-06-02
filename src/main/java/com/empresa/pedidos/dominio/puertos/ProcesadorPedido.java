package com.empresa.pedidos.dominio.puertos;

import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.TipoPedido;

/**
 * Puerto de dominio que define el contrato del patrón Strategy.
 * Cada implementación encapsula el algoritmo de cálculo para un tipo de pedido.
 */
public interface ProcesadorPedido {

    /**
     * Retorna el tipo de pedido que esta implementación procesa.
     *
     * @return TipoPedido asociado a esta estrategia
     */
    TipoPedido getTipo();

    /**
     * Procesa el pedido aplicando las reglas de negocio correspondientes.
     *
     * @param pedido el pedido a procesar
     */
    void procesar(Pedido pedido);
}
