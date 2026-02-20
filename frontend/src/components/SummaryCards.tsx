import React from 'react';
import { DashboardData } from '../types';
import './SummaryCards.css';

interface SummaryCardsProps {
  data: DashboardData;
}

const SummaryCards: React.FC<SummaryCardsProps> = ({ data }) => {
  const total = data.totalAttendancesInProgress + data.totalAttendancesWaiting + data.totalAttendancesCompleted;

  return (
    <div className="summary-cards">
      <div className="summary-card card-total">
        <div className="card-value">{total}</div>
        <div className="card-label">Total de Atendimentos</div>
      </div>
      <div className="summary-card card-progress">
        <div className="card-value">{data.totalAttendancesInProgress}</div>
        <div className="card-label">Em Atendimento</div>
      </div>
      <div className="summary-card card-waiting">
        <div className="card-value">{data.totalAttendancesWaiting}</div>
        <div className="card-label">Na Fila</div>
      </div>
      <div className="summary-card card-completed">
        <div className="card-value">{data.totalAttendancesCompleted}</div>
        <div className="card-label">Finalizados</div>
      </div>
    </div>
  );
};

export default SummaryCards;
