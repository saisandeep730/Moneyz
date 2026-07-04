# Version management script for Moneyz
param(
    [Parameter(Mandatory = $true)]
    [ValidateSet("major", "minor", "patch")]
    [string]$BumpType
)

# Read current version from app/build.gradle.kts
$gradleFile = ".\app\build.gradle.kts"
$content = Get-Content -Path $gradleFile -Raw

$versionMatch = [regex]::Match($content, 'versionName\s*=\s*"(\d+)\.(\d+)\.(\d+)"')
if (-not $versionMatch.Success) {
    Write-Host "Could not find versionName in app/build.gradle.kts" -ForegroundColor Red
    exit 1
}

$major = [int]$versionMatch.Groups[1].Value
$minor = [int]$versionMatch.Groups[2].Value
$patch = [int]$versionMatch.Groups[3].Value

# Bump version
switch ($BumpType) {
    "major" { $major++; $minor = 0; $patch = 0 }
    "minor" { $minor++; $patch = 0 }
    "patch" { $patch++ }
}

$newVersion = "$major.$minor.$patch"
Write-Host "Current version: $major.$minor.$patch" -ForegroundColor Cyan
Write-Host "New version:     $newVersion" -ForegroundColor Green

Write-Host "To apply, update versionName in $gradleFile to `"$newVersion`"" -ForegroundColor Yellow
