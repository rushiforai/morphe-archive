---
patch: Fix links broken by Reddit's escaping
---

Makes links work when their address contains an underscore or other punctuation.

## What it changes

- **Links open where they should.** Reddit escapes markdown punctuation in the text it sends, so
  an address like `…/wiki/San_Ysidro_massacre` arrives as `…/wiki/San\_Ysidro\_massacre`. Sync
  built the link with the backslashes still in it, and it led nowhere. They're now taken out.

## Limits

- **Only addresses are touched.** A backslash anywhere else in a post or comment is Reddit
  escaping something the writer meant literally, such as an asterisk, and is left alone.
