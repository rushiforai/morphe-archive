#!/bin/bash
# Runs a build command again (3 tries in all) when it failed only because a download from Google's or Maven's servers
# dropped out, which happens now and then. Any other failure stops at once. Usage: .github/retry.sh <command…>
set -o pipefail
for try in 1 2 3; do
  log=$(mktemp)
  if "$@" 2>&1 | tee "$log"; then exit 0; else status=$?; fi
  if [ "$try" = 3 ] || ! grep -qE "was not found in any of the following|Could not (GET|HEAD|download|resolve)|(Read|Connect) timed out|Connection reset|Received status code 5[0-9][0-9]|Premature end of Content-Length" "$log"; then
    exit "$status"
  fi
  echo "::warning::A download failed (try $try of 3); trying again in 30 seconds."
  sleep 30
done
