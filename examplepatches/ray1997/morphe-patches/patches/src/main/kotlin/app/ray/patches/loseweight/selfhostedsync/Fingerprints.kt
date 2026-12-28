package app.ray.patches.loseweight.selfhostedsync

import app.morphe.patcher.Fingerprint

/** The Firebase Storage base URL every cloud backup request is built from. */
internal const val FIREBASE_STORAGE_BASE_URL = "https://firebasestorage.googleapis.com/v0"

/**
 * The method that initializes the Firebase Storage base URL. In 2.4.37 it is the static
 * initializer of the network request class (`Lrb/d;`), which parses the URL once into a
 * constant that every storage request is built from. The obfuscated name can change, so
 * match the URL string itself, which is unique to the app's dex.
 */
internal object StorageBaseUrlFingerprint : Fingerprint(
    strings = listOf(FIREBASE_STORAGE_BASE_URL),
)