# Zalo chat glass: composer lifecycle

The strip renderer previously set editor padding, forced the cursor visible,
and disabled scroller overscroll at installation. Hiding the strips did not
restore those values. The source-only follow-up applies editor geometry
only when the composer strip can be drawn, leaves cursor visibility to the
host, and releases editor padding and overscroll on disable, unavailable
composer geometry, or detach.

The renderer tracks the values read back from Android after its padding
write. A host update to either horizontal side becomes the next baseline
while the other side keeps its original baseline; vertical values are not
owned. Restore also distinguishes original absolute padding from relative
padding. Test cases cover repeat apply/restore and host updates; they were
added but not executed in this source-only pass.

The action bar now leases only compact widths and the trailing alignment
offset. It preserves host margins, microphone icon layout, and pre-existing
translations. Switching the trailing button releases the previous offset;
replacement layout parameters and animations are not overwritten during
restore. Source-level regression cases cover button switches, repeated
alignment and host rebinding; no test execution in this pass.

The chat header restores colors, title shadows and owned icon filters when
glass stops, the header hides, or dark theme takes over. A newer host value
is retained. Custom icon drawables are left alone unless the action owns
the drawable callback and the framework drawable supports filter read-back.
The avatar and middle title container remain outside the icon tint walk.
Regression coverage was written, not run.

The status bar now has one owner per activity window. The chat, search,
and navigation paths share the status-bar toggle and no longer write the
appearance bit through a second ungated search call. Disable restores
properties that still match the glass writes. A stale detach cannot undo
a new owner, and intervening host colors or unrelated flags are retained.
Robolectric regression cases were added and not run. The separate search
header controls, dock and context menu still need verification on the
26.12.02 ARM64 input. No target or release change.
