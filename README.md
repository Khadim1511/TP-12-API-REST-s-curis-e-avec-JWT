# TP-12-API-REST-sécurisée-avec-JWT

Ce projet est une API REST développée avec **Spring Boot 3** et sécurisée par **Spring Security** en utilisant des **JSON Web Tokens (JWT)**. L'architecture est entièrement *stateless*, ce qui signifie que l'état de l'authentification est porté par le client via le token.

## 🚀 Fonctionnalités
- Authentification Stateless avec JWT.
- Gestion des rôles (USER, ADMIN).
- Persistence avec Spring Data JPA et MySQL.
- Initialisation automatique de la base de données.
- Filtre d'autorisation JWT sur chaque requête.

## 🛠 Prérequis
- Java 17+
- Maven
- MySQL (ou Docker avec MySQL)

## ⚙️ Configuration
Le secret JWT et les paramètres de la base de données sont configurés dans `src/main/resources/application.properties`.

```properties
# Configuration JWT
jwt.secret=MySuper$ecretKeyForJwtAuthentication123456
jwt.expiration=3600000
```

## 📂 Structure du Projet
- `entities` : Modèles JPA (User, Role).
- `jwt` : Utilitaires et Filtres pour la gestion des tokens.
- `repositories` : Interfaces d'accès aux données.
- `services` : Logique métier (CustomUserDetailsService).
- `web` : Contrôleurs REST.

## 📡 Utilisation (Postman)

### 1. Authentification (Login)
Pour obtenir un token, envoyez une requête **POST** vers `/api/auth/login`.

| Username | Password | Rôles |
| :--- | :--- | :--- |
| `admin` | `1234` | ROLE_USER, ROLE_ADMIN |
| `user` | `1111` | ROLE_USER |

![Login](screenshots/login.png)

### 2. Accès aux routes protégées
Une fois le token obtenu, injectez-le dans le header `Authorization` : `Bearer <votre_token>`.

![User Profile](screenshots/user-profile.png)

## 📦 Installation et Lancement
1. Clonez le dépôt.
2. Configurez votre base de données MySQL dans `application.properties`.
3. Lancez l'application :
   ```bash
   mvn spring-boot:run
   ```

---
Réalisé par **Khadim SEYE** 🎓
