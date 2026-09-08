#!/usr/bin/env bash
set -euo pipefail

# Local development only: initialize the master realm even after volume deletion.
/opt/keycloak/bin/kc.sh start-dev &
server_pid=$!
trap 'kill -TERM "$server_pid" 2>/dev/null || true' TERM INT

admin_config=/tmp/keycloak-bootstrap.config
for attempt in {1..60}; do
  if ! kill -0 "$server_pid" 2>/dev/null; then
    wait "$server_pid"
    exit 1
  fi
  if /opt/keycloak/bin/kcadm.sh config credentials \
      --config "$admin_config" \
      --server http://localhost:8080 --realm master \
      --user "$KC_BOOTSTRAP_ADMIN_USERNAME" \
      --password "$KC_BOOTSTRAP_ADMIN_PASSWORD" >/dev/null 2>&1; then
    if /opt/keycloak/bin/kcadm.sh update realms/master \
        --config "$admin_config" -s sslRequired=NONE; then
      rm -f "$admin_config"
      echo 'Local development master realm configured for HTTP login.'
      wait "$server_pid"
      exit $?
    fi
    break
  fi
  sleep 2
done

echo 'Failed to initialize local Keycloak HTTP login; check bootstrap credentials and server logs.' >&2
rm -f "$admin_config"
kill -TERM "$server_pid" 2>/dev/null || true
wait "$server_pid" || true
exit 1
