// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/RestoreHomeScrollPatch.kt
// Kotlin / Morphe Patcher 2.7 / Live-toggleable Home vertical & carousel scroll position restoration
// Derived from sircoderin/morphe-patches (GPL-3.0), upgraded with Spotify X0R live toggle & safe diagnostics.

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.HOME_LIST_BRIDGE_CLASS
import app.zaxor.patches.spotify.shared.SpotifyConstants.HOME_SCROLL_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.fieldRefOrNull
import app.zaxor.patches.spotify.shared.localRegisterCount
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.methodRefOrNull
import app.zaxor.patches.spotify.shared.typeRefOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"
private const val LINEAR_LM = "Landroidx/recyclerview/widget/LinearLayoutManager;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val LIST = "Ljava/util/List;"
private const val VIEW = "Landroid/view/View;"

private object SpViewDataHoldersRestoreFp : Fingerprint(
    filters = listOf(
        string("viewDataHoldersSize"),
        methodCall(definingClass = "Landroid/os/BaseBundle;", name = "getInt", parameters = listOf("Ljava/lang/String;", "I"), returnType = "I"),
    ),
)

private object SpViewDataHoldersSerializeFp : Fingerprint(
    returnType = "Landroid/os/Bundle;",
    filters = listOf(
        string("viewDataHoldersSize"),
        methodCall(definingClass = "Landroid/os/BaseBundle;", name = "putInt", parameters = listOf("Ljava/lang/String;", "I"), returnType = "V"),
    ),
)

// Spotify 9.2.8+ forward-compatible Home scroll restore helper (sircoderin@ba08b4fc GPL-3.0 parity)
private object SpScrollRestoreHelperFp : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("first_visible_offset_fraction"),
        string("first_visible_item_id"),
    ),
)

private object SpHomeStartLoopFp : Fingerprint(
    filters = listOf(
        string("EvoLoadableResource :: startLoop"),
        methodCall(parameters = listOf("Z")),
    ),
)

private object SpHomeCarouselCtorFp : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(
        newInstance("Ljava/util/LinkedHashMap;"),
        newInstance("Lcom/spotify/home/evopage/element/imagelinks/ImageLinkCarouselElementUI\$view\$1\$1;"),
    ),
)

private object SpScrollToPosOffsetFp : Fingerprint(
    definingClass = LINEAR_LM,
    returnType = "V",
    parameters = listOf("I", "I"),
    custom = { method, _ ->
        method.implementation?.instructions?.map { it.opcode } == listOf(
            Opcode.IPUT, Opcode.IPUT, Opcode.IGET_OBJECT, Opcode.IF_EQZ,
            Opcode.CONST_4, Opcode.IPUT, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID,
        )
    },
)

private fun constBefore(instructions: List<Instruction>, index: Int, register: Int): Int? {
    for (i in index - 1 downTo 0) {
        val ins = instructions[i]
        if (ins is OneRegisterInstruction && ins.registerA == register) {
            return if (ins.opcode == Opcode.CONST_4 || ins.opcode == Opcode.CONST_16 || ins.opcode == Opcode.CONST) {
                (ins as NarrowLiteralInstruction).narrowLiteral
            } else null
        }
    }
    return null
}

private fun findGetPositionCall(method: Method): MethodReference? =
    method.implementation?.instructions?.firstNotNullOfOrNull { insn ->
        val ref = insn.methodRefOrNull()
        ref?.takeIf {
            insn.opcode == Opcode.INVOKE_STATIC && it.returnType == "I" &&
                it.parameterTypes.map(Any::toString) == listOf(VIEW)
        }
    }

private object SpFindFirstVisibleFp : Fingerprint(
    definingClass = LINEAR_LM,
    returnType = "I",
    parameters = emptyList(),
    custom = { method, _ ->
        val insns = method.implementation?.instructions?.toList().orEmpty()
        val callIdx = insns.indexOfFirst { insn ->
            val ref = insn.methodRefOrNull()
            insn.opcode == Opcode.INVOKE_VIRTUAL && ref != null && ref.definingClass == LINEAR_LM &&
                ref.returnType == VIEW && ref.parameterTypes.map(Any::toString) == listOf("I", "I", "Z", "Z")
        }
        val call = insns.getOrNull(callIdx) as? FiveRegisterInstruction
        call != null &&
            constBefore(insns, callIdx, call.registerD) == 0 &&
            constBefore(insns, callIdx, call.registerF) == 0 &&
            constBefore(insns, callIdx, call.registerG) == 1 &&
            findGetPositionCall(method) != null
    },
)

