package br.com.elasantecipam.api.dto;

import br.com.elasantecipam.api.model.Antecipacao;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AntecipacaoResponseDTO(
        Long id,
        Long lojaId,
        BigDecimal valorBruto,
        BigDecimal taxa,
        BigDecimal valorLiquido,
        LocalDateTime data
) {
    public AntecipacaoResponseDTO(Antecipacao antecipacao) {
        this(antecipacao.getId(), antecipacao.getLoja().getId(), antecipacao.getValorBruto(),
                antecipacao.getTaxa(), antecipacao.getValorLiquido(), antecipacao.getData());
    }
}

