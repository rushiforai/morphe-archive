# Keep intent actions unchanged in Phase 1

**Superseded** by [ADR 0007](0007-service-discovery.md) for the ten service actions Morphe needs.

About 300 `com.google…` and `org.microg…` intent actions stay as they are. In the pinned input, 33 filters on
`activity` or `activity-alias` components combine `android.intent.category.DEFAULT` with such an action.
Grouped by the containing component's `android:exported` attribute, 22 filters have `true`, seven have `false`
and four have no explicit value. Renaming actions is client discovery work:
Morphe's `GmsCoreSupportPatch.kt` at v2.6.0 lists 219 distinct `com.google` actions for exact string replacement.
That list does not tell us which actions a particular client uses. A manifest-only rename can leave DEX callers
using the original names. Phase 1 tests installation and coexistence only, so it preserves actions and measures the
interference instead: the owner captures resolver sets before and after installation (G4, G6) and stops on a
displaced default, a new chooser for a stock route, or the patched UI opening.

## Consequences

- An implicit activity intent without a package can now have two resolvers on the test device.
- Later client support needs coordinated action remapping and functional isolation, decided in a later phase.
