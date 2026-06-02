package com.empresa.pedidos.adaptadores.rest;

import com.empresa.pedidos.adaptadores.facade.FachadaPedidos;
import com.empresa.pedidos.dominio.Pedido;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST que expone la API de pedidos.
 * Solo tiene dependencia hacia {@link FachadaPedidos} — ninguna dependencia directa
 * a repositorios, servicios de email ni estrategias de procesamiento.
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final FachadaPedidos fachada;

    public PedidoController(FachadaPedidos fachada) {
        this.fachada = fachada;
    }

    /**
     * Crea un nuevo pedido.
     * POST /api/pedidos
     *
     * @param pedido cuerpo del pedido en JSON
     * @return pedido procesado con costo calculado
     */
    @PostMapping
    public ResponseEntity<Pedido> crear(@RequestBody Pedido pedido) {
        return ResponseEntity.ok(fachada.crearPedido(pedido));
    }

    /**
     * Obtiene un pedido por ID.
     * GET /api/pedidos/{id}
     *
     * @param id identificador del pedido
     * @return pedido si existe, 404 si no
     */
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> obtener(@PathVariable Long id) {
        return fachada.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Lista todos los pedidos.
     * GET /api/pedidos
     *
     * @return lista de pedidos
     */
    @GetMapping
    public ResponseEntity<List<Pedido>> listar() {
        return ResponseEntity.ok(fachada.listarTodos());
    }
}
