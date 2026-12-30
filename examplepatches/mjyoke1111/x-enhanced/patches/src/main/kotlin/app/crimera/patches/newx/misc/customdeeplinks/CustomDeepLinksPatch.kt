/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.misc.customdeeplinks

import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSettingsPatch
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.MAIN_ACTIVITY_DESCRIPTOR
import app.crimera.patches.newx.utils.NewXMainActivityOnCreateFingerprint
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.p0Register

private const val MAIN_ACTIVITY_NAME = "com.x.android.main.MainActivity"
private const val INTENT_DESCRIPTOR = "Landroid/content/Intent;"
private const val GET_INTENT_METHOD = "Landroid/app/Activity;->getIntent()$INTENT_DESCRIPTOR"
private const val CUSTOM_DEEP_LINK_ROUTER_DESCRIPTOR =
    "$EXTENSION_PACKAGE/misc/CustomDeepLinkRouter;"
private const val REWRITE_INTENT_METHOD =
    "$CUSTOM_DEEP_LINK_ROUTER_DESCRIPTOR->rewriteIntent($INTENT_DESCRIPTOR)V"

private const val PRIMARY_CUSTOM_HOST = "fxtwitter.com"

private val CUSTOM_LINK_HOSTS =
    listOf(
        PRIMARY_CUSTOM_HOST,
        "vxtwitter.com",
        "fixupx.com",
        "fixvx.com",
        "twittpr.com",
        "xcancel.com",
        "girlcockx.com",
        "cunnyx.com",
        "stupidpenisx.com",
    )

private object MainActivityOnNewIntentFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_DESCRIPTOR,
    name = "onNewIntent",
    parameters = listOf(INTENT_DESCRIPTOR),
    returnType = "V",
)

@Suppress("unused")
val newXCustomDeepLinksPatch =
    patch(
        name = "NewX: Handle custom Twitter links",
        description =
            "Adds support for opening custom Twitter proxy links such as fxtwitter, vxtwitter, " +
                "fixupx, and xcancel directly inside X. Enable the domains under \"Open by default\" " +
                "in Android app info.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXSettingsPatch, newXExtensionPatch)

        newXToggle(
            id = "newx.links.handle_custom_domains",
            category = Categories.LINKS,
            strings = settingStrings("piko_newx_handle_custom_domains"),
            order = 550,
            defaultValue = true,
        )

        execute {
            resourceXml("AndroidManifest.xml").use { manifest ->
                val application =
                    requireExactlyOne(
                        "NewX manifest application element",
                        manifest.root.elements("application").toList(),
                    )
                val mainActivity =
                    requireExactlyOne(
                        "NewX MainActivity manifest element",
                        application.elements("activity")
                            .filter { it.attribute("android:name") == MAIN_ACTIVITY_NAME }
                            .toList(),
                    )
                // Also mirror the custom-domain intent filter onto launcher icon aliases that
                // already handle x.com URLs, so switching app icons keeps deep links working.
                val iconAliases =
                    application.elements("activity-alias")
                        .filter { alias ->
                            alias.attribute("android:targetActivity") == MAIN_ACTIVITY_NAME &&
                                alias.elements("intent-filter").any { filter ->
                                    filter.elements("data").any { data ->
                                        data.attribute("android:host") == "x.com"
                                    }
                                }
                        }
                        .toList()

                (listOf(mainActivity) + iconAliases).forEach { component ->
                    val alreadyRegistered =
                        component.elements("intent-filter").any { filter ->
                            filter.elements("data").any { data ->
                                data.attribute("android:host") == PRIMARY_CUSTOM_HOST
                            }
                        }
                    if (!alreadyRegistered) {
                        component.appendChild("intent-filter") {
                            appendChild("action") {
                                setAttribute("android:name", "android.intent.action.VIEW")
                            }
                            appendChild("category") {
                                setAttribute("android:name", "android.intent.category.DEFAULT")
                            }
                            appendChild("category") {
                                setAttribute("android:name", "android.intent.category.BROWSABLE")
                            }
                            appendChild("data") {
                                setAttribute("android:scheme", "http")
                            }
                            appendChild("data") {
                                setAttribute("android:scheme", "https")
                            }
                            appendChild("data") {
                                setAttribute("android:pathPattern", "/..*")
                            }
                            CUSTOM_LINK_HOSTS.forEach { host ->
                                appendChild("data") {
                                    setAttribute("android:host", host)
                                }
                                appendChild("data") {
                                    setAttribute("android:host", "*.$host")
                                }
                            }
                        }
                    }
                }
            }

            val onCreateMethod =
                requireExactlyOne(
                    "NewX MainActivity.onCreate",
                    NewXMainActivityOnCreateFingerprint.scopedMatchAllOrNull().orEmpty(),
                ).method
            onCreateMethod.insertHook(
                index = 0,
                relocateBranchTargets = false,
            ) {
                val intentRegister = scratchRegister()
                invokeVirtual(methodReference(GET_INTENT_METHOD), onCreateMethod.p0Register)
                moveResult(intentRegister, INTENT_DESCRIPTOR)
                invokeStatic(methodReference(REWRITE_INTENT_METHOD), intentRegister)
            }

            val onNewIntentMethod =
                requireExactlyOne(
                    "NewX MainActivity.onNewIntent",
                    MainActivityOnNewIntentFingerprint.scopedMatchAllOrNull().orEmpty(),
                ).method
            onNewIntentMethod.insertHook(
                index = 0,
                relocateBranchTargets = false,
            ) {
                invokeStatic(methodReference(REWRITE_INTENT_METHOD), onNewIntentMethod.p0Register + 1)
            }
        }
    }
