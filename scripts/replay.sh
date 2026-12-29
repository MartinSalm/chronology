#!/usr/bin/env bash
# Local only: erases every game and gives today a new round.
set -euo pipefail
cd "$(dirname "$0")/.."

docker compose exec -T postgres sh -c 'psql -q -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"' <<'SQL'
BEGIN;
TRUNCATE game_try, game;
DELETE FROM round_card WHERE round_date > (now() AT TIME ZONE 'Europe/Zurich')::date;
DELETE FROM round WHERE round_date > (now() AT TIME ZONE 'Europe/Zurich')::date;
-- Today's round moves far into the past: its events count as used, so today gets other ones.
INSERT INTO round SELECT round_date - 10000 FROM round WHERE round_date = (now() AT TIME ZONE 'Europe/Zurich')::date;
UPDATE round_card SET round_date = round_date - 10000 WHERE round_date = (now() AT TIME ZONE 'Europe/Zurich')::date;
DELETE FROM round WHERE round_date = (now() AT TIME ZONE 'Europe/Zurich')::date;
COMMIT;
SQL
docker compose run --rm --no-deps schedule-rounds > /dev/null
echo "New round ready: reload http://localhost:8001"
