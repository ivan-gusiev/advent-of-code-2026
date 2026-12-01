#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
./gradlew -q installDist
exec ./build/install/advent-of-code-2026/bin/advent-of-code-2026 "$@"
