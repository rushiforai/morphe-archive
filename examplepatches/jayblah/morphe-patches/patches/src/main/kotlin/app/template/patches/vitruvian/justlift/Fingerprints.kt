package app.template.patches.vitruvian.justlift

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Deserialization constructor of JustLiftFeature (the server provided Just Lift flags):
 * (int mask, boolean tagging, boolean available, Set workoutModes,
 *  boolean progressionToggles, boolean mirrorMode)
 *
 * Registers: p2 = tagging, p3 = available, p4 = workoutModes, p5 = progressionToggles, p6 = mirrorMode.
 */
internal object JustLiftFeatureDeserializingConstructorFingerprint : Fingerprint(
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.SYNTHETIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("I", "Z", "Z", "L", "Z", "Z"),
    filters = listOf(
        // Required fields mask (the 5 required fields).
        literal(31)
    )
)

/**
 * Plain constructor of JustLiftFeature used for the built-in default feature sets:
 * (boolean tagging, boolean available, Set workoutModes, boolean progressionToggles, boolean mirrorMode)
 *
 * Registers: p1 = tagging, p2 = available, p3 = workoutModes, p4 = progressionToggles, p5 = mirrorMode.
 */
internal object JustLiftFeatureConstructorFingerprint : Fingerprint(
    classFingerprint = JustLiftFeatureDeserializingConstructorFingerprint,
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Z", "Z", "L", "Z", "Z")
)
