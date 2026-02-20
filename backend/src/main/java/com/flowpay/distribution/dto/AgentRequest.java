package com.flowpay.distribution.dto;

import com.flowpay.distribution.enums.TeamType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentRequest {

    @NotBlank(message = "Nome do atendente é obrigatório")
    private String name;

    @NotNull(message = "Time é obrigatório")
    private TeamType teamType;
}
