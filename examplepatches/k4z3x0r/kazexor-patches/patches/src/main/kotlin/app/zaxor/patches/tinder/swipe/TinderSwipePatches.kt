// patches/src/main/kotlin/app/zaxor/patches/tinder/swipe/TinderSwipePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 9 Swipe & Discovery patches (Zero hardcoded R8 names)
// Unlimited Rewind, Distance First, Block User Button & Version Badge inspired by WaggBR/Wagg13Patch_Morphe (GPL-3.0).

package app.zaxor.patches.tinder.swipe

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.tinder.settings.tinderSettingsMenuPatch
import app.zaxor.patches.tinder.shared.TinderConstants.BLOCK_BUTTON_CLASS
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_SWIPE
import app.zaxor.patches.tinder.shared.TinderConstants.COMPATIBILITY_TINDER
import app.zaxor.patches.tinder.shared.TinderConstants.DISTANCE_CLASS
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_FILE
import app.zaxor.patches.tinder.shared.TinderConstants.HOOKS_CLASS
import app.zaxor.patches.tinder.shared.TinderFeatureId
import app.zaxor.patches.tinder.shared.containsFieldRef
import app.zaxor.patches.tinder.shared.containsIntLiteral
import app.zaxor.patches.tinder.shared.containsMethodCall
import app.zaxor.patches.tinder.shared.containsStringPrefix
import app.zaxor.patches.tinder.shared.containsTypeRef
import app.zaxor.patches.tinder.shared.ensureTinderGamepadListenerHooked
import app.zaxor.patches.tinder.shared.findTinderClasses
import app.zaxor.patches.tinder.shared.markTinderFeatureApplied
import app.zaxor.patches.tinder.shared.resolveTinderPublicResourceId
import app.zaxor.patches.tinder.shared.tinderIntLiteral
import app.zaxor.patches.tinder.shared.tinderLocalRegisterCount
import app.zaxor.patches.tinder.shared.tinderMethodRef
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// ---------------------------------------------------------------------------
// 1. Unlimited Rewind (WaggBR parity + zero-R8 dynamic anchor + live toggle)
// ---------------------------------------------------------------------------
@Suppress("unused")
val unlimitedRewindPatch = patch(
    name = "Unlimited Rewind",
    description = "Allows rewinding the last swipe on free accounts without paywall or rewarded-video gates. Toggleable live in Tinder X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.UNLIMITED_REWIND)

        // Dynamically locate RewindLastRec handler by AdsToggle.REWARDED_VIDEO_BEFORE_PAYWALL + RewardedVideoModalType$Rewind.
        val rewindClass = findTinderClasses { cls ->
            cls.methods.any { m ->
                m.returnType == "Ljava/lang/Object;" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[1].toString() == "Lkotlin/coroutines/jvm/internal/ContinuationImpl;" &&
                    m.containsFieldRef("Lcom/tinder/library/adsconfig/model/AdsToggle;", "REWARDED_VIDEO_BEFORE_PAYWALL") &&
                    m.containsTypeRef("Lcom/tinder/rewardedvideomodal/model/RewardedVideoModalType\$Rewind;")
            }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate RewindLastRec handler class.")

        val cls = mutableClassDefBy(rewindClass)
        val method = cls.methods.single { m ->
            m.returnType == "Ljava/lang/Object;" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[1].toString() == "Lkotlin/coroutines/jvm/internal/ContinuationImpl;" &&
                m.containsFieldRef("Lcom/tinder/library/adsconfig/model/AdsToggle;", "REWARDED_VIDEO_BEFORE_PAYWALL")
        }

        // Locate the subscription gate `if-eqz vReg, ...` immediately after the List.iterator() subscriber loop
        // and before AdsToggle.REWARDED_VIDEO_BEFORE_PAYWALL.
        val insns = method.instructions.toList()
        val iterNextIdx = insns.indexOfFirst { insn ->
            val r = insn.tinderMethodRef()
            r?.definingClass == "Ljava/util/Iterator;" && r.name == "next"
        }
        val adsToggleIdx = insns.indexOfFirst { insn ->
            val f = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                as? com.android.tools.smali.dexlib2.iface.reference.FieldReference
            f?.definingClass == "Lcom/tinder/library/adsconfig/model/AdsToggle;" && f.name == "REWARDED_VIDEO_BEFORE_PAYWALL"
        }
        if (iterNextIdx < 0 || adsToggleIdx < 0 || adsToggleIdx <= iterNextIdx) {
            throw PatchException("Tinder: Unexpected instruction layout in RewindLastRec handler ($rewindClass).")
        }

        // Find the `if-eqz vReg` right before the direct rewind invoke-virtual + invoke-static pair.
        var gateIdx = -1
        for (i in (iterNextIdx + 1) until adsToggleIdx) {
            if (insns[i].opcode == Opcode.IF_EQZ && i + 4 < adsToggleIdx) {
                val hasDirectRewindAfter = insns[i + 1].opcode == Opcode.IGET_OBJECT &&
                    insns[i + 2].opcode == Opcode.INVOKE_VIRTUAL &&
                    insns[i + 3].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    (insns[i + 4].opcode == Opcode.INVOKE_STATIC || insns[i + 4].opcode == Opcode.INVOKE_VIRTUAL)
                if (hasDirectRewindAfter) {
                    gateIdx = i
                    break
                }
            }
        }
        if (gateIdx < 0) {
            throw PatchException("Tinder: Could not locate subscription if-eqz gate in RewindLastRec handler.")
        }

        val gateReg = (insns[gateIdx] as OneRegisterInstruction).registerA
        method.addInstructions(
            gateIdx,
            """
                invoke-static/range { v$gateReg .. v$gateReg }, $HOOKS_CLASS->shouldForceUnlimitedRewind(Z)Z
                move-result v$gateReg
            """.trimIndent(),
        )
    }
}

