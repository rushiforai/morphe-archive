package io.github.ahmed_elbasyony123.patches.shared.settings.lock

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.xml.XmlElement
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.ahmed_elbasyony123.patches.shared.Constants.COMPATIBILITY_REDDIT
import io.github.ahmed_elbasyony123.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import io.github.ahmed_elbasyony123.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC

private const val ADD_ON_PREFERENCES_FILE_PATH = "morphe_addon_prefs.xml"
private const val LOCK_SCREEN_KEY = "morphe_settings_lock_screen"
private const val MORPHE_SETTINGS_SCREEN_KEY = "morphe_morphe_settings_screen"

private val RESOURCE_PREFERENCE_FILES = arrayOf(
    "res/xml/morphe_prefs.xml",
    "res/xml/morphe_prefs_icons.xml",
    "res/xml/morphe_prefs_icons_bold.xml"
)

@Suppress("unused")
val settingsLockPatch = patch(
    name = "Settings lock",
    description = "Adds optional PIN and countdown delay protection for Morphe settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)
    compatibleWith(COMPATIBILITY_REDDIT)

    extendWith("extensions/settings-lock.mpe")

    execute {
        val packageName = resourceXmlOrNull("AndroidManifest.xml")?.use {
            it.root.attribute("package")
        }
        if (packageName != COMPATIBILITY_REDDIT.packageName) {
            declareAddOnPreferences()
        }
    }

    finalize {
        val abstractPrefOnCreate = AbstractPreferenceFragmentOnCreateFingerprint.matchOrNull()
            ?: throw PatchException("Requires Morphe's 'Settings' patch to be enabled.")

        mergeResourceValues("settings-lock/values/strings.xml", "res/values/strings.xml")
        mergeResourceValues("settings-lock/values/arrays.xml", "res/values/arrays.xml")

        val redditMiscMatch = RedditMiscAddPreferencesFingerprint.matchOrNull()
        if (redditMiscMatch == null) {
            ensurePreferencesInjectedIntoXml()
        } else {
            val addonFile = resourceFile(ADD_ON_PREFERENCES_FILE_PATH)
            if (addonFile.exists()) {
                addonFile.delete()
            }
        }

        // Hook AbstractPreferenceFragment lifecycle and list click interception.
        abstractPrefOnCreate.method.addInstruction(
            0,
            "invoke-static {}, $HOOKS_CLASS->onFragmentCreate()V"
        )

        abstractPrefOnCreate.classDef.apply {
            val existingOnViewCreated = methods.firstOrNull {
                it.name == "onViewCreated" &&
                    it.parameters == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
            }
            if (existingOnViewCreated == null) {
                addMethod(
                    name = "onViewCreated",
                    accessFlags = listOf(AccessFlags.PUBLIC),
                    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
                    returnType = "V",
                    smali = """
                        invoke-super { p0, p1, p2 }, Landroid/preference/PreferenceFragment;->onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V
                        invoke-static { p0, p1 }, $HOOKS_CLASS->onFragmentViewCreated(Landroid/preference/PreferenceFragment;Landroid/view/View;)V
                        return-void
                    """
                )
            } else {
                val returnIndices = existingOnViewCreated.findOpcodeIndicesReversed(Opcode.RETURN_VOID)
                returnIndices.forEach { index ->
                    existingOnViewCreated.addInstruction(
                        index,
                        "invoke-static { p0, p1 }, $HOOKS_CLASS->onFragmentViewCreated(Landroid/preference/PreferenceFragment;Landroid/view/View;)V"
                    )
                }
            }
        }

        AbstractPreferenceFragmentOnCreateViewFingerprint.method.apply {
            findOpcodeIndicesReversed(Opcode.RETURN_OBJECT).forEach { index ->
                val listRegister = getInstruction<OneRegisterInstruction>(index).registerA
                addInstruction(
                    index,
                    "invoke-static { v$listRegister }, $HOOKS_CLASS->onFragmentCreateView(Landroid/view/View;)V"
                )
            }
        }

        AbstractPreferenceFragmentOnDestroyFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $HOOKS_CLASS->onFragmentDestroy(Landroid/preference/PreferenceFragment;)V"
        )

        AbstractPreferenceFragmentOnPreferenceTreeClickFingerprint.method.apply {
            findOpcodeIndicesReversed(Opcode.RETURN).forEach { index ->
                addInstruction(
                    index,
                    "invoke-static { p2 }, $HOOKS_CLASS->afterPreferenceTreeClick(Landroid/preference/Preference;)V"
                )
            }
        }

        AbstractPreferenceFragmentShowImportExportFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $HOOKS_CLASS->interceptImportExport($ABSTRACT_PREF_FRAGMENT_CLASS)Z
                move-result v0
                if-eqz v0, :proceed
                return-void
                :proceed
                nop
            """
        )

        AbstractPreferenceFragmentImportSettingsTextFingerprint.let { match ->
            val prepareIndex = match.instructionMatches.first().index
            // Insert right after move-result-object of prepareImportedSettings(String).
            match.method.addInstructions(
                prepareIndex + 2,
                """
                    invoke-static {}, $HOOKS_CLASS->canImportSettings()Z
                    move-result v0
                    if-nez v0, :can_import
                    return-void
                    :can_import
                    invoke-static { p1 }, $HOOKS_CLASS->sanitizeImportedLockSettings(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                """
            )
        }

        DebouncedListViewPerformItemClickFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p4 }, $HOOKS_CLASS->interceptListViewClick(Landroid/widget/ListView;Landroid/view/View;IJ)Z
                move-result v0
                if-eqz v0, :proceed
                const/4 v0, 0x1
                return v0
                :proceed
                nop
            """
        )

        DebouncedItemClickListenerOnItemClickFingerprint.let { match ->
            val listenerField = match.instructionMatches.first().fieldReference
            match.method.apply {
                val clickInvokeIndices = instructions
                    .mapIndexedNotNull { index, instruction ->
                        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        if (ref?.name == "onItemClick" &&
                            ref.definingClass == $$"Landroid/widget/AdapterView$OnItemClickListener;") {
                            index
                        } else {
                            null
                        }
                    }
                    .asReversed()

                clickInvokeIndices.forEach { invokeIndex ->
                    addInstruction(
                        invokeIndex + 1,
                        "invoke-static { p1, p3 }, $HOOKS_CLASS->afterAdapterItemClick(Landroid/widget/AdapterView;I)V"
                    )
                }

                addInstructions(
                    0,
                    """
                        iget-object v0, p0, $listenerField
                        move-object v1, p1
                        move-object v2, p2
                        move v3, p3
                        move-wide v4, p4
                        invoke-static/range { v0 .. v5 }, $HOOKS_CLASS->interceptSubScreenItemClick(Landroid/widget/AdapterView${'$'}OnItemClickListener;Landroid/widget/AdapterView;Landroid/view/View;IJ)Z
                        move-result v0
                        if-eqz v0, :proceed
                        return-void
                        :proceed
                        nop
                    """
                )
            }
        }

        // Hook search UI & SearchResultsAdapter.
        BaseSearchViewControllerOpenSearchFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->isFullSettingsBlocked()Z
                move-result v0
                if-eqz v0, :proceed
                return-void
                :proceed
                nop
            """
        )

        BaseSearchViewControllerShowLanguageDialogFingerprint.let { match ->
            val invokeIndex = match.instructionMatches.first().index
            val invoke = match.method.getInstruction<FiveRegisterInstruction>(invokeIndex)
            match.method.replaceInstruction(
                invokeIndex,
                "invoke-static { v${invoke.registerC}, v${invoke.registerD} }, $HOOKS_CLASS->performLanguageClick(Landroid/preference/Preference;Landroid/preference/PreferenceScreen;)V"
            )
        }

        SearchResultsAdapterSetupPreferenceViewFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p4, p5 }, $HOOKS_CLASS->wrapSearchClickAction(Landroid/view/View;Landroid/preference/Preference;Ljava/lang/Runnable;)Ljava/lang/Runnable;
                move-result-object p5
            """
        )

        SearchResultsAdapterNavigateToTargetScreenFingerprint.let { match ->
            val method = match.method
            val handleClickIndex = match.instructionMatches.first().index
            val handleClickInst = method.getInstruction<FiveRegisterInstruction>(handleClickIndex)
            val targetScreenReg = handleClickInst.registerD
            val rootScreenReg = method.getInstruction<OneRegisterInstruction>(method.instructions.lastIndex).registerA
            val branchBefore = method.getInstruction<TwoRegisterInstruction>(handleClickIndex - 1)
            val scratchReg = branchBefore.registerB

            method.addInstructions(
                handleClickIndex,
                """
                    invoke-static { v$targetScreenReg, v$rootScreenReg }, $HOOKS_CLASS->interceptSearchTargetScreen(Landroid/preference/PreferenceScreen;Landroid/preference/PreferenceScreen;)Z
                    move-result v$scratchReg
                    if-eqz v$scratchReg, :proceed
                    const/4 v$targetScreenReg, 0x0
                    return-object v$targetScreenReg
                    :proceed
                    nop
                """
            )
        }

        // Hook YouTube EXTRA_SCREEN_KEY deep-link handling if present.
        YouTubePreferenceFragmentInitializeFingerprint.matchOrNull()?.let { match ->
            val method = match.method
            val performClickIndex = match.instructionMatches.first().index
            val igetIndex = performClickIndex - 1
            val igetInst = method.getInstruction<TwoRegisterInstruction>(igetIndex)
            val performClickInst = method.getInstruction<FiveRegisterInstruction>(performClickIndex)
            val prefScreenField = (igetInst as ReferenceInstruction).reference
            val thisReg = igetInst.registerB
            val screenReg = performClickInst.registerC
            val scratchReg = method.getInstruction<OneRegisterInstruction>(igetIndex - 1).registerA

            if (igetInst.opcode != Opcode.IGET_OBJECT) {
                throw PatchException("Unexpected instruction before performClick in YouTubePreferenceFragment.initialize")
            }

            method.addInstructions(
                igetIndex,
                """
                    iget-object v$scratchReg, v$thisReg, $prefScreenField
                    invoke-static { v$thisReg, v$screenReg, v$scratchReg }, $HOOKS_CLASS->deferDeepLinkIfLocked(Landroid/preference/PreferenceFragment;Landroid/preference/PreferenceScreen;Landroid/preference/PreferenceScreen;)Z
                    move-result v$scratchReg
                    if-eqz v$scratchReg, :proceed
                    return-void
                    :proceed
                    nop
                """
            )
        }

        // Hook Reddit MiscellaneousPreferenceCategory if present.
        redditMiscMatch?.let { match ->
            val addPrefIndex = match.instructionMatches[1].index
            match.method.addInstruction(
                addPrefIndex + 1,
                "invoke-static { p0, p1 }, $HOOKS_CLASS->addRedditLockPreferences(Landroid/preference/PreferenceGroup;Landroid/content/Context;)V"
            )
        }
    }
}

