# Security Policy

## Threat Model & Configuration Safety

- **No hardcoded endpoints or credentials:** Prebuilt release `.mpp` bundles and the browser extension ship with blank `Sync URL` and `Authorization` defaults. Network requests are never made until you configure a URL.
- **Always use HTTPS** when exposing a sync server outside `localhost` or a private VPN/Tailscale network, so your `Authorization` header is encrypted in transit.
- **Prefer a dedicated random bearer token** (e.g., 32+ random bytes) or a scoped WebDAV app password rather than a reused account password.
- **Account privacy on the wire:** The Android extension strips Android's internal account identifier before uploading (`"account": "*"`) and rebinds incoming snapshots to the currently signed-in non-incognito account locally.

## Reporting a Vulnerability

Please open a private security advisory on GitHub or report the issue directly to the repository maintainer without posting live tokens or private server URLs publicly.
