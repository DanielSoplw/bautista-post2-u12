package com.empresa.pedidos.infraestructura.notificaciones;

import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.PedidoProcesadoEvent;
import com.empresa.pedidos.dominio.puertos.ServicioNotificacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer que simula el envío de un email al cliente cuando su pedido es procesado.
 *
 * <p>Patrón: Observer — escucha {@link PedidoProcesadoEvent} publicado por la Facade
 * sin que la Facade conozca este listener.</p>
 */
@Component
public class NotificacionEmail implements ServicioNotificacion {

    private static final Logger log = LoggerFactory.getLogger(NotificacionEmail.class);

    /**
     * Se ejecuta automáticamente cuando se publica un {@link PedidoProcesadoEvent}.
     *
     * @param evento el evento con el pedido procesado
     */
    @EventListener
    public void onPedidoProcesado(PedidoProcesadoEvent evento) {
        notificar(evento.pedido());
    }

    @Override
    public void notificar(Pedido pedido) {
        log.info("[EMAIL] Notificación enviada al cliente '{}' para pedido ID: {} — Costo: ${}",
                pedido.getCliente(), pedido.getId(), pedido.getCosto());
    }
}
