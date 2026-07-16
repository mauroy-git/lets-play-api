# Let's Play 🎮

## Description

Let's Play est une API REST sécurisée développée avec **Spring Boot** et **MongoDB**.

Cette application permet de gérer des utilisateurs et des produits avec un système d'authentification basé sur **JWT**.

Le projet respecte les principes REST et met en place une gestion des droits avec deux rôles :

- **ADMIN** : gestion complète des utilisateurs et des produits
- **USER** : gestion de ses propres produits uniquement

---

# Technologies utilisées

- Java 17
- Spring Boot
- Spring Web
- Spring Security
- JWT (JSON Web Token)
- MongoDB
- Maven
- BCrypt
- Lombok

---

# Architecture du projet


src/main/java/com/letsplay

├── config
│ ├── SecurityConfig.java
│ └── AdminInitializer.java
│
├── controller
│ ├── AuthController.java
│ ├── ProductController.java
│ └── UserController.java
│
├── dto
│ ├── AuthResponse.java
│ ├── LoginRequest.java
│ ├── RegisterRequest.java
│ └── UserResponse.java
│
├── exception
│ ├── ErrorResponse.java
│ ├── GlobalExceptionHandler.java
│ ├── ResourceNotFoundException.java
│ └── UnauthorizedException.java
│
├── model
│ ├── User.java
│ └── Product.java
│
├── repository
│ ├── UserRepository.java
│ └── ProductRepository.java
│
├── security
│ ├── JwtService.java
│ ├── JwtFilter.java
│ └── CustomUserDetailsService.java
│
└── service
├── AuthService.java
├── ProductService.java
└── UserService.java


---

# Installation

## Prérequis

Installer :

- Java 17+
- Maven
- MongoDB

Vérifier Java :

```bash
java -version

Vérifier Maven :

mvn -version
Configuration MongoDB

L'application utilise MongoDB.

Créer une base :

letsplay

Configuration dans :

src/main/resources/application.yml

Exemple :

spring:
  application:
    name: letsplay

  data:
    mongodb:
      uri: mongodb://localhost:27017/letsplay


server:
  port: 8080


jwt:
  secret: UneCleJWTTresLonguePourSignerLesTokens123456789
  expiration: 86400000
Lancer l'application

Dans le dossier du projet :

mvn spring-boot:run

L'application démarre sur :

http://localhost:8080
Authentification

L'API utilise JWT.

Après connexion, un token est retourné.

Ce token doit être envoyé dans les requêtes protégées :

Authorization: Bearer TOKEN
API Endpoints
Authentification
Inscription
POST /auth/register

Body :

{
    "name": "Jean",
    "email": "jean@gmail.com",
    "password": "123456"
}

Réponse :

{
    "token": "jwt_token"
}
Connexion
POST /auth/login

Body :

{
    "email": "jean@gmail.com",
    "password": "123456"
}
Produits
Voir tous les produits

Public :

GET /products
Voir un produit

Public :

GET /products/{id}
Créer un produit

Authentification requise :

POST /products

Header :

Authorization: Bearer TOKEN

Body :

{
    "name": "PlayStation 5",
    "description": "Console Sony",
    "price": 499.99
}
Modifier un produit

Autorisation :

propriétaire du produit
ADMIN
PUT /products/{id}
Supprimer un produit

Autorisation :

propriétaire du produit
ADMIN
DELETE /products/{id}
Utilisateurs

Réservé aux administrateurs.

Liste des utilisateurs
GET /users
Voir un utilisateur
GET /users/{id}
Supprimer un utilisateur
DELETE /users/{id}
Rôles utilisateurs
USER

Un utilisateur normal peut :

✅ consulter les produits
✅ créer ses produits
✅ modifier ses produits
✅ supprimer ses produits

Il ne peut pas :

❌ gérer les autres utilisateurs
❌ modifier les produits des autres utilisateurs

ADMIN

Un administrateur peut :

✅ gérer tous les utilisateurs
✅ gérer tous les produits

Sécurité

Le projet applique plusieurs mesures :

Authentification JWT
Hashage des mots de passe avec BCrypt
Contrôle d'accès par rôle
Protection des routes
Pas d'exposition des mots de passe
Gestion globale des erreurs
Validation des permissions utilisateur
Compte administrateur par défaut

Un compte administrateur est créé automatiquement au démarrage :

Email :
admin@letsplay.com

Password :
Admin123!
Tests Postman

Ordre recommandé :

Register
POST /auth/register
Login
POST /auth/login
Copier le token JWT
Tester :
POST /products

avec :

Authorization: Bearer TOKEN