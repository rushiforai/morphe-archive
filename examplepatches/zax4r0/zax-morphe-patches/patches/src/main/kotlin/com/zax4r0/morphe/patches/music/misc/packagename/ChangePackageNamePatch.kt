package com.zax4r0.morphe.patches.music.misc.packagename

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.patch.replaceStrings
import com.zax4r0.morphe.patches.music.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC

private val VALID_PACKAGE_NAME_REGEX =
    Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private const val ORIGINAL_YTM_PACKAGE = "com.google.android.apps.youtube.music"
private const val MORPHE_YTM_PACKAGE = "app.morphe.android.apps.youtube.music"
private const val GOOGLE_API_ACTIVITY = "com.google.android.gms.common.api.GoogleApiActivity"

/**
 * Matches `SettingsCompatActivity.startActivity(Intent)`.
 *
 * When Morphe's `settingsPatch` runs its finalize block after `Change package name`
 * (for example when `Android Auto` or `Change miniplayer color` is enabled, since both
 * sort before `Change package name`), `res/xml/settings_headers.xml` can end up with
 * `android:targetPackage="app.morphe.android.apps.youtube.music"`. Rewriting the target
 * package to `Context.getPackageName()` at launch guarantees the Morphe settings activity
 * always resolves inside the renamed app regardless of patch finalize order.
 */
private object SettingsCompatStartActivityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/music/settings/SettingsCompatActivity;",
    name = "startActivity",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
)

/**
 * Named "Change package name" intentionally so it sorts alphabetically BEFORE official
 * Morphe Patches' "Clone app" and "GmsCore support". Because Morphe executes finalize blocks
 * in reverse execution order, this patch's finalize block runs LAST — after GmsCore support,
 * Clone app, FileProviderPatch, and SettingsPatch have all finished.
 */
@Suppress("unused")
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Renames the YouTube Music package name (default: com.spotify.music) " +
        "so Pixel Now Playing and other apps recognize it, updating manifest permissions, " +
        "providers, settings headers, and bytecode fileprovider/package references.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    val packageNameOption = stringOption(
        key = "packageName",
        default = "com.spotify.music",
        values = mapOf(
            "Spotify (Pixel Now Playing)" to "com.spotify.music",
            "YouTube Music (no morphe)" to "app.android.apps.youtube.music",
        ),
        title = "Target package name",
        description = "The package name to assign to the patched YouTube Music APK.",
        required = true,
    ) {
        it != null && it.trim().matches(VALID_PACKAGE_NAME_REGEX)
    }

    execute {
        val targetPackageName = packageNameOption.value?.trim()
            ?: throw PatchException("Target package name must not be null.")
        if (!targetPackageName.matches(VALID_PACKAGE_NAME_REGEX)) {
            throw PatchException("Invalid Android package name: '$targetPackageName'")
        }

        // Runtime safety net so clicking "Morphe" in Settings always targets the current
        // package name even if Morphe's settingsPatch finalize runs after ours.
        SettingsCompatStartActivityFingerprint.methodOrNull?.addInstructions(
            0,
            """
                if-eqz p1, :morphe_skip
                invoke-virtual { p1 }, Landroid/content/Intent;->getComponent()Landroid/content/ComponentName;
                move-result-object t0
                if-eqz t0, :morphe_skip
                invoke-virtual { t0 }, Landroid/content/ComponentName;->getClassName()Ljava/lang/String;
                move-result-object t0
                const-string t1, "$GOOGLE_API_ACTIVITY"
                invoke-virtual { t1, t0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :morphe_skip
                invoke-virtual { p0 }, Landroid/content/Context;->getPackageName()Ljava/lang/String;
                move-result-object t0
                invoke-virtual { p1, t0, t1 }, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;
                :morphe_skip
                nop
            """,
        )
    }

    finalize {
        val newPackageName = packageNameOption.value!!.trim()
        var currentPackageName = ORIGINAL_YTM_PACKAGE

        // 1. Update AndroidManifest.xml (package, permissions, providers).
        //    Note: <meta-data> entries such as GmsCore's SPOOFED_PACKAGE_NAME keep the
        //    original Google package name untouched.
        var manifestChanged = false
        resourceXml("AndroidManifest.xml").use { manifest ->
            currentPackageName = manifest.root.attribute("package") ?: ORIGINAL_YTM_PACKAGE
            if (currentPackageName != newPackageName) {
                manifestChanged = true
                manifest.root.setAttribute("package", newPackageName)

                val usesPermissions = manifest.elements("uses-permission").toList()
                manifest.elements("permission").forEach { permission ->
                    val oldName = permission.attribute("android:name").orEmpty()
                    if (oldName.startsWith("$currentPackageName.")) {
                        val updatedName = oldName.replaceFirst(currentPackageName, newPackageName)
                        permission.setAttribute("android:name", updatedName)

                        usesPermissions
                            .firstOrNull { it.attribute("android:name") == oldName }
                            ?.setAttribute("android:name", updatedName)
                    }
                }

                manifest.elements("provider").forEach { provider ->
                    val authorities = provider.attribute("android:authorities").orEmpty()
                    if (authorities.isNotEmpty()) {
                        val updatedAuthorities = authorities.split(';').joinToString(";") { auth ->
                            if (auth.startsWith("$currentPackageName.")) {
                                auth.replaceFirst(currentPackageName, newPackageName)
                            } else {
                                auth
                            }
                        }
                        if (updatedAuthorities != authorities) {
                            provider.setAttribute("android:authorities", updatedAuthorities)
                        }
                    }
                }
            }
        }

        // 2. Update Morphe's settings_headers.xml targetPackage if present.
        //    Morphe's SettingsPatch may write app.morphe.android.apps.youtube.music even
        //    when AndroidManifest.xml still has the original Google package or was already
        //    cloned to the target package name, so match known packages and GoogleApiActivity.
        val targetPackagesToReplace = setOf(currentPackageName, ORIGINAL_YTM_PACKAGE, MORPHE_YTM_PACKAGE)
        resourceXmlOrNull("res/xml/settings_headers.xml")?.use { headers ->
            headers.elements("intent").forEach { intent ->
                val targetPackage = intent.attribute("android:targetPackage")
                val targetClass = intent.attribute("android:targetClass")
                if (targetPackage != newPackageName &&
                    (targetPackage in targetPackagesToReplace || targetClass == GOOGLE_API_ACTIVITY)
                ) {
                    intent.setAttribute("android:targetPackage", newPackageName)
                }
            }
        }

        // 3. Update bytecode references to the current package name (e.g. FileProvider,
        //    SuggestionProvider, and Morphe's GmsCore-renamed package constant).
        if (!manifestChanged) {
            return@finalize
        }

        val replacements = mutableListOf(
            string("$currentPackageName.fileprovider") to "$newPackageName.fileprovider",
            string("$currentPackageName.SuggestionProvider") to "$newPackageName.SuggestionProvider",
        )
        // Only replace the bare package name when GmsCore support already renamed it away
        // from the original Google package, so GmsCore spoofing strings are preserved.
        if (currentPackageName != ORIGINAL_YTM_PACKAGE) {
            replacements += string(currentPackageName) to newPackageName
        }

        replaceStrings(replacements)
    }
}
