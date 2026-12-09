# Elas Antecipam

Plataforma de **antecipação de vendas para lojistas com análise inteligente de risco de fraude**, assistente virtual (Ella) integrada via **Spring AI + Groq** e modelo de Machine Learning embarcado via **ONNX Runtime**.

---

## Arquitetura do Projeto

O repositório reúne três frentes integradas:

1. **Backend (`src/main/java/br/com/elasantecipam/api/`)** — API REST em **Java 21 + Spring Boot 4.2**:
   - `controller/`: endpoints REST (`/api/auth`, `/api/lojas`, `/api/vendas`, `/api/antecipacoes`, `/api/analista`, `/api/chat`).
   - `service/`: regras de negócio, cálculo de antecipação, inferência do modelo de fraude (`AnaliseRiscoService`), ferramentas e memória do chat (`ChatService`, `ChatTools`).
   - `model/` e `repository/`: entidades JPA (`Usuario`, `Loja`, `Venda`, `Antecipacao`) persistidas em **H2 em memória** (com carga inicial em `src/main/resources/data.sql`).
   - `security/`: autenticação stateless com **Spring Security + JWT** (`TokenService`, `FiltroJwt`, `SecurityConfig`), controle de acesso por perfil (`LOJISTA`, `ANALISTA`, `ADMIN`) e senhas com `BCryptPasswordEncoder`.
   - `exception/`: tratamento global de erros (`ApiExceptionHandler` com `ProblemDetail` e `ChatExceptionHandler`).

2. **Machine Learning (`ml/`)** — Modelo de detecção de fraude:
   - `modelo_antecipacao.ipynb`: exploração, limpeza, treinamento e avaliação (Floresta Aleatória, recall `0,90` e precisão `0,98` na validação cruzada; detectou 55 de 61 fraudes em outubro).
   - `script_gerar_vendas_maquininha.py`: geração dos dados simulados de vendas (`ml/dados/`).
   - `modelo/modelo_fraude.onnx`: modelo exportado e empacotado pelo `pom.xml`, executado diretamente no Java via `onnxruntime`.

3. **Assistente Virtual (Spring AI + Groq)**:
   - Configurada em `ChatConfig` com `MessageWindowChatMemory` (últimas 20 mensagens por `conversationId`), system prompt em `src/main/resources/prompt.st` e tool calling (`consultar_resumo_loja` em `ChatTools`).

4. **Frontend (`src/main/resources/elas-antecipam-front-main/`)** — **React 19 + Vite**:
   - Tela de login e cadastro de loja (`AcessoLojista.jsx`) integrada com `POST /api/auth/login` e `POST /api/lojas`.
   - Painel da Lojista (`Lojista.jsx`), Painel da Analista (`Analista.jsx`), Simulador (`Simulador.jsx`) e Assistente Virtual (`Chatbot.jsx`).

---

## Regras de Negócio

1. **Unicidade no Cadastro da Loja**: não é permitido cadastrar duas contas com o mesmo e-mail, CNPJ (14 dígitos) ou número de conta.
2. **Saldo Inicial e Vendas Iniciais**: toda loja inicia com saldo `R$ 0,00` e recebe automaticamente até 5 vendas livres disponíveis para demonstração.
3. **Titularidade e Elegibilidade**: apenas a loja dona da venda pode consultá-la/antecipá-la, e apenas vendas com status `DISPONIVEL` podem ser solicitadas.
4. **Classificação Automática de Risco (ML)**:
   - Risco baixo (`< 30%`): aprovada automaticamente e antecipada na hora (`ANTECIPADA`).
   - Risco moderado (`30%` a `< 70%`): encaminhada para revisão manual (`EM_ANALISE`).
   - Risco alto (`>= 70%`): recusada automaticamente (`RECUSADA`).
5. **Taxa e Crédito no Saldo**: é aplicada taxa fixa de **3%** sobre o valor bruto das vendas aprovadas; o valor líquido é creditado imediatamente no saldo da loja.
6. **Revisão Manual Restrita**: apenas usuários com perfil `ANALISTA` (ou `ADMIN`) podem revisar vendas `EM_ANALISE`, com justificativa obrigatória. Se aprovada, a venda é antecipada imediatamente com crédito do valor líquido no saldo da loja.

---

## Configuração de Variáveis de Ambiente

Nunca versione chaves ou segredos reais (`.env`, `.env.local` e `application.properties` estão listados no `.gitignore`). Use o arquivo `.env.example` como referência e defina as variáveis no ambiente antes de subir o backend:

```bash
export GROQ_API_KEY="sua-chave-da-groq"
export JWT_SECRET="um-segredo-forte-com-pelo-menos-32-caracteres"
export JWT_EXPIRATION_HOURS=8
```

---

## Como Executar

### 1. Backend (Spring Boot)

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`.
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Testes automatizados:

```bash
./mvnw test
```

### 2. Frontend (React + Vite)

Em outro terminal:

```bash
cd src/main/resources/elas-antecipam-front-main
npm install
npm run dev
```

O frontend sobe em `http://localhost:5173` com proxy automático de `/api` para `http://localhost:8080`.

### 3. Credenciais de Demonstração

- **Analista** (pré-carregada via `data.sql`):
  - E-mail: `analista@elasantecipam.test`
  - Senha: `senha-de-teste`
- **Lojista**: crie uma nova conta diretamente na aba **Criar conta** da tela inicial ou via `POST /api/lojas`.

### 4. Machine Learning (`ml/`)

> **Os dados não são reais.** O script `ml/script_gerar_vendas_maquininha.py` gera vendas simuladas de 60 lojistas fictícias (maio a outubro de 2026) com golpes inspirados em casos reais.

O backend já consome `ml/modelo/modelo_fraude.onnx` automaticamente durante o build/execução Maven, sem necessidade de subir um servidor Python separado.
