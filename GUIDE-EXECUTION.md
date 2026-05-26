# Guide d'exécution complet — PFE Monitoring IS webMethods

Ce document décrit **toutes les étapes**, de zéro jusqu'à un **dashboard Grafana fonctionnel**, pour le projet organisé en trois répertoires :

| Répertoire | Rôle |
|------------|------|
| `is-simulator-engine/` | Bibliothèque Java Maven (simulation des métriques IS) |
| `is-backend-api/` | Application Spring Boot 3.x (API REST sur le port 8080) |
| `is-monitoring-infra/` | Infrastructure Docker (Grafana + plugin Infinity) |

**Ordre impératif** : moteur → backend → tests API → Docker/Grafana → configuration dashboard.

> Configuration détaillée des panels Grafana : voir [`is-monitoring-infra/GUIDE-GRAFANA-DASHBOARD.md`](is-monitoring-infra/GUIDE-GRAFANA-DASHBOARD.md).

---

## Section 1 — Prérequis système

### 1.1 Logiciels à installer

| Composant | Version minimale | Rôle |
|-----------|------------------|------|
| **Java JDK** | 17 | Compilation et exécution Spring Boot |
| **Apache Maven** | 3.9+ | Build des modules Maven |
| **Docker Desktop** | 24.x+ | Exécution de Grafana en conteneur |
| **curl** (optionnel) | — | Tests API en ligne de commande |
| **Navigateur** | récent | Grafana, tests manuels |

### 1.2 Vérifier les installations

**Java 17**

```bash
java -version
```

Sortie attendue (exemple) :

```text
openjdk version "17.0.x" ...
```

**Maven**

```bash
mvn -version
```

Sortie attendue : `Apache Maven 3.9.x` (ou supérieur) et `Java version: 17`.

**Docker**

```bash
docker --version
docker compose version
```

Sortie attendue : Docker version 24.x ou supérieure.

### 1.3 Ports à libérer

| Port | Service |
|------|---------|
| **8080** | Backend Spring Boot `is-backend-api` |
| **3000** | Grafana (interface web) |

**Windows — vérifier si le port est utilisé**

```powershell
netstat -ano | findstr :8080
netstat -ano | findstr :3000
```

- **Aucune ligne** (ou seulement `TIME_WAIT` éphémère) → port probablement libre.
- Une ligne avec `LISTENING` → noter le **PID** (dernière colonne), puis identifier le processus :

```powershell
tasklist /FI "PID eq <PID>"
```

**Linux / macOS**

```bash
lsof -i :8080
lsof -i :3000
```

- Sortie vide → port libre.
- Une ligne avec un processus → arrêter l’application concernée ou changer le port (voir Section 7, problème 2).

### 1.4 Structure du projet

Depuis la racine du dépôt (ex. `C:\IS_Monitoring_ABB` ou `~/IS_Monitoring_ABB`) :

```text
IS_Monitoring_ABB/
├── is-simulator-engine/
├── is-backend-api/
├── is-monitoring-infra/
└── GUIDE-EXECUTION.md          ← ce fichier
```

---

## Section 2 — Compilation et installation du moteur

### 2.1 Pourquoi cette étape en premier ?

Le module `is-backend-api` déclare une dépendance Maven :

```xml
<dependency>
    <groupId>com.pfe</groupId>
    <artifactId>is-simulator-engine</artifactId>
    <version>1.0.0</version>
</dependency>
```

Maven résout cette dépendance dans le **dépôt local** (`~/.m2/repository`), pas dans un dépôt distant public. Si vous compilez `is-backend-api` **sans** avoir exécuté `mvn install` sur le moteur, vous obtiendrez :

```text
Could not find artifact com.pfe:is-simulator-engine:jar:1.0.0
```

### 2.2 Commandes

```bash
cd is-simulator-engine/
mvn clean install -DskipTests
```

**Ce que fait `mvn install`**

