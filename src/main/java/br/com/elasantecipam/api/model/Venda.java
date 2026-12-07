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

    @NotNull(message = "A loja é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loja_id", nullable = false)
    private Loja loja; // toda venda pertence obrigatoriamente a uma loja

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

    @NotNull(message = "A informação de cartão presente é obrigatória") // utilizando o Notnull para garantir que nenhuma venda seja salva em os dados necessário para a anlise
    @Column(name = "cartao_presente", nullable = false)
    private Boolean cartaoPresente;

    @NotNull(message = "A informação de cartão novo na loja é obrigatória")
    @Column(name = "cartao_novo_na_loja", nullable = false)
    private Boolean cartaoNovoNaLoja;

    @NotNull(message = "A quantidade de tentativas recusadas em 24h é obrigatória")
    @Column(name = "tentativas_recusadas_24h", nullable = false)
    private Integer tentativasRecusadas24h;

    @NotNull(message = "A quantidade de vendas com o mesmo cartão em 24h é obrigatória")
    @Column(name = "vendas_mesmo_cartao_24h", nullable = false)
    private Integer vendasMesmoCartao24h;

    @NotNull(message = "O ticket médio do lojista é obrigatório")
    @Column(name = "ticket_medio_lojista", nullable = false, precision = 15, scale = 2)
    private BigDecimal ticketMedioLojista; // vai ajudar a o nosso modelo indentificar compras muito acima do padrão.

    @NotNull(message = "A idade do cadastro do lojista em dias é obrigatória")
    @Column(name = "idade_cadastro_lojista_dias", nullable = false)
    private Integer idadeCadastroLojistaDias;
}
