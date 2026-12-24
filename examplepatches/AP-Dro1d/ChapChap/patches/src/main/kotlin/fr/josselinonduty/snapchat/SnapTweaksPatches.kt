package fr.josselinonduty.snapchat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import fr.josselinonduty.snapchat.core.spoofSignaturePatch
import fr.josselinonduty.snapchat.ui.chatRowHookPatch
import fr.josselinonduty.snapchat.ui.tabListHookPatch

/**
 * Core SnapTweaks patch. Merges the extension DEX, injects the runtime chat-row and tab hooks and
 * registers the alarm receivers used by the daily background Auto-Snap/Auto-Message scheduler.
 */
private const val SNAP_TWEAKS_ACTIVITY = "fr.josselinonduty.snapchat.ui.SnapTweaksActivity"
private const val PHOTO_SNAP_ACTIVITY = "fr.josselinonduty.snapchat.ui.PhotoSnapActivity"
private const val SNAP_FILES_PROVIDER = "fr.josselinonduty.snapchat.ui.SnapFilesProvider"
private const val STEALTH_ALIAS = "fr.josselinonduty.snapchat.ui.StealthMainAlias"
private const val HEADLESS_SNAP_SERVICE = "fr.josselinonduty.snapchat.tools.HeadlessSnapService"
private const val AUTO_SPOTLIGHT_RECEIVER = "fr.josselinonduty.snapchat.tools.AutoSpotlightReceiver"
private const val AUTO_SPOTLIGHT_SERVICE = "fr.josselinonduty.snapchat.tools.AutoSpotlightService"
private const val AUTO_SNAP_SERVICE = "fr.josselinonduty.snapchat.tools.AutoSnapService"
private const val MESSAGE_REMINDER_RECEIVER = "fr.josselinonduty.snapchat.tools.MessageReminderReceiver"
private const val AUTO_SPOTLIGHT_ACTION = "fr.josselinonduty.snapchat.action.AUTO_SPOTLIGHT_RUN"
private const val TRAVEL_SCHEDULE_RECEIVER = "fr.josselinonduty.snapchat.travel.TravelScheduleReceiver"
private const val TRAVEL_SCHEDULE_ACTION = "fr.josselinonduty.snapchat.action.TRAVEL_SCHEDULE"

