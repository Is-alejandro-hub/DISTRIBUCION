package com.distribucion.backend.config;

import com.distribucion.backend.dto.PedidoDistribucionDTO;
import com.distribucion.backend.entity.Articulo;
import com.distribucion.backend.entity.Usuario;
import com.distribucion.backend.repository.ArticuloRepository;
import com.distribucion.backend.repository.UsuarioRepository;
import com.distribucion.backend.service.AuthService;
import com.distribucion.backend.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private ArticuloRepository articuloRepository;

    @Autowired
    private PedidoService pedidoService;

    @Override
    public void run(String... args) throws Exception {
        initializeDefaultUser();
        initializeSampleArticulo();
    }

    private void initializeDefaultUser() throws Exception {
        if (!usuarioRepository.existsByUsername("admin")) {
            Usuario usuario = new Usuario();
            usuario.setUsername("admin");
            usuario.setPassword("Admin123!");
            usuario.setEmail("admin@distribucion.local");
            authService.register(usuario);
            System.out.println("Usuario inicial 'admin' creado con contraseña 'Admin123!'");
        }
    }

    private void initializeSampleArticulo() {
        if (articuloRepository.count() == 0) {
            Articulo articulo = new Articulo("SKU-001", "Artículo de ejemplo", "General");
            Articulo saved = articuloRepository.save(articulo);

            PedidoDistribucionDTO pedidoDTO = new PedidoDistribucionDTO();
            pedidoDTO.setFechaDistribucion(LocalDate.now().plusDays(1));
            pedidoDTO.setTiendaDestino("Tienda Central");
            pedidoDTO.setCantidadPiezas(15);
            pedidoDTO.setEstatus("PENDIENTE");
            pedidoService.createPedido(saved.getId(), pedidoDTO, null);

            System.out.println("Artículo de ejemplo creado con un pedido inicial.");
        }
    }
}
