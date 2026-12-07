package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.dto.AntecipacaoRequestDTO;
import br.com.elasantecipam.api.dto.AntecipacaoResponseDTO;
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

    private final AntecipacaoRepository antecipacaoRepository;
    private final VendaRepository vendaRepository;
    private final LojaRepository lojaRepository;
    private final LojaService lojaService;

    public AntecipacaoService(AntecipacaoRepository antecipacaoRepository, VendaRepository vendaRepository,
                              LojaRepository lojaRepository, LojaService lojaService) {
        this.antecipacaoRepository = antecipacaoRepository;
        this.vendaRepository = vendaRepository;
        this.lojaRepository = lojaRepository;
        this.lojaService = lojaService;
    }

    @Transactional
    public AntecipacaoResponseDTO solicitar(AntecipacaoRequestDTO dto) {
        Loja loja = lojaService.buscarEntidadePorId(dto.lojaId());
        List<Venda> vendasParaAntecipar = new ArrayList<>();
        BigDecimal valorBruto = BigDecimal.ZERO;

        for (Long vendaId : dto.vendasIds()) {
            Venda venda = vendaRepository.findByIdAndLojaId(vendaId, loja.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Venda " + vendaId + " não encontrada para esta loja."));

            if (venda.getStatus() != StatusVenda.DISPONIVEL) {
                throw new IllegalArgumentException("Venda " + vendaId + " não está disponível para antecipação.");
            }

            vendasParaAntecipar.add(venda);
            valorBruto = valorBruto.add(venda.getValor());
        }

        BigDecimal taxa = valorBruto.multiply(TAXA_ANTECIPACAO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorLiquido = valorBruto.subtract(taxa);

        Antecipacao antecipacao = Antecipacao.builder()
                .loja(loja)
                .valorBruto(valorBruto)
                .taxa(taxa)
                .valorLiquido(valorLiquido)
                .data(LocalDateTime.now())
                .vendas(vendasParaAntecipar)
                .build();

        Antecipacao antecipacaoSalva = antecipacaoRepository.save(antecipacao);

        for (Venda venda : vendasParaAntecipar) {
            venda.setStatus(StatusVenda.ANTECIPADA);
            venda.setAntecipacao(antecipacaoSalva);
            vendaRepository.save(venda);
        }

        loja.setSaldo(loja.getSaldo().add(valorLiquido));
        lojaRepository.save(loja);

        return new AntecipacaoResponseDTO(antecipacaoSalva);
    }

    public List<AntecipacaoResponseDTO> listarPorLoja(Long lojaId) {
        return antecipacaoRepository.findByLojaIdOrderByDataDesc(lojaId).stream()
                .map(AntecipacaoResponseDTO::new)
                .toList();
    }
}
