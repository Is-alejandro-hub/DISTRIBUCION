package com.distribucion.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "\"PedidosDistribucion\"")
@NamedStoredProcedureQuery(
    name = "sp_CrearPedido",
    procedureName = "sp_CrearPedido",
    parameters = {
        @StoredProcedureParameter(name = "articulo_id", mode = ParameterMode.IN, type = Long.class),
        @StoredProcedureParameter(name = "fecha_distribucion", mode = ParameterMode.IN, type = String.class),
        @StoredProcedureParameter(name = "tienda_destino", mode = ParameterMode.IN, type = String.class),
        @StoredProcedureParameter(name = "cantidad_piezas", mode = ParameterMode.IN, type = Integer.class),
        @StoredProcedureParameter(name = "estatus", mode = ParameterMode.IN, type = String.class),
        @StoredProcedureParameter(name = "nuevo_id", mode = ParameterMode.OUT, type = Long.class)
    }
)
public class PedidoDistribucion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "articulo_id", nullable = false)
    private Articulo articulo;
    
    @Column(name = "fecha_distribucion", nullable = false)
    private LocalDate fechaDistribucion;
    
    @Column(name = "tienda_destino", nullable = false, length = 100)
    private String tiendaDestino;
    
    @Column(name = "cantidad_piezas", nullable = false)
    private Integer cantidadPiezas;
    
    @Column(nullable = false, length = 50)
    private String estatus;
    
    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;
    
    public PedidoDistribucion() {
    }
    
    public PedidoDistribucion(LocalDate fechaDistribucion, String tiendaDestino, Integer cantidadPiezas, String estatus) {
        this.fechaDistribucion = fechaDistribucion;
        this.tiendaDestino = tiendaDestino;
        this.cantidadPiezas = cantidadPiezas;
        this.estatus = estatus;
    }
    
    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        if (estatus == null) {
            estatus = "PENDIENTE";
        }
    }
    
    // Getters y Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Articulo getArticulo() {
        return articulo;
    }
    
    public void setArticulo(Articulo articulo) {
        this.articulo = articulo;
    }
    
    public LocalDate getFechaDistribucion() {
        return fechaDistribucion;
    }
    
    public void setFechaDistribucion(LocalDate fechaDistribucion) {
        this.fechaDistribucion = fechaDistribucion;
    }
    
    public String getTiendaDestino() {
        return tiendaDestino;
    }
    
    public void setTiendaDestino(String tiendaDestino) {
        this.tiendaDestino = tiendaDestino;
    }
    
    public Integer getCantidadPiezas() {
        return cantidadPiezas;
    }
    
    public void setCantidadPiezas(Integer cantidadPiezas) {
        this.cantidadPiezas = cantidadPiezas;
    }
    
    public String getEstatus() {
        return estatus;
    }
    
    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}