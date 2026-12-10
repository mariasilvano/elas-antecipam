package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.dto.LoginRequestDTO;
import br.com.elasantecipam.api.dto.LoginResponseDTO;
import br.com.elasantecipam.api.exception.CredenciaisInvalidasException;
import br.com.elasantecipam.api.model.Loja;
import br.com.elasantecipam.api.model.Usuario;
import br.com.elasantecipam.api.repository.LojaRepository;
import br.com.elasantecipam.api.repository.UsuarioRepository;
import br.com.elasantecipam.api.security.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final LojaRepository lojaRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarioRepository,
                       LojaRepository lojaRepository,
                       PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.lojaRepository = lojaRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public LoginResponseDTO login(LoginRequestDTO dto) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(dto.email().trim())
                .orElseThrow(CredenciaisInvalidasException::new);

        if (!passwordEncoder.matches(dto.senha(), usuario.getSenha())) {
            throw new CredenciaisInvalidasException();
        }

        String token = tokenService.gerarToken(usuario);
        Long lojaId = lojaRepository.findByUsuarioId(usuario.getId())
                .map(Loja::getId)
                .orElse(null);

        return new LoginResponseDTO(
                token,
                "Bearer",
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil().name(),
                lojaId
        );
    }
}
