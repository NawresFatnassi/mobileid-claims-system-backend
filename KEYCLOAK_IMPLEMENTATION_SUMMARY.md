# Configuration Keycloak - Résumé de l'Implémentation

## ✅ Fichiers Créés

### Configuration
1. **KeycloakConfig.java** - Configuration du client admin Keycloak
   - Bean Keycloak pour l'API Admin
   - Bean RestTemplate pour les appels HTTP

2. **KeycloakSecurityConfig.java** - Configuration de sécurité OAuth2
   - Intégration OAuth2 Resource Server
   - Extraction automatique des rôles depuis JWT
   - Configuration CORS
   - Protection des endpoints

### Services
3. **KeycloakService.java** - Service de gestion des utilisateurs
   - Création d'utilisateurs
   - Gestion des mots de passe
   - Attribution de rôles
   - Recherche et gestion d'utilisateurs

### Contrôleurs
4. **KeycloakAuthController.java** - API d'authentification
   - Login (POST /api/keycloak/login)
   - Register (POST /api/keycloak/register)
   - Refresh token (POST /api/keycloak/refresh)
   - Logout (POST /api/keycloak/logout)
   - User info (GET /api/keycloak/userinfo)

### Documentation
5. **KEYCLOAK_SETUP.md** - Documentation complète de configuration
   - Guide d'installation de Keycloak
   - Configuration du realm et du client
   - Création des rôles et utilisateurs
   - Tests et dépannage

6. **QUICKSTART_KEYCLOAK.md** - Guide de démarrage rapide
   - Instructions étape par étape
   - Commandes PowerShell pour tester
   - Exemples d'utilisation

## 📝 Fichiers Modifiés

1. **pom.xml**
   - ✅ Suppression de la dépendance oauth2-jose invalide
   - ✅ Les dépendances OAuth2 sont maintenant correctement gérées

2. **SecurityConfig.java**
   - ✅ Désactivé (commenté) pour éviter les conflits avec KeycloakSecurityConfig
   - ℹ️ Peut être réactivé pour utiliser JWT local

3. **AuthResponse.java**
   - ✅ Ajout du support Lombok (@Data, @Builder, etc.)
   - ✅ Ajout de champs pour les tokens Keycloak (token, refreshToken, expiresIn, tokenType)

4. **README.md**
   - ✅ Mise à jour complète avec documentation Keycloak
   - ✅ Instructions de démarrage rapide
   - ✅ Exemples d'utilisation

5. **application.yml**
   - ℹ️ Déjà configuré avec les paramètres Keycloak
   - ⚠️ À mettre à jour : `app.keycloak.client-secret` avec le vrai secret

## 🔧 Configuration Requise

### 1. Keycloak (via Docker)
```bash
docker-compose up -d
```

### 2. Créer le Realm
- Nom : `mobileid`
- URL : http://localhost:8180

### 3. Créer le Client
- Client ID : `mobileid-app`
- Client Authentication : ON
- Valid Redirect URIs : `http://localhost:4200/*`, `http://localhost:8080/*`

### 4. Obtenir le Client Secret
1. Keycloak → Clients → mobileid-app → Credentials
2. Copier le "Client secret"
3. Mettre à jour `application.yml`

### 5. Créer les Rôles
- ADMIN
- MANAGER
- USER

### 6. Créer un Utilisateur Admin
- Email : admin@mobileid.com
- Password : admin123 (ou autre)
- Rôles : ADMIN, USER

## 🚀 Utilisation

### Démarrer l'Application
```bash
mvn spring-boot:run
```

### Tester l'Authentification
```powershell
# Login
$body = @{
    email = "admin@mobileid.com"
    password = "admin123"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8080/api/keycloak/login" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body

# Stocker le token
$token = $response.token

# Obtenir les infos utilisateur
Invoke-RestMethod -Uri "http://localhost:8080/api/keycloak/userinfo" `
    -Method Get `
    -Headers @{Authorization = "Bearer $token"}
```

