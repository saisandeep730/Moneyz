# Release script for Moneyz
param(
    [Parameter(Mandatory = $true)]
    [string]$Version
)

Write-Host "Preparing release v$Version..." -ForegroundColor Cyan

# Run checks
Write-Host "  Running lint..." -ForegroundColor Yellow
& ".\gradlew.bat" lint
if ($LASTEXITCODE -ne 0) {
    Write-Host "  Lint failed. Aborting release." -ForegroundColor Red
    exit 1
}

Write-Host "  Running tests..." -ForegroundColor Yellow
& ".\gradlew.bat" test
if ($LASTEXITCODE -ne 0) {
    Write-Host "  Tests failed. Aborting release." -ForegroundColor Red
    exit 1
}

Write-Host "  Building release APK..." -ForegroundColor Yellow
& ".\gradlew.bat" assembleRelease
if ($LASTEXITCODE -ne 0) {
    Write-Host "  Build failed. Aborting release." -ForegroundColor Red
    exit 1
}

Write-Host "Release v$Version prepared successfully!" -ForegroundColor Green
Write-Host "Next steps:"
Write-Host "  1. Update version in app/build.gradle.kts"
Write-Host "  2. Update CHANGELOG.md and RELEASE_NOTES.md"
Write-Host "  3. Create git tag: git tag v$Version"
Write-Host "  4. Push tag and create GitHub release"
