---
patch: Spoof client
settings:
  - key: sync_up_client_id
    where: Settings > Everything else > Sync Up client
  - key: sync_up_redirect_uri
    where: Settings > Everything else > Sync Up client
  - key: sync_up_user_agent
    where: Settings > Everything else > Sync Up client
  - key: sync_up_imgur_client_id
    where: Settings > Everything else > Sync Up client
notes:
  sync_up_client_id: >-
    Each of these rows says whether it is reading what you typed or what the build was given, and
    offers a way back to the build's. None of the four is written into Sync's Backup file.
  sync_up_redirect_uri: >-
    Has to match the one registered with your Reddit app exactly, with no trailing slash.
  sync_up_imgur_client_id: >-
    Optional. Left alone, Sync's own ID is used, and uploads to Imgur keep failing.
---

Signs Sync in to Reddit with your own client ID, redirect URI, and user agent, in place of Sync's
revoked credentials. Nothing else works without this. See
[Getting started](#getting-started) for where to get them.

## What it changes

- **Your credentials, not Sync's.** Sync's own client ID was revoked, so the app could not
  reach Reddit at all. The three values you give are used for signing in and for every request.
- **Set while patching or in the app.** All of them can be given as patch options, or left empty
  and typed in on the phone afterwards. That helps where whatever does the patching has no
  credentials of its own.
- **Asked for where it is missing.** Where no client ID was given at all, the app asks for one
  during its own setup on a first run, before there is any question of signing in, and shows a
  notice afterwards that leads straight to the row.
- **Kept across repatching.** What the build was given is copied onto the phone the first time
  the app runs, so patching again later without naming a client ID keeps the one in use. A new
  build that names a different one takes that instead, and anything you typed in the app always
  wins.
- **Kept out of backups.** None of the four values, and no PIN, is written into Sync's Backup
  file. They are kept where a backup cannot reach them.
- **An Imgur client ID, separately.** Sync's shared Imgur ID has spent its allowance, so
  uploading a picture to Imgur fails. Your own, free to register, fixes that; see
  [Uploading pictures](#uploading-pictures).

<!-- settings -->

## Limits

- **Reddit is no longer handing out client IDs freely.** See
  [What if I don't have a client ID?](#what-if-i-dont-have-a-client-id) for the way most people
  get one, and [Resolving login problems](#resolving-login-problems) when signing in fails.
- **Nothing cosmetic can block signing in.** Where the app is not laid out the way this patch
  expects, a row's icon or the subtitle on the setup page is simply left out.
