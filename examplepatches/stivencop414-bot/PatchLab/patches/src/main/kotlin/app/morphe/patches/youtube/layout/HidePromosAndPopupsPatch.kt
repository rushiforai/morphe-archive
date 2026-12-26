package app.morphe.patches.youtube.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.ads.installLithoComponentFilter
import app.morphe.patches.youtube.settings.PATCHLAB_PREFS_DESCRIPTOR
import app.morphe.patches.youtube.settings.SettingsPreferenceTreeClickFingerprint
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.util.addCatchAllToMoveException
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.keepViewHiddenIf
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val PROMO_BLOCKER_DESCRIPTOR = "Lapp/patchlab/youtube/promo/PromoBlocker;"
private const val CLING_TUTORIAL_VIEW_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/app/common/tutorial/ClingTutorialView;"
private const val CLING_VIEW_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/app/common/tutorial/ClingView;"

internal object MealbarCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/ui/bottomui/Mealbar;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object ClingTutorialViewCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/tutorial/ClingTutorialView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

internal object ClingViewCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/tutorial/ClingView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

internal object HatsSurveyCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/ui/bottomui/HatsSurvey;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object HatsContainerCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/ui/bottomui/HatsContainer;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object HatsHorizontalSurveyCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/ui/bottomui/HatsHorizontalSurvey;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object CinematicImageViewCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/ui/cinematics/CinematicImageView;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Matches the callback displaying YouTube's "Background play is on — With YouTube Premium..."
 * AlertDialog and status-bar notification (`background_settings_is_on_title`).
 */
internal object BackgroundPlayPromoFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "background_settings_is_on_title"),
    ),
)

/**
 * Matches `YpcOffersListDialogFragment` launcher (`pzy.g(bfmc)` in 21.49.124) that opens
 * "Get YouTube Premium / Pásate a Premium" purchase & free-trial offer sheets.
 */
internal object YpcOffersDialogShowFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    strings = listOf("navigation_endpoint"),
    custom = { method, classDef ->
        method.parameterTypes.size == 1 &&
            classDef.methods.any { m ->
                m.name == "<init>" &&
                    m.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.CONST_STRING &&
                            (insn as? ReferenceInstruction)?.getReference<StringReference>()?.string ==
                                "YpcOffersListDialogFragment"
                    } == true
            }
    },
)

/** Matches YouTube's Premium upsell dialog presenter (`upsell_title`). */
internal object PremiumUpsellDialogFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "upsell_title"),
    ),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

/** Matches YouTube's Premium upsell snackbar presenter (`upsell_snackbar_warning`). */
internal object PremiumUpsellSnackbarFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "upsell_snackbar_warning"),
    ),
    custom = { method, _ -> method.parameterTypes.size == 2 },
)

