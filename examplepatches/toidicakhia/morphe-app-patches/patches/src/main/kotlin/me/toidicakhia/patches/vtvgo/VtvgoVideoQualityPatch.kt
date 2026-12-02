package me.toidicakhia.patches.vtvgo

import me.toidicakhia.patches.shared.Constants.VTVGO_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val QUALITY_CONTROL_CLASS = "Lme/toidicakhia/extension/player/VideoQualityControl;"

@Suppress("unused")
val vtvgoVideoQualityButtonPatch = bytecodePatch(
    name = "Unlock 1080p quality",
    description = "Makes the app's own FullHD (1080p) entry selectable on accounts " +
        "without the premium quality package. VTV live channels use the paid master " +
        "playlist (1080p, 720p, 480p and 360p) while keeping 720p as the default. " +
        "Picking FullHD pins playback to the 1080p rendition. The button and menu stay " +
        "Flutter-rendered; only the quality and premium sheet are handled natively.",
    default = true
) {
    compatibleWith(VTVGO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Upgrade the free VTV live master to the paid master, which keeps
        // 720p/480p/360p and adds the 1080p variants. The token and channel
        // stay untouched.
        BetterPlayerSetDataSourceFingerprint.matchSingle().method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p3
                invoke-static {v0, v1}, $QUALITY_CONTROL_CLASS->rewriteStreamUrl(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p3
            """
        )

        // Route every quality change through the helper so the 1080p choice
        // survives when the player re-applies its own limits. Auto keeps the
        // values requested by the app, so its own quality menu still works.
        SetTrackParametersFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p3}, $QUALITY_CONTROL_CLASS->resolve(Ljava/lang/Object;III)[I
                move-result-object v0
                const/4 p1, 0x0
                aget p1, v0, p1
                const/4 p2, 0x1
                aget p2, v0, p2
                const/4 p3, 0x2
                aget p3, v0, p3
            """
        )

        // Track live player instances so the 1080p choice can target the
        // current player.
        BetterPlayerConstructorFingerprint.matchSingle().method.apply {
            val superIndex = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_DIRECT &&
                    getReference<MethodReference>()?.let { reference ->
                        reference.definingClass == "Ljava/lang/Object;" &&
                            reference.name == "<init>"
                    } == true
            }
            // This constructor keeps "this" (p0) above v15, so only the range
            // form of invoke-static can encode it.
            addInstruction(
                superIndex + 1,
                "invoke-static/range {p0 .. p0}, $QUALITY_CONTROL_CLASS->register(Ljava/lang/Object;)V"
            )
        }

        BetterPlayerDisposeFingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static {p0}, $QUALITY_CONTROL_CLASS->unregister(Ljava/lang/Object;)V"
        )

        // The Flutter activity is reused for every screen. Installing from
        // onResume restores the touch and semantics helpers after an activity
        // recreation.
        MainFlutterActivityOnResumeFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static {p0}, $QUALITY_CONTROL_CLASS->install(Landroid/app/Activity;)V"
        )
    }
}
