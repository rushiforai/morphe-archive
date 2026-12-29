/*
 * Forked from De-Vanced (https://github.com/RookieEnough/De-Vanced), which forked it from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/shared/misc/gms/GmsCoreSupportPatch.kt
 * Changed in December 2026 to cover only Google Photos.
 */
package app.agcclean.patches.photos.microg

import app.agcclean.patches.photos.GOOGLE_PHOTOS
import app.agcclean.patches.photos.microg.MicroGNames.ACTIONS
import app.agcclean.patches.photos.microg.MicroGNames.AUTHORITIES
import app.agcclean.patches.photos.microg.MicroGNames.PERMISSIONS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.getAllClassesWithStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val PHOTOS = "com.google.android.apps.photos"
/** The same name as De-Vanced's, so that Android sees both as the same app. */
private const val PATCHED_PHOTOS = "app.morphe.android.apps.photos"
/** What Google's servers expect Photos to be signed with. */
private const val PHOTOS_SIGNATURE = "24bb24c05e47e0aefa68a58a766179d9b613a600"

/** Package name prefix of the installed MicroG. Versions before Morphe MicroG 8.0 use "app.revanced", later ones "app.morphe". */
private const val MICROG_VENDOR = "app.revanced"

private const val SHARED_EXTENSION = "Lapp/morphe/extension/shared"
internal const val MICROG_EXTENSION = "$SHARED_EXTENSION/patches/MicroGSupportPatch;"

private fun String.toMicroG() = replace("com.google", MICROG_VENDOR)

private fun Document.elements(tag: String) = getElementsByTagName(tag).let { nodes -> List(nodes.length) { nodes.item(it) as Element } }

private val deviceComplianceCheckPatch = patch {
    execute {
        // If MicroG answers "not compliant", Photos closes. A check that is turned off returns a future of false, so do the same.
        IpProtectionCheckFingerprint.let {
            val immediateFuture = it.instructionMatches.last().getMethodCalled()
            it.method.addInstructions(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    invoke-static { v0 }, $immediateFuture
                    move-result-object v0
                    return-object v0
                """,
            )
        }
    }
}

@Suppress("unused")
val microGSupportPatch = patch(
    name = "MicroG support",
    description = "Lets the patched app sign in without root, with MicroG instead of Google Play Services. Needs MicroG older than 8.0.",
    default = true,
) {
    compatibleWith(GOOGLE_PHOTOS)
    dependsOn(selectedAccountPatch, deviceComplianceCheckPatch)
    extendWith("extensions/microg.mpe")

    execute {
        val renamedPermissions = renameInManifest()
        renameInCode(renamedPermissions)

        // Photos rejects MicroG because Google didn't sign it.
        ServiceCheckFingerprint.method.returnEarly()
        GooglePlayUtilityFingerprint.methodOrNull?.returnEarly(0)
        IsGooglePlayServicesAvailableFingerprint.methodOrNull?.returnEarly(0)

        OriginalPackageNameExtensionFingerprint.method.returnEarly(PHOTOS)
        MicroGSupportFingerprint.method.returnEarly(MICROG_VENDOR)
        HomeActivityOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $SHARED_EXTENSION/Utils;->setContext(Landroid/content/Context;)V
                invoke-static/range { p0 .. p0 }, $MICROG_EXTENSION->checkGmsCore(Landroid/app/Activity;)V
            """,
        )
    }
}

/** Gives the app its new name and points it to MicroG. Returns the new names of the app's own permissions by their old names. */
private fun renameInManifest(): Map<String, String> {
    val manifest = resourceFile("AndroidManifest.xml")
    val replacements = mapOf(
        "package=\"$PHOTOS" to "package=\"$PATCHED_PHOTOS",
        "android:authorities=\"$PHOTOS" to "android:authorities=\"$PATCHED_PHOTOS",
        "com.google.android.c2dm" to "$MICROG_VENDOR.android.c2dm",
        "com.google.android.libraries.photos.api.mars" to "$MICROG_VENDOR.android.apps.photos.api.mars",
        "</queries>" to "<package android:name=\"$MICROG_VENDOR.android.gms\"/></queries>",
    )
    manifest.writeText(replacements.entries.fold(manifest.readText()) { text, (from, to) -> text.replace(from, to) })

    return document("AndroidManifest.xml").use { document ->
        val renamed = document.elements("permission").associate { permission ->
            val name = permission.getAttribute("android:name")
            name to when {
                name.startsWith("$PHOTOS.") -> name.replaceFirst(PHOTOS, PATCHED_PHOTOS)
                name.startsWith(".") -> "$PATCHED_PHOTOS$name"
                else -> "$PATCHED_PHOTOS.$name"
            }
        }

        fun Element.rename(attribute: String) = renamed[getAttribute(attribute)]?.let { setAttribute(attribute, it) }

        listOf("permission", "uses-permission", "uses-permission-sdk-23").flatMap(document::elements).forEach { it.rename("android:name") }
        document.elements("*").forEach { element ->
            listOf("android:permission", "android:readPermission", "android:writePermission").forEach { element.rename(it) }
        }

        val application = document.elements("application").first()
        mapOf(
            "$MICROG_VENDOR.android.gms.SPOOFED_PACKAGE_NAME" to PHOTOS,
            "$MICROG_VENDOR.android.gms.SPOOFED_PACKAGE_SIGNATURE" to PHOTOS_SIGNATURE,
            "app.revanced.MICROG_PACKAGE_NAME" to "$MICROG_VENDOR.android.gms",
        ).forEach { (name, value) ->
            application.appendChild(
                document.createElement("meta-data").apply {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                },
            )
        }

        renamed
    }
}

private fun renameInCode(renamedPermissions: Map<String, String>) {
    val contentAuthorities = AUTHORITIES.associateWith(String::toMicroG) + ("subscribedfeeds" to "$MICROG_VENDOR.subscribedfeeds")

    fun newName(text: String) = renamedPermissions[text] ?: when (text) {
        "com.google", "com.google.android.gms", in PERMISSIONS, in ACTIONS, in AUTHORITIES -> text.toMicroG()
        "subscribedfeeds" -> "$MICROG_VENDOR.subscribedfeeds"
        "$PHOTOS.SuggestionProvider", "$PHOTOS.fileprovider" -> text.replace(PHOTOS, PATCHED_PHOTOS)
        else -> contentAuthorities.entries.firstOrNull { text.startsWith("content://${it.key}") }
            ?.let { (from, to) -> text.replace("content://$from", "content://$to") }
    }

    getAllClassesWithStrings().forEach { classDef ->
        val mutableClass by lazy { mutableClassDefBy(classDef) }
        classDef.methods.forEach { method ->
            val mutableMethod by lazy { mutableClass.findMutableMethodOf(method) }
            method.implementation?.instructions?.forEachIndexed { index, instruction ->
                val text = ((instruction as? Instruction21c)?.reference as? StringReference)?.string ?: return@forEachIndexed
                val name = newName(text) ?: return@forEachIndexed
                mutableMethod.replaceInstruction(
                    index,
                    BuilderInstruction21c(Opcode.CONST_STRING, instruction.registerA, ImmutableStringReference(name)),
                )
            }
        }
    }
}
