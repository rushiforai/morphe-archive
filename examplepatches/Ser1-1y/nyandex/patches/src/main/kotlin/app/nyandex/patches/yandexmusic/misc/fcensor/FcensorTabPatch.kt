/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.misc.fcensor

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.nyandex.patches.yandexmusic.misc.settings.BOTTOM_TABS_HOOK
import app.nyandex.patches.yandexmusic.misc.settings.findBottomBar
import app.nyandex.patches.yandexmusic.misc.settings.findBottomTabEnum
import app.nyandex.patches.yandexmusic.shared.OBJECT
import app.nyandex.patches.yandexmusic.shared.STRING
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexMusicFcensorTab")

internal const val FCENSOR_TAB = "Lapp/nyandex/extension/yandexmusic/fcensor/FcensorTab;"
internal const val TAB_FIELD = "nyandexFcensorTab"
internal const val ADD_TAB = "nyandexAddTab"
internal const val TAB_AVAILABLE = "nyandexTabAvailable"
internal const val TAB_LISTENER = "nyandexTabListener"

private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val SET = "Ljava/util/Set;"

/** The ordinal of `MY_MUSIC`: a `when` over the tabs has no branch for a new ordinal. */
private const val TAB_ORDINAL = 4

/** The constructor's default-argument mask the app's own tabs use. */
private const val TAB_DEFAULTS = 112

private const val TAB_TITLE = "nyandex_fcensor_tab"

/** The stop sign of the F_ckCensor badge, with the padding of the other tab icons. */
private val TAB_ICON = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="24dp"
        android:height="24dp"
        android:viewportWidth="20"
        android:viewportHeight="20">
        <group android:translateX="2" android:translateY="2">
            <path
                android:fillColor="#ff000000"
                android:fillType="evenOdd"
                android:pathData="M5.17,1.16L10.83,1.16L14.84,5.17L14.84,10.83L10.83,14.84L5.17,14.84L1.16,10.83L1.16,5.17Z M5.78,2.64L2.64,5.78L2.64,10.22L5.78,13.36L10.22,13.36L13.36,10.22L13.36,5.78L10.22,2.64Z M7.25,5.35a0.75,0.75 0,0 1,1.5 0v2.9a0.75,0.75 0,0 1,-1.5 0Z M7.15,11a0.85,0.85 0,1 0,1.7 0a0.85,0.85 0,1 0,-1.7 0Z" />
        </group>
    </vector>
