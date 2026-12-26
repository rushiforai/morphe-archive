# Independent Sync Engine & Self-Hosted Publish

- **Interactive OAuth 2.0 PKCE Sign-In (Google Drive & OneDrive):**
  - Uses signature-independent **OAuth 2.0 Authorization Code + PKCE (`S256`)** via the Android system browser (bypassing Google's WebView OAuth block and independent of Morphe APK re-signing certificates) with an ephemeral loopback-only (`127.0.0.1`) callback server (`PatchLabOAuthManager.java`).
  - Stores `access_token` and `refresh_token` exclusively in `AndroidKeyStore` (`PatchLabKeystore`) and automatically refreshes expired tokens before sync and folder browsing.
  - **Interactive Folder Explorer & Creator:** Inside `PatchLab Settings -> Sincronización`, users can browse existing folders (`My Drive > ...` or `OneDrive Root > ...`), navigate subfolders, select any dedicated vault folder, or **create a new folder** directly in Google Drive / OneDrive.
  - **Recursive Subfolder Sync:** Preserves nested Obsidian vault folder structures (e.g., `Daily/2026-12-06.md`, `Projects/Plan.md`) on both Google Drive and OneDrive.
- **Interactive GitHub Browser Sign-In & Repo Picker:**
  - Uses **GitHub OAuth Device Flow** (`github.com/login/device` in the system browser — no `client_secret` or redirect URI needed) plus optional fine-grained PAT stored in `AndroidKeyStore`.
  - Includes an in-app **GitHub Repository Explorer & Creator** to select an existing repo or create a new private vault repository with one tap.
- **Additional Providers (with in-app Keystore credential forms):** WebDAV (`PROPFIND`/`GET`/`PUT`/`DELETE` with Basic Auth in Keystore), S3-compatible, Self-Hosted REST, Peer-to-Peer LAN.
- **Conflict Resolution:** Hash + base-content tracking with 3-way visual diff modal (`Keep Local`, `Keep Remote`, `Merge Both`) and automatic backup copies.
- **Background Policies:** Wi-Fi-only metered-network check + `<15%` battery guard + Live Activities progress notifications.
- **Self-Hosted Publish:** Static HTML, Quartz, MkDocs, and Hugo bundle export with mandatory user confirmation prompt. Never spoofs Obsidian Sync or Publish subscriptions.
