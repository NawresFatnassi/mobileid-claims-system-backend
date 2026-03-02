# Configuration Keycloak pour MobileID Backend

Ce guide explique comment configurer et utiliser Keycloak pour l'authentification OAuth2/OIDC dans l'application MobileID.

## Table des matières

1. [Prérequis](#prérequis)
2. [Démarrage de Keycloak](#démarrage-de-keycloak)
3. [Configuration du Realm](#configuration-du-realm)
4. [Configuration du Client](#configuration-du-client)
5. [Création des Rôles](#création-des-rôles)
6. [Création des Utilisateurs](#création-des-utilisateurs)
7. [Configuration de l'Application](#configuration-de-lapplication)
8. [Tests](#tests)

## Prérequis

- Docker et Docker Compose installés
- Java 17+
- Maven 3.6+

## Démarrage de Keycloak

### Avec Docker Compose

Le projet inclut déjà une configuration Docker Compose avec Keycloak :

```bash
docker-compose up -d
```

Cela démarre :
- **MongoDB** sur le port 27017
- **PostgreSQL** sur le port 5432 (base de données Keycloak)
- **Keycloak** sur le port 8180

### Accès à la Console Admin

1. Ouvrez votre navigateur et allez sur : http://localhost:8180
2. Cliquez sur "Administration Console"
3. Connectez-vous avec :
   - Username: `admin`
   - Password: `admin`

## Configuration du Realm

### 1. Créer un nouveau Realm

1. Dans la console Keycloak, cliquez sur le menu déroulant "Master" en haut à gauche
2. Cliquez sur "Create Realm"
3. Entrez les informations :
   - **Realm name**: `mobileid`
   - **Enabled**: `ON`
4. Cliquez sur "Create"

### 2. Configurer les paramètres du Realm

1. Allez dans l'onglet "Settings"
2. Dans l'onglet "General" :
   - **Display name**: `MobileID`
   - **Enabled**: `ON`
   - **User registration**: `OFF` (ou `ON` si vous voulez permettre l'auto-inscription)
3. Dans l'onglet "Login" :
   - **User registration**: selon vos besoins
   - **Forgot password**: `ON`
   - **Remember me**: `ON`
   - **Email as username**: `ON` (recommandé)
4. Cliquez sur "Save"

## Configuration du Client

### 1. Créer un nouveau Client

1. Dans le realm `mobileid`, allez dans "Clients"
2. Cliquez sur "Create client"
3. Dans l'onglet "General Settings" :
   - **Client type**: `OpenID Connect`
   - **Client ID**: `mobileid-app`
4. Cliquez sur "Next"

### 2. Configurer les Capacités

Dans l'onglet "Capability config" :
- **Client authentication**: `ON`
- **Authorization**: `OFF`
- **Authentication flow** :
  - ☑ Standard flow
  - ☑ Direct access grants
  - ☐ Implicit flow
  - ☐ Service accounts roles

Cliquez sur "Next"

### 3. Configurer les URLs

Dans l'onglet "Login settings" :
- **Root URL**: `http://localhost:4200`
- **Home URL**: `http://localhost:4200`
- **Valid redirect URIs**: 
  - `http://localhost:4200/*`
  - `http://localhost:8080/*`
- **Valid post logout redirect URIs**: `http://localhost:4200/*`
- **Web origins**: `*` (ou `http://localhost:4200` pour plus de sécurité)

Cliquez sur "Save"

### 4. Obtenir le Client Secret

1. Allez dans l'onglet "Credentials"
2. Copiez le **Client secret**
3. Mettez à jour `application.yml` avec cette valeur :

```yaml
app:
  keycloak:
    client-secret: <votre-client-secret>
```

## Création des Rôles

### 1. Créer les Rôles du Realm

1. Allez dans "Realm roles"
2. Cliquez sur "Create role"
3. Créez les rôles suivants :

**Rôle ADMIN** :
- **Role name**: `ADMIN`
- **Description**: `Administrateur système`

**Rôle USER** :
- **Role name**: `USER`
- **Description**: `Utilisateur standard`

**Rôle MANAGER** :
- **Role name**: `MANAGER`
- **Description**: `Gestionnaire de réclamations`

### 2. Configurer les Rôles Composites (optionnel)

Pour que ADMIN hérite des permissions de USER :
1. Éditez le rôle `ADMIN`
2. Allez dans l'onglet "Associated roles"
3. Ajoutez le rôle `USER`

## Création des Utilisateurs

### 1. Créer un Utilisateur via la Console

1. Allez dans "Users"
2. Cliquez sur "Add user"
3. Remplissez les informations :
   - **Email**: `admin@mobileid.com`
   - **Email verified**: `ON`
   - **First name**: `Admin`
   - **Last name**: `User`
   - **Username**: `admin@mobileid.com` (si email as username est activé)
4. Cliquez sur "Create"

### 2. Définir le Mot de Passe

1. Allez dans l'onglet "Credentials" de l'utilisateur
2. Cliquez sur "Set password"
3. Entrez le mot de passe
4. Désactivez "Temporary" si vous ne voulez pas que l'utilisateur change le mot de passe
5. Cliquez sur "Save"

### 3. Assigner des Rôles

1. Allez dans l'onglet "Role mapping"
2. Cliquez sur "Assign role"
3. Sélectionnez `ADMIN` et `USER`
4. Cliquez sur "Assign"

### 4. Créer un Utilisateur via l'API

Vous pouvez également créer des utilisateurs via l'endpoint API :

```bash
curl -X POST http://localhost:8080/api/keycloak/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user@mobileid.com",
    "email": "user@mobileid.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

## Configuration de l'Application

### 1. Fichier application.yml

Le fichier `src/main/resources/application.yml` est déjà configuré :

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8180/realms/mobileid

app:
  keycloak:
    base-url: http://localhost:8180
    realm: mobileid
    client-id: mobileid-app
    client-secret: votre-client-secret-ici
    admin-username: admin
    admin-password: admin
```

### 2. Variables d'Environnement (Production)

Pour la production, utilisez des variables d'environnement :

```bash
export KEYCLOAK_BASE_URL=https://keycloak.votre-domaine.com
export KEYCLOAK_REALM=mobileid
export KEYCLOAK_CLIENT_ID=mobileid-app
export KEYCLOAK_CLIENT_SECRET=votre-secret-securise
export KEYCLOAK_ADMIN_USERNAME=admin
export KEYCLOAK_ADMIN_PASSWORD=votre-mot-de-passe-securise
```

Ou dans `application-prod.yml` :

```yaml
app:
  keycloak:
    base-url: ${KEYCLOAK_BASE_URL}
    realm: ${KEYCLOAK_REALM}
    client-id: ${KEYCLOAK_CLIENT_ID}
    client-secret: ${KEYCLOAK_CLIENT_SECRET}
    admin-username: ${KEYCLOAK_ADMIN_USERNAME}
    admin-password: ${KEYCLOAK_ADMIN_PASSWORD}
```

## Tests

### 1. Tester l'Authentification

**Login** :
```bash
curl -X POST http://localhost:8080/api/keycloak/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@mobileid.com",
    "password": "votre-mot-de-passe"
  }'
```

Réponse attendue :
```json
{
  "token": "eyJhbGciOiJSUzI1NiIsInR5cCI...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI...",
  "expiresIn": 300,
  "tokenType": "Bearer"
}
```

### 2. Tester les Endpoints Protégés

Utilisez le token reçu :

```bash
curl -X GET http://localhost:8080/api/keycloak/userinfo \
  -H "Authorization: Bearer <votre-token>"
```

### 3. Tester le Rafraîchissement du Token

```bash
curl -X POST http://localhost:8080/api/keycloak/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<votre-refresh-token>"
  }'
```

### 4. Tester la Déconnexion

```bash
curl -X POST http://localhost:8080/api/keycloak/logout \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<votre-refresh-token>"
  }'
```

### 5. Tester avec Postman

1. Importez cette collection dans Postman
2. Créez une variable d'environnement `token`
3. Dans le test de login, ajoutez ce script :

```javascript
var jsonData = pm.response.json();
pm.environment.set("token", jsonData.token);
```

4. Pour les autres requêtes, utilisez l'en-tête :
   - **Key**: `Authorization`
   - **Value**: `Bearer {{token}}`

## Architecture de Sécurité

### 1. Flux d'Authentification

```
┌─────────┐         ┌──────────┐         ┌──────────┐         ┌─────────┐
│ Client  │────────▶│  Spring  │────────▶│ Keycloak │────────▶│   DB    │
│   App   │◀────────│  Backend │◀────────│  Server  │◀────────│         │
└─────────┘         └──────────┘         └──────────┘         └─────────┘
     │                    │                     │                    │
     │ 1. Login           │                     │                    │
     │───────────────────▶│                     │                    │
     │                    │ 2. Get Token        │                    │
     │                    │────────────────────▶│                    │
     │                    │                     │ 3. Verify          │
     │                    │                     │───────────────────▶│
     │                    │ 4. JWT Token        │                    │
     │ 5. JWT Token       │◀────────────────────│                    │
     │◀───────────────────│                     │                    │
     │                    │                     │                    │
     │ 6. API Call + JWT  │                     │                    │
     │───────────────────▶│                     │                    │
     │                    │ 7. Validate JWT     │                    │
     │                    │────────────────────▶│                    │
     │                    │ 8. Claims           │                    │
     │                    │◀────────────────────│                    │
     │ 9. API Response    │                     │                    │
     │◀───────────────────│                     │                    │
```

### 2. Extraction des Rôles

Le `KeycloakSecurityConfig` extrait automatiquement les rôles depuis :
- `realm_access.roles` : Rôles du realm
- `resource_access.<client>.roles` : Rôles spécifiques au client

Ces rôles sont convertis en `GrantedAuthority` Spring Security avec le préfixe `ROLE_`.

### 3. Protection des Endpoints

Utilisez les annotations Spring Security :

```java
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/admin/users")
public List<User> getAllUsers() {
    // ...
}

@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
@PostMapping("/claims")
public Claim createClaim(@RequestBody ClaimRequest request) {
    // ...
}

@PreAuthorize("hasRole('USER')")
@GetMapping("/claims/my")
public List<Claim> getMyClaims() {
    // ...
}
```

## Dépannage

### Problème : Token invalide

**Solution** : Vérifiez que l'issuer-uri est correct :
```bash
curl http://localhost:8180/realms/mobileid/.well-known/openid-configuration
```

### Problème : CORS

**Solution** : Ajoutez l'origine dans la configuration Keycloak et application.yml.

### Problème : Client secret invalide

**Solution** : Récupérez le nouveau secret dans Keycloak > Clients > mobileid-app > Credentials.

### Problème : Utilisateur ne peut pas se connecter

**Solution** : Vérifiez que :
1. L'utilisateur est activé
2. L'email est vérifié
3. Le mot de passe est correct
4. L'utilisateur a au moins un rôle

## Commandes Utiles

### Voir les logs Keycloak
```bash
docker logs mobileid-keycloak -f
```

### Redémarrer Keycloak
```bash
docker-compose restart keycloak
```

### Arrêter tous les services
```bash
docker-compose down
```

### Supprimer les données et recommencer
```bash
docker-compose down -v
docker-compose up -d
```

## Ressources

- [Documentation Keycloak](https://www.keycloak.org/documentation)
- [Spring Security OAuth2](https://docs.spring.io/spring-security/reference/servlet/oauth2/index.html)
- [JWT.io](https://jwt.io/) - Pour décoder les tokens JWT

## Support

Pour toute question ou problème, consultez les logs ou créez une issue dans le projet.
