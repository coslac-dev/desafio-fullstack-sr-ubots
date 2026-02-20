package com.flowpay.distribution.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardData {
    private long totalAttendancesInProgress;
    private long totalAttendancesWaiting;
    private long totalAttendancesCompleted;
    private List<TeamDashboard> teams;
}
