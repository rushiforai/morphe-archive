/*
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Modified for HushGram (Instagram), 2026, and for the standalone Save Instants patch.
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.instagram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.superclassChain
import org.w3c.dom.Document
import org.w3c.dom.Element

/** The application class the manifest names. A manifest name is never obfuscated. */
internal const val INSTAGRAM_APPLICATION = "Lcom/instagram/app/InstagramAppShell;"

internal fun enforceInstagramRuntimeFloor(manifest: Document) {
    val root = manifest.documentElement
    if (root == null || root.tagName != "manifest") throw PatchException("Save Instants: no manifest element")
    val declarations = manifest.getElementsByTagName("uses-sdk")
    if (declarations.length != 1) throw PatchException("Save Instants: expected one uses-sdk declaration")
    val sdk = declarations.item(0) as Element
    if (sdk.parentNode !== root) throw PatchException("Save Instants: uses-sdk is not a manifest child")
    val minimum = sdk.getAttribute("android:minSdkVersion").toIntOrNull()
        ?: throw PatchException("Save Instants: the vendor minimum Android API is not numeric")
    if (minimum < 1) throw PatchException("Save Instants: the vendor minimum Android API is invalid")
    if (minimum < AppCompatibilities.INSTAGRAM_RUNTIME_MIN_SDK) {
        sdk.setAttribute("android:minSdkVersion", AppCompatibilities.INSTAGRAM_RUNTIME_MIN_SDK.toString())
    }
}

private val instagramRuntimeFloorPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use(::enforceInstagramRuntimeFloor)
    }
}

/**
 * Merges the extension and hands it the application context, at the start of the application's
 * `onCreate()` in whichever class of its hierarchy declares one: every process Instagram starts
 * builds this application, and the extension reads its preferences through that context.
 */
internal val saveInstantsExtensionPatch = bytecodePatch {
    dependsOn(instagramRuntimeFloorPatch)
    extendWith("extensions/instagram.mpe")

    execute {
        // The chain starts at the application class itself and stops at the first framework class
        // the APK does not carry.
        val declaring = superclassChain(INSTAGRAM_APPLICATION)
            .mapNotNull { type -> mutableClassDefByOrNull(type) }
            .firstNotNullOfOrNull { classDef ->
                classDef.methods.singleOrNull { method ->
                    method.name == "onCreate" && method.parameterTypes.isEmpty() &&
                        method.returnType == "V" && method.implementation != null
                }
            } ?: throw PatchException(
                "Neither $INSTAGRAM_APPLICATION nor a superclass in the APK declares onCreate()",
            )

        declaring.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_PACKAGE/Utils;->setContext(Landroid/content/Context;)V",
        )
    }
}