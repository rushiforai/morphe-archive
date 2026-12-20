# Stage 94 — player control and episode-layer recovery

Verified original 5.3.3 and patched v1.54.2: q10.D is **inner episodes
hidden**, initially true. B() sets true, moves the panel below the root, and
hides the overlay; j() sets false on its opening branch, anchors its bottom,
and shows the overlay. The blank-video single-tap handler calls B() when D is
false. Stage92 had these meanings reversed and captured native alpha/enabled
after native state changes, leaving controls hidden when the list closed.

Stage94 removes that observer entirely and syncs after the native overlay
updates, as well as native attachment. Correct child order by moving the native
overlay and episode panel to the end of the existing root's drawing order
(no binding tags, view IDs, constraints or parents are changed by the reorder).
While D is false only, the independent presentation gate moves the controls
outside the screen and removes them from accessibility; panel translation Z
places it above the native elevated skip button. No native alpha, visibility,
enablement, listeners, or playback state is overwritten. Native state changes
such as intro expiry, episode availability, play/pause, preference-disabled
buttons and animation progress continue while gated. Restore only the gate's
own translation/accessibility on close or detach. Blank panel taps are consumed
by the panel while child list gestures and outside taps keep their native path.

Fast-forward and rewind button views are GONE in the resource but retain their
native types and IDs for binding. Native FastForwardRewindButton updates alpha
and enablement, not visibility. Previous/next are constrained nearer play/pause;
native episode availability remains authoritative. Seek gestures, interval,
HUD and animation callbacks are unchanged. Shorten the modern subtitle menu's
font-size label without touching the native raw title or callback.

No changes to download, cache, theme, signing, server, release or Gradle CI.
Local verification uses actual APK bytecode/layout inspection, Java parsing and
a simulated view/state lifecycle. Not a full Android or device runtime test.
Test repeated open/close by outside tap, season and episode selection, skip
expiry while open, paused/playing, movies, first/last episode, rotation, lock,
subtitle enabled/disabled, and double-tap seek.
