package app.laftel.patches.layout.librarytab

import app.laftel.patches.layout.loop.hideLoopPatch
import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.bundle.registerRuntimeBundleEdits
import app.laftel.patches.shared.misc.bundle.runtimeBundlePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch

/**
 * versionName -> (pattern hex -> same-length replacement hex) for assets/index.android.bundle.
 *
 * 3.124.0 merged the separate 보관함 (library) bottom tab of 3.123.0 into MY. The old library
 * screens were deleted from the bundle, so the tab cannot come back as it was. Instead the Loop
 * tab slot (route "ShortsStack", hidden by Hide Loop) becomes a 보관함 tab that shows
 * MyHistoryScreen (시청 기록), the screen closest to the old tab's first page (최근 본).
 *
 * The route keeps its name "ShortsStack", so every place that compares the route name to it
 * is changed to compare with a string that is never a route name ("inbox": s18704 in 3.124.0, s19463 in 3.126.0).
 *
 * Re-derive for every release: module ids, string ids and literal buffer offsets are
 * build-specific. Evidence: docs/analysis/findings/2026-12-15-inventory-tab.md.
 */
private val LIBRARY_TAB_PATTERNS: Map<String, Set<Pair<String, String>>> = mapOf(
    "3.126.0" to setOf(
        // HackedBottomTabNavigator module factory @153..@167 (abs 0x52a63c): module 4469 is MyHistoryScreen.
        // Same edit as 3.124.0 below.
        "37 01 06 06 5E 06 04 04 6E 06 05 00 06 6E 06 07 00 06 37 01 07 06" to
            "37 01 06 06 8C 06 75 11 00 00 6E 06 05 00 06 10 06 06 37 01 07 06",
        // BottomTabBar label/icon map, literal buffer (2099, 189177) @0x36231d:
        // {name: "루프" s24000, icon: "shorts" i26765} -> {name: "보관함" s23342, icon: "inbox" s19463}.
        "52 9D 5D 33 64 52 C0 5D 8D 68 52 C5 58 61 1F" to
            "52 9D 5D 33 64 52 2E 5B 07 4C 52 C5 58 61 1F",
        // BottomTabBar route filter @0xa065cb: "ShortsStack" i30419 -> "inbox" s19463.
        "90 00 D3 76 19 00 01 00 B1 0A 00" to
            "90 00 07 4C 19 00 01 00 B1 0A 00",
        // ShortsThemedTabBar @0x7fada2: never dark on this tab.
        "90 0B D3 76 17 09 0C 0B B3" to
            "90 0B 07 4C 17 09 0C 0B B3",
        // Tab item @0x9541fc: no Loop badge.
        "90 06 D3 76 94 05 D7 40 01 00 00 07 06" to
            "90 06 07 4C 94 05 D7 40 01 00 00 07 06",
        // TabItem label style factory @198..@330 (abs 0x81fccf, shape 7288, values 110058): same rewrite as
        // 3.124.0 (MQ once, alignSelf i32494 {TABLET: "auto" i25468, DEFAULT: "stretch" i47718}, textAlign
        // i42420 "center" i25448). NewObject is 05 in HBC v99 (04 in v98).
        "02 03 78 1C 00 00 EA AD 01 00 05 06 5E 09 07 06 6E 09 08 01 09 44 09 09 02 19 44 09 09 03 33 8B " +
            "00 0E 5C 06 00 09 01 5E 09 07 06 6E 09 08 01 09 44 09 09 02 19 44 09 09 04 07 8B 00 0A 5C 06 00 " +
            "09 01 52 03 06 00 05 06 5E 09 07 06 6E 09 08 01 09 44 09 09 02 19 44 0A 09 03 33 90 09 88 96 5C " +
            "06 09 0A 01 5E 07 07 06 6E 07 08 01 07 44 07 07 02 19 44 08 07 04 07 90 07 49 66 5C 06 07 08 01 " +
            "52 03 06 01" to
            "02 03 78 1C 00 00 EA AD 01 00 5E 09 07 06 6E 09 08 01 09 44 09 09 02 19 44 0B 09 03 33 44 0C 09 " +
                "04 07 05 06 8B 00 0E 5C 06 00 0B 01 8B 00 0A 5C 06 00 0C 01 52 03 06 00 05 06 90 09 88 96 5C 06 " +
                "09 0B 01 90 09 49 66 5C 06 09 0C 01 52 03 06 01 05 06 90 09 7C 63 5C 06 09 0B 01 90 09 66 BA 5C " +
                "06 09 0C 01 90 0A EE 7E 5C 03 06 0A 01 90 09 68 63 90 0A B4 A5 5C 03 09 0A 01 10 09 09 10 09 09 " +
                "93 09 93 09",
    ),
    "3.124.0" to setOf(
        // HackedBottomTabNavigator module factory @153..@167 (abs 0x532f18): env7 =
        // interop(require(deps[4])) (the Loop stack) -> LoadConstInt r6, 4364; Call2 r6, r5(require),
        // r0, r6; Mov r6, r6. Module 4364 is MyHistoryScreen (an ES module, default export = the
        // screen), so the navigator's `env7.default` is MyHistoryScreen without the interop call.
        "37 01 06 06 5E 06 04 04 6E 06 05 00 06 6E 06 07 00 06 37 01 07 06" to
            "37 01 06 06 8C 06 0C 11 00 00 6E 06 05 00 06 10 06 06 37 01 07 06",
        // BottomTabBar label/icon map, literal buffer (2305, 192787) @0x373ef7:
        // {name: "루프" s23960, icon: "shorts" i26812} -> {name: "보관함" s23303, icon: "inbox" s18704}.
        "52 76 5D 6B 6E 52 98 5D BC 68 52 9C 58 83 02" to
            "52 76 5D 6B 6E 52 07 5B 10 49 52 9C 58 83 02",
        // BottomTabBar route filter `route.name !== "ShortsStack" || isAllowed` @0xa1e885:
        // LoadConstString r0, "ShortsStack" -> "inbox", so the tab is always shown.
        "90 00 1B 72 19 00 01 00 B0 0A 00" to
            "90 00 10 49 19 00 01 00 B0 0A 00",
        // ShortsThemedTabBar @0x7ed30f: dark tab bar while the focused tab is "ShortsStack" with no
        // nested routes (always true for a plain screen) -> compare with "inbox": never dark.
        "90 0B 1B 72 17 09 0C 0B B2" to
            "90 0B 10 49 17 09 0C 0B B2",
        // Tab item @0x948dec: Loop badge when route.name === "ShortsStack" -> compare with "inbox".
        "90 06 1B 72 94 05 D6 40 01 00 00 07 06" to
            "90 06 10 49 94 05 D6 40 01 00 00 07 06",
        // TabItem label style factory @198..@330 (abs 0x80d04b, styles.text, shape 7929): at some
        // densities (smallest width 432dp) the focused "보관함" label wraps to "보관" once its
        // color changes, because the Text box is only as wide as the measured text. Look MQ up
        // once instead of four times and use the freed bytes to add
        // alignSelf {TABLET: "auto", DEFAULT: "stretch"} (full tab width on phones; the tablet
        // row layout keeps its content-width Text) and textAlign "center" (all layouts; it only
        // matters on tablets if a label wraps). Same fontSize/fontWeight as before.
        "02 03 F9 1E 00 00 B1 BC 01 00 04 06 5E 09 07 06 6E 09 08 01 09 44 09 09 02 16 44 09 09 03 2A " +
            "8B 00 0E 5C 06 00 09 01 5E 09 07 06 6E 09 08 01 09 44 09 09 02 16 44 09 09 04 04 8B 00 0A " +
            "5C 06 00 09 01 52 03 06 00 04 06 5E 09 07 06 6E 09 08 01 09 44 09 09 02 16 44 0A 09 03 2A " +
            "90 09 47 94 5C 06 09 0A 01 5E 07 07 06 6E 07 08 01 07 44 07 07 02 16 44 08 07 04 04 90 07 " +
            "F6 62 5C 06 07 08 01 52 03 06 01" to
            // NewObjectWithBufferLong r3, 7929, 113841; r9 = require(deps[6]).MQ;
            // r11 = MQ.TABLET; r12 = MQ.DEFAULT
            "02 03 F9 1E 00 00 B1 BC 01 00 5E 09 07 06 6E 09 08 01 09 44 09 09 02 16 " +
                "44 0B 09 03 2A 44 0C 09 04 04 " +
                // fontSize {TABLET: 14, DEFAULT: 10} -> slot 0
                "04 06 8B 00 0E 5C 06 00 0B 01 8B 00 0A 5C 06 00 0C 01 52 03 06 00 " +
                // fontWeight {TABLET: "bold" i37959, DEFAULT: "normal" i25334} -> slot 1
                "04 06 90 09 47 94 5C 06 09 0B 01 90 09 F6 62 5C 06 09 0C 01 52 03 06 01 " +
                // alignSelf ("alignSelf" i38759) = {TABLET: "auto" i25431, DEFAULT: "stretch" i36342}
                "04 06 90 09 57 63 5C 06 09 0B 01 90 09 F6 8D 5C 06 09 0C 01 90 0A 67 97 5C 03 06 0A 01 " +
                // textAlign ("textAlign" i42927) = "center" (i25410)
                "90 09 42 63 90 0A AF A7 5C 03 09 0A 01 " +
                // padding: Mov r9, r9 x2; LoadConstUndefined r9 x2
                "10 09 09 10 09 09 93 09 93 09",
    ),
)

/** Patch settings key of the switch (PatchSettings.Toggle "library_tab" in the extension). */
private const val LIBRARY_TAB_SETTING = "library_tab"

@Suppress("unused")
val libraryTabPatch = patch(
    name = "Library tab",
    description = "루프 탭 자리에 시청 기록을 여는 별도의 보관함 탭을 둡니다. " +
        "이 패치를 적용하면 Hide Loop 패치도 함께 적용됩니다. 패치 설정에서 끌 수 있습니다. " +
        "패치한 내용이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    // The library tab takes the Loop tab slot, so Loop must be hidden everywhere else.
    dependsOn(runtimeBundlePatch, patchSettingsPatch, hideLoopPatch)

    execute {
        val version = packageMetadata.versionName
        val patterns = LIBRARY_TAB_PATTERNS[version]
            ?: throw PatchException("No Library tab bundle patterns for version $version")
        // Applied by the app at start-up while the switch (and Hide Loop's switch) is on.
        registerRuntimeBundleEdits(LIBRARY_TAB_SETTING, patterns)
        registerAppliedPatch("Library tab")
    }
}
