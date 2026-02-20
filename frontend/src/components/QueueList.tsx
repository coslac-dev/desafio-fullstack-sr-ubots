import React from 'react';
import { AttendanceResponse, SubjectLabels } from '../types';
import './QueueList.css';

interface QueueListProps {
  attendances: AttendanceResponse[];
  onRefresh: () => void;
}

const QueueList: React.FC<QueueListProps> = ({ attendances }) => {
  const formatTime = (dateStr: string) => {
    const date = new Date(dateStr);
    return date.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' });
  };

  return (
    <div className="queue-list">
      <h4>Fila de Espera ({attendances.length})</h4>
      <div className="queue-items">
        {attendances.map((att, index) => (
          <div key={att.id} className="queue-item">
            <span className="queue-position">#{index + 1}</span>
            <div className="queue-info">
              <span className="queue-customer">{att.customerName}</span>
              <span className="queue-subject">{SubjectLabels[att.subject]}</span>
            </div>
            <span className="queue-time">{formatTime(att.createdAt)}</span>
          </div>
        ))}
      </div>
    </div>
  );
};

export default QueueList;
