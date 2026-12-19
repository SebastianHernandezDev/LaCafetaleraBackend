package com.LaCafetalera.API_REST.services;

import com.LaCafetalera.API_REST.DTO.ItemPedidoRequest;
import com.LaCafetalera.API_REST.DTO.PedidoRequest;
import com.LaCafetalera.API_REST.DTO.PedidoResponse;
import com.LaCafetalera.API_REST.exceptions.BusinessException;
import com.LaCafetalera.API_REST.exceptions.ResourceNotFoundException;
import com.LaCafetalera.API_REST.models.DetallePedido;
import com.LaCafetalera.API_REST.models.Pedido;
import com.LaCafetalera.API_REST.models.Producto;
import com.LaCafetalera.API_REST.models.Usuario;
import com.LaCafetalera.API_REST.repositories.IPedidoRepository;
import com.LaCafetalera.API_REST.repositories.IProductoRepository;
import com.LaCafetalera.API_REST.repositories.IUsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class PedidoService implements IPedidoService {

    private final IPedidoRepository pedidoRepository;
    private final IProductoRepository productoRepository;
    private final IUsuarioRepository usuarioRepository;

    public PedidoService(IPedidoRepository pedidoRepository,
                         IProductoRepository productoRepository,
                         IUsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Crea el pedido completo en una sola transaccion: valida existencia y stock de cada producto,
     * descuenta inventario y calcula subtotales y total en el servidor con el precio vigente.
     * Si cualquier linea falla, no se persiste nada.
     */
    @Override
    public PedidoResponse create(String emailCliente, PedidoRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailCliente)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        // Agrupa lineas repetidas del mismo producto.
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (ItemPedidoRequest item : request.items()) {
            cantidades.merge(item.idProducto(), item.cantidad(), Integer::sum);
        }

        Pedido pedido = new Pedido(usuario);
        cantidades.forEach((idProducto, cantidad) -> {
            Producto producto = productoRepository.findActivoParaActualizar(idProducto)
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id " + idProducto));
            if (producto.getStock() < cantidad) {
                throw new BusinessException("Stock insuficiente para '" + producto.getNombre()
                        + "'. Disponible: " + producto.getStock());
            }
            producto.setStock(producto.getStock() - cantidad);
            pedido.agregarDetalle(new DetallePedido(producto, cantidad));
        });

        return PedidoResponse.from(pedidoRepository.save(pedido));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> getByCliente(String emailCliente) {
        return pedidoRepository.findByUsuarioEmailOrderByFechaPedidoDesc(emailCliente).stream()
                .map(PedidoResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> getAll() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc().stream()
                .map(PedidoResponse::from)
                .toList();
    }

    /**
     * Un cliente solo puede consultar sus propios pedidos. Para pedidos ajenos se responde 404
     * (y no 403) para no revelar la existencia de identificadores de otros usuarios.
     */
    @Override
    @Transactional(readOnly = true)
    public PedidoResponse getById(Long id, String emailSolicitante, boolean esAdmin) {
        Pedido pedido = pedidoRepository.findWithDetallesById(id)
                .filter(p -> esAdmin || p.getUsuario().getEmail().equalsIgnoreCase(emailSolicitante))
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con id " + id));
        return PedidoResponse.from(pedido);
    }

    /** Cancela un pedido y devuelve las unidades al inventario. */
    @Override
    public void deleteById(Long id) {
        Pedido pedido = pedidoRepository.findWithDetallesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con id " + id));
        for (DetallePedido detalle : pedido.getDetallePedidoList()) {
            Producto producto = detalle.getProducto();
            if (producto != null && !producto.isEliminado()) {
                producto.setStock(producto.getStock() + detalle.getCantidad());
            }
        }
        pedidoRepository.delete(pedido);
    }
}
