package br.com.elasantecipam.api.dto;

import br.com.elasantecipam.api.model.Loja;
import java.math.BigDecimal;

public record LojaResponseDTO(
        Long id,
        String nome,
        String cnpj,
        String conta,
        BigDecimal saldo,
        String responsavel
) {
    public LojaResponseDTO(Loja loja) {
        this(loja.getId(), loja.getNome(), loja.getCnpj(), loja.getConta(), loja.getSaldo(), loja.getUsuario().getNome());
    }
}

