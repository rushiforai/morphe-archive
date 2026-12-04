package dev.rikunode.futatabi

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private val attachmentPickerManifest = resourcePatch {
    dependsOn(arm64TargetGuard)
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val app = manifest.getElementsByTagName("application").item(0) as Element
            fun permission(name: String, maxSdk: String? = null) {
                val list = manifest.getElementsByTagName("uses-permission")
                if ((0 until list.length).any { (list.item(it) as Element).getAttribute("android:name") == name }) return
                val node = doc.createElement("uses-permission")
                node.setAttribute("android:name", name)
                if (maxSdk != null) node.setAttribute("android:maxSdkVersion", maxSdk)
                manifest.insertBefore(node, app)
            }
            permission("android.permission.READ_EXTERNAL_STORAGE", "32")
            permission("android.permission.READ_MEDIA_IMAGES")
            permission("android.permission.READ_MEDIA_VISUAL_USER_SELECTED")
            val activity = doc.createElement("activity")
            activity.setAttribute("android:name", "dev.rikunode.futatabi.picker.AttachmentPickerActivity")
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:theme", "@android:style/Theme.Material.Light.Dialog.NoActionBar")
            app.appendChild(activity)
        }
    }
}

@Suppress("unused")
val attachmentPickerPatch = bytecodePatch(
    name = "Thumbnail attachment picker",
    description = "Select photos in an in-app thumbnail sheet. Videos and files use the original picker; permission denial falls back.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "futatter", packageName = "com.Nanasaki.ftutter", apkFileType = ApkFileType.APK,
        targets = listOf(AppTarget(version = "3.1.1", versionCodes = mapOf(app.morphe.patcher.patch.SupportedAbi.ARM64_V8A to 65))),
    ))
    dependsOn(attachmentPickerManifest)
    extendWith("extensions/futatter.mpe")
    execute {
        val picker = mutableClassDefByOrNull("Ls5/c;")
            ?: throw PatchException("futatabi: attachment picker delegate missing")
        val method = picker.methods.singleOrNull { it.name == "t" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            ?: throw PatchException("futatabi: picker launch method missing")
        val code = method.implementation?.instructions?.toList()
            ?: throw PatchException("futatabi: picker launch code missing")
        val index = code.indices.singleOrNull { i ->
            val insn = code[i] as? Instruction35c
            val ref = insn?.reference as? MethodReference
            insn?.opcode == Opcode.INVOKE_VIRTUAL && insn.registerCount == 3 &&
                ref?.definingClass == "Landroid/app/Activity;" && ref.name == "startActivityForResult" &&
                ref.parameterTypes.map { it.toString() } == listOf("Landroid/content/Intent;", "I") && ref.returnType == "V"
        } ?: throw PatchException("futatabi: picker launch call mismatch")
        val call = code[index] as Instruction35c
        method.replaceInstruction(index,
            "invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}}, Ldev/rikunode/futatabi/picker/AttachmentPickerActivity;->launch(Landroid/app/Activity;Landroid/content/Intent;I)V")
    }
}