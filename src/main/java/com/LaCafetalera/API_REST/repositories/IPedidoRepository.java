package com.LaCafetalera.API_REST.repositories;

import com.LaCafetalera.API_REST.models.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IPedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"usuario", "detallePedidoList", "detallePedidoList.producto"})
    List<Pedido> findAllByOrderByFechaPedidoDesc();

    @EntityGraph(attributePaths = {"usuario", "detallePedidoList", "detallePedidoList.producto"})
    List<Pedido> findByUsuarioEmailOrderByFechaPedidoDesc(String email);

    @EntityGraph(attributePaths = {"usuario", "detallePedidoList", "detallePedidoList.producto"})
    Optional<Pedido> findWithDetallesById(Long id);
}
