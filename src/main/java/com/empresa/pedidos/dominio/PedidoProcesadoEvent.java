package com.empresa.pedidos.dominio;

/**
 * Evento de dominio publicado cuando un pedido es procesado exitosamente.
 * Utilizado por el patrón Observer a través de Spring Events.
 *
 * @param pedido el pedido que fue procesado
 */
public record PedidoProcesadoEvent(Pedido pedido) {}
