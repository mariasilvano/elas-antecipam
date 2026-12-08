package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.dto.AntecipacaoRequestDTO;
import br.com.elasantecipam.api.dto.AntecipacaoResponseDTO;
import br.com.elasantecipam.api.exception.RecursoNaoEncontradoException;
import br.com.elasantecipam.api.exception.RegraNegocioException;
import br.com.elasantecipam.api.model.Antecipacao;
import br.com.elasantecipam.api.model.Loja;
import br.com.elasantecipam.api.model.Venda;
import br.com.elasantecipam.api.model.enums.StatusVenda;
import br.com.elasantecipam.api.repository.AntecipacaoRepository;
import br.com.elasantecipam.api.repository.LojaRepository;
import br.com.elasantecipam.api.repository.VendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AntecipacaoService {

    private static final BigDecimal TAXA_ANTECIPACAO = new BigDecimal("0.03");

    // faixas de risco definidas no notebook do modelo
    private static final BigDecimal LIMITE_RISCO_MEDIO = new BigDecimal("0.30");
    private static final BigDecimal LIMITE_RISCO_ALTO = new BigDecimal("0.70");

    private final AntecipacaoRepository antecipacaoRepository;
    private final VendaRepository vendaRepository;
    private final LojaRepository lojaRepository;
    private final LojaService lojaService;
    private final AnaliseRiscoService analiseRiscoService;

    public AntecipacaoService(AntecipacaoRepository antecipacaoRepository, VendaRepository vendaRepository,
                              LojaRepository lojaRepository, LojaService lojaService,
                              AnaliseRiscoService analiseRiscoService) {
        this.antecipacaoRepository = antecipacaoRepository;
        this.vendaRepository = vendaRepository;
        this.lojaRepository = lojaRepository;
        this.lojaService = lojaService;
        this.analiseRiscoService = analiseRiscoService;
    }

    @Transactional
    public AntecipacaoResponseDTO solicitar(AntecipacaoRequestDTO dto) {
        Loja loja = lojaService.buscarEntidadePorId(dto.lojaId());
        List<Venda> vendasParaAntecipar = new ArrayList<>();
        List<Long> vendasEmAnalise = new ArrayList<>();
        List<Long> vendasRecusadas = new ArrayList<>();

        for (Long vendaId : dto.vendasIds().stream().distinct().toList()) {
            Venda venda = vendaRepository.findByIdAndLojaId(vendaId, loja.getId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Venda " + vendaId + " não encontrada para esta loja."));

            if (venda.getStatus() != StatusVenda.DISPONIVEL) {
                throw new RegraNegocioException("Venda " + vendaId + " não está disponível para antecipação.");
            }

            classificarRisco(venda);

            if (venda.getStatus() == StatusVenda.EM_ANALISE) {
                vendasEmAnalise.add(venda.getId());
            } else if (venda.getStatus() == StatusVenda.RECUSADA) {
                vendasRecusadas.add(venda.getId());
            } else {
                vendasParaAntecipar.add(venda);
            }
        }

        // nenhuma venda liberada: não cria antecipação nem mexe no saldo
        if (vendasParaAntecipar.isEmpty()) {
            return new AntecipacaoResponseDTO(null, loja.getId(), BigDecimal.ZERO,
                    BigDecimal.ZERO, BigDecimal.ZERO, LocalDateTime.now(),
                    List.of(), vendasEmAnalise, vendasRecusadas);
        }

        return new AntecipacaoResponseDTO(antecipar(loja, vendasParaAntecipar), vendasEmAnalise, vendasRecusadas);
    }

    // cria a antecipação, marca as vendas como ANTECIPADA e soma o valor líquido no saldo da loja
    @Transactional
    public Antecipacao antecipar(Loja loja, List<Venda> vendas) {
        BigDecimal valorBruto = vendas.stream()
                .map(Venda::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxa = valorBruto.multiply(TAXA_ANTECIPACAO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorLiquido = valorBruto.subtract(taxa);

        Antecipacao antecipacao = Antecipacao.builder()
                .loja(loja)
                .valorBruto(valorBruto)
                .taxa(taxa)
                .valorLiquido(valorLiquido)
                .data(LocalDateTime.now())
                .vendas(vendas)
                .build();

        Antecipacao antecipacaoSalva = antecipacaoRepository.save(antecipacao);

        for (Venda venda : vendas) {
            venda.setStatus(StatusVenda.ANTECIPADA);
            venda.setAntecipacao(antecipacaoSalva);
            vendaRepository.save(venda);
        }

        loja.setSaldo(loja.getSaldo().add(valorLiquido));
        lojaRepository.save(loja);

        return antecipacaoSalva;
    }

    private void classificarRisco(Venda venda) {
        BigDecimal probabilidade = analiseRiscoService.calcularProbabilidadeFraude(venda);
        venda.setProbabilidadeFraude(probabilidade);

        if (probabilidade.compareTo(LIMITE_RISCO_ALTO) >= 0) {
            venda.setStatus(StatusVenda.RECUSADA);
            venda.setMotivo("Recusada automaticamente por alto risco de fraude.");
        } else if (probabilidade.compareTo(LIMITE_RISCO_MEDIO) >= 0) {
            venda.setStatus(StatusVenda.EM_ANALISE);
            venda.setMotivo("Encaminhada para análise manual devido a risco moderado.");
        } else {
            venda.setMotivo("Venda aprovada pela análise de risco.");
        }
    }

    @Transactional(readOnly = true)
    public List<AntecipacaoResponseDTO> listarPorLoja(Long lojaId) {
        return antecipacaoRepository.findByLojaIdOrderByDataDesc(lojaId).stream()
                .map(AntecipacaoResponseDTO::new)
                .toList();
    }
}
