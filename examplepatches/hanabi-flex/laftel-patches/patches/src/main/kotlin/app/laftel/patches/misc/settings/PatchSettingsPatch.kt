package app.laftel.patches.misc.settings

import app.laftel.patches.misc.codepush.codePushPinPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.bundle.SMALI_NEWLINE
import app.laftel.patches.shared.misc.bundle.readHermesBundle
import app.laftel.patches.shared.misc.bundle.requireUniquePatterns
import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.all.misc.hermes.hermesPatch

private const val EXTENSION_CLASS = "Lapp/laftel/extension/settings/PatchSettings;"

/**
 * versionName -> same-length edits of assets/index.android.bundle that turn the
 * "오픈소스 라이센스" row of Laftel's settings screen (SettingMenu) into "패치 설정".
 *
 * The row's onPress becomes `Linking.openURL.bind(Linking, "NOTICE")`: RN's Linking (metro module
 * 454 in 3.124.0, 453 in 3.126.0) calls the IntentAndroid TurboModule with exactly one argument, so the Pressable event is
 * dropped. IntentModule.openURL is hooked below to open the native patch settings screen for
 * "NOTICE". The license page moves into the patch settings screen.
 *
 * The row's label comes from a different literal than the license screen's header (both show
 * the same string: s24285, s24315 in 3.126.0), so that header keeps "오픈소스 라이센스". The license screen has no deep link, so one
 * existing deep link path is pointed at it (TEMPORARY choice: inventory/shorts, findings §8.2);
 * the patch settings screen's license row opens that path.
 *
 * Re-derive for every release: module id, string ids and cache slots are build-specific.
 * Evidence: docs/analysis/findings/2026-12-15-patch-settings.md.
 */
private val SETTINGS_ROW_PATTERNS: Map<String, Set<Pair<String, String>>> = mapOf(
    "3.126.0" to setOf(
        // SettingMenu (function #26414) @42..@88, abs 0x79ab94: as 3.124.0 below, with LoadConstInt r5, 453;
        // r3 = require, r0 = undefined, r17 = the callback. Filler on dead r8 (r9 is live here).
        "5E 05 02 07 6E 05 03 00 05 45 05 05 01 D9 BD 6C 05 05 00 3B 05 09 02 44 06 05 02 F4 09 05 01 00 " +
            "5A 05 04 00 84 04 0E CA 95 6F 11 06 00 04 05" to
            "8C 05 C5 01 00 00 6E 05 03 00 05 44 05 05 0C 6A 45 06 05 01 7D 78 44 04 06 02 53 90 07 77 7E 6F " +
                "11 04 06 05 07 93 08 93 08 93 08 93 08 93 08",
        // SettingMenu @593, abs 0x79adbb: row object {text, onPress} (shape 5273), values 210724
        // ([s24315 "오픈소스 라이센스", null]) -> 199292 ([s24328, null]).
        "02 0C 99 14 00 00 24 37 03 00 52 0C 11 01" to
            "02 0C 99 14 00 00 7C 0A 03 00 52 0C 11 01",
        // String table entries s24327..s24329 @0xcb940: length of s24328 11 -> 5.
        "61 8A 48 1D D5 8A 48 0B 01 8B 48 06" to
            "61 8A 48 1D D5 8A 48 05 01 8B 48 06",
        // s24328 storage @0x32ed86 (UTF-16LE, not shared): "스펙 URL 덮어쓰기" -> "패치 설정" + unused tail.
        "A4 C2 99 D3 20 00 55 00 52 00 4C 00 20 00 6E B3 B4 C5 F0 C4 30 AE" to
            "28 D3 58 CE 20 00 24 C1 15 C8 4C 00 20 00 6E B3 B4 C5 F0 C4 30 AE",
        // deepLinkConfig @440, abs 0x4cdf1c: key "MyShorts" -> s18001 "WebSoftwareLicenseScreen".
        "45 08 07 0F A4 8B 02 07 BB 04 00 00 3C 7E 02 00" to
            "90 08 51 46 93 00 02 07 BB 04 00 00 3C 7E 02 00",
    ),
    "3.124.0" to setOf(
        // SettingMenu (function #26140) @42..@88, abs 0x7914bb: useClearCache() + useCallback(navigate
        // "WebSoftwareLicenseScreen") -> LoadConstInt r6,454; Call2 r6,r4(require),r1,r6; GetByIdShort r6,"default";
        // GetById r7,"openURL"; GetByIdShort r5,r7,"bind"; LoadConstString r8,"NOTICE";
        // Call3 r18,r5,r7,r6,r8; filler on dead r9.
        "5E 06 03 07 6E 06 04 01 06 45 06 06 01 87 B5 6C 06 06 01 3B 06 0A 02 44 07 06 02 F4 08 06 01 00 " +
            "5A 06 05 00 84 05 0F 9F 96 6F 12 07 01 05 06" to
            "8C 06 C6 01 00 00 6E 06 04 01 06 44 06 06 0E 64 45 07 06 01 C8 73 44 05 07 02 48 90 08 6A 7A " +
            "6F 12 05 07 06 08 10 09 09 10 09 09 93 09 93 09",
        // SettingMenu @669, abs 0x79172e: the row object NewObjectWithBufferLong r13, shape 5800
        // {text, onPress}, values 213900 ([s24285 "오픈소스 라이센스", null], shared with the license
        // screen header) -> values 202544 ([s24298, null]); then PutOwnBySlotIdx r13, r18, 1.
        "02 0D A8 16 00 00 8C 43 03 00 52 0D 12 01" to
            "02 0D A8 16 00 00 30 17 03 00 52 0D 12 01",
        // String table entries s24297..s24299 @0xd07b4: length of s24298 11 -> 5.
        "89 D8 49 1D FD D8 49 0B 29 D9 49 06" to
            "89 D8 49 1D FD D8 49 05 29 D9 49 06",
        // s24298 storage @0x33fade (UTF-16LE, not shared): "스펙 URL 덮어쓰기" -> "패치 설정" + unused
        // tail. Its only other use is the staging-only admin config screen (StoreSkeletonConfigSection).
        "A4 C2 99 D3 20 00 55 00 52 00 4C 00 20 00 6E B3 B4 C5 F0 C4 30 AE" to
            "28 D3 58 CE 20 00 24 C1 15 C8 4C 00 20 00 6E B3 B4 C5 F0 C4 30 AE",
        // deepLinkConfig (module init, hasm 510217): key read GetById r8, r7, 15, "MyShorts" (6 B) ->
        // LoadConstString r8, s15749 "WebSoftwareLicenseScreen" + LoadConstUndefined r0 (r0 is
        // undefined throughout). The path inventory/shorts then opens the license screen; the app
        // itself opens MyShortsScreen by route name, never through this path.
        "45 08 07 0F D2 6F 02 07 79 05 00 00 1B 87 02 00" to
            "90 08 85 3D 93 00 02 07 79 05 00 00 1B 87 02 00",
    ),
)

