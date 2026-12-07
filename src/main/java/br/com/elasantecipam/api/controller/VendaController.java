package br.com.elasantecipam.api.controller;

import br.com.elasantecipam.api.dto.VendaResponseDTO;
import br.com.elasantecipam.api.service.VendaService;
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

    @GetMapping("/loja/{lojaId}")
    public ResponseEntity<List<VendaResponseDTO>> listarPorLoja(@PathVariable Long lojaId) {
        return ResponseEntity.ok(vendaService.listarPorLoja(lojaId));
    }
}
