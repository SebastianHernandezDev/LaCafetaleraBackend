package com.LaCafetalera.API_REST.repositories;

import com.LaCafetalera.API_REST.models.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface IProductoRepository extends JpaRepository<Producto, Long> {

    @EntityGraph(attributePaths = "categoria")
    List<Producto> findByEliminadoFalseOrderByIdAsc();

    @EntityGraph(attributePaths = "categoria")
    Optional<Producto> findByIdAndEliminadoFalse(Long id);

    long countByCategoriaIdCategoriaAndEliminadoFalse(Long idCategoria);

    /** Bloqueo pesimista para que dos compras simultaneas no vendan el mismo stock. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id and p.eliminado = false")
    Optional<Producto> findActivoParaActualizar(@Param("id") Long id);
}