1. `clean` — supprime le dossier `target/`
2. `compile` — compile les sources Java
3. `package` — produit le JAR dans `target/`
4. **`install`** — copie le JAR et le POM dans le dépôt Maven local :

   - Linux/macOS : `~/.m2/repository/com/pfe/is-simulator-engine/1.0.0/`
   - Windows : `%USERPROFILE%\.m2\repository\com\pfe\is-simulator-engine\1.0.0\`

### 2.3 Vérifier l’installation

**Linux / macOS**

```bash
ls ~/.m2/repository/com/pfe/is-simulator-engine/1.0.0/
```

**Windows (PowerShell ou CMD)**

```powershell
dir $env:USERPROFILE\.m2\repository\com\pfe\is-simulator-engine\1.0.0\
```

Fichiers attendus :

```text
is-simulator-engine-1.0.0.jar
is-simulator-engine-1.0.0.pom
```

### 2.4 Sortie Maven attendue (extrait)

```text
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

En cas d’échec : vérifier Java 17 (`JAVA_HOME`) et Maven (`mvn -version`).

---

## Section 3 — Compilation et lancement du backend

### 3.1 Compiler et packager

```bash
cd ../is-backend-api/
mvn clean package -DskipTests
```

### 3.2 Vérifier le JAR exécutable

**Linux / macOS**

```bash
ls target/*.jar
```

**Windows**

```powershell
dir target\*.jar
```

Fichier principal (exécutable Spring Boot) :

```text
target/is-backend-api-1.0.0.jar
```

> Un second JAR `*.jar.original` peut exister : c’est la version non « repackagée ». Utiliser **`is-backend-api-1.0.0.jar`** pour `java -jar`.

### 3.3 Lancer le backend

**Mode production (JAR)**

```bash
java -jar target/is-backend-api-1.0.0.jar
```

**Mode développement (Maven)**

```bash
mvn spring-boot:run
```

Laisser ce terminal **ouvert** : le serveur doit rester actif.

### 3.4 Comportement au démarrage

| Élément | Détail |
|---------|--------|
| **URL** | http://localhost:8080 |
| **Nom application** | `is-monitoring-backend` (voir `application.properties`) |
| **Actuator health** | http://localhost:8080/actuator/health |
| **API monitoring** | http://localhost:8080/api/monitoring/* |

**Messages à repérer dans les logs** (ordre approximatif) :

```text
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
 ...
 :: Spring Boot ::                (v3.2.x)

...
Started IsBackendApiApplication in X.XXX seconds
Tomcat started on port 8080 (http) with context path ''
```

Les services du moteur (`@Scheduled(fixedRate = 5000)`) démarrent automatiquement : les métriques **évoluent toutes les 5 secondes** sans action supplémentaire.

### 3.5 Test rapide (navigateur ou curl)

```bash
curl -s http://localhost:8080/actuator/health
```

Réponse attendue :

```json
{"status":"UP"}
```

---

## Section 4 — Tests cURL des 10 endpoints API

**Prérequis** : backend démarré sur le port 8080.

Les valeurs JSON **varient** à chaque appel (simulation). Les exemples ci-dessous sont **réalistes** ; vos chiffres peuvent différer légèrement.

---

### 4.1 Health — Santé globale

**Bash / Linux / macOS / Git Bash**

```bash
curl -X GET http://localhost:8080/api/monitoring/health -H "Accept: application/json"
```

**Windows PowerShell**

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/monitoring/health" -Headers @{ Accept = "application/json" } | Select-Object -ExpandProperty Content
```

**Exemple de réponse**

```json
{
  "status": "GREEN",
  "uptimeSeconds": 18432,
  "serverVersion": "webMethods IS 10.15",
  "lastCheckTime": "2026-05-23T21:05:12.456789012Z"
}
```

| Champ | Interprétation |
|-------|----------------|
| `status` | `GREEN` = OK, `ORANGE` = dégradé, `RED` = critique |
| `uptimeSeconds` | Uptime simulé (0–86400 s) |
| `serverVersion` | Version IS fixe |
| `lastCheckTime` | Horodatage ISO-8601 du dernier calcul |

---

### 4.2 Threads

```bash
curl -X GET http://localhost:8080/api/monitoring/threads -H "Accept: application/json"
```

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/monitoring/threads" -Headers @{ Accept = "application/json" } | Select-Object -ExpandProperty Content
```

