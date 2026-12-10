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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private object ServiceMapUrlFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    custom = { method, _ ->
        method.parameterTypes.size == 1 && method.parameterTypes.single().toString().startsWith("L")
    },
    filters = listOf(
        string("service_map"),
        string("last_used ASC"),
    ),
)

private object ApiEndpointRouterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    custom = { method, _ -> method.parameterTypes.size == 1 },
    filters = listOf(
        string("/api/qos/uploadv3"),
        string("/zpads/inboxnative/getads"),
    ),
)

private object ZaloTrackingLogUploadFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string("doUploadZaloTrackingLogToServer"),
        string("STR_URL_UPLOAD_ZALO_TRACKING_BY_TYPE_%d"),
    ),
)

private object CctTransportBackendSendFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    custom = { method, _ -> method.parameterTypes.size == 1 },
    filters = listOf(
        string("CctTransportBackend"),
        string("Making request to: %s"),
    ),
)

private fun isTrackingApiPath(path: String): Boolean {
    val low = path.lowercase()
    return low.contains("/api/qos/") ||
        low.contains("/zpads/") ||
        low.contains("/group/ads") ||
        low.contains("/zalocloudqos") ||
        low == "/tracking"
}

@Suppress("unused")
val blockZaloTrackingEndpointsPatch = patch(
    name = "Block Zalo tracking endpoints",
    description = "Opt-in toggle in Zaxor Settings to block Zalo's QoS, ad-platform, tracking log upload, and Google CCT transport telemetry endpoints while keeping chat, media, and call traffic untouched.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.BLOCK_ZALO_TRACKING_ENDPOINTS, selfReportedHook = true)

        // 1. ServiceMap URL lookup: return "" for pure telemetry/QoS/ad services.
        check(ServiceMapUrlFingerprint.matchAll(1..1).size == 1)
        val svcMethod = ServiceMapUrlFingerprint.method
        val svcImpl = svcMethod.implementation!!
        val svcParamReg = svcImpl.registerCount - 1
        check(svcParamReg >= 1) { "ServiceMap lookup has no free local register" }
        val svcFirst = svcImpl.instructions.first()
        svcMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {v$svcParamReg .. v$svcParamReg}, $ZAXOR_EXTRAS->shouldBlockZaloService(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :zaxor_svc_map_orig
                const-string v0, ""
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_svc_map_orig", svcFirst),
        )

        // 2. Central API endpoint router: filter ONLY the verified QoS / ads / tracking return sites.
        check(ApiEndpointRouterFingerprint.matchAll(1..1).size == 1)
        val apiMethod = ApiEndpointRouterFingerprint.method
        val apiInsns = apiMethod.implementation!!.instructions.toList()
        val apiSites = mutableListOf<Pair<Int, Int>>()
        for (i in 0 until apiInsns.size - 3) {
            val insn = apiInsns[i]
            if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
            val literal = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
            if (!isTrackingApiPath(literal)) continue
            val moveInsn = apiInsns[i + 2]
            val retInsn = apiInsns[i + 3]
            if (moveInsn.opcode == Opcode.MOVE_RESULT_OBJECT && retInsn.opcode == Opcode.RETURN_OBJECT) {
                val moveReg = (moveInsn as OneRegisterInstruction).registerA
                val retReg = (retInsn as OneRegisterInstruction).registerA
                if (moveReg == retReg) {
                    apiSites += (i + 3) to retReg
                }
            }
        }
        check(apiSites.size >= 8) { "Expected >= 8 tracking/QoS API return sites, found ${apiSites.size}" }
        for ((retIdx, retReg) in apiSites.sortedByDescending { it.first }) {
            apiMethod.addInstructions(
                retIdx,
                """
                    invoke-static/range {v$retReg .. v$retReg}, $ZAXOR_EXTRAS->filterZaloApiUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$retReg
                """.trimIndent(),
            )
        }

        // 3. Zalo tracking log binary upload worker: early return-void when blocked.
        check(ZaloTrackingLogUploadFingerprint.matchAll(1..1).size == 1)
        val uploadMethod = ZaloTrackingLogUploadFingerprint.method
        val uploadImpl = uploadMethod.implementation!!
        val uploadParamSlots = 1 + uploadMethod.parameterTypes.sumOf {
            if (it.toString() == "J" || it.toString() == "D") 2 else 1
        }
        check(uploadImpl.registerCount - uploadParamSlots >= 1) { "Tracking upload worker has no free register" }
        val uploadFirst = uploadImpl.instructions.first()
        uploadMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isZaloTrackingEndpointsBlocked()Z
                move-result v0
                if-eqz v0, :zaxor_trk_upload_orig
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_trk_upload_orig", uploadFirst),
        )

        // 4. Google CCT transport backend: short-circuit with clean HTTP 200 OK response (zero retries).
        check(CctTransportBackendSendFingerprint.matchAll(1..1).size == 1)
        val cctMethod = CctTransportBackendSendFingerprint.method
        val cctImpl = cctMethod.implementation!!
        val respType = cctMethod.returnType
        val respClass = classDefBy(respType)
        check(respClass.methods.any {
            it.name == "<init>" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/net/URL;", "J")
        }) { "CCT response class $respType missing <init>(I, URL, J)V" }
        check(cctImpl.registerCount - 2 >= 5) { "CctTransportBackend send method lacks 5 local registers" }
        val cctFirst = cctImpl.instructions.first()
        cctMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isZaloTrackingEndpointsBlocked()Z
                move-result v0
                if-eqz v0, :zaxor_cct_send_orig
                new-instance v0, $respType
                const/16 v1, 0xc8
                const/4 v2, 0x0
                const-wide/16 v3, 0x0
                invoke-direct/range {v0 .. v4}, $respType-><init>(ILjava/net/URL;J)V
                return-object v0
            """.trimIndent(),
            ExternalLabel("zaxor_cct_send_orig", cctFirst),
        )

        registerTouched(PatchId.BLOCK_ZALO_TRACKING_ENDPOINTS, svcMethod)
        registerTouched(PatchId.BLOCK_ZALO_TRACKING_ENDPOINTS, apiMethod)
        registerTouched(PatchId.BLOCK_ZALO_TRACKING_ENDPOINTS, uploadMethod)
        registerTouched(PatchId.BLOCK_ZALO_TRACKING_ENDPOINTS, cctMethod)
        attachZaxorSettings("attachBlockZaloTrackingEndpoints")
    }
}
