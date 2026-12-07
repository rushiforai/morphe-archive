package app.template.patches.vitruvian.modes

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * toString() of WorkoutModeAvailability. Used to find the class.
 */
internal object WorkoutModeAvailabilityToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("WorkoutModeAvailability(type=")
    )
)

/**
 * Deserialization constructor of WorkoutModeAvailability (a workout mode and whether the
 * server says it is available): (int mask, WorkoutMode type, boolean available)
 *
 * Registers: p2 = type, p3 = available.
 */
internal object WorkoutModeAvailabilityConstructorFingerprint : Fingerprint(
    classFingerprint = WorkoutModeAvailabilityToStringFingerprint,
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.SYNTHETIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("I", "L", "Z")
)
