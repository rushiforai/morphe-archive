# Stage 93 — free Gradle cache
CI caches Gradle dependencies and wrapper through the basic GitHub Actions
cache provider. Before publication, configuration is retried online up to
three times. If unavailable, CI verifies a full offline Android build and
patch-list generation using the restored cache before enabling offline Gradle
wrapper mode. Publishing is not retried. No Android changes, version changes,
external mirror, additional repository or secret. Cache misses, evictions,
GitHub outages, uncached dependencies and source errors can still fail a build.
First successful build seeds the cache. Keep GitHub Actions within free quotas.
