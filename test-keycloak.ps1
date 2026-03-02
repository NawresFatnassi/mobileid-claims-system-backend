# Script de Test de l'Authentification Keycloak
# Ce script teste les endpoints de l'application avec Keycloak

Write-Host "=== Test de l'Intégration Keycloak ===" -ForegroundColor Cyan
Write-Host ""

# Configuration
$baseUrl = "http://localhost:8080"
$keycloakUrl = "http://localhost:8180"

# Utilisateurs de test (remplacez les mots de passe par les vrais)
$testUsers = @(
    @{
        email = "admin@example.com"
        password = "admin123"  # À REMPLACER
        name = "Admin"
    },
    @{
        email = "operator@example.com"
        password = "operator123"  # À REMPLACER
        name = "Operator"
    }
)

# Fonction pour tester le login
function Test-Login {
    param(
        [string]$Email,
        [string]$Password,
        [string]$Name
    )

    Write-Host "Test de login pour: $Name ($Email)" -ForegroundColor Yellow

    try {
        $body = @{
            email = $Email
            password = $Password
        } | ConvertTo-Json

        $response = Invoke-RestMethod -Uri "$baseUrl/api/keycloak/login" `
            -Method Post `
            -ContentType "application/json" `
            -Body $body `
            -ErrorAction Stop

        if ($response.token) {
            Write-Host "  ✓ Login réussi!" -ForegroundColor Green
            Write-Host "  Token: $($response.token.Substring(0, 50))..." -ForegroundColor Gray
            Write-Host "  Type: $($response.tokenType)" -ForegroundColor Gray
            Write-Host "  Expire dans: $($response.expiresIn) secondes" -ForegroundColor Gray
            return $response.token
        } else {
            Write-Host "  ✗ Pas de token reçu" -ForegroundColor Red
            return $null
        }
    } catch {
        Write-Host "  ✗ Erreur de login" -ForegroundColor Red
        Write-Host "  $($_.Exception.Message)" -ForegroundColor Red
        return $null
    }
}

# Fonction pour tester userinfo
function Test-UserInfo {
    param([string]$Token)

    Write-Host "Test de l'endpoint userinfo..." -ForegroundColor Yellow

    try {
        $headers = @{
            Authorization = "Bearer $Token"
        }

        $response = Invoke-RestMethod -Uri "$baseUrl/api/keycloak/userinfo" `
            -Method Get `
            -Headers $headers `
            -ErrorAction Stop

        Write-Host "  ✓ UserInfo récupéré!" -ForegroundColor Green
        Write-Host "  Email: $($response.email)" -ForegroundColor Gray
        Write-Host "  Nom: $($response.name)" -ForegroundColor Gray
        Write-Host "  Username: $($response.preferred_username)" -ForegroundColor Gray
        Write-Host "  Rôles: $($response.roles -join ', ')" -ForegroundColor Gray
        return $true
    } catch {
        Write-Host "  ✗ Erreur lors de la récupération userinfo" -ForegroundColor Red
        Write-Host "  $($_.Exception.Message)" -ForegroundColor Red
        return $false
    }
}

# Fonction pour tester la création d'utilisateur
function Test-Register {
    Write-Host "Test de création d'utilisateur..." -ForegroundColor Yellow

    $randomId = Get-Random -Minimum 1000 -Maximum 9999
    $body = @{
        username = "testuser$randomId@test.com"
        email = "testuser$randomId@test.com"
        password = "Test123!"
        firstName = "Test"
        lastName = "User$randomId"
    } | ConvertTo-Json

    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/api/keycloak/register" `
            -Method Post `
            -ContentType "application/json" `
            -Body $body `
            -ErrorAction Stop

        Write-Host "  ✓ Utilisateur créé!" -ForegroundColor Green
        Write-Host "  User ID: $($response.userId)" -ForegroundColor Gray
        return $true
    } catch {
        Write-Host "  ✗ Erreur lors de la création" -ForegroundColor Red
        Write-Host "  $($_.Exception.Message)" -ForegroundColor Red
        return $false
    }
}

# Vérifier que l'application est accessible
Write-Host "1. Vérification de l'application..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/actuator/health" -UseBasicParsing -ErrorAction Stop
    if ($response.StatusCode -eq 200) {
        Write-Host "  ✓ Application accessible sur $baseUrl" -ForegroundColor Green
    }
} catch {
    Write-Host "  ✗ Application non accessible!" -ForegroundColor Red
    Write-Host "  Assurez-vous que l'application est démarrée avec ./start-app.ps1" -ForegroundColor Yellow
    exit 1
}

# Vérifier Keycloak
Write-Host ""
Write-Host "2. Vérification de Keycloak..." -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "$keycloakUrl/realms/mobileid/.well-known/openid-configuration" -ErrorAction Stop
    Write-Host "  ✓ Keycloak accessible" -ForegroundColor Green
    Write-Host "  Issuer: $($response.issuer)" -ForegroundColor Gray
} catch {
    Write-Host "  ✗ Keycloak non accessible!" -ForegroundColor Red
    exit 1
}

# Tester les logins
Write-Host ""
Write-Host "3. Test des authentifications..." -ForegroundColor Cyan
$tokens = @{}

foreach ($user in $testUsers) {
    Write-Host ""
    $token = Test-Login -Email $user.email -Password $user.password -Name $user.name
    if ($token) {
        $tokens[$user.email] = $token
    }
}

# Tester userinfo avec le premier token valide
Write-Host ""
Write-Host "4. Test de l'endpoint UserInfo..." -ForegroundColor Cyan
$firstToken = $tokens.Values | Select-Object -First 1
if ($firstToken) {
    Write-Host ""
    Test-UserInfo -Token $firstToken
} else {
    Write-Host "  ⚠ Aucun token valide pour tester userinfo" -ForegroundColor Yellow
    Write-Host "  Vérifiez les mots de passe des utilisateurs de test" -ForegroundColor Yellow
}

# Tester la création d'utilisateur
Write-Host ""
Write-Host "5. Test de création d'utilisateur..." -ForegroundColor Cyan
Write-Host ""
Test-Register

# Résumé
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Résumé des tests" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Tokens valides obtenus: $($tokens.Count)/$($testUsers.Count)" -ForegroundColor $(if ($tokens.Count -eq $testUsers.Count) { "Green" } else { "Yellow" })
Write-Host ""

if ($tokens.Count -eq 0) {
    Write-Host "⚠ ATTENTION: Aucun login réussi!" -ForegroundColor Red
    Write-Host ""
    Write-Host "Actions à faire:" -ForegroundColor Yellow
    Write-Host "1. Vérifiez que les utilisateurs existent dans Keycloak" -ForegroundColor Yellow
    Write-Host "2. Mettez à jour les mots de passe dans ce script" -ForegroundColor Yellow
    Write-Host "3. Consultez http://localhost:8180 pour gérer les utilisateurs" -ForegroundColor Yellow
} else {
    Write-Host "�� Intégration Keycloak fonctionnelle!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Vous pouvez maintenant:" -ForegroundColor Green
    Write-Host "  - Utiliser les endpoints /api/keycloak/*" -ForegroundColor White
    Write-Host "  - Tester avec Swagger UI: $baseUrl/api/swagger" -ForegroundColor White
    Write-Host "  - Gérer les utilisateurs dans Keycloak: $keycloakUrl" -ForegroundColor White
}

Write-Host ""
