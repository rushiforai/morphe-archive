package app.polishapps.patches.yanosik.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.polishapps.patches.shared.Constants.COMPATIBILITY_YANOSIK
import app.polishapps.patches.shared.Constants.YANOSIK_26_10_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_11_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_8_1
import app.polishapps.patches.shared.Constants.YANOSIK_26_9_0
import app.polishapps.patches.shared.MethodTarget
import app.polishapps.patches.shared.forceInstanceOfTrue
import app.polishapps.patches.shared.methodFingerprint
import app.polishapps.patches.shared.replaceBody
import app.polishapps.patches.shared.targetsFor
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

private const val ADVERT_SERVICE = "Lpl/neptis/features/adsbanners/adsservice/AdvertService;"
private const val START_APP_ADVERT_SERVICE = "Lpl/neptis/data/startappadvert/StartAppAdvertService;"
private const val LAUNCHER_ACTIVITY =
    "Lpl/neptis/yanosik/mobi/android/common/ui/activities/launcher/LauncherActivity;"
private const val MAIN_REPORT_ACTIVITY =
    "Lpl/neptis/yanosik/mobi/android/common/ui/activities/main/MainReportActivity;"
private const val LAUNCHER_ACTIVITY_26_11_0 = "Lpl/neptis/user/ui/launcher/LauncherActivity;"
private const val GRID_SERVICES_FRAGMENT =
    "Lpl/neptis/features/servicesgrid/presentation/GridServicesFragment;"
private const val PRO_TILES = "Lapp/polishapps/extension/yanosik/ProTiles;"
private const val AUDIO_ALERTS_SERVICE = "Lpl/neptis/features/audioalerts/AudioAlertsService;"

/**
 * The PRO map style selector, added in 26.10.0.
 *
 * [selector] picks the style URL from the light/dark mode and a `DEFAULT`/`PRO` enum ([styleEnum]).
 * Callers pick `PRO` only for an active entitlement when the remote `NO_ADS_MAP_STYLE` flag is on.
 */
private data class MapStyleTarget(val selector: MethodTarget, val styleEnum: String)

private sealed interface BannerService

/** `AdvertService` up to 26.10.0. */
private data class AndroidBannerService(
    /** Event classes `AdvertService.checkEntitlements` clears from the sticky event bus. */
    val clearedEvents: List<String>,
    /** The "adverts disabled" event `AdvertService.checkEntitlements` posts. */
    val advertsDisabledEvent: String,
    /** Sticky event bus with `a(Class)` (remove) and `e(Object, Boolean)` (post). */
    val eventBus: String,
) : BannerService

/**
 * The coroutine rewrite of the banner service in 26.11.0. [checkEntitlements] is static and takes the
 * service, whether premium is active and a continuation. It is the only way to the advert fetch and its
 * refresh timer, and when premium is active it clears the shown adverts and stops that timer.
 */
private data class CoroutineBannerService(val checkEntitlements: MethodTarget) : BannerService

/** The "Enable PRO" upsells outside the home screen's service grid. */
private data class UpsellTargets(
    /** Builds the "switch to PRO" banner ([proAlertModel]) that many screens show, or `null`. */
    val proAlert: MethodTarget,
    val proAlertModel: String,
    /** Composable drawing the side menu's premium card. */
    val menuCard: MethodTarget,
    /** The card model's title field. */
    val cardTitle: String,
    /** The resource id field of the title's string model. */
    val titleResource: String,
    /** `menu_without_ybr_title`, the title of the card's upsell variants. Subscribers get other titles. */
    val upsellTitle: Int,
    /** Lambda that opens the travel history's "delete is a PRO feature" popup. */
    val historyPopup: MethodTarget,
    /** `travel_history_pro_banner_cta`, the popup's "Enable PRO" button. */
    val historyPopupButton: Int,
)

private data class AdsTargets(
    /** Active premium entitlement interface. Every advert gate is `instance-of X, Y, <entitlement>`. */
    val entitlement: String,
    val bannerService: BannerService,
    /** Methods that use the entitlement check to decide whether an advert is shown. */
    val premiumGates: List<MethodTarget>,
    val mapStyle: MapStyleTarget? = null,
    /** The settings' "buy PRO" upsell, stubbed out: the banner's setup, or what reveals the row. */
    val settingsUpsell: MethodTarget = proAlertSetup,
    /** Mapped from 26.10.0 on. */
    val upsells: UpsellTargets? = null,
)

private const val APP_PREFERENCES = "Lpl/neptis/features/settings/AppPreferenceActivity;"

