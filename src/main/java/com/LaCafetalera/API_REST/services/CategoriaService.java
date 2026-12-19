package com.LaCafetalera.API_REST.services;

import com.LaCafetalera.API_REST.DTO.CategoriaRequest;
import com.LaCafetalera.API_REST.DTO.CategoriaResponse;
import com.LaCafetalera.API_REST.exceptions.BusinessException;
import com.LaCafetalera.API_REST.exceptions.ResourceNotFoundException;
import com.LaCafetalera.API_REST.models.Categoria;
import com.LaCafetalera.API_REST.repositories.ICategoriaRepository;
import com.LaCafetalera.API_REST.repositories.IProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoriaService implements ICategoriaService {

    private final ICategoriaRepository categoriaRepository;
    private final IProductoRepository productoRepository;

    public CategoriaService(ICategoriaRepository categoriaRepository, IProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponse> getAll() {
        return categoriaRepository.findAll(Sort.by("nombre")).stream()
                .map(CategoriaResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaResponse getById(Long id) {
        return CategoriaResponse.from(find(id));
    }

    @Override
    public CategoriaResponse create(CategoriaRequest request) {
        String nombre = request.nombre().trim();
        categoriaRepository.findFirstByNombreIgnoreCase(nombre).ifPresent(c -> {
            throw new BusinessException("Ya existe una categoria con el nombre '" + nombre + "'");
        });
        return CategoriaResponse.from(categoriaRepository.save(new Categoria(nombre)));
    }

    @Override
    public CategoriaResponse update(Long id, CategoriaRequest request) {
        Categoria categoria = find(id);
        String nombre = request.nombre().trim();
        categoriaRepository.findFirstByNombreIgnoreCase(nombre)
                .filter(otra -> !otra.getIdCategoria().equals(id))
                .ifPresent(c -> {
                    throw new BusinessException("Ya existe una categoria con el nombre '" + nombre + "'");
                });
        categoria.setNombreCategoria(nombre);
        return CategoriaResponse.from(categoria);
    }

    @Override
    public void deleteById(Long id) {
        Categoria categoria = find(id);
        if (productoRepository.countByCategoriaIdCategoriaAndEliminadoFalse(id) > 0) {
            throw new BusinessException("No se puede eliminar la categoria: tiene productos activos asociados");
        }
        // Productos dados de baja que aun referencian la categoria quedan sin categoria.
        categoria.getProductoList().forEach(p -> p.setCategoria(null));
        categoriaRepository.delete(categoria);
    }

    private Categoria find(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada con id " + id));
    }
}
