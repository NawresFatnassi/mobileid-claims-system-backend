# Tests UserProfile API - Exemples cURL

## 1. Créer/Mettre à jour un profil utilisateur

```bash
curl -X POST "http://localhost:8080/api/users/profile" \
  -H "Content-Type: application/json" \
  -d '{
    "keycloakId": "uuid-keycloak-123",
    "username": "admin@mobileid.tn",
    "email": "admin@example.com",
    "firstName": "Admin",
    "lastName": "User",
    "fullName": "Admin User",
    "roles": ["admin"]
  }'
```

## 2. Récupérer le profil par Keycloak ID

```bash
curl -X GET "http://localhost:8080/api/users/profile/uuid-keycloak-123"
```

## 3. Récupérer le profil par Email

```bash
curl -X GET "http://localhost:8080/api/users/profile/email/admin@example.com"
```

## 4. Supprimer un profil utilisateur

```bash
curl -X DELETE "http://localhost:8080/api/users/profile/uuid-keycloak-123"
```

## Tests PowerShell

### Créer/Mettre à jour un profil
```powershell
$profile = @{
    keycloakId = "uuid-keycloak-123"
    username = "admin@mobileid.tn"
    email = "admin@example.com"
    firstName = "Admin"
    lastName = "User"
    fullName = "Admin User"
    roles = @("admin")
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/users/profile" `
  -Method POST `
  -ContentType "application/json" `
  -Body $profile
```

### Récupérer le profil
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/users/profile/uuid-keycloak-123" `
  -Method GET
```

### Récupérer par email
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/users/profile/email/admin@example.com" `
  -Method GET
```

### Supprimer le profil
```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/users/profile/uuid-keycloak-123" `
  -Method DELETE
```

## Tests avec les utilisateurs Keycloak

### Admin
```bash
curl -X POST "http://localhost:8080/api/users/profile" \
  -H "Content-Type: application/json" \
  -d '{
    "keycloakId": "keycloak-admin-uuid",
    "username": "admin@mobileid.tn",
    "email": "admin@example.com",
    "firstName": "Admin",
    "lastName": "User",
    "fullName": "Admin User",
    "roles": ["admin"]
  }'
```

### Operator
```bash
curl -X POST "http://localhost:8080/api/users/profile" \
  -H "Content-Type: application/json" \
  -d '{
    "keycloakId": "keycloak-operator-uuid",
    "username": "operator",
    "email": "operator@example.com",
    "firstName": "Operator",
    "lastName": "User",
    "fullName": "Operator User",
    "roles": ["operator"]
  }'
```

### Responsable
```bash
curl -X POST "http://localhost:8080/api/users/profile" \
  -H "Content-Type: application/json" \
  -d '{
    "keycloakId": "keycloak-responsable-uuid",
    "username": "responsable",
    "email": "responsable@example.com",
    "firstName": "Responsable",
    "lastName": "User",
    "fullName": "Responsable User",
    "roles": ["responsable", "responsable_n2"]
  }'
```

### Developer
```bash
curl -X POST "http://localhost:8080/api/users/profile" \
  -H "Content-Type: application/json" \
  -d '{
    "keycloakId": "keycloak-developer-uuid",
    "username": "developer",
    "email": "developer@example.com",
    "firstName": "Developer",
    "lastName": "User",
    "fullName": "Developer User",
    "roles": ["developer"]
  }'
```

## Notes
- Remplacez `localhost:8080` par l'URL de votre serveur Spring Boot
- Remplacez les `uuid-keycloak-xxx` par les IDs réels de Keycloak
- Assurez-vous que MongoDB est en cours d'exécution
- L'application doit être démarrée avant de faire les requêtes
