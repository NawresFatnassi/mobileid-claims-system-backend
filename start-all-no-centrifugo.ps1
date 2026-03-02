# Script de démarrage - Version sans Centrifugo
# Usage: .\start-all-no-centrifugo.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  MobileID Backend - No Centrifugo" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Couleurs
$InfoColor = "Cyan"
$SuccessColor = "Green"
$ErrorColor = "Red"
$WarningColor = "Yellow"

# Fonction pour afficher les messages
function Log-Info { Write-Host "ℹ️  $args" -ForegroundColor $InfoColor }
function Log-Success { Write-Host "✅ $args" -ForegroundColor $SuccessColor }
function Log-Error { Write-Host "❌ $args" -ForegroundColor $ErrorColor }
function Log-Warning { Write-Host "⚠️  $args" -ForegroundColor $WarningColor }

# Étape 1: Vérifier les prérequis
Log-Info "Étape 1: Vérification des prérequis..."
$hasDocker = $null -ne (Get-Command docker -ErrorAction SilentlyContinue)
$hasMaven = $null -ne (Get-Command mvn -ErrorAction SilentlyContinue)
$hasJava = $null -ne (Get-Command java -ErrorAction SilentlyContinue)

if (-not $hasDocker) {
    Log-Error "Docker n'est pas installé. Veuillez installer Docker."
    exit 1
}

if (-not $hasMaven) {
    Log-Error "Maven n'est pas installé. Veuillez installer Maven."
    exit 1
}

if (-not $hasJava) {
    Log-Error "Java n'est pas installé. Veuillez installer Java 17 ou supérieur."
    exit 1
}

Log-Success "Tous les prérequis sont présents"
Write-Host ""

# Étape 2: Démarrer les services Docker
Log-Info "Étape 2: Démarrage des services Docker (MongoDB, PostgreSQL, Keycloak, MailHog)..."

try {
    docker-compose up -d
    Log-Success "Services Docker démarrés avec succès"
    Write-Host ""

    # Afficher le statut
    Log-Info "Statut des services:"
    docker-compose ps
} catch {
    Log-Error "Erreur lors du démarrage des services Docker: $_"
    exit 1
}

Write-Host ""

# Étape 3: Attendre que les services soient prêts
Log-Info "Étape 3: Attente du démarrage des services (cela peut prendre 30-60 secondes)..."
Start-Sleep -Seconds 10

$maxRetries = 30
$retry = 0
$keycloakReady = $false

while ($retry -lt $maxRetries -and -not $keycloakReady) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8180/admin/realms" -UseBasicParsing -ErrorAction SilentlyContinue
        if ($response.StatusCode -eq 200) {
            $keycloakReady = $true
        }
    } catch {
        # Keycloak pas encore prêt
    }

    if (-not $keycloakReady) {
        Write-Host "." -NoNewline -ForegroundColor $InfoColor
        Start-Sleep -Seconds 2
        $retry++
    }
}

if ($keycloakReady) {
    Log-Success "Services Docker sont prêts"
} else {
    Log-Warning "Les services Docker n'ont pas répondu à temps, mais ils sont probablement en cours de démarrage"
}

Write-Host ""
Write-Host "Services disponibles:" -ForegroundColor $InfoColor
Write-Host "  • MongoDB:   mongodb://localhost:27017/mobileid"
Write-Host "  • PostgreSQL: localhost:5432 (keycloak)"
Write-Host "  • Keycloak:  http://localhost:8180 (admin/admin)"
Write-Host "  • MailHog:   http://localhost:8025"
Write-Host ""

# Étape 4: Compiler l'application
Log-Info "Étape 4: Compilation du projet Maven..."

try {
    mvn clean package -DskipTests
    Log-Success "Compilation réussie"
} catch {
    Log-Error "Erreur lors de la compilation: $_"
    exit 1
}

Write-Host ""

# Étape 5: Information sur le démarrage de l'application
Log-Info "Étape 5: Préparation au démarrage de l'application"
Write-Host ""
Write-Host "L'application peut maintenant être lancée avec:" -ForegroundColor $InfoColor
Write-Host "  mvn spring-boot:run" -ForegroundColor $WarningColor
Write-Host ""
Write-Host "Ou exécutez: .\start-app.ps1" -ForegroundColor $WarningColor
Write-Host ""

# Afficher les URLs utiles
Write-Host "URLs utiles une fois l'application lancée:" -ForegroundColor $InfoColor
Write-Host "  • API:        http://localhost:8080/api"
Write-Host "  • Swagger:    http://localhost:8080/api/swagger"
Write-Host "  • Health:     http://localhost:8080/actuator/health"
Write-Host ""

# Optionnel: Proposer de lancer l'app maintenant
$response = Read-Host "Voulez-vous lancer l'application maintenant? (y/n)"
if ($response -eq "y" -or $response -eq "Y") {
    Log-Info "Démarrage de l'application..."
    Write-Host ""
    mvn spring-boot:run
} else {
    Log-Success "Préparation terminée. Lancez l'application quand vous êtes prêt!"
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Démarrage terminé!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
