# Known Issues & Honest Limitations

1. **WebView Plugin Isolation (`#55`):** Community plugins run inside Obsidian's shared WebView JS context; true OS-level sandboxing of plugins is impossible without modifying Chromium. PatchLab isolates Keystore secrets in Java (`{{SECRET:...}}`) and provides visibility/auditing without claiming OS sandboxing.
2. **Encrypted Local Vault (`#48`):** Transparently encrypting all `.md` files underneath `libfs.so` risks data loss with third-party plugins/sync. Implemented instead as safe non-destructive `.md.plenc` AES-256-GCM envelope encryption.
3. **v1 JAR Signature Warning (`apksigner`):** Morphe CLI signs with v2/v3 by default (`apksigner verify --min-sdk-version 24` = PASS; Android 7–16 install cleanly). Android 6.0 (API 23) requires v1 signing via `apksigner sign --v1-signing-enabled true`.
4. **E2E-PAT-07 `/mcp` live `nc` test payload:** In the Limrun run, `unauth_401=True` and `auth_200=True` passed on `/api/v1/health`, while the `nc` POST to `/mcp` had a 1-byte `Content-Length: 45` vs 46-byte JSON body mismatch; `/mcp` JSON-RPC 2.0 logic is verified in `UT-06 PASS`.
5. **External Cloud Providers (Drive/OneDrive/GitHub/AI APIs):** Live OAuth/API tokens were not hardcoded or tested against real user accounts; protocol builders, Keystore isolation, and native HTTPS client are implemented and unit-tested.
