package com.distribucion.backend.service;

import com.distribucion.backend.dto.ArticuloDTO;
import com.distribucion.backend.dto.PedidoDistribucionDTO;
import com.distribucion.backend.entity.Articulo;
import com.distribucion.backend.entity.PedidoDistribucion;
import com.distribucion.backend.exception.BadRequestException;
import com.distribucion.backend.exception.ConflictException;
import com.distribucion.backend.exception.ResourceNotFoundException;
import com.distribucion.backend.repository.ArticuloRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ArticuloService {
    
    @Autowired
    private ArticuloRepository articuloRepository;
    
    public List<ArticuloDTO> findAll() {
        return articuloRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public ArticuloDTO findById(@NonNull Long id) {
        Optional<Articulo> articuloOpt = articuloRepository.findByIdWithPedidos(id);
        Articulo articulo = articuloOpt.orElseThrow(() -> new ResourceNotFoundException("Artículo no encontrado con ID: " + id));
        return convertToDTOWithPedidos(articulo);
    }
    
    @Transactional
    public ArticuloDTO create(ArticuloDTO articuloDTO) {
        if (articuloDTO == null) {
            throw new BadRequestException("Los datos del artículo no pueden ser nulos");
        }

        if (articuloRepository.existsBySku(articuloDTO.getSku())) {
            throw new ConflictException("Ya existe un artículo con el SKU: " + articuloDTO.getSku());
        }
        
        Articulo articulo = new Articulo();
        articulo.setSku(articuloDTO.getSku());
        articulo.setDescripcion(articuloDTO.getDescripcion());
        articulo.setFamilia(articuloDTO.getFamilia());
        
        Articulo savedArticulo = articuloRepository.save(articulo);
        return convertToDTO(savedArticulo);
    }
    
    @Transactional
    public ArticuloDTO update(@NonNull Long id, ArticuloDTO articuloDTO) {
        if (articuloDTO == null) {
            throw new BadRequestException("Los datos del artículo no pueden ser nulos");
        }

        Optional<Articulo> articuloOpt = articuloRepository.findById(id);
        Articulo articulo = articuloOpt.orElseThrow(() -> new ResourceNotFoundException("Artículo no encontrado con ID: " + id));

        if (!articulo.getSku().equals(articuloDTO.getSku()) && 
            articuloRepository.existsBySku(articuloDTO.getSku())) {
            throw new ConflictException("Ya existe un artículo con el SKU: " + articuloDTO.getSku());
        }
        
        articulo.setSku(articuloDTO.getSku());
        articulo.setDescripcion(articuloDTO.getDescripcion());
        articulo.setFamilia(articuloDTO.getFamilia());
        
        Articulo updatedArticulo = articuloRepository.save(articulo);
        return convertToDTO(updatedArticulo);
    }
    
    @Transactional
    public void delete(@NonNull Long id) {
        Articulo articulo = articuloRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Artículo no encontrado con ID: " + id));
        if (articulo != null) {
            articuloRepository.delete(articulo);
        }
    }
    
    private ArticuloDTO convertToDTO(Articulo articulo) {
        if (articulo == null) {
            return null;
        }
        ArticuloDTO dto = new ArticuloDTO();
        dto.setId(articulo.getId());
        dto.setSku(articulo.getSku());
        dto.setDescripcion(articulo.getDescripcion());
        dto.setFamilia(articulo.getFamilia());
        dto.setFechaCreacion(articulo.getFechaCreacion());
        return dto;
    }
    
    private ArticuloDTO convertToDTOWithPedidos(Articulo articulo) {
        if (articulo == null) {
            return null;
        }
        ArticuloDTO dto = convertToDTO(articulo);
        if (articulo.getPedidos() != null) {
            List<PedidoDistribucionDTO> pedidosDTO = articulo.getPedidos().stream()
                    .map(this::convertPedidoToDTO)
                    .collect(Collectors.toList());
            dto.setPedidos(pedidosDTO);
        }
        return dto;
    }
    
    private PedidoDistribucionDTO convertPedidoToDTO(PedidoDistribucion pedido) {
        if (pedido == null) {
            return null;
        }
        PedidoDistribucionDTO dto = new PedidoDistribucionDTO();
        dto.setId(pedido.getId());
        if (pedido.getArticulo() != null) {
            dto.setArticuloId(pedido.getArticulo().getId());
            dto.setArticuloSku(pedido.getArticulo().getSku());
            dto.setArticuloDescripcion(pedido.getArticulo().getDescripcion());
        }
        dto.setFechaDistribucion(pedido.getFechaDistribucion());
        dto.setTiendaDestino(pedido.getTiendaDestino());
        dto.setCantidadPiezas(pedido.getCantidadPiezas());
        dto.setEstatus(pedido.getEstatus());
        dto.setFechaCreacion(pedido.getFechaCreacion());
        return dto;
    }
}