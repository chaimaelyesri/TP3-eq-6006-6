# Questions: Suppression de compte utilisateur

### 1. Élaborer la stratégie d'essais pour la fonctionnalité de suppression de compte utilisateur.

Pour faciliter la correction, suivez le gabarit ci-dessous.

**TESTS FONCTIONS:**

_Chaque classe est testée seule : ses collaborateurs sont remplacés par des mocks (Mockito) ou sont de simples objets valeurs (`AccountUsername`, `HomePlanetName`). Aucun accès à l'API ni à la persistance._

`HomePlanetNameTest` (domaine)
- Valider que `Earth` écrit avec n'importe quelle casse (`Earth`, `EARTH`, `earth`, `eArTh`) est reconnu comme la Terre : test paramétré sur la seule fonction `isEarth`.
- Valider qu'une autre planète (`Mars`, `Earth2`, `Ear th`, ` Earth`) n'est pas reconnue comme la Terre : test paramétré sur la seule fonction `isEarth`, pour confirmer qu'on compare le nom complet sans espace ajouté.

`AccountTest` (domaine)
- Valider qu'un compte sans réservation et dont la planète n'est pas la Terre ne lance aucune exception lors de `validateCanBeDeleted` : seule la règle de suppression de l'objet `Account` est sollicitée.
- Valider qu'un compte ayant au moins une réservation lance une `AccountCannotBeDeletedException` : logique interne du compte, avec un `BookingId` ajouté directement.
- Valider qu'un compte dont la planète d'origine est la Terre lance une `AccountCannotBeDeletedException` : logique interne du compte isolée.

`AccountServiceTest` (application)
- Valider qu'un compte inexistant lance une `AccountNotFoundException` : le repository est un mock qui retourne `null`.
- Valider qu'un compte inexistant n'entraîne aucune suppression : on vérifie que `AccountRepository.delete` n'est jamais appelé (mock).
- Valider qu'un compte existant est d'abord validé puis supprimé, dans cet ordre : on vérifie l'ordre des appels (`InOrder`) `Account.validateCanBeDeleted` puis `AccountRepository.delete`, toutes les dépendances étant des mocks.
- Valider qu'un compte qui ne peut pas être supprimé (la validation lance une `AccountCannotBeDeletedException`) propage l'exception : le compte est un mock configuré avec `doThrow`.
- Valider que dans ce cas aucune suppression n'est faite : on vérifie que `AccountRepository.delete` n'est jamais appelé.

**TESTS COMPOSANT:**

_On teste le repository avec sa vraie dépendance technique (base de données H2 ou implémentation en mémoire), sans passer par l'API REST._

- `HibernateAccountRepositoryTest` — Valider avec une vraie base de données H2 en mémoire qu'un compte sauvegardé (avec ou sans réservations) est bien retiré de la base après `delete` et n'est plus retrouvé par `findByUsername`, que supprimer un compte ne retire pas les autres comptes sauvegardés, et que supprimer un compte jamais sauvegardé ne lève aucune erreur : c'est un test composant parce que le vrai repository Hibernate est utilisé avec une vraie base de données, ce qui valide l'intégration du code de suppression avec le mapping objet-relationnel et le moteur H2 (et non une logique isolée). La base est réinitialisée après chaque test avec `HibernateUtil.shutdown()`.
- `InMemoryAccountRepositoryTest` — Valider qu'un compte supprimé n'est plus retrouvé, que la suppression d'un compte laisse les autres comptes retrouvables, et que supprimer un compte non sauvegardé ne lève aucune erreur : c'est un test composant parce qu'on utilise la vraie implémentation du repository avec de vrais objets `Account`, sans mock ni API.

**TESTS MULTI-COMPOSANTS (Cucumber):**

_Fichier : `src/test/resources/features/account/delete-account.feature`. Chaque scénario crée les comptes (et au besoin une réservation) par l'API, puis envoie de vraies requêtes HTTP `DELETE /accounts/{username}` au serveur démarré (API → service → domaine → repository en mémoire). Ce sont des tests multi-composants parce qu'ils traversent toutes les couches de l'application, de la ressource REST jusqu'à la base de données, et valident le code HTTP et le nom de l'erreur retournés._

- Supprimer un compte sans réservation dont la planète d'origine n'est pas la Terre → 200.
- Un compte supprimé n'existe plus → `GET /accounts/{username}` retourne 404 `ACCOUNT_NOT_FOUND`.
- Un compte supprimé ne peut plus être utilisé pour réserver une croisière → la réservation retourne 404 `ACCOUNT_NOT_FOUND`.
- Un compte supprimé ne peut plus être supprimé à nouveau → 404 `ACCOUNT_NOT_FOUND`.
- Supprimer un compte inexistant → 404 `ACCOUNT_NOT_FOUND`.
- Supprimer un compte ayant une réservation → 400 `ACCOUNT_CANNOT_BE_DELETED`, et le compte existe toujours.
- Supprimer un compte dont la planète d'origine est la Terre (peu importe la casse : `Earth`, `EARTH`, `earth`, `eArTh`) → 400 `ACCOUNT_CANNOT_BE_DELETED`, et le compte existe toujours.
