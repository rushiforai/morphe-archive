# Third-party notices

This project ships vector artwork whose licences are reproduced below. The artwork is
converted to Android `VectorDrawable` XML: SVG `path d` values are copied verbatim, and
`rect`/`circle`/`line` elements are converted to equivalent path data. No path data was
invented.

## Lucide

- Source package: `lucide-static` **1.89.0**, from the npm registry
  <https://registry.npmjs.org/lucide-static/-/lucide-static-1.89.0.tgz>
  (sha1 `dfd9e9248dcc34f408dfb6cbb0d3b4e2e9b1c284`).
- Upstream: <https://github.com/lucide-icons/lucide> — <https://lucide.dev>.
- Generated files: every `app/src/main/res/drawable/ic_*.xml` named in
  `GlyphTable.kt`, plus their `avd_*.xml` companions. Each file carries a one-line
  provenance comment.
- Icons used: clipboard-paste, chevrons-down, joystick, undo-2, history, whole-word,
  brush, message-square-text, arrow-left, arrow-right, arrow-left-right, rotate-ccw,
  grip-vertical, scissors, copy, square-dashed, x, list, heart, heart-off, arrow-up-down,
  search, trash-2, pin, pin-off, ellipsis-vertical, keyboard, palette, move-vertical,
  scaling, vibrate, sliders-horizontal, wrap-text, image, camera, smartphone, gauge.

### ISC licence

```
ISC License

Copyright (c) 2026 Lucide Icons and Contributors

Permission to use, copy, modify, and/or distribute this software for any
purpose with or without fee is hereby granted, provided that the above
copyright notice and this permission notice appear in all copies.

THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHOR DISCLAIMS ALL WARRANTIES
WITH REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF
MERCHANTABILITY AND FITNESS. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR
ANY SPECIAL, DIRECT, INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES
WHATSOEVER RESULTING FROM LOSS OF USE, DATA OR PROFITS, WHETHER IN AN
ACTION OF CONTRACT, NEGLIGENCE OR OTHER TORTIOUS ACTION, ARISING OUT OF
OR IN CONNECTION WITH THE USE OR PERFORMANCE OF THIS SOFTWARE.
```

### Feather-derived icons (MIT)

Lucide states that these icons are derived from the Feather project, which is MIT
licensed: chevrons-down, search, smartphone, trash-2, x (among others in the upstream
list).

```
The MIT License (MIT)

Copyright (c) 2013-present Cole Bemis

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## Gboard+ launcher icon

`patches/src/main/resources/gbp_icons/gbp_ic_launcher.png` is the Gboard+ project's own
launcher monochrome layer (`app/src/main/res/mipmap-xxxhdpi/ic_launcher_monochrome.png` from
the Gboard+ module), copied unchanged for the settings entry. The glyph is derived from the
Gboard mark; it is the project's own asset and is used for personal, non-commercial purposes.
It is the project's own asset, used for this project. It contains no third-party code; no new
third-party licence is introduced.

## lucide-animated (motion reference)

- <https://github.com/pqoqubbw/icons> — MIT licence, Copyright (c) 2024-2026 pqoqubbw.
- Only motion ideas were referenced (copy offset, trash lid, heart pulse, search nudge,
  chevron slide, undo rotate). No source file, JSON file or code from that project was
  copied. The Android `AnimatedVectorDrawable` transforms here are original XML built on
  the Lucide static paths.

```
MIT License

Copyright (c) 2024-2026 pqoqubbw

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
