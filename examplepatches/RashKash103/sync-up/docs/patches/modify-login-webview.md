---
patch: Modify login WebView
---

Adjusts the page Sync shows for signing in to Reddit, so that signing in completes.

## What it changes

- **Reddit sees an ordinary mobile browser.** The sign-in and authorize pages are loaded
  introducing themselves as a current mobile Chrome, which Reddit's sign-in page expects.
- **JavaScript is on** for those two pages, which Reddit's sign-in needs.
- **The cookie banner is dismissed.** Reddit's data-protection banner is closed for you as the
  page loads, since it can keep the fields from being reached.
- **Every other page is untouched.** Only Reddit's sign-in and authorize pages are changed.

## Limits

- **Some sign-in problems are Reddit's.** If the fields still cannot be selected, turning the
  phone to landscape shows the banner so it can be closed. See
  [Resolving login problems](#resolving-login-problems) for that and other cases.
