#!/usr/bin/env bash
set -euo pipefail

# Abort if there are uncommitted changes
if ! git diff --quiet || ! git diff --cached --quiet; then
    echo "Uncommitted changes present. Commit or stash them first."
    exit 1
fi

# Read current version
CURRENT_NAME=$(grep VERSION_NAME version.properties | cut -d= -f2)
CURRENT_CODE=$(grep VERSION_CODE version.properties | cut -d= -f2)

# Bump patch (0.x.y -> 0.x.y+1)
MAJOR="${CURRENT_NAME%%.*}"
REST="${CURRENT_NAME#*.}"
MINOR="${REST%.*}"
PATCH="${REST##*.}"
NEXT_NAME="$MAJOR.$MINOR.$(( PATCH + 1 ))"
NEXT_CODE=$(( CURRENT_CODE + 1 ))
TAG="v$NEXT_NAME"

sed -i "s/VERSION_NAME=.*/VERSION_NAME=$NEXT_NAME/" version.properties
sed -i "s/VERSION_CODE=.*/VERSION_CODE=$NEXT_CODE/" version.properties

git add version.properties
git commit -m "release $TAG"
git tag "$TAG"

echo "Released $TAG — run: git push && git push --tags"
