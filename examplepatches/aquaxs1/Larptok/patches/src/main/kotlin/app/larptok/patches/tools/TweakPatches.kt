/*
 * Hook points follow Metra (icysymmetra/tiktok-patches-for-morphe, with parts from Hushfeed,
 * GPLv3): the count formatters, TTVideoEngine.setLooping, TikTok's window flag writes and the
 * suggestion cell binds. Rewritten for Larptok's own extension and switches.
 */
package app.larptok.patches.tools

import app.larptok.patches.hub.larptokHubPatch
import app.larptok.patches.shared.Constants.COMPATIBILITY_TIKTOK
import app.larptok.patches.shared.addInstructionsAtControlFlowLabel
import app.larptok.patches.shared.larptokCorePatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TOOLS = "Lapp/larptok/extension/tools"
private const val STRING = "Ljava/lang/String;"

// ---- Exact counts ---------------------------------------------------------------------------------

private fun Method.isCountFormatter(): Boolean =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == STRING &&
        parameterTypes.map { it.toString() } == listOf("J") && (implementation?.registerCount ?: 0) > 2

/** TikTok's count formatters: a long in, "1.2M" out. The main one and its copies carry "1.0M" and "1.0B". */
private object CountFormatterFingerprint : Fingerprint(
    returnType = STRING,
    parameters = listOf("J"),
    filters = listOf(string("1.0M"), string("1.0B")),
    custom = { method, _ -> method.isCountFormatter() },
)

/** The compact formatters of the feed rail: under 10,000 whole, the rest through the number formatter twice. */
private object CompactCountFormatterFingerprint : Fingerprint(
    returnType = STRING,
    parameters = listOf("J"),
    custom = { method, _ ->
        method.isCountFormatter() && method.implementation!!.instructions.any {
            (it as? WideLiteralInstruction)?.wideLiteral == 10_000L
        } && method.implementation!!.instructions.count { instruction ->
            val called = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC && called != null &&
                called.returnType == "Ljava/lang/CharSequence;" &&
                called.parameterTypes.map { it.toString() }.let {
                    it.size == 5 && it[0] == "Ljava/lang/Number;" && it[2] == "I" &&
                        it[3] == "Ljava/lang/Boolean;" && it[4] == "I"
                }
        } == 2
    },
)

@Suppress("unused")
val exactCountsPatch = bytecodePatch(
    name = "Exact counts",
    description = "Shows likes, comments, shares and other counts as full numbers (1,234,567 instead " +
        "of 1.2M). Switch it in the Larptok Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    dependsOn(larptokHubPatch, larptokCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val formatters = CountFormatterFingerprint.matchAll() + CompactCountFormatterFingerprint.matchAll()
        if (formatters.isEmpty()) throw PatchException("Exact counts: no count formatter found")
        formatters.map { it.method }.distinctBy { it.definingClass + it.name }.forEach { method ->
            // p0/p1 hold the long; v0 is a local the method writes before it reads.
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p0, p1}, $TOOLS/ExactCounts;->format(J)$STRING
                    move-result-object v0
                    if-eqz v0, :tiktok
                    return-object v0
                """,
                ExternalLabel("tiktok", method.getInstruction(0)),
            )
        }
    }
}

// ---- Stop video looping ------------------------------------------------------------------------

private object VideoEngineSetLoopingFingerprint : Fingerprint(
    definingClass = "Lcom/ss/ttvideoengine/TTVideoEngine;",
    name = "setLooping",
    returnType = "V",
    parameters = listOf("Z"),
)

@Suppress("unused")
val stopVideoLoopPatch = bytecodePatch(
    name = "No video loop",
    description = "Stops a video at its end instead of playing it again. Switch it in the Larptok Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    dependsOn(larptokHubPatch, larptokCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        VideoEngineSetLoopingFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $TOOLS/VideoLoop;->looping(Z)Z
                move-result p1
            """,
        )
    }
}

// ---- Allow screenshots ---------------------------------------------------------------------------

private const val WINDOW = "Landroid/view/Window;"
private const val LAYOUT_PARAMS = "Landroid/view/WindowManager\$LayoutParams;"
private val WINDOW_CALLS = mapOf(
    "addFlags" to "addFlags($WINDOW" + "I)V",
    "setFlags" to "setFlags($WINDOW" + "II)V",
    "setAttributes" to "setAttributes($WINDOW$LAYOUT_PARAMS)V",
)
private val CAPTURE_CALLBACKS = setOf("registerScreenCaptureCallback", "unregisterScreenCaptureCallback")

private data class Site(val owner: ClassDef, val method: Method, val index: Int, val smali: String)

private fun ownCode(type: String) = type.startsWith("Lapp/larptok/") || type.startsWith("Lapp/morphe/")

