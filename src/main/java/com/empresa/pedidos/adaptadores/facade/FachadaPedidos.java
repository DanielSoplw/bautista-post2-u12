package com.empresa.pedidos.adaptadores.facade;

import com.empresa.pedidos.aplicacion.ProcesadorPedidoFactory;
import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.PedidoProcesadoEvent;
import com.empresa.pedidos.dominio.puertos.RepositorioPedidos;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Facade que unifica y simplifica todas las operaciones del sistema de pedidos.
 *
 * <p>Patrón: Facade — oculta la complejidad de Factory + Strategy + Observer + Repositorio
 * detrás de una interfaz simple para el controlador REST.</p>
 *
 * <p>El controlador solo necesita conocer esta clase; no tiene dependencias directas
 * hacia JPA, email ni las estrategias de procesamiento.</p>
 */
@Service
public class FachadaPedidos {

    private final ProcesadorPedidoFactory factory;
    private final RepositorioPedidos repositorio;
    private final ApplicationEventPublisher publisher;

    public FachadaPedidos(ProcesadorPedidoFactory factory,
                          RepositorioPedidos repositorio,
                          ApplicationEventPublisher publisher) {
        this.factory    = factory;
        this.repositorio = repositorio;
        this.publisher  = publisher;
    }

    /**
     * Crea y procesa un pedido aplicando la estrategia correspondiente a su tipo,
     * lo persiste y publica el evento para que los observers sean notificados.
     *
     * @param pedido pedido a crear
     * @return pedido guardado con ID y costo calculado
     */
    public Pedido crearPedido(Pedido pedido) {
        factory.obtener(pedido.getTipo()).procesar(pedido);
        Pedido guardado = repositorio.guardar(pedido);
        publisher.publishEvent(new PedidoProcesadoEvent(guardado));
        return guardado;
    }

    /**
     * Busca un pedido por su identificador.
     *
     * @param id identificador del pedido
     * @return Optional con el pedido si existe
     */
    public Optional<Pedido> buscarPorId(Long id) {
        return repositorio.buscarPorId(id);
    }

    /**
     * Lista todos los pedidos registrados en el sistema.
     *
     * @return lista de pedidos
     */
    public List<Pedido> listarTodos() {
        return repositorio.listarTodos();
    }
}
