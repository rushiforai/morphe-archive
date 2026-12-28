# v2.6.5-dev.10 — residual quality and performance audit

Baseline: v2.6.5-dev.9, accepted by the user on physical device. This is a private development candidate; no formal release or public MPP publication.

## Changes

- PlayerIcons: cache 23 fixed coordinate arrays in an immutable-by-convention static table, reuse an owner-local gear segment buffer and an existing scratch line Path. Preserve drawing coordinates, transformation, paint order and interaction logic.
- Cache fixed normalized Paths per owner in VideoExtras heart, VideoDetails like and Revision196 back icons; reuse an owner-local Path in ModernShorts.
- Require a non-null matching window token in DrawerGlassD4 before the existing root/visibility checks. Avoid borrowing glass state across detached or unrelated windows.
- Adopt the existing ExpressiveControl264 checkbox factory in creator and series pages (four controls). Preserve preferences, checked state, labels, listeners and color handling. The existing isolated MaterialCheckBox bridge and fallback behavior remain in place.
- No playback callback, stock resource, dependency declaration or Patcher internal API changes.

## Verification

- Canonical reconstruction: byte-identical MPP; SHA-256 `737c2118d616327f94638e9d4c936de37791e60e33ce2bcec608aaa06f54443b`, 11,444,831 bytes (+557 from dev.9).
- Stock nicoid 6.49 APK SHA-256 `17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce`.
- Actual application to stock APK and fixture using Patcher 2.5.0, 2.8.2, 2.9.0, 2.9.1, 2.9.2-dev.3: all pass.
- Applied output: 21,251 definitions, 2,866 non-DEX entries unchanged; only the nine intended class implementations differ. 3,814 mutable definitions retained; stable helper (3,104 classes) unchanged.
- Patcher 2.9.0/2.9.1/2.9.2-dev.3 host APK: 16,003,020 bytes (+556); raw DEX 28,104,704 bytes (+1,136); SHA-256 `32deadead97a85b1b23526c4ca047ef8e945183be1cd29de416738d02a0639de`.
- Patcher 2.5.0/2.8.2 host APK: 15,428,161 bytes (+524); SHA-256 `a5a97a138747347292398e9321d7f81e1a5aab4c1b3c60797c65fd700ab55715`.
- Emitted DEX assertions, actual Material checkbox reflection/callers, dev.5–9 regression checks, canary, diagnostics, metrics, CI summary and Maven audit tool tests pass. The common checkbox factory's reflection is verified; this does not constitute physical rendering or accessibility testing.
- Legacy asset checks: 1,062 PNGs and 28 glyph families; root MPP CRC/DEX checks pass, root DEX 038 and 43 types; no JUnit in delivery.
- Host canonical reference compression 54.856 s, cached 6.021 s. These are host reconstruction measurements, not Android patch duration or application frame-time measurements.

## Dependency disposition

Re-audited the actual CI-resolved dev.9 Maven graph, 186 coordinates (50 direct, 136 indirect). All audit rows match the previous registry snapshot. 97 match candidates, 80 require owner/ABI compatibility evidence before an upgrade, 4 are non-upgrade/lower or legacy-series candidates, 5 lack metadata. See dependency-disposition.csv for every non-match. Fresh Maven audit CSV SHA-256: `5d138156fad3bd093c2409726ae243c2567026a5b7e2e447ca7065651851abf4`. The npm declarations remain unchanged from the same-day dev.5 audit. No unconditional overrides or downgrades.

## Remaining validation boundary

The geometry allocation reduction is a code-level optimization; the MPP/APK increased slightly and no physical frame-time, launch-time, memory, or battery gain is claimed. Full official Material 3 Expressive component coverage is not claimed; the existing visual/motion fallbacks and compatibility boundary remain. Check player icons, creator/series checkbox state persistence and drawer glass on device, including motion-disabled behavior. The rare video loading error has not been newly reproduced. Upstream-dependent dependency holds are documented, not described as updated. Final release still requires physical acceptance and mandatory CI; no main or formal release change.
