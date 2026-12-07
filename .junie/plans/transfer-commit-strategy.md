---
sessionId: session-261207-100024-15rm
---

# Commit Strategy

### Objectif
Découper les changements existants de `transfer-service` en commits cohérents par couche, plutôt qu’en commits par fichier. Aucun commit ne sera créé avant ton approbation explicite de la séquence.

### Ordre proposé
1. `build(transfer): integrate module and configure runtime` — `pom.xml`, `transfer-service/pom.xml`, `transfer-service/src/main/resources/application.properties`.
2. `feat(transfer): add Axon command model and aggregate` — commandes, événements, `TransferAggregate`, énumérations métier et exceptions du domaine.
3. `feat(transfer): add CQRS read projection` — requêtes, `TransferView`, `TransferRepository` et handlers de requête.
4. `feat(transfer): expose transfer REST API` — contrôleurs REST, DTO et gestion des erreurs/OpenAPI.

Les fichiers de tests actuellement modifiés ou ajoutés sont exclus de cette proposition conformément à « pas de test » ; ils ne seront ni modifiés ni supprimés. Ils resteront non commités jusqu’à décision explicite.

# Commit Boundaries

### Règles de regroupement
- Chaque commit contient les fichiers d’une couche complète et cohérente ; aucun commit ne correspond à un seul fichier.
- Les fichiers communs sont regroupés avec la couche qu’ils servent : énumérations et exceptions métier avec le command side ; DTO et handler d’erreurs avec l’API.
- Les changements Maven et `application.properties` forment ensemble le commit d’intégration/configuration.
- La séquence sera présentée pour approbation avant tout commit. Aucun test ne sera lancé dans le cadre de cette stratégie.

# Delivery Steps

### * Step 1: Commit d’intégration et de configuration
Le module `transfer-service` et sa configuration runtime sont regroupés dans un commit cohérent.
- Inclure `pom.xml`, `transfer-service/pom.xml` et `transfer-service/src/main/resources/application.properties`.
- Utiliser le message `build(transfer): integrate module and configure runtime`.
- Ne pas inclure les fichiers de tests.

###   Step 2: Commit du command side Axon
Le modèle de commande Axon et les règles métier du virement forment un commit fonctionnel autonome.
- Regrouper `CreateTransferCommand`, `UpdateTransferStatusCommand`, les deux événements et `TransferAggregate`.
- Inclure les énumérations `TransferType` et `TransferStatus` ainsi que les exceptions métier nécessaires.
- Utiliser le message `feat(transfer): add Axon command model and aggregate`.

###   Step 3: Commit du query side CQRS
La projection de lecture et les requêtes Axon sont regroupées dans un commit dédié.
- Inclure `TransferView`, `TransferRepository`, `GetAllTransfersQuery`, `GetTransferByIdQuery` et les handlers de requête présents.
- Utiliser le message `feat(transfer): add CQRS read projection`.

###   Step 4: Commit de l’API REST
Les endpoints de transfert, leurs contrats HTTP et le traitement des erreurs sont regroupés dans un commit API.
- Inclure les contrôleurs command/query, les DTO d’entrée et de sortie, `TransferExceptionHandler` et les annotations OpenAPI présentes.
- Utiliser le message `feat(transfer): expose transfer REST API`.
- Ne créer aucun commit avant approbation explicite de la séquence.