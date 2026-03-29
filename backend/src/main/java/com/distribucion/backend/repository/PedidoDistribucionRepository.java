package com.distribucion.backend.repository;

import com.distribucion.backend.entity.PedidoDistribucion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PedidoDistribucionRepository extends JpaRepository<PedidoDistribucion, Long> {
    
    List<PedidoDistribucion> findByArticuloId(Long articuloId);
}