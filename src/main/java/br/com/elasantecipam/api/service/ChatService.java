package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.dto.ChatRequestDTO;
import br.com.elasantecipam.api.dto.ChatResponseDTO;
import br.com.elasantecipam.api.exception.AssistenteIndisponivelException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@SuppressWarnings("removal")
@Service
public class ChatService {

    // instrução interna que pede a primeira mensagem; o lojista nunca vê este texto
    private static final String PEDIDO_APRESENTACAO =
            "O lojista acabou de abrir o chat. Apresente-se pelo seu nome (Ella), "
                    + "dê as boas-vindas em uma ou duas frases curtas e pergunte como pode ajudar.";

    private final ChatClient chatClient;

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public ChatResponseDTO conversar(ChatRequestDTO request) {
        return enviar(sessaoDe(request.conversationId()), request.mensagem());
    }

    // primeira mensagem da conversa, gerada pela própria Ella
    public ChatResponseDTO iniciar(String conversationId) {
        return enviar(sessaoDe(conversationId), PEDIDO_APRESENTACAO);
    }

    private String sessaoDe(String conversationId) {
        return (conversationId != null && !conversationId.isBlank())
                ? conversationId
                : "sessao-padrao";
    }

    private ChatResponseDTO enviar(String sessionId, String mensagem) {
        try {
            String resposta = chatClient.prompt()
                    .user(mensagem)
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                    .call()
                    .content();

            if (resposta == null || resposta.isBlank()) {
                throw new AssistenteIndisponivelException(
                        "A assistente virtual não conseguiu gerar uma resposta no momento. Tente novamente.",
                        HttpStatus.SERVICE_UNAVAILABLE
                );
            }

            return new ChatResponseDTO(formatarTextoSemMarkdown(resposta));
        } catch (AssistenteIndisponivelException ex) {
            throw ex;
        } catch (Exception ex) {
            String detalhe = ex.getMessage() != null ? ex.getMessage().toLowerCase() : "";

            if (detalhe.contains("429") || detalhe.contains("rate limit")) {
                throw new AssistenteIndisponivelException(
                        "A assistente atingiu o limite temporário de atendimentos. Tente novamente em alguns instantes.",
                        HttpStatus.TOO_MANY_REQUESTS
                );
            }
            if (detalhe.contains("401") || detalhe.contains("api key") || detalhe.contains("unauthorized")) {
                throw new AssistenteIndisponivelException(
                        "Falha de autenticação com o serviço da assistente virtual. Contate o suporte.",
                        HttpStatus.SERVICE_UNAVAILABLE
                );
            }
            throw new AssistenteIndisponivelException(
                    "A assistente virtual está temporariamente indisponível. Tente novamente em instantes.",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        }
    }

    private String formatarTextoSemMarkdown(String texto) {
        return texto
                .replaceAll("(?m)^#{1,6}\\s+", "")
                .replace("**", "")
                .replace("__", "")
                .replace("`", "")
                .replaceAll("(?m)^[-*]\\s+", "• ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
