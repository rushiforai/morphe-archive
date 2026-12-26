package app.morphe.patches.youtube.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.util.addCatchAllToMoveException
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.returnEarly
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val STREAMING_DATA_DESCRIPTOR =
    "Lcom/google/protos/youtube/api/innertube/StreamingDataOuterClass\$StreamingData;"
private const val MEDIA_FETCH_HOT_CONFIG_DESCRIPTOR =
    "Lcom/google/protos/youtube/api/innertube/MediaFetchHotConfigOuterClass\$MediaFetchHotConfig;"
private const val ONESIE_RESPONSE_SELECTOR_DESCRIPTOR =
    "Lcom/google/android/libraries/youtube/media/interfaces/OnesieResponseSelector\$CppProxy;"
private const val PLAYER_REQ_COMPAT_DESCRIPTOR =
    "Lcom/google/android/libraries/youtube/media/interfaces/PlayerResponseCompatibilityRequirements;"

internal object NetworkRequestBuilderFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lorg/chromium/net/UrlRequest\$Builder;",
    custom = { method, _ ->
        method.parameterTypes.size == 7 &&
            method.parameterTypes[1] == "Ljava/util/Map;" &&
            method.parameterTypes[2] == "[B" &&
            method.parameterTypes[4] == "Lorg/chromium/net/UrlRequest\$Callback;"
    },
    filters = listOf(
        methodCall(
            definingClass = "Lorg/chromium/net/CronetEngine;",
            name = "newUrlRequestBuilder",
        ),
    ),
)

internal object PlayerStreamingModelCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 1 },
    filters = listOf(
        methodCall(
            definingClass = STREAMING_DATA_DESCRIPTOR,
            name = "getDefaultInstance",
        ),
    ),
)

internal object MediaFetchSabrModeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.returnType.startsWith("L") &&
            !method.returnType.startsWith("Ljava/") &&
            !method.returnType.startsWith("Landroid/")
    },
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = MEDIA_FETCH_HOT_CONFIG_DESCRIPTOR,
        ),
    ),
)

internal object CronetExperimentalRequestBuildFingerprint : Fingerprint(
    name = "build",
    returnType = "Lorg/chromium/net/ExperimentalUrlRequest;",
    parameters = emptyList(),
    strings = listOf("GET"),
)

internal object MediaDataSpecCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(
        "Landroid/net/Uri;",
        "J",
        "Ljava/lang/String;",
        "I",
        "[B",
        "Ljava/util/Map;",
        "J",
        "J",
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/Object;",
    ),
)

internal object UmpDataSourceOpenFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "J",
    custom = { method, _ ->
        method.parameterTypes.size == 1 && !AccessFlags.STATIC.isSet(method.accessFlags)
    },
    strings = listOf("/videoplayback", "ump", "range"),
)

internal object OnesieCompatibilityCheckFingerprint : Fingerprint(
    definingClass = ONESIE_RESPONSE_SELECTOR_DESCRIPTOR,
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", PLAYER_REQ_COMPAT_DESCRIPTOR),
)

internal object ReelWatchFeatureFlagFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        literal(0x02b861eeL),
    ),
)

