package com.distribucion.backend.repository;

import com.distribucion.backend.entity.Articulo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ArticuloRepository extends JpaRepository<Articulo, Long> {
    Optional<Articulo> findBySku(String sku);
    boolean existsBySku(String sku);
    
    @Query("SELECT a FROM Articulo a LEFT JOIN FETCH a.pedidos WHERE a.id = :id")
    Optional<Articulo> findByIdWithPedidos(@Param("id") Long id);
    
    List<Articulo> findByFamilia(String familia);
}