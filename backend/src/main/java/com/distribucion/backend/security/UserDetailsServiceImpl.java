package com.distribucion.backend.security;

import com.distribucion.backend.entity.Usuario;
import com.distribucion.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.ArrayList;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private AESEncryptionUtil aesEncryptionUtil;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        try {
            String decryptedPassword = aesEncryptionUtil.decrypt(usuario.getPassword());
            return new User(usuario.getUsername(), decryptedPassword, new ArrayList<>());
        } catch (Exception e) {
            throw new RuntimeException("Error al desencriptar la contraseña: " + e.getMessage());
        }
    }
}