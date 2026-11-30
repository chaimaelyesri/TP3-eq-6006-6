# Questions: Exécution des différents tests

### 1. Donner les commandes Maven pour exécuter les différents tests.

> Tous les tests sont exécutés par surefire. On sélectionne un type de test avec le
> paramètre `-Dtest` (surefire accepte les listes de classes et les exclusions avec `!`).
> `mvn test` sans paramètre exécute **tous** les types de tests (324 au total :
> 207 fonctions + 39 composant + 78 multi-composants).

Tests fonctions:
```bash
mvn test -Dtest='!CucumberTest,!HibernateAccountRepositoryTest,!HibernateCruiseRepositoryTest,!InMemoryAccountRepositoryTest,!InMemoryCruiseRepositoryTest,!JsonFileSportProviderTest,!StandardHyperdriveStabilityValidatorTest'
```
_Exécute tous les tests unitaires, c'est-à-dire tout sauf les tests composant (accès à la base H2, au fichier JSON ou au système externe) et les tests multi-composants Cucumber. → 207 tests._

Tests composant:
```bash
mvn test -Dtest='HibernateAccountRepositoryTest,HibernateCruiseRepositoryTest,InMemoryAccountRepositoryTest,InMemoryCruiseRepositoryTest,JsonFileSportProviderTest,StandardHyperdriveStabilityValidatorTest'
```
_Exécute les tests des adaptateurs d'infrastructure avec leur vraie dépendance technique : repositories Hibernate (H2) et en mémoire, lecture du fichier JSON des sports, et système externe de stabilité d'hyperpropulsion. → 39 tests._

Tests multi-composants (Cucumber):
```bash
mvn test -Dtest='CucumberTest'
```
_Exécute le runner Cucumber (`CucumberTest`), qui joue tous les scénarios `.feature` à travers l'API REST et la base de données en mémoire. → 78 scénarios._
