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

    private final ChatClient chatClient;

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }





    public ChatResponseDTO conversar(ChatRequestDTO request) {
        String sessionId = (request.conversationId() != null && !request.conversationId().isBlank())
                ? request.conversationId()
                : "sessao-padrao";

        try {
            String resposta = chatClient.prompt()
                    .user(request.mensagem())
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                    .call()
                    .content();

            return new ChatResponseDTO(resposta);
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
}