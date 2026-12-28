package app.template.patches.samsungmusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.SAMSUNG_MUSIC
import app.template.patches.samsungmusic.compat.addInstructionsAtLabel
import app.template.patches.samsungmusic.compat.redirectOneUiMembers
import app.template.patches.samsungmusic.compat.rewriteStringLiterals
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val SAMSUNG_MUSIC_COMPATIBILITY_EXTENSION = "extensions/samsungmusic.mpe"

/**
 * Samsung Music 16.2.46.0 declares only com.samsung.device as a required
 * Samsung-provided Java library. Make that dependency optional; leave every
 * other manifest declaration unchanged.
 */
private val samsungDeviceLibraryManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val candidates = manifest.getElementsByTagName("uses-library")
            var matched = 0
            for (index in 0 until candidates.length) {
                val element = candidates.item(index) as Element
                if (element.getAttribute("android:name") == "com.samsung.device") {
                    matched++
                    element.setAttribute("android:required", "false")
                }
            }
            if (matched != 1) {
                throw PatchException(
                    "Expected exactly one com.samsung.device uses-library in Samsung Music 16.2.46.0; found $matched"
                )
            }
        }
    }
}


private const val APP_WIDGET_CONFIGURE_ACTIVITY =
    "com.samsung.android.app.music.ui.appwidget.AppWidgetSettingActivity"

/**
 * Samsung Music 16.2.46.0's widget configure screen is built around Samsung's
 * One UI widget flow. Some third-party AppWidgetHost launchers cancel placement
 * when they invoke that Activity, even though its confirmation callback returns
 * RESULT_OK with the appWidgetId.
 *
 * On opt-in non-One UI devices, bypass only that optional configuration step:
 * the launcher binds and places the provider's default widget directly. The
 * widget providers, update receivers, RemoteViews, and playback behavior remain
 * untouched. The three provider XML variants and both Samsung-specific
 * semConfigureActivity metadata entries are fingerprinted before removal.
 */
private val widgetConfigurationBypassPatch = resourcePatch {
    execute {
        val providerResources = listOf(
            "res/Ic.xml",
            "res/Wq.xml",
            "res/pF.xml"
        )
        var changedProviders = 0

        for (path in providerResources) {
            document(path).use { provider ->
                val root = provider.documentElement
                if (root.tagName != "appwidget-provider") {
                    throw PatchException(
                        "Expected an appwidget-provider root in $path; found '${root.tagName}'"
                    )
                }

                // appwidget-provider declares this as android:configure,
                // not an unqualified "configure" attribute.
                val configureAttribute = when {
                    root.hasAttribute("android:configure") -> "android:configure"
                    root.hasAttribute("configure") -> "configure"
                    else -> null
                } ?: throw PatchException(
                    "Missing android:configure in Samsung Music widget provider $path"
                )
                val configureActivity = root.getAttribute(configureAttribute)
                if (configureActivity != APP_WIDGET_CONFIGURE_ACTIVITY) {
                    throw PatchException(
                        "Unexpected widget configure Activity in $path: '$configureActivity'"
                    )
                }

                root.removeAttribute(configureAttribute)
                changedProviders++
            }
        }

        if (changedProviders != providerResources.size) {
            throw PatchException(
                "Expected to bypass configuration in all ${providerResources.size} widget provider XML variants; changed $changedProviders"
            )
        }

        document("AndroidManifest.xml").use { manifest ->
            val widgetReceivers = setOf(
                "com.samsung.android.app.music.appwidget.MusicAppWidgetProvider",
                "com.samsung.android.app.music.appwidget.ExtendableAppWidgetProvider"
            )
            val metadata = manifest.getElementsByTagName("meta-data")
            val removals = mutableListOf<Element>()

            for (index in 0 until metadata.length) {
                val item = metadata.item(index) as Element
                if (item.getAttribute("android:name") !=
                    "android.appwidget.provider.semConfigureActivity"
                ) {
                    continue
                }

                val value = item.getAttribute("android:value")
                if (value != APP_WIDGET_CONFIGURE_ACTIVITY) {
                    throw PatchException(
                        "Unexpected Samsung widget semConfigureActivity value: '$value'"
                    )
                }

                val receiver = item.parentNode as? Element
                if (receiver == null ||
                    receiver.tagName != "receiver" ||
                    receiver.getAttribute("android:name") !in widgetReceivers
                ) {
                    throw PatchException(
                        "Found semConfigureActivity outside the expected Samsung Music widget receivers"
                    )
                }

                removals += item
            }

            if (removals.size != widgetReceivers.size) {
                throw PatchException(
                    "Expected exactly ${widgetReceivers.size} Samsung widget semConfigureActivity metadata entries; found ${removals.size}"
                )
            }

            removals.forEach { it.parentNode.removeChild(it) }
        }
    }
}

