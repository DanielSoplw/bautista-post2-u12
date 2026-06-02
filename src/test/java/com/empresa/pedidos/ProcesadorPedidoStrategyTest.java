package com.empresa.pedidos;

import com.empresa.pedidos.adaptadores.procesadores.ProcesadorPedidoEstandar;
import com.empresa.pedidos.adaptadores.procesadores.ProcesadorPedidoExpress;
import com.empresa.pedidos.adaptadores.procesadores.ProcesadorPedidoInternacional;
import com.empresa.pedidos.dominio.EstadoPedido;
import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.TipoPedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Prueba unitaria del patrón Strategy.
 * Verifica que cada estrategia calcula el costo correctamente.
 */
class ProcesadorPedidoStrategyTest {

    @Test
    @DisplayName("Strategy Estandar aplica recargo del 10%")
    void estandarDebeAplicarRecargoDel10Porciento() {
        Pedido pedido = new Pedido("Cliente A", TipoPedido.ESTANDAR, 100.0);
        new ProcesadorPedidoEstandar().procesar(pedido);

        assertThat(pedido.getCosto()).isEqualTo(110.0);
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PROCESADO);
    }

    @Test
    @DisplayName("Strategy Express aplica recargo del 30%")
    void expressDebeAplicarRecargoDel30Porciento() {
        Pedido pedido = new Pedido("Cliente B", TipoPedido.EXPRESS, 100.0);
        new ProcesadorPedidoExpress().procesar(pedido);

        assertThat(pedido.getCosto()).isEqualTo(130.0);
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PROCESADO);
    }

    @Test
    @DisplayName("Strategy Internacional aplica recargo del 50% más $25 de arancel")
    void internacionalDebeAplicarRecargoDel50MasArancel() {
        Pedido pedido = new Pedido("Cliente C", TipoPedido.INTERNACIONAL, 100.0);
        new ProcesadorPedidoInternacional().procesar(pedido);

        assertThat(pedido.getCosto()).isEqualTo(175.0); // 100*1.5 + 25
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PROCESADO);
    }

    @Test
    @DisplayName("Estado inicial del pedido es PENDIENTE")
    void estadoInicialDebeSerPendiente() {
        Pedido pedido = new Pedido("Cliente D", TipoPedido.ESTANDAR, 50.0);
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PENDIENTE);
    }
}
