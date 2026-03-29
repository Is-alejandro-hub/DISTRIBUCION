package com.distribucion.backend.service;

import com.distribucion.backend.dto.LoginRequestDTO;
import com.distribucion.backend.dto.JwtResponseDTO;
import com.distribucion.backend.entity.Usuario;
import com.distribucion.backend.exception.ConflictException;
import com.distribucion.backend.exception.UnauthorizedException;
import com.distribucion.backend.repository.UsuarioRepository;
import com.distribucion.backend.security.AESEncryptionUtil;
import com.distribucion.backend.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired
    private JwtTokenProvider tokenProvider;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private AESEncryptionUtil aesEncryptionUtil;

    public JwtResponseDTO login(LoginRequestDTO loginRequest) {
        Usuario usuario = usuarioRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new UnauthorizedException("Usuario o contraseña inválidos"));

        try {
            String decryptedPassword = aesEncryptionUtil.decrypt(usuario.getPassword());
            if (!decryptedPassword.equals(loginRequest.getPassword())) {
                throw new UnauthorizedException("Usuario o contraseña inválidos");
            }
        } catch (UnauthorizedException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new UnauthorizedException("No fue posible validar credenciales");
        }

        String jwt = tokenProvider.generateTokenByUsername(usuario.getUsername());
        return new JwtResponseDTO(jwt, loginRequest.getUsername());
    }

    @Transactional
    public Usuario register(Usuario usuario) throws Exception {
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new ConflictException("El username ya está en uso");
        }

        String encryptedPassword = aesEncryptionUtil.encrypt(usuario.getPassword());
        usuario.setPassword(encryptedPassword);

        return usuarioRepository.save(usuario);
    }
}