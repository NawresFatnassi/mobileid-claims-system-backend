# mobileid-backend

Backend Spring Boot 3.x pour MobileID (Java 17, Maven, MongoDB) avec authentification Keycloak OAuth2/OIDC.

## Prérequis
- Java 17
- Maven 3.9+
- MongoDB local ou Atlas
- Docker et Docker Compose (pour Keycloak)

## 🚀 Démarrage Rapide avec Keycloak

### 1. Démarrer les services
```bash
docker-compose up -d
```
Cela démarre MongoDB, PostgreSQL et Keycloak.

### 2. Configurer Keycloak
Consultez le guide de démarrage rapide : **[QUICKSTART_KEYCLOAK.md](./QUICKSTART_KEYCLOAK.md)**

Ou la documentation complète : **[KEYCLOAK_SETUP.md](./KEYCLOAK_SETUP.md)**

### 3. Démarrer l'application
```bash
mvn spring-boot:run
```

## Authentification

### Keycloak (Par défaut)
L'application utilise Keycloak pour l'authentification OAuth2/OIDC :
- **Endpoints** : `/api/keycloak/*`
- **Documentation** : [KEYCLOAK_SETUP.md](./KEYCLOAK_SETUP.md)

Exemple de login :
```bash
curl -X POST http://localhost:8080/api/keycloak/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@mobileid.com","password":"admin123"}'
```

### JWT Local (Alternative)
Pour utiliser l'authentification JWT locale :
1. Décommentez `@Configuration` dans `SecurityConfig.java`
2. Commentez `@Configuration` dans `KeycloakSecurityConfig.java`
3. Utilisez les endpoints `/api/auth/*`

## Configuration
- Configuration Keycloak : `application.yml` → section `app.keycloak`
- Profils disponibles : `dev`, `prod`
- Variables d'environnement : voir `environment.example.yml`

## Endpoints Principaux

### Authentification Keycloak
- `POST /api/keycloak/login` - Connexion
- `POST /api/keycloak/register` - Inscription
- `POST /api/keycloak/refresh` - Rafraîchir le token
- `POST /api/keycloak/logout` - Déconnexion
- `GET /api/keycloak/userinfo` - Info utilisateur

### Business
- Auth (JWT local): `/api/auth`
- Claims: `/api/claims`
- Internal Data: `/api/internal-data`
- Messages: `/api/messages`
- Notifications: `/api/notifications`
- Audit: `/api/history`
- Health: `/api/health`

## Documentation

### Swagger UI
- UI: http://localhost:8080/api/swagger
- Docs JSON: http://localhost:8080/api/docs

Pour tester avec Swagger :
1. Obtenez un token via `/api/keycloak/login`
2. Cliquez sur "Authorize"
3. Entrez : `Bearer <votre-token>`

### Documentation Complète
- [Guide de Démarrage Keycloak](./QUICKSTART_KEYCLOAK.md)
- [Configuration Keycloak Détaillée](./KEYCLOAK_SETUP.md)
- [Documentation API](./API_DOCUMENTATION.md)
- [Guide de Déploiement](./DEPLOYMENT.md)

## Sécurité

### Rôles Keycloak
- `ADMIN` - Administrateur système
- `MANAGER` - Gestionnaire de réclamations
- `USER` - Utilisateur standard

### Utilisation dans le Code
```java
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/admin/users")
public List<User> getAllUsers() {
    // ...
}
```

## Technologies

- **Framework** : Spring Boot 3.3.5
- **Sécurité** : Spring Security + OAuth2 Resource Server
- **Authentification** : Keycloak 24.0.5
- **Base de données** : MongoDB
- **Documentation API** : SpringDoc OpenAPI
- **Build** : Maven

## Développement

### Lancer en local (mode dev)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Compiler et packager
```bash
mvn clean package -DskipTests
java -jar target/mobileid-backend-0.0.1-SNAPSHOT.jar
```

### Tests
```bash
mvn test
```

## Docker

### Démarrer tous les services
```bash
docker-compose up -d
```

### Services disponibles
- **MongoDB** : localhost:27017
- **PostgreSQL** (Keycloak DB) : localhost:5432
- **Keycloak** : http://localhost:8180

### Arrêter les services
```bash
docker-compose down
```

### Réinitialiser les données
```bash
docker-compose down -v
```

## Dépannage

### Keycloak ne démarre pas
```bash
docker-compose logs keycloak
docker-compose restart keycloak
```

### Erreur de connexion à MongoDB
Vérifiez que MongoDB est démarré :
```bash
docker-compose ps
docker-compose logs mongodb
```

### Token JWT invalide
1. Vérifiez que l'issuer-uri est correct dans `application.yml`
2. Testez l'endpoint Keycloak :
```bash
curl http://localhost:8180/realms/mobileid/.well-known/openid-configuration
```

## Support

Pour toute question ou problème :
1. Consultez la [documentation Keycloak](./KEYCLOAK_SETUP.md)
2. Vérifiez les logs : `docker-compose logs`
3. Consultez les [guides de déploiement](./DEPLOYMENT.md)

## Licence

[Votre licence ici]

