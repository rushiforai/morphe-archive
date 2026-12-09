// patches/src/main/kotlin/app/zaxor/patches/brave/ui/BraveAdsAndUiPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Brave Ads, Clean UI & NTP patches (8 verified patches)
// Portions derived from heval99/Heval-Morphe-Patches, kveld9/kveld-morphe-patches, dh6k/morphe-patches & zimza1abim/kanye-morphe-patches (GPL-3.0).

package app.zaxor.patches.brave.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.zaxor.patches.shared.isParamIntact
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.brave.settings.braveSettingsMenuPatch
import app.zaxor.patches.brave.shared.BraveConstants.CATEGORY_UI
import app.zaxor.patches.brave.shared.BraveConstants.COMPATIBILITY_BRAVE_ALL
import app.zaxor.patches.brave.shared.BraveConstants.HOOKS_CLASS
import app.zaxor.patches.brave.shared.BraveFeatureId
import app.zaxor.patches.brave.shared.braveFieldRef
import app.zaxor.patches.brave.shared.braveLocalRegisterCount
import app.zaxor.patches.brave.shared.braveMethodRef
import app.zaxor.patches.brave.shared.hookBraveEarlyReturnBool
import app.zaxor.patches.brave.shared.hookBraveEarlyReturnNull
import app.zaxor.patches.brave.shared.markBraveFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil

private const val NTP_BG_BRIDGE = "Lorg/chromium/chrome/browser/ntp_background_images/NTPBackgroundImagesBridge;"
private const val WALLPAPER_CLASS = "Lorg/chromium/chrome/browser/ntp_background_images/model/Wallpaper;"
private const val PREF_SERVICE_CLASS = "Lorg/chromium/components/prefs/PrefService;"
private const val BRAVE_MAIN_PREFS_CLASS = "Lorg/chromium/chrome/browser/settings/BraveMainPreferencesBase;"
private const val NTP_TILES_LAYOUT = "Lorg/chromium/chrome/browser/suggestions/tile/MostVisitedTilesLayout;"
private const val ACCESSIBILITY_STATE = "Lorg/chromium/ui/accessibility/AccessibilityState;"

private val BLOAT_MENU_ID_NAMES = listOf(
    "brave_wallet_id",
    "brave_leo_id",
    "brave_rewards_id",
    "brave_news_id",
    "request_brave_vpn_check_id",
    "request_brave_vpn_id",
    "request_brave_vpn_row_menu_id",
    "request_vpn_location_id",
)

// 1. Disable Sponsored NTP Takeover Images & Brave Rewards Ads Popup
@Suppress("unused")
val braveDisableAdsPatch = patch(
    name = "Disable sponsored NTP & Rewards ads",
    description = "Live-toggleable blocking of sponsored new-tab takeover wallpapers and Brave Rewards signup ad popups (GPL-3.0 credit: heval99/Heval-Morphe-Patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_UI)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.DISABLE_ADS)
        var hooked = 0

        Fingerprint(
            definingClass = NTP_BG_BRIDGE,
            returnType = WALLPAPER_CLASS,
            parameters = listOf(
                "Ljava/lang/String;", "I", "I", "Ljava/lang/String;", "Ljava/lang/String;", "Z",
                "Ljava/lang/String;", "Ljava/lang/String;", "Z", "I",
            ),
        ).methodOrNull?.let { m ->
            hookBraveEarlyReturnNull(m, "isDisableAdsActive")
            hooked++
        }

        Fingerprint(
            definingClass = "Lorg/chromium/chrome/browser/dialogs/BraveAdsSignupDialog;",
            returnType = "Z",
            parameters = emptyList(),
            strings = listOf("should_show_onboarding_dialog_view_counter"),
        ).methodOrNull?.let { m ->
            hookBraveEarlyReturnBool(m, "isDisableAdsActive", false)
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Brave: Could not locate sponsored wallpaper or Rewards ads popup targets.")
        }
    }
}

