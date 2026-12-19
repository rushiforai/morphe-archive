# Stage 70 — free shared TMDb cache (Stage 70b)
This Worker accepts only Cinemana's artwork/identity lookup routes. It stores
small projected metadata and validated fast-path identities, never video,
images, account IDs, user lists or playback information. Images remain on the
TMDb CDN. Its API token exists only on the Worker; do not put tokens in source,
issue payloads, or public GitHub Actions logs.

## Once-only setup (owner required)
1. Review and accept TMDb's API terms for the noncommercial application,
   including attribution, shared caching and permitted retention. Obtain a
   personal TMDb **API Read Access Token**, not a web login password.
2. In a Cloudflare **Workers Free** account (do not turn on Workers Paid), enable
   workers.dev and create a free D1 database named `cinemana-tmdb-cache`. Copy
   its UUID. No domain purchase or device server is needed.
3. Create a scoped Cloudflare API token for this account only, with the minimum
   permissions to create/deploy Workers and initialize the selected D1 database.
   In the GitHub repository create environment `tmdb-cache` with secrets
   CLOUDFLARE_ACCOUNT_ID, CLOUDFLARE_API_TOKEN and TMDB_TOKEN, plus variable
   D1_DATABASE_ID. Never paste these into chat or commit them.
4. Once Free setup is complete, "Deploy free TMDb cache" now runs on main
   pushes changing server files (excluding Markdown) or this deployment
   workflow. For initial setup/recovery, manual dispatch is still available
   and requires the Free confirmation. Both modes run fixtures, initialize
   the existing D1 schema, deploy the same Worker and set its runtime secret.
   No Android-only update or release metadata push deploys the server.
   The workflow uses standard GitHub-hosted runners (public repository);
   no Termux server or new paid resources. Keep the Cloudflare account Free.
   Existing GitHub environment protection rules still apply.
5. Copy only the public https://…workers.dev URL from the job. Check /health
   and a known bundle on the deployed endpoint. Do not enable the Android
   endpoint until those tests pass and the native fallback has been checked.
   Stage 70b activation script verifies live artwork and sets TmdbRemote70.ENDPOINT,
   removing the old embedded TMDb key. Revoke/rotate that previously published key only
   after the owner confirms the migration and old builds' impact.

## Bounded operation
Cloudflare Free current hard quotas: 100k Worker requests/day, 5M D1 rows read,
100k written/day, 500 MB per D1 database. Internal upstream cap 5,000/day and
240/minute (UTC windows); D1 errors fail closed on upstream misses, cached hits
remain usable where possible. Quotas are account-wide; public traffic can still
exhaust them. No paid upgrades, paid domains, image proxy or scheduled origin
prefetch. Six-hour cleanup of expired metadata and old budget counters.
Short-lived edge responses for canonical lookups; persistent D1 keys include
exact validated route or complete identity evidence. Coalescing is per Worker
isolate, not guaranteed across regions. Ambiguous or non-fast-path identities
fall back to the existing Stage44 Java resolver using allowlisted lookup data.
No persistent negative results for identity matching. Cache TTL: identity 30d,
details 12h, season/aliases 3h, search/find 10min. Live endpoint preflight is required before activation; sustained
Cloudflare/TMDb/device latency remains unverified. Free limits and licensing may change.
When enabled, server failure falls back to the device's bounded caches and
native Cinemana artwork/text, never touches playback/download engine.
