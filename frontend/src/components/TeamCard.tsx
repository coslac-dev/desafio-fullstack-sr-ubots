import React from 'react';
import { TeamDashboard, TeamType } from '../types';
import AgentBadge from './AgentBadge';
import QueueList from './QueueList';
import './TeamCard.css';

interface TeamCardProps {
  team: TeamDashboard;
  onRefresh: () => void;
}

const teamColors: Record<TeamType, string> = {
  [TeamType.CARTOES]: '#3b82f6',
  [TeamType.EMPRESTIMOS]: '#10b981',
  [TeamType.OUTROS]: '#8b5cf6',
};

const TeamCard: React.FC<TeamCardProps> = ({ team, onRefresh }) => {
  const color = teamColors[team.teamType];

  return (
    <div className="team-card" style={{ borderTopColor: color }}>
      <div className="team-header">
        <div>
          <h3 className="team-name">{team.teamName}</h3>
          <div className="team-stats">
            <span className="stat">
              <span className="stat-value" style={{ color }}>{team.availableAgents}</span>
              <span className="stat-label">/{team.totalAgents} disponíveis</span>
            </span>
          </div>
        </div>
      </div>

      <div className="team-metrics">
        <div className="metric">
          <span className="metric-value progress">{team.attendancesInProgress}</span>
          <span className="metric-label">Em atendimento</span>
        </div>
        <div className="metric">
          <span className="metric-value waiting">{team.attendancesWaiting}</span>
          <span className="metric-label">Na fila</span>
        </div>
      </div>

      <div className="team-agents">
        <h4>Atendentes</h4>
        <div className="agents-list">
          {team.agents.map((agent) => (
            <AgentBadge
              key={agent.id}
              agent={agent}
              color={color}
              onRefresh={onRefresh}
            />
          ))}
        </div>
      </div>

      {team.queuedAttendances.length > 0 && (
        <QueueList attendances={team.queuedAttendances} onRefresh={onRefresh} />
      )}
    </div>
  );
};

export default TeamCard;