private val proAlertSetup = MethodTarget(APP_PREFERENCES, "setupProAlert", returnType = "V")

private fun suspendLambda(definingClass: String) =
    MethodTarget(definingClass, "invokeSuspend", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;")

private val targetsByVersion = mapOf(
    YANOSIK_26_8_1 to AdsTargets(
        entitlement = "Llbe;",
        bannerService = AndroidBannerService(
            clearedEvents = listOf("Lro;", "Lto;", "Lso;", "Lwo;", "Lxo;"),
            advertsDisabledEvent = "Luo;",
            eventBus = "Lxgl;",
        ),
        premiumGates = listOf(
            MethodTarget(
                START_APP_ADVERT_SERVICE,
                "refresh\$lambda\$0",
                listOf(START_APP_ADVERT_SERVICE),
                "Ljava/lang/Object;",
            ),
            MethodTarget(LAUNCHER_ACTIVITY, "E0", listOf(LAUNCHER_ACTIVITY, "J", "L"), "Ljava/lang/Object;"),
            MethodTarget(MAIN_REPORT_ACTIVITY, "onCreate", listOf("Landroid/os/Bundle;"), "V"),
            suspendLambda("Lrja;"),
            suspendLambda("Lv4j;"),
            suspendLambda("Lhn;"),
            MethodTarget("Luy7;", "invoke", listOf("L", "L", "L", "L"), "Ljava/lang/Object;"),
            // Voice adverts.
            MethodTarget("Lkq;", "J"),
            MethodTarget("Lq2c;", "f"),
            MethodTarget("Lfq;", "w", listOf("L", "L")),
            MethodTarget("Lfq;", "x", listOf("L")),
            MethodTarget(AUDIO_ALERTS_SERVICE, "tryToPlay"),
            // "More comfort, no ads" alert: the premium check that decides whether it is built.
            MethodTarget("Ljjj;", "h", returnType = "Z"),
        ),
        // No `setupProAlert` yet: the "Turn off ads" row starts hidden and this is what shows it.
        settingsUpsell = MethodTarget(
            APP_PREFERENCES,
            "G0",
            listOf("Landroid/widget/RelativeLayout;", "Landroid/view/View;", "L"),
            "V",
        ),
    ),
    YANOSIK_26_9_0 to AdsTargets(
        entitlement = "Ld6f;",
        bannerService = AndroidBannerService(
            clearedEvents = listOf("Lgq;", "Liq;", "Lhq;", "Llq;", "Lmq;"),
            advertsDisabledEvent = "Ljq;",
            eventBus = "Lasm;",
        ),
        premiumGates = listOf(
            MethodTarget(
                START_APP_ADVERT_SERVICE,
                "refresh\$lambda\$0",
                listOf(START_APP_ADVERT_SERVICE),
                "Ljava/lang/Object;",
            ),
            MethodTarget(LAUNCHER_ACTIVITY, "x0", listOf(LAUNCHER_ACTIVITY, "J", "L"), "Ljava/lang/Object;"),
            MethodTarget(MAIN_REPORT_ACTIVITY, "onCreate", listOf("Landroid/os/Bundle;"), "V"),
            suspendLambda("Lm8b;"),
            suspendLambda("Lk9k;"),
            suspendLambda("Lxo;"),
            MethodTarget("Lni8;", "invoke", listOf("L", "L", "L", "L"), "Ljava/lang/Object;"),
            // Voice adverts.
            MethodTarget("Lzr;", "J"),
            MethodTarget("Letc;", "f"),
            MethodTarget("Lur;", "x", listOf("L", "L")),
            MethodTarget("Lur;", "y", listOf("L")),
            MethodTarget(AUDIO_ALERTS_SERVICE, "tryToPlay"),
            // "More comfort, no ads" alert.
            MethodTarget("Lxok;", "g", listOf("L"), "L"),
        ),
    ),
    YANOSIK_26_10_0 to AdsTargets(
        entitlement = "Lgbf;",
        bannerService = AndroidBannerService(
            clearedEvents = listOf("Lnq;", "Lpq;", "Loq;", "Lsq;", "Ltq;"),
            advertsDisabledEvent = "Lqq;",
            eventBus = "Lk7n;",
        ),
        premiumGates = listOf(
            MethodTarget(
                START_APP_ADVERT_SERVICE,
                "refresh\$lambda\$0",
                listOf(START_APP_ADVERT_SERVICE),
                "Ljava/lang/Object;",
            ),
            MethodTarget(LAUNCHER_ACTIVITY, "v0", listOf(LAUNCHER_ACTIVITY, "J", "L"), "Ljava/lang/Object;"),
            MethodTarget(MAIN_REPORT_ACTIVITY, "onCreate", listOf("Landroid/os/Bundle;"), "V"),
            suspendLambda("Lkbb;"),
            suspendLambda("Ldkk;"),
            suspendLambda("Ldp;"),
            MethodTarget("Lsl8;", "invoke", listOf("L", "L", "L", "L"), "Ljava/lang/Object;"),
            // Voice adverts.
            MethodTarget("Lgs;", "J"),
            MethodTarget("Lbxc;", "f"),
            MethodTarget("Lcs;", "w", listOf("L", "L")),
            MethodTarget("Lcs;", "x", listOf("L")),
            MethodTarget(AUDIO_ALERTS_SERVICE, "tryToPlay"),
            // "More comfort, no ads" alert.
            MethodTarget("Lu1l;", "g", listOf("L"), "L"),
        ),
        mapStyle = MapStyleTarget(
            selector = MethodTarget("Lfib;", "c", listOf("Lflb;", "Lclb;"), "Ljava/lang/String;"),
            styleEnum = "Lclb;",
        ),
        upsells = UpsellTargets(
            proAlert = MethodTarget("Lgi0;", "b", listOf("L", "Ljava/lang/Object;"), "Ljava/lang/Object;"),
            proAlertModel = "Lgef;",
            menuCard = MethodTarget("Lmzd;", "g", listOf("Lu8f;", "L", "I"), "V"),
            cardTitle = "Lu8f;->c:Lsli;",
            titleResource = "Lsli;->a:I",
            upsellTitle = 0x7f140786,
            historyPopup = MethodTarget("La0l;", "invoke", returnType = "Ljava/lang/Object;"),
            historyPopupButton = 0x7f140ed6,
        ),
    ),
    YANOSIK_26_11_0 to AdsTargets(
        entitlement = "Lf6g;",
        bannerService = CoroutineBannerService(
            MethodTarget("Lfy;", "c", listOf("Lfy;", "Z", "L"), "Ljava/lang/Object;"),
        ),
        premiumGates = listOf(
            // Start-up adverts: the campaign fetch (`StartAppAdvertService` before) and the launcher.
            MethodTarget("Lvek;", "c", listOf("Lvek;", "L"), "Ljava/lang/Object;"),
            MethodTarget(LAUNCHER_ACTIVITY_26_11_0, "A0", listOf(LAUNCHER_ACTIVITY_26_11_0, "J", "L"), "Ljava/lang/Object;"),
            // The main screen's upsell view.
            MethodTarget("Lpl/neptis/core/ui/report/MainReportActivity;", "D0", returnType = "Z"),
            suspendLambda("Ltrl;"),
            suspendLambda("Let;"),
            MethodTarget("Lz33;", "invoke", listOf("L", "L", "L", "L"), "Ljava/lang/Object;"),
            // Voice adverts.
            MethodTarget("Lzw;", "z0", returnType = "Z"),
            MethodTarget("Lqod;", "f", returnType = "Z"),
            MethodTarget("Lqw;", "j0", listOf("L", "L"), "Z"),
            MethodTarget("Lqw;", "k0", listOf("L"), "Z"),
            // Builds the playback snapshot whose premium flag mutes server audio campaigns
            // (`AudioAlertsService.tryToPlay` before).
            MethodTarget("Lbj3;", "e", listOf("Ljava/util/List;", "L"), "Ljava/lang/Object;"),
            // "More comfort, no ads" alert.
            MethodTarget("Ls8m;", "g", listOf("L"), "L"),
        ),
        mapStyle = MapStyleTarget(
            selector = MethodTarget("Ls6c;", "c", listOf("Ldac;", "Laac;"), "Ljava/lang/String;"),
            styleEnum = "Laac;",
        ),
        upsells = UpsellTargets(
            proAlert = MethodTarget("Lho0;", "e", listOf("L", "Ljava/lang/Object;"), "Ljava/lang/Object;"),
            proAlertModel = "Ln9g;",
            menuCard = MethodTarget("Lzf5;", "i", listOf("Ly3g;", "L", "I"), "V"),
            cardTitle = "Ly3g;->c:Lerj;",
            titleResource = "Lerj;->a:I",
            upsellTitle = 0x7f1408d5,
            historyPopup = MethodTarget("Lb7m;", "invoke", returnType = "Ljava/lang/Object;"),
            historyPopupButton = 0x7f141036,
        ),
    ),
)

private fun Method.strings(): List<String> =
    implementation?.instructions?.mapNotNull { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
    } ?: emptyList()

/** The method's generic signature (`dalvik.annotation.Signature`), joined into one string. */
private fun Method.genericSignature(): String =
    annotations.firstOrNull { it.type == "Ldalvik/annotation/Signature;" }
        ?.elements?.firstOrNull { it.name == "value" }
        ?.let { element -> (element.value as? ArrayEncodedValue)?.value }
        ?.joinToString("") { (it as? StringEncodedValue)?.value.orEmpty() }
        .orEmpty()

/**
 * Sponsored map POIs (Biedronka, KFC, petrol stations, workshops, ...).
 *
 * The POI-alert network responses (`MobilePoiAlertsResponseMessage` and its route variant) carry a list
 * of advertising POIs next to the regular alerts. Each one wraps an `AdvertisingPoi` with map, banner,
 * audio and stop formats, which the app turns into map pins, the "AdvertRoutePoi" route card, voice
 * adverts and "AdvertStopPoi" suggestions. Every consumer reads the list through one getter per response
 * class, so returning an empty list there removes them all at the source.
 *
 * Located by structure, not by obfuscated names: the list's element is a `Serializable` wrapper whose
 * `toString` starts with "AdvertPoi{", and the getter is the no-argument `List` method whose generic
 * signature names that wrapper.
 */
private fun BytecodePatchContext.blockAdvertPois() {
    val wrappers = mutableSetOf<String>()
    classDefForEach { classDef ->
        if ("Ljava/io/Serializable;" in classDef.interfaces &&
            classDef.methods.any { method ->
                method.name == "toString" && method.strings().any { it.startsWith("AdvertPoi{") }
            }
        ) {
            wrappers += classDef.type
        }
    }
    if (wrappers.isEmpty()) throw PatchException("Advert POI wrapper class not found")

    val getters = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.parameterTypes.isEmpty() &&
                method.returnType == "Ljava/util/List;" &&
                method.implementation != null &&
                method.genericSignature().let { signature -> wrappers.any { it in signature } }
            ) {
                getters += classDef to method
            }
        }
    }
    if (getters.isEmpty()) throw PatchException("No advert POI list getter found for $wrappers")

    getters.forEach { (classDef, method) ->
        mutableClassDefBy(classDef).methods.first {
            it.name == method.name && it.returnType == method.returnType && it.parameterTypes.isEmpty()
        }.replaceBody(
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object p0
                return-object p0
            """,
        )
    }
}

/** Removes the tiles that open the PRO screens from the home screen's service grid. */
private fun BytecodePatchContext.removeProTiles() {
    for (name in listOf("initGridAdapter", "onNewGridServicesData")) {
        methodFingerprint(GRID_SERVICES_FRAGMENT, name, listOf("Ljava/util/List;"), "V").method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $PRO_TILES->remove(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """,
        )
    }
}

