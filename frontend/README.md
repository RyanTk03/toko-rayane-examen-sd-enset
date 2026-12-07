# Frontend bancaire

Interface React/TypeScript pour consulter les bénéficiaires et les virements via Spring Cloud Gateway.

## Démarrage

Prérequis : Node.js 20 ou supérieur.

```bash
cd frontend
npm install
cp .env.example .env
npm run dev
```

Vite démarre par défaut sur `http://localhost:5173`. L’URL de la Gateway est définie par `VITE_API_BASE_URL` dans `.env` (par défaut `http://localhost:9999`). Cette variable ne contient aucun secret.

Pour générer la version de production :

```bash
npm run build
npm run preview
```

## APIs utilisées

Les requêtes du navigateur ciblent exclusivement la Gateway :

- `GET /api/beneficiaries`
- `GET /transfers`

La configuration de `gateway-service` relaie ces chemins vers les services configurés par `BENEFICIARY_SERVICE_URL` (par défaut `http://localhost:8081`) et `TRANSFER_SERVICE_URL` (par défaut `http://localhost:8082`). Les noms, types et statuts affichés suivent les DTOs existants ; le montant n’est associé à aucune devise car le contrat n’en expose pas.

Le dashboard calcule ses compteurs à partir des listes retournées par les APIs, sans statistiques fictives. Les écrans présentent les états de chargement, d’erreur et de liste vide.

## Assistant bancaire

Le dépôt ne fournit actuellement aucun endpoint REST chatbot ni contrat de requête/réponse. L’écran de l’assistant indique donc explicitement son indisponibilité et n’envoie aucune requête ni identifiant de conversation inventé. Il pourra être connecté lorsque le backend exposera un contrat réel.