**Exemple**

```json
{
  "activeThreads": 87,
  "idleThreads": 22,
  "maxPoolSize": 200,
  "cpuUsagePercent": 34.27
}
```

| Champ | Interprétation |
|-------|----------------|
| `activeThreads` | Threads actifs (5–150) |
| `idleThreads` | Threads inactifs (0–50) |
| `maxPoolSize` | Taille max du pool (fixe 200) |
| `cpuUsagePercent` | Charge CPU simulée (0–100 %) |

---

### 4.3 Memory

```bash
curl -X GET http://localhost:8080/api/monitoring/memory -H "Accept: application/json"
```

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/monitoring/memory" -Headers @{ Accept = "application/json" } | Select-Object -ExpandProperty Content
```

**Exemple**

```json
{
  "usedHeapMB": 1536,
  "maxHeapMB": 4096,
  "heapUsagePercent": 37.5,
  "usedNonHeapMB": 256
}
```

| Champ | Interprétation |
|-------|----------------|
| `heapUsagePercent` | `(usedHeapMB / maxHeapMB) × 100` |
| `usedHeapMB` / `maxHeapMB` | Heap JVM simulée en Mo |

---

### 4.4 Sessions

```bash
curl -X GET http://localhost:8080/api/monitoring/sessions -H "Accept: application/json"
```

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/monitoring/sessions" -Headers @{ Accept = "application/json" } | Select-Object -ExpandProperty Content
```

**Exemple**

```json
{
  "activeSessions": 247,
  "peakSessions": 312,
  "timedOutSessions": 3,
  "avgSessionDurationMs": 8450
}
```

| Champ | Interprétation |
|-------|----------------|
| `peakSessions` | Toujours ≥ `activeSessions` |
| `timedOutSessions` | Sessions expirées (0–20) |

---

### 4.5 Ports

```bash
curl -X GET http://localhost:8080/api/monitoring/ports -H "Accept: application/json"
```

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/monitoring/ports" -Headers @{ Accept = "application/json" } | Select-Object -ExpandProperty Content
```

**Exemple**

```json
{
  "portName": "HTTPListener",
  "port": 5555,
  "status": "RUNNING",
  "activeConnections": 142,
  "requestsPerMinute": 387
}
```

| Champ | Interprétation |
|-------|----------------|
| `status` | `RUNNING` (~95 %) ou `STOPPED` |
| `requestsPerMinute` | Débit HTTP simulé |

---

### 4.6 File polling

```bash
curl -X GET http://localhost:8080/api/monitoring/file-polling -H "Accept: application/json"
```

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/monitoring/file-polling" -Headers @{ Accept = "application/json" } | Select-Object -ExpandProperty Content
```

**Exemple**

```json
{
  "listenerName": "FilePollingListener_IN",
  "filesDetected": 12,
  "filesProcessed": 10,
  "filesInError": 2,
  "lastPollTime": "2026-05-23T21:05:17.123456789Z"
}
```

| Champ | Interprétation |
|-------|----------------|
| `filesProcessed` | ≤ `filesDetected` |
| `filesInError` | Fichiers en erreur (0–5) |

---

### 4.7 JDBC

```bash
curl -X GET http://localhost:8080/api/monitoring/jdbc -H "Accept: application/json"
```

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/monitoring/jdbc" -Headers @{ Accept = "application/json" } | Select-Object -ExpandProperty Content
```

**Exemple**

```json
{
  "poolName": "ISInternal",
  "activeConnections": 8,
  "minPoolSize": 2,
  "maxPoolSize": 10,
  "waitingRequests": 1,
  "avgResponseTimeMs": 124.56
}
```

| Champ | Interprétation |
|-------|----------------|
| `poolName` | Pool fixe `ISInternal` |
| `activeConnections` | Connexions actives (0–20, max pool 10 pour seuils Grafana) |

---

### 4.8 Packages

```bash
curl -X GET http://localhost:8080/api/monitoring/packages -H "Accept: application/json"
```

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/monitoring/packages" -Headers @{ Accept = "application/json" } | Select-Object -ExpandProperty Content
```

