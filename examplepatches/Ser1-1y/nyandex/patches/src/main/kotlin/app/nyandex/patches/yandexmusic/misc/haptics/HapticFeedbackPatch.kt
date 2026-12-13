/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.misc.haptics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.nyandex.patches.yandexmusic.misc.settings.nyandexSettingsPatch
import app.nyandex.patches.yandexmusic.shared.Constants.COMPATIBILITY_YANDEX_MUSIC
import app.nyandex.patches.yandexmusic.shared.FUNCTION0
import app.nyandex.patches.yandexmusic.shared.OBJECT
import app.nyandex.patches.yandexmusic.shared.STRING
import com.android.tools.smali.dexlib2.AccessFlags
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexMusicHapticFeedback")

internal const val HAPTICS_EXTENSION = "extensions/haptics.mpe"
internal const val HAPTICS_HOOK = "Lapp/nyandex/extension/yandexmusic/haptics/HapticsHook;"

private const val SWIPE_REFRESH_LAYOUT = "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;"

val hapticFeedbackPatch = patch(
    name = "Тактильный отклик",
    description = "Добавляет настройки виброотклика при нажатии клавиш в параметры Nyandex.",
) {
    compatibleWith(COMPATIBILITY_YANDEX_MUSIC)
    category("Кастомизация")

    dependsOn(nyandexSettingsPatch)

    extendWith(HAPTICS_EXTENSION)

    execute {
        hookClickable()
        hookCombinedClickable()
        hookPullToRefresh()
    }
}

/**
 * `Modifier.clickable` ends in `new ClickableElement(.., role, onClick)`. The constructor passes
 * the role and the callback through the extension first, which returns a callback that vibrates
 * and then runs the original.
 */
private fun hookClickable() {
    // (interactionSource, indication, Z, Z, onClickLabel, role, onClick)
    val constructor = elementConstructor("ClickableElement") { types ->
        types.size == 7 && types.subList(2, 5) == listOf("Z", "Z", STRING) && types.last() == FUNCTION0
    }
    val types = constructor.parameterTypes.map { it.toString() }
    val onClick = types.lastIndex
    if (types[onClick] != FUNCTION0) throw PatchException("Unexpected ClickableElement constructor: $types")
    val role = onClick - 1
    if (!isRoleType(types[role])) {
        throw PatchException("Role parameter of ClickableElement was not found: $types")
    }

    // Parameter n of an instance method is register p(n + 1).
    constructor.addInstructions(
        0,
        wrapClick(role = register(role), callback = register(onClick)),
    )
    logger.info("Hooked clickable taps in ${constructor.definingClass}")
}

/**
 * `Modifier.combinedClickable` ends in `new CombinedClickableElement(.., role, .., onClick,
 * onLongClick, onDoubleClick, ..)`; the three callbacks are the only `Function0` parameters.
 * The click gets the role's effect and the long click gets the long press effect.
 */
private fun hookCombinedClickable() {
    val constructor = elementConstructor("CombinedClickableElement") { types ->
        types.count { it == FUNCTION0 } == 3 && types.count { it == STRING } == 2
    }
    val parameterTypes = constructor.parameterTypes.map { it.toString() }
    val callbacks = parameterTypes.withIndex().filter { it.value == FUNCTION0 }.map { it.index }
    if (callbacks.size != 3) {
        throw PatchException("Unexpected CombinedClickableElement constructor: $parameterTypes")
    }
    val (onClick, onLongClick) = callbacks
    val role = parameterTypes.indexOfFirst(::isRoleType)
    if (role !in 0 until onClick) throw PatchException("Role parameter of CombinedClickableElement was not found")

    constructor.addInstructions(
        0,
        wrapClick(role = register(role), callback = register(onClick)) + "\n" +
            wrapLongClick(callback = register(onLongClick)),
    )
    logger.info("Hooked clickable long presses in ${constructor.definingClass}")
}

/**
 * `SwipeRefreshLayout` starts the refresh the user pulled for through one private method
 * `(refreshing, notify)`; the app's own `setRefreshing` passes `notify = false`.
 */
private fun hookPullToRefresh() {
    val swipeRefresh = mutableClassDefBy(SWIPE_REFRESH_LAYOUT)
    val method = swipeRefresh.methods.singleOrNull {
        it.parameterTypes == listOf("Z", "Z") && it.returnType == "V" && it.name != "<init>"
    } ?: throw PatchException("SwipeRefreshLayout refresh method was not found")

    method.addInstructions(0, "invoke-static {p1, p2}, $HAPTICS_HOOK->onSpinner(ZZ)V")
    logger.info("Hooked pull to refresh in $SWIPE_REFRESH_LAYOUT.${method.name}")
}

/**
 * The only constructor of a Compose modifier element, found by its parameters: 2026.12.1 renames
 * the elements. Elements are final, extend Compose's `ModifierNodeElement` and override `equals`,
 * which tells them from the modifier nodes with the same constructor parameters.
 */
private fun elementConstructor(name: String, matches: (List<String>) -> Boolean): MutableMethod {
    val found = mutableListOf<String>()
    classDefForEach { classDef ->
        if (!AccessFlags.FINAL.isSet(classDef.accessFlags) || classDef.superclass == OBJECT) return@classDefForEach
        val constructor = classDef.methods.filter { it.name == "<init>" }.singleOrNull() ?: return@classDefForEach
        if (matches(constructor.parameterTypes.map { it.toString() }) && classDef.methods.any { it.name == "equals" }) {
            found += classDef.type
        }
    }
    val type = found.singleOrNull() ?: throw PatchException("Expected one $name class, found $found")
    return mutableClassDefBy(type).methods.single { it.name == "<init>" }
}

/** The boxed `Role` is a class with a single int (byte since 2026.12.1) field, the role's number. */
private fun isRoleType(type: String): Boolean {
    if (!type.startsWith("L")) return false
    val classDef = runCatching { classDefBy(type) }.getOrNull() ?: return false
    val fields = classDef.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
    return fields.size == 1 && fields.single().type in listOf("I", "B")
}

private fun register(parameter: Int) = "p${parameter + 1}"

private fun wrapClick(role: String, callback: String) = """
    invoke-static {$role, $callback}, $HAPTICS_HOOK->wrapClick($OBJECT$OBJECT)$OBJECT
    move-result-object $callback
    check-cast $callback, $FUNCTION0
""".trimIndent()

private fun wrapLongClick(callback: String) = """
    invoke-static {$callback}, $HAPTICS_HOOK->wrapLongClick($OBJECT)$OBJECT
    move-result-object $callback
    check-cast $callback, $FUNCTION0
""".trimIndent()
