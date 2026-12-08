package app.zaxor.patches.maps.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

private const val TTS_EXT = "Lapp/zaxor/extension/maps/MapsTtsEnhancement;"

private fun Instruction.mRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fRef(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.sRef(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun MethodReference.sameAs(other: MethodReference?): Boolean = other != null &&
    definingClass == other.definingClass && name == other.name &&
    returnType == other.returnType && parameterTypes == other.parameterTypes

private fun Instruction.allRegs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

private fun List<Instruction>.matchesShape(expected: String): Boolean =
    map { it.opcode.toString() } == expected.trim().split(Regex("\\s+"))

private fun List<Instruction>.targetIndex(index: Int): Int {
    val offset = take(index).sumOf { it.codeUnits } + (this[index] as OffsetInstruction).codeOffset
    var pos = 0
    forEachIndexed { i, insn ->
        if (pos == offset) return i
        pos += insn.codeUnits
    }
    throw PatchException("Invalid TTS branch target at $index (offset=$offset)")
}

/**
 * Improves turn-by-turn TTS reliability and street-name speech:
 * 1. Pre-warms the active TTS engine (System TTS or Google TTS) once in background when
 *    MapsActivity opens so the first 1-2 spoken prompts never drop on cold start.
 * 2. Prefers readable synthesized TTS prompts (full street names) over generic canned clips
 *    while preserving canned fallback and coexisting cleanly with System Voice / ElevenLabs.
 * 3. Runtime-toggleable in Customization Hub and respects Master Pause.
 *
 * Structural bytecode discovery adapted from fangkampanat/gmaps-patches (GPL-3.0).
 */
@Suppress("unused")
val navigationTtsEnhancementPatch = bytecodePatch(
    name = "Navigation TTS warmup & synthesized speech",
    description = "Pre-warms the TTS engine on Maps startup so early spoken directions don't drop, " +
        "and prefers synthesized street-name speech while keeping canned fallback. " +
        "Toggleable in Customization and respects Master Pause.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch)

    execute {
        val log = Logger.getLogger("app.zaxor.patches.maps.navigation.NavigationTtsEnhancementPatch")

        // 1. Pre-warm TTS once per process from MapsActivity.onResume
        val onResume = findMapsActivityMethod("onResume")
        onResume.addInstructionsAtLabel(
            0,
            "invoke-static/range { p0 .. p0 }, $TTS_EXT->warmUp(Landroid/app/Activity;)V",
        )

        // 2. Locate TTS provider factory (tts-temp + Application.getDir)
        val factories = mutableListOf<Method>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.PRIVATE.isSet(m.accessFlags) || m.returnType != "V" || m.parameterTypes.isNotEmpty()) continue
                val code = m.implementation?.instructions ?: continue
                if (code.any { it.sRef() == "tts-temp" } &&
                    code.any { it.mRef()?.toString() == "Landroid/app/Application;->getDir(Ljava/lang/String;I)Ljava/io/File;" }
                ) {
                    factories += m
                }
            }
        }
        val factoryDef = factories.singleOrNull()
            ?: throw PatchException("Expected one navigation TTS provider factory, found ${factories.size}")
        val owner = mutableClassDefBy(factoryDef.definingClass)
        val factory = owner.methods.single {
            it.name == factoryDef.name && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        val h = factory.implementation!!.instructions.toList()
        val gate = h.indices.singleOrNull {
            h[it].mRef()?.toString() == "Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V"
        }?.plus(1) ?: throw PatchException("Missing unique TTS cache initialization in $factory")

        val pairAt = h.indices.singleOrNull { idx ->
            idx > gate && h[idx].mRef()?.let { ref ->
                ref.name == "<init>" && ref.parameterTypes.size == 2 &&
                    ref.parameterTypes[0] == ref.parameterTypes[1] &&
                    h.getOrNull(idx + 1)?.opcode == Opcode.IPUT_OBJECT &&
                    h[idx + 1].fRef()?.definingClass == owner.type &&
                    h[idx + 1].fRef()?.type == ref.definingClass
            } == true
        } ?: throw PatchException("Missing unique TTS provider pair store in $factory")
        val providerType = h[pairAt].mRef()!!.parameterTypes[0].toString()
        val creations = (gate until pairAt).filter {
            h[it].opcode == Opcode.INVOKE_VIRTUAL && h[it].mRef()?.let { call ->
                call.parameterTypes.size == 2 &&
                    classDefByOrNull(call.returnType)?.interfaces?.contains(providerType) == true
            } == true
        }
        if (creations.size != 2) throw PatchException("Expected 2 TTS dynamic creation calls, found ${creations.size}")
        val create = creations.first()

        // Verify gate scratch register: instruction after gate is MOVE_RESULT_OBJECT into a local
        // overwritten immediately on both the stock path (gate+1) and the create path (create+2).
        val gateMove = h.getOrNull(gate + 1)
        if (gateMove?.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Unexpected instruction at TTS gate+1: ${gateMove?.opcode}")
        }
        val gateScratchReg = (gateMove as OneRegisterInstruction).registerA
        val createArgs = h[create].allRegs()
        if (gateScratchReg > 15 || gateScratchReg in createArgs) {
            throw PatchException("TTS gate scratch v$gateScratchReg unsafe for create args $createArgs")
        }

        // 3. Locate audio resolver (single File.canRead() call)
        val resolver = owner.methods.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.size == 1 && m.returnType.startsWith("L") &&
                m.implementation?.instructions?.count { it.mRef()?.toString() == "Ljava/io/File;->canRead()Z" } == 1
        } ?: throw PatchException("Missing unique navigation audio resolver in ${owner.type}")
        val g = resolver.implementation!!.instructions.toList()
        val loggedAudio = g.any { insn ->
            insn.opcode == Opcode.INVOKE_DIRECT_RANGE && insn.mRef()?.let {
                it.name == "<init>" && it.definingClass == resolver.returnType &&
                    it.parameterTypes.size == 5 && it.parameterTypes[0].toString() == "Ljava/io/File;" &&
                    it.parameterTypes[3].toString() == "Z"
            } == true
        }
        val mergedReturn = loggedAudio && g.matchesShape(
            """
            INVOKE_DIRECT MOVE_RESULT CONST_4 CONST_4 IF_EQZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ
            INVOKE_VIRTUAL MOVE_RESULT_OBJECT CHECK_CAST IGET_OBJECT IGET_OBJECT IGET_OBJECT INVOKE_STATIC
            MOVE_RESULT_OBJECT IGET_OBJECT INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ CONST_4 MOVE GOTO
            MOVE MOVE_OBJECT IF_NEZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT
            INVOKE_INTERFACE MOVE_RESULT_OBJECT MOVE_OBJECT IF_EQZ INVOKE_VIRTUAL MOVE_RESULT
            IF_EQZ INVOKE_VIRTUAL MOVE_RESULT IF_EQZ IGET_OBJECT IGET_OBJECT IGET_OBJECT NEW_INSTANCE
            INVOKE_DIRECT_RANGE MOVE_OBJECT GOTO IGET_OBJECT NEW_INSTANCE SGET_OBJECT INVOKE_DIRECT CONST_STRING
            INVOKE_VIRTUAL RETURN_OBJECT
            """,
        )
        val unmergedLogged = loggedAudio && !mergedReturn && g.matchesShape(
            """
            INVOKE_DIRECT MOVE_RESULT CONST_4 CONST_4 IF_EQZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ
            INVOKE_VIRTUAL MOVE_RESULT_OBJECT CHECK_CAST IGET_OBJECT IGET_OBJECT IGET_OBJECT INVOKE_STATIC
            MOVE_RESULT_OBJECT IGET_OBJECT INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ CONST_4 MOVE GOTO
            MOVE MOVE_OBJECT IF_NEZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT
            INVOKE_INTERFACE MOVE_RESULT_OBJECT MOVE_OBJECT IF_NEZ RETURN_OBJECT INVOKE_VIRTUAL MOVE_RESULT
            IF_EQZ INVOKE_VIRTUAL MOVE_RESULT IF_EQZ IGET_OBJECT IGET_OBJECT IGET_OBJECT NEW_INSTANCE
            INVOKE_DIRECT_RANGE RETURN_OBJECT IGET_OBJECT NEW_INSTANCE SGET_OBJECT INVOKE_DIRECT CONST_STRING
            INVOKE_VIRTUAL RETURN_OBJECT
            """,
        )
        val mergedReturn2649 = loggedAudio && !mergedReturn && !unmergedLogged && g.matchesShape(
            """
            INVOKE_DIRECT MOVE_RESULT CONST_4 CONST_4 IF_EQZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ
            INVOKE_VIRTUAL MOVE_RESULT_OBJECT CHECK_CAST IGET_OBJECT IGET_OBJECT IGET_OBJECT INVOKE_STATIC
            MOVE_RESULT_OBJECT IGET_OBJECT INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ CONST_4 GOTO MOVE_OBJECT
            IF_NEZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT INVOKE_INTERFACE
            MOVE_RESULT_OBJECT IF_EQZ INVOKE_VIRTUAL MOVE_RESULT IF_EQZ INVOKE_VIRTUAL MOVE_RESULT IF_EQZ
            IGET_OBJECT IGET_OBJECT IGET_OBJECT NEW_INSTANCE MOVE INVOKE_DIRECT_RANGE GOTO IGET_OBJECT
            NEW_INSTANCE SGET_OBJECT INVOKE_DIRECT CONST_STRING INVOKE_VIRTUAL MOVE_OBJECT RETURN_OBJECT
            """,
        )
        val unlogged = !loggedAudio && resolver.implementation!!.registerCount == 8 && g.matchesShape(
            """
            INVOKE_DIRECT MOVE_RESULT CONST_4 CONST_4 IF_EQZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ
            INVOKE_VIRTUAL MOVE_RESULT_OBJECT CHECK_CAST IGET_OBJECT IGET_OBJECT IGET_OBJECT INVOKE_STATIC
            MOVE_RESULT_OBJECT IGET_OBJECT INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ CONST_4 GOTO MOVE_OBJECT
            IF_NEZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ INVOKE_VIRTUAL MOVE_RESULT_OBJECT INVOKE_INTERFACE
            MOVE_RESULT_OBJECT IF_NEZ GOTO INVOKE_VIRTUAL MOVE_RESULT IF_EQZ INVOKE_VIRTUAL MOVE_RESULT IF_EQZ
            IGET_OBJECT IGET_OBJECT NEW_INSTANCE INVOKE_DIRECT RETURN_OBJECT
            """,
        )
        if (!mergedReturn && !unmergedLogged && !mergedReturn2649 && !unlogged) {
            throw PatchException("Unrecognized navigation audio resolver shape in $resolver")
        }
        val dynamicAt = when {
            mergedReturn2649 -> 27
            loggedAudio -> 29
            else -> 27
        }
        val lookupAt = dynamicAt + 2
        val fieldsAt = when {
            mergedReturn2649 -> 38
            mergedReturn -> 41
            loggedAudio -> 42
            else -> 39
        }
        val ctorAt = when {
            mergedReturn2649 -> 43
            mergedReturn -> 45
            loggedAudio -> 46
            else -> 42
        }
        val dynamicGetter = g[dynamicAt].mRef()!!
        val lookup = g[lookupAt].mRef()!!
        val firstField = g[fieldsAt].fRef()!!
        val secondField = g[fieldsAt + 1].fRef()!!
        val eventField = if (loggedAudio) g[fieldsAt + 2].fRef()!! else null
        val alertCtor = g[ctorAt].mRef()!!
        if (dynamicGetter.definingClass != owner.type || dynamicGetter.returnType != providerType ||
            lookup.definingClass != providerType || lookup.returnType != "Ljava/io/File;" ||
            alertCtor.definingClass != resolver.returnType || alertCtor.name != "<init>"
        ) {
            throw PatchException("Resolver method references failed invariant check in $resolver")
        }

        // 4. Locate readiness check method
        val ready = owner.methods.singleOrNull { m ->
            m.returnType == "Z" && m.parameterTypes.size == 1 && m.implementation?.instructions?.any {
                it.opcode == Opcode.CHECK_CAST &&
                    ((it as ReferenceInstruction).reference as TypeReference).type == resolver.returnType
            } == true
        } ?: throw PatchException("Missing unique navigation audio readiness check in ${owner.type}")
        val f = ready.implementation!!.instructions.toList()
        val mergedReady = f.matchesShape(
            """
            INVOKE_VIRTUAL MOVE_RESULT_OBJECT CONST_4 IF_EQZ INVOKE_DIRECT MOVE_RESULT CONST_4 IF_EQZ
            INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ SGET_OBJECT CHECK_CAST IGET_OBJECT IF_NE MOVE RETURN
            """,
        )
        val unmergedReady = !mergedReady && f.matchesShape(
            """
            INVOKE_VIRTUAL MOVE_RESULT_OBJECT CONST_4 IF_EQZ INVOKE_DIRECT MOVE_RESULT CONST_4 IF_EQZ
            INVOKE_VIRTUAL MOVE_RESULT_OBJECT IF_EQZ SGET_OBJECT CHECK_CAST IGET_OBJECT IF_EQ RETURN RETURN RETURN
            """,
        )
        if ((!mergedReady && !unmergedReady) || ready.implementation!!.registerCount != 5) {
            throw PatchException("Unrecognized navigation audio readiness shape in $ready")
        }
        // Verify v1 is dead after index 7 so we can use it cleanly as scratch before index 14
        if (f[7].opcode != Opcode.IF_EQZ || (f[7] as OneRegisterInstruction).registerA != 1 ||
            (8 until f.size).any { 1 in f[it].allRegs() }
        ) {
            throw PatchException("Unexpected register usage in readiness check $ready")
        }

        // All structural invariants passed — apply runtime-gated hooks!
        // A. Factory gate: when preferSynthesized() is true, jump to dual-provider creation.
        factory.addInstructionsWithLabels(
            gate,
            """
                invoke-static {}, $TTS_EXT->preferSynthesized()Z
                move-result v$gateScratchReg
                if-nez v$gateScratchReg, :zaxor_create_both
            """.trimIndent(),
            ExternalLabel("zaxor_create_both", factory.implementation!!.instructions[create]),
        )

        // B. Resolver prefix: when preferSynthesized() is true and synthesized file is readable, return it first.
        val resolverParamSlots = 1 + resolver.parameterTypes.sumOf {
            val s = it.toString()
            if (s == "J" || s == "D") 2 else 1
        }
        val resolverLocals = (resolver.implementation?.registerCount ?: 0) - resolverParamSlots
        if (resolverLocals < 6) {
            throw PatchException("Navigation audio resolver $resolver has only $resolverLocals local registers; requires >= 6")
        }
        val resolverPrefix = if (loggedAudio) """
            invoke-static {}, $TTS_EXT->preferSynthesized()Z
            move-result v0
            if-eqz v0, :zaxor_original
            invoke-virtual {p0}, $dynamicGetter
            move-result-object v0
            if-eqz v0, :zaxor_original
            invoke-interface {v0, p1}, $lookup
            move-result-object v1
            if-eqz v1, :zaxor_original
            invoke-virtual {v1}, Ljava/io/File;->exists()Z
            move-result v2
            if-eqz v2, :zaxor_original
            invoke-virtual {v1}, Ljava/io/File;->canRead()Z
            move-result v2
            if-eqz v2, :zaxor_original
            iget-object v2, p0, $firstField
            iget-object v3, p0, $secondField
            const/4 v4, 0x0
            iget-object v5, p0, $eventField
            new-instance v0, ${resolver.returnType}
            invoke-direct/range {v0 .. v5}, $alertCtor
            return-object v0
            :zaxor_original
            nop
        """ else """
            invoke-static {}, $TTS_EXT->preferSynthesized()Z
            move-result v0
            if-eqz v0, :zaxor_original
            invoke-virtual {p0}, $dynamicGetter
            move-result-object v0
            if-eqz v0, :zaxor_original
            invoke-interface {v0, p1}, $lookup
            move-result-object v1
            if-eqz v1, :zaxor_original
            invoke-virtual {v1}, Ljava/io/File;->exists()Z
            move-result v2
            if-eqz v2, :zaxor_original
            invoke-virtual {v1}, Ljava/io/File;->canRead()Z
            move-result v2
            if-eqz v2, :zaxor_original
            iget-object v3, p0, $firstField
            iget-object v4, p0, $secondField
            const/4 v5, 0x0
            new-instance v2, ${resolver.returnType}
            invoke-direct {v2, v1, v3, v4, v5}, $alertCtor
            return-object v2
            :zaxor_original
            nop
        """
        resolver.addInstructionsWithLabels(0, resolverPrefix.trimIndent())

        // C. Readiness check: when preferSynthesized() is true, treat synthesized cache as ready too.
        val readyTrueTarget = ready.implementation!!.instructions[if (mergedReady) 15 else 16]
        ready.addInstructionsWithLabels(
            14,
            """
                invoke-static {}, $TTS_EXT->preferSynthesized()Z
                move-result v1
                if-nez v1, :zaxor_ready_true
            """.trimIndent(),
            ExternalLabel("zaxor_ready_true", readyTrueTarget),
        )

        markZaxorPatched("ttsEnhancePatched")
        log.info("NavigationTtsEnhancement: hooked $factory, $resolver, $ready + MapsActivity.onResume warmup")
    }
}
