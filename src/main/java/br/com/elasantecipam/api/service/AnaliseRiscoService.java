package br.com.elasantecipam.api.service;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import br.com.elasantecipam.api.model.Venda;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/**
 * Calcula a probabilidade de fraude com o modelo treinado em ml/modelo_antecipacao.ipynb.
 */
@Service
public class AnaliseRiscoService {

    // mesma ordem de ml/modelo/colunas.joblib: se o modelo for treinado de novo, conferir aqui
    private static final List<String> CATEGORIAS = List.of(
            "acaiteria", "artesanato", "desconhecida", "farmacia", "lanchonete", "loja_de_roupas",
            "moveis_e_decoracao", "padaria", "papelaria", "pet_shop", "salao_de_beleza");
    private static final int COLUNAS_ANTES_DAS_CATEGORIAS = 12;

    private final OrtEnvironment ambiente = OrtEnvironment.getEnvironment();
    private final OrtSession sessao;
    private final String nomeEntrada;

    public AnaliseRiscoService() throws IOException, OrtException {
        try (InputStream arquivo = getClass().getResourceAsStream("/modelo_fraude.onnx")) {
            if (arquivo == null) {
                throw new IllegalStateException("Modelo modelo_fraude.onnx não encontrado.");
            }
            this.sessao = ambiente.createSession(arquivo.readAllBytes(), new OrtSession.SessionOptions());
        }
        this.nomeEntrada = sessao.getInputNames().iterator().next();
    }

    public BigDecimal calcularProbabilidadeFraude(Venda venda) {
        float[][] entrada = {montarColunas(venda)};

        try (OnnxTensor tensor = OnnxTensor.createTensor(ambiente, entrada);
             OrtSession.Result resultado = sessao.run(Map.of(nomeEntrada, tensor))) {
            // a segunda saída traz as probabilidades: [normal, fraude]
            float[][] probabilidades = (float[][]) resultado.get(1).getValue();
            return BigDecimal.valueOf(probabilidades[0][1]).setScale(4, RoundingMode.HALF_UP);
        } catch (OrtException e) {
            throw new IllegalStateException("Falha ao executar o modelo de fraude.", e);
        }
    }

    private float[] montarColunas(Venda venda) {
        float[] colunas = new float[COLUNAS_ANTES_DAS_CATEGORIAS + CATEGORIAS.size()];

        colunas[0] = venda.getValor().floatValue();
        colunas[1] = venda.getParcelas();
        colunas[2] = venda.getVendasCartao10min();
        colunas[3] = venda.getDataVenda().getHour();
        colunas[4] = (float) (venda.getValor().doubleValue() / venda.getTicketMedioLoja().doubleValue());
        colunas[5] = marca(venda.getTipoPagamento().equals("credito"));
        colunas[6] = marca(venda.getTipoPagamento().equals("debito"));
        colunas[7] = marca(venda.getModoCaptura().equals("aproximacao"));
        colunas[8] = marca(venda.getModoCaptura().equals("chip"));
        colunas[9] = marca(venda.getModoCaptura().equals("digitada"));
        colunas[10] = marca(!venda.getClienteNovo());
        colunas[11] = marca(venda.getClienteNovo());

        // categoria desconhecida pelo modelo fica toda zerada, como no notebook
        int categoria = CATEGORIAS.indexOf(venda.getCategoriaLoja());
        if (categoria >= 0) {
            colunas[COLUNAS_ANTES_DAS_CATEGORIAS + categoria] = 1;
        }
        return colunas;
    }

    private static float marca(boolean condicao) {
        return condicao ? 1 : 0;
    }

    @PreDestroy
    void fechar() throws OrtException {
        sessao.close();
    }
}
