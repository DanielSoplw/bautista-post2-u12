package com.empresa.pedidos.dominio.puertos;

import com.empresa.pedidos.dominio.Pedido;

/**
 * Puerto de dominio para el servicio de notificaciones.
 * Implementado con el patrón Observer mediante Spring Events.
 */
public interface ServicioNotificacion {

    /**
     * Envía una notificación relacionada con el pedido procesado.
     *
     * @param pedido el pedido sobre el cual notificar
     */
    void notificar(Pedido pedido);
}
