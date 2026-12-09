package br.com.elasantecipam.api.controller;

import br.com.elasantecipam.api.dto.AntecipacaoRequestDTO;
import br.com.elasantecipam.api.dto.AntecipacaoResponseDTO;
import br.com.elasantecipam.api.model.Usuario;
import br.com.elasantecipam.api.service.AntecipacaoService;
import br.com.elasantecipam.api.service.LojaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/antecipacoes")
public class AntecipacaoController {

    private final AntecipacaoService antecipacaoService;
    private final LojaService lojaService;

    public AntecipacaoController(AntecipacaoService antecipacaoService, LojaService lojaService) {
        this.antecipacaoService = antecipacaoService;
        this.lojaService = lojaService;
    }

    @PostMapping
    public ResponseEntity<AntecipacaoResponseDTO> solicitar(@RequestBody @Valid AntecipacaoRequestDTO dto,
                                                            @AuthenticationPrincipal Usuario usuario) {
        lojaService.validarAcessoALoja(dto.lojaId(), usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(antecipacaoService.solicitar(dto));
    }

    @GetMapping("/loja/{lojaId}")
    public ResponseEntity<List<AntecipacaoResponseDTO>> listarPorLoja(@PathVariable Long lojaId,
                                                                       @AuthenticationPrincipal Usuario usuario) {
        lojaService.validarAcessoALoja(lojaId, usuario);
        return ResponseEntity.ok(antecipacaoService.listarPorLoja(lojaId));
    }
}
