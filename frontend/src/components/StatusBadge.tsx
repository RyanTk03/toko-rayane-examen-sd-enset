import type { TransferStatus } from "../types/transfer";

const statusLabels: Record<TransferStatus, string> = {
  PENDING: "En attente",
  EXECUTED: "Exécuté",
  REJECTED: "Rejeté",
  CANCELED: "Annulé",
};

interface StatusBadgeProps {
  status: TransferStatus;
}

export default function StatusBadge({ status }: StatusBadgeProps) {
  return <span className={`status-badge status-${status.toLowerCase()}`}>{statusLabels[status]}</span>;
}