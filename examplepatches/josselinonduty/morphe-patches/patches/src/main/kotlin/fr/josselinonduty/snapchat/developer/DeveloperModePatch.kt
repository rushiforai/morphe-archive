package fr.josselinonduty.snapchat.developer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import fr.josselinonduty.snapchat.ads.BlizzardUploadFingerprint
import fr.josselinonduty.snapchat.core.featureFlagPatch
import fr.josselinonduty.snapchat.core.grpcEntryPoints
import fr.josselinonduty.snapchat.snapBytecodePatch

private const val DEVELOPER = "Lfr/josselinonduty/snapchat/Developer;"
private const val CRONET = "Lorg/chromium/net/impl/CronetUrlRequest;"

@Suppress("unused")
val developerModePatch = snapBytecodePatch(
    name = "Developer mode",
    description = "Adds a switch that logs screens, taps, requests and analytics to logcat (tag SnapDev). " +
        "Off by default; nothing is sent anywhere.",
) {
    dependsOn(featureFlagPatch("developer_mode"))

    execute {
        grpcEntryPoints().forEach { it.addInstructions(0, "invoke-static {p1}, $DEVELOPER->grpc(Ljava/lang/String;)V") }

        // Cronet's JNI callbacks keep their names.
        val cronet = mutableClassDefBy(CRONET)
        val started = cronet.methods.single { it.name == "onResponseStarted" }
        // (int status, String text, String[] headers, boolean cached, String protocol, ...)
        started.addInstructions(0, "invoke-static {p1, p5}, $DEVELOPER->http(ILjava/lang/String;)V")
        val redirect = cronet.methods.single { it.name == "onRedirectReceived" }
        redirect.addInstructions(0, "invoke-static {p1}, $DEVELOPER->redirect(Ljava/lang/String;)V")

        BlizzardUploadFingerprint.method.addInstructions(0, "invoke-static {}, $DEVELOPER->analytics()V")
    }
}
