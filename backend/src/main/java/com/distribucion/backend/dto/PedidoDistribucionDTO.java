package com.distribucion.backend.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class PedidoDistribucionDTO {
    
    private Long id;
    
    private Long articuloId;
    private String articuloSku;
    private String articuloDescripcion;
    
    @NotNull(message = "La fecha de distribución es obligatoria")
    @FutureOrPresent(message = "La fecha de distribución no puede ser anterior a hoy")
    private LocalDate fechaDistribucion;
    
    @NotBlank(message = "La tienda destino es obligatoria")
    @Size(max = 100, message = "La tienda destino no puede exceder 100 caracteres")
    private String tiendaDestino;
    
    @NotNull(message = "La cantidad de piezas es obligatoria")
    @Min(value = 1, message = "La cantidad de piezas debe ser mayor a 0")
    @Max(value = 999999, message = "La cantidad de piezas no puede exceder 999999")
    private Integer cantidadPiezas;
    
    @NotBlank(message = "El estatus es obligatorio")
    @Pattern(regexp = "PENDIENTE|EN_PROCESO|COMPLETADO|CANCELADO", 
             message = "Estatus inválido. Valores permitidos: PENDIENTE, EN_PROCESO, COMPLETADO, CANCELADO")
    private String estatus;
    
    private LocalDateTime fechaCreacion;
    
  
    public PedidoDistribucionDTO() {
    }
    
  
    public PedidoDistribucionDTO(LocalDate fechaDistribucion, String tiendaDestino, Integer cantidadPiezas, String estatus) {
        this.fechaDistribucion = fechaDistribucion;
        this.tiendaDestino = tiendaDestino;
        this.cantidadPiezas = cantidadPiezas;
        this.estatus = estatus;
    }
    
    // Getters y Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getArticuloId() {
        return articuloId;
    }
    
    public void setArticuloId(Long articuloId) {
        this.articuloId = articuloId;
    }
    
    public String getArticuloSku() {
        return articuloSku;
    }
    
    public void setArticuloSku(String articuloSku) {
        this.articuloSku = articuloSku;
    }
    
    public String getArticuloDescripcion() {
        return articuloDescripcion;
    }
    
    public void setArticuloDescripcion(String articuloDescripcion) {
        this.articuloDescripcion = articuloDescripcion;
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