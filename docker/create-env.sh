#!/usr/bin/env bash
set -euo pipefail
host=${1:-localhost}
[[ "$host" =~ ^[a-zA-Z0-9.-]+$ ]] || { echo 'Use a hostname or IPv4 address, without a scheme or port.' >&2; exit 1; }
cd "$(dirname "$0")/.."
[ ! -e .env ] || { echo '.env already exists; keeping it unchanged.' >&2; exit 1; }
umask 077
{
  printf 'PUBLIC_HOST=%s\nBIND_ADDRESS=127.0.0.1\nTEST_STUDENT_ID=demo-student\n' "$host"
  for key in POSTGRES_PASSWORD SHOP_DB_PASSWORD AD_DB_PASSWORD NEWS_DB_PASSWORD VIDEO_DB_PASSWORD STUDENT_DB_PASSWORD DEMO_ADMIN_PASSWORD DEMO_SHOP_PASSWORD DEMO_NEWS_PASSWORD DEMO_VIDEO_PASSWORD TEST_STUDENT_PASSWORD; do
    printf '%s=%s\n' "$key" "$(openssl rand -hex 18)"
  done
} > .env
echo 'Created .env (private; never commit or share).'
