package com.LaCafetalera.API_REST.models;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCategoria;

    @Column(nullable = false, length = 80)
    private String nombre;

    /**
     * Sin cascade: borrar una categoria nunca debe borrar productos ni pedidos historicos.
     */
    @OneToMany(mappedBy = "categoria")
    private List<Producto> productoList = new ArrayList<>();

    public Categoria() {
    }

    public Categoria(String nombre) {
        this.nombre = nombre;
    }

    public Long getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Long idCategoria) { this.idCategoria = idCategoria; }

    public String getNombreCategoria() { return nombre; }
    public void setNombreCategoria(String nombre) { this.nombre = nombre; }

    public List<Producto> getProductoList() { return productoList; }
}
