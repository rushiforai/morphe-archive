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
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BAR = "Lcom/blinkit/consumerapp/ui/bottomnavbar/BottomNavBar;"
private const val CONFIG = "Lcom/blinkit/quickdelivery/config/models/PrimaryConfigData\$BottomNavBarData;"
private const val STICKER = "Lcom/blinkit/quickdelivery/config/models/PrimaryConfigData\$BottomNavBarData\$Sticker;"
private const val IMAGE = "Lcom/blinkit/commons/ui/ui/customviews/BShapeableImageView;"

private object StickerUI : Fingerprint(
    definingClass = BAR, name = "setStickerUI",
    parameters = listOf("Landroid/content/Context;"), returnType = "V"
)
private object NavigationBind : Fingerprint(
    definingClass = BAR, name = "f", returnType = "V",
    parameters = listOf("Landroidx/fragment/app/FragmentActivity;", CONFIG,
        "Lcom/blinkit/consumerapp/ui/bottomnavbar/j;")
)

@Suppress("unused")
val hideDistrictShortcut = patch(
    name = "Hide District shortcut (Lit)",
    description = "Hides the District shortcut in the bottom navigation.",
    default = true
) {
    compatibleWith(Compatibility(name = "Blinkit Lit", packageName = "com.grofers.customerapp.lit",
        apkFileType = ApkFileType.APK, appIconColor = 0xF8CB46,
        targets = listOf(AppTarget(version = "18.49.1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180491), isExperimental = false))))
    dependsOn(inAppIconPicker)
    extendWith("extensions/extension.mpe")
    execute {
        // Exact APK: native binder removes the old sticker, clears its field,
        // reconstructs the regular tabs, then invokes the separate sticker renderer.
        val binder = NavigationBind.method
        check(binder.accessFlags == 17 && binder.implementation?.registerCount == 5)
        val bind = checkNotNull(binder.implementation).instructions.toList()
        fun calls(owner: String, name: String) = bind.indices.filter { i ->
            val r = (bind[i] as? ReferenceInstruction)?.reference as? MethodReference
            r?.definingClass == owner && r.name == name
        }
        val tabs = calls(BAR,"setTabsUI").single()
        val sticker = calls(BAR,"setStickerUI").single()
        val clears = bind.indices.filter { i ->
            val ins = bind[i]
            val r = (ins as? ReferenceInstruction)?.reference as? FieldReference
            ins.opcode == Opcode.IPUT_OBJECT && r?.definingClass == BAR && r.name == "h" && r.type == IMAGE
        }
        check(clears.size == 1 && clears.single() < tabs && tabs < sticker)
        check(calls("Landroid/view/ViewGroup;","removeAllViews").single() < tabs)
        check(bind[sticker].opcode == Opcode.INVOKE_DIRECT)
        // The renderer's first move overwrites v0, so v0 is a safe scratch
        // register on entry. The stock path remains byte-for-byte intact.
        val m = StickerUI.method
        check(m.accessFlags == 18 && m.implementation?.registerCount == 25)
        val code = checkNotNull(m.implementation).instructions.toList()
        val first = code.first()
        check(first.opcode == Opcode.MOVE_OBJECT_FROM16 &&
            (first as TwoRegisterInstruction).registerA == 0 && first.registerB == 23)
        val reads = code.filter { ins ->
            val r = (ins as? ReferenceInstruction)?.reference as? MethodReference
            r?.definingClass == CONFIG && r.name == "b" && r.returnType == STICKER
        }
        check(reads.size == 1)
        m.addInstructions(0, """
            invoke-static {}, Ldev/vtsal/blinkitlit/extension/RuntimePreferences;->hideDistrict()Z
            move-result v0
            if-eqz v0, :show_stock_sticker
            return-void
            :show_stock_sticker
            nop
        """.trimIndent())
        installCallback("RuntimePreferences")
        document("AndroidManifest.xml").use { markInstalled(it, "hide_district") }
    }
}
