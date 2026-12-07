package br.com.elasantecipam.api.dto;

import br.com.elasantecipam.api.model.Venda;
import br.com.elasantecipam.api.model.enums.StatusVenda;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VendaResponseDTO(
        Long id,
        Long lojaId,
        BigDecimal valor,
        Integer parcelas,
        LocalDateTime dataVenda,
        StatusVenda status,
        BigDecimal probabilidadeFraude,
        String motivo
) {
    public VendaResponseDTO(Venda venda) {
        this(venda.getId(), venda.getLoja().getId(), venda.getValor(), venda.getParcelas(),
                venda.getDataVenda(), venda.getStatus(), venda.getProbabilidadeFraude(), venda.getMotivo());
    }
}