private val settingsRowHermesPatch = hermesPatch {
    val version = packageMetadata.versionName
    val patterns = SETTINGS_ROW_PATTERNS[version]
        ?: throw PatchException("No settings row bundle patterns for version $version")
    requireUniquePatterns(readHermesBundle(), patterns, "Patch settings row")
    patterns
}

/** User-facing patch names, filled during execute and written into the extension in finalize. */
private val appliedPatchNames = linkedSetOf<String>()

/** Lists [name] on the patch settings screen. Call from the execute block of a user-facing patch. */
internal fun registerAppliedPatch(name: String) {
    appliedPatchNames.add(name)
}

/**
 * Internal patch: adds the "패치 설정" row to Laftel's settings and the native patch settings
 * screen it opens. Patches with runtime switches depend on this so the switches are reachable.
 */
internal val patchSettingsPatch = patch {
    dependsOn(sharedExtensionPatch, codePushPinPatch, settingsRowHermesPatch)

    execute {
        // Dependents register their names after this (dependencies execute first).
        appliedPatchNames.clear()

        // Instance method: p0 = IntentModule, p1 = url, p2 = promise.
        IntentModuleOpenUrlFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->isEntryUrl(Ljava/lang/String;)Z
                move-result t0
                if-eqz t0, :original
                invoke-virtual/range { p0 .. p0 }, Lcom/facebook/react/bridge/BaseJavaModule;->getReactApplicationContext()Lcom/facebook/react/bridge/ReactApplicationContext;
                move-result-object t0
                invoke-virtual { t0 }, Lcom/facebook/react/bridge/ReactContext;->getCurrentActivity()Landroid/app/Activity;
                move-result-object t0
                invoke-static { t0 }, $EXTENSION_CLASS->open(Landroid/app/Activity;)V
                sget-object t0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface { p2, t0 }, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
                :original
                nop
            """,
        )
    }

    finalize {
        AppliedPatchesStubFingerprint.method.returnEarly(appliedPatchNames.joinToString(SMALI_NEWLINE))
    }
}

@Suppress("unused")
val patchSettingsScreenPatch = patch(
    name = "Patch settings",
    description = "설정의 '오픈소스 라이센스' 항목을 '패치 설정'으로 바꿉니다. " +
        "패치 설정 화면에서 적용된 패치를 확인하고 기능을 켜고 끌 수 있습니다. " +
        "앱을 시작할 때 GitHub의 패치 저장소를 확인해 새 정식 버전의 바뀐 점과 공지를 창으로 알려 줍니다. " +
        "두 알림은 패치 설정에서 각각 끌 수 있습니다. " +
        "패치 설정 안의 '오픈소스 라이센스' 항목은 라프텔의 라이센스 화면을 엽니다. " +
        "이를 위해 나의 보관함의 루프 화면으로 가는 외부 링크가 라이센스 화면으로 바뀝니다. " +
        "패치 설정 항목이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(patchSettingsPatch)

    execute {
        registerAppliedPatch("Patch settings")
    }
}
