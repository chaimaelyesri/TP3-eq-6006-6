# Questions: Ajouter un module d'hyperpropulsion

### 1. Élaborer la stratégie d'essais pour la fonctionnalité d'ajout d'un module d'hyperpropulsion.

Pour faciliter la correction, suivez le gabarit ci-dessous.

**TESTS FONCTIONS:**

_Chaque classe est testée seule : ses collaborateurs sont remplacés par des mocks (Mockito) ou sont de simples objets valeurs. Aucun accès à l'API, à la persistance ou au système externe._

`NewHyperdriveModuleValidatorTest` (API)
- Valider qu'un module avec tous les champs valides ne lance aucune exception : seule la fonction `validate` est testée sur un DTO construit en mémoire.
- Valider que l'absence de `id`, `powerLevel` (= 0), `activationDays` (= 0) ou `activationDate` lance une `MissingParameterException` avec le bon nom de champ : un test par champ, avec seulement la fonction `validate`.
- Valider qu'un `powerLevel` négatif ou un `activationDays` négatif lance une `InvalidParameterException` avec le bon message : seule la logique de validation du DTO est sollicitée.

`HyperdriveModuleIdValidatorHYStandardTest` (domaine)
- Valider que les identifiants `HY-{1 à 3 chiffres}-{1 lettre majuscule}` sont acceptés (`HY-1-A`, `HY-77-V`, `HY-999-Z`) : test paramétré sur la seule fonction `isValid`.
- Valider que les identifiants hors format sont refusés (aucun chiffre, 4 chiffres, minuscule, 2 lettres, mauvais préfixe, sans tirets, caractère non numérique, espace, vide, `null`) : test paramétré sur la seule fonction `isValid`.

`HyperdriveModuleFactoryTest` (domaine)
- Valider que le module créé a l'identifiant et la puissance reçus : seule la fonction `create` est testée.
- Valider que l'activation est le jour reçu à l'heure d'activation configurée et que la désactivation est `activationDays` jours plus tard : calcul de dates isolé dans la fabrique.
- Valider que le module créé n'a aucune maintenance : comportement interne de la fabrique.

`HyperdriveModuleTest` (domaine)
- Valider `hasSameIdThan` (même id → vrai, autre id → faux) : logique d'égalité d'un seul objet.
- Valider `isActivationBetween` (activation et désactivation pendant la croisière → vrai ; activation avant le départ ou désactivation après la fin → faux) : logique de comparaison de dates d'un seul objet.
- Valider `hasSameActivationPeriodThan` : chevauchement au début, à la fin, période identique, période englobante → vrai ; module qui commence à la désactivation ou qui finit à l'activation → faux. Seule la logique de chevauchement est testée.

`HyperdriveInventoryTest` (domaine)
- Valider qu'un id refusé par le validateur d'id lance une `InvalidHyperdriveModuleIdException` : le validateur et les modules sont des mocks.
- Valider qu'un id déjà présent lance une `HyperdriveModuleAlreadyExistsException` et que le module n'est pas ajouté : les modules existants sont simulés.
- Valider qu'un module actif en même temps qu'un autre lance une `HyperdriveModuleConflictException` : le chevauchement est simulé par un mock.
- Valider qu'un module valide sans conflit est ajouté à l'inventaire : seule la logique d'orchestration de l'inventaire est testée.

`CruiseTest` (domaine)
- Valider qu'un module dont l'activation est hors de la croisière lance une `InvalidHyperdriveModuleActivationDateException` et n'est pas ajouté à l'inventaire : le module et l'inventaire sont des mocks.
- Valider qu'un module pendant la croisière est délégué à l'inventaire : on vérifie seulement l'appel à `HyperdriveInventory.addHyperdriveModule`.

`HyperdriveModuleServiceTest` (application)
- Valider qu'une croisière inexistante lance une `CruiseNotFoundException` : le repository est un mock.
- Valider qu'un module refusé par le système de stabilité lance une `InvalidHyperdriveModuleException` et que rien n'est ajouté ni sauvegardé : le validateur de stabilité est un mock.
- Valider qu'un module stable est créé par la fabrique, ajouté à la croisière, puis que la croisière est sauvegardée : toutes les dépendances sont des mocks, seule l'orchestration du service est testée.

