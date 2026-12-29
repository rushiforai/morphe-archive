package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import hooman.morphe.patches.swiftkey.toolbar.customToolbarPatch

// Adapted from gusruben/swiftkey-mods, GPL-3.0; retain strict checks on host consumers.
private const val ITEMS = "Lapp/morphe/extension/swiftkey/mods/toolbar/ToolbarItems;"
private const val ICONS = "Lapp/morphe/extension/swiftkey/mods/toolbar/ToolbarIcons;"
internal const val CAPITAL = "Lapp/morphe/extension/swiftkey/mods/typing/CapitalIPatch;"
private val Instruction.methodRef get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.stringRef get() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private object ItemFactory : Fingerprint(returnType = "Ljava/lang/Object;",
    strings = listOf("No toolbar item for toolbar item type "))
private object ToolbarBuild : Fingerprint(strings = listOf("seen_ordering", "changed_ordering", "toolbar_default_order_override"))

internal val modsToolbarPatch = bytecodePatch(description = "Supports extra toolbar buttons together with the toolbar editor.") {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(customToolbarPatch)
    extendWith("extensions/swiftkey.mpe")
    execute {
        val factory = ItemFactory.method
        // The toggle item is the factory-built class whose wide constructor
        // starts with the item id, takes several Suppliers and exactly one
        // Collection, and implements exactly one interface. 9.13.19.3 pinned
        // p0=I, p2/p11=Supplier, p9=Collection; 9.13.21.4 widened the same
        // shape (6 Suppliers, Lzd0/c;), while a second wide item (Lzd0/d;)
        // has no Supplier parameters at all.
        val toggleType = factory.instructions.mapNotNull { it.methodRef }.filter { ref ->
            val p = ref.parameterTypes.map(CharSequence::toString)
            ref.name == "<init>" && p.size >= 10 && p[0] == "I" &&
                p.count { it == "Ljava/util/function/Supplier;" } >= 2 &&
                p.count { it == "Ljava/util/Collection;" } == 1
        }.map { it.definingClass }.distinct().filter { type ->
            classDefByOrNull(type)?.interfaces?.size == 1
        }.singleOrNull() ?: throw PatchException("Toggle toolbar constructor changed")
        val message = factory.instructions.indexOfFirst { it.stringRef == "No toolbar item for toolbar item type " }
        val start = (message - 1 downTo 0).firstOrNull { i ->
            factory.instructions[i].opcode == Opcode.NEW_INSTANCE &&
                ((factory.instructions[i] as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Ljava/lang/IllegalArgumentException;"
        } ?: throw PatchException("Toolbar factory failure branch changed")
        val free = factory.getInstruction<OneRegisterInstruction>(start).registerA
        val idCall = (message + 1 until factory.instructions.size).first { factory.instructions[it].opcode == Opcode.INVOKE_STATIC }
        val id = factory.getInstruction<FiveRegisterInstruction>(idCall).registerC
        if (free > 15 || id > 15) throw PatchException("Toolbar factory registers out of range")

        // Editor already has a factory case, but its stock item can be hidden.
        val editorCase = (0 until start).singleOrNull { index ->
            val literal = factory.instructions[index]
            val branch = factory.instructions[index + 1]
            literal.opcode == Opcode.CONST_16 && (literal as NarrowLiteralInstruction).narrowLiteral == 36 &&
                branch.opcode == Opcode.IF_EQ && (branch as TwoRegisterInstruction).registerA == id &&
                branch.registerB == (literal as OneRegisterInstruction).registerA
        } ?: throw PatchException("Stock toolbar editor case changed")
        val editorTemp = factory.getInstruction<OneRegisterInstruction>(editorCase).registerA

        factory.addInstructionsWithLabels(start, """
            const-class v$free, $toggleType
            invoke-static {v$free, v$id}, $ITEMS->create(Ljava/lang/Class;I)Ljava/lang/Object;
            move-result-object v$free
            if-eqz v$free, :stock_item
            return-object v$free
        """, ExternalLabel("stock_item", factory.getInstruction(start)))
        factory.addInstructionsWithLabels(editorCase, """
            const-class v$editorTemp, $toggleType
            invoke-static {v$editorTemp, v$id}, $ITEMS->createEditor(Ljava/lang/Class;I)Ljava/lang/Object;
            move-result-object v$editorTemp
            if-eqz v$editorTemp, :stock_editor
            return-object v$editorTemp
        """, ExternalLabel("stock_editor", factory.getInstruction(editorCase)))

        val itemInterface = classDefBy(toggleType).interfaces.singleOrNull()
            ?: throw PatchException("Toolbar item interface changed")
        val iconGetter = classDefBy(itemInterface).methods.singleOrNull {
            it.returnType == "I" && it.parameterTypes.isEmpty() && it.name != "getItemId"
        }?.name ?: throw PatchException("Toolbar icon getter changed")
        fun Instruction.isIcon() = methodRef?.let {
            it.name == iconGetter && it.returnType == "I" && it.parameterTypes.isEmpty() &&
                it.definingClass in listOf(itemInterface, toggleType)
        } == true
        fun MethodReference.destination(): String? = when {
            name == "setImageResource" && returnType == "V" && parameterTypes.map(CharSequence::toString) == listOf("I") ->
                "setImageResource(Landroid/widget/ImageView;I)V"
            name == "getDrawable" && definingClass == "Landroid/content/Context;" && parameterTypes.map(CharSequence::toString) == listOf("I") ->
                "getDrawable(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;"
            else -> null
        }
        val readers = mutableListOf<Pair<String, String>>()
        classDefForEach { cls -> cls.methods.filter { m -> m.implementation?.instructions?.any { it.isIcon() } == true }
            .forEach { readers += cls.type to it.toString() } }
        var consumers = 0
        for ((type, signature) in readers) {
            val method = mutableClassDefBy(type).methods.single { it.toString() == signature }
            // This exact bridge returns an ID; the editor consumes it later, through ToolbarIcons.
            if (type == "Lapp/morphe/extension/swiftkey/ToolbarBridge;" && method.name == "icon" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") && method.returnType == "I") continue
            for (i in method.instructions.indices.filter { method.instructions[it].isIcon() }) {
                val result = method.getInstruction(i + 1)
                if (result.opcode != Opcode.MOVE_RESULT) throw PatchException("No icon result in $method")
                val register = (result as OneRegisterInstruction).registerA
                val useIndex = (i + 2 until minOf(i + 10, method.instructions.size)).firstOrNull { at ->
                    val insn = method.instructions[at]
                    insn.opcode == Opcode.INVOKE_VIRTUAL && insn.methodRef?.destination() != null &&
                        (insn as? FiveRegisterInstruction)?.let { it.registerCount == 2 && it.registerD == register } == true
                } ?: throw PatchException("Unhandled toolbar icon use in $method")
                val use = method.getInstruction<FiveRegisterInstruction>(useIndex)
                val destination = method.instructions[useIndex].methodRef!!.destination()
                method.replaceInstruction(useIndex, "invoke-static {v${use.registerC}, v${use.registerD}}, $ICONS->$destination")
                consumers++
            }
        }
        if (consumers == 0) throw PatchException("No toolbar icon consumers found")
    }
}

internal fun BytecodePatchContext.registerToolbarItem(addMethod: String) {
    val field = ToolbarBuild.method.instructions.mapNotNull {
        if (it.opcode == Opcode.SGET_OBJECT) (it as? ReferenceInstruction)?.reference as? FieldReference else null
    }.firstOrNull { it.type == "Ljava/util/List;" } ?: throw PatchException("Known toolbar items changed")
    val clinit = mutableClassDefBy(field.definingClass).methods.single { it.name == "<clinit>" }
    clinit.addInstructions(clinit.instructions.lastIndex, """
        sget-object v0, $field
        invoke-static {v0}, $ITEMS->$addMethod(Ljava/util/List;)Ljava/util/List;
        move-result-object v0
        sput-object v0, $field
    """)
}

private object Prediction : Fingerprint(definingClass = "Lcom/microsoft/fluency/Prediction;", name = "getPrediction", returnType = "Ljava/lang/String;")
private object Term : Fingerprint(definingClass = "Lcom/microsoft/fluency/Prediction;", name = "get", returnType = "Lcom/microsoft/fluency/Term;", parameters = listOf("I"))

@Suppress("unused")
val capitalIPatch = bytecodePatch(name = "Capital I", description = "Adds an optional i / I button to capitalise the English pronoun I.", default = false) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(modsToolbarPatch)
    extendWith("extensions/swiftkey.mpe")
    execute {
        mutableClassDefBy(CAPITAL)
            .methods.singleOrNull { it.name == "isPatchEnabled" }
            ?.replaceInstructions(0, "const/4 v0, 0x1\nreturn v0")
            ?: throw PatchException("Could not find CapitalIPatch.isPatchEnabled()")

        mutableClassDefBy("Lcom/touchtype/KeyboardService;").methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
            .addInstructions(0, "invoke-static {p0}, $CAPITAL->init(Landroid/content/Context;)V")
        for ((method, convert, terms) in listOf(Triple(Prediction.method, "convertPrediction", false), Triple(Term.method, "convertTerms", true))) {
            val call = method.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT && it.methodRef?.name == convert }
            if (call < 0 || method.instructions[call + 1].opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("Prediction conversion changed: $convert")
            val r = method.getInstruction<OneRegisterInstruction>(call + 1).registerA
            method.addInstructions(call + 2, if (terms) "invoke-static {p0, v$r}, $CAPITAL->fixTerms(Ljava/lang/Object;[Ljava/lang/Object;)V" else """
                invoke-static {p0, v$r}, $CAPITAL->fixPrediction(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$r
            """)
        }
        registerToolbarItem("addCapitalI")
    }
}
