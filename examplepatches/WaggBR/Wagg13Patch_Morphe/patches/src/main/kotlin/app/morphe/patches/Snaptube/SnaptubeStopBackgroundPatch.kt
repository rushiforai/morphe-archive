package app.morphe.patches.snaptube

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// DaemonHelper (o.rx1): b() sobe o processo guardião (:keeper), que só existe para o app
// sobreviver a "limpar memória" em Android 7 ou anterior, e c() agenda o RebirthJobService,
// que reabre o app sozinho em segundo plano nas versões novas. Os dois chamadores só
// disparam e não esperam retorno, então return-void é seguro.
@Suppress("unused")
val snaptubeStopBackgroundPatch = bytecodePatch(
    name = "Stop background activity",
    description = "Stops the app from waking itself up in the background.",
    default = true,
) {
    compatibleWith(SNAPTUBE_COMPATIBILITY)
    dependsOn(snaptubeSpoofSignaturePatch)
    dependsOn(snaptubeDisableUpdatesPatch)

    dependsOn(snaptubeSpoofOfficialPatch)
    dependsOn(snaptubeDisableCrackScreenPatch)

    execute {
        DaemonStartFingerprint.method.addInstructions(0, "return-void")
        RebirthJobFingerprint.method.addInstructions(0, "return-void")
    }
}
