package app.fdroidbackends

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

internal val COMPATIBILITY_FDROID_2 = Compatibility(
    name = "F-Droid",
    packageName = "org.fdroid.fdroid",
    targets = listOf(
        AppTarget(version = "2.0.3"),
        AppTarget(version = "2.0.2"),
        AppTarget(version = "2.0.1"),
        AppTarget(version = "2.0.0"),
        AppTarget(version = null),
    ),
)

internal fun hasExtensionHook(method: com.android.tools.smali.dexlib2.iface.Method): Boolean =
    method.implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass?.startsWith("Lapp/fdroidbackends/") == true
    } == true

private fun hasSpecificCall(
    method: com.android.tools.smali.dexlib2.iface.Method,
    definingClass: String,
    methodName: String,
): Boolean =
    method.implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == definingClass && ref.name == methodName
    } == true

private val sessionRequestPreapprovalFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/install/SessionInstallManager;",
    name = "requestPreapproval",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lorg/fdroid/database/AppMetadata;",
        "Lkotlin/jvm/functions/Function1;",
        "Z",
        "Lorg/fdroid/index/v2/PackageVersion;",
        "Z",
        "Lkotlin/coroutines/Continuation;",
    ),
)

private val sessionInstallFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/install/SessionInstallManager;",
    name = "install",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/Integer;",
        "Ljava/lang/String;",
        "Lorg/fdroid/install/InstallStateWithInfo;",
        "Ljava/io/File;",
        "Lkotlin/coroutines/Continuation;",
    ),
)

private val appInstallDownloadAndInstallFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/install/AppInstallManager;",
    name = "downloadAndInstall",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lorg/fdroid/install/InstallState\$PreApproved;",
        "Ljava/lang/String;",
        "Lorg/fdroid/index/v2/PackageVersion;",
        "Ljava/lang/String;",
        "Lorg/fdroid/database/Repository;",
        "Ljava/lang/Object;",
        "Lkotlin/coroutines/Continuation;",
    ),
)

private val extraPrivacySettingsFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/ui/settings/ExtraSettingsKt;",
    name = "extraPrivacySettings",
    returnType = "V",
    parameters = listOf(
        "Landroidx/compose/foundation/lazy/LazyListScope;",
        "Landroid/content/Context;",
    ),
)

private val fdroidContentFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/ui/ThemeKt;",
    name = "FDroidContent",
    returnType = "V",
)

private val applyNewThemeFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/ui/utils/UiUtilsKt;",
    name = "applyNewTheme",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

private val settingsThemeListFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/ui/settings/SettingsKt;",
    name = "Settings\$lambda\$1\$4\$1\$0",
)

private val settingsThemeLabelFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/ui/settings/SettingsKt;",
    name = "Settings\$lambda\$1\$4\$1\$0\$0",
    returnType = "Landroidx/compose/ui/text/AnnotatedString;",
)

private val isAutoUpdateSupportedFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/install/SessionInstallManager\$Companion;",
    name = "isAutoUpdateSupported",
    returnType = "Z",
    parameters = listOf("I"),
)

private val processAvailableUpdatesFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/updates/UpdatesManager;",
    name = "processAvailableUpdates",
    returnType = "V",
    parameters = listOf(
        "Ljava/util/List;",
        "Landroidx/core/os/LocaleListCompat;",
        "Ljava/net/Proxy;",
    ),
)

