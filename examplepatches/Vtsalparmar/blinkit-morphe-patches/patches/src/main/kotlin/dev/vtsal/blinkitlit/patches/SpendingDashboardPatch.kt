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
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val INSIGHTS_BAR = "Lcom/blinkit/consumerapp/ui/bottomnavbar/BottomNavBar;"
private const val INSIGHTS_CONFIG = "Lcom/blinkit/quickdelivery/config/models/PrimaryConfigData\$BottomNavBarData;"
private const val INSIGHTS_EXT = "Ldev/vtsal/blinkitlit/extension/InsightsNavigation;"

private object InsightsBind : Fingerprint(definingClass = INSIGHTS_BAR, name = "d", returnType = "V",
    parameters = listOf("Landroidx/fragment/app/FragmentActivity;", INSIGHTS_CONFIG,
        "Lcom/blinkit/consumerapp/ui/bottomnavbar/g;"))
private object InsightsNativeClick : Fingerprint(definingClass = INSIGHTS_BAR, name = "c", returnType = "V",
    parameters = listOf(INSIGHTS_BAR,"Landroid/content/Context;",
        "Lcom/blinkit/quickdelivery/config/models/PrimaryConfigData\$BottomNavBarData\$TabData;","Z","I"))
private object InsightsLegacyBack : Fingerprint(definingClass = "Landroidx/navigationevent/g;", name = "a",
    parameters = emptyList(), returnType = "V")
private const val INSIGHTS_INDICATOR = "Lcom/blinkit/consumerapp/ui/bottomnavbar/indicators/BottomNavBarIndicator;"
private object InsightsDraw : Fingerprint(definingClass = INSIGHTS_INDICATOR, name = "onDraw",
    parameters = listOf("Landroid/graphics/Canvas;"), returnType = "V")
private const val REQUEST_TYPE = "Lcom/blinkit/commons/core/loadingoverlays/ApiRequestType;"
private const val HISTORY_VM = "Lcom/blinkit/commonwidgetized/compose/screens/viewmodel/ComposeCwViewModel;"
private const val LEGACY_VM = "Lcom/blinkit/commonwidgetized/ui/ui/viewmodel/CwViewModel;"
private object ComposeHistoryResponse : Fingerprint(definingClass = HISTORY_VM, name = "zz",
    parameters = listOf("Ljava/lang/Object;", REQUEST_TYPE, "Lkotlin/coroutines/d;"), returnType = "Ljava/lang/Object;")
private object LegacyHistoryResponse : Fingerprint(definingClass = LEGACY_VM, name = "zz",
    parameters = listOf("Ljava/lang/Object;", REQUEST_TYPE, "Lkotlin/coroutines/d;"), returnType = "Ljava/lang/Object;")