@Suppress("unused")
val allowScreenshotsPatch = bytecodePatch(
    name = "Allow screenshots",
    description = "Lets screenshots and screen recordings work on every TikTok screen instead of coming " +
        "out black, and stops TikTok from reacting to them. Switch it in the Larptok Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    dependsOn(larptokHubPatch, larptokCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val sites = mutableListOf<Site>()
        classDefForEach { owner ->
            if (ownCode(owner.type)) return@classDefForEach
            owner.methods.forEach { method ->
                method.implementation?.instructions?.forEachIndexed { index, instruction ->
                    when (instruction.opcode) {
                        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> {
                            val called = (instruction as ReferenceInstruction).reference as? MethodReference
                                ?: return@forEachIndexed
                            if (called.name in CAPTURE_CALLBACKS && called.definingClass == "Landroid/app/Activity;") {
                                // TikTok's screenshot detection: never registered.
                                sites += Site(owner, method, index, "nop")
                                return@forEachIndexed
                            }
                            val target = WINDOW_CALLS[called.name] ?: return@forEachIndexed
                            if (called.definingClass != WINDOW) return@forEachIndexed
                            if ("${called.name}(${called.parameterTypes.joinToString("")})V".let {
                                    it != target.replace(WINDOW, "")
                                }) return@forEachIndexed
                            val call = when (instruction) {
                                is FiveRegisterInstruction -> "invoke-static { " + listOf(
                                    instruction.registerC, instruction.registerD, instruction.registerE,
                                    instruction.registerF, instruction.registerG,
                                ).take(instruction.registerCount).joinToString(", ") { "v$it" } + " }, "
                                is RegisterRangeInstruction -> "invoke-static/range { v${instruction.startRegister} .. v" +
                                    "${instruction.startRegister + instruction.registerCount - 1} }, "
                                else -> return@forEachIndexed
                            }
                            sites += Site(owner, method, index, "$call$TOOLS/ScreenCapture;->$target")
                        }
                        Opcode.IPUT -> {
                            val field = (instruction as ReferenceInstruction).reference as? FieldReference
                                ?: return@forEachIndexed
                            if (field.definingClass != LAYOUT_PARAMS || field.name != "flags") return@forEachIndexed
                            val store = instruction as TwoRegisterInstruction
                            sites += Site(
                                owner, method, index,
                                "invoke-static { v${store.registerB}, v${store.registerA} }, " +
                                    "$TOOLS/ScreenCapture;->setLayoutFlags(${LAYOUT_PARAMS}I)V",
                            )
                        }
                        else -> Unit
                    }
                }
            }
        }
        // With Metra patched in too, its own "Allow screenshots" may have taken these calls already.
        if (sites.isEmpty()) println("Allow screenshots: no window flag writes left to hook.")
        sites.groupBy { it.owner.type }.forEach { (_, inClass) ->
            val mutable = mutableClassDefBy(inClass.first().owner)
            inClass.groupBy { it.method }.forEach { (method, inMethod) ->
                val target = mutable.findMutableMethodOf(method)
                inMethod.forEach { target.replaceInstruction(it.index, it.smali) }
            }
        }
    }
}

// ---- Hide suggested accounts ---------------------------------------------------------------------

@Suppress("unused")
val hideAccountSuggestionsPatch = bytecodePatch(
    name = "Hide account suggestions",
    description = "Hides TikTok's suggested-account cards in the Inbox, on profiles, on the Friends tab " +
        "and in the feed. Switch it in the Larptok Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    dependsOn(larptokHubPatch, larptokCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Every suggestion cell extends AbsRecUserCell and binds in a real-named onBindItemView;
        // TitleAreaCell is the "Suggested accounts" header above them.
        val binds = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            if (!classDef.type.contains("/relation/usercard/impl/cell/") ||
                !(classDef.type.endsWith("RecUserCell;") || classDef.type.endsWith("/TitleAreaCell;"))
            ) {
                return@classDefForEach
            }
            classDef.methods.forEach { method ->
                if (method.name == "onBindItemView" && method.implementation != null) binds += classDef to method
            }
        }
        if (binds.isEmpty()) throw PatchException("Hide account suggestions: no suggestion cell binds found")
        binds.forEach { (classDef, original) ->
            val method = mutableClassDefBy(classDef).findMutableMethodOf(original)
            val self = method.implementation!!.registerCount - (method.parameters.size + 1)
            method.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .sortedDescending()
                .forEach { index ->
                    method.addInstructionsAtControlFlowLabel(
                        index,
                        "invoke-static/range {v$self .. v$self}, $TOOLS/SuggestedAccounts;->onBind(Ljava/lang/Object;)V",
                    )
                }
        }
    }
}