private val installBackendsResourcePatch = resourcePatch(
    name = "Selectable install backend resources",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FDROID_2)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifestRoot = document.documentElement
            val application = document.getElementsByTagName("application").item(0) as Element

            fun element(tag: String, attributes: Map<String, String> = emptyMap()) =
                document.createElement(tag).apply {
                    attributes.forEach { (name, value) -> setAttributeNS(ANDROID_NS, name, value) }
                }

            fun hasNode(tag: String, attrName: String, attrValue: String): Boolean {
                val list = document.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val el = list.item(i) as? Element ?: continue
                    if (el.getAttributeNS(ANDROID_NS, attrName) == attrValue ||
                        el.getAttribute("android:$attrName") == attrValue
                    ) {
                        return true
                    }
                }
                return false
            }

            // Shizuku, Shevery & Dhizuku permissions
            if (!hasNode("uses-permission", "name", "moe.shizuku.manager.permission.API_V23")) {
                manifestRoot.insertBefore(
                    element("uses-permission", mapOf("android:name" to "moe.shizuku.manager.permission.API_V23")),
                    application,
                )
            }
            if (!hasNode("uses-permission", "name", "com.hamondev.shevery.permission.PRIVILEGED_API")) {
                manifestRoot.insertBefore(
                    element("uses-permission", mapOf("android:name" to "com.hamondev.shevery.permission.PRIVILEGED_API")),
                    application,
                )
            }
            if (!hasNode("uses-permission", "name", "com.rosan.dhizuku.permission.API")) {
                manifestRoot.insertBefore(
                    element("uses-permission", mapOf("android:name" to "com.rosan.dhizuku.permission.API")),
                    application,
                )
            }

            // Package visibility queries for Legacy installer picker, Shizuku, Shevery, and Dhizuku on Android 11+
            val existingQueries = document.getElementsByTagName("queries")
            val queriesEl: Element = if (existingQueries.length > 0) {
                existingQueries.item(0) as Element
            } else {
                document.createElement("queries").also { manifestRoot.insertBefore(it, application) }
            }
            if (!hasNode("package", "name", "com.rosan.dhizuku")) {
                queriesEl.appendChild(
                    document.createElement("intent").apply {
                        appendChild(element("action", mapOf("android:name" to "android.intent.action.INSTALL_PACKAGE")))
                        appendChild(element("data", mapOf("android:mimeType" to "application/vnd.android.package-archive")))
                    },
                )
                queriesEl.appendChild(
                    document.createElement("intent").apply {
                        appendChild(element("action", mapOf("android:name" to "android.intent.action.VIEW")))
                        appendChild(element("data", mapOf("android:mimeType" to "application/vnd.android.package-archive")))
                    },
                )
                queriesEl.appendChild(
                    element("package", mapOf("android:name" to "moe.shizuku.privileged.api")),
                )
                queriesEl.appendChild(
                    element("package", mapOf("android:name" to "com.rosan.dhizuku")),
                )
                queriesEl.appendChild(
                    element("provider", mapOf("android:authorities" to "com.rosan.dhizuku.server.provider")),
                )
                queriesEl.appendChild(
                    document.createElement("intent").apply {
                        appendChild(element("action", mapOf("android:name" to "com.rosan.dhizuku.server.provider")))
                    },
                )
                queriesEl.appendChild(
                    document.createElement("intent").apply {
                        appendChild(element("action", mapOf("android:name" to "com.rosan.dhizuku.action.request.permission")))
                    },
                )
            }
            if (!hasNode("package", "name", "com.hamondev.shevery")) {
                queriesEl.appendChild(
                    element("package", mapOf("android:name" to "com.hamondev.shevery")),
                )
            }

            // Shizuku V3 & Shevery native API support metadata
            if (!hasNode("meta-data", "name", "moe.shizuku.client.V3_SUPPORT")) {
                application.appendChild(
                    element(
                        "meta-data",
                        mapOf(
                            "android:name" to "moe.shizuku.client.V3_SUPPORT",
                            "android:value" to "true",
                        ),
                    ),
                )
            }
            if (!hasNode("meta-data", "name", "com.hamondev.shevery.client.PRIVILEGED_API_SUPPORT")) {
                application.appendChild(
                    element(
                        "meta-data",
                        mapOf(
                            "android:name" to "com.hamondev.shevery.client.PRIVILEGED_API_SUPPORT",
                            "android:value" to "true",
                        ),
                    ),
                )
            }

            // Material 3 Installation source settings activity
            if (!hasNode("activity", "name", "app.fdroidbackends.settings.InstallBackendSettingsActivity")) {
                application.appendChild(
                    element(
                        "activity",
                        mapOf(
                            "android:name" to "app.fdroidbackends.settings.InstallBackendSettingsActivity",
                            "android:exported" to "false",
                            "android:label" to "Installation source",
                            "android:theme" to "@style/Theme.FDroid",
                        ),
                    ),
                )
            }

            // Shizuku provider
            if (!hasNode("provider", "name", "rikka.shizuku.ShizukuProvider")) {
                application.appendChild(
                    element(
                        "provider",
                        mapOf(
                            "android:name" to "rikka.shizuku.ShizukuProvider",
                            "android:authorities" to "org.fdroid.fdroid.shizuku",
                            "android:multiprocess" to "false",
                            "android:enabled" to "true",
                            "android:exported" to "true",
                            "android:permission" to "android.permission.INTERACT_ACROSS_USERS_FULL",
                        ),
                    ),
                )
            }

            // Native Shevery API provider
            if (!hasNode("provider", "name", "com.hamondev.shevery.api.SheveryProvider")) {
                application.appendChild(
                    element(
                        "provider",
                        mapOf(
                            "android:name" to "com.hamondev.shevery.api.SheveryProvider",
                            "android:authorities" to "org.fdroid.fdroid.shevery",
                            "android:multiprocess" to "false",
                            "android:enabled" to "true",
                            "android:exported" to "true",
                        ),
                    ),
                )
            }
        }
    }
}

