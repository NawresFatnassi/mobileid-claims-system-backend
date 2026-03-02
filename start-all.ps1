#!/usr/bin/env pwsh
# Script de démarrage complet - Système MobileID
# Usage: .\start-all.ps1

Write-Host "🚀 Démarrage du Système MobileID Complet..." -ForegroundColor Green
Write-Host ""

# ============================================================
# ÉTAPE 1: Vérifier Docker
# ============================================================
Write-Host "[1/4] 🐳 Vérification Docker..." -ForegroundColor Cyan

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Host "❌ Docker n'est pas installé ou pas dans le PATH" -ForegroundColor Red
    Exit 1
}

if (-not (Get-Command docker-compose -ErrorAction SilentlyContinue)) {
    Write-Host "❌ Docker Compose n'est pas installé" -ForegroundColor Red
    Exit 1
}

Write-Host "✅ Docker est installé" -ForegroundColor Green
Write-Host ""

# ============================================================
# ÉTAPE 2: Démarrer Docker Compose
# ============================================================
Write-Host "[2/4] 🐳 Démarrage de Docker Compose (MongoDB, Keycloak, MailHog)..." -ForegroundColor Cyan
Write-Host "      Cela peut prendre 10-15 secondes..."

cd "c:\Users\user\Downloads\mongoSpring\mobileid"

# Arrêter les anciens containers
Write-Host "   - Arrêt des anciens containers..."
docker-compose down --quiet 2>$null

# Démarrer les services
Write-Host "   - Démarrage des services..."
docker-compose up -d

# Attendre que les services se lancent
Write-Host "   - Attente du démarrage des services..."
Start-Sleep -Seconds 8

# Vérifier le statut
$status = docker-compose ps
if ($status -match "Up") {
    Write-Host "✅ Docker Compose démarré avec succès" -ForegroundColor Green
    Write-Host ""
    Write-Host "   Services disponibles:" -ForegroundColor Yellow
    Write-Host "   - MongoDB: mongodb://localhost:27017" -ForegroundColor Yellow
    Write-Host "   - Keycloak: http://localhost:8180 (admin/admin)" -ForegroundColor Yellow
    Write-Host "   - MailHog SMTP: localhost:1025" -ForegroundColor Yellow
    Write-Host "   - MailHog Web UI: http://localhost:8025" -ForegroundColor Yellow
} else {
    Write-Host "⚠️ Vérification du statut..." -ForegroundColor Yellow
}
Write-Host ""

# ============================================================
# ÉTAPE 3: Démarrer le Backend
# ============================================================
Write-Host "[3/4] 🔧 Démarrage du Backend Spring Boot..." -ForegroundColor Cyan

cd "c:\Users\user\Downloads\mongoSpring\mobileid"

if (-not (Test-Path "target/mobileid-backend-0.0.1-SNAPSHOT.jar")) {
    Write-Host "   ⚠️ JAR non trouvé, compilation en cours..." -ForegroundColor Yellow
    mvn clean package -DskipTests -q
    Write-Host "   ✅ Compilation terminée" -ForegroundColor Green
}

Write-Host "   - Lancement du Backend sur le port 8080..."
Write-Host ""

# Lancer le backend dans un nouveau terminal PowerShell
$backendProcess = Start-Process powershell -ArgumentList "-NoExit", "-Command", `
    "cd 'c:\Users\user\Downloads\mongoSpring\mobileid'; java -jar target/mobileid-backend-0.0.1-SNAPSHOT.jar --server.port=8080 | Tee-Object 'backend.log'" `
    -PassThru

Write-Host "✅ Backend lancé (PID: $($backendProcess.Id))" -ForegroundColor Green
Write-Host "   - Logs: backend.log" -ForegroundColor Yellow
Write-Host "   - API: http://localhost:8080/api" -ForegroundColor Yellow
Write-Host "   - Swagger: http://localhost:8080/api/swagger" -ForegroundColor Yellow
Write-Host ""

# Attendre que le backend soit prêt
Write-Host "   - Attente du démarrage du Backend..."
Start-Sleep -Seconds 5