private object SpRvInterceptTouchFp : Fingerprint(
    definingClass = RECYCLER_VIEW,
    name = "onInterceptTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

private fun FieldReference.smali() = "$definingClass->$name:$type"

@Suppress("unused")
val restoreHomeScrollPatch = bytecodePatch(
    name = "Restore Home scroll position",
    description = "Fixes the blank Home feed after pressing Back from an album and restores vertical and carousel scroll positions (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        val log = Logger.getLogger("SpotifyHomeScroll")
        var restoreHooked = false
        var serializeHooked = false

        // 1. Hook restore + emission
        val restoreMatch = SpViewDataHoldersRestoreFp.matchOrNull()
        if (restoreMatch != null) {
            val method = restoreMatch.method
            val insns = method.implementation!!.instructions.toList()
            val getIntIdx = restoreMatch.instructionMatches.last().index
            val getInt = insns[getIntIdx] as FiveRegisterInstruction
            val bundleReg = getInt.registerC
            val scratch = getInt.registerD
            val savedReg = (insns[getIntIdx + 1] as OneRegisterInstruction).registerA
            val homePage = (getIntIdx - 1 downTo 0).firstNotNullOfOrNull { i ->
                val f = insns[i].fieldRefOrNull()
                if (insns[i].opcode == Opcode.IGET_OBJECT && f != null && f.type == BUNDLE &&
                    (insns[i] as TwoRegisterInstruction).registerA == bundleReg
                ) f.definingClass else null
            }
            val rvField = insns.firstNotNullOfOrNull { ins ->
                ins.fieldRefOrNull()?.takeIf { it.type == RECYCLER_VIEW && (homePage == null || it.definingClass == homePage) }
            }
            val updateReg = method.implementation!!.registerCount - 1
            val ifGtIdx = (getIntIdx + 1 until insns.size).firstOrNull { insns[it].opcode == Opcode.IF_GT } ?: -1
            val updateType = if (ifGtIdx > 0) {
                (ifGtIdx - 1 downTo getIntIdx).firstNotNullOfOrNull { i ->
                    val f = insns[i].fieldRefOrNull()
                    if (insns[i].opcode == Opcode.IGET_OBJECT && f != null && f.type == LIST &&
                        (insns[i] as TwoRegisterInstruction).registerB == updateReg
                    ) f.definingClass else null
                }
            } else null

            if (homePage != null && rvField != null && updateType != null) {
                val castIdx = insns.indices.firstOrNull { i ->
                    insns[i].opcode == Opcode.CHECK_CAST && insns[i].typeRefOrNull()?.type == updateType &&
                        insns.getOrNull(i + 1)?.let { n -> n.opcode == Opcode.CHECK_CAST && n.typeRefOrNull()?.type == homePage } == true
                } ?: -1
                val loadIdx = if (castIdx >= 0) {
                    (castIdx + 2 until insns.size).firstOrNull { i ->
                        insns[i].opcode == Opcode.IGET_OBJECT && insns[i].fieldRefOrNull()?.let {
                            it.definingClass == homePage && it.name == rvField.name
                        } == true
                    } ?: -1
                } else -1

                // Collect both insertion sites and apply strictly in descending index order so offsets never drift.
                val p0Reg = method.implementation!!.registerCount - 2
                val p1Reg = method.implementation!!.registerCount - 1
                val insertions = mutableListOf<Pair<Int, String>>()
                if (scratch <= 15 && savedReg <= 15 && p0Reg <= 15) {
                    insertions += (getIntIdx + 2) to """
                        iget-object v$scratch, p0, ${rvField.smali()}
                        invoke-static { v$scratch, v$savedReg }, $HOME_SCROLL_CLASS->onRestore(Landroid/view/View;I)I
                        move-result v$savedReg
                    """.trimIndent()
                }
                if (loadIdx >= 0) {
                    val listReg = (insns[loadIdx] as OneRegisterInstruction).registerA
                    if (listReg <= 15 && p1Reg <= 15) {
                        insertions += (loadIdx + 1) to
                            "invoke-static { v$listReg, p1 }, $HOME_SCROLL_CLASS->onEmission(Landroid/view/View;Ljava/lang/Object;)V"
                    }
                }
                for ((idx, smali) in insertions.sortedByDescending { it.first }) {
                    method.addInstructions(idx, smali)
                }
                if (insertions.isNotEmpty()) restoreHooked = true
                log.info("Hooked Home restore & emission in ${method.definingClass}->${method.name} (${insertions.size} sites)")
            }
        }

        // 2. Hook serialize() (9.2.4/9.2.6) OR dual-mode 9.2.8+ ScrollRestoreHelper fallback
        SpViewDataHoldersSerializeFp.matchOrNull()?.method?.let { ser ->
            val insns = ser.implementation!!.instructions.toList()
            val idx = insns.indexOfFirst { it.opcode == Opcode.IGET_OBJECT && it.fieldRefOrNull()?.type == RECYCLER_VIEW }
            if (idx >= 0) {
                val reg = (insns[idx] as OneRegisterInstruction).registerA
                ser.addInstructions(idx + 1, "invoke-static/range { v$reg .. v$reg }, $HOME_SCROLL_CLASS->onSave(Landroid/view/View;)V")
                serializeHooked = true
            }
        }

        if (!restoreHooked && !serializeHooked) {
            val helperMatch = SpScrollRestoreHelperFp.matchOrNull()
            if (helperMatch != null) {
                val helper = helperMatch.classDef
                val helperType = helper.type
                val instFields = helper.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
                val listField = instFields.singleOrNull { it.type == RECYCLER_VIEW }
                val bundleField = instFields.singleOrNull { it.type == BUNDLE }
                val rowIdsField = instFields.singleOrNull { it.type == LIST }
                val ctor = helper.methods.singleOrNull { m ->
                    m.name == "<init>" && m.parameterTypes.map { it.toString() }.containsAll(listOf(RECYCLER_VIEW, BUNDLE))
                }
                val saveMethod = helper.methods.singleOrNull { it.returnType == BUNDLE && it.parameterTypes.isEmpty() }
                if (listField != null && bundleField != null && rowIdsField != null && ctor != null && saveMethod != null) {
                    val ctorInsns = ctor.implementation!!.instructions.toList()
                    val headerField = ctorInsns.mapNotNull { ins ->
                        ins.fieldRefOrNull()?.takeIf { ins.opcode == Opcode.IPUT && it.definingClass == helperType && it.type == "I" }
                    }.distinctBy { it.name }.singleOrNull()
                    val retIdx = ctorInsns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                    val writers = Fingerprint(
                        filters = listOf(
                            fieldAccess(
                                opcode = Opcode.IPUT_OBJECT,
                                definingClass = helperType,
                                name = rowIdsField.name,
                                type = LIST,
                            ),
                        ),
                        custom = { _, cls -> cls.type != helperType },
                    ).matchAll()
                    val writer = writers.singleOrNull()
                    if (headerField != null && retIdx >= 0 && ctor.parameterTypes.size >= 3 && writer != null) {
                        val mutHelper = mutableClassDefBy(helperType)
                        val mutCtor = mutHelper.methods.single {
                            it.name == ctor.name && it.parameterTypes == ctor.parameterTypes && it.returnType == ctor.returnType
                        }
                        val mutSave = mutHelper.methods.single {
                            it.name == saveMethod.name && it.parameterTypes == saveMethod.parameterTypes && it.returnType == saveMethod.returnType
                        }
                        val putIdx = writer.instructionMatches.single().index
                        val put = writer.method.implementation!!.instructions.toList()[putIdx] as TwoRegisterInstruction
                        val ctorRegsOk = mutCtor.implementation!!.registerCount <= 16
                        val paramWords = 1 + ctor.parameterTypes.sumOf { p ->
                            val s = p.toString()
                            if (s == "J" || s == "D") 2 else 1
                        }
                        if (ctorRegsOk && paramWords >= 4 && put.registerA <= 15 && put.registerB <= 15) {
                            mutCtor.addInstructions(
                                retIdx,
                                """
                                    iget-object p1, p0, ${listField.smali()}
                                    iget-object p2, p0, ${bundleField.smali()}
                                    iget p3, p0, $helperType->${headerField.name}:I
                                    invoke-static { p0, p1, p2, p3 }, $HOME_SCROLL_CLASS->onRestoreHelper(Ljava/lang/Object;Landroid/view/View;Landroid/os/Bundle;I)Landroid/os/Bundle;
                                    move-result-object p2
                                    iput-object p2, p0, ${bundleField.smali()}
                                """.trimIndent(),
                            )
                            writer.method.addInstructions(
                                putIdx + 1,
                                "invoke-static { v${put.registerB}, v${put.registerA} }, $HOME_SCROLL_CLASS->onRowIds(Ljava/lang/Object;Ljava/util/List;)V",
                            )
                            mutSave.addInstructions(
                                0,
                                "invoke-static/range { p0 .. p0 }, $HOME_SCROLL_CLASS->onSaveHelper(Ljava/lang/Object;)V",
                            )
                            restoreHooked = true
                            serializeHooked = true
                            log.info("Hooked 9.2.8+ Home scroll restore helper in $helperType")
                        }
                    }
                }
            }
        }

        // 3. Hook cache-only restore load strategy (gated by live switch!)
        SpHomeStartLoopFp.matchOrNull()?.let { loopMatch ->
            val called = loopMatch.instructionMatches.last().methodReference
            val strat = Fingerprint(
                definingClass = called.definingClass,
                name = called.name,
                returnType = called.returnType,
                parameters = called.parameterTypes.map { it.toString() },
            ).matchOrNull()?.method
            if (strat != null && !AccessFlags.STATIC.isSet(strat.accessFlags) &&
                strat.parameterTypes.size == 1 && strat.parameterTypes[0] == "Z" && strat.localRegisterCount() >= 1
            ) {
                val insns = strat.implementation!!.instructions.toList()
                val flagReg = strat.implementation!!.registerCount - 1
                val ifIdx = insns.indexOfFirst { it.opcode == Opcode.IF_EQZ && (it as OneRegisterInstruction).registerA == flagReg }
                val sget = insns.getOrNull(ifIdx + 1)
                val field = sget?.fieldRefOrNull()
                if (ifIdx >= 0 && sget?.opcode == Opcode.SGET_OBJECT && field != null && field.type == strat.returnType) {
                    strat.addInstructionsWithLabels(
                        0,
                        """
                            if-eqz p1, :original
                            invoke-static {}, $HOME_SCROLL_CLASS->shouldForceCacheRestore()Z
                            move-result v0
                            if-eqz v0, :original
                            sget-object v0, ${field.smali()}
                            return-object v0
                        """.trimIndent(),
                        ExternalLabel("original", strat.implementation!!.instructions.first()),
                    )
                }
            }
        }

        // 4. Hook shared carousel scroll state map
        SpHomeCarouselCtorFp.matchOrNull()?.let { carMatch ->
            val ctor = carMatch.method
            val insns = ctor.implementation!!.instructions.toList()
            val newIdx = carMatch.instructionMatches.first().index
            val reg = (insns[newIdx] as OneRegisterInstruction).registerA
            val initIdx = (newIdx + 1 until insns.size).firstOrNull { i ->
                val ref = insns[i].methodRefOrNull()
                insns[i].opcode == Opcode.INVOKE_DIRECT && ref?.definingClass == "Ljava/util/LinkedHashMap;" &&
                    ref.name == "<init>" && ref.parameterTypes.isEmpty() &&
                    (insns[i] as FiveRegisterInstruction).registerC == reg
            }
            if (initIdx != null) {
                ctor.addInstructions(
                    initIdx + 1,
                    """
                        invoke-static {}, $HOME_SCROLL_CLASS->carouselStates()Ljava/util/LinkedHashMap;
                        move-result-object v$reg
                    """.trimIndent(),
                )
            }
        }

        // 5. Wire HomeListBridge + RecyclerView touch cancel
        val bridgesWired = wireListBridges()
        if (!restoreHooked || !serializeHooked || !bridgesWired) {
            throw app.morphe.patcher.patch.PatchException(
                "Restore Home scroll position incomplete (restore=$restoreHooked, serialize=$serializeHooked, bridges=$bridgesWired)",
            )
        }
        markSpotifyFeatureApplied(SpotifyFeatureId.RESTORE_HOME_SCROLL)
    }
}

