# Edge cases

## AGENTS.md is near the size limit

6. Check the file size. Codex reads 32 KiB by default (`project_doc_max_bytes`). If the file is near that, shorten older lines or move task-specific detail to a linked markdown file.

## Rules that must never break

If one line in AGENTS.md is not enough (the same costly mistake keeps coming back), enforce it with a hook. Codex 0.173.0: "A failed `PreToolUse` check then prevents the tool from running."
