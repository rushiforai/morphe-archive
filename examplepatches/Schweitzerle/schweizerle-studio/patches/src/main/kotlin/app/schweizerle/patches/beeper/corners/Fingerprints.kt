package app.schweizerle.patches.beeper.corners

import app.morphe.patcher.Fingerprint

/** toString() of Compose's DpCornerSize: "CornerSize(size = 12.0.dp)". Only used to find the class. */
internal object DpCornerSizeToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("CornerSize(size = ", ".dp)"),
)

/** DpCornerSize.toPx(shapeSize: Size, density: Density): Float, the pixel radius of a corner. */
internal object DpCornerSizeToPxFingerprint : Fingerprint(
    classFingerprint = DpCornerSizeToStringFingerprint,
    returnType = "F",
    parameters = listOf("J", "L"),
)