val installBackendsPatch = bytecodePatch(
    name = "Selectable install backends & Material 3 UI",
    description = "Adds Session, Legacy (with manual installer picker), Shevery API / Shizuku / Sui (prefers Shevery by default with manual Shizuku API switch), Dhizuku (Device Owner), and Root install backends with a Material 3 settings screen, auto-install on updates, and Dark (AMOLED) theme.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FDROID_2)

    dependsOn(installBackendsResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Skip Android 14+ PackageInstaller pre-approval dialog when backend != SESSION.
        val preapprovalMethod = sessionRequestPreapprovalFingerprint.method
        if (!hasExtensionHook(preapprovalMethod)) {
            preapprovalMethod.addInstructions(
                0,
                """
                    iget-object v0, p0, Lorg/fdroid/install/SessionInstallManager;->context:Landroid/content/Context;
                    invoke-static {v0}, Lapp/fdroidbackends/extension/installer/InstallBackendRouter;->shouldSkipPreapproval(Landroid/content/Context;)Z
                    move-result v0
                    if-eqz v0, :useDefaultPreapproval
                    sget-object v0, Lorg/fdroid/install/PreApprovalResult${'$'}NotSupported;->INSTANCE:Lorg/fdroid/install/PreApprovalResult${'$'}NotSupported;
                    return-object v0
                    :useDefaultPreapproval
                """,
            )
        }

        // 2. Intercept SessionInstallManager.install(...) and route to Legacy / Shizuku / Dhizuku / Root when selected.
        val sessionInstallMethod = sessionInstallFingerprint.method
        if (!hasExtensionHook(sessionInstallMethod)) {
            sessionInstallMethod.addInstructions(
                0,
                """
                    iget-object v0, p0, Lorg/fdroid/install/SessionInstallManager;->context:Landroid/content/Context;
                    invoke-static {v0, p2, p3, p4, p5}, Lapp/fdroidbackends/extension/installer/InstallBackendRouter;->maybeInstall(Landroid/content/Context;Ljava/lang/String;Lorg/fdroid/install/InstallStateWithInfo;Ljava/io/File;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;
                    move-result-object v0
                    if-eqz v0, :useDefaultSessionInstall
                    return-object v0
                    :useDefaultSessionInstall
                """,
            )
        }

        // 3. Only let F-Droid's isOldXiaomi() force legacy install when backend == SESSION.
        val downloadMethod = appInstallDownloadAndInstallFingerprint.method
        if (!hasExtensionHook(downloadMethod)) {
            val instructions = downloadMethod.implementation!!.instructions.toList()
            val xiaomiIndex = instructions.indexOfFirst { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Lorg/fdroid/utils/UtilsKt;" && ref.name == "isOldXiaomi"
            }
            if (xiaomiIndex >= 0) {
                val insn = instructions[xiaomiIndex] as Instruction35c
                val argReg = insn.registerC
                downloadMethod.replaceInstruction(
                    xiaomiIndex,
                    "invoke-static {v$argReg}, Lapp/fdroidbackends/extension/installer/InstallBackendRouter;->isOldXiaomiForSession(Landroid/content/Context;)Z",
                )
            }
        }

        // 4. Add Material 3 Installer section to F-Droid's Settings screen.
        val extraSettingsMethod = extraPrivacySettingsFingerprint.method
        if (!hasExtensionHook(extraSettingsMethod)) {
            val returnIndex = extraSettingsMethod.implementation!!.instructions.size - 1
            extraSettingsMethod.addInstructions(
                returnIndex,
                """
                    invoke-static {p0, p1}, Lapp/fdroidbackends/settings/SettingsHook;->addInstallerSettings(Landroidx/compose/foundation/lazy/LazyListScope;Landroid/content/Context;)V
                """,
            )
        }

        // 5. Hook Theme: map "amoled" -> "dark" night mode & cache AMOLED active flag
        val applyThemeMethod = applyNewThemeFingerprint.method
        if (!hasExtensionHook(applyThemeMethod)) {
            applyThemeMethod.addInstructions(
                0,
                """
                    invoke-static {p0}, Lapp/fdroidbackends/extension/ThemeHelper;->mapThemeForNightMode(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p0
                """,
            )
        }

        // 6. Hook FDroidContent: apply pure black AMOLED ColorScheme when selected
        val themeMethod = fdroidContentFingerprint.method
        if (!hasSpecificCall(themeMethod, "Lapp/fdroidbackends/extension/ThemeHelper;", "maybeApplyAmoledColorScheme")) {
            val themeInsns = themeMethod.implementation!!.instructions.toList()
            val materialThemeIndex = themeInsns.indexOfFirst { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Landroidx/compose/material3/MaterialThemeKt;" && ref.name == "MaterialTheme"
            }
            if (materialThemeIndex >= 0) {
                val mtInsn = themeInsns[materialThemeIndex] as Instruction3rc
                val colorSchemeReg = mtInsn.startRegister
                themeMethod.addInstructions(
                    materialThemeIndex,
                    """
                        invoke-static {v$colorSchemeReg, p0}, Lapp/fdroidbackends/extension/ThemeHelper;->maybeApplyAmoledColorScheme(Landroidx/compose/material3/ColorScheme;Z)Landroidx/compose/material3/ColorScheme;
                        move-result-object v$colorSchemeReg
                    """,
                )
            }
        }

        // 7. Add "amoled" to F-Droid's Theme picker list
        val settingsListMethod = settingsThemeListFingerprint.method
        if (!hasSpecificCall(settingsListMethod, "Lapp/fdroidbackends/extension/ThemeHelper;", "getThemeOptions")) {
            val settingsListInsns = settingsListMethod.implementation!!.instructions.toList()
            val followSystemIndex = settingsListInsns.indexOfFirst { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "followSystem"
            }
            if (followSystemIndex >= 0) {
                val listOfIndex = (followSystemIndex until minOf(followSystemIndex + 8, settingsListInsns.size)).firstOrNull { idx ->
                    val ref = (settingsListInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass?.startsWith("Lkotlin/collections/CollectionsKt") == true && ref.name == "listOf"
                }
                if (listOfIndex != null) {
                    settingsListMethod.replaceInstruction(
                        listOfIndex,
                        "invoke-static {}, Lapp/fdroidbackends/extension/ThemeHelper;->getThemeOptions()Ljava/util/List;",
                    )
                }
            }
        }

        // 8. Map "amoled" -> localized "Тёмная (AMOLED)" / "Dark (AMOLED)" in Settings theme label
        val themeLabelMethod = settingsThemeLabelFingerprint.method
        if (!hasExtensionHook(themeLabelMethod)) {
            themeLabelMethod.addInstructions(
                0,
                """
                    invoke-static {p1}, Lapp/fdroidbackends/extension/ThemeHelper;->isAmoledKey(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :defaultThemeLabel
                    invoke-static {p0}, Lapp/fdroidbackends/extension/ThemeHelper;->createAmoledAnnotatedString(Landroid/content/res/Resources;)Landroidx/compose/ui/text/AnnotatedString;
                    move-result-object v0
                    return-object v0
                    :defaultThemeLabel
                """,
            )
        }

        // 9. Override SessionInstallManager.isAutoUpdateSupported() when a silent backend (Dhizuku/Shizuku/Root) is active
        val autoUpdateSupportMethod = isAutoUpdateSupportedFingerprint.method
        if (!hasExtensionHook(autoUpdateSupportMethod)) {
            autoUpdateSupportMethod.addInstructions(
                0,
                """
                    invoke-static {}, Lapp/fdroidbackends/extension/updates/AutoUpdateHelper;->isAutoUpdateSupportedOverride()Z
                    move-result v0
                    if-eqz v0, :defaultAutoUpdateSupport
                    const/4 v0, 0x1
                    return v0
                    :defaultAutoUpdateSupport
                """,
            )
        }

        // 10. Auto-install discovered updates immediately when Dhizuku/Shizuku backend is active
        val processUpdatesMethod = processAvailableUpdatesFingerprint.method
        if (!hasExtensionHook(processUpdatesMethod)) {
            val processReturnIdx = processUpdatesMethod.implementation!!.instructions.size - 1
            processUpdatesMethod.addInstructions(
                processReturnIdx,
                """
                    iget-object v1, p0, Lorg/fdroid/updates/UpdatesManager;->context:Landroid/content/Context;
                    invoke-static {v1, v0}, Lapp/fdroidbackends/extension/updates/AutoUpdateHelper;->onUpdatesAvailable(Landroid/content/Context;Ljava/util/List;)V
                """,
            )
        }

        // 11. Strip Compose tooling markers inlined from foundation-layout AAR (R8 removed ComposerKt.sourceInformationMarker* from APK).
        val markerTargets = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/fdroidbackends/")) {
                val hasMarker = cls.methods.any { m ->
                    m.implementation?.instructions?.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == "Landroidx/compose/runtime/ComposerKt;" &&
                            (ref.name == "sourceInformationMarkerStart" || ref.name == "sourceInformationMarkerEnd")
                    } == true
                }
                if (hasMarker) markerTargets.add(cls.type)
            }
        }
        for (type in markerTargets) {
            val mutableCls = mutableClassDefBy(type)
            for (method in mutableCls.methods) {
                val impl = method.implementation ?: continue
                val insns = impl.instructions
                for (i in insns.indices.reversed()) {
                    val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Landroidx/compose/runtime/ComposerKt;" &&
                        (ref.name == "sourceInformationMarkerStart" || ref.name == "sourceInformationMarkerEnd")
                    ) {
                        method.removeInstruction(i)
                    }
                }
            }
        }
    }
}
