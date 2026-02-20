import axios from 'axios';
import { AttendanceRequest, AttendanceResponse, AgentResponse, DashboardData } from '../types';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: `${API_BASE_URL}/api`,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const attendanceApi = {
  create: (request: AttendanceRequest): Promise<AttendanceResponse> =>
    api.post('/attendances', request).then((res) => res.data),

  list: (status?: string): Promise<AttendanceResponse[]> =>
    api.get('/attendances', { params: status ? { status } : {} }).then((res) => res.data),

  listByAgent: (agentId: number): Promise<AttendanceResponse[]> =>
    api.get(`/attendances/agent/${agentId}`).then((res) => res.data),

  getById: (id: number): Promise<AttendanceResponse> =>
    api.get(`/attendances/${id}`).then((res) => res.data),

  complete: (id: number): Promise<AttendanceResponse> =>
    api.patch(`/attendances/${id}/complete`).then((res) => res.data),
};

export const agentApi = {
  list: (): Promise<AgentResponse[]> =>
    api.get('/agents').then((res) => res.data),
};

export const dashboardApi = {
  getData: (): Promise<DashboardData> =>
    api.get('/dashboard').then((res) => res.data),
};
