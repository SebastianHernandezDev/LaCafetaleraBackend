package com.LaCafetalera.API_REST.models;

import jakarta.persistence.*;
import org.hibernate.Length;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idProducto", nullable = false)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idCategoria")
    private Categoria categoria;

    @Column(nullable = false)
    private Long precioUnitario;

    @Column(nullable = false)
    private int stock;

    /** Length.LONG32 se traduce a LONGTEXT en MySQL y TEXT en PostgreSQL. */
    @Column(length = Length.LONG32)
    private String descripcion;

    /** URL o imagen en base64 (data URL). */
    @Column(length = Length.LONG32)
    private String imagen;

    /**
     * Borrado logico: un producto con pedidos asociados no puede eliminarse fisicamente
     * sin romper el historial. El valor por defecto (false) es seguro para tablas existentes.
     */
    @Column(nullable = false)
    private boolean eliminado = false;

    @OneToMany(mappedBy = "producto")
    private List<DetallePedido> detallePedidoList = new ArrayList<>();

    public Producto() {
    }

    public Producto(String nombre, Long precioUnitario, int stock, String descripcion, String imagen, Categoria categoria) {
        this.nombre = nombre;
        this.precioUnitario = precioUnitario;
        this.stock = stock;
        this.descripcion = descripcion;
        this.imagen = imagen;
        this.categoria = categoria;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public Long getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(Long precioUnitario) { this.precioUnitario = precioUnitario; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }

    public boolean isEliminado() { return eliminado; }
    public void setEliminado(boolean eliminado) { this.eliminado = eliminado; }
}
