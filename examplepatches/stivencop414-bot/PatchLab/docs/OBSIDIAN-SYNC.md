# Independent Sync Engine & Self-Hosted Publish

- **Providers:** Google Drive (API v3, explicit folder ID — never defaults to project backup folder), OneDrive (Microsoft Graph), WebDAV (`PROPFIND`/`GET`/`PUT`/`DELETE`), GitHub Vault Sync (Contents/Git Tree API), S3-compatible, Self-Hosted REST, Peer-to-Peer LAN.
- **Conflict Resolution:** Hash + base-content tracking with 3-way visual diff modal (`Keep Local`, `Keep Remote`, `Merge Both`) and automatic backup copies.
- **Background Policies:** Wi-Fi-only metered-network check + `<15%` battery guard + Live Activities progress notifications.
- **Self-Hosted Publish:** Static HTML, Quartz, MkDocs, and Hugo bundle export with mandatory user confirmation prompt. Never spoofs Obsidian Sync or Publish subscriptions.
