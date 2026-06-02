package com.empresa.pedidos.infraestructura.persistencia;

import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.puertos.RepositorioPedidos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de infraestructura que implementa el puerto {@link RepositorioPedidos}
 * usando Spring Data JPA con base de datos H2 en memoria.
 */
@Repository
public class RepositorioPedidosJpa implements RepositorioPedidos {

    private final PedidoJpaRepository jpaRepository;

    public RepositorioPedidosJpa(PedidoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Pedido guardar(Pedido pedido) {
        return jpaRepository.save(pedido);
    }

    @Override
    public Optional<Pedido> buscarPorId(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public List<Pedido> listarTodos() {
        return jpaRepository.findAll();
    }
}

/**
 * Repositorio Spring Data JPA interno.
 */
@Repository
interface PedidoJpaRepository extends JpaRepository<Pedido, Long> {}
