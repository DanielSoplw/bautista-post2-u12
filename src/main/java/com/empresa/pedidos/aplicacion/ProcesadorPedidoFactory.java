package com.empresa.pedidos.aplicacion;

import com.empresa.pedidos.dominio.TipoPedido;
import com.empresa.pedidos.dominio.puertos.ProcesadorPedido;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory que selecciona dinámicamente la Strategy correcta según el tipo de pedido.
 * Spring inyecta automáticamente todas las implementaciones de {@link ProcesadorPedido}.
 *
 * <p>Patrón: Factory Method — encapsula la creación/selección del procesador
 * sin que el cliente conozca las implementaciones concretas.</p>
 */
@Component
public class ProcesadorPedidoFactory {

    private final Map<TipoPedido, ProcesadorPedido> procesadores;

    public ProcesadorPedidoFactory(List<ProcesadorPedido> lista) {
        this.procesadores = lista.stream().collect(
                Collectors.toMap(ProcesadorPedido::getTipo, Function.identity())
        );
    }

    /**
     * Retorna el procesador correspondiente al tipo de pedido.
     *
     * @param tipo tipo de pedido a procesar
     * @return ProcesadorPedido apropiado
     * @throws IllegalArgumentException si el tipo no tiene procesador registrado
     */
    public ProcesadorPedido obtener(TipoPedido tipo) {
        return Optional.ofNullable(procesadores.get(tipo))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Tipo de pedido no soportado: " + tipo));
    }
}
