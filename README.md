# Let's Play — RESTful CRUD API (Spring Boot + MongoDB)

API sécurisée de type e-commerce : gestion des **utilisateurs** et **produits**, avec authentification
JWT et contrôle d'accès basé sur les rôles (`USER` / `ADMIN`).

## Stack technique

- **Java 17**, **Spring Boot 3.2.5**
- **Spring Web** (REST), **Spring Data MongoDB**, **Spring Security**
- **JWT** (io.jsonwebtoken / jjwt)
- **Bean Validation** (jakarta.validation)
- **Lombok**

## Structure du projet

```
src/main/java/com/letsplay/
├── LetsPlayApplication.java
├── model/            # User, Product, Role
├── repository/        # UserRepository, ProductRepository (Spring Data MongoDB)
├── dto/                # Requêtes/réponses (le password n'est JAMAIS exposé)
├── security/           # JwtUtil, JwtAuthFilter, CustomUserDetailsService, handlers 401/403
├── config/             # SecurityConfig (règles d'accès, CORS), RateLimitingFilter (bonus)
├── service/            # AuthService, UserService, ProductService (logique métier)
├── controller/         # AuthController, UserController, ProductController
└── exception/          # Exceptions métier + GlobalExceptionHandler (aucune 5XX brute)
```

## Lancer le projet

### 1. Prérequis

- JDK 17+
- Maven 3.9+
- Une instance MongoDB (locale ou distante), par ex. via Docker :

```bash
docker run -d --name mongo -p 27017:27017 mongo:7
```

### 2. Configuration

Variables d'environnement (optionnelles, des valeurs par défaut existent dans `application.yml`) :

| Variable            | Description                              | Défaut                                  |
|---------------------|-------------------------------------------|------------------------------------------|
| `MONGODB_URI`        | URI de connexion MongoDB                  | `mongodb://localhost:27017/letsplay`     |
| `JWT_SECRET`         | Clé secrète HMAC (≥ 32 caractères)        | valeur de dev fournie — **à changer**    |
| `JWT_EXPIRATION_MS`  | Durée de validité du token (ms)           | `86400000` (24h)                          |

⚠️ En production, définissez toujours `JWT_SECRET` via une variable d'environnement / un secret manager,
ne le laissez jamais en dur dans le code.

### 3. Démarrer

```bash
mvn spring-boot:run
```

L'API démarre sur `http://localhost:8080`.

## Modèle de données

```mermaid
classDiagram
    User "1" -- "n" Product : Owns
    User : +String id
    User : +String name
    User : +String email
    User : +String password (hashé, jamais exposé)
    User : +Role role (USER | ADMIN)
    Product : +String id
    Product : +String name
    Product : +String description
    Product : +Double price
    Product : +String userId
```

## Endpoints

### Authentification (`/api/auth`) — publics

| Méthode | Endpoint          | Description                        |
|---------|-------------------|-------------------------------------|
| POST    | `/api/auth/register` | Créer un compte (rôle `USER` par défaut) |
| POST    | `/api/auth/login`    | Se connecter, reçoit un token JWT   |

**Exemple d'inscription :**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","password":"SuperSecret123"}'
```

**Exemple de connexion :**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@example.com","password":"SuperSecret123"}'
```

La réponse contient un `token` à réutiliser dans l'en-tête `Authorization: Bearer <token>`.

### Produits (`/api/products`)

| Méthode | Endpoint             | Accès                              |
|---------|----------------------|--------------------------------------|
| GET     | `/api/products`       | Public                              |
| GET     | `/api/products/{id}`  | Public                              |
| POST    | `/api/products`       | Utilisateur authentifié             |
| PUT     | `/api/products/{id}`  | Propriétaire du produit, ou ADMIN   |
| DELETE  | `/api/products/{id}`  | Propriétaire du produit, ou ADMIN   |

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Ballon","description":"Ballon de foot","price":19.99}'
```

### Utilisateurs (`/api/users`) — réservé ADMIN

| Méthode | Endpoint          | Description               |
|---------|-------------------|-----------------------------|
| GET     | `/api/users`       | Lister tous les utilisateurs |
| GET     | `/api/users/{id}`  | Détail d'un utilisateur      |
| DELETE  | `/api/users/{id}`  | Supprimer un utilisateur (+ ses produits) |

> Pour créer un premier compte ADMIN : inscrivez-vous normalement puis mettez à jour son champ
> `role` à `"ADMIN"` directement dans MongoDB (`db.users.updateOne({email: "..."}, {$set: {role: "ADMIN"}})`).
> Aucune route publique ne permet de s'auto-promouvoir admin (mesure de sécurité volontaire).

## Sécurité mise en œuvre

- **Mots de passe** : hashés + salés avec **BCrypt** avant stockage, jamais renvoyés dans les réponses (DTOs dédiés).
- **JWT stateless** : signé en HMAC-SHA256, vérifié à chaque requête par `JwtAuthFilter`.
- **Contrôle d'accès par rôle** : configuré au niveau `SecurityConfig` (`/api/users/**` → `ADMIN`) et au niveau
  service pour les produits (propriétaire ou admin).
- **Injection MongoDB** : toutes les requêtes passent par Spring Data MongoDB (repositories typés) ; aucune
  requête n'est construite à partir de chaînes brutes issues des requêtes utilisateur, ce qui élimine le
  risque d'opérateurs Mongo injectés (`$where`, `$ne`, etc.). Les entrées sont en plus validées avec Bean Validation.
- **Gestion globale des erreurs** : `GlobalExceptionHandler` capture toutes les exceptions (y compris génériques)
  et renvoie toujours un JSON structuré avec un code HTTP approprié — aucune 5XX brute ne remonte au client.
- **CORS** (bonus) : configuré finement dans `SecurityConfig` — à adapter avec les origines réelles de votre frontend.
- **Rate limiting** (bonus) : `RateLimitingFilter` limite les requêtes vers `/api/auth/**` (20 req/min/IP) pour
  atténuer le brute-force. Solution simple en mémoire ; pour un déploiement multi-instances, préférez un store
  partagé (Redis + Bucket4j par ex.).
- **HTTPS** : à activer au niveau du reverse proxy / load balancer en production (Nginx, Traefik, etc.), ou via
  `server.ssl.*` si Spring Boot sert directement le TLS.

## Codes d'erreur retournés

| Code | Cas                                              |
|------|---------------------------------------------------|
| 400  | Validation échouée, paramètre invalide             |
| 401  | Non authentifié / identifiants invalides           |
| 403  | Authentifié mais non autorisé (rôle/propriétaire)  |
| 404  | Ressource introuvable                              |
| 409  | Conflit (ex : email déjà utilisé)                  |
| 429  | Trop de requêtes (rate limiting sur `/api/auth`)   |
| 500  | Erreur inattendue (toujours interceptée et formatée) |

## Pistes d'évolution

- Ajouter un refresh token pour renouveler le JWT sans re-login.
- Pagination sur `GET /api/products` et `GET /api/users`.
- Tests d'intégration avec `de.flapdoodle.embed.mongo` (dépendance déjà incluse dans le `pom.xml`).