@Suppress("unused")
val hidePromosAndPopupsPatch = patch(
    name = "Hide promos and popups",
    description = "Hides all YouTube Premium upsells, free-trial banners, 'Background play is on' Premium " +
        "dialogs, YPC offers sheets, Settings Premium/Experimental/Promotions rows, Mealbar banners, " +
        "tutorial coach marks, and HATS survey prompts.",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        // 1. Hide Mealbars, legacy tutorial clings, and HATS survey views.
        MealbarCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")
        if (classDefByOrNull(CLING_TUTORIAL_VIEW_DESCRIPTOR) != null) {
            ClingTutorialViewCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")
        }
        if (classDefByOrNull(CLING_VIEW_DESCRIPTOR) != null) {
            ClingViewCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")
        }
        HatsSurveyCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")
        HatsContainerCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")
        HatsHorizontalSurveyCtorFingerprint.classDef.keepViewHiddenIf("isHidePromos", "visHidePromos")

        // 2. Hide all YouTube Premium upsell & promo Litho/Elements cards, trial banners, and surveys.
        installLithoComponentFilter(
            helperMethodName = "patchlab_filterPromoComponent",
            predicateDescriptor = PROMO_BLOCKER_DESCRIPTOR,
            predicateMethodName = "isPromoOrPremiumLithoComponent",
            enabledCheckDescriptor = PATCHLAB_PREFS_DESCRIPTOR,
            enabledCheckMethodName = "isHidePromos",
        )

        // 3. Suppress the "Background play is on — With YouTube Premium..." AlertDialog & notification.
        BackgroundPlayPromoFingerprint.methodOrNull?.let { method ->
            val insns = method.instructions.toList()
            for (idx in insns.indices.reversed()) {
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = insn.getReference<MethodReference>() ?: continue
                if (ref.definingClass == "Landroid/app/AlertDialog;" && ref.name == "show" && ref.parameterTypes.isEmpty()) {
                    val dialogReg = when (insn) {
                        is FiveRegisterInstruction -> insn.registerC
                        is RegisterRangeInstruction -> insn.startRegister
                        else -> continue
                    }
                    method.replaceInstruction(
                        idx,
                        "invoke-static/range { v$dialogReg .. v$dialogReg }, $PROMO_BLOCKER_DESCRIPTOR->maybeShowBackgroundPromoDialog(Landroid/app/AlertDialog;)V",
                    )
                } else if (ref.definingClass == "Landroid/app/NotificationManager;" && ref.name == "notify" &&
                    ref.parameterTypes == listOf("I", "Landroid/app/Notification;")
                ) {
                    val (nmReg, idReg, notifReg) = when (insn) {
                        is FiveRegisterInstruction -> Triple(insn.registerC, insn.registerD, insn.registerE)
                        is RegisterRangeInstruction -> Triple(insn.startRegister, insn.startRegister + 1, insn.startRegister + 2)
                        else -> continue
                    }
                    if (nmReg <= 15 && idReg <= 15 && notifReg <= 15) {
                        method.replaceInstruction(
                            idx,
                            "invoke-static { v$nmReg, v$idReg, v$notifReg }, $PROMO_BLOCKER_DESCRIPTOR->maybeNotifyBackgroundPromo(Landroid/app/NotificationManager;ILandroid/app/Notification;)V",
                        )
                    }
                }
            }
        }

        // 4. Block YPC Offers ("Get YouTube Premium / Pásate a Premium") dialog sheets & upsell snackbars.
        listOf(
            YpcOffersDialogShowFingerprint.methodOrNull,
            PremiumUpsellDialogFingerprint.methodOrNull,
            PremiumUpsellSnackbarFingerprint.methodOrNull,
        ).forEach { m ->
            m?.let {
                it.requireLocalRegisters(1)
                it.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $PROMO_BLOCKER_DESCRIPTOR->shouldBlockPromoUi()Z
                        move-result v0
                        if-eqz v0, :allow_promo_ui
                        return-void
                        :allow_promo_ui
                        nop
                    """.trimIndent(),
                )
            }
        }

        // 5. Remove Premium / Experimental / Promotions / Memberships / Unplugged entries from YouTube Settings.
        SettingsPreferenceTreeClickFingerprint.classDef.let { settingsFragCls ->
            val removeListMethod = settingsFragCls.methods.firstOrNull { m ->
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes == listOf("Ljava/util/List;") &&
                    m.implementation?.instructions?.any { insn ->
                        insn.getReference<MethodReference>()?.let { mr ->
                            mr.returnType == "Landroidx/preference/PreferenceScreen;" && mr.parameterTypes.isEmpty()
                        } == true
                    } == true
            }
            if (removeListMethod != null) {
                val insns = removeListMethod.instructions.toList()
                val getScreenRef = insns.firstNotNullOfOrNull { insn ->
                    insn.getReference<MethodReference>()?.takeIf { mr ->
                        mr.returnType == "Landroidx/preference/PreferenceScreen;" && mr.parameterTypes.isEmpty()
                    }
                }
                val removeByKeyRef = insns.firstNotNullOfOrNull { insn ->
                    insn.getReference<MethodReference>()?.takeIf { mr ->
                        (mr.returnType == "V" || mr.returnType == "Z") &&
                            (mr.parameterTypes == listOf("Ljava/lang/CharSequence;") ||
                                mr.parameterTypes == listOf("Ljava/lang/String;")) &&
                            mr.definingClass.startsWith("Landroidx/preference/")
                    }
                }
                if (getScreenRef != null && removeByKeyRef != null) {
                    val keyParamType = removeByKeyRef.parameterTypes.first().toString()
                    val helperName = "patchlab_removePremiumSettings"
                    if (settingsFragCls.methods.none { it.name == helperName }) {
                        settingsFragCls.methods.add(
                            ImmutableMethod(
                                settingsFragCls.type,
                                helperName,
                                emptyList(),
                                "V",
                                AccessFlags.PRIVATE.value,
                                null,
                                null,
                                MutableMethodImplementation(6),
                            ).toMutable().apply {
                                addInstructionsWithLabels(
                                    0,
                                    """
                                        :try_start
                                        invoke-static {}, $PROMO_BLOCKER_DESCRIPTOR->getHiddenSettingsKeys()[Ljava/lang/String;
                                        move-result-object v0
                                        if-eqz v0, :done
                                        invoke-virtual { p0 }, ${getScreenRef.definingClass}->${getScreenRef.name}()Landroidx/preference/PreferenceScreen;
                                        move-result-object v1
                                        if-eqz v1, :done
                                        array-length v2, v0
                                        const/4 v3, 0x0
                                        :loop
                                        if-ge v3, v2, :done
                                        aget-object v4, v0, v3
                                        invoke-virtual { v1, v4 }, ${removeByKeyRef.definingClass}->${removeByKeyRef.name}($keyParamType)${removeByKeyRef.returnType}
                                        add-int/lit8 v3, v3, 0x1
                                        goto :loop
                                        :catch_all
                                        move-exception v0
                                        :done
                                        return-void
                                    """.trimIndent(),
                                )
                                addCatchAllToMoveException()
                            },
                        )
                    }
                    removeListMethod.addInstructions(
                        0,
                        "invoke-direct/range { p0 .. p0 }, ${settingsFragCls.type}->$helperName()V",
                    )
                }
            }
        }
    }
}

@Suppress("unused")
val hideCinematicBackdropPatch = patch(
    name = "Hide cinematic ambient backdrop",
    description = "Hides the blurred `CinematicImageView` backdrop behind watch pages to reduce GPU/battery usage.",
    default = false,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        CinematicImageViewCtorFingerprint.classDef.keepViewHiddenIf("isHideCinematic", "visHideCinematic")
    }
}
