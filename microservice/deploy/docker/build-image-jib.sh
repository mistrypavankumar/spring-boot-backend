#!/bin/bash
set -euo pipefail

cd "$(dirname "$0")/../.."

for service in configserver eureka user order product gateway notification; do
  echo "==> building ${service}"
  ( cd "${service}" && ./mvnw clean compile jib:build -DskipTests )
done

echo "==> all services built"
