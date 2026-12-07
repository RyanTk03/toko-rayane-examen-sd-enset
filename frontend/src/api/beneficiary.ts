import { api } from "./client";
import type { Beneficiary } from "../types/beneficiary";

export async function getBeneficiaries(): Promise<Beneficiary[]> {
  const response = await api.get<Beneficiary[]>("/api/beneficiaries");
  return response.data;
}