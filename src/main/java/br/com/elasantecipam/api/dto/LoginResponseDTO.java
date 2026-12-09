package br.com.elasantecipam.api.dto;

public record LoginResponseDTO(
        String token,
        String tipo,
        Long usuarioId,
        String nome,
        String email,
        String perfil,
        Long lojaId
) {}
