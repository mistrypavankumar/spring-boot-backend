#!/bin/bash
set -euo pipefail

cd "$(dirname "$0")/../.."

for service in configserver eureka user order product gateway; do
  echo "==> building ${service}"
  ( cd "${service}" && ./mvnw clean package -DskipTests )
done

echo "==> all services built"
