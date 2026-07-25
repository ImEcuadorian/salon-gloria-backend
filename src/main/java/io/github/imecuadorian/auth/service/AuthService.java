package io.github.imecuadorian.auth.service;

import io.github.imecuadorian.auth.dto.LoginRequest;
import io.github.imecuadorian.auth.dto.LoginResponse;
import io.github.imecuadorian.auth.security.JwtService;
import io.github.imecuadorian.usuario.entity.Usuario;
import io.github.imecuadorian.usuario.repository.UsuarioRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UsuarioRepository usuarioRepository,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        request.username(), request.password()));

        Usuario usuario = usuarioRepository.findByUsernameAndActivoTrue(request.username())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        return new LoginResponse(
                jwtService.generarToken(usuario),
                "Bearer",
                usuario.getUsername(),
                usuario.getRol().name()
        );
    }
}

