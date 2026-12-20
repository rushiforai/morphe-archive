package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private const val STOP_SERVICE = "Landroid/app/Service;->stopSelf()V"
private const val CANCEL_NOTIFICATION = "$SERVICE->a\u0307()V"
private const val AUDIO_FOCUS = "$SERVICE->a\u030a()Lа۫;"
private const val STARTED = "$SERVICE->a\u0320:Z"
private const val CURRENT_TRACK = "$SERVICE->a\u030b()$SONG"
private const val NOTIFICATION_RUNTIME = "Loto/playback/PausedNotification;"

@Suppress("unused")
val playbackNotificationPatch = patch(
    name = "Notifica di riproduzione in pausa",
    description = "Mantiene i controlli multimediali quando chiudi Oto dai recenti con un brano in pausa.",
    default = false,
) {
    compatibleWith(otoTarget)
    extendWith("extensions/playback.mpe")
    execute {
        verifyTarget()
        val close = method("chiusura dai recenti", SERVICE, "onTaskRemoved(Landroid/content/Intent;)V",
            "Landroid/app/Service;->onTaskRemoved(Landroid/content/Intent;)V", AUDIO_FOCUS, CANCEL_NOTIFICATION, STOP_SERVICE)
        method("servizio avviato", SERVICE, "onStartCommand(Landroid/content/Intent;II)I", STARTED)
        method("brano corrente nella coda", SERVICE, "a\u030b()$SONG", "$ROW->getSong()$SONG")
        val cleanup = close.reference("inizio della chiusura del servizio in pausa", AUDIO_FOCUS)
        val done = close.uniqueReturn("fine della chiusura dai recenti")
        val original = close.implementation!!.instructions
        close.addInstructions(cleanup, """
            iget-boolean p1, p0, $STARTED
            if-eqz p1, :original_cleanup
            invoke-virtual {p0}, $CURRENT_TRACK
            move-result-object p1
            invoke-virtual {p1}, $SONG->getId()J
            move-result-wide t0
            invoke-static {p0, t0, t1}, $NOTIFICATION_RUNTIME->isResumable(Landroid/content/Context;J)Z
            move-result p1
            if-nez p1, :done
        """, ExternalLabel("original_cleanup", original[cleanup]), ExternalLabel("done", original[done]))
    }
}