/**
 * Redirects the exact One UI additions found in Android framework references
 * in Samsung Music 16.2.46.0 through a cached reflection bridge.
 */
private val oneUiMemberBridgePatch = bytecodePatch(
    description = "Provides fallbacks for One UI framework members unavailable on other ROMs."
) {
    extendWith(SAMSUNG_MUSIC_COMPATIBILITY_EXTENSION)

    execute {
        val (calls, fields) = redirectOneUiMembers(
            "Lorg/ungoogled/samsungmusic/OneUi;",
            "Lorg/ungoogled/samsungmusic/Sem;"
        )
        java.util.logging.Logger.getLogger("SamsungMusicCompatibility")
            .info("Samsung Music 16.2.46.0 One UI references: $calls method calls, $fields field accesses")

        // Independently measured from the supplied 16.2.46.0 classes.dex and classes2.dex.
        if (calls != 72 || fields != 7) {
            throw PatchException(
                "Unexpected One UI reference count for 16.2.46.0: methods=$calls (expected 72), fields=$fields (expected 7)"
            )
        }
    }
}

/** Android SQLite does not provide Samsung's LOCALIZED_NATURAL collation. */
private val localizedNaturalCollationPatch = bytecodePatch(
    description = "Uses Android's built-in locale-aware collation for Library sorting."
) {
    execute {
        val rewritten = rewriteStringLiterals { literal ->
            if (literal.contains("COLLATE LOCALIZED_NATURAL")) {
                literal.replace("COLLATE LOCALIZED_NATURAL", "COLLATE LOCALIZED")
            } else {
                null
            }
        }
        java.util.logging.Logger.getLogger("SamsungMusicCompatibility")
            .info("Samsung Music 16.2.46.0 SQLite collation literals: $rewritten")

        // The helper counts both const-string instructions and static String field values.
        if (rewritten != 119) {
            throw PatchException(
                "Unexpected LOCALIZED_NATURAL rewrite count for 16.2.46.0: $rewritten (expected 119)"
            )
        }
    }
}

/** Declare the Android 11+ package-visibility query used by the system equalizer fallback. */
private val soundEffectsQueriesManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val existingQueries = manifest.getElementsByTagName("queries").item(0) as Element?
            val queries = existingQueries ?: manifest.createElement("queries").also {
                root.insertBefore(it, root.firstChild)
            }

            var actionExists = false
            val actions = queries.getElementsByTagName("action")
            for (index in 0 until actions.length) {
                val action = actions.item(index) as Element
                if (action.getAttribute("android:name") ==
                    "android.media.action.DISPLAY_AUDIO_EFFECT_CONTROL_PANEL"
                ) {
                    actionExists = true
                    break
                }
            }

            if (!actionExists) {
                queries.appendChild(
                    manifest.createElement("intent").apply {
                        appendChild(
                            manifest.createElement("action").apply {
                                setAttribute(
                                    "android:name",
                                    "android.media.action.DISPLAY_AUDIO_EFFECT_CONTROL_PANEL"
                                )
                            }
                        )
                    }
                )
            }
        }
    }
}

