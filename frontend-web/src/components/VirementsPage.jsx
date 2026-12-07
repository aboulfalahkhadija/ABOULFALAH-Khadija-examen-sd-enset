import React, { useState } from 'react';
import { api } from '../services/api';

const SAMPLE_ACCOUNTS = [
  { label: 'ABOULFALAH Khadija (50 000 DH)', rib: '230780123456789012345678' },
  { label: 'YOUSSFI Mohamed (80 000 DH)', rib: '011780555666777888999000' },
  { label: 'MAHRACH Loubna (25 000 DH)', rib: '007780987654321098765432' },
  { label: 'Compte test faible solde (500 DH)', rib: '999000000000000000000001' }
];

const INITIAL_FORM = {
  beneficiaireId: '',
  ribCompteDebite: '230780123456789012345678',
  montant: '',
  description: '',
  type: 'INSTANTANE'
};

export default function VirementsPage({ virements, beneficiaires, onRefresh }) {
  const [form, setForm] = useState(INITIAL_FORM);
  const [filterStatut, setFilterStatut] = useState('ALL');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [eventsModal, setEventsModal] = useState(null);

  const beneficiaireMap = Object.fromEntries(
    beneficiaires.map((b) => [b.id, `${b.nom} ${b.prenom}`])
  );

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);
    try {
      const payload = {
        ...form,
        montant: parseFloat(form.montant)
      };
      const res = await api.createVirement(payload);
      setSuccess(`Virement créé avec statut PENDING (ID : ${res.id})`);
      setForm({ ...INITIAL_FORM, beneficiaireId: form.beneficiaireId });
      setTimeout(() => onRefresh(), 350);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleTransition = async (id, statut) => {
    setError('');
    setSuccess('');
    try {
      await api.updateVirementStatus(id, statut);
      setSuccess(`Statut du virement mis à jour vers ${statut}`);
      setTimeout(() => onRefresh(), 350);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleViewEvents = async (virement) => {
    try {
      const events = await api.getVirementEvents(virement.id);
      setEventsModal({ title: `Virement ${virement.id.slice(0, 8)}...`, events });
    } catch (err) {
      setError(err.message);
    }
  };

  const filtered =
    filterStatut === 'ALL'
      ? virements
      : virements.filter((v) => v.statut === filterStatut);

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1>Gestion des Virements</h1>
          <p className="subtitle">
            Règles métier : montant &gt; 100 DH, vérification du solde et transitions d&apos;état contrôlées
          </p>
        </div>
        <button className="btn btn-secondary" onClick={onRefresh}>
          Actualiser
        </button>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card">
        <h2>Initier un virement</h2>
        <form onSubmit={handleSubmit} className="form-grid">
          <div className="form-group">
            <label>Bénéficiaire</label>
            <select
              value={form.beneficiaireId}
              onChange={(e) => setForm({ ...form, beneficiaireId: e.target.value })}
              required
            >
              <option value="">-- Sélectionner un bénéficiaire --</option>
              {beneficiaires.map((b) => (
                <option key={b.id} value={b.id}>
                  {b.nom} {b.prenom} ({b.type})
                </option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label>Compte débité (RIB source)</label>
            <select
              value={form.ribCompteDebite}
              onChange={(e) => setForm({ ...form, ribCompteDebite: e.target.value })}
            >
              {SAMPLE_ACCOUNTS.map((acc) => (
                <option key={acc.rib} value={acc.rib}>
                  {acc.label} — {acc.rib}
                </option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label>Montant (DH — strictement &gt; 100)</label>
            <input
              type="number"
              step="0.01"
              placeholder="ex: 2500"
              value={form.montant}
              onChange={(e) => setForm({ ...form, montant: e.target.value })}
              required
            />
          </div>
          <div className="form-group">
            <label>Type de virement</label>
            <select
              value={form.type}
              onChange={(e) => setForm({ ...form, type: e.target.value })}
            >
              <option value="NORMAL">NORMAL</option>
              <option value="INSTANTANE">INSTANTANE</option>
            </select>
          </div>
          <div className="form-group full-width">
            <label>Description</label>
            <input
              type="text"
              placeholder="ex: Règlement facture ou virement mensuel"
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
            />
          </div>
          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? 'Envoi...' : 'Créer le virement'}
            </button>
          </div>
        </form>
      </div>

      <div className="card">
        <div className="card-header">
          <h2>Historique des virements ({filtered.length})</h2>
          <div className="filter-pills">
            {['ALL', 'PENDING', 'EXECUTED', 'REJECTED', 'CANCELED'].map((st) => (
              <button
                key={st}
                className={`pill ${filterStatut === st ? 'active' : ''}`}
                onClick={() => setFilterStatut(st)}
              >
                {st === 'ALL' ? 'Tous' : st}
              </button>
            ))}
          </div>
        </div>

        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Bénéficiaire</th>
                <th>RIB Débité</th>
                <th>Montant</th>
                <th>Type</th>
                <th>Description</th>
                <th>Statut</th>
                <th>Actions / Transitions</th>
              </tr>
            </thead>
            <tbody>
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan="7" className="empty-state">
                    Aucun virement trouvé.
                  </td>
                </tr>
              ) : (
                filtered.map((v) => (
                  <tr key={v.id}>
                    <td>
                      <strong>{beneficiaireMap[v.beneficiaireId] || v.beneficiaireId}</strong>
                    </td>
                    <td className="mono small">{v.ribCompteDebite}</td>
                    <td>
                      <strong>{Number(v.montant).toLocaleString('fr-FR')} DH</strong>
                    </td>
                    <td>{v.type}</td>
                    <td>{v.description || '-'}</td>
                    <td>
                      <span className={`badge badge-${v.statut.toLowerCase()}`}>{v.statut}</span>
                    </td>
                    <td>
                      <div className="action-row">
                        {v.statut === 'PENDING' && (
                          <>
                            <button
                              className="btn btn-sm btn-success"
                              onClick={() => handleTransition(v.id, 'EXECUTED')}
                            >
                              Exécuter
                            </button>
                            <button
                              className="btn btn-sm btn-warning"
                              onClick={() => handleTransition(v.id, 'REJECTED')}
                            >
                              Rejeter
                            </button>
                            <button
                              className="btn btn-sm btn-danger"
                              onClick={() => handleTransition(v.id, 'CANCELED')}
                            >
                              Annuler
                            </button>
                          </>
                        )}
                        <button
                          className="btn btn-sm btn-secondary"
                          onClick={() => handleViewEvents(v)}
                        >
                          Events
                        </button>
                      </div>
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