@Suppress("unused")
val spendingDashboard = patch(
    name = "Show spending dashboard (Lit)",
    description = "Adds an Insights tab to view spending, order trends and shopping habits.",
    default = true
) {
    compatibleWith(Compatibility(name = "Blinkit Lit", packageName = "com.grofers.customerapp.lit",
        apkFileType = ApkFileType.APK, appIconColor = 0xF8CB46,
        targets = listOf(AppTarget(version = "18.43.0",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180430), isExperimental = false))))
    dependsOn(hideDistrictShortcut)
    extendWith("extensions/extension.mpe")
    execute {
        // Verified against base.apk classes2.dex. The existing district patch
        // prevents the sticker renderer from adding a child when Insights is on.
        // Add a local child after native binding. Never add fake IDs to the
        // controller's native fragment map or native BottomNavTabView array.
        val bind = InsightsBind.method
        check(bind.accessFlags == 17 && bind.implementation?.registerCount == 4)
        val code = checkNotNull(bind.implementation).instructions.toList()
        val end = code.indices.filter { code[it].opcode == Opcode.RETURN_VOID }.single()
        val prev = (code[end-1] as? ReferenceInstruction)?.reference as? MethodReference
        check(prev?.definingClass == INSIGHTS_BAR && prev.name == "setStickerUI")
        bind.addInstructions(end, "invoke-static {p0, p1}, $INSIGHTS_EXT->bind(Landroid/view/ViewGroup;Landroid/app/Activity;)V")
        bind.addInstructions(0, "invoke-static {p0}, $INSIGHTS_EXT->beforeBind(Landroid/view/ViewGroup;)V")
        // Verified native static click handler and AndroidX back dispatcher.
        val nativeClick = InsightsNativeClick.method
        check(nativeClick.accessFlags == 9 && nativeClick.implementation?.registerCount == 13)
        nativeClick.addInstructions(0, "invoke-static {p0}, $INSIGHTS_EXT->beforeNativeTab(Landroid/view/ViewGroup;)V")
        val back = InsightsLegacyBack.method
        check(back.accessFlags == 17 && back.implementation?.registerCount == 7)
        back.addInstructions(0, """
            invoke-static {}, $INSIGHTS_EXT->consumeBack()Z
            move-result v0
            if-eqz v0, :stock_back
            return-void
            :stock_back
            nop
        """.trimIndent())
        // activity_home.xml places the actual white selection indicator in a
        // separate BottomNavBarIndicator View. Pass the drawing view directly
        // so the extension can scope the shift to the current bar.
        val draw = InsightsDraw.method
        check(draw.accessFlags == 17 && draw.implementation?.registerCount == 13)
        val drawImpl = checkNotNull(draw.implementation)
        val drawCode = drawImpl.instructions.toList()
        val indicatorIndex = drawCode.indices.single { i ->
            val insn = drawCode[i]
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.definingClass == "Landroid/graphics/Canvas;" &&
                ref.name == "drawPath" && ref.returnType == "V" &&
                ref.parameterTypes.map { it.toString() } ==
                    listOf("Landroid/graphics/Path;", "Landroid/graphics/Paint;")
        }
        val call = drawCode[indicatorIndex] as FiveRegisterInstruction
        check(call.registerCount == 3 &&
            listOf(call.registerC, call.registerD, call.registerE) == listOf(12, 0, 11))
        check(drawCode[indicatorIndex+1].opcode == Opcode.RETURN_VOID)
        val paintMethod = (drawCode[indicatorIndex-2] as? ReferenceInstruction)?.reference as? MethodReference
        check(paintMethod?.definingClass == "Lcom/blinkit/consumerapp/ui/bottomnavbar/indicators/c;" &&
            paintMethod.name == "d" && paintMethod.returnType == "Landroid/graphics/Paint;")
        // The stock tail reuses p0 (v11) for the paint. Save the view after
        // the path loop, where v9 is dead through the final return.
        val paintOwnerIndex = indicatorIndex - 4
        val paintOwner = drawCode[paintOwnerIndex] as FiveRegisterInstruction
        val paintOwnerMethod = (paintOwner as ReferenceInstruction).reference as MethodReference
        check(paintOwner.opcode == Opcode.INVOKE_DIRECT && paintOwner.registerCount == 1 &&
            paintOwner.registerC == 11 && paintOwnerMethod.definingClass == INSIGHTS_INDICATOR &&
            paintOwnerMethod.name == "getIndicator")
        drawImpl.replaceInstruction(indicatorIndex, BuilderInstruction35c(
            Opcode.INVOKE_STATIC, 4, 9, call.registerC, call.registerD, call.registerE, 0,
            ImmutableMethodReference(INSIGHTS_EXT, "drawNativeIndicator",
                listOf("Landroid/view/View;", "Landroid/graphics/Canvas;", "Landroid/graphics/Path;", "Landroid/graphics/Paint;"), "V")
        ))
        draw.addInstructions(paintOwnerIndex, "move-object v9, p0")
        // Exact four-register bridges accept the native response in p1 and
        // request mode in p2 before casting and delegating to the stock VM.
        listOf(ComposeHistoryResponse.method to 0x11, LegacyHistoryResponse.method to 0x1041).forEach { (m, flags) ->
            check(m.accessFlags == flags && m.implementation?.registerCount == 4)
            val body = checkNotNull(m.implementation).instructions.toList()
            check(body.size == 5 && body[0].opcode == Opcode.CHECK_CAST &&
                body[1].opcode == Opcode.CHECK_CAST && body.last().opcode == Opcode.RETURN_OBJECT)
            m.addInstructions(0, """
                invoke-static {p0, p1, p2}, Ldev/vtsal/blinkitlit/extension/SpendingHistoryCapture;->receive(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
            """.trimIndent())
        }
        document("AndroidManifest.xml").use { manifest ->
            val apps = manifest.getElementsByTagName("application")
            check(apps.length == 1)
            markInstalled(manifest,"spending_dashboard")
        }
        installCallback("NativeHistorySync")
    }
}
