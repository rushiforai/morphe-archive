---
patch: Repair a gallery Reddit says has failed
---

Opens a gallery that would otherwise sit on a spinner for good. Reddit sometimes sends a gallery with
every picture marked as failed and no address, although the pictures are still there; this
finds them.

## What it changes

- **The missing pictures are found on `i.redd.it`.** Each one Reddit left blank is asked for
  there, trying the format that answered last first, and filled in as Reddit should have sent it.
- **A gallery with nothing wrong is untouched.** Nothing extra is asked for, so it is no slower.
- **The search is kept short.** Three seconds a picture and ten for the whole gallery, and it
  gives up once two pictures turn out to be really gone, since you are waiting while it looks.

## Limits

- **Where no picture can be found**, Sync gets exactly what Reddit sent and shows what it would
  have shown before.
- Credit for finding the cause goes to the
  [rif patches](https://github.com/MojiRS/revanced-rif-patches), where it was fixed first.
