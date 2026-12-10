# Locket Gold ring & badge

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

1. **Gold avatar ring (`ForceGoldAvatarRing`):**
   - Structurally locates `AvatarV2`'s `getDynamicStyles` (`OUTER_CIRCLE_SIZE_VARIANTS`, `withBorderInGold`, `DEFAULT_BORDER_COLOR`, `YELLOW`).
   - Inserts a runtime check on `RNFBConfigModule.getConstants()["withBorderInGold"]` immediately before the `withBorderInGold ? Colors.YELLOW : DEFAULT_BORDER_COLOR` branch while preserving explicit `borderCustomColor` overrides (e.g. custom streak/group rings).
2. **Self-only Gold heart badge (`ForceSelfGoldBadge`):**
   - Structurally locates `CurrentUserProvider`'s `useMemo` factory (`currentUser`, `mutateUser`, `updateCurrentUser`).
   - When `gold_badge_enabled` is ON, shallow-clones `currentUser` via `Object.assign({}, currentUser)` and sets `badge = "locket_gold"` on the clone before returning the context object.
   - Because `doesUserHaveGoldBadge` stays untouched, only the signed-in user's own Lockets & profile display `ic_gold_heart` while friends keep their actual badge state.
3. **In-app Settings toggles:**
   - Exposes two independent switches (**Gold avatar ring** — default ON, and **Gold heart badge** — default OFF) inside **Akira Patches** (`Restart` required to apply).
   - Purely client-side visual effect; patch is enabled by default in Morphe (`default: true`).
