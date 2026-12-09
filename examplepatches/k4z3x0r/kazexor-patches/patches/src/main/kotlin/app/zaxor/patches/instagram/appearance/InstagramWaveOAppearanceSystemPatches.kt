// patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramWaveOAppearanceSystemPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 16 Wave O Appearance, Meta AI & System patches for Instagram X0R
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_AI
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_TRACKING
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_SYSTEM_INNOVATIONS_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramLifecycleHooked
import app.zaxor.patches.instagram.shared.ensureQuickPromotionFilterHook
import app.zaxor.patches.instagram.shared.ensureTabListHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.ensureWaveOBackPressHook
import app.zaxor.patches.instagram.shared.ensureWaveOUniversalMcHook
import app.zaxor.patches.instagram.shared.igAnswerFlagLoads
import app.zaxor.patches.instagram.shared.igFindFlagLoads
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igStripPermissions
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.io.File

// Verified Instagram 457.0.0.55.73 MobileConfig flags
private const val REEL_INSETS_FLAG = 0x8111e5001a649fL
private const val REEL_CROP_THRESHOLD_FLAG = 0x84138d000d04deL
private const val TAB_BAR_LAYOUT_FLAG = 0x208107ae001029f8L
private val SHARE_SHEET_GROUP_FLAGS = listOf(0x810f0c00005436L, 0x2081039400000e7eL)
private val META_AI_EXPANDED_FLAGS = listOf(
    0x81061f00111db1L,
    0x8103d200060febL,
    0x8103d0001b0fe1L,
    0x8115ab00017750L,
    0x81100c00115a67L,
)

private val UNUSED_PERMISSIONS_TO_STRIP = setOf(
    "android.permission.READ_CONTACTS",
    "android.permission.GET_ACCOUNTS",
    "android.permission.USE_CREDENTIALS",
    "android.permission.READ_PHONE_STATE",
    "android.permission.READ_PHONE_NUMBERS",
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.ACCESS_BACKGROUND_LOCATION",
    "android.permission.ACTIVITY_RECOGNITION",
    "android.permission.READ_CALENDAR",
    "android.permission.WRITE_CALENDAR",
    "android.permission.BODY_SENSORS",
    "android.permission.NFC",
    "android.permission.BLUETOOTH",
    "android.permission.BLUETOOTH_ADMIN",
    "android.permission.BLUETOOTH_SCAN",
    "com.google.android.gms.permission.AD_ID",
)

private val stripUnusedPermissionsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.igStripPermissions(UNUSED_PERMISSIONS_TO_STRIP)
        }
    }
}

private fun isElfBinary(file: File): Boolean {
    if (!file.isFile || file.length() < 4L) return false
    return try {
        val header = ByteArray(4)
        file.inputStream().use { it.read(header) }
        header[0] == 0x7F.toByte() &&
            header[1] == 'E'.code.toByte() &&
            header[2] == 'L'.code.toByte() &&
            header[3] == 'F'.code.toByte()
    } catch (_: Throwable) {
        false
    }
}

private val optionalArSlimmerRawPatch = rawResourcePatch {
    execute {
        val assetsDir = get("assets")
        if (assetsDir.isDirectory) {
            assetsDir.walkTopDown().filter { it.isFile }.forEach { f ->
                val rel = f.relativeTo(assetsDir).path.replace('\\', '/').lowercase()
                if (rel.contains("ar_effect") || rel.contains("arcore") || rel.contains("spark_ar_mask")) {
                    f.delete()
                }
            }
        }
        val libDir = get("lib")
        if (libDir.isDirectory) {
            libDir.walkTopDown().filter { it.isFile }.forEach { f ->
                val name = f.name.lowercase()
                if ((name.startsWith("libarcore_sdk_") || name.contains("arservices_optional")) &&
                    name.endsWith(".so") && isElfBinary(f)
                ) {
                    f.delete()
                }
            }
        }
    }
}

// ── 1. Full-Screen Edge-to-Edge Immersive Bars ───────────────────────────────

