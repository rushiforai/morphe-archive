# Changelog

## 1.2.0

- **Raise uploaded image quality** is now build-independent. It no longer anchors on the R8 names
  `Lspe;` / `Lu79;`, which change every release; it finds the image request by constructor *shape*
  `(X, Uri, I, Y)` and derives the JPEG encoder from that same type. It also refuses to patch when
  no call site passes 512/1080 into the int slot, so a shape-alike constructor elsewhere in the app
  cannot be mangled.
- **Hide Computer mode chip** anchors on structure too: the one method that both calls a chip
  renderer and reads the chip flag. No obfuscated name is hard-coded in either patch.

## 1.1.0

- Add **Hide Computer mode chip** for Perplexity (`ai.perplexity.app.android`).
  Removes the Computer button from the search input bar; the remaining mode chips and the model
  picker reflow into its place, so the bar keeps its original height and spacing. Computer stays
  reachable from its own tab.

## 1.0.0

- Add **Raise uploaded image quality** for Perplexity (`ai.perplexity.app.android`).
  Uploads keep their full resolution - the client's 1080 px project cap, 512 px project-file cap
  and 1024 px voice cap all become 8192 px - and are compressed at JPEG quality 100 instead of
  80/85.
