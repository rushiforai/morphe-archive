/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.nyandex.patches.yandexmusic.misc.fcensor.addFcensorTab
import app.nyandex.patches.yandexmusic.shared.Constants.COMPATIBILITY_YANDEX_MUSIC
import app.nyandex.patches.yandexmusic.util.fieldReference
import app.nyandex.patches.yandexmusic.util.hasStringConstant
import app.nyandex.patches.yandexmusic.util.instructionsList
import app.nyandex.patches.yandexmusic.util.methodReference
import app.nyandex.patches.yandexmusic.util.mutableMethodOf
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexMusicHideBottomBarTabs")

internal const val BOTTOM_TABS_HOOK = "Lapp/nyandex/extension/yandexmusic/settings/BottomTabsHook;"

/** Constant names of the app's bottom tab enum (`v64` in 2026.11.2). */
private val TAB_NAMES = setOf("LANDING", "PODCASTS", "CONCERTS", "KIDS", "MY_MUSIC", "WAVE")

private val SET_TYPES = setOf(
    "Ljava/util/LinkedHashSet;", "Ljava/util/HashSet;", "Ljava/util/Set;", "Ljava/util/Collection;",
)

val hideBottomBarTabsPatch = patch(
    name = "Скрыть вкладки нижней панели",
    description = "Добавляет настройки скрытия нижних панелей в параметры Nyandex. Вместе с патчем F_ckCensor " +
        "там же можно включить вкладку со всеми удалёнными и изменёнными песнями.",
) {
    compatibleWith(COMPATIBILITY_YANDEX_MUSIC)
    category("Кастомизация")

    dependsOn(nyandexSettingsPatch)

    execute {
        // The settings page shows the tab switches only when this patch is applied.
        enableSettingsSection("bottomTabsAvailable")

        addFcensorTab()
        hookBottomBar()
    }
}

/** The app's bottom tab enum. */
internal fun findBottomTabEnum(): ClassDef = classDefByStrings("MY_MUSIC").singleOrNull { candidate ->
    candidate.superclass == "Ljava/lang/Enum;" && TAB_NAMES.all { name -> candidate.hasStringConstant(name) }
} ?: throw PatchException("Bottom tab enum was not found")

/** The bar's method that collects its tabs, and the place right after the last tab is added. */
internal data class BottomBar(
    val owner: ClassDef,
    val collect: MutableMethod,
    val adds: Int,
    val setRegister: Int,
    val insertAt: Int,
)

internal fun findBottomBar(tabType: String): BottomBar {
    // The bar method has no string of its own, so every class is scanned for the add pattern.
    val candidates = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.tabAdds(tabType).size >= 4) candidates += classDef to method
        }
    }

    val (ownerClass, ownerMethod) = candidates.singleOrNull()
        ?: throw PatchException(
            "Expected one bottom bar method, found ${candidates.map { "${it.first.type}.${it.second.name}" }}",
        )

    val method = mutableMethodOf(ownerClass.type, ownerMethod)
    val adds = method.tabAdds(tabType)
    val lastAdd = adds.last()
    val instructions = method.implementation!!.instructions.toList()
    val setRegister = (instructions[lastAdd] as FiveRegisterInstruction).registerC

    // Insert after the add (and its move-result, if the boolean result is kept).
    var insertAt = lastAdd + 1
    if (instructions.getOrNull(insertAt)?.opcode == Opcode.MOVE_RESULT) insertAt++
    return BottomBar(ownerClass, method, adds.size, setRegister, insertAt)
}

/**
 * The bottom bar view (`bwk.w()` in 2026.11.2) collects the tabs to show into a
 * `LinkedHashSet` of the tab enum (`v64`), one `add` per tab with its conditions, and then turns
 * the set into tab items. Right after the last `add`, the set is handed to the extension, which
 * removes the tabs hidden on the Nyandex settings page.
 */
