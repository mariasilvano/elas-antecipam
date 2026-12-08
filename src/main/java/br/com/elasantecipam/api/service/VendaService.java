package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.dto.DecisaoAnalistaDTO;
import br.com.elasantecipam.api.dto.VendaResponseDTO;
import br.com.elasantecipam.api.exception.RecursoNaoEncontradoException;
import br.com.elasantecipam.api.exception.RegraNegocioException;
import br.com.elasantecipam.api.model.Usuario;
import br.com.elasantecipam.api.model.Venda;
import br.com.elasantecipam.api.model.enums.Perfil;
import br.com.elasantecipam.api.model.enums.StatusVenda;
import br.com.elasantecipam.api.repository.UsuarioRepository;
import br.com.elasantecipam.api.repository.VendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final UsuarioRepository usuarioRepository;

    private final AntecipacaoService antecipacaoService;

    public VendaService(VendaRepository vendaRepository, UsuarioRepository usuarioRepository,
                        AntecipacaoService antecipacaoService) {
        this.vendaRepository = vendaRepository;
        this.usuarioRepository = usuarioRepository;
        this.antecipacaoService = antecipacaoService;
    }

    @Transactional
    public VendaResponseDTO revisarVenda(Long vendaId, DecisaoAnalistaDTO dto) {
        Venda venda = vendaRepository.findById(vendaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda não encontrada."));

        if (venda.getStatus() != StatusVenda.EM_ANALISE) {
            throw new RegraNegocioException("Apenas vendas em análise podem ser revisadas.");
        }

        Usuario analista = usuarioRepository.findById(dto.analistaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Analista não encontrado."));

        if (analista.getPerfil() != Perfil.ANALISTA) {
            throw new RegraNegocioException("Apenas usuários com perfil ANALISTA podem revisar vendas.");
        }

        venda.setAnalista(analista);
        venda.setMotivo(dto.motivo());

        if (dto.aprovada()) {
            antecipacaoService.antecipar(venda.getLoja(), List.of(venda));
        } else {
            venda.setStatus(StatusVenda.RECUSADA);
        }

        return new VendaResponseDTO(vendaRepository.save(venda));
    }

    public List<VendaResponseDTO> listarPorLoja(Long lojaId) {
        return vendaRepository.findByLojaIdOrderByDataVendaDesc(lojaId).stream()
                .map(VendaResponseDTO::new)
                .toList();
    }

    public List<VendaResponseDTO> listarFilaAnalise() {
        return vendaRepository.findByStatusOrderByDataVendaAsc(StatusVenda.EM_ANALISE).stream()
                .map(VendaResponseDTO::new)
                .toList();
    }
}
