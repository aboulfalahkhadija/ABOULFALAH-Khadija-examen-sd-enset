import React, { useEffect, useState } from 'react';
import { api } from '../services/api';

const QUICK_PROMPTS = [
  'Liste tous les bénéficiaires enregistrés avec leur RIB et type.',
  'Quel est le RIB de ABOULFALAH Khadija ?',
  'Donne-moi un résumé statistique de tous les virements.',
  'Quels sont les virements avec le statut EXECUTED ?'
];

export default function ChatBotPage() {
  const [messages, setMessages] = useState([
    {
      role: 'assistant',
      text: 'Bonjour ! Je suis votre assistant bancaire connecté via MCP aux microservices bénéficiaires et virements (partie lecture). Comment puis-je vous aider ?'
    }
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [tools, setTools] = useState([]);

  useEffect(() => {
    api
      .getChatTools()
      .then((data) => setTools(Array.isArray(data) ? data : []))
      .catch(() => setTools([]));
  }, []);

  const sendQuestion = async (questionText) => {
    const trimmed = questionText.trim();
    if (!trimmed || loading) return;

    setMessages((prev) => [...prev, { role: 'user', text: trimmed }]);
    setInput('');
    setLoading(true);

    try {
      const res = await api.askChatBot(trimmed);
      setMessages((prev) => [...prev, { role: 'assistant', text: res.answer }]);
    } catch (err) {
      setMessages((prev) => [
        ...prev,
        { role: 'assistant', text: `Erreur lors de la requête : ${err.message}`, isError: true }
      ]);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    sendQuestion(input);
  };

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1>Assistant Conversationnel IA (MCP)</h1>
          <p className="subtitle">
            Interroge la partie lecture des microservices via le protocole Model Context Protocol
          </p>
        </div>
        <span className="badge badge-executed">
          {tools.length} outil{tools.length > 1 ? 's' : ''} MCP connecté{tools.length > 1 ? 's' : ''}
        </span>
      </div>

      {tools.length > 0 && (
        <div className="tools-bar">
          {tools.map((t) => (
            <span key={t.name} className="tool-chip" title={t.description}>
              {t.name}
            </span>
          ))}
        </div>
      )}

      <div className="card chat-card">
        <div className="quick-prompts">
          {QUICK_PROMPTS.map((prompt) => (
            <button
              key={prompt}
              className="pill"
              onClick={() => sendQuestion(prompt)}
              disabled={loading}
            >
              {prompt}
            </button>
          ))}
        </div>

        <div className="chat-messages">
          {messages.map((msg, idx) => (
            <div
              key={idx}
              className={`chat-bubble ${msg.role} ${msg.isError ? 'error' : ''}`}
            >
              <div className="chat-role">
                {msg.role === 'user' ? 'Vous' : 'Assistant Bancaire MCP'}
              </div>
              <div className="chat-text">{msg.text}</div>
            </div>
          ))}
          {loading && (
            <div className="chat-bubble assistant">
              <div className="chat-role">Assistant Bancaire MCP</div>
              <div className="chat-text muted">Consultation des outils MCP en cours...</div>
            </div>
          )}
        </div>

        <form onSubmit={handleSubmit} className="chat-form">
          <input
            type="text"
            placeholder="Posez une question sur les bénéficiaires ou les virements..."
            value={input}
            onChange={(e) => setInput(e.target.value)}
            disabled={loading}
          />
          <button type="submit" className="btn btn-primary" disabled={loading || !input.trim()}>
            Envoyer
          </button>
        </form>
      </div>
    </div>
  );
}
