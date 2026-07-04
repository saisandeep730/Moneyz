#!/bin/bash
# Firebase management script for Moneyz
set -e

COMMAND="${1:-help}"

export_firestore() {
    echo "Exporting Firestore data..."
    # Requires gcloud SDK and appropriate permissions
    # gcloud firestore export gs://moneyz-backup-bucket/$(date +%Y-%m-%d)
    echo "Run: gcloud firestore export gs://moneyz-backup/$(date +%Y-%m-%d)"
}

deploy_rules() {
    echo "Deploying Firestore rules..."
    # firebase deploy --only firestore:rules
    echo "Run: firebase deploy --only firestore:rules"
}

deploy_indexes() {
    echo "Deploying Firestore indexes..."
    # firebase deploy --only firestore:indexes
    echo "Run: firebase deploy --only firestore:indexes"
}

case "$COMMAND" in
    export-firestore) export_firestore ;;
    deploy-rules) deploy_rules ;;
    deploy-indexes) deploy_indexes ;;
    *)
        echo "Usage: ./firebase.sh <command>"
        echo "Commands: export-firestore, deploy-rules, deploy-indexes"
        ;;
esac
