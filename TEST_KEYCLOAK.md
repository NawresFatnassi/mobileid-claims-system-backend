# Test de l'Intégration Keycloak

## État de la Configuration

### ✅ Fichiers Créés et Modifiés

1. **KeycloakConfig.java** - Configuration client admin
2. **KeycloakSecurityConfig.java** - Configuration OAuth2 (CORRIGÉE - converters en private)
3. **KeycloakService.java** - Service de gestion utilisateurs
4. **KeycloakAuthController.java** - API REST authentification
5. **application.yml** - Client secret configuré : `X2arNDVjDVww46Pyo4XgilkQLS3Ms1PN`

### 🔧 Dernière Correction Appliquée

Les méthodes `jwtAuthenticationConverter()` et `jwtGrantedAuthoritiesConverter()` dans `KeycloakSecurityConfig.java` ont été changées de `@Bean public` à `private` pour éviter les conflits avec Spring MVC Converters.

### 🚀 Pour Démarrer l'Application

```powershell
# Dans le dossier du projet
cd C:\Users\user\Downloads\mongoSpring\mobileid

# Compiler
mvn clean compile -DskipTests

# Démarrer
mvn spring-boot:run
```

### 📝 Configuration Keycloak Actuelle

- **Realm**: mobileid
- **Client ID**: mobileid-client  
- **Client Secret**: X2arNDVjDVww46Pyo4XgilkQLS3Ms1PN
- **Issuer URI**: http://localhost:8180/realms/mobileid

### 👥 Utilisateurs Configurés dans Keycloak

| Email | Username | Rôle |
|-------|----------|------|
| admin@example.com | admin@mobileid.tn | admin |
| operator@example.com | operator | operator |
| responsable@example.com | responsable | responsable_n2 |
| developer@example.com | developer | developer |

### 🧪 Test de Connexion (PowerShell)

Une fois l'application démarrée sur http://localhost:8080 :

```powershell
# Test de login avec l'utilisateur admin
$body = @{
    email = "admin@example.com"
    password = "VotreMotDePasse"
} | ConvertTo-Json

$response = Invoke-RestMethod -Uri "http://localhost:8080/api/keycloak/login" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body

# Afficher le token
$response.token

# Tester l'accès aux infos utilisateur
$token = $response.token
Invoke-RestMethod -Uri "http://localhost:8080/api/keycloak/userinfo" `
    -Method Get `
    -Headers @{Authorization = "Bearer $token"}
```

### ⚠️ Points Importants

1. **Keycloak doit être démarré** : `docker-compose up -d`
2. **MongoDB doit être actif** : Vérifié dans docker-compose
3. **Les rôles dans Keycloak** doivent correspondre à ceux utilisés dans l'application

### 🔍 Vérification de l'État

```powershell
# Vérifier que Keycloak est accessible
Invoke-RestMethod -Uri "http://localhost:8180/realms/mobileid/.well-known/openid-configuration"

# Vérifier les services Docker
docker-compose ps

# Voir les logs Keycloak
docker-compose logs keycloak -f
```

### 📊 Architecture Finale

```
┌─────────────┐
│   Client    │
│  (Browser)  │
└──────┬──────┘
       │
       │ 1. Login Request
       ▼
┌─────────────┐         ┌──────────────┐
│   Spring    │────────▶│   Keycloak   │
│   Backend   │ 2. Auth │   Server     │
│  :8080      │◀────────│   :8180      │
└──────┬──────┘         └──────────────┘
       │ 3. JWT Token         │
       ▼                      │
┌─────────────┐              │
│   MongoDB   │              │
│   :27017    │              │
└─────────────┘         ┌────▼────┐
                        │PostgreSQL│
                        │  :5432   │
                        └──────────┘
```

### 📚 Documentation Disponible

- **QUICKSTART_KEYCLOAK.md** - Guide de démarrage rapide
- **KEYCLOAK_SETUP.md** - Configuration détaillée
- **KEYCLOAK_IMPLEMENTATION_SUMMARY.md** - Résumé technique
- **README.md** - Documentation générale

### ✅ Prochaine Étape

**L'application compile avec succès !** ✅ BUILD SUCCESS

#### Option 1 : Démarrage Automatique (Recommandé)

Utilisez le script PowerShell de démarrage :

```powershell
.\start-app.ps1
```

Ce script va :
- Arrêter toute instance existante sur le port 8080
- Vérifier que Keycloak et MongoDB sont démarrés
- Compiler l'application si nécessaire
- Démarrer l'application automatiquement

#### Option 2 : Démarrage Manuel

```powershell
# 1. Arrêter les processus sur le port 8080
Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue | 
    Select-Object -ExpandProperty OwningProcess | 
    ForEach-Object { Stop-Process -Id $_ -Force }

# 2. Démarrer l'application
java -jar target\mobileid-backend-0.0.1-SNAPSHOT.jar
```

#### Tester l'Application

Une fois l'application démarrée, exécutez le script de test :

```powershell
.\test-keycloak.ps1
```

Ce script va tester :
- ✓ La connexion à l'application
- ✓ La connexion à Keycloak
- ✓ L'authentification des utilisateurs
- ✓ L'endpoint userinfo
- ✓ La création d'utilisateurs

#### Accès Rapide

- **Application Backend** : http://localhost:8080
- **Swagger UI** : http://localhost:8080/api/swagger
- **Keycloak Admin** : http://localhost:8180 (admin/admin)
- **Health Check** : http://localhost:8080/actuator/health

---

**Date**: 2026-02-12  
**Statut**: ✅ **COMPILATION RÉUSSIE** - Prêt pour les tests
