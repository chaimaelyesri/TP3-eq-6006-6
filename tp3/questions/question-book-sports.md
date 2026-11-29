# Questions: Réserver une activité sportive

### 1. Élaborer la stratégie d'essais pour la fonctionnalité de réservation d'une activité sportive.

Pour faciliter la correction, suivez le gabarit ci-dessous.

**TESTS FONCTIONS:**

_Chaque classe est testée seule : ses collaborateurs sont remplacés par des mocks (Mockito) ou sont de simples objets valeurs (`Sport`, `SportName`). Aucun accès à l'API, au fichier JSON ou à la persistance._

`SportBookingRequestValidatorTest` (API)
- Valider qu'une requête avec le champ `sport` ne lance aucune exception : seule la fonction `validate` est testée.
- Valider qu'une requête sans `sport` (ou sans corps) lance une `MissingParameterException` pour `sport` : seule la fonction `validate` est testée.

`SportAudienceTest` (domaine)
- Valider que `ALL` inclut les catégories ADULT, CHILD et SENIOR : test paramétré sur la seule fonction `includes`.
- Valider que `ADULT`, `CHILD` et `SENIOR` n'incluent que leur propre catégorie : test paramétré sur la seule fonction `includes`.
- Valider que `UNSUPPORTED` n'inclut aucune catégorie : logique isolée de l'énumération.

`SportTest` (domaine)
- Valider qu'un sport est réservable par une catégorie de son public et non par une autre : seule la fonction `isBookableBy` est testée.

`AdultTravelerTest` (domaine — comportements communs de `Traveler` + badge adulte)
- Valider qu'un adulte peut réserver un sport pour adultes et un sport pour tous : seul l'objet voyageur est sollicité.
- Valider qu'un sport hors du public cible lance une `SportNotBookableException`, sans inscrire le sport ni donner de badge : logique interne du voyageur.
- Valider qu'un sport déjà réservé lance une `SportAlreadyBookedException` : logique interne du voyageur.
- Valider qu'un adulte sans badge gagne `SPORTY` et qu'un adulte qui le possède déjà ne gagne aucun badge : règle de badge isolée de la classe.

`ChildTravelerTest` (domaine)
- Valider qu'un enfant gagne `MINI_SPORTY` et ne le gagne pas une deuxième fois : règle de badge isolée de la classe.

`SeniorTravelerTest` (domaine)
- Valider qu'un aîné gagne `SPORTY`, puis `SUPER_SPORTY` s'il a déjà `SPORTY`, puis plus aucun badge s'il a déjà `SUPER_SPORTY` : règle de badge isolée de la classe.

`BookingTest` (domaine)
- Valider qu'un voyageur absent de la réservation lance une `TravelerNotFoundException` : les voyageurs sont des mocks.
- Valider que la réservation délègue la réservation du sport au bon voyageur : on vérifie seulement l'appel à `Traveler.bookSport`.

`CruiseTest` (domaine)
- Valider qu'une réservation inexistante lance une `TravelerNotFoundException` : `CruiseBookings` est un mock.
- Valider que la croisière délègue la réservation du sport à la bonne réservation : on vérifie seulement l'appel à `Booking.bookSport`.

`TravelerServiceTest` (application)
- Valider qu'une croisière inexistante lance une `CruiseNotFoundException` : le repository est un mock.
- Valider qu'un sport non offert pour la croisière lance une `SportNotFoundException` et que rien n'est sauvegardé : le `SportProvider` est un mock.
- Valider qu'un sport offert est réservé sur la croisière, puis que la croisière est sauvegardée : toutes les dépendances sont des mocks, seule l'orchestration du service est testée.

`SportJsonAssemblerTest` (infra)
- Valider que le nom du JSON devient le nom du sport : seule la conversion DTO → domaine est testée.
- Valider que les publics `ADULT`, `CHILD`, `SENIOR` (peu importe la casse) et `ALL` sont convertis correctement : test paramétré sur la conversion.
- Valider que les publics non gérés par USpace (`TEEN`, vide, `null`, etc.) donnent un sport réservable par personne : test paramétré sur la conversion.

**TESTS COMPOSANT:**

_On teste une unité avec sa vraie dépendance technique (fichier JSON ou base de données H2), sans passer par l'API REST._

- `JsonFileSportProviderTest` — Valider avec un vrai fichier JSON de test (`src/test/resources/data/sports-test.json`) qu'un sport offert pour la croisière est trouvé avec son public, qu'un sport au public non géré est trouvé mais réservable par personne, qu'un sport offert seulement sur une autre croisière, un sport inconnu ou un nom de casse différente ne sont pas trouvés, qu'un fichier manquant lance une erreur, et que le vrai fichier `sports.json` de l'application est lisible : c'est un test composant parce que l'adaptateur de l'infrastructure lit réellement un fichier et le désérialise avec Jackson, sans mock.
- `HibernateCruiseRepositorySportBookingTest` — Valider qu'après la réservation d'un ou deux sports et un rechargement depuis la base H2, les sports réservés et les badges du voyageur sont conservés, et qu'un sport réservé ne peut pas l'être à nouveau après rechargement : c'est un test composant parce que le vrai repository Hibernate est utilisé avec une vraie base de données en mémoire, ce qui valide le mapping des nouvelles données persistées.

**TESTS MULTI-COMPOSANTS (Cucumber):**

_Fichier : `src/test/resources/features/sport/book-sport.feature`. Chaque scénario crée un compte et une réservation par l'API, puis envoie de vraies requêtes HTTP au serveur démarré (API → service → domaine → lecture du vrai fichier `sports.json` → repository en mémoire). Ce sont des tests multi-composants parce qu'ils traversent toutes les couches de l'application et le vrai fournisseur de sports, et valident le code HTTP, le nom de l'erreur et les badges retournés par `GET /cruises/{cruiseId}/bookings/{bookingId}`._

- Un voyageur (ADULT, CHILD, SENIOR) réserve une activité sportive destinée à son public → 200.
- Un voyageur de toute catégorie réserve une activité sportive destinée à tous (`ALL`) → 200.
- Un adulte qui réserve sa première activité gagne `SPORTY` ; s'il le possède déjà, il ne gagne pas de nouveau badge.
- Un enfant qui réserve sa première activité gagne `MINI_SPORTY` ; s'il le possède déjà, il ne gagne pas de nouveau badge.
- Un aîné gagne `SPORTY`, puis `SUPER_SPORTY` à la deuxième activité, puis plus aucun badge à la troisième.
- Réserver sans préciser le sport → 400 `MISSING_PARAMETER`.
- Réserver sur une croisière inexistante → 404 `CRUISE_NOT_FOUND`.
- Réserver avec une réservation inexistante → 404 `TRAVELER_NOT_FOUND`.
- Réserver pour un voyageur absent de la réservation → 404 `TRAVELER_NOT_FOUND`.
- Réserver un sport non offert pour la croisière (offert sur d'autres croisières ou inexistant) → 404 `SPORT_NOT_FOUND`, aucun badge gagné.
- Un voyageur hors du public cible (chaque combinaison de catégories) → 400 `SPORT_NOT_BOOKABLE`, aucun badge gagné.
- Une activité dont le public n'est pas géré par USpace (`TEEN`) n'est réservable par aucune catégorie → 400 `SPORT_NOT_BOOKABLE`.
- Un voyageur déjà inscrit à l'activité → 400 `SPORT_ALREADY_BOOKED`, ses badges ne changent pas.