@Suppress("unused")
val fullScreenImmersiveBarsPatch = bytecodePatch(
    name = "Full-screen immersive bars & Reels fill",
    description = "Renders transparent edge-to-edge system bars and lets Reels extend smoothly behind status and gesture navigation bars. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val insetLoads = igFindFlagLoads("Full-screen immersive bars", REEL_INSETS_FLAG, setOf("Z"), strict = false)
        val cropLoads = igFindFlagLoads("Full-screen immersive bars", REEL_CROP_THRESHOLD_FLAG, setOf("D"), strict = false)
        val answers = insetLoads.map { it to "$WAVE_O_SYSTEM_INNOVATIONS_CLASS->reelInsetsFullScreenFlag(I)Z" } +
            cropLoads.map { it to "$WAVE_O_SYSTEM_INNOVATIONS_CLASS->reelCropThreshold(D)D" }
        if (answers.isNotEmpty()) igAnswerFlagLoads(answers)
        markInstagramFeatureApplied(InstagramFeatureId.FULL_SCREEN_IMMERSIVE_BARS)
    }
}

// ── 2. Bottom Tab Bar Layout Switcher ────────────────────────────────────────

@Suppress("unused")
val tabBarLayoutSwitcherPatch = bytecodePatch(
    name = "Bottom tab bar layout switcher",
    description = "Lets you switch between classic bottom tab bar order and the new Reels/DM-forward tab bar layout on demand. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTabListHook()
        val loads = igFindFlagLoads("Tab bar layout switcher", TAB_BAR_LAYOUT_FLAG, setOf("Z"), strict = false)
        if (loads.isNotEmpty()) {
            igAnswerFlagLoads(loads.map { it to "$WAVE_O_SYSTEM_INNOVATIONS_CLASS->tabBarLayoutFlag(I)Z" })
        }
        markInstagramFeatureApplied(InstagramFeatureId.TAB_BAR_LAYOUT_SWITCHER)
    }
}

// ── 3. Custom App Font Loader ────────────────────────────────────────────────

@Suppress("unused")
val customAppFontPatch = bytecodePatch(
    name = "Custom app font loader",
    description = "Loads a user-supplied .ttf/.otf typeface from local app storage to replace Instagram's default UI font safely without root. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        var hooked = 0
        classDefForEach { cd ->
            if (hooked >= 3 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            if (!cd.type.contains("typeface", ignoreCase = true) && !cd.type.contains("font", ignoreCase = true)) return@classDefForEach
            for (m in cd.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                val targets = code.indices.filter { i ->
                    i + 1 < code.size &&
                        code[i].opcode == Opcode.INVOKE_STATIC &&
                        code[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                        code[i].igMethodRef()?.let { r ->
                            r.definingClass == "Landroid/graphics/Typeface;" &&
                                r.name == "createFromAsset" &&
                                r.returnType == "Landroid/graphics/Typeface;"
                        } == true &&
                        (i + 2) !in m.igJumpTargets()
                }
                if (targets.isEmpty()) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == m.returnType &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                for (idx in targets.sortedDescending()) {
                    val reg = (code[idx + 1] as OneRegisterInstruction).registerA
                    mut.addInstructions(
                        idx + 2,
                        """
                            invoke-static/range { v$reg .. v$reg }, $WAVE_O_SYSTEM_INNOVATIONS_CLASS->resolveCustomAppTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                }
                hooked++
                break
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_APP_FONT)
    }
}

// ── 4. Custom Emoji Style ────────────────────────────────────────────────────

@Suppress("unused")
val customEmojiStylePatch = bytecodePatch(
    name = "Custom emoji font style",
    description = "Overrides Instagram's bundled emoji typeface with a custom local emoji .ttf font when placed in app storage. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        var hooked = 0
        classDefForEach { cd ->
            if (hooked >= 2 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Landroid/graphics/Typeface;") continue
                if (!m.igLoadsString("Emoji") && !m.igLoadsString("emoji_font")) continue
                val code = m.implementation!!.instructions.toList()
                val retIndices = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.reversed()
                if (retIndices.isNotEmpty()) {
                    val mut = mutableClassDefBy(cd.type).methods.single {
                        it.name == m.name && it.returnType == "Landroid/graphics/Typeface;" &&
                            it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                    }
                    for (retIdx in retIndices) {
                        val reg = (code[retIdx] as OneRegisterInstruction).registerA
                        mut.replaceInstruction(
                            retIdx,
                            "invoke-static/range { v$reg .. v$reg }, $WAVE_O_SYSTEM_INNOVATIONS_CLASS->resolveCustomEmojiTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;",
                        )
                        mut.addInstructions(
                            retIdx + 1,
                            """
                                move-result-object v$reg
                                return-object v$reg
                            """.trimIndent(),
                        )
                    }
                    hooked++
                    break
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_EMOJI_STYLE)
    }
}

// ── 5. Force Phone Layout on Tablets & Foldables ─────────────────────────────

@Suppress("unused")
val forcePhoneLayoutPatch = bytecodePatch(
    name = "Force phone layout on tablets & foldables",
    description = "Keeps Instagram's bottom tab bar and phone layout on foldables and tablets by neutralizing hinge-sensor and expanded-width layout checks. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        // 1) Verified 457 anchor: Context -> Boolean check loading "android.hardware.sensor.hinge_angle" calling PackageManager.hasSystemFeature
        var hingeOwnerType: String? = null
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z") continue
                if (m.parameterTypes.map(Any::toString) != listOf("Landroid/content/Context;")) continue
                if (!m.igLoadsString("android.hardware.sensor.hinge_angle")) continue
                val code = m.implementation!!.instructions.toList()
                val callIdx = code.indexOfFirst { ins ->
                    ins.igMethodRef()?.let { r ->
                        r.definingClass == "Landroid/content/pm/PackageManager;" && r.name == "hasSystemFeature"
                    } == true
                }
                if (callIdx < 0 || callIdx + 1 >= code.size) continue
                if (code[callIdx + 1].opcode != Opcode.MOVE_RESULT || (callIdx + 2) in m.igJumpTargets()) continue
                val reg = (code[callIdx + 1] as OneRegisterInstruction).registerA
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "Z" &&
                        it.parameterTypes.map(Any::toString) == listOf("Landroid/content/Context;")
                }
                mut.addInstructions(
                    callIdx + 2,
                    """
                        invoke-static/range { v$reg .. v$reg }, $WAVE_O_SYSTEM_INNOVATIONS_CLASS->filterHingeSensor(Z)Z
                        move-result v$reg
                    """.trimIndent(),
                )
                hingeOwnerType = cd.type
                return@classDefForEach
            }
        }
        // 2) HushGram zero-Redex window width-class enum factory (COMPACT/MEDIUM/EXPANDED + 600/840 dp)
        //    plus big-screen helper width-check copy so side rail & feed header both stay in phone layout.
        val widthSorters = mutableListOf<Pair<String, String>>()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            if (cd.superclass != "Ljava/lang/Enum;") return@classDefForEach
            val hasNames = cd.methods.any { m ->
                m.name == "<clinit>" && m.igLoadsString("COMPACT") && m.igLoadsString("MEDIUM") && m.igLoadsString("EXPANDED")
            }
            if (!hasNames) return@classDefForEach
            for (m in cd.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != cd.type) continue
                if (m.parameterTypes.map(Any::toString) != listOf("I") || m.implementation == null) continue
                val lits = m.implementation!!.instructions.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
                if (600 in lits && 840 in lits && 0 !in m.igJumpTargets()) {
                    widthSorters += cd.type to m.name
                }
            }
        }
        for ((type, name) in widthSorters) {
            val mut = mutableClassDefBy(type).methods.single {
                it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == type && it.parameterTypes.map(Any::toString) == listOf("I")
            }
            mut.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $WAVE_O_SYSTEM_INNOVATIONS_CLASS->filterPhoneWidthDp(I)I
                    move-result p0
                """.trimIndent(),
            )
        }
        hingeOwnerType?.let { owner ->
            mutableClassDefByOrNull(owner)?.methods?.filter { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "Z" &&
                    m.parameterTypes.map(Any::toString) == listOf("I") && m.implementation != null &&
                    0 !in m.igJumpTargets() &&
                    run {
                        val lits = m.implementation!!.instructions.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
                        600 in lits && 840 in lits
                    }
            }?.forEach { m ->
                m.addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $WAVE_O_SYSTEM_INNOVATIONS_CLASS->filterPhoneWidthDp(I)I
                        move-result p0
                    """.trimIndent(),
                )
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.FORCE_PHONE_LAYOUT)
    }
}

// ── 6. Hide Cluttered Instagram Settings Rows ────────────────────────────────

@Suppress("unused")
val hideInstagramSettingsRowsPatch = bytecodePatch(
    name = "Hide cluttered Instagram settings rows",
    description = "Selectively hides unwanted native rows inside Instagram's own Settings menu (e.g., Accounts Center promos, Meta Verified upsells). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_INSTAGRAM_SETTINGS_ROWS)
    }
}

// ── 7. Hide Share Sheet Groups & Clutter ─────────────────────────────────────

@Suppress("unused")
val hideShareSheetGroupsAndClutterPatch = bytecodePatch(
    name = "Hide Share sheet groups & clutter",
    description = "Removes suggested group chats, broadcast channels, and redundant search clutter inside the Share bottom sheet. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val loads = SHARE_SHEET_GROUP_FLAGS.flatMap { flag ->
            igFindFlagLoads("Hide Share sheet groups", flag, setOf("Z"), strict = false)
        }
        if (loads.isNotEmpty()) {
            igAnswerFlagLoads(loads.map { it to "$WAVE_O_SYSTEM_INNOVATIONS_CLASS->hideShareSheetGroupFlag(I)Z" })
        }
        // Also gate GroupSendButton visibility helpers on the share sheet composer (zero-Redex kept class name)
        mutableClassDefByOrNull("Lcom/instagram/direct/fragment/sharesheet/groupsendbutton/shared/GroupSendButton;")?.methods?.forEach { m ->
            if (m.name != "<init>" && m.name != "<clinit>" && m.returnType == "V" &&
                m.parameterTypes.isEmpty() && m.implementation != null && m.igLocalCount() >= 1 && 0 !in m.igJumpTargets()
            ) {
                val first = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $WAVE_O_SYSTEM_INNOVATIONS_CLASS->shouldHideShareSheetGroupButton()Z
                        move-result v0
                        if-eqz v0, :waveo_gsb_orig
                        return-void
                    """.trimIndent(),
                    ExternalLabel("waveo_gsb_orig", first),
                )
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_SHARE_SHEET_GROUPS_AND_CLUTTER)
    }
}

// ── 8. Clean Back-Exit When Home Tab Is Hidden ───────────────────────────────

@Suppress("unused")
val hiddenHomeBackExitPatch = bytecodePatch(
    name = "Clean Back-exit when Home tab is hidden",
    description = "Fixes the stuck Back-button loop when the Home tab is hidden so pressing Back on your starting tab cleanly exits the app. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTabListHook()
        ensureWaveOBackPressHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDDEN_HOME_BACK_EXIT)
    }
}

// ── 9. Stop OS Background Wakeups (JobScheduler / Alarms) ────────────────────

@Suppress("unused")
val stopOsBackgroundWakeupsPatch = bytecodePatch(
    name = "Stop OS background JobScheduler wakeups",
    description = "Blocks Instagram's periodic JobScheduler and background prefetch wakeups while keeping live Direct Message push delivery working. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        // Also gate periodic prefetch scheduler methods loading "IgBackgroundPrefetch"
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "V" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (!m.igLoadsString("IgBackgroundPrefetch") && !m.igLoadsString("background_prefetch_job")) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        const-string v0, "job_prefetch"
                        invoke-static { v0 }, $WAVE_O_SYSTEM_INNOVATIONS_CLASS->shouldBlockOsBackgroundWakeup(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :waveo_bg_allow
                        return-void
                    """.trimIndent(),
                    ExternalLabel("waveo_bg_allow", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.STOP_OS_BACKGROUND_WAKEUPS)
    }
}

// ── 10. Auto-Prune Media Cache by Age & Cap ──────────────────────────────────

@Suppress("unused")
val autoPruneMediaCachePatch = bytecodePatch(
    name = "Auto-prune media cache on startup",
    description = "Automatically trims Instagram's runaway video/image disk cache in the background whenever it exceeds your configured MB limit. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.AUTO_PRUNE_MEDIA_CACHE)
    }
}

// ── 11. Spoof GPS Location for Stickers & Maps ───────────────────────────────

@Suppress("unused")
val spoofLocationPatch = bytecodePatch(
    name = "Spoof GPS location (stickers & nearby maps)",
    description = "Replaces Android Location.getLatitude/getLongitude reads inside Instagram with user-chosen coordinates for location stickers and nearby search. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        // Verified 457 anchor: intercept Location.getLatitude()D and Location.getLongitude()D call sites
        val locDesc = "Landroid/location/Location;"
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                val jumps = m.igJumpTargets()
                val edits = mutableListOf<Pair<Int, String>>()
                for (i in 0 until code.size - 1) {
                    val ins = code[i]
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = ins.igMethodRef() ?: continue
                    if (ref.definingClass != locDesc || ref.parameterTypes.isNotEmpty() || ref.returnType != "D") continue
                    if (code[i + 1].opcode != Opcode.MOVE_RESULT_WIDE) continue
                    if ((i + 2) in jumps) continue
                    val hook = when (ref.name) {
                        "getLatitude" -> "$WAVE_O_SYSTEM_INNOVATIONS_CLASS->spoofLatitude(D)D"
                        "getLongitude" -> "$WAVE_O_SYSTEM_INNOVATIONS_CLASS->spoofLongitude(D)D"
                        else -> null
                    } ?: continue
                    edits += i to hook
                }
                if (edits.isEmpty()) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == m.returnType &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                for ((idx, hook) in edits.sortedByDescending { it.first }) {
                    val reg = (code[idx + 1] as OneRegisterInstruction).registerA
                    mut.addInstructions(
                        idx + 2,
                        """
                            invoke-static/range { v$reg .. v${reg + 1} }, $hook
                            move-result-wide v$reg
                        """.trimIndent(),
                    )
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.SPOOF_LOCATION)
    }
}

// ── 12. Hide App Rating & Review Prompts ─────────────────────────────────────

@Suppress("unused")
val hideAppRatingPromptPatch = bytecodePatch(
    name = "Hide app rating & review prompts",
    description = "Suppresses in-app Play Store rating popups and 'Enjoying Instagram?' review nags across network and UI triggers. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureQuickPromotionFilterHook()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "V" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (!m.igLoadsString("appirater") && !m.igLoadsString("in_app_review_dialog")) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $WAVE_O_SYSTEM_INNOVATIONS_CLASS->shouldSuppressAppRatingPrompt()Z
                        move-result v0
                        if-eqz v0, :waveo_rate_allow
                        return-void
                    """.trimIndent(),
                    ExternalLabel("waveo_rate_allow", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_APP_RATING_PROMPT)
    }
}

// ── 13. Strip Unused Privacy-Invasive Manifest Permissions ───────────────────

@Suppress("unused")
val stripUnusedPermissionsPatch = bytecodePatch(
    name = "Strip unused manifest permissions",
    description = "Removes unnecessary contacts, phone state, calendar, NFC, background location, and Ad ID permissions from AndroidManifest.xml at patch time. [Patch-Time]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch, stripUnusedPermissionsManifestPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STRIP_UNUSED_PERMISSIONS)
    }
}

// ── 14. Optional AR Effects & ARCore APK Slimmer ─────────────────────────────

@Suppress("unused")
val optionalArSlimmerPatch = bytecodePatch(
    name = "Optional AR effects & ARCore APK slimmer",
    description = "Opt-in APK slimmer that strips optional ARCore face-tracking binaries and Spark AR mask bundles at patch time to shrink install size. [Patch-Time]",
    default = false,
) {
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch, optionalArSlimmerRawPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.OPTIONAL_AR_SLIMMER)
    }
}

// ── 15. Expanded Meta AI Surface Removal (All 457 Flags) ─────────────────────

@Suppress("unused")
val hideMetaAiExpandedPatch = bytecodePatch(
    name = "Expanded Meta AI removal (all surfaces)",
    description = "Disables every remaining Meta AI MobileConfig surface (Search bar, Explore AI, DM AI Agents, Imagine/Vibes, and AI Stickers) on Instagram 457. [Toggle in Settings: Restart]",
    default = true,
) {
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureQuickPromotionFilterHook()
        val loads = META_AI_EXPANDED_FLAGS.flatMap { flag ->
            igFindFlagLoads("Expanded Meta AI removal", flag, setOf("Z"), strict = false)
        }
        if (loads.isNotEmpty()) {
            igAnswerFlagLoads(loads.map { it to "$WAVE_O_SYSTEM_INNOVATIONS_CLASS->hideMetaAiExpandedFlag(I)Z" })
        }
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_META_AI_EXPANDED)
    }
}

// ── 16. Curated Universal MobileConfig Presets Engine ────────────────────────

@Suppress("unused")
val recommendedMcPresetsPatch = bytecodePatch(
    name = "Curated MobileConfig preset packs",
    description = "Hooks Instagram's Universal MobileConfig ID resolver to unlock curated performance, privacy, and clean-UI MobileConfig preset bundles safely. [Toggle in Settings: Restart]",
    default = false,
) {
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOUniversalMcHook()
        markInstagramFeatureApplied(InstagramFeatureId.RECOMMENDED_MC_PRESETS)
    }
}
