import { useEffect, useState } from "react";
import { getBeneficiaries } from "../api/beneficiary";
import { getErrorMessage } from "../api/client";
import Feedback from "../components/Feedback";
import Loading from "../components/Loading";
import PageHeading from "../components/PageHeading";
import type { Beneficiary } from "../types/beneficiary";

export default function Beneficiaries() {
  const [beneficiaries, setBeneficiaries] = useState<Beneficiary[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    getBeneficiaries()
      .then((result) => {
        if (active) setBeneficiaries(result);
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
        eyebrow="VOTRE CARNET"
        title="Bénéficiaires"
        description="Consultez les bénéficiaires enregistrés dans votre espace."
      />

      <section className="content-card">
        <div className="section-heading">
          <div>
            <h2>Liste des bénéficiaires</h2>
            {beneficiaries && <p>{beneficiaries.length} bénéficiaire{beneficiaries.length > 1 ? "s" : ""}</p>}
          </div>
        </div>

        {error && <Feedback kind="error" title="Impossible de charger les bénéficiaires" message={error} />}
        {!error && !beneficiaries && <Loading />}
        {beneficiaries?.length === 0 && (
          <Feedback title="Aucun bénéficiaire" message="La liste des bénéficiaires est actuellement vide." />
        )}
        {!!beneficiaries?.length && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th scope="col">Identifiant</th>
                  <th scope="col">Nom</th>
                  <th scope="col">E-mail</th>
                  <th scope="col">Type de personne</th>
                </tr>
              </thead>
              <tbody>
                {beneficiaries.map((beneficiary) => (
                  <tr key={beneficiary.id}>
                    <td className="id-cell">{beneficiary.id}</td>
                    <td className="primary-cell">{beneficiary.name}</td>
                    <td>{beneficiary.email}</td>
                    <td><span className="type-label">{beneficiary.personType}</span></td>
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