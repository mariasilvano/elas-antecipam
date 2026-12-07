package br.com.elasantecipam.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "loja")
@Getter // Getter e Setter diretamente pelo lombok
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
@ToString(exclude = {"usuario", "antecipacoes", "vendas"})
public class Loja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "O usuário da loja é obrigatório")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario; // garantindo 1 loja por usuário

    @NotBlank(message = "O nome da loja é obrigatório")
    @Column(nullable = false)
    private String nome;

    @NotBlank(message = "O CNPJ é obrigatório")
    @Column(nullable = false, unique = true, length = 14)
    private String cnpj;

    @NotBlank(message = "A conta é obrigatória")
    @Column(nullable = false)
    private String conta;

    @NotNull(message = "O saldo é obrigatório")
    @Builder.Default
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal saldo = BigDecimal.ZERO;

    @Builder.Default
    @OneToMany(mappedBy = "loja")
    private List<Antecipacao> antecipacoes = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "loja")
    private List<Venda> vendas = new ArrayList<>();
}
