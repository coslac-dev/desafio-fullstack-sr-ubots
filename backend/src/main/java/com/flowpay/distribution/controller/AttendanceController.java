package com.flowpay.distribution.controller;

import com.flowpay.distribution.dto.AttendanceRequest;
import com.flowpay.distribution.dto.AttendanceResponse;
import com.flowpay.distribution.enums.AttendanceStatus;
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
@RequestMapping("/api/attendances")
@RequiredArgsConstructor
@Tag(name = "Atendimentos", description = "Gerenciamento de atendimentos")
public class AttendanceController {

    private final IDistributionService distributionService;

    @PostMapping
    @Operation(summary = "Criar novo atendimento",
            description = "Cria um novo atendimento e distribui automaticamente para um atendente disponível")
    public ResponseEntity<AttendanceResponse> create(@Valid @RequestBody AttendanceRequest request) {
        AttendanceResponse response = distributionService.createAttendance(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar atendimentos",
            description = "Lista todos os atendimentos, opcionalmente filtrados por status")
    public ResponseEntity<List<AttendanceResponse>> list(
            @RequestParam(required = false) AttendanceStatus status) {
        return ResponseEntity.ok(distributionService.listAttendances(status));
    }

    @GetMapping("/agent/{agentId}")
    @Operation(summary = "Listar atendimentos de um atendente",
            description = "Lista todos os atendimentos em andamento de um atendente específico")
    public ResponseEntity<List<AttendanceResponse>> listByAgent(@PathVariable Long agentId) {
        return ResponseEntity.ok(distributionService.listAttendancesByAgent(agentId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar atendimento por ID")
    public ResponseEntity<AttendanceResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(distributionService.getAttendance(id));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Finalizar atendimento",
            description = "Finaliza um atendimento em andamento e distribui o próximo da fila")
    public ResponseEntity<AttendanceResponse> complete(@PathVariable Long id) {
        return ResponseEntity.ok(distributionService.completeAttendance(id));
    }
}
