package com.distribucion.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "\"Articulos\"")
public class Articulo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 50)
    private String sku;
    
    @Column(nullable = false, length = 255)
    private String descripcion;
    
    @Column(nullable = false, length = 100)
    private String familia;
    
    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;
    
    @OneToMany(mappedBy = "articulo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoDistribucion> pedidos = new ArrayList<>();
    
    public Articulo() {
    }
    
    public Articulo(String sku, String descripcion, String familia) {
        this.sku = sku;
        this.descripcion = descripcion;
        this.familia = familia;
    }
    
    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
    }
    
    // Métodos helper para mantener consistencia
    public void addPedido(PedidoDistribucion pedido) {
        pedidos.add(pedido);
        pedido.setArticulo(this);
    }
    
    public void removePedido(PedidoDistribucion pedido) {
        pedidos.remove(pedido);
        pedido.setArticulo(null);
    }
    
    // Getters y Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getSku() {
        return sku;
    }
    
    public void setSku(String sku) {
        this.sku = sku;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getFamilia() {
        return familia;
    }
    
    public void setFamilia(String familia) {
        this.familia = familia;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    public List<PedidoDistribucion> getPedidos() {
        return pedidos;
    }
    
    public void setPedidos(List<PedidoDistribucion> pedidos) {
        this.pedidos = pedidos;
    }
}