package com.github.xtapped.patches.tiktok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TIKTOK_PACKAGE = "com.zhiliaoapp.musically"
private const val TIKTOK_VERSION = "48.4.2"
private const val TIKTOK_VERSION_CODE = 2024804020
private const val SUBPAGE_ACTIVITY =
    "app.morphe.extension.tiktok.stickers.StickersSubpageActivity"
private const val STICKER_PROVIDER =
    "app.morphe.extension.tiktok.stickers.StickerContentProvider"
private const val STICKER_AUTHORITY = "$TIKTOK_PACKAGE.stickercontentprovider"
private const val WHATSAPP_PACKAGE = "com.whatsapp"

private val TIKTOK_COMPATIBILITY = Compatibility(
    name = "TikTok",
    packageName = TIKTOK_PACKAGE,
    apkFileType = ApkFileType.APK_REQUIRED,
    targets = listOf(
        AppTarget(
            version = TIKTOK_VERSION,
            versionCode = TIKTOK_VERSION_CODE
        )
    )
)

/**
 * Matches the single bridge invoke of the Compose settings row composable. The cache branch opens
 * group key 0x5a335f8d and dispatches to 18Ro.LIZJ with (item, first, last, composer, 0).
 */
private object SettingsRowDispatcherFingerprint : Fingerprint(
    definingClass = "LX/18Rv;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;"
    ),
    filters = listOf(
        literal(0x5a335f8d),
        methodCall(
            definingClass = "LX/18Ro;",
            name = "LIZJ",
            parameters = listOf("LX/18Z2;", "Z", "Z", "LX/008l;", "I"),
            returnType = "V"
        )
    )
)

private val stickersResourcesPatch = resourcePatch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val application = root.elements("application").firstOrNull()
                ?: throw PatchException("TikTok manifest has no <application> element")

            val alreadyDeclared = application.elements("activity").any {
                it.attribute("android:name") == SUBPAGE_ACTIVITY
            }
            if (!alreadyDeclared) {
                application.appendChild("activity") {
                    setAttribute("android:name", SUBPAGE_ACTIVITY)
                    setAttribute("android:exported", "false")
                    setAttribute("android:launchMode", "singleTop")
                    setAttribute("android:theme", "@style/zf")
                    setAttribute(
                        "android:configChanges",
                        "keyboard|keyboardHidden|orientation|screenLayout|screenSize|smallestScreenSize"
                    )
                    setAttribute("android:screenOrientation", "behind")
                    appendChild("property") {
                        setAttribute(
                            "android:name",
                            "android.window.PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY"
                        )
                        setAttribute("android:value", "true")
                    }
                }
            }

            val existingProvider = application.elements("provider").firstOrNull {
                it.attribute("android:name") == STICKER_PROVIDER ||
                    it.attribute("android:authorities") == STICKER_AUTHORITY
            }
            if (existingProvider == null) {
                application.appendChild("provider") {
                    setAttribute("android:name", STICKER_PROVIDER)
                    setAttribute("android:authorities", STICKER_AUTHORITY)
                    setAttribute("android:enabled", "true")
                    setAttribute("android:exported", "true")
                    setAttribute("android:readPermission", "com.whatsapp.sticker.READ")
                }
            }

            val queries = root.elements("queries").firstOrNull()
            if (queries != null) {
                val present = queries.elements("package").any {
                    it.attribute("android:name") == WHATSAPP_PACKAGE
                }
                if (!present) {
                    queries.appendChild("package") {
                        setAttribute("android:name", WHATSAPP_PACKAGE)
                    }
                }
            } else {
                root.insertChild(application.index, "queries") {
                    appendChild("package") {
                        setAttribute("android:name", WHATSAPP_PACKAGE)
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val allowTransferringStickersToWhatsAppPatch = bytecodePatch(
    name = "Allow transferring stickers to WhatsApp",
    description = "Adds an option to transfer all saved stickers to WhatsApp as sticker packs",
    default = true
) {
    compatibleWith(TIKTOK_COMPATIBILITY)
    dependsOn(stickersResourcesPatch)
    extendWith("extensions/tiktok.mpe")

    execute {
        val method = SettingsRowDispatcherFingerprint.match().method
        val instructions = method.implementation?.instructions ?: run {
            throw PatchException("18Rv.invoke has no implementation")
        }

        val matchingCalls = instructions.withIndex().filter { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@filter false
            reference.definingClass == "LX/18Ro;" &&
                reference.name == "LIZJ" &&
                reference.returnType == "V" &&
                reference.parameterTypes == listOf("LX/18Z2;", "Z", "Z", "LX/008l;", "I")
        }

        val match = matchingCalls.singleOrNull()
            ?: throw PatchException(
                "Expected exactly one 18Ro.LIZJ dispatch in 18Rv.invoke, found ${matchingCalls.size}"
            )
        val invoke = match.value as? FiveRegisterInstruction
            ?: throw PatchException("18Ro.LIZJ dispatch is not a 5-register invoke")
        val registers = listOf(
            invoke.registerC,
            invoke.registerD,
            invoke.registerE,
            invoke.registerF,
            invoke.registerG
        ).joinToString(", ") { "v$it" }

        method.replaceInstruction(
            match.index,
            "invoke-static {$registers}, " +
                "Lapp/morphe/extension/tiktok/stickers/StickerSettingsEntry;->" +
                "renderCacheRow(Ljava/lang/Object;ZZLjava/lang/Object;I)V"
        )
    }
}
