package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

/** Zalo's file opener `bfd.t(ryc, Context, mfa, String ext)`, at its "is this an APK" check (see [openDocumentsInAppPatch]). */
private object ApkCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "Landroid/content/Context;", "L", "Ljava/lang/String;"),
    filters = listOf(
        string("openFile(): fileExt="),
        string("apk"),
        methodCall(definingClass = "Ljava/lang/String;", name = "equals"),
    ),
)

private const val INSTALL_PERMISSION = "android.permission.REQUEST_INSTALL_PACKAGES"

/** Without this permission Android's installer refuses files opened by Zalo. */
private val installPermissionPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val declared = document.getElementsByTagName("uses-permission").let { list ->
                (0 until list.length).any { (list.item(it) as Element).getAttribute("android:name") == INSTALL_PERMISSION }
            }
            if (!declared) document.documentElement.appendChild(document.createElement("uses-permission").apply {
                setAttribute("android:name", INSTALL_PERMISSION)
            })
        }
    }
}

// Install APK files from chats: on Android 8+ openFile() shows a "save the file first" dialog for .apk and stops.
// With that check always false, an APK takes the same ACTION_VIEW path as any other file and Android's installer
// opens. Opening by itself after a download has its own .apk check (cu4.a0), left alone on purpose: a file someone
// sent must not bring up the installer without a tap. Evidence: bfd.t (26.12.01).
@Suppress("unused")
val installApkFilesPatch = patch(
    name = "Install APK files from chats",
    description = "Opens Android's installer when you tap an APK file in a chat, instead of asking to save the file first. " +
        "Adds the permission to request app installs.",
    default = true,
) {
    category("Media & files")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, installPermissionPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.INSTALL_APK_FILES_FROM_CHATS)
        check(ApkCheckFingerprint.matchAll(1..1).size == 1)
        val method = ApkCheckFingerprint.method
        val resultIndex = ApkCheckFingerprint.instructionMatches[2].index + 1
        val result = method.implementation!!.instructions[resultIndex]
        check(result.opcode == Opcode.MOVE_RESULT) { "the .apk check does not use its result" }
        method.addInstruction(resultIndex + 1, "const/4 v${(result as OneRegisterInstruction).registerA}, 0x0")
        registerHooks(PatchId.INSTALL_APK_FILES_FROM_CHATS, method)
    }
}
