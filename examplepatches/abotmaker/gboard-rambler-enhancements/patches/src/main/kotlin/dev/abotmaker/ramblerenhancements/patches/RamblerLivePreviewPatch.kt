package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val LIVE_RUNTIME = "Ldev/abotmaker/ramblerenhancements/RamblerLivePreviewRuntime;"
private const val S3_HOST = "Ldev/abotmaker/ramblerenhancements/RamblerLivePreviewRuntime\$S3Host;"
private const val STREAM_CALLBACK = "Ldev/abotmaker/ramblerenhancements/RamblerLivePreviewRuntime\$StreamCallback;"
private const val LP_CONTEXT = "Landroid/content/Context;"
private const val LP_STRING = "Ljava/lang/String;"
private const val LP_OBJECT = "Ljava/lang/Object;"
private const val LP_INPUT_STREAM = "Ljava/io/InputStream;"
private const val LP_OUTPUT_STREAM = "Ljava/io/OutputStream;"
private const val LP_ATOMIC_BOOL = "Ljava/util/concurrent/atomic/AtomicBoolean;"
private const val S3_FALLBACK_PACKAGE = "com.google.android.googlequicksearchbox"

/**
 * Installs opt-in live transcription preview hooks across {@code AgenticDictationExtension}
 * (session lifecycle notifications for the floating preview bar above the keyboard) and
 * {@code NetworkSpeechRecognizer} (parallel best-effort regular S3 stream sharing the same
 * encoded OggOpus packets).
 *
 * <p>Never touches the target app's {@code InputConnection}. Returns {@code true} only when every
 * target resolves cleanly; otherwise makes no partial edits and leaves
 * {@code FEATURE_LIVE_PREVIEW = false}.</p>
 */
