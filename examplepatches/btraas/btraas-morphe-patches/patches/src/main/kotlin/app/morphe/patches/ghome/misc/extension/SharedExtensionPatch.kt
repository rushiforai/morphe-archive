package app.morphe.patches.ghome.misc.extension

import app.morphe.patcher.Fingerprint
import app.morphe.patches.all.misc.extension.ExtensionHook
import app.morphe.patches.all.misc.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Application.onCreate(): HomeApplication inherits it from an obfuscated base class that
 * extends android.app.Application directly.
 */
internal object ApplicationOnCreateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
    custom = { _, classDef -> classDef.superclass == "Landroid/app/Application;" },
)

val sharedExtensionPatch = sharedExtensionPatch(
    listOf("ghome"),
    ExtensionHook(ApplicationOnCreateFingerprint)
)
