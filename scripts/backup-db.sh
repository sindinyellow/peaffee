#!/usr/bin/env bash
set -euo pipefail

# MuseSkin PostgreSQL automated backup to Cloudflare R2
# Runs on Ubuntu production server

TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
BACKUP_DIR="/opt/museskin/backups"
APP_DIR="/home/ubuntu/MuseSkin"
FILENAME="museskin_db_${TIMESTAMP}.sql.gz"
TARGET="${BACKUP_DIR}/${FILENAME}"

mkdir -p "${BACKUP_DIR}"

echo "[$(date)] Dumping museskin_db from Docker..."
docker exec museskin_postgres pg_dump -U museskin_user museskin_db | gzip > "${TARGET}"

echo "[$(date)] Dump complete: ${TARGET} ($(du -h "${TARGET}" | cut -f1))"

echo "[$(date)] Uploading to Cloudflare R2..."
cd "${APP_DIR}"
node scripts/backup-db-to-r2.js "${TARGET}"

echo "[$(date)] Cleaning up local backups older than 7 days..."
find "${BACKUP_DIR}" -name "museskin_db_*.sql.gz" -mtime +7 -delete

echo "[$(date)] Daily backup completed successfully."