@Suppress("unused")
val spoofVideoStreamsPatch = patch(
    name = "Spoof video streams",
    description = "Spoofs player streaming requests via ANDROID_VR / IOS / VISIONOS clients and disables SABR/Onesie enforcement so non-root playback works reliably without Play Integrity tokens.",
    default = true,
) {
    category("Player")
    dependsOn(patchLabSettingsPatch)
    compatibleWith(*AppCompatibilities.youtube())
    extendWith(::spoofVideoStreamsDex)

    execute {
        // 1. Intercept outgoing /player, /get_watch, and /reel/reel_item_watch requests early
        // so ANDROID_VR fetches clean formats in parallel and auth/visitor headers are captured.
        NetworkRequestBuilderFingerprint.let { match ->
            val builderIdx = match.instructionMatches.first().index
            val insns = match.method.instructions.toList()
            // Find URL string register loaded by `invoke-interface {p0}, ...->...()String; move-result-object vX`.
            val urlMoveIdx = (builderIdx - 1 downTo 0).firstOrNull { idx ->
                insns[idx].opcode == Opcode.MOVE_RESULT_OBJECT &&
                    idx > 0 &&
                    insns[idx - 1].getReference<MethodReference>()?.returnType == "Ljava/lang/String;"
            } ?: throw PatchException("Could not locate URL move-result in ${match.method.name}")
            val urlReg = (insns[urlMoveIdx] as OneRegisterInstruction).registerA
            val builderInsn = insns[builderIdx]
            val engineReg = when (builderInsn) {
                is FiveRegisterInstruction -> builderInsn.registerC
                is RegisterRangeInstruction -> builderInsn.startRegister
                else -> null
            }
            val captureEngine = if (engineReg != null) {
                "invoke-static/range { v$engineReg .. v$engineReg }, $SPOOF_HELPER_DESCRIPTOR->setCronetEngine(Ljava/lang/Object;)V\n                    "
            } else {
                ""
            }

            match.method.addInstructions(
                builderIdx,
                """
                    ${captureEngine}invoke-static { v$urlReg, p1, p2 }, $SPOOF_HELPER_DESCRIPTOR->fetchFromRequest(Ljava/lang/String;Ljava/util/Map;[B)V
                """.trimIndent(),
            )
        }

        // 2a. Resolve MediaFetch SABR enum decision method & serverAbrStreamingUrl field first
        // so spoofed StreamingData can clear serverAbrStreamingUrl and gate SABR per-video.
        val sabrMatch = MediaFetchSabrModeFingerprint
        val sabrStreamingModelType = sabrMatch.method.parameterTypes[1].toString()
        val sabrUriMethodRef = sabrMatch.method.instructions.firstNotNullOfOrNull { insn ->
            val ref = insn.getReference<MethodReference>() ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == sabrStreamingModelType &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType.endsWith("Optional;")
            ) {
                ref
            } else {
                null
            }
        } ?: throw PatchException("Could not find serverAbrStreamingUrl getter call in ${sabrMatch.method.name}")
        val sabrUriMethod = classDefByOrNull(sabrStreamingModelType)?.methods?.firstOrNull {
            it.name == sabrUriMethodRef.name && it.parameterTypes.isEmpty()
        } ?: throw PatchException("Missing ${sabrUriMethodRef.name} on $sabrStreamingModelType")
        val sdServerAbrField = sabrUriMethod.implementation?.instructions?.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.IGET_OBJECT) {
                val f = insn.getReference<FieldReference>()
                if (f != null && f.definingClass == STREAMING_DATA_DESCRIPTOR && f.type == "Ljava/lang/String;") f else null
            } else {
                null
            }
        } ?: throw PatchException("Could not resolve StreamingData serverAbrStreamingUrl field")

        // 2. Replace StreamingData inside PlayerResponse wrapper ctor when spoofed streams succeeded,
        // keeping the original StreamingData untouched if spoofing failed or returned empty.
        var resolvedVideoDetailsType: String? = null
        var resolvedVideoIdFieldName: String? = null
        PlayerStreamingModelCtorFingerprint.let { match ->
            val ctor = match.method
            val modelClass = match.classDef
            val responseType = ctor.parameterTypes.first().toString()
            val responseClass = (classDefByOrNull(responseType) ?: throw PatchException("Class not found: " + responseType))

            val responseDefaultField = responseClass.fields.firstOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.type == responseType
            } ?: throw PatchException("No default instance field on $responseType")

            val responseStreamingField = responseClass.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == STREAMING_DATA_DESCRIPTOR
            } ?: throw PatchException("No StreamingData field on $responseType")

            // VideoDetails and PlayabilityStatus are protobuf messages, like the response: they descend from its
            // topmost base class. A ByteString field, read between them, does not, whatever its obfuscated name.
            fun superclassesOf(type: String): List<String> {
                val chain = mutableListOf<String>()
                var current = classDefByOrNull(type)?.superclass
                while (current != null && current != "Ljava/lang/Object;" && current !in chain) {
                    chain += current
                    current = classDefByOrNull(current)?.superclass
                }
                return chain
            }
            val messageBase = superclassesOf(responseType).lastOrNull()
                ?: throw PatchException("No protobuf base class above $responseType")
            fun isMessage(type: String) = messageBase in superclassesOf(type)

            val insns = ctor.instructions.toList()
            val streamingPutIdx = ctor.indexOfFirstInstructionOrThrow {
                opcode == Opcode.IPUT_OBJECT &&
                    getReference<FieldReference>()?.type == STREAMING_DATA_DESCRIPTOR
            }
            val streamingPutField = insns[streamingPutIdx].getReference<FieldReference>()!!
            val streamingPutReg = (insns[streamingPutIdx] as OneRegisterInstruction).registerA

            val videoDetailsField = insns.drop(streamingPutIdx + 1).firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    val f = insn.getReference<FieldReference>()
                    if (f != null && f.definingClass == responseType && f.type.startsWith("L") &&
                        f.type != STREAMING_DATA_DESCRIPTOR && isMessage(f.type)
                    ) f else null
                } else null
            } ?: throw PatchException("No VideoDetails field on $responseType")

            val videoDetailsClass = (classDefByOrNull(videoDetailsField.type) ?: throw PatchException("Class not found: " + videoDetailsField.type))
            val videoIdField = videoDetailsClass.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/String;"
            } ?: throw PatchException("No videoId String field on ${videoDetailsField.type}")
            resolvedVideoDetailsType = videoDetailsField.type
            resolvedVideoIdFieldName = videoIdField.name

            var protoBase = responseClass.superclass
            var parseFromMethod: MethodReference? = null
            while (protoBase != null && parseFromMethod == null) {
                val baseDef = classDefByOrNull(protoBase) ?: break
                parseFromMethod = baseDef.methods.firstOrNull { m ->
                    AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.name == "parseFrom" &&
                        m.parameterTypes.size == 2 &&
                        m.parameterTypes[0].toString() == protoBase &&
                        m.parameterTypes[1].toString() == "[B"
                }
                protoBase = baseDef.superclass
            }
            val parseFrom = parseFromMethod
                ?: throw PatchException("Could not find GeneratedMessageLite.parseFrom([B)")
            val protoType = parseFrom.definingClass

            val sdClass = (classDefByOrNull(STREAMING_DATA_DESCRIPTOR) ?: throw PatchException("Class not found: " + STREAMING_DATA_DESCRIPTOR))
            val sdDefaultField = sdClass.fields.first {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.type == STREAMING_DATA_DESCRIPTOR
            }
            val sdListFields = sdClass.fields.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    (it.type.contains("List") || it.type == sdClass.fields.firstOrNull { f -> f.name == "e" }?.type)
            }.take(2)
            val sdFormatsField = sdListFields.getOrNull(0)
                ?: throw PatchException("Missing StreamingData formats field")
            val sdAdaptiveField = sdListFields.getOrNull(1) ?: sdFormatsField
            val sdHlsField = sdClass.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/String;" && it.name == "i"
            } ?: sdClass.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/String;"
            } ?: throw PatchException("Missing StreamingData HLS field")

            val listClassDef = classDefByOrNull(sdFormatsField.type)
            val listSizeMethod = listClassDef?.methods
                ?.firstOrNull { it.name == "size" && it.parameterTypes.isEmpty() && it.returnType == "I" }
                ?.let { "${sdFormatsField.type}->size()I" }
                ?: "Ljava/util/List;->size()I"
            val sizeOpcode = if (listClassDef == null || AccessFlags.INTERFACE.isSet(listClassDef.accessFlags)) {
                "invoke-interface"
            } else {
                "invoke-virtual"
            }

            val helperName = "patchlab_maybeSpoofStreamingData"
            val helperMethod = ImmutableMethod(
                modelClass.type,
                helperName,
                listOf(
                    ImmutableMethodParameter(responseType, null, null),
                    ImmutableMethodParameter(STREAMING_DATA_DESCRIPTOR, null, null),
                ),
                STREAMING_DATA_DESCRIPTOR,
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(8),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        :try_start
                        if-nez p0, :has_resp
                        return-object p1
                        :has_resp
                        iget-object v0, p0, $responseType->${videoDetailsField.name}:${videoDetailsField.type}
                        if-eqz v0, :fallback
                        iget-object v0, v0, ${videoDetailsField.type}->${videoIdField.name}:Ljava/lang/String;
                        invoke-static { v0 }, $SPOOF_HELPER_DESCRIPTOR->getStreamingData(Ljava/lang/String;)[B
                        move-result-object v1
                        if-eqz v1, :fallback
                        sget-object v2, $responseType->${responseDefaultField.name}:$responseType
                        invoke-static { v2, v1 }, $protoType->parseFrom($protoType[B)$protoType
                        move-result-object v2
                        check-cast v2, $responseType
                        iget-object v2, v2, $responseType->${responseStreamingField.name}:$STREAMING_DATA_DESCRIPTOR
                        if-eqz v2, :fallback
                        sget-object v3, $STREAMING_DATA_DESCRIPTOR->${sdDefaultField.name}:$STREAMING_DATA_DESCRIPTOR
                        if-eq v2, v3, :fallback
                        iget-object v3, v2, $STREAMING_DATA_DESCRIPTOR->${sdFormatsField.name}:${sdFormatsField.type}
                        if-eqz v3, :chk_adaptive
                        $sizeOpcode { v3 }, $listSizeMethod
                        move-result v4
                        if-gtz v4, :accept
                        :chk_adaptive
                        iget-object v3, v2, $STREAMING_DATA_DESCRIPTOR->${sdAdaptiveField.name}:${sdAdaptiveField.type}
                        if-eqz v3, :chk_hls
                        $sizeOpcode { v3 }, $listSizeMethod
                        move-result v4
                        if-gtz v4, :accept
                        :chk_hls
                        iget-object v3, v2, $STREAMING_DATA_DESCRIPTOR->${sdHlsField.name}:Ljava/lang/String;
                        if-eqz v3, :fallback
                        invoke-virtual { v3 }, Ljava/lang/String;->isEmpty()Z
                        move-result v4
                        if-nez v4, :fallback
                        :accept
                        const-string v3, ""
                        iput-object v3, v2, $STREAMING_DATA_DESCRIPTOR->${sdServerAbrField.name}:Ljava/lang/String;
                        const/4 v3, 0x1
                        invoke-static { v0, v3 }, $SPOOF_HELPER_DESCRIPTOR->markVideoSpoofed(Ljava/lang/String;Z)V
                        return-object v2
                        :catch_all
                        move-exception v0
                        :fallback
                        return-object p1
                    """.trimIndent(),
                )
                addCatchAllToMoveException()
            }
            modelClass.methods.add(helperMethod)

            // Insert AFTER the IPUT_OBJECT (past the if-nez :cond_0 merge label) so both
            // non-null and default-instance StreamingData branches pass through the helper.
            ctor.addInstructions(
                streamingPutIdx + 1,
                """
                    invoke-static { p1, v$streamingPutReg }, ${modelClass.type}->$helperName($responseType$STREAMING_DATA_DESCRIPTOR)$STREAMING_DATA_DESCRIPTOR
                    move-result-object v$streamingPutReg
                    iput-object v$streamingPutReg, p0, ${streamingPutField.definingClass}->${streamingPutField.name}:${streamingPutField.type}
                """.trimIndent(),
            )

            // Also resolve PlayabilityStatus & presence bitmask fields on PlayerResponse (`Lbhsk`),
            // so responses blocked with `LOGIN_REQUIRED` ("Sign in to confirm you're not a bot")
            // and empty `StreamingData` can be upgraded cleanly before `Lalpo.<init>` checks `(b & 0x10)`.
            val responseFlagsField = responseClass.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I"
            } ?: throw PatchException("No presence bitmask int field on $responseType")

            val vdIdxInCtor = insns.drop(streamingPutIdx + 1).indexOfFirst { insn ->
                insn.opcode == Opcode.IGET_OBJECT &&
                    insn.getReference<FieldReference>()?.let {
                        it.definingClass == responseType && it.type == videoDetailsField.type
                    } == true
            }.let { if (it >= 0) streamingPutIdx + 1 + it else streamingPutIdx + 1 }

            val playabilityField = insns.drop(vdIdxInCtor + 1).firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    val f = insn.getReference<FieldReference>()
                    if (f != null && f.definingClass == responseType && f.type.startsWith("L") &&
                        f.type != STREAMING_DATA_DESCRIPTOR && f.type != videoDetailsField.type &&
                        isMessage(f.type)
                    ) f else null
                } else null
            } ?: throw PatchException("No PlayabilityStatus field on $responseType")

            val playabilityClass = classDefByOrNull(playabilityField.type)
                ?: throw PatchException("Class not found: ${playabilityField.type}")
            val playabilityStatusField = playabilityClass.fields.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I"
            }.getOrNull(1) ?: throw PatchException("No status int field on ${playabilityField.type}")

            val upgradeName = "patchlab_upgradeResponse"
            val upgradeMethod = ImmutableMethod(
                modelClass.type,
                upgradeName,
                listOf(ImmutableMethodParameter(responseType, null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(7),
            ).toMutable().apply {
                addInstructionsWithLabels(
                    0,
                    """
                        :try_start
                        if-eqz p0, :done
                        sget-object v0, $responseType->${responseDefaultField.name}:$responseType
                        if-eq p0, v0, :done
                        iget-object v0, p0, $responseType->${videoDetailsField.name}:${videoDetailsField.type}
                        if-eqz v0, :done
                        iget-object v0, v0, ${videoDetailsField.type}->${videoIdField.name}:Ljava/lang/String;
                        move-object v5, v0
                        invoke-static { v0 }, $SPOOF_HELPER_DESCRIPTOR->getStreamingData(Ljava/lang/String;)[B
                        move-result-object v1
                        if-eqz v1, :done
                        sget-object v2, $responseType->${responseDefaultField.name}:$responseType
                        invoke-static { v2, v1 }, $protoType->parseFrom($protoType[B)$protoType
                        move-result-object v2
                        check-cast v2, $responseType
                        iget-object v3, v2, $responseType->${responseStreamingField.name}:$STREAMING_DATA_DESCRIPTOR
                        if-eqz v3, :done
                        sget-object v4, $STREAMING_DATA_DESCRIPTOR->${sdDefaultField.name}:$STREAMING_DATA_DESCRIPTOR
                        if-eq v3, v4, :done
                        iget-object v0, v3, $STREAMING_DATA_DESCRIPTOR->${sdFormatsField.name}:${sdFormatsField.type}
                        if-eqz v0, :chk_up_adapt
                        $sizeOpcode { v0 }, $listSizeMethod
                        move-result v1
                        if-gtz v1, :apply_upgrade
                        :chk_up_adapt
                        iget-object v0, v3, $STREAMING_DATA_DESCRIPTOR->${sdAdaptiveField.name}:${sdAdaptiveField.type}
                        if-eqz v0, :chk_up_hls
                        $sizeOpcode { v0 }, $listSizeMethod
                        move-result v1
                        if-gtz v1, :apply_upgrade
                        :chk_up_hls
                        iget-object v0, v3, $STREAMING_DATA_DESCRIPTOR->${sdHlsField.name}:Ljava/lang/String;
                        if-eqz v0, :done
                        invoke-virtual { v0 }, Ljava/lang/String;->isEmpty()Z
                        move-result v1
                        if-nez v1, :done
                        :apply_upgrade
                        const-string v0, ""
                        iput-object v0, v3, $STREAMING_DATA_DESCRIPTOR->${sdServerAbrField.name}:Ljava/lang/String;
                        const/4 v0, 0x1
                        invoke-static { v5, v0 }, $SPOOF_HELPER_DESCRIPTOR->markVideoSpoofed(Ljava/lang/String;Z)V
                        iput-object v3, p0, $responseType->${responseStreamingField.name}:$STREAMING_DATA_DESCRIPTOR
                        iget v0, p0, $responseType->${responseFlagsField.name}:I
                        or-int/lit8 v0, v0, 0x10
                        iput v0, p0, $responseType->${responseFlagsField.name}:I
                        iget-object v0, p0, $responseType->${playabilityField.name}:${playabilityField.type}
                        if-eqz v0, :try_replace_status
                        iget v0, v0, ${playabilityField.type}->${playabilityStatusField.name}:I
                        if-eqz v0, :done
                        :try_replace_status
                        iget-object v2, v2, $responseType->${playabilityField.name}:${playabilityField.type}
                        if-eqz v2, :done
                        iget v0, v2, ${playabilityField.type}->${playabilityStatusField.name}:I
                        if-nez v0, :done
                        iput-object v2, p0, $responseType->${playabilityField.name}:${playabilityField.type}
                        goto :done
                        :catch_all
                        move-exception v0
                        :done
                        return-void
                    """.trimIndent(),
                )
                addCatchAllToMoveException()
            }
            modelClass.methods.add(upgradeMethod)

            // Upgrade incoming PlayerResponse protos right before callers test `(bhsk.b & 0x10) != 0`
            // and skip constructing the streaming wrapper.
            val callersFp = Fingerprint(
                filters = listOf(
                    methodCall(
                        definingClass = modelClass.type,
                        name = "<init>",
                        parameters = listOf(responseType),
                    ),
                ),
            )
            val callerMatches = callersFp.matchAll()
            if (callerMatches.isEmpty()) {
                throw PatchException("Could not find any callers of ${modelClass.type}-><init>($responseType)V")
            }
            var injectedCallers = 0
            for (cm in callerMatches) {
                val m = cm.method
                val mInsns = m.instructions.toList()
                val hooks = LinkedHashMap<Int, Int>()
                for (ctorIdx in mInsns.indices) {
                    val ref = mInsns[ctorIdx].getReference<MethodReference>() ?: continue
                    if (ref.definingClass != modelClass.type ||
                        ref.name != "<init>" ||
                        ref.parameterTypes.size != 1 ||
                        ref.parameterTypes[0].toString() != responseType
                    ) {
                        continue
                    }
                    val flagsIgetIdx = (ctorIdx - 1 downTo maxOf(0, ctorIdx - 16)).firstOrNull { idx ->
                        mInsns[idx].opcode == Opcode.IGET &&
                            mInsns[idx].getReference<FieldReference>()?.let {
                                it.definingClass == responseType && it.name == responseFlagsField.name
                            } == true
                    } ?: continue
                    val hasBit10Check = (flagsIgetIdx + 1 until ctorIdx).any { idx ->
                        (mInsns[idx] as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)
                            ?.narrowLiteral == 0x10
                    }
                    if (!hasBit10Check) continue
                    val respReg = (mInsns[flagsIgetIdx] as TwoRegisterInstruction).registerB
                    hooks[flagsIgetIdx] = respReg
                }
                for ((flagsIgetIdx, respReg) in hooks.entries.sortedByDescending { it.key }) {
                    m.addInstructions(
                        flagsIgetIdx,
                        "invoke-static/range { v$respReg .. v$respReg }, ${modelClass.type}->$upgradeName($responseType)V",
                    )
                    injectedCallers++
                }
            }
            if (injectedCallers == 0) {
                throw PatchException("Failed to inject $upgradeName at any ${modelClass.type}-><init> guard")
            }
        }

        // 3. Disable SABR/Platypus protocol selection per video when spoofed streams are active.
        sabrMatch.let { match ->
            val enumType = match.method.returnType
            val enumClass = classDefByOrNull(enumType)
                ?: throw PatchException("Class not found: $enumType")
            val clinitInsns = enumClass.methods.firstOrNull { it.name == "<clinit>" }
                ?.implementation?.instructions?.toList()
                ?: throw PatchException("Missing <clinit> on $enumType")
            val disabledLabelIdx = clinitInsns.indexOfFirst { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference?.toString() == "DISABLED_BY_PLAYER_CONFIG"
            }.takeIf { it >= 0 } ?: clinitInsns.indexOfFirst { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference?.toString() == "DISABLED_FOR_PLAYBACK"
            }
            if (disabledLabelIdx < 0) {
                throw PatchException("Could not find disabled enum constant in $enumType")
            }
            val disabledField = clinitInsns.drop(disabledLabelIdx + 1)
                .firstOrNull { it.opcode == Opcode.SPUT_OBJECT && it.getReference<FieldReference>()?.type == enumType }
                ?.getReference<FieldReference>()
                ?: throw PatchException("Could not find disabled enum field on $enumType")

            val vdType = resolvedVideoDetailsType
                ?: throw PatchException("VideoDetails type not resolved before SABR hook")
            val vidFldName = resolvedVideoIdFieldName
                ?: throw PatchException("VideoId field not resolved before SABR hook")
            val sabrModelClass = classDefByOrNull(sabrStreamingModelType)
                ?: throw PatchException("Class not found: $sabrStreamingModelType")
            val modelVideoDetailsField = sabrModelClass.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == vdType
            } ?: throw PatchException("No $vdType field on $sabrStreamingModelType")

            match.method.requireLocalRegisters(1)
            match.method.addInstructionsWithLabels(
                0,
                """
                    if-eqz p2, :patchlab_sabr_null
                    iget-object v0, p2, $sabrStreamingModelType->${modelVideoDetailsField.name}:$vdType
                    if-eqz v0, :patchlab_sabr_null
                    iget-object v0, v0, $vdType->$vidFldName:Ljava/lang/String;
                    goto :patchlab_sabr_chk
                    :patchlab_sabr_null
                    const/4 v0, 0x0
                    :patchlab_sabr_chk
                    invoke-static { v0 }, $SPOOF_HELPER_DESCRIPTOR->isSabrDisabledForVideo(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :keep_sabr
                    sget-object v0, ${disabledField.definingClass}->${disabledField.name}:$enumType
                    return-object v0
                    :keep_sabr
                    nop
                """.trimIndent(),
            )
        }

        // 3b. Prevent YouTube's UMP DataSource wrapper (`Lapel.b`) from appending `&ump=1` to
        // spoofed `/videoplayback` URLs, which causes HTTP 403 on ANDROID_VR / VISIONOS streams.
        UmpDataSourceOpenFingerprint.let { match ->
            val dataSpecCls = MediaDataSpecCtorFingerprint.classDef
            val uriField = dataSpecCls.fields.first {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Landroid/net/Uri;"
            }
            val openMethod = match.method
            val insns = openMethod.instructions.toList()
            val boolIdx = insns.indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
            if (boolIdx < 0) {
                throw PatchException("Could not find UMP boolean gate in ${openMethod.definingClass}->${openMethod.name}")
            }
            val flagReg = (insns[boolIdx] as TwoRegisterInstruction).registerA
            // A register the original code writes before it reads it, so the hook can use it.
            val tmpReg = try {
                openMethod.findFreeRegister(boolIdx + 1, flagReg)
            } catch (e: IllegalArgumentException) {
                throw PatchException("No free register after the UMP gate in ${openMethod.definingClass}->${openMethod.name}: ${e.message}")
            }
            if (tmpReg > 15) {
                throw PatchException("Free register v$tmpReg after the UMP gate is above v15, which iget-object cannot use")
            }
            openMethod.addInstructionsWithLabels(
                boolIdx + 1,
                """
                    if-eqz v$flagReg, :patchlab_ump_keep
                    iget-object v$tmpReg, p1, ${dataSpecCls.type}->${uriField.name}:Landroid/net/Uri;
                    if-eqz v$tmpReg, :patchlab_ump_keep
                    invoke-virtual { v$tmpReg }, Landroid/net/Uri;->toString()Ljava/lang/String;
                    move-result-object v$tmpReg
                    invoke-static { v$tmpReg }, $SPOOF_HELPER_DESCRIPTOR->shouldBypassUmp(Ljava/lang/String;)Z
                    move-result v$tmpReg
                    if-eqz v$tmpReg, :patchlab_ump_keep
                    const/4 v$flagReg, 0x0
                    :patchlab_ump_keep
                    nop
                """.trimIndent(),
            )
        }

        // 4. Ensure Cronet videoplayback requests for non-UMP streams use GET without POST upload body.
        CronetExperimentalRequestBuildFingerprint.let { match ->
            val cls = match.classDef
            val stringFields = cls.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/String;" }
            val urlField = stringFields.firstOrNull { it.name == "d" } ?: stringFields.first()
            val methodField = stringFields.firstOrNull { it.name == "g" }
                ?: stringFields.getOrElse(1) { urlField }
            val uploadField = cls.fields.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Lorg/chromium/net/UploadDataProvider;"
            } ?: throw PatchException("No UploadDataProvider field on ${cls.type}")
            val execField = cls.fields.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/util/concurrent/Executor;"
            }.lastOrNull() ?: throw PatchException("No Executor field on ${cls.type}")

            val disableCacheMethod = cls.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "disableCache" &&
                    it.parameterTypes.isEmpty()
            }
            val disableCacheSmali = if (disableCacheMethod != null) {
                "invoke-virtual { p0 }, ${cls.type}->disableCache()${disableCacheMethod.returnType}\n"
            } else {
                ""
            }

            val normName = "patchlab_normalizeVideoPlaybackGet"
            cls.methods.add(
                ImmutableMethod(
                    cls.type,
                    normName,
                    emptyList(),
                    "V",
                    AccessFlags.PRIVATE.value,
                    null,
                    null,
                    MutableMethodImplementation(3),
                ).toMutable().apply {
                    addInstructionsWithLabels(
                        0,
                        """
                            iget-object v0, p0, ${cls.type}->${urlField.name}:Ljava/lang/String;
                            invoke-static { v0 }, $SPOOF_HELPER_DESCRIPTOR->shouldRemovePostBody(Ljava/lang/String;)Z
                            move-result v0
                            if-eqz v0, :done
                            const-string v0, "GET"
                            iput-object v0, p0, ${cls.type}->${methodField.name}:Ljava/lang/String;
                            const/4 v0, 0x0
                            iput-object v0, p0, ${cls.type}->${uploadField.name}:Lorg/chromium/net/UploadDataProvider;
                            iput-object v0, p0, ${cls.type}->${execField.name}:Ljava/util/concurrent/Executor;
                            $disableCacheSmali:done
                            return-void
                        """.trimIndent(),
                    )
                },
            )
            match.method.addInstructions(
                0,
                "invoke-direct/range { p0 .. p0 }, ${cls.type}->$normName()V",
            )
        }

        // 5. Clear Media3 DataSpec POST body on spoofed /videoplayback URLs.
        MediaDataSpecCtorFingerprint.let { match ->
            val cls = match.classDef
            val uriField = cls.fields.first { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Landroid/net/Uri;" }
            val bodyField = cls.fields.first { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "[B" }
            val httpMethodField = cls.fields.first { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I" }

            val clearName = "patchlab_clearVideoPlaybackPost"
            cls.methods.add(
                ImmutableMethod(
                    cls.type,
                    clearName,
                    emptyList(),
                    "V",
                    AccessFlags.PRIVATE.value,
                    null,
                    null,
                    MutableMethodImplementation(3),
                ).toMutable().apply {
                    addInstructionsWithLabels(
                        0,
                        """
                            iget-object v0, p0, ${cls.type}->${bodyField.name}:[B
                            if-eqz v0, :keep
                            iget-object v0, p0, ${cls.type}->${uriField.name}:Landroid/net/Uri;
                            if-eqz v0, :keep
                            invoke-virtual { v0 }, Landroid/net/Uri;->toString()Ljava/lang/String;
                            move-result-object v0
                            invoke-static { v0 }, $SPOOF_HELPER_DESCRIPTOR->shouldRemovePostBody(Ljava/lang/String;)Z
                            move-result v0
                            if-eqz v0, :keep
                            const/4 v0, 0x1
                            iput v0, p0, ${cls.type}->${httpMethodField.name}:I
                            const/4 v0, 0x0
                            iput-object v0, p0, ${cls.type}->${bodyField.name}:[B
                            :keep
                            return-void
                        """.trimIndent(),
                    )
                },
            )
            val retIdx = match.method.indexOfFirstInstructionOrThrow { opcode == Opcode.RETURN_VOID }
            match.method.addInstructions(
                retIdx,
                "invoke-direct/range { p0 .. p0 }, ${cls.type}->$clearName()V",
            )
        }

        // 6. Bypass Onesie compatibility constraint & Reel GetWatch feature flag while spoofing is active.
        OnesieCompatibilityCheckFingerprint.method.requireLocalRegisters(1)
        OnesieCompatibilityCheckFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SPOOF_HELPER_DESCRIPTOR->isSabrDisabled()Z
                move-result v0
                if-eqz v0, :keep_onesie
                const/4 v0, 0x1
                return v0
                :keep_onesie
                nop
            """.trimIndent(),
        )
        ReelWatchFeatureFlagFingerprint.methodOrNull?.requireLocalRegisters(1)
        ReelWatchFeatureFlagFingerprint.methodOrNull?.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SPOOF_HELPER_DESCRIPTOR->isSabrDisabled()Z
                move-result v0
                if-eqz v0, :keep_reel
                const/4 v0, 0x0
                return v0
                :keep_reel
                nop
            """.trimIndent(),
        )
    }
}
