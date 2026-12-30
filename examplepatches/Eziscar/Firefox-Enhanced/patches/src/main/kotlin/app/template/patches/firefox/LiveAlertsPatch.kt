package app.template.patches.firefox

import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BUILDER = "Landroid/app/Notification\$Builder;"

private fun buildsNotification(instruction: Instruction): Boolean {
    val method = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return method.definingClass == BUILDER && method.name == "build"
}

private const val ALERTS = "Lapp/template/extension/LiveAlerts;"
private const val SERVICE = "Lorg/mozilla/fenix/downloads/DownloadService;"

// Firefox waits 750 ms between download progress updates.
private fun isProgressDelay(instruction: Instruction) =
    instruction.opcode == Opcode.CONST_WIDE_16 &&
        (instruction as WideLiteralInstruction).wideLiteral == 750L

private object HomeCreate : Fingerprint(
    definingClass = "Lorg/mozilla/fenix/HomeActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object HomeNewIntent : Fingerprint(
    definingClass = "Lorg/mozilla/fenix/HomeActivity;",
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
)

@Suppress("unused")
val liveAlertsPatch = patch(
    name = "Live alerts",
    description = "Shows downloads, private tabs and camera or microphone use as Android Live Updates " +
        "(OnePlus Live Alerts). Needs Android 16 or newer.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val permission = manifest.createElement("uses-permission")
            permission.setAttribute("android:name", "android.permission.POST_PROMOTED_NOTIFICATIONS")
            manifest.documentElement.appendChild(permission)
        }

        // Tapping a running download opens Firefox's Downloads page.
        HomeCreate.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $ALERTS->created(Landroid/app/Activity;)V",
        )
        HomeNewIntent.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, " +
                "$ALERTS->opened(Landroid/app/Activity;Landroid/content/Intent;)V",
        )

        // Smoother progress: update every 400 ms. Android drops updates above about 5 a second.
        var parent: String? = null
        classDefForEach { if (it.type == SERVICE) parent = it.superclass }
        val services = setOfNotNull(SERVICE, parent?.takeUnless { it.startsWith("Landroid/") })
        val timed = mutableListOf<String>()
        classDefForEach { classDef ->
            val related = classDef.type in services || classDef.fields.any { it.type in services }
            if (related && classDef.methods.any { m ->
                    m.implementation?.instructions?.any(::isProgressDelay) == true
                }
            ) {
                timed += classDef.type
            }
        }
        var faster = 0
        timed.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val code = method.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { index, instruction ->
                    if (!isProgressDelay(instruction)) return@forEachIndexed
                    val register = (instruction as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const-wide/16 v$register, 0x190")
                    faster++
                }
            }
        }
        // Not worth failing the whole patch over.
        java.util.logging.Logger.getLogger("LiveAlerts").info("Progress delays shortened: $faster")

        // Every notification Firefox builds goes through our code first.
        val found = mutableListOf<String>()
        classDefForEach { classDef ->
            // Skip the added code: it must keep calling the real method.
            if (classDef.type.startsWith("Lapp/")) return@classDefForEach
            if (classDef.methods.any { m -> m.implementation?.instructions?.any(::buildsNotification) == true }) {
                found += classDef.type
            }
        }
        if (found.isEmpty()) throw PatchException("No notification builder found.")

        val wanted = found.toSet()
        val classes = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        classDefForEach { if (it.type in wanted) classes += it }
        classes.forEach { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                instructions.forEachIndexed { index, instruction ->
                    if (!buildsNotification(instruction)) return@forEachIndexed
                    val call = when (instruction) {
                        is Instruction35c -> "invoke-static { v${instruction.registerC} }"
                        is Instruction3rc ->
                            "invoke-static/range { v${instruction.startRegister} .. v${instruction.startRegister} }"
                        else -> throw PatchException("Unexpected call in ${classDef.type}")
                    }
                    method.replaceInstruction(
                        index,
                        "$call, Lapp/template/extension/LiveAlerts;->" +
                            "build($BUILDER)Landroid/app/Notification;",
                    )
                }
            }
        }
    }
}
