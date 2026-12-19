#!/usr/bin/env bash
set -euo pipefail

# Abort if there are uncommitted changes
if ! git diff --quiet || ! git diff --cached --quiet; then
    echo "Uncommitted changes present. Commit or stash them first."
    exit 1
fi

# Derive next version from latest tag (default 1.0 if no tags yet)
LAST_TAG=$(git tag --sort=-v:refname | head -1)
if [[ -z "$LAST_TAG" ]]; then
    NEXT="0.1"
else
    BASE="${LAST_TAG#v}"          # strip leading 'v'
    MAJOR="${BASE%.*}"
    MINOR="${BASE##*.}"
    NEXT="$MAJOR.$(( MINOR + 1 ))"
fi

TAG="v$NEXT"

# Bump versionCode by 1
CURRENT_CODE=$(grep 'versionCode\s*=' app/build.gradle.kts | grep -o '[0-9]\+')
NEW_CODE=$(( CURRENT_CODE + 1 ))

sed -i "s/versionCode = $CURRENT_CODE/versionCode = $NEW_CODE/" app/build.gradle.kts
sed -i "s/versionName = \".*\"/versionName = \"$NEXT\"/" app/build.gradle.kts

git add app/build.gradle.kts
git commit -m "release $TAG"
git tag "$TAG"

echo "Released $TAG — run: git push && git push --tags"
