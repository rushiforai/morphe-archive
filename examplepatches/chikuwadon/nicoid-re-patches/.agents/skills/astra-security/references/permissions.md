# Permission profiles

## 3. Keep secrets away from the agent (opt-in)

From "Inside the Codex sandbox":

```toml
# Use the dev profile by default.
default_permissions = "dev"

[permissions.dev]
# This is displayed when /permissions is run in the Codex CLI.
description = "Development with extra read-only protections."

# A profile can be derived from an existing profile.
# Profiles starting with ":" are provided by Codex.
extends = ":workspace"

[permissions.dev.filesystem]
"~/build-cache" = "write"

[permissions.dev.filesystem.":workspace_roots"]
".devcontainer" = "read"
".vscode" = "read"
"**/*.env" = "deny"
"secrets" = "deny"
```

- Same post: "Filesystem entries can grant read-only access (read), grant read and write access (write), or block access entirely (deny)."
- Put it in `~/.codex/config.toml`. To keep your current default, leave out the `default_permissions` line and pick the profile with `/permissions` when you need it.

## 4. Sandbox local MCP servers

"For a stdio MCP server configured in config.toml, the Codex harness does not attempt to sandbox the command used to start the server. Codex cannot reliably infer which files or network services that server needs, so applying a default sandbox profile could break an otherwise valid configuration."
"To lock it down, we can define a permission profile named memory-mcp and then wrap the original npx command with codex sandbox --permission-profile memory-mcp to limit where the server can write and to prevent it from accessing the network:" First create `~/mcp-data` and cache the pinned npm package once, because the server then starts offline. Their example, with args on one line:

```toml
[permissions.memory-mcp.filesystem]
# Allow broad reads for Node.js/npm dependencies and configuration.
":root" = "read"
"~/.npm" = "write"
"~/mcp-data" = "write"

[permissions.memory-mcp.network]
enabled = false

[mcp_servers.memory]
command = "codex"
args = ["sandbox", "--permission-profile", "memory-mcp", "--", "npx", "--offline", "@modelcontextprotocol/server-memory@1.0.0"]

[mcp_servers.memory.env]
MEMORY_FILE_PATH = "~/mcp-data/memory.jsonl"
```

Do the same for each local MCP server: one profile, only the folders it needs, network off unless it needs the network. `-P` is the short form of `--permission-profile`.
