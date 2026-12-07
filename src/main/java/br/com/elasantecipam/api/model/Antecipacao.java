package br.com.elasantecipam.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "antecipacao") // Definir o nome da tabela.
@Getter // Lombok para Getter, Setter - Evitando lopps infinitos entre entidades e não expoe senha
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
@ToString(exclude = {"loja", "vendas"})
public class Antecipacao {

    @Id // Marcando a chave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "A loja é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loja_id", nullable = false)
    private Loja loja; // varias antecipações pertencem a uma loja

    @NotNull(message = "O valor bruto é obrigatório")
    @Column(name = "valor_bruto", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorBruto;

    @NotNull(message = "A taxa é obrigatória")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal taxa;

    @NotNull(message = "O valor líquido é obrigatório")
    @Column(name = "valor_liquido", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorLiquido;

    @NotNull(message = "A data da antecipação é obrigatória")
    @Column(nullable = false)
    private LocalDateTime data;

    @Builder.Default
    @OneToMany(mappedBy = "antecipacao") // representando as vendas antecipadas que estão agrupadas naquela solicitação
    private List<Venda> vendas = new ArrayList<>();
}
