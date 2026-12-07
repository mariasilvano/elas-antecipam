package br.com.elasantecipam.api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record AntecipacaoRequestDTO(
        @NotNull(message = "ID da loja é obrigatório") Long lojaId,
        @NotEmpty(message = "Selecione ao menos uma venda") List<Long> vendasIds
) {}

