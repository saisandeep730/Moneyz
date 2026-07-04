#!/bin/bash
# Clean the project by removing build artifacts
echo "Cleaning Moneyz project..."

# Remove module-level build directories
find . -maxdepth 3 -name "build" -type d | while read -r dir; do
    echo "  Removing $dir"
    rm -rf "$dir" 2>/dev/null || true
done

# Remove local.properties
rm -f local.properties 2>/dev/null || true

echo "Clean complete."
