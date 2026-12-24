# Blog communautaire

Application web de blog réalisée en Java comme projet de fin de DUT (2025). Elle permet de consulter et gérer des articles et commentaires, de contacter l'équipe du blog et d'administrer les contenus et les utilisateurs.

L'interface est construite avec Vaadin Flow. Spring Boot fournit les services applicatifs, la persistance JPA et l'intégration de sécurité avec Keycloak.

## Aperçu

![Accueil après connexion via Keycloak](docs/captures/accueil.webp)
<p align="center"><sub>Accueil après connexion via Keycloak</sub></p>

<table>
<tr>
<td width="33%" valign="top"><a href="docs/captures/article.webp"><img src="docs/captures/article.webp" alt="Article et commentaires imbriqués" width="100%"></a><br><sub>Article et commentaires imbriqués</sub></td>
<td width="33%" valign="top"><a href="docs/captures/admin-utilisateurs.webp"><img src="docs/captures/admin-utilisateurs.webp" alt="Gestion des comptes via l'API d'administration Keycloak" width="100%"></a><br><sub>Gestion des comptes via l'API d'administration Keycloak</sub></td>
<td width="33%" valign="top"><a href="docs/captures/admin-tableau-de-bord.webp"><img src="docs/captures/admin-tableau-de-bord.webp" alt="Tableau de bord, réservé au rôle ADMIN" width="100%"></a><br><sub>Tableau de bord, réservé au rôle ADMIN</sub></td>
</tr>
</table>

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Technologies](#technologies)
- [Architecture](#architecture)
- [Prérequis](#prérequis)
- [Configuration](#configuration)
- [Démarrage local](#démarrage-local)
- [Tests et compilation](#tests-et-compilation)
- [Pages et routes](#pages-et-routes)
- [API de diagnostic](#api-de-diagnostic)
- [Sécurité et déploiement](#sécurité-et-déploiement)
- [Auteur](#auteur)

## Fonctionnalités

### Utilisateurs

- Consultation de la page d'accueil et des articles.
- Recherche et navigation paginée dans les articles.
- Consultation du détail d'un article et de ses commentaires.
- Création d'articles et publication de commentaires.
- Formulaire de contact et gestion des messages reçus.
- Connexion via Keycloak et gestion du profil utilisateur.

### Administration

- Tableau de bord d'administration.
- Gestion des articles, commentaires et messages.
- Consultation et gestion des comptes Keycloak.
- Accès réservé aux utilisateurs portant le rôle `ADMIN`.

### Fonctionnalités techniques

- Architecture en couches avec séparation des vues, presenters, services et repositories.
- Persistance avec Spring Data JPA et MySQL.
- Traitements asynchrones via `CompletableFuture`, `@Async` et un pool de threads configurable.
- Validation des données et gestion centralisée de certaines exceptions.

## Technologies

| Domaine | Technologies |
|---|---|
| Langage | Java 17 |
| Interface web | Vaadin Flow 24.7.6 |
| Application | Spring Boot 3.5.0 |
| Persistance | Spring Data JPA, Hibernate, MySQL |
| Authentification et autorisation | Spring Security, OAuth2 / OpenID Connect, Keycloak |
| Tests | JUnit 5, Mockito |
| Construction | Maven Wrapper |

## Architecture

Le code applicatif se trouve dans `src/main/java/app/project_fin_d_etude/`.

| Package | Responsabilité |
|---|---|
| `views/` | Pages Vaadin : accueil, articles, profil, contact et administration |
| `layout/` et `components/` | Layouts et composants d'interface réutilisables |
| `presenter/` | Coordination entre l'interface et les services, selon le pattern MVP |
| `service/` | Logique applicative pour les articles, commentaires, messages et profils |
| `repository/` | Accès aux données avec Spring Data JPA |
| `model/` | Entités persistées : `Post`, `Commentaire` et `Message` |
| `config/` | Sécurité, exécution asynchrone, gestion des erreurs et initialisation de données de développement |
| `utils/` | Fonctions de validation, sécurité, formatage et utilitaires |

Les ressources et configurations Spring Boot se trouvent dans `src/main/resources/`. Les tests sont dans `src/test/java/`.

## Prérequis

- JDK 17.
- MySQL compatible avec le connecteur MySQL fourni.
- Un serveur Keycloak accessible par l'application.
- Le Maven Wrapper inclus dans le dépôt (`mvnw` ou `mvnw.cmd`).

La configuration par défaut cible des services locaux :

- MySQL : `localhost:3306`, base `fin_d_etude`.
- Keycloak : `http://localhost:8180`, realm `vaadin_project`.
- Application : `http://localhost:8081`.

## Configuration

La configuration principale est dans `src/main/resources/application.properties`. Les réglages propres au profil Spring `dev` se trouvent dans `src/main/resources/application-dev.properties`.

### Base de données

Les variables suivantes peuvent remplacer les valeurs locales par défaut :

| Variable | Valeur par défaut / rôle |
|---|---|
| `DB_URL` | URL JDBC MySQL locale vers `fin_d_etude` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | vide |

Avec le profil `dev`, Hibernate utilise `ddl-auto=update` et peut créer ou mettre à jour le schéma. Sans ce profil, le comportement par défaut est `validate` : le schéma doit déjà exister et correspondre aux entités. `JPA_DDL_AUTO` permet de remplacer la valeur par défaut (`validate`); le profil `dev` définit séparément `update`.

### Keycloak

L'authentification web utilise OpenID Connect. La configuration actuelle attend un realm `vaadin_project`, un client OIDC `spring-boot-app-vaadin` et l'URI de retour :

```text
http://localhost:8081/login/oauth2/code/spring-boot-app-vaadin
```

Le client doit autoriser cette URI de redirection dans Keycloak. Pour un serveur Keycloak qui n'est pas local, mettez aussi à jour les URL OIDC dans `application.properties` (issuer, authorization, token, user-info et JWKS). `KEYCLOAK_ADMIN_URL` configure le client d'administration et ne modifie pas à lui seul ces URL OIDC.

La gestion des utilisateurs Keycloak utilise un client d'administration distinct. Son secret doit être fourni dans l'environnement :

| Variable | Valeur par défaut / rôle |
|---|---|
| `KEYCLOAK_ADMIN_URL` | `http://localhost:8180` |
| `KEYCLOAK_ADMIN_REALM` | `vaadin_project` |
| `KEYCLOAK_ADMIN_CLIENT_ID` | `app-backend` |
| `KEYCLOAK_ADMIN_CLIENT_SECRET` | Obligatoire ; secret du client d'administration |

Configurez ce client dans Keycloak avec les permissions nécessaires aux opérations d'administration utilisées par l'application. Les rôles applicatifs attendus sont `ADMIN` et `USER`; les rôles sont lus depuis le claim `roles`.

## Démarrage local

Activez le profil `dev` pour bénéficier de la mise à jour automatique du schéma et de l'insertion d'articles de démonstration lorsque la base ne contient aucun article. Ces données ne sont pas ajoutées sans ce profil.

### Windows PowerShell

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
$env:KEYCLOAK_ADMIN_CLIENT_SECRET = "<secret-du-client>"
.\mvnw.cmd spring-boot:run
```

### Linux ou macOS

```bash
export SPRING_PROFILES_ACTIVE=dev
export KEYCLOAK_ADMIN_CLIENT_SECRET="<secret-du-client>"
./mvnw spring-boot:run
```

Ouvrez ensuite [http://localhost:8081](http://localhost:8081).

Pour remplacer les paramètres locaux de la base de données ou de Keycloak, exportez les variables correspondantes avant de lancer l'application. Le secret d'administration est requis au démarrage.

## Tests et compilation

Exécuter les tests :

```powershell
.\mvnw.cmd test
```

Sous Linux ou macOS :

```bash
./mvnw test
```

Construire l'application :

```bash
./mvnw clean package
```

Le profil Maven `production` active la préparation et la compilation du frontend Vaadin :

```bash
./mvnw -Pproduction clean package
```

Le profil Maven `production` est distinct du profil Spring `dev` : le premier contrôle la construction frontend, le second les réglages d'exécution de l'application.

## Pages et routes

| Route | Page |
|---|---|
| `/` | Accueil |
| `/articles` | Liste et recherche d'articles |
| `/user/article/{id}` | Détail d'un article |
| `/user/create-post` | Création d'un article |
| `/profile` | Profil utilisateur |
| `/contact` | Formulaire de contact |
| `/about` | Présentation |
| `/login` | Connexion |
| `/admin/dashboard` | Tableau de bord d'administration |
| `/admin/articles` | Gestion des articles |
| `/admin/commentaires` | Gestion des commentaires |
| `/admin/messages` | Gestion des messages |
| `/admin/keycloak-users` | Gestion des utilisateurs Keycloak |

## API de diagnostic

L'application n'expose pas d'API REST CRUD pour les articles : les fonctionnalités du blog sont principalement servies par les vues Vaadin. Deux endpoints REST de diagnostic sont présents :

| Méthode | URL | Résultat |
|---|---|---|
| `GET` | `/api/diagnostic/health` | Réponse fixe `OK` (ne vérifie pas les dépendances) |
| `GET` | `/api/diagnostic/posts-count` | Nombre d'articles enregistrés |

## Sécurité et déploiement

- Ne stockez pas les secrets Keycloak ou les mots de passe de base de données dans le dépôt. Utilisez des variables d'environnement ou un gestionnaire de secrets.
- En production, utilisez HTTPS, configurez les URI OIDC du domaine déployé et fournissez des identifiants de base de données dédiés.
- Le schéma n'est pas modifié automatiquement par défaut (`ddl-auto=validate`). Gérez les évolutions de base de données avec un processus de migration adapté.
- Les données de démonstration ne sont activées que par le profil Spring `dev`.
- Aucun `Dockerfile` ni fichier Compose n'est actuellement fourni dans le dépôt.

## Auteur

Amar Wade — École Supérieure Polytechnique de Dakar

Projet de fin de DUT en Génie Informatique.