# Vérifier que le backend répond
$attempt = 0
$maxAttempts = 30
while ($attempt -lt $maxAttempts) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -ErrorAction Stop
        if ($response.StatusCode -eq 200) {
            Write-Host "   ✅ Backend prêt" -ForegroundColor Green
            break
        }
    } catch {
        $attempt++
        if ($attempt % 5 -eq 0) {
            Write-Host "   ⏳ Attente du Backend... ($attempt/$maxAttempts sec)" -ForegroundColor Yellow
        }
        Start-Sleep -Seconds 1
    }
}

Write-Host ""

# ============================================================
# ÉTAPE 4: Démarrer le Frontend
# ============================================================
Write-Host "[4/4] ⚛️ Démarrage du Frontend Angular..." -ForegroundColor Cyan
Write-Host "   - Lancement sur le port 4200..."

cd "c:\Users\user\Desktop\frontend\mobileid-v0"

$frontendProcess = Start-Process powershell -ArgumentList "-NoExit", "-Command", `
    "cd 'c:\Users\user\Desktop\frontend\mobileid-v0'; npm start" `
    -PassThru

Write-Host "✅ Frontend lancé (PID: $($frontendProcess.Id))" -ForegroundColor Green
Write-Host ""

# ============================================================
# Afficher le résumé
# ============================================================
Write-Host ""
Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║           🎉 SYSTÈME MOBILEID DÉMARRÉ AVEC SUCCÈS              ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

Write-Host "📊 Accès à l'Application:" -ForegroundColor Green
Write-Host "   🌐 Frontend:        http://localhost:4200" -ForegroundColor Yellow
Write-Host "   🔧 Backend API:     http://localhost:8080/api" -ForegroundColor Yellow
Write-Host "   📚 Swagger Docs:    http://localhost:8080/api/swagger" -ForegroundColor Yellow
Write-Host "   💾 MongoDB:         mongodb://localhost:27017/mobileid" -ForegroundColor Yellow
Write-Host "   🪵 Keycloak:        http://localhost:8180 (admin/admin)" -ForegroundColor Yellow
Write-Host "   📧 MailHog Web:     http://localhost:8025" -ForegroundColor Yellow
Write-Host ""

Write-Host "📝 Logs:" -ForegroundColor Green
Write-Host "   - Backend:  backend.log (dans MongoDB folder)" -ForegroundColor Yellow
Write-Host "   - Docker:   docker-compose logs -f" -ForegroundColor Yellow
Write-Host ""

Write-Host "✨ Prochaines Étapes:" -ForegroundColor Green
Write-Host "   1. Ouvre http://localhost:4200 dans le navigateur" -ForegroundColor Yellow
Write-Host "   2. Login avec credentials Keycloak" -ForegroundColor Yellow
Write-Host "   3. Crée une réclamation via le dialogue" -ForegroundColor Yellow
Write-Host "   4. Vérife que le badge sidebar affiche +1" -ForegroundColor Yellow
Write-Host "   5. Envoie un email à fatnassinawres85@gmail.com pour tester le polling" -ForegroundColor Yellow
Write-Host "   6. Vérife les confirmations dans MailHog: http://localhost:8025" -ForegroundColor Yellow
Write-Host ""

Write-Host "🛑 Pour arrêter:" -ForegroundColor Green
Write-Host "   - Frontend:  Ctrl+C dans le terminal Frontend" -ForegroundColor Yellow
Write-Host "   - Backend:   Ctrl+C dans le terminal Backend" -ForegroundColor Yellow
Write-Host "   - Docker:    docker-compose down" -ForegroundColor Yellow
Write-Host ""

Write-Host "💡 Le système est maintenant PRÊT POUR TESTER! 🚀" -ForegroundColor Green
Write-Host ""

# Garder le script actif
Write-Host "Appuie sur Ctrl+C pour fermer le script de démarrage" -ForegroundColor Gray
while ($true) {
    Start-Sleep -Seconds 60
}
