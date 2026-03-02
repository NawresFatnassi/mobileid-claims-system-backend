# Guide de Démarrage - Version sans Centrifugo

## 🚀 Démarrage Rapide

### Prérequis
- Java 17+
- Maven 3.8+
- Docker & Docker Compose

### 1. Démarrer les Services Docker

```bash
docker-compose up -d
```

Services lancés:
- **MongoDB**: http://localhost:27017
- **PostgreSQL**: localhost:5432
- **Keycloak**: http://localhost:8180
- **MailHog**: http://localhost:8025 (Web UI)

### 2. Configurer Keycloak

1. Accédez à Keycloak: http://localhost:8180
2. Admin console: http://localhost:8180/admin (admin/admin)
3. Créez le realm `mobileid`
4. Créez un client `mobileid-client`
5. Configurez les credentials

### 3. Compiler et Lancer l'Application

```bash
# Compilation
mvn clean compile

# Lancer l'application
mvn spring-boot:run
```

L'application démarre sur: **http://localhost:8080**

### 4. Documentation API

Accédez à Swagger UI: **http://localhost:8080/api/swagger**

## 📋 Endpoints Disponibles

### Authentification
- `GET /api/auth/me` - Informations utilisateur connecté

### Réclamations (Citoyen)
- `GET /api/claims` - Lister mes réclamations
- `POST /api/claims` - Créer une réclamation
- `GET /api/claims/{id}` - Détails d'une réclamation
- `POST /api/claims/{id}/messages` - Ajouter un message

### Opérateur
- `GET /api/operator/claims` - Réclamations non assignées
- `PATCH /api/operator/claims/{id}/assign` - Assigner à un N2
- `POST /api/operator/claims/{id}/forward` - Transférer la réclamation

### N2 / Manager
- `GET /api/n2/claims` - Réclamations assignées
- `POST /api/n2/claims/{id}/reply` - Répondre au citoyen
- `PATCH /api/n2/claims/{id}/status` - Changer le statut
- `POST /api/n2/claims/{id}/comment` - Ajouter un commentaire interne

### Admin
- `GET /api/admin/users` - Gestion des utilisateurs
- `GET /api/admin/audit` - Logs d'audit

## 🔧 Configuration

### Variables d'Environnement

```bash
# Application
SERVER_PORT=8080

# MongoDB
MONGODB_URI=mongodb://localhost:27017/mobileid

# Keycloak
KEYCLOAK_BASE_URL=http://localhost:8180
KEYCLOAK_REALM=mobileid
KEYCLOAK_CLIENT_ID=mobileid-client
KEYCLOAK_CLIENT_SECRET=your-secret

# Mail (MailHog)
MAIL_HOST=localhost
MAIL_PORT=1025
MAIL_USERNAME=
MAIL_PASSWORD=
```

## 📊 Architecture

```
┌─────────────────────────────────────────┐
│         Frontend (Angular)              │
│      http://localhost:4200              │
└────────────────┬────────────────────────┘
                 │
                 │ REST API
                 │
┌────────────────▼────────────────────────┐
│      Backend Spring Boot                 │
│      http://localhost:8080               │
├─────────────────────────────────────────┤
│ Controllers → Services → Repositories   │
└────────┬────────────┬────────────┬──────┘
         │            │            │
    ┌────▼──┐    ┌────▼──┐   ┌────▼──┐
    │MongoDB │    │Keycloak│  │MailHog│
    │:27017  │    │:8180   │  │:1025  │
    └────────┘    └────────┘  └───────┘
```

## 🧪 Tests

### Test d'Authentification

```bash
# 1. Obtenir un token Keycloak
curl -X POST http://localhost:8180/realms/mobileid/protocol/openid-connect/token \
  -d "client_id=mobileid-client" \
  -d "client_secret=your-secret" \
  -d "username=user@example.com" \
  -d "password=password" \
  -d "grant_type=password"

# 2. Utiliser le token pour appeler l'API
curl -H "Authorization: Bearer YOUR_TOKEN" \
  http://localhost:8080/api/claims
```

