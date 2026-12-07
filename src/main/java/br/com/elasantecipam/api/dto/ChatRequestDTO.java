package br.com.elasantecipam.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequestDTO(
    String conversationId,

    @NotBlank(message = "A mensagem não pode estar vazia")
    String mensagem
){}
