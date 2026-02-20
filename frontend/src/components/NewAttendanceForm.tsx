import React, { useState } from 'react';
import { Subject, SubjectLabels, AttendanceRequest } from '../types';
import { attendanceApi } from '../services/api';
import './NewAttendanceForm.css';

interface NewAttendanceFormProps {
  onCreated: () => void;
}

const NewAttendanceForm: React.FC<NewAttendanceFormProps> = ({ onCreated }) => {
  const [isOpen, setIsOpen] = useState(false);
  const [customerName, setCustomerName] = useState('');
  const [customerEmail, setCustomerEmail] = useState('');
  const [subject, setSubject] = useState<Subject>(Subject.PROBLEMAS_CARTAO);
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState<{ text: string; type: 'success' | 'error' } | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    setMessage(null);

    const request: AttendanceRequest = {
      customerName,
      customerEmail,
      subject,
    };

    try {
      const response = await attendanceApi.create(request);
      const statusMsg = response.status === 'IN_PROGRESS'
        ? `Atendimento #${response.id} atribuido a ${response.agentName}`
        : `Atendimento #${response.id} adicionado a fila de espera`;
      setMessage({ text: statusMsg, type: 'success' });
      setCustomerName('');
      setCustomerEmail('');
      onCreated();
    } catch (err) {
      setMessage({ text: 'Erro ao criar atendimento. Verifique os dados.', type: 'error' });
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="new-attendance">
      <button
        className="btn-toggle-form"
        onClick={() => setIsOpen(!isOpen)}
      >
        {isOpen ? 'Fechar' : '+ Novo Atendimento'}
      </button>

      {isOpen && (
        <form className="attendance-form" onSubmit={handleSubmit}>
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="customerName">Nome do Cliente</label>
              <input
                id="customerName"
                type="text"
                value={customerName}
                onChange={(e) => setCustomerName(e.target.value)}
                placeholder="Nome completo"
                required
              />
            </div>
            <div className="form-group">
              <label htmlFor="customerEmail">Email</label>
              <input
                id="customerEmail"
                type="email"
                value={customerEmail}
                onChange={(e) => setCustomerEmail(e.target.value)}
                placeholder="email@exemplo.com"
                required
              />
            </div>
            <div className="form-group">
              <label htmlFor="subject">Assunto</label>
              <select
                id="subject"
                value={subject}
                onChange={(e) => setSubject(e.target.value as Subject)}
              >
                {Object.entries(SubjectLabels).map(([key, label]) => (
                  <option key={key} value={key}>{label}</option>
                ))}
              </select>
            </div>
            <button type="submit" className="btn-submit" disabled={submitting}>
              {submitting ? 'Criando...' : 'Criar Atendimento'}
            </button>
          </div>

          {message && (
            <div className={`form-message ${message.type}`}>
              {message.text}
            </div>
          )}
        </form>
      )}
    </div>
  );
};

export default NewAttendanceForm;
