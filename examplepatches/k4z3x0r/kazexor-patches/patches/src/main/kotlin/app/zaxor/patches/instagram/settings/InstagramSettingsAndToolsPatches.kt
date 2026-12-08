// patches/src/main/kotlin/app/zaxor/patches/instagram/settings/InstagramSettingsAndToolsPatches.kt
// Kotlin / Morphe Patcher 2.7 / Settings Hub + 4 Power Tool patches for Instagram X0R

package app.zaxor.patches.instagram.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.setup.restoreTrustPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.APPEARANCE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SETTINGS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.applyInstagramDefault
import app.zaxor.patches.instagram.shared.ensureInstagramLifecycleHooked
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igDirectStrings
import app.zaxor.patches.instagram.shared.igEl
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igManifestApplication
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igRegisterList
import app.zaxor.patches.instagram.shared.igWrittenRegs
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private val defaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "Türkçe" to "tr",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Instagram X0R in-app control hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

private val instagramSettingsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.igManifestApplication()
            val activities = application.getElementsByTagName("activity")
            val exists = (0 until activities.length).any {
                (activities.item(it) as? Element)?.getAttribute("android:name") == SETTINGS_ACTIVITY_NAME
            }
            if (!exists) {
                application.appendChild(
                    manifest.igEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "true",
                        "android:label" to "Instagram X0R",
                        "android:excludeFromRecents" to "true",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        children = listOf(
                            manifest.igEl(
                                "intent-filter",
                                children = listOf(
                                    manifest.igEl("action", "android:name" to "android.intent.action.VIEW"),
                                    manifest.igEl("category", "android:name" to "android.intent.category.DEFAULT"),
                                    manifest.igEl(
                                        "data",
                                        "android:scheme" to "zaxor-instagram",
                                        "android:host" to "settings",
                                    ),
                                ),
                            ),
                        ),
                    ),
                )
            }
        }
    }
}

// ── 8. Instagram X0R Settings Hub ────────────────────────────────────────────

