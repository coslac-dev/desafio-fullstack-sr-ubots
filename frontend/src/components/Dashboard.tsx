import React from 'react';
import { DashboardData } from '../types';
import SummaryCards from './SummaryCards';
import TeamCard from './TeamCard';
import './Dashboard.css';

interface DashboardProps {
  data: DashboardData;
  onRefresh: () => void;
}

const Dashboard: React.FC<DashboardProps> = ({ data, onRefresh }) => {
  return (
    <div className="dashboard">
      <div className="dashboard-header">
        <h2>Visao Geral</h2>
        <button className="btn-refresh" onClick={onRefresh} title="Atualizar">
          Atualizar
        </button>
      </div>

      <SummaryCards data={data} />

      <h2 className="section-title">Times de Atendimento</h2>
      <div className="teams-grid">
        {data.teams.map((team) => (
          <TeamCard key={team.teamId} team={team} onRefresh={onRefresh} />
        ))}
      </div>
    </div>
  );
};

export default Dashboard;
