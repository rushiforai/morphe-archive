# Synthetic legacy fixtures

Only invented, public test data belongs here. Never copy a user's preferences,
hub export or passphrase into this directory. These are test resources only.

`org.local.x2.preferences.xml` represents Android SharedPreferences schema 1.
An upgrade should preserve all eight values: Bluetooth, manual app checks,
Hue and LIFX enabled; IR, firmware checks, Govee and local backup disabled.

`legacy-v1.x2backup` is a fixed X2AR v1 test vector. `legacy-v1.properties`
contains its public passphrase and the ordered preview decisions and planned
write sections captured with the legacy planner at `c9f82c0`. No writes run.
The scenarios are an empty `second|3|16` hub, a repeat against the predicted
result, skipping the TV on the empty hub, and the original hub with the TV
renamed to `Old TV`.

To reproduce the vector with that revision's `MergeTest` helpers and Android
API 26 `org.json`, encode this snapshot as UTF-8 with `Snapshot.encode()`:

- `fixture|3|16`, device `item(7, 1, "TV ®")` with a `keys` array containing
  `key(7, 5, "ab12")` and `orderAndInput(tv, 5)`.
- A device header with only `deviceid=8` and `librarytype=28` (excluded).
- `activity(103, 7, 5)` with its mappings, macro and delay.

Use the v1 format in `ArchiveTest.checkFormat` in encryption mode with salt
bytes `00`–`0f` and nonce bytes `10`–`1b` inclusive (hex). These constants are
for this single vector only; real exports use fresh random values. Tests read
the frozen archive directly and do not require the legacy source tree.