**Exemple**

```json
{
  "totalPackages": 12,
  "enabledPackages": 10,
  "disabledPackages": 2,
  "packagesWithErrors": 1,
  "topPackages": ["WmPublic", "WmIS", "WmART"]
}
```

| Champ | Interprétation |
|-------|----------------|
| `disabledPackages` | `totalPackages - enabledPackages` |
| `topPackages` | Liste fixe de 3 packages fictifs |

---

### 4.9 Flow performance

```bash
curl -X GET http://localhost:8080/api/monitoring/flow-performance -H "Accept: application/json"
```

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/monitoring/flow-performance" -Headers @{ Accept = "application/json" } | Select-Object -ExpandProperty Content
```

**Exemple**

```json
{
  "serviceName": "pub.flow:WmFlowService",
  "invocationsTotal": 15432,
  "invocationsSuccess": 15103,
  "invocationsError": 329,
  "avgExecutionTimeMs": 842.15,
  "successRate": 97.87
}
```

| Champ | Interprétation |
|-------|----------------|
| `invocationsTotal` | Compteur croissant (simulation) |
| `successRate` | Pourcentage de succès |

---

### 4.10 Security

```bash
curl -X GET http://localhost:8080/api/monitoring/security -H "Accept: application/json"
```

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/monitoring/security" -Headers @{ Accept = "application/json" } | Select-Object -ExpandProperty Content
```

**Exemple**

```json
{
  "failedLoginAttempts": 3,
  "activeAdminSessions": 2,
  "blockedIPs": 1,
  "lastSecurityEvent": "LOGIN_FAILED",
  "eventTimestamp": "2026-05-23T21:05:20.987654321Z"
}
```

| Champ | Interprétation |
|-------|----------------|
| `lastSecurityEvent` | `NONE`, `LOGIN_FAILED`, `IP_BLOCKED`, `SESSION_EXPIRED` |

---

### 4.11 Vérifier que les valeurs fluctuent

Exécuter deux fois la même commande avec 6 secondes d’écart :

```bash
curl -s http://localhost:8080/api/monitoring/threads
sleep 6
curl -s http://localhost:8080/api/monitoring/threads
```

Les champs numériques (`activeThreads`, etc.) doivent **changer** légèrement.

---

## Section 5 — Lancement de l'infrastructure Docker

**Prérequis** : Docker Desktop démarré ; backend toujours actif sur le port 8080.

### 5.1 Démarrer Grafana

```bash
cd ../is-monitoring-infra/
docker compose up -d
```

### 5.2 Vérifier le conteneur

```bash
docker compose ps
```

Sortie attendue :

```text
NAME                    IMAGE                    STATUS          PORTS
grafana-is-monitoring   grafana/grafana:10.4.0   Up X seconds    0.0.0.0:3000->3000/tcp
```

### 5.3 Consulter les logs (plugin Infinity)

```bash
docker compose logs -f grafana
```

Attendre **30 à 60 secondes** au premier démarrage. Chercher une ligne du type :

```text
Plugin yesoreyeram-infinity-datasource registered
```

ou message d’installation du plugin. Arrêter l’affichage des logs : `Ctrl+C`.

### 5.4 Accès Grafana

| Élément | Valeur |
|---------|--------|
| **URL** | http://localhost:3000 |
| **Utilisateur** | `admin` |
| **Mot de passe** | `admin123` |

**Windows PowerShell (rappel)**

```powershell
Write-Host "Grafana accessible sur : http://localhost:3000"
Write-Host "Identifiants : admin / admin123"
```

### 5.5 Test réseau depuis le conteneur vers le backend

```bash
docker exec grafana-is-monitoring wget -qO- http://host.docker.internal:8080/api/monitoring/health
```

