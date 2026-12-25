#!/usr/bin/env bash
# Install only the reviewed, official npm CLI in a disposable directory.
# Do not modify the Node distribution or install a package into the project.
set -euo pipefail
test "$(node --version)" = v26.15.1
version=12.2.3
integrity='ovmNRRe76Jvcp1E6iOePQ6H9Zr4XMOrqgfaeGNhtRvP3XSl2Lo/a9C1N5/jRlLLrsqCem/omgGdZHpZ5a6yn1Q=='
work=$(mktemp -d "${RUNNER_TEMP:-${TMPDIR:-/tmp}}/nicoid-release-npm.XXXXXX")
archive="$work/npm.tgz"
if [[ "$#" == 1 ]]; then
    # Offline use of an already obtained official archive; the same hash gate applies.
    cp -- "$1" "$archive"
elif [[ "$#" == 0 ]]; then
    curl --fail --silent --show-error --location --retry 2 --connect-timeout 30 \
        --proto '=https' --proto-redir '=https' \
        "https://registry.npmjs.org/npm/-/npm-$version.tgz" -o "$archive"
else
    echo 'usage: setup-release-npm.sh [verified npm archive]' >&2
    exit 2
fi
test "$(openssl dgst -sha512 -binary "$archive" | openssl base64 -A)" = "$integrity"
mkdir "$work/cli" "$work/bin"
tar -xzf "$archive" --no-same-owner --strip-components=1 -C "$work/cli"
ln -s "$work/cli/bin/npm-cli.js" "$work/bin/npm"
test "$("$work/bin/npm" --version)" = "$version"
echo "PASS: verified Node 26.15.1 / npm $version"
if [[ -n "${GITHUB_PATH:-}" ]]; then
    echo "$work/bin" >> "$GITHUB_PATH"
else
    echo "export PATH=\"$work/bin:\$PATH\""
fi
