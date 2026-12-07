package br.com.elasantecipam.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CadastroLojaDTO(
        @NotBlank(message = "Nome do responsável é obrigatório") String nomeUsuario,
        @NotBlank(message = "E-mail é obrigatório") @Email(message = "E-mail inválido") String email,
        @NotNull(message = "Data de nascimento é obrigatória") @Past(message = "Data de nascimento deve estar no passado") LocalDate dataNascimento,
        @NotBlank(message = "Senha é obrigatória") @Size(min = 8, max = 72, message = "Senha deve ter de 8 a 72 caracteres") String senha,
        @NotBlank(message = "Nome da loja é obrigatório") String nomeLoja,
        @NotBlank(message = "CNPJ é obrigatório") @Pattern(regexp = "\\d{14}", message = "CNPJ deve ter 14 dígitos") String cnpj,
        @NotBlank(message = "Conta é obrigatória") String conta
) {}

