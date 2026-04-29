#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"

need_cmd() {
  command -v "$1" >/dev/null 2>&1 || {
    echo "Missing required command: $1" >&2
    exit 1
  }
}

need_cmd curl

extract_id() {
  if command -v jq >/dev/null 2>&1; then
    jq -r '.data.id // empty'
    return 0
  fi

  # Fallback: parse JSON with python (works on most systems)
  if command -v python3 >/dev/null 2>&1; then
    python3 - <<'PY'
import json,sys
obj=json.load(sys.stdin)
print((obj.get('data') or {}).get('id') or "")
PY
    return 0
  fi

  cat >/dev/null
  echo ""
}

request() {
  local method="$1"
  local path="$2"
  local body="${3:-}"

  if [[ -n "$body" ]]; then
    curl -sS -X "$method" "$BASE_URL$path" \
      -H "Content-Type: application/json" \
      -d "$body"
  else
    curl -sS -X "$method" "$BASE_URL$path"
  fi
}

hr() { printf '%*s\n' "${COLUMNS:-80}" '' | tr ' ' '-'; }

now="$(date +%s)"
email="student_${now}@example.com"

echo "BASE_URL=$BASE_URL"
hr

echo "1) POST /students"
create_json="$(request POST /students "{\"name\":\"Test Student\",\"email\":\"$email\",\"course\":\"Testing\"}")"
echo "$create_json"

id="$(echo "$create_json" | extract_id || true)"

if [[ -z "${id:-}" ]]; then
  echo "\nCould not extract id from create response." >&2
  echo "Tip: install 'jq' (recommended) or ensure python3 is available." >&2
  exit 1
fi

echo "\nCreated student id: $id"
hr

echo "2) GET /students"
request GET /students | cat
hr

echo "3) GET /students/$id"
request GET "/students/$id" | cat
echo
hr

echo "4) PUT /students/$id"
update_json="$(request PUT "/students/$id" "{\"name\":\"Test Student Updated\",\"email\":\"student_${now}_updated@example.com\",\"course\":\"Updated Course\"}")"
echo "$update_json"
hr

echo "5) DELETE /students/$id"
request DELETE "/students/$id" | cat
echo
hr

echo "6) GET /students/$id (should be not found)"
# Don’t fail script if API returns error JSON
set +e
request GET "/students/$id" | cat
echo
set -e

hr
echo "Done."
