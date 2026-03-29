package com.distribucion.backend.controller;

import com.distribucion.backend.dto.LoginRequestDTO;
import com.distribucion.backend.dto.JwtResponseDTO;
import com.distribucion.backend.entity.Usuario;
import com.distribucion.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ResponseEntity<JwtResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        JwtResponseDTO response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody Usuario usuario) throws Exception {
        Usuario nuevoUsuario = authService.register(usuario);
        return ResponseEntity.ok("Usuario registrado exitosamente: " + nuevoUsuario.getUsername());
    }
}