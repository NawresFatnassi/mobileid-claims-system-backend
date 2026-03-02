# Guide de Démarrage Rapide - Keycloak

Ce guide vous permet de démarrer rapidement l'application MobileID avec Keycloak.

## Prérequis

- Docker et Docker Compose
- Java 17+
- Maven 3.6+

## Démarrage Rapide

### 1. Démarrer les services

```powershell
# Démarrer MongoDB, PostgreSQL et Keycloak
docker-compose up -d

# Vérifier que les services sont démarrés
docker-compose ps
```

### 2. Configurer Keycloak (Première fois uniquement)

Accédez à : http://localhost:8180

1. Cliquez sur "Administration Console"
2. Connectez-vous avec :
   - Username: `admin`
   - Password: `admin`

#### Créer le Realm

1. Cliquez sur le menu déroulant "Master" → "Create Realm"
2. Nom du realm : `mobileid`
3. Cliquez sur "Create"

#### Créer le Client

1. Dans le realm `mobileid`, allez dans "Clients" → "Create client"
2. **General Settings** :
   - Client type: `OpenID Connect`
   - Client ID: `mobileid-app`
   - Cliquez sur "Next"

3. **Capability config** :
   - Client authentication: `ON`
   - Authorization: `OFF`
   - Authentication flow :
     - ☑ Standard flow
     - ☑ Direct access grants
   - Cliquez sur "Next"

4. **Login settings** :
   - Valid redirect URIs: `http://localhost:4200/*`, `http://localhost:8080/*`
   - Web origins: `*`
   - Cliquez sur "Save"

5. Allez dans l'onglet "Credentials"
6. Copiez le "Client secret"
7. Mettez à jour `src/main/resources/application.yml` :
   ```yaml
   app:
     keycloak:
       client-secret: <votre-client-secret>
   ```

#### Créer les Rôles

1. Allez dans "Realm roles" → "Create role"
2. Créez ces rôles :
   - Nom: `ADMIN`, Description: `Administrateur`
   - Nom: `USER`, Description: `Utilisateur`
   - Nom: `MANAGER`, Description: `Gestionnaire`

#### Créer un Utilisateur Admin

1. Allez dans "Users" → "Add user"
2. Remplissez :
   - Email: `admin@mobileid.com`
   - Email verified: `ON`
   - First name: `Admin`
   - Last name: `User`
   - Username: `admin@mobileid.com`
3. Cliquez sur "Create"

4. Dans l'onglet "Credentials" :
   - Cliquez sur "Set password"
   - Password: `admin123`
   - Temporary: `OFF`
   - Cliquez sur "Save"

5. Dans l'onglet "Role mapping" :
   - Cliquez sur "Assign role"
   - Sélectionnez `ADMIN` et `USER`
   - Cliquez sur "Assign"

### 3. Démarrer l'Application

```powershell
# Compiler et démarrer l'application
mvn spring-boot:run
```

Ou avec le JAR :
```powershell
mvn clean package -DskipTests
java -jar target/mobileid-backend-0.0.1-SNAPSHOT.jar
```

### 4. Tester l'Authentification

#### Avec cURL

```powershell
# Login
curl -X POST http://localhost:8080/api/keycloak/login `
  -H "Content-Type: application/json" `
  -d '{\"email\":\"admin@mobileid.com\",\"password\":\"admin123\"}'
```

#### Avec PowerShell

```powershell
$body = @{
    email = "admin@mobileid.com"
    password = "admin123"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8080/api/keycloak/login" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body

# Afficher le token
$response.token

# Stocker le token
$token = $response.token

# Utiliser le token pour accéder à l'API
Invoke-RestMethod -Uri "http://localhost:8080/api/keycloak/userinfo" `
    -Method Get `
    -Headers @{Authorization = "Bearer $token"}
```

### 5. Créer un Nouvel Utilisateur

```powershell
$body = @{
    username = "user@mobileid.com"
    email = "user@mobileid.com"
    password = "user123"
    firstName = "John"
    lastName = "Doe"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/keycloak/register" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body
```

## Endpoints Disponibles

### Authentification Keycloak

- `POST /api/keycloak/login` - Connexion
- `POST /api/keycloak/register` - Inscription
- `POST /api/keycloak/refresh` - Rafraîchir le token
- `POST /api/keycloak/logout` - Déconnexion
- `GET /api/keycloak/userinfo` - Informations utilisateur (nécessite authentification)

### Authentification Locale (Désactivée par défaut)

Pour utiliser l'authentification JWT locale au lieu de Keycloak :
1. Décommentez `@Configuration` dans `SecurityConfig.java`
2. Commentez `@Configuration` dans `KeycloakSecurityConfig.java`
3. Redémarrez l'application

## Swagger UI

Accédez à la documentation de l'API : http://localhost:8080/api/swagger

Pour tester avec Swagger :
1. Obtenez un token via `/api/keycloak/login`
2. Cliquez sur "Authorize"
3. Entrez : `Bearer <votre-token>`
4. Testez les endpoints

## Dépannage

### Keycloak ne démarre pas
```powershell
docker-compose logs keycloak
docker-compose restart keycloak
```

### L'application ne peut pas se connecter à Keycloak
Vérifiez que Keycloak est accessible :
```powershell
curl http://localhost:8180/realms/mobileid/.well-known/openid-configuration
```

### Erreur "Invalid client secret"
1. Récupérez le client secret dans Keycloak : Clients → mobileid-app → Credentials
2. Mettez à jour `application.yml`
3. Redémarrez l'application

## Configuration Avancée

Consultez [KEYCLOAK_SETUP.md](./KEYCLOAK_SETUP.md) pour la configuration détaillée.

## Arrêter les Services

```powershell
# Arrêter l'application Spring Boot (Ctrl+C)

# Arrêter les conteneurs Docker
docker-compose down

# Supprimer les volumes (réinitialiser les données)
docker-compose down -v
```

## Ressources

- [Documentation Keycloak](https://www.keycloak.org/documentation)
- [Spring Security OAuth2](https://docs.spring.io/spring-security/reference/servlet/oauth2/index.html)
- [API Documentation](./API_DOCUMENTATION.md)
