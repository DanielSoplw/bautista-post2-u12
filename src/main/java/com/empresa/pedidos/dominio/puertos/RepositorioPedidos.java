package com.empresa.pedidos.dominio.puertos;

import com.empresa.pedidos.dominio.Pedido;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de dominio para la persistencia de pedidos.
 * Desacopla la capa de dominio de la implementación JPA.
 */
public interface RepositorioPedidos {

    /**
     * Guarda un pedido y retorna la entidad persistida.
     *
     * @param pedido pedido a guardar
     * @return pedido guardado con ID asignado
     */
    Pedido guardar(Pedido pedido);

    /**
     * Busca un pedido por su identificador.
     *
     * @param id identificador del pedido
     * @return Optional con el pedido si existe
     */
    Optional<Pedido> buscarPorId(Long id);

    /**
     * Retorna todos los pedidos registrados.
     *
     * @return lista de pedidos
     */
    List<Pedido> listarTodos();
}