""".trimIndent()

/**
 * A bottom bar button that opens every track of the F_ckCensor list as one album. Part of
 * [hideBottomBarTabsPatch][app.nyandex.patches.yandexmusic.misc.settings.hideBottomBarTabsPatch]:
 * its settings section has the switch, shown when [fcensorPatch] is applied too.
 *
 * The bar draws whatever tabs its set holds, so one more value is added to the tab enum and put
 * into the set. The app has no screen for that value: the bar's navigation listener is wrapped,
 * and a tap on the tab opens the album through the app's own album link instead. The album is
 * made by the extension and served like the list's other albums.
 *
 * Call this before the hook that removes hidden tabs: both insert at the same place, and the tab
 * must be added after it, so that hook still keeps one of the app's own tabs.
 */
internal fun addFcensorTab() {
    addTabResources()

    val tab = findBottomTabEnum()
    val bar = findBottomBar(tab.type)
    val listener = findListenerType(bar.owner, tab.type)
    addTabValue(tab, listener)

    bar.collect.addInstructions(
        bar.insertAt,
        "invoke-static/range {v${bar.setRegister} .. v${bar.setRegister}}, ${tab.type}->$ADD_TAB($SET)V",
    )
    keepTabAvailable(tab.type)
    wrapListener(bar.owner.type, tab.type, listener)
    logger.info("Added the F_ckCensor tab to ${bar.owner.type}, listener $listener")
}

private fun addTabResources() {
    resourceFile("res/drawable/nyandex_fcensor_24.xml", copy = false).apply {
        parentFile?.mkdirs()
        writeText(TAB_ICON)
    }
    val strings = resourceFile("res/values/strings.xml")
    val text = strings.readText()
    val end = text.lastIndexOf("</resources>")
    if (end < 0) throw PatchException("res/values/strings.xml has no resources element")
    strings.writeText(text.substring(0, end) + "<string name=\"$TAB_TITLE\">Цензура</string>\n" + text.substring(end))
}

/** The type of the bar's one-argument listener setter: an interface whose methods take a tab. */
private fun findListenerType(bar: ClassDef, tabType: String): String = bar.methods
    .filter { it.name != "<init>" && it.returnType == "V" && it.parameterTypes.size == 1 }
    .map { it.parameterTypes.single().toString() }
    .distinct()
    .singleOrNull { it.isTabListener(tabType) }
    ?: throw PatchException("Bottom bar navigation listener was not found in ${bar.type}")

private fun String.isTabListener(tabType: String): Boolean {
    val type = classDefByOrNull(this) ?: return false
    return AccessFlags.INTERFACE.isSet(type.accessFlags) && type.methods.any() &&
        type.methods.all { it.parameterTypes.map(Any::toString) == listOf(tabType) }
}

/** The new enum value, made on first use: its label and icon ids need the running app. */
private fun addTabValue(tab: ClassDef, listener: String) {
    val type = tab.type
    val parameters = listOf(STRING, "I", "I", "I", FUNCTION1, FUNCTION1, "I")
    if (tab.methods.none { it.name == "<init>" && it.parameterTypes.map(Any::toString) == parameters }) {
        throw PatchException("Unexpected bottom tab constructor in $type")
    }

    val mutableTab = mutableClassDefBy(type)
    mutableTab.fields.add(
        ImmutableField(
            type, TAB_FIELD, type, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null,
        ).toMutable(),
    )

    fun add(name: String, parameters: List<String>, returnType: String, registers: Int, smali: String) {
        val method = ImmutableMethod(
            type,
            name,
            parameters.map { ImmutableMethodParameter(it, null, null) },
            returnType,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(registers),
        ).toMutable()
        method.addInstructions(0, smali)
        mutableTab.methods.add(method)
    }

    // v0-v7 are the constructor call, v8 is the function class and p0 = v9 is the set.
    add(
        ADD_TAB, listOf(SET), "V", 10,
        """
            invoke-static {}, $BOTTOM_TABS_HOOK->fcensorTabShown()Z
            move-result v0
            if-eqz v0, :done
            sget-object v0, $type->$TAB_FIELD:$type
            if-nez v0, :add
            invoke-static {}, $FCENSOR_TAB->title()I
            move-result v4
            if-eqz v4, :done
            const-class v8, $FUNCTION1
            invoke-static {v8}, $FCENSOR_TAB->icon(Ljava/lang/Class;)$OBJECT
            move-result-object v5
            check-cast v5, $FUNCTION1
            move-object v6, v5
            move v3, v4
            const/4 v2, $TAB_ORDINAL
            const/16 v7, $TAB_DEFAULTS
            const-string/jumbo v1, "NYANDEX_FCENSOR"
            new-instance v0, $type
            invoke-direct/range {v0 .. v7}, $type-><init>(${parameters.joinToString("")})V
            sput-object v0, $type->$TAB_FIELD:$type
            :add
            invoke-interface {p0, v0}, $SET->add($OBJECT)Z
            invoke-static {p0}, $BOTTOM_TABS_HOOK->tabsChanged($SET)V
            :done
            return-void
        """,
    )
    add(
        TAB_AVAILABLE, listOf(type, "Z"), "Z", 3,
        """
            sget-object v0, $type->$TAB_FIELD:$type
            if-ne p0, v0, :keep
            const/4 p1, 0x1
            :keep
            return p1
        """,
    )
    add(
        TAB_LISTENER, listOf(listener), listener, 2,
        """
            invoke-static {}, $BOTTOM_TABS_HOOK->fcensorPresent()Z
            move-result v0
            if-eqz v0, :original
            const-class v0, $listener
            invoke-static {p0, v0}, $FCENSOR_TAB->listener(${OBJECT}Ljava/lang/Class;)$OBJECT
            move-result-object v0
            check-cast v0, $listener
            return-object v0
            :original
            return-object p0
        """,
    )
}

/**
 * Offline the app dims the tabs that are not in its list of available ones. The item state is
 * `(tab, isActive, hasNotification, isAvailable)`; the added tab always counts as available.
 */
private fun keepTabAvailable(tabType: String) {
    val states = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.methods.any { it.name == "<init>" && it.parameterTypes.map(Any::toString) == listOf(tabType, "Z", "Z", "Z") }) {
            states += classDef.type
        }
    }
    val state = states.singleOrNull() ?: throw PatchException("Expected one bottom tab state, found $states")
    mutableClassDefBy(state).methods.single { it.name == "<init>" && it.parameterTypes.size == 4 }.addInstructions(
        0,
        """
            invoke-static {p1, p4}, $tabType->$TAB_AVAILABLE(${tabType}Z)Z
            move-result p4
        """,
    )
}

private fun wrapListener(barType: String, tabType: String, listener: String) {
    val setter = mutableClassDefBy(barType).methods.singleOrNull {
        it.name != "<init>" && it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf(listener)
    } ?: throw PatchException("Bottom bar listener setter was not found in $barType")
    setter.addInstructions(
        0,
        """
            invoke-static {p1}, $tabType->$TAB_LISTENER($listener)$listener
            move-result-object p1
        """,
    )
}