// 2. Clean New Tab Page (PrefService.getBoolean live filter)
@Suppress("unused")
val braveCleanNewTabPagePatch = patch(
    name = "Clean New Tab Page",
    description = "Live-toggleable PrefService filter suppressing sponsored wallpapers, Brave Stats, sponsored tiles, and Brave News clutter on the New Tab Page (GPL-3.0 credit: kveld9/kveld-morphe-patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_UI)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.CLEAN_NEW_TAB)
        if (classDefByOrNull(PREF_SERVICE_CLASS) == null) {
            throw PatchException("Brave: $PREF_SERVICE_CLASS not found.")
        }
        val prefClass = mutableClassDefBy(PREF_SERVICE_CLASS)
        val candidates = prefClass.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                !method.name.startsWith("<") &&
                method.returnType == "Z" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        }

        val inspected = candidates.mapNotNull { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@mapNotNull null
            val jniInvokes = insns.filter { insn ->
                (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    insn.braveMethodRef()?.let { ref ->
                        ref.returnType == "Z" &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf("I", "J", "Ljava/lang/Object;")
                    } == true
            }
            if (jniInvokes.size != 1) return@mapNotNull null
            val invokeInst = jniInvokes.single()
            val firstArgReg = (invokeInst as? FiveRegisterInstruction)?.registerC
            val constInst = insns.takeWhile { it !== invokeInst }
                .filterIsInstance<NarrowLiteralInstruction>()
                .lastOrNull { firstArgReg == null || (it as? OneRegisterInstruction)?.registerA == firstArgReg }
                ?: return@mapNotNull null
            Triple(method, constInst.narrowLiteral, insns)
        }

        val (prefMethod, _, insns) = inspected.minByOrNull { it.second }
            ?: throw PatchException("Brave: Could not locate PrefService.getBoolean(String)Z JNI wrapper.")

        // Guard p1 against D8 register clobbering before invoking filterNtpPref at return sites.
        if (!prefMethod.isParamIntact(1)) {
            throw PatchException("Brave: PrefService.getBoolean(String)Z clobbers p1; cannot hook return site safely.")
        }
        val returns = insns.withIndex().filter { it.value.opcode == Opcode.RETURN }.mapNotNull { iv ->
            val reg = (iv.value as? OneRegisterInstruction)?.registerA ?: return@mapNotNull null
            iv.index to reg
        }
        returns.asReversed().forEach { (retIdx, reg) ->
            if (reg <= 15) {
                prefMethod.addInstructions(
                    retIdx,
                    """
                        invoke-static { p1, v$reg }, $HOOKS_CLASS->filterNtpPref(Ljava/lang/String;Z)Z
                        move-result v$reg
                    """.trimIndent(),
                )
            }
        }
    }
}

// 3. Turn Off Brave News (Policy Gate)
@Suppress("unused")
val braveTurnOffBraveNewsPatch = patch(
    name = "Turn off Brave News",
    description = "Live-toggleable Brave News policy disable removing the Brave News feed from New Tab, settings, and feed startup (GPL-3.0 credit: heval99/Heval-Morphe-Patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_UI)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.TURN_OFF_BRAVE_NEWS)
        val m = Fingerprint(
            returnType = "Z",
            parameters = listOf("Lorg/chromium/chrome/browser/profiles/Profile;"),
            strings = listOf("brave.news.disabled_by_policy"),
        ).methodOrNull ?: throw PatchException("Brave: brave.news.disabled_by_policy check method not found.")
        hookBraveEarlyReturnBool(m, "isTurnOffBraveNewsActive", true)
    }
}

