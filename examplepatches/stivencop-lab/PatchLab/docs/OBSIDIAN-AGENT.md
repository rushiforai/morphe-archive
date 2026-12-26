# Obsidian Agent & Workflow Guardrails

- **Capabilities:** Search, read, create, edit, backlinks, metadata, daily notes, vault stats, and authorized MCP tool calls.
- **Security Guardrails:**
  - Vault boundary enforced by `PatchLab.sanitizePath` + `PatchLabSecurity.resolveWithinRoot` (`UT-01`, `JAVA-UT-05`).
  - Prompt-injection defense: note contents & MCP outputs wrapped in `<untrusted_data>` blocks (`UT-03`) and never allowed to alter permissions or auto-approve destructive actions.
  - Pre-edit Local Version History snapshots enable 1-click rollback.
  - Full agent audit log retained in memory and inspectable in PatchLab Settings -> Agents.
