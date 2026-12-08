package br.com.elasantecipam.api.model;

import br.com.elasantecipam.api.model.enums.StatusVenda;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "venda")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
@ToString(exclude = {"loja", "antecipacao", "analista"}) // Impede que gere loop infinito entre entidades relacionadas
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loja_id")
    private Loja loja; // fica vazia até a venda ser atribuída a uma loja no cadastro

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "antecipacao_id")
    private Antecipacao antecipacao; // so é escolhido quando o lojista escolhe a venda que quer colocar para antecipar

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analista_id")
    private Usuario analista; // so é preenchido quando a IA classifica a venda como risco medio (EM_ANALISE) e um Usuario com perfil ANALISTA assume a revisão.

    @NotNull(message = "O valor da venda é obrigatório")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor; // Opção de utilizar o BigDecimal pq pode dar erros de arredondamento de dinheiro se utilizar o double

    @NotNull(message = "O número de parcelas é obrigatório")
    @Column(nullable = false)
    private Integer parcelas;

    @NotNull(message = "A data da venda é obrigatória")
    @Column(name = "data_venda", nullable = false)
    private LocalDateTime dataVenda;

    @NotNull(message = "O status da venda é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusVenda status; // salva no banco o status da venda - Enum. Cada venda tem o seu próprio status

    @Column(name = "probabilidade_fraude", precision = 5, scale = 4)
    private BigDecimal probabilidadeFraude;

    @Column(length = 500)
    private String motivo; // texto explicando o motivo da recusa ou observação do analista

    // Os campos abaixo são os dados que o modelo de fraude usa (ver ml/modelo_antecipacao.ipynb).
    // O NotNull garante que nenhuma venda seja salva sem o que a análise precisa.

    @NotNull(message = "O tipo de pagamento é obrigatório")
    @Column(name = "tipo_pagamento", nullable = false)
    private String tipoPagamento; // credito ou debito

    @NotNull(message = "O modo de captura é obrigatório")
    @Column(name = "modo_captura", nullable = false)
    private String modoCaptura; // aproximacao, chip ou digitada

    @NotNull(message = "A informação de cliente novo é obrigatória")
    @Column(name = "cliente_novo", nullable = false)
    private Boolean clienteNovo;

    @NotNull(message = "A quantidade de vendas do cartão em 10 minutos é obrigatória")
    @Column(name = "vendas_cartao_10min", nullable = false)
    private Integer vendasCartao10min; // conta a própria venda, então o mínimo é 1

    @NotNull(message = "A categoria da loja é obrigatória")
    @Column(name = "categoria_loja", nullable = false)
    private String categoriaLoja;

    @NotNull(message = "O ticket médio da loja é obrigatório")
    @Column(name = "ticket_medio_loja", nullable = false, precision = 15, scale = 2)
    private BigDecimal ticketMedioLoja; // ajuda o modelo a identificar compras muito acima do padrão
}
