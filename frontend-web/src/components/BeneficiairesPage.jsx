import React, { useState } from 'react';
import { api } from '../services/api';

const INITIAL_FORM = {
  nom: '',
  prenom: '',
  rib: '',
  type: 'PHYSIQUE'
};

export default function BeneficiairesPage({ beneficiaires, onRefresh }) {
  const [form, setForm] = useState(INITIAL_FORM);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [eventsModal, setEventsModal] = useState(null);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);
    try {
      const res = await api.createBeneficiaire(form);
      setSuccess(`Bénéficiaire créé (ID : ${res.id})`);
      setForm(INITIAL_FORM);
      setTimeout(() => onRefresh(), 350);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleViewEvents = async (beneficiaire) => {
    try {
      const events = await api.getBeneficiaireEvents(beneficiaire.id);
      setEventsModal({ title: `${beneficiaire.nom} ${beneficiaire.prenom}`, events });
    } catch (err) {
      setError(err.message);
    }
  };

  const filtered = beneficiaires.filter((b) => {
    const q = search.toLowerCase();
    return (
      b.nom.toLowerCase().includes(q) ||
      b.prenom.toLowerCase().includes(q) ||
      b.rib.includes(q)
    );
  });

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1>Gestion des Bénéficiaires</h1>
          <p className="subtitle">Création par commande CQRS avec validation du RIB (24 chiffres)</p>
        </div>
        <button className="btn btn-secondary" onClick={onRefresh}>
          Actualiser
        </button>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card">
        <h2>Nouveau bénéficiaire</h2>
        <form onSubmit={handleSubmit} className="form-grid">
          <div className="form-group">
            <label>Nom</label>
            <input
              type="text"
              placeholder="ex: ABOULFALAH"
              value={form.nom}
              onChange={(e) => setForm({ ...form, nom: e.target.value })}
              required
            />
          </div>
          <div className="form-group">
            <label>Prénom</label>
            <input
              type="text"
              placeholder="ex: Khadija"
              value={form.prenom}
              onChange={(e) => setForm({ ...form, prenom: e.target.value })}
              required
            />
          </div>
          <div className="form-group">
            <label>RIB (24 chiffres)</label>
            <input
              type="text"
              placeholder="230780123456789012345678"
              value={form.rib}
              onChange={(e) => setForm({ ...form, rib: e.target.value })}
              required
            />
          </div>
          <div className="form-group">
            <label>Type de personne</label>
            <select
              value={form.type}
              onChange={(e) => setForm({ ...form, type: e.target.value })}
            >
              <option value="PHYSIQUE">PHYSIQUE</option>
              <option value="MORALE">MORALE</option>
            </select>
          </div>
          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? 'Création...' : 'Ajouter le bénéficiaire'}
            </button>
          </div>
        </form>
      </div>

      <div className="card">
        <div className="card-header">
          <h2>Liste des bénéficiaires ({filtered.length})</h2>
          <input
            type="text"
            className="search-input"
            placeholder="Rechercher par nom, prénom ou RIB..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>

        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Nom</th>
                <th>Prénom</th>
                <th>RIB</th>
                <th>Type</th>
                <th>Event Store</th>
              </tr>
            </thead>
            <tbody>
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan="5" className="empty-state">
                    Aucun bénéficiaire trouvé.
                  </td>
                </tr>
              ) : (
                filtered.map((b) => (
                  <tr key={b.id}>
                    <td><strong>{b.nom}</strong></td>
                    <td>{b.prenom}</td>
                    <td className="mono">{b.rib}</td>
                    <td>
                      <span className={`badge badge-${b.type.toLowerCase()}`}>{b.type}</span>
                    </td>
                    <td>
                      <button
                        className="btn btn-sm btn-secondary"
                        onClick={() => handleViewEvents(b)}
                      >
                        Événements
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {eventsModal && (
        <div className="modal-backdrop" onClick={() => setEventsModal(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="card-header">
              <h2>Event Store — {eventsModal.title}</h2>
              <button className="btn btn-sm btn-secondary" onClick={() => setEventsModal(null)}>
                Fermer
              </button>
            </div>
            <pre className="json-view">{JSON.stringify(eventsModal.events, null, 2)}</pre>
          </div>
        </div>
      )}
    </div>
  );
}