val snapTweaksCorePatch = patch(
    name = "SnapTweaks Menu",
    description = "Safe: Adds the SnapTweaks glass control panel with runtime switches, appearance/SnapGlass " +
        "settings, Fake Traveler, Ghost receipts, SnapVault browser, Auto-Snap scheduler hooks and web " +
        "tools. Opens in-app from the gear injected next to Snapchat's header search icon (hollowify-style, " +
        "no launcher icon, no floating overlay).",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(spoofSignaturePatch, tabListHookPatch, chatRowHookPatch)
    extendWith("extensions/snapchat.mpe")

    execute {
        fun safeClass(type: String) =
            try { mutableClassDefBy(type) } catch (t: Throwable) { null }

        addManifestMeta(META_PREFIX + "menu")

        // ChapChap Section 2: Settings V3 footer callback. xyo0.c() is inlined into
        // SettingsFragmentV3.Y, so hook the call site immediately after invoke-virtual xyo0.c().
        try {
            val settingsFragment = safeClass("Lcom/snap/settings/core/ui/SettingsFragmentV3;")
            val yMethod = settingsFragment?.methods?.firstOrNull { it.name == "Y" && it.implementation != null }
            val impl = yMethod?.implementation
            if (impl != null) {
                for (i in 0 until impl.instructions.count()) {
                    val insn = impl.instructions[i]
                    val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                    if (ref is com.android.tools.smali.dexlib2.iface.reference.MethodReference
                        && (ref.definingClass == "Lxyo0;" || ref.definingClass == "Lxaq0;")
                        && ref.name == "c" && ref.parameterTypes.isEmpty()) {
                        val reg = when (insn) {
                            is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction -> insn.registerC
                            is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction -> insn.startRegister
                            else -> (insn as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA ?: 7
                        }
                        yMethod.addInstructions(
                            i + 1,
                            "invoke-static {v$reg}, Lfr/josselinonduty/snapchat/Hooks;->onSettingsViewModelReady(Ljava/lang/Object;)V",
                        )
                        println("ChapChapPatch: Settings V3 footer hook installed (" + ref.definingClass + ".c reg=" + reg + ")")
                        break
                    }
                }
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Settings V3 footer hook skipped: " + t.message)
        }

        // ChapChap custom account switcher: force the official one-tap "Save Login Info on your device"
        // checkbox off and apply ChapChap login cleanup as soon as LoginFragment binds its view.
        // 14.37.0.56 binds in t1(View, Bundle); 14.33.1.0 used r1(View, Bundle). Legacy o1() is a fallback.
        try {
            val loginDesc = "Lcom/snap/identity/loginsignup/ui/pages/login/LoginFragment;"
            val loginRo = classDefByOrNull(loginDesc)
            val loginFragment = mutableClassDefByOrNull(loginDesc)
            val loginRoBind = loginRo?.methods?.firstOrNull { m ->
                m.implementation != null && (m.name == "t1" || m.name == "r1") && m.returnType == "V"
                    && m.parameterTypes.size == 2
                    && m.parameterTypes[0].toString() == "Landroid/view/View;"
                    && m.parameterTypes[1].toString() == "Landroid/os/Bundle;"
            }
            val loginBind = if (loginFragment == null) null else if (loginRoBind != null) {
                loginFragment.methods.firstOrNull { m ->
                    m.name == loginRoBind.name && m.parameterTypes.size == 2
                        && m.parameterTypes[0].toString() == "Landroid/view/View;"
                        && m.parameterTypes[1].toString() == "Landroid/os/Bundle;"
                }
            } else {
                loginFragment.methods.firstOrNull { it.name == "o1" && it.parameterTypes.isEmpty() }
            }
            if (loginBind != null) {
                // t1 in 14.37 has 37 registers, so p0 is above v15: /range is required for inline smali.
                loginBind.addInstructions(
                    0,
                    "invoke-static/range {p0 .. p0}, Lfr/josselinonduty/snapchat/Hooks;->forceDisableOneTapOptIn(Ljava/lang/Object;)V",
                )
                println("ChapChapPatch: Login branding hook installed (" + loginBind.name + ")")
            } else {
                println("ChapChapPatch: Login branding hook skipped (no bind method)")
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Login opt-in hook skipped: " + t.message)
        }

        // ChapChap branding/login cleanup: customise SplashFragmentV2 landing page after its view binds.
        try {
            val splashFragment = safeClass("Lcom/snap/identity/loginsignup/ui/pages/splash/SplashFragmentV2;")
            // 14.37.0.56 binds the landing page in t1(View, Bundle); older 14.33 builds used r1.
            val splashBind = splashFragment?.methods?.firstOrNull { m ->
                (m.name == "t1" || m.name == "r1") && m.returnType == "V" && m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString() == "Landroid/view/View;" &&
                    m.parameterTypes[1].toString() == "Landroid/os/Bundle;" && m.implementation != null
            }
            if (splashBind != null) {
                splashBind.addInstructions(
                    0,
                    "invoke-static {p0}, Lfr/josselinonduty/snapchat/Hooks;->customiseSplashScreen(Ljava/lang/Object;)V",
                )
                println("ChapChapPatch: Splash branding hook installed (" + splashBind.name + ")")
            } else {
                println("ChapChapPatch: Splash branding hook skipped (no View/Bundle bind method)")
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Splash hook skipped: " + t.message)
        }

        // Settings row view-model click listener proxy (logout row -> ChapChap switcher).
        try {
            val settingsRowClass = safeClass("Ltgs0;")
            val settingsRowCtor = settingsRowClass?.methods?.firstOrNull {
                it.name == "<init>" && it.parameterTypes.size == 9
                    && it.parameterTypes[7].toString() == "Landroid/view/View\$OnClickListener;"
                    && it.implementation != null
            }
            if (settingsRowCtor != null) {
                settingsRowCtor.addInstructions(
                    0,
                    "invoke-static {p7}, Lfr/josselinonduty/snapchat/Hooks;->filterSettingsRowClickListener(Landroid/view/View\$OnClickListener;)Landroid/view/View\$OnClickListener;\n" +
                        "move-result-object p7",
                )
            } else {
                println("ChapChapPatch: " + "Settings row model not found on this Snapchat build; logout proxy skipped")
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Settings logout proxy skipped: " + t.message)
        }

        // Native action-sheet models:
        //   14.33.1.0: e5u0 = MainActionSheetModel, f5u0 = NestedActionSheet.
        //   14.37.0.56: tnv0 = MainActionSheetModel, unv0 = NestedActionSheet.
        for (clsName in listOf("Le5u0;", "Lf5u0;", "Ltnv0;", "Lunv0;")) {
            try {
                val actionSheetClass = safeClass(clsName) ?: continue
                val looksRight = actionSheetClass.fields.any {
                    it.name == "a" && it.type.startsWith("Ljava/util/")
                }
                if (!looksRight) continue
                println("ChapChapPatch: action sheet hook installing on " + clsName)
                actionSheetClass.methods
                    .filter { it.name == "<init>" && it.implementation != null }
                    .forEach { ctor ->
                        val last = ctor.implementation!!.instructions.count() - 1
                        ctor.addInstructions(
                            last,
                            "invoke-static/range {p0 .. p0}, Lfr/josselinonduty/snapchat/Hooks;->onChatOptionsSheetBuilt(Ljava/lang/Object;)V",
                        )
                    }
            } catch (t: Throwable) {
                println("ChapChapPatch: " + "Action sheet hook skipped (" + clsName + "): " + t.message)
            }
        }
        try {
            val sheetRenderer = safeClass("Lo5u0;")?.methods?.firstOrNull {
                it.name == "g" && it.parameterTypes.size == 1 && it.implementation != null
            }
            if (sheetRenderer != null) {
                sheetRenderer.addInstructions(
                    0,
                    "invoke-static {p1}, Lfr/josselinonduty/snapchat/Hooks;->onChatOptionsSheetBuilt(Ljava/lang/Object;)V",
                )
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Action sheet renderer hook skipped: " + t.message)
        }

        // Valdi friend action sheet (long-press a chat row).
        try {
            val actionSheetListBuilder = safeClass("Lg9b1;")?.methods?.firstOrNull {
                it.name == "b" && it.parameterTypes.size == 1
                    && it.parameterTypes[0].toString() == "Ljava/util/List;" && it.implementation != null
            }
            if (actionSheetListBuilder != null) {
                actionSheetListBuilder.addInstructions(
                    0,
                    "invoke-static {p0}, Lfr/josselinonduty/snapchat/Hooks;->onNativeActionSheetList(Ljava/lang/Object;)V",
                )
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Valdi action sheet list hook skipped: " + t.message)
        }
        try {
            val friendActionDispatcher = safeClass("Lsgk0;")?.methods?.firstOrNull {
                it.name == "d" && it.parameterTypes.size == 1 && it.returnType == "V" && it.implementation != null
            }
            if (friendActionDispatcher != null) {
                friendActionDispatcher.addInstructions(
                    0,
                    """
                        invoke-static {p0, p1}, Lfr/josselinonduty/snapchat/Hooks;->onFriendActionMenuAction(Ljava/lang/Object;Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :snaptweaks_friend_action_cont
                        return-void
                        :snaptweaks_friend_action_cont
                        nop
                    """,
                )
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Friend action dispatcher hook skipped: " + t.message)
        }

        // Valdi host runtime capture (for in-host Valdi subscreen routing).
        // 14.33.1.0: Low51.p(...); 14.37.0.56: runtime p(ValdiRootView,String,Object,Object,...)
        // appears on b081/ej4/spr0 (and the ro00 interface). Hook every concrete 7-arg p method.
        try {
            val valdiTargets = LinkedHashSet<String>()
            val oldRuntime = safeClass("Low51;")
            if (oldRuntime?.methods?.any { it.name == "p" && it.parameterTypes.size == 7 && it.returnType == "V" } == true) {
                valdiTargets.add("Low51;")
            }
            classDefForEach { cd ->
                if (!cd.type.startsWith("Lfr/josselinonduty/") && !valdiTargets.contains(cd.type)) {
                    val hit = cd.methods.any { m ->
                        m.name == "p" && m.returnType == "V" && m.parameterTypes.size == 7 &&
                            m.parameterTypes[0] == "Lcom/snap/valdi/views/ValdiRootView;" && m.implementation != null
                    }
                    if (hit) valdiTargets.add(cd.type)
                }
            }
            for (type in valdiTargets) {
                val cls = safeClass(type) ?: continue
                cls.methods.filter {
                    it.name == "p" && it.returnType == "V" && it.parameterTypes.size == 7 && it.implementation != null
                }.forEach { m ->
                    m.addInstructions(
                        0,
                        "invoke-static {p0, p1, p2}, Lfr/josselinonduty/snapchat/Hooks;->onValdiRootAttach(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
                    )
                    println("ChapChapPatch: Valdi runtime hook installed on " + type)
                }
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Valdi runtime hook skipped: " + t.message)
        }

        // BC31: chat-feed row text layers title alias mapping.
        try {
            val feedRowBindText = safeClass("Lm0w;")?.methods?.firstOrNull {
                it.name == "P" && it.parameterTypes.size == 1 && it.returnType == "V" && it.implementation != null
            }
            if (feedRowBindText != null) {
                feedRowBindText.addInstructions(
                    0,
                    "invoke-static {p1}, Lfr/josselinonduty/snapchat/UiChatList;->prepareFeedAlias(Ljava/lang/Object;)V",
                )
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Feed alias hook skipped: " + t.message)
        }

        // BC53: Compose chat-header call buttons confirm gate.
        try {
            val callButtonsPresenter = safeClass("Le59;")?.methods?.firstOrNull {
                it.name == "c" && it.parameterTypes.size == 1 && it.returnType == "V" && it.implementation != null
            }
            if (callButtonsPresenter != null) {
                callButtonsPresenter.addInstructions(
                    0,
                    """
                        invoke-static {p0, p1}, Lfr/josselinonduty/snapchat/Hooks;->onCallButtonsPresenterAction(Ljava/lang/Object;Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :snaptweaks_call_header_cont
                        return-void
                        :snaptweaks_call_header_cont
                        nop
                    """,
                )
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Call header hook skipped: " + t.message)
        }

        // Native string resource used by the Valdi action-sheet item.
        try {
            resourceXml("res/values/strings.xml").use { strings ->
                val existing = strings.resourceOrNull("string/snaptweaks_auto_streak")
                if (existing != null) {
                    existing.text = "Auto Snap Streak"
                } else {
                    strings.root.appendChild("string") {
                        setAttribute("name", "snaptweaks_auto_streak")
                        text = "Auto Snap Streak"
                    }
                }
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Auto Snap Streak string resource skipped: " + t.message)
        }

        // App appearance controller: guard by the expected Completable c(theme) method.
        try {
            val appearanceClass = safeClass("Lmv2;")
            val looksRight = appearanceClass?.methods?.any {
                it.name == "c" && it.parameterTypes.size == 1
                    && it.returnType == "Lio/reactivex/rxjava3/core/Completable;"
            } == true
            if (appearanceClass != null && looksRight) {
                appearanceClass.methods
                    .filter { it.name == "<init>" && it.implementation != null }
                    .forEach { ctor ->
                        val last = ctor.implementation!!.instructions.count() - 1
                        ctor.addInstructions(
                            last,
                            "invoke-static/range {p0 .. p0}, Lfr/josselinonduty/snapchat/Hooks;->onAppearanceControllerBuilt(Ljava/lang/Object;)V",
                        )
                    }
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Appearance controller hook skipped: " + t.message)
        }

        // Headless photo Snap engine: guard each target by its 14.33 method shape.
        try {
            val mediaManagerClass = safeClass("Ln1a0;")
            val looksRight = mediaManagerClass?.methods?.any {
                it.name == "A" && it.parameterTypes.size == 4 && it.implementation != null
            } == true
            if (mediaManagerClass != null && looksRight) {
                mediaManagerClass.methods
                    .filter { it.name == "<init>" && it.implementation != null }
                    .forEach { ctor ->
                        val last = ctor.implementation!!.instructions.count() - 1
                        ctor.addInstructions(
                            last,
                            "invoke-static/range {p0 .. p0}, Lfr/josselinonduty/snapchat/Hooks;->onMediaPackageManagerBuilt(Ljava/lang/Object;)V",
                        )
                    }
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Media manager hook skipped: " + t.message)
        }
        // 14.37.0.56: oaa0 = MediaPackageManagerImpl (same method shapes as 14.33 n1a0).
        try {
            val mediaManager1437 = safeClass("Loaa0;")
            val looksRight = mediaManager1437?.methods?.any {
                it.name == "A" && it.parameterTypes.size == 4 && it.implementation != null
            } == true && mediaManager1437.methods.any {
                it.name == "m" && it.parameterTypes.size == 1 && it.returnType == "Z" && it.implementation != null
            }
            if (mediaManager1437 != null && looksRight) {
                mediaManager1437.methods
                    .filter { it.name == "<init>" && it.implementation != null }
                    .forEach { ctor ->
                        val last = ctor.implementation!!.instructions.count() - 1
                        ctor.addInstructions(
                            last,
                            "invoke-static/range {p0 .. p0}, Lfr/josselinonduty/snapchat/Hooks;->onMediaPackageManagerBuilt(Ljava/lang/Object;)V",
                        )
                    }
                println("ChapChapPatch: media package manager 14.37 hook installed on oaa0")
            } else {
                println("ChapChapPatch: media package manager 14.37 hook skipped (shape mismatch)")
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Media manager 14.37 hook skipped: " + t.message)
        }
        try {
            val callSiteClass = safeClass("Lak4;")
            val looksRight = callSiteClass?.methods?.any {
                it.name == "a" && it.parameterTypes.size == 1
                    && it.parameterTypes[0].toString() == "Ljava/lang/String;" && it.implementation != null
            } == true
            if (callSiteClass != null && looksRight) {
                callSiteClass.methods
                    .filter { it.name == "<init>" && it.parameterTypes.size == 2 && it.implementation != null }
                    .forEach { ctor ->
                        val last = ctor.implementation!!.instructions.count() - 1
                        ctor.addInstructions(
                            last,
                            "invoke-static/range {p0 .. p1}, Lfr/josselinonduty/snapchat/Hooks;->onCallSiteBuilt(Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                    }
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Call site hook skipped: " + t.message)
        }
        // 14.37.0.56: c35 = callsite context (equiv. of 14.33 ak4). Capture any c35 instance.
        try {
            val callSite1437 = safeClass("Lc35;")
            val looksRight = callSite1437?.methods?.any {
                it.name == "e" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" && it.implementation != null
            } == true && callSite1437.methods.any {
                it.name == "a" && it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Ljava/lang/String;"
            }
            if (callSite1437 != null && looksRight) {
                callSite1437.methods
                    .filter { it.name == "<init>" && it.implementation != null }
                    .forEach { ctor ->
                        val last = ctor.implementation!!.instructions.count() - 1
                        ctor.addInstructions(
                            last,
                            "invoke-static {p0}, Lfr/josselinonduty/snapchat/Hooks;->onCallSiteBuilt1437(Ljava/lang/Object;)V",
                        )
                    }
                println("ChapChapPatch: call site 14.37 hook installed on c35")
            } else {
                println("ChapChapPatch: call site 14.37 hook skipped (shape mismatch)")
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Call site 14.37 hook skipped: " + t.message)
        }
        try {
            val resolverClass = safeClass("Lyba0;")
            val looksRight = resolverClass?.methods?.any {
                it.name == "c" && it.parameterTypes.size == 1
                    && it.parameterTypes[0].toString() == "Ljava/lang/String;" && it.implementation != null
            } == true
            if (resolverClass != null && looksRight) {
                resolverClass.methods
                    .filter { it.name == "<init>" && it.implementation != null }
                    .forEach { ctor ->
                        val last = ctor.implementation!!.instructions.count() - 1
                        ctor.addInstructions(
                            last,
                            "invoke-static/range {p0 .. p0}, Lfr/josselinonduty/snapchat/Hooks;->onMediaResolverBuilt(Ljava/lang/Object;)V",
                        )
                    }
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Media resolver hook skipped: " + t.message)
        }
        // 14.37.0.56: vla0 = UploadMediaManager:MediaResolver (equiv. of 14.33 yba0).
        try {
            val resolver1437 = safeClass("Lvla0;")
            val looksRight = resolver1437?.methods?.any {
                it.name == "c" && it.parameterTypes.size == 1
                    && it.parameterTypes[0].toString() == "Ljava/lang/String;"
                    && it.returnType == "Lio/reactivex/rxjava3/core/Single;" && it.implementation != null
            } == true
            if (resolver1437 != null && looksRight) {
                resolver1437.methods
                    .filter { it.name == "<init>" && it.implementation != null }
                    .forEach { ctor ->
                        val last = ctor.implementation!!.instructions.count() - 1
                        ctor.addInstructions(
                            last,
                            "invoke-static/range {p0 .. p0}, Lfr/josselinonduty/snapchat/Hooks;->onMediaResolverBuilt(Ljava/lang/Object;)V",
                        )
                    }
                println("ChapChapPatch: media resolver 14.37 hook installed on vla0")
            } else {
                println("ChapChapPatch: media resolver 14.37 hook skipped (shape mismatch)")
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Media resolver 14.37 hook skipped: " + t.message)
        }

        // Upload pipeline diagnostics on Snapchat's UploadDelegate (g051).
        try {
            val uploaderClass = safeClass("Lg051;")
            val looksRight = uploaderClass?.methods?.any {
                it.name == "uploadMedia" && it.parameterTypes.size == 3 && it.implementation != null
            } == true
            if (uploaderClass != null && looksRight) {
                uploaderClass.methods
                    .filter { it.name == "uploadMedia" && it.parameterTypes.size == 3 && it.implementation != null }
                    .forEach { m ->
                        m.addInstructions(
                            0,
                            "invoke-static/range {p1 .. p3}, Lfr/josselinonduty/snapchat/Hooks;->onUploadMedia(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                    }
                uploaderClass.methods
                    .filter { it.name == "n" && it.parameterTypes.size == 2 && it.implementation != null }
                    .filter { !it.parameterTypes[0].toString().contains("Upload") }
                    .forEach { m ->
                        m.addInstructions(
                            0,
                            "invoke-static/range {p1 .. p2}, Lfr/josselinonduty/snapchat/Hooks;->onUploadError(Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                    }
                uploaderClass.methods
                    .filter { it.name == "i" && it.parameterTypes.size == 3 && it.implementation != null }
                    .forEach { m ->
                        m.addInstructions(
                            0,
                            "invoke-static/range {p0 .. p1}, Lfr/josselinonduty/snapchat/Hooks;->onUploadAbort(Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                    }
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "Uploader hook skipped: " + t.message)
        }

        // BC13: chat view contextual jump-to-earliest bar.
        try {
            val chatFragment = safeClass("Lcom/snap/messaging/chat/ChatFragment;")
            val viewCreated = chatFragment?.methods?.firstOrNull {
                it.name == "r1" && it.parameterTypes.size == 2 && it.returnType == "V" && it.implementation != null
            }
            if (viewCreated != null) {
                viewCreated.addInstructions(
                    0,
                    "invoke-static {p0, p1}, Lfr/josselinonduty/snapchat/Hooks;->onChatFragmentView(Ljava/lang/Object;Landroid/view/View;)V",
                )
            }
        } catch (t: Throwable) {
            println("ChapChapPatch: " + "ChatFragment view hook skipped: " + t.message)
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val app = manifest.elements("application").first()

            // Internal activity host for the panel (hollowify-style in-app menu). No MAIN/LAUNCHER
            // intent-filter: SnapTweaks is not a separate launcher app; the UI is opened from the
            // gear injected into Snapchat's chat header (MenuGear).
            if (app.children("activity").none { it.attribute("android:name") == SNAP_TWEAKS_ACTIVITY }) {
                app.appendChild("activity") {
                    setAttribute("android:name", SNAP_TWEAKS_ACTIVITY)
                    setAttribute("android:label", "SnapTweaks")
                    setAttribute("android:exported", "true")
                    setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                    setAttribute("android:taskAffinity", "fr.josselinonduty.snapchat.tweaks")
                    setAttribute("android:excludeFromRecents", "true")
                    setAttribute("android:launchMode", "singleTop")
                }
            }

            // Virtual-display Photo Snap engine: Android refuses to place an untrusted-display
            // activity unless it opts into embedding (allowEmbedded) and the caller has a window
            // on that display (we show a Presentation on our own VirtualDisplay).
            app.children("activity").firstOrNull { it.attribute("android:name") == "com.snap.mushroom.MainActivity" }
                ?.setAttribute("android:allowEmbedded", "true")

            // Invisible-window engine: a translucent alias of MainActivity in its own task. The
            // runner sets the window alpha to 0 on resume, so Snapchat's real camera/lens UI runs
            // without drawing over the app underneath; the task is removed when the run finishes.
            if (app.children("activity-alias").none { it.attribute("android:name") == STEALTH_ALIAS }) {
                app.appendChild("activity-alias") {
                    setAttribute("android:name", STEALTH_ALIAS)
                    setAttribute("android:targetActivity", "com.snap.mushroom.MainActivity")
                    setAttribute("android:exported", "false")
                    setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                    setAttribute("android:launchMode", "singleTop")
                    setAttribute("android:excludeFromRecents", "true")
                    setAttribute("android:taskAffinity", "fr.josselinonduty.snapchat.stealth")
                    setAttribute("android:resizeableActivity", "true")
                }
            }

            // Headless photo Snap camera foreground service (camera type, no Activity/UI).
            if (app.children("service").none { it.attribute("android:name") == HEADLESS_SNAP_SERVICE }) {
                app.appendChild("service") {
                    setAttribute("android:name", HEADLESS_SNAP_SERVICE)
                    setAttribute("android:exported", "false")
                    setAttribute("android:foregroundServiceType", "camera")
                }
            }
            val fgsCamera = "android.permission.FOREGROUND_SERVICE_CAMERA"
            if (root.children("uses-permission").none { it.attribute("android:name") == fgsCamera }) {
                root.insertChild(app.index, "uses-permission") {
                    setAttribute("android:name", fgsCamera)
                }
            }
            // BC51 saved-audio mini player: read Music/SnapVault recordings for playback.
            val readMediaAudio = "android.permission.READ_MEDIA_AUDIO"
            if (root.children("uses-permission").none { it.attribute("android:name") == readMediaAudio }) {
                root.insertChild(app.index, "uses-permission") {
                    setAttribute("android:name", readMediaAudio)
                }
            }

            // Photo Snap composer (gallery/camera + local filter -> Snapchat's native SEND handler).
            if (app.children("activity").none { it.attribute("android:name") == PHOTO_SNAP_ACTIVITY }) {
                app.appendChild("activity") {
                    setAttribute("android:name", PHOTO_SNAP_ACTIVITY)
                    setAttribute("android:label", "Photo Snap")
                    setAttribute("android:exported", "false")
                    setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                    setAttribute("android:launchMode", "singleTop")
                }
            }

            if (app.children("provider").none { it.attribute("android:name") == SNAP_FILES_PROVIDER }) {
                app.appendChild("provider") {
                    setAttribute("android:name", SNAP_FILES_PROVIDER)
                    setAttribute("android:authorities", "fr.josselinonduty.snapchat.files")
                    setAttribute("android:exported", "false")
                    setAttribute("android:grantUriPermissions", "true")
                }
            }

            // Exact alarms (Android 12+; user may need to allow "Alarms & reminders").
            val exactAlarm = "android.permission.SCHEDULE_EXACT_ALARM"
            if (root.children("uses-permission").none { it.attribute("android:name") == exactAlarm }) {
                root.insertChild(app.index, "uses-permission") {
                    setAttribute("android:name", exactAlarm)
                }
            }

            // Photo Snap auto-sender: Android 15+ blocks background activity starts unless the app
            // holds "Display over other apps". SnapTweaks draws no overlay; the permission is only
            // used so the alarm receiver can open Snapchat's own camera screen.
            val overlayPerm = "android.permission.SYSTEM_ALERT_WINDOW"
            if (root.children("uses-permission").none { it.attribute("android:name") == overlayPerm }) {
                root.insertChild(app.index, "uses-permission") {
                    setAttribute("android:name", overlayPerm)
                }
            }

            // First-run dialog: "Allow Snapchat to run in the background?" (ignore battery optimization).
            val ignoreBattery = "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"
            if (root.children("uses-permission").none { it.attribute("android:name") == ignoreBattery }) {
                root.insertChild(app.index, "uses-permission") {
                    setAttribute("android:name", ignoreBattery)
                }
            }

            // BC05 local message reminder notification receiver (explicit PendingIntent, not exported).
            if (app.children("receiver").none { it.attribute("android:name") == MESSAGE_REMINDER_RECEIVER }) {
                app.appendChild("receiver") {
                    setAttribute("android:name", MESSAGE_REMINDER_RECEIVER)
                    setAttribute("android:exported", "false")
                }
            }

            // Daily alarm receiver; explicit PendingIntent, not exported.
            if (app.children("receiver").none { it.attribute("android:name") == AUTO_SNAP_RECEIVER }) {
                app.appendChild("receiver") {
                    setAttribute("android:name", AUTO_SNAP_RECEIVER)
                    setAttribute("android:exported", "false")
                    appendChild("intent-filter") {
                        appendChild("action") {
                            setAttribute("android:name", AUTO_SNAP_ACTION)
                        }
                    }
                }
            }

            // Auto Spotlight foreground service: keeps the full background upload alive past the
            // short broadcast window; specialUse type avoids the 6h dataSync daily cap.
            if (app.children("service").none { it.attribute("android:name") == AUTO_SPOTLIGHT_SERVICE }) {
                app.appendChild("service") {
                    setAttribute("android:name", AUTO_SPOTLIGHT_SERVICE)
                    setAttribute("android:exported", "false")
                    setAttribute("android:foregroundServiceType", "specialUse")
                    appendChild("property") {
                        setAttribute("android:name", "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE")
                        setAttribute("android:value", "Scheduled Auto Spotlight upload while Snapchat is in the background")
                    }
                }
            }
            // Auto Snap deferred-unlock foreground service: holds the process while waiting for the
            // device to be unlocked after a screen-off/locked alarm; no wake lock, no screen wake.
            if (app.children("service").none { it.attribute("android:name") == AUTO_SNAP_SERVICE }) {
                app.appendChild("service") {
                    setAttribute("android:name", AUTO_SNAP_SERVICE)
                    setAttribute("android:exported", "false")
                    setAttribute("android:foregroundServiceType", "specialUse")
                    appendChild("property") {
                        setAttribute("android:name", "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE")
                        setAttribute("android:value", "Waits for unlock to run the scheduled Auto Snap send")
                    }
                }
            }
            val fgsPermission = "android.permission.FOREGROUND_SERVICE"
            if (root.children("uses-permission").none { it.attribute("android:name") == fgsPermission }) {
                root.insertChild(app.index, "uses-permission") {
                    setAttribute("android:name", fgsPermission)
                }
            }
            val fgsSpecialUse = "android.permission.FOREGROUND_SERVICE_SPECIAL_USE"
            if (root.children("uses-permission").none { it.attribute("android:name") == fgsSpecialUse }) {
                root.insertChild(app.index, "uses-permission") {
                    setAttribute("android:name", fgsSpecialUse)
                }
            }

            // Auto Spotlight 2-3 minute background loop receiver.
            if (app.children("receiver").none { it.attribute("android:name") == AUTO_SPOTLIGHT_RECEIVER }) {
                app.appendChild("receiver") {
                    setAttribute("android:name", AUTO_SPOTLIGHT_RECEIVER)
                    setAttribute("android:exported", "false")
                    appendChild("intent-filter") {
                        appendChild("action") {
                            setAttribute("android:name", AUTO_SPOTLIGHT_ACTION)
                        }
                    }
                }
            }

            // Travel schedule alarms: Teleport / Routes movements triggered at a chosen time.
            if (app.children("receiver").none { it.attribute("android:name") == TRAVEL_SCHEDULE_RECEIVER }) {
                app.appendChild("receiver") {
                    setAttribute("android:name", TRAVEL_SCHEDULE_RECEIVER)
                    setAttribute("android:exported", "false")
                    appendChild("intent-filter") {
                        appendChild("action") {
                            setAttribute("android:name", TRAVEL_SCHEDULE_ACTION)
                        }
                    }
                }
            }

            // Re-arm the alarm after reboot or app update.
            if (app.children("receiver").none { it.attribute("android:name") == AUTO_SNAP_BOOT_RECEIVER }) {
                app.appendChild("receiver") {
                    setAttribute("android:name", AUTO_SNAP_BOOT_RECEIVER)
                    setAttribute("android:exported", "true")
                    appendChild("intent-filter") {
                        appendChild("action") {
                            setAttribute("android:name", "android.intent.action.BOOT_COMPLETED")
                        }
                        appendChild("action") {
                            setAttribute("android:name", "android.intent.action.LOCKED_BOOT_COMPLETED")
                        }
                        appendChild("action") {
                            setAttribute("android:name", "android.intent.action.MY_PACKAGE_REPLACED")
                        }
                    }
                }
            }
        }
    }
}

/**
 * SnapVault: enables the cache-watching media saver flag. All logic lives in the extension; the
 * user still has to flip "Auto-save received media" in the menu.
 */
val mediaVaultPatch = resourcePatch(
    name = "SnapVault auto-save hooks",
    description = "Safe: Enables SnapVault: watches Snapchat's cache for newly written photos/videos and copies " +
        "them to Pictures/Movies â†’ SnapVault through MediaStore (toggle in SnapTweaks â†’ Home).",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(snapTweaksCorePatch)
    execute {
        addManifestMeta(META_PREFIX + "vault")
    }
}

/**
 * Fake Traveler: adds the mock-location permission so Snapchat shows up under Developer options â†’
 * Select mock location app, plus the feature flag for the in-app map.
 */
val fakeTravelerPatch = resourcePatch(
    name = "Fake Traveler",
    description = "Account risk: Non-root mock GPS with a Snap Map globe button (Teleport, Routes, Schedules, Instant reset), " +
        "place/coordinate search, saved places, OSRM road routes, accuracy control and auto-resume after reboot. " +
        "Adds ACCESS_MOCK_LOCATION; select Snapchat (or Snapchat Clone) under Developer options â†’ Select " +
        "mock location app, then open SnapTweaks â†’ Travel. Conflicts with Disable location.",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(snapTweaksCorePatch)
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val app = manifest.elements("application").first()
            val perm = "android.permission.ACCESS_MOCK_LOCATION"
            if (root.children("uses-permission").none { it.attribute("android:name") == perm }) {
                root.insertChild(app.index, "uses-permission") {
                    setAttribute("android:name", perm)
                }
            }
        }
        addManifestMeta(META_PREFIX + "traveler")
    }
}

/**
 * GMS compatibility: keeps real Google Play services untouched and adds the GMS package query for
 * Android 11+ package visibility. Complements the signature spoof for Google-backed login/API use.
 */
val gmsSupportPatch = resourcePatch(
    name = "GMS support",
    description = "Safe: Keeps Google Play services intact and adds the com.google.android.gms package query " +
        "(Android 11+ visibility). Works together with the signature spoof for GMS-backed login and APIs.",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(spoofSignaturePatch)
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val queries = root.children("queries").firstOrNull()
                ?: root.appendChild("queries") {}
            if (queries.children("package").none { it.attribute("android:name") == "com.google.android.gms" }) {
                queries.appendChild("package") {
                    setAttribute("android:name", "com.google.android.gms")
                }
            }
        }
        addManifestMeta(META_PREFIX + "gms")
    }
}

