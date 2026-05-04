#!/usr/bin/env bash
set -euo pipefail

PORT="${1:-8080}"

echo "Starting stockmarket on port ${PORT}..."
PORT="${PORT}" docker compose up --build -d

echo ""
echo "Stock market starting at http://localhost:${PORT}"
echo "Use 'docker compose logs -f' to follow logs."
echo "Use 'docker compose down -v' to stop and clean up."
