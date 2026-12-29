# Monet any-version card and catalog patches

Two optional siblings of the regular Monet patches, without a version restriction:

- **Monet - Unlimited displayed cards (Experimental, any version)**
- **Monet - Individual Nuvio catalog rows (Experimental, any version)**

Both accept any `com.klevico.monet` APK, but that does not mean they work on every one. They search the
APK for the code they need. If a contract is missing, ambiguous or already patched, they stop with
`Unsupported Monet layout: <contract>` before any method is changed. Use the regular patch for a listed
version, and select only one variant of each. A regular patch and its sibling refuse each other in
either order. Cards and catalog rows can be combined freely, regular or experimental, in either order.

## How a version is handled

| Monet | Displayed cards | Catalog rows |
| --- | --- | --- |
| 1.1.10 and later layouts like it | structural | structural |
| 1.1.2 | reviewed exact contract | structural |
| 1.1.1, 1.1.0, 1.0.97 | reviewed exact contract | reviewed exact contract |

The version name is never read. An exact contract is chosen only when one complete reviewed layout
validates; otherwise the structural matcher runs. The matcher also resolves the 1.1.1 catalog code, but
the reviewed edits are used there so that the regular 1.1.1 cards patch still recognises the header.

**Not version-free:** the old -/+ number picker (1.1.2 and earlier) and the 1.1.0/1.0.97 catalog code.
The picker hooks draw extra Compose buttons through many native names and fixed registers, and 1.0.97
rows have no native channel field. A changed build of those older families is refused.

## Structural contracts

`MonetBytecode` holds the shared parts: class index, reaching definitions through copies and exception
edges, register liveness, and a `Plan` of edits. Matchers only read. `Plan.commit` finds every target
before the first change.

Cards (`MonetDisplayedCardsAny`):

- clamp: a static `int f(int)` that returns `coerceIn(4, 20)`; `coerceIn` is known by its error text
- preset schema: the one factory called with the three `*_card_limit` keys, and its minimum/maximum parameters
- options: `(4..20).toList()` passed to a selector that uses `List.indexOf`, plus the boxed current value
- label: only the branch of the merged lambda chosen by its constructor constant, printing its own value
- the row filter must only compare the limit, never add to it or allocate with it

Catalog rows (`MonetCatalogChannelsAny`):

- models: generated `toString()` labels (`CustomRow(id=`, `mediaSource=`, `onSetCustomRowPackages=`, `MediaPreviewState(`)
- reducer: row app getter, native channel filter, item app comparison, item loop, hidden merge, both source lists.
  Any other use of the row app is refused.
- filter, preview program reader/converter/grouping: framework signatures, provider strings and field use
- recommendations flow: followed from the state constructor to the slot of the combined Flow array
- picker: the generic picker whose callback stores the row's mode and channel; arguments are found by type and role
- header: the text resource chosen from the row's mode when no channel is named

The resolved names go to the extension through `NativeLayout.bindings` (`key=a.type#member;`), empty for
regular patches. The patch also adds `contentPickerNative`, a caller with the native picker's own
parameters, which hands them to `contentPickerAny`.

## Verification (2026-12-26)

```powershell
.\gradlew.bat :patches:verifyMonetAnyVersion :patches:verifyMonetAnyVersionBundle --offline
```

| Monet | Input | Result |
| --- | --- | --- |
| 1.1.10 | original APK | cards: 4 targets, identical instructions; catalog: 10 targets, identical except the picker entry |
| 1.1.2 | original APK | catalog: 10 targets, 37 names equal; differences below |
| 1.1.1 | DEX rebuilt from two retained patched outputs | same as 1.1.2, plus the label position |
| 1.0.97 | DEX rebuilt from a retained patched APK | exact contracts selected; structural matchers refuse it |
| 1.1.0 | none in the workspace | **not verified** |

Accepted differences from the reviewed catalog edits:

- picker: `contentPickerNative` instead of the per-version callback, same registers
- 1.1.2/1.1.1 reducer: `hidden1110` and `rowItems1110` replace equivalent callbacks. The restricted-profile
  test is also hooked, as in 1.1.10, so a catalog row is judged by its real app; the regular patch leaves it native.
- 1.1.2/1.1.1 flow store: another register that nothing reads afterwards
- 1.1.1 header: the label is replaced inside the mode branch instead of after it (matcher only, not applied)

Also checked: the same match after renaming every obfuscated class and short member and reversing class
order (1.1.10, 1.1.2, 1.1.1); 21 altered, incomplete or already patched 1.1.10 inputs refused; the production
runtime on the 1.1.10 host fixture using only resolved names. The bundle task patches 1.1.10 and 1.1.2 with all
eight card/catalog selections and orders and the four conflicting pairs each, then compares every method.

No device was used. Host checks do not replace a run on a TV.

## Limits for later releases

Ordinary renames, moved methods and other registers should be accepted. A redesigned selector or picker,
changed model labels, a different reducer or Flow combination, or a new use of the row app will be refused.
A change in meaning that keeps every contract would not be noticed. Review each new release, then add it to
the regular patches as before.