/**
 * Samsung Music 16.2.46.0's SoundAlive launch path checks its cached Boolean
 * immediately after the first android.util.Log.i call in this method. When
 * SoundAlive is absent, continue only if the device exposes Android's standard
 * audio-effect control panel.
 */
private val soundEffectsFallbackPatch = bytecodePatch(
    description = "Opens the device's standard equalizer when SoundAlive is unavailable."
) {
    dependsOn(soundEffectsQueriesManifestPatch)
    extendWith(SAMSUNG_MUSIC_COMPATIBILITY_EXTENSION)

    execute {
        SoundAliveLaunchFingerprint.method.apply {
            val instructions = implementation?.instructions
                ?: throw PatchException("SoundAlive launch fingerprint has no implementation")

            val logIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { method ->
                        method.definingClass == "Landroid/util/Log;" && method.name == "i"
                    } == true
            }
            if (logIndex < 0) throw PatchException("16.2.46.0 SoundAlive Log.i branch was not found")

            val branchIndex = logIndex + 1
            val branch = instructions.getOrNull(branchIndex)
            if (branch?.opcode != Opcode.IF_EQZ || branch !is OneRegisterInstruction) {
                throw PatchException("16.2.46.0 SoundAlive availability branch is not the expected IF_EQZ")
            }

            val flagRegister = branch.registerA
            // The target DEX reads Boolean.booleanValue() into v1 immediately before this branch.
            if (flagRegister != 1) {
                throw PatchException(
                    "Unexpected 16.2.46.0 SoundAlive availability register v$flagRegister (expected v1)"
                )
            }

            addInstructionsAtLabel(
                branchIndex,
                """
                    invoke-static { v$flagRegister, p0 }, Lorg/ungoogled/samsungmusic/SoundEffects;->available(ZLandroid/content/Context;)Z
                    move-result v$flagRegister
                """.trimIndent()
            )
        }
    }
}

/**
 * Allow system-signed Bluetooth and SystemUI callers to use Samsung Music's
 * media browser on ROMs where those components are signed with the platform key.
 */
private val mediaBrowserSystemCallerPatch = bytecodePatch(
    description = "Allows the ROM's system-signed media controls to browse the Library."
) {
    extendWith(SAMSUNG_MUSIC_COMPATIBILITY_EXTENSION)

    execute {
        MediaBrowserCallerFingerprint.method.apply {
            val implementation = implementation
                ?: throw PatchException("16.2.46.0 MediaBrowser caller check has no implementation")
            if (implementation.registerCount - 2 < 1) {
                throw PatchException("16.2.46.0 MediaBrowser caller check has no free local register")
            }

            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p1 }, Lorg/ungoogled/samsungmusic/Callers;->system(Landroid/content/Context;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :samsung_check
                    return v0
                """.trimIndent(),
                ExternalLabel("samsung_check", implementation.instructions.first())
            )
        }
    }
}

/**
 * Hidden implementation dependency shared by all three public Samsung Music
 * patches. It deliberately has no public name, so Morphe Manager continues to
 * show only the existing three user-facing patches.
 */
/**
 * Optional, user-selectable compatibility support for Samsung Music on non-One UI ROMs.
 *
 * Keep this independent from the visual patches: users can enable it only when their
 * device needs the Samsung framework fallbacks, and can disable it from Morphe Manager.
 */
@Suppress("unused")
val nonOneUiCompatibilityPatch = patch(
    name = "Non-One UI Compatibility",
    description = "Adds Samsung framework fallbacks for Samsung Music 16.2.46.0 on non-One UI ROMs.",
    default = false
) {
    compatibleWith(SAMSUNG_MUSIC)
    dependsOn(
        samsungDeviceLibraryManifestPatch,
        widgetConfigurationBypassPatch,
        oneUiMemberBridgePatch,
        localizedNaturalCollationPatch,
        soundEffectsFallbackPatch,
        mediaBrowserSystemCallerPatch
    )
    extendWith(SAMSUNG_MUSIC_COMPATIBILITY_EXTENSION)
}
