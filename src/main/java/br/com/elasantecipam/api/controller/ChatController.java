package br.com.elasantecipam.api.controller;

import br.com.elasantecipam.api.dto.ChatRequestDTO;
import br.com.elasantecipam.api.dto.ChatResponseDTO;
import br.com.elasantecipam.api.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/chat")
@RestController
public class ChatController{

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponseDTO> enviarMensagem(@Valid @RequestBody ChatRequestDTO request){
        return ResponseEntity.ok(chatService.conversar(request));
    }

    // a Ella abre a conversa se apresentando (chamado ao abrir o chat e ao reiniciar a conversa)
    @PostMapping("/iniciar")
    public ResponseEntity<ChatResponseDTO> iniciarConversa(@RequestParam(required = false) String conversationId){
        return ResponseEntity.ok(chatService.iniciar(conversationId));
    }

}
