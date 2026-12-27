# Parallel coding: worktrees

Codex best practices list this mistake: "Running live tasks on the same files without using Git worktrees". Codex docs on long work: "Run chats concurrently, but avoid letting two chats change the same files. Use worktrees to give parallel coding chats separate checkouts."
- In a chat: `/worktree` starts or continues the conversation in a new worktree.
- From a script: `codex exec --worktree "task"`.
- Fork a session into a worktree: `codex fork SESSION_ID --worktree`.
- In the Codex app: New chat, then Worktree.
- A worktree is a separate checkout. Files Git ignores (.env, local data) are not there until you copy them.
- Work that should go on while your computer sleeps goes to Codex cloud. Docs: "Each task has its own workspace and can keep working while your computer is asleep." From a script: `codex exec --cloud "task"` (Codex 0.175.0 and later).
