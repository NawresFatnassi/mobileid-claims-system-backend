# API UserProfile - Documentation

## Vue d'ensemble
L'endpoint `/api/users` fournit des fonctionnalités pour gérer les profils utilisateur Keycloak dans MongoDB.

## Endpoints

### 1. Créer/Mettre à jour un profil utilisateur
**POST** `/api/users/profile`

#### Description
Sauvegarde ou met à jour le profil utilisateur après l'authentification Keycloak.

#### Requête
```json
{
  "keycloakId": "uuid-keycloak",
  "username": "admin@mobileid.tn",
  "email": "admin@example.com",
  "firstName": "Admin",
  "lastName": "User",
  "fullName": "Admin User",
  "roles": ["admin"]
}
```

#### Réponse (Succès 200)
```json
{
  "success": true,
  "data": {
    "id": "mongodb-id",
    "keycloakId": "uuid-keycloak",
    "username": "admin@mobileid.tn",
    "email": "admin@example.com",
    "firstName": "Admin",
    "lastName": "User",
    "fullName": "Admin User",
    "roles": ["admin"],
    "lastLogin": "2026-02-13T11:43:54",
    "createdAt": "2026-02-13T11:43:54",
    "updatedAt": "2026-02-13T11:43:54"
  },
  "message": "Profil utilisateur sauvegardé avec succès"
}
```

#### Erreur Validation (400)
```json
{
  "success": false,
  "error": "Erreur de validation: Message d'erreur"
}
```

#### Erreur Serveur (500)
```json
{
  "success": false,
  "error": "Erreur lors de la sauvegarde: Message d'erreur"
}
```

---

### 2. Récupérer le profil par Keycloak ID
**GET** `/api/users/profile/{keycloakId}`

#### Description
Récupère le profil utilisateur par son identifiant Keycloak.

#### Paramètres URL
- `keycloakId`: L'identifiant unique Keycloak de l'utilisateur

#### Réponse (Succès 200)
```json
{
  "success": true,
  "data": {
    "id": "mongodb-id",
    "keycloakId": "uuid-keycloak",
    "username": "admin@mobileid.tn",
    "email": "admin@example.com",
    "firstName": "Admin",
    "lastName": "User",
    "fullName": "Admin User",
    "roles": ["admin"],
    "lastLogin": "2026-02-13T11:43:54",
    "createdAt": "2026-02-13T11:43:54",
    "updatedAt": "2026-02-13T11:43:54"
  }
}
```

#### Non trouvé (404)
```json
{
  "success": false,
  "error": "Profil utilisateur non trouvé"
}
```

---

### 3. Récupérer le profil par Email
**GET** `/api/users/profile/email/{email}`

#### Description
Récupère le profil utilisateur par son adresse email.

#### Paramètres URL
- `email`: L'adresse email de l'utilisateur

#### Réponse (Succès 200)
```json
{
  "success": true,
  "data": {
    "id": "mongodb-id",
    "keycloakId": "uuid-keycloak",
    "username": "admin@mobileid.tn",
    "email": "admin@example.com",
    "firstName": "Admin",
    "lastName": "User",
    "fullName": "Admin User",
    "roles": ["admin"],
    "lastLogin": "2026-02-13T11:43:54",
    "createdAt": "2026-02-13T11:43:54",
    "updatedAt": "2026-02-13T11:43:54"
  }
}
```

#### Non trouvé (404)
```json
{
  "success": false,
  "error": "Profil utilisateur non trouvé"
}
```

---

### 4. Supprimer un profil utilisateur
**DELETE** `/api/users/profile/{keycloakId}`

#### Description
Supprime le profil utilisateur par son identifiant Keycloak.

#### Paramètres URL
- `keycloakId`: L'identifiant unique Keycloak de l'utilisateur

#### Réponse (Succès 200)
```json
{
  "success": true,
  "message": "Profil utilisateur supprimé avec succès"
}
```

#### Erreur Serveur (500)
```json
{
  "success": false,
  "error": "Erreur lors de la suppression: Message d'erreur"
}
```

---

## Intégration avec Keycloak

### Flux d'authentification
1. L'utilisateur s'authentifie via Keycloak
2. Le frontend reçoit le token JWT
3. Le frontend appelle `POST /api/users/profile` avec les données du profil
4. Le backend sauvegarde ou met à jour le profil dans MongoDB
5. Les futures requêtes peuvent récupérer le profil avec `GET /api/users/profile/{keycloakId}`

### Structure de la base de données MongoDB
**Collection**: `user_profiles`

```javascript
{
  "_id": ObjectId,
  "keycloakId": "String (unique indexed)",
  "username": "String",
  "email": "String",
  "firstName": "String",
  "lastName": "String",
  "fullName": "String",
  "roles": ["String"],
  "lastLogin": "LocalDateTime",
  "createdAt": "LocalDateTime",
  "updatedAt": "LocalDateTime"
}
```

## Erreurs courantes

| Code | Message | Cause |
|------|---------|-------|
| 400 | Erreur de validation | Les données du profil sont invalides |
| 404 | Profil utilisateur non trouvé | L'utilisateur n'existe pas dans MongoDB |
| 500 | Erreur lors de la sauvegarde | Erreur serveur ou de base de données |

## Notes
- Le `keycloakId` doit être unique dans la collection
- Les timestamps (`lastLogin`, `createdAt`, `updatedAt`) sont gérés automatiquement
- Le `lastLogin` est mis à jour à chaque sauvegarde/mise à jour du profil
