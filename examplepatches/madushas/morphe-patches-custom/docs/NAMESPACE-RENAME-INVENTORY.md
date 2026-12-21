# `app.template` namespace rename inventory

Code namespace `app.template` is intentionally **not** renamed in the 2026-12-19 audit. Renaming touches smali class names, manifest entries, extension APIs, settings keys, scripts and documentation; this file is the pre-rename reference inventory.

Snapshot generated 2026-12-19 from the working tree (tracked + untracked audit files, excluding build outputs). Full line-level list: [`namespace-rename-references.tsv`](namespace-rename-references.tsv).

## Counts

| Category | Files | References |
|---|---:|---:|
| Patch main Kotlin | 160 | 572 |
| Extension main Java/Kotlin | 64 | 101 |
| Patch tests | 33 | 67 |
| Extension tests | 15 | 17 |
| Docs | 8 | 12 |
| CI / scripts / tools | 2 | 3 |
| Other | 2 | 2 |

**Total:** 284 files, 774 references (regex `app[./]template|Lapp/template|app/template`).

## What must change in a real rename

- `patches/src/main/kotlin/app/template/...` package directories and every `Lapp/template/...;` smali descriptor embedded in patch code.
- `extensions/extension/src/main/java/app/template/...` package directories and extension class names referenced by patches/smali.
- Manifest entries, settings SharedPreferences/status keys, and extension hook strings (search the TSV for `Lapp/template/` and `app.template.`).
- Tests and fixtures that assert the current package/class strings; docs/scripts that mention the class names.
- Keep a compatibility strategy (old settings keys migration / old extension class alias) if existing patched apps must upgrade in place.

## Enumeration command

```bash
rg -n 'app[./]template|Lapp/template|app/template' -g '!build/**' -g '!.gradle/**'
```

## Files by category

### Patch main Kotlin

