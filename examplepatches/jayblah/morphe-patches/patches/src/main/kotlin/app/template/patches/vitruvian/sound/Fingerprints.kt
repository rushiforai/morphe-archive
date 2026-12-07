package app.template.patches.vitruvian.sound

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Deserialization constructor of SubscriptionFeatureSet (the server provided feature flags):
 * (int mask, nc8 justLift, sw0 x5, fu0 strengthAssessment, fu0 workoutSounds, fu0 voiceControls)
 *
 * The 'workoutSounds' feature is parameter p9.
 */
internal object SubscriptionFeatureSetDeserializingConstructorFingerprint : Fingerprint(
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.SYNTHETIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("I", "L", "L", "L", "L", "L", "L", "L", "L", "L"),
    filters = listOf(
        // Required fields mask (the 8 required features).
        literal(255)
    )
)

/**
 * Plain constructor of SubscriptionFeatureSet used for the built-in default feature sets:
 * (nc8 justLift, sw0 x5, fu0 strengthAssessment, fu0 workoutSounds)
 *
 * The 'workoutSounds' feature is parameter p8.
 */
internal object SubscriptionFeatureSetConstructorFingerprint : Fingerprint(
    classFingerprint = SubscriptionFeatureSetDeserializingConstructorFingerprint,
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "L", "L", "L", "L")
)
