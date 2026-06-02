package com.empresa.pedidos;

import com.empresa.pedidos.adaptadores.procesadores.ProcesadorPedidoEstandar;
import com.empresa.pedidos.adaptadores.procesadores.ProcesadorPedidoExpress;
import com.empresa.pedidos.adaptadores.procesadores.ProcesadorPedidoInternacional;
import com.empresa.pedidos.aplicacion.ProcesadorPedidoFactory;
import com.empresa.pedidos.dominio.TipoPedido;
import com.empresa.pedidos.dominio.puertos.ProcesadorPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Prueba unitaria del patrón Factory.
 * Verifica que la factory retorna la implementación correcta según el tipo de pedido.
 */
class ProcesadorPedidoFactoryTest {

    private ProcesadorPedidoFactory factory;

    @BeforeEach
    void setUp() {
        List<ProcesadorPedido> procesadores = List.of(
                new ProcesadorPedidoEstandar(),
                new ProcesadorPedidoExpress(),
                new ProcesadorPedidoInternacional()
        );
        factory = new ProcesadorPedidoFactory(procesadores);
    }

    @Test
    @DisplayName("Factory retorna ProcesadorEstandar para ESTANDAR")
    void debeRetornarProcesadorEstandar() {
        ProcesadorPedido procesador = factory.obtener(TipoPedido.ESTANDAR);
        assertThat(procesador).isInstanceOf(ProcesadorPedidoEstandar.class);
    }

    @Test
    @DisplayName("Factory retorna ProcesadorExpress para EXPRESS")
    void debeRetornarProcesadorExpress() {
        ProcesadorPedido procesador = factory.obtener(TipoPedido.EXPRESS);
        assertThat(procesador).isInstanceOf(ProcesadorPedidoExpress.class);
    }

    @Test
    @DisplayName("Factory retorna ProcesadorInternacional para INTERNACIONAL")
    void debeRetornarProcesadorInternacional() {
        ProcesadorPedido procesador = factory.obtener(TipoPedido.INTERNACIONAL);
        assertThat(procesador).isInstanceOf(ProcesadorPedidoInternacional.class);
    }

    @Test
    @DisplayName("Factory lanza excepción para tipo no registrado")
    void debeLanzarExcepcionParaTipoInvalido() {
        // Creamos una factory vacía para simular tipo no registrado
        ProcesadorPedidoFactory factoryVacia = new ProcesadorPedidoFactory(List.of());
        assertThatThrownBy(() -> factoryVacia.obtener(TipoPedido.ESTANDAR))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no soportado");
    }
}
