// patches/src/main/kotlin/app/zaxor/patches/brave/perf/BravePerfAndTabsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Brave Performance, Tabs & Display patches (6 verified patches)
// Portions derived from dh6k/morphe-patches, kveld9/kveld-morphe-patches & heval99/Heval-Morphe-Patches (GPL-3.0).

package app.zaxor.patches.brave.perf

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.brave.settings.braveSettingsMenuPatch
import app.zaxor.patches.brave.shared.BraveConstants.CATEGORY_PERF
import app.zaxor.patches.brave.shared.BraveConstants.COMPATIBILITY_BRAVE_ALL
import app.zaxor.patches.brave.shared.BraveConstants.HOOKS_CLASS
import app.zaxor.patches.brave.shared.BraveFeatureId
import app.zaxor.patches.brave.shared.braveFieldRef
import app.zaxor.patches.brave.shared.braveLocalRegisterCount
import app.zaxor.patches.brave.shared.braveMethodRef
import app.zaxor.patches.brave.shared.hookBraveEarlyReturnBool
import app.zaxor.patches.brave.shared.markBraveFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import org.w3c.dom.Element

private const val PARTNER_CLASS = "Lorg/chromium/chrome/browser/partnercustomizations/PartnerBrowserCustomizations;"
private const val WINDOW_ANDROID = "Lorg/chromium/ui/base/WindowAndroid;"

// 1. Startup Performance Optimization (Zero-I/O PartnerBrowserCustomizations + extractNativeLibs=true)
@Suppress("unused")
val braveStartupPerfPatch = patch(
    name = "Startup performance optimization",
    description = "Eliminates unused OEM/carrier partner startup I/O, ThreadPool waits, and 10s timeouts in PartnerBrowserCustomizations while draining callbacks immediately (GPL-3.0 credit: dh6k/morphe-patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PERF)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.STARTUP_PERF_OPT)

        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:extractNativeLibs", "true")
        }

        val initFp = Fingerprint(
            definingClass = PARTNER_CLASS,
            returnType = "V",
            parameters = listOf("Landroid/content/Context;"),
            strings = listOf(
                "Chrome.Homepage.PartnerCustomizedDefaultGurl",
                "Chrome.Homepage.PartnerCustomizedDefaultUri",
            ),
        )
        val initMatch = initFp.matchOrNull()
            ?: throw PatchException("Brave: PartnerBrowserCustomizations.initializeAsync not found.")
        val boolField = initMatch.originalClassDef.fields.firstOrNull { it.type == "Ljava/lang/Boolean;" }?.name ?: "b"
        val initMethod = initMatch.method
        if (initMethod.braveLocalRegisterCount() >= 1) {
            val orig = initMethod.getInstruction(0)
            initMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->isStartupPerfActive()Z
                    move-result v0
                    if-eqz v0, :partner_init_stock
                    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    iput-object v0, p0, $PARTNER_CLASS->$boolField:Ljava/lang/Boolean;
                    return-void
                """.trimIndent(),
                ExternalLabel("partner_init_stock", orig),
            )
        }

        Fingerprint(
            definingClass = PARTNER_CLASS,
            returnType = "V",
            parameters = listOf("Ljava/lang/Runnable;"),
            strings = listOf("setOnInitializeAsyncFinished"),
        ).methodOrNull?.let { m ->
            if (m.braveLocalRegisterCount() >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isStartupPerfActive()Z
                        move-result v0
                        if-eqz v0, :partner_cb_stock
                        if-eqz p1, :partner_cb_ret
                        invoke-interface { p1 }, Ljava/lang/Runnable;->run()V
                        :partner_cb_ret
                        return-void
                    """.trimIndent(),
                    ExternalLabel("partner_cb_stock", orig),
                )
            }
        }

        Fingerprint(
            definingClass = PARTNER_CLASS,
            name = "isIncognitoDisabled",
            returnType = "Z",
            parameters = emptyList(),
        ).methodOrNull?.let { m ->
            hookBraveEarlyReturnBool(m, "isStartupPerfActive", false)
        }
    }
}

// 2. Stop Background Sync Wakeups
@Suppress("unused")
val braveStopBackgroundWakeupsPatch = patch(
    name = "Stop background sync wakeups",
    description = "Live-toggleable disabling of Chromium background sync launch tasks when Brave is idle (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PERF)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.STOP_BACKGROUND_WAKEUPS)
        var hooked = 0

        Fingerprint(
            returnType = "Z",
            parameters = emptyList(),
            strings = listOf("BackgroundSync.LaunchTask.PlayServicesAvailable"),
        ).methodOrNull?.let { m ->
            hookBraveEarlyReturnBool(m, "isStopBackgroundWakeupsActive", true)
            hooked++
        }

        Fingerprint(
            definingClass = "Lorg/chromium/chrome/browser/background_sync/BackgroundSyncBackgroundTaskScheduler;",
            name = "scheduleOneOffTask",
            returnType = "Z",
            parameters = listOf("I", "J"),
        ).methodOrNull?.let { m ->
            hookBraveEarlyReturnBool(m, "isStopBackgroundWakeupsActive", false)
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Brave: BackgroundSync launch/scheduler checker not found.")
        }
    }
}

