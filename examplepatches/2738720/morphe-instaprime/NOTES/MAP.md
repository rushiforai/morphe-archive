# MAP

Target: `com.instaprime.android` **V8.1 Clone**, versionName 451.0.0.53.80, SHA-256 `1226331FC74FFDCCC21A5C62F2E65A16F9B3B14A2C4CAEA514E32FF94AD4D97D`.
Status: Phase 2 (prior art) complete. Phase 3 (decode and deobfuscate) **blocked**. See "Blockers" below.

## 1. Facts about our APK (measured, not from prior art)

| Item | Value | Source |
|---|---|---|
| `classes.dex` | 5,824 B | zip listing |
| `classes2.dex` | 1,112 B | zip listing |
| `assets/lib/libs.spo` | 26,408,653 B | zip listing (not yet analysed) |
| `lib/arm64-v8a/libprimemods.so` | 15,895,752 B | zip listing |
| `assets/fonts/roboto_core_0..23.ttf` | 24 files. `roboto_core_23` = 1,465,689 B | zip listing |
| `assets/InstaPrime.zip` | 1,654,990 B | zip listing (not yet analysed) |
| `assets/clogs.txt` | 18,661 B | zip listing (changelog text) |
| `META-INF/PrimeMods.SF/.RSA` | present | InstaPrime's own signature files |
| ASCII anchors in `libprimemods.so` | `SubscriptionManager` ×129, `IGUtils` ×45, `Globals` ×81, `checkUpdate` ×4, `Analytics` ×4, `getPackageInfo` ×1 | `[regex]` count over the binary |
| ASCII anchors **absent** in `libprimemods.so` | `roboto_core`, `libinstaprime`, `primemods_dex`, `code_cache`, `unlock_expiry`, `welcometoinstaprime`, `Feature blocked by the InstaPrime server`, `Cracked`, `GET_SIGNATURES`, `GET_SIGNING_CERTIFICATES`, `signingInfo`, `FirebaseAnalytics`, `Bugly`, `AppsFlyer`, `Sentry`, `Crashlytics`, `Mixpanel`, `Amplitude` | same | The reference's V8.0 Beta2 loader and strings are not present under these names. Treat the reference's loader details as a hypothesis for V8.1. |

Caveat: the `libprimemods.so` counts are ASCII only. JNI names may be stored as UTF-16 or split.

## 2. Prior art (WaggBR/Wagg13Patch_Morphe, cloned to `reference/`)

Commit at clone time: shallow HEAD, 2026-12-05. Licence GPL-3.0.

### 2a. V7.2 "Enable Premium" — `patches/.../Instaprime/PremiumSubscribe/instaprimepremium.kt`
Compatibility: `com.instaprime.android`, **435.0.0.37.76 only** (not our version).
- Class `Lcom/primemods/module/subscription/SubscriptionManager;`
  - `A36()Z` → return false. Fingerprint: name `A36`, no params. Native method rebuilt as smali.
  - `A38(Landroid/content/Context;)Z` → return true. Fingerprint: name `A38`, param `Context`.
- Class `Lcom/primemods/utils/SPUtils;`
  - `getLong(String, J)J` → `unlock_expiry` returns `4102444800000L` (2099-12-31). Fingerprint: name `getLong`, params `(String, J)`.
  - `getLong(String)J` → same. Fingerprint: name `getLong`, param `(String)`.
- Class `Lcom/primemods/utils/IGUtils;`
  - `isPrivate(String, PrivateCallback)V` → callback `onResult(false)`.
  - `getIgObject()String` → `"welcometoinstaprime"`.

### 2b. V7.2 "Disable update check" — `Custumer/instaprimenoupdate.kt`
Compatibility: `com.instaprime.android`, **435.0.0.37.76 only**.
- Class `Lcom/primemods/utils/Globals;`, method `A09(String, String)` (static) → return false. Fingerprint: name `A09`, params `(String, String)`, has `NATIVE` flag that is cleared.

### 2c. Server block message — `Custumer/instaprimeserverblock.kt` (dependency of 2a and 2b)
Compatibility: 435.0.0.37.76 only.
- `Lcom/primemods/utils/IGUtils$1;` → `lambda$onResponse$0(String)` replaced with a toast.
- `Lcom/primemods/module/profile/activity/HighlightCoverListActivity$1;`, `PostListActivity$2;`, `StoryListActivity$2;` → same lambda name pattern, with `finish()`.