@Suppress("unused")
val instagramSettingsMenuPatch = bytecodePatch(
    name = "Settings menu",
    description = "Adds the bilingual (Vietnamese/English) 'Instagram X0R' Obsidian Aurora Glass control hub with floating ⚙ X0R pill, in-app Settings banner, launcher shortcut, zaxor-instagram://settings deep link, diacritic-free search, 1-tap presets, Master Pause, CrashGuard safe mode, JSON backup/restore, and Licenses viewer.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETTINGS)
    dependsOn(restoreTrustPatch, instagramSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    defaultLanguageOption()

    execute {
        ensureInstagramLifecycleHooked()
        applyInstagramDefault("ig_language", defaultLanguageOption.value ?: "auto")

        // Home Logo Long-Press + Custom Home Header TextMark hooks on BOTH classic & merged headers
        val logoBarType = "Linstagram/features/feed/mainfeed/actionbar/MainFeedActionBar;"
        val logoTitleType = "Lcom/instagram/actionbar/ActionBarTitleViewSwitcher;"
        val longListenerType = "Landroid/view/View\$OnLongClickListener;"
        mutableClassDefByOrNull(logoBarType)?.let { barCls ->
            val sites = barCls.methods.flatMap { m ->
                val code = m.implementation?.instructions?.toList().orEmpty()
                code.indices.mapNotNull { at ->
                    val call = code[at]
                    if (call.opcode != Opcode.INVOKE_VIRTUAL && call.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@mapNotNull null
                    val ref = call.igMethodRef() ?: return@mapNotNull null
                    if (ref.name != "setOnLongClickListener" || ref.returnType != "V" ||
                        ref.parameterTypes.map(Any::toString) != listOf(longListenerType) ||
                        (!ref.definingClass.startsWith("Landroid/") && ref.definingClass != logoTitleType)
                    ) return@mapNotNull null
                    val recv = call.igArgRegs().firstOrNull() ?: return@mapNotNull null
                    val writer = code.subList(0, at).lastOrNull { recv in it.igWrittenRegs() } ?: return@mapNotNull null
                    val holdsTitle = when (writer.opcode) {
                        Opcode.IGET_OBJECT -> writer.igFieldRef()?.let { it.definingClass == logoBarType && it.type == logoTitleType } == true
                        Opcode.CHECK_CAST -> ((writer as? ReferenceInstruction)?.reference as? TypeReference)?.type == logoTitleType
                        else -> false
                    }
                    if (holdsTitle) m to at else null
                }
            }
            sites.singleOrNull()?.let { (m, at) ->
                val ins = m.instructions.toList()[at]
                val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                m.replaceInstruction(
                    at,
                    "invoke-static${if (isRange) "/range" else ""} { ${ins.igRegisterList()} }, $APPEARANCE_CLASS->setLogoLongClickListener(Landroid/view/View;$longListenerType)V",
                )
            }
        }

        val mergedBarType = "Lcom/instagram/homecoming/feeds/mergedfeed/actionbar/MergedFeedsActionBar;"
        val mergedLogoType = "Lcom/instagram/common/ui/base/IgSimpleImageView;"
        mutableClassDefByOrNull(mergedBarType)?.let { mergedCls ->
            val stores = mergedCls.methods.flatMap { m ->
                val code = m.implementation?.instructions?.toList().orEmpty()
                code.indices.mapNotNull { at ->
                    if (code[at].opcode == Opcode.IPUT_OBJECT &&
                        code[at].igFieldRef()?.let { it.definingClass == mergedBarType && it.type == mergedLogoType } == true
                    ) m to at else null
                }
            }
            stores.singleOrNull()?.let { (m, at) ->
                val logoReg = (m.instructions.toList()[at] as OneRegisterInstruction).registerA
                m.addInstruction(
                    at + 1,
                    "invoke-static/range { v$logoReg .. v$logoReg }, $APPEARANCE_CLASS->watchLogo(Landroid/view/View;)V",
                )
            }
        }
    }
}

// ── 9. Unlock Meta Developer Options ─────────────────────────────────────────

@Suppress("unused")
val unlockDeveloperOptionsPatch = bytecodePatch(
    name = "Unlock internal Developer Options",
    description = "Unlocks Instagram's hidden internal Developer Options and QuickExperiment flag inspector. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETTINGS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.UNLOCK_DEVELOPER_OPTIONS)

        // Verified IG 457 Developer Options gate: (UserSession)Z loading "isEnabled: isEmployee=" & " devPrefEnabled="
        val devGateFp = Fingerprint(
            returnType = "Z",
            parameters = listOf(USER_SESSION),
            strings = listOf("isEnabled: isEmployee=", " devPrefEnabled="),
        )
        devGateFp.methodOrNull?.apply {
            if (igLocalCount() >= 1) {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $MEDIA_CLASS->isDeveloperOptionsUnlocked()Z
                        move-result v0
                        if-eqz v0, :ig_orig_dev
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("ig_orig_dev", getInstruction(0)),
                )
            }
        }
    }
}

// ── 10. Runtime MobileConfig Override Engine ("__fbt_null__") ────────────────

