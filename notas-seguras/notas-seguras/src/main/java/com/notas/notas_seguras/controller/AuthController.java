package com.notas.notas_seguras.controller;

import com.notas.notas_seguras.entity.User;
import com.notas.notas_seguras.repository.UserRepository;
import com.notas.notas_seguras.security.PasswordValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Endpoint de prueba
    @GetMapping("/test")
    public String test() {
        return "AuthController funciona 🚀";
    }

    // Registro de usuario con validación de contraseña
    @PostMapping("/register")
    public Object register(@RequestBody User user) {
        if (!PasswordValidator.isValid(user.getPassword())) {
            // 🚨 Contraseña inválida
            return "❌ Contraseña inválida. Debe tener al menos:\n" +
                    "- 1 mayúscula (A-Z)\n" +
                    "- 1 minúscula (a-z)\n" +
                    "- 1 número (0-9)\n" +
                    "- Mínimo 10 caracteres";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(Set.of("ROLE_USER"));
        userRepository.save(user);
        return "✅ Usuario registrado: " + user.getEmail();
    }

    // Ver perfil del usuario autenticado
    @GetMapping("/me")
    public Object me(org.springframework.security.core.Authentication authentication) {
        if (authentication == null) {
            return "No estás autenticado";
        }
        return authentication.getPrincipal();
    }
}
