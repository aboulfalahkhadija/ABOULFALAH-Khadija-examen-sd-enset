const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    },
    ...options
  });

  const text = await response.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = { message: text };
  }

  if (!response.ok) {
    const errorMessage =
      (data && (data.error || data.message)) ||
      `Erreur HTTP ${response.status}`;
    throw new Error(errorMessage);
  }
  return data;
}

export const api = {
  // Bénéficiaires
  getBeneficiaires: () => request('/api/beneficiaires/queries'),
  createBeneficiaire: (payload) =>
    request('/api/beneficiaires/commands/create', {
      method: 'POST',
      body: JSON.stringify(payload)
    }),
  getBeneficiaireEvents: (id) =>
    request(`/api/beneficiaires/commands/events/${id}`),

  // Virements
  getVirements: () => request('/api/virements/queries'),
  createVirement: (payload) =>
    request('/api/virements/commands/create', {
      method: 'POST',
      body: JSON.stringify(payload)
    }),
  updateVirementStatus: (id, statut) =>
    request(`/api/virements/commands/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ statut })
    }),
  getVirementEvents: (id) =>
    request(`/api/virements/commands/events/${id}`),

  // Assistant IA (MCP)
  getChatTools: () => request('/api/chat/tools'),
  askChatBot: (question) =>
    request('/api/chat/ask', {
      method: 'POST',
      body: JSON.stringify({ question })
    })
};
