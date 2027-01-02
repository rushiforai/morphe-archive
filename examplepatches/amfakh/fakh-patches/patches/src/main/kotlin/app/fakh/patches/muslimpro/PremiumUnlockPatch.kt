/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.muslimpro

import app.fakh.patches.muslimpro.shared.Constants.COMPATIBILITY_MUSLIMPRO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * The settings class's reader of the account's plan (R8-renamed): returns the plan enum (`None`, `Lifetime`,
 * `Monthly`, ... `FreePremium`, `AdsOnDemand`) saved in the "premium_type" preference. Every Premium check, including
 * the ones the app makes through reflection, asks it, and `None` means a free account.
 */
private object PremiumTypeFingerprint : Fingerprint(
    parameters = listOf(),
    strings = listOf("premium_type"),
    custom = { method, _ -> method.returnType.startsWith("L") && method.returnType != "Ljava/lang/String;" },
)

/** The current account tier entitlements. */
private val entitlementFingerprints = listOf("getLite", "getPlus", "getPrime").map {
    Fingerprint(
        definingClass = "Lcom/bitsmedia/android/core/premium/data/EntitledFeatures;",
        name = it,
        returnType = "Ljava/lang/Boolean;",
        parameters = listOf(),
    )
}

/** `getPurchased()` of the Iqra live course and the Qalbox ticketed access: the server says whether the account bought them. */
private val purchasedFingerprints = listOf(
    "Lcom/bitsmedia/android/iqra_data/model/response/IqraCourseLiveRevision;",
    "Lcom/bitsmedia/android/qalboxdata/model/TicketedAccess;",
).map {
    Fingerprint(
        definingClass = it,
        name = "getPurchased",
        returnType = "Ljava/lang/Boolean;",
        parameters = listOf(),
    )
}

/**
 * `NavBarConfigUtilsImpl` (not renamed) builds the bottom tabs from the server's list and drops the Qalbox tab when the
 * app's feature manager says Qalbox is off; the manager's answer is the first `move-result` of the method.
 */
private object NavBarItemsFingerprint : Fingerprint(
    definingClass = "Lcom/bitsmedia/android/muslimpro/core/screens/main/navbar/NavBarConfigUtilsImpl;",
    name = "getNavBarItemListFromRemoteConfig",
    returnType = "Ljava/util/List;",
)

/**
 * `getNavBarItems` reads the stored server JSON first and only falls back to the app's built-in JSON (which lists
 * Qalbox) when nothing is stored; a stored JSON without Qalbox hides the tab, so the stored value is dropped.
 */
private object NavBarStoredConfigFingerprint : Fingerprint(
    definingClass = "Lcom/bitsmedia/android/muslimpro/core/screens/main/navbar/NavBarConfigUtilsImpl;",
    name = "getNavBarItems",
    returnType = "Ljava/util/List;",
)

/** The Today card "Buka semua akses Premium... Upgrade paket saya"; Compose's trace string names the composable. */
private object FeaturePremiumCardFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "com.bitsmedia.android.today.presentation.ui.featureds.premium.FeaturePremiumCard (FeaturePremiumCard.kt:67)",
    ),
)

/** The "Go Premium" bar at the bottom of the Qalbox lessons (Belajar); Compose's trace string names the composable. */
private object GoPremiumBarFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.bitsmedia.android.qalboxmobile.screens.courses.GoPremium (LessonComposables.kt:930)"),
)

/**
 * The ad manager's "ads are allowed" check (R8-renamed, found by its onboarding preference and the Prebid field). The
 * bottom "Don't like ads? Get Premium" strip is shown only while it is true.
 */
private object AdsAllowedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("is_onboarding_completed"),
    custom = { _, classDef ->
        classDef.fields.any { it.type == "Lcom/bitsmedia/android/ads/adnetwork/PrebidNetwork;" }
    },
)

/** The profile badge maps its tier to the Go Premium or My Premium string. */
private object ProfileChipFingerprint : Fingerprint(
    custom = { method, _ ->
        val literals = method.implementation?.instructions?.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }.orEmpty()
        listOf(STRING_GO_PREMIUM, STRING_MY_PREMIUM).all { it in literals }
    },
)

