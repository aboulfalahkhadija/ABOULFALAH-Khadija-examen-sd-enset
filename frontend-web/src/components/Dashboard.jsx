import React from 'react';

export default function Dashboard({ beneficiaires, virements, onNavigate, onRefresh }) {
  const totalMontant = virements.reduce((sum, v) => sum + (Number(v.montant) || 0), 0);
  const executedCount = virements.filter((v) => v.statut === 'EXECUTED').length;
  const pendingCount = virements.filter((v) => v.statut === 'PENDING').length;
  const canceledOrRejected = virements.filter(
    (v) => v.statut === 'CANCELED' || v.statut === 'REJECTED'
  ).length;

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1>Tableau de bord</h1>
          <p className="subtitle">
            Vue synthétique de l&apos;application bancaire distribuée (CQRS / Event Sourcing &amp; MCP)
          </p>
        </div>
        <button className="btn btn-secondary" onClick={onRefresh}>
          Actualiser
        </button>
      </div>

      <div className="kpi-grid">
        <div className="kpi-card">
          <span className="kpi-label">Bénéficiaires</span>
          <strong className="kpi-value">{beneficiaires.length}</strong>
          <span className="kpi-meta">Personnes physiques &amp; morales</span>
        </div>
        <div className="kpi-card">
          <span className="kpi-label">Total Virements</span>
          <strong className="kpi-value">{virements.length}</strong>
          <span className="kpi-meta">{pendingCount} en attente</span>
        </div>
        <div className="kpi-card">
          <span className="kpi-label">Volume Cumulé</span>
          <strong className="kpi-value">
            {totalMontant.toLocaleString('fr-FR', { minimumFractionDigits: 2 })} DH
          </strong>
          <span className="kpi-meta">{executedCount} exécutés</span>
        </div>
        <div className="kpi-card">
          <span className="kpi-label">Rejetés / Annulés</span>
          <strong className="kpi-value">{canceledOrRejected}</strong>
          <span className="kpi-meta">Transitions terminales</span>
        </div>
      </div>

      <div className="two-col">
        <div className="card">
          <div className="card-header">
            <h2>Bénéficiaires récents</h2>
            <button className="btn btn-link" onClick={() => onNavigate('beneficiaires')}>
              Gérer &rarr;
            </button>
          </div>
          {beneficiaires.length === 0 ? (
            <p className="empty-state">Aucun bénéficiaire enregistré pour le moment.</p>
          ) : (
            <ul className="compact-list">
              {beneficiaires.slice(0, 5).map((b) => (
                <li key={b.id} className="compact-item">
                  <div>
                    <strong>
                      {b.nom} {b.prenom}
                    </strong>
                    <div className="mono small">{b.rib}</div>
                  </div>
                  <span className={`badge badge-${b.type.toLowerCase()}`}>{b.type}</span>
                </li>
              ))}
            </ul>
          )}
        </div>

        <div className="card">
          <div className="card-header">
            <h2>Derniers virements</h2>
            <button className="btn btn-link" onClick={() => onNavigate('virements')}>
              Gérer &rarr;
            </button>
          </div>
          {virements.length === 0 ? (
            <p className="empty-state">Aucun virement enregistré pour le moment.</p>
          ) : (
            <ul className="compact-list">
              {virements.slice(0, 5).map((v) => (
                <li key={v.id} className="compact-item">
                  <div>
                    <strong>{Number(v.montant).toLocaleString('fr-FR')} DH</strong>
                    <div className="small muted">{v.description || v.type}</div>
                  </div>
                  <span className={`badge badge-${v.statut.toLowerCase()}`}>{v.statut}</span>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>
    </div>
  );
}
