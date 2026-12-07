interface FeedbackProps {
  title: string;
  message: string;
  kind?: "error" | "empty" | "info";
}

export default function Feedback({ title, message, kind = "empty" }: FeedbackProps) {
  return (
    <div className={`feedback-panel feedback-${kind}`} role={kind === "error" ? "alert" : "status"}>
      <span className="feedback-icon" aria-hidden="true">
        {kind === "error" ? "!" : kind === "info" ? "i" : "—"}
      </span>
      <div>
        <h3>{title}</h3>
        <p>{message}</p>
      </div>
    </div>
  );
}