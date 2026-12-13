/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object StoryAdsConfigFingerprint : Fingerprint(
    filters = listOf(
        string("social@story@story_ads@enable"),
        methodCall(parameters = listOf("Ljava/lang/String;", "I"), returnType = "I"),
        opcode(Opcode.MOVE_RESULT),
        opcode(Opcode.IF_NE),
    ),
)

private object CommunityAdsGateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("community.community_ads.enable")),
)

private object QrPromoteTransferFingerprint : Fingerprint(
    filters = listOf(
        string("features@qr.promote_transfer.enable"),
        methodCall(parameters = listOf("Ljava/lang/String;", "I"), returnType = "I"),
        opcode(Opcode.MOVE_RESULT),
    ),
)

private object ProfilePromoteAvatarFrameFingerprint : Fingerprint(
    filters = listOf(
        string("social@profile@promote_avatar_frame@enable"),
        methodCall(parameters = listOf("Ljava/lang/String;", "I"), returnType = "I"),
        opcode(Opcode.MOVE_RESULT),
    ),
)

internal val disableSponsoredAdsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, zaloRemoteConfigPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.DISABLE_SPONSORED_AND_OFFLINE_ADS)
        registerRemoteConfigCapability(RemoteConfigCap.ADS)
        val patched = mutableListOf<MutableMethod>()

        // 1. Story sponsored ads config reads (StoryDetailsView + story loader): zero out the config result.
        val storyMatches = StoryAdsConfigFingerprint.matchAll(2..2)
        check(storyMatches.size == 2) { "Expected 2 Story ads config reads, found ${storyMatches.size}" }
        for (match in storyMatches) {
            val method = match.method
            val moveIndex = match.instructionMatches[2].index
            val moveIns = method.implementation!!.instructions.toList()[moveIndex] as OneRegisterInstruction
            val reg = moveIns.registerA
            method.addInstructions(moveIndex + 1, ZaloPolicyKernel.emitZeroIntRegister(reg))
            patched += method
        }

        // 2. Community ads gate: return false unconditionally.
        check(CommunityAdsGateFingerprint.matchAll(1..1).size == 1)
        val communityMethod = CommunityAdsGateFingerprint.method
        check(communityMethod.implementation!!.registerCount >= 1)
        communityMethod.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        patched += communityMethod

        // 3. Adtima offline ads window & tracker gate (resolved dynamically from Adtima.updateSupportNetwork's boolean holder).
        val adtima = classDefBy("Lcom/adtima/Adtima;")
        val updateSupport = adtima.methods.single {
            it.name == "updateSupportNetwork" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val adConfigClass = updateSupport.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .first { it.type == "Z" }
            .definingClass

        val windowCandidates = mutableListOf<Pair<String, String>>()
        val gateCandidates = mutableListOf<Pair<String, String>>()
        classDefForEach { cd ->
            for (m in cd.methods) {
                val impl = m.implementation ?: continue
                if (m.accessFlags and AccessFlags.STATIC.value == 0) continue
                if (m.returnType != "Z" || m.parameterTypes.isNotEmpty()) continue
                val refs = impl.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference }
                val readsI = refs.any { it is FieldReference && it.definingClass == adConfigClass && it.name == "I" && it.type == "Z" }
                val callsLong = refs.any { it is MethodReference && it.definingClass == "Ljava/lang/Long;" && it.name == "longValue" }
                if (readsI && callsLong) windowCandidates += cd.type to m.name
                val readsJ = refs.any { it is FieldReference && it.definingClass == adConfigClass && it.name == "J" && it.type == "Z" }
                if (readsJ) gateCandidates += cd.type to m.name
            }
        }
        check(windowCandidates.size == 1 && gateCandidates.size == 1) {
            "Unexpected offline ads gates: window=$windowCandidates, gate=$gateCandidates"
        }
        for ((owner, name) in listOf(windowCandidates.single(), gateCandidates.single())) {
            val method = mutableClassDefBy(owner).methods.single {
                it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z"
            }
            check(method.implementation!!.registerCount >= 1)
            method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            patched += method
        }

        QrPromoteTransferFingerprint.matchAll(0..2).forEach { match ->
            val method = match.method
            val moveIndex = match.instructionMatches[2].index
            val moveIns = method.implementation!!.instructions.toList()[moveIndex] as OneRegisterInstruction
            val reg = moveIns.registerA
            method.addInstructions(moveIndex + 1, ZaloPolicyKernel.emitZeroIntRegister(reg))
            patched += method
        }

        ProfilePromoteAvatarFrameFingerprint.matchAll(0..2).forEach { match ->
            val method = match.method
            val moveIndex = match.instructionMatches[2].index
            val moveIns = method.implementation!!.instructions.toList()[moveIndex] as OneRegisterInstruction
            val reg = moveIns.registerA
            method.addInstructions(moveIndex + 1, ZaloPolicyKernel.emitZeroIntRegister(reg))
            patched += method
        }

        registerHooks(PatchId.DISABLE_SPONSORED_AND_OFFLINE_ADS, *patched.toTypedArray())
    }
}
