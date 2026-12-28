package app.aqua.patches.gboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val RUNTIME = "Ldev/coloros17/gboard/extension/runtime/AquaClipboardRuntime;"
private const val CTX = "Landroid/content/Context;"
private const val TV = "Landroid/widget/TextView;"

@Suppress("unused")
val gboardClipboardCharLimitPatch = patch(
    name = "Clipboard Custom Character Limit",
    description = "Configure text length, history, preview lines and encrypted clipboard backups in Aqua Settings.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(colorOs17SettingsResourcePatch)
    extendWith("extensions/coloros17-gboard.mpe")

    execute {
        val runtime = mutableClassDefBy(RUNTIME)
        fun enable(name: String) {
            runtime.methods.single { it.name == name }.replaceInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        fun methods(type: String): List<MutableMethod> {
            if (classDefByOrNull { it.type == type } == null) return emptyList()
            return mutableClassDefBy(type).methods.filter { it.implementation != null }
        }

        fun MutableMethod.containsText(text: String) = implementation!!.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
        }

        // Build 176125094 and the preceding arm64 layout. Require semantic anchors as
        // well as class names, since unrelated classes move into these slots on updates.
        for ((provider, flag, capture, lengthHelper, adapter, holder) in listOf(
            ClipLayout("Lfsi;", "Lftw;", "Lfsn;", "Lftf;", "Lfse;", "Lfsc;"),
            ClipLayout("Lfsg;", "Lftu;", "Lfsl;", "Lftd;", "Lfsc;", "Lfsa;"),
        )) {
            val ttl = methods(provider).singleOrNull {
                it.returnType == "J" && it.parameterTypes.map(CharSequence::toString) == listOf(CTX) &&
                    AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation!!.registerCount >= 6 &&
                    it.containsText("getUnpinnedItemTimeLimitInMilliSeconds") &&
                    it.containsText("ClipboardContentProviderUtils.java")
            }
            // All stock callers (including both query paths and pruning) share this getter.
            // Zero is a sentinel to continue into the untouched Gboard implementation.
            if (ttl != null) {
                ttl.addInstructions(0, """
                    invoke-static/range {p0 .. p0}, $RUNTIME->expiry(${CTX})J
                    move-result-wide v0
                    const-wide/16 v2, 0x0
                    cmp-long v4, v0, v2
                    if-eqz v4, :stock
                    return-wide v0
                """.trimIndent(), ExternalLabel("stock", ttl.getInstruction(0)))
                enable("hasRetention")
                val loader = methods(if (provider == "Lfsi;") "Lfre;" else "Lfrc;").singleOrNull {
                    it.name == "call" && it.containsText("timestamp DESC limit %d")
                }
                val alternate = methods(provider).singleOrNull {
                    it.name == "k" && it.containsText("(%s OR %s OR %s)")
                }
                val prune = methods(capture).singleOrNull { it.containsText("deleteExpiredItemsInternal") }
                if (loader != null && alternate != null && prune != null &&
                    installHistoryHooks(loader, alternate, prune)) enable("hasHistory")
            }

            val initializer = methods(flag).singleOrNull {
                it.name == "<clinit>" && it.containsText("text_clip_item_char_limit")
            }
            val setup = initializer?.implementation?.instructions?.toList().orEmpty()
            val start = setup.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "text_clip_item_char_limit"
            }
            val store = setup.getOrNull(start + 4)
            val field = if (start >= 0 && store?.opcode == Opcode.SPUT_OBJECT)
                (store as ReferenceInstruction).reference.toString() else null
            var capturePatched = false
            if (field != null) {
                for (type in listOf(capture, lengthHelper)) {
                    for (method in methods(type)) {
                        val code = method.implementation!!.instructions.toList()
                        val hits = code.indices.filter { i ->
                            i + 5 < code.size && code[i].opcode == Opcode.SGET_OBJECT &&
                                (code[i] as ReferenceInstruction).reference.toString() == field &&
                                code[i+1].opcode == Opcode.INVOKE_INTERFACE &&
                                code[i+2].opcode == Opcode.MOVE_RESULT_OBJECT &&
                                code[i+3].opcode == Opcode.CHECK_CAST &&
                                (code[i+4] as? ReferenceInstruction)?.reference?.toString() ==
                                    "Ljava/lang/Long;->intValue()I" && code[i+5].opcode == Opcode.MOVE_RESULT
                        }
                        if (hits.isEmpty()) continue
                        for (i in hits.asReversed()) {
                            val r = (code[i+5] as OneRegisterInstruction).registerA
                            method.addInstructions(i+6, """
                                invoke-static/range {v$r .. v$r}, $RUNTIME->length(I)I
                                move-result v$r
                            """.trimIndent())
                        }
                        if (type == capture && method.parameterTypes.firstOrNull()?.toString() == CTX) {
                            val p = if (AccessFlags.STATIC.isSet(method.accessFlags)) "p0" else "p1"
                            method.addInstructions(0, "invoke-static/range {$p .. $p}, $RUNTIME->setAppContext(${CTX})V")
                            capturePatched = true
                        }
                    }
                }
            }
            if (capturePatched) enable("hasLength")

            // The original holder parameter is overwritten during binding. Hook the
            // actual TextView loads instead, without reading any clipboard text.
            val keyboard = "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;"
            val linked = classDefByOrNull { it.type == keyboard }?.fields?.any { it.type == adapter } == true
            if (!linked) continue
            val bind = methods(adapter).singleOrNull {
                it.name == "p" && it.returnType == "V" && it.parameterTypes.size == 2 &&
                    it.parameterTypes.last().toString() == "I"
            } ?: continue
            val code = bind.implementation!!.instructions.toList()
            val reads = code.indices.filter {
                code[it].opcode == Opcode.IGET_OBJECT &&
                    (code[it] as ReferenceInstruction).reference.toString() == "$holder->t:$TV"
            }
            if (reads.isEmpty()) continue
            for (i in reads.asReversed()) {
                val r = (code[i] as OneRegisterInstruction).registerA
                bind.addInstructions(i+1, "invoke-static/range {v$r .. v$r}, $RUNTIME->preview($TV)V")
            }
            enable("hasPreview")
        }
        // Provider writes may overwrite p0. Notify at entry, then debounce on the
        // worker so the transaction completes before reading the clipboard.
        val mutations = methods("Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardContentProvider;")
            .filter { it.name in setOf("insert", "delete", "update") &&
                it.parameterTypes.firstOrNull()?.toString() == "Landroid/net/Uri;" }
        if (mutations.map { it.name }.toSet().size == 3) {
            mutations.forEach {
                it.addInstructions(0, "invoke-static/range {p0 .. p0}, " +
                    "Ldev/coloros17/gboard/extension/settings/AutoBackup;->clipboard(Landroid/content/ContentProvider;)V")
            }
            enable("hasAutoBackup")
        }
        enable("isInstalled")
    }
}

