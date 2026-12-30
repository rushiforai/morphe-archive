package app.southstar21.patches.reddit.layout.navbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.southstar21.patches.reddit.shared.FUNCTION1
import app.southstar21.patches.reddit.shared.OBJECT
import app.southstar21.patches.reddit.shared.call
import app.southstar21.patches.reddit.shared.classOf
import app.southstar21.patches.reddit.shared.classWithString
import app.southstar21.patches.reddit.shared.code
import app.southstar21.patches.reddit.shared.fillStub
import app.southstar21.patches.reddit.shared.hasString
import app.southstar21.patches.reddit.shared.isStatic
import app.southstar21.patches.reddit.shared.method
import app.southstar21.patches.reddit.shared.mutable
import app.southstar21.patches.reddit.shared.orChanged
import app.southstar21.patches.reddit.shared.parameters1
import app.southstar21.patches.reddit.shared.string
import app.southstar21.patches.reddit.shared.theOnly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CARD = "Lapp/southstar21/extension/reddit/SettingsCard;"
private const val ROW = "Lapp/southstar21/extension/reddit/SettingsCard\$Row;"
private const val BRIDGE = "Lapp/southstar21/extension/reddit/Bridge;"
private const val SECTION = "section_header_"
private const val COMPOSED_VIEWS = "Landroidx/compose/ui/viewinterop/"

/** Reddit's own settings: a lazy list of sections, and what it takes to put a view into it. */
internal class SettingsList(
    /** Lists the sections, once the page is composed and whenever they change. */
    val lists: Method,
    /** Where it starts going through them. */
    val at: Int,
    /** Holds the list to add rows to by then. */
    val register: Int,
    /** Adds one row: the list, its key, its type, what it composes, which of those are left out. */
    val item: MethodReference,
    /** AndroidView */
    val view: Method,
) {
    val type = item.parameterTypes[0].toString()

    /** Kotlin's Function3, which Reddit's build has renamed. */
    val content = item.parameterTypes[3].toString()
}

context(patchContext: BytecodePatchContext)
internal fun findSettingsList(modifier: String): SettingsList {
    val lists = classWithString(SECTION).method("list of settings") { it.hasString(SECTION) }
    val code = lists.code
    val header = code.indexOfFirst { it.string == SECTION }
    val item = code.drop(header).mapNotNull { it.call }.firstOrNull { call ->
        val types = call.parameterTypes.map(Any::toString)
        call.returnType == "V" && types.size == 5 && types[0] == call.definingClass && types[1] == OBJECT && types[4] == "I"
    }.orChanged("a row of the settings")
    val type = item.parameterTypes[0].toString()
    val at = code.take(header).indexOfLast { it.call?.let { call -> call.name == "iterator" && call.parameterTypes.isEmpty() } == true }
    val cast = code.take(maxOf(at, 0)).indexOfLast {
        it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == type
    }
    // Close together, or the list was something else in between.
    if (at < 0 || cast < 0 || at - cast > 3) null.orChanged("the start of the settings")
    classOf(item.parameterTypes[3].toString()).method("invoke") {
        it.name == "invoke" && it.parameters1 == listOf(OBJECT, OBJECT, OBJECT) && it.returnType == OBJECT
    }
    val views = mutableListOf<Method>()
    patchContext.classDefForEach { classDef ->
        if (!classDef.type.startsWith(COMPOSED_VIEWS)) return@classDefForEach
        views += classDef.methods.filter {
            val types = it.parameters1
            it.isStatic && it.returnType == "V" && types.size == 6 && types[0] == FUNCTION1 && types[1] == modifier &&
                types[2] == FUNCTION1 && types[4] == "I" && types[5] == "I"
        }
    }
    return SettingsList(lists, at, (code[cast] as OneRegisterInstruction).registerA, item, views.theOnly("way to compose a view"))
}

context(patchContext: BytecodePatchContext)
internal fun addSettingsCard(list: SettingsList) {
    patchContext.mutableClassDefBy(ROW).apply {
        interfaces.add(list.content)
        accessFlags = accessFlags or AccessFlags.PUBLIC.value
    }
    fillStub(
        BRIDGE,
        "addRow",
        2,
        """
            check-cast p0, ${list.type}
            check-cast p2, ${list.content}
            const/4 v0, 0x0
            const/4 v1, 0x2
            invoke-static { p0, p1, v0, p2, v1 }, ${list.item}
            return-void
        """,
    )
    // The last number: the update function is left out.
    fillStub(
        BRIDGE,
        "composeView",
        6,
        """
            move-object v0, p0
            move-object v1, p1
            check-cast v1, ${list.view.parameters1[1]}
            const/4 v2, 0x0
            move-object v3, p2
            check-cast v3, ${list.view.parameters1[3]}
            const/4 v4, 0x6
            const/4 v5, 0x4
            invoke-static/range { v0 .. v5 }, ${list.view}
            return-void
        """,
    )
    mutable(list.lists).apply {
        check(instructions[list.at].call?.name == "iterator")
        addInstructions(
            list.at,
            "invoke-static/range { v${list.register} .. v${list.register} }, $CARD->add($OBJECT)V",
        )
    }
}