private fun declareAddOnPreferences() {
    val stream = object {}.javaClass.classLoader
        .getResourceAsStream("settings-lock/$ADD_ON_PREFERENCES_FILE_PATH")
        ?: throw PatchException("Missing bundled resource: settings-lock/$ADD_ON_PREFERENCES_FILE_PATH")

    val existingFile = resourceFile(ADD_ON_PREFERENCES_FILE_PATH)
    if (existingFile.exists()) {
        readXml(stream).use { source ->
            resourceXml(ADD_ON_PREFERENCES_FILE_PATH).use { dest ->
                source.root.children.forEach { dest.root.appendCopy(it) }
            }
        }
    } else {
        existingFile.parentFile?.mkdirs()
        existingFile.writeText(stream.bufferedReader().use { it.readText() })
    }
}

private fun ensurePreferencesInjectedIntoXml() {
    var hasMergedRoot = false
    var alreadyPresent = false
    resourceXmlOrNull("res/xml/morphe_prefs.xml")?.use { xml ->
        val screens = xml.elements("PreferenceScreen").toList()
        if (screens.isNotEmpty()) {
            hasMergedRoot = true
            alreadyPresent = screens.first().findPreferenceByKey(LOCK_SCREEN_KEY) != null
        }
    }

    if (!hasMergedRoot) {
        // Official SettingsPatch.finalize() will run after ours and merge/delete morphe_addon_prefs.xml.
        return
    }

    if (!alreadyPresent) {
        val stream = object {}.javaClass.classLoader
            .getResourceAsStream("settings-lock/$ADD_ON_PREFERENCES_FILE_PATH")
            ?: throw PatchException("Missing bundled resource: settings-lock/$ADD_ON_PREFERENCES_FILE_PATH")

        readXml(stream).use { sourceXml ->
            val lockScreenElements = sourceXml.root.children.flatMap { it.children }
            RESOURCE_PREFERENCE_FILES.forEach { path ->
                resourceXmlOrNull(path)?.use { dest ->
                    val rootNode = dest.elements("PreferenceScreen").first()
                    val targetScreen = rootNode.findPreferenceByKey(MORPHE_SETTINGS_SCREEN_KEY) ?: rootNode
                    lockScreenElements.forEach { pref ->
                        targetScreen.appendCopy(pref)
                    }
                }
            }
        }
    }

    val addonFile = resourceFile(ADD_ON_PREFERENCES_FILE_PATH)
    if (addonFile.exists()) {
        addonFile.delete()
    }
}