private data class ClipLayout(
    val provider: String, val flag: String, val capture: String,
    val lengthHelper: String, val adapter: String, val holder: String,
)

// Validate all paths before editing. In particular, the UI and cleanup must agree
// on capacity. These registers are the results of existing instructions.
private fun installHistoryHooks(loader: MutableMethod, alternate: MutableMethod, prune: MutableMethod): Boolean {
    val edits = mutableListOf<() -> Unit>()
    for (method in listOf(loader, alternate, prune)) {
        val code = method.implementation!!.instructions.toList()
        fun matches(i: Int, op: Opcode, value: Long) =
            code.getOrNull(i)?.opcode == op && (code[i] as? WideLiteralInstruction)?.wideLiteral == value
        fun after(i: Int, name: String, wide: Boolean = false) {
            val r = (code[i] as OneRegisterInstruction).registerA
            val end = if (wide) r + 1 else r
            val type = if (wide) "J" else "I"
            val move = if (wide) "move-result-wide" else "move-result"
            edits.add {
                method.addInstructions(i + 1, """
                    invoke-static/range {v$r .. v$end}, $RUNTIME->$name($type)$type
                    $move v$r
                """.trimIndent())
            }
        }
        if (method === prune) {
            val start = code.indices.singleOrNull { matches(it, Opcode.CONST_16, 120) } ?: return false
            if (!matches(start + 6, Opcode.CONST_16, 99) ||
                !matches(start + 17, Opcode.ADD_INT_LIT8, -100)) return false
            after(start, "expand")
            after(start + 6, "expand")
            after(start + 17, "shrink")
            continue
        }
        val max = code.indices.singleOrNull {
            (code[it] as? ReferenceInstruction)?.reference?.toString() == "Ljava/lang/Math;->max(JJ)J"
        } ?: return false
        if (max < 2 || code[max - 1].opcode != Opcode.MOVE_RESULT_WIDE ||
            (code[max - 2] as? ReferenceInstruction)?.reference?.toString()?.endsWith("->m(IJ)J") != true)
            return false
        after(max - 1, "threshold", true)
        val limits = code.indices.filter {
            matches(it, Opcode.CONST_16, 100) || matches(it, Opcode.RSUB_INT_LIT8, 100)
        }
        if (limits.size != (if (method === loader) 4 else 2) || limits.first() <= max) return false
        limits.forEach { after(it, "expand") }
        if (method === loader) {
            // The loader also stops after five distinct clip timestamps.
            val group = code.indices.singleOrNull {
                it > limits.last() && matches(it, Opcode.CONST_4, 5) &&
                    code.getOrNull(it + 1)?.opcode == Opcode.IF_GT
            } ?: return false
            after(group, "groups")
        }
    }
    edits.asReversed().forEach { it() }
    return true
}
