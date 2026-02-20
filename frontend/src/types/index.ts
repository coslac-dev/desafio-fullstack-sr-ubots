export enum Subject {
  PROBLEMAS_CARTAO = 'PROBLEMAS_CARTAO',
  CONTRATACAO_EMPRESTIMO = 'CONTRATACAO_EMPRESTIMO',
  OUTROS = 'OUTROS',
}

export enum AttendanceStatus {
  WAITING = 'WAITING',
  IN_PROGRESS = 'IN_PROGRESS',
  COMPLETED = 'COMPLETED',
}

export enum TeamType {
  CARTOES = 'CARTOES',
  EMPRESTIMOS = 'EMPRESTIMOS',
  OUTROS = 'OUTROS',
}

export interface AttendanceRequest {
  customerName: string;
  customerEmail: string;
  subject: Subject;
}

export interface AttendanceResponse {
  id: number;
  customerName: string;
  customerEmail: string;
  subject: Subject;
  status: AttendanceStatus;
  agentName: string | null;
  teamName: string;
  createdAt: string;
  startedAt: string | null;
  completedAt: string | null;
}

export interface AgentResponse {
  id: number;
  name: string;
  teamType: TeamType;
  teamName: string;
  activeAttendances: number;
  available: boolean;
}

export interface TeamDashboard {
  teamId: number;
  teamName: string;
  teamType: TeamType;
  totalAgents: number;
  availableAgents: number;
  attendancesInProgress: number;
  attendancesWaiting: number;
  agents: AgentResponse[];
  queuedAttendances: AttendanceResponse[];
}

export interface DashboardData {
  totalAttendancesInProgress: number;
  totalAttendancesWaiting: number;
  totalAttendancesCompleted: number;
  teams: TeamDashboard[];
}

export const SubjectLabels: Record<Subject, string> = {
  [Subject.PROBLEMAS_CARTAO]: 'Problemas com cartão',
  [Subject.CONTRATACAO_EMPRESTIMO]: 'Contratação de empréstimo',
  [Subject.OUTROS]: 'Outros assuntos',
};

export const StatusLabels: Record<AttendanceStatus, string> = {
  [AttendanceStatus.WAITING]: 'Aguardando',
  [AttendanceStatus.IN_PROGRESS]: 'Em atendimento',
  [AttendanceStatus.COMPLETED]: 'Finalizado',
};

export const TeamTypeLabels: Record<TeamType, string> = {
  [TeamType.CARTOES]: 'Time Cartões',
  [TeamType.EMPRESTIMOS]: 'Time Empréstimos',
  [TeamType.OUTROS]: 'Time Outros Assuntos',
};
