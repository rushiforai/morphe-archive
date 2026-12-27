# Shared by install, restore and backup. Retain existing Git helpers, SSH
# and askpass. Limit additional helpers to the project's HTTPS origin.
export GIT_TERMINAL_PROMPT=0
harness_bin="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
export VOGELKOP_SANDBOX VOGELKOP_HELPER
VOGELKOP_SANDBOX="$(cd -- "$SANDBOX" && pwd -P)"
VOGELKOP_HELPER="$harness_bin/credential.sh"
if [[ -n ${VOGELKOP_TOKEN:-} ]]; then
  export VOGELKOP_TOKEN
  VOGELKOP_TOKEN="$(realpath -- "$VOGELKOP_TOKEN")"
fi
hgit() {
  local key suffix
  local -a opts=()
  for suffix in .git ""; do
    key="credential.https://github.com/maniesh-NR/Vogelkop-MorphePatches${suffix}.helper"
    if command -v gh >/dev/null; then
      opts+=(-c "$key=!gh auth git-credential")
    fi
    opts+=(-c "$key=!\"\$VOGELKOP_HELPER\"")
  done
  git "${opts[@]}" "$@"
}
