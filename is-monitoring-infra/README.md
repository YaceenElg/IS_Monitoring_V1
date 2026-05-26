# Infrastructure de monitoring IS — Grafana (Docker)

Ce répertoire déploie **Grafana** en conteneur Docker pour visualiser les métriques exposées par le backend Spring Boot `is-backend-api` (Partie 2 du PFE), qui tourne **en local sur la machine hôte** sur le port **8080**.

---

## 1. Prérequis

| Élément | Détail |
|--------|--------|
| **Docker Desktop** | Version **≥ 24.x** installée et démarrée |
| **Backend Spring Boot** | Le module `is-backend-api` doit être **lancé avant** Grafana, accessible sur **http://localhost:8080** (voir la Partie 2 du projet) |
| **API de monitoring** | Endpoints sous `/api/monitoring/*` (ex. `/api/monitoring/health`, `/api/monitoring/threads`, etc.) |

Sans le backend actif sur le port 8080, Grafana pourra démarrer mais les datasources Infinity ne pourront pas récupérer de données.

---

## 2. Démarrage

Depuis ce répertoire :

```bash
docker compose up -d
```

| Information | Valeur |
|-------------|--------|
| **URL Grafana** | http://localhost:3000 |
| **Utilisateur** | `admin` |
| **Mot de passe** | `admin123` |

Vérifier que le conteneur tourne :

```bash
docker compose ps
```

Consulter les logs (utile pour confirmer l’installation du plugin Infinity) :

```bash
docker compose logs -f grafana
```

---

## 3. Explication détaillée de l’URL réseau

### Pourquoi `http://host.docker.internal:8080` dans Grafana (et pas `http://localhost:8080`) ?

Lorsque vous configurez une **datasource** dans Grafana (par exemple le plugin **Infinity** pour appeler votre API REST), l’URL de base doit pointer vers le backend Spring Boot. Depuis **l’intérieur du conteneur Grafana**, il faut utiliser :

```text
http://host.docker.internal:8080
```

**et non** :

```text
http://localhost:8080
```

### `localhost` dans un conteneur ≠ machine hôte

Dans Docker, **`localhost`** (ou `127.0.0.1`) désigne toujours **le réseau loopback du conteneur lui-même**, c’est-à-dire le processus Grafana qui écoute en interne. Ce n’est **pas** votre PC ni le processus Java du backend sur le port 8080.

Si vous mettez `http://localhost:8080` dans une datasource Grafana, le conteneur tentera de joindre le port 8080 **sur lui-même** — où rien n’écoute — et les requêtes échoueront (timeout, connexion refusée).

### Rôle de `host.docker.internal`

**`host.docker.internal`** est un **nom DNS spécial** fourni par Docker (notamment Docker Desktop sur Windows et macOS) qui résout vers l’**adresse IP de la machine hôte** vue depuis le conteneur. Ainsi, une requête HTTP depuis Grafana vers :

```text
http://host.docker.internal:8080/api/monitoring/health
```

atteint bien le Spring Boot qui écoute sur **8080 de votre machine**.

Exemples d’URLs pour le plugin Infinity :

| Métrique | URL (depuis Grafana dans Docker) |
|----------|----------------------------------|
| Santé | `http://host.docker.internal:8080/api/monitoring/health` |
| Threads | `http://host.docker.internal:8080/api/monitoring/threads` |
| Mémoire | `http://host.docker.internal:8080/api/monitoring/memory` |

Depuis **votre navigateur** sur la machine hôte, vous continuez d’utiliser `http://localhost:8080` pour tester l’API ; seule la configuration **côté conteneur** change.

### Directive `extra_hosts` (Linux)

Sur **Windows** et **macOS** avec Docker Desktop, `host.docker.internal` est en général déjà disponible.

Sur **Linux**, ce nom n’existe pas toujours par défaut. Le fichier `docker-compose.yml` inclut donc :

```yaml
extra_hosts:
  - "host.docker.internal:host-gateway"
```

- **`host-gateway`** : alias Docker Compose qui pointe vers l’IP de la passerelle du réseau bridge, c’est-à-dire la machine hôte.
- **`extra_hosts`** : ajoute une entrée dans `/etc/hosts` du conteneur pour que `host.docker.internal` résolve correctement.

Sans cette ligne sur Linux, les datasources utilisant `host.docker.internal` peuvent échouer.

### Schéma réseau simplifié

```text
┌─────────────────────────────────────────────────────────────┐
│  Machine hôte (Windows / macOS / Linux)                      │
│                                                              │
│  Navigateur ──► http://localhost:3000  ──► Grafana (Docker) │
│  Navigateur ──► http://localhost:8080  ──► Spring Boot API  │
│                                                              │
│  ┌──────────────────────┐      host.docker.internal:8080     │
│  │ Conteneur Grafana    │ ───────────────────────────────►  │
│  │ (réseau Docker)      │         vers le backend hôte      │
│  └──────────────────────┘                                    │
└─────────────────────────────────────────────────────────────┘
```

---

## 4. Vérification du plugin Infinity

Le plugin est installé automatiquement au démarrage grâce à :

```yaml
GF_INSTALL_PLUGINS=yesoreyeram-infinity-datasource
```

### Vérification dans l’interface

1. Ouvrir http://localhost:3000 et se connecter (`admin` / `admin123`).
2. Menu **Administration** (icône engrenage) → **Plugins**.
3. Rechercher **« Infinity »** (éditeur : Yesoreyeram).
4. Le plugin doit apparaître comme **installé** ; vous pouvez alors créer une datasource de type **Infinity**.

### Vérification via les logs

```bash
docker compose logs grafana | findstr /i infinity
```

(sous Linux/macOS : `docker compose logs grafana | grep -i infinity`)

Au premier démarrage, le téléchargement du plugin peut prendre une minute.

---

## 5. Arrêt propre

### Arrêter Grafana (conserver les données)

```bash
docker compose down
```

Les dashboards, datasources et réglages restent dans le volume `grafana-storage`.

### Arrêter et supprimer toutes les données persistantes

```bash
docker compose down -v
```

L’option **`-v`** supprime le volume nommé `grafana-storage` : vous repartirez sur une instance Grafana vierge au prochain `docker compose up -d`.

---

## Référence rapide — `docker-compose.yml`

| Paramètre | Rôle |
|-----------|------|
| `image: grafana/grafana:10.4.0` | Version fixe pour reproductibilité |
| `ports: "3000:3000"` | Expose l’UI Grafana sur le port 3000 de l’hôte |
| `GF_INSTALL_PLUGINS` | Installe le datasource Infinity au boot |
| `grafana-storage:/var/lib/grafana` | Persistance des données Grafana |
| `extra_hosts: host.docker.internal:host-gateway` | Accès au backend sur le port 8080 de l’hôte |
