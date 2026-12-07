package br.com.elasantecipam.api.controller;

import br.com.elasantecipam.api.dto.VendaRequestDTO;
import br.com.elasantecipam.api.dto.VendaResponseDTO;
import br.com.elasantecipam.api.service.VendaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendas")
@CrossOrigin(origins = "*")
public class VendaController {

    private final VendaService vendaService;

    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @PostMapping
    public ResponseEntity<VendaResponseDTO> registrar(@RequestBody @Valid VendaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vendaService.registrar(dto));
    }

    @GetMapping("/loja/{lojaId}")
    public ResponseEntity<List<VendaResponseDTO>> listarPorLoja(@PathVariable Long lojaId) {
        return ResponseEntity.ok(vendaService.listarPorLoja(lojaId));
    }
}
