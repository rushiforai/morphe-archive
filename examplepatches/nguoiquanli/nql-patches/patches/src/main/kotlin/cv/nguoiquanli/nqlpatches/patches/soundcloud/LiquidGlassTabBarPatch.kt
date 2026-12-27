package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import cv.nguoiquanli.nqlpatches.patches.shared.uniqueMatch

private const val LIQUID_GLASS_HOOK = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/LiquidGlassTabBar;"
private const val LIQUID_GLASS_CFG = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/LiquidGlassConfig;"
private const val NAV_TARGETS_PROVIDER =
    "Lcom/soundcloud/android/listeners/navigation/NavigationTargetsProvider;"
private const val PLAY_PAUSE_BTN = "Lcom/soundcloud/android/player/ui/PlayPauseButton;"
private const val PLAY_STATE_PLAYING =
    "Lcom/soundcloud/android/ui/components/compose/buttons/PlayButtonState\$Playing;"
private const val PLAY_QUEUE_MGR = "Lcom/soundcloud/android/features/playqueue/PlayQueueManager;"
private const val PLAY_QUEUE = "Lcom/soundcloud/android/foundation/playqueue/PlayQueue;"
private const val PLAY_QUEUE_ITEM = "Lcom/soundcloud/android/foundation/playqueue/PlayQueueItem;"
private const val PLAY_QUEUE_CTX = "Lcom/soundcloud/android/foundation/playqueue/PlayQueueContext;"
private const val URN = "Lcom/soundcloud/android/foundation/domain/Urn;"
private const val TRACK_URN = "Lcom/soundcloud/android/foundation/domain/TrackUrn;"
private const val TRACK_URN_ARRAY = "[$TRACK_URN"

