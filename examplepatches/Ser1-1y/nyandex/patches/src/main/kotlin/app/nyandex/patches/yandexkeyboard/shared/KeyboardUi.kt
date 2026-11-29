/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.nyandex.patches.yandexmusic.util.instructionsList
import app.nyandex.patches.yandexmusic.util.methodReference
import app.nyandex.patches.yandexmusic.util.stringValue
import app.nyandex.patches.yandexmusic.util.typeReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexKeyboardUi")

private const val SUGGEST_MODE_LIST_VIEW = "Lru/yandex/androidkeyboard/suggest/panel/SuggestModeListView;"
private const val LIST = "Ljava/util/List;"

/** Items of the strip above the keyboard (suggest modes), by their id. */
internal enum class StripItem(val id: Int) { SEARCH(1), TRANSLATOR(3), VOICE(5), AI(6), ALICE(7) }

/** Entries of the big menu (the grid of all features), by their enum constant name. */
internal enum class MenuItem { ALICE, AI_ASSISTANT, TRANSLATOR, VOICE }

private val hiddenStripItems = linkedSetOf<StripItem>()
private val hiddenMenuItems = linkedSetOf<MenuItem>()

/**
 * Hide entry points of features that a patch switched off. Call from the `execute` of a patch that
 * `dependsOn(keyboardUiPatch)`; the filters are built once all patches ran.
 */
internal fun hideKeyboardUi(strip: Set<StripItem> = emptySet(), menu: Set<MenuItem> = emptySet()) {
    hiddenStripItems += strip
    hiddenMenuItems += menu
}

internal val keyboardUiPatch = patch {
    execute {
        hiddenStripItems.clear()
        hiddenMenuItems.clear()
    }

    finalize {
        if (hiddenStripItems.isNotEmpty()) filterStrip()
        if (hiddenMenuItems.isNotEmpty()) filterMenu()
    }
}

/**
 * `SuggestModeListView.setItems(List)` builds one button per item; the list is filtered first.
 * Items are objects with a `byte` id and an `int` icon.
 */
private fun filterStrip() {
    val view = mutableClassDefBy(SUGGEST_MODE_LIST_VIEW)
    val setItems = view.methods.singleOrNull { it.name == "setItems" && it.parameterTypes.map(Any::toString) == listOf(LIST) }
        ?: throw PatchException("SuggestModeListView.setItems was not found")

    val itemType = setItems.instructionsList().mapNotNull { if (it.opcode == Opcode.CHECK_CAST) it.typeReference() else null }
        .distinct()
        .firstOrNull { type ->
            type.startsWith("L") && !type.startsWith("Ljava/") && !type.startsWith("Landroid") &&
                classDefBy(type).instanceFields.map { it.type } .sorted() == listOf("B", "I")
        } ?: throw PatchException("Suggest mode item type was not found")
    val idField = classDefBy(itemType).instanceFields.single { it.type == "B" }.name

    val checks = hiddenStripItems.joinToString("\n") { item ->
        """
            const/16 v4, ${item.id}
            if-eq v3, v4, :loop
        """
    }

    val filter = ImmutableMethod(
        SUGGEST_MODE_LIST_VIEW,
        "nyandexFilterItems",
        listOf(ImmutableMethodParameter(LIST, null, null)),
        LIST,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(6),
    ).toMutable()
    // p0 is v5.
    filter.addInstructions(
        0,
        """
            new-instance v0, Ljava/util/ArrayList;
            invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
            invoke-interface {p0}, $LIST->iterator()Ljava/util/Iterator;
            move-result-object v1
            :loop
            invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
            move-result v2
            if-eqz v2, :done
            invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v2
            instance-of v3, v2, $itemType
            if-eqz v3, :keep
            move-object v3, v2
            check-cast v3, $itemType
            iget-byte v3, v3, $itemType->$idField:B
            $checks
            :keep
            invoke-interface {v0, v2}, $LIST->add(Ljava/lang/Object;)Z
            goto :loop
            :done
            return-object v0
        """,
    )
    view.methods.add(filter)

    setItems.addInstructions(
        0,
        """
            invoke-static {p1}, $SUGGEST_MODE_LIST_VIEW->nyandexFilterItems($LIST)$LIST
            move-result-object p1
        """,
    )
    logger.info("Hid strip items: $hiddenStripItems")
}

