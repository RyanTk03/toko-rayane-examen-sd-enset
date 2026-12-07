import { useEffect, useState } from "react";
import { getErrorMessage } from "../api/client";
import { getTransfers } from "../api/transfer";
import Feedback from "../components/Feedback";
import Loading from "../components/Loading";
import PageHeading from "../components/PageHeading";
import StatusBadge from "../components/StatusBadge";
import { formatAmount, formatDate } from "../lib/format";
import type { Transfer } from "../types/transfer";

export default function Transfers() {
  const [transfers, setTransfers] = useState<Transfer[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    getTransfers()
      .then((result) => {
        if (active) setTransfers(result);
      })
      .catch((requestError: unknown) => {
        if (active) setError(getErrorMessage(requestError));
      });

    return () => {
      active = false;
    };
  }, []);

  return (
    <>
      <PageHeading
        eyebrow="VOS OPÉRATIONS"
        title="Virements"
        description="Consultez les virements et leur statut."
      />

      <section className="content-card">
        <div className="section-heading">
          <div>
            <h2>Historique des virements</h2>
            {transfers && <p>{transfers.length} opération{transfers.length > 1 ? "s" : ""}</p>}
          </div>
        </div>

        {error && <Feedback kind="error" title="Impossible de charger les virements" message={error} />}
        {!error && !transfers && <Loading />}
        {transfers?.length === 0 && (
          <Feedback title="Aucun virement" message="Aucun virement n’est disponible pour le moment." />
        )}
        {!!transfers?.length && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th scope="col">Identifiant</th>
                  <th scope="col">Bénéficiaire</th>
                  <th scope="col">Montant</th>
                  <th scope="col">Date</th>
                  <th scope="col">Statut</th>
                </tr>
              </thead>
              <tbody>
                {transfers.map((transfer) => (
                  <tr key={transfer.id}>
                    <td className="id-cell">{transfer.id}</td>
                    <td className="id-cell">{transfer.beneficiaryId}</td>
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
  );
}