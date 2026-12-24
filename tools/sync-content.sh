#!/bin/bash
set -e
mkdir -p app/src/main/assets/content
cp docs/content/*.json app/src/main/assets/content/
echo "content synced"
