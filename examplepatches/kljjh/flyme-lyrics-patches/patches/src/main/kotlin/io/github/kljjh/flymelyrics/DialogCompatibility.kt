package io.github.kljjh.flymelyrics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal object DialogCompatibility {
    const val HOST = "Lio/github/kljjh/flymelyrics/FlymeDialog;"
    const val DIALOG = "Lapp/morphe/extension/shared/ui/CustomDialog;"
    const val BUILDER = "Lapp/morphe/extension/shared/ui/CustomDialog\$Builder;"
    private const val CTX = "Landroid/content/Context;"
    private const val TEXT = "Ljava/lang/CharSequence;"
    private const val ACTION = "Ljava/lang/Runnable;"
    private const val VIEW = "Landroid/view/View;"
    private val hostArgs = listOf(CTX, TEXT, VIEW, ACTION, TEXT, ACTION)

    fun bind(host: MutableClass, lookup: (String) -> ClassDef?) {
        val original = host.methods.singleOrNull { it.name == "show" && it.parameterTypes.map { t -> t.toString() } == hostArgs && it.returnType == "V" && AccessFlags.STATIC.isSet(it.accessFlags) }
            ?: throw PatchException("Missing Flyme dialog adapter")
        val legacy = lookup(DIALOG)?.methods?.any { it.name == "create" && AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.map { t -> t.toString() } ==
                listOf(CTX, TEXT, TEXT, "Landroid/widget/EditText;", TEXT, ACTION, ACTION, TEXT, ACTION, "Z") && it.returnType == "Landroid/util/Pair;" } == true
        val builder = lookup(BUILDER)
        val calls = listOf("<init>($CTX)V", "setTitle($TEXT)$BUILDER", "addContent($VIEW)$BUILDER",
                "setOkButton($ACTION)$BUILDER", "setCancelButton()$BUILDER", "setNeutralButton($TEXT$ACTION)$BUILDER",
                "keepOpenOnNeutralClick()$BUILDER", "show()$DIALOG")
        val available = builder?.methods?.filter { AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }
                ?.map { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }?.toSet().orEmpty()
        val missing = calls.filterNot { it in available }
        if (missing.isNotEmpty()) {
            if (legacy) return
            throw PatchException("Unsupported official settings dialog: neither legacy create nor complete Builder (missing ${missing.joinToString()})")
        }
        val code = buildString {
            appendLine("new-instance v0, $BUILDER")
            appendLine("invoke-direct {v0, p0}, $BUILDER->${calls.first()}")
            val args = listOf(", p1", ", p2", ", p3", "", ", p4, p5", "")
            args.forEachIndexed { i, registers ->
                appendLine("invoke-virtual {v0$registers}, $BUILDER->${calls[i+1]}")
                appendLine("move-result-object v0")
            }
            appendLine("invoke-virtual {v0}, $BUILDER->${calls.last()}")
            appendLine("return-void")
        }
        val replacement = ImmutableMethod(HOST, original.name, original.parameters, "V", original.accessFlags,
                original.annotations, original.hiddenApiRestrictions, MutableMethodImplementation(7)).toMutable().apply { addInstructions(0, code) }
        host.methods.remove(original)
        host.methods.add(replacement)
    }
}
