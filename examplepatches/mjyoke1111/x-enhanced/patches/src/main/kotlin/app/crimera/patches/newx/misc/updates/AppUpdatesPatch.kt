package app.crimera.patches.newx.misc.updates

import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.mount.newXMountComponentProxyPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.settings.newXSettingsPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.customScreen
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly

private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val APP_UPDATE_CONFIG_DESCRIPTOR = "$EXTENSION_PACKAGE/updates/AppUpdateConfig;"
private const val APP_UPDATES_FRAGMENT_DESCRIPTOR = "$EXTENSION_PACKAGE/updates/AppUpdatesFragment;"
private const val INSTALL_RECEIVER_CLASS = "app.morphe.extension.newx.updates.AppUpdateInstallReceiver"
private const val REQUEST_INSTALL_PACKAGES = "android.permission.REQUEST_INSTALL_PACKAGES"

private val newXAppUpdatesResourcePatch =
    patch(
        description = "Adds install-packages permission and update receiver to the Android manifest.",
    ) {
        finalize {
            resourceXml("AndroidManifest.xml").use { manifest ->
                val root = manifest.root
                val hasInstallPerm =
                    root.elements("uses-permission").any { permission ->
                        permission.attribute("android:name") == REQUEST_INSTALL_PACKAGES
                    }
                if (!hasInstallPerm) {
                    root.appendChild("uses-permission") {
                        setAttribute("android:name", REQUEST_INSTALL_PACKAGES)
                    }
                }

                val application = manifest.elements("application").first()
                val hasReceiver =
                    application.elements("receiver").any { receiver ->
                        receiver.attribute("android:name") == INSTALL_RECEIVER_CLASS
                    }
                if (!hasReceiver) {
                    application.appendChild("receiver") {
                        setAttribute("android:name", INSTALL_RECEIVER_CLASS)
                        setAttribute("android:exported", "false")
                    }
                }
            }
        }
    }

@Suppress("unused")
val newXAppUpdatesPatch =
    patch(
        name = "NewX: App updates",
        description =
            "Adds an in-app updater under X Enhanced > Advanced > App updates with automatic " +
                "update notifications, SHA-256 verification, and 1-tap updates from a configurable HTTPS feed.",
        default = true,
    ) {
        unsupportedOnMount(default = true)
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(
            newXSettingsPatch,
            newXExtensionPatch,
            newXAppUpdatesResourcePatch,
            newXMountComponentProxyPatch,
        )

        val defaultUpdateFeedUrl by stringOption(
            key = "defaultUpdateFeedUrl",
            default = "",
            title = "Update feed URL (optional)",
            description =
                "Optional HTTPS URL to an X Enhanced update.json manifest (e.g. hosted on Cloudflare R2). " +
                    "Leave blank to check GitHub patch releases or configure later in Settings.",
        ) {
            val trimmed = it?.trim().orEmpty()
            trimmed.isEmpty() || trimmed.startsWith("https://")
        }

        newXSettings {
            category(Categories.ADVANCED) {
                customScreen(
                    id = "newx.advanced.app_updates",
                    strings = settingStrings("piko_newx_app_updates"),
                    order = 50,
                    fragmentClassDescriptor = APP_UPDATES_FRAGMENT_DESCRIPTOR,
                    iconResourceName = "ic_vector_arrow_down_circle_stroke",
                )
            }
        }

        execute {
            val configClass = mutableClassDefBy(APP_UPDATE_CONFIG_DESCRIPTOR)
            requireExactlyOne(
                label = "NewX AppUpdateConfig.isPatchEnabled",
                candidates = configClass.methods.filter { method ->
                    method.name == "isPatchEnabled" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "Z"
                },
            ).returnEarly(true)

            val configuredUrl = defaultUpdateFeedUrl?.trim().orEmpty()
            if (configuredUrl.isNotEmpty()) {
                requireExactlyOne(
                    label = "NewX AppUpdateConfig.getBakedFeedUrl",
                    candidates = configClass.methods.filter { method ->
                        method.name == "getBakedFeedUrl" &&
                            method.parameterTypes.isEmpty() &&
                            method.returnType == STRING_DESCRIPTOR
                    },
                ).returnEarly(configuredUrl)
            }
        }
    }
