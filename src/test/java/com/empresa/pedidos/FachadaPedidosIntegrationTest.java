package com.empresa.pedidos;

import com.empresa.pedidos.adaptadores.facade.FachadaPedidos;
import com.empresa.pedidos.dominio.EstadoPedido;
import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.TipoPedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.*;

/**
 * Prueba de integración que verifica el flujo completo:
 * Facade → Factory → Strategy → Repositorio → Observer (Spring Events).
 */
@SpringBootTest
class FachadaPedidosIntegrationTest {

    @Autowired
    private FachadaPedidos fachada;

    @Test
    @DisplayName("Flujo completo: pedido ESTANDAR procesado y persistido")
    void flujoCompletoEstandar() {
        Pedido pedido = new Pedido("Ana García", TipoPedido.ESTANDAR, 200.0);

        Pedido resultado = fachada.crearPedido(pedido);

        assertThat(resultado.getId()).isNotNull();
        assertThat(resultado.getCosto()).isEqualTo(220.0); // 200 * 1.1
        assertThat(resultado.getEstado()).isEqualTo(EstadoPedido.PROCESADO);
    }

    @Test
    @DisplayName("Flujo completo: pedido EXPRESS procesado y persistido")
    void flujoCompletoExpress() {
        Pedido pedido = new Pedido("Carlos López", TipoPedido.EXPRESS, 150.0);

        Pedido resultado = fachada.crearPedido(pedido);

        assertThat(resultado.getId()).isNotNull();
        assertThat(resultado.getCosto()).isEqualTo(195.0); // 150 * 1.3
        assertThat(resultado.getEstado()).isEqualTo(EstadoPedido.PROCESADO);
    }

    @Test
    @DisplayName("Flujo completo: pedido INTERNACIONAL procesado y persistido")
    void flujoCompletoInternacional() {
        Pedido pedido = new Pedido("María Torres", TipoPedido.INTERNACIONAL, 300.0);

        Pedido resultado = fachada.crearPedido(pedido);

        assertThat(resultado.getId()).isNotNull();
        assertThat(resultado.getCosto()).isEqualTo(475.0); // 300 * 1.5 + 25
        assertThat(resultado.getEstado()).isEqualTo(EstadoPedido.PROCESADO);
    }

    @Test
    @DisplayName("Pedido creado puede recuperarse por ID")
    void pedidoDebePoderRecuperarsePorId() {
        Pedido pedido = new Pedido("Luis Ramírez", TipoPedido.ESTANDAR, 100.0);
        Pedido creado = fachada.crearPedido(pedido);

        assertThat(fachada.buscarPorId(creado.getId())).isPresent();
    }
}
