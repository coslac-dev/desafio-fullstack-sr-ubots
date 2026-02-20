import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { DashboardData } from '../types';

const WS_URL = process.env.REACT_APP_WS_URL || 'http://localhost:8080/ws';

let client: Client | null = null;

export const connectWebSocket = (onDashboardUpdate: (data: DashboardData) => void): Client => {
  if (client?.active) {
    client.deactivate();
  }

  client = new Client({
    webSocketFactory: () => new SockJS(WS_URL),
    reconnectDelay: 5000,
    heartbeatIncoming: 4000,
    heartbeatOutgoing: 4000,
    onConnect: () => {
      console.log('WebSocket conectado');
      client?.subscribe('/topic/dashboard', (message) => {
        const data: DashboardData = JSON.parse(message.body);
        onDashboardUpdate(data);
      });
    },
    onDisconnect: () => {
      console.log('WebSocket desconectado');
    },
    onStompError: (frame) => {
      console.error('Erro STOMP:', frame.headers['message']);
    },
  });

  client.activate();
  return client;
};

export const disconnectWebSocket = () => {
  if (client?.active) {
    client.deactivate();
    client = null;
  }
};