private fun mergeResourceValues(bundledPath: String, targetPath: String) {
    val stream = object {}.javaClass.classLoader.getResourceAsStream(bundledPath)
        ?: throw PatchException("Missing bundled resource: $bundledPath")

    val targetXml = resourceXmlOrNull(targetPath)
        ?: throw PatchException("Target resource XML not found ($targetPath). Ensure Morphe's 'Settings' patch is enabled.")

    readXml(stream).use { source ->
        targetXml.use { dest ->
            val existingNames = dest.root.children
                .mapNotNull { it.attribute("name") }
                .toHashSet()
            source.root.children.forEach { child ->
                val name = child.attribute("name")
                if (name == null || existingNames.add(name)) {
                    dest.root.appendCopy(child)
                }
            }
        }
    }
}

private fun XmlElement.findPreferenceByKey(key: String): XmlElement? {
    children.forEach { element ->
        val elementKey = element.attribute("android:key").orEmpty()
        if (elementKey == key || elementKey.startsWith("${key}_sort_by")) {
            return element
        }
        element.findPreferenceByKey(key)?.let { return it }
    }
    return null
}

private fun MutableMethod.findOpcodeIndicesReversed(opcode: Opcode): List<Int> =
    instructions.mapIndexedNotNull { index: Int, instruction: Instruction ->
        if (instruction.opcode == opcode) index else null
    }.asReversed()
