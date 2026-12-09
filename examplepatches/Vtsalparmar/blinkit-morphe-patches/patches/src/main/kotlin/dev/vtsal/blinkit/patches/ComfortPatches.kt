package dev.vtsal.blinkit.patches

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
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private val target = Compatibility(
    name = "Blinkit",
    packageName = "com.grofers.customerapp",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xF8CB46,
    targets = listOf(AppTarget(version = "18.44.0",
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180440),
        isExperimental = false))
)

private object Haptic : Fingerprint(
    definingClass = "Lcom/blinkit/base/core/utils/haptic/a;",
    name = "a", parameters = listOf("Landroid/content/Context;"), returnType = "V"
)

private const val RATING_CLASS = "Lcom/blinkit/commons/ui/ui/popup/BlinkitAppRatingDialogFragment;"
private object DialogDispatcher : Fingerprint(
    definingClass = "Lcom/blinkit/quickdelivery/base/action/i;",
    name = "h",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;",
        "Lcom/blinkit/commons/ui/ui/popup/BlinkitGenericDialogData;",
        "Landroidx/fragment/app/w0;", "Ljava/lang/Integer;"),
    returnType = "V"
)

@Suppress("unused")
val reduceHapticFeedback = patch(
    name = "Reduce app haptic feedback",
    description = "Reduces vibration from a targeted app feedback helper.",
    default = false
) {
    compatibleWith(target)
    extendWith("extensions/extension.mpe")
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "haptics") }
        installCallback("RuntimePreferences")
        val m = Haptic.method
        check(m.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;"))
        check(m.accessFlags == 9 && m.implementation?.registerCount == 5)
        m.addInstructions(0, """
            invoke-static {}, Ldev/vtsal/blinkit/extension/RuntimePreferences;->haptics()Z
            move-result v0
            if-eqz v0, :stock_haptic
            return-void
            :stock_haptic
            nop
        """.trimIndent())
    }
}

@Suppress("unused")
val hideRatingDialog = patch(
    name = "Hide app-rating dialog",
    description = "Hides the app-rating prompt without affecting other alerts.",
    default = false
) {
    compatibleWith(target)
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "rating") }
        val m = DialogDispatcher.method
        check(m.parameterTypes.map { it.toString() } == listOf(
            "Landroid/content/Context;", "Ljava/lang/String;",
            "Lcom/blinkit/commons/ui/ui/popup/BlinkitGenericDialogData;",
            "Landroidx/fragment/app/w0;", "Ljava/lang/Integer;"))
        check(m.accessFlags == 9 && m.implementation?.registerCount == 37)
        val instructions = checkNotNull(m.implementation).instructions
        val matches = instructions.withIndex().filter { (_, ins) ->
            ins.opcode == Opcode.NEW_INSTANCE &&
                ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == RATING_CLASS
        }
        check(matches.size == 1) { "Expected one app-rating dialog construction; found ${matches.size}" }
        // Only this branch constructs the rating fragment. Its original path ends in return-void.
        m.addInstructions(matches.single().index, "return-void")
    }
}

