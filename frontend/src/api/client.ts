import axios from "axios";

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "http://localhost:9999",
  headers: {
    "Content-Type": "application/json",
  },
});

export function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    if (error.response) {
      return `Le serveur a répondu avec le code ${error.response.status}.`;
    }
    return "La passerelle est injoignable. Vérifiez qu’elle est démarrée et réessayez.";
  }

  return "Une erreur inattendue est survenue.";
}