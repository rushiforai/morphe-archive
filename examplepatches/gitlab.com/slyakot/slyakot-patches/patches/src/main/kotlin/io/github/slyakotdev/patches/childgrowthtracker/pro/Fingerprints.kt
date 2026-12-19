package io.github.slyakotdev.patches.childgrowthtracker.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Reader for a DataStore preference (`xq.c(La44;Liu4;)Ljava/lang/Object;` in A.2026.11.12).
 *
 * Every preference flow in the app is mapped through this method, and a one-shot preference read
 * (`xq.b`) delegates to it as well. That makes it the single point where the purchase flags can be
 * overridden without touching billing or storage.
 *
 * The app is R8-obfuscated, so this fingerprint is tied to the supported app versions and is
 * matched by its parameter types and the calls it makes rather than only by name.
 */
object PreferenceValueReaderFingerprint : Fingerprint(
    definingClass = "L",
    name = "c",
    isStatic = true,
    parameters = listOf("La44;", "Liu4;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(definingClass = "La44;", name = "c"),
        methodCall(definingClass = "Lui2;", name = "invoke"),
        methodCall(definingClass = "Lf56;", name = "getValue"),
    ),
)