/**
 * The ad manager's loader of one ad slot (R8-renamed): takes the slot's container, the ad unit, the banner size and a
 * callback. With ads off the container is left as an empty strip, so it is hidden here.
 */
private object AdSlotFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroid/view/ViewGroup;",
        "Ljava/lang/String;",
        "Lcom/google/android/libraries/ads/mobile/sdk/banner/AdSize;",
        "Lkotlin/jvm/functions/Function0;",
    ),
)

/**
 * The main screen's setup of the empty strip above the navigation bar that the ad strip fills (R8-renamed, found by the
 * strip's id). Without it the strip is an empty gap.
 */
private object AdStripSetupFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == ID_AD_STRIP } == true
    },
)

private const val ID_AD_STRIP = 0x7f0b00b0

private const val DIMEN_PROFILE_STRIP_PADDING = 0x7f07016c

/**
 * `TodayViewModel`'s builder of the carousel under the prayer card (R8-renamed, the only method of the class that adds to a collection).
 * Free accounts get a sponsor promo and a Premium upsell around the one card an ad-free account has.
 */
private object CarouselBuilderFingerprint : Fingerprint(
    definingClass = "Lcom/bitsmedia/android/today/presentation/ui/today/TodayViewModel;",
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference).let { call ->
                call?.definingClass == "Ljava/util/AbstractCollection;" && call.name == "add"
            }
        } == true
    },
)

/**
 * `PrayerTimesFragment`'s handler of "View Monthly Timetable" (found by the paywall placement `MONTH_PT_PDF`). It asks the
 * premium manager, by reflection, whether `MuslimPro` and then `MuslimProAndQalbox` are enabled, and shows the paywall
 * when neither is.
 */
private object MonthlyTimetableFingerprint : Fingerprint(
    definingClass = "Lcom/bitsmedia/android/prayer/prayers/PrayerTimesFragment;",
    strings = listOf("MONTH_PT_PDF"),
)

private const val STRING_GO_PREMIUM = 0x7f150597
private const val STRING_MY_PREMIUM = 0x7f150848