// 4. Strip Menu & Settings Bloat (Wallet, Leo AI, Rewards, News, VPN — D8-Safe ThreadLocal Capture!)
@Suppress("unused")
val braveStripMenuBloatPatch = patch(
    name = "Strip menu & settings bloat",
    description = "Live-toggleable removal of Brave Wallet, Leo AI, Rewards, News, and VPN rows from the 3-dot page menu and Settings screen using D8-safe hooks (GPL-3.0 credit: heval99/Heval-Morphe-Patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_UI)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.STRIP_MENU_BLOAT)
        var hooked = 0

        // (a) 3-dot page menu builder
        val menuFp = Fingerprint(
            returnType = "L",
            parameters = emptyList(),
            filters = listOf(
                string("add_to_playlist_button"),
                string("customizable_brave_menu_item_id_"),
            ),
        )
        menuFp.matchOrNull()?.let { match ->
            val menu = match.method
            val remover = match.classDef.methods.filter {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.implementation != null &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(menu.returnType, "[I")
            }.singleOrNull()
            val ids = BLOAT_MENU_ID_NAMES.mapNotNull { runCatching { resourceId(ResourceType.ID, it).toInt() }.getOrNull() }
            if (remover != null && ids.isNotEmpty()) {
                val insns = menu.instructions.toList()
                val impl = menu.implementation!!
                val localCount = impl.registerCount - menu.parameterTypes.size - 1
                val returns = insns.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
                returns.asReversed().forEach { (idx, insn) ->
                    val model = (insn as OneRegisterInstruction).registerA
                    val scratch = (0..15).filter { it != model }.take(3)
                    if (model < 16 && scratch.size == 3 && scratch.all { it < localCount }) {
                        val (arr, size, value) = scratch
                        val fill = ids.mapIndexed { pos, id ->
                            """
                                const/16 v$size, $pos
                                const v$value, $id
                                aput v$value, v$arr, v$size
                            """.trimIndent()
                        }.joinToString("\n")
                        val retOrig = menu.getInstruction(idx)
                        menu.addInstructionsWithLabels(
                            idx,
                            """
                                invoke-static {}, $HOOKS_CLASS->isStripMenuBloatActive()Z
                                move-result v$size
                                if-eqz v$size, :brave_menu_keep
                                const/16 v$size, ${ids.size}
                                new-array v$arr, v$size, [I
                                $fill
                                invoke-static { v$model, v$arr }, ${ReferenceUtil.getReferenceString(remover)}
                            """.trimIndent(),
                            ExternalLabel("brave_menu_keep", retOrig),
                        )
                        hooked++
                    }
                }
            }
        }

        // (b) BraveMainPreferencesBase: D8-safe ThreadLocal entry capture + zero-p0 return-void hook!
        val prefsFp = Fingerprint(
            definingClass = BRAVE_MAIN_PREFS_CLASS,
            returnType = "V",
            parameters = emptyList(),
            filters = listOf(
                string("brave_vpn_callout"),
                string("features_section"),
            ),
        )
        prefsFp.matchOrNull()?.let { match ->
            val removerMethod = match.classDef.methods.singleOrNull { m ->
                val refs = m.implementation?.instructions?.mapNotNull { it.braveMethodRef() }.orEmpty()
                m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                    refs.any { it.definingClass == "Ljava/util/HashMap;" && it.name == "put" } &&
                    refs.any { it.returnType == "Landroidx/preference/PreferenceScreen;" }
            }
            if (removerMethod != null && match.method.braveLocalRegisterCount() >= 1) {
                val m = match.method
                val retIndices = m.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }
                    .map { it.index }
                val remName = removerMethod.name.replace("\\", "\\\\").replace("\"", "\\\"")
                retIndices.asReversed().forEach { retIdx ->
                    m.addInstructions(
                        retIdx,
                        """
                            const-string v0, "$remName"
                            invoke-static { v0 }, $HOOKS_CLASS->stripRememberedBloatPrefs(Ljava/lang/String;)V
                        """.trimIndent(),
                    )
                }
                m.addInstructions(
                    0,
                    "invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->rememberPrefsFragment(Ljava/lang/Object;)V",
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Brave: Could not locate menu or settings bloat removal targets.")
        }
    }
}

