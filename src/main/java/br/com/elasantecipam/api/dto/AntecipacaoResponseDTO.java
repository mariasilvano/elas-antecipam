package br.com.elasantecipam.api.dto;

import br.com.elasantecipam.api.model.Antecipacao;
import br.com.elasantecipam.api.model.Venda;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record AntecipacaoResponseDTO(
        Long id,
        Long lojaId,
        BigDecimal valorBruto,
        BigDecimal taxa,
        BigDecimal valorLiquido,
        LocalDateTime data,
        List<Long> vendasAntecipadas,
        List<Long> vendasEmAnalise,
        List<Long> vendasRecusadas
) {
    // usado no histórico: só existem as vendas que foram antecipadas
    public AntecipacaoResponseDTO(Antecipacao antecipacao) {
        this(antecipacao, List.of(), List.of());
    }

    public AntecipacaoResponseDTO(Antecipacao antecipacao, List<Long> vendasEmAnalise, List<Long> vendasRecusadas) {
        this(antecipacao.getId(), antecipacao.getLoja().getId(), antecipacao.getValorBruto(),
                antecipacao.getTaxa(), antecipacao.getValorLiquido(), antecipacao.getData(),
                antecipacao.getVendas().stream().map(Venda::getId).toList(),
                vendasEmAnalise, vendasRecusadas);
    }
}
