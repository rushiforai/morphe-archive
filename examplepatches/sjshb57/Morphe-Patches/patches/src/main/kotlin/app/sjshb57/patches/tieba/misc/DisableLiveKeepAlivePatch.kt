package app.sjshb57.patches.tieba.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.tiebaMethod

@Suppress("unused")
val disableLiveKeepAlivePatch = patch(
    name = "Disable Live Keep Alive",
    description = "Disables the background keep-alive service for live streams.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Misc")

    execute {
        val service = "ala/ALaKeepAliveService"
        tiebaMethod(service, "startService(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V")
            .returnEarly()
        tiebaMethod(service, "onStartCommand(Landroid/content/Intent;II)I").addInstructions(0, """
            invoke-virtual {p0, p3}, Landroid/app/Service;->stopSelf(I)V
            const/4 t0, 0x2
            return t0
        """)
    }
}
