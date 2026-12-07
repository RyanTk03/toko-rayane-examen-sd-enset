import { useEffect, useState } from "react";
import { getBeneficiaries } from "../api/beneficiary";
import { getErrorMessage } from "../api/client";
import { getTransfers } from "../api/transfer";
import Feedback from "../components/Feedback";
import Loading from "../components/Loading";
import PageHeading from "../components/PageHeading";
import StatusBadge from "../components/StatusBadge";
import { formatAmount, formatDate } from "../lib/format";
import type { Beneficiary } from "../types/beneficiary";
import type { Transfer } from "../types/transfer";

interface DashboardData {
  beneficiaries: Beneficiary[];
  transfers: Transfer[];
}

export default function Dashboard() {
  const [data, setData] = useState<DashboardData | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    Promise.all([getBeneficiaries(), getTransfers()])
      .then(([beneficiaries, transfers]) => {
        if (active) setData({ beneficiaries, transfers });
      })
      .catch((requestError: unknown) => {
        if (active) setError(getErrorMessage(requestError));
      });

    return () => {
      active = false;
    };
  }, []);

  const recentTransfers = data?.transfers
    .slice()
    .sort((first, second) => {
      const firstDate = new Date(first.date).getTime();
      const secondDate = new Date(second.date).getTime();
      return (Number.isNaN(secondDate) ? 0 : secondDate) - (Number.isNaN(firstDate) ? 0 : firstDate);
    })
    .slice(0, 5);

  return (
    <>
      <PageHeading
        eyebrow="VOTRE ESPACE"
        title="Bonjour"
        description="Retrouvez ici un aperçu de vos bénéficiaires et de vos virements."
      />

      {error && <Feedback kind="error" title="Données indisponibles" message={error} />}
      {!error && !data && <Loading label="Récupération de vos données…" />}

      {data && (
        <>
          <section className="summary-grid" aria-label="Résumé du compte">
            <article className="summary-card">
              <div className="summary-card-top">
                <span className="summary-icon icon-green" aria-hidden="true">♧</span>
                <span className="summary-label">Bénéficiaires</span>
              </div>
              <p className="summary-value">{data.beneficiaries.length}</p>
              <p className="summary-note">Enregistrés dans votre espace</p>
            </article>
            <article className="summary-card">
              <div className="summary-card-top">
                <span className="summary-icon icon-sand" aria-hidden="true">⇄</span>
                <span className="summary-label">Virements</span>
              </div>
              <p className="summary-value">{data.transfers.length}</p>
              <p className="summary-note">Virements disponibles</p>
            </article>
          </section>

          <section className="content-card recent-card">
            <div className="section-heading">
              <div>
                <h2>Derniers virements</h2>
                <p>Les opérations les plus récentes</p>
              </div>
            </div>

            {recentTransfers?.length === 0 ? (
              <Feedback title="Aucun virement" message="Les virements apparaîtront ici lorsqu’ils seront disponibles." />
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th scope="col">Bénéficiaire</th>
                      <th scope="col">Montant</th>
                      <th scope="col">Date</th>
                      <th scope="col">Statut</th>
                    </tr>
                  </thead>
                  <tbody>
                    {recentTransfers?.map((transfer) => (
                      <tr key={transfer.id}>
                        <td>
                          <span className="primary-cell">{transfer.beneficiaryId}</span>
                          <span className="secondary-cell">{transfer.description}</span>
                        </td>
                        <td className="amount-cell">{formatAmount(transfer.amount)}</td>
                        <td>{formatDate(transfer.date)}</td>
                        <td><StatusBadge status={transfer.status} /></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </>
      )}
    </>
  );
}