### 2d. V8 full mod — `Core/instaprimecorev8.kt` (`instaPrimeV8CorePatch`, resourcePatch)
Compatibility: `com.instaprime.android`, **451.0.0.53.80**.
- Mechanism: overwrite `assets/fonts/roboto_core_23.ttf` with a prebuilt blob. Overwrite `assets/clogs.txt`. Edit `assets/translations/en.json` strings.
- The blob is `core_23` of "V8.0 64bit (Beta2) Clone Fix1" (stock 1,478,111 B). Our V8.1 core_23 is 1,465,689 B. **Do not reuse the blob** (see DECISIONS D2).
- Cipher (documented by the reference, not verified on V8.1):
  - `asset = XOR( LE32(dex_size) || zlib(dex,9), KS(index,pos) )`
  - `h = fmix32((index * 0x9e3779b9) ^ pos)`
  - `KS = ((pos * 0x25) ^ h ^ (h >> 8) ^ TABLE[pos & 31]) & 0xFF`
  - `TABLE[32]` is **not in the reference repo**. Must be recovered from our `libprimemods.so`.
- Patched content claimed by the reference: About screen (Telegram link), Premium `unlock_expiry` = 31/12/2099 with `A36=false`, `A38=true`, `IGUtils` redirected. Update: `Globals.A09` always false. Server block message in 4 screens. Changelog dialog replaced. Crash log to `Download/InstaPrimeCrashlogs`.

### 2e. Telegraph SpoofSignature (other app, for mechanism only)
`patches/.../Telegraph/SpoofSignaturePatch.kt` plus `extensions/.../Telegraph/SpoofSignature.java`. Native and Java halves. Not InstaPrime. Only the idea transfers.

### 2f. Instagram SpoofSignature (other app, for mechanism only)
`extensions/.../instagram/patches/signature/InstagramSignature.java`. Answers `PackageInfo` signing history **only when the package is the running app** (uid check). Certificates hard-coded as Base64. For `com.instagram.android`. The same mechanism applies to `com.instaprime.android` with its own cert (see 4 below).

## 3. Rename map (deobfuscated → original descriptor)

Not yet built. Phase 3 has not started. Known so far from prior art only (V7 names, not confirmed on V8.1):

| Deobfuscated (V7 reference) | R8/obfuscated | Used for |
|---|---|---|
| `SubscriptionManager` | `Lcom/primemods/module/subscription/SubscriptionManager;` | premium state |
| `SPUtils` | `Lcom/primemods/utils/SPUtils;` | preferences (`unlock_expiry`) |
| `IGUtils` | `Lcom/primemods/utils/IGUtils;` | IG bridge (private check, IG object) |
| `Globals` | `Lcom/primemods/utils/Globals;` | update-check gate `A09` |
| `UIUtils` | `Lcom/primemods/utils/UIUtils;` | toast, progress dialog |

Status for V8.1: **unverified**. The `com/primemods/*` classes are not visible in the stock `classes.dex` (3.6 KB, 5.8 KB in V8.1). They are inside the encrypted core or the native loader.

## 4. Candidate fingerprints (proposal, not yet verified on V8.1)

Hold until the V8.1 core is decrypted. Do not guess (ground rule 2).

| Patch | Candidate | Status |
|---|---|---|
| Unlock Premium | `SubscriptionManager.A36()Z`, `A38(Context)Z`, `SPUtils.getLong(String,J)`, `SPUtils.getLong(String)` | prior art only, unverified on V8.1 |
| Disable update check | `Globals.A09(String,String)` | prior art only, unverified on V8.1 |
| Disable analytics and trackers | none yet. Candidates: `checkUpdate` (4 hits), `Analytics` (4 hits) in native. Need Java side. | open |
| Spoof signature | original InstaPrime certificate needed for `com.instaprime.android`. SHA-1 `61ed377e85d386a8dfee6b864bd85b0bfaa5af81`, MD5 `e89b158e4bcf988ebd09eb83f5378e87`, SHA-256 `a40da80a59d170caa950cf15c18c454d47a39b26989d8b640ecd745ba71bf5dc`. Hook is a `PackageInfo` answer for our own uid. | design (see DECISIONS D4) |

## 5. Premium surface (Phase 3 step 6)
Not yet grepped on V8.1 decoded tree. Planned: `isPremium`, `isPro`, `subscription`, `entitlement`, `purchase`, `billing`, `license`, `trial`, `expire`, Portuguese strings. Blocked on the decoded tree.

## 6. Which gates are client-side vs server-side

Not yet determined. Reference README states: "Premium is a local flag. Features the InstaPrime server validates (for example "View blocked profile" & "OCR Image") remain unavailable." Use this as a prior until Phase 4 verifies it.

## Cipher table: RESOLVED (2026-12-06)

