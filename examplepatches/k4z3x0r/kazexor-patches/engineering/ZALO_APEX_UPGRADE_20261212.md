# Zalo X0R Apex Feature Upgrade — Engineering Checkpoint (2026-12-12)

## Scope (Clean-Room KazeXor Implementation)
1. **Pro Call Recording Player, Per-Recording Notes/Tags & Authoritative Group ID (`CallRecordingIndex`, `RecordingLibrary`, `GroupCallRecorder`, `RecordingSaver`, `CallRecordingPatch`)**:
   - Inline interactive `SeekBar` + elapsed/total timer + Pause/Resume + Playback Speed pill (`1x / 1.25x / 1.5x / 2x`, persisted in `ZaxorPrefs.CALL_RECORDING_PLAYBACK_SPEED_PCT`, 250ms ticker cancelled immediately on pause/stop/dismiss for zero idle drain).
   - Per-recording Tags (`important`, `work`, `client`, `family`, `callback`) & Memo Notes (max 500 chars) persisted in `CallRecordingIndex`, rendered on recording cards, searchable diacritic-insensitively, and filterable via horizontal Tag chips.
   - Structurally resolved & baked Zalo `GroupInfo` holder (`fat`), `groupName` (`h`), and `groupId` (`t`) so group call recordings bind authoritatively to `group_<id>`.
2. **Recalled Media Vault (`ZaloRecalledMessageKeeper`, `ZaloRecalledVaultStore`, `ZaloRecalledVaultStudio`, `ZaxorSettingsPage`)**:
   - Confined local media archiver (`filesDir/zaxor_recalled_media/`, max `8 MB`/file, `80 MB` oldest-first LRU cap, canonical-path + non-symlink guarded, opt-out toggle `RECALLED_MEDIA_ARCHIVE` default `true`).
   - Studio upgraded to 5 category filter chips (`All`, `Text`, `Photo & Video`, `Voice`, `Sticker & File`), downsampled inline image thumbnails + full preview dialog, inline voice playback (`MediaPlayer` released on dismiss), and 1-tap export to `Download/Zaxor/`.
   - Switched `ZaloRecalledVaultStore.sha256Short` to pure `java.util.Base64` (API 26+) for deterministic JVM & Android hashing.
3. **Smart Stranger & Quiet-Hours Call Shield (`SmartCallShield`, `CallRecorder`, `CallRecordingPatch`, `ZaxorSettingsPage`)**:
   - Opt-in (`CALL_SHIELD_ENABLED` default `false`), safe non-destructive default (`MODE_SILENCE` via `AudioManager.ADJUST_MUTE` auto-restored on call end/answer or 45s failsafe) + optional native auto-decline via structurally resolved Zalo VoIP manager `ACTION_NOTI_END_CALL` (`f9t.A` / `f9t.j` / `f9t.N`, zero R8 pins).
   - Overnight/daytime/24-7 quiet schedules, VIP whitelist (optionally synced with `ZaloWorkQuietSchedule`), explicit blocklist, fail-open stranger check, capped 200-entry event log (`filesDir/zaxor_call_shield_*.json`), and full settings UI.
4. **Complete All-Vault `EncryptedFullBackup` (`.kxbackup` AES-256-GCM)**:
   - Extended `VAULT_FILE_PREFIXES` with `zaxor_call_rec_index_`, `zaxor_call_shield_`, `zaxor_notif_history_`, and `PRIVATE_PREF_PREFIXES` with `WORK_QUIET_SCHEDULE_JSON`, `READ_ONLY_CHAT_IDS`, `SEND_GUARD_CHAT_IDS`, `MUTE_ALL_GROUP_OVERRIDE` (still excluding biometric PINs, KXV hashes, and VietQR accounts).
   - Added immediate live cache invalidation across restored vaults so restored notes, tags, VIPs, and recalled items appear immediately without restart.
5. **Issue Hygiene**:
   - Closed confirmed GitHub Issue `#75` (reporter verified Crystal Prism Glass v3 fix shipped in `v1.109.0`).

## Verification Ledger
- `:extensions:zalo:test` (536 unit & Robolectric UI tests incl. `CallRecordingIndexTest`, `RecordingLibraryUiRobolectricTest`, `ZaloRecalledMessageVaultTest`, `SmartCallShieldTest`, `EncryptedFullBackupRobolectricTest`): **PASS**
- `:patches:test` & `:patches:checkAndroidApi` (AnimalSniffer API 26): **PASS**
- `portfolio_quality_gate.py --strict-warnings`: **PASS** (`blockers=0, warnings=0`)
- `provenance_attribution_gate.py --strict`: **PASS** (`errors=0, warnings=0`)
- `bytecode_safety_gate.py --strict`: **PASS** (`HIGH=0`)
- `aurora_performance_gate.py`: **PASS**
- Morphe CLI `--validate` (Zalo `26.12.01`, 56 patches applied, verified baked DEX stubs `fat/t/h` + `f9t/A/j/N`): **PASS**
- `zipalign -p 4` + `apksigner sign` (`kazexor-local-test.jks`) + `apksigner verify` (v3): **PASS** (`SHA-256: 701DEBC9402682FC49C3DD29E74928354A0BDF24D043CFF237F5B2784CD50024`)
- Physical device `49d8c506` (Xiaomi `22081212G`, Android 15 / API 35, `arm64-v8a`; note `/system/bin/su` present on test device — strict non-root userland install): `adb install -r -d` to isolated clone `com.zing.zalo.clone` + `cmd package compile -m verify -f com.zing.zalo.clone`: **PASS** (`exit 0`)
- Live interactive incoming-call ring/decline UI test on physical device: **MANUAL_TEST_REQUIRED** (device foreground was actively running another app during automated deployment).
