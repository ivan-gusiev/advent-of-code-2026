#!/usr/bin/env bash
# Usage: ./new-day.sh <day-number>
# Creates src/main/kotlin/days/DayNN.kt from templates/DayNN.kt
# and empty inputs/NN/TEST.txt and inputs/NN/CHALLENGE.txt.
set -euo pipefail
cd "$(dirname "$0")"

if [[ $# -ne 1 || ! "$1" =~ ^[0-9]+$ ]]; then
    echo "Usage: $0 <day-number>" >&2
    exit 1
fi

NN=$(printf '%02d' "$((10#$1))")
CLASS_FILE="src/main/kotlin/days/Day${NN}.kt"
INPUT_DIR="inputs/${NN}"

if [[ -e "$CLASS_FILE" ]]; then
    echo "Already exists: $CLASS_FILE" >&2
    exit 1
fi

sed "s/DayNN/Day${NN}/g" templates/DayNN.kt > "$CLASS_FILE"
echo "Created $CLASS_FILE"

mkdir -p "$INPUT_DIR"
for kind in TEST CHALLENGE; do
    f="${INPUT_DIR}/${kind}.txt"
    if [[ -e "$f" ]]; then
        echo "Skipped $f (already exists)"
    else
        touch "$f"
        echo "Created $f"
    fi
done