- Full 32-byte TABLE recovered. **Stored outside the repo** at `C:\Users\Ovi\tools\cipher-table.txt`. It is app key material; do not commit it.
- Method: the zlib stream ends with an Adler-32 of the uncompressed dex, which is known. Those four trailer bytes per asset give table entries for their residues. All 32 residues were covered by the 24 cores with zero conflicts (`scripts/` tool: `trailer.java` in `C:\Users\Ovi\tools`).
- Verified: decrypting all 24 `roboto_core_N.ttf` with this table and inflating gives the exact dex, byte for byte (24/24).
- Encrypt side verified: re-encrypting `core_23` (zlib level 9, `LE32 ‖ zlib`, XOR with the same key stream) round-trips, and the phone's native loader accepted the re-encrypted asset (it rebuilt `core_23.dex` at 3,883,124 B, app running, no crash).
- Consequence: a patch can decrypt the user's own APK at patch time, edit the cores, re-encrypt them and write the assets back. No decrypted app code is shipped and no hook is needed.

## Blockers (historical, resolved above)

## Blockers

1. **Core decryption table: ESCALATED.** `TABLE[32]` is needed to read our own `roboto_core_23`. Not in the repo. Static attempt with `scripts/decrypt.java`:
   - Model tested: reference's documented cipher (XOR with `KS(index,pos)`, `fmix32` seed, 32-byte table).
   - Known plaintext used: zlib header at pos 4 (`0x78`) and pos 5 (`0x01`/`0x5E`/`0x9C`/`0xDA`).
   - Search: every 32-byte window of `libprimemods.so` (15.9 MB).
   - Result on `roboto_core_23` (index 23): 405 candidates pass the pos 4/5 filter. **0 validate** as a full DEX (`dex\n` after inflate).
   - Result on `roboto_core_0` (index 0): same 405 candidates, **0 validate**.
   - Interpretation: the table is not a contiguous 32-byte array in the binary, or the V8.1 loader uses a different model. Either way the reference's model is not confirmed for V8.1.
   - Next options: (a) runtime dump from a device (`code_cache/primemods_dex`), (b) disassemble the loader to find how the table is built, (c) operator model switch.

   **Update 2026-12-05, after the device dump:**
   - Device dump succeeded. Debuggable rebuild of V8.1 installed on the phone (stock install deleted with operator consent). `run-as` works. 24 decrypted dex files pulled to `work/v8.1/dex/` (178,701,684 B total, all start with `dex\n035\0`, gitignored).
   - `core_23.dex` = 3,883,124 B, so its LE32 size prefix is `74 40 3b 00`.
   - **Model confirmed for positions 0..5.** Using the known plaintext (size prefix, then zlib header `78 DA`, level 9), the key-stream residues give `TABLE[0..5] = 50 72 69 6d 65 4d` = **"PrimeM"**. The `DA` FLG value is the only one that gives a printable byte, which is consistent with `zlib(dex, 9)`.
   - **TABLE[6..31]: not recovered.**
     - Java `Deflater` cannot reproduce the original zlib stream: level 9 gives 1,461,747 B vs. the original 1,465,685 B. The original encoder differs.
     - A plain ASCII search of `libprimemods.so` for `PrimeM` returns 0 hits, in ASCII and UTF-16. The same search is also 0 in `classes.dex`, `classes2.dex`, `InstaPrime.zip`, `libs.spo` and the decrypted cores.
     - A constant-XOR and constant-subtract scan of every 32-byte window of `libprimemods.so` finds nothing.
     - So the table is probably built at runtime or stored in a non-trivial form.
   - Tools: `scripts/decrypt.java` (window search, 0 validated hits), `scripts/derive_table.java` (residue voting, needs an exact zlib stream, so it's unreliable here), `scripts/prefix_check` logic was run inline. Scratch Java helpers (`prefixcheck`, `fullcheck`, `t45`, `maskscan`, `ziptest`) are in `C:\Users\Ovi\tools`, outside the repo.
2. **Device runtime dump: blocked.**
   - Device: serial `ZY32M787R8`, moto g play 2026, Android 16, arm64-v8a. Authorized for adb.
   - Installed `com.instaprime.android` base.apk pulled from device: SHA-256 `1226331F…4D97D`, 179,911,057 B. Matches our V8.1 file exactly.
   - App launched once (pid 10254). It is running.
   - `run-as com.instaprime.android`: refused, "package not debuggable".
   - `su`: not present. `/data/data/com.instaprime.android`: permission denied.
   - So `code_cache/primemods_dex` cannot be read from this stock build.
   - Possible route, needs operator consent: rebuild our V8.1 with `android:debuggable="true"`, re-sign, and reinstall. That requires uninstalling the stock app and its data. The app may also refuse a re-signed build (its own signature check), which is the signature-spoof problem.
3. `assets/lib/libs.spo` (26 MB) and `assets/InstaPrime.zip` (1.6 MB) are not analysed. They may hold more code.
