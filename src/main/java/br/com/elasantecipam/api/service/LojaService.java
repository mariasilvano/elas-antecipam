package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.dto.CadastroLojaDTO;
import br.com.elasantecipam.api.dto.LojaResponseDTO;
import br.com.elasantecipam.api.model.Loja;
import br.com.elasantecipam.api.model.Usuario;
import br.com.elasantecipam.api.model.enums.Perfil;
import br.com.elasantecipam.api.repository.LojaRepository;
import br.com.elasantecipam.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LojaService {

    private final LojaRepository lojaRepository;
    private final UsuarioRepository usuarioRepository;

    public LojaService(LojaRepository lojaRepository, UsuarioRepository usuarioRepository) {
        this.lojaRepository = lojaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public LojaResponseDTO cadastrar(CadastroLojaDTO dto) {
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("E-mail já cadastrado no sistema.");
        }
        if (lojaRepository.existsByCnpj(dto.cnpj())) {
            throw new IllegalArgumentException("CNPJ já cadastrado.");
        }
        if (lojaRepository.existsByConta(dto.conta())) {
            throw new IllegalArgumentException("Número de conta já está em uso.");
        }

        Usuario usuario = Usuario.builder()
                .nome(dto.nomeUsuario())
                .email(dto.email())
                .dataNascimento(dto.dataNascimento())
                .perfil(Perfil.LOJISTA)
                .senha(dto.senha())
                .build();

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Loja loja = Loja.builder()
                .usuario(usuarioSalvo)
                .nome(dto.nomeLoja())
                .cnpj(dto.cnpj())
                .conta(dto.conta())
                .saldo(BigDecimal.ZERO)
                .build();

        return new LojaResponseDTO(lojaRepository.save(loja));
    }

    public Loja buscarEntidadePorId(Long id) {
        return lojaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loja não encontrada."));
    }

    public LojaResponseDTO buscarPorId(Long id) {
        return new LojaResponseDTO(buscarEntidadePorId(id));
    }

    public List<LojaResponseDTO> listarTodas() {
        return lojaRepository.findAll().stream()
                .map(LojaResponseDTO::new)
                .toList();
    }
}
