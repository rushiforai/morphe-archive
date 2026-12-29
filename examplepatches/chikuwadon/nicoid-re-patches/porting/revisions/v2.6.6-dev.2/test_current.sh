#!/usr/bin/env bash
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
prior="$here/../v2.6.5-dev.19"
src="$prior/java/e/e/a"
ecj="$1/deps/ecj.jar"
python3 -B "$prior/tests/test_cache_ticket.py" "$ecj" "$src/CacheResult265.java" \
  "$src/ResultMotion265.java" "$here/../v2.6.5-dev.16/java/e/e/a/MenuOutcome265.java"
python3 -B "$prior/tests/test_existing_results.py" "$ecj" "$src/ResultMotion265.java"
python3 -B porting/tests/test_comment_storage.py --ecj "$ecj"
