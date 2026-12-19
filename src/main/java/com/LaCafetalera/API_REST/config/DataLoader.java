package com.LaCafetalera.API_REST.config;

import com.LaCafetalera.API_REST.models.Categoria;
import com.LaCafetalera.API_REST.models.Producto;
import com.LaCafetalera.API_REST.models.Rol;
import com.LaCafetalera.API_REST.models.Usuario;
import com.LaCafetalera.API_REST.repositories.ICategoriaRepository;
import com.LaCafetalera.API_REST.repositories.IProductoRepository;
import com.LaCafetalera.API_REST.repositories.IUsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga los datos minimos para que la aplicacion sea usable desde el primer arranque:
 * cuenta administradora, cuenta cliente de demostracion, categorias y catalogo inicial.
 * Las credenciales provienen de variables de entorno (ver application.properties).
 * Es idempotente: solo inserta lo que no existe.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);
    private static final String IMG = "/frontend/pages/catalogo/assets/img/";

    private final IUsuarioRepository usuarioRepository;
    private final ICategoriaRepository categoriaRepository;
    private final IProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin-email}")
    private String adminEmail;
    @Value("${app.seed.admin-password}")
    private String adminPassword;
    @Value("${app.seed.demo-user-email}")
    private String demoEmail;
    @Value("${app.seed.demo-user-password}")
    private String demoPassword;

    public DataLoader(IUsuarioRepository usuarioRepository,
                      ICategoriaRepository categoriaRepository,
                      IProductoRepository productoRepository,
                      PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUsuario(adminEmail, adminPassword, "Admin", "Cafetalera", Rol.ADMIN);
        seedUsuario(demoEmail, demoPassword, "Cliente", "Demo", Rol.CLIENTE);

        if (productoRepository.count() == 0) {
            seedCatalogo();
        }
    }

    private void seedUsuario(String email, String password, String nombre, String apellido, Rol rol) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return;
        }
        String normalizado = email.trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(normalizado).orElse(null);
        if (usuario == null) {
            usuario = new Usuario(nombre, apellido, "3000000000", normalizado, passwordEncoder.encode(password));
            usuario.setRol(rol);
            usuarioRepository.save(usuario);
            log.info("Usuario {} creado con rol {}", normalizado, rol);
        } else if (usuario.getRol() != rol) {
            // Migra cuentas creadas antes de que existiera la columna rol.
            usuario.setRol(rol);
            log.info("Rol de {} actualizado a {}", normalizado, rol);
        }
    }

    private void seedCatalogo() {
        Categoria granos = categoriaRepository.save(new Categoria("Cafe en grano"));
        Categoria molido = categoriaRepository.save(new Categoria("Cafe molido"));
        Categoria metodos = categoriaRepository.save(new Categoria("Metodos de preparacion"));

        producto("Cafe Premium Arboleda", 24990, 40, IMG + "1.png", granos,
                "Intenso y aromatico, perfecto para los amantes del cafe fuerte. Notas de chocolate negro y nueces.");
        producto("Cafe Americano Organico", 18500, 35, IMG + "2.png", molido,
                "Equilibrio perfecto entre cuerpo y dulzor, cultivado por familias campesinas colombianas.");
        producto("Filtro Chemex", 16750, 20, IMG + "3.png", metodos,
                "Filtros de papel para Chemex que resaltan la claridad y las notas frutales del cafe de origen.");
        producto("Prensa Francesa", 22000, 15, IMG + "4.png", metodos,
                "Prensa de vidrio y acero para una taza con cuerpo completo y aceites naturales del grano.");
        producto("Filtro de Cafe", 20250, 25, IMG + "5.png", metodos,
                "Filtro reutilizable de extraccion lenta, ideal para metodos de goteo.");
        producto("Cafe de Origen Tostion Media", 26500, 30, IMG + "6.png", granos,
                "Presentacion de 250 g en grano. Tostion media con notas de panela, caramelo y acidez balanceada.");
        producto("Cafe Especial Huila", 31000, 25, IMG + "7.png", granos,
                "Cafe de altura del sur del Huila. Perfil floral, acidez brillante y final prolongado.");
        producto("Blend de la Casa", 21900, 40, IMG + "8.jpeg", molido,
                "Mezcla de la casa molida para cafetera de goteo. Suave, dulce y facil de preparar todos los dias.");
        producto("Cafe Molido Tradicional", 15900, 50, IMG + "9.jpeg", molido,
                "Molienda media para greca o filtro. El sabor de la finca en la mesa de cada hogar.");
        producto("Cafe Intenso Tostion Oscura", 23500, 30, IMG + "10.jpeg", molido,
                "Tostion oscura con cuerpo alto y notas de cacao. Ideal para espresso y bebidas con leche.");

        log.info("Catalogo inicial cargado: {} productos", productoRepository.count());
    }

    private void producto(String nombre, long precio, int stock, String imagen, Categoria categoria, String descripcion) {
        productoRepository.save(new Producto(nombre, precio, stock, descripcion, imagen, categoria));
    }
}
