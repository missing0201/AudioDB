#!/bin/bash
# Saves all databases and uploaded images to deploy/backups, and deletes backups older than 14 days.
set -euo pipefail
umask 077
cd "$(dirname "$0")"
mkdir -p backups
stamp=$(date +%Y-%m-%d_%H%M)
docker compose exec -T db pg_dumpall -U postgres | gzip > "backups/db_$stamp.sql.gz"
docker compose exec -T media-service tar -cz -C /data uploads > "backups/uploads_$stamp.tar.gz"
find backups -type f -mtime +14 -delete
echo "Backup $stamp done"
