# MCP Client Integration & MCP Vault Server

- **MCP Client:** Streamable HTTP & SSE over TLS-verified `PatchLabHttpClient`, Keystore-backed Bearer/OAuth auth, per-server & per-tool allowlists, redacted logs (no desktop `stdio` assumption on Android).
- **MCP Vault Server & Local REST API:** Loopback-only (`127.0.0.1:27124`, OFF by default), CSPRNG 256-bit Bearer token in Android Keystore with constant-time `MessageDigest.isEqual` check, Read-Only default, rate limiting (120 req/min), token rotation, and audit trail.
- **15 Exposed Vault Tools:** `list_vaults`, `list_notes`, `search_notes`, `semantic_search`, `read_note`, `create_note`, `update_note`, `list_folders`, `list_tags`, `get_backlinks`, `get_note_metadata`, `get_daily_note`, `create_daily_note`, `append_note`, `get_vault_statistics`.
