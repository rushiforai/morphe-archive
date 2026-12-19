package app.packpatches.patches.deliveries.category

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Compares two categories: the fixed ones first, by id, then the others by name.
 */
object CategoryCompareFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Integer;", name = "compare"),
        methodCall(definingClass = "Ljava/lang/String;", name = "compareToIgnoreCase")
    ),
    custom = { method, classDef -> method.parameterTypes.first() == classDef.type }
)
