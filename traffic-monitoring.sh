#!/usr/bin/env bash
set -u

# Generate traffic to exercise the monitoring endpoints.
# - Creates sessions + flow stats via /execute-service
# - Polls all other metrics endpoints so Infinity can read updated values
#
# Usage:
#   ./traffic-monitoring.sh
#
# Env vars (optional):
#   BASE_URL            default: http://localhost:8080/rest/wm/root
#   DURATION_SECONDS   default: 90
#   FLOW_WORKERS       default: 8
#   FLOW_INTERVAL_MS   default: 120   (per worker)
#   POLL_INTERVAL_MS   default: 1200  (main poll loop)

BASE_URL="${BASE_URL:-http://localhost:8080/rest/wm/root}"
DURATION_SECONDS="${DURATION_SECONDS:-90}"
FLOW_WORKERS="${FLOW_WORKERS:-8}"
FLOW_INTERVAL_MS="${FLOW_INTERVAL_MS:-120}"
POLL_INTERVAL_MS="${POLL_INTERVAL_MS:-1200}"

log() { printf "%s %s\n" "$(date -Is)" "$*"; }

curl_call() {
  # curl non-zero should not stop the script
  # shellcheck disable=SC2086
  curl -sS --fail "$1" >/dev/null 2>&1 || true
}

end_ts=$(( $(date +%s) + DURATION_SECONDS ))

log "Starting monitoring traffic for ${DURATION_SECONDS}s"
log "BASE_URL=${BASE_URL}"
log "FLOW_WORKERS=${FLOW_WORKERS}, FLOW_INTERVAL_MS=${FLOW_INTERVAL_MS}, POLL_INTERVAL_MS=${POLL_INTERVAL_MS}"

pids=()
for w in $(seq 1 "$FLOW_WORKERS"); do
  (
    while [ "$(date +%s)" -lt "$end_ts" ]; do
      curl_call "${BASE_URL}/execute-service"
      # sleep expects seconds; convert ms to seconds with 3 decimals
      sleep "$(awk -v ms="$FLOW_INTERVAL_MS" 'BEGIN { printf "%.3f", ms/1000.0 }')"
    done
  ) &
  pids+=("$!")
done

while [ "$(date +%s)" -lt "$end_ts" ]; do
  # Sessions + flow stats (execute-service workers do the "write"; we poll reads here)
  curl_call "${BASE_URL}/flow-stats"
  curl_call "${BASE_URL}/server-info/sessions"

  # Real JVM metrics
  curl_call "${BASE_URL}/server-info/memory"
  curl_call "${BASE_URL}/server-info/cpu"
  curl_call "${BASE_URL}/server-info/threads"

  # HTTP metrics (also affected by these calls)
  curl_call "${BASE_URL}/server-info/http"

  # JDBC / pool metrics (latency ping is measured on each call)
  curl_call "${BASE_URL}/resources/jdbc"

  # Simulated resources + scheduled metrics (read only; counters advance on @Scheduled)
  curl_call "${BASE_URL}/resources/cache"
  curl_call "${BASE_URL}/resources/scheduler"
  curl_call "${BASE_URL}/triggers"

  # Packages registry (static)
  curl_call "${BASE_URL}/packages"

  sleep "$(awk -v ms="$POLL_INTERVAL_MS" 'BEGIN { printf "%.3f", ms/1000.0 }')"
done

log "Stopping workers..."
for pid in "${pids[@]}"; do
  kill "$pid" 2>/dev/null || true
done

log "Traffic generation completed."

