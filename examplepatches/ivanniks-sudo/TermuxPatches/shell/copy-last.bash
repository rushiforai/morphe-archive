# Termux Patches — shell integration for COPY_LAST. Source from Bash only.
# ivanniks-sudo / ChatGPT. Uses OSC 133 (C=start, D=end).
[[ $- == *i* ]] || return 0
[[ -z ${__termux_copy_last_loaded-} ]] || return 0
__termux_copy_last_loaded=1

# PS0 is emitted after the entire command is parsed, just before execution.
PS0="${PS0-}"$'\e]133;C\a'

# Preserve the exit status for pre-existing prompt hooks. Emit the end marker
# before those hooks draw anything; no changes to PS1 or command execution.
__termux_copy_last_prompt() {
    local rc=$?
    printf '\033]133;D;%d\007' "$rc"
    return "$rc"
}
if [[ $(declare -p PROMPT_COMMAND 2>/dev/null) == "declare -a"* ]]; then
    PROMPT_COMMAND=(__termux_copy_last_prompt "${PROMPT_COMMAND[@]}")
elif [[ -n ${PROMPT_COMMAND-} ]]; then
    PROMPT_COMMAND=(__termux_copy_last_prompt "$PROMPT_COMMAND")
else
    PROMPT_COMMAND=(__termux_copy_last_prompt)
fi