// 5. Block Popups & Rating Dialogs
@Suppress("unused")
val braveBlockPopupsRatingsPatch = patch(
    name = "Block popups & rating dialogs",
    description = "Live-toggleable suppression of Rate Brave surveys, ad-free callouts, and Open-in-Brave promotional dialogs (GPL-3.0 credit: kveld9/kveld-morphe-patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_UI)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.BLOCK_POPUPS_RATINGS)
        var hooked = 0

        Fingerprint(
            returnType = "Z",
            strings = listOf("brave_rate_dont_show_again", "qa_force_rate_dialog"),
        ).methodOrNull?.let { m ->
            hookBraveEarlyReturnBool(m, "isBlockPopupsActive", false)
            hooked++
        }

        Fingerprint(
            definingClass = "Lorg/chromium/chrome/browser/BraveDialogFragment;",
            returnType = "V",
            custom = { m, _ -> m.parameterTypes.size == 2 && m.parameterTypes[1].toString() == "Ljava/lang/String;" },
        ).methodOrNull?.let { m ->
            if (m.braveLocalRegisterCount() >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p2 .. p2 }, $HOOKS_CLASS->shouldDropPromoDialog(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :brave_dlg_show
                        return-void
                    """.trimIndent(),
                    ExternalLabel("brave_dlg_show", orig),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Brave: Could not locate rating/promo dialog targets.")
        }
    }
}

// 6. Skip Welcome & Onboarding Screens
@Suppress("unused")
val braveSkipFirstRunPatch = patch(
    name = "Skip welcome & onboarding screens",
    description = "Live-toggleable bypass of first-run welcome, search engine choice, and onboarding screens on fresh installs (GPL-3.0 credit: kveld9/kveld-morphe-patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_UI)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.SKIP_FIRST_RUN)
        val m = Fingerprint(
            returnType = "Z",
            parameters = emptyList(),
            strings = listOf("first_run_flow"),
        ).methodOrNull ?: throw PatchException("Brave: FirstRunStatus (first_run_flow) method not found.")
        hookBraveEarlyReturnBool(m, "isSkipFirstRunActive", true)
    }
}

// 7. Brave NTP Four-Column Tiles
@Suppress("unused")
val braveNtpFourColumnTilesPatch = patch(
    name = "Brave NTP four-column tiles",
    description = "Keeps pinned and most-visited New Tab tiles in a four-column downward grid even when a New Tab background image is enabled (GPL-3.0 credit: dh6k/morphe-patches).",
    default = false,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_UI)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.NTP_FOUR_COLUMN_TILES)
        val fp = Fingerprint(
            strings = listOf("brave.new_tab_page.show_background_image"),
            custom = { method, _ ->
                method.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.IPUT_BOOLEAN &&
                        insn.braveFieldRef()?.let { f -> f.definingClass == NTP_TILES_LAYOUT && f.type == "Z" } == true
                } == true
            },
        )
        val match = fp.matchOrNull()
            ?: throw PatchException("Brave: MostVisitedTilesLayout grid-mode writer not found.")
        val mutMethod = match.method
        val insns = mutMethod.instructions.toList()
        val writeIndices = insns.withIndex().filter { (_, insn) ->
            insn.opcode == Opcode.IPUT_BOOLEAN &&
                insn.braveFieldRef()?.let { f -> f.definingClass == NTP_TILES_LAYOUT && f.type == "Z" } == true
        }.map { it.index }
        if (writeIndices.size != 1) {
            throw PatchException("Brave: Expected 1 MostVisitedTilesLayout flag write, found ${writeIndices.size}.")
        }
        val writeIdx = writeIndices.single()
        var branchIdx = -1
        outer@ for (i in (writeIdx - 1) downTo maxOf(0, writeIdx - 32)) {
            if (insns[i].opcode != Opcode.MOVE_RESULT) continue
            for (next in (i + 1)..writeIdx) {
                val cand = insns[next]
                if (cand.opcode == Opcode.IF_NEZ && cand is OffsetInstruction && cand is OneRegisterInstruction && cand.codeOffset > 0) {
                    branchIdx = next
                    break@outer
                }
            }
        }
        if (branchIdx < 0) {
            throw PatchException("Brave: Could not locate NTP background-image grid skip branch.")
        }
        mutMethod.replaceInstruction(branchIdx, "nop")
    }
}

// 8. Auto-Hide Toolbar with Accessibility Services
@Suppress("unused")
val braveAutoHideToolbarA11yPatch = patch(
    name = "Auto-hide toolbar with accessibility",
    description = "Allows the address bar to auto-hide on scroll even when an Android accessibility service is active (GPL-3.0 credit: zimza1abim/kanye-morphe-patches).",
    default = false,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_UI)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.AUTO_HIDE_TOOLBAR_A11Y)
        val method = Fingerprint(
            returnType = "I",
            parameters = emptyList(),
            filters = listOf(string("Android.BrowserControls.LockedByTabState")),
        ).methodOrNull ?: throw PatchException("Brave: BrowserControls accessibility constraint method not found.")

        val insns = method.instructions.toList()
        val targets = insns.indices.filter { idx ->
            val ref = insns[idx].braveMethodRef()
            insns[idx].opcode == Opcode.INVOKE_STATIC && ref?.definingClass == ACCESSIBILITY_STATE &&
                ref.returnType == "Z" && ref.parameterTypes.isEmpty()
        }.mapNotNull { idx ->
            val next = insns.getOrNull(idx + 1)
            if (next?.opcode == Opcode.MOVE_RESULT) idx + 1 to (next as OneRegisterInstruction).registerA else null
        }
        if (targets.isEmpty() || targets.size > 2) {
            throw PatchException("Brave: Unexpected accessibility query count (${targets.size}) in BrowserControls.")
        }
        targets.forEach { (idx, reg) ->
            method.replaceInstruction(idx, if (reg < 16) "const/4 v$reg, 0x0" else "const/16 v$reg, 0x0")
        }
    }
}