- `patches/src/main/kotlin/app/template/patches/glassdoor/ads/RemoveAdsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/glassdoor/pairip/BypassPairIpPatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/glassdoor/pairip/FixSplashThemePatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/glassdoor/trackers/DisableAppsFlyerPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/glassdoor/trackers/DisableTrackerComponentsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/hutch/HutchFingerprints.kt` — 1
- `patches/src/main/kotlin/app/template/patches/hutch/ads/RemoveAdsPatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/hutch/security/DisableSecurityChecksPatch.kt` — 15
- `patches/src/main/kotlin/app/template/patches/hutch/security/DisableSslPinningPatch.kt` — 6
- `patches/src/main/kotlin/app/template/patches/hutch/trackers/DisableTrackersPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/jooble/ads/RemoveAdsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/jooble/trackers/DisableAppsFlyerPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/jooble/trackers/DisableTrackersPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/materialcapsule/MaterialCapsuleFingerprints.kt` — 1
- `patches/src/main/kotlin/app/template/patches/materialcapsule/ads/RemoveAdsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/materialcapsule/pairip/BypassPairIpPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/materialcapsule/premium/MockProPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/materialcapsule/trackers/DisableTrackersPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/mydialog/MyDialogFingerprints.kt` — 1
- `patches/src/main/kotlin/app/template/patches/mydialog/MyDialogKeys.kt` — 1
- `patches/src/main/kotlin/app/template/patches/mydialog/MyDialogVersion.kt` — 1
- `patches/src/main/kotlin/app/template/patches/mydialog/RuntimeGates.kt` — 7
- `patches/src/main/kotlin/app/template/patches/mydialog/power/Fingerprints.kt` — 1
- `patches/src/main/kotlin/app/template/patches/mydialog/power/HiddenFlagsPatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/mydialog/power/MyDialogThemePatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/mydialog/power/PreviewPowerPlanOffersPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/mydialog/power/RemoveAiFabPatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/mydialog/security/DisableSecurityChecksPatch.kt` — 8
- `patches/src/main/kotlin/app/template/patches/mydialog/security/DisableSslPinningPatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/mydialog/security/Fingerprints.kt` — 2
- `patches/src/main/kotlin/app/template/patches/mydialog/security/InspectTrafficPatch.kt` — 7
- `patches/src/main/kotlin/app/template/patches/mydialog/security/SimAccessFixPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/mydialog/security/SpoofAppSignaturePatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/mydialog/settings/MyDialogSettingsPatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/mydialog/settings/MyDialogTrafficCapturePatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/mydialog/trackers/DisableAppsFlyerPatch.kt` — 9
- `patches/src/main/kotlin/app/template/patches/mydialog/trackers/DisableCleverTapPatch.kt` — 12
- `patches/src/main/kotlin/app/template/patches/mydialog/trackers/DisableFirebasePerfPatch.kt` — 12
- `patches/src/main/kotlin/app/template/patches/mydialog/trackers/DisableTrackersPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/mydialog/trackers/Fingerprints.kt` — 1
- `patches/src/main/kotlin/app/template/patches/mydialog/trackers/HardenBeaconsPatch.kt` — 10
- `patches/src/main/kotlin/app/template/patches/mydialog/trackers/MyDialogTelemetryPermissions.kt` — 1
- `patches/src/main/kotlin/app/template/patches/mydialog/trackers/RemoveTelemetryPermissionsPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/nikerunclub/NikeRunClubFingerprints.kt` — 1
- `patches/src/main/kotlin/app/template/patches/nikerunclub/ads/RemoveAdsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/nikerunclub/oidc/NikeObfuscatorGateBypassPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/nikerunclub/theme/AppWideDarkThemePatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/nikerunclub/theme/EnableDarkModePatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/nikerunclub/trackers/DisableTrackerComponentsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/nikerunclub/trackers/DisableTrackersPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/pdb/PdbFingerprints.kt` — 1
- `patches/src/main/kotlin/app/template/patches/pdb/ads/RemoveAdsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/pdb/branding/FixAppIconPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/pdb/limits/VisitorLimitPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/pdb/manifest/PdbStandaloneInstallPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/pdb/pairip/BypassPairIpPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/pdb/premium/UnlockPremiumPatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/pdb/soul/ProfileChatAnchors.kt` — 1
- `patches/src/main/kotlin/app/template/patches/pdb/soul/ProfileChatEntryPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/pdb/soul/SoulLikeHookPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/pdb/trackers/DisableTrackersPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/pdb/tweaks/FeatureMenuPatch.kt` — 8
- `patches/src/main/kotlin/app/template/patches/pdb/tweaks/MmkvRelocatePatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/pdb/ui/HomeBubblePatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/pdb/ui/IdsEverywherePatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/pluralsight/pairip/BypassPairIpPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/pluralsight/trackers/DisableTrackerComponentsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/pluralsight/trackers/DisableTrackersPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/runna/RunnaKeys.kt` — 2
- `patches/src/main/kotlin/app/template/patches/runna/premium/DebugLoggingPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/runna/premium/Fingerprints.kt` — 1
- `patches/src/main/kotlin/app/template/patches/runna/premium/RunnaResponseRewritesPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/runna/premium/UnlockPremiumPatch.kt` — 7
- `patches/src/main/kotlin/app/template/patches/runna/settings/RunnaRuntimeGates.kt` — 3
- `patches/src/main/kotlin/app/template/patches/runna/settings/RunnaSettingsPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/runna/settings/RunnaSwitchControlPatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/runna/shared/Constants.kt` — 1
- `patches/src/main/kotlin/app/template/patches/runna/shared/CustomAppNamePatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/runna/shared/DisableExpoUpdatesPatch.kt` — 7
- `patches/src/main/kotlin/app/template/patches/runna/shared/ExtractNativeLibsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/runna/shared/FixFirebasePatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/runna/shared/RemoveExpoDevToolsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/runna/shared/RunnaOverlayColoursPatch.kt` — 6
- `patches/src/main/kotlin/app/template/patches/runna/shared/RunnaRuntimeThemePatch.kt` — 6
- `patches/src/main/kotlin/app/template/patches/runna/shared/RunnaShareOverlayPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/runna/shared/RunnaStringOverridesPatch.kt` — 6
- `patches/src/main/kotlin/app/template/patches/runna/shared/RunnaTtsPromptPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/runna/trackers/DisableAdPermissionsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/runna/trackers/DisableAnalyticsComponentsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/runna/trackers/DisableFacebookEventsPatch.kt` — 7
- `patches/src/main/kotlin/app/template/patches/runna/trackers/DisableFirebaseAnalyticsPatch.kt` — 8
- `patches/src/main/kotlin/app/template/patches/runna/trackers/DisableIntercomEventsPatch.kt` — 7
- `patches/src/main/kotlin/app/template/patches/runna/trackers/DisableJsEventsPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/runna/trackers/DisableTrackersPatch.kt` — 7
- `patches/src/main/kotlin/app/template/patches/shared/Assertions.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/BytecodeUtils.kt` — 4
- `patches/src/main/kotlin/app/template/patches/shared/Constants.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/FreeRegisterProvider.kt` — 7
- `patches/src/main/kotlin/app/template/patches/shared/HashUtils.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/HermesPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/shared/HexPatchBuilder.kt` — 2
- `patches/src/main/kotlin/app/template/patches/shared/LibraryHermesPatch.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/MemoryUtils.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/MethodExtensions.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/PairIp.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/PairIpStringLogger.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/PatchLog.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/RegisterLiveness.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/ReplaceStringPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/shared/ResourceMappingPatch.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/ResourceUtils.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/StringInstructions.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/cert/CertExtractor.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/drm/SpoofDrmPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/shared/firebase/SpoofFirebaseCertHashPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/shared/gms/Fingerprints.kt` — 1
- `patches/src/main/kotlin/app/template/patches/shared/gms/GmsCoreSupportPatch.kt` — 9
- `patches/src/main/kotlin/app/template/patches/shared/installer/SpoofInstallSourcePatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/shared/signature/SpoofSignatureVerificationPatch.kt` — 6
- `patches/src/main/kotlin/app/template/patches/shima/ads/RemoveAdsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/shima/pairip/BypassPairIpPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/shima/premium/UnlockProPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/shima/trackers/DisableTrackersPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/skillshare/SkillshareFingerprints.kt` — 1
- `patches/src/main/kotlin/app/template/patches/skillshare/ads/RemoveAdsPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/skillshare/premium/UnlockPremiumPatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/skillshare/trackers/DisableBlueshiftPatch.kt` — 6
- `patches/src/main/kotlin/app/template/patches/skillshare/trackers/DisableTrackersPatch.kt` — 9
- `patches/src/main/kotlin/app/template/patches/strava/emulator/ExtractNativeLibsPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/strava/premium/UnlockSubscriptionPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/strava/privacy/RemoveTelemetryManifestPatch.kt` — 5
- `patches/src/main/kotlin/app/template/patches/strava/privacy/RemoveTelemetryPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/strava/settings/ExtraSettingsPatch.kt` — 7
- `patches/src/main/kotlin/app/template/patches/strava/settings/ExtraSettingsResourcePatch.kt` — 8
- `patches/src/main/kotlin/app/template/patches/strava/settings/FeatureSwitchOverridesPatch.kt` — 7
- `patches/src/main/kotlin/app/template/patches/strava/settings/FeatureSwitchPanelPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/strava/settings/InternalToolsManifestPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/strava/settings/InternalToolsPatch.kt` — 7
- `patches/src/main/kotlin/app/template/patches/strava/shared/AccentPresets.kt` — 1
- `patches/src/main/kotlin/app/template/patches/strava/shared/Constants.kt` — 1
- `patches/src/main/kotlin/app/template/patches/strava/shared/MethodExtensions.kt` — 2
- `patches/src/main/kotlin/app/template/patches/strava/shared/StravaGateHelpers.kt` — 2
- `patches/src/main/kotlin/app/template/patches/strava/shared/StravaTargets.kt` — 1
- `patches/src/main/kotlin/app/template/patches/strava/theme/StravaThemePatches.kt` — 4
- `patches/src/main/kotlin/app/template/patches/strava/upsell/RemoveDataPeekUpsellPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/strava/upsell/StravaCelebrationPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/strava/upsell/StravaModularUpsellPatch.kt` — 4
- `patches/src/main/kotlin/app/template/patches/strava/upsell/StravaModularUpsellRules.kt` — 2
- `patches/src/main/kotlin/app/template/patches/strava/upsell/StravaModuleLoggingGuardPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/strava/upsell/StravaPredictionsPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/strava/upsell/StravaSettingsUpsellPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/strava/upsell/StravaSuperUserPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/strava/upsell/StravaUpsellScreenPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/strava/upsell/StravaUpsellSheetPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/universal/pinning/OverrideCertificatePinningPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/universal/privacy/PrivacyPermissionsPatch.kt` — 2
- `patches/src/main/kotlin/app/template/patches/universal/root/DisableRootChecksPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/welovedeals/ads/RemoveAdsPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/welovedeals/pairip/BypassPairIpPatch.kt` — 3
- `patches/src/main/kotlin/app/template/patches/welovedeals/premium/UnlockPremiumPatch.kt` — 4