internal fun installRamblerLivePreviewHooks(
    context: BytecodePatchContext,
    agenticClass: MutableClass,
    lifecycle: VoiceLifecycleTargets,
): Boolean {
    fun fail(step: String): Boolean {
        System.err.println("[RamblerLivePreview] unresolved: $step")
        return false
    }

    // --- 1. Resolve AgenticDictationExtension lifecycle methods + abib text field ---
    val onVoiceText = agenticClass.methods.singleOrNull { m ->
        m.returnType == "V" &&
            m.parameterTypes.size == 3 &&
            m.parameterTypes.last().toString() == LP_STRING &&
            m.lpHas("Extension is not activated, skipping onVoiceText")
    } ?: return fail("onVoiceText")
    val onDeactivate = agenticClass.methods.singleOrNull { m ->
        m.returnType == "V" && m.parameterTypes.isEmpty() && m.lpHas("onDeactivate")
    } ?: return fail("onDeactivate")

    // Locate abib text field from onVoiceText (same fingerprint as RamblerRotationPatch).
    val abibInfo = resolveAbibTextField(onVoiceText) ?: return fail("abibInfo")

    // --- 2. Resolve S3Host targets (NetworkSpeechRecognizer + inr + inv + iof + inj + kup + kuq) ---
    val nsrDef = context.classDefByOrNull { cls ->
        cls.methods.any { m -> m.lpHas("Online recognizer - start listening [news3]") } &&
            cls.methods.any { m -> m.lpHas("Skip sending end of data request in cache-only mode [news3]") }
    } ?: return fail("nsrDef")
    val nsrClass = context.mutableClassDefBy(nsrDef.type)

    val startListening = nsrClass.methods.singleOrNull { m ->
        m.returnType == "V" &&
            m.parameterTypes.size == 5 &&
            m.parameterTypes[0].toString() == LP_INPUT_STREAM &&
            m.parameterTypes[1].toString() == "I" &&
            m.parameterTypes[3].toString() == LP_OUTPUT_STREAM &&
            m.parameterTypes[4].toString() == LP_OUTPUT_STREAM &&
            m.lpHas("Online recognizer - start listening [news3]")
    } ?: return fail("startListening")
    val kppType = startListening.parameterTypes[2].toString()

    val sendEndOfData = nsrClass.methods.singleOrNull { m ->
        m.returnType == "V" &&
            m.parameterTypes.isEmpty() &&
            m.lpHas("Skip sending end of data request in cache-only mode [news3]")
    } ?: return fail("sendEndOfData")

    val streamSendMethod = sendEndOfData.lpInstructions().firstNotNullOfOrNull { insn ->
        insn.lpRef<MethodReference>()?.takeIf {
            (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == LP_OBJECT
        }
    } ?: return fail("streamSendMethod")
    val acscType = streamSendMethod.definingClass

    val sendInsns = sendEndOfData.lpInstructions()
    val firstSendIdx = sendInsns.indexOfFirst { it.lpRef<MethodReference>() == streamSendMethod }
    val endOfDataField = sendInsns.take(firstSendIdx).lastNotNullOfOrNull { insn ->
        insn.lpRef<FieldReference>()?.takeIf {
            insn.opcode == Opcode.SGET_OBJECT && it.definingClass == nsrClass.type
        }
    } ?: return fail("endOfDataField")
    val abjfType = endOfDataField.type

    val streamCompleteMethod = sendEndOfData.lpInstructions().firstNotNullOfOrNull { insn ->
        insn.lpRef<MethodReference>()?.takeIf {
            (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                it.definingClass == acscType &&
                it.returnType == "V" &&
                it.parameterTypes.isEmpty()
        }
    } ?: return fail("streamCompleteMethod")

    val closeNetwork = nsrClass.methods.singleOrNull { m ->
        m.returnType == "V" &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Ljava/lang/Exception;" &&
            m.lpInstructions().any { insn ->
                insn.lpRef<MethodReference>()?.let { ref ->
                    ref.definingClass == acscType &&
                        ref.returnType == "V" &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "Ljava/lang/Throwable;"
                } == true
            }
    } ?: return fail("closeNetwork")

    // ini credentials class from nsr.a(); read the stock S3 client key straight from the target
    // Gboard APK at patch time so no API key literal lives in this repository.
    val credMethod = nsrClass.methods.singleOrNull { m ->
        m.parameterTypes.isEmpty() &&
            m.returnType.startsWith("L") &&
            m.lpHas(S3_FALLBACK_PACKAGE)
    } ?: return fail("credMethod")
    val iniType = credMethod.returnType
    val iniCtor = context.classDefBy(iniType).methods.singleOrNull { m ->
        m.name == "<init>" &&
            m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == LP_STRING &&
            m.parameterTypes[1].toString() == LP_STRING
    } ?: return fail("iniCtor")
    val credInsns = credMethod.lpInstructions()
    val pkgStrIdx = credInsns.indexOfFirst { it.lpRef<StringReference>()?.string == S3_FALLBACK_PACKAGE }
    val s3FallbackApiKey = credInsns.take(pkgStrIdx).lastNotNullOfOrNull { insn ->
        insn.lpRef<StringReference>()?.string?.takeIf { s -> s.length >= 20 && !s.contains('.') }
    } ?: credInsns.drop(pkgStrIdx + 1).firstNotNullOfOrNull { insn ->
        insn.lpRef<StringReference>()?.string?.takeIf { s -> s.length >= 20 && !s.contains('.') }
    } ?: return fail("s3FallbackApiKey")

    // inj.b(acsc, abjo, ini)acsc from startListening
    val injOpenMethod = startListening.lpInstructions().firstNotNullOfOrNull { insn ->
        insn.lpRef<MethodReference>()?.takeIf { ref ->
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                ref.returnType == acscType &&
                ref.parameterTypes.size == 3 &&
                ref.parameterTypes[0].toString() == acscType &&
                ref.parameterTypes[2].toString() == iniType
        }
    } ?: return fail("injOpenMethod")
    val stubType = injOpenMethod.parameterTypes[1].toString()
    val stubField = nsrClass.instanceFields.singleOrNull { it.type == stubType } ?: return fail("stubField")

    // inv observer factory n(kpp, AtomicBoolean)acsc -> inv.<init>(nsr, ino, kpp, AtomicBoolean)V
    val observerFactory = nsrClass.methods.singleOrNull { m ->
        m.returnType == acscType &&
            m.parameterTypes.size == 2 &&
            m.parameterTypes[0].toString() == kppType &&
            m.parameterTypes[1].toString() == LP_ATOMIC_BOOL
    } ?: return fail("observerFactory")
    val invCtor = observerFactory.lpInstructions().firstNotNullOfOrNull { insn ->
        insn.lpRef<MethodReference>()?.takeIf { ref ->
            (insn.opcode == Opcode.INVOKE_DIRECT || insn.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                ref.name == "<init>" &&
                ref.parameterTypes.size == 4 &&
                ref.parameterTypes[0].toString() == nsrClass.type &&
                ref.parameterTypes[2].toString() == kppType &&
                ref.parameterTypes[3].toString() == LP_ATOMIC_BOOL
        }
    } ?: return fail("invCtor")
    val invType = invCtor.definingClass
    val inoType = invCtor.parameterTypes[1].toString()

    // SpeechRecognizerListener (kuq) implementing inoType -> exact method names for partial/final/complete/error
    val kuqDef = context.classDefByOrNull { cls ->
        inoType in cls.interfaces &&
            cls.methods.any { it.lpHas("onPartialResults [news3]") }
    } ?: return fail("kuqDef")
    val inoOnPartialName = kuqDef.methods.singleOrNull { m ->
        m.lpHas("onPartialResults [news3]") && m.parameterTypes.size == 1
    }?.name ?: return fail("inoOnPartialName")
    val inoOnFinalName = kuqDef.methods.singleOrNull { m ->
        m.lpHas("onResult [news3]") && m.parameterTypes.size == 1
    }?.name ?: return fail("inoOnFinalName")
    val inoOnCompleteName = kuqDef.methods.singleOrNull { m ->
        m.lpHas("onRecognitionFinished [news3]") && m.parameterTypes.isEmpty()
    }?.name ?: return fail("inoOnCompleteName")
    val inoOnErrorName = kuqDef.methods.singleOrNull { m ->
        m.lpHas("onError: error=%s [news3]") && m.parameterTypes.size == 1
    }?.name ?: return fail("inoOnErrorName")

    // Background audio send lambda (inr) containing "startSendingS3Requests"
    val inrDef = context.classDefByOrNull { cls ->
        cls.methods.any {
            it.lpHas("startSendingS3Requests") &&
                it.lpHas("Failed to send S3 request, entering cache-only mode [news3]")
        }
    } ?: return fail("inrDef")
    val inrClass = context.mutableClassDefBy(inrDef.type)
    val inrMethod = inrClass.methods.singleOrNull { it.lpHas("startSendingS3Requests") }
        ?: return fail("inrMethod")
    val inrInsns = inrMethod.lpInstructions()

    // iof.a(Context, iom, int, ioe, wsi)abjf inside inr.a
    val iofBuildMethod = inrInsns.firstNotNullOfOrNull { insn ->
        insn.lpRef<MethodReference>()?.takeIf { ref ->
            (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                ref.returnType == abjfType &&
                ref.parameterTypes.size == 5 &&
                ref.parameterTypes[0].toString() == LP_CONTEXT &&
                ref.parameterTypes[2].toString() == "I"
        }
    } ?: return fail("iofBuildMethod")
    val iomType = iofBuildMethod.parameterTypes[1].toString()
    val ioeType = iofBuildMethod.parameterTypes[3].toString()
    val wsiType = iofBuildMethod.parameterTypes[4].toString()

    val nsrContextField = nsrClass.instanceFields.singleOrNull { it.type == LP_CONTEXT } ?: return fail("nsrContextField")
    val nsrIomField = nsrClass.instanceFields.singleOrNull { it.type == iomType } ?: return fail("nsrIomField")
    val nsrIoeField = nsrClass.instanceFields.singleOrNull { it.type == ioeType } ?: return fail("nsrIoeField")
    val nsrWsiField = nsrClass.instanceFields.singleOrNull { it.type == wsiType } ?: return fail("nsrWsiField")

    // Resolve iom fields (multilingual, jetsonVoiceInput, primaryLanguageTag, biasingWords list) & 7-arg ctor
    val iofDef = context.classDefBy(iofBuildMethod.definingClass)
    val iofMethodDef = iofDef.methods.singleOrNull {
        it.name == iofBuildMethod.name && it.parameterTypes.size == 5
    } ?: return fail("iofMethodDef")
    val iofInsns = iofMethodDef.implementation?.instructions?.toList().orEmpty()
    val beyondIdx = iofInsns.indexOfFirst { it.lpRef<StringReference>()?.string == "beyond-a2a-recognizer" }
    val multiIdx = iofInsns.indexOfFirst { it.lpRef<StringReference>()?.string == "multi-recognizer" }
    if (beyondIdx < 0 || multiIdx < 0) return fail("beyondIdx=$beyondIdx multiIdx=$multiIdx")
    val iomJetsonField = iofInsns.take(beyondIdx).lastNotNullOfOrNull { insn ->
        insn.lpRef<FieldReference>()?.takeIf {
            insn.opcode == Opcode.IGET_BOOLEAN && it.definingClass == iomType && it.type == "Z"
        }
    } ?: return fail("iomJetsonField")
    val iomMultilingualField = iofInsns.subList(beyondIdx, multiIdx).lastNotNullOfOrNull { insn ->
        insn.lpRef<FieldReference>()?.takeIf {
            insn.opcode == Opcode.IGET_BOOLEAN && it.definingClass == iomType && it.type == "Z"
        }
    } ?: return fail("iomMultilingualField")

    val iomDef = context.classDefBy(iomType)
    val iomCtor = iomDef.methods.singleOrNull { m ->
        m.name == "<init>" && m.parameterTypes.size == 7 &&
            m.parameterTypes[0].toString() == "Z" &&
            m.parameterTypes[2].toString() == "Z" &&
            m.parameterTypes[3].toString() == "Z" &&
            m.parameterTypes[4].toString() == m.parameterTypes[6].toString()
    } ?: return fail("iomCtor")
    val wyxType = iomCtor.parameterTypes[4].toString()
    val skwType = iomCtor.parameterTypes[5].toString()
    val iomLangField = iomDef.instanceFields.singleOrNull { it.type == skwType } ?: return fail("iomLangField")
    val iomListField = iomDef.instanceFields.firstOrNull { it.type == wyxType } ?: return fail("iomListField")

    // ioe single method a(aaxb)V
    val ioeDef = context.classDefBy(ioeType)
    val ioeMutateMethod = ioeDef.methods.singleOrNull { m ->
        m.returnType == "V" && m.parameterTypes.size == 1
    } ?: return fail("ioeMutateMethod")
    val aaxbType = ioeMutateMethod.parameterTypes[0].toString()

    // Resolve abmk extension clearing from kup (S3RequestMutator wrapper implementing ioeType)
    val kupDef = context.classDefByOrNull { cls ->
        ioeType in cls.interfaces &&
            cls.methods.any { it.lpHas("[Jetson] Using Jetson S3 routing key: %s") }
    } ?: return fail("kupDef")
    val kupMethod = kupDef.methods.singleOrNull { m ->
        m.name == ioeMutateMethod.name && m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == aaxbType
    } ?: return fail("kupMethod")
    val kupStripInfo = resolveKupStripTargets(context, kupMethod, aaxbType) ?: return fail("kupStripInfo")

    // Locate the two hook sites in inr.a:
    // Site A: InputStream null check right before OggOpusInputStream creation -> we have (inyVar, channelCount)
    val streamStartHook = findInrStreamStartSite(inrClass, inrMethod, nsrClass.type) ?: return fail("streamStartHook")
    // Site B: primary stream audio packet send (inyVar.n.c(abjfVar)) inside the Opus send loop
    val audioPacketHook = findInrAudioPacketSite(inrMethod, nsrClass.type, acscType, streamSendMethod)
        ?: return fail("audioPacketHook")

    // Verify register count for iny.p (startListening) so p0 and p3 are addressable
    val startListeningImpl = startListening.implementation ?: return fail("startListeningImpl")
    val startListeningParams = startListening.parameterTypes.size + 1
    val startListeningP0 = startListeningImpl.registerCount - startListeningParams
    val startListeningP3 = startListeningP0 + 3
    if (startListeningP3 > 15) return fail("startListeningP3=$startListeningP3")

    // =========================================================================
    // All targets resolved cleanly! Now apply edits.
    // =========================================================================

    // --- A. AgenticDictationExtension: lightweight lifecycle hooks (no InputConnection edits) ---
    lifecycle.onVoiceStartMethod.addInstructions(
        0,
        "invoke-static {}, $LIVE_RUNTIME->onExtensionSessionStart()V",
    )
    lifecycle.onListeningStopMethod.addInstructions(
        0,
        "invoke-static {}, $LIVE_RUNTIME->onListeningStopped()V",
    )
    onVoiceText.addInstructions(
        0,
        "invoke-static {}, $LIVE_RUNTIME->onFinalResultDelivered()V",
    )
    lifecycle.onVoiceStopMethod?.addInstructions(
        0,
        "invoke-static {}, $LIVE_RUNTIME->onExtensionSessionEnd()V",
    )
    lifecycle.onVoiceErrorMethod?.addInstructions(
        0,
        "invoke-static {}, $LIVE_RUNTIME->onExtensionSessionEnd()V",
    )
    lifecycle.abortVoiceSessionMethod?.addInstructions(
        0,
        "invoke-static {}, $LIVE_RUNTIME->onExtensionSessionEnd()V",
    )
    onDeactivate.addInstructions(
        0,
        "invoke-static {}, $LIVE_RUNTIME->onExtensionSessionEnd()V",
    )

    // --- B. NetworkSpeechRecognizer: S3Host interface + bridge methods + S3 hooks ---
    nsrClass.interfaces.add(S3_HOST)
    nsrClass.addLpBridge(
        name = "ramblerLivePreviewS3Context",
        returnType = LP_CONTEXT,
        parameters = emptyList(),
        registers = 2,
        code = """
            iget-object v0, p0, $nsrContextField
            return-object v0
        """,
    )
    nsrClass.addLpBridge(
        name = "ramblerLivePreviewIsJetson",
        returnType = "Z",
        parameters = emptyList(),
        registers = 2,
        code = """
            iget-object v0, p0, $nsrIomField
            if-eqz v0, :no
            iget-boolean v0, v0, $iomJetsonField
            return v0
            :no
            const/4 v0, 0x0
            return v0
        """,
    )
    nsrClass.addLpBridge(
        name = "ramblerLivePreviewExtractText",
        returnType = LP_STRING,
        parameters = listOf(LP_OBJECT),
        registers = 3,
        code = """
            if-eqz p1, :empty
            check-cast p1, Ljava/util/List;
            invoke-interface {p1}, Ljava/util/List;->isEmpty()Z
            move-result v0
            if-nez v0, :empty
            const/4 v0, 0x0
            invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :empty
            check-cast v0, ${abibInfo.abibType}
            iget-object v0, v0, ${abibInfo.textField}
            return-object v0
            :empty
            const/4 v0, 0x0
            return-object v0
        """,
    )
    nsrClass.addLpBridge(
        name = "ramblerLivePreviewSendAudio",
        returnType = "V",
        parameters = listOf(LP_OBJECT, LP_OBJECT),
        registers = 3,
        code = """
            check-cast p1, $acscType
            invoke-interface {p1, p2}, $streamSendMethod
            return-void
        """,
    )
    nsrClass.addLpBridge(
        name = "ramblerLivePreviewFinishStream",
        returnType = "V",
        parameters = listOf(LP_OBJECT),
        registers = 3,
        code = """
            check-cast p1, $acscType
            sget-object v0, $endOfDataField
            invoke-interface {p1, v0}, $streamSendMethod
            invoke-interface {p1}, $streamCompleteMethod
            return-void
        """,
    )
    nsrClass.addLpBridge(
        name = "ramblerLivePreviewMutateHeader",
        returnType = "V",
        parameters = listOf(LP_OBJECT, LP_OBJECT),
        registers = 8,
        code = """
            check-cast p1, $ioeType
            check-cast p2, $aaxbType
            invoke-interface {p1, p2}, $ioeType->${ioeMutateMethod.name}($aaxbType)V
            sget-object v0, ${kupStripInfo.abmkExtField}
            invoke-virtual {p2, v0}, ${kupStripInfo.aaxbHasExtMethod}
            move-result v1
            if-eqz v1, :check_client
            invoke-virtual {p2, v0}, ${kupStripInfo.aaxbGetExtMethod}
            move-result-object v1
            check-cast v1, ${kupStripInfo.abmkType}
            invoke-virtual {v1}, ${kupStripInfo.abmkToBuilderMethod}
            move-result-object v1
            invoke-virtual {v1}, ${kupStripInfo.builderCopyOnWriteMethod}
            iget-object v2, v1, ${kupStripInfo.builderInstanceField}
            check-cast v2, ${kupStripInfo.abmkType}
            iget v3, v2, ${kupStripInfo.abmkBitField0}
            const v4, -0x480001
            and-int/2addr v3, v4
            iput v3, v2, ${kupStripInfo.abmkBitField0}
            const-string v3, ""
            iput-object v3, v2, ${kupStripInfo.abmkRoutingKeyField}
            ${if (kupStripInfo.abmkSecondaryKeyField != null) "iput-object v3, v2, ${kupStripInfo.abmkSecondaryKeyField}" else ""}
            invoke-virtual {v1}, ${kupStripInfo.builderBuildMethod}
            move-result-object v1
            invoke-virtual {p2, v0, v1}, ${kupStripInfo.aaxbSetExtMethod}
            :check_client
            ${buildClientIdStripSmali(kupStripInfo)}
            ${buildSecondaryLocalesStripSmali(kupStripInfo)}
            return-void
        """,
    )
    // Open regular S3 stream ("recognizer"/"multi-recognizer"), send header, return acsc stream.
    // Params: p0=this, p1=channelCount (I), p2=kpp (Object), p3=callback (StreamCallback)
    nsrClass.addLpBridge(
        name = "ramblerLivePreviewOpenStream",
        returnType = LP_OBJECT,
        parameters = listOf("I", LP_OBJECT, STREAM_CALLBACK),
        registers = 16,
        code = """
            const-class v0, $inoType
            const-string v1, "$inoOnPartialName"
            const-string v2, "$inoOnFinalName"
            const-string v3, "$inoOnCompleteName"
            const-string v4, "$inoOnErrorName"
            move-object v5, p0
            move-object v6, p3
            invoke-static/range {v0 .. v6}, $LIVE_RUNTIME->createInoProxy(Ljava/lang/Class;$LP_STRING$LP_STRING$LP_STRING$LP_STRING$S3_HOST$STREAM_CALLBACK)$LP_OBJECT
            move-result-object v1
            if-nez v1, :has_ino
            const/4 v0, 0x0
            return-object v0
            :has_ino
            check-cast v1, $inoType
            new-instance v3, $LP_ATOMIC_BOOL
            invoke-direct {v3}, $LP_ATOMIC_BOOL-><init>()V
            new-instance v0, $invType
            move-object v2, p2
            check-cast v2, $kppType
            invoke-direct {v0, p0, v1, v2, v3}, $invCtor
            new-instance v2, $iniType
            const-string v4, "$s3FallbackApiKey"
            const-string v5, "$S3_FALLBACK_PACKAGE"
            invoke-direct {v2, v4, v5}, $iniCtor
            iget-object v4, p0, $stubField
            invoke-static {v0, v4, v2}, $injOpenMethod
            move-result-object v8
            iget-object v0, p0, $nsrIomField
            invoke-static {p0}, $LIVE_RUNTIME->shouldUseMultilingualPreview($S3_HOST)Z
            move-result v1
            if-eqz v1, :single_lang
            iget-boolean v1, v0, $iomMultilingualField
            :single_lang
            const/4 v2, 0x0
            const/4 v3, 0x0
            const/4 v4, 0x0
            iget-object v5, v0, $iomListField
            invoke-interface {v5, v3, v3}, Ljava/util/List;->subList(II)Ljava/util/List;
            move-result-object v5
            check-cast v5, $wyxType
            iget-object v6, v0, $iomLangField
            move-object v7, v5
            new-instance v0, $iomType
            invoke-direct/range {v0 .. v7}, $iomCtor
            move-object v1, v0
            const-class v2, $ioeType
            iget-object v3, p0, $nsrIoeField
            invoke-static {v2, p0, v3}, $LIVE_RUNTIME->createHeaderMutatorProxy(Ljava/lang/Class;$S3_HOST$LP_OBJECT)$LP_OBJECT
            move-result-object v3
            check-cast v3, $ioeType
            iget-object v0, p0, $nsrContextField
            move v2, p1
            iget-object v4, p0, $nsrWsiField
            invoke-static {v0, v1, v2, v3, v4}, $iofBuildMethod
            move-result-object v0
            invoke-interface {v8, v0}, $streamSendMethod
            return-object v8
        """,
    )

    // Hook startListening (iny.p) to remember kpp
    startListening.addInstructions(
        0,
        "invoke-static {p0, p3}, $LIVE_RUNTIME->onS3RememberKpp($S3_HOST$LP_OBJECT)V",
    )
    // Hook inr.a at audio packet send FIRST (higher index), then at audio stream start (lower index)!
    val editsInInr = listOf(
        audioPacketHook.insertIndex to buildTwoRegInvoke(
            audioPacketHook.nsrReg,
            audioPacketHook.packetReg,
            "$LIVE_RUNTIME->onS3AudioPacket($S3_HOST$LP_OBJECT)V",
        ),
        streamStartHook.insertIndex to buildTwoRegInvoke(
            streamStartHook.nsrReg,
            streamStartHook.channelReg,
            "$LIVE_RUNTIME->onS3AudioStreamStart(${S3_HOST}I)V",
        ),
    ).sortedByDescending { it.first }
    for ((idx, smali) in editsInInr) {
        inrMethod.addInstructions(idx, smali)
    }

    // Hook sendEndOfData (iny.k) and closeNetwork (iny.g)
    sendEndOfData.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $LIVE_RUNTIME->onS3AudioStreamEnd($S3_HOST)V",
    )
    closeNetwork.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $LIVE_RUNTIME->onS3SessionClose($S3_HOST)V",
    )
    return true
}

private data class AbibFieldInfo(val abibType: String, val textField: FieldReference)

private fun resolveAbibTextField(voiceText: MutableMethod): AbibFieldInfo? {
    val insns = voiceText.lpInstructions()
    val valid = insns.indexOfFirst { it.lpRef<StringReference>()?.string == "Valid span received" }
    val partials = insns.indexOfFirst {
        it.lpRef<StringReference>()?.string == "Unexpected partials received. Not processing the streaming spans."
    }
    if (valid < 0 || partials < 0) return null
    val finalizedField = insns.take(partials).lastNotNullOfOrNull { insn ->
        insn.lpRef<FieldReference>()?.takeIf {
            insn.opcode == Opcode.IGET_BOOLEAN && it.type == "Z"
        }
    } ?: return null
    val abibType = finalizedField.definingClass
    val textField = insns.drop(valid).take(24).firstNotNullOfOrNull { insn ->
        insn.lpRef<FieldReference>()?.takeIf {
            it.definingClass == abibType && it.type == LP_STRING
        }
    } ?: return null
    return AbibFieldInfo(abibType, textField)
}

private data class KupStripTargets(
    val abmkType: String,
    val abmkExtField: FieldReference,
    val abmkBitField0: FieldReference,
    val abmkRoutingKeyField: FieldReference,
    val abmkSecondaryKeyField: FieldReference?,
    val abmkToBuilderMethod: MethodReference,
    val builderCopyOnWriteMethod: MethodReference,
    val builderInstanceField: FieldReference,
    val builderBuildMethod: MethodReference,
    val aaxbHasExtMethod: MethodReference,
    val aaxbGetExtMethod: MethodReference,
    val aaxbSetExtMethod: MethodReference,
    val abjdType: String?,
    val abjdExtField: FieldReference?,
    val abjdBitField0: FieldReference?,
    val abjdAppIdField: FieldReference?,
    val abjdToBuilderMethod: MethodReference?,
    val abjhType: String?,
    val abjhExtField: FieldReference?,
    val abjhDefaultField: FieldReference?,
    val abjhSecondaryField: FieldReference?,
    val abjhToBuilderMethod: MethodReference?,
)

private fun resolveKupStripTargets(
    context: BytecodePatchContext,
    kupMethod: com.android.tools.smali.dexlib2.iface.Method,
    aaxbType: String,
): KupStripTargets? {
    val insns = kupMethod.implementation?.instructions?.toList().orEmpty()
    val primaryKeyStrIdx = insns.indexOfFirst {
        it.lpRef<StringReference>()?.string == "[Jetson] Using Jetson S3 routing key: %s"
    }
    if (primaryKeyStrIdx < 0) return null

    // Find abmk.h written shortly after primaryKeyStrIdx
    val routingWindow = insns.drop(primaryKeyStrIdx).take(20)
    val abmkRoutingKeyField = routingWindow.firstNotNullOfOrNull { insn ->
        insn.lpRef<FieldReference>()?.takeIf {
            insn.opcode == Opcode.IPUT_OBJECT && it.type == LP_STRING
        }
    } ?: return null
    val abmkType = abmkRoutingKeyField.definingClass
    val abmkBitField0 = routingWindow.firstNotNullOfOrNull { insn ->
        insn.lpRef<FieldReference>()?.takeIf {
            insn.opcode == Opcode.IPUT && it.definingClass == abmkType && it.type == "I"
        }
    } ?: return null

    val secondaryKeyStrIdx = insns.indexOfFirst {
        it.lpRef<StringReference>()?.string == "[Jetson] Using Jetson S3 secondary routing key: %s"
    }
    val abmkSecondaryKeyField = if (secondaryKeyStrIdx >= 0) {
        insns.drop(secondaryKeyStrIdx).take(20).firstNotNullOfOrNull { insn ->
            insn.lpRef<FieldReference>()?.takeIf {
                insn.opcode == Opcode.IPUT_OBJECT && it.definingClass == abmkType && it.type == LP_STRING
            }
        }
    } else null

    // Find abmk.o static extension field and aaxb has/get/set methods before primaryKeyStrIdx
    val beforePrimary = insns.take(primaryKeyStrIdx)
    val abmkExtField = beforePrimary.firstNotNullOfOrNull { insn ->
        insn.lpRef<FieldReference>()?.takeIf {
            insn.opcode == Opcode.SGET_OBJECT && it.definingClass == abmkType
        }
    } ?: return null
    val aegxType = abmkExtField.type

    val aaxbHasExtMethod = beforePrimary.firstNotNullOfOrNull { insn ->
        insn.lpRef<MethodReference>()?.takeIf {
            it.definingClass == aaxbType && it.returnType == "Z" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == aegxType
        }
    } ?: return null
    val aaxbGetExtMethod = beforePrimary.firstNotNullOfOrNull { insn ->
        insn.lpRef<MethodReference>()?.takeIf {
            it.definingClass == aaxbType && it.returnType == LP_OBJECT &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == aegxType
        }
    } ?: return null
    val aaxbSetExtMethod = insns.firstNotNullOfOrNull { insn ->
        insn.lpRef<MethodReference>()?.takeIf {
            it.definingClass == aaxbType && it.returnType == "V" &&
                it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == aegxType &&
                it.parameterTypes[1].toString() == LP_OBJECT
        }
    } ?: return null

    // Find abmkToBuilderMethod right after aaxb.f(aegx) + check-cast Labmk; (defined on proto base class Laaxe;)
    val fCallIdx = beforePrimary.indexOfFirst { insn ->
        insn.lpRef<MethodReference>() == aaxbGetExtMethod
    }
    if (fCallIdx < 0) return null
    val abmkToBuilderMethod = beforePrimary.drop(fCallIdx + 1).take(6).firstNotNullOfOrNull { insn ->
        insn.lpRef<MethodReference>()?.takeIf {
            (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                it.parameterTypes.isEmpty() && it.returnType.startsWith("L")
        }
    } ?: return null
    val builderType = abmkToBuilderMethod.returnType
    val builderCopyOnWriteMethod = beforePrimary.firstNotNullOfOrNull { insn ->
        insn.lpRef<MethodReference>()?.takeIf {
            it.definingClass == builderType && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
    } ?: return null
    val builderInstanceField = beforePrimary.firstNotNullOfOrNull { insn ->
        insn.lpRef<FieldReference>()?.takeIf {
            insn.opcode == Opcode.IGET_OBJECT && it.definingClass == builderType
        }
    } ?: return null
    val builderBuildMethod = insns.drop(primaryKeyStrIdx).firstNotNullOfOrNull { insn ->
        insn.lpRef<MethodReference>()?.takeIf {
            it.definingClass == builderType && it.parameterTypes.isEmpty() &&
                it.returnType == builderInstanceField.type
        }
    } ?: return null

    // Optional: also resolve abjd ("gboard" client application id) so ndf.D overrides don't leak
    val gboardStrIdx = insns.indexOfFirst { it.lpRef<StringReference>()?.string == "gboard" }
    var abjdType: String? = null
    var abjdExtField: FieldReference? = null
    var abjdBitField0: FieldReference? = null
    var abjdAppIdField: FieldReference? = null
    var abjdToBuilderMethod: MethodReference? = null
    if (gboardStrIdx > 0) {
        val gboardWindow = insns.drop(gboardStrIdx).take(16)
        val appField = gboardWindow.firstNotNullOfOrNull { insn ->
            insn.lpRef<FieldReference>()?.takeIf {
                insn.opcode == Opcode.IPUT_OBJECT && it.type == LP_STRING
            }
        }
        if (appField != null) {
            val candidateType = appField.definingClass
            val bitField = gboardWindow.firstNotNullOfOrNull { insn ->
                insn.lpRef<FieldReference>()?.takeIf {
                    insn.opcode == Opcode.IPUT && it.definingClass == candidateType && it.type == "I"
                }
            }
            val extField = insns.take(gboardStrIdx).lastNotNullOfOrNull { insn ->
                insn.lpRef<FieldReference>()?.takeIf {
                    insn.opcode == Opcode.SGET_OBJECT && it.definingClass == candidateType && it.type == aegxType
                }
            }
            if (bitField != null && extField != null) {
                abjdType = candidateType
                abjdExtField = extField
                abjdBitField0 = bitField
                abjdAppIdField = appField
                abjdToBuilderMethod = abmkToBuilderMethod
            }
        }
    }

    // Optional: resolve abjh (S3UserInfo) secondary locales list so the parallel preview stream
    // runs in fast single-language "recognizer" mode (primary keyboard language only) instead of
    // waiting on multi-recognizer Language ID, while Rambler stays fully multilingual.
    val secondaryLocStrIdx = insns.indexOfFirst {
        it.lpRef<StringReference>()?.string == "addSecondaryLocales() : %s => %s => %s"
    }
    var abjhType: String? = null
    var abjhExtField: FieldReference? = null
    var abjhDefaultField: FieldReference? = null
    var abjhSecondaryField: FieldReference? = null
    var abjhToBuilderMethod: MethodReference? = null
    if (secondaryLocStrIdx > 0) {
        val secWindow = insns.drop(secondaryLocStrIdx).take(35)
        val secListField = secWindow.firstNotNullOfOrNull { insn ->
            insn.lpRef<FieldReference>()?.takeIf { ref ->
                insn.opcode == Opcode.IGET_OBJECT &&
                    ref.definingClass != builderType &&
                    ref.type.startsWith("L") &&
                    context.classDefByOrNull { it.type == ref.definingClass }?.let { cls ->
                        cls.staticFields.any { sf -> sf.type == aegxType } &&
                            cls.staticFields.any { sf -> sf.type == ref.definingClass }
                    } == true
            }
        }
        if (secListField != null) {
            val candidateCls = context.classDefBy(secListField.definingClass)
            val extField = candidateCls.staticFields.singleOrNull { it.type == aegxType }
            val defaultField = candidateCls.staticFields.singleOrNull { it.type == secListField.definingClass }
            if (extField != null && defaultField != null) {
                abjhType = secListField.definingClass
                abjhExtField = extField
                abjhDefaultField = defaultField
                abjhSecondaryField = secListField
                abjhToBuilderMethod = abmkToBuilderMethod
            }
        }
    }

    return KupStripTargets(
        abmkType = abmkType,
        abmkExtField = abmkExtField,
        abmkBitField0 = abmkBitField0,
        abmkRoutingKeyField = abmkRoutingKeyField,
        abmkSecondaryKeyField = abmkSecondaryKeyField,
        abmkToBuilderMethod = abmkToBuilderMethod,
        builderCopyOnWriteMethod = builderCopyOnWriteMethod,
        builderInstanceField = builderInstanceField,
        builderBuildMethod = builderBuildMethod,
        aaxbHasExtMethod = aaxbHasExtMethod,
        aaxbGetExtMethod = aaxbGetExtMethod,
        aaxbSetExtMethod = aaxbSetExtMethod,
        abjdType = abjdType,
        abjdExtField = abjdExtField,
        abjdBitField0 = abjdBitField0,
        abjdAppIdField = abjdAppIdField,
        abjdToBuilderMethod = abjdToBuilderMethod,
        abjhType = abjhType,
        abjhExtField = abjhExtField,
        abjhDefaultField = abjhDefaultField,
        abjhSecondaryField = abjhSecondaryField,
        abjhToBuilderMethod = abjhToBuilderMethod,
    )
}

private fun buildSecondaryLocalesStripSmali(info: KupStripTargets): String {
    if (info.abjhType == null || info.abjhExtField == null ||
        info.abjhDefaultField == null || info.abjhSecondaryField == null ||
        info.abjhToBuilderMethod == null
    ) {
        return ""
    }
    return """
        invoke-static {p0}, $LIVE_RUNTIME->shouldUseMultilingualPreview($S3_HOST)Z
        move-result v1
        if-nez v1, :done_user_locales
        sget-object v0, ${info.abjhExtField}
        invoke-virtual {p2, v0}, ${info.aaxbHasExtMethod}
        move-result v1
        if-eqz v1, :done_user_locales
        invoke-virtual {p2, v0}, ${info.aaxbGetExtMethod}
        move-result-object v1
        check-cast v1, ${info.abjhType}
        invoke-virtual {v1}, ${info.abjhToBuilderMethod}
        move-result-object v1
        invoke-virtual {v1}, ${info.builderCopyOnWriteMethod}
        iget-object v2, v1, ${info.builderInstanceField}
        check-cast v2, ${info.abjhType}
        sget-object v3, ${info.abjhDefaultField}
        iget-object v3, v3, ${info.abjhSecondaryField}
        iput-object v3, v2, ${info.abjhSecondaryField}
        invoke-virtual {v1}, ${info.builderBuildMethod}
        move-result-object v1
        invoke-virtual {p2, v0, v1}, ${info.aaxbSetExtMethod}
        :done_user_locales
    """.trimIndent()
}

private fun buildClientIdStripSmali(info: KupStripTargets): String {
    if (info.abjdType == null || info.abjdExtField == null ||
        info.abjdBitField0 == null || info.abjdAppIdField == null ||
        info.abjdToBuilderMethod == null
    ) {
        return ""
    }
    return """
        sget-object v0, ${info.abjdExtField}
        invoke-virtual {p2, v0}, ${info.aaxbHasExtMethod}
        move-result v1
        if-eqz v1, :done_client
        invoke-virtual {p2, v0}, ${info.aaxbGetExtMethod}
        move-result-object v1
        check-cast v1, ${info.abjdType}
        invoke-virtual {v1}, ${info.abjdToBuilderMethod}
        move-result-object v1
        invoke-virtual {v1}, ${info.builderCopyOnWriteMethod}
        iget-object v2, v1, ${info.builderInstanceField}
        check-cast v2, ${info.abjdType}
        iget v3, v2, ${info.abjdBitField0}
        or-int/lit8 v3, v3, 0x10
        iput v3, v2, ${info.abjdBitField0}
        const-string v3, "gboard"
        iput-object v3, v2, ${info.abjdAppIdField}
        invoke-virtual {v1}, ${info.builderBuildMethod}
        move-result-object v1
        invoke-virtual {p2, v0, v1}, ${info.aaxbSetExtMethod}
        :done_client
    """.trimIndent()
}

private data class StreamStartSite(val insertIndex: Int, val nsrReg: Int, val channelReg: Int)
private data class AudioPacketSite(val insertIndex: Int, val nsrReg: Int, val packetReg: Int)

private fun findInrStreamStartSite(
    inrClass: MutableClass,
    inrMethod: MutableMethod,
    nsrType: String,
): StreamStartSite? {
    val insns = inrMethod.lpInstructions()
    val nsrField = inrClass.instanceFields.singleOrNull { it.type == nsrType } ?: return null
    val chField = inrClass.instanceFields.singleOrNull { it.type == "I" } ?: return null
    val inputField = inrClass.instanceFields.singleOrNull { it.type == LP_INPUT_STREAM } ?: return null

    val nsrLoadIdx = insns.indexOfFirst {
        it.opcode == Opcode.IGET_OBJECT && it.lpRef<FieldReference>() == nsrField
    }
    val chLoadIdx = insns.indexOfFirst {
        it.opcode == Opcode.IGET && it.lpRef<FieldReference>() == chField
    }
    val inputLoadIdx = insns.indexOfFirst {
        it.opcode == Opcode.IGET_OBJECT && it.lpRef<FieldReference>() == inputField
    }
    if (nsrLoadIdx < 0 || chLoadIdx < 0 || inputLoadIdx < 0) return null

    val nsrReg = (insns[nsrLoadIdx] as? TwoRegisterInstruction)?.registerA ?: return null
    val chReg = (insns[chLoadIdx] as? TwoRegisterInstruction)?.registerA ?: return null
    val inputReg = (insns[inputLoadIdx] as? TwoRegisterInstruction)?.registerA ?: return null

    // Find the if-nez / if-eqz check on inputReg right after inputLoadIdx; insert right after the
    // non-null branch begins (i.e., right before OggOpusInputStream is created, after if-eqz).
    for (i in (inputLoadIdx + 1) until minOf(insns.size, inputLoadIdx + 8)) {
        val insn = insns[i]
        if (insn.opcode == Opcode.IF_NEZ && (insn as? OneRegisterInstruction)?.registerA == inputReg) {
            // Non-null jumps to the instruction at retIdx + 1 (e.g. new-instance v2, Linz;).
            // Insert at retIdx + 2 (strictly AFTER the branch target!) so if-nez lands before us
            // instead of jumping over our hook.
            val retIdx = (i + 1 until minOf(insns.size, i + 10)).firstOrNull {
                insns[it].opcode == Opcode.RETURN_OBJECT
            } ?: return null
            val targetIdx = retIdx + 1
            if (targetIdx + 1 >= insns.size) return null
            val targetInsn = insns[targetIdx]
            val clobbered = (targetInsn as? OneRegisterInstruction)?.registerA
            if (clobbered == nsrReg || clobbered == chReg) return null
            return StreamStartSite(targetIdx + 1, nsrReg, chReg)
        }
        if (insn.opcode == Opcode.IF_EQZ && (insn as? OneRegisterInstruction)?.registerA == inputReg) {
            return StreamStartSite(i + 1, nsrReg, chReg)
        }
    }
    return null
}

private fun findInrAudioPacketSite(
    inrMethod: MutableMethod,
    nsrType: String,
    acscType: String,
    streamSendMethod: MethodReference,
): AudioPacketSite? {
    val insns = inrMethod.lpInstructions()
    val loopFailIdx = insns.indexOfFirst {
        it.lpRef<StringReference>()?.string == "Failed to send S3 request, entering cache-only mode [news3]"
    }
    if (loopFailIdx < 0) return null

    // Look backwards from loopFailIdx for the primary stream send:
    //   iget-object vStream, vNsr, iny.n:Lacsc;
    //   invoke-interface {vStream, vPacket}, acsc->c(Object)V
    var foundNsrReg = -1
    for (i in (loopFailIdx - 1) downTo maxOf(0, loopFailIdx - 25)) {
        val insn = insns[i]
        if (insn.lpRef<MethodReference>() != streamSendMethod) continue
        val prev = insns.getOrNull(i - 1) ?: continue
        if (prev.opcode != Opcode.IGET_OBJECT) continue
        val field = prev.lpRef<FieldReference>() ?: continue
        if (field.definingClass != nsrType || field.type != acscType) continue
        val two = prev as? TwoRegisterInstruction ?: continue
        // Primary stream is the FIRST one sent (before secondary iny.o null check)
        val streamReg = two.registerA
        val nsrReg = two.registerB
        val packetReg = extractSecondArgReg(insn, streamReg) ?: continue
        // Prefer the earlier (unconditional) send if both iny.n and iny.o are within window
        foundNsrReg = nsrReg
        // Keep scanning backwards to see if there's an earlier send in the same try block
        val earlier = (i - 2 downTo maxOf(0, i - 10)).firstOrNull { j ->
            val jInsn = insns[j]
            jInsn.lpRef<MethodReference>() == streamSendMethod &&
                insns.getOrNull(j - 1)?.let { p ->
                    p.opcode == Opcode.IGET_OBJECT &&
                        p.lpRef<FieldReference>()?.let { it.definingClass == nsrType && it.type == acscType } == true
                } == true
        }
        if (earlier != null) {
            val ePrev = insns[earlier - 1] as TwoRegisterInstruction
            val ePacketReg = extractSecondArgReg(insns[earlier], ePrev.registerA) ?: continue
            return AudioPacketSite(earlier + 1, ePrev.registerB, ePacketReg)
        }
        return AudioPacketSite(i + 1, foundNsrReg, packetReg)
    }
    return null
}

private fun extractSecondArgReg(insn: Instruction, expectedFirstReg: Int): Int? {
    return when (insn) {
        is FiveRegisterInstruction -> {
            if (insn.registerCount >= 2 && insn.registerC == expectedFirstReg) insn.registerD else null
        }
        is RegisterRangeInstruction -> {
            if (insn.registerCount >= 2 && insn.startRegister == expectedFirstReg) insn.startRegister + 1 else null
        }
        else -> null
    }
}

private fun buildTwoRegInvoke(regA: Int, regB: Int, methodDescriptor: String): String {
    return if (regA <= 15 && regB <= 15) {
        "invoke-static {v$regA, v$regB}, $methodDescriptor"
    } else if (regB == regA + 1) {
        "invoke-static/range {v$regA .. v$regB}, $methodDescriptor"
    } else {
        throw IllegalStateException("Cannot invoke $methodDescriptor with non-contiguous high registers v$regA, v$regB")
    }
}

private fun MutableClass.addLpBridge(
    name: String,
    returnType: String,
    parameters: List<String>,
    registers: Int,
    code: String,
) {
    val method = ImmutableMethod(
        type,
        name,
        parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        emptySet(),
        emptySet(),
        MutableMethodImplementation(registers),
    ).toMutable()
    method.addInstructions(0, code.trimIndent())
    methods.add(method)
}

private fun MutableMethod.lpInstructions(): List<Instruction> =
    implementation?.instructions?.toList().orEmpty()

private fun com.android.tools.smali.dexlib2.iface.Method.lpInstructions(): List<Instruction> =
    implementation?.instructions?.toList().orEmpty()

private fun com.android.tools.smali.dexlib2.iface.Method.lpHas(value: String): Boolean =
    lpInstructions().any { it.lpRef<StringReference>()?.string == value }

private inline fun <reified T> Instruction.lpRef(): T? =
    (this as? ReferenceInstruction)?.reference as? T

private inline fun <T, R : Any> List<T>.lastNotNullOfOrNull(transform: (T) -> R?): R? =
    asReversed().firstNotNullOfOrNull(transform)
