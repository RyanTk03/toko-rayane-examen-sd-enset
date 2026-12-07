import Feedback from "../components/Feedback";
import PageHeading from "../components/PageHeading";

export default function Chat() {
  return (
    <>
      <PageHeading
        eyebrow="À VOTRE ÉCOUTE"
        title="Assistant bancaire"
        description="Posez vos questions à votre assistant bancaire."
      />

      <section className="chat-card" aria-label="Assistant bancaire indisponible">
        <div className="chat-header">
          <span className="assistant-avatar" aria-hidden="true">✳</span>
          <div>
            <h2>Assistant bancaire</h2>
            <span className="chat-status"><span className="status-indicator" /> Service indisponible</span>
          </div>
        </div>

        <div className="chat-body">
          <div className="assistant-message">
            <span className="message-avatar" aria-hidden="true">✳</span>
            <p>Le service de conversation n’est pas encore disponible : aucun endpoint chatbot n’est exposé par le backend.</p>
          </div>
          <Feedback
            kind="info"
            title="Conversation désactivée"
            message="Aucune requête ne sera envoyée tant qu’un endpoint et son contrat ne seront pas configurés."
          />
        </div>

        <form className="chat-composer" onSubmit={(event) => event.preventDefault()}>
          <label className="visually-hidden" htmlFor="chat-message">Votre message</label>
          <input id="chat-message" type="text" placeholder="Assistant indisponible" disabled />
          <button type="submit" disabled aria-label="Envoyer le message">↑</button>
        </form>
      </section>
    </>
  );
}