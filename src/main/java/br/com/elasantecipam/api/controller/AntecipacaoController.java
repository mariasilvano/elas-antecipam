package br.com.elasantecipam.api.controller;

import br.com.elasantecipam.api.dto.AntecipacaoRequestDTO;
import br.com.elasantecipam.api.dto.AntecipacaoResponseDTO;
import br.com.elasantecipam.api.service.AntecipacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/antecipacoes")
@CrossOrigin(origins = "*")
public class AntecipacaoController {

    private final AntecipacaoService antecipacaoService;

    public AntecipacaoController(AntecipacaoService antecipacaoService) {
        this.antecipacaoService = antecipacaoService;
    }

    @PostMapping
    public ResponseEntity<AntecipacaoResponseDTO> solicitar(@RequestBody @Valid AntecipacaoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(antecipacaoService.solicitar(dto));
    }

    @GetMapping("/loja/{lojaId}")
    public ResponseEntity<List<AntecipacaoResponseDTO>> listarPorLoja(@PathVariable Long lojaId) {
        return ResponseEntity.ok(antecipacaoService.listarPorLoja(lojaId));
    }
}
