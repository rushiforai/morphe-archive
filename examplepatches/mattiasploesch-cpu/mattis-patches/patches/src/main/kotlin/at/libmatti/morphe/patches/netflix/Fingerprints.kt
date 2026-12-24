package at.libmatti.morphe.patches.netflix
import app.morphe.patcher.Fingerprint

object VersionUtilGetLabelFingerprint : Fingerprint(
    definingClass = "Lat/libmatti/netflixed/VersionUtil;",
    name = "getLabel",
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)