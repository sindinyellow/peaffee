#!/usr/bin/env bash
# Daily PostgreSQL backup: local copy (7 days) + private Cloudflare R2 bucket.
# Installed on the server as /opt/museskin/bin/backup-db.sh, run by ubuntu's crontab.
# Exits non-zero (and logs why) if any step fails, including the R2 upload.
set -euo pipefail
umask 077

BIN_DIR="$(cd "$(dirname "$0")" && pwd)"
BACKUP_DIR="${BACKUP_DIR:-/opt/museskin/backups}"
export ENV_FILE="${ENV_FILE:-/home/ubuntu/MuseSkin/.env}"

log() { echo "[$(date '+%F %T')] $*"; }
trap 'log "FAILED (line $LINENO)"' ERR

exec 9>"${BACKUP_DIR}/.lock"
flock -n 9 || { log "Another backup is running"; exit 1; }

TARGET="${BACKUP_DIR}/museskin_db_$(date +%Y%m%d_%H%M%S).sql.gz"
PARTIAL="${TARGET}.partial"
trap 'rm -f "$PARTIAL"' EXIT

docker exec museskin_postgres pg_dump -U museskin_user museskin_db | gzip > "$PARTIAL"
# A truncated dump lacks this trailer.
gzip -dc "$PARTIAL" | tail -n 20 | grep -c 'PostgreSQL database dump complete' > /dev/null
mv "$PARTIAL" "$TARGET"
log "Dump OK: ${TARGET} ($(stat -c %s "$TARGET") bytes)"

# Only timestamped automatic backups; manual ones are left alone.
find "$BACKUP_DIR" -maxdepth 1 -name 'museskin_db_????????_??????.sql.gz' -mtime +7 -delete

python3 "${BIN_DIR}/r2_backup.py" put "$TARGET"
log "Backup completed"
