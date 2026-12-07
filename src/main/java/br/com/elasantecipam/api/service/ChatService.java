package br.com.elasantecipam.api.service;

import br.com.elasantecipam.api.dto.ChatRequestDTO;
import br.com.elasantecipam.api.dto.ChatResponseDTO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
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

        String resposta = chatClient.prompt()
                .user(request.mensagem())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                .call()
                .content();

        return new ChatResponseDTO(resposta);
    }
}