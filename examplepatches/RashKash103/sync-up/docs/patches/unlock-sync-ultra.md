---
patch: Unlock Sync Ultra
settings:
  - key: ultra_website_previews
    where: Settings > Link handling > Link styles
  - key: sync_up_website_preview_size
    where: Settings > Link handling > Link styles
  - key: ultra_default_to_logged_out
    where: Settings > Privacy > Extended privacy
notes:
  ultra_website_previews: >-
    Sync's own setting, kept for subscribers on a screen nobody can reach. Offered here so it can
    be turned on, and it stays off until it is.
  ultra_default_to_logged_out: >-
    Sync shipped this row hidden, with nothing to reveal it, while the app still read the
    setting.
  sync_up_website_preview_size: >-
    Takes effect where *Preview cards under links*, beside it, is on. The two rows keep the whole
    width with a square picture at the left and the address beside it; *Just the pictures* runs
    them together at the end of the body, each numbered to match the superscript beside its link.
defaults:
  ultra_website_previews: "Off"
compare:
  ultra_website_previews:
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/_/c006/"
    crop: [0, 0.04, 1, 0.56]
    wait: 12
  sync_up_website_preview_size:
    settings: {ultra_website_previews: true}
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/_/c006/"
    crop: [0, 0.04, 1, 0.56]
    wait: 12
---

Turns on the parts of Sync's subscription that need nothing but your phone, and takes away the
offers to buy what can no longer be had.

## What it changes

### Unlocked

- **Website previews** in a post or a comment, with the picture beside them. Sync asked its own
  proxy for that picture, which now refuses everything; the page itself is read instead, for the
  picture it names for being quoted, and each page is asked only once.
- **A switch for website previews**, *Preview cards under links*, under Settings > Link handling >
  Link styles. Sync kept it on a screen nobody could open. The row writes no default of its own,
  so upgrading changes nothing about when a preview is drawn.
- **A choice of preview shapes.** Sync's own card, a row with a large picture, a row with a small
  picture, or just the pictures side by side. Where there is no picture, the shapes draw the
  link icon Sync's card draws rather than an empty panel.
- **Missing pictures are retried.** Sync drew a crossed-out picture the first time a preview's
  picture failed. It is now asked for twice more, a few seconds apart, and where it never
  arrives the card keeps the plain link icon.
- **Painting users.** *Paint user* in a comment's menu, and the paint chip on a profile, open
  the color picker, and the color is drawn on that user's name wherever it appears. Paints are
  kept on this phone.
- **Reading text out of an image**, **following a link past Google's copy of a page**,
  **opening the app logged out**, and the joke-link bypass. Each still obeys its own setting.
- **Log out on exit** gets its switch back, under Settings > Privacy > Extended privacy. Sync
  shipped the row hidden and never revealed it, so nobody could reach it.

### Removed

- **The Sync Ultra screen** in settings, with the cloud backup section that needed it.
- **The offers to buy it**, in the account switcher and as *Get Sync Ultra* in the navigation
  drawer.

<!-- settings -->

## Limits

- **What needs Sync's servers stays off.** Copying paints and tags to Sync's servers, so they
  follow you to another device, and Sync's cloud backup of your settings both need servers that
  no longer answer. Painting and tagging on this phone are unaffected. To keep settings off the
  phone, use [Back up settings automatically](#back-up-settings-automatically) or
  [Back up settings to S3](#back-up-settings-to-s3).
- **Tagging never needed this patch.** *Tag user* was never behind the subscription. To see
  everyone you have painted or tagged, use
  [Lists of painted and tagged users](#lists-of-painted-and-tagged-users).
- **Restoring removed comments is another patch's job.** Sync Ultra's *Restore comment* button
  asked a service that now refuses it, so it stays hidden;
  [Automatically undelete Reddit content](#automatically-undelete-reddit-content) restores
  removed posts and comments as a thread opens.
- **Sync's own translating is replaced rather than unlocked**, by a patch of its own.
