export type TransferStatus = "PENDING" | "EXECUTED" | "REJECTED" | "CANCELED";
export type TransferType = "NORMAL" | "INSTANTANEOUS";

export interface Transfer {
  id: string;
  beneficiaryId: string;
  sourceRib: string;
  amount: number;
  description: string;
  date: string;
  type: TransferType;
  status: TransferStatus;
}