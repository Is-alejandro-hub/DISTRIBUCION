package com.distribucion.backend.service;

import com.distribucion.backend.dto.PedidoDistribucionDTO;
import com.distribucion.backend.entity.Articulo;
import com.distribucion.backend.entity.IdempotencyRequest;
import com.distribucion.backend.entity.PedidoDistribucion;
import com.distribucion.backend.exception.BadRequestException;
import com.distribucion.backend.exception.ConflictException;
import com.distribucion.backend.exception.ResourceNotFoundException;
import com.distribucion.backend.repository.ArticuloRepository;
import com.distribucion.backend.repository.IdempotencyRequestRepository;
import com.distribucion.backend.repository.PedidoDistribucionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class PedidoService {
    
    @Autowired
    private PedidoDistribucionRepository pedidoRepository;
    
    @Autowired
    private ArticuloRepository articuloRepository;

    @Autowired
    private IdempotencyRequestRepository idempotencyRequestRepository;
    
    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public PedidoDistribucionDTO createPedido(Long articuloId, PedidoDistribucionDTO pedidoDTO, String idempotencyKey) {
        articuloRepository.findById(articuloId)
            .orElseThrow(() -> new ResourceNotFoundException("Artículo no encontrado con ID: " + articuloId));

        String payloadHash = buildPayloadHash(articuloId, pedidoDTO);

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            IdempotencyRequest existing = idempotencyRequestRepository.findByRequestKey(idempotencyKey).orElse(null);
            if (existing != null) {
                if (!existing.getArticuloId().equals(articuloId) || !existing.getPayloadHash().equals(payloadHash)) {
                    throw new ConflictException("La llave de idempotencia ya fue usada con un payload distinto.");
                }
                PedidoDistribucion pedidoExistente = pedidoRepository.findById(existing.getPedidoId())
                        .orElseThrow(() -> new ResourceNotFoundException("No se encontró el pedido asociado a la llave idempotente."));
                return convertToDTO(pedidoExistente);
            }
        }

        try {
            StoredProcedureQuery query = entityManager.createNamedStoredProcedureQuery("sp_CrearPedido");
            query.setParameter("articulo_id", articuloId);
            query.setParameter("fecha_distribucion", pedidoDTO.getFechaDistribucion().toString());
            query.setParameter("tienda_destino", pedidoDTO.getTiendaDestino());
            query.setParameter("cantidad_piezas", pedidoDTO.getCantidadPiezas());
            query.setParameter("estatus", pedidoDTO.getEstatus());
            query.execute();

            Object output = query.getOutputParameterValue("nuevo_id");
            if (output == null) {
                throw new BadRequestException("No se obtuvo el ID del pedido creado desde el procedimiento almacenado.");
            }

            Long nuevoId = ((Number) output).longValue();
            PedidoDistribucion createdPedido = pedidoRepository.findById(nuevoId)
                    .orElseThrow(() -> new ResourceNotFoundException("Pedido creado no encontrado con ID: " + nuevoId));

            if (idempotencyKey != null && !idempotencyKey.isBlank()) {
                IdempotencyRequest request = new IdempotencyRequest();
                request.setRequestKey(idempotencyKey);
                request.setArticuloId(articuloId);
                request.setPayloadHash(payloadHash);
                request.setPedidoId(nuevoId);
                idempotencyRequestRepository.save(request);
            }

            return convertToDTO(createdPedido);
        } catch (Exception e) {
            if (e instanceof BadRequestException || e instanceof ConflictException || e instanceof ResourceNotFoundException) {
                throw e;
            }
            throw new BadRequestException("Error al crear pedido con procedimiento almacenado: " + e.getMessage());
        }
    }

    @Transactional
    public PedidoDistribucionDTO updatePedido(Long pedidoId, PedidoDistribucionDTO pedidoDTO) {
        PedidoDistribucion pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + pedidoId));

        if (pedidoDTO.getArticuloId() != null &&
                (pedido.getArticulo() == null || !pedidoDTO.getArticuloId().equals(pedido.getArticulo().getId()))) {
            Articulo nuevoArticulo = articuloRepository.findById(pedidoDTO.getArticuloId())
                    .orElseThrow(() -> new ResourceNotFoundException("Artículo no encontrado con ID: " + pedidoDTO.getArticuloId()));
            pedido.setArticulo(nuevoArticulo);
        }

        pedido.setFechaDistribucion(pedidoDTO.getFechaDistribucion());
        pedido.setTiendaDestino(pedidoDTO.getTiendaDestino());
        pedido.setCantidadPiezas(pedidoDTO.getCantidadPiezas());
        pedido.setEstatus(pedidoDTO.getEstatus());

        PedidoDistribucion updatedPedido = pedidoRepository.save(pedido);
        return convertToDTO(updatedPedido);
    }

    @Transactional
    public void deletePedido(Long pedidoId) {
        PedidoDistribucion pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + pedidoId));
        pedidoRepository.delete(pedido);
    }

    @Transactional
    public PedidoDistribucionDTO reassignPedido(Long pedidoId, Long nuevoArticuloId) {
        PedidoDistribucion pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + pedidoId));

        Articulo nuevoArticulo = articuloRepository.findById(nuevoArticuloId)
                .orElseThrow(() -> new ResourceNotFoundException("Artículo no encontrado con ID: " + nuevoArticuloId));

        pedido.setArticulo(nuevoArticulo);
        PedidoDistribucion reassignedPedido = pedidoRepository.save(pedido);
        return convertToDTO(reassignedPedido);
    }

    private String buildPayloadHash(Long articuloId, PedidoDistribucionDTO pedidoDTO) {
        String source = articuloId + "|" +
                pedidoDTO.getFechaDistribucion() + "|" +
                pedidoDTO.getTiendaDestino() + "|" +
                pedidoDTO.getCantidadPiezas() + "|" +
                pedidoDTO.getEstatus();

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(source.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new BadRequestException("No fue posible construir hash idempotente");
        }
    }

    private PedidoDistribucionDTO convertToDTO(PedidoDistribucion pedido) {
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