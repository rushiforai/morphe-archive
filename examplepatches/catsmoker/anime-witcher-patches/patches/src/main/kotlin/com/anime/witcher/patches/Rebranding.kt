package com.anime.witcher.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

/** Rebrands the app identity, launcher icons, Telegram links and About screen. */
@Suppress("unused")
val rebrandingPatch = resourcePatch(
    name = "Rebranding",
    description = "Renames the app to Anime Witcher +, changes its package ID, badges the icon, and updates the Telegram links and About credit.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ANIME_WITCHER)

    val telegramHandleOption = stringOption(
        key = "telegramHandle",
        default = "CATSM0KER",
        title = "Telegram handle",
        description = "Telegram username used for every support/contact link in the app.",
        required = false,
    )

    val keepGoogleSignInOption = booleanOption(
        key = "keepGoogleSignIn",
        default = false,
        title = "Keep Google sign-in button",
        description = "Leave the Google card visible. Only useful after this build's signing " +
            "certificate SHA-1 is registered in the app's Firebase project.",
        required = false,
    )

    val aboutCreditOption = stringOption(
        key = "aboutCredit",
        default = "Patched by Catsmoker",
        title = "About credit",
        description = "Extra credit line appended to the About screen.",
        required = false,
    )

    dependsOn(bytecodePatch {
        extendWith("extensions/extension.mpe")

        execute {
            // A re-signed APK cannot get Google credentials (the certificate is not registered
            // in the app's Firebase project), so hide the Google card and point at the working
            // options instead of failing silently.
            val signInCreate = SocialSignInOnCreateFingerprint.method
            if (keepGoogleSignInOption.value != true) signInCreate.addInstructions(
                signInCreate.implementation!!.instructions.count() - 1,
                "invoke-static {v2}, Lcom/anime/witcher/GoogleSignInNotice;->install(Landroid/app/Activity;)V"
            )

            val safeHandle = telegramHandleOption.value
                ?.takeIf { it.matches(Regex("^[A-Za-z0-9_]+$")) } ?: "CATSM0KER"
            val credit = aboutCreditOption.value?.takeIf { it.isNotBlank() } ?: "Patched by Catsmoker"
            val aboutVersion = "اصدار التطبيق : $ANIME_WITCHER_VERSION"
            val replacements = mapOf(
                "animewitcher_support" to safeHandle,
                "https://t.me/animewitcher_support?text=" to "https://t.me/$safeHandle?text=",
                aboutVersion to "$aboutVersion\n\n\u2726 $credit \u2726",
            )

            classDefForEach { classDef ->
                if (classDef.methods.none { method ->
                    method.implementation?.instructions?.any { instruction ->
                        val reference = (instruction as? ReferenceInstruction)?.reference as? StringReference
                        reference?.string in replacements
                    } == true
                }) return@classDefForEach

                mutableClassDefBy(classDef).methods.forEach methodLoop@{ method ->
                    val implementation = method.implementation ?: return@methodLoop
                    val matches = implementation.instructions.withIndex().mapNotNull { (index, instruction) ->
                        val reference = (instruction as? ReferenceInstruction)?.reference as? StringReference
                        val replacement = replacements[reference?.string] ?: return@mapNotNull null
                        val register = (instruction as OneRegisterInstruction).registerA
                        val escaped = replacement.replace("\\", "\\\\").replace("\"", "\\\"")
                            .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t")
                        index to "const-string v$register, \"$escaped\""
                    }
                    matches.forEach { (index, instruction) -> method.replaceInstruction(index, instruction) }
                }
            }
        }
    })

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.getElementsByTagName("manifest").item(0) as Element
            manifest.setAttribute("package", "app.catsmoker.anime.witcher")

            val application = document.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:label", "Anime Witcher +")

            fun absolutizePackageRelative(el: Element, attribute: String) {
                val value = el.getAttribute(attribute)
                if (value.startsWith(".")) {
                    el.setAttribute(attribute, "com.anime.witcher$value")
                }
            }

            listOf(
                "application",
                "activity",
                "activity-alias",
                "service",
                "receiver",
                "provider",
            ).forEach { tag ->
                val nodes = document.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as Element
                    absolutizePackageRelative(el, "android:name")
                    absolutizePackageRelative(el, "android:process")
                    absolutizePackageRelative(el, "android:taskAffinity")
                }
            }

            // Permissions declared with an absolute name owned by the stock package
            // (DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION, C2D_MESSAGE, ...) collide on
            // devices where the stock app is installed: installing a second package
            // that redeclares them fails with INSTALL_FAILED_DUPLICATE_PERMISSION. Move
            // every com.anime.witcher.* permission under our own package instead.
            listOf("permission", "uses-permission").forEach { tag ->
                val nodes = document.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as Element
                    val value = el.getAttribute("android:name")
                    if (value.startsWith("com.anime.witcher.")) {
                        el.setAttribute("android:name", "app.catsmoker.anime.witcher${value.removePrefix("com.anime.witcher")}")
                    }
                }
            }
        }

        val densities = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
        val variants = listOf("ic_launcher_foreground.png", "ic_launcher.png")

        densities.forEach { density ->
            variants.forEach { variant ->
                val path = "res/mipmap-$density/$variant"
                val icon =
                    try {
                        get(path, false)
                    } catch (e: Exception) {
                        null
                    }
                if (icon != null) {
                    IconBadger.badge(icon)
                }
            }
        }
    }
}

/**
 * The red "+" badge (with white outline) used to be drawn with AWT / javax.imageio,
 * which crashes the on-device patcher inside Morphe Manager (NoClassDefFoundError).
 * The drawing now lives in [IconBadger], a pure PNG decoder/drawer/encoder that runs
 * on both the desktop JVM and Android ART.
 */
