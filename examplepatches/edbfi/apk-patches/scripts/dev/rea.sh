#!/bin/sh
# SPDX-License-Identifier: AGPL-3.0-or-later
# Runs rea from the main checkout's .rea/install (just setup-rea), shared by every worktree, with this repo's tool
# paths. With no arguments it starts the MCP server (as .mcp.json, .codex/config.toml and
# opencode.json do); otherwise it runs a rea CLI command, e.g. `scripts/dev/rea.sh doctor`.
set -eu
root=$(cd "$(git rev-parse --path-format=absolute --git-common-dir)/.." && pwd)
rea=$root/.rea/install
if [ ! -x "$rea/node_modules/node/bin/node" ]; then
    echo "rea is not installed: run 'just setup-rea' in $root" >&2
    exit 1
fi

# MCP clients may start this without a login shell, so find Homebrew by path.
brew_path=
selected_jdk=
for prefix in /home/linuxbrew/.linuxbrew /opt/homebrew /usr/local; do
    if [ -x "$prefix/bin/brew" ]; then
        brew_path=${brew_path:+$brew_path:}$prefix/bin
        # Ghidra and JADX need a full JDK. Keep openjdk@25 usable on hosts with only that formula.
        # The JDK home is libexec on Linux and libexec/openjdk.jdk/Contents/Home on macOS.
        if [ -z "$selected_jdk" ]; then
            for jdk in "$prefix/opt/openjdk/libexec" "$prefix/opt/openjdk@25/libexec"; do
                if [ -d "$jdk/openjdk.jdk/Contents/Home" ]; then jdk=$jdk/openjdk.jdk/Contents/Home; fi
                if [ -x "$jdk/bin/javac" ]; then
                    selected_jdk=$jdk
                    break
                fi
            done
        fi
    fi
done
[ -z "$brew_path" ] || PATH=$brew_path:$PATH
[ -z "$selected_jdk" ] || JAVA_HOME=$selected_jdk

# Prefer a Homebrew Ghidra release, which follows the supported 12.x line.
if [ -z "${GHIDRA_INSTALL_DIR-}" ]; then
    for prefix in /home/linuxbrew/.linuxbrew /opt/homebrew /usr/local; do
        dir=$prefix/opt/ghidra/libexec
        if [ -f "$dir/Ghidra/application.properties" ]; then
            GHIDRA_INSTALL_DIR=$dir
            break
        fi
    done
fi

REA_JADX_MCP_JAR=$rea/jadx-headless-mcp-0.8.0-all.jar
export PATH JAVA_HOME GHIDRA_INSTALL_DIR REA_JADX_MCP_JAR
[ $# -gt 0 ] || set -- mcp
exec "$rea/node_modules/node/bin/node" "$rea/node_modules/rea-agents/scripts/rea.mjs" "$@"
