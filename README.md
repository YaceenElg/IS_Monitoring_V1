# IS Monitoring — Jumeau architectural webMethods (PFE Al Barid Bank)

Projet de fin d'études visant à **simuler le monitoring d'un Integration Server (IS) webMethods** dans un contexte bancaire réel, sans accès à un IS licencié en environnement de maquettage.

Un **JAR Spring Boot 3.2** (`is-backend-api`) agit comme **jumeau architectural (IS Emulator POC)** : il s'auto-surveille sur ses **ressources JVM/Tomcat/HikariCP authentiques**, expose une API REST calquée sur l'arborescence d'administration webMethods (`/rest/wm/root/...`), et alimente **Grafana 10** via le plugin **Infinity** (polling HTTP, **sans Prometheus**).

---

## Table des matières

1. [Contexte et objectifs](#contexte-et-objectifs)
2. [Architecture globale](#architecture-globale)
3. [Structure du dépôt](#structure-du-dépôt)
4. [Prérequis](#prérequis)
5. [Démarrage rapide](#démarrage-rapide)
6. [Module is-backend-api](#module-is-backend-api)
7. [API REST — référence complète](#api-rest--référence-complète)
8. [Actuator Spring Boot](#actuator-spring-boot)
9. [Métriques réelles vs simulées](#métriques-réelles-vs-simulées)
10. [Module is-monitoring-infra (Grafana)](#module-is-monitoring-infra-grafana)
11. [Module is-simulator-engine (legacy)](#module-is-simulator-engine-legacy)
12. [Grafana Infinity — URLs et JSON Path](#grafana-infinity--urls-et-json-path)
13. [Configuration](#configuration)
14. [Documentation complémentaire](#documentation-complémentaire)
15. [Dépannage](#dépannage)

---

## Contexte et objectifs

| Contrainte | Solution |
|------------|----------|
| Confidentialité Al Barid Bank | Packages et services nommés métier (`BAM_AlBarid_*`) |
| Pas d'IS webMethods en maquette | JAR Spring Boot = émulateur structuré |
| Pas de Prometheus / Terracotta / UM | Polling Grafana Infinity → API REST du JAR |
| Monitoring temps réel | Filtre HTTP + tâches `@Scheduled` + endpoint `/execute-service` |

**Livrable fonctionnel** : dashboard Grafana affichant mémoire, CPU, threads, HTTP, JDBC, sessions, flux, triggers, cache et scheduler — mis à jour toutes les **5 secondes** tant que le dashboard est ouvert.

---

## Architecture globale

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│  Machine hôte                                                                 │
│                                                                               │
│  ┌─────────────────────────────────┐   ┌──────────────────────────────────┐ │
│  │  is-backend-api  :8080          │   │  Grafana Docker  :3000            │ │
│  │  • JMX / JVM réel               │◄──│  • Plugin Infinity                │ │
│  │  • HikariCP + H2 (ISInternal)   │   │  • GET host.docker.internal:8080  │ │
│  │  • HttpMetricsFilter            │   │  • Refresh 5s                     │ │
│  │  • /rest/wm/root/*              │   └──────────────────────────────────┘ │
│  └─────────────────────────────────┘                                         │
│           ▲                                                                   │
│           │  curl / navigateur : http://localhost:8080                          │
└───────────┴───────────────────────────────────────────────────────────────────┘
```

| Composant | Port | Technologie |
|-----------|------|-------------|
| **IS Emulator (JAR)** | 8080 | Spring Boot 3.2.5, Java 17 |
| **Grafana** | 3000 | Docker 10.4.0 + Infinity datasource |

---

## Structure du dépôt

```text
IS_Monitoring_ABB/
├── README.md                              ← ce document
├── GUIDE-EXECUTION.md                     ← procédure build → tests → Grafana
│
├── is-backend-api/                        ← ★ Application principale (JAR)
│   ├── pom.xml
│   └── src/main/java/com/pfe/backend/
│       ├── IsBackendApiApplication.java
│       ├── config/WebCorsConfig.java
│       ├── filter/HttpMetricsFilter.java
│       ├── controller/IsMonitoringController.java
│       ├── dto/
│       │   ├── jvm/          JvmMemoryDto, CpuMetricsDto, ThreadMetricsDto
│       │   ├── http/         HttpMetricsDto
│       │   ├── jdbc/         JdbcPoolDto
│       │   ├── session/      SessionDto
│       │   ├── flow/         FlowExecutionDto, FlowStatsDto
│       │   ├── trigger/      TriggerMetricsDto
│       │   ├── cache/        CacheMetricsDto
│       │   └── scheduler/    SchedulerMetricsDto
│       └── service/
│           ├── jvm/          JvmMemoryService, CpuMetricsService, ThreadMetricsService
│           ├── http/         HttpMetricsService
│           ├── jdbc/         JdbcPoolService (HikariCP réel)
│           ├── session/      SessionRegistryService (@Service "wmSessionRegistry")
│           ├── flow/         FlowExecutionService
│           ├── trigger/      TriggerMetricsService
│           ├── cache/        CacheMetricsService
│           ├── scheduler/    SchedulerMetricsService
│           └── PackageRegistryService.java
│
├── is-monitoring-infra/                   ← Grafana Docker + provisioning
│   ├── docker-compose.yml
│   ├── README.md
│   ├── GUIDE-GRAFANA-DASHBOARD.md
│   └── grafana/
│       ├── provisioning/datasources/infinity.yml
│       ├── provisioning/dashboards/default.yml
│       └── dashboards/is-webmethods-monitoring.json
│
└── is-simulator-engine/                     ← LEGACY (non utilisé par le JAR actuel)
    └── ...
```

---

## Prérequis

| Outil | Version | Vérification |
|-------|---------|--------------|
| **JDK** | 17 | `java -version` |
| **Maven** | 3.9+ | `mvn -version` |
| **Docker Desktop** | 24.x+ | `docker --version` |

**Ports libres** : `8080` (backend), `3000` (Grafana).

```powershell
netstat -ano | findstr :8080
netstat -ano | findstr :3000
```

---

## Démarrage rapide

### 1. Compiler et lancer le JAR

```powershell
cd c:\IS_Monitoring_ABB\is-backend-api
mvn clean package -DskipTests
java -jar target\is-backend-api-1.0.0.jar
```

Logs attendus : `Started IsBackendApiApplication` · `Tomcat started on port 8080`.

### 2. Vérifier l'API

```powershell
curl http://localhost:8080/rest/wm/root/health-overview
curl http://localhost:8080/rest/wm/root/server-info/memory
curl http://localhost:8080/rest/wm/root/execute-service
curl http://localhost:8080/actuator/health
```

### 3. Lancer Grafana

```powershell
cd c:\IS_Monitoring_ABB\is-monitoring-infra
docker compose up -d
```

| Élément | Valeur |
|---------|--------|
| URL | http://localhost:3000 |
| Login | `admin` / `admin123` |
| Dashboard | Dossier **IS webMethods** → **IS webMethods – Monitoring** |

> Depuis Docker : **`http://host.docker.internal:8080`** (jamais `localhost`).

### 4. Générer de la charge

```powershell
while ($true) {
  Invoke-RestMethod http://localhost:8080/rest/wm/root/execute-service | Out-Null
  Start-Sleep -Seconds 2
}
```

---

## Module is-backend-api

### Dépendances Maven

| Dépendance | Usage |
|------------|--------|
| `spring-boot-starter-web` | API REST + Tomcat |
| `spring-boot-starter-actuator` | `/actuator/health`, `/actuator/metrics` |
| `micrometer-core` | Métriques JVM |
| `spring-boot-starter-aop` | Intercepteurs (évolution) |
| `spring-boot-starter-data-jpa` + `h2` (runtime) | Pool **HikariCP** réel `ISInternal` |

### Couches applicatives

| Couche | Rôle |
|--------|------|
| **Controller** | Passerelle REST `/rest/wm/root` — 14 endpoints GET |
| **Filter** | `HttpMetricsFilter` (@Order 1) — compte chaque requête HTTP |
| **service.jvm** | Métriques JVM via JMX (`ManagementFactory`) |
| **service.http** | Agrégation 2xx/4xx/5xx, latences, req/s |
| **service.jdbc** | Métriques **HikariPoolMXBean** + ping `SELECT 1` |
| **service.session** | `ConcurrentHashMap` sessions UUID + expiration TTL |
| **service.flow** | Exécution flux avec charge CPU réelle (96 % succès) |
| **service.trigger** | Compteurs triggers + simulation fond (8 s) |
| **service.cache** | Hits/misses + taille cache simulée (5 s) |
| **service.scheduler** | Jobs planifiés simulés (15 s) |

### Tâches planifiées en arrière-plan

| Service | Intervalle | Action |
|---------|------------|--------|
| `SessionRegistryService` | 10 s | Expiration sessions TTL |
| `TriggerMetricsService` | 8 s | Simulation triggers |
| `CacheMetricsService` | 5 s | Trafic cache (85 % hits) |
| `SchedulerMetricsService` | 15 s | Job `BAM_AlBarid_Job` simulé |
| `JdbcPoolService` | 15 s | Libération connexions idle |

---

## API REST — référence complète

**Base URL** : `http://localhost:8080/rest/wm/root`  
**CORS** : `*` (Grafana Infinity + navigateur)  
**Format** : JSON (records Java sérialisés par Jackson)

### Server info (JVM & HTTP)

| Méthode | Chemin | Réponse | Description |
|---------|--------|---------|-------------|
| GET | `/server-info/memory` | `JvmMemoryDto` | Heap + non-heap + GC + uptime |
| GET | `/server-info/cpu` | `CpuMetricsDto` | CPU processus / système |
| GET | `/server-info/threads` | `ThreadMetricsDto` | Threads actifs, blocked, deadlocks |
| GET | `/server-info/http` | `HttpMetricsDto` | Métriques HTTP agrégées (filtre) |
| GET | `/server-info/sessions` | `SessionDto` | Sessions actives + compteurs |

### Ressources & packages

| Méthode | Chemin | Réponse | Description |
|---------|--------|---------|-------------|
| GET | `/resources/jdbc` | `JdbcPoolDto` | Pool Hikari **ISInternal** |
| GET | `/resources/cache` | `CacheMetricsDto` | Cache simulé |
| GET | `/resources/scheduler` | `SchedulerMetricsDto` | Scheduler simulé |
| GET | `/packages` | `PackagesResponse` | Packages Al Barid chargés |
| GET | `/triggers` | `TriggerMetricsDto` | Métriques triggers |
| GET | `/flow-stats` | `FlowStatsDto` | Statistiques agrégées des flux |

### Actions & santé globale

| Méthode | Chemin | Réponse | Description |
|---------|--------|---------|-------------|
| GET | `/execute-service` | `{ execution, sessionId }` | Exécute un flux + crée une session |
| GET | `/health-overview` | `{ components, overall }` | Santé GREEN / ORANGE / RED |

---

### Détail des DTO (champs JSON)

**JvmMemoryDto**
```json
{
  "heapUsedBytes": 134217728,
  "heapMaxBytes": 4294967296,
  "heapUsagePercent": 3.12,
  "nonHeapUsedBytes": 89128960,
  "gcCount": 42,
  "gcTimeMs": 156,
  "uptimeSeconds": 3600
}
```

**CpuMetricsDto**
```json
{
  "processCpuPercent": 12.45,
  "systemCpuPercent": 28.30,
  "availableProcessors": 8
}
```

**ThreadMetricsDto**
```json
{
  "activeThreads": 45,
  "peakThreads": 52,
  "blockedThreads": 0,
  "waitingThreads": 3,
  "deadlockedCount": 0
}
```

**HttpMetricsDto**
```json
{
  "totalRequests": 1250,
  "requestsPerSecond": 4.17,
  "avgResponseTimeMs": 18.42,
  "requests2xx": 1200,
  "requests4xx": 30,
  "requests5xx": 2,
  "timeoutCount": 0
}
```

**SessionDto**
```json
{
  "totalActive": 5,
  "expiredSessions": 12,
  "timeoutCount": 12,
  "fixedDevSessions": 1,
  "fixedAdminSessions": 2
}
```

**JdbcPoolDto**
```json
{
  "poolName": "ISInternal",
  "activeConnections": 2,
  "idleConnections": 3,
  "maxConnections": 20,
  "waitingRequests": 0,
  "avgResponseTimeMs": 1.24
}
```

**CacheMetricsDto**
```json
{
  "cacheHits": 1876,
  "cacheMisses": 324,
  "cacheSize": 214,
  "hitRatePercent": 85.27
}
```

**SchedulerMetricsDto**
```json
{
  "runningJobs": 0,
  "failedJobs": 3,
  "lastJobDurationMs": 28,
  "lastExecutionTime": "2026-05-23T15:42:07"
}
```

**TriggerMetricsDto**
```json
{
  "triggerExecutions": 142,
  "triggerFailures": 7,
  "retryDocuments": 14,
  "failedDocuments": 7
}
```

**CacheMetricsDto** · **SchedulerMetricsDto** · **TriggerMetricsDto** · **FlowStatsDto** — voir endpoints `/resources/cache`, `/resources/scheduler`, `/triggers`, `/flow-stats`.

**PackagesResponse**
```json
{
  "packages": [
    { "name": "WmRoot", "status": "LOADED" },
    { "name": "WmPublic", "status": "LOADED" },
    { "name": "BAM_AlBarid_Transferts", "status": "LOADED" },
    { "name": "BAM_AlBarid_ClientAPI", "status": "LOADED" }
  ]
}
```

**execute-service**
```json
{
  "execution": {
    "serviceName": "BAM_AlBarid_Transferts.processPayment",
    "status": "SUCCESS",
    "durationMs": 14,
    "invocationsTotal": 42,
    "currentlyRunning": 0
  },
  "sessionId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

**health-overview**
```json
{
  "components": {
    "jvm": "UP",
    "threads": "UP",
    "jdbc": "UP",
    "http": "UP"
  },
  "overall": "GREEN"
}
```

| `overall` | Condition |
|-----------|-----------|
| `GREEN` | Tous les composants `UP` |
| `RED` | Deadlock détecté (`deadlockedCount > 0`) |
| `ORANGE` | Dégradation non critique (heap ≥ 80 %, JDBC en attente, HTTP 5xx, etc.) |

---

## Actuator Spring Boot

| Endpoint | URL |
|----------|-----|
| Health | http://localhost:8080/actuator/health |
| Metrics | http://localhost:8080/actuator/metrics |
| Info | http://localhost:8080/actuator/info |

Exemples Micrometer :

```text
GET /actuator/metrics/jvm.memory.used
GET /actuator/metrics/jvm.threads.live
GET /actuator/metrics/hikaricp.connections.active
```

---

## Métriques réelles vs simulées

| Domaine | Source | Type |
|---------|--------|------|
| Mémoire heap / GC / uptime | `MemoryMXBean`, `RuntimeMXBean` | **Réel** |
| CPU process / système | `com.sun.management.OperatingSystemMXBean` | **Réel** |
| Threads / deadlocks | `ThreadMXBean` | **Réel** |
| HTTP (latence, statuts) | `HttpMetricsFilter` sur Tomcat | **Réel** |
| JDBC pool | `HikariPoolMXBean` + `SELECT 1` | **Réel** |
| Packages IS | Liste statique Al Barid | Simulé |
| Sessions dev/admin | Compteurs fixes (1 / 2) | Simulé |
| Sessions flux | `ConcurrentHashMap` + TTL | Semi-réel |
| Flux métier | Boucle CPU + 96 % succès | Semi-réel |
| Triggers / Cache / Scheduler | Compteurs + `@Scheduled` | Simulé |

---

## Module is-monitoring-infra (Grafana)

### Contenu

- Grafana **10.4.0** (image fixe)
- Plugin **yesoreyeram-infinity-datasource** (install auto)
- Datasource : `IS-Backend-Infinity`
- Dashboard provisionné : **IS webMethods – Monitoring**
- `host.docker.internal:host-gateway` pour joindre le JAR depuis Docker

### Commandes

```powershell
cd is-monitoring-infra
docker compose up -d
docker compose ps
docker compose logs -f grafana
docker compose down        # conserve les données
docker compose down -v     # reset complet
```

---

## Module is-simulator-engine (legacy)

Première itération du PFE : bibliothèque Maven générant des métriques via `Random` et `@Scheduled`, exposées sous `/api/monitoring/*`.

| Statut | Détail |
|--------|--------|
| **Hors runtime** | Non référencé par `is-backend-api/pom.xml` |
| **Conservation** | Archive / comparaison académique uniquement |
| **Build optionnel** | `cd is-simulator-engine && mvn clean install` |

Le JAR actuel **remplace** cette approche par des métriques JVM authentiques et une API webMethods structurée.

---

## Grafana Infinity — URLs et JSON Path

Configurer la datasource **IS-Backend-Infinity**, format **JSON**, URL complète par panel.

> **Important** : le dashboard provisionné (`is-webmethods-monitoring.json`) peut encore pointer vers d'anciennes URLs `/api/monitoring/*`. Mettre à jour vers `/rest/wm/root/*` ci-dessous.

| Panel suggéré | URL (depuis Docker) | JSON Path principal |
|---------------|---------------------|---------------------|
| Mémoire heap | `.../server-info/memory` | `$.heapUsedBytes` |
| % heap | `.../server-info/memory` | `$.heapUsagePercent` |
| CPU process | `.../server-info/cpu` | `$.processCpuPercent` |
| Threads actifs | `.../server-info/threads` | `$.activeThreads` |
| HTTP req/s | `.../server-info/http` | `$.requestsPerSecond` |
| Latence HTTP | `.../server-info/http` | `$.avgResponseTimeMs` |
| JDBC actives | `.../resources/jdbc` | `$.activeConnections` |
| Sessions | `.../server-info/sessions` | `$.totalActive` |
| Flux succès % | `.../flow-stats` | `$.successRatePercent` |
| Santé globale | `.../health-overview` | `$.overall` |
| Cache hit % | `.../resources/cache` | `$.hitRatePercent` |

**Time series sans Prometheus** : refresh dashboard **5 s**, plage **Last 15 minutes**, root selector JSONata :

```text
[{"Time": $millis(), "value": $.heapUsedBytes}]
```

(URL : `.../server-info/memory`)

---

## Configuration

### `application.properties` (extrait)

```properties
server.port=8080
management.endpoints.web.exposure.include=health,metrics,info

server.tomcat.threads.max=200
wm.sessions.ephemeral-ttl-seconds=45

spring.datasource.url=jdbc:h2:mem:isinternal
spring.datasource.hikari.pool-name=ISInternal
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=2
spring.jpa.hibernate.ddl-auto=none
```

---

## Documentation complémentaire

| Document | Contenu |
|----------|---------|
| [GUIDE-EXECUTION.md](GUIDE-EXECUTION.md) | Build, curl, Docker, checklist |
| [is-monitoring-infra/README.md](is-monitoring-infra/README.md) | Réseau Docker, plugin Infinity |
| [is-monitoring-infra/GUIDE-GRAFANA-DASHBOARD.md](is-monitoring-infra/GUIDE-GRAFANA-DASHBOARD.md) | Panels, seuils, libellés, Time series |

---

## Dépannage

| Problème | Solution |
|----------|----------|
| Port 8080 occupé | `netstat -ano \| findstr :8080` → arrêter le processus |
| Grafana « No data » | URL = `host.docker.internal:8080` ; backend démarré |
| Plugin Infinity absent | `docker compose logs grafana` ; redémarrer |
| Dashboard vide | Mettre à jour URLs Infinity vers `/rest/wm/root/*` |
| Métriques HTTP à 0 | Générer du trafic (curl, refresh navigateur) |
| JDBC à 0 | Normal au repos ; appeler `/execute-service` ou `/resources/jdbc` |
| Deux beans SessionRegistry | Le contrôleur utilise `@Qualifier("wmSessionRegistry")` |

**Test réseau Docker → JAR**

```powershell
docker exec grafana-is-monitoring wget -qO- http://host.docker.internal:8080/rest/wm/root/health-overview
```

---

## Récapitulatif des URLs

| Composant | URL | Statut |
|-----------|-----|--------|
| Santé globale | http://localhost:8080/rest/wm/root/health-overview | JSON 200 |
| Mémoire | http://localhost:8080/rest/wm/root/server-info/memory | JSON 200 |
| CPU | http://localhost:8080/rest/wm/root/server-info/cpu | JSON 200 |
| Threads | http://localhost:8080/rest/wm/root/server-info/threads | JSON 200 |
| HTTP | http://localhost:8080/rest/wm/root/server-info/http | JSON 200 |
| Sessions | http://localhost:8080/rest/wm/root/server-info/sessions | JSON 200 |
| JDBC | http://localhost:8080/rest/wm/root/resources/jdbc | JSON 200 |
| Exécution flux | http://localhost:8080/rest/wm/root/execute-service | JSON 200 |
| Actuator | http://localhost:8080/actuator/health | `UP` |
| Grafana | http://localhost:3000 | Login |
| Grafana → JAR | http://host.docker.internal:8080/rest/wm/root/... | Depuis Docker |

---

## Stack technique

| Élément | Choix |
|---------|--------|
| Langage | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Base embarquée | H2 (mémoire) |
| Pool JDBC | HikariCP |
| Monitoring UI | Grafana 10.4 + Infinity |
| Conteneurisation | Docker Compose |
| Organisation | Al Barid Bank — PFE |

---

*README final — architecture jumeau webMethods avec auto-monitoring JVM, API `/rest/wm/root`, et visualisation Grafana sans Prometheus.*
