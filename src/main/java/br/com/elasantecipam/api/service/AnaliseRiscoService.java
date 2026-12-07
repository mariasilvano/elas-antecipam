package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.model.Venda;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class AnaliseRiscoService {

    public BigDecimal calcularProbabilidadeFraude(Venda venda) {
        double risco = 0.05;

        if (!venda.getCartaoPresente()) risco += 0.15;
        if (venda.getCartaoNovoNaLoja()) risco += 0.15;
        if (venda.getTentativasRecusadas24h() >= 2) risco += 0.25;
        if (venda.getVendasMesmoCartao24h() >= 3) risco += 0.20;
        if (venda.getIdadeCadastroLojistaDias() < 30) risco += 0.15;

        BigDecimal limiteTicket = venda.getTicketMedioLojista().multiply(new BigDecimal("3"));
        if (venda.getValor().compareTo(limiteTicket) > 0) {
            risco += 0.25;
        }

        return BigDecimal.valueOf(Math.min(risco, 0.99)).setScale(4, RoundingMode.HALF_UP);
    }
}