**TESTS COMPOSANT:**

_On teste une unité avec ses vraies dépendances techniques (système externe ou persistance), sans passer par l'API REST._

- `StandardHyperdriveStabilityValidatorTest` — Valider qu'un module stable est accepté et que `HY-222-Z` est refusé par le vrai système externe `StandardHyperdriveStabilitySystem` : c'est un test composant parce qu'on vérifie l'intégration entre l'adaptateur de l'infrastructure et le vrai système externe, sans mock.
- `InMemoryCruiseRepositoryTest` — Valider qu'un module ajouté à une croisière sauvegardée peut être récupéré par son id après un `findById`, et que plusieurs modules ajoutés successivement sont tous récupérés : c'est un test composant parce que le vrai repository est utilisé avec de vrais objets du domaine (`Cruise`, `HyperdriveInventory`, `HyperdriveModuleFactory`, validateur d'id `HY`), sans mock ni API.

**TESTS MULTI-COMPOSANTS (Cucumber):**

_Fichier : `src/test/resources/features/hyperdrive/add-hyperdrive-module.feature`. Chaque scénario envoie de vraies requêtes HTTP au serveur démarré (API → service → domaine → repository en mémoire → système de stabilité). La croisière par défaut est réinitialisée avant chaque scénario pour garder les scénarios indépendants. Ce sont des tests multi-composants parce qu'ils traversent toutes les couches de l'application, de la ressource REST jusqu'à la base de données en mémoire, et valident le code HTTP et le nom de l'erreur retournés._

- Ajouter un module d'hyperpropulsion valide à la croisière → 201.
- Un module ajouté peut être récupéré par son id dans la croisière → `GET /cruises/{cruiseId}` contient le module avec sa puissance, sa date d'activation et sa date de désactivation.
- Ajouter un module qui s'active à la désactivation du module précédent → 201, la croisière contient les 2 modules.
- Ajouter un module dont l'identifiant respecte le format `HY-{1 à 3 chiffres}-{1 lettre majuscule}` (1, 2 et 3 chiffres) → 201.
- Ajouter un module sans un champ obligatoire (`id`, `powerLevel`, `activationDays`, `activationDate`) → 400 `MISSING_PARAMETER`, le module n'est pas ajouté.
- Ajouter un module dont un champ entier vaut 0 (considéré comme manquant) → 400 `MISSING_PARAMETER`.
- Ajouter un module dont `powerLevel` ou `activationDays` est négatif → 400 `INVALID_PARAMETER`, le module n'est pas ajouté.
- Ajouter un module à une croisière inexistante → 404 `CRUISE_NOT_FOUND`.
- Ajouter un module dont l'identifiant ne respecte pas le format → 400 `INVALID_HYPERDRIVE_ID_FORMAT`, le module n'est pas ajouté.
- Ajouter un module dont l'identifiant existe déjà dans la croisière → 400 `MODULE_ALREADY_EXISTS`, la croisière contient toujours un seul module.
- Ajouter un module dont l'activation ou la désactivation est hors de la croisière (avant le départ, le jour du départ avant 12:00, après la fin, ou les deux) → 400 `INVALID_ACTIVATION_DATE`.
- Ajouter un module dont l'activation et la désactivation sont aux limites de la croisière → 201.
- Ajouter un module actif en même temps qu'un autre module (entièrement pendant, chevauchement au début, à la fin, même période, période englobante) → 400 `MODULE_CONFLICT`, le module n'est pas ajouté.
- Ajouter un module non validé par le système externe de stabilité (`HY-222-Z`) → 400 `INVALID_HYPERDRIVE_MODULE`.

_Note : les tests ont révélé que la détection de conflit ne repérait ni un module avec exactement la même période ni un module dont la période englobe celle d'un autre. La méthode `HyperdriveModule.hasSameActivationPeriodThan` a été corrigée pour détecter tout chevauchement de périodes._