// ---------------------------------------------------------------------------
// 2. Distance First on Swipe Cards (WaggBR parity + dynamic reflection + live toggle)
// ---------------------------------------------------------------------------
@Suppress("unused")
val distanceFirstPatch = patch(
    name = "Distance first on swipe cards",
    description = "Promotes the Tappy slide showing distance to position 0 on Main & Curated swipe decks. Toggleable live in Tinder X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.DISTANCE_FIRST)

        // 1. Dynamically locate TappyCloudConfig class (toString starts with "TappyCloudConfig(user=" & has TappySource field).
        val cloudConfigType = findTinderClasses { cls ->
            cls.instanceFields.any { it.type == "Lcom/tinder/library/tappyelements/TappySource;" } &&
                cls.methods.any { it.name == "toString" && it.containsStringPrefix("TappyCloudConfig(user=") }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate TappyCloudConfig holder class.")

        // 2. Dynamically locate TappyPagesBuilder method taking (List, TappyCloudConfig, ..., Function1) -> ArrayList.
        val builderCandidates = mutableListOf<Pair<String, String>>()
        for (clsType in findTinderClasses { cls ->
            cls.methods.any { m ->
                m.returnType == "Ljava/util/ArrayList;" &&
                    m.parameterTypes.size == 4 &&
                    m.parameterTypes[0].toString() == "Ljava/util/List;" &&
                    m.parameterTypes[1].toString() == cloudConfigType &&
                    m.parameterTypes[3].toString() == "Lkotlin/jvm/functions/Function1;" &&
                    m.implementation != null
            }
        }) {
            val def = classDefByOrNull(clsType) ?: continue
            for (m in def.methods) {
                if (m.returnType == "Ljava/util/ArrayList;" &&
                    m.parameterTypes.size == 4 &&
                    m.parameterTypes[0].toString() == "Ljava/util/List;" &&
                    m.parameterTypes[1].toString() == cloudConfigType &&
                    m.parameterTypes[3].toString() == "Lkotlin/jvm/functions/Function1;"
                ) {
                    builderCandidates += clsType to m.name
                }
            }
        }
        val (builderType, builderMethodName) = builderCandidates.singleOrNull()
            ?: throw PatchException("Tinder: Expected 1 TappyPagesBuilder method, found ${builderCandidates.size}.")

        val builderMethod = mutableClassDefBy(builderType).methods.single {
            it.name == builderMethodName &&
                it.returnType == "Ljava/util/ArrayList;" &&
                it.parameterTypes.size == 4 &&
                it.parameterTypes[1].toString() == cloudConfigType
        }
        val isStatic = AccessFlags.STATIC.isSet(builderMethod.accessFlags)
        val listReg = if (isStatic) "p0" else "p1"
        val cfgReg = if (isStatic) "p1" else "p2"
        builderMethod.addInstructions(
            0,
            """
                invoke-static/range { $listReg .. $cfgReg }, $DISTANCE_CLASS->rotateEssentialsFirst(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
                move-result-object $listReg
            """.trimIndent(),
        )
    }
}

