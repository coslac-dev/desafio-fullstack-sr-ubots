package com.flowpay.distribution.controller;

import com.flowpay.distribution.dto.AgentRequest;
import com.flowpay.distribution.dto.AgentResponse;
import com.flowpay.distribution.service.IDistributionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agents")
@RequiredArgsConstructor
@Tag(name = "Atendentes", description = "Gerenciamento de atendentes")
public class AgentController {

    private final IDistributionService distributionService;

    @PostMapping
    @Operation(summary = "Cadastrar atendente",
            description = "Cadastra um novo atendente em um time")
    public ResponseEntity<AgentResponse> create(@Valid @RequestBody AgentRequest request) {
        AgentResponse response = distributionService.createAgent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar atendentes",
            description = "Lista todos os atendentes e seus status")
    public ResponseEntity<List<AgentResponse>> list() {
        return ResponseEntity.ok(distributionService.listAgents());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir atendente",
            description = "Remove um atendente do sistema. Atendimentos em andamento sao reatribuidos para outros atendentes disponiveis ou retornam para a fila de espera")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        distributionService.deleteAgent(id);
        return ResponseEntity.noContent().build();
    }
}