Si `wget` n’est pas disponible dans l’image, tester depuis l’UI Grafana (panel Infinity) ou depuis l’hôte avec `curl` sur `localhost:8080`.

### 5.6 Commandes de cycle de vie

| Action | Commande |
|--------|----------|
| **Arrêter** (conserver les données) | `docker compose down` |
| **Redémarrer** sans perdre les dashboards | `docker compose restart` |
| **Reset complet** (supprime volumes) | `docker compose down -v` |

---

## Section 6 — Vérification bout en bout

### 6.1 Checklist

- [ ] **1.** Backend répond : http://localhost:8080/api/monitoring/health
- [ ] **2.** La réponse JSON contient `"status"` avec `GREEN`, `ORANGE` ou `RED`
- [ ] **3.** Grafana accessible : http://localhost:3000 (page de connexion)
- [ ] **4.** Datasource **IS-Backend-Infinity** créée → **Save & test** OK
- [ ] **5.** Panel test Infinity : URL `http://host.docker.internal:8080/api/monitoring/health` → données JSON visibles
- [ ] **6.** Dashboard **IS webMethods – Monitoring** créé avec les 10 panels (voir guide Grafana)
- [ ] **7.** Refresh dashboard réglé sur **5s** ; les valeurs changent toutes les ~5 secondes
- [ ] **8.** Seuils couleur vert / orange / rouge visibles sur les panels configurés

### 6.2 Scénario de validation rapide (5 minutes)

1. Terminal 1 : `java -jar target/is-backend-api-1.0.0.jar` (dans `is-backend-api/`)
2. Terminal 2 : `docker compose up -d` (dans `is-monitoring-infra/`)
3. Navigateur hôte : http://localhost:8080/api/monitoring/health → JSON OK
4. Navigateur : http://localhost:3000 → login `admin` / `admin123`
5. Connections → Data sources → Infinity → `IS-Backend-Infinity` → Save & test
6. Créer un panel Stat test avec URL `http://host.docker.internal:8080/api/monitoring/health`, JSON Path `$.status`
7. Configurer le dashboard complet selon `GUIDE-GRAFANA-DASHBOARD.md`

### 6.3 Ordre des terminaux recommandé

```text
Terminal 1 (backend)  : is-backend-api     → java -jar ...  (toujours actif)
Terminal 2 (infra)      : is-monitoring-infra → docker compose up -d
Terminal 3 (tests)      : curl / PowerShell   → tests ponctuels
Navigateur              : Grafana + API       → validation UI
```

---

## Section 7 — Résolution des problèmes courants

### PROBLÈME 1 — `Artifact not found: com.pfe:is-simulator-engine`

| | |
|---|---|
| **Symptôme** | `mvn package` échoue sur `is-backend-api` |
| **Cause** | Le moteur n’est pas dans le dépôt Maven local |
| **Solution** | `cd is-simulator-engine` puis `mvn clean install -DskipTests`, puis recompiler le backend |

---

### PROBLÈME 2 — Port 8080 déjà utilisé

| | |
|---|---|
| **Symptôme** | `Port 8080 was already in use` au démarrage Spring Boot |
| **Cause** | Autre application (Tomcat, ancien backend, etc.) |
| **Solution A** | Arrêter le processus (voir Section 1.3, `netstat` / `lsof`) |
| **Solution B** | Changer le port dans `is-backend-api/src/main/resources/application.properties` : `server.port=8081` |
| **Impact Grafana** | Utiliser `http://host.docker.internal:8081/...` dans toutes les URLs Infinity |

---

### PROBLÈME 3 — Grafana affiche « No data »

| Cause | Solution |
|-------|----------|
| **A** — `host.docker.internal` non résolu (Linux) | Vérifier `extra_hosts: host.docker.internal:host-gateway` dans `docker-compose.yml` ; `docker compose down && docker compose up -d` |
| **B** — Backend arrêté | `curl http://localhost:8080/api/monitoring/health` sur l’hôte |
| **C** — URL `localhost:8080` dans Grafana | Remplacer par **`host.docker.internal:8080`** dans les requêtes Infinity |
| **D** — Root selector incorrect | Laisser le **Root selector** vide ; utiliser `$.champ` |

