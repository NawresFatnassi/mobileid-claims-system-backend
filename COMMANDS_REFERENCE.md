# 🚀 Commandes Essentielles - MobileID Backend

## ⚡ Commandes Rapides

### 1️⃣ Démarrage Automatisé (RECOMMANDÉ)
```powershell
.\start-all-no-centrifugo.ps1
```
Cela va:
- ✅ Vérifier les prérequis (Java, Maven, Docker)
- ✅ Démarrer les services Docker
- ✅ Compiler le projet
- ✅ Optionnellement lancer l'app

---

### 2️⃣ Démarrage Manuel

#### Étape 1: Services Docker
```bash
docker-compose up -d
```

#### Étape 2: Compilation
```bash
mvn clean compile
```

#### Étape 3: Lancer l'Application
```bash
mvn spring-boot:run
```

**L'app est maintenant disponible sur:** http://localhost:8080

---

## 🐳 Commandes Docker

### Démarrer tous les services
```bash
docker-compose up -d
```

### Voir le statut des services
```bash
docker-compose ps
```

### Voir les logs (tous les services)
```bash
docker-compose logs -f
```

### Voir les logs d'un service spécifique
```bash
docker-compose logs -f keycloak
docker-compose logs -f mongodb
docker-compose logs -f postgres
docker-compose logs -f mailhog
```

### Arrêter tous les services
```bash
docker-compose down
```

### Arrêter et supprimer les volumes (⚠️ SUPPRIME LES DONNÉES)
```bash
docker-compose down -v
```

### Redémarrer un service
```bash
docker-compose restart keycloak
docker-compose restart mongodb
docker-compose restart postgres
docker-compose restart mailhog
```

---

## 📦 Commandes Maven

### Compiler uniquement
```bash
mvn clean compile
```

### Compiler avec lint warnings
```bash
mvn clean compile -Xlint:unchecked
```

### Lancer les tests
```bash
mvn clean test
```

### Packager (créer JAR)
```bash
mvn clean package
```

### Packager sans tests
```bash
mvn clean package -DskipTests
```

### Lancer l'application
```bash
mvn spring-boot:run
```

### Lancer avec debug
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--debug"
```

### Lancer sur un port différent
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=9090"
```

### Voir les dépendances
```bash
mvn dependency:tree
```

### Vérifier les vulnérabilités
```bash
mvn dependency:check
```

---

## ⚙️ Vérifications Système

### Vérifier Java
```bash
java -version
# Doit être Java 17+
```

### Vérifier Maven
```bash
mvn --version
# Doit être Maven 3.8+
```

### Vérifier Docker
```bash
docker --version
docker-compose --version
```

### Vérifier les ports utilisés
```bash
# Windows
netstat -ano

# Linux/Mac
lsof -i :8080
lsof -i :27017
lsof -i :5432
```

---

## 🧪 Tests d'API

### Test de Health Check
```bash
curl http://localhost:8080/actuator/health
```

### Accéder à Swagger UI
```
Ouvrir dans le navigateur:
http://localhost:8080/api/swagger
```

### Obtenir un Token Keycloak
```bash
curl -X POST http://localhost:8180/realms/mobileid/protocol/openid-connect/token \
  -d "grant_type=password" \
  -d "client_id=mobileid-client" \
  -d "client_secret=keycloak-secret-key" \
  -d "username=user@example.com" \
  -d "password=password"
```

### Utiliser le Token pour appeler l'API
```bash
# Remplacez TOKEN par le token obtenu ci-dessus
curl -H "Authorization: Bearer TOKEN" \
  http://localhost:8080/api/claims
```

### Récupérer les infos utilisateur connecté
```bash
curl -H "Authorization: Bearer TOKEN" \
  http://localhost:8080/api/auth/me
```

---

## 📧 Accès aux Services

### MongoDB Shell
```bash
docker exec -it mobileid-mongodb mongosh

# Dans MongoDB:
use mobileid
show collections
db.claims.find()
```

### PostgreSQL Shell
```bash
docker exec -it mobileid-postgres psql -U keycloak -d keycloak

# Dans PostgreSQL:
\dt                    # Voir les tables
SELECT * FROM users;   # Voir les utilisateurs
```

### Keycloak Admin Console
```
Ouvrir:
http://localhost:8180/admin

Credentials:
Username: admin
Password: admin
```

### MailHog UI
```
Ouvrir:
http://localhost:8025
```

---

## 🔍 Logs & Debugging

### Logs en temps réel de l'application
```bash
mvn spring-boot:run | grep -v "^[[]"
```

### Voir le JAR généré
```bash
ls -lh target/mobileid-backend-*.jar
```

### Exécuter le JAR directement
```bash
java -jar target/mobileid-backend-0.0.1-SNAPSHOT.jar
```

### Logs detaillés Maven
```bash
mvn -X clean compile
```

### Logs du build
```bash
mvn clean package 2>&1 | tee build.log
```

---

## 🛠️ Troubleshooting Rapide