// ---------------------------------------------------------------------------
// 3. Block User Button on Swipe Deck (WaggBR parity + zero hardcoded R8/hex + live toggle)
// ---------------------------------------------------------------------------
@Suppress("unused")
val blockUserButtonPatch = patch(
    name = "Block user button on swipe deck",
    description = "Repurposes the First Impression button on the swipe deck to open Tinder's native block-user flow. Toggleable live in Tinder X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.BLOCK_USER_BUTTON)

        val firstImpressionCls = classDefByOrNull("Lcom/tinder/gamepad/view/FirstImpressionButton;")
            ?: throw PatchException("Tinder: FirstImpressionButton class not found.")
        val styleableSuperType = firstImpressionCls.superclass
            ?: throw PatchException("Tinder: FirstImpressionButton superclass not found.")

        // 1. Hook StyleableButton.setIconDrawableRes(Integer) & setIconTint(Integer) dynamically via superclass.
        val styleableCls = mutableClassDefBy(styleableSuperType)
        val iconSetter = styleableCls.methods.firstOrNull {
            it.name == "setIconDrawableRes" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Integer;") &&
                it.returnType == "V"
        } ?: throw PatchException("Tinder: $styleableSuperType missing setIconDrawableRes(Integer)V.")
        iconSetter.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $BLOCK_BUTTON_CLASS->overrideIconRes(Landroid/view/View;Ljava/lang/Integer;)Ljava/lang/Integer;
                move-result-object p1
            """.trimIndent(),
        )

        val tintSetter = styleableCls.methods.firstOrNull {
            it.name == "setIconTint" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Integer;") &&
                it.returnType == "V"
        } ?: throw PatchException("Tinder: $styleableSuperType missing setIconTint(Integer)V.")
        tintSetter.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $BLOCK_BUTTON_CLASS->overrideIconTint(Landroid/view/View;Ljava/lang/Integer;)Ljava/lang/Integer;
                move-result-object p1
            """.trimIndent(),
        )

        // 2. Hook FirstImpressionButton accessibility content-description updater (String)V calling setContentDescription.
        val mutFirstImp = mutableClassDefBy("Lcom/tinder/gamepad/view/FirstImpressionButton;")
        val a11yMethod = mutFirstImp.methods.firstOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                m.containsMethodCall(name = "setContentDescription") &&
                m.implementation != null
        } ?: throw PatchException("Tinder: FirstImpressionButton accessibility method not found.")
        if (a11yMethod.tinderLocalRegisterCount() < 1) {
            throw PatchException("Tinder: FirstImpressionButton accessibility method has no local register.")
        }
        val origA11y = a11yMethod.getInstruction(0)
        a11yMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $BLOCK_BUTTON_CLASS->overrideContentDescription(Landroid/view/View;)Z
                move-result v0
                if-eqz v0, :tinder_x0r_keep_a11y
                return-void
            """.trimIndent(),
            ExternalLabel("tinder_x0r_keep_a11y", origA11y),
        )

        // 3. Hook shared GamepadView listener Function1 to intercept OnFirstImpressionClick cleanly.
        ensureTinderGamepadListenerHooked()
    }
}

// ---------------------------------------------------------------------------
// 4. Swipe Session Stats & Counter (Original X0R)
// ---------------------------------------------------------------------------
@Suppress("unused")
val swipeStatsPatch = patch(
    name = "Swipe session stats & counter",
    description = "Tracks local offline Likes, Passes, Super Likes, Rewinds, right-swipe rate, and blocked ads/upsells inside Tinder X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.SWIPE_STATS)
        ensureTinderGamepadListenerHooked()

        // Also hook MainCardStackRecsView gesture swipe methods taking com.tinder.library.recs.model.SwipeType.
        val mcsType = "Lcom/tinder/feature/mainrecscardstack/internal/view/MainCardStackRecsView;"
        val mcsDef = classDefByOrNull(mcsType)
            ?: throw PatchException("Tinder: MainCardStackRecsView not found.")
        val mutMcs = mutableClassDefBy(mcsDef.type)
        var hooked = 0
        for (m in mutMcs.methods) {
            val params = m.parameterTypes.map(CharSequence::toString)
            if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                params.isNotEmpty() &&
                params[0] == "Lcom/tinder/library/recs/model/SwipeType;" &&
                m.implementation != null
            ) {
                m.addInstructions(
                    0,
                    "invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->recordSwipeType(Ljava/lang/Object;)V",
                )
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Tinder: No SwipeType handlers found in MainCardStackRecsView.")
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Confirm Before Super Like (Original X0R — Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val confirmSuperLikePatch = patch(
    name = "Confirm before Super Like",
    description = "Displays a quick confirmation prompt when tapping the Super Like button to prevent accidental taps.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.CONFIRM_SUPER_LIKE)
        ensureTinderGamepadListenerHooked()
    }
}

// ---------------------------------------------------------------------------
// 6. Version Badge Watermark (WaggBR parity + zero hardcoded R8 + live toggle)
// ---------------------------------------------------------------------------
@Suppress("unused")
val versionWatermarkPatch = patch(
    name = "Version badge watermark",
    description = "Appends a subtle '· Tinder X0R' badge to the App Info version line in Tinder Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.VERSION_WATERMARK)

        val appInfoVersionId = resolveTinderPublicResourceId("string", "app_info_version")
            ?: throw PatchException("Tinder: Could not resolve R.string.app_info_version in public.xml.")

        val targetClass = findTinderClasses { cls ->
            cls.methods.any { m ->
                m.containsIntLiteral(appInfoVersionId) &&
                    m.containsMethodCall("Landroid/content/res/Resources;", "getString")
            }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate App Info version formatter via R.string.app_info_version.")

        val mutCls = mutableClassDefBy(targetClass)
        val method = mutCls.methods.single { m ->
            m.containsIntLiteral(appInfoVersionId) &&
                m.containsMethodCall("Landroid/content/res/Resources;", "getString")
        }
        val insns = method.instructions.toList()
        val resIdIdx = insns.indexOfFirst { it.tinderIntLiteral() == appInfoVersionId }
        val searchStart = if (resIdIdx >= 0) resIdIdx else 0
        val getStrIdx = (searchStart until insns.size).firstOrNull { idx ->
            val r = insns[idx].tinderMethodRef()
            r?.definingClass == "Landroid/content/res/Resources;" &&
                r.name == "getString" &&
                r.parameterTypes.size == 2
        } ?: -1
        if (getStrIdx < 0 || getStrIdx + 1 >= insns.size || insns[getStrIdx + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Tinder: Unexpected Resources.getString layout in $targetClass.")
        }
        val dstReg = (insns[getStrIdx + 1] as OneRegisterInstruction).registerA
        method.addInstructions(
            getStrIdx + 2,
            """
                invoke-static/range { v$dstReg .. v$dstReg }, $HOOKS_CLASS->appendVersionBadge(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$dstReg
            """.trimIndent(),
        )
    }
}

// ---------------------------------------------------------------------------
// 7. Daily Swipe Focus Guard (Original X0R — Opt-In, Zero Telemetry)
// ---------------------------------------------------------------------------
@Suppress("unused")
val dailySwipeGuardPatch = patch(
    name = "Daily swipe focus guard",
    description = "Notifies you when reaching 80% and 100% of your chosen daily swipe budget with +25 snooze in Tinder X0R.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch, swipeStatsPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.DAILY_SWIPE_GUARD)
    }
}

// ---------------------------------------------------------------------------
// 8. Match & Profile Notes Vault (Original X0R — 100% Offline)
// ---------------------------------------------------------------------------
@Suppress("unused")
val matchNotesVaultPatch = patch(
    name = "Match & profile notes vault",
    description = "Stores up to 100 private tagged offline reminders per match inside Tinder X0R with zero cloud upload.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.MATCH_NOTES_VAULT)
    }
}

// ---------------------------------------------------------------------------
// 9. Icebreaker & Opener Templates Studio (Original X0R — Bilingual)
// ---------------------------------------------------------------------------
@Suppress("unused")
val icebreakerTemplatesPatch = patch(
    name = "Icebreaker & opener studio",
    description = "Provides bilingual curated and custom conversation openers with 1-tap clipboard copy inside Tinder X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.ICEBREAKER_TEMPLATES)
    }
}

// ---------------------------------------------------------------------------
// 10. Pass Confirm Guard (Original X0R — Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val passUnmatchConfirmGuardPatch = patch(
    name = "Confirm before Pass tap",
    description = "Prompts a quick confirmation before dispatching a Pass button tap on the swipe deck to prevent accidental left-swipes.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.PASS_UNMATCH_CONFIRM_GUARD)
        ensureTinderGamepadListenerHooked()
    }
}

// ---------------------------------------------------------------------------
// 11. Mindful Swipe Session Break Timer (Original X0R — Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val swipeSessionBreakTimerPatch = patch(
    name = "Swipe session break timer",
    description = "Tracks active browsing time locally and surfaces a gentle eye-rest & mindful break reminder after your chosen interval (10–120 min).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.SWIPE_SESSION_BREAK_TIMER)
    }
}

// ---------------------------------------------------------------------------
// 12. Profile Bio & Prompt Copy Shortcut (Original X0R)
// ---------------------------------------------------------------------------
@Suppress("unused")
val profileBioCopyShortcutPatch = patch(
    name = "Profile bio & prompt copy shortcut",
    description = "Adds a 1-tap Profile Bio Copy tool in Tinder X0R to extract visible profile card bio text cleanly to your clipboard without private APIs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SWIPE)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.PROFILE_BIO_COPY_SHORTCUT)
    }
}
