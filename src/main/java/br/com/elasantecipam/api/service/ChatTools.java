package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.model.Loja;
import br.com.elasantecipam.api.model.Venda;
import br.com.elasantecipam.api.model.enums.StatusVenda;
import br.com.elasantecipam.api.repository.LojaRepository;
import br.com.elasantecipam.api.repository.VendaRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ChatTools {

    private final LojaRepository lojaRepository;
    private final VendaRepository vendaRepository;

    public ChatTools(LojaRepository lojaRepository, VendaRepository vendaRepository) {
        this.lojaRepository = lojaRepository;
        this.vendaRepository = vendaRepository;
    }

    @Tool(
            name = "consultar_resumo_loja",
            description = "Consulta o saldo atual e o resumo de vendas por status (DISPONIVEL, EM_ANALISE, ANTECIPADA, RECUSADA) de uma loja pelo NOME da loja."
    )
    public Map<String, Object> consultarResumoLoja(
            @ToolParam(description = "Nome da loja a ser consultada") String nomeLoja) {
        if (nomeLoja == null || nomeLoja.isBlank()) {
            return Map.of("erro", "Informe o nome da loja.");
        }

        String nome = nomeLoja.trim();
        List<Loja> encontradas = lojaRepository.findByNomeContainingIgnoreCase(nome);

        // se o nome bater exatamente com uma loja, ela vence mesmo que o texto apareça em outras
        List<Loja> exatas = encontradas.stream()
                .filter(l -> l.getNome().equalsIgnoreCase(nome))
                .toList();
        if (exatas.size() == 1) {
            encontradas = exatas;
        }

        if (encontradas.isEmpty()) {
            return Map.of("erro", "Nenhuma loja encontrada com o nome \"" + nome + "\".");
        }
        if (encontradas.size() > 1) {
            List<String> nomes = encontradas.stream().map(Loja::getNome).toList();
            return Map.of(
                    "erro", "Mais de uma loja corresponde a \"" + nome + "\". Peça ao lojista o nome completo.",
                    "lojasEncontradas", nomes
            );
        }

        Loja loja = encontradas.get(0);
        Long lojaId = loja.getId();

        List<Venda> vendas = vendaRepository.findByLojaIdOrderByDataVendaDesc(lojaId);
        Map<StatusVenda, Long> contagemPorStatus = new EnumMap<>(StatusVenda.class);
        for (StatusVenda status : StatusVenda.values()) {
            contagemPorStatus.put(status, 0L);
        }

        BigDecimal totalDisponivel = BigDecimal.ZERO;
        for (Venda venda : vendas) {
            contagemPorStatus.merge(venda.getStatus(), 1L, Long::sum);
            if (venda.getStatus() == StatusVenda.DISPONIVEL) {
                totalDisponivel = totalDisponivel.add(venda.getValor());
            }
        }

        Map<String, Long> contagemFormatada = new LinkedHashMap<>();
        for (StatusVenda status : StatusVenda.values()) {
            String label = switch (status) {
                case DISPONIVEL -> "Disponível";
                case EM_ANALISE -> "Em análise";
                case ANTECIPADA -> "Antecipada";
                case RECUSADA -> "Recusada";
            };
            contagemFormatada.put(label, contagemPorStatus.get(status));
        }

        Map<String, Object> resumo = new LinkedHashMap<>();
        resumo.put("lojaId", loja.getId());
        resumo.put("nomeLoja", loja.getNome());
        resumo.put("saldoAtual", loja.getSaldo());
        resumo.put("totalVendas", vendas.size());
        resumo.put("vendasPorStatus", contagemFormatada);
        resumo.put("valorDisponivel", totalDisponivel.setScale(2, RoundingMode.HALF_UP));
        return resumo;

    }
}