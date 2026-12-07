package br.com.elasantecipam.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DecisaoAnalistaDTO(
        @NotNull(message = "ID do analista é obrigatório") Long analistaId,
        @NotNull(message = "Decisão de aprovação é obrigatória") Boolean aprovada,
        @NotBlank(message = "Motivo é obrigatório") String motivo
) {}

