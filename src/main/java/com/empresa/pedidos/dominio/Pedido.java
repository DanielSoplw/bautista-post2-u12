package com.empresa.pedidos.dominio;

import jakarta.persistence.*;

/**
 * Entidad principal del dominio que representa un pedido.
 */
@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String cliente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPedido tipo;

    @Column(nullable = false)
    private Double subtotal;

    private Double costo;

    @Enumerated(EnumType.STRING)
    private EstadoPedido estado;

    public Pedido() {
        this.estado = EstadoPedido.PENDIENTE;
    }

    public Pedido(String cliente, TipoPedido tipo, Double subtotal) {
        this.cliente = cliente;
        this.tipo = tipo;
        this.subtotal = subtotal;
        this.estado = EstadoPedido.PENDIENTE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public TipoPedido getTipo() { return tipo; }
    public void setTipo(TipoPedido tipo) { this.tipo = tipo; }

    public Double getSubtotal() { return subtotal; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }

    public Double getCosto() { return costo; }
    public void setCosto(Double costo) { this.costo = costo; }

    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }

    @Override
    public String toString() {
        return "Pedido{id=" + id + ", cliente='" + cliente + "', tipo=" + tipo
                + ", subtotal=" + subtotal + ", costo=" + costo + ", estado=" + estado + "}";
    }
}
