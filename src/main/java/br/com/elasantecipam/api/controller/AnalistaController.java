package br.com.elasantecipam.api.controller;

import br.com.elasantecipam.api.dto.DecisaoAnalistaDTO;
import br.com.elasantecipam.api.dto.VendaResponseDTO;
import br.com.elasantecipam.api.service.VendaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analista")
@CrossOrigin(origins = "*")
public class AnalistaController {

    private final VendaService vendaService;

    public AnalistaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @GetMapping("/fila")
    public ResponseEntity<List<VendaResponseDTO>> listarFila() {
        return ResponseEntity.ok(vendaService.listarFilaAnalise());
    }

    @PutMapping("/vendas/{vendaId}/revisar")
    public ResponseEntity<VendaResponseDTO> revisar(@PathVariable Long vendaId, @RequestBody @Valid DecisaoAnalistaDTO dto) {
        return ResponseEntity.ok(vendaService.revisarVenda(vendaId, dto));
    }
}
