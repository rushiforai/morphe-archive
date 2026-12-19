package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode

private object NotificationItem61 : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/j52;",
    name = "<init>",
    parameters = listOf("Lcom/shabakaty/downloader/gl0;", "Landroid/view/View;"),
)

@Suppress("unused")
val notificationsLayoutPatch = patch(
    name = "Compact notifications for landscape tablets",
    description = "Compact native notification rows with small posters and a clear title, episode, season and date. Original notification selection and navigation are preserved.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)
    extendWith("extensions/extension.mpe")
    execute {
        // The exact item_notification binding constructor retains its root in p2.
        // All binding fields and VideoThumb tag have already been initialized.
        val method = NotificationItem61.method
        val body = method.implementation!!.instructions.toList()
        if (body.lastOrNull()?.opcode != Opcode.RETURN_VOID ||
            body.count { it.opcode == Opcode.RETURN_VOID } != 1)
            throw PatchException("Native notification binding constructor changed")
        method.addInstruction(body.lastIndex,
            "invoke-static/range { p2 .. p2 }, Lapp/template/extension/NotificationsLayout;->install(Landroid/view/View;)V")
    }
}
