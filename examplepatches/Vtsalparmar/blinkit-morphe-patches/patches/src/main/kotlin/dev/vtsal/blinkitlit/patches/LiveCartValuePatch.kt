package dev.vtsal.blinkitlit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LEGACY = "Lcom/blinkit/commons/ui/ui/snippets/cartStrip/"
private const val COMPOSE = "Lcom/blinkit/blink/components/compose/components/cartstrip/"
private const val PROP = COMPOSE + "models/ui/CartStripUIProp;"
private const val TEXT = "Lcom/blinkit/blink/elements/compose/elements/text/models/e;"
private const val HELPER = "Ldev/vtsal/blinkitlit/extension/LiveCartValue;"
private const val ZTEXT = "Lcom/zomato/ui/atomiclib/data/text/ZTextData;"
private const val ZVIEW = "Lcom/zomato/ui/atomiclib/atom/ZTextView;"
private const val BVIEW = "Lcom/blinkit/blink/elements/ui/atoms/text/BlinkitTextView;"

private object V2Title : Fingerprint(definingClass = LEGACY + "cartStripV2/CartStripV2;",
    name = "setData", parameters = listOf(LEGACY + "cartStripV2/CartStripSnippetV2Data;"), returnType = "V")
private object V3Title : Fingerprint(definingClass = LEGACY + "cartStripV3/CartStripV3;",
    name = "w", parameters = emptyList(), returnType = "V")
private object V3Restore : Fingerprint(definingClass = LEGACY + "cartStripV3/CartStripV3;",
    name = "e", parameters = emptyList(), returnType = "V")
private object ThreeDTitle : Fingerprint(definingClass = LEGACY + "cartStrip3D/CartStrip3D;",
    name = "w", parameters = emptyList(), returnType = "V")
private object ComposeTitle : Fingerprint(definingClass = COMPOSE + "composable/b;",
    name = "I", parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), returnType = "Ljava/lang/Object;")
private object ThreeDCount : Fingerprint(definingClass = LEGACY + "cartStrip3D/CartStrip3D;",
    name = "u", parameters = emptyList(), returnType = "V")
private object V3Count : Fingerprint(definingClass = LEGACY + "cartStripV3/CartStripV3;",
    name = "u", parameters = emptyList(), returnType = "V")
private object V3Update : Fingerprint(definingClass = LEGACY + "cartStripV3/CartStripV3;",
    name = "y", parameters = listOf(LEGACY + "cartStripV3/CartStripUpdateData;"), returnType = "V")
private object CartChange : Fingerprint(
    definingClass = "Lcom/blinkit/quickdelivery/service/store/cart/modifiers/CartStateModifier;",
    name = "c", parameters = listOf("Ljava/util/LinkedHashMap;", "Lcom/blinkit/droidflux/interfaces/a;"),
    returnType = "Ljava/lang/Object;")

