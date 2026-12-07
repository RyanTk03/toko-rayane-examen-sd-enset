interface LoadingProps {
  label?: string;
}

export default function Loading({ label = "Chargement des données…" }: LoadingProps) {
  return (
    <div className="state-panel" role="status">
      <span className="loading-spinner" aria-hidden="true" />
      <span>{label}</span>
    </div>
  );
}