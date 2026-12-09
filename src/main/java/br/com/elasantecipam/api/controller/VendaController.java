package br.com.elasantecipam.api.controller;

import br.com.elasantecipam.api.dto.VendaResponseDTO;
import br.com.elasantecipam.api.model.Usuario;
import br.com.elasantecipam.api.service.LojaService;
import br.com.elasantecipam.api.service.VendaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendas")
public class VendaController {

    private final VendaService vendaService;
    private final LojaService lojaService;

    public VendaController(VendaService vendaService, LojaService lojaService) {
        this.vendaService = vendaService;
        this.lojaService = lojaService;
    }

    @GetMapping("/loja/{lojaId}")
    public ResponseEntity<List<VendaResponseDTO>> listarPorLoja(@PathVariable Long lojaId,
                                                                @AuthenticationPrincipal Usuario usuario) {
        lojaService.validarAcessoALoja(lojaId, usuario);
        return ResponseEntity.ok(vendaService.listarPorLoja(lojaId));
    }
}
