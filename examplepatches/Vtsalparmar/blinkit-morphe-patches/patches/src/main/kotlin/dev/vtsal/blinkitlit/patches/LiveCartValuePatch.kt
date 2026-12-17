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
    name = "v", parameters = emptyList(), returnType = "V")
private object V3Restore : Fingerprint(definingClass = LEGACY + "cartStripV3/CartStripV3;",
    name = "e", parameters = emptyList(), returnType = "V")
private object ThreeDTitle : Fingerprint(definingClass = LEGACY + "cartStrip3D/CartStrip3D;",
    name = "v", parameters = emptyList(), returnType = "V")
private object ComposeTitle : Fingerprint(definingClass = COMPOSE + "composable/a;",
    name = "G", parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), returnType = "Ljava/lang/Object;")
private object ThreeDCount : Fingerprint(definingClass = LEGACY + "cartStrip3D/CartStrip3D;",
    name = "t", parameters = emptyList(), returnType = "V")
private object V3Count : Fingerprint(definingClass = LEGACY + "cartStripV3/CartStripV3;",
    name = "t", parameters = emptyList(), returnType = "V")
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
        targets = listOf(AppTarget(version = "18.45.1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180451), isExperimental = false))))
    dependsOn(inAppIconPicker)
    extendWith("extensions/extension.mpe")
    execute {
        // Instrument every exact text bind in each verified strip variant, including
        // count and animation updates omitted by Alpha 1. The helper modifies only
        // native item-count labels; title, animation and cart actions stay stock.
        val binds = listOf(
            Triple(V2Title.method, 39, listOf(10, 1)),
            Triple(ThreeDTitle.method, 11, listOf(6)),
            Triple(ThreeDCount.method, 4, listOf(0)),
            Triple(V3Title.method, 42, listOf(14, 11)),
            Triple(V3Restore.method, 35, listOf(7)),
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
        // Lit's Compose renderer converges on the subtitle in v22.
        val render = ComposeTitle.method
        val compose = checkNotNull(render.implementation).instructions.toList()
        check(render.accessFlags == 17 && render.implementation?.registerCount == 39)
        fun methodAt(index: Int) = (compose[index] as ReferenceInstruction).reference as MethodReference
        val padding = compose[183] as FiveRegisterInstruction
        check(padding.opcode == Opcode.INVOKE_STATIC && padding.registerC == 4 && padding.registerD == 3 &&
            methodAt(183).definingClass == "Lcom/blinkit/blink/elements/compose/extensions/e;" &&
            methodAt(183).name == "j" && compose[184].opcode == Opcode.MOVE_RESULT_OBJECT &&
            (compose[184] as OneRegisterInstruction).registerA == 17)
        val clip = compose[252] as FiveRegisterInstruction
        check(clip.opcode == Opcode.INVOKE_STATIC && clip.registerC == 3 && clip.registerD == 8 &&
            methodAt(252).definingClass == "Landroidx/compose/ui/draw/h;" && methodAt(252).name == "b")
        val subtitle = (compose[444] as ReferenceInstruction).reference as FieldReference
        check(compose[444].opcode == Opcode.IGET_BOOLEAN &&
            subtitle.definingClass == COMPOSE + "composable/a;" && subtitle.name == "g" && subtitle.type == "Z")
        render.addInstructions(445, """
            invoke-static/range {v22 .. v22}, $HELPER->composeSubtitle(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v22
            check-cast v22, $TEXT
        """.trimIndent())
        render.addInstructions(185, """
            invoke-static/range {v17 .. v17}, Ldev/vtsal/blinkitlit/extension/CartPillGlow;->composeOuterModifier(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v17
            check-cast v17, Landroidx/compose/ui/n;
        """.trimIndent())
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
