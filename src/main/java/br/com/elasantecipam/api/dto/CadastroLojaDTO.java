package br.com.elasantecipam.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CadastroLojaDTO(
        @NotBlank(message = "Nome do responsável é obrigatório") String nomeUsuario,
        @NotBlank(message = "E-mail é obrigatório") @Email(message = "E-mail inválido") String email,
        @NotNull(message = "Data de nascimento é obrigatória") LocalDate dataNascimento,
        @NotBlank(message = "Senha é obrigatória") String senha,
        @NotBlank(message = "Nome da loja é obrigatório") String nomeLoja,
        @NotBlank(message = "CNPJ é obrigatório") @Size(min = 14, max = 14, message = "CNPJ deve ter 14 dígitos") String cnpj,
        @NotBlank(message = "Conta é obrigatória") String conta
) {}

