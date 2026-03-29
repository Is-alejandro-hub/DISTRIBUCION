package com.distribucion.backend.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public class ArticuloDTO {
    
    private Long id;
    
    @NotBlank(message = "El SKU es obligatorio")
    @Size(min = 3, max = 50, message = "El SKU debe tener entre 3 y 50 caracteres")
    private String sku;
    
    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 5, max = 255, message = "La descripción debe tener entre 5 y 255 caracteres")
    private String descripcion;
    
    @NotBlank(message = "La familia es obligatoria")
    @Size(max = 100, message = "La familia no puede exceder 100 caracteres")
    private String familia;
    
    private LocalDateTime fechaCreacion;
    
    private List<PedidoDistribucionDTO> pedidos;
    
    
    public ArticuloDTO() {
    }
    
    
    public ArticuloDTO(Long id, String sku, String descripcion, String familia, LocalDateTime fechaCreacion) {
        this.id = id;
        this.sku = sku;
        this.descripcion = descripcion;
        this.familia = familia;
        this.fechaCreacion = fechaCreacion;
    }
    
    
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
    
    public List<PedidoDistribucionDTO> getPedidos() {
        return pedidos;
    }
    
    public void setPedidos(List<PedidoDistribucionDTO> pedidos) {
        this.pedidos = pedidos;
    }
}