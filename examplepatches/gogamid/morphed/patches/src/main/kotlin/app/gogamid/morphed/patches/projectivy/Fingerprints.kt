package app.gogamid.morphed.patches.projectivy

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/*
 * Fingerprints for Projectivy Launcher.
 *
 * R8 renames the app's own members between builds and even between
 * distribution variants, so only stable anchors are used here:
 * the application class name, public API names and the decryptor's own
 * password constant ("walt_sent_me", which R8 keeps as a string).
 */

internal const val PT_APPLICATION = "Lcom/spocky/projengmenu/PTApplication;"

/** The native licensing wrapper; `vs(Z)Z` is the JNI entry point. */
internal object PremiumNativeCheckFingerprint : Fingerprint(
    definingClass = PT_APPLICATION,
    name = "f",
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

/** Creates the premium StateFlow; true means locked. */
internal object PremiumStateInitFingerprint : Fingerprint(
    definingClass = PT_APPLICATION,
    name = "<init>",
    returnType = "V",
    parameters = emptyList(),
)

/** Billing callback that updates the premium StateFlow. */
internal object PremiumStateSetFingerprint : Fingerprint(
    definingClass = PT_APPLICATION,
    name = "d",
    returnType = "V",
    parameters = listOf("Z"),
)

/**
 * The appearance decryptor (`b([B)[B`), found by the key-derivation password
 * inside its class rather than by obfuscated class name. 4.73 calls it
 * `Ly71;`, 4.74 calls it `Lv81;`.
 */
internal object ThemeDecryptorFingerprint : Fingerprint(
    returnType = "[B",
    parameters = listOf("[B"),
    custom = { method, classDef ->
        method.name == "b" && classDef.methods.any { candidate ->
            candidate.implementation?.instructions?.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference
                    ?.toString()?.contains("walt_sent_me") == true
            } == true
        }
    },
)
