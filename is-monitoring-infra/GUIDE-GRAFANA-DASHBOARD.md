# Guide de configuration Grafana — Dashboard « IS webMethods – Monitoring »

**Contexte PFE** : backend Spring Boot `is-backend-api` sur la machine hôte, port **8080**.  
Grafana **10.4.0** dans Docker, plugin **Infinity** (`yesoreyeram-infinity-datasource`).  
Depuis le conteneur Grafana, les URLs API utilisent **`http://host.docker.internal:8080`** (jamais `localhost`).

---

## Table des matières

1. [Étapes préliminaires](#1-étapes-préliminaires)
2. [Modèle de requête Infinity (référence)](#2-modèle-de-requête-infinity-référence)
3. [Disposition recommandée du dashboard](#3-disposition-recommandée-du-dashboard)
4. [Panel 1 — Santé globale](#panel-1--santé-globale-de-lis)
5. [Panel 2 — Threads actifs](#panel-2--threads-actifs-gauge)
6. [Panel 3 — Mémoire heap](#panel-3--mémoire-heap-bar-gauge)
7. [Panel 4 — Sessions actives](#panel-4--sessions-actives-stat--sparkline)
8. [Panel 5 — Port HTTP 5555](#panel-5--état-du-port-http-5555-stat)
9. [Panel 6 — File polling](#panel-6--file-polling-table)
10. [Panel 7 — Pool JDBC](#panel-7--pool-jdbc-isinternal-gauge--stat)
11. [Panel 8 — Packages IS](#panel-8--état-des-packages-is-pie-chart--stat)
12. [Panel 9 — Performance des flux](#panel-9--performance-des-flux-stat)
13. [Panel 10 — Sécurité](#panel-10--sécurité-stats)
14. [Dépannage](#14-dépannage)

---

## 1. Étapes préliminaires

### 1.1 Vérifier que le backend répond

Sur la **machine hôte** (PowerShell ou navigateur) :

```http
GET http://localhost:8080/api/monitoring/health
```

Réponse JSON attendue (exemple) :

```json
{
  "status": "GREEN",
  "uptimeSeconds": 12450,
  "serverVersion": "webMethods IS 10.15",
  "lastCheckTime": "2026-05-23T20:15:30.123456789Z"
}
```

Le simulateur met à jour les métriques toutes les **5 secondes** : le dashboard Grafana doit utiliser le même rythme de rafraîchissement.

---

### 1.2 Créer la datasource Infinity

| Étape | Action |
|-------|--------|
| 1 | Ouvrir Grafana : **http://localhost:3000** |
| 2 | Menu ☰ → **Connections** → **Data sources** |
| 3 | **Add data source** |
| 4 | Rechercher **Infinity** → sélectionner **Infinity** (Yesoreyeram) |
| 5 | **Name** : `IS-Backend-Infinity` |
| 6 | Laisser l’URL de base **vide** (chaque panel utilisera l’URL complète) |
| 7 | **Save & test** |

```
┌─────────────────────────────────────────────────────────────┐
│  Add data source → Infinity                                  │
├─────────────────────────────────────────────────────────────┤
│  Name *        [ IS-Backend-Infinity                    ]   │
│  Default       [ ] Set as default                           │
│  (Pas d’URL globale obligatoire dans cette version)         │
│                                                             │
│              [ Save & test ]                                │
└─────────────────────────────────────────────────────────────┘
```

> **Pourquoi pas d’URL de base ?**  
> Chaque endpoint (`/health`, `/threads`, …) a un chemin différent. L’URL complète est définie **dans chaque requête de panel**, ce qui évite les ambiguïtés et facilite le copier-coller depuis ce guide.

---

### 1.3 Créer le dashboard

| Étape | Action |
|-------|--------|
| 1 | Menu ☰ → **Dashboards** → **New** → **New dashboard** |
| 2 | Icône ⚙️ **Dashboard settings** (en haut) |
| 3 | **Name** : `IS webMethods – Monitoring` |
| 4 | **Save dashboard** |

#### Rafraîchissement automatique (5 s)

En haut à droite du dashboard :

```
┌──────────────────────────────────────────────────┐
│  Time range: [ Last 5 minutes ▼ ]              │
│  Refresh:     [ 5s ▼ ]  ← choisir « 5s »        │
└──────────────────────────────────────────────────┘
```

| Paramètre | Valeur |
|-----------|--------|
| **Intervalle de temps** | `Last 5 minutes` |
| **Refresh** | `5s` |

> Avec un refresh à 5 s, les panels **Stat** en mode **Area** construisent une mini-historique à partir des valeurs successives (pas besoin d’endpoint time-series côté API).

---

## 2. Modèle de requête Infinity (référence)

Pour **chaque panel**, l’éditeur de requête Infinity suit le même schéma :

```
┌─ Query ─────────────────────────────────────────────────────┐
│  Data source: [ IS-Backend-Infinity ▼ ]                    │
│  Query type:   [ JSON ▼ ]   (ou « JSON » dans Type)        │
│                                                            │
│  ┌─ Source ─────────────────────────────────────────────┐ │
│  │  Type:    [ URL ▼ ]                                   │ │
│  │  Method:  [ GET ▼ ]                                   │ │
│  │  URL:     [ http://host.docker.internal:8080/... ]   │ │
│  └──────────────────────────────────────────────────────┘ │
│                                                            │
│  Parser:      [ JSON ▼ ]  (Default / JSON)                 │
│  Root selector: [          ]  ← LAISSER VIDE               │
│                                                            │
│  Format:      [ Table ▼ ]  (sauf indication contraire)   │
│                                                            │
│  ┌─ Columns ─────────────────────────────────────────────┐ │
│  │  Selector (JSON Path) │ Type   │ Alias (optionnel)   │ │
│  │  $.status             │ String │ status              │ │
│  └──────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────┘
```

| Champ | Valeur standard |
|-------|-----------------|
| **Type** | `URL` |
| **Method** | `GET` |
| **URL** | URL complète de l’endpoint |
| **Parser** | `JSON` (Default) |
| **Root selector** | *(vide)* — l’API renvoie un objet racine unique |
| **Format** | `Table` pour Stat, Gauge, Bar gauge, Table, Pie chart |

**Astuce** : cliquer **Run query** pour prévisualiser le tableau avant de configurer le visualisation.

---

## 3. Disposition recommandée du dashboard

Organisation en **4 rangées** (24 colonnes Grafana) :

```
┌────────────────────────────────────────────────────────────────────────┐
│ Row: Vue d'ensemble                                                     │
│ [ Panel 1 Santé - 8 cols ] [ Panel 2 Threads - 8 ] [ Panel 3 Mémoire - 8 ] │
├────────────────────────────────────────────────────────────────────────┤
│ Row: Connectivité & charge                                              │
│ [ Panel 4 Sessions - 8 ] [ Panel 5 Port - 8 ] [ Panel 6 File polling - 8 ] │
├────────────────────────────────────────────────────────────────────────┤
│ Row: Infrastructure IS                                                  │
│ [ Panel 7 JDBC - 12 ] [ Panel 8 Packages - 12 ]                         │
├────────────────────────────────────────────────────────────────────────┤
│ Row: Flux & sécurité                                                    │
│ [ Panel 9 Flow - 12 ] [ Panel 10 Sécurité - 12 ]                        │
└────────────────────────────────────────────────────────────────────────┘
```

Pour ajouter une rangée : **Add** → **Row** → renommer la row.

---

## Panel 1 — Santé globale de l'IS

### a) Nom du panel

`Santé globale de l'IS`

### b) Type de visualisation

**Stat**

### c) Configuration requête Infinity

**Query A — Statut**

| Champ | Valeur |
|-------|--------|
| Type | URL |
| Method | GET |
| URL | `http://host.docker.internal:8080/api/monitoring/health` |
| Parser | JSON |
| Root selector | *(vide)* |
| Format | Table |

**Columns (Query A)**

| Selector | Type | Alias |
|----------|------|-------|
| `$.status` | String | `status` |

**Query B — Version serveur** (même panel, onglet **+ Query**)

| Champ | Valeur |
|-------|--------|
| URL | *(identique à Query A)* |
| Columns | |

| Selector | Type | Alias |
|----------|------|-------|
| `$.serverVersion` | String | `serverVersion` |

```
┌─ Panel: Santé globale ─ Query A ──────────────────────────┐
│  URL: .../api/monitoring/health                           │
│  Columns: $.status → String                                 │
├─ Panel: Santé globale ─ Query B ──────────────────────────┤
│  URL: .../api/monitoring/health                           │
│  Columns: $.serverVersion → String                          │
└───────────────────────────────────────────────────────────┘
```

### d) JSON Path

| Champ affiché | JSON Path |
|---------------|-----------|
| Statut | `$.status` |
| Version | `$.serverVersion` |

### e) Value mappings & seuils (Query A — status)

**Panel options** → sélectionner le champ **status** → **Value mappings** → **Add value mappings** :

| Value | Display text | Couleur |
|-------|--------------|---------|
| `GREEN` | `🟢 Opérationnel` | `#73BF69` |
| `ORANGE` | `🟡 Dégradé` | `#FF9830` |
| `RED` | `🔴 Critique` | `#F2495C` |

Pas de thresholds numériques sur une valeur textuelle.

### f) Options d’affichage

| Option | Valeur |
|--------|--------|
| **Stat styles** → Text size | Large |
| **Stat styles** → Orientation | Horizontal |
| **Stat styles** → Show | Value |
| Query B (`serverVersion`) | Text size : Small, placer en **description** ou second value à droite |

```
┌─────────────────────────────────────┐
│  🟢 Opérationnel    webMethods IS 10.15 │
│     (Large)              (Small)        │
└─────────────────────────────────────┘
```

**Optionnel** : ajouter `$.uptimeSeconds` en Query C (unité : `s`) pour afficher l’uptime sous le statut.

---

## Panel 2 — Threads actifs (Gauge)

### a) Nom

`Threads actifs`

### b) Type

**Gauge**

### c) Requête Infinity

| Champ | Valeur |
|-------|--------|
| URL | `http://host.docker.internal:8080/api/monitoring/threads` |
| Format | Table |

**Columns**

| Selector | Type | Alias |
|----------|------|-------|
| `$.activeThreads` | Number | `activeThreads` |
| `$.maxPoolSize` | Number | `maxPoolSize` |
| `$.cpuUsagePercent` | Number | `cpuUsagePercent` |

### d) JSON Path

| Usage | Path |
|-------|------|
| Valeur jauge | `$.activeThreads` |
| Max jauge | `$.maxPoolSize` (fixe 200) |
| Sous-titre | `$.cpuUsagePercent` |

### e) Thresholds (sur `activeThreads`)

**Field** → **activeThreads** → **Thresholds** → Mode : **Absolute**

| Seuil | Couleur | Hex |
|-------|---------|-----|
| Base | Vert | `#73BF69` |
| 80 | Orange | `#FF9830` |
| 130 | Rouge | `#F2495C` |

### f) Options d’affichage

| Option | Valeur |
|--------|--------|
| **Gauge** → Min | `0` |
| **Gauge** → Max | `200` (ou lier visuellement à `maxPoolSize`) |
| **Unit** | `none` (entier) |
| **Standard options** → **Title** | Afficher titre panel |

**Sous-titre CPU** : dupliquer le panel en **Stat** compact à côté, ou dans le même panel utiliser **Overrides** :

1. **Add field override** → Fields with name `cpuUsagePercent`
2. **Unit** : `percent (0-100)`
3. **Decimals** : `2`
4. Placer en **Description** du panel : `CPU : {{cpuUsagePercent}}%` (via transformation **Organize fields** si besoin)

```
┌──────────────────┐  ┌─────────────┐
│    Threads       │  │ CPU: 42.15% │
│   [====●===]     │  │   (Stat)    │
│     87 / 200     │  └─────────────┘
└──────────────────┘
```

---

## Panel 3 — Mémoire heap (Bar gauge)

### a) Nom

`Mémoire heap`

### b) Type

**Bar gauge**

### c) Requête Infinity

| Champ | Valeur |
|-------|--------|
| URL | `http://host.docker.internal:8080/api/monitoring/memory` |

**Columns**

| Selector | Type | Alias |
|----------|------|-------|
| `$.heapUsagePercent` | Number | `heapUsagePercent` |
| `$.usedHeapMB` | Number | `usedHeapMB` |
| `$.maxHeapMB` | Number | `maxHeapMB` |
| `$.usedNonHeapMB` | Number | `usedNonHeapMB` |

### d) JSON Path

| Affichage | Path |
|-----------|------|
| Barre principale | `$.heapUsagePercent` |
| Sous-stats | `$.usedHeapMB`, `$.maxHeapMB` |

### e) Thresholds (`heapUsagePercent`)

| Seuil % | Couleur |
|---------|---------|
| 0 | `#73BF69` |
| 60 | `#FF9830` |
| 80 | `#F2495C` |

### f) Options d’affichage

| Option | Valeur |
|--------|--------|
| **Bar gauge** → Orientation | Horizontal |
| **Bar gauge** → Display mode | Gradient |
| **Unit** (`heapUsagePercent`) | `Percent (0-100)` |
| **Min / Max** | 0 / 100 |

**Sous-panneaux Stat** (row en dessous ou panel séparé « Détail mémoire ») :

| Stat | Path | Unité |
|------|------|-------|
| Heap utilisé | `$.usedHeapMB` | `decbytes` ou custom `MB` |
| Heap max | `$.maxHeapMB` | `MB` |
| Non-heap | `$.usedNonHeapMB` | `MB` |

```
┌────────────────────────────────────────────┐
│ Heap usage  ████████████░░░░░░  62.5%      │
├────────────────────────────────────────────┤
│  Used: 2560 MB  │  Max: 4096 MB  │ Non-heap: 128 MB │
└────────────────────────────────────────────┘
```

---

## Panel 4 — Sessions actives (Stat + Sparkline)

### a) Nom

`Sessions actives`

### b) Type

**Stat**

### c) Requête Infinity

| Champ | Valeur |
|-------|--------|
| URL | `http://host.docker.internal:8080/api/monitoring/sessions` |

**Columns**

| Selector | Type | Alias |
|----------|------|-------|
| `$.activeSessions` | Number | `activeSessions` |
| `$.peakSessions` | Number | `peakSessions` |
| `$.timedOutSessions` | Number | `timedOutSessions` |

### d) JSON Path

| Champ | Path |
|-------|------|
| Valeur principale | `$.activeSessions` |
| Timeouts | `$.timedOutSessions` |

### e) Thresholds (`activeSessions`)

| Seuil | Couleur |
|-------|---------|
| 0 | `#73BF69` |
| 200 | `#FF9830` |
| 400 | `#F2495C` |

**Override `timedOutSessions`** : si valeur **> 5** → couleur `#F2495C`.

### f) Options d’affichage

| Option | Valeur |
|--------|--------|
| **Graph mode** | **Area** (sparkline) |
| **Text size** | Large |
| **Color mode** | Value |
| Afficher `timedOutSessions` | Second stat ou texte : `Timeouts: X` |

```
┌─────────────────────────┐
│      247                │
│   ▁▂▃▅▆▇ (sparkline)   │
│   Timeouts: 3           │
└─────────────────────────┘
```

---

## Panel 5 — État du port HTTP 5555 (Stat)

### a) Nom

`Port HTTP 5555 — HTTPListener`

### b) Type

**Stat** (3 valeurs dans une rangée — utiliser **Value options** → **Orientation** : Horizontal, **Layout** : Auto)

### c) Requête Infinity

| Champ | Valeur |
|-------|--------|
| URL | `http://host.docker.internal:8080/api/monitoring/ports` |

**Columns**

| Selector | Type | Alias |
|----------|------|-------|
| `$.status` | String | `status` |
| `$.activeConnections` | Number | `activeConnections` |
| `$.requestsPerMinute` | Number | `requestsPerMinute` |
| `$.portName` | String | `portName` |
| `$.port` | Number | `port` |

### d) JSON Path

| Stat | Path |
|------|------|
| A — Statut | `$.status` |
| B — Connexions | `$.activeConnections` |
| C — Débit | `$.requestsPerMinute` |

### e) Mappings & thresholds

**Stat A — `status` (Value mappings)**

| Value | Display | Couleur |
|-------|---------|---------|
| `RUNNING` | `✅ RUNNING` | `#73BF69` |
| `STOPPED` | `❌ STOPPED` | `#F2495C` |

**Stat B — `activeConnections` (Thresholds absolus)**

| Seuil | Couleur |
|-------|---------|
| 0 | `#73BF69` |
| 100 | `#FF9830` |
| 180 | `#F2495C` |

**Stat C — `requestsPerMinute`**

| Option | Valeur |
|--------|--------|
| **Unit** | `requests/sec (rps)` ou **Custom** : `rpm` si disponible ; sinon **Misc → req/min** |
| Note Grafana | Unité la plus proche : **throughput → reqps** ; pour « par minute », documenter le libellé manuellement |

> L’API expose `requestsPerMinute` : dans **Unit**, choisir **Custom unit** `req/min` ou laisser **none** avec le titre du panel « Req/min ».

### f) Options d’affichage

```
┌──────────────┬──────────────┬──────────────┐
│ ✅ RUNNING   │ Conn: 142    │ 387 req/min  │
└──────────────┴──────────────┴──────────────┘
```

---

## Panel 6 — File polling (Table)

### a) Nom

`File Polling — FilePollingListener_IN`

### b) Type

**Table**

### c) Requête Infinity

| Champ | Valeur |
|-------|--------|
| URL | `http://host.docker.internal:8080/api/monitoring/file-polling` |
| Format | Table |

**Columns**

| Selector | Type | Alias (en-tête colonne) |
|----------|------|-------------------------|
| `$.filesDetected` | Number | `Détectés` |
| `$.filesProcessed` | Number | `Traités` |
| `$.filesInError` | Number | `En erreur` |
| `$.lastPollTime` | String | `Dernier poll` |
| `$.listenerName` | String | `Listener` |

### d) JSON Path

Voir tableau ci-dessus.

### e) Mise en couleur cellule « En erreur »

**Overrides** → Fields with name matching `En erreur` (ou `filesInError`) → **Thresholds** :

| Seuil | Couleur |
|-------|---------|
| 0 | `#73BF69` |
| 1 | `#FF9830` |
| 4 | `#F2495C` |

### f) Options Table

| Option | Valeur |
|--------|--------|
| **Pagination** | Désactivé |
| **Show footer** | Désactivé |
| **Column width** | Auto |

```
┌──────────┬─────────┬───────────┬──────────────────────────┐
│ Détectés │ Traités │ En erreur │ Dernier poll             │
├──────────┼─────────┼───────────┼──────────────────────────┤
│    12    │   10    │     2     │ 2026-05-23T20:15:30Z     │
└──────────┴─────────┴───────────┴──────────────────────────┘
```

---

## Panel 7 — Pool JDBC ISInternal (Gauge + Stat)

### a) Nom

`Pool JDBC — ISInternal`

### b) Type

**Gauge** + **Stat** (deux panels côte à côte dans la même row, ou un panel Gauge avec override sur un second champ)

### c) Requête Infinity

| Champ | Valeur |
|-------|--------|
| URL | `http://host.docker.internal:8080/api/monitoring/jdbc` |

**Columns**

| Selector | Type | Alias |
|----------|------|-------|
| `$.activeConnections` | Number | `activeConnections` |
| `$.maxPoolSize` | Number | `maxPoolSize` |
| `$.minPoolSize` | Number | `minPoolSize` |
| `$.waitingRequests` | Number | `waitingRequests` |
| `$.avgResponseTimeMs` | Number | `avgResponseTimeMs` |
| `$.poolName` | String | `poolName` |

### d) JSON Path

| Visualisation | Path |
|---------------|------|
| Gauge | `$.activeConnections` |
| Stat latence | `$.avgResponseTimeMs` |

### e) Thresholds

**Gauge — `activeConnections`** (Max = **10** = `maxPoolSize`)

| Seuil | Couleur |
|-------|---------|
| 0 | `#73BF69` |
| 7 | `#FF9830` |
| 9 | `#F2495C` |

**Stat — `avgResponseTimeMs`**

| Seuil (ms) | Couleur |
|------------|---------|
| 0 | `#73BF69` |
| 100 | `#FF9830` |
| 300 | `#F2495C` |

### f) Options

| Panel | Min | Max | Unité |
|-------|-----|-----|-------|
| Gauge | 0 | 10 | none |
| Stat latence | — | — | `milliseconds (ms)` |

```
┌─────────────────────┐  ┌─────────────────────┐
│ Connexions JDBC     │  │ Temps réponse moy.  │
│    [======●] 8/10   │  │      124.5 ms       │
└─────────────────────┘  └─────────────────────┘
```

---

## Panel 8 — État des packages IS (Pie chart + Stat)

### a) Nom

`Packages IS`

### b) Type

**Pie chart** + **Stat**

### c) Requête Infinity

| Champ | Valeur |
|-------|--------|
| URL | `http://host.docker.internal:8080/api/monitoring/packages` |

**Columns (Query unique)**

| Selector | Type | Alias |
|----------|------|-------|
| `$.enabledPackages` | Number | `Activés` |
| `$.disabledPackages` | Number | `Désactivés` |
| `$.packagesWithErrors` | Number | `packagesWithErrors` |
| `$.totalPackages` | Number | `totalPackages` |

### d) JSON Path & transformation Pie chart

Infinity renvoie une ligne avec plusieurs colonnes. Pour le **Pie chart** :

1. **Transform** → **Reduce** (optionnel) ou **Prepare time series**
2. **Transform** → **Rows to fields** / **Unpivot** selon version  
   **OU** créer **2 queries** :
   - Query A : colonne `$.enabledPackages` alias `Activés`
   - Query B : colonne `$.disabledPackages` alias `Désactivés`

**Méthode simple (recommandée étudiant)** :

- Utiliser **Transform** → **Add field from calculation** n’est pas nécessaire.
- Dans **Pie chart**, configurer **Values** = champs numériques `Activés` et `Désactivés`.
- **Legend** : `{{field name}}`

**Couleurs des parts** (Overrides) :

| Slice | Couleur |
|-------|---------|
| Activés | `#73BF69` |
| Désactivés | `#FF9830` |

**Stat — erreurs**

| Path | `$.packagesWithErrors` |
| Titre | `packages en erreur` |
| Thresholds | 0 Vert, 1 Orange (#FF9830), 3 Rouge (#F2495C) |

### e) Thresholds Stat erreurs

| Valeur | Couleur |
|--------|---------|
| 0 | `#73BF69` |
| 1 | `#FF9830` |
| 3 | `#F2495C` |

### f) Affichage

```
┌─────────────────┐  ┌──────────────────┐
│   [Pie chart]   │  │        2         │
│  Activés 83%    │  │ packages en err. │
└─────────────────┘  └──────────────────┘
```

**Bonus** : afficher `$.topPackages` dans un panel **Table** ou **Text** (liste JSON array).

---

## Panel 9 — Performance des flux (Stat)

### a) Nom

`Performance flux — pub.flow:WmFlowService`

### b) Type

**Stat** (3 métriques horizontales)

### c) Requête Infinity

| Champ | Valeur |
|-------|--------|
| URL | `http://host.docker.internal:8080/api/monitoring/flow-performance` |

**Columns**

| Selector | Type | Alias |
|----------|------|-------|
| `$.successRate` | Number | `successRate` |
| `$.avgExecutionTimeMs` | Number | `avgExecutionTimeMs` |
| `$.invocationsTotal` | Number | `invocationsTotal` |
| `$.invocationsSuccess` | Number | `invocationsSuccess` |
| `$.invocationsError` | Number | `invocationsError` |
| `$.serviceName` | String | `serviceName` |

### d) JSON Path

| Stat | Path |
|------|------|
| A — Taux de succès | `$.successRate` |
| B — Temps moyen | `$.avgExecutionTimeMs` |
| C — Invocations | `$.invocationsTotal` |

### e) Thresholds

**Stat A — `successRate` (%)**

| Seuil | Couleur |
|-------|---------|
| 0 | `#F2495C` |
| 90 | `#FF9830` |
| 95 | `#73BF69` |

> Ordre des seuils : du plus bas au plus haut ; la base est rouge jusqu’à 90 %.

**Stat B — `avgExecutionTimeMs`**

| Seuil (ms) | Couleur |
|------------|---------|
| 0 | `#73BF69` |
| 1000 | `#FF9830` |
| 3000 | `#F2495C` |

**Stat C — `invocationsTotal`**

Pas de threshold coloré obligatoire ; **Unit** : `short` (nombre formaté).

### f) Options

| Stat | Graph mode | Unité |
|------|------------|-------|
| successRate | **Area** | Percent (0-100) |
| avgExecutionTimeMs | None | ms |
| invocationsTotal | None | short |

```
┌─────────────┬─────────────┬─────────────┐
│ Succès 97.2%│  842 ms     │  15 432 inv.│
│  (sparkline)│             │             │
└─────────────┴─────────────┴─────────────┘
```

---

## Panel 10 — Sécurité (Stats)

### a) Nom

`Sécurité IS`

### b) Type

**Stat** (grille 2×2 ou 4 colonnes)

### c) Requête Infinity

| Champ | Valeur |
|-------|--------|
| URL | `http://host.docker.internal:8080/api/monitoring/security` |

**Columns**

| Selector | Type | Alias |
|----------|------|-------|
| `$.failedLoginAttempts` | Number | `failedLoginAttempts` |
| `$.blockedIPs` | Number | `blockedIPs` |
| `$.activeAdminSessions` | Number | `activeAdminSessions` |
| `$.lastSecurityEvent` | String | `lastSecurityEvent` |
| `$.eventTimestamp` | String | `eventTimestamp` |

### d) JSON Path

| Stat | Path |
|------|------|
| A | `$.failedLoginAttempts` |
| B | `$.blockedIPs` |
| C | `$.activeAdminSessions` |
| D | `$.lastSecurityEvent` |

### e) Thresholds & mappings

**Stat A — `failedLoginAttempts`**

| Seuil | Couleur |
|-------|---------|
| 0 | `#73BF69` |
| 1 | `#FF9830` |
| 6 | `#F2495C` |

**Stat B — `blockedIPs`**

| Seuil | Couleur |
|-------|---------|
| 0 | `#73BF69` |
| 1 | `#FF9830` |
| 4 | `#F2495C` |

**Stat C — `activeAdminSessions`**

| Seuil | Couleur |
|-------|---------|
| 0 | `#73BF69` |
| 3 | `#FF9830` |
| 5 | `#F2495C` |

**Stat D — `lastSecurityEvent` (Value mappings)**

| Value | Display | Couleur |
|-------|---------|---------|
| `NONE` | `✅ Aucun événement` | `#73BF69` |
| `LOGIN_FAILED` | `⚠️ Échec login` | `#FF9830` |
| `IP_BLOCKED` | `🚫 IP bloquée` | `#F2495C` |
| `SESSION_EXPIRED` | `ℹ️ Session expirée` | `#5794F2` |

### f) Options d’affichage

| Option | Valeur |
|--------|--------|
| **Orientation** | Horizontal |
| **Text size** | Medium / Large pour les compteurs |
| Sous-titre panel | `Dernier événement : {{eventTimestamp}}` (optionnel) |

```
┌─────────────┬─────────────┬─────────────┬──────────────────┐
│ Logins fail │ IP bloquées │ Admins act. │ Dernier événement│
│      3      │      1      │      2      │ ⚠️ Échec login   │
└─────────────┴─────────────┴─────────────┴──────────────────┘
```

---

## 14. Dépannage

| Symptôme | Cause probable | Solution |
|----------|----------------|----------|
| `Connection refused` | Backend arrêté | Lancer `mvn spring-boot:run` dans `is-backend-api` |
| URL `localhost:8080` dans Infinity | Mauvaise URL depuis Docker | Remplacer par `host.docker.internal:8080` |
| Pas de données | Root selector incorrect | Laisser **vide** ; vérifier JSON Path `$.champ` |
| Plugin Infinity absent | Variable `GF_INSTALL_PLUGINS` | `docker compose logs grafana`, redémarrer |
| Sparkline plate | Refresh trop lent | Dashboard refresh **5s**, plage **5 min** |
| Pie chart une seule part | Colonnes mal pivotées | Utiliser Transform **Rows to fields** ou 2 queries |
| Valeurs toujours identiques | Simulateur non démarré | Vérifier `@EnableScheduling` sur le backend |

### Test manuel depuis le conteneur Grafana

```bash
docker exec -it grafana-is-monitoring wget -qO- http://host.docker.internal:8080/api/monitoring/health
```

---

## Checklist finale avant soutenance PFE

- [ ] Datasource `IS-Backend-Infinity` enregistrée
- [ ] Dashboard `IS webMethods – Monitoring` sauvegardé
- [ ] Refresh **5s** et plage **Last 5 minutes**
- [ ] 10 panels configurés avec les URLs `host.docker.internal`
- [ ] Value mappings sur statuts (`GREEN`/`ORANGE`/`RED`, `RUNNING`/`STOPPED`, événements sécurité)
- [ ] Thresholds couleurs alignés avec le cahier des charges
- [ ] Backend + `docker compose up -d` démarrés ensemble

---

*Document généré pour le PFE — Monitoring IS webMethods autonome (simulateur + Grafana Infinity).*
