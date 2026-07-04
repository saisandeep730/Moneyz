#!/bin/bash
# Version management script for Moneyz
set -e

BUMP_TYPE="${1:-patch}"

GRADLE_FILE="app/build.gradle.kts"

# Read current version
CURRENT_VERSION=$(grep -oP 'versionName\s*=\s*"\K\d+\.\d+\.\d+' "$GRADLE_FILE")
if [ -z "$CURRENT_VERSION" ]; then
    echo "Could not find versionName in $GRADLE_FILE"
    exit 1
fi

IFS='.' read -r MAJOR MINOR PATCH <<< "$CURRENT_VERSION"

case "$BUMP_TYPE" in
    major)
        MAJOR=$((MAJOR + 1))
        MINOR=0
        PATCH=0
        ;;
    minor)
        MINOR=$((MINOR + 1))
        PATCH=0
        ;;
    patch)
        PATCH=$((PATCH + 1))
        ;;
esac

NEW_VERSION="$MAJOR.$MINOR.$PATCH"
echo "Current version: $CURRENT_VERSION"
echo "New version:     $NEW_VERSION"
echo ""
echo "To apply, update versionName in $GRADLE_FILE to \"$NEW_VERSION\""
