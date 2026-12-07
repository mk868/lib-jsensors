#!/usr/bin/env bash
set -euo pipefail

echo "=== Building lib-jsensors-it:libsensors5 ==="
docker build -f docker/it-libsensors5.Dockerfile -t lib-jsensors-it:libsensors5 .

echo "=== Building lib-jsensors-it:no-libsensors ==="
docker build -f docker/it-no-libsensors.Dockerfile -t lib-jsensors-it:no-libsensors .