private fun BytecodePatchContext.wireListBridges(): Boolean {
    val touchMatch = SpRvInterceptTouchFp.matchOrNull() ?: return false
    val findFirst = SpFindFirstVisibleFp.matchOrNull()?.method ?: return false
    val getPos = findGetPositionCall(findFirst) ?: return false
    val rvClass = touchMatch.classDef
    val lmField = rvClass.instanceFields.singleOrNull { it.type == getPos.definingClass } ?: return false
    val scrollMethod = SpScrollToPosOffsetFp.matchOrNull()?.method ?: return false

    val bridgeCls = mutableClassDefBy(HOME_LIST_BRIDGE_CLASS)
    val childPosMethod = bridgeCls.methods.single { it.name == "childPosition" }
    replaceBody(
        childPosMethod,
        """
            invoke-static { p0 }, ${getPos.definingClass}->${getPos.name}(Landroid/view/View;)I
            move-result p0
            return p0
        """.trimIndent(),
    )

    val scrollBridge = bridgeCls.methods.single { it.name == "scrollToPositionWithOffset" }
    replaceBody(
        scrollBridge,
        """
            check-cast p0, $RECYCLER_VIEW
            iget-object p0, p0, ${rvClass.type}->${lmField.name}:${lmField.type}
            instance-of p3, p0, ${scrollMethod.definingClass}
            if-eqz p3, :not_linear
            check-cast p0, ${scrollMethod.definingClass}
            invoke-virtual { p0, p1, p2 }, ${scrollMethod.definingClass}->${scrollMethod.name}(II)V
            const/4 p3, 0x1
            return p3
            :not_linear
            const/4 p3, 0x0
            return p3
        """.trimIndent(),
    )

    touchMatch.method.addInstructions(
        0,
        "invoke-static/range { p0 .. p1 }, $HOME_SCROLL_CLASS->onListTouch(Landroid/view/View;Landroid/view/MotionEvent;)V",
    )
    return true
}

private fun replaceBody(method: MutableMethod, smali: String) {
    method.removeInstructions(0, method.implementation!!.instructions.count())
    method.addInstructionsWithLabels(0, smali)
}
