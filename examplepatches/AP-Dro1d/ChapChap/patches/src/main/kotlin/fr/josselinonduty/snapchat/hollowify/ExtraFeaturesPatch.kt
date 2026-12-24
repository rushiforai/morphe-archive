package fr.josselinonduty.snapchat.hollowify

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import fr.josselinonduty.snapchat.META_PREFIX
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.addManifestMeta
import fr.josselinonduty.snapchat.snapTweaksCorePatch

private const val HOOKS = "Lfr/josselinonduty/snapchat/Hooks;"

/**
 * Extra SnapEnhance/Hollowify-style features. Every hook is a single runtime-gated switch backed
 * by Prefs; defaults are off so nothing changes until a toggle is flipped. The patch targets
 * Snapchat 14.33.1.0 and 14.37.0.56; obfuscated anchors are pinned per build and guarded by
 * structural checks, while repeated framework/Android call sites (checkSelfPermission,
 * checkPermission, isMusicActive, analytics constants, Device Spoofer readers) are matched by
 * method reference or const-string across the dex so obfuscation churn cannot silently drop them.
 */
val extraFeaturesPatch = patch(
    name = "Extra features",
    description = "Safe: Extra runtime-gated tweaks: disable Custom Tabs, GMS dialogs, Memories Snap feed, " +
        "Telecom registration, forced keyboard, replay-in-feed and forced volume controls; hide active music; " +
        "Meo passcode bypass; video length bypass; infinite story boost; no friend score delay; block outgoing sends.",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(snapTweaksCorePatch)

    execute {
        fun step(name: String, block: () -> Unit) {
            try {
                block()
            } catch (t: Throwable) {
                println("ChapChap ExtraFeatures skipped " + name + ": " + t.javaClass.simpleName + ": " + t.message)
            }
        }

        fun safeMutable(type: String) =
            try {
                mutableClassDefBy(type)
            } catch (t: Throwable) {
                null
            }

        fun hookAllConstructorsSafe(
            type: String,
            hook: String,
            requiredFields: Map<String, String> = emptyMap(),
            requiredNames: List<String> = emptyList(),
        ) {
            val cls = safeMutable(type) ?: return
            if (requiredNames.any { name -> cls.fields.none { it.name == name } }) return
            if (requiredFields.any { (name, typeDesc) -> cls.fields.none { it.name == name && it.type == typeDesc } }) return
            val ctors = cls.methods.filter { it.name == "<init>" && it.implementation != null }
            ctors.forEach { method ->
                val last = method.implementation!!.instructions.count() - 1
                method.addInstructions(last, "invoke-static/range {p0 .. p0}, $HOOKS->$hook(Ljava/lang/Object;)V")
            }
            println("ChapChap ExtraFeatures ctor hook " + type + " -> " + hook + " ctors=" + ctors.size)
        }

        fun hookMethodEntry(
            type: String,
            methodName: String,
            paramCount: Int?,
            returnType: String?,
            instructions: String,
        ): Boolean {
            val cls = safeMutable(type) ?: return false
            val target = cls.methods.firstOrNull {
                it.name == methodName &&
                    (paramCount == null || it.parameterTypes.size == paramCount) &&
                    (returnType == null || it.returnType == returnType) &&
                    it.implementation != null
            } ?: run {
                println("ChapChap ExtraFeatures method hook MISS " + type + "." + methodName)
                return false
            }
            target.addInstructions(0, instructions)
            println("ChapChap ExtraFeatures method hook " + type + "." + methodName)
            return true
        }

        fun hookReturnObjectTail(
            type: String,
            methodName: String,
            returnType: String,
            paramCount: Int,
            hookSig: String,
        ): Boolean {
            val cls = safeMutable(type) ?: return false
            val target = cls.methods.firstOrNull {
                it.name == methodName && it.returnType == returnType &&
                    it.parameterTypes.size == paramCount && it.implementation != null
            } ?: return false
            val insns = target.implementation!!.instructions.toList()
            var hooked = 0
            for (i in insns.indices.reversed()) {
                val insn = insns[i]
                if (insn.opcode != Opcode.RETURN_OBJECT) continue
                val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                target.addInstructions(i, "invoke-static/range {v$reg .. v$reg}, $HOOKS->$hookSig")
                hooked++
            }
            println("ChapChap ExtraFeatures return-tail hook " + type + "." + methodName + " returns=" + hooked)
            return true
        }

        fun collectRefClasses(predicate: (MethodReference) -> Boolean): List<String> {
            val found = LinkedHashSet<String>()
            classDefForEach { cd ->
                if (!cd.type.startsWith("Lfr/josselinonduty/")) {
                    var hit = false
                    for (m in cd.methods) {
                        val impl = m.implementation ?: continue
                        for (insn in impl.instructions) {
                            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                            if (ref != null && predicate(ref)) {
                                hit = true
                                break
                            }
                        }
                        if (hit) break
                    }
                    if (hit) found.add(cd.type)
                }
            }
            return found.toList()
        }

        fun wrapBooleanResultCall(predicate: (MethodReference) -> Boolean, hookSig: String): Int {
            var count = 0
            for (type in collectRefClasses(predicate)) {
                val cls = safeMutable(type) ?: continue
                for (m in cls.methods) {
                    val impl = m.implementation ?: continue
                    val insns = impl.instructions.toList()
                    for (i in insns.indices.reversed()) {
                        if (i + 1 >= insns.size) continue
                        val insn = insns[i]
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (!predicate(ref)) continue
                        val next = insns[i + 1]
                        if (next.opcode != Opcode.MOVE_RESULT) continue
                        val reg = (next as? OneRegisterInstruction)?.registerA ?: continue
                        m.addInstructions(
                            i + 2,
                            "invoke-static/range {v$reg .. v$reg}, $HOOKS->$hookSig(Z)Z\nmove-result v$reg",
                        )
                        count++
                    }
                }
            }
            return count
        }

        fun wrapObjectResultCall(
            predicate: (MethodReference) -> Boolean,
            hookSig: String,
            taintedRegisterCheck: ((List<Instruction>, MethodReference, Instruction) -> Boolean)? = null,
        ): Int {
            var count = 0
            for (type in collectRefClasses(predicate)) {
                val cls = safeMutable(type) ?: continue
                for (m in cls.methods) {
                    val impl = m.implementation ?: continue
                    val insns = impl.instructions.toList()
                    for (i in insns.indices.reversed()) {
                        if (i + 1 >= insns.size) continue
                        val insn = insns[i]
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (!predicate(ref)) continue
                        if (taintedRegisterCheck != null && !taintedRegisterCheck(insns, ref, insn)) continue
                        val next = insns[i + 1]
                        if (next.opcode != Opcode.MOVE_RESULT_OBJECT) continue
                        val reg = (next as? OneRegisterInstruction)?.registerA ?: continue
                        m.addInstructions(
                            i + 2,
                            "invoke-static/range {v$reg .. v$reg}, $HOOKS->$hookSig\nmove-result-object v$reg",
                        )
                        count++
                    }
                }
            }
            return count
        }

        fun invokeArgRegister(insn: Instruction, argIndex: Int): Int? {
            return when (insn) {
                is FiveRegisterInstruction -> when (argIndex) {
                    0 -> insn.registerC
                    1 -> insn.registerD
                    2 -> insn.registerE
                    3 -> insn.registerF
                    4 -> insn.registerG
                    else -> null
                }
                is RegisterRangeInstruction -> insn.startRegister + argIndex
                else -> null
            }
        }

        // ---------------------------------------------------------------------------------------
        // Custom Tabs: tyi (14.33.1.0) / pdk (14.37.0.56).
        // ---------------------------------------------------------------------------------------
        fun hookCustomTabs(type: String, label: String) {
            val cls = mutableClassDefBy(type)
            val bind = cls.methods.firstOrNull {
                it.name == "a" && it.parameterTypes.size == 3 && it.returnType == "Z" && it.implementation != null
            } ?: return
            bind.addInstructions(
                0,
                """
                    invoke-static {}, $HOOKS->disableCustomTabs()Z
                    move-result v0
                    if-eqz v0, :snaptweaks_ct_cont
                    const/4 v0, 0x0
                    return v0
                    :snaptweaks_ct_cont
                    nop
                """.trimIndent(),
            )
            val resolve = cls.methods.firstOrNull {
                it.name == "b" && it.parameterTypes.size == 1 && it.returnType == "Ljava/lang/String;" &&
                    it.implementation != null
            } ?: return
            resolve.addInstructions(
                0,
                """
                    invoke-static {}, $HOOKS->disableCustomTabs()Z
                    move-result v0
                    if-eqz v0, :snaptweaks_ct2_cont
                    const/4 v0, 0x0
                    return-object v0
                    :snaptweaks_ct2_cont
                    nop
                """.trimIndent(),
            )
            println("ChapChap ExtraFeatures custom tabs hooked on " + label)
        }
        step("custom_tabs_14.33") { hookCustomTabs("Ltyi;", "tyi") }
        step("custom_tabs_14.37") { hookCustomTabs("Lpdk;", "pdk") }

        // ---------------------------------------------------------------------------------------
        // Disable GMS dialogs: GoogleApiAvailability.f(Activity,int,sn81,OnCancelListener) -> null.
        // ---------------------------------------------------------------------------------------
        step("gms_dialogs") {
            val gms = mutableClassDefBy("Lcom/google/android/gms/common/GoogleApiAvailability;")
            // 14.33.1.0: static f(Activity,int,sn81,OnCancelListener)AlertDialog
            // 14.37.0.56: static e(Activity,int,mya1,OnCancelListener)AlertDialog
            val gmsDialog = gms.methods.first {
                (it.name == "f" || it.name == "e") && it.parameterTypes.size == 4 &&
                    it.parameterTypes[0] == "Landroid/app/Activity;" &&
                    it.returnType == "Landroid/app/AlertDialog;" && it.implementation != null
            }
            gmsDialog.addInstructions(
                0,
                """
                    invoke-static {}, $HOOKS->disableGmsDialogs()Z
                    move-result v0
                    if-eqz v0, :snaptweaks_gms_cont
                    const/4 v0, 0x0
                    return-object v0
                    :snaptweaks_gms_cont
                    nop
                """.trimIndent(),
            )
        }

        // ---------------------------------------------------------------------------------------
        // Disable Memories Snap feed entry (14.33.1.0 anchor mk.n(bje0) case 11; no 14.37 port yet).
        // ---------------------------------------------------------------------------------------
        step("memories_snap_feed_14.33") {
            val mk = mutableClassDefBy("Lmk;")
            val mkN = mk.methods.firstOrNull {
                it.name == "n" && it.parameterTypes.size == 1 && it.returnType == "V" && it.implementation != null
            } ?: return@step
            mkN.addInstructions(
                0,
                """
                    move-object/from16 v0, p1
                    invoke-static {v0}, $HOOKS->blockMemoriesSnapFeed(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :snaptweaks_mem_cont
                    return-void
                    :snaptweaks_mem_cont
                    nop
                """.trimIndent(),
            )
        }

        // ---------------------------------------------------------------------------------------
        // Default volume controls: consume volume keys in Snapchat's main activities.
        // ---------------------------------------------------------------------------------------
        for (owner in listOf(
            "Lcom/snap/mushroom/MainActivity;",
            "Lcom/snap/catalina/core/CatalinaActivity;",
        )) {
            step("volume_keys_$owner") {
                val cls = mutableClassDefBy(owner)
                val onKeyDown = cls.methods.first {
                    it.name == "onKeyDown" && it.parameterTypes.size == 2 && it.returnType == "Z"
                }
                onKeyDown.addInstructions(
                    0,
                    """
                        invoke-static {p1}, $HOOKS->blockVolumeKey(I)Z
                        move-result v0
                        if-eqz v0, :snaptweaks_vol_cont
                        const/4 v0, 0x0
                        return v0
                        :snaptweaks_vol_cont
                        nop
                    """.trimIndent(),
                )
            }
        }

        // ---------------------------------------------------------------------------------------
        // Hide active music: global scan of AudioManager.isMusicActive() call sites.
        // ---------------------------------------------------------------------------------------
        step("hide_active_music") {
            val n = wrapBooleanResultCall(
                { ref ->
                    ref.definingClass == "Landroid/media/AudioManager;" &&
                        ref.name == "isMusicActive" && ref.returnType == "Z" && ref.parameterTypes.size == 0
                },
                "filterMusicActiveResult",
            )
            println("ChapChap ExtraFeatures isMusicActive sites wrapped=" + n)
        }

        // ---------------------------------------------------------------------------------------
        // Meo passcode bypass.
        // 14.33.1.0: hwc0.h(password, salt)String. 14.37.0.56: znl0.a(password, hash)Z check.
        // ---------------------------------------------------------------------------------------
        step("meo_bypass_14.33") {
            val hwc0 = mutableClassDefBy("Lhwc0;")
            val bcrypt = hwc0.methods.firstOrNull {
                it.name == "h" && it.parameterTypes.size == 2 && it.returnType == "Ljava/lang/String;" &&
                    it.implementation != null
            } ?: return@step
            bcrypt.addInstructions(
                0,
                """
                    invoke-static {}, $HOOKS->meoBypass()Z
                    move-result v0
                    if-eqz v0, :snaptweaks_meo_cont
                    return-object p1
                    :snaptweaks_meo_cont
                    nop
                """.trimIndent(),
            )
        }
        step("meo_bypass_14.37") {
            val cls = mutableClassDefBy("Lznl0;")
            val check = cls.methods.firstOrNull {
                it.name == "a" && it.parameterTypes.size == 2 && it.returnType == "Z" &&
                    it.parameterTypes[0] == "Ljava/lang/String;" && it.parameterTypes[1] == "Ljava/lang/String;" &&
                    it.implementation != null
            } ?: return@step
            check.addInstructions(
                0,
                """
                    invoke-static {}, $HOOKS->meoBypass()Z
                    move-result v0
                    if-eqz v0, :snaptweaks_meo37_cont
                    const/4 v0, 0x1
                    return v0
                    :snaptweaks_meo37_cont
                    nop
                """.trimIndent(),
            )
        }

        // ---------------------------------------------------------------------------------------
        // Constructor-tail hooks.
        // ---------------------------------------------------------------------------------------
        step("interaction_info_ctor") {
            hookAllConstructorsSafe("Lcom/snapchat/client/messaging/InteractionInfo;", "onInteractionInfoBuilt")
        }
        step("story_boost_ctor") {
            // 14.33.1.0: yiz0, 14.37.0.56: dd11 (fields b/c are the long boost timestamps).
            val fields = mapOf("b" to "J", "c" to "J")
            hookAllConstructorsSafe("Lyiz0;", "onStoryBoostStateBuilt", fields)
            hookAllConstructorsSafe("Ldd11;", "onStoryBoostStateBuilt", fields)
        }
        step("video_duration_ctors") {
            hookAllConstructorsSafe("Lcom/snap/composer/memories/MemoriesPickerVideoDurationConfig;", "onVideoDurationConfig")
            hookAllConstructorsSafe("Lcom/snap/modules/memories_v2/MemoriesTwoPickerVideoDurationConfig;", "onVideoDurationConfig")
        }
        step("camera_roll_media_id_ctor") {
            // 14.33.1.0: zda, 14.37.0.56: f8b (field b = mediaId String, c = durationMs long).
            val fields = mapOf("b" to "Ljava/lang/String;", "c" to "J")
            hookAllConstructorsSafe("Lzda;", "onCameraRollMediaIdBuilt", fields)
            hookAllConstructorsSafe("Lf8b;", "onCameraRollMediaIdBuilt", fields)
        }
        step("score_update_query_ctor_14.33") {
            hookAllConstructorsSafe("Lm9w;", "onScoreUpdateQueryBuilt", mapOf("t" to "J", "X" to "J"))
        }

        // ---------------------------------------------------------------------------------------
        // Prevent forced keyboard: 14.33.1.0 z620.run(), 14.37.0.56 tqz.run().
        // ---------------------------------------------------------------------------------------
        step("forced_keyboard") {
            val keyboardBody = """
                move-object/from16 v0, p0
                invoke-static {v0}, $HOOKS->blockForcedKeyboardRunnable(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :snaptweaks_kb_cont
                return-void
                :snaptweaks_kb_cont
                nop
            """.trimIndent()
            for (type in listOf("Lz620;", "Ltqz;")) {
                try {
                    hookMethodEntry(type, "run", 0, "V", keyboardBody)
                } catch (t: Throwable) {
                }
            }
        }

        // ---------------------------------------------------------------------------------------
        // Disable Telecom framework (14.33.1.0 mz20.j(Context,boolean) -> qc9; 14.37 anchor moved).
        // ---------------------------------------------------------------------------------------
        step("telecom_disable_14.33") {
            val mz20 = mutableClassDefBy("Lmz20;")
            val telecom = mz20.methods.firstOrNull {
                it.name == "j" && it.parameterTypes.size == 2 && it.returnType == "Lqc9;" && it.implementation != null
            } ?: return@step
            telecom.addInstructions(
                0,
                """
                    invoke-static {}, $HOOKS->telecomDisabled()Z
                    move-result v0
                    if-eqz v0, :snaptweaks_tel_cont
                    const/4 v0, 0x0
                    return-object v0
                    :snaptweaks_tel_cont
                    nop
                """.trimIndent(),
            )
        }

        // ---------------------------------------------------------------------------------------
        // Prevent message list auto-scroll: clear FoldingLayoutManager.L before scroll block.
        // ---------------------------------------------------------------------------------------
        step("prevent_scroll") {
            val folding = mutableClassDefBy("Lcom/snap/messaging/chat/features/messagelist/FoldingLayoutManager;")
            val onLayoutCompleted = folding.methods.first {
                it.name == "I0" && it.parameterTypes.size == 1 && it.returnType == "V"
            }
            onLayoutCompleted.addInstructions(
                0,
                "invoke-static {p0}, $HOOKS->beforeLayoutCompleted(Ljava/lang/Object;)V",
            )
        }

        // ---------------------------------------------------------------------------------------
        // Refresh friend suggestions: patch the LinkedHashMap returned by the suggestions builder.
        // 14.33.1.0: g0p.a()LinkedHashMap; 14.37.0.56: ibm.a()LinkedHashMap (xsc_local map builder).
        // ---------------------------------------------------------------------------------------
        step("suggestions_refresh_14.33") {
            hookReturnObjectTail("Lg0p;", "a", "Ljava/util/LinkedHashMap;", 0, "patchSuggestMap(Ljava/lang/Object;)V")
        }
        step("suggestions_refresh_14.37") {
            hookReturnObjectTail("Libm;", "a", "Ljava/util/LinkedHashMap;", 0, "patchSuggestMap(Ljava/lang/Object;)V")
        }

        // ---------------------------------------------------------------------------------------
        // Pin conversations: FeedEntry construction + native pin/unpin calls.
        // ---------------------------------------------------------------------------------------
        step("pin_conversations") {
            hookAllConstructorsSafe("Lcom/snapchat/client/messaging/FeedEntry;", "onFeedEntryBuilt")
            val feedManager = mutableClassDefBy("Lcom/snapchat/client/messaging/FeedManager\$CppProxy;")
            val setPin = feedManager.methods.first {
                it.name == "setPinnedConversationStatus" && it.parameterTypes.size == 3
            }
            setPin.addInstructions(
                0,
                "invoke-static/range {p1 .. p2}, $HOOKS->onPinnedConversationStatusChanged(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }

        // ---------------------------------------------------------------------------------------
        // Better transcript: override ASRConfig language fields before native asrTranscribe.
        // ---------------------------------------------------------------------------------------
        step("better_transcript") {
            val voiceml = mutableClassDefBy("Lcom/snapchat/client/voiceml/IVoiceMLSDK\$CppProxy;")
            val asr = voiceml.methods.first {
                it.name == "asrTranscribe" && it.parameterTypes.size == 3
            }
            asr.addInstructions(0, "invoke-static {p2}, $HOOKS->overrideAsrConfig(Ljava/lang/Object;)V")
        }

        // ---------------------------------------------------------------------------------------
        // Disable permission requests: ActivityCompat shim j() (14.33 tw / 14.37 g00).
        // ---------------------------------------------------------------------------------------
        fun hookPermissionShim(type: String): Boolean {
            val cls = safeMutable(type) ?: return false
            val requestPerm = cls.methods.firstOrNull {
                it.name == "j" && it.parameterTypes.size == 3 && it.returnType == "V" &&
                    it.parameterTypes[0] == "Landroid/app/Activity;" &&
                    it.parameterTypes[1] == "[Ljava/lang/String;" &&
                    it.parameterTypes[2] == "I" && it.implementation != null
            } ?: return false
            requestPerm.replaceInstruction(
                0,
                "invoke-static {p0, p1, p2}, $HOOKS->handlePermissionRequest(Landroid/app/Activity;[Ljava/lang/String;I)V",
            )
            return true
        }
        step("permission_shim_14.33") { hookPermissionShim("Ltw;") }
        step("permission_shim_14.37") { hookPermissionShim("Lg00;") }

        // Disable permission requests: androidx Fragment.requestPermissions path.
        step("fragment_permissions") {
            val fragmentCls = mutableClassDefBy("Landroidx/fragment/app/j;")
            val fragRequest = fragmentCls.methods.firstOrNull {
                it.name == "requestPermissions" && it.parameterTypes.size == 2 && it.returnType == "V"
            }
            if (fragRequest != null) {
                fragRequest.addInstructions(
                    0,
                    """
                        invoke-static {p0, p1, p2}, $HOOKS->handleFragmentPermissionRequest(Ljava/lang/Object;[Ljava/lang/String;I)Z
                        move-result v0
                        if-eqz v0, :snaptweaks_perm_frag_cont
                        return-void
                        :snaptweaks_perm_frag_cont
                        nop
                    """.trimIndent(),
                )
            }
        }

        // Disable permission requests: global Context.checkPermission / checkSelfPermission wrappers.
        step("permission_check_calls") {
            fun wrapPermissionIntCall(predicate: (MethodReference) -> Boolean): Int {
                var count = 0
                for (type in collectRefClasses(predicate)) {
                    if (type.startsWith("Lfr/josselinonduty/")) continue
                    val cls = safeMutable(type) ?: continue
                    for (m in cls.methods) {
                        val impl = m.implementation ?: continue
                        val insns = impl.instructions.toList()
                        for (i in insns.indices.reversed()) {
                            if (i + 1 >= insns.size) continue
                            val insn = insns[i]
                            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                            if (!predicate(ref)) continue
                            val next = insns[i + 1]
                            if (next.opcode != Opcode.MOVE_RESULT) continue
                            val reg = (next as? OneRegisterInstruction)?.registerA ?: continue
                            m.addInstructions(
                                i + 2,
                                "invoke-static/range {v$reg .. v$reg}, $HOOKS->autoGrantPermissionResult(I)I\nmove-result v$reg",
                            )
                            count++
                        }
                    }
                }
                return count
            }
            val a = wrapPermissionIntCall { ref ->
                ref.definingClass == "Landroid/content/Context;" &&
                    ref.name == "checkSelfPermission" && ref.returnType == "I" && ref.parameterTypes.size == 1
            }
            val b = wrapPermissionIntCall { ref ->
                ref.name == "checkPermission" && ref.returnType == "I" && ref.parameterTypes.size == 3
            }
            println("ChapChap ExtraFeatures permission call sites checkSelfPermission=" + a + " checkPermission=" + b)
        }

        // Device Spoofer: app-side PackageManager.getInstallerPackageName readers (global call scan).
        step("device_spoofer_installer") {
            val n = wrapObjectResultCall(
                { ref ->
                    ref.name == "getInstallerPackageName" && ref.returnType == "Ljava/lang/String;" &&
                        ref.parameterTypes.size == 1
                },
                "spoofInstallerPackage(Ljava/lang/String;)Ljava/lang/String;",
            )
            println("ChapChap ExtraFeatures getInstallerPackageName sites wrapped=" + n)
        }

        // Device Spoofer: Settings.Secure.getString(..., "android_id") readers. Only call sites in
        // methods that load the "android_id" literal are wrapped, so other secure settings survive.
        step("device_spoofer_android_id") {
            var count = 0
            val classes = try {
                classDefByStrings("android_id", StringComparisonType.EQUALS)
            } catch (t: Throwable) {
                emptyList()
            }
            for (cd in classes) {
                if (cd.type.startsWith("Lfr/josselinonduty/")) continue
                val cls = safeMutable(cd.type) ?: continue
                for (m in cls.methods) {
                    val impl = m.implementation ?: continue
                    val insns = impl.instructions.toList()
                    val keyRegs = HashSet<Int>()
                    for (insn in insns) {
                        if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                        val sref = (insn as? ReferenceInstruction)?.reference as? StringReference ?: continue
                        if (sref.string == "android_id") {
                            val r = (insn as? OneRegisterInstruction)?.registerA
                            if (r != null) keyRegs.add(r)
                        }
                    }
                    if (keyRegs.isEmpty()) continue
                    for (i in insns.indices.reversed()) {
                        if (i + 1 >= insns.size) continue
                        val insn = insns[i]
                        if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (ref.definingClass != "Landroid/provider/Settings\$Secure;" ||
                            ref.name != "getString" || ref.returnType != "Ljava/lang/String;" ||
                            ref.parameterTypes.size != 2) continue
                        val arg1 = invokeArgRegister(insn, 1) ?: continue
                        if (arg1 !in keyRegs) continue
                        val next = insns[i + 1]
                        if (next.opcode != Opcode.MOVE_RESULT_OBJECT) continue
                        val reg = (next as? OneRegisterInstruction)?.registerA ?: continue
                        m.addInstructions(
                            i + 2,
                            "invoke-static/range {v$reg .. v$reg}, $HOOKS->spoofAndroidId(Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$reg",
                        )
                        count++
                    }
                }
            }
            println("ChapChap ExtraFeatures android_id read sites wrapped=" + count)
        }

        // ---------------------------------------------------------------------------------------
        // MediaDownloader: ContentResult$CppProxy path/buffer tail hooks (SnapVault auto-save).
        // ---------------------------------------------------------------------------------------
        step("media_downloader_tails") {
            val contentResultProxy = "Lcom/snapchat/client/content_manager/ContentResult\$CppProxy;"
            hookReturnObjectTail(
                contentResultProxy, "getFilePath", "Ljava/lang/String;", 0,
                "onContentResultPath(Ljava/lang/String;)V",
            )
            hookReturnObjectTail(
                contentResultProxy, "getZipEntryFilePath", "Ljava/lang/String;", 1,
                "onContentResultZipEntryPath(Ljava/lang/String;)V",
            )
            hookReturnObjectTail(
                contentResultProxy, "retrieveIfSingleFile", "Ljava/nio/ByteBuffer;", 0,
                "onContentResultBuffer(Ljava/nio/ByteBuffer;)V",
            )
        }

        // ---------------------------------------------------------------------------------------
        // Auto Snap Streak: long-press chat/feed rows + double-tap chat action.
        // 14.33.1.0: wdc / plw. 14.37.0.56: idd / s4w.
        // ---------------------------------------------------------------------------------------
        step("auto_streak_long_press_chat") {
            val body = """
                invoke-static {p1}, $HOOKS->onChatRowLongPressed(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :snaptweaks_long_cont
                return-void
                :snaptweaks_long_cont
                nop
            """.trimIndent()
            var hooked = false
            for (type in listOf("Lwdc;", "Lidd;")) {
                try {
                    if (hookMethodEntry(type, "onChatItemLongClicked", 1, "V", body)) hooked = true
                } catch (t: Throwable) {
                }
            }
            if (!hooked) throw IllegalStateException("onChatItemLongClicked not found")
        }
        step("auto_streak_long_press_feed") {
            val body = """
                invoke-static {p1}, $HOOKS->onFeedItemLongPressed(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :snaptweaks_feedlong_cont
                return-void
                :snaptweaks_feedlong_cont
                nop
            """.trimIndent()
            var hooked = false
            for (type in listOf("Lplw;", "Ls4w;")) {
                try {
                    if (hookMethodEntry(type, "onItemLongPress", 1, "V", body)) hooked = true
                } catch (t: Throwable) {
                }
            }
            if (!hooked) throw IllegalStateException("onItemLongPress not found")
        }
        step("auto_streak_double_tap") {
            val body = """
                invoke-static {p1}, $HOOKS->onChatItemDoubleTap(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :snaptweaks_dtap_cont
                return-void
                :snaptweaks_dtap_cont
                nop
            """.trimIndent()
            var hooked = false
            for (type in listOf("Lwdc;", "Lidd;")) {
                try {
                    if (hookMethodEntry(type, "onChatItemDoubleClickEvent", 1, null, body)) hooked = true
                } catch (t: Throwable) {
                }
            }
            if (!hooked) throw IllegalStateException("onChatItemDoubleClickEvent not found")
        }

        // ---------------------------------------------------------------------------------------
        // Configuration override + COF override (14.33.1.0 anchors fqh/hxf). On 14.37 the
        // obfuscated provider classes moved; shape-gated helpers simply skip when not present.
        // ---------------------------------------------------------------------------------------
        fun hookConfigResultTail(clsName: String, methodName: String, returnType: String) {
            val cls = safeMutable(clsName) ?: return
            val target = cls.methods.firstOrNull {
                it.name == methodName && it.parameterTypes.size == 1 &&
                    it.returnType == returnType && it.parameterTypes[0] == "Li9g;" && it.implementation != null
            } ?: return
            val impl = target.implementation!!
            val n = impl.instructions.count()
            if (n < 5) return
            val insns = impl.instructions.toList()
            if (insns[n - 1].opcode != Opcode.RETURN) return
            if (insns[n - 2].opcode != Opcode.MOVE_RESULT) return
            if (insns[n - 3].opcode != Opcode.INVOKE_VIRTUAL) return
            if (insns[n - 4].opcode != Opcode.CHECK_CAST) return
            if (insns[n - 5].opcode != Opcode.MOVE_RESULT_OBJECT) return
            val keyReg = (insns[n - 5] as? OneRegisterInstruction)?.registerA ?: return
            target.replaceInstruction(n - 5, "move-result-object v0")
            target.replaceInstruction(
                n - 4,
                if (returnType == "Z") "check-cast v0, Ljava/lang/Boolean;" else "check-cast v0, Ljava/lang/Number;",
            )
            target.replaceInstruction(
                n - 3,
                if (returnType == "Z") "invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z"
                else "invoke-virtual {v0}, Ljava/lang/Number;->intValue()I",
            )
            target.replaceInstruction(n - 2, "move-result v0")
            target.replaceInstruction(
                n - 1,
                if (returnType == "Z") "invoke-static {v0, v$keyReg}, $HOOKS->configOverrideBooleanResult(ZLjava/lang/Object;)Z"
                else "invoke-static {v0, v$keyReg}, $HOOKS->configOverrideIntResult(ILjava/lang/Object;)I",
            )
            target.addInstructions(n, "move-result v0\nreturn v0")
        }
        step("config_override_14.33") {
            for (mn in listOf("A", "a")) hookConfigResultTail("Lfqh;", mn, "Z")
            for (mn in listOf("E", "u")) hookConfigResultTail("Lfqh;", mn, "I")
            for (mn in listOf("A", "a")) hookConfigResultTail("Lhxf;", mn, "Z")
        }

        // ---------------------------------------------------------------------------------------
        // DisableMetrics HTTP: redirect analytics URL string constants across the dex.
        // ---------------------------------------------------------------------------------------
        fun isAnalyticsUrlString(s: String): Boolean {
            return s.contains("app-analytics") || s.contains("google-analytics.com") ||
                s.contains("analytics.snapchat.com") || s.contains("snap_token/api/blizzard") ||
                s.contains("/events_batch") || s.contains("/adtracker/") ||
                s.contains("snapads.com/v2/batch_track") ||
                s.contains("gcp.api.snapchat.com/track/")
        }
        step("analytics_urls") {
            var count = 0
            val classes = LinkedHashSet<String>()
            for (sub in listOf(
                "app-analytics", "google-analytics.com", "analytics.snapchat.com",
                "snap_token/api/blizzard", "/events_batch", "/adtracker/",
                "snapads.com/v2/batch_track", "gcp.api.snapchat.com/track/",
            )) {
                try {
                    for (cd in classDefByStrings(sub, StringComparisonType.CONTAINS)) classes.add(cd.type)
                } catch (t: Throwable) {
                }
            }
            for (type in classes) {
                if (type.startsWith("Lfr/josselinonduty/")) continue
                val cls = safeMutable(type) ?: continue
                for (m in cls.methods) {
                    val impl = m.implementation ?: continue
                    val insns = impl.instructions.toList()
                    for (i in insns.indices.reversed()) {
                        val insn = insns[i]
                        if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                        val sref = (insn as? ReferenceInstruction)?.reference as? StringReference ?: continue
                        val s = sref.string ?: continue
                        if (!isAnalyticsUrlString(s)) continue
                        val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                        m.addInstructions(
                            i + 1,
                            "invoke-static/range {v$reg .. v$reg}, $HOOKS->filterAnalyticsUrl(Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$reg",
                        )
                        count++
                    }
                }
            }
            println("ChapChap ExtraFeatures analytics string sites wrapped=" + count)
        }

        // ---------------------------------------------------------------------------------------
        // Custom streak expiration format.
        // 14.33.1.0: cpa1.d(mm01, String, long)String. 14.37.0.56: a6d1.e(ei21, String, long)String.
        // ---------------------------------------------------------------------------------------
        fun hookStreakFormat(type: String, methodName: String) {
            val cls = mutableClassDefBy(type)
            val streakFormat = cls.methods.firstOrNull {
                it.name == methodName && it.parameterTypes.size == 3 && it.returnType == "Ljava/lang/String;" &&
                    it.implementation != null
            } ?: return
            streakFormat.addInstructions(
                0,
                """
                    invoke-static {p0, p1, p2, p3}, $HOOKS->customStreakText(Ljava/lang/Object;Ljava/lang/String;J)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :snaptweaks_streak_cont
                    return-object v0
                    :snaptweaks_streak_cont
                    nop
                """.trimIndent(),
            )
        }
        step("custom_streak_14.33") { hookStreakFormat("Lcpa1;", "d") }
        step("custom_streak_14.37") { hookStreakFormat("La6d1;", "e") }

        // ---------------------------------------------------------------------------------------
        // Old Bitmoji Selfie: rewrite Bitmoji 3D render URLs (14.33.1.0 upt0 / hxt0).
        // ---------------------------------------------------------------------------------------
        step("old_bitmoji_14.33") {
            val upt0 = mutableClassDefBy("Lupt0;")
            if (upt0.fields.none { it.name == "b" } || upt0.fields.none { it.name == "c" }) return@step
            val upt0Ctor = upt0.methods.firstOrNull {
                it.name == "<init>" && it.parameterTypes.size == 8 && it.parameterTypes[0] == "Ljava/lang/String;" &&
                    it.implementation != null
            } ?: return@step
            upt0Ctor.addInstructions(
                0,
                """
                    invoke-static {p1}, $HOOKS->oldBitmojiUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                """.trimIndent(),
            )
            val hxt0 = mutableClassDefBy("Lhxt0;")
            val hxt0AvatarUrl = hxt0.methods.firstOrNull {
                it.name == "a" && it.parameterTypes.size == 1 && it.returnType == "Ljava/lang/String;" &&
                    it.implementation != null
            } ?: return@step
            val insns = hxt0AvatarUrl.implementation!!.instructions.toList()
            for (i in insns.indices.reversed()) {
                val insn = insns[i]
                if (insn.opcode != Opcode.RETURN_OBJECT) continue
                val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                hxt0AvatarUrl.addInstructions(
                    i,
                    "invoke-static/range {v$reg .. v$reg}, $HOOKS->oldBitmojiUrl(Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$reg",
                )
            }
        }

        // ---------------------------------------------------------------------------------------
        // Spotlight comment usernames: view-bind wrapper + IdentityDelegate capture.
        // 14.33.1.0: gy61.p(hy0,hy0,rns) + h010 ctor; 14.37.0.56: IdentityDelegate impl ws00.
        // ---------------------------------------------------------------------------------------
        step("spotlight_comments_delegate_14.33") {
            hookAllConstructorsSafe("Lh010;", "onIdentityDelegateBuilt", requiredNames = listOf("X", "t"))
        }
        step("spotlight_comments_delegate_14.37") {
            hookAllConstructorsSafe("Lws00;", "onIdentityDelegateBuilt", requiredNames = listOf("X", "t"))
        }
        step("spotlight_comments_binder_14.33") {
            val gy61 = mutableClassDefBy("Lgy61;")
            val viewBind = gy61.methods.firstOrNull {
                it.name == "p" && it.parameterTypes.size == 3 && it.returnType == "V" &&
                    it.parameterTypes[0] == it.parameterTypes[1] && it.implementation != null
            } ?: return@step
            val viewBindLast = viewBind.implementation!!.instructions.count() - 1
            viewBind.addInstructions(
                viewBindLast,
                "invoke-static {p0, p1}, $HOOKS->onViewItemBound(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }

        // ---------------------------------------------------------------------------------------
        // Convert Message Edit: capture ConversationManagerDelegate implementation.
        // 14.33.1.0: gfh; 14.37.0.56: qri.
        // ---------------------------------------------------------------------------------------
        step("conversation_delegate") {
            hookAllConstructorsSafe("Lgfh;", "onConversationManagerDelegateBuilt", requiredNames = listOf("m0", "n0"))
            hookAllConstructorsSafe("Lqri;", "onConversationManagerDelegateBuilt", requiredNames = listOf("r0", "n0"))
        }

        addManifestMeta(META_PREFIX + "extrafeatures")
    }
}
