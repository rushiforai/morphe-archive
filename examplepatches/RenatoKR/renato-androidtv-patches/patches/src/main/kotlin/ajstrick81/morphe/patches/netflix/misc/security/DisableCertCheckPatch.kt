package ajstrick81.morphe.patches.netflix.misc.security

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import ajstrick81.morphe.patches.netflix.nativehook.MainActivityOnCreateFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.MainActivityOnResumeFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.MainActivityOnStartFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.NetflixApplicationOnCreateFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.NetflixService28OnReceiveFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.NetflixService30OnReceiveFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.NetflixService36OnReceiveFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.NetflixServiceNotifyOnReceiveFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.NetflixServiceOnCreateFingerprint
import ajstrick81.morphe.patches.netflix.shared.Constants
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import ajstrick81.morphe.patches.netflix.nativehook.BugsnagPerformCreateFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.HdmiPluggedReceiverFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.NetflixServiceGibbonStartupFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.SetFocusOutEndInit1Fingerprint
import ajstrick81.morphe.patches.netflix.nativehook.SetFocusOutEndInit2Fingerprint
import ajstrick81.morphe.patches.netflix.nativehook.NetflixServiceTtsReceiverFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.BugsnagPerformCreateOnReceiveFingerprint
import ajstrick81.morphe.patches.netflix.nativehook.GmsZzaOnCreateFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

// ─────────────────────────────────────────────────────────────────────────────
// Disable Netflix's DexGuard application CertCheck (anti-tamper).
//
// Any Morphe-signed Netflix build trips DexGuard's runtime signing-cert check
// and self-crashes ~2.5s after launch (see DexGuardCertCheckFingerprint). This
// is a hard prerequisite for EVERY Netflix patch on this repo: without it a
// re-signed Netflix never stays up long enough to do anything.
//
// The check's whole run() method does nothing but "verify cert → else crash".
// Its non-crash outcome is simply to return, so neutralising it is a no-op:
// prepend `return-void` at index 0 so run() returns before the verifier or the
// kill path can execute. No register use, no fallout — the app proceeds exactly
// as it would on a genuine-cert pass.
//
// Anchored purely on the unique crash string, so it survives DexGuard's
// per-build name rotation. Default-enabled: it must run for any re-signed build.
// If DexGuard adds native-side reinforcement in a later version this Java no-op
// may not be sufficient — re-check logcat for a new crash tag if a bump breaks it.
// ─────────────────────────────────────────────────────────────────────────────
@Suppress("unused")
val disableCertCheckPatch = bytecodePatch(
    name = "Disable Netflix CertCheck",
    description = "Neutralises Netflix's DexGuard signing-certificate anti-tamper check so a " +
        "re-signed build doesn't self-crash on launch. Required for every Netflix patch.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // Legacy anchor (<= 13.2.2): the unique crash string. On 13.2.5+ DexGuard
        // encrypts its strings and this fingerprint no longer resolves (verified
        // with Morphe CLI 2.3.0 against the device-pulled 29003 APK, where the
        // hard .method access aborted the whole patch run). There the check's
        // kill path funnels into the shared destroy-process utility, so as a
        // fallback we neutralize that utility instead (see
        // DestroyProcessFingerprint): a failed verify then logs and returns
        // instead of tearing the process down. Verified in the emulator —
        // without it a re-signed 29003 build dies by SIGKILL ~0.4s after launch.
        val legacy = DexGuardCertCheckFingerprint.methodOrNull
        if (legacy != null) {
            legacy.addInstructions(0, "return-void")
        } else {
            // 13.2.5+ fallback (two tamper-response layers, both verified in
            // the emulator against the device-pulled 29003 APK):
            //  1. the check thread's kill path through the shared
            //     destroy-process utility (SIGKILL ~0.4s after launch), and
            //  2. the DexGuard RASP callback's CERTIFICATE_TAMPER response
            //     crashing BugsnagContentProvider.onCreate (divide by zero)
            //     during early provider init.
            // Neutralizing both lets a re-signed build reach the UI; the cost
            // is no Bugsnag auto-init and no-op crash-teardown utility calls.
            DestroyProcessFingerprint.method.addInstructions(0, "return-void")
            BugsnagProviderOnCreateFingerprint.method.addInstructions(
                0,
                "const/4 v0, 0x1\nreturn v0",
            )
            // Same tripwire in the next early-init providers (Firebase, then
            // PreAppReco). InitializationProvider is deliberately NOT
            // neutralized: its onCreate runs the androidx.startup initializers,
            // including ProcessLifecycleInitializer — without it the process
            // lifecycle owner never registers its callbacks, the
            // serviceAttach lifecycle observer never fires, NetflixService is
            // never bound and the app hangs on splash (verified in emulator
            // recon28 with verbose Netflix logs). Its own tripwire, if any,
            // must be neutralized inside the onCreate/initializers instead.
            listOf(
                FirebaseProviderOnCreateFingerprint,
                PreAppRecoProviderOnCreateFingerprint,
            ).forEach { fingerprint ->
                fingerprint.method.addInstructions(
                    0,
                    "const/4 v0, 0x1\nreturn v0",
                )
            }
            // With FirebaseInitProvider neutralized, the default FirebaseApp
            // is never initialized; the sole FirebaseInstanceId consumer
            // (GCM registration, run during NetflixService init) then crashes
            // startup. Neutralize its entry (no GCM push registration).
            GcmRegistrationFingerprint.method.addInstructions(0, "return-void")
            // NetflixService$28 (HDMI_AUDIO_PLUG receiver) embeds a CG trap
            // block after the div site: neutralizing the div let execution
            // reach Toast.makeText with a corrupted null Context (NPE in
            // emulator recon36, right at gibbonStartup). The receiver only
            // does audio-plug housekeeping, irrelevant to startup/UI —
            // neutralize its entry outright (documented trade-off). Optional:
            // the $28 obfuscated name re-minifies per build (absent on
            // 29005) — skip when unresolved.
            NetflixService28OnReceiveFingerprint.methodOrNull?.let { method ->
                method.addInstructions(0, "return-void")
            }
            // Startup layers on 13.2.5+: DexGuard CG embeds the same integrity
            // structure in several onCreate methods along the startup path
            // (NetflixApplication, then MainActivity — observed in the
            // emulator as fatal "RuntimeException: 80565065" in the former
            // and ArithmeticException divide-by-zero in the latter, both after
            // the DexGuardRaspCallbackHandler CERTIFICATE_TAMPER log). In each,
            // an integrity mismatch (values computed reflectively from the
            // signing cert) jumps over the method epilogue into a throw block
            // placed after it; catch handlers and switch/array payloads follow
            // to the method end, so there is no code after the handlers to jump
            // to. Neutralisation: at the tamper throw, goto/16 back to the
            // epilogue return-void (the last RETURN_VOID before the throw —
            // genuine builds fall through the compare into it with all normal
            // init already executed), and nop the original throw. A plain nop
            // would fall through into the catch handler (move-exception) and
            // fail verification.
            // Anchored structurally on the exact sequence
            // valueOf(I) -> move-result-object -> <init>(String) -> throw
            // (a plain preceding-<init> check also matched a catch handler's
            // adjacent rethrow, which broke verification).
            // Verified via dex dump on 29003: Application return-void
            // idx2177/off4172, throw idx2326/off4448; MainActivity return-voids
            // idx2206/2267/2270, tamper throw idx2419/off4570.
            fun neutralizeTamperThrow(method: MutableMethod, label: String, required: Boolean) {
                val insns = method.implementation!!.instructions
                fun refAt(idx: Int) = (insns.getOrNull(idx) as? ReferenceInstruction)?.reference?.toString()
                val tamperThrowIndexes = insns.indices.filter { index ->
                    index >= 3 &&
                        insns[index].opcode == Opcode.THROW &&
                        refAt(index - 1)?.startsWith("Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V") == true &&
                        insns[index - 2].opcode == Opcode.MOVE_RESULT_OBJECT &&
                        refAt(index - 3)?.startsWith("Ljava/lang/String;->valueOf(I)Ljava/lang/String;") == true
                }
                if (tamperThrowIndexes.isEmpty()) {
                    if (required) {
                        throw IllegalStateException(
                            "disableCertCheckPatch: no RuntimeException(String) throw found in $label — 13.2.5 tamper anchor drifted.",
                        )
                    }
                    println("disableCertCheckPatch: no tamper throw anchor in $label, skipped")
                    return
                }
                val tamperIndex = tamperThrowIndexes.first()
                var offsetAcc = 0
                val offsets = insns.map { val o = offsetAcc; offsetAcc += it.codeUnits; o }
                fun branchTargetIndex(src: Int): Int? {
                    val branch = insns[src] as? OffsetInstruction ?: return null
                    return offsets.indexOf(offsets[src] + branch.codeOffset).takeIf { it >= 0 }
                }
                // Integrity guards cross the method epilogue: in these
                // layouts the genuine body ends in a return-void and the
                // whole tamper region (prep blocks, throw, catch handlers,
                // payloads) sits after it, reachable only via guard branches
                // from the body (verified via dex dump: Application guard
                // idx1116 if-ne ->4179 crosses return idx2177; onStart guard
                // idx78 -> setup idx105 crosses returns idx96/104).
                // Neutralise every such guard (unconditional goto to its
                // fallthrough): the tamper region becomes unreachable, the
                // throw is left untouched, and no back-edge is introduced
                // (a goto from the throw back to a fallthrough fails
                // verification with a register type conflict at the merge).
                // Genuine code never branches over its own final return into
                // the region after it except via exception handlers (not
                // if-*), so this criterion does not touch legitimate flow.
                val lastReturnIndex = insns.indices.lastOrNull { idx ->
                    idx < tamperIndex && insns[idx].opcode == Opcode.RETURN_VOID
                }
                // NOTE: an earlier multi-return variant (any return-void
                // crossed) over-neutralized in Application.onCreate (guard3,
                // forcing full re-init) and MainActivity.onCreate (2202/
                // 2220, skipping listener init -> onStart dispatcher NPE).
                // Last-return criterion is the verified tvrecon7 baseline;
                // the NetflixService.onCreate:1609 early-return trap is
                // handled by neutralizeEpilogueCrossingThrowGuards instead.
                val guards = if (lastReturnIndex != null) {
                    insns.indices.filter { src ->
                        src < lastReturnIndex && insns[src].opcode.name.startsWith("if-") &&
                            (branchTargetIndex(src) ?: -1) in (lastReturnIndex + 1) until tamperIndex
                    }
                } else {
                    emptyList()
                }
                if (guards.isNotEmpty()) {
                    for (guardIndex in guards.sortedDescending()) {
                        method.addInstructionsWithLabels(
                            guardIndex,
                            "goto/16 :tamper_body_$guardIndex",
                            ExternalLabel("tamper_body_$guardIndex", insns[guardIndex + 1]),
                        )
                        method.replaceInstruction(guardIndex + 1, "nop")
                    }
                    println("disableCertCheckPatch: neutralized ${guards.size} guard(s) in $label at $guards (fallthrough to body)")
                    return
                }
                if (!required) {
                    // No epilogue-crossing guard found. The legacy fallback
                    // (goto from the throw back to the epilogue return) is
                    // NOT applied on optional passes: on re-runs over
                    // already-neutralized methods it would insert a dead
                    // goto-from-throw that still has to pass verification.
                    println("disableCertCheckPatch: no epilogue-crossing guards in $label, skipped")
                    return
                }
                val continuationIndex = lastReturnIndex ?: throw IllegalStateException(
                    "disableCertCheckPatch: no epilogue return-void before tamper throw in $label",
                )
                println("disableCertCheckPatch: $label continuation=$continuationIndex guards=$guards tamper=$tamperIndex")
                method.addInstructionsWithLabels(
                    tamperIndex,
                    "goto/16 :tamper_skip",
                    ExternalLabel("tamper_skip", insns[continuationIndex]),
                )
                method.replaceInstruction(tamperIndex + 1, "nop")
                println("disableCertCheckPatch: neutralized tamper throw in $label at index $tamperIndex")
            }
            // Epilogue-crossing throw guards without the RuntimeException
            // (String) anchor (NetflixService.onCreate dex1609, dump-
            // verified): an if-* guard crosses an early genuine return
            // into a block that rethrows within a few instructions (aget /
            // array-length on a corrupted null array under the renamed
            // package, then throw). Neutralize the guard (goto fallthrough)
            // so the genuine return executes. Return-type agnostic.
            fun neutralizeEpilogueCrossingThrowGuards(method: MutableMethod, label: String) {
                val insns = method.implementation!!.instructions
                var offsetAcc = 0
                val offsets = insns.map { val o = offsetAcc; offsetAcc += it.codeUnits; o }
                fun branchTargetIndex(src: Int): Int? {
                    val branch = insns[src] as? OffsetInstruction ?: return null
                    return offsets.indexOf(offsets[src] + branch.codeOffset).takeIf { it >= 0 }
                }
                val returns = insns.indices.filter { insns[it].opcode.name.startsWith("return") }
                val actions = mutableListOf<Int>()
                for (src in insns.indices) {
                    if (!insns[src].opcode.name.startsWith("if-")) continue
                    val t = branchTargetIndex(src) ?: continue
                    if (t <= src) continue
                    if (returns.none { r -> src < r && r < t }) continue
                    val end = returns.firstOrNull { it > t } ?: insns.size
                    val windowEnd = minOf(t + 30, end)
                    if ((t until windowEnd).any { insns[it].opcode == Opcode.THROW }) {
                        actions += src
                    }
                }
                for (guardIndex in actions.sortedDescending()) {
                    method.addInstructionsWithLabels(
                        guardIndex,
                        "goto/16 :epi_guard_$guardIndex",
                        ExternalLabel("epi_guard_$guardIndex", insns[guardIndex + 1]),
                    )
                    method.replaceInstruction(guardIndex + 1, "nop")
                }
                if (actions.isNotEmpty()) {
                    println("disableCertCheckPatch: neutralized ${actions.size} epilogue-crossing throw guard(s) in $label at $actions")
                }
            }
            // Third trap shape (NetflixService.onCreate, verified via dex
            // dump): an unconditional goto skips a whole trap block on the
            // genuine path; the block is entered only via an if-* guard
            // targeting the instruction right after the goto (idx892 if-ne
            // ->1978 entry, goto idx1026 ->continuation, huge new-array +
            // Toast inside -> OutOfMemoryError in emulator). If every entry
            // to such a block is an if-* guard from before the goto,
            // neutralizing those guards (goto fallthrough) makes the block
            // unreachable. Danger inside is required (throw, or new-array
            // followed by Toast.makeText) so plain dead blocks are untouched.
            fun neutralizeGotoSkippedTraps(method: MutableMethod, label: String) {
                val insns = method.implementation!!.instructions
                var offsetAcc = 0
                val offsets = insns.map { val o = offsetAcc; offsetAcc += it.codeUnits; o }
                fun branchTargetIndex(src: Int): Int? {
                    val branch = insns[src] as? OffsetInstruction ?: return null
                    return offsets.indexOf(offsets[src] + branch.codeOffset).takeIf { it >= 0 }
                }
                fun refAt(idx: Int) = (insns.getOrNull(idx) as? ReferenceInstruction)?.reference?.toString()
                val actions = mutableListOf<Triple<Int, Int, Int>>() // guard, goto, target
                for (g in insns.indices) {
                    if (!insns[g].opcode.name.startsWith("goto")) continue
                    val t = branchTargetIndex(g) ?: continue
                    if (t < g + 10) continue
                    var danger = false
                    for (j in g + 1 until t) {
                        // Verified trap signatures, both Toast-terminated:
                        //  - new-array (huge allocation) then Toast.makeText
                        //    (NetflixService.onCreate OOM block);
                        //  - div/rem then Toast.makeText (Bugsnag
                        //    performCreate under renamed package: rem/div by
                        //    package-hash-derived divisor, then Toast with
                        //    corrupted Context). A bare throw is NOT used:
                        //    legitimate flattened blocks contain rethrows.
                        val opName = insns[j].opcode.name
                        val isDiv = (opName.startsWith("div-") || opName.startsWith("rem-")) &&
                            "float" !in opName && "double" !in opName
                        if (opName == "new-array" || isDiv) {
                            for (k in j + 1 until minOf(j + 11, t)) {
                                if (refAt(k)?.contains("Toast;->makeText") == true) {
                                    danger = true
                                    break
                                }
                            }
                            if (danger) break
                        }
                    }
                    if (!danger) continue
                    for (src in 0 until g) {
                        if (insns[src].opcode.name.startsWith("if-") && branchTargetIndex(src) == g + 1) {
                            actions += Triple(src, g, t)
                        }
                    }
                }
                for ((guardIndex, gotoIndex, targetIndex) in actions.sortedByDescending { it.first }) {
                    method.addInstructionsWithLabels(
                        guardIndex,
                        "goto/16 :trap_body_$guardIndex",
                        ExternalLabel("trap_body_$guardIndex", insns[guardIndex + 1]),
                    )
                    method.replaceInstruction(guardIndex + 1, "nop")
                    println("disableCertCheckPatch: neutralized goto-skipped trap guard in $label at $guardIndex (block $gotoIndex..$targetIndex)")
                }
            }
            // DexGuard CG also plants divide-by-zero traps behind opaque
            // equality guards along the startup path (observed in
            // MainActivity.onCreate line 379: if-eq -> skip; else div-int by
            // a const-0 register, then Toast). Dividing by a tracked-zero
            // divisor is never reachable legitimate code, so converting the
            // guard branch into an unconditional goto to its own target
            // preserves the genuine path exactly and deletes the trap.
            fun neutralizeOpaqueDivTraps(method: MutableMethod, label: String) {
                val insns = method.implementation!!.instructions
                var offset = 0
                val offsets = insns.map { val o = offset; offset += it.codeUnits; o }

                fun destRegisters(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction): List<Int> = when (insn) {
                    is OneRegisterInstruction -> listOf(insn.registerA)
                    is TwoRegisterInstruction -> listOf(insn.registerA)
                    is ThreeRegisterInstruction -> listOf(insn.registerA)
                    else -> emptyList()
                }

                fun lastWriteIsZeroConst(reg: Int, before: Int): Boolean {
                    for (j in before - 1 downTo maxOf(0, before - 40)) {
                        val insn = insns[j]
                        val opName = insn.opcode.name
                        // Stop only at unconditional transfers: conditional
                        // branches are crossed deliberately — the trap's own
                        // guard if sits between the zero-const load and the
                        // div on the fallthrough path (MainActivity idx4
                        // const/4 0 -> idx34 if-eq -> idx36 div).
                        // Opcode.name is the lowercase smali mnemonic
                        // ("if-eq", "goto/16", "return-void", "const/4").
                        if ((insn is OffsetInstruction && opName.startsWith("goto")) ||
                            opName.startsWith("return")
                        ) {
                            return false
                        }
                        if (reg in destRegisters(insn)) {
                            return when (insn) {
                                is NarrowLiteralInstruction -> opName.startsWith("const") && insn.narrowLiteral == 0
                                is WideLiteralInstruction -> opName.startsWith("const") && insn.wideLiteral == 0L
                                else -> false
                            }
                        }
                    }
                    return false
                }

                fun divisorIsZero(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction, at: Int): Boolean {
                    val opName = insn.opcode.name
                    if (!opName.startsWith("div-") && !opName.startsWith("rem-")) return false
                    if (insn is NarrowLiteralInstruction && "lit" in opName) {
                        return insn.narrowLiteral == 0
                    }
                    val divisorReg = when (insn) {
                        is TwoRegisterInstruction -> insn.registerB
                        is ThreeRegisterInstruction -> insn.registerC
                        else -> return false
                    }
                    return lastWriteIsZeroConst(divisorReg, at)
                }

                val traps = mutableListOf<Pair<Int, Int>>() // guard index -> target index
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (!insn.opcode.name.startsWith("if-")) continue
                    val offsetInsn = insn as? OffsetInstruction ?: continue
                    val targetOffset = offsets[i] + offsetInsn.codeOffset
                    val targetIndex = offsets.indexOf(targetOffset)
                    if (targetIndex <= i || targetIndex > i + 200) continue
                    val trapAt = (i + 1 until targetIndex).firstOrNull { j ->
                        if (divisorIsZero(insns[j], j)) {
                            true
                        } else {
                            // Toast-after-div trap signature (Bugsnag
                            // performCreate under renamed package): computed
                            // divisor zeroed by package-hash seed, then
                            // Toast.makeText with corrupted Context. The
                            // computed-div pass alone only advances execution
                            // into the Toast NPE, so the guard must be cut.
                            // Same signature with new-array (29005
                            // MainActivity.onResume: guard compares fall
                            // through to const-negative new-array + Toast).
                            val jOp = insns[j].opcode.name
                            (((jOp.startsWith("div-") || jOp.startsWith("rem-")) &&
                                "float" !in jOp && "double" !in jOp) || jOp == "new-array") &&
                                (j + 1 until minOf(j + 11, targetIndex)).any { k ->
                                    (insns[k] as? ReferenceInstruction)?.reference?.toString()
                                        ?.contains("Toast;->makeText") == true
                                }
                        }
                    }
                    if (trapAt != null) traps += i to targetIndex
                }
                for ((guardIndex, targetIndex) in traps.sortedByDescending { it.first }) {
                    method.addInstructionsWithLabels(
                        guardIndex,
                        "goto/16 :trap_skip",
                        ExternalLabel("trap_skip", insns[targetIndex]),
                    )
                    method.replaceInstruction(guardIndex + 1, "nop")
                    println("disableCertCheckPatch: neutralized div-by-zero trap in $label at guard index $guardIndex")
                }
                // Legitimate divisions whose divisor is a computed register
                // (not a tracked nonzero constant) divide by a CG-corrupted
                // value under tamper (e.g. MainActivity.onCreate line1251:
                // 20250 / ((field & mask) * 225) -> divide by zero). Replace
                // those with const 0 into the destination register: crash-free
                // and neutral for the index/state computations that consume
                // the result. Const-tracked nonzero divisors are untouched.
                fun lastWriteConstLiteral(reg: Int, before: Int, insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>): Int? {
                    for (j in before - 1 downTo maxOf(0, before - 40)) {
                        val insn = insns[j]
                        val opName = insn.opcode.name
                        if ((insn is OffsetInstruction && opName.startsWith("goto")) ||
                            opName.startsWith("return")
                        ) {
                            return null
                        }
                        if (reg in destRegisters(insn)) {
                            return when (insn) {
                                is NarrowLiteralInstruction -> if (opName.startsWith("const")) insn.narrowLiteral else null
                                is WideLiteralInstruction -> if (opName.startsWith("const")) insn.wideLiteral.toInt() else null
                                else -> null
                            }
                        }
                    }
                    return null
                }
                // Snapshot copy: the patcher instruction list is a live view
                // over the builder list and shrinks/grows across
                // replaceInstruction calls (IndexOutOfBounds on next get).
                // Descending order keeps earlier indices valid regardless.
                // RE-ENABLED with bulk disabled: this pass is only reached
                // for the dump-verified explicit methods (MainActivity
                // onCreate:1249 bare computed divisor crashes without it —
                // tvrecon12). The tvrecon10 attachBaseContext corruption
                // came from the BULK sweep hitting non-verified methods,
                // which is now off.
                val insns2 = method.implementation!!.instructions.toList()
                var computedDivs = 0
                for (j in insns2.indices.reversed()) {
                    val insn = insns2[j]
                    val opName = insn.opcode.name
                    if (!opName.startsWith("div-") && !opName.startsWith("rem-")) continue
                    if ("float" in opName || "double" in opName) continue
                    val dest = destRegisters(insn).firstOrNull() ?: continue
                    if (insn is NarrowLiteralInstruction && "lit" in opName) {
                        if (insn.narrowLiteral == 0) {
                            method.replaceInstruction(j, "const/16 v$dest, 0x0")
                            computedDivs++
                        }
                        continue
                    }
                    val divisorReg = when (insn) {
                        is TwoRegisterInstruction -> insn.registerB
                        is ThreeRegisterInstruction -> insn.registerC
                        else -> continue
                    }
                    val lit = lastWriteConstLiteral(divisorReg, j, insns2)
                    if (lit == null) {
                        val replacement = if ("long" in opName) {
                            "const-wide v$dest, 0x0"
                        } else {
                            "const/16 v$dest, 0x0"
                        }
                        method.replaceInstruction(j, replacement)
                        computedDivs++
                    }
                }
                if (computedDivs > 0) {
                    println("disableCertCheckPatch: neutralized $computedDivs computed-divisor div/rem in $label")
                }
            }
            // Goto-skipped trap sweep: applied to the startup methods whose
            // trap blocks are dump-verified (NetflixService family, Bugsnag
            // performCreate, Application.onCreate trap at dex line635, and
            // MainActivity lifecycle methods). Danger requires a
            // Toast-terminated div/new-array (throw-only blocks are legit
            // flattened code — see guard557 false positive history).
            neutralizeGotoSkippedTraps(
                NetflixApplicationOnCreateFingerprint.method,
                "NetflixApplication.onCreate",
            )
            MainActivityOnCreateFingerprint.methodOrNull?.let { method ->
                neutralizeGotoSkippedTraps(method, "MainActivity.onCreate")
            }
            MainActivityOnStartFingerprint.methodOrNull?.let { method ->
                neutralizeGotoSkippedTraps(method, "MainActivity.onStart")
            }
            MainActivityOnResumeFingerprint.methodOrNull?.let { method ->
                neutralizeGotoSkippedTraps(method, "MainActivity.onResume")
            }
            NetflixServiceOnCreateFingerprint.methodOrNull?.let { method ->
                neutralizeGotoSkippedTraps(method, "NetflixService.onCreate")
            }
            NetflixService30OnReceiveFingerprint.methodOrNull?.let { method ->
                neutralizeGotoSkippedTraps(method, "NetflixService\$30.onReceive")
            }
            NetflixServiceNotifyOnReceiveFingerprint.methodOrNull?.let { method ->
                neutralizeGotoSkippedTraps(method, "NetflixService\$notify.onReceive")
            }
            NetflixService28OnReceiveFingerprint.methodOrNull?.let { method ->
                neutralizeGotoSkippedTraps(method, "NetflixService\$28.onReceive")
            }
            NetflixService36OnReceiveFingerprint.methodOrNull?.let { method ->
                neutralizeGotoSkippedTraps(method, "NetflixService\$36.onReceive")
            }
            BugsnagPerformCreateFingerprint.methodOrNull?.let { method ->
                neutralizeGotoSkippedTraps(method, "BugsnagPerformCreate")
            }
            neutralizeOpaqueDivTraps(
                NetflixApplicationOnCreateFingerprint.method,
                "NetflixApplication.onCreate",
            )
            MainActivityOnCreateFingerprint.methodOrNull?.let { method ->
                neutralizeOpaqueDivTraps(method, "MainActivity.onCreate")
            }
            neutralizeTamperThrow(
                NetflixApplicationOnCreateFingerprint.method,
                "NetflixApplication.onCreate",
                required = true,
            )
            MainActivityOnCreateFingerprint.methodOrNull?.let { method ->
                neutralizeTamperThrow(method, "MainActivity.onCreate", required = false)
            }
            MainActivityOnStartFingerprint.methodOrNull?.let { method ->
                neutralizeOpaqueDivTraps(method, "MainActivity.onStart")
                neutralizeTamperThrow(method, "MainActivity.onStart", required = false)
            }
            MainActivityOnResumeFingerprint.methodOrNull?.let { method ->
                neutralizeOpaqueDivTraps(method, "MainActivity.onResume")
                neutralizeTamperThrow(method, "MainActivity.onResume", required = false)
            }
            NetflixServiceOnCreateFingerprint.methodOrNull?.let { method ->
                neutralizeOpaqueDivTraps(method, "NetflixService.onCreate")
                neutralizeTamperThrow(method, "NetflixService.onCreate", required = false)
                neutralizeEpilogueCrossingThrowGuards(method, "NetflixService.onCreate")
            }
            NetflixServiceNotifyOnReceiveFingerprint.methodOrNull?.let { method ->
                neutralizeOpaqueDivTraps(method, "NetflixService\$notify.onReceive")
                neutralizeTamperThrow(method, "NetflixService\$notify.onReceive", required = false)
            }
            NetflixService30OnReceiveFingerprint.methodOrNull?.let { method ->
                neutralizeOpaqueDivTraps(method, "NetflixService\$30.onReceive")
                neutralizeTamperThrow(method, "NetflixService\$30.onReceive", required = false)
            }
            NetflixService28OnReceiveFingerprint.methodOrNull?.let { method ->
                neutralizeOpaqueDivTraps(method, "NetflixService\$28.onReceive")
                neutralizeTamperThrow(method, "NetflixService\$28.onReceive", required = false)
            }
            NetflixService36OnReceiveFingerprint.methodOrNull?.let { method ->
                neutralizeOpaqueDivTraps(method, "NetflixService\$36.onReceive")
                neutralizeTamperThrow(method, "NetflixService\$36.onReceive", required = false)
            }
            BugsnagPerformCreateFingerprint.methodOrNull?.let { method ->
                neutralizeOpaqueDivTraps(method, "BugsnagPerformCreate")
            }
            HdmiPluggedReceiverFingerprint.methodOrNull?.let { method ->
                method.addInstructions(0, "return-void")
                println("disableCertCheckPatch: neutralized HdmiPluggedStateReceiver.onReceive entry")
            }
            // Coalesce null args of nativeGibbonStartup (invoke/range
            // registers start+1..start+4 = surface/saveDir/dataDir/CG-cancel
            // result) so the JNI entry cannot abort on GetObjectClass(null)
            // under the renamed package. Sequential ExternalLabel blocks
            // inserted back-to-front (v4, v3, v2) — each taken branch lands
            // on the next check; a null Surface aborts the startup call via
            // an entry return-void guard (better than SIGABRT). An earlier
            // internal-labels multi-coalesce broke ART verification.
            NetflixServiceGibbonStartupFingerprint.methodOrNull?.let { method ->
                val insns = method.implementation!!.instructions
                val invokeIndex = insns.indices.firstOrNull { i ->
                    (insns[i] as? ReferenceInstruction)?.reference?.toString()
                        ?.contains("nativeGibbonStartup") == true
                }
                if (invokeIndex != null) {
                    val start = (insns[invokeIndex] as? RegisterRangeInstruction)?.startRegister ?: 0
                    // Surface param register: method registerCount - paramCount
                    // (this, Surface, StartupParameters, boolean, int = 5).
                    val surfaceReg = method.implementation!!.registerCount - 4
                    method.addInstructionsWithLabels(
                        invokeIndex,
                        """
                        if-eqz v${start + 4}, :gibbon_s3_ok
                        const-string v${start + 4}, ""
                        """.trimIndent(),
                        ExternalLabel("gibbon_s3_ok", insns[invokeIndex]),
                    )
                    method.addInstructionsWithLabels(
                        invokeIndex,
                        """
                        if-eqz v${start + 3}, :gibbon_s2_ok
                        const-string v${start + 3}, ""
                        """.trimIndent(),
                        ExternalLabel("gibbon_s2_ok", insns[invokeIndex]),
                    )
                    method.addInstructionsWithLabels(
                        invokeIndex,
                        """
                        if-eqz v${start + 2}, :gibbon_s1_ok
                        const-string v${start + 2}, ""
                        """.trimIndent(),
                        ExternalLabel("gibbon_s1_ok", insns[invokeIndex]),
                    )
                    method.addInstructionsWithLabels(
                        0,
                        """
                        if-eqz v$surfaceReg, :gibbon_has_surface
                        return-void
                        """.trimIndent(),
                        ExternalLabel("gibbon_has_surface", insns[0]),
                    )
                    println("disableCertCheckPatch: coalesced null nativeGibbonStartup args + surface guard in NetflixService.cancel at $invokeIndex (rangeStart=$start surfaceReg=$surfaceReg)")
                }
            }
            NetflixServiceTtsReceiverFingerprint.methodOrNull?.let { method ->
                method.addInstructions(0, "return-void")
                println("disableCertCheckPatch: neutralized NetflixService TTS receiver onReceive entry")
            }
            BugsnagPerformCreateOnReceiveFingerprint.methodOrNull?.let { method ->
                method.addInstructions(0, "return-void")
                println("disableCertCheckPatch: neutralized Bugsnag performCreate onReceive entry")
            }
            // GmsZza.onCreate is handled by the class sweep below (entry
            // stub). A separate fingerprint block used to sweep it first;
            // two writers on the same MutableMethod lost the invoke-super
            // (SuperNotCalledException on TV) — keep a single writer.
            // Same trap family in every lifecycle method of the GMS
            // credentials fragment class (onStart div-by-zero at dex690
            // after onCreate was fixed). Guard neutralization (goto-to-
            // fallthrough) breaks ART verification in some of these
            // flattened methods (onResume VerifyError), so lifecycle
            // overrides get an entry stub instead: call super.<m>(...) and
            // return — the GMS callback registration this fragment does is
            // irrelevant to recon. Non-lifecycle methods keep the sweeps.
            mutableClassDefByOrNull("Lcom/google/android/gms/common/api/internal/zza;")
                ?.methods?.forEach { method ->
                    if (method.implementation == null) return@forEach
                    val label = "GmsZza.${method.name}"
                    val lifecycleNames = setOf(
                        "onCreate", "onStart", "onResume", "onPause", "onStop",
                        "onDestroy", "onLowMemory", "onAttach", "onDetach",
                        "onActivityResult", "onActivityCreated",
                        "onSaveInstanceState", "onRequestPermissionsResult",
                    )
                    if (method.name in lifecycleNames && method.returnType == "V") {
                        val impl = method.implementation!!
                        val p0 = impl.registerCount - method.parameterTypes.size - 1
                        val sig = "${method.name}(${method.parameterTypes.joinToString("")})V"
                        // invoke-super 35c encodes the first four registers in
                        // nibbles (v0..v15 max); zza.onCreate has 31 registers
                        // with this=v29/bundle=v30 — the assembler silently
                        // drops both the 35c invoke-super and move-object
                        // from those registers. invoke-super/range (3rc)
                        // takes full 16-bit register numbers and the ART
                        // verifier accepts the real param registers.
                        val lastReg = p0 + method.parameterTypes.size
                        val invokeSmali = if (lastReg <= 15) {
                            val regs = (0..method.parameterTypes.size).joinToString(", ") { "v${p0 + it}" }
                            "invoke-super {$regs}, Landroid/app/Fragment;->$sig"
                        } else {
                            "invoke-super/range {v$p0 .. v$lastReg}, Landroid/app/Fragment;->$sig"
                        }
                        method.addInstructions(
                            0,
                            "$invokeSmali\nreturn-void",
                        )
                        println("disableCertCheckPatch: entry-stubbed $label (super call + return)")
                    } else {
                        neutralizeGotoSkippedTraps(method, label)
                        neutralizeOpaqueDivTraps(method, label)
                        neutralizeEpilogueCrossingThrowGuards(method, label)
                        if (method.returnType == "V") {
                            neutralizeTamperThrow(method, label, required = false)
                        }
                    }
                }
            SetFocusOutEndInit1Fingerprint.methodOrNull?.let { method ->
                neutralizeTamperThrow(method, "SetFocusOutEnd.init1", required = false)
                neutralizeOpaqueDivTraps(method, "SetFocusOutEnd.init1")
            }
            SetFocusOutEndInit2Fingerprint.methodOrNull?.let { method ->
                neutralizeTamperThrow(method, "SetFocusOutEnd.init2", required = false)
                neutralizeOpaqueDivTraps(method, "SetFocusOutEnd.init2")
            }
            // NetflixService$NN receiver family sweep (29005): every inner
            // receiver's onReceive embeds the same CG trap (huge/negative
            // array allocation from a package-seed-corrupted size — $26 OOM
            // at dex4715, $28 entry in 29003, etc.). These receivers do
            // peripheral housekeeping (audio plug, connectivity, TTS,
            // HDMI); entry-neutralize the whole family present in this
            // build. Collect-first (mutableClassDefBy swaps map entries).
            val receiverTargets = mutableListOf<String>()
            classDefForEach { classDef ->
                if (classDef.type.startsWith("Lcom/netflix/ninja/NetflixService$")) {
                    receiverTargets += classDef.type
                }
            }
            receiverTargets.forEach { type ->
                mutableClassDefBy(type).methods.forEach { method ->
                    if (method.name == "onReceive" && method.returnType == "V" &&
                        method.parameterTypes == listOf(
                            "Landroid/content/Context;",
                            "Landroid/content/Intent;",
                        )
                    ) {
                        method.addInstructions(0, "return-void")
                        println("disableCertCheckPatch: neutralized $type->onReceive entry (receiver family sweep)")
                    }
                }
            }
            // Same trap family in the app's other BroadcastReceivers
            // (BootCompleteReceiver NPE at dex354 on emulator boot broadcast,
            // DETB/Debug/PreAppInit receivers seen in bulk dumps): sweep
            // every com.netflix.ninja.*Receiver onReceive entry.
            val namedReceiverTargets = mutableListOf<String>()
            classDefForEach { classDef ->
                val t = classDef.type
                if (t.startsWith("Lcom/netflix/ninja/") && t.endsWith("Receiver;")) {
                    namedReceiverTargets += t
                }
            }
            namedReceiverTargets.forEach { type ->
                mutableClassDefBy(type).methods.forEach { method ->
                    if (method.name == "onReceive" && method.returnType == "V" &&
                        method.parameterTypes == listOf(
                            "Landroid/content/Context;",
                            "Landroid/content/Intent;",
                        )
                    ) {
                        method.addInstructions(0, "return-void")
                        println("disableCertCheckPatch: neutralized $type->onReceive entry (named receiver sweep)")
                    }
                }
            }
            // Bulk sweep over every implemented method of the app's own
            // classes (com.netflix.ninja.*). Under the side-by-side renamed
            // package (com.netflix.ninjz, required on the TCL TV because the
            // /product stub signer blocks com.netflix.ninja updates), every
            // CG integrity site whose seed derives from the package name
            // (length/hashCode/char) misfires at a different layer — the
            // explicit per-method calls above fixed Application/MainActivity/
            // NetflixService startup sites one crash at a time. The bulk
            // pass applies the same dump-verified danger criteria (Toast-
            // terminated goto-skipped blocks, div-by-zero traps, epilogue-
            // crossing tamper guards) to all remaining startup-path methods
            // in one build. Explicit calls above run first; sweeps are
            // idempotent on already-neutralized methods. Collect-first
            // pattern (BlockAnalyticsPatch): mutableClassDefBy swaps the
            // class map entry, which must not happen mid-iteration.
            val bulkTargets = mutableListOf<String>()
            classDefForEach { classDef ->
                if (classDef.type.startsWith("Lcom/netflix/ninja/")) {
                    bulkTargets += classDef.type
                }
            }
            var bulkMethods = 0
            val explicitLabels = setOf(
                "Lcom/netflix/ninja/NetflixApplication;->onCreate",
                "Lcom/netflix/ninja/MainActivity;->onCreate",
                "Lcom/netflix/ninja/MainActivity;->onStart",
                "Lcom/netflix/ninja/MainActivity;->onResume",
                "Lcom/netflix/ninja/NetflixService;->onCreate",
                "Lcom/netflix/ninja/NetflixService\$notify;->onReceive",
                "Lcom/netflix/ninja/NetflixService\$30;->onReceive",
                "Lcom/netflix/ninja/NetflixService\$28;->onReceive",
                "Lcom/netflix/ninja/NetflixService\$36;->onReceive",
            )
            // DISABLED (tvrecon11 regression): bulk guard neutralizations
            // broke ART verification in flattened dispatcher methods
            // (MainActivity VerifyError: register type conflicts at merges
            // whose predecessor set changed) and the computed-div pass
            // corrupted decryption seeds (attachBaseContext). Only the
            // dump-verified explicit methods above are swept; new crash
            // sites get targeted, dump-verified fixes.
            bulkTargets.filter { false }.forEach { type ->
                mutableClassDefBy(type).methods.forEach { method ->
                    if (method.implementation == null) return@forEach
                    val label = "$type->${method.name}"
                    if (label in explicitLabels) return@forEach
                    bulkMethods++
                    neutralizeGotoSkippedTraps(method, label)
                    neutralizeOpaqueDivTraps(method, label)
                    if (method.returnType == "V") {
                        neutralizeTamperThrow(method, label, required = false)
                    }
                    neutralizeEpilogueCrossingThrowGuards(method, label)
                }
            }
            println("disableCertCheckPatch: bulk-swept $bulkMethods methods in ${bulkTargets.size} com.netflix.ninja.* classes")
        }
    }
}