/**
 * The "switch to PRO" banners (map settings, trip history and summary, gamification, the exit dialog
 * and so on) are filled from remote texts by a single builder. Every screen already handles it having
 * none, so the banner it builds is replaced with `null`.
 */
private fun BytecodePatchContext.removeProBanners(upsells: UpsellTargets) {
    val method = upsells.proAlert.fingerprint().method
    val instructions = method.instructions.toList()
    val creation = instructions.indexOfFirst {
        val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == upsells.proAlertModel && reference.name == "<init>"
    }
    if (creation < 0) throw PatchException("PRO banner creation not found")

    val register = (instructions[creation] as FiveRegisterInstruction).registerC
    method.addInstruction(creation + 1, "const/16 v$register, 0x0")
}

/**
 * Makes the side menu's premium card draw nothing when it is an upsell ("You're using the standard
 * version of the app" with "Enable PRO" or "Switch to PRO"). Active subscribers keep their card.
 */
private fun BytecodePatchContext.removeMenuUpsellCard(upsells: UpsellTargets) {
    val method = upsells.menuCard.fingerprint().method
    method.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, ${upsells.cardTitle}
            iget v0, v0, ${upsells.titleResource}
            const v1, ${upsells.upsellTitle}
            if-ne v0, v1, :draw
            return-void
        """,
        ExternalLabel("draw", method.getInstruction(0)),
    )
}

/**
 * Keeps the travel history from opening its paywall popup: the popup state it is about to set is
 * replaced with `null`, which is the state's value already.
 */
private fun BytecodePatchContext.removeHistoryPaywall(upsells: UpsellTargets) {
    val method = upsells.historyPopup.fingerprint().method
    val instructions = method.instructions.toList()
    val button = instructions.indexOfFirst {
        (it as? NarrowLiteralInstruction)?.narrowLiteral == upsells.historyPopupButton
    }
    if (button < 0) throw PatchException("Travel history paywall button not found")

    // The popup is the first object constructed with six arguments after its buttons.
    val popup = (button until instructions.size).firstOrNull { index ->
        val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        reference?.name == "<init>" && reference.parameterTypes.size == 6
    } ?: throw PatchException("Travel history paywall popup not found")

    val move = instructions.getOrNull(popup + 1)
    if (move?.opcode != Opcode.MOVE_OBJECT) throw PatchException("Unexpected travel history popup code")

    val register = (move as OneRegisterInstruction).registerA
    method.addInstruction(popup + 2, "const/16 v$register, 0x0")
}

private fun BytecodePatchContext.disableBannerService(service: AndroidBannerService) {
    methodFingerprint(ADVERT_SERVICE, "isAnyEntitlementsActive", returnType = "Z").method.replaceBody(
        """
            const/4 v0, 0x1
            return v0
        """,
    )

    val clearEvents = service.clearedEvents.joinToString("\n") { event ->
        """
            const-class p1, $event
            invoke-static {p1}, ${service.eventBus}->a(Ljava/lang/Class;)V
        """
    }
    methodFingerprint(ADVERT_SERVICE, "checkEntitlements", parameters = listOf("Z")).method.replaceBody(
        """
            $clearEvents
            new-instance p1, ${service.advertsDisabledEvent}
            invoke-direct {p1}, Ljava/lang/Object;-><init>()V
            const/4 v0, 0x1
            invoke-static {p1, v0}, ${service.eventBus}->e(Ljava/lang/Object;Z)V
            invoke-direct {p0}, $ADVERT_SERVICE->stopTimer()V
            return-void
        """,
    )
}

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove Yanosik ads",
    description = "Removes banner ads, splash/start adverts, voice adverts, sponsored map and route POIs " +
        "and \"Enable PRO\" upsells, and selects the ad-free map style.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YANOSIK)

    extendWith("extensions/extension.mpe")

    execute {
        val targets = targetsFor(targetsByVersion)

        // Banner service: always take the "adverts disabled" branch.
        when (val service = targets.bannerService) {
            is AndroidBannerService -> disableBannerService(service)
            is CoroutineBannerService ->
                service.checkEntitlements.fingerprint().method.addInstruction(0, "const/4 p1, 0x1")
        }

        // Banner fragments render nothing.
        for (fragment in listOf("dashboard/AdsDashboardMainFragment", "small/AdsSmallMainFragment")) {
            methodFingerprint(
                "Lpl/neptis/features/adsbanners/banners/$fragment;",
                "onCreateView",
                parameters = listOf(
                    "Landroid/view/LayoutInflater;",
                    "Landroid/view/ViewGroup;",
                    "Landroid/os/Bundle;",
                ),
                returnType = "Landroid/view/View;",
            ).method.replaceBody(
                """
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        }

        // Entitlement-gated advert code paths: forcing the check to `true` suppresses the advert.
        targets.premiumGates.forEach { gate ->
            gate.fingerprint().method.forceInstanceOfTrue(targets.entitlement)
        }

        // Sponsored POIs on the map and along the route.
        blockAdvertPois()

        // Map: always load the PRO ("no ads") style. Overriding the style argument at the selector
        // covers every map screen and does not depend on the remote `NO_ADS_MAP_STYLE` flag.
        targets.mapStyle?.let { mapStyle ->
            mapStyle.selector.fingerprint().method.addInstruction(
                0,
                "sget-object p1, ${mapStyle.styleEnum}->PRO:${mapStyle.styleEnum}",
            )
        }

        // "Enable PRO" upsells: the banners, the home grid tile, the side menu card, the settings row
        // and the travel history popup.
        targets.upsells?.let { upsells ->
            removeProBanners(upsells)
            removeProTiles()
            removeMenuUpsellCard(upsells)
            removeHistoryPaywall(upsells)
            // The settings' "Switch to PRO" row starts hidden; this observer is what shows it.
            methodFingerprint(
                "Lpl/neptis/features/settings/AppPreferenceActivity;",
                "setupNoAdvSection\$lambda\$0\$2",
                parameters = listOf("L", "L"),
            ).method.replaceBody(
                """
                    const/4 p0, 0x0
                    return-object p0
                """,
            )
        }

        // Settings: never show the "buy PRO" upsell.
        targets.settingsUpsell.fingerprint().method.replaceBody(
            """
                return-void
            """,
        )
    }
}
