# Zalo 26.12.02 — search-tab rendering versus contact results

The V3 glass renderer had a fixed array of two decorations, but hid the
stock selection indicator and forced the entire tab strip to the glass
height. Additional native tabs had no glass decoration, and the native
selection cue was absent even where the glass renderer could not draw.
The new renderer matches the current native tab count, leaves the native
indicator and tab height in place, and does not replace tab controls or
listeners. Search Back/QR tinting now restores tracked state instead of
leaving reflective side effects on the host button.

This change applies to presentation only. It does not add or filter
contacts, alter the active query, or weaken the hidden-chat filter.
The report of typed search returning only messages still needs a stock
versus patched comparison using an unlocked contact and the same query.
Authoring a multi-tab regression fixture does not prove that result
retrieval works, and the fixture has not been run in this source-only batch.