### ❌ "Port 8080 already in use"
```bash
# Trouver le processus
netstat -ano | findstr :8080

# Tuer le processus (remplacez PID)
taskkill /PID <PID> /F

# Ou changer de port
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=9090"
```

### ❌ "MongoDB connection refused"
```bash
# Redémarrer MongoDB
docker-compose restart mongodb

# Vérifier l'URI
# Doit être: mongodb://localhost:27017/mobileid
```

### ❌ "Build failure"
```bash
# Nettoyer et recompiler
mvn clean compile

# Vérifier Java 17+
java -version
```

### ❌ "Cannot connect to Keycloak"
```bash
# Vérifier que Keycloak est démarré
docker-compose ps

# Logs
docker-compose logs keycloak

# Redémarrer
docker-compose restart keycloak
```

---

## 📊 Commandes Utiles

### Voir la structure du projet
```bash
tree src/main/java/com/mobileid
```

### Chercher une classe
```bash
find src -name "*Controller.java"
find src -name "*Service.java"
```

### Chercher du texte
```bash
grep -r "CentrifugoPublisher" src/
# Doit retourner: aucun résultat (car supprimé)
```

### Compter les fichiers
```bash
find src/main/java -name "*.java" | wc -l
# Doit retourner: 58
```

### Voir la taille du JAR
```bash
ls -lh target/mobileid-backend-*.jar
```

---

## 💾 Sauvegardes & Restauration

### Exporter les données MongoDB
```bash
docker exec mobileid-mongodb mongodump --out /tmp/dump
docker cp mobileid-mongodb:/tmp/dump ./backup
```

### Restaurer les données MongoDB
```bash
docker cp ./backup/dump mobileid-mongodb:/tmp/
docker exec mobileid-mongodb mongorestore /tmp/dump
```

### Exporter la base Keycloak
```bash
docker exec mobileid-postgres pg_dump -U keycloak keycloak > keycloak.sql
```

### Restaurer la base Keycloak
```bash
docker exec -i mobileid-postgres psql -U keycloak keycloak < keycloak.sql
```

---

## 🚢 Déploiement Production

### Build final
```bash
mvn clean package -DskipTests
```

### Copier le JAR
```bash
cp target/mobileid-backend-0.0.1-SNAPSHOT.jar ./app.jar
```

### Lancer en production
```bash
java -jar app.jar \
  --spring.profiles.active=prod \
  --spring.data.mongodb.uri="mongodb://prod-mongo:27017/mobileid" \
  --app.keycloak.base-url="https://keycloak.prod.com"
```

### Avec variables d'environnement
```bash
export MONGODB_URI="mongodb://prod-mongo:27017/mobileid"
export KEYCLOAK_BASE_URL="https://keycloak.prod.com"

java -jar app.jar --spring.profiles.active=prod
```

---

## 📚 Documentation Rapide

### Fichiers à consulter
- **QUICKSTART_NO_CENTRIFUGO.md** - Guide complet (LIRE EN PREMIER)
- **API_DOCUMENTATION.md** - Toutes les APIs
- **PROJECT_OVERVIEW.md** - Vue d'ensemble du projet
- **CENTRIFUGO_REMOVAL_SUMMARY.md** - Détails techniques
- **REMOVAL_REPORT.md** - Rapport complet

### URLs Utiles
| Service | URL |
|---------|-----|
| Backend | http://localhost:8080 |
| Swagger | http://localhost:8080/api/swagger |
| Keycloak | http://localhost:8180/admin |
| MailHog | http://localhost:8025 |
| MongoDB | mongodb://localhost:27017 |

---

## ✅ Checklist de Démarrage

- [ ] Java 17+ installé: `java -version`
- [ ] Maven 3.8+ installé: `mvn --version`
- [ ] Docker installé: `docker --version`
- [ ] Docker Compose installé: `docker-compose --version`
- [ ] Services Docker lancés: `docker-compose up -d`
- [ ] Compilation réussie: `mvn clean compile`
- [ ] Application lancée: `mvn spring-boot:run`
- [ ] Swagger accessible: http://localhost:8080/api/swagger
- [ ] Keycloak accessible: http://localhost:8180/admin
- [ ] MongoDB accessible: http://localhost:27017

---

## 🎯 Résumé

### Pour Démarrer Rapidement:
```powershell
# Option 1: Automatisé (RECOMMANDÉ)
.\start-all-no-centrifugo.ps1

# Option 2: Manuel
docker-compose up -d
mvn clean compile
mvn spring-boot:run
```

### Pour Vérifier que ça Marche:
```bash
curl http://localhost:8080/actuator/health
# Doit retourner: {"status":"UP"}
```

### Pour Arrêter Complètement:
```bash
docker-compose down
```

---

**Version:** 0.0.1-SNAPSHOT  
**Date:** 2026-03-01  
**Status:** ✅ PRODUCTION READY

**Besoin d'aide?** → Voir [QUICKSTART_NO_CENTRIFUGO.md](QUICKSTART_NO_CENTRIFUGO.md)