## 🔐 Sécurité des Endpoints

### Configuration Actuelle
- **Publics** :
  - /api/auth/**
  - /api/docs/**
  - /api/swagger/**
  - /actuator/health
  - /actuator/info

- **Protégés** (nécessitent un token JWT) :
  - /api/** (tous les autres endpoints)

### Protection par Rôles
Utilisez `@PreAuthorize` dans vos contrôleurs :

```java
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/admin/users")
public List<User> getAllUsers() {
    return keycloakService.getAllUsers();
}

@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
@PostMapping("/claims")
public Claim createClaim(@RequestBody ClaimRequest request) {
    // ...
}
```

## 📊 Architecture

```
┌─────────────┐         ┌──────────────┐         ┌──────────┐
│   Client    │────────▶│   Spring     │────────▶│ Keycloak │
│   (Web/App) │         │   Backend    │         │  Server  │
└─────────────┘         └──────────────┘         └──────────┘
      │                       │                        │
      │ 1. Login              │                        │
      │──────────────────────▶│                        │
      │                       │ 2. Get Token           │
      │                       │───────────────────────▶│
      │                       │ 3. JWT Token           │
      │                       │◀───────────────────────│
      │ 4. JWT Token          │                        │
      │◀──────────────────────│                        │
      │                       │                        │
      │ 5. API Call + JWT     │                        │
      │──────────────────────▶│                        │
      │                       │ 6. Validate JWT        │
      │                       │───────────────────────▶│
      │                       │ 7. Claims + Roles      │
      │                       │◀───────────────────────│
      │ 8. API Response       │                        │
      │◀──────────────────────│                        │
```

## 🧪 Tests

### Compilation
✅ Le projet compile sans erreurs :
```bash
mvn clean compile -DskipTests
```

### Endpoints à Tester
1. ✅ POST /api/keycloak/login
2. ✅ POST /api/keycloak/register
3. ✅ POST /api/keycloak/refresh
4. ✅ POST /api/keycloak/logout
5. ✅ GET /api/keycloak/userinfo

## ⚠️ Points d'Attention

1. **Client Secret**
   - ⚠️ À mettre à jour dans `application.yml` après création du client
   - Ne jamais commiter le vrai secret dans Git

2. **Première Utilisation**
   - Suivre le guide [QUICKSTART_KEYCLOAK.md](./QUICKSTART_KEYCLOAK.md)
   - Configurer Keycloak avant de démarrer l'application

3. **Basculer entre JWT Local et Keycloak**
   - Commenter/décommenter `@Configuration` dans SecurityConfig.java et KeycloakSecurityConfig.java
   - Redémarrer l'application

4. **Production**
   - Utiliser HTTPS pour Keycloak
   - Sécuriser les credentials admin
   - Utiliser des variables d'environnement pour les secrets

## 📚 Documentation Complète

- [Guide de Démarrage Rapide](./QUICKSTART_KEYCLOAK.md)
- [Configuration Détaillée](./KEYCLOAK_SETUP.md)
- [README Général](./README.md)

## ✨ Prochaines Étapes

1. ✅ Démarrer Keycloak : `docker-compose up -d`
2. ✅ Configurer Keycloak (suivre QUICKSTART_KEYCLOAK.md)
3. ✅ Mettre à jour le client secret dans application.yml
4. ✅ Démarrer l'application : `mvn spring-boot:run`
5. ✅ Tester les endpoints

## 🎉 Résultat

Votre application Spring Boot est maintenant configurée avec :
- ✅ Authentification OAuth2/OIDC via Keycloak
- ✅ Gestion centralisée des utilisateurs
- ✅ Support des rôles et permissions
- ✅ API complète de gestion des utilisateurs
- ✅ Documentation exhaustive
- ✅ Exemples de code et tests

Bon développement ! 🚀
