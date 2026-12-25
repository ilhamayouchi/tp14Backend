# TP Observabilité : métriques, logs, traces

Prérequis : Docker Desktop démarré, connexion Internet, environ 6 Go de RAM libre.

## Lancement
    docker compose up -d --build
    docker compose ps

| Service | Adresse |
|---|---|
| Grafana (admin / admin) | http://localhost:3000 |
| Prometheus (voir Status > Targets) | http://localhost:9090 |
| Alertmanager | http://localhost:9093 |
| Spring Boot | http://localhost:8080 |
| Node.js | http://localhost:3001/api/items |
| Laravel | http://localhost:8000/api/items |

Les sources de données (Prometheus, Loki, Tempo) et les 3 dashboards sont créés automatiquement,
dans le dossier Grafana « Projet Backend - Observabilité ».

## Générer un peu de trafic
Ouvrir plusieurs fois les adresses `/api/items`. Pour Spring Boot, se connecter avec
`POST /api/auth/login` (admin / Admin123!), puis appeler `GET /api/products` avec le token.

## PromQL
    sum(rate(nodejs_http_requests_total[1m])) by (route)
    jvm_memory_used_bytes{area="heap"}
    rate(http_server_requests_seconds_sum[5m]) / rate(http_server_requests_seconds_count[5m])
    increase(nodejs_http_requests_total[5m])
    histogram_quantile(0.95, sum(rate(http_request_duration_seconds_bucket[5m])) by (le))

## LogQL (Grafana > Explore > Loki)
    {container_name="nodejs-backend"}
    {container_name="spring-backend"} |= "status=500"

## Traces
Grafana > Explore > Tempo > Search. Ou cliquer sur le lien traceId d'un log Spring Boot.
Seule l'API Spring Boot est tracée.

## Scénarios de validation

### 1. Test de charge (100 requêtes/s pendant 2 min)
    docker compose --profile load run --rm k6
Observer le dashboard « Node.js Overview ».

### 2. Erreur 500 (NullPointerException)
Appeler la route plusieurs fois (un seul appel ne suffit pas à `rate()`).

PowerShell :

    1..30 | % { curl.exe http://localhost:8080/api/demo/error; sleep 1 }

Linux / macOS / Git Bash :

    for i in $(seq 30); do curl http://localhost:8080/api/demo/error; sleep 1; done

Vérifier : le log dans Loki, l'alerte `SpringErrorRate` (Prometheus > Alerts), puis la
notification avec `{container_name="nodejs-backend"} |= "ALERTE"`.

### 3. Arrêt d'un conteneur
    docker stop laravel-backend
La requête `up{job="laravel-app"}` passe à 0 et l'alerte `ServiceDown` se déclenche.
    docker start laravel-backend

## Arrêt
    docker compose down
