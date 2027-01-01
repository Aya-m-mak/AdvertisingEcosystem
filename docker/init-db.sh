#!/bin/bash
set -euo pipefail
psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d postgres \
  -v shop="$SHOP_DB_PASSWORD" -v ad="$AD_DB_PASSWORD" \
  -v news="$NEWS_DB_PASSWORD" -v video="$VIDEO_DB_PASSWORD" -v student="$STUDENT_DB_PASSWORD" <<'SQL'
CREATE ROLE shop_app LOGIN PASSWORD :'shop';
CREATE ROLE ad_app LOGIN PASSWORD :'ad';
CREATE ROLE news_app LOGIN PASSWORD :'news';
CREATE ROLE video_app LOGIN PASSWORD :'video';
CREATE ROLE student_app LOGIN PASSWORD :'student';
CREATE DATABASE shop_db OWNER shop_app;
CREATE DATABASE ad_db OWNER ad_app;
CREATE DATABASE news_db OWNER news_app;
CREATE DATABASE video_db OWNER video_app;
CREATE DATABASE student_db OWNER student_app;
REVOKE CONNECT ON DATABASE shop_db, ad_db, news_db, video_db, student_db FROM PUBLIC;
GRANT CONNECT ON DATABASE shop_db TO shop_app;
GRANT CONNECT ON DATABASE ad_db TO ad_app;
GRANT CONNECT ON DATABASE news_db TO news_app;
GRANT CONNECT ON DATABASE video_db TO video_app;
GRANT CONNECT ON DATABASE student_db TO student_app;
SQL
# Restore only the supplied demo schema and catalog; each application owns its own DB.
# Drop pg_dump psql meta directives for pipeline restore (SQL data remains unchanged).
{ printf 'SET ROLE shop_app;\n'; sed '/^\\\\restrict /d; /^\\\\unrestrict /d' /seed/shop_schema.sql /seed/shop_products.sql; } |
  psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d shop_db
