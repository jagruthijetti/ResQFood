#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
# Local installation in this workspace. Fresh clones can use system Node.
if [[ -x ../.local-mongo/node/bin/node ]]; then
  export PATH="$PWD/../.local-mongo/node/bin:$PATH"
fi
if ! command -v npm >/dev/null; then
  echo 'Install Node 22 with npm first.' >&2
  exit 1
fi
if [[ ! -d node_modules ]]; then npm ci; fi
exec npm run "${1:-dev}"