private fun hookBottomBar() {
    val (ownerClass, method, adds, setRegister, insertAt) = findBottomBar(findBottomTabEnum().type)

    // The bar registers itself with the extension on every collect (p0 is the bar), so the settings
    // page can make it collect again. The range form reaches p0 even when it is a high register.
    method.addInstructions(
        insertAt,
        """
            invoke-static {v$setRegister}, $BOTTOM_TABS_HOOK->filterTabs(Ljava/util/Set;)V
            invoke-static/range {p0 .. p0}, $BOTTOM_TABS_HOOK->register(Landroid/view/View;)V
        """.trimIndent(),
    )
    logger.info("Hooked bottom bar tabs in ${ownerClass.type}.${method.name} ($adds tab adds)")

    addRefreshMethod(ownerClass.type, method)
    addTouchOverride(ownerClass.type)
}

/**
 * `nyandexRefreshTabs()` on the bar runs its tab collection again. The extension calls it through
 * reflection when a tab is hidden or shown on the settings page, so the change applies at once.
 */
private fun addRefreshMethod(barType: String, collect: Method) {
    if (collect.parameterTypes.isNotEmpty() || collect.returnType != "V") {
        throw PatchException("Unexpected bottom bar method signature: ${collect.name}(${collect.parameterTypes})V")
    }
    val refresh = ImmutableMethod(
        barType,
        "nyandexRefreshTabs",
        emptyList(),
        "V",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(1), // p0 = v0
    ).toMutable()
    refresh.addInstructions(
        0,
        """
            invoke-virtual {p0}, $barType->${collect.name}()V
            return-void
        """.trimIndent(),
    )
    mutableClassDefBy(barType).methods.add(refresh)
}

/**
 * The tab icons are small boxes spread over the full bar width, so with few tabs most of the bar
 * ignores touches. The bar view gets a `dispatchTouchEvent` override that lets the extension move
 * a touch in the tab row to the icon of the slot it is in, and then restores the real position.
 */
private fun addTouchOverride(barType: String) {
    val bar = mutableClassDefBy(barType)
    if (bar.methods.any { it.name == "dispatchTouchEvent" }) {
        throw PatchException("$barType already overrides dispatchTouchEvent")
    }
    bar.methods.add(createTouchOverride(barType))
    logger.info("Added the tab touch area override to $barType")
}

private fun createTouchOverride(owner: String): MutableMethod {
    val override = ImmutableMethod(
        owner,
        "dispatchTouchEvent",
        listOf(ImmutableMethodParameter("Landroid/view/MotionEvent;", null, null)),
        "Z",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(3), // v0, p0 = v1, p1 = v2
    ).toMutable()

    override.addInstructions(
        0,
        """
            invoke-static {p0, p1}, $BOTTOM_TABS_HOOK->beforeTouch(Landroid/view/View;Landroid/view/MotionEvent;)V
            invoke-super {p0, p1}, Landroid/view/ViewGroup;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
            move-result v0
            invoke-static {p1}, $BOTTOM_TABS_HOOK->afterTouch(Landroid/view/MotionEvent;)V
            return v0
        """.trimIndent(),
    )
    return override
}

/** Indexes of `set.add(TabEnum.X)` calls: an `sget-object` of a tab constant passed to `add`. */
private fun Method.tabAdds(tabType: String): List<Int> {
    val instructions = instructionsList()
    val tabRegisters = mutableMapOf<Int, Int>() // register -> index of the sget-object
    val result = mutableListOf<Int>()
    instructions.forEachIndexed { index, instruction ->
        if (instruction.opcode == Opcode.SGET_OBJECT) {
            val field = instruction.fieldReference() ?: return@forEachIndexed
            val register = (instruction as OneRegisterInstruction).registerA
            if (field.definingClass == tabType && field.type == tabType) {
                tabRegisters[register] = index
            } else {
                tabRegisters.remove(register)
            }
            return@forEachIndexed
        }
        val reference = instruction.methodReference()
        if (reference != null && reference.name == "add" && reference.definingClass in SET_TYPES &&
            instruction is FiveRegisterInstruction && instruction.registerCount == 2 &&
            instruction.registerD in tabRegisters
        ) {
            result += index
        }
    }
    return result
}