private fun Instruction.methodRefOrNull(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.fieldRefOrNull(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

@Suppress("unused")
val liquidGlassTabBarPatch = bytecodePatch(
    name = "Liquid glass tab bar",
    description = "Replaces SoundCloud's bottom navigation bar and mini-player with a full-width Liquid Glass bar featuring real-time backdrop blur, refraction, RGB dispersion, swipe-down Play Next and long-press track menu.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(soundCloudMenuPatch)

    execute {
        installSoundCloudOption("Glass")

        listOf(
            "Lcom/soundcloud/android/ui/components/navigations/BottomTabBarRestyle;",
            "Lcom/soundcloud/android/ui/components/navigations/BottomTabBar;",
            "Lcom/soundcloud/android/ui/components/navigations/RailTabBar;",
        ).forEach { targetClass ->
            Fingerprint(
                definingClass = targetClass,
                name = "<init>",
                parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
            ).uniqueMatch().method.apply {
                val returnIdx = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                require(returnIdx >= 0) { "$targetClass.<init> has no return-void" }
                addInstructions(
                    returnIdx,
                    "invoke-static {p0}, $LIQUID_GLASS_HOOK->attach(Landroid/view/View;)V",
                )
            }
        }

        // Optional runtime toggle for Hide Plus (+) button (skipped if standalone HidePlusIconPatch already patched it).
        val navCls = mutableClassDefByOrNull(NAV_TARGETS_PROVIDER)
        val navMethod = navCls?.methods?.singleOrNull { m ->
            m.returnType == "Ljava/io/Serializable;" &&
                m.parameterTypes.map(CharSequence::toString) ==
                listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;")
        }
        if (navMethod != null && navMethod.implementation != null) {
            val insns = navMethod.instructions.toList()
            val listField = insns.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    insn.fieldRefOrNull()?.takeIf {
                        it.definingClass == NAV_TARGETS_PROVIDER && it.type == "Ljava/util/List;"
                    }
                } else null
            }
            val providerIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.IGET_OBJECT &&
                    insn.fieldRefOrNull()?.let {
                        it.definingClass == NAV_TARGETS_PROVIDER && it.type == "Ljavax/inject/Provider;"
                    } == true
            }
            if (listField != null && providerIdx >= 0) {
                val provInsn = insns[providerIdx] as TwoRegisterInstruction
                val provRef = insns[providerIdx].fieldRefOrNull()!!
                val origA = provInsn.registerA
                val thisReg = provInsn.registerB
                val impl = navMethod.implementation!!
                val paramWords = (if (AccessFlags.STATIC.isSet(navMethod.accessFlags)) 0 else 1) +
                    navMethod.parameterTypes.sumOf { p -> if (p.toString() == "J" || p.toString() == "D") 2 else 1 }
                val localCount = impl.registerCount - paramWords
                if (localCount >= 2 && origA <= 15 && thisReg <= 15 && thisReg != 0 && thisReg != 1) {
                    // Replace in place so any branch target (:cond_4) stays attached to our first instruction.
                    // origA is dead at providerIdx until the original iget-object executes at :show_plus.
                    navMethod.replaceInstruction(
                        providerIdx,
                        "invoke-static {}, $LIQUID_GLASS_CFG->shouldHidePlusIcon()Z",
                    )
                    navMethod.addInstructionsWithLabels(
                        providerIdx + 1,
                        """
                            move-result v$origA
                            if-eqz v$origA, :show_plus
                            iget-object v0, v$thisReg, ${listField.definingClass}->${listField.name}:${listField.type}
                            new-instance v1, Ljava/util/ArrayList;
                            check-cast v0, Ljava/util/Collection;
                            invoke-direct {v1, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
                            return-object v1
                            :show_plus
                            iget-object v$origA, v$thisReg, ${provRef.definingClass}->${provRef.name}:${provRef.type}
                        """.trimIndent(),
                    )
                }
            }
        }

        Fingerprint(
            definingClass = "Lcom/soundcloud/android/foundation/navigation/NavigationModel;",
            name = "<init>",
            parameters = listOf("Ljava/util/List;"),
        ).uniqueMatch().method.apply {
            val returnIdx = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            require(returnIdx >= 0) { "NavigationModel.<init> has no return-void" }
            addInstructions(
                returnIdx,
                "invoke-static/range {p1 .. p1}, $LIQUID_GLASS_HOOK->onNavigationItems(Ljava/util/List;)V",
            )
        }

        val playPauseClass = mutableClassDefBy(PLAY_PAUSE_BTN)
        val playStateMethod = playPauseClass.methods.singleOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z") &&
                m.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                    (ref as? FieldReference)?.definingClass == PLAY_STATE_PLAYING ||
                        (ref as? TypeReference)?.type == PLAY_STATE_PLAYING
                } == true
        } ?: throw PatchException("PlayPauseButton playing-state updater method not found")
        playStateMethod.addInstructions(
            0,
            "invoke-static {p0, p2}, $LIQUID_GLASS_HOOK->onMiniPlayPauseState(Landroid/view/View;Z)V",
        )

        Fingerprint(
            definingClass = PLAY_PAUSE_BTN,
            name = "setEnabled",
            returnType = "V",
            parameters = listOf("Z"),
        ).uniqueMatch().method.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $LIQUID_GLASS_HOOK->onMiniPlayPauseEnabled(Landroid/view/View;Z)V",
        )

        val progressMethod = playPauseClass.methods.singleOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("F")
        } ?: throw PatchException("PlayPauseButton progress setter method not found")
        progressMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $LIQUID_GLASS_HOOK->onMiniPlayPauseProgress(Landroid/view/View;F)V",
        )

        val queueMgrClass = mutableClassDefBy(PLAY_QUEUE_MGR)
        val queueCtor = queueMgrClass.methods.singleOrNull { it.name == "<init>" && it.implementation != null }
            ?: throw PatchException("PlayQueueManager.<init> not found")
        val retIndices = queueCtor.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
            .sortedDescending()
        if (retIndices.isEmpty()) throw PatchException("PlayQueueManager.<init> has no return-void")
        for (idx in retIndices) {
            queueCtor.replaceInstruction(
                idx,
                "invoke-static/range {p0 .. p0}, $LIQUID_GLASS_HOOK->setQueueManager(Ljava/lang/Object;)V",
            )
            queueCtor.addInstruction(idx + 1, "return-void")
        }

        val getCurrentItem = queueMgrClass.methods.singleOrNull { m ->
            m.implementation != null &&
                m.returnType == PLAY_QUEUE_ITEM &&
                m.parameterTypes.isEmpty() &&
                m.implementation!!.instructions.any {
                    it.methodRefOrNull()?.let { r -> r.definingClass == PLAY_QUEUE && r.name == "getCurrentItemWithContext" } == true
                }
        } ?: throw PatchException("PlayQueueManager getCurrentItem not found")

        val getCurrentPos = queueMgrClass.methods.singleOrNull { m ->
            m.implementation != null &&
                m.returnType == "I" &&
                m.parameterTypes.isEmpty() &&
                m.implementation!!.instructions.any {
                    it.methodRefOrNull()?.let { r -> r.definingClass == PLAY_QUEUE && r.name == "getCurrentPosition" } == true
                }
        } ?: throw PatchException("PlayQueueManager getCurrentPosition not found")

        val getQueueSize = queueMgrClass.methods.singleOrNull { m ->
            m.implementation != null &&
                m.returnType == "I" &&
                m.parameterTypes.isEmpty() &&
                m.implementation!!.instructions.any {
                    it.methodRefOrNull()?.let { r -> r.definingClass == PLAY_QUEUE && r.name == "size" } == true
                }
        } ?: throw PatchException("PlayQueueManager getQueueSize not found")

        val insertAt = queueMgrClass.methods.singleOrNull { m ->
            m.implementation != null &&
                m.returnType == PLAY_QUEUE_CTX &&
                m.parameterTypes.map(CharSequence::toString) == listOf("I", TRACK_URN_ARRAY, "Ljava/lang/String;")
        } ?: throw PatchException("PlayQueueManager insertAt(int, TrackUrn[], String) not found")

        val extClass = mutableClassDefBy(LIQUID_GLASS_HOOK)
        val stub = extClass.methods.singleOrNull { it.name == "enqueueCurrentTrackNext" }
            ?: throw PatchException("LiquidGlassTabBar.enqueueCurrentTrackNext stub not found")
        val replaced = ImmutableMethod(
            stub.definingClass,
            stub.name,
            stub.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) },
            stub.returnType,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(6),
        ).toMutable()
        replaced.addInstructionsWithLabels(
            0,
            """
                instance-of v0, p0, $PLAY_QUEUE_MGR
                if-eqz v0, :ret_false
                check-cast p0, $PLAY_QUEUE_MGR
                invoke-virtual {p0}, $PLAY_QUEUE_MGR->${getCurrentItem.name}()$PLAY_QUEUE_ITEM
                move-result-object v0
                if-eqz v0, :ret_false
                invoke-virtual {v0}, $PLAY_QUEUE_ITEM->getUrn()$URN
                move-result-object v0
                instance-of v1, v0, $TRACK_URN
                if-eqz v1, :ret_false
                check-cast v0, $TRACK_URN
                invoke-virtual {p0}, $PLAY_QUEUE_MGR->${getQueueSize.name}()I
                move-result v1
                if-lez v1, :ret_false
                invoke-virtual {p0}, $PLAY_QUEUE_MGR->${getCurrentPos.name}()I
                move-result v2
                add-int/lit8 v2, v2, 0x1
                if-gez v2, :check_max
                const/4 v2, 0x0
                :check_max
                if-le v2, v1, :pos_ok
                move v2, v1
                :pos_ok
                const/4 v1, 0x1
                new-array v3, v1, $TRACK_URN_ARRAY
                const/4 v1, 0x0
                aput-object v0, v3, v1
                const-string v4, "mini_player"
                invoke-virtual {p0, v2, v3, v4}, $PLAY_QUEUE_MGR->${insertAt.name}(I${TRACK_URN_ARRAY}Ljava/lang/String;)$PLAY_QUEUE_CTX
                const/4 v0, 0x1
                return v0
                :ret_false
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        extClass.methods.remove(stub)
        extClass.methods.add(replaced)
    }
}