@Suppress("unused")
val mobileConfigOverrideEnginePatch = bytecodePatch(
    name = "Runtime MobileConfig override engine",
    description = "Intercepts Instagram MobileConfig boolean, long, double, and string flag lookups using portable in-app JSON overrides (zero hardcoded 64-bit IDs). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETTINGS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MOBILECONFIG_OVERRIDE_ENGINE)

        var mcClass: com.android.tools.smali.dexlib2.iface.ClassDef? = null
        classDefForEach { cls ->
            if (mcClass != null) return@classDefForEach
            if (cls.methods.any { "__fbt_null__" in it.igDirectStrings() }) {
                mcClass = cls
            }
        }
        mcClass?.let { foundMc ->
            val mutCls = mutableClassDefBy(foundMc)
            for (m in mutCls.methods) {
                val params = m.parameterTypes.map(Any::toString)
                val longIdx = params.indexOf("J")
                if (longIdx < 0 || m.implementation == null) continue
                val longReg = m.igParamVReg(longIdx)
                val code = m.instructions.toList()
                val clobbered = code.any { ins ->
                    if (!ins.opcode.setsRegister() || ins !is OneRegisterInstruction) false
                    else {
                        val dst = ins.registerA
                        dst == longReg || dst == longReg + 1 || (ins.opcode.setsWideRegister() && dst + 1 == longReg)
                    }
                }
                if (clobbered) continue
                when (m.returnType) {
                    "Z" -> {
                        val rets = code.indices.filter { code[it].opcode == Opcode.RETURN }.reversed()
                        for (idx in rets) {
                            val r = (code[idx] as OneRegisterInstruction).registerA
                            if (longReg < 15 && r < 16) {
                                m.replaceInstruction(
                                    idx,
                                    "invoke-static { v$longReg, v${longReg + 1}, v$r }, $MEDIA_CLASS->overrideBoolean(JZ)Z",
                                )
                                m.addInstructions(idx + 1, "move-result v$r\nreturn v$r")
                            }
                        }
                    }
                    "Ljava/lang/String;" -> {
                        val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.reversed()
                        for (idx in rets) {
                            val r = (code[idx] as OneRegisterInstruction).registerA
                            if (longReg < 15 && r < 16 && r != longReg && r != longReg + 1) {
                                m.replaceInstruction(
                                    idx,
                                    "invoke-static { v$longReg, v${longReg + 1}, v$r }, $MEDIA_CLASS->overrideString(JLjava/lang/String;)Ljava/lang/String;",
                                )
                                m.addInstructions(idx + 1, "move-result-object v$r\nreturn-object v$r")
                            }
                        }
                    }
                    "J" -> {
                        val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_WIDE }.reversed()
                        for (idx in rets) {
                            val r = (code[idx] as OneRegisterInstruction).registerA
                            if (longReg < 15 && r < 15 && r != longReg && r != longReg + 1 && r + 1 != longReg) {
                                m.replaceInstruction(
                                    idx,
                                    "invoke-static { v$longReg, v${longReg + 1}, v$r, v${r + 1} }, $MEDIA_CLASS->overrideLong(JJ)J",
                                )
                                m.addInstructions(idx + 1, "move-result-wide v$r\nreturn-wide v$r")
                            }
                        }
                    }
                    "D" -> {
                        val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_WIDE }.reversed()
                        for (idx in rets) {
                            val r = (code[idx] as OneRegisterInstruction).registerA
                            if (longReg < 15 && r < 15 && r != longReg && r != longReg + 1 && r + 1 != longReg) {
                                m.replaceInstruction(
                                    idx,
                                    "invoke-static { v$longReg, v${longReg + 1}, v$r, v${r + 1} }, $MEDIA_CLASS->overrideDouble(JD)D",
                                )
                                m.addInstructions(idx + 1, "move-result-wide v$r\nreturn-wide v$r")
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── 11. In-App Media & ExoPlayer Cache Cleaner ───────────────────────────────

@Suppress("unused")
val clearMediaCacheToolPatch = bytecodePatch(
    name = "Media and ExoPlayer cache cleaner",
    description = "Measures and clears Instagram's temporary image and video caches right from Instagram X0R without touching login sessions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETTINGS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CLEAR_MEDIA_CACHE_TOOL)
    }
}

// ── 12. Offline Usage Insights & Session Stats ───────────────────────────────

@Suppress("unused")
val offlineUsageInsightsPatch = bytecodePatch(
    name = "Offline usage insights",
    description = "Tracks local session time and launch metrics completely on-device inside Instagram X0R with zero external telemetry. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETTINGS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.OFFLINE_USAGE_INSIGHTS)
    }
}