@Suppress("unused")
val premiumUnlockPatch = patch(
    name = "Premium unlock",
    description = "Unlocks Premium on the device: no ads, no upgrade banners and the Premium-only features that do not " +
        "need the server.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MUSLIMPRO)
    category("Premium")
    extendWith("extensions/extension.mpe")

    execute {
        // The plan alone leaves the "Upgrade paket saya" card up, which the entitlements decide.
        (entitlementFingerprints + purchasedFingerprints).forEach {
            it.method.addInstructions(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    return-object v0
                """,
            )
        }

        val plan = PremiumTypeFingerprint.method.returnType
        PremiumTypeFingerprint.method.addInstructions(
            0,
            """
                const-class v0, $plan
                const-string v1, "Lifetime"
                invoke-static { v0, v1 }, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;
                move-result-object v0
                check-cast v0, $plan
                return-object v0
            """,
        )

        val navBar = NavBarItemsFingerprint.method
        val answer = navBar.implementation!!.instructions.withIndex().firstOrNull { it.value.opcode == Opcode.MOVE_RESULT }
            ?: throw PatchException("Qalbox feature check not found in the nav bar builder")
        navBar.addInstructions(answer.index + 1, "const/4 v${(answer.value as OneRegisterInstruction).registerA}, 0x1")

        val stored = NavBarStoredConfigFingerprint.method
        val read = stored.implementation!!.instructions.withIndex().firstOrNull {
            it.value.opcode == Opcode.MOVE_RESULT_OBJECT &&
                (stored.implementation!!.instructions.elementAt(it.index - 1) as? ReferenceInstruction)
                    ?.reference.toString().contains("SharedPreferences;->getString")
        } ?: throw PatchException("Stored nav bar config read not found")
        stored.addInstructions(read.index + 1, "const/4 v${(read.value as OneRegisterInstruction).registerA}, 0x0")

        FeaturePremiumCardFingerprint.method.addInstructions(0, "return-void")
        GoPremiumBarFingerprint.method.addInstructions(0, "return-void")
        AdsAllowedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        AdSlotFingerprint.method.addInstructions(
            0,
            """
                if-eqz p1, :skip
                const/16 v0, 0x8
                move-object/from16 v1, p1
                invoke-virtual { v1, v0 }, Landroid/view/View;->setVisibility(I)V
                :skip
                nop
            """,
        )

        val builder = CarouselBuilderFingerprint.method
        val adds = builder.implementation!!.instructions.withIndex().filter { (_, instruction) ->
            (instruction as? ReferenceInstruction)?.reference.let {
                it is MethodReference && it.definingClass == "Ljava/util/AbstractCollection;" && it.name == "add"
            }
        }.toList()
        if (adds.isEmpty()) throw PatchException("No carousel add found")
        adds.forEach { (index, instruction) ->
            val call = instruction as FiveRegisterInstruction
            builder.replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "Lapp/fakh/extension/muslimpro/Carousel;->add(Ljava/util/AbstractCollection;Ljava/lang/Object;)Z",
            )
        }

        // The profile list keeps a bottom padding for the hidden ad strip, which clips its last rows.
        // The two window-insets handlers of the profile screen (R8 names, one of them an Object[] dispatcher) are the methods that read the strip padding.
        val handlers = mutableClassDefBy("Lcom/bitsmedia/android/profile/ProfileActivity;").methods.filter { method ->
            (method.returnType == "Landroidx/core/view/WindowInsetsCompat;" || method.returnType == "Ljava/lang/Object;") &&
                method.implementation?.instructions?.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == DIMEN_PROFILE_STRIP_PADDING } == true
        }
        if (handlers.size != 2) throw PatchException("Expected 2 profile insets handlers, found ${handlers.size}")
        handlers.forEach { insets ->
            val instructions = insets.implementation!!.instructions.toList()
            val dimen = instructions.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == DIMEN_PROFILE_STRIP_PADDING }
            val pad = (dimen + 1 until instructions.size).firstOrNull {
                ((instructions[it] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setPaddingRelative"
            } ?: throw PatchException("setPaddingRelative after the strip padding not found in ${insets.name}")
            val args = instructions[pad] as FiveRegisterInstruction
            insets.replaceInstruction(
                pad,
                "invoke-static { v${args.registerC}, v${args.registerD}, v${args.registerE}, v${args.registerF}, v${args.registerG} }, " +
                    "Lapp/fakh/extension/muslimpro/Rows;->padRelative(Landroid/view/View;IIII)V",
            )
        }

        // The timetable gate compares the reflected result with two allowed states.
        // Make the first comparison succeed so the local timetable opens.
        val timetable = MonthlyTimetableFingerprint.method
        val timetableCode = timetable.implementation!!.instructions.toList()
        val paywall = timetableCode.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.toString() == "MONTH_PT_PDF"
        }
        val reflected = (0 until paywall).lastOrNull {
            ((timetableCode[it] as? ReferenceInstruction)?.reference as? MethodReference).let { call ->
                call?.definingClass == "Ljava/lang/reflect/Method;" && call.name == "invoke"
            }
        } ?: throw PatchException("Monthly timetable premium check not found")
        val branch = (reflected + 1 until paywall).firstOrNull { timetableCode[it].opcode == Opcode.IF_EQ }
            ?: throw PatchException("Monthly timetable access branch not found")
        val comparison = timetableCode[branch] as TwoRegisterInstruction
        timetable.addInstructions(branch, "move-object v${comparison.registerA}, v${comparison.registerB}")

        AdStripSetupFingerprint.method.addInstructions(
            0,
            """
                const v1, $ID_AD_STRIP
                invoke-virtual { p1, v1 }, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
                move-result-object v1
                if-eqz v1, :skip
                const/16 v2, 0x8
                invoke-virtual { v1, v2 }, Landroid/view/View;->setVisibility(I)V
                :skip
                return-void
            """,
        )

        val chip = ProfileChipFingerprint.method
        val labels = chip.implementation!!.instructions.withIndex().filter { (_, instruction) ->
            (instruction as? NarrowLiteralInstruction)?.narrowLiteral == STRING_GO_PREMIUM
        }.toList()
        if (labels.size != 1) throw PatchException("Expected 1 profile chip label, found ${labels.size}")
        labels.forEach { (index, instruction) ->
            chip.replaceInstruction(index, "const v${(instruction as OneRegisterInstruction).registerA}, $STRING_MY_PREMIUM")
        }
    }
}
