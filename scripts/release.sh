#!/bin/bash
# Release script for Moneyz
set -e

VERSION="$1"
if [ -z "$VERSION" ]; then
    echo "Usage: ./release.sh <version>"
    echo "Example: ./release.sh 0.2.0"
    exit 1
fi

echo "Preparing release v$VERSION..."

echo "  Running lint..."
./gradlew lint

echo "  Running tests..."
./gradlew test

echo "  Building release APK..."
./gradlew assembleRelease

echo "Release v$VERSION prepared successfully!"
echo "Next steps:"
echo "  1. Update version in app/build.gradle.kts"
echo "  2. Update CHANGELOG.md and RELEASE_NOTES.md"
echo "  3. Create git tag: git tag v$VERSION"
echo "  4. Push tag and create GitHub release"
