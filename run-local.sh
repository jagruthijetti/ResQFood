#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
if [[ -f .env ]]; then
    source .env
fi
: "${MONGODB_URI:?Configure MONGODB_URI in the environment or .env}"
: "${JWT_SECRET:?Configure your existing JWT_SECRET in the environment or .env}"
exec mvn spring-boot:run
