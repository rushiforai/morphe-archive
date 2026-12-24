package app.laftel.patches.layout.taborder

import app.laftel.patches.misc.settings.patchSettingsPatch
import app.laftel.patches.misc.settings.registerAppliedPatch
import app.laftel.patches.shared.Constants.COMPATIBILITY_LAFTEL
import app.laftel.patches.shared.misc.bundle.hexBytes
import app.laftel.patches.shared.misc.bundle.registerRuntimeBundleEdits
import app.laftel.patches.shared.misc.bundle.runtimeBundlePatch
import app.laftel.patches.shared.misc.bundle.toHex
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch

/**
 * Bottom tab children of HackedBottomTabNavigator: `NewArray r6, 5` followed by five
 * `DefineOwnInDenseArray r6, <tab>, <index>` (opcode 0x5A, 4 bytes). The tab order is the order of
 * the indices, so the tabs are reordered by rewriting the five index bytes. NewArray allocates
 * storage for all five elements and DefineOwnInDenseArray writes an existing slot, so any
 * permutation of 0..4 gives a full array.
 *
 * [window] is the bytes from the first to the last DefineOwnInDenseArray; [slots] is the position
 * of each tab's index byte inside it. Re-derive for every release.
 * Evidence: docs/analysis/findings/2026-12-15-inventory-tab.md.
 */
private class TabWindow(val window: String, val slots: Map<String, Int>)

private val TAB_WINDOWS: Map<String, TabWindow> = mapOf(
    // NCFunction<HackedBottomTabNavigator> @253..@390 (abs 0x7faefd).
    "3.126.0" to TabWindow(
        "5A 06 0B 00 44 0D 08 04 AA 44 0C 07 05 08 02 0B 47 0D 00 00 3E ED 01 00 3B 0E 0A 07 44 0E 0E 06 " +
            "6A 52 0B 0E 01 6F 0B 0D 03 0C 0B 5A 06 0B 01 5A 06 09 02 44 0C 08 04 AA 44 0B 07 05 08 02 09 47 " +
            "0D 00 00 9D 43 03 00 3B 0D 0A 09 44 0D 0D 06 6A 52 09 0D 01 6F 09 0C 03 0B 09 5A 06 09 03 44 09 " +
            "08 04 AA 44 08 07 05 08 02 07 47 0D 00 00 A1 43 03 00 3B 0A 0A 06 44 0A 0A 06 6A 52 07 0A 01 6F " +
            "07 09 03 08 07 5A 06 07 04",
        linkedMapOf("home" to 3, "loop" to 46, "store" to 50, "tagsearch" to 93, "my" to 136),
    ),
    // NCFunction<HackedBottomTabNavigator> @253..@390 (abs 0x7ed46a).
    "3.124.0" to TabWindow(
        "5A 06 0B 00 44 0D 08 04 AA 44 0C 07 05 05 02 0B D6 0E 00 00 AF 28 02 00 3B 0E 0A 07 44 0E 0E 06 " +
            "64 52 0B 0E 01 6F 0B 0D 03 0C 0B 5A 06 0B 01 5A 06 09 02 44 0C 08 04 AA 44 0B 07 05 05 02 09 " +
            "D6 0E 00 00 C5 51 03 00 3B 0D 0A 09 44 0D 0D 06 64 52 09 0D 01 6F 09 0C 03 0B 09 5A 06 09 03 " +
            "44 09 08 04 AA 44 08 07 05 05 02 07 D6 0E 00 00 C9 51 03 00 3B 0A 0A 06 44 0A 0A 06 64 52 07 " +
            "0A 01 6F 07 09 03 08 07 5A 06 07 04",
        // Tab keys as in the extension (TabOrder). "loop" is the Loop / library tab slot.
        linkedMapOf("home" to 3, "loop" to 46, "store" to 50, "tagsearch" to 93, "my" to 136),
    ),
)

/** Original order of the tabs (index 0..4). */
private val ORIGINAL_ORDER = listOf("home", "loop", "store", "tagsearch", "my")

/**
 * Default custom order: Home, Tag search, Store, Library/Loop, MY. The tab order from before Laftel
 * added Store (홈, 태그검색, 보관함, MY), with Store in the middle.
 */
private val DEFAULT_ORDER = listOf("home", "tagsearch", "store", "loop", "my")

/** Patch settings key (TabOrder in the extension). */
private const val TAB_ORDER_SETTING = "tab_order"

@Suppress("unused")
val tabOrderPatch = patch(
    name = "Tab order",
    description = "패치 설정에서 하단 탭 순서를 바꿀 수 있게 합니다. " +
        "기본 순서는 홈, 태그검색, 스토어, 보관함(또는 루프), MY입니다. " +
        "패치한 내용이 덮어쓰이지 않도록 라프텔 앱 내부 업데이트(CodePush)를 끕니다. Play 스토어 업데이트와는 관계없습니다.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LAFTEL)
    dependsOn(runtimeBundlePatch, patchSettingsPatch)

    execute {
        val version = packageMetadata.versionName
        val tabs = TAB_WINDOWS[version]
            ?: throw PatchException("No Tab order bundle pattern for version $version")

        val original = hexBytes(tabs.window)
        // The index bytes must be the original order, or the window is not what it is meant to be.
        ORIGINAL_ORDER.forEachIndexed { index, key ->
            val slot = tabs.slots.getValue(key)
            if (original[slot].toInt() != index || original[slot - 3] != 0x5A.toByte()) {
                throw PatchException("Tab order window of $version does not match at $key")
            }
        }

        val replacement = original.copyOf()
        DEFAULT_ORDER.forEachIndexed { index, key -> replacement[tabs.slots.getValue(key)] = index.toByte() }

        // params: "home:3,loop:46,...": the extension rewrites these bytes from the saved order.
        val params = tabs.slots.entries.joinToString(",") { "${it.key}:${it.value}" }
        registerRuntimeBundleEdits(TAB_ORDER_SETTING, setOf(tabs.window to replacement.toHex()), params)
        registerAppliedPatch("Tab order")
    }
}
