package app.morphe.patches.youtube.misc

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val AD_ID_PERMISSION = "com.google.android.gms.permission.AD_ID"
private const val AD_ID_NOTIFICATION_PERMISSION = "com.google.android.gms.permission.AD_ID_NOTIFICATION"
private const val ADSERVICES_AD_ID_PERMISSION = "android.permission.ACCESS_ADSERVICES_AD_ID"
private const val ADSERVICES_ATTRIBUTION_PERMISSION = "android.permission.ACCESS_ADSERVICES_ATTRIBUTION"

@Suppress("unused")
val disableFirebaseAnalyticsPatch = patch(
    name = "Disable Firebase Analytics collection",
    description = "Stops YouTube from enabling Firebase Analytics collection and strips the Advertising ID " +
        "permissions (`AD_ID`, `AD_ID_NOTIFICATION`, `ACCESS_ADSERVICES_AD_ID`, " +
        "`ACCESS_ADSERVICES_ATTRIBUTION`) from `AndroidManifest.xml`.",
    default = true,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        // `Laldk;->a()V` is the only setter of the collection flag; disabling it
        // keeps the app at its initial, collection-disabled state.
        FirebaseCollectionToggleFingerprint.method.returnEarly()

        document("AndroidManifest.xml").use { xml ->
            val manifest = xml.documentElement
            val permissions = manifest.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until permissions.length) {
                val elem = permissions.item(i) as? Element ?: continue
                if (elem.getAttribute("android:name") in setOf(
                        AD_ID_PERMISSION,
                        AD_ID_NOTIFICATION_PERMISSION,
                        ADSERVICES_AD_ID_PERMISSION,
                        ADSERVICES_ATTRIBUTION_PERMISSION,
                    )
                ) {
                    toRemove += elem
                }
            }
            toRemove.forEach { manifest.removeChild(it) }
        }
    }
}

@Suppress("unused")
val bypassForcedUpdatePatch = patch(
    name = "Bypass forced app update",
    description = "Stops YouTube from routing to the forced-upgrade screen when the server asks for a newer " +
        "version, and makes `NewVersionAvailableActivity` close itself and continue to the original screen " +
        "if it is opened anyway.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        // 1. Always take the "installed version is new enough" branch of the startup check.
        ForcedUpgradeRoutingFingerprint.method.apply {
            val stringIndex = indexOfFirstStringInstructionOrThrow("show_force_upgrade")
            val branchIndex = indexOfFirstInstructionOrThrow(stringIndex) { opcode == Opcode.IF_GEZ }
            if (branchIndex - stringIndex > 2) {
                throw PatchException("Unexpected code after the forced upgrade version check in $definingClass->$name")
            }
            val upToDate = getInstruction<BuilderOffsetInstruction>(branchIndex).target
            replaceInstruction(branchIndex, BuilderInstruction30t(Opcode.GOTO_32, upToDate))
        }

        // 2. If the screen is opened anyway, close it right after `super.onCreate()`.
        // Returning before `super.onCreate()` makes Android throw `SuperNotCalledException`.
        NewVersionActivityOnCreateFingerprint.method.apply {
            val superOnCreateIndex = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_SUPER && getReference<MethodReference>()?.name == "onCreate"
            }
            // `this` and the Bundle are the last two registers; one local is needed for the key.
            if (implementation!!.registerCount - 2 < 1) {
                throw PatchException("$definingClass->$name has no free local register")
            }
            addInstructionsWithLabels(
                superOnCreateIndex + 1,
                """
                    invoke-virtual { p0 }, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
                    move-result-object p1
                    if-eqz p1, :finish
                    const-string v0, "forward_intent"
                    invoke-virtual { p1, v0 }, Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;)Landroid/os/Parcelable;
                    move-result-object p1
                    if-eqz p1, :finish
                    check-cast p1, Landroid/content/Intent;
                    invoke-virtual { p0, p1 }, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
                    :finish
                    invoke-virtual { p0 }, Landroid/app/Activity;->finish()V
                    return-void
                """.trimIndent(),
            )
        }
    }
}