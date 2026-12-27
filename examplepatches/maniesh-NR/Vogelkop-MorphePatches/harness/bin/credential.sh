#!/usr/bin/env bash
# Git credential helper. Never store, print to a terminal, or log credentials.
set -eu
[[ ${1:-} == get && ! -t 1 ]] || exit 0
protocol= host=
while IFS='=' read -r field value && [[ -n "$field" ]]; do
  case "$field" in
    protocol) protocol=$value ;;
    host) host=$value ;;
  esac
done
[[ $protocol == https && $host == github.com ]] || exit 0
token=${GH_TOKEN:-${GITHUB_TOKEN:-}}
if [[ -z "$token" ]]; then
  for file in "${VOGELKOP_TOKEN:-}" "$VOGELKOP_SANDBOX/upload/Vogelkop access key.txt" \
              "$VOGELKOP_SANDBOX/.vault/github.token"; do
    [[ -f "$file" && -s "$file" ]] || continue
    token=$(tr -d '[:space:]' < "$file")
    [[ -z "$token" ]] || break
  done
fi
[[ -n "$token" && "$token" != *[[:space:]]* ]] || exit 0
printf 'username=x-access-token\npassword=%s\n' "$token"
