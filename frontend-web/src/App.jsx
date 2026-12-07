import React, { useCallback, useEffect, useState } from 'react';
import { api } from './services/api';
import Dashboard from './components/Dashboard';
import BeneficiairesPage from './components/BeneficiairesPage';
import VirementsPage from './components/VirementsPage';
import ChatBotPage from './components/ChatBotPage';

export default function App() {
  const [activeTab, setActiveTab] = useState('dashboard');
  const [beneficiaires, setBeneficiaires] = useState([]);
  const [virements, setVirements] = useState([]);
  const [globalError, setGlobalError] = useState('');

  const loadData = useCallback(async () => {
    setGlobalError('');
    try {
      const [bData, vData] = await Promise.all([
        api.getBeneficiaires(),
        api.getVirements()
      ]);
      setBeneficiaires(Array.isArray(bData) ? bData : []);
      setVirements(Array.isArray(vData) ? vData : []);
    } catch (err) {
      setGlobalError(`Connexion API Gateway impossible : ${err.message}`);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-logo">EB</div>
          <div>
            <div className="brand-title">ENSET Bank</div>
            <div className="brand-sub">POC Microservices</div>
          </div>
        </div>

        <nav className="nav">
          <button
            className={`nav-item ${activeTab === 'dashboard' ? 'active' : ''}`}
            onClick={() => setActiveTab('dashboard')}
          >
            Tableau de bord
          </button>
          <button
            className={`nav-item ${activeTab === 'beneficiaires' ? 'active' : ''}`}
            onClick={() => setActiveTab('beneficiaires')}
          >
            Bénéficiaires ({beneficiaires.length})
          </button>
          <button
            className={`nav-item ${activeTab === 'virements' ? 'active' : ''}`}
            onClick={() => setActiveTab('virements')}
          >
            Virements ({virements.length})
          </button>
          <button
            className={`nav-item ${activeTab === 'chatbot' ? 'active' : ''}`}
            onClick={() => setActiveTab('chatbot')}
          >
            Assistant IA (MCP)
          </button>
        </nav>

        <div className="sidebar-footer">
          <div>Passerelle API</div>
          <div className="mono small">http://localhost:8080</div>
        </div>
      </aside>

      <main className="main-content">
        {globalError && <div className="alert alert-error">{globalError}</div>}

        {activeTab === 'dashboard' && (
          <Dashboard
            beneficiaires={beneficiaires}
            virements={virements}
            onNavigate={setActiveTab}
            onRefresh={loadData}
          />
        )}
        {activeTab === 'beneficiaires' && (
          <BeneficiairesPage beneficiaires={beneficiaires} onRefresh={loadData} />
        )}
        {activeTab === 'virements' && (
          <VirementsPage
            virements={virements}
            beneficiaires={beneficiaires}
            onRefresh={loadData}
          />
        )}
        {activeTab === 'chatbot' && <ChatBotPage />}
      </main>
    </div>
  );
}
