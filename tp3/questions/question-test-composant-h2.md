# Questions: Tests composant de l'accès aux données avec H2 (Seulement IFT-6006)

### 1. Expliquer pourquoi ces tests sont des tests "composant" et pas des tests "fonctions".

Les tests `HibernateAccountRepositoryTest` et `HibernateCruiseRepositoryTest` sont des tests composant parce qu'ils ne testent pas une unité de code isolée, mais le repository **avec sa vraie dépendance technique** : Hibernate et une vraie base de données H2 en mémoire. Aucun mock ne remplace la base de données.

Concrètement, chaque test :
- ouvre de vraies sessions et transactions Hibernate (`HibernateUtil.getSessionFactory()`) ;
- fait traduire les objets du domaine en requêtes SQL par Hibernate, à partir des annotations JPA (`@Entity`, `@Embeddable`, `@OneToMany`, `@ElementCollection`, héritage `SINGLE_TABLE`, etc.) et de la configuration `hibernate.cfg.xml` ;
- écrit réellement les données dans H2, puis les relit dans une nouvelle session (`findById` / `findByUsername`) pour vérifier ce qui a été persisté.

Ce qu'on valide n'est donc pas une logique d'affaires, mais **l'intégration entre plusieurs éléments** : le code du repository, le mapping objet-relationnel du domaine (les entités et les objets valeurs imbriqués, comme les réservations, les voyageurs, les badges, les sports réservés, les modules d'hyperpropulsion et leurs maintenances, l'équipage, les cabines disponibles), la configuration d'Hibernate et le moteur de base de données. Par exemple, un test peut échouer à cause d'une annotation manquante ou mal configurée, d'une collection mal mappée ou d'une table en conflit, alors que le code Java du repository ou du domaine est correct. Un test fonction ne pourrait pas détecter ces problèmes.

Un test fonction (unitaire), au contraire, teste une seule classe isolément, avec ses collaborateurs remplacés par des mocks, sans infrastructure externe : il est rapide, déterministe et ne dépend ni d'un fichier de configuration ni d'une base de données. Ici, il faudrait simuler la `Session` d'Hibernate, et on ne vérifierait plus que les données sont réellement sauvegardées et relues correctement, ce qui est justement le but de ces tests.

Ce ne sont pas non plus des tests multi-composants : ils ne passent ni par l'API REST ni par les services de l'application. Ils ne ciblent qu'un seul composant, la couche de persistance, avec sa base de données. Pour garder les tests indépendants, la base H2 en mémoire est réinitialisée après chaque test avec `HibernateUtil.shutdown()` (le schéma est recréé grâce à `hbm2ddl.auto = create`).
