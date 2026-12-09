package br.com.elasantecipam.api.dto;

public record LoginResponseDTO(String token, String tipo, String perfil, String nome) {}