# Clean the project by removing build artifacts
Write-Host "Cleaning Moneyz project..." -ForegroundColor Cyan

# Remove module-level build directories
Get-ChildItem -Path ".\*" -Include "build" -Directory -Recurse -Depth 1 | ForEach-Object {
    Write-Host "  Removing $($_.FullName)"
    Remove-Item -Path $_.FullName -Recurse -Force -ErrorAction SilentlyContinue
}

# Remove Gradle cache and wrapper outputs
if (Test-Path ".\local.properties") {
    Write-Host "  Removing local.properties"
    Remove-Item -Path ".\local.properties" -Force -ErrorAction SilentlyContinue
}

Write-Host "Clean complete." -ForegroundColor Green
