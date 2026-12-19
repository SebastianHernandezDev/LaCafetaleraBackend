package com.LaCafetalera.API_REST.repositories;

import com.LaCafetalera.API_REST.models.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ICategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findFirstByNombreIgnoreCase(String nombre);
}