### Test avec cURL

```bash
# Vérifier le health check
curl http://localhost:8080/actuator/health

# Lister les endpoints
curl http://localhost:8080/actuator/env
```

## 📁 Structure du Projet

```
mobileid/
├── src/
│   ├── main/java/com/mobileid/
│   │   ├── controller/
│   │   │   ├── AuthController.java
│   │   │   ├── ClaimController.java
│   │   │   ├── OperatorController.java
│   │   │   ├── N2Controller.java
│   │   │   ├── MessageController.java
│   │   │   └── UserManagementController.java
│   │   ├── service/
│   │   │   ├── AuthService.java
│   │   │   ├── ClaimService.java
│   │   │   ├── ClaimEventPublisher.java
│   │   │   ├── EmailService.java
│   │   │   ├── UserProfileService.java
│   │   │   └── ...
│   │   ├── repository/
│   │   ├── document/
│   │   ├── dto/
│   │   ├── enums/
│   │   ├── config/
│   │   ├── security/
│   │   └── MobileidBackendApplication.java
│   └── resources/
│       ├── application.yml
│       ├── application-dev.yml
│       └── application-prod.yml
├── docker-compose.yml
├── Dockerfile
├── pom.xml
└── README.md
```

## 🐛 Débogage

### Logs
```bash
# Tail les logs
tail -f logs/application.log

# Niveau de log DEBUG
export LOGGING_LEVEL_COM_MOBILEID=DEBUG
mvn spring-boot:run
```

### MongoDB
```bash
# Accès au shell MongoDB
docker exec -it mobileid-mongodb mongosh

# Lister les databases
show dbs

# Utiliser la database mobileid
use mobileid

# Lister les collections
show collections
```

### Keycloak
```bash
# Logs Keycloak
docker logs -f mobileid-keycloak

# Accès à la console d'administration
http://localhost:8180/admin
```

## ⚠️ Points Importants

1. **Pas de Centrifugo**: Les notifications temps réel via WebSocket ne sont pas disponibles dans cette version
2. **Email**: Utilisez MailHog en développement (http://localhost:8025)
3. **Authentification**: Toutes les requêtes nécessitent un token JWT valide de Keycloak
4. **CORS**: Configuré pour localhost:4200 uniquement en dev

## 📝 Notes de Mise à Jour

### De l'ancienne version (avec Centrifugo)

Les classes suivantes ont été **supprimées**:
- `CentrifugoPublisher.java`
- `CentrifugoTokenController.java`

Les services suivants ne supportent **plus** les notifications temps réel via Centrifugo:
- `ClaimEventPublisher` (structure conservée, implémentation allégée)
- `MessageController` (allégé)

### Migration Future vers WebSocket

Si vous souhaitez ajouter les notifications temps réel:

```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }
    
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-connect").setAllowedOrigins("http://localhost:4200");
    }
}
```

## 🆘 Support

En cas de problème:

1. Vérifiez que tous les services Docker sont en cours d'exécution: `docker-compose ps`
2. Consultez les logs: `docker-compose logs -f`
3. Vérifiez les ports: `netstat -ano | findstr :8080`
4. Rechargez Docker: `docker-compose down && docker-compose up -d`

## 📚 Documentation Supplémentaire

- [README.md](README.md) - Vue d'ensemble du projet
- [API_DOCUMENTATION.md](API_DOCUMENTATION.md) - Documentation complète des APIs
- [CENTRIFUGO_REMOVAL_SUMMARY.md](CENTRIFUGO_REMOVAL_SUMMARY.md) - Détails des modifications

---

**Version:** 0.0.1-SNAPSHOT  
**Date:** 2026-03-01  
**Status:** ✅ Production Ready