/**
 * The big menu iterates a static list of an enum (ALICE, AI_ASSISTANT, TRANSLATOR, VOICE, ...). At the
 * end of the enum's static initializer the list is rebuilt without the hidden entries.
 */
private fun filterMenu() {
    var menuEnum: ClassDef? = null
    classDefForEach { classDef ->
        if (classDef.superclass == "Ljava/lang/Enum;") {
            val clinit = classDef.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            val strings = clinit.instructionsList().mapNotNull { it.stringValue() }.toSet()
            if (strings.containsAll(listOf("ALICE", "AI_ASSISTANT", "TRANSLATOR", "VOICE", "CLIPBOARD", "THEMES"))) {
                menuEnum = classDef
            }
        }
    }
    val enumDef = menuEnum ?: throw PatchException("Big menu enum was not found")
    val enumType = enumDef.type

    // The static list: built in <clinit> by `new ListType(Enum[])` and stored in a static field.
    val clinit = mutableClassDefBy(enumType).methods.single { it.name == "<clinit>" }
    val instructions = clinit.instructionsList()
    val listConstructor = instructions.mapNotNull { it.methodReference() }.firstOrNull {
        it.name == "<init>" && it.parameterTypes.map(Any::toString) == listOf("[Ljava/lang/Enum;")
    } ?: throw PatchException("Big menu list constructor was not found")
    val listType = listConstructor.definingClass
    val listField = enumDef.staticFields.singleOrNull { it.type == listType }
        ?: throw PatchException("Big menu list field was not found")
    val values = enumDef.methods.singleOrNull { it.name == "values" && it.parameterTypes.isEmpty() }
        ?: throw PatchException("Big menu values() was not found")

    val checks = hiddenMenuItems.joinToString("\n") { item ->
        """
            const-string/jumbo v5, "${item.name}"
            invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v5
            if-nez v5, :next
        """
    }

    // Registers: v0 values, v1 result list, v2 length, v3 index, v4 element/name, v5 scratch.
    val filtered = ImmutableMethod(
        enumType,
        "nyandexVisibleEntries",
        emptyList(),
        "[Ljava/lang/Enum;",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(7),
    ).toMutable()
    filtered.addInstructions(
        0,
        """
            invoke-static {}, $enumType->values()${values.returnType}
            move-result-object v0
            new-instance v1, Ljava/util/ArrayList;
            invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V
            array-length v2, v0
            const/4 v3, 0x0
            :loop
            if-ge v3, v2, :done
            aget-object v6, v0, v3
            invoke-virtual {v6}, Ljava/lang/Enum;->name()Ljava/lang/String;
            move-result-object v4
            $checks
            invoke-interface {v1, v6}, $LIST->add(Ljava/lang/Object;)Z
            :next
            add-int/lit8 v3, v3, 0x1
            goto :loop
            :done
            const/4 v3, 0x0
            new-array v3, v3, [Ljava/lang/Enum;
            invoke-interface {v1, v3}, $LIST->toArray([Ljava/lang/Object;)[Ljava/lang/Object;
            move-result-object v3
            check-cast v3, [Ljava/lang/Enum;
            return-object v3
        """,
    )
    mutableClassDefBy(enumType).methods.add(filtered)

    if (clinit.implementation!!.registerCount < 2) throw PatchException("Big menu <clinit> has too few registers")
    val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    clinit.addInstructions(
        returnIndex,
        """
            invoke-static {}, $enumType->nyandexVisibleEntries()[Ljava/lang/Enum;
            move-result-object v0
            new-instance v1, $listType
            invoke-direct {v1, v0}, $listType-><init>([Ljava/lang/Enum;)V
            sput-object v1, $enumType->${listField.name}:$listType
        """,
    )
    logger.info("Hid big menu entries: $hiddenMenuItems")
}
