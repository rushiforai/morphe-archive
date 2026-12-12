# Agent Instructions (AGENTS.md)

This document records the reverse-engineered root cause, bytecode invariants, build/verification steps, and diagnostic playbook for AI coding agents maintaining `morphe-reddit-phonelink-patches`.

## Project goal and scope

Keep this repository strictly focused on fixing Android notification delivery from Reddit (`com.reddit.frontpage`) to Microsoft Link to Windows / Windows 11 Phone Link:

1. No ad-blocking, paywall bypass, DRM, or unrelated UI patches. Users combine this `.mpp` bundle with official Morphe Patches in Morphe Manager Expert Mode.
2. Keep fingerprints 100% free of R8-obfuscated class, method, or field names so the bundle survives Reddit version updates without manual offset maintenance.
3. Do not require an Android SDK to build. Avoid adding an `extensions/` Android library module unless strictly impossible to solve in pure Dalvik bytecode.
4. Keep `Patcher-Version` aligned with the active Morphe Manager / official Morphe Patches ecosystem (currently `morphe-patcher = "2.8.2"` in `gradle/libs.versions.toml`, published on Maven Central as `io.github.morpheapp:morphe-patcher`).
5. Never commit personal data, Android device serials/models, real notification bodies, Reddit usernames/IDs, signing keys (`morphe-signing.key`), or copyrighted APK files.

## Verified root cause (Reddit Android + Link to Windows + Windows Phone Link)

Both sides were verified live on Android (`com.reddit.frontpage` `2026.40.0`) and Windows 11 (`Microsoft.YourPhone_1.26102.184.0_x64__8wekyb3d8bbwe`):

### 1. Android side: unconditional `FLAG_GROUP_SUMMARY`

- In Reddit `2026.40.0` (`classes3.dex`, `Lcom/reddit/notification/impl/ui/push/composer/a;->a`), when `groupKey` (a per-item ID such as `t1_<id>`) is non-null, Reddit executes:
  ```smali
  if-eqz v4, :skip
  iput-object v4, v13, L<NotificationCompatBuilder>;->mGroupKey:Ljava/lang/String;
  iput-boolean v12, v13, L<NotificationCompatBuilder>;->mGroupSummary:Z   # v12 == 1 (true)
  ```
- Every single push notification is therefore posted with `originalFlags=AUTO_CANCEL|GROUP_SUMMARY` and no child notification.
- Android's `Link to Windows` `NotificationListenerService` drops notifications with `Notification.FLAG_GROUP_SUMMARY` (`0x200`) on the phone, so 0 events reach Windows (`PhoneExperienceHost.exe`).
- Across all 17 DEX files of Reddit `2026.40.0`, there is only one call site to `Landroid/app/Notification$Builder;->setGroupSummary(Z)Landroid/app/Notification$Builder;`: inside `androidx.core.app.NotificationCompatBuilder.build()` (`Ld4z;->b()Landroid/app/Notification;` in `classes7.dex`):
  ```smali
  # Before patch:
  iget-boolean v4, p0, Ld4z;->q:Z
  invoke-virtual {v2, v4}, Landroid/app/Notification$Builder;->setGroupSummary(Z)Landroid/app/Notification$Builder;

  # After Fix Phone Link notifications patch:
  const/4 v4, 0x0
  invoke-virtual {v2, v4}, Landroid/app/Notification$Builder;->setGroupSummary(Z)Landroid/app/Notification$Builder;
  ```
- Why patch `NotificationCompatBuilder.build()` instead of `com.reddit.notification.impl.ui.push.composer.a`:
  - `NotificationCompatBuilder.build()` calls the un-obfuscatable Android framework method `Notification$Builder;->setGroupSummary(Z)`.
  - Scanning all 17 DEX files showed that `com.reddit.notification.impl.ui.push.composer.a` is the only writer to `mGroupSummary` in the entire app.
  - Replacing the preceding `iget-boolean vX, ...` with `const/4 vX, 0x0` (or inserting `const/4`/`const/16` before `invoke-virtual`) preserves the return value of `setGroupSummary(false)` in case R8 ever chains `move-result-object` after the call.

### 2. Windows side: `importance >= 4` threshold

