package com.flowpay.distribution.controller;

import com.flowpay.distribution.dto.DashboardData;
import com.flowpay.distribution.service.IDistributionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dados do dashboard de monitoramento")
public class DashboardController {

    private final IDistributionService distributionService;

    @GetMapping
    @Operation(summary = "Obter dados do dashboard",
            description = "Retorna dados consolidados de todos os times, atendentes e filas")
    public ResponseEntity<DashboardData> getDashboard() {
        return ResponseEntity.ok(distributionService.getDashboardData());
    }
}