---

### PROBLÈME 4 — Plugin Infinity absent

| | |
|---|---|
| **Symptôme** | Plugin introuvable dans Administration → Plugins |
| **Cause** | Téléchargement échoué au premier démarrage (réseau, proxy) |
| **Solution** | `docker compose down` puis `docker compose up -d` ; consulter `docker compose logs grafana` ; vérifier la connexion Internet |

---

### PROBLÈME 5 — Les valeurs ne fluctuent pas dans Grafana

| | |
|---|---|
| **Symptôme** | Chiffres figés malgré backend actif |
| **Cause** | Refresh dashboard désactivé ou backend/simulateur inactif |
| **Solution** | Dashboard → en haut à droite → **Refresh : 5s** ; time range **Last 5 minutes** ; vérifier que `curl` montre des changements toutes les 5 s |

---

### PROBLÈME 6 — `BUILD FAILURE` Java version incorrecte

| | |
|---|---|
| **Symptôme** | Erreur de compilation « release version 17 not supported » |
| **Solution** | Installer JDK 17 et définir `JAVA_HOME` vers ce JDK |

---

### PROBLÈME 7 — Docker Desktop non démarré

| | |
|---|---|
| **Symptôme** | `Cannot connect to the Docker daemon` |
| **Solution** | Lancer Docker Desktop et attendre l’état « Running » |

---

## Récapitulatif — URLs importantes

| Composant | URL | Statut attendu |
|-----------|-----|----------------|
| **Backend API — Health** | http://localhost:8080/api/monitoring/health | JSON 200 OK, champ `status` |
| **Backend API — Threads** | http://localhost:8080/api/monitoring/threads | JSON 200 OK |
| **Backend API — Memory** | http://localhost:8080/api/monitoring/memory | JSON 200 OK |
| **Backend API — Sessions** | http://localhost:8080/api/monitoring/sessions | JSON 200 OK |
| **Backend API — Ports** | http://localhost:8080/api/monitoring/ports | JSON 200 OK |
| **Backend API — File polling** | http://localhost:8080/api/monitoring/file-polling | JSON 200 OK |
| **Backend API — JDBC** | http://localhost:8080/api/monitoring/jdbc | JSON 200 OK |
| **Backend API — Packages** | http://localhost:8080/api/monitoring/packages | JSON 200 OK |
| **Backend API — Flow** | http://localhost:8080/api/monitoring/flow-performance | JSON 200 OK |
| **Backend API — Security** | http://localhost:8080/api/monitoring/security | JSON 200 OK |
| **Grafana UI** | http://localhost:3000 | Page de login |
| **Grafana → Backend** (depuis Docker) | http://host.docker.internal:8080/api/monitoring/... | JSON accessible depuis Infinity |
| **Spring Actuator** | http://localhost:8080/actuator/health | `{"status":"UP"}` |
| **Spring Actuator Info** | http://localhost:8080/actuator/info | JSON (selon config) |

---

## Enchaînement complet (résumé une page)

```bash
# 1. Moteur
cd is-simulator-engine
mvn clean install -DskipTests

# 2. Backend (nouveau terminal ou après install)
cd ../is-backend-api
mvn clean package -DskipTests
java -jar target/is-backend-api-1.0.0.jar

# 3. Tests (autre terminal)
curl http://localhost:8080/api/monitoring/health

# 4. Grafana
cd ../is-monitoring-infra
docker compose up -d
docker compose logs -f grafana   # vérifier plugin Infinity

# 5. Navigateur : http://localhost:3000 → configurer dashboard
#    (voir is-monitoring-infra/GUIDE-GRAFANA-DASHBOARD.md)
```

---

*Guide d'exécution — PFE Monitoring IS webMethods autonome — Projet `IS_Monitoring_ABB`.*
