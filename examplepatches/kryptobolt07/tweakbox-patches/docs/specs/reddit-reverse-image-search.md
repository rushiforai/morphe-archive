# Reddit — Reverse Image Search

- **Status:** `brief`
- **Updated:** `2026-12-09`
- **App:** `com.reddit.frontpage`
- **Summary:** Quick-win media-menu action opening image posts and gallery slides in Google Lens, Bing, Yandex, or TinEye via Custom Tab.
- **Reference:** Reddit Tweaks P4 Reverse image search
- **Patch(es):** not started
- **Compatibility:** not pinned yet

## Brief

- **First slice (quick win, `T-011`):** "Search image" entry in the media menu on image posts and gallery slides opening a 4-engine chooser (Google Lens, Bing, Yandex, TinEye) in a Custom Tab. Sends nothing until an engine is picked.
- **URL shapes (URL-encoded HTTPS image URL, query stripped, prefer `i.redd.it` original):**
  - `lens.google.com/uploadbyurl?url=`
  - `bing.com/images/search?view=detailv2&iss=sbi&form=SBIVSP&sbisrc=UrlPaste&q=imgurl:`
  - `yandex.com/images/search?rpt=imageview&url=`
  - `tineye.com/search?url=`
- **Later:** Optional engines (SauceNAO, trace.moe, Copyseeker, ascii2d, IQDB, ImgOps, FotoForensics) with per-engine toggles.
- **App & Morphe:** Neither has it.
- **Open:** Confirm the media-menu hook (post overflow menu vs full-screen viewer menu).
