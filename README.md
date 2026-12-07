# elas-antecipam

## Modelo de fraude (`ml/`)

Antes de antecipar, o sistema passa cada venda por um modelo de machine learning, que dá a probabilidade de ela ser fraude. Venda de risco baixo é antecipada na hora, de risco médio vai para uma analista e de risco alto não é antecipada.

> **Os dados não são reais.** Dados de fraude em vendas de maquininha são difíceis de encontrar: bancos e empresas de pagamento não divulgam essas informações,pois envolvem dados de clientes e mostram como os golpes são detectados. Como não encontramos uma base pública brasileira desse tipo, criamos um script (`script_gerar_vendas_maquininha.py`) que gera vendas simuladas de 60 lojistas fictícias, de maio a outubro de 2026, com golpes inspirados em casos reais.

```
ml/
├── modelo_antecipacao.ipynb           # limpeza, investigação, treino e escolha do modelo
├── script_gerar_vendas_maquininha.py  # script que cria a base simulada
├── dados/
│   ├── vendas_maquininha.csv          # base completa (usada no notebook)
│   ├── lojistas.csv                   # lojistas já cadastradas no banco do sistema
│   └── vendas_reservadas.csv          # vendas de outubro, separadas do treino para usar como dados do sistema
├── modelo/
│   ├── modelo_fraude.joblib           # modelo treinado
│   ├── colunas.joblib                 # colunas na ordem que o modelo espera
│   └── modelo_fraude.onnx             # modelo no formato que o Java lê

```

**Modelo escolhido:** Floresta Aleatória, com recall de 0,90 e precisão de 0,98 na validação cruzada. Em outubro, mês que o modelo não viu no treino, ele pegou 55 das 61 fraudes.
