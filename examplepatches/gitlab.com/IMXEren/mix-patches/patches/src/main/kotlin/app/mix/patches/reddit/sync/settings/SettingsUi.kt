/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal fun installSettingsUi() {
    fadeDisabledSettings()
    val root = classDefBy { it.sourceFile == "PreferencesNewRootFragment.java" }
    val base = classDefBy(root.superclass!!)
    val create =
        root.methods.single { it.parameterTypes == listOf("Landroid/os/Bundle;", "Ljava/lang/String;") }
    val load = create.references()
        .first { it.definingClass == base.type && it.parameterTypes == listOf("I") && it.returnType == "V" }
    val contextGetter = base.methods.flatMap {
        it.implementation?.instructions?.mapNotNull { instruction -> instruction.getReference<MethodReference>() }
            ?.toList().orEmpty()
    }
        .first { it.definingClass == FRAGMENT && it.parameterTypes.isEmpty() && it.returnType == "Landroid/content/Context;" }
    val find = create.references()
        .first { it.parameterTypes == listOf("Ljava/lang/CharSequence;") && it.returnType == PREFERENCE }
    val preference = classDefBy(PREFERENCE)
    val preferenceKey = base.methods.first {
        it.parameterTypes == listOf(PREFERENCE) && it.returnType == "V" && it.references()
            .any { ref -> ref.returnType == "Ljava/lang/String;" }
    }
        .references().first { it.definingClass == PREFERENCE && it.returnType == "Ljava/lang/String;" }
    val summarySetter = base.methods.flatMap {
        it.implementation?.instructions?.mapNotNull { instruction -> instruction.getReference<MethodReference>() }
            ?.toList().orEmpty()
    }
        .first { it.definingClass == PREFERENCE && it.parameterTypes == listOf("Ljava/lang/CharSequence;") && it.returnType == "V" }
    val listenerInterface = classDefBy { candidate ->
        candidate.type.startsWith("Landroidx/preference/Preference\$") && candidate.methods.any {
            it.parameterTypes == listOf(PREFERENCE) && it.returnType == "Z"
        }
    }
    val listenerCallback =
        listenerInterface.methods.single { it.parameterTypes == listOf(PREFERENCE) && it.returnType == "Z" }
    val listenerSetter = preference.methods.single { it.parameterTypes == listOf(listenerInterface.type) }
    // Each screen's PreferenceClickListener passes the tapped row's key to the screen's clickKey.
    fun clickListener(owner: String) = mutableClassDefBy(owner.replace(";", "\$PreferenceClickListener;")).apply {
        interfaces.add(listenerInterface.type)
        define(
            listenerCallback.name, listOf(PREFERENCE), "Z", """
                invoke-virtual {p1}, $preferenceKey
                move-result-object v0
                invoke-static {v0}, $owner->clickKey(Ljava/lang/String;)Z
                move-result v0
                return v0
            """.trimIndent()
        )
    }
    val listener = clickListener(SPOOF_CLIENT_UI)
    val webUi = "Lapp/mix/extension/syncforreddit/web/WebSessionSettingsUi;"
    val webListener = clickListener(webUi)
    val diagnosticsListener = clickListener(DIAGNOSTICS_UI)
    val translationListener = clickListener(TRANSLATION_UI)
    val fontsListener = clickListener(FONTS_UI)

    val cacheListener = mutableClassDefBy(MORPHE_SETTINGS.replace(";", "\$CacheClickListener;"))
    cacheListener.interfaces.add(listenerInterface.type)
    cacheListener.define(
        listenerCallback.name, listOf(PREFERENCE), "Z", """
            invoke-static {}, $MORPHE_SETTINGS->clearMediaCache()Z
            move-result v0
            return v0
        """.trimIndent()
    )

    // Fragment.onResume is renamed in Sync, so it is the call its resume step makes before checking
    // the super call was made.
    val onResume = classDefBy(FRAGMENT).methods.single {
        it.strings().contains(" did not call through to super.onResume()")
    }.references().first { it.definingClass == FRAGMENT && it.parameterTypes.isEmpty() && it.returnType == "V" }.name

    val viewCreated = base.methods.single {
        it.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;") && it.returnType == "V"
    }
    val resetKeys = base.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/ArrayList;" &&
            it.references().any { ref -> ref.definingClass == "Landroidx/preference/PreferenceGroup;" && ref.returnType == "I" }
    }
    listOf(
        Triple(MORPHE_SETTINGS, "MorpheFragment", -101),
        Triple(SPOOF_CLIENT_UI, "SpoofFragment", -102),
        Triple(MORPHE_SETTINGS, "RestoreFragment", -103),
        Triple(webUi, "WebFragment", -104),
        Triple(MORPHE_SETTINGS, "CustomFeedFragment", -105),
        Triple(DIAGNOSTICS_UI, "DiagnosticsFragment", -106),
        Triple(MORPHE_SETTINGS, "TranslationFragment", -107),
        Triple(MORPHE_SETTINGS, "FontsFragment", -108),
    ).forEach { (owner, name, mode) ->
        val fragment = mutableClassDefBy(owner.replace(";", "\$$name;"))
        fragment.setSuperClass(base.type)
        fragment.constructor(base.type)
        fragment.define(resetKeys.name, emptyList(), "Ljava/util/ArrayList;", """
            const/16 v0, $mode
            invoke-static {v0}, $MORPHE_SETTINGS->resetKeys(I)Ljava/util/ArrayList;
            move-result-object v0
            return-object v0
        """.trimIndent())
        fragment.define(
            create.name, create.parameterTypes.map { it.toString() }, "V", """
                invoke-virtual {p0}, $contextGetter
                move-result-object v0
                const/16 v1, $mode
                invoke-static {v0, v1}, $MORPHE_SETTINGS->screenResource(Landroid/content/Context;I)I
                move-result v0
                invoke-virtual {p0, v0}, $load
                invoke-super {p0, p1, p2}, ${base.type}->${create.name}(Landroid/os/Bundle;Ljava/lang/String;)V
                ${if (mode == -102) "invoke-static {p0}, $SPOOF_CLIENT_UI->remember(Ljava/lang/Object;)V" else ""}
                ${if (mode == -104) "invoke-static {p0}, $webUi->refreshNative(Ljava/lang/Object;)V" else ""}
                ${if (mode == -106) "invoke-static {p0}, $DIAGNOSTICS_UI->refreshNative(Ljava/lang/Object;)V" else ""}
                ${if (mode == -107) "invoke-static {p0}, $TRANSLATION_UI->refreshNative(Ljava/lang/Object;)V" else ""}
                ${if (mode == -108) "invoke-static {p0}, $FONTS_UI->refreshNative(Ljava/lang/Object;)V" else ""}
                ${if (mode == -103) """
                    const-string v0, "morphe_clear_media_cache"
                    invoke-virtual {p0, v0}, $find
                    move-result-object v1
                    new-instance v0, ${cacheListener.type}
                    invoke-direct {v0}, ${cacheListener.type}-><init>()V
                    invoke-virtual {v1, v0}, $listenerSetter
                """.trimIndent() else ""}
                return-void
            """.trimIndent()
        )
        if (mode == -104) fragment.define(onResume, emptyList(), "V", """
            invoke-super {p0}, ${base.type}->$onResume()V
            invoke-static {p0}, $webUi->refreshNative(Ljava/lang/Object;)V
            return-void
        """.trimIndent())
        // Back from picking a font, its name is asked.
        if (mode == -108) fragment.define(onResume, emptyList(), "V", """
            invoke-super {p0}, ${base.type}->$onResume()V
            invoke-static {p0}, $FONTS_UI->resumed(Ljava/lang/Object;)V
            return-void
        """.trimIndent())
        if (mode == -102) fragment.define(
            viewCreated.name,
            listOf("Landroid/view/View;", "Landroid/os/Bundle;"), "V", """
                    invoke-super {p0, p1, p2}, ${base.type}->${viewCreated.name}(Landroid/view/View;Landroid/os/Bundle;)V
                    invoke-static {p1}, $SPOOF_CLIENT_UI->attachSaveButton(Landroid/view/View;)V
                    return-void
                """.trimIndent()
        )
    }

    val twoState = classDefBy("Landroidx/preference/TwoStatePreference;")
    // setChecked: the (Z)V method that persists the new state through Preference.
    val setChecked = twoState.methods.single {
        it.parameterTypes == listOf("Z") && it.returnType == "V" && it.references().any { ref ->
            ref.definingClass == PREFERENCE && ref.parameterTypes == listOf("Z") && ref.returnType == "Z"
        }
    }
    mutableClassDefBy(webUi).define("refreshNative", listOf("Ljava/lang/Object;"), "V", """
        check-cast p0, ${base.type}
        const-string v0, "morphe_web_status"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-static {}, $webUi->status()Ljava/lang/String;
        move-result-object v2
        invoke-virtual {v1, v2}, $summarySetter
        new-instance v3, ${webListener.type}
        invoke-direct {v3}, ${webListener.type}-><init>()V
        const-string v0, "morphe_web_sign_in"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-virtual {v1, v3}, $listenerSetter
        const-string v0, "morphe_web_clear"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-virtual {v1, v3}, $listenerSetter
        const-string v0, "morphe_web_auto"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-virtual {v1, v3}, $listenerSetter
        invoke-static {p0}, $webUi->remember(Ljava/lang/Object;)V
        invoke-static {}, $webUi->autoStatus()Ljava/lang/String;
        move-result-object v2
        invoke-virtual {v1, v2}, $summarySetter
        check-cast v1, ${twoState.type}
        invoke-static {}, $webUi->autoEnabled()Z
        move-result v2
        invoke-virtual {v1, v2}, ${twoState.type}->${setChecked.name}(Z)V
        const-string v0, "morphe_web_credentials"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-virtual {v1, v3}, $listenerSetter
        invoke-static {}, $webUi->credentialsStatus()Ljava/lang/String;
        move-result-object v2
        invoke-virtual {v1, v2}, $summarySetter
        const-string v0, "morphe_web_forget"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-virtual {v1, v3}, $listenerSetter
        const-string v0, "morphe_web_test"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-virtual {v1, v3}, $listenerSetter
        return-void
    """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

    mutableClassDefBy(DIAGNOSTICS_UI).define("refreshNative", listOf("Ljava/lang/Object;"), "V", """
        check-cast p0, ${base.type}
        invoke-static {p0}, $DIAGNOSTICS_UI->remember(Ljava/lang/Object;)V
        new-instance v3, ${diagnosticsListener.type}
        invoke-direct {v3}, ${diagnosticsListener.type}-><init>()V
        const-string v0, "morphe_diagnostics_capture"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-virtual {v1, v3}, $listenerSetter
        const-string v0, "morphe_diagnostics_share"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-virtual {v1, v3}, $listenerSetter
        invoke-static {}, $DIAGNOSTICS_UI->reportStatus()Ljava/lang/String;
        move-result-object v2
        invoke-virtual {v1, v2}, $summarySetter
        const-string v0, "morphe_diagnostics_clear"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-virtual {v1, v3}, $listenerSetter
        const-string v0, "morphe_diagnostics_enabled"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-virtual {v1, v3}, $listenerSetter
        const-string v0, "morphe_diagnostics_trace"
        invoke-virtual {p0, v0}, $find
        move-result-object v1
        invoke-virtual {v1, v3}, $listenerSetter
        return-void
    """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

    mutableClassDefBy(TRANSLATION_UI).define("refreshNative", listOf("Ljava/lang/Object;"), "V", buildString {
        appendLine("check-cast p0, ${base.type}")
        appendLine("invoke-static {p0}, $TRANSLATION_UI->remember(Ljava/lang/Object;)V")
        appendLine("new-instance v3, ${translationListener.type}")
        appendLine("invoke-direct {v3}, ${translationListener.type}-><init>()V")
        listOf("morphe_translate_skip", "morphe_translate_models", "morphe_translate_cache").forEach { key ->
            appendLine("const-string v0, \"$key\"")
            appendLine("invoke-virtual {p0, v0}, $find")
            appendLine("move-result-object v1")
            appendLine("invoke-virtual {v1, v3}, $listenerSetter")
            appendLine("invoke-static {v0}, $TRANSLATION_UI->status(Ljava/lang/String;)Ljava/lang/String;")
            appendLine("move-result-object v2")
            appendLine("invoke-virtual {v1, v2}, $summarySetter")
        }
        appendLine("return-void")
    }, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

    mutableClassDefBy(FONTS_UI).define("refreshNative", listOf("Ljava/lang/Object;"), "V", buildString {
        appendLine("check-cast p0, ${base.type}")
        appendLine("invoke-static {p0}, $FONTS_UI->remember(Ljava/lang/Object;)V")
        appendLine("new-instance v3, ${fontsListener.type}")
        appendLine("invoke-direct {v3}, ${fontsListener.type}-><init>()V")
        listOf("morphe_fonts_add", "morphe_fonts_manage").forEach { key ->
            appendLine("const-string v0, \"$key\"")
            appendLine("invoke-virtual {p0, v0}, $find")
            appendLine("move-result-object v1")
            appendLine("invoke-virtual {v1, v3}, $listenerSetter")
            appendLine("invoke-static {v0}, $FONTS_UI->status(Ljava/lang/String;)Ljava/lang/String;")
            appendLine("move-result-object v2")
            appendLine("invoke-virtual {v1, v2}, $summarySetter")
        }
        appendLine("return-void")
    }, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

    val spoofUi = mutableClassDefBy(SPOOF_CLIENT_UI)
    val keys = listOf("morphe_client_id", "morphe_user_agent", "morphe_redirect_uri")
    spoofUi.define("refreshNative", listOf("Ljava/lang/Object;"), "V", buildString {
        appendLine("check-cast p0, ${base.type}")
        appendLine("new-instance v3, ${listener.type}")
        appendLine("invoke-direct {v3}, ${listener.type}-><init>()V")
        keys.forEachIndexed { index, key ->
            appendLine("const-string v0, \"$key\"")
            appendLine("invoke-virtual {p0, v0}, $find")
            appendLine("move-result-object v1")
            appendLine("invoke-virtual {v1, v3}, $listenerSetter")
            appendLine("const/4 v0, $index")
            appendLine("invoke-static {v0}, $OAUTH_CLIENT_SETTINGS->summary(I)Ljava/lang/String;")
            appendLine("move-result-object v2")
            appendLine("invoke-virtual {v1, v2}, $summarySetter")
        }
        appendLine("return-void")
    }, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

    installMediaCache()
    installSpoofDialogs()
    installDialogBridge(base.type)
    installWrapper()
}

/** Reuses Sync's cache worker and Glide-clear method rather than duplicating their behavior. */
private fun installMediaCache() {
    val images = mutableClassDefBy { candidate ->
        candidate.sourceFile == "PreferencesImagesFragment.java" && candidate.methods.any {
            it.strings().contains("cache_manual")
        }
    }
    val imageInstructions = images.methods.single { it.strings().contains("cache_manual") }
        .implementation!!.instructions.toList()
    val cacheKeyIndex = imageInstructions.indexOfFirst {
        it.getReference<StringReference>()?.string == "cache_manual"
    }
    check(cacheKeyIndex >= 0)
    val nativeListener = classDefBy(imageInstructions.drop(cacheKeyIndex + 1)
        .mapNotNull { it.getReference<MethodReference>() }
        .first { ref -> ref.name == "<init>" && ref.parameterTypes == listOf(images.type) }
        .definingClass)
    val worker = classDefBy { candidate ->
        candidate.sourceFile == "PreferencesImagesFragment.java" && candidate.superclass == "Ljava/lang/Thread;" &&
            candidate.methods.any { method ->
                method.name == "run" && method.references().any { it.definingClass == "Lokhttp3/Cache;" && it.name == "evictAll" }
            }
    }
    val run = worker.methods.single { it.name == "run" }
    check(run.implementation!!.instructions.none { it.getReference<FieldReference>()?.definingClass == worker.type })
    val workerConstructor = worker.methods.single {
        it.name == "<init>" && it.parameterTypes == listOf(nativeListener.type)
    }
    val glideHelper = classDefBy { candidate ->
        candidate.sourceFile == "GlideHelper.java" && candidate.methods.any {
            it.parameterTypes.isEmpty() && it.returnType == "V" &&
                it.accessFlags and AccessFlags.STATIC.value != 0
        }
    }
    val glideClear = nativeListener.methods.single {
        it.parameterTypes == listOf(PREFERENCE) && it.returnType == "Z"
    }.references().single {
        it.definingClass == glideHelper.type && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
    images.define("morpheClearMediaCache", emptyList(), "V", """
        new-instance v0, ${worker.type}
        const/4 v1, 0x0
        invoke-direct {v0, v1}, $workerConstructor
        invoke-virtual {v0}, Ljava/lang/Thread;->start()V
        invoke-static {}, $glideClear
        return-void
    """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
    mutableClassDefBy(MORPHE_SETTINGS).define("clearNativeMediaCache", emptyList(), "V", """
        invoke-static {}, ${images.type}->morpheClearMediaCache()V
        return-void
    """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
}

/** Adapts Sync's native input dialog for the three client fields. */
private fun installSpoofDialogs() {
    val input = classDefBy(INPUT)
    val inputCreate =
        input.methods.single { it.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;") }
    val prefill = input.methods.single {
        it.parameterTypes == listOf("Ljava/lang/String;") && it.references()
            .any { ref -> ref.name == "setText" }
    }
    val submitted = input.methods.single {
        it.parameterTypes == listOf("Ljava/lang/String;") && it.strings().contains("TODO")
    }
    val dismiss = input.methods.flatMap {
        it.implementation?.instructions?.mapNotNull { instruction -> instruction.getReference<MethodReference>() }
            ?.toList().orEmpty()
    }
        .first { it.definingClass == "Lcom/google/android/material/bottomsheet/BottomSheetDialogFragment;" && it.parameterTypes.isEmpty() && it.returnType == "V" }
    val inputInterface = classDefBy(input.interfaces.single())
    val interfaceCalls = inputCreate.references().filter { it.definingClass == inputInterface.type }
    val buttonName = interfaceCalls.last().name
    val hintName = interfaceCalls.single { it.name != "getTitle" && it.name != buttonName }.name
    listOf("ClientIdDialog", "UserAgentDialog", "RedirectUriDialog").forEachIndexed { field, name ->
        val dialog = mutableClassDefBy(SPOOF_CLIENT_UI.replace(";", "\$$name;"))
        dialog.setSuperClass(INPUT)
        dialog.constructor(INPUT)
        listOf("getTitle", hintName).forEach { titleName ->
            dialog.define(
                titleName, emptyList(), "Ljava/lang/String;",
                """
                    const/4 v0, $field
                    invoke-static {v0}, $OAUTH_CLIENT_SETTINGS->title(I)Ljava/lang/String;
                    move-result-object v0
                    return-object v0
                """.trimIndent()
            )
        }
        dialog.define(
            buttonName,
            emptyList(),
            "Ljava/lang/String;",
            """
                const-string v0, "Set"
                return-object v0
            """.trimIndent()
        )
        dialog.define(
            inputCreate.name, inputCreate.parameterTypes.map { it.toString() }, "V", """
                invoke-super {p0, p1, p2}, $inputCreate
                const/4 v0, $field
                invoke-static {v0}, $OAUTH_CLIENT_SETTINGS->draft(I)Ljava/lang/String;
                move-result-object v0
                invoke-virtual {p0, v0}, $prefill
                return-void
            """.trimIndent()
        )
        dialog.define(
            submitted.name, listOf("Ljava/lang/String;"), "V", """
                const/4 v0, $field
                invoke-static {v0, p1}, $SPOOF_CLIENT_UI->saveDraft(ILjava/lang/String;)V
                invoke-virtual {p0}, $dismiss
                return-void
            """.trimIndent()
        )
    }

    // A font's name, asked in the same sheet.
    val label = mutableClassDefBy(FONTS_UI.replace(";", "\$LabelDialog;"))
    label.setSuperClass(INPUT)
    label.constructor(INPUT)
    listOf("getTitle" to "labelTitle", hintName to "labelTitle", buttonName to "labelButton").forEach { (name, source) ->
        label.define(name, emptyList(), "Ljava/lang/String;", """
            invoke-static {}, $FONTS_UI->$source()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """.trimIndent())
    }
    label.define(inputCreate.name, inputCreate.parameterTypes.map { it.toString() }, "V", """
        invoke-super {p0, p1, p2}, $inputCreate
        invoke-static {}, $FONTS_UI->labelDraft()Ljava/lang/String;
        move-result-object v0
        invoke-virtual {p0, v0}, $prefill
        return-void
    """.trimIndent())
    label.define(submitted.name, listOf("Ljava/lang/String;"), "V", """
        invoke-static {p1}, $FONTS_UI->labelSubmitted(Ljava/lang/String;)V
        invoke-virtual {p0}, $dismiss
        return-void
    """.trimIndent())
    label.define("onDismiss", listOf("Landroid/content/DialogInterface;"), "V", """
        invoke-super {p0, p1}, $INPUT->onDismiss(Landroid/content/DialogInterface;)V
        invoke-static {}, $FONTS_UI->labelCancelled()V
        return-void
    """.trimIndent())
}

/** [baseType] is the native preference fragment superclass resolved from Sync's root screen. */
private fun installDialogBridge(baseType: String) {
    val base = classDefBy(baseType)
    val bridge = mutableClassDefBy(SETTINGS_UI_BRIDGE)
    val showDialog = base.methods.single {
        it.parameterTypes == listOf(PREFERENCE) && it.references()
            .any { ref -> ref.returnType == "Landroidx/fragment/app/FragmentManager;" }
    }
    val manager = showDialog.references().single { it.returnType == "Landroidx/fragment/app/FragmentManager;" }
    val show = showDialog.references()
        .single { it.parameterTypes == listOf("Landroidx/fragment/app/FragmentManager;", "Ljava/lang/String;") }
    bridge.define(
        "showNative", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"), "V", """
            check-cast p0, $FRAGMENT
            check-cast p1, ${show.definingClass}
            invoke-virtual {p0}, $manager
            move-result-object v0
            const-string v1, "morphe.settings.dialog"
            invoke-virtual {p1, v0, v1}, $show
            return-void
        """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
    )
}

/** Routes only Morphe screen IDs through the native preference wrapper. */
private fun installWrapper() {
    val wrapper = mutableClassDefBy { candidate ->
        candidate.sourceFile == "PreferenceWrapperFragment.java" && candidate.methods.any {
            it.parameterTypes == listOf("I") && it.returnType == FRAGMENT
        }
    }
    val factory = wrapper.methods.single { it.parameterTypes == listOf("I") && it.returnType == FRAGMENT }
    factory.addInstructions(0, "nop")
    factory.addInstructions(
        0, """
            invoke-static/range {p1 .. p1}, $MORPHE_SETTINGS->createNative(I)Ljava/lang/Object;
            move-result-object t0
            if-eqz t0, :morphe_factory_original
            check-cast t0, $FRAGMENT
            return-object t0
        """.trimIndent(), ExternalLabel("morphe_factory_original", factory.getInstruction(0))
    )
    val title = wrapper.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" && it.strings()
            .contains("Unsupported preference fragment.")
    }
    val modeField = title.implementation!!.instructions.mapNotNull { it.getReference<FieldReference>() }
        .first { it.type == "I" }
    title.addInstructions(0, "nop")
    title.addInstructions(
        0, """
            iget t0, p0, $modeField
            invoke-static {t0}, $MORPHE_SETTINGS->screenTitle(I)Ljava/lang/String;
            move-result-object t0
            if-eqz t0, :morphe_title_original
            return-object t0
        """.trimIndent(), ExternalLabel("morphe_title_original", title.getInstruction(0))
    )
}

internal fun installMorpheBackupAndReset() {
    val backup = classDefBy { candidate ->
        candidate.sourceFile == "PreferencesBackupFragment.java" &&
            candidate.methods.any { it.strings().contains("sync_backup_") }
    }
    val backupClass = mutableClassDefBy(backup.type)
    val filter = backupClass.methods.single {
        it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType == "Z"
    }
    filter.addInstructions(0, """
        invoke-static {p0}, $OAUTH_CLIENT_SETTINGS->isStoredKey(Ljava/lang/String;)Z
        move-result t0
        if-eqz t0, :native_backup_filter
        const/4 t0, 0x1
        return t0
    """.trimIndent(), ExternalLabel("native_backup_filter", filter.getInstruction(0)))
    val export = backupClass.methods.single { it.strings().contains("sync_backup_") }
    val serialize = export.implementation!!.instructions.indexOfFirst {
        it.getReference<MethodReference>()?.let { ref ->
            ref.definingClass == "Lorg/json/JSONObject;" && ref.name == "toString" && ref.parameterTypes.isEmpty()
        } == true
    }
    check(serialize >= 0)
    export.addInstructions(serialize, "invoke-static {v0}, $OAUTH_CLIENT_SETTINGS->addToBackup(Lorg/json/JSONObject;)V")

    val restore = mutableClassDefBy { candidate ->
        candidate.sourceFile == "PreferencesBackupFragment.java" && candidate.superclass == "Ljava/lang/Thread;" &&
            candidate.methods.any { method -> method.name == "run" && method.references().any {
                ref -> ref.definingClass == "Lorg/json/JSONObject;" && ref.name == "keys"
            } }
    }.methods.single { it.name == "run" }
    val parsed = restore.implementation!!.instructions.indexOfFirst {
        it.getReference<MethodReference>()?.let { ref ->
            ref.definingClass == "Lorg/json/JSONObject;" && ref.name == "<init>" &&
                ref.parameterTypes == listOf("Ljava/lang/String;")
        } == true
    }
    check(parsed >= 0)
    restore.addInstructions(parsed + 1, "invoke-static {v2}, $MORPHE_SETTINGS->prepareRestore(Lorg/json/JSONObject;)V")
    val restored = restore.implementation!!.instructions.indexOfFirst {
        it.getReference<MethodReference>()?.let { ref ->
            ref.definingClass == "Landroid/content/SharedPreferences\$Editor;" && ref.name == "apply"
        } == true
    }
    check(restored >= 0)
    restore.addInstructions(restored + 1, "invoke-static {v2}, $MORPHE_SETTINGS->restoreFromBackup(Lorg/json/JSONObject;)V")

    val reset = mutableClassDefBy { candidate ->
        candidate.sourceFile == "ResetSettingsAlertDialogBottomSheet.java" && candidate.methods.any { method ->
            method.name == "f" && method.references().any { ref ->
                ref.definingClass == "Landroid/content/SharedPreferences\$Editor;" && ref.name == "remove"
            }
        }
    }
    val keysField = reset.fields.single { it.type == "Ljava/util/ArrayList;" }
    val confirm = reset.methods.single { it.name == "f" && it.parameterTypes.isEmpty() }
    val applied = confirm.implementation!!.instructions.indexOfFirst {
        it.getReference<MethodReference>()?.let { ref ->
            ref.definingClass == "Landroid/content/SharedPreferences\$Editor;" && ref.name == "apply"
        } == true
    }
    check(applied >= 0)
    confirm.addInstructions(applied + 1, """
        iget-object t0, p0, ${reset.type}->${keysField.name}:${keysField.type}
        invoke-static {t0}, $MORPHE_SETTINGS->afterReset(Ljava/util/ArrayList;)V
    """.trimIndent())
}

/** Sync splits the deep link on dashes, so the negative modes of Morphe screens never parse. */
internal fun installSettingsDeepLinkFix() {
    fixSettingsLinkSplit(SettingsDeepLinkFingerprint.method)
    fixSettingsLinkSplit(SettingsShortcutClickFingerprint.method)
}

private fun fixSettingsLinkSplit(method: MutableMethod) {
    val instructions = method.implementation!!.instructions
    val error = instructions.indexOfFirst {
        it.getReference<StringReference>()?.string == "Error loading linked setting"
    }
    val scheme = instructions.indexOfFirst {
        it.getReference<StringReference>()?.string == "sync-settings://"
    }
    check(scheme in 0 until error) { "Missing deep-link parse block" }
    val splits = instructions.withIndex().filter { (index, instruction) ->
        index in (scheme + 1) until error && instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                instruction.getReference<MethodReference>()?.let {
                    it.definingClass == "Ljava/lang/String;" && it.name == "split" } == true
    }
    check(splits.size == 2) { "Unexpected deep-link split count" }
    for ((index, instruction) in splits) {
        val receiver = (instruction as FiveRegisterInstruction).registerC
        method.replaceInstruction(index,
            "invoke-static {v$receiver}, $SETTINGS_UI_BRIDGE->linkParts(Ljava/lang/String;)[Ljava/lang/String;")
    }
}

private fun fadeDisabledSettings() {
    val binds = listOf("SyncCheckBoxPreference.java", "SyncPreference.java").map { file ->
        mutableClassDefBy { it.sourceFile == file }.methods.single {
            it.returnType == "V" && it.parameterTypes.singleOrNull()?.startsWith("Landroidx/preference/") == true
        }
    }
    val key = binds.first().references().first { it.definingClass == PREFERENCE && it.returnType == "Ljava/lang/String;" }
    val enabled = classDefBy(PREFERENCE).methods.single { method ->
        method.returnType == "Z" && method.parameterTypes.isEmpty() &&
            method.implementation?.instructions?.count { it.opcode == Opcode.IGET_BOOLEAN } == 3
    }
    val itemView = binds.first().implementation!!.instructions.firstNotNullOf { instruction ->
        instruction.getReference<FieldReference>()?.takeIf { it.name == "itemView" }
    }
    binds.forEach { bind ->
        val bound = bind.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
        bind.addInstructions(
            bound + 1,
            """
            iget-object t0, p1, $itemView
            invoke-virtual { p0 }, $key
            move-result-object t1
            invoke-virtual { p0 }, $enabled
            move-result t2
            invoke-static { t0, t1, t2 }, $MORPHE_SETTINGS->showEnabled(Landroid/view/View;Ljava/lang/String;Z)V
            """,
        )
    }
}
