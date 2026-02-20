package com.flowpay.distribution.service;

import com.flowpay.distribution.dto.*;
import com.flowpay.distribution.enums.AttendanceStatus;

import java.util.List;

public interface IDistributionService {
    // Attendance Management
    AttendanceResponse createAttendance(AttendanceRequest request);
    boolean tryAssignFromQueue(Long attendanceId);
    AttendanceResponse completeAttendance(Long attendanceId);
    List<AttendanceResponse> listAttendances(AttendanceStatus status);
    List<AttendanceResponse> listAttendancesByAgent(Long agentId);
    AttendanceResponse getAttendance(Long id);

    // Agent Management
    AgentResponse createAgent(AgentRequest request);
    void deleteAgent(Long agentId);
    List<AgentResponse> listAgents();

    // Dashboard
    DashboardData getDashboardData();
}
