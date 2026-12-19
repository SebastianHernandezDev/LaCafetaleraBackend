package com.LaCafetalera.API_REST.services;

import com.LaCafetalera.API_REST.DTO.ProductoRequest;
import com.LaCafetalera.API_REST.DTO.ProductoResponse;
import com.LaCafetalera.API_REST.exceptions.ResourceNotFoundException;
import com.LaCafetalera.API_REST.models.Categoria;
import com.LaCafetalera.API_REST.models.Producto;
import com.LaCafetalera.API_REST.repositories.ICategoriaRepository;
import com.LaCafetalera.API_REST.repositories.IDetallePedidoRepository;
import com.LaCafetalera.API_REST.repositories.IProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductoService implements IProductoService {

    private final IProductoRepository productoRepository;
    private final ICategoriaRepository categoriaRepository;
    private final IDetallePedidoRepository detallePedidoRepository;

    public ProductoService(IProductoRepository productoRepository,
                           ICategoriaRepository categoriaRepository,
                           IDetallePedidoRepository detallePedidoRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.detallePedidoRepository = detallePedidoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> getAll() {
        return productoRepository.findByEliminadoFalseOrderByIdAsc().stream()
                .map(ProductoResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse getById(Long id) {
        return ProductoResponse.from(find(id));
    }

    @Override
    public ProductoResponse create(ProductoRequest request) {
        Producto producto = new Producto();
        apply(producto, request);
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Override
    public ProductoResponse update(Long id, ProductoRequest request) {
        Producto producto = find(id);
        apply(producto, request);
        return ProductoResponse.from(producto);
    }

    /**
     * Si el producto ya fue vendido se aplica borrado logico para conservar el historial de pedidos;
     * en caso contrario se elimina fisicamente.
     */
    @Override
    public void deleteById(Long id) {
        Producto producto = find(id);
        if (detallePedidoRepository.existsByProductoId(id)) {
            producto.setEliminado(true);
            producto.setStock(0);
        } else {
            productoRepository.delete(producto);
        }
    }

    private void apply(Producto producto, ProductoRequest request) {
        Categoria categoria = categoriaRepository.findById(request.idCategoria())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada con id " + request.idCategoria()));
        producto.setNombre(request.nombre().trim());
        producto.setCategoria(categoria);
        producto.setPrecioUnitario(request.precioUnitario());
        producto.setStock(request.stock());
        producto.setDescripcion(request.descripcion() == null ? null : request.descripcion().trim());
        producto.setImagen(request.imagen());
    }

    private Producto find(Long id) {
        return productoRepository.findByIdAndEliminadoFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id " + id));
    }
}
