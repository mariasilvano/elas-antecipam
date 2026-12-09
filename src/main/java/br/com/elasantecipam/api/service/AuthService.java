package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.dto.LoginRequestDTO;
import br.com.elasantecipam.api.dto.LoginResponseDTO;
import br.com.elasantecipam.api.exception.CredenciaisInvalidasException;
import br.com.elasantecipam.api.model.Usuario;
import br.com.elasantecipam.api.repository.UsuarioRepository;
import br.com.elasantecipam.api.security.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public LoginResponseDTO login(LoginRequestDTO dto) {
        Usuario usuario = usuarioRepository.findByEmail(dto.email())
                .orElseThrow(CredenciaisInvalidasException::new);

        if (!passwordEncoder.matches(dto.senha(), usuario.getSenha())) {
            throw new CredenciaisInvalidasException();
        }

        String token = tokenService.gerarToken(usuario);
        return new LoginResponseDTO(token, "Bearer", usuario.getPerfil().name(), usuario.getNome());
    }
}