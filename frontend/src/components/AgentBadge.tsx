import React, { useState, useEffect } from 'react';
import { AgentResponse, AttendanceResponse, SubjectLabels } from '../types';
import { attendanceApi } from '../services/api';
import './AgentBadge.css';

interface AgentBadgeProps {
  agent: AgentResponse;
  color: string;
  onRefresh: () => void;
}

const AgentBadge: React.FC<AgentBadgeProps> = ({ agent, color, onRefresh }) => {
  const [expanded, setExpanded] = useState(false);
  const [attendances, setAttendances] = useState<AttendanceResponse[]>([]);
  const [loading, setLoading] = useState(false);
  const capacityPercentage = (agent.activeAttendances / 3) * 100;

  // Carrega atendimentos quando expande
  useEffect(() => {
    const loadAttendances = async () => {
      if (expanded && agent.activeAttendances > 0) {
        try {
          setLoading(true);
          const data = await attendanceApi.listByAgent(agent.id);
          setAttendances(data);
        } catch (error) {
          console.error('Erro ao atualizar atendimentos:', error);
        } finally {
          setLoading(false);
        }
      } else if (expanded && agent.activeAttendances === 0) {
        setAttendances([]);
      }
    };

    loadAttendances();
  }, [expanded, agent.id, agent.activeAttendances]);

  const handleToggle = () => {
    setExpanded(!expanded);
  };

  const handleComplete = async (attendanceId: number) => {
    try {
      // Finaliza o atendimento
      await attendanceApi.complete(attendanceId);

      // Recarrega a lista de atendimentos imediatamente
      const updatedAttendances = await attendanceApi.listByAgent(agent.id);
      setAttendances(updatedAttendances);

      // Atualiza o dashboard completo
      onRefresh();
    } catch (error) {
      console.error('Erro ao finalizar atendimento:', error);
      alert('Erro ao finalizar atendimento. Tente novamente.');
    }
  };

  const formatTime = (dateStr: string | null) => {
    if (!dateStr) return '-';
    const date = new Date(dateStr);
    return date.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' });
  };

  return (
    <div className="agent-badge-container">
      <div
        className={`agent-badge ${agent.available ? 'available' : 'busy'} ${
          agent.activeAttendances > 0 ? 'clickable' : ''
        }`}
        onClick={agent.activeAttendances > 0 ? handleToggle : undefined}
        style={{ cursor: agent.activeAttendances > 0 ? 'pointer' : 'default' }}
      >
        <div className="agent-info">
          <span className="agent-name">{agent.name}</span>
          <span className="agent-count">
            {agent.activeAttendances}/3 atendimentos
            {agent.activeAttendances > 0 && (
              <span className="expand-icon">{expanded ? '▼' : '▶'}</span>
            )}
          </span>
        </div>
        <div className="capacity-bar">
          <div
            className="capacity-fill"
            style={{
              width: `${capacityPercentage}%`,
              backgroundColor: capacityPercentage >= 100 ? '#ef4444' : color,
            }}
          />
        </div>
      </div>

      {expanded && (
        <div className="attendances-list">
          {loading ? (
            <div className="loading">Carregando...</div>
          ) : attendances.length > 0 ? (
            <>
              {attendances.map((att) => (
                <div key={att.id} className="attendance-item">
                  <div className="attendance-info">
                    <div className="attendance-customer">
                      <strong>{att.customerName}</strong>
                    </div>
                    <div className="attendance-details">
                      <span className="attendance-subject">
                        {SubjectLabels[att.subject]}
                      </span>
                      <span className="attendance-time">
                        Desde {formatTime(att.startedAt)}
                      </span>
                    </div>
                  </div>
                  <button
                    className="btn-complete"
                    onClick={(e) => {
                      e.stopPropagation();
                      handleComplete(att.id);
                    }}
                    title="Finalizar atendimento"
                  >
                    ✓ Finalizar
                  </button>
                </div>
              ))}
            </>
          ) : (
            <div className="loading">Nenhum atendimento em andamento</div>
          )}
        </div>
      )}
    </div>
  );
};

export default AgentBadge;
