# Firebase management script for Moneyz
param(
    [Parameter(Mandatory = $false)]
    [ValidateSet("export-firestore", "deploy-rules", "deploy-indexes")]
    [string]$Command
)

function Export-Firestore {
    Write-Host "Exporting Firestore data..." -ForegroundColor Cyan
    # Requires gcloud SDK and appropriate permissions
    # gcloud firestore export gs://moneyz-backup-bucket/$(Get-Date -Format 'yyyy-MM-dd')
    Write-Host "Run: gcloud firestore export gs://moneyz-backup/$(Get-Date -Format 'yyyy-MM-dd')" -ForegroundColor Yellow
}

function Deploy-Rules {
    Write-Host "Deploying Firestore rules..." -ForegroundColor Cyan
    # firebase deploy --only firestore:rules
    Write-Host "Run: firebase deploy --only firestore:rules" -ForegroundColor Yellow
}

function Deploy-Indexes {
    Write-Host "Deploying Firestore indexes..." -ForegroundColor Cyan
    # firebase deploy --only firestore:indexes
    Write-Host "Run: firebase deploy --only firestore:indexes" -ForegroundColor Yellow
}

switch ($Command) {
    "export-firestore" { Export-Firestore }
    "deploy-rules" { Deploy-Rules }
    "deploy-indexes" { Deploy-Indexes }
    default {
        Write-Host "Usage: .\firebase.ps1 <command>" -ForegroundColor Yellow
        Write-Host "Commands: export-firestore, deploy-rules, deploy-indexes"
    }
}
