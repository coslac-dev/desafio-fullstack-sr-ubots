package com.flowpay.distribution.dto;

import com.flowpay.distribution.enums.TeamType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentResponse {
    private Long id;
    private String name;
    private TeamType teamType;
    private String teamName;
    private int activeAttendances;
    private boolean available;
}
