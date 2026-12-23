# Private SofaBaton migration contract

This is the scope freeze for the Morphe port, not an acceptance report. The input measurements and synthetic examples below are the reference. Unchecked items are obligations for the port, not evidence that a bundle, client, device or release has passed.

**Before installing:** stock sign-in, account handling, sessions and provisioning checks stay in place **by default**. Legacy 09, 15 and 16 are **in scope** as the optional [Account-free setup](#account-free-setup) patch, which defaults to unselected; omitting it keeps fully stock behavior. Do not modify these flows to suppress reporting. Test ordinary sign-in, cancellation, failure and logout against stock behavior.

## Frozen inputs

- Repository: `master` at `c9f82c0`; `origin` is `0xc1c4da/private-sofabaton-app`. GitHub reported a public repository with default branch `master`. Recheck drift and protections before cutover. Branch, visibility and release changes require publisher approval.
- Reference checkouts: Piko `969c49f4`, official Morphe patches `38d767448`, Manager `ad23db982`, Desktop `663ed3e`. These are comparison points, not build dependencies or demonstrated minimum client versions.
- Only supported input: [SofaBaton 4.1.6 on APKPure](https://apkpure.net/sofabaton-smart-remote/www.romateck.com.u1/download/4.1.6), original single APK, package `www.romateck.com.u1`, version name `4.1.6`, code `167`. Minimum SDK **26**, target **36**, compile **37**. Native ABIs: `arm64-v8a`, `armeabi-v7a`.
- APK file SHA-256: `c4db3231ce855fd86a1d77f8249720574de1ae5837e9c66155c1203a0601ca9c`.
- Stock signing certificate SHA-256: `9982b022ea70284211a7a53a0e7fba95ed3351d2f124a1542a834ae2450d3a3f`. This identifies the original signer, not the file, a locally signed output or a bundle signing key.
- Original resource map: **11,455 rows**, SHA-256 `cc1631456481a225f6ed4177afa02f8ead9266a68f576174da3cf7518e13d5ae`. Fingerprint the unmodified rows in dump order, without sorting or trimming:

```sh
aapt2 dump resources SofaBaton.apk | rg '^    resource ' | sha256sum
aapt2 dump resources SofaBaton.apk | rg -c '^    resource '
```

Retain the original `type/name → ID` pairs from that dump for comparison. All 11,455 numeric IDs must survive. ARSCLib aliases 38 long and two non-ASCII stock string names as `string/string_0x…`. The check accepts only that exact alias at the original ID when the original name is absent. Added strings change the whole output digest, so do not compare the expanded map to the original hash. Keep APKs, decoded trees, keys and personal backups out of version control and releases.

## How to read the checklist

The behavior references at `c9f82c0` are the in-scope [numbered diffs](../patches/), [dispatch checks](../android-addon/check_hooks.py), [packaging checks](../android-addon/build.py), [runtime](../android-addon/src/org/local/x2/) and [host tests](../android-addon/test/org/local/x2/). Ignore `all-privacy-changes.patch`: it duplicates 01–08. Keep the old implementation until replacement checks cover it; neither replay nor those working directories should be required to build, test or publish the port.

Counts below are **expected matches on pristine 4.1.6**, derived from these references, not measured results of a new resolver. Unless otherwise stated, require **one** matching method, branch, field binding or XML node **per named target**, scoped to its owner. Counts of new hooks, controls and extension definitions are output assertions; each starts at zero. A repeated effect across diffs is one obligation, not multiple input matches.

- [ ] Check exact bytes in local/CI wrappers and where a host exposes original bytes. In the host independently validate package, name, code **even with version overrides**, stock signer, standalone form and structure. Reject malformed, split, already-extended or incompatible inputs before output. Do not claim a byte check from metadata alone.
- [ ] Resolve across all DEX files by declaring type, signature, typed field/invoke or resource and control-flow context. Reject missing or extra candidates with owner, target and count. Test a missing anchor and a duplicate decoy. Never use a diff offset, a fixed register, a newly injected name or the first string hit as a stock anchor.
- [ ] Resolve shared methods once, edit only the owned branches and validate the combined result. Preserve register types, branch targets, invoke/result pairs, switch siblings and exception handlers. For each gate prove the operation reachable when allowed and unreachable when denied, including retries and late callbacks. Count actual requests too: dead strings and unreachable calls are not requests.

Five named patches default to selected; **Account-free setup** defaults to unselected and is an explicit opt-in. Every nonempty selection includes **Privacy baseline**. Each of the four default options also requires the same internal preferences implementation; Account-free setup has no runtime controls and does not install it. No selection means no edits from this source. **Omitting an option is not switching it Off**: omitted groups contribute no controls, resources, payload or dangling calls, and retain the stock actions described below, subject to the baseline.

## Privacy baseline

Always present in a patched output; no runtime switch. Covers 01–08, 10–14, 17 and the permanent parts of 18–21. Verify each item with baseline alone as well as with all options.

### Push, reporting and support

- [ ] **Manifest (01, 18):** remove eight application children: `MyFirebaseMessagingService`, `FirebaseInstanceIdReceiver`, `FirebaseMessagingService`, `ComponentDiscoveryService` with its registrars, `AppMeasurementReceiver`, `AppMeasurementService`, `AppMeasurementJobService` and `FirebaseInitProvider`. Also remove `EASEMOB_APPKEY` and `EasemobReceiver` (two more). Keep `SofabatonApp`, launcher, BLE service, file provider and `INTERNET`; no push/measurement startup or receiver delivery.
- [ ] **Startup and callbacks (02, 03, 11, 17, 19):** one `EMClient.init(Context, EMOptions)` in `SofabatonApp`; one Firebase token path in each of `XMainActivity`, `UMainActivity` and legacy `u.ui.activity.MainActivity`. Make five callbacks inert: `m1.onComplete`, `c00.onComplete` (two token-forwarding arms), `MyFirebaseMessagingService.onNewToken`, `EasemobReceiver.onNotificationClick` and `onNotifyMessageArrived`. Deliver success, error and late notifications with SDKs uninitialized: no SDK call, support launch or crash.
- [ ] **Residual support SDK work (17, 19):** isolate the SDK-only branches in `ChooseProductActivity`, `gj` and `jm0`; `jm0` also has one `SETREAD`, `oOo00o00` two `GETPUSHLOGINMSG` dispatches. No contact with the uninitialized chat SDK or message service. Other listener cases and stock account actions must still complete.
- [ ] **Reports (03, 06–08, 11–14, 17, 19):** `GETUNREADNUM` in the three main activities above (three); `ScanActivity.SYSTEMMESSAGE` (one); `ISSURVEY` in `PersonalCenterFragment` and legacy `MainActivity` (two). Suppress only the identified `XMainActivity` activation-report branch using `Urls.LOGIN` (one), never a name-wide rewrite of `LOGIN`. Scan intent handling, reconnect and functional account networking must still work.
- [ ] **Usage (08, 12–14, 19):** five `ADDLOG` paths: `RfLearnFillDeviceMsgActivity`, `{Hue,Roku,Sonos}SetDeviceMsgActivity` and legacy `LearnThirdStepActivity`. One `REPORTCHANNEL` in `ReportChannelActivity`, one `SETAPISTATE` in `g3`, three `SHAREINPUTCONFIG` paths in `oO00Oo00`, `tk` and `SourceConfigurationActivity`. Finish learning, device saves and local input configuration without sending these reports.
- [ ] **HTTP logging (10):** the `BODY` level feeding `setPrintLevel` in `SofabatonApp` and `l5` (two clients) becomes `NONE`. Functional requests still succeed; neither client logs bodies.
- [ ] **Personal center (07, 19):** in `x_fragment_personal_center` and `PersonalCenterFragment`, remove the survey card `cv_wenjuan` and three actions `tv_changjianwenti`, `tv_diaoyan`, `v_shouhoufankui`, including bindings, badges and click routes. Keep `onClick → X2SettingActivity`, MQTT, home automation, local controls and legal links; no orphan listener, survey, chat or feedback action.
- [ ] **Direct routes (19, 21):** neutralize `IntentUtils.toTroubleshooting`, `BConfig.toAfterSales` and the support action in `AboutUsActivity.onClick`; check `am` and the four listener cases `c8`, `d50`, `o000000`, `o0000O00`. Close `FqaActivity.bindUI`, `WebViewActivity.initData` and survey `{CompletedActivity0,StartActivity,SubmitActivity}.initData` (five targets) without loading or submitting. Remove two `m5` survey navigation arms, `StartActivity`'s `GETSURVEY` and **the `o50` SubmitActivity → `PUTSURVEY` arm from 21**. Keep unrelated WebViews and `o50` IR matching.
- [ ] **Support copy (19):** check six `x_activity_` layouts: `setup_zero`, `survey_completed0`, `test_fail`, `troubleshooting`, `troubleshooting_ac`, `troubleshooting_device`. Match their support tips/actions with `SetupHubZeroActivity`, `CompletedActivity0`, `IrTestFailActivity`, `NetTroubleshootingActivity`, `AcControlTroubleshootingActivity` and `DeviceControlTroubleshootingActivity`. No contact prompt, `tv_contact` lookup or missing-view crash. Preserve local learning and the two local-IP strings `customer_support_tip6` and `customer_support6`. Redirect `x_no_brand_to_as` to `x_brand_not_found` once in each of seven locales.

### Unsolicited traffic and first use

- [ ] **App and connection checks (04, 05, 17, 20):** one chooser `APPUPDATELOG` path; two `io.onAccept` listener/check pairs (`CheckUpgradeX2Utils` and `CheckUpgradeXUtils`). Preserve `setListener` and complete the corresponding `j20.ok()` or `k20.ok()` exactly once, without calling `check`. Validate the chooser and scan joins with all live operands initialized. `CheckUpgradeX2Utils` must start stopped and `continueUpdate` must not advance a never-started check to `checkRemoteAndRepeater`. Exercise start, connect, reconnect and a late scan result: no automatic lookup, no stalled connection.
- [ ] **Lists and firmware screens (20):** suppress the release lookup after list insertion in `fv`, `gv`, `o0Oo0oo` (three cases), not the local list refresh. The four firmware screens below must not poll on entry or resume, **even without Manual updates**. Keep a working user-initiated path to release data in that configuration; do not simply delete the only lookup. Check `X2SettingActivity.onResume` for zero checks.
- [ ] **Lazy catalogues (18, 21):** pair the chooser's `KookongSDK.init` with first use at `IrTestKeyActivity.initData`, and `XMainActivity`'s `RemoteTec.init` with `ChooseRegionActivity.initData` before `GetSupportedRegion` (two deferrals, two working entry points). Launching, connecting or rendering settings starts neither SDK. Test first use and repeat use with Catalogues omitted; no missing helper or duplicate initialization. With Catalogues installed, its IR policy precedes initialization.

## Shared preferences and resources

Internal owner, not a seventh picker entry. With baseline alone — or with only Account-free setup added — there must be zero preferences activities, entry points, optional helpers or controls.

- [ ] **Core (18):** one `FeaturePolicy.init` after `Application.onCreate()` in `SofabatonApp.onCreate`; one non-exported `org.local.x2.PreferencesActivity` labelled `x2_preferences_title`. Four output-local capability markers start false, one per optional group. Only selected groups set their own marker. Neither persisted keys nor a previous patch run can install a group.
- [ ] **Entries (18):** insert one visible, focusable `x2.preferences` action in each of `activity_choose_product` (scroll content above the `iv_u1` group) and `x_activity_x2_setting` (by `tv_backup`). Attach once in `ChooseProductActivity.bindEvent` after the base call and `X2SettingActivity.bindUI` at the `tv_hub_name` binding. Both open **Privacy Preferences**. Preserve one binding per `tv_check`, `tv_backup`, `tv_hubgujian` and their three distinct `onClick` cases. Inserting preferences alone must not relabel backup or change any of those actions.
- [ ] **Resources (18, 23):** require each selected `x2_*` key, including dynamic labels, notices and placeholders, once and nonempty in default, `en-rUS`, `de`, `fr`, `ja-rJP`, `zh-rCN`, `zh-rTW`. Reject missing, duplicate, malformed or mismatched formats. Verify baseline copy, screen rotation, resume, back, reset cancellation/confirmation, large text, RTL and keyboard access. Opening the screen triggers no feature request.
- [ ] **Storage:** use private `org.local.x2.preferences`, integer `schema_version=1` and the eight Boolean keys below. Preserve valid choices across upgrades. Unknown, null, uninitialized and uninstalled lookups deny access. Initialize/repair/reset only installed keys; leave absent and unrelated values untouched. Hide absent groups rather than showing disabled rows.

## Manual updates

Owns `app` and `firmware` (each **Manual** = `true`, **Off** = `false`), not the baseline's polling suppression. Omitted: retain functional explicit stock actions, with no policy guards or rows. Exercise all four mode pairs.

- [ ] **App (18, 20):** `X2SettingActivity.onClick` branch `tv_check → APPUPDATELOG → execute` and its result. `AppUpdateLogDialog.onViewCreated` binds `btn_queding` to `oO00OO0O.onClick`. One deliberate check shows notes; dismissal only. No market intent, automatic download or installation. Off blocks the request and an already pending result.
- [ ] **Firmware entry (18, 20):** `tv_hubgujian → FirmwaresActivity`; `cv`, `dv`, `ev` click cases open `RemoteFirmwaresActivity`, `RepeaterFirmwaresActivity`, `WbFirmwaresActivity` respectively (four entries). Resolve each screen's release path by `GETFIRMWARES → post → execute` in the initialization flow (`OooOoO0` for the hub, `initData` for the others) and its separate action in `onClick`. Require one explicit check button and one click-to-lookup path per screen, not duplicate buttons after refresh. Viewing alone makes zero requests; checking does not authorize upgrading.
- [ ] **Follow-ups (20):** guard `FirmwaresActivity.OooOoO` GET, remote `OooOoO` check and `OooOoO0` tip, two `so.OooO0Oo` arms (`CHECKFIRMWAREUPGRADE`, `X2RepeaterUpradeActivity`), `u2.OooO0Oo → X2HubUpgradeActivity`, `i20.OooO0Oo → WbUpradeTipActivity` and the `X2RemoteTipActivity` / `WbUpradeTipActivity` confirmation clicks. Require a separate affirmative firmware action and recheck before dispatch and continuation. Disable while pending: no next request, dialog or upgrade launch. Test without Catalogues; `i20.onSuccess` IR work is not owned here. Never install firmware as a test.

## IR & Bluetooth catalogues

Owns `ir` and `bt`, both **On** initially. Omitted: interactive stock catalogues with baseline deferral, no `Catalogue` linkage. For every request below test the enabled path, disabled entry, cancellation, retry after disabling and late completion. Run all four IR/BT combinations; disabling either must leave the other usable.

- [ ] **Entry:** `SelectDeviceMethodActivity` and `SelectDeviceMethod2Activity` each offer `SelectBrandActivity`, `ChooseRegionActivity` and learning. `SelectDeviceTypeActivity.onClick` has two BT destinations (`BtBrandsActivity`, `BtDeviceActivity`). Gate the corresponding online routes only. With IR Off, `LearnChooseTypeActivity.initData` must bypass `GETTYPES`, cache and database, supply a generic `TypeBean` with ID `"1"` and reach `LearnPowerActivity`; verify `LearnListActivity` still accepts it.
- [ ] **Fixed-origin dispatch (21):** three BT requests: `BtBrandsActivity.initData → GETBRANDSBYTYPE`, `BtDeviceActivity.initData → GETBT`, `oOOO00Oo.OooO00o → GETBTCODEID`. Nine IR requests: `d30.OooO00o` (`GETALLBRANDS`/`GETALLXBRANDS` share one dispatch), `SelectModelActivity` (`GETALLMODELS`), `IrTestChooseTypeActivity` (`GETTYPESBYBRANDID`), `IrCheckCodeActivity` (`api/decode_keys/` and `GETCODEMSG`, two), `LearnChooseTypeActivity` and `DialogUtils.showTypesDialog` (`GETTYPES` each), `ShareCodeActivity` (`GETTYPES` and `GETALLBRANDS`, two). Guard `h50.onClick → ShareCodeActivity` too. Require one origin-aware retry wrapper per dispatch, no direct unguarded `Request.execute`.
- [ ] **Matching (20, 21):** isolate the X2 `ee.onClick` calls to `getAllRemoteIds` and `groupKeyNotWork` and `fe.onClick → keyIsWorking`; leave U-series siblings intact. Match RemoteTec region, device and brand loaders once each; `InteractiveSearch` in `TecTestActivity.initData`, its click handler and `aa0.onClick` (three), `PrepareInteractiveSearch` in `o50`, `GetMasterKey` in `o000O00O.onClick` and **`i20.onSuccess`** (two). Cover one IR dispatch in each of eight `RemoteTec` methods: `GetMasterKey`, `GetServerTimestamp`, `GetSupportedBrand`, `GetSupportedDevice`, `GetSupportedRegion`, `InteractiveSearch`, `PrepareInteractiveSearch`, `UserRegister`. No continuation after IR is disabled.
- [ ] **Shared download and repair (21):** four `IrFillDeviceMsgActivity` producers: `IrCheckCodeActivity` and `IREmitterSettingsEActivity` pass `codeType=1` (IR); `oOOO00o0.OooO0O0` and `BtBrandsActivity.OooOoO0` pass `3` (BT). Follow the extra through `initData` to both `onClick` downloads (`api/decode_keys/`, `GETCODEMSG`). Follow `DeviceBean.codeType` from `KeyEditActivity.onClick` into `FixKeyDialog.onViewCreated → FILTERFIXCODE` and `ee.onClick → GETFIXCODE`. Four dynamic dispatches must retain the original key through retries and results. Reject missing, unknown or swapped origins; never infer IR by default.

## Lighting integrations

Owns `hue`, `govee`, `lifx`, all **Off** initially. Omitted: stock integrations, including online discovery; no switches or late-result guards from this option.

- [ ] **Hue (19, 22):** two `initData` GETs for `https://discovery.meethue.com/` in `WfDevicesActivity` and `SetIpActivity`, plus **`q40.onSuccess`** before constructing the local `http://` follow-up. On permits online discovery. Off or disabled while waiting blocks discovery or the late follow-up, not `discoverServices` in `onResume`/`initData`, `handleEvent`, manual IP or existing local control.
- [ ] **Govee and LIFX (22):** isolate two `qj0.onClick` destinations. Govee owns `ng.onClick → developer-api.govee.com` and `og.onSuccess`; LIFX owns `kp.onClick → https://cloud.lifx.com`. Propagate two distinct `vendorSetup` values to `LightMsgActivity`; recheck the corresponding policy at its single save path to `IrSynCodeMsgActivity`. Each enabled vendor can complete setup independently. Off, a late response or disabling before save must not advance that vendor; keep unrelated local saves.
- [ ] **Input handling:** one masked, state-saving-disabled input in each of `GoveeActivity.bindUI` and `LifxActivity.bindUI`. Verify rotation does not persist input, no sensitive log/print output, and Govee redirects are disabled before attaching request headers. Test each vendor independently of Hue.

## Encrypted local backup & restore

Owns `backup`, initially **On**. Omitted: preserve `tv_backup`'s stock `@string/x_backup` label and `BackupListActivity` action, which **may use cloud backup**. Installed but Off: block local entry and work, never fall back to cloud.

- [ ] **UI (18, 23):** replace only that row and its `X2SettingActivity.onClick` case with `x2_local_backup` and `BackupActivity.open`. Add one non-exported `org.local.x2.BackupActivity`. Require enabled policy and connected X2 at entry and during work. Android open/create document picker cancellation, disconnect or disabled policy must not trigger a write, server path or factory reset.
- [ ] **Bridge (23):** four added adapter types: reflective `org.local.x2.StockHub` and `Call`, `Pages`, `Sets`. Require one implementation of each `HubPort` operation (`identity`, `read`, `write`, `sync`, `cancel`) and both `Reply` outcomes (`done`, `failed`). Validate unique typed host definitions for `p90.OooO00o → q90.OooO0Oo:Z`, `d5.OooO00o → s10.OooOOOO()Z` and the `HubBean` cast with `mac`, `hardware_version`, `firmware_version`. Prove read-only identity first. Reject missing/ambiguous descriptors, empty identity, wrong hardware, concurrent work or stale listener; no host stubs or copied implementations in output.
- [ ] **Transport:** bind `PowerStateGets.get` plus seven paged `XGets` categories (devices, activities, keys, macros, mappings, sort, source). Validate `StockHub$Sets.encode → X2Frames.edit/input` and `SocketUtils.snyAll` with its own listener. Serialize operations, acknowledge once, detach on cancellation. Check edit frame opcodes 7→8 and 55→56, checksums and split input frames. Fail closed on timeout, missing page, rejected write or read-back mismatch; do not sync after failure.
- [ ] **Restore:** validate canonical X2 schema 1, hardware 3, device types 1/3/29/30 and learned key type 13. Redact unsupported/credential-bearing records; never reconstruct their contents. Validate keys, both press mappings, macro references, order, input and power data. Plan devices before activities, preserve unrelated records and retained IDs, and enforce 50 devices and 50 activities separately. No silent deletion, automatic apply or reset. Require a separate verified safety file, explicit confirmation and immediate target re-read before writes; read back before sync. On interruption report acknowledgements and require a new preview.

## Account-free setup

Owns legacy 09, 15 and 16. Optional, **unselected by default**, with no runtime controls and no preferences implementation. Omitted: fully stock sign-in, token refresh and provisioning copy, as required [above](#private-sofabaton-migration-contract). Selected: all three effects below, compile-time only. A real login still overwrites the seeded session and the stock refresh success path is untouched.

- [ ] **Local session (09):** one `WelcomeActivity.initData(Landroid/os/Bundle;)V`, matched by owner and signature, six registers, no inbound labels at entry, stock first instruction `const-string p1, "Altas WelcomeActivity initData "`. Insert the seed once at index zero: read `esp_email` through `DataHelper.getStringSF` and, only when empty, write `esp_email=owner@x2.local` and `esp_userid=x2-local-owner` through `setStringSF`, then fall through to the original first instruction. No other method, preference key or launch routing changes: `s10.OooO0o0()` and the login/chooser dispatch stay stock and reachable.
- [ ] **Offline hub setup (15):** one `o0OO0O0.error(I)V` with no exception handlers. In the default arm (`check-cast p0, SetupHubTwoActivity`, no inbound labels) and the re-setup arm (`check-cast p0, NetTipActivity`, carrying the switch-target label), keep the cast and the `sget p1` state load, then replace exactly the fifteen stock instructions — six `setStringSF` wipes, one `setIntergerSF`, the `rainmaker://` intent build and `startActivity`, and `return-void` — with the stock `s00` navigation to `NetHubActivity`: six instructions, plus the `0x3e9` marker `Ls00;->OooO0o0:I` pair in the re-setup arm. Removed instructions carry no labels; the switch payload and sibling arms 0, 2, 3 and 4 and the whole `success` method stay byte-identical to stock.
- [ ] **Provisioning copy (16):** reword `error_prov_step_4`, `error_prov_step_5` and `error_provisioning` in each of the seven locales, matching the exact stock text before replacing. No resource is added, renamed or removed; all 11,455 original IDs survive and the strings stay exclusive to the provisioning screen.

## Synthetic compatibility fixtures

These are test data, not user settings or personal archives. The preview counts below are expected results, not hardware observations.

### Preferences

- **Fresh, all installed:** empty private store → integer `schema_version=1`, `app=firmware=ir=bt=backup=true`, `hue=govee=lifx=false` (nine entries). Changing any one control must survive recreation without changing another.
- **Upgrade:** start from those defaults, set `schema_version=0`, `app=false`, `hue=true`, `ir="false"` (string), `govee=1` (integer), remove `backup`, add `telemetry=true`. Expect schema 1, retained `app=false` and `hue=true`, repaired `ir=true`, `govee=false`, `backup=true`. `telemetry` remains stored but can never enable reporting. Reset restores the eight defaults, not a cleared file.
- **Omit/re-add:** save `bt=false`, omit Catalogues, reset installed groups, then re-add Catalogues. While omitted there are no IR/BT rows or active markers; the saved `bt=false` must return. A stale key alone must not enable a feature.

### Encrypted v1 reader inputs

Decode each Base64 block separately, ignoring line breaks. Both were produced in memory with the legacy `Archive.write` and decoded with `Archive.read` and `Snapshot.decode`. Test-only passphrase: `fixture only`. Synthetic identity: `fixture|3|16`; only the hashed hub identifier is serialized. Use an empty simulated target `second|3|16`. No fixture requires a real hub.

**Empty** — 190 bytes, SHA-256 `2206ee12315e08968531e063d9dd2aa4e98a24f67e0dc5b87a35364e59393f1b`. Expect `items=[]`, all seven preview counters zero, no writes and Apply unavailable.

```text
WDJBUgEAAACJU33U2jp3CLuL4ook4pMG0HeR56zyzT7LoRo8GUTbhH3X8EhRgIkUxpokccRJ6OOb
L3Wi0hT58nawtlmywMJIEOIunsKhkM8KuKcN17AxUOyOsfAMrhOUupWMzcHVXarHYcwSWM5rkTZs
/lkPUmCxn9fJyFSsOPnsGWwNSegG1JxPI7UPI77atN54yyBVFIyEQbwLvRfSh007K+j8faToMOa7
O0RQnlcNifYTmq6LKtBSw1noXQ==
```

**Excluded device** — 265 bytes, SHA-256 `7a10ee88dabd2dd94e8f7a0fae3e2f47715a54c468fdc8bc8aa0d7bb9b6f2a6f`. Expect device 1, library type 28, `excluded=true`, no name or command data. Preview `Unsupported: 1`, all other counters zero, no writes and Apply unavailable.

```text
WDJBUgEAAADUn/1lD65mqIqdJ/Wbv9mluQBAo2zscTo1alELuOWy0EKkYGj2TgwjUcdHHRrLkObn
d9G1qwsNu0HCN9FkiSKm8VvcSCLbEzIBmmySt9rcgstGGBDQyjHBNk2jpE9JRm1isfuku7CukZD+
w8qG/SY3vaLSZgxv6aAZTQoIDYRKN3T0TeLSVX97ftPfICeQ1NoWCJxtATPkyxj/up0wv+fM/hmm
3T0ZyBmbz4hcwgchwjnU6q9kZiDoql3BHB6nVOusSaAH4HYxIwjezf/FECUbk4oZTPrJyJyTntEV
/Uw+rP1UulTyv1QcGjQ9/gqDYqpL1JfQVRLjDg2m8m3GjC7zbw==
```

- [ ] Preserve `.x2backup` v1: 37-byte authenticated header (`X2AR`, version byte 1, big-endian 32-bit plaintext length, 16-byte salt, 12-byte nonce), PBKDF2-HMAC-SHA256 (600,000 iterations, 256 bits), AES-GCM with 16-byte tag, EOF, 16 MiB plaintext limit. Use fresh randomness for exports; compare decoded records, not ciphertext. Test old inputs in the new reader and new exports with the legacy reader tests. Wrong password, altered record, truncation, trailing bytes, invalid length/schema, bad hex, duplicate IDs, dangling references and cycles must fail before apply.
- [ ] **Positive merge (`MergeTest`):** source learned device 3/key 4 and activity 102; target matching device 6/key 9 with identical learned data `1201`. Map both presses and macro references to 6/9, allocate activity 101, leave target IDs intact. Re-preview against the planned result: `Unchanged: 2`, zero writes. A same-profile rename of device 7 schedules one `editDevice`, retaining target-only keys and unrelated device 8.
- [ ] **Conflict and interruption (`MergeTest`):** two candidate devices for source 7 → `Conflict: 1`, no writes until resolved. Explicitly match, keep, add or skip; reject a full target, incompatible dependency or changed target. Preview always performs zero writes. Simulate safety-provider failure and identity drift before apply (zero writes), failure on write two (one acknowledged, no sync), and ignored writes (read-back fails, no sync).

## Cross-feature checks still required

- [ ] Test all 32 effective nonempty selections (baseline plus every subset of five options), zero selection, implicit baseline when selecting each option alone, default all, shuffled order and two runs in one process. Check exact group visibility, defaults, baseline invariants, omitted actions and no stale capabilities. Include Updates without Catalogues, baseline without Lighting, preferences without Backup and Account-free setup without the preferences implementation.
- [ ] Inspect merged DEX and resources: unique definitions, resolved hook signatures including reflection, no packaged stubs, no fixed DEX count or placement, correct activity exposure, stable original IDs, ZIP integrity, uncompressed native libraries aligned to 16 KiB and `resources.arsc` aligned to four bytes. Verify package, version and output signature independently.
- [ ] Run host and Android checks (API 26 and current), clean-build comparisons and client/device acceptance separately. Automated restore writes use a fake hub. On approved hardware start with export and preview only; actual writes require explicit authorization and a disposable configuration. Cutover and publication remain pending.
