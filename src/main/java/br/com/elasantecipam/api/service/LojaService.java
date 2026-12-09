package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.dto.CadastroLojaDTO;
import br.com.elasantecipam.api.dto.LojaResponseDTO;
import br.com.elasantecipam.api.exception.RecursoNaoEncontradoException;
import br.com.elasantecipam.api.exception.CnpjDuplicadoException;
import br.com.elasantecipam.api.exception.ContaDuplicadaException;
import br.com.elasantecipam.api.exception.EmailDuplicadoException;
import br.com.elasantecipam.api.model.Loja;
import br.com.elasantecipam.api.model.Usuario;
import br.com.elasantecipam.api.model.Venda;
import br.com.elasantecipam.api.model.enums.Perfil;
import br.com.elasantecipam.api.repository.LojaRepository;
import br.com.elasantecipam.api.repository.UsuarioRepository;
import br.com.elasantecipam.api.repository.VendaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LojaService {

    private final LojaRepository lojaRepository;
    private final UsuarioRepository usuarioRepository;

    private final VendaRepository vendaRepository;

    private final PasswordEncoder passwordEncoder;

    public LojaService(LojaRepository lojaRepository, UsuarioRepository usuarioRepository,
                       VendaRepository vendaRepository, PasswordEncoder passwordEncoder) {
        this.lojaRepository = lojaRepository;
        this.usuarioRepository = usuarioRepository;
        this.vendaRepository = vendaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public LojaResponseDTO cadastrar(CadastroLojaDTO dto) {
        String emailNormalizado = dto.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new EmailDuplicadoException();
        }
        if (lojaRepository.existsByCnpj(dto.cnpj())) {
            throw new CnpjDuplicadoException();
        }
        if (lojaRepository.existsByConta(dto.conta())) {
            throw new ContaDuplicadaException();
        }

        Usuario usuario = Usuario.builder()
                .nome(dto.nomeUsuario().trim())
                .email(emailNormalizado)
                .dataNascimento(dto.dataNascimento())
                .perfil(Perfil.LOJISTA)
                .senha(passwordEncoder.encode(dto.senha()))
                .build();

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Loja loja = Loja.builder()
                .usuario(usuarioSalvo)
                .nome(dto.nomeLoja())
                .cnpj(dto.cnpj())
                .conta(dto.conta())
                .saldo(BigDecimal.ZERO)
                .build();

        Loja lojaSalva = lojaRepository.save(loja);

        // a loja nova recebe até 5 vendas que ainda não têm dono
        List<Venda> vendasLivres = vendaRepository.findTop5ByLojaIsNullOrderByIdAsc();
        vendasLivres.forEach(venda -> venda.setLoja(lojaSalva));
        vendaRepository.saveAll(vendasLivres);

        return new LojaResponseDTO(lojaSalva);
    }

    public Loja buscarEntidadePorId(Long id) {
        return lojaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Loja não encontrada."));
    }

    public LojaResponseDTO buscarPorId(Long id) {
        return new LojaResponseDTO(buscarEntidadePorId(id));
    }

    public List<LojaResponseDTO> listarTodas() {
        return lojaRepository.findAll().stream()
                .map(LojaResponseDTO::new)
                .toList();
    }

    public List<LojaResponseDTO> listarParaUsuario(Usuario usuario) {
        if (usuario != null && usuario.getPerfil() == Perfil.LOJISTA) {
            return lojaRepository.findByUsuarioId(usuario.getId())
                    .map(LojaResponseDTO::new)
                    .map(List::of)
                    .orElse(List.of());
        }
        return listarTodas();
    }

    public void validarAcessoALoja(Long lojaId, Usuario usuario) {
        if (usuario == null || usuario.getPerfil() != Perfil.LOJISTA) {
            return;
        }
        Loja loja = buscarEntidadePorId(lojaId);
        if (!loja.getUsuario().getId().equals(usuario.getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Você só pode acessar os dados da sua própria loja.");
        }
    }
}
