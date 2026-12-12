#!/usr/bin/env bash
# Dead-code, lint and format checks for the extensions, in the Nix dev shell; stops at the first failure.
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

if [[ -z "${MORPHE_CHECK_IN_DEV_SHELL:-}" ]]; then
  MORPHE_CHECK_IN_DEV_SHELL=1 exec nix develop --command "${BASH_SOURCE[0]}" "$@"
fi

step() {
  printf '\n==> %s\n' "$1"
}

step "PMD: unused members, locals, parameters, assignments and imports"
pmd check --dir extensions --rulesets extensions/pmd-ruleset.xml --format text --no-cache

step "detekt: every rule, warnings as errors"
detekt --config extensions/detekt.yml --all-rules --input extensions

step "ktfmt: Kotlin formatting"
mapfile -t kotlin < <(find extensions -name '*.kt' -not -path '*/build/*')
ktfmt --kotlinlang-style --dry-run --set-exit-if-changed "${kotlin[@]}"

printf '\nAll extension checks passed.\n'
