package com.empresa.pedidos.adaptadores.procesadores;

import com.empresa.pedidos.dominio.EstadoPedido;
import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.TipoPedido;
import com.empresa.pedidos.dominio.puertos.ProcesadorPedido;
import org.springframework.stereotype.Component;

/**
 * Strategy para pedidos internacionales.
 * Aplica un recargo del 50% más $25.00 de arancel de importación.
 */
@Component
public class ProcesadorPedidoInternacional implements ProcesadorPedido {

    private static final double ARANCEL_FIJO = 25.0;

    @Override
    public TipoPedido getTipo() {
        return TipoPedido.INTERNACIONAL;
    }

    @Override
    public void procesar(Pedido pedido) {
        pedido.setCosto(pedido.getSubtotal() * 1.5 + ARANCEL_FIJO);
        pedido.setEstado(EstadoPedido.PROCESADO);
    }
}
