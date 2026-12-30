#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT/MarvellousFullStackPortal"
docker compose -f ../docker-compose.yml up -d --wait mongodb
export MONGODB_URI="mongodb://localhost:27018/edutrack_test"
export EDUTRACK_INTEGRATION_TESTS="true"
./mvnw test