// 3. Keep All Tabs Loaded (Preserve Active Tab on Reopen)
@Suppress("unused")
val braveKeepTabsLoadedPatch = patch(
    name = "Keep all tabs loaded",
    description = "Live-toggleable prevention of Brave opening a blank NTP over your active tab after background inactivity (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PERF)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.KEEP_TABS_LOADED)
        val m = Fingerprint(
            definingClass = "Lorg/chromium/chrome/browser/ChromeTabbedActivity;",
            returnType = "Z",
            parameters = emptyList(),
            strings = listOf(
                "brave_new_tab_page_opening_screen",
                "brave_show_recent_tabs_snackbar",
            ),
        ).methodOrNull ?: throw PatchException("Brave: ChromeTabbedActivity opening-screen override not found.")
        hookBraveEarlyReturnBool(m, "isKeepTabsLoadedActive", false)
    }
}

// 4. Close Tab In Group Order
@Suppress("unused")
val braveCloseTabGroupOrderPatch = patch(
    name = "Close tab in group order",
    description = "Live-toggleable pre-selection of the previous tab in the same tab group when closing the active tab (GPL-3.0 credit: kveld9/kveld-morphe-patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PERF)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.CLOSE_TAB_GROUP_ORDER)
        val m = Fingerprint(
            definingClass = "Lorg/chromium/chrome/browser/tabmodel/TabCollectionTabModelImpl;",
            parameters = listOf(
                "Ljava/util/List;",
                "Lorg/chromium/chrome/browser/tab/Tab;",
                "I",
                "Z",
                "I",
                "I",
            ),
            returnType = "V",
        ).methodOrNull ?: throw PatchException("Brave: TabCollectionTabModelImpl close-tab convergence method not found.")
        m.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $HOOKS_CLASS->preselectPreviousTabInGroup(Ljava/lang/Object;Ljava/util/List;)V",
        )
    }
}

// 5. AMOLED Black Theme (Runtime Dark Surface Remapper)
@Suppress("unused")
val braveAmoledBlackThemePatch = patch(
    name = "AMOLED black theme",
    description = "Live-toggleable dark-mode color remapper turning charcoal browser surfaces into true #000000 AMOLED black and #0C0C0E elevated cards while keeping light themes & accents intact (GPL-3.0 credit: heval99/Heval-Morphe-Patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PERF)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.AMOLED_BLACK_THEME)
        val resolver = Fingerprint(
            returnType = "I",
            parameters = listOf("L", "Landroid/util/TypedValue;"),
            custom = { method, _ ->
                AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.implementation?.instructions?.any { insn ->
                        val ref = insn.braveMethodRef()
                        ref != null && ref.definingClass == "Landroid/content/Context;" && ref.name == "getColor"
                    } == true
            },
        ).methodOrNull ?: throw PatchException("Brave: Theme color resolver (Context, TypedValue)I not found.")

        val returns = resolver.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }
        if (returns.isEmpty()) throw PatchException("Brave: Theme color resolver has no return instruction.")
        returns.asReversed().forEach { (idx, insn) ->
            val reg = (insn as OneRegisterInstruction).registerA
            if (reg < 16) {
                resolver.addInstructions(
                    idx,
                    """
                        invoke-static { v$reg }, $HOOKS_CLASS->amoledRemap(I)I
                        move-result v$reg
                    """.trimIndent(),
                )
            }
        }
        resolver.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $HOOKS_CLASS->amoledEnter(Landroid/content/Context;)V",
        )
    }
}

// 6. Force Max Refresh Rate (WindowAndroid.setPreferredRefreshRate)
@Suppress("unused")
val braveForceMaxRefreshRatePatch = patch(
    name = "Force max refresh rate",
    description = "Live-toggleable display mode selector forcing Chromium WindowAndroid to run at your screen's highest native-resolution refresh rate (90/120/144Hz) (GPL-3.0 credit: heval99/Heval-Morphe-Patches).",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_PERF)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.FORCE_MAX_REFRESH_RATE)
        val method = Fingerprint(
            definingClass = WINDOW_ANDROID,
            returnType = "V",
            parameters = listOf("F"),
            filters = listOf(string("Refresh rate not supported", StringComparisonType.STARTS_WITH)),
        ).methodOrNull ?: throw PatchException("Brave: WindowAndroid.setPreferredRefreshRate(F)V not found.")

        val insns = method.instructions.toList()
        val modesField = insns.firstNotNullOfOrNull { insn ->
            val f = insn.braveFieldRef()
            if (insn.opcode == Opcode.IGET_OBJECT && f?.definingClass == WINDOW_ANDROID && f.type == "Ljava/util/ArrayList;") f else null
        } ?: throw PatchException("Brave: WindowAndroid supported-modes ArrayList field not found.")
        val windowGetter = insns.firstNotNullOfOrNull { insn ->
            val m = insn.braveMethodRef()
            if (insn.opcode == Opcode.INVOKE_VIRTUAL && m?.definingClass == WINDOW_ANDROID &&
                m.returnType == "Landroid/view/Window;" && m.parameterTypes.isEmpty()
            ) m else null
        } ?: throw PatchException("Brave: WindowAndroid.getWindow() method not found.")

        if (method.braveLocalRegisterCount() < 2) {
            throw PatchException("Brave: WindowAndroid.setPreferredRefreshRate lacks 2 local registers.")
        }
        val orig = method.getInstruction(0)
        method.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, ${ReferenceUtil.getReferenceString(modesField)}
                invoke-virtual/range { p0 .. p0 }, ${ReferenceUtil.getReferenceString(windowGetter)}
                move-result-object v1
                invoke-static { v1, v0 }, $HOOKS_CLASS->applyMaxRefreshRate(Landroid/view/Window;Ljava/util/List;)Z
                move-result v0
                if-eqz v0, :brave_rr_stock
                return-void
            """.trimIndent(),
            ExternalLabel("brave_rr_stock", orig),
        )
    }
}
