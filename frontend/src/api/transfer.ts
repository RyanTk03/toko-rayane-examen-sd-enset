import { api } from "./client";
import type { Transfer } from "../types/transfer";

export async function getTransfers(): Promise<Transfer[]> {
  const response = await api.get<Transfer[]>("/transfers");
  return response.data;
}