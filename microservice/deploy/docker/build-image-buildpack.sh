#!/bin/bash
set -euo pipefail

cd "$(dirname "$0")/../.."

for service in configserver eureka user order product gateway notification; do
  echo "==> building ${service}"
  ( cd "${service}" && ./mvnw spring-boot:build-image -DskipTests )
done

echo "==> all services built"
