# Stage 95 — scope details chrome to the visible tab

Reproduction: leave an open film or series details page in Home or Categories,
select Search/Account/another tab, scroll, and the old header sweep hides
unrelated views entering the top 100dp. Returning to the work and popping it
restores them. The existing DetailsBars watcher counted attachments, not
visibility, and mutated arbitrary text/images across the entire window.

In the original 5.3.3 and patched v1.54.2 APK, hx2.q0 hides the previous root
fragment, finds/adds a new one by String.valueOf(menu ID), shows it and sets
it as primary navigation. FragmentContainerView uses fragment_container_view_tag
to associate its children with Fragment. Fragment.getTag and
NavigationBarView.getSelectedItemId are available. The four root layouts
include main_toolbar alongside their own fragment container. Search additionally
has search_app_bar_layout.

The watcher now checks attachment, tablet landscape, ancestor visibility, window
visibility and the actual selected native menu ID vs the owning root fragment's
numeric tag. Only exact native main_app_bar and search_app_bar_layout within that
tab can be hidden, never arbitrary text/image views or other tabs. The page's own
toolbar and flat header behavior are retained. A lightweight global-layout
listener detects reactivation; inactive retained pages run no pre-draw listener
or subtree scan. The active guard only rechecks ownership and already-tracked
bars. One active owner per window restores its changes on tab switch, detach,
orientation change or failure; native GONE is not resurrected. No timers,
network calls, player, downloads, theme, cache, resource or CI changes.

Local JVM simulation passed 40 switching cycles, selected-tab transition before
ancestor hide, two retained details pages, restoration, native GONE, portrait,
background, detach/reattach, no unrelated mutations and no duplicate observers.
This is not an Android device test. Verify on tablet using the user's exact
reproduction from Home and Categories, including scrolling Account and Search,
returning to the retained work, navigating back, and opening another work.
