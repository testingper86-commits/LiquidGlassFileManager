#!/usr/bin/env bash
set -Eeuo pipefail
if (($# == 0)); then
  echo "Usage: $0 <gradle-task> [gradle-task ...]" >&2
  exit 64
fi
log_file="$(mktemp)"
trap 'rm -f "$log_file"' EXIT
for attempt in 1 2 3; do
  : > "$log_file"
  set +e
  ./gradlew --no-daemon "$@" 2>&1 | tee "$log_file"
  status=${PIPESTATUS[0]}
  set -e
  if ((status == 0)); then exit 0; fi
  if ((attempt == 3)) || ! grep -Eiq \
    'HTTP[[:space:]]+(429|5[0-9]{2})|status code[[:space:]]+(429|5[0-9]{2})|Too Many Requests|temporar(y|ily) unavailable|connection reset|timed out|Temporary failure|Could not (GET|HEAD)' \
    "$log_file"; then
    exit "$status"
  fi
  delay=$((15 * attempt))
  echo "::warning::Transient repository/network failure; retrying Gradle in ${delay}s (attempt $((attempt + 1))/3)."
  sleep "$delay"
done
