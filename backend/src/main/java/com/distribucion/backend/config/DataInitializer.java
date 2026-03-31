package com.distribucion.backend.config;

import com.distribucion.backend.dto.PedidoDistribucionDTO;
import com.distribucion.backend.entity.Articulo;
import com.distribucion.backend.entity.Usuario;
import com.distribucion.backend.repository.ArticuloRepository;
import com.distribucion.backend.repository.UsuarioRepository;
import com.distribucion.backend.security.AESEncryptionUtil;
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

    @Autowired
    private AESEncryptionUtil aesEncryptionUtil;

    @Override
    public void run(String... args) throws Exception {
        initializeDefaultUser();
        initializeSampleArticulo();
    }

    private void initializeDefaultUser() throws Exception {
        Usuario admin = usuarioRepository.findByUsername("admin").orElse(null);

        if (admin == null) {
            Usuario usuario = new Usuario();
            usuario.setUsername("admin");
            usuario.setPassword("Admin123!");
            usuario.setEmail("admin@distribucion.local");
            authService.register(usuario);
            System.out.println("Usuario inicial 'admin' creado con contraseña 'Admin123!'");
            return;
        }

        boolean shouldResetPassword = false;
        try {
            String decryptedPassword = aesEncryptionUtil.decrypt(admin.getPassword());
            shouldResetPassword = !"Admin123!".equals(decryptedPassword);
        } catch (Exception ex) {
            // If old password cannot be decrypted with current AES key, re-seed default credentials.
            shouldResetPassword = true;
        }

        if (shouldResetPassword) {
            admin.setPassword(aesEncryptionUtil.encrypt("Admin123!"));
            if (admin.getEmail() == null || admin.getEmail().isBlank()) {
                admin.setEmail("admin@distribucion.local");
            }
            usuarioRepository.save(admin);
            System.out.println("Usuario 'admin' actualizado con contraseña 'Admin123!' usando la clave AES actual.");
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
