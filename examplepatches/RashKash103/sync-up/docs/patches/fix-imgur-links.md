---
patch: Fix Imgur links
---

Resolves Imgur links in the app, where Sync sent them through a proxy of its own that no longer
exists.

## What it changes

- **Answered in the app.** The requests Sync made to its proxy are answered inside Sync instead,
  so Imgur pictures and albums open again.
- **Albums read from their own page.** An album that still exists is read from Imgur's page for
  it.
- **Gone albums looked for in the archive.** An album that has been taken down is looked for in
  the Wayback Machine.

## Limits

- **Only some lost albums can be recovered:** those captured while Imgur still wrote the list of
  pictures into the page.
