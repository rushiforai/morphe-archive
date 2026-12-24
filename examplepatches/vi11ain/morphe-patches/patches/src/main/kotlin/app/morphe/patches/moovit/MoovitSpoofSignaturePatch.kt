// Adapted from kveld9 Extra Patches for vi11ain Patches, 2026-12-20.
package app.morphe.patches.moovit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.addMethod
import app.morphe.patches.shared.Constants.COMPATIBILITY_MOOVIT
import app.morphe.patches.shared.setApplicationMetaData
import app.morphe.patches.shared.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private val acquireMapViewFactoryFingerprint = Fingerprint(
    parameters = listOf("Lcom/moovit/map/MapImplType;"),
    strings = listOf("acquireMapViewFactory mapImplType: "),
)

@Suppress("unused")
val moovitSpoofSignaturePatch = bytecodePatch(
    name = "Spoof Signature",
    description = "Restores search by spoofing the original package signature.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    dependsOn(sharedExtensionPatch)

    execute {
        val appClass = mutableClassDefBy("Lcom/moovit/app/MoovitAppApplication;")
        val attachBaseContextMethod = appClass.methods.firstOrNull { it.name == "attachBaseContext" }
        if (attachBaseContextMethod != null) {
            attachBaseContextMethod.addInstructions(
                0,
                "invoke-static {p1}, Lcom/kveld9/morphe/extra/extension/MoovitHelper;->init(Landroid/content/Context;)V",
            )
        } else {
            appClass.addMethod(
                name = "attachBaseContext",
                accessFlags = listOf(AccessFlags.PROTECTED),
                parameters = listOf("Landroid/content/Context;"),
                smali = """
                    invoke-super {p0, p1}, Landroid/app/Application;->attachBaseContext(Landroid/content/Context;)V
                    invoke-static {p1}, Lcom/kveld9/morphe/extra/extension/MoovitHelper;->init(Landroid/content/Context;)V
                    return-void
                """,
            )
        }
        println("[Spoof Signature] Injected signature spoofing initializer into MoovitAppApplication.attachBaseContext")
    }
}
