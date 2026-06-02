package com.empresa.pedidos.infraestructura.notificaciones;

import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.PedidoProcesadoEvent;
import com.empresa.pedidos.dominio.puertos.ServicioNotificacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer que registra en el log de auditoría cada pedido procesado.
 *
 * <p>Patrón: Observer — listener independiente del evento de dominio,
 * desacoplado de la lógica de negocio principal.</p>
 */
@Component
public class NotificacionLog implements ServicioNotificacion {

    private static final Logger log = LoggerFactory.getLogger(NotificacionLog.class);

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
        log.info("[AUDITORIA] Pedido ID: {} | Cliente: {} | Tipo: {} | Subtotal: ${} | Costo final: ${}",
                pedido.getId(), pedido.getCliente(), pedido.getTipo(),
                pedido.getSubtotal(), pedido.getCosto());
    }
}
