package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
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

private const val NOTIFICATION = "Landroid/app/Notification;"
private const val PROMOTED_PERMISSION = "android.permission.POST_PROMOTED_NOTIFICATIONS"

/** myu.d(): builds every notification of Zalo, for notify() as well as for the call service's startForeground(). */
private object ZaloNotificationBuildFingerprint : Fingerprint(
    returnType = NOTIFICATION,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string("push notification without channel")),
)

/** Without this permission Android never promotes a notification. */
private val promotedPermissionPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val declared = document.getElementsByTagName("uses-permission").let { list ->
                (0 until list.length).any { (list.item(it) as Element).getAttribute("android:name") == PROMOTED_PERMISSION }
            }
            if (!declared) document.documentElement.appendChild(document.createElement("uses-permission").apply {
                setAttribute("android:name", PROMOTED_PERMISSION)
            })
        }
    }
}

@Suppress("unused")
val showCallsInLiveUpdatesPatch = patch(
    name = "Show calls in Live Updates",
    description = "Shows calls and missed calls as a chip in the status bar on Android 16 and later, where the device " +
        "supports Live Updates. Can be switched off in Nezumi Settings.",
    default = true,
) {
    category("Notifications")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch, promotedPermissionPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.SHOW_CALLS_IN_LIVE_UPDATES)
        check(ZaloNotificationBuildFingerprint.matchAll(1..1).size == 1)
        val build = ZaloNotificationBuildFingerprint.method
        // Right after super.d(), not before the return: a branch jumps straight to the return and would skip it.
        val instructions = build.implementation!!.instructions
        val resultIndex = instructions.withIndex().single { it.value.opcode == Opcode.INVOKE_SUPER }.index + 1
        val result = instructions[resultIndex]
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT) { "the built notification is not used" }
        val register = (result as OneRegisterInstruction).registerA
        build.addInstructions(resultIndex + 1, """
            invoke-static/range {v$register .. v$register}, $CALL_LIVE_UPDATE->promote($NOTIFICATION)$NOTIFICATION
            move-result-object v$register
        """.trimIndent())
        registerHooks(PatchId.SHOW_CALLS_IN_LIVE_UPDATES, build)
        attachNezumiSettings("attachCallLiveUpdates")
    }
}
