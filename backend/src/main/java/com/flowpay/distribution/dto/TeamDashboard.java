package com.flowpay.distribution.dto;

import com.flowpay.distribution.enums.TeamType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamDashboard {
    private Long teamId;
    private String teamName;
    private TeamType teamType;
    private int totalAgents;
    private int availableAgents;
    private long attendancesInProgress;
    private long attendancesWaiting;
    private List<AgentResponse> agents;
    private List<AttendanceResponse> queuedAttendances;
}
