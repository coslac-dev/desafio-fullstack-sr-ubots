import React, { useState, useEffect, useCallback } from 'react';
import { DashboardData } from './types';
import { dashboardApi } from './services/api';
import { connectWebSocket, disconnectWebSocket } from './services/websocket';
import Dashboard from './components/Dashboard';
import NewAttendanceForm from './components/NewAttendanceForm';
import './App.css';

function App() {
  const [dashboardData, setDashboardData] = useState<DashboardData | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchDashboard = useCallback(async () => {
    try {
      const data = await dashboardApi.getData();
      setDashboardData(data);
      setError(null);
    } catch (err) {
      setError('Erro ao carregar dados do dashboard. Verifique se o backend está rodando.');
      console.error('Erro ao buscar dashboard:', err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchDashboard();

    const client = connectWebSocket((data) => {
      setDashboardData(data);
    });

    // Polling como fallback a cada 5 segundos
    const interval = setInterval(fetchDashboard, 5000);

    return () => {
      disconnectWebSocket();
      clearInterval(interval);
    };
  }, [fetchDashboard]);

  return (
    <div className="app">
      <header className="app-header">
        <div className="header-content">
          <h1>FlowPay</h1>
          <p className="header-subtitle">Dashboard de Atendimentos</p>
        </div>
      </header>

      <main className="app-main">
        {error && (
          <div className="error-banner">
            <span className="error-icon">!</span>
            {error}
          </div>
        )}

        <NewAttendanceForm onCreated={fetchDashboard} />

        {loading ? (
          <div className="loading">
            <div className="spinner" />
            <p>Carregando dados...</p>
          </div>
        ) : dashboardData ? (
          <Dashboard data={dashboardData} onRefresh={fetchDashboard} />
        ) : null}
      </main>
    </div>
  );
}

export default App;
