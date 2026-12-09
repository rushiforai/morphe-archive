// patches/src/main/kotlin/app/zaxor/patches/youtubekids/YouTubeKidsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 12 Non-Root Patches for YouTube Kids X0R
// GPL-3.0 credits: JoFSlash/morphe-patches, titaniumgui/yt-kids-morphe-patches, MorpheApp

package app.zaxor.patches.youtubekids

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.CATEGORY_ADS
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.CATEGORY_EXPERIENCE
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.CATEGORY_SETTINGS
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.CATEGORY_SYSTEM
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.COMPATIBILITY_YOUTUBE_KIDS
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.CORE_CLASS
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.DROPPING_LIST_CLASS
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.EXTENSION_FILE
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.EXTENSION_PREFIX
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.PACKAGE_NAME
import app.zaxor.patches.youtubekids.shared.YouTubeKidsConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.youtubekids.shared.YouTubeKidsFeatureId
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private const val SLOT_EXPIRATION_TRIGGER_CATEGORY = 6
private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

internal fun ykLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveYouTubeKidsAppOnCreate(): MutableMethod {
    var rootType: String? = null
    classDefForEach { cls ->
        if (cls.type.endsWith("KidsTikTokRoot_Application;") ||
            cls.type == "Lcom/google/android/apps/youtube/kids/application/YouTubeKidsApplication;"
        ) {
            rootType = cls.type
        }
    }
    if (rootType != null) {
        var cur: String? = rootType
        while (cur != null && cur != "Landroid/app/Application;" && cur != "Ljava/lang/Object;") {
            val def = classDefByOrNull(cur) ?: break
            val m = def.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            if (m != null) {
                return mutableClassDefBy(def.type).methods.first {
                    it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
                }
            }
            cur = def.superclass
        }
        val mutRoot = mutableClassDefBy(rootType!!)
        val superType = mutRoot.superclass ?: "Landroid/app/Application;"
        val synth = ImmutableMethod(
            mutRoot.type,
            "onCreate",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    invoke-super { p0 }, $superType->onCreate()V
                    return-void
                """.trimIndent(),
            )
        }
        mutRoot.methods.add(synth)
        return mutRoot.methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
    }
    var fallback: ClassDef? = null
    classDefForEach { cls ->
        if (fallback == null &&
            cls.type.contains("Application") &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        ) {
            fallback = cls
        }
    }
    val chosen = fallback ?: throw PatchException("YouTube Kids: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen.type).methods.first {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
}

internal fun markYouTubeKidsFeatureApplied(featureId: String) {
    val onCreate = resolveYouTubeKidsAppOnCreate()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

private fun Method.isPingSend(pingType: String): Boolean =
    returnType == "V" &&
        parameterTypes.size == 3 &&
        parameterTypes[1].toString() == pingType &&
        !AccessFlags.STATIC.isSet(accessFlags)

// ---------------------------------------------------------------------------
// Structural Fingerprints (Zero hardcoded R8 descriptors)
// ---------------------------------------------------------------------------
internal object YkLoadVideoAdsFingerprint : Fingerprint(
    strings = listOf(
        "TriggerBundle doesn't have the required metadata specified by the trigger ",
        "Ping migration no associated ping bindings for activated trigger: ",
    ),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET, type = "I"),
        methodCall(
            smali = "Landroid/util/SparseArray;->get(I)Ljava/lang/Object;",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object YkPlayerBytesAdLayoutFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf(
        "Bootstrapped layout construction resulted in non PlayerBytesLayout. PlayerAds count: ",
    ),
)

internal object YkPingRequestCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf("[B"),
    strings = listOf("qoe"),
)

internal object YkLogEventRequestCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    strings = listOf("log_event"),
)

internal object YkAppReviewCheckFingerprint : Fingerprint(
    strings = listOf(
        "com.google.android.apps.youtube.kids.activities.AutoAppReviewFlowEnabled",
        "app_rated",
    ),
)

internal object YkFeatureTourViewCreatedFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "feature_tour_title"),
        resourceLiteral(ResourceType.ID, "done_button"),
        methodCall(name = "setOnClickListener"),
    ),
)

internal object YkProfileTabFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "pivot_bar_signed_in_tab"),
        resourceLiteral(ResourceType.STRING, "pivot_bar_signed_out_tab"),
        string("profile"),
        methodCall(definingClass = "Ljava/util/List;", name = "add"),
    ),
)

internal object YkVoiceSearchButtonFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.ID, "voice_search_button"),
        methodCall(name = "setOnClickListener"),
    ),
)

internal object YkGmsClientGetServiceFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/util/Set;"),
    filters = listOf(
        string("com.google.android.gms.common.internal.IGmsServiceBroker"),
        string("mServiceBroker is null, client disconnected"),
        string("IGmsServiceBroker.getService failed"),
    ),
)

// ---------------------------------------------------------------------------
// 1. YouTube Kids X0R Settings Hub (Base Extension & Aurora v3.5 Control Center)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsSettingsMenuPatch = patch(
    name = "YouTube Kids X0R Settings Hub",
    description = "Embeds the Aurora X0R v3.5 Control Hub (53 languages, RTL, Theme Studio, Support Center, live toggles, OLED Night Dimmer & hook diagnostics) with floating X0R pill and zaxor-youtubekids://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        val onCreate = resolveYouTubeKidsAppOnCreate()
        onCreate.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $CORE_CLASS->onApplicationCreate(Landroid/app/Application;)V",
        )

        // Hook MainActivity.onNewIntent for zaxor-youtubekids://settings deep link
        var mainType: String? = null
        classDefForEach { cls ->
            if (cls.type == "Lcom/google/android/apps/youtube/kids/main/MainActivity;") {
                mainType = cls.type
            }
        }
        val resolvedMain = mainType
        if (resolvedMain != null) {
            val mutMain = mutableClassDefBy(resolvedMain)
            val onNewIntent = mutMain.methods.firstOrNull {
                it.name == "onNewIntent" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/content/Intent;"
            }
            if (onNewIntent != null) {
                onNewIntent.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p1 }, $CORE_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
                )
            }
        }

        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length == 0) return@use
            val appEl = apps.item(0) as Element

            var hasSettings = false
            val acts = appEl.getElementsByTagName("activity")
            for (i in 0 until acts.length) {
                val act = acts.item(i) as Element
                val name = act.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_CLASS) hasSettings = true
                if (name.endsWith("MainActivity")) {
                    val filter = doc.createElement("intent-filter")
                    val action = doc.createElement("action").apply { setAttribute("android:name", "android.intent.action.VIEW") }
                    val catDef = doc.createElement("category").apply { setAttribute("android:name", "android.intent.category.DEFAULT") }
                    val catBrw = doc.createElement("category").apply { setAttribute("android:name", "android.intent.category.BROWSABLE") }
                    val data = doc.createElement("data").apply {
                        setAttribute("android:scheme", "zaxor-youtubekids")
                        setAttribute("android:host", "settings")
                    }
                    filter.appendChild(action)
                    filter.appendChild(catDef)
                    filter.appendChild(catBrw)
                    filter.appendChild(data)
                    act.appendChild(filter)
                }
            }
            if (!hasSettings) {
                val settingsAct = doc.createElement("activity").apply {
                    setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
                    setAttribute("android:exported", "false")
                    setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
                    setAttribute("android:configChanges", "orientation|screenSize|smallestScreenSize|screenLayout|uiMode|locale|layoutDirection")
                }
                appEl.appendChild(settingsAct)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Hide Video Ads (JoFSlash + Morphe structural ad slot & layout blockers + live toggle)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsHideVideoAdsPatch = patch(
    name = "Hide video ads",
    description = "Stops pre-roll and mid-roll video ads in YouTube Kids while preserving slot expiration triggers. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_ADS)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.HIDE_VIDEO_ADS)

        YkPlayerBytesAdLayoutFingerprint.methodOrNull?.let { m ->
            if (ykLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isHideVideoAdsActive()Z
                        move-result v0
                        if-eqz v0, :yk_allow_ad_layout
                        return-void
                    """.trimIndent(),
                    ExternalLabel("yk_allow_ad_layout", orig),
                )
            }
        }

        YkLoadVideoAdsFingerprint.let { fp ->
            val match = fp.instructionMatches.firstOrNull() ?: return@let
            val categoryField = (match.instruction as? ReferenceInstruction)?.reference as? FieldReference ?: return@let
            val filterMethod = ImmutableMethod(
                fp.classDef.type,
                "zaxor_filterVideoAdTriggers",
                listOf(ImmutableMethodParameter("Ljava/util/List;", null, null)),
                "Ljava/util/List;",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(6),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isHideVideoAdsActive()Z
                        move-result v0
                        if-nez v0, :yk_filter_on
                        return-object p0
                        :yk_filter_on
                        new-instance v0, Ljava/util/ArrayList;
                        invoke-direct { v0 }, Ljava/util/ArrayList;-><init>()V
                        invoke-interface { p0 }, Ljava/util/List;->iterator()Ljava/util/Iterator;
                        move-result-object v1
                        const/16 v4, $SLOT_EXPIRATION_TRIGGER_CATEGORY
                        :yk_next_trigger
                        invoke-interface { v1 }, Ljava/util/Iterator;->hasNext()Z
                        move-result v2
                        if-eqz v2, :yk_done_triggers
                        invoke-interface { v1 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                        move-result-object v2
                        check-cast v2, ${categoryField.definingClass}
                        iget v3, v2, $categoryField
                        if-ne v3, v4, :yk_next_trigger
                        invoke-interface { v0, v2 }, Ljava/util/List;->add(Ljava/lang/Object;)Z
                        goto :yk_next_trigger
                        :yk_done_triggers
                        return-object v0
                    """.trimIndent(),
                )
            }
            fp.classDef.methods.add(filterMethod)
            fp.method.addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $filterMethod
                    move-result-object p1
                """.trimIndent(),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Block Tracking & Telemetry (qoe/ad pings + log_event DroppingList, keeps Watch It Again)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsBlockTrackingPatch = patch(
    name = "Block tracking & telemetry",
    description = "Drops QoE, error, ad-measurement pings and InnerTube log_event batches while preserving Watch It Again playback history. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_ADS)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.BLOCK_TRACKING)

        YkPingRequestCtorFingerprint.classDefOrNull?.let { pingCls ->
            val uriField = pingCls.fields.singleOrNull { it.type == "Landroid/net/Uri;" }
            val tagField = pingCls.fields.singleOrNull {
                it.type == "Ljava/lang/String;" && AccessFlags.FINAL.isSet(it.accessFlags)
            }
            if (uriField != null && tagField != null) {
                val senders = mutableListOf<ClassDef>()
                classDefForEach { cls ->
                    if (cls.methods.any { it.isPingSend(pingCls.type) }) senders += cls
                }
                val sendMethods = senders.flatMap { cls ->
                    mutableClassDefBy(cls).methods.filter { it.isPingSend(pingCls.type) }
                }
                if (sendMethods.size == 1) {
                    val m = sendMethods.single()
                    if (ykLocalRegs(m) >= 2) {
                        val orig = m.getInstruction(0)
                        m.addInstructionsWithLabels(
                            0,
                            """
                                move-object/from16 v0, p2
                                iget-object v1, v0, $tagField
                                iget-object v0, v0, $uriField
                                invoke-static { v0, v1 }, $CORE_CLASS->shouldBlockPing(Landroid/net/Uri;Ljava/lang/String;)Z
                                move-result v0
                                if-eqz v0, :yk_keep_ping
                                return-void
                            """.trimIndent(),
                            ExternalLabel("yk_keep_ping", orig),
                        )
                    }
                }
            }
        }

        YkLogEventRequestCtorFingerprint.classDefOrNull?.let { logCls ->
            val listField = logCls.fields.singleOrNull { it.type == "Ljava/util/List;" } ?: return@let
            val m = YkLogEventRequestCtorFingerprint.method
            if (ykLocalRegs(m) >= 1) {
                val retIdx = m.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                if (retIdx >= 0) {
                    val retInsn = m.getInstruction(retIdx)
                    m.addInstructionsWithLabels(
                        retIdx,
                        """
                            invoke-static {}, $CORE_CLASS->isBlockTrackingActive()Z
                            move-result v0
                            if-eqz v0, :yk_keep_log_events
                            new-instance v0, $DROPPING_LIST_CLASS
                            invoke-direct { v0 }, $DROPPING_LIST_CLASS-><init>()V
                            iput-object v0, p0, $listField
                        """.trimIndent(),
                        ExternalLabel("yk_keep_log_events", retInsn),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 4. Hide Review Prompt (Live-toggleable app_rated override)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsHideReviewPromptPatch = patch(
    name = "Hide review prompt",
    description = "Suppresses the in-app rate YouTube Kids prompt card. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_EXPERIENCE)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.HIDE_REVIEW_PROMPT)

        YkAppReviewCheckFingerprint.methodOrNull?.apply {
            val list = instructions.toList()
            val rated = list.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as? StringReference)?.string == "app_rated"
            }
            if (rated < 0) return@apply
            val getBool = (rated until list.size).firstOrNull { i ->
                val ref = (list[i] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Landroid/content/SharedPreferences;" && ref.name == "getBoolean"
            } ?: return@apply
            val moveRes = getBool + 1
            if (moveRes >= list.size || list[moveRes].opcode != Opcode.MOVE_RESULT) return@apply
            val reg = getInstruction<OneRegisterInstruction>(moveRes).registerA
            addInstructions(
                moveRes + 1,
                """
                    invoke-static/range { v$reg .. v$reg }, $CORE_CLASS->overrideAppRated(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Skip Parent Feature Tour
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsSkipParentTourPatch = patch(
    name = "Skip parent feature tour",
    description = "Automatically completes the onboarding parent feature tour slides. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_EXPERIENCE)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.SKIP_PARENT_TOUR)

        YkFeatureTourViewCreatedFingerprint.methodOrNull?.let { m ->
            val lastMatch = YkFeatureTourViewCreatedFingerprint.instructionMatches.lastOrNull() ?: return@let
            val call = m.getInstruction(lastMatch.index) as? FiveRegisterInstruction ?: return@let
            m.addInstruction(
                lastMatch.index + 1,
                "invoke-static/range { v${call.registerC} .. v${call.registerC} }, $CORE_CLASS->skipFeatureTour(Landroid/view/View;)V",
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Hide Sign-In Tab (Opt-in, default OFF)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsHideSignInTabPatch = patch(
    name = "Hide Sign in tab",
    description = "Hides the bottom Sign in tab when signed out. Opt-in and toggleable live in the X0R Hub.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_EXPERIENCE)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.HIDE_SIGNIN_TAB)

        YkProfileTabFingerprint.methodOrNull?.let { m ->
            val matches = YkProfileTabFingerprint.instructionMatches
            if (matches.size >= 4) {
                val signedIn = matches[0].index
                val signedOut = matches[1].index
                val addIdx = matches[3].index
                val call = m.getInstruction(addIdx) as? FiveRegisterInstruction ?: return@let
                m.replaceInstruction(
                    addIdx,
                    "invoke-static { v${call.registerC}, v${call.registerD} }, $CORE_CLASS->addSignInTab(Ljava/util/List;Ljava/lang/Object;)Z",
                )
                if (signedOut > signedIn) {
                    m.addInstruction(signedOut, "invoke-static {}, $CORE_CLASS->markSignedOut()V")
                    m.addInstruction(signedIn, "invoke-static {}, $CORE_CLASS->markSignedIn()V")
                } else {
                    m.addInstruction(signedIn, "invoke-static {}, $CORE_CLASS->markSignedIn()V")
                    m.addInstruction(signedOut, "invoke-static {}, $CORE_CLASS->markSignedOut()V")
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 7. Remove Unneeded Permissions (+ Hide Voice Search Button)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsRemovePermissionsPatch = patch(
    name = "Remove unneeded permissions",
    description = "Strips microphone, external storage, boot auto-start, package size, and GServices permissions and hides the disabled voice search button.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_ADS)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.REMOVE_PERMISSIONS)

        val dropPerms = setOf(
            "android.permission.RECORD_AUDIO",
            "android.permission.WRITE_EXTERNAL_STORAGE",
            "android.permission.GET_PACKAGE_SIZE",
            "android.permission.RECEIVE_BOOT_COMPLETED",
            "com.google.android.providers.gsf.permission.READ_GSERVICES",
            "app.revanced.android.providers.gsf.permission.READ_GSERVICES",
        )
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as Element
                if (el.getAttribute("android:name") in dropPerms) toRemove += el
            }
            toRemove.forEach { it.parentNode?.removeChild(it) }
        }

        YkVoiceSearchButtonFingerprint.methodOrNull?.let { m ->
            val lastMatch = YkVoiceSearchButtonFingerprint.instructionMatches.lastOrNull() ?: return@let
            val call = m.getInstruction(lastMatch.index) as? FiveRegisterInstruction ?: return@let
            m.addInstruction(
                lastMatch.index + 1,
                "invoke-static/range { v${call.registerC} .. v${call.registerC} }, $CORE_CLASS->hideVoiceSearchButton(Landroid/view/View;)V",
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 8. Channel Allow-List & GMS Resilience (Non-Root SecurityException Crash Shield)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsChannelAllowListPatch = patch(
    name = "Channel allow-list & GMS resilience",
    description = "Prevents BaseGmsClient SecurityException crashes on non-root re-signed YouTube Kids APKs and enables the local parent channel allow-list vault.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_EXPERIENCE)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.CHANNEL_ALLOWLIST)

        YkGmsClientGetServiceFingerprint.methodOrNull?.apply {
            val insns = instructions.toList()
            val throwIndices = insns.indices.filter { i ->
                i > 0 && insns[i].opcode == Opcode.THROW &&
                    insns[i - 1].opcode == Opcode.MOVE_EXCEPTION &&
                    (insns[i] as OneRegisterInstruction).registerA ==
                    (insns[i - 1] as OneRegisterInstruction).registerA
            }
            val throwIdx = throwIndices.singleOrNull() ?: return@apply
            val exReg = getInstruction<OneRegisterInstruction>(throwIdx).registerA
            val msgIdx = YkGmsClientGetServiceFingerprint.instructionMatches.lastOrNull()?.index ?: return@apply
            val tagIdx = msgIdx - 1
            if (tagIdx < 0 || tagIdx >= throwIdx || getInstruction(tagIdx).opcode != Opcode.CONST_STRING) return@apply
            val logCall = getInstruction(msgIdx + 1) as? FiveRegisterInstruction ?: return@apply
            if (logCall.registerE != exReg) return@apply

            replaceInstruction(
                throwIdx,
                "invoke-static/range { v$exReg .. v$exReg }, $CORE_CLASS->onGmsServiceRejected(Ljava/lang/Throwable;)V",
            )
            addInstructionsWithLabels(
                throwIdx + 1,
                "goto/16 :yk_gms_remote_failure",
                ExternalLabel("yk_gms_remote_failure", getInstruction(tagIdx)),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 9. GmsCore Support (MicroG-RE Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsGmsCoreSupportPatch = patch(
    name = "GmsCore support (MicroG)",
    description = "Opt-in package and authority rewrite for MicroG-RE / GmsCore sign-in on non-root YouTube Kids.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val gmsCoreVendorGroupId by stringOption(
        key = "gmsCoreVendorGroupId",
        default = "app.revanced",
        title = "GmsCore vendor group ID",
        description = "Vendor prefix for installed MicroG-RE / GmsCore (default: app.revanced).",
    )

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.GMSCORE_SUPPORT)
        val vendor = gmsCoreVendorGroupId?.trim().takeUnless { it.isNullOrEmpty() } ?: "app.revanced"

        fun rewrite(s: String): String? = when {
            s == "com.google.android.gms" -> "$vendor.android.gms"
            s.startsWith("com.google.android.c2dm.") -> "$vendor.android.c2dm." + s.removePrefix("com.google.android.c2dm.")
            s.startsWith("content://com.google.android.gsf.") -> "content://$vendor.android.gsf." + s.removePrefix("content://com.google.android.gsf.")
            s.startsWith("content://com.google.android.gms.") -> "content://$vendor.android.gms." + s.removePrefix("content://com.google.android.gms.")
            else -> null
        }

        val toPatch = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.CONST_STRING &&
                        rewrite(((insn as ReferenceInstruction).reference as? StringReference)?.string ?: "") != null
                } == true
            }
            if (hit) toPatch += cls.type
        }
        for (clsType in toPatch) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.CONST_STRING) continue
                    val raw = ((insn as ReferenceInstruction).reference as? StringReference)?.string ?: continue
                    val repl = rewrite(raw) ?: continue
                    val reg = (insn as OneRegisterInstruction).registerA
                    m.replaceInstruction(i, "const-string v$reg, \"$repl\"")
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 10. OLED Night Dimmer (Bedtime Eye Protection)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsNightDimmerPatch = patch(
    name = "OLED Night Dimmer",
    description = "Adds an adjustable warm amber bedtime screen dimmer (0–65%) inside the YouTube Kids X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_EXPERIENCE)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.NIGHT_DIMMER_BEDTIME)
    }
}

// ---------------------------------------------------------------------------
// 11. Custom App Name
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of YouTube Kids.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "YouTube Kids X0R",
        title = "Custom app name",
        description = "Launcher display name (default: YouTube Kids X0R).",
    )

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "YouTube Kids X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// ---------------------------------------------------------------------------
// 12. Change Package Name (Side-by-Side Clone)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeKidsChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs YouTube Kids X0R alongside official YouTube Kids by rewriting package name, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeKidsSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.google.android.apps.youtube.kids.x0r",
        title = "Clone package name",
        description = "Target package name for side-by-side install.",
    )

    execute {
        markYouTubeKidsFeatureApplied(YouTubeKidsFeatureId.CHANGE_PACKAGE_NAME)
        val newPkg = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() }
            ?: "com.google.android.apps.youtube.kids.x0r"
        if (!PKG_REGEX.matches(newPkg) || newPkg == PACKAGE_NAME) {
            throw PatchException("YouTube Kids: Invalid clone package name '$newPkg'.")
        }
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            manifest.setAttribute("package", newPkg)
            val all = doc.getElementsByTagName("*")
            for (i in 0 until all.length) {
                val el = all.item(i) as Element
                val tag = el.tagName
                val attrs = el.attributes
                for (j in 0 until attrs.length) {
                    val attr = attrs.item(j) as Attr
                    val v = attr.value
                    when {
                        attr.name == "android:authorities" && v.contains(PACKAGE_NAME) ->
                            attr.value = v.replace(PACKAGE_NAME, newPkg)
                        (tag == "permission" || tag == "uses-permission") &&
                            attr.name == "android:name" && v.startsWith("$PACKAGE_NAME.") ->
                            attr.value = v.replaceFirst(PACKAGE_NAME, newPkg)
                        attr.name == "android:name" && v.startsWith(".") ->
                            attr.value = PACKAGE_NAME + v
                    }
                }
            }
        }
    }
}