@Suppress("unused")
val liveCartValue = patch(
    name = "Show live cart value (Lit)",
    description = "Shows the cart subtotal and an animated glow on the View cart button across the bottom tabs. Excludes checkout charges.",
    default = true
) {
    compatibleWith(Compatibility(name = "Blinkit Lit", packageName = "com.grofers.customerapp.lit",
        apkFileType = ApkFileType.APK, appIconColor = 0xF8CB46,
        targets = listOf(AppTarget(version = "18.49.1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180491), isExperimental = false))))
    dependsOn(inAppIconPicker)
    extendWith("extensions/extension.mpe")
    execute {
        // Instrument every exact text bind in each verified strip variant, including
        // count and animation updates omitted by Alpha 1. The helper modifies only
        // native item-count labels; title, animation and cart actions stay stock.
        val binds = listOf(
            Triple(V2Title.method, 39, listOf(10, 1)),
            Triple(ThreeDTitle.method, 12, listOf(6)),
            Triple(ThreeDCount.method, 4, listOf(0)),
            Triple(V3Title.method, 41, listOf(13, 11)),
            Triple(V3Restore.method, 33, listOf(5)),
            Triple(V3Count.method, 39, listOf(2)),
            Triple(V3Update.method, 37, listOf(7, 4))
        )
        binds.forEach { (m, regs, viewRegs) ->
            check(m.implementation?.registerCount == regs)
            val code = checkNotNull(m.implementation).instructions.toList()
            val sites = code.withIndex().filter { (_, ins) ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.returnType == "V" &&
                    ((ref.definingClass == "Lcom/zomato/ui/atomiclib/utils/u0;" && ref.name == "C2" &&
                        ref.parameterTypes.firstOrNull()?.toString() == ZVIEW) ||
                     (ref.definingClass == "Lcom/blinkit/blink/elements/ui/atoms/text/b;" && ref.name == "j" &&
                        ref.parameterTypes.firstOrNull()?.toString() == BVIEW)) &&
                    ref.parameterTypes.getOrNull(1)?.toString() == ZTEXT
            }
            check(sites.size == viewRegs.size)
            sites.zip(viewRegs).asReversed().forEach { (site, viewReg) ->
                val ins = site.value
                when (ins.opcode) {
                    Opcode.INVOKE_STATIC -> {
                        val call = ins as FiveRegisterInstruction
                        check(call.registerCount == 2 && call.registerC == viewReg)
                    }
                    Opcode.INVOKE_STATIC_RANGE -> {
                        val call = ins as RegisterRangeInstruction
                        check(call.registerCount == 9 && call.startRegister == viewReg)
                    }
                    else -> error("Unexpected cart text bind")
                }
                m.addInstructions(site.index + 1, "invoke-static/range {v$viewReg .. v$viewReg}, $HELPER->bind(Landroid/view/View;)V")
            }
        }
        // At the common point after the animation/expand/stock branches converge,
        // v16 contains the final selected subtitle. Reading an observable state here
        // makes Compose invalidate this exact scope when the cart changes.
        val render = ComposeTitle.method
        check(render.accessFlags == 17 && render.implementation?.registerCount == 40)
        val code = checkNotNull(render.implementation).instructions.toList()
        val read = code.withIndex().filter { (_, ins) ->
            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
            ins.opcode == Opcode.IGET_BOOLEAN &&
                ref?.definingClass == COMPOSE + "composable/b;" && ref.name == "h" && ref.type == "Z"
        }.single()
        val reg = read.value as TwoRegisterInstruction
        check(reg.registerA == 4 && reg.registerB == 2)
        // Original clipped inner pill modifier, NOT outer full-width wrapper.
        val pillBackground = code.withIndex().single { (_, ins) ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ref?.definingClass == "Lcom/blinkit/blink/elements/compose/extensions/d;" && ref.name == "a" &&
                ref.parameterTypes.map { it.toString() } == listOf("Landroidx/compose/ui/n;",
                    "Lcom/blinkit/blink/elements/compose/background/models/a;", "Landroidx/compose/foundation/layout/z1;", "Landroidx/compose/runtime/f0;", "I", "I") &&
                ref.returnType == "Landroidx/compose/ui/n;"
        }
        val pillCall = pillBackground.value as RegisterRangeInstruction
        check(pillCall.startRegister == 2 && pillCall.registerCount == 6)
        val result = code[pillBackground.index+1]
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT && (result as OneRegisterInstruction).registerA == 2)
        // Original APK code unit 499: clip(modifier v3, shape v8), result v3.
        // Insert the drawing modifier OUTSIDE that clip, leaving the stock
        // clip, background, layout and click chain in place.
        // I contains TWO calls to draw.h.b: at original code units 499
        // (v3,v8 -> v3) and 949 (v14,v6 -> v6). Alpha 31 called single()
        // before checking registers. Match all operands and the result
        // BEFORE enforcing uniqueness, and restrict to the pill background.
        val clipCandidates = code.withIndex().filter { (index, ins) ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val clipCall = ins as? FiveRegisterInstruction
            val clipResult = code.getOrNull(index + 1)
            index < pillBackground.index &&
                ins.opcode == Opcode.INVOKE_STATIC &&
                ref?.definingClass == "Landroidx/compose/ui/draw/h;" &&
                ref.name == "b" && ref.parameterTypes.map { it.toString() } ==
                    listOf("Landroidx/compose/ui/n;", "Landroidx/compose/ui/graphics/v0;") &&
                ref.returnType == "Landroidx/compose/ui/n;" &&
                clipCall != null && clipCall.registerCount == 2 &&
                clipCall.registerC == 3 && clipCall.registerD == 9 &&
                clipResult?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                (clipResult as? OneRegisterInstruction)?.registerA == 3
        }
        check(clipCandidates.size == 1) {
            "Expected exactly one cart pill clip (v3,v8 -> v3) before background; found ${clipCandidates.size}"
        }
        val pillClip = clipCandidates.single()
        check(pillClip.index < pillBackground.index)
        val subtitleHook = """
            invoke-static/range {v16 .. v16}, $HELPER->composeSubtitle(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v16
            check-cast v16, $TEXT
        """.trimIndent()
        // Original offset 350: native padding modifier (v4,v3 -> v26).
        // Attach the outer draw AFTER padding, BEFORE stock shadow and
        // graphics layer; retain the inner border hook at the verified clip.
        val parentCandidates = code.withIndex().filter { (index, ins) ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val call = ins as? FiveRegisterInstruction
            val next = code.getOrNull(index + 1)
            index < pillClip.index && ins.opcode == Opcode.INVOKE_STATIC &&
                ref?.definingClass == "Lcom/blinkit/blink/elements/compose/extensions/d;" &&
                ref.name == "i" && ref.parameterTypes.map { it.toString() } ==
                    listOf("Landroidx/compose/ui/n;", "Landroidx/compose/foundation/layout/z1;") &&
                ref.returnType == "Landroidx/compose/ui/n;" &&
                call != null && call.registerCount == 2 && call.registerC == 4 && call.registerD == 2 &&
                next?.opcode == Opcode.MOVE_RESULT_OBJECT && (next as? OneRegisterInstruction)?.registerA == 26
        }
        // Optional exterior enhancement: a missing/ambiguous parent must
        // not break the already device-tested live subtotal and border.
        val hooks = mutableListOf(read.index + 1 to subtitleHook)
        parentCandidates.singleOrNull()?.let { parent ->
            hooks.add(parent.index + 2 to """
                invoke-static/range {v26 .. v26}, Ldev/vtsal/blinkitlit/extension/CartPillGlow;->composeOuterModifier(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v26
                check-cast v26, Landroidx/compose/ui/n;
            """.trimIndent())
        }
        hooks
            .sortedByDescending { it.first }.forEach { (index, hook) -> render.addInstructions(index, hook) }
        val change = CartChange.method
        check(change.accessFlags == 17 && change.implementation?.registerCount == 9)
        val returns = checkNotNull(change.implementation).instructions.toList().indices.filter {
            checkNotNull(change.implementation).instructions.toList()[it].opcode == Opcode.RETURN_OBJECT
        }
        check(returns.size == 10)
        returns.asReversed().forEach { i ->
            change.addInstructions(i, "invoke-static {}, $HELPER->changed()V")
        }
        installCallback("LiveCartValue")
        document("AndroidManifest.xml").use { markInstalled(it, "cart_value") }
    }
}