- In Windows `PhoneExperienceHost.dll`, `IsNotificationToastable` checks `importance >= 4` (`cmp ebx, 4; setge bl`).
- Notifications with `importance <= 3` (`IMPORTANCE_DEFAULT`) still enter the Phone Link feed and increment the taskbar badge, but are rejected from Windows toast banners with ETW event `NewNotificationNotToasted` (`id=313`) and JSON `"reason":"NotImportant"`.
- In Reddit `2026.40.0` (`classes6.dex`, `Lcom/reddit/notification/impl/common/RedditNotificationManagerFacade$createNotificationChannels$1;->invokeSuspend`), Reddit creates its primary channel `"notifications"` with `IMPORTANCE_DEFAULT (3)`:
  ```smali
  # Before patch:
  const/4 v4, 0x3
  const-string v5, "notifications"
  invoke-direct {v2, v5, v3, v4}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V

  # After High-importance notifications channel patch:
  const/4 v4, 0x3
  const-string v5, "notifications"
  const/4 v4, 0x4
  invoke-direct {v2, v5, v3, v4}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V
  ```
- Android locks a notification channel's importance once created; this patch helps fresh installs, while existing installs must enable "Banner" / High importance on the `Notifications` channel in Android system settings.

## Repository layout

- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`: Gradle 9.9.4 root config applying `software.morphe.patches` `2.3.0`.
- `gradle/libs.versions.toml`: Dependency catalog pinning `morphe-patcher` (`2.8.2`) and `smali` (`a68ae1212f`).
- `patches/build.gradle.kts`: Bundle metadata (`patches { about { ... } }`).
- `patches/src/main/kotlin/app/ilko/patches/reddit/shared/Constants.kt`: `COMPATIBILITY_REDDIT` (`packageName = "com.reddit.frontpage"`, `AppTarget(version = null)` for version-independent support, no `signatures` lock).
- `patches/src/main/kotlin/app/ilko/patches/reddit/notifications/Fingerprints.kt`:
  - `NotificationSetGroupSummaryFingerprint`
  - `CreateNotificationChannelsFingerprint`
- `patches/src/main/kotlin/app/ilko/patches/reddit/notifications/FixPhoneLinkNotificationsPatch.kt`:
  - `fixPhoneLinkNotificationsPatch`
  - `highImportanceNotificationsChannelPatch`
- `patches-bundle.json`, `patches-list.json`: Morphe Manager remote GitHub source metadata (must stay synchronized with releases).
- `.github/workflows/build.yml`, `.github/workflows/release.yml`: CI build verification and automatic `.mpp` release publishing on `v*` tags.
- `README.md`, `docs/README.bg.md`, `AGENTS.md`, `LICENSE`: English docs, Bulgarian docs, agent instructions, GPLv3 license.

## Safe editing invariants

1. Always handle both `FiveRegisterInstruction` and `RegisterRangeInstruction` when inspecting `invoke-*` operands:
   - `setGroupSummary(Z)`: boolean arg is `registerD` (`FiveRegisterInstruction`) or `startRegister + 1` (`RegisterRangeInstruction`).
   - `NotificationChannel.<init>(String, CharSequence, int)`: importance arg is `registerF` (`FiveRegisterInstruction`) or `startRegister + 3` (`RegisterRangeInstruction`).
   - Emit `const/4` only when `reg < 16`; emit `const/16` when `reg >= 16`.
2. Never remove the `invoke-virtual ... setGroupSummary(Z)` instruction itself, because R8 may chain `move-result-object` after it in future versions. Always override its boolean argument register to `0x0`.
3. When overriding the importance register in `CreateNotificationChannelsFingerprint`, check whether the register is reused later in `invokeSuspend` if Reddit refactors channel creation. In `2026.40.0`, `v4` is immediately overwritten on the next line (`new-instance v4, NotificationChannel`). If a future version reuses the constant register for another purpose (for example a loop or array size), replace only the immediate `const/4` loading `3` or allocate/restore safely instead of clobbering a live register.
4. Do not add `signatures = setOf(...)` to `COMPATIBILITY_REDDIT` unless strictly required, so users can patch both stock APKM bundles and already-merged APKs cleanly.
5. Keep `gradlew` with LF line endings and executable git mode (`100755`) so Linux GitHub Actions runners do not fail.
6. Whenever bumping `version` in `gradle.properties`, update `patches-bundle.json` (`version`, `download_url`, `created_at`, `description`) and `patches-list.json` (`version`, patch list) before tagging `v<version>`.

## Build and verification workflow

1. Build the `.mpp` bundle (requires JDK 17 or JDK 21, not a bare JRE):
   ```powershell
   .\gradlew.bat :patches:buildAndroid --no-daemon
   ```
2. Verify bundle metadata and patch listing with `morphe-desktop`:
   ```powershell
   java -jar morphe-desktop-<ver>-all.jar list-patches --patches patches\build\libs\patches-1.0.0.mpp -p -v -x
   ```
3. Verify compatibility alongside official `patches-*.mpp`:
   ```powershell
   java -jar morphe-desktop-<ver>-all.jar list-patches --patches official-patches.mpp --patches patches\build\libs\patches-1.0.0.mpp -f com.reddit.frontpage
   ```
4. Dry-run patch against a real `com.reddit.frontpage` APK:
   ```powershell
   java -jar morphe-desktop-<ver>-all.jar patch --patches patches\build\libs\patches-1.0.0.mpp --out test-patched.apk reddit-base.apk
   ```
   Confirm exit code `0`, both patches report `Applied:`, and inspect the newly generated DEX file to confirm `const/4 vX, 0x0` precedes `setGroupSummary` and `const/4 vY, 0x4` precedes `NotificationChannel.<init>` for `"notifications"`.

## Diagnostic playbook if a future Reddit update breaks notifications

If a future Reddit release stops delivering Windows Phone Link toasts, diagnose in this exact order:

### Step 1: Check Android notification flags via ADB

```bash
adb shell dumpsys notification --noredact
```

Search the output for `com.reddit.frontpage`:
- Check `NotificationChannel{mId='notifications', ... mImportance=4}`. If `mImportance < 4`, Windows Phone Link will suppress toasts (`NotImportant`).
- Check active `NotificationRecord` lines for `flags=` and `originalFlags=`:
  - If `GROUP_SUMMARY` returned: Reddit either added a direct `Notification.flags |= 0x200` write, moved to another builder path, or `NotificationSetGroupSummaryFingerprint` failed to match.
  - If `ONLY_ALERT_ONCE` (`0x8`) or `SILENT` appears: check `Notification.Builder.setOnlyAlertOnce(Z)` and `Notification.Builder.setSilent(Z)` in the DEX files.
  - If `LOCAL_ONLY` (`0x100`) appears: Link to Windows ignores `FLAG_LOCAL_ONLY` notifications; inspect `Notification.Builder.setLocalOnly(Z)`.

### Step 2: Check Windows Phone Link ETW telemetry

Capture `Microsoft.Windows.MobilityExperience.YourPhone` while triggering one Reddit notification:

```powershell
logman start plb_etw -p "{FD2871A3-10E3-41E4-8083-7DF361BE6127}" 0xffffffffffffffff 5 -o "$env:TEMP\plb_etw.etl" -ets
# Trigger one Reddit notification on the phone, then:
logman stop plb_etw -ets
tracerpt "$env:TEMP\plb_etw.etl" -o "$env:TEMP\plb_etw.xml" -of XML -y
```

Interpret the decoded XML events:
- `0` events (`RouteIncomingMessageActivity` never fires): the notification was dropped on Android (Link to Windows filtered it, e.g. `GROUP_SUMMARY`, `LOCAL_ONLY`, `ONGOING`, or app disabled in Phone Link).
- `NewNotificationNotToasted` (`id=313`) fires: inspect the full `details` JSON (`importance`, `isNew`, `isOnlyAlertableOnce`, `isContentDupe`, `isMetadataDupe`, `isMultiLine`, `reason`).
- Toast delivered: verify in Event Log `Microsoft-Windows-PushNotification-Platform/Operational` for `YourPhoneNotifications_com.reddit.frontpage` (`Id 3153`).

### Step 3: Check DEX call sites in the new Reddit APK

Pull `base.apk` (`adb shell pm path com.reddit.frontpage`) and scan all `classes*.dex` for:
- `Landroid/app/Notification$Builder;->setGroupSummary`
- `Landroid/app/Notification$Builder;->setGroup`
- `Landroid/app/Notification$Builder;->setLocalOnly`
- `Landroid/app/Notification$Builder;->setSilent`
- `Landroid/app/Notification$Builder;->setOnlyAlertOnce`
- `Landroid/app/Notification;->flags`
- `Landroid/app/NotificationChannel;-><init>` near `"notifications"`
