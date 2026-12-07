package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.dto.DecisaoAnalistaDTO;
import br.com.elasantecipam.api.dto.VendaRequestDTO;
import br.com.elasantecipam.api.dto.VendaResponseDTO;
import br.com.elasantecipam.api.model.Loja;
import br.com.elasantecipam.api.model.Usuario;
import br.com.elasantecipam.api.model.Venda;
import br.com.elasantecipam.api.model.enums.Perfil;
import br.com.elasantecipam.api.model.enums.StatusVenda;
import br.com.elasantecipam.api.repository.UsuarioRepository;
import br.com.elasantecipam.api.repository.VendaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final LojaService lojaService;
    private final UsuarioRepository usuarioRepository;
    private final AnaliseRiscoService analiseRiscoService;

    public VendaService(VendaRepository vendaRepository, LojaService lojaService,
                        UsuarioRepository usuarioRepository, AnaliseRiscoService analiseRiscoService) {
        this.vendaRepository = vendaRepository;
        this.lojaService = lojaService;
        this.usuarioRepository = usuarioRepository;
        this.analiseRiscoService = analiseRiscoService;
    }

    public VendaResponseDTO registrar(VendaRequestDTO dto) {
        Loja loja = lojaService.buscarEntidadePorId(dto.lojaId());

        Venda venda = Venda.builder()
                .loja(loja)
                .valor(dto.valor())
                .parcelas(dto.parcelas())
                .dataVenda(LocalDateTime.now())
                .status(StatusVenda.DISPONIVEL)
                .cartaoPresente(dto.cartaoPresente())
                .cartaoNovoNaLoja(dto.cartaoNovoNaLoja())
                .tentativasRecusadas24h(dto.tentativasRecusadas24h())
                .vendasMesmoCartao24h(dto.vendasMesmoCartao24h())
                .ticketMedioLojista(dto.ticketMedioLojista())
                .idadeCadastroLojistaDias(dto.idadeCadastroLojistaDias())
                .build();

        BigDecimal probabilidade = analiseRiscoService.calcularProbabilidadeFraude(venda);
        venda.setProbabilidadeFraude(probabilidade);

        if (probabilidade.compareTo(new BigDecimal("0.70")) >= 0) {
            venda.setStatus(StatusVenda.RECUSADA);
            venda.setMotivo("Recusada automaticamente por alto risco de fraude.");
        } else if (probabilidade.compareTo(new BigDecimal("0.35")) >= 0) {
            venda.setStatus(StatusVenda.EM_ANALISE);
            venda.setMotivo("Encaminhada para análise manual devido a risco moderado.");
        } else {
            venda.setStatus(StatusVenda.DISPONIVEL);
            venda.setMotivo("Venda aprovada e disponível para antecipação.");
        }

        return new VendaResponseDTO(vendaRepository.save(venda));
    }

    public VendaResponseDTO revisarVenda(Long vendaId, DecisaoAnalistaDTO dto) {
        Venda venda = vendaRepository.findById(vendaId)
                .orElseThrow(() -> new IllegalArgumentException("Venda não encontrada."));

        if (venda.getStatus() != StatusVenda.EM_ANALISE) {
            throw new IllegalArgumentException("Apenas vendas em análise podem ser revisadas.");
        }

        Usuario analista = usuarioRepository.findById(dto.analistaId())
                .orElseThrow(() -> new IllegalArgumentException("Analista não encontrado."));

        if (analista.getPerfil() != Perfil.ANALISTA) {
            throw new IllegalArgumentException("Apenas usuários com perfil ANALISTA podem revisar vendas.");
        }

        venda.setAnalista(analista);
        venda.setMotivo(dto.motivo());
        venda.setStatus(dto.aprovada() ? StatusVenda.DISPONIVEL : StatusVenda.RECUSADA);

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
