package br.com.elasantecipam.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record VendaRequestDTO(
        @NotNull(message = "ID da loja é obrigatório") Long lojaId,
        @NotNull(message = "Valor é obrigatório") @Positive BigDecimal valor,
        @NotNull(message = "Parcelas é obrigatório") @Positive Integer parcelas,
        @NotNull(message = "Cartão presente é obrigatório") Boolean cartaoPresente,
        @NotNull(message = "Cartão novo é obrigatório") Boolean cartaoNovoNaLoja,
        @NotNull(message = "Tentativas recusadas é obrigatório") @PositiveOrZero Integer tentativasRecusadas24h,
        @NotNull(message = "Vendas com mesmo cartão é obrigatório") @PositiveOrZero Integer vendasMesmoCartao24h,
        @NotNull(message = "Ticket médio é obrigatório") @Positive BigDecimal ticketMedioLojista,
        @NotNull(message = "Idade do cadastro é obrigatória") @PositiveOrZero Integer idadeCadastroLojistaDias
) {}
