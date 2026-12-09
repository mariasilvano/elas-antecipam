package br.com.elasantecipam.api.controller;

import br.com.elasantecipam.api.dto.CadastroLojaDTO;
import br.com.elasantecipam.api.dto.LojaResponseDTO;
import br.com.elasantecipam.api.model.Usuario;
import br.com.elasantecipam.api.service.LojaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lojas")
public class LojaController {

    private final LojaService lojaService;

    public LojaController(LojaService lojaService) {
        this.lojaService = lojaService;
    }

    @PostMapping
    public ResponseEntity<LojaResponseDTO> cadastrar(@RequestBody @Valid CadastroLojaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lojaService.cadastrar(dto));
    }

    @GetMapping
    public ResponseEntity<List<LojaResponseDTO>> listar(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(lojaService.listarParaUsuario(usuario));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LojaResponseDTO> buscarPorId(@PathVariable Long id,
                                                       @AuthenticationPrincipal Usuario usuario) {
        lojaService.validarAcessoALoja(id, usuario);
        return ResponseEntity.ok(lojaService.buscarPorId(id));
    }
}