### Extension main Java/Kotlin

- `extensions/extension/src/main/java/app/template/extension/extension/GmsCoreSupportPatch.java` — 1
- `extensions/extension/src/main/java/app/template/extension/extension/PairIpSpoof.java` — 1
- `extensions/extension/src/main/java/app/template/extension/extension/SignatureHookApp.java` — 1
- `extensions/extension/src/main/java/app/template/extension/extension/SpoofPackageManager.java` — 1
- `extensions/extension/src/main/java/app/template/extension/extension/StravaAccentHelper.java` — 1
- `extensions/extension/src/main/java/app/template/extension/extension/StravaExtraHelper.java` — 2
- `extensions/extension/src/main/java/app/template/extension/extension/StravaExtraSettingsActivity.java` — 3
- `extensions/extension/src/main/java/app/template/extension/extension/StravaFeatureSwitchActivity.java` — 1
- `extensions/extension/src/main/java/app/template/extension/extension/StravaFeatureSwitches.java` — 1
- `extensions/extension/src/main/java/app/template/extension/extension/StravaLockInitProvider.java` — 1
- `extensions/extension/src/main/java/app/template/extension/extension/StravaTouchLock.java` — 1
- `extensions/extension/src/main/java/app/template/extension/mydialog/MyDialogEntry.java` — 1
- `extensions/extension/src/main/java/app/template/extension/mydialog/MyDialogHooks.java` — 3
- `extensions/extension/src/main/java/app/template/extension/mydialog/MyDialogSettings.java` — 1
- `extensions/extension/src/main/java/app/template/extension/mydialog/MyDialogSettingsActivity.java` — 5
- `extensions/extension/src/main/java/app/template/extension/mydialog/MyDialogSettingsStatus.java` — 1
- `extensions/extension/src/main/java/app/template/extension/mydialog/MyDialogSettingsText.java` — 1
- `extensions/extension/src/main/java/app/template/extension/mydialog/MyDialogShortcut.java` — 1
- `extensions/extension/src/main/java/app/template/extension/mydialog/MyDialogThemeRuntime.java` — 4
- `extensions/extension/src/main/java/app/template/extension/mydialog/MyDialogTrafficCapture.java` — 1
- `extensions/extension/src/main/java/app/template/extension/mydialog/MyDialogTrafficLog.java` — 1
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbBubble.java` — 3
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbDatabase.java` — 1
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbExtrasActivity.java` — 3
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbIcons.java` — 1
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbInitProvider.java` — 1
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbLimits.java` — 1
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbMenu.java` — 1
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbMmkv.java` — 1
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbNav.java` — 1
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbSettings.java` — 1
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbStartup.java` — 1
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbTools.java` — 2
- `extensions/extension/src/main/java/app/template/extension/pdb/PdbUi.java` — 1
- `extensions/extension/src/main/java/app/template/extension/pdb/SettingsEntryHook.java` — 2
- `extensions/extension/src/main/java/app/template/extension/pdb/SoulHistoryActivity.java` — 2
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaAppearanceActivity.java` — 4
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaColourMath.java` — 1
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaColourPickerDialog.java` — 1
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaHooks.java` — 3
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaOverlayColours.java` — 1
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaOverlayPreviewView.java` — 1
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaOverlayRuntime.java` — 2
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaProfileEntry.java` — 1
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaReferCardHijack.java` — 1
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaReferCardLogic.java` — 1
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaSettings.java` — 2
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaSettingsActivity.java` — 5
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaSettingsStatus.java` — 1
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaSwitchControl.java` — 2
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaSwitchControlReceiver.java` — 4
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaThemePalette.java` — 2
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaThemePreviewView.java` — 1
- `extensions/extension/src/main/java/app/template/extension/runna/RunnaThemeRuntime.java` — 2
- `extensions/extension/src/main/java/app/template/extension/shared/settings/EffectiveSetting.java` — 1
- `extensions/extension/src/main/java/app/template/extension/shared/settings/MorpheSettings.java` — 1
- `extensions/extension/src/main/java/app/template/extension/shared/settings/MorpheSettingsActivity.java` — 2
- `extensions/extension/src/main/java/app/template/extension/shared/settings/MorpheTheme.java` — 1
- `extensions/extension/src/main/java/app/template/extension/shared/settings/RuntimeSettings.java` — 1
- `extensions/extension/src/main/java/app/template/extension/shared/settings/Setting.java` — 1
- `extensions/extension/src/main/java/app/template/extension/shared/settings/SettingsBackup.java` — 1
- `extensions/extension/src/main/java/app/template/extension/shared/settings/SettingsStore.java` — 1
- `extensions/extension/src/main/java/app/template/extension/shared/settings/SharedPreferencesSettingsStore.java` — 1
- `extensions/extension/src/main/java/app/template/extension/shared/settings/StartupRecovery.java` — 1

### Patch tests

- `patches/src/test/kotlin/app/template/ExtensionDex.kt` — 1
- `patches/src/test/kotlin/app/template/ExtensionDexTest.kt` — 2
- `patches/src/test/kotlin/app/template/patches/hutch/HutchReanchorTest.kt` — 7
- `patches/src/test/kotlin/app/template/patches/materialcapsule/MaterialCapsuleTargetsTest.kt` — 2
- `patches/src/test/kotlin/app/template/patches/mydialog/MyDialogFabPatchTest.kt` — 2
- `patches/src/test/kotlin/app/template/patches/mydialog/MyDialogPermissionsPatchTest.kt` — 2
- `patches/src/test/kotlin/app/template/patches/mydialog/MyDialogSettingsSliceTest.kt` — 6
- `patches/src/test/kotlin/app/template/patches/mydialog/power/PreviewPowerPlanOffersPatchTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/nikerunclub/oidc/NikeObfuscatorGateBypassPatchTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/pdb/PdbReanchorTest.kt` — 4
- `patches/src/test/kotlin/app/template/patches/runna/RunnaCustomisationOptionsTest.kt` — 5
- `patches/src/test/kotlin/app/template/patches/shared/AssertionsTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/shared/HermesPatchTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/shared/MethodExtensionsTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/shared/RegisterLivenessTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/shared/StringInstructionsTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/shared/cert/CertificateStateTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/shared/gms/GmsCoreManifestHelpersTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/shared/signature/SignatureStateTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/strava/FeatureSwitchOverridesWrapperTest.kt` — 4
- `patches/src/test/kotlin/app/template/patches/strava/GateControlFlowAnalysis.kt` — 1
- `patches/src/test/kotlin/app/template/patches/strava/GateSimulator.kt` — 1
- `patches/src/test/kotlin/app/template/patches/strava/InternalToolsSmaliTest.kt` — 2
- `patches/src/test/kotlin/app/template/patches/strava/RaceBannerCloneTest.kt` — 2
- `patches/src/test/kotlin/app/template/patches/strava/StravaGateFrameTest.kt` — 3
- `patches/src/test/kotlin/app/template/patches/strava/StravaModularUpsellRegisterTest.kt` — 2
- `patches/src/test/kotlin/app/template/patches/strava/StravaModularUpsellRulesTest.kt` — 2
- `patches/src/test/kotlin/app/template/patches/strava/StravaTargets49414Test.kt` — 3
- `patches/src/test/kotlin/app/template/patches/strava/StravaTargetsTest.kt` — 2
- `patches/src/test/kotlin/app/template/patches/strava/shared/StravaSettingsStateTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/universal/pinning/OverrideCertificatePinningPatchTest.kt` — 1
- `patches/src/test/kotlin/app/template/patches/welovedeals/premium/UnlockPremiumPatchTest.kt` — 1
- `patches/src/test/kotlin/util/FingerprintHealth.kt` — 1

### Extension tests

- `extensions/extension/src/test/java/app/template/extension/extension/SignatureHookAppFailOpenTest.java` — 2
- `extensions/extension/src/test/java/app/template/extension/mydialog/MyDialogEntryTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/mydialog/MyDialogSettingsTextTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/mydialog/MyDialogShortcutTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/mydialog/MyDialogThemeRuntimeTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/mydialog/MyDialogTrafficCaptureTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/mydialog/MyDialogTrafficLogTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/runna/RunnaAppearancePreviewTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/runna/RunnaColourMathTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/runna/RunnaOverlayColoursTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/runna/RunnaReferCardLogicTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/runna/RunnaThemePaletteTest.java` — 2
- `extensions/extension/src/test/java/app/template/extension/shared/settings/RuntimeSettingsTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/shared/settings/SettingsBackupTest.java` — 1
- `extensions/extension/src/test/java/app/template/extension/shared/settings/StartupRecoveryTest.java` — 1

### Docs

- `CHANGELOG.md` — 1
- `docs/ARCHITECTURE-UPGRADE.md` — 2
- `docs/AUDIT-2026-12-19.md` — 2
- `docs/DEVLOG.md` — 2
- `docs/NEWAPKS-DEVLOG.md` — 1
- `docs/ROADMAP.md` — 1
- `docs/pdb.md` — 2
- `docs/runna.md` — 1

### CI / scripts / tools

- `scripts/ci-synthetic-apply` — 1
- `tools/pdbverify` — 2

### Other

- `extensions/extension/build.gradle.kts` — 1
- `patches/build.gradle.kts` — 1

