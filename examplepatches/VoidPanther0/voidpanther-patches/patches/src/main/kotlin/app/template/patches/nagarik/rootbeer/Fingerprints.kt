package app.template.patches.nagarik.rootbeer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/*
 * RootBeer engine behind safe_device's rootBeerCheck, Lna/e;->c()Z.
 * The class and method names are obfuscated, so the fingerprint follows the
 * RootBeer sweep from its property keys to its native check.
 */
object RootBeerRootCheckFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("\\A"),
        string("su"),
        string("ro.debuggable"),
        string("ro.secure"),
        string("mount"),
        string("test-keys"),
        string("which"),
        methodCall(
            definingClass = "Lcom/scottyab/rootbeer/RootBeerNative;",
            name = "checkForRoot",
        ),
        string("magisk"),
    ),
)
