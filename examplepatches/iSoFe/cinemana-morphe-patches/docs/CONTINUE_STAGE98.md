# Stage 98 — Continue watching controls and direct download

Baseline: Stage 97 on Cinemana 5.3.3. No player, artwork, matching, network
proxy, theme engine, native download engine or build workflow changes.

- Replace the text bullet/ellipsis with a three-circle canvas icon. It sits at
  the trailing edge of the title row. Metadata has separate season/episode and
  remaining-time fields; the 80/90% sizes intentionally use two complete lines.
  Larger sizes retain a single clean line unless width or font requires two.
  Keep all five existing card sizes, the same picture and progress bar.
- Shorten the menu action to "إزالة"/"Remove". Undo is a theme-colored floating
  notice above the actual navigation bar, with a contrasting button. Its
  seven-second expiry, account guard, removal stamp and native history remain
  separate from the card layout. Remove the notice on navigation/detach.
- Replace the Stage 97 deferred click of a details DownloadButton. Home uses
  the native q15 video info use cases with the exact dependencies already
  injected into tu1/ox4 (verified against Cinemana 5.3.3 DEX). Query the native
  authorized qualities for the selected ID only when the menu is opened.
  Dismiss/tab/account change cancels the quality UI/subscription. No details
  navigation, no auto-download, no invented qualities or URLs.
- Selecting an actual quality adds one isolated entry to the existing
  SeasonDownload scheduler. Reuse its native metadata, subtitle, permission,
  account, queue, native callback wx1.a and database protections. For this
  entry only, require the same quality resolution AND name on fresh hydration;
  refuse ambiguity, missing quality, and existing download records (including
  completed files). Do not silently downgrade. Recheck native record before
  showing choices, at scheduling and just before creating the native scope.
  If verification fails, report failure rather than navigate or issue a
  duplicate request. The existing bulk season algorithm is unchanged.
- Verification: local Java syntax and JVM policy checks, native DEX signature
  inspection and guarded script application. No Android build or real device
  download was possible in this environment. Build in the usual CI, then test:
  five card sizes and Arabic/English; theme colors; cancel quality selector,
  real episode/movie quality, exact file and subtitle, downloads queue,
  already completed/queued/cancelling, failed fetch, tab/account changes,
  remove+undo and expiry, native history/normal player/normal and season
  downloads. Native requests only go to existing app services; no paid
  provider, Cloudflare/D1 change, or additional TMDb requests.
