package dev.arch.gboardairewrite.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal data class AppStartupTargets(
    val ownerClass: MutableClass,
    val onCreateMethod: MutableMethod,
)

internal data class ImeLifecycleTargets(
    val imeClass: MutableClass,
    val onStartInputView: MutableMethod,
    val onStartInput: MutableMethod,
    val onFinishInputView: MutableMethod,
    val onFinishInput: MutableMethod,
    val onWindowHidden: MutableMethod,
    val onDestroy: MutableMethod,
)

internal data class GenAiTargets(
    val grpcClientClass: MutableClass,
    val promptMethod: MutableMethod,
    val promptMethodName: String,
    val modelRegister: Int?,
    val modelInsertIndex: Int?,
    val metricsSingletonClass: String,
    val metricsSingletonMethod: String,
    val messageClass: String,
    val messageTextFactory: String,
    val immutableListClass: String,
    val immutableListOfMethod: String,
    val responseClass: String,
    val responseTextField: String,
    val responseStatusField: String,
    val nativePrompterClass: String,
    val nativeParseDraftsMethod: String,
)

internal data class RamblerS3Targets(
    val networkRecognizerClass: String,
    val startListeningMethod: String,
    val cancelMethod: String,
    val recognitionParamsClass: String,
    val headerProducerIntf: String,
    val headerMutatorClass: String,
    val callbackInterface: String,
    val audioDumperClass: String,
    val audioHelperClass: String,
    val sessionParamsClass: String,
    val fallbackReasonEnum: String,
    val languageTagClass: String,
    val languageTagFromLocaleMethod: String,
    val surroundingTextClass: String,
    val surroundingTextOfMethod: String,
    val immutableListCopyMethod: String,
    val futuresClass: String,
    val futuresImmediateMethod: String,
    val onResultsMethod: String,
    val onPartialsMethod: String,
    val onErrorMethod: String,
    val onFinishedMethod: String,
    val onTerminatedMethod: String,
    val spanClass: String,
    val spanTextField: String,
    val spanIsFinalField: String,
    val spanVoiceActionField: String,
    val voiceActionClass: String,
    val voiceActionIntentField: String,
    val voiceActionEditedTextField: String,
    val editedTextClass: String,
    val editedTextBeforeField: String,
    val editedTextTargetField: String,
    val editedTextAfterField: String,
)

internal object AiRewriteDynamicResolver {
    private const val INPUT_METHOD_SERVICE_TYPE = "Landroid/inputmethodservice/InputMethodService;"
    private const val HILT_LATIN_APP_TYPE =
        "Lcom/google/android/apps/inputmethod/latin/HiltLatinApp;"
    private const val ANDROID_APPLICATION_TYPE = "Landroid/app/Application;"
    private const val EDITOR_INFO_TYPE = "Landroid/view/inputmethod/EditorInfo;"
    private const val CONTEXT_TYPE = "Landroid/content/Context;"
    private const val STRING_TYPE = "Ljava/lang/String;"
    private const val GENAI_GRPC_CLIENT_LOGGER =
        "com/google/android/libraries/inputmethod/genai/GenAiGrpcClient"
    private const val CONVERSATIONAL_PROMPTER_TYPE =
        "Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;"
    private const val NATIVE_PARSE_DRAFTS_METHOD = "nativeParseResponseDrafts"
    private const val PROMPT_REQUEST_BITS = 8192L

    fun resolveImeLifecycleTargets(context: BytecodePatchContext): ImeLifecycleTargets {
        val candidates = mutableListOf<ClassDef>()
        context.classDefForEach { cls ->
            if (cls.superclass == INPUT_METHOD_SERVICE_TYPE &&
                cls.methods.any {
                    it.name == "onStartInputView" &&
                        it.parameterTypes.map { p -> p.toString() } == listOf(EDITOR_INFO_TYPE, "Z") &&
                        it.returnType == "V" &&
                        it.implementation != null
                }
            ) {
                candidates.add(cls)
            }
        }
        val owner = candidates.singleOrNull()
            ?: candidates.firstOrNull { cls ->
                cls.methods.any { it.containsString("GoogleInputMethodService") }
            }
            ?: throw PatchException(
                "Could not locate Gboard InputMethodService subclass (found ${candidates.size} candidates)",
            )

        val mutableOwner = context.mutableClassDefBy(owner.type)

        fun findMethod(name: String, vararg params: String): MutableMethod =
            mutableOwner.methods.firstOrNull { m ->
                m.name == name &&
                    m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == params.toList() &&
                    m.implementation != null
            } ?: throw PatchException("Missing lifecycle method ${owner.type}->$name(${params.joinToString("")})V")

        return ImeLifecycleTargets(
            imeClass = mutableOwner,
            onStartInputView = findMethod("onStartInputView", EDITOR_INFO_TYPE, "Z"),
            onStartInput = findMethod("onStartInput", EDITOR_INFO_TYPE, "Z"),
            onFinishInputView = findMethod("onFinishInputView", "Z"),
            onFinishInput = findMethod("onFinishInput"),
            onWindowHidden = findMethod("onWindowHidden"),
            onDestroy = findMethod("onDestroy"),
        )
    }

    fun resolveAppStartupTargets(context: BytecodePatchContext): AppStartupTargets? {
        var curType: String? = HILT_LATIN_APP_TYPE
        var depth = 0
        while (curType != null && curType != ANDROID_APPLICATION_TYPE && depth < 12) {
            val clsDef = context.classDefByOrNull(curType) ?: break
            val hasOnCreate = clsDef.methods.any { method ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.name == "onCreate" &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "V" &&
                    method.implementation != null
            }
            if (hasOnCreate) {
                val owner = context.mutableClassDefBy(clsDef.type)
                val onCreate = owner.methods.first { method ->
                    !AccessFlags.STATIC.isSet(method.accessFlags) &&
                        method.name == "onCreate" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" &&
                        method.implementation != null
                }
                return AppStartupTargets(ownerClass = owner, onCreateMethod = onCreate)
            }
            curType = clsDef.superclass
            depth++
        }
        return null
    }

    fun resolveGenAiTargets(context: BytecodePatchContext): GenAiTargets {
        val grpcCandidates = mutableListOf<ClassDef>()
        context.classDefForEach { cls ->
            if (cls.methods.any { it.containsString(GENAI_GRPC_CLIENT_LOGGER) }) {
                grpcCandidates.add(cls)
            }
        }
        val grpcClassDef = grpcCandidates.firstOrNull { cls ->
            cls.methods.any { m ->
                m.parameterTypes.size == 4 &&
                    m.parameterTypes[0].toString() == CONTEXT_TYPE &&
                    m.parameterTypes[2].toString() == EDITOR_INFO_TYPE &&
                    m.hasWideLiteral(PROMPT_REQUEST_BITS)
            }
        } ?: throw PatchException("Could not locate GenAiGrpcClient class with PROMPT request method")

        val grpcClass = context.mutableClassDefBy(grpcClassDef.type)
        val implMethod = grpcClass.methods.firstOrNull { m ->
            m.parameterTypes.size == 4 &&
                m.parameterTypes[0].toString() == CONTEXT_TYPE &&
                m.parameterTypes[2].toString() == EDITOR_INFO_TYPE &&
                m.hasWideLiteral(PROMPT_REQUEST_BITS) &&
                m.implementation != null
        } ?: throw PatchException("Could not locate GenAiGrpcClient prompt implementation method")

        val publicPromptMethod = grpcClass.methods.firstOrNull { m ->
            !m.name.contains('$') &&
                !AccessFlags.PRIVATE.isSet(m.accessFlags) &&
                m.parameterTypes.size == 4 &&
                m.parameterTypes[0].toString() == CONTEXT_TYPE &&
                m.parameterTypes[1] == implMethod.parameterTypes[1] &&
                m.parameterTypes[2].toString() == EDITOR_INFO_TYPE &&
                m.parameterTypes[3] == implMethod.parameterTypes[3]
        } ?: implMethod

        val insns = implMethod.implementation!!.instructions.toList()
        val bitsIdx = insns.indexOfFirst { it.wideLiteralValue() == PROMPT_REQUEST_BITS }
        val protoType = (bitsIdx + 1..minOf(bitsIdx + 4, insns.lastIndex))
            .firstNotNullOfOrNull { idx ->
                val insn = insns[idx]
                if (insn.opcode == Opcode.IPUT_WIDE) {
                    (insn.ref<FieldReference>())?.definingClass
                } else {
                    null
                }
            } ?: throw PatchException("Could not resolve GenAi prompt proto type")

        val modelIputIdx = (bitsIdx + 1..minOf(insns.lastIndex, bitsIdx + 28))
            .firstOrNull { idx ->
                val insn = insns[idx]
                if (insn.opcode != Opcode.IPUT_OBJECT) return@firstOrNull false
                val field = insn.ref<FieldReference>() ?: return@firstOrNull false
                field.definingClass == protoType && field.type == STRING_TYPE
            }
        val modelReg = (modelIputIdx?.let { insns[it] } as? TwoRegisterInstruction)?.registerA
        val modelInsertIdx = if (modelIputIdx != null && modelReg != null) {
            findRequireNonNullBefore(insns, modelIputIdx, modelReg) ?: modelIputIdx
        } else {
            null
        }

        // 1. ImmutableList type (parameter 1) and static of(Object) method
        val listType = publicPromptMethod.parameterTypes[1].toString()
        val listClassDef = context.classDefByOrNull(listType)
            ?: throw PatchException("Could not resolve ImmutableList class $listType")
        val listOfMethod = listClassDef.methods.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") &&
                m.returnType == listType
        }?.name ?: throw PatchException("Could not resolve $listType.of(Object)")

        // 2. Response class (ovv) and fields (text:String, status:Enum)
        var responseType: String? = null
        for (insn in insns) {
            if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) continue
            val ref = insn.ref<MethodReference>() ?: continue
            if (ref.parameterTypes.isEmpty() &&
                !ref.definingClass.startsWith("Ljava/") &&
                ref.returnType.startsWith("L") &&
                ref.returnType != ref.definingClass
            ) {
                val candidateResponse = context.classDefByOrNull(ref.definingClass)
                val builderDef = context.classDefByOrNull(ref.returnType)
                if (builderDef?.methods?.any { it.parameterTypes.isEmpty() && it.returnType == ref.definingClass } == true &&
                    candidateResponse?.instanceFields?.any { f ->
                        val enumDef = context.classDefByOrNull(f.type)
                        enumDef?.superclass == "Ljava/lang/Enum;" &&
                            enumDef.containsString("NO_ERROR") &&
                            enumDef.containsString("NO_OR_EMPTY_RESPONSE")
                    } == true
                ) {
                    responseType = ref.definingClass
                    break
                }
            }
        }
        if (responseType == null) {
            context.classDefForEach { cls ->
                if (responseType != null) return@classDefForEach
                if (cls.containsString("text;image;index;score;typeOptional;sessionId;errorCode;modelVersion;textCitationInfo;engineType;isPersonalized")) {
                    responseType = cls.type
                }
            }
        }
        val resolvedResponseType = responseType
            ?: throw PatchException("Could not resolve GenAi response class")
        val responseClassDef = context.classDefByOrNull(resolvedResponseType)
            ?: throw PatchException("Missing response class definition $resolvedResponseType")

        val responseStatusField = responseClassDef.instanceFields.firstOrNull { f ->
            val enumDef = context.classDefByOrNull(f.type)
            enumDef?.superclass == "Ljava/lang/Enum;" &&
                enumDef.containsString("NO_ERROR") &&
                enumDef.containsString("NO_OR_EMPTY_RESPONSE")
        }?.name ?: throw PatchException("Could not resolve status enum field on $resolvedResponseType")

        val responseTextField = responseClassDef.instanceFields.firstOrNull { f ->
            f.type == STRING_TYPE
        }?.name ?: throw PatchException("Could not resolve text field on $resolvedResponseType")

        // 3. Message class (url) and static factory (String) -> url
        val messageType = insns.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) {
                return@firstNotNullOfOrNull null
            }
            val ref = insn.ref<MethodReference>() ?: return@firstNotNullOfOrNull null
            if (ref.parameterTypes.isEmpty() &&
                ref.returnType == STRING_TYPE &&
                !ref.definingClass.startsWith("Ljava/") &&
                ref.definingClass != grpcClass.type
            ) {
                ref.definingClass
            } else {
                null
            }
        } ?: throw PatchException("Could not resolve GenAi message class")

        val messageClassDef = context.classDefByOrNull(messageType)
            ?: throw PatchException("Missing message class definition $messageType")
        val messageTextFactory = messageClassDef.methods.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.map { it.toString() } == listOf(STRING_TYPE) &&
                m.returnType == messageType
        }?.name ?: throw PatchException("Could not resolve $messageType text factory(String)")

        // 4. Metrics parameter from GenAiGrpcClient.<init>(qhw) and static getter qht.b() -> qhw
        val ctor = grpcClass.methods.firstOrNull { m ->
            m.name == "<init>" && m.parameterTypes.size == 1
        } ?: throw PatchException("Could not resolve GenAiGrpcClient.<init>(metrics)")
        val metricsType = ctor.parameterTypes[0].toString()

        var metricsSingletonClass: String? = null
        var metricsSingletonMethod: String? = null
        context.classDefForEach { cls ->
            if (metricsSingletonClass != null) return@classDefForEach
            if (cls.type.startsWith("Ldev/")) return@classDefForEach
            val getter = cls.methods.firstOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == metricsType &&
                    m.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.SGET_OBJECT &&
                            insn.ref<FieldReference>()?.let {
                                it.definingClass == metricsType &&
                                    it.type == "Ljava/util/concurrent/atomic/AtomicReference;"
                            } == true
                    } == true
            }
            if (getter != null) {
                metricsSingletonClass = cls.type
                metricsSingletonMethod = getter.name
            }
        }
        val resolvedMetricsSingletonClass = metricsSingletonClass
            ?: throw PatchException("Could not resolve metrics singleton getter for $metricsType")
        val resolvedMetricsSingletonMethod = metricsSingletonMethod!!

        // 5. Verify ConversationalRewritePrompterImpl.nativeParseResponseDrafts(String):[String
        val prompterDef = context.classDefByOrNull(CONVERSATIONAL_PROMPTER_TYPE)
            ?: throw PatchException("Missing $CONVERSATIONAL_PROMPTER_TYPE")
        val parseDraftsMethod = prompterDef.methods.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name == NATIVE_PARSE_DRAFTS_METHOD &&
                m.parameterTypes.map { it.toString() } == listOf(STRING_TYPE) &&
                m.returnType == "[Ljava/lang/String;"
        }?.name ?: throw PatchException("Missing $NATIVE_PARSE_DRAFTS_METHOD")

        return GenAiTargets(
            grpcClientClass = grpcClass,
            promptMethod = publicPromptMethod,
            promptMethodName = publicPromptMethod.name,
            modelRegister = modelReg,
            modelInsertIndex = modelInsertIdx,
            metricsSingletonClass = descriptorToJavaName(resolvedMetricsSingletonClass),
            metricsSingletonMethod = resolvedMetricsSingletonMethod,
            messageClass = descriptorToJavaName(messageType),
            messageTextFactory = messageTextFactory,
            immutableListClass = descriptorToJavaName(listType),
            immutableListOfMethod = listOfMethod,
            responseClass = descriptorToJavaName(resolvedResponseType),
            responseTextField = responseTextField,
            responseStatusField = responseStatusField,
            nativePrompterClass = descriptorToJavaName(CONVERSATIONAL_PROMPTER_TYPE),
            nativeParseDraftsMethod = parseDraftsMethod,
        )
    }

    fun resolveRamblerS3Targets(
        context: BytecodePatchContext,
        immutableListDescriptor: String,
    ): RamblerS3Targets {
        // 1. NetworkSpeechRecognizer (iny)
        var recognizerCls: ClassDef? = null
        var recognizerCtor: Method? = null
        context.classDefForEach { cls ->
            if (recognizerCls != null) return@classDefForEach
            if (!cls.containsString("com/google/android/apps/inputmethod/libs/news3/recognition/NetworkSpeechRecognizer")) {
                return@classDefForEach
            }
            val ctor = cls.methods.firstOrNull { m ->
                m.name == "<init>" &&
                    m.parameterTypes.size == 7 &&
                    m.parameterTypes[0].toString() == CONTEXT_TYPE &&
                    m.parameterTypes[6].toString() == "Ljava/util/function/Supplier;"
            }
            if (ctor != null) {
                recognizerCls = cls
                recognizerCtor = ctor
            }
        }
        val inyCls = recognizerCls
            ?: throw PatchException("Could not locate NetworkSpeechRecognizer (iny)")
        val inyCtor = recognizerCtor!!

        val iomDesc = inyCtor.parameterTypes[2].toString()
        val ioeDesc = inyCtor.parameterTypes[3].toString()
        val inoDesc = inyCtor.parameterTypes[4].toString()
        val tliDesc = inyCtor.parameterTypes[5].toString()

        // 2. startListening(InputStream, int, kpp, OutputStream, OutputStream) & synchronized cancel(Exception)
        val startListening = inyCls.methods.firstOrNull { m ->
            m.parameterTypes.size == 5 &&
                m.parameterTypes[0].toString() == "Ljava/io/InputStream;" &&
                m.parameterTypes[1].toString() == "I" &&
                m.parameterTypes[3].toString() == "Ljava/io/OutputStream;" &&
                m.parameterTypes[4].toString() == "Ljava/io/OutputStream;" &&
                m.returnType == "V"
        } ?: throw PatchException("Could not locate NetworkSpeechRecognizer startListening method")
        val kppDesc = startListening.parameterTypes[2].toString()

        val cancelMethod = inyCls.methods.firstOrNull { m ->
            AccessFlags.DECLARED_SYNCHRONIZED.isSet(m.accessFlags) &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Exception;") &&
                m.returnType == "V"
        } ?: inyCls.methods.firstOrNull { m ->
            m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Exception;") &&
                m.returnType == "V"
        } ?: throw PatchException("Could not locate NetworkSpeechRecognizer cancel(Exception)")

        // 3. Header mutator (kup implementing ioe with <init>(Context, ktt))
        var headerMutatorDesc: String? = null
        var kttDesc: String? = null
        context.classDefForEach { cls ->
            if (headerMutatorDesc != null) return@classDefForEach
            if (!cls.interfaces.contains(ioeDesc)) return@classDefForEach
            val ctor = cls.methods.firstOrNull { m ->
                m.name == "<init>" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString() == CONTEXT_TYPE
            }
            if (ctor != null) {
                headerMutatorDesc = cls.type
                kttDesc = ctor.parameterTypes[1].toString()
            }
        }
        val kupDesc = headerMutatorDesc
            ?: throw PatchException("Could not locate S3 header mutator implementing $ioeDesc")
        val resolvedKttDesc = kttDesc!!
        val kttDef = context.classDefByOrNull(resolvedKttDesc)
            ?: throw PatchException("Missing ktt class $resolvedKttDesc")
        val kttCtor = kttDef.methods.firstOrNull { m ->
            m.name == "<init>" && m.parameterTypes.size == 14
        } ?: throw PatchException("Could not resolve 14-arg constructor on $resolvedKttDesc")

        val skwDesc = kttCtor.parameterTypes[0].toString()
        val pgoDesc = kttCtor.parameterTypes[4].toString()
        val ktsDesc = kttCtor.parameterTypes[9].toString()

        val skwDef = context.classDefByOrNull(skwDesc)
            ?: throw PatchException("Missing LanguageTag class $skwDesc")
        val skwFromLocale = skwDef.methods.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/util/Locale;") &&
                m.returnType == skwDesc
        }?.name ?: throw PatchException("Missing $skwDesc.fromLocale(Locale)")

        val pgoDef = context.classDefByOrNull(pgoDesc)
            ?: throw PatchException("Missing SurroundingText class $pgoDesc")
        val pgoOf = pgoDef.methods.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;", "I") &&
                m.returnType == pgoDesc
        }?.name ?: throw PatchException("Missing $pgoDesc.of(CharSequence, int)")

        val listClassDef = context.classDefByOrNull(immutableListDescriptor)
            ?: throw PatchException("Missing ImmutableList $immutableListDescriptor")
        val listCopyMethod = listClassDef.methods.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/util/Collection;") &&
                m.returnType == immutableListDescriptor
        }?.name ?: throw PatchException("Missing $immutableListDescriptor.copyOf(Collection)")

        // 4. ListenableFuture immediateFuture (xku.ai)
        val supplierUserMethod = inyCls.methods.firstOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType.startsWith("L") &&
                m.implementation?.instructions?.any { insn ->
                    val ref = insn.ref<MethodReference>() ?: return@any false
                    (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ref.parameterTypes.size >= 4 &&
                        ref.parameterTypes[0].toString() == m.returnType &&
                        ref.parameterTypes[1].toString() == "J" &&
                        ref.parameterTypes[2].toString() == "Ljava/util/concurrent/TimeUnit;"
                } == true
        } ?: throw PatchException("Could not locate ListenableFuture helper caller on NetworkSpeechRecognizer")
        val ycbDesc = supplierUserMethod.returnType
        val timeoutCallClass = supplierUserMethod.implementation!!.instructions.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                return@firstNotNullOfOrNull null
            }
            val ref = insn.ref<MethodReference>() ?: return@firstNotNullOfOrNull null
            if (ref.parameterTypes.size >= 4 &&
                ref.parameterTypes[0].toString() == ycbDesc &&
                ref.parameterTypes[1].toString() == "J" &&
                ref.parameterTypes[2].toString() == "Ljava/util/concurrent/TimeUnit;"
            ) {
                ref.definingClass
            } else {
                null
            }
        } ?: throw PatchException("Could not resolve Futures class from ${inyCls.type}.${supplierUserMethod.name}")
        val xkuDef = context.classDefByOrNull(timeoutCallClass)
            ?: throw PatchException("Missing Futures class $timeoutCallClass")
        val immediateMethod = xkuDef.methods.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Object;") &&
                m.returnType == ycbDesc
        }?.name ?: throw PatchException("Could not resolve $timeoutCallClass.immediateFuture(Object)")

        // 5. SpeechRecognizerListener (kuq) implementing ino
        var kuqCls: ClassDef? = null
        context.classDefForEach { cls ->
            if (kuqCls != null) return@classDefForEach
            if (cls.interfaces.contains(inoDesc) &&
                cls.containsString("com/google/android/apps/inputmethod/libs/voiceime/news3/SpeechRecognizerListener")
            ) {
                kuqCls = cls
            }
        }
        val listenerImpl = kuqCls
            ?: throw PatchException("Could not locate SpeechRecognizerListener implementing $inoDesc")

        val onResultsName = listenerImpl.methods.firstOrNull { m ->
            m.parameterTypes.map { it.toString() } == listOf(immutableListDescriptor) &&
                m.containsString("onResult [news3]")
        }?.name ?: throw PatchException("Missing onResults on ${listenerImpl.type}")
        val onPartialsName = listenerImpl.methods.firstOrNull { m ->
            m.parameterTypes.map { it.toString() } == listOf(immutableListDescriptor) &&
                m.containsString("onPartialResults [news3]")
        }?.name ?: throw PatchException("Missing onPartialResults on ${listenerImpl.type}")
        val onErrorName = listenerImpl.methods.firstOrNull { m ->
            m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Throwable;")
        }?.name ?: throw PatchException("Missing onError on ${listenerImpl.type}")
        val onFinishedName = listenerImpl.methods.firstOrNull { m ->
            m.parameterTypes.isEmpty() && m.containsString("onRecognitionFinished [news3]")
        }?.name ?: throw PatchException("Missing onRecognitionFinished on ${listenerImpl.type}")
        val onTerminatedName = listenerImpl.methods.firstOrNull { m ->
            m.parameterTypes.isEmpty() && m.containsString("onRecognitionTerminated [newS3]")
        }?.name ?: throw PatchException("Missing onRecognitionTerminated on ${listenerImpl.type}")

        // 6. abib (Span), abia (VoiceAction), abiz (EditedSurroundingText)
        var onVoiceTextMethod: Method? = null
        context.classDefForEach { cls ->
            if (onVoiceTextMethod != null) return@classDefForEach
            val found = cls.methods.firstOrNull { m ->
                m.containsString("Expected exactly 1 finalized span, but found %d spans.")
            }
            if (found != null) {
                onVoiceTextMethod = found
            }
        }
        val voiceTextImpl = onVoiceTextMethod?.implementation?.instructions?.toList()
            ?: throw PatchException("Could not locate AgenticDictation onVoiceText method")

        val spanDesc = voiceTextImpl.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.IGET_BOOLEAN && insn.opcode != Opcode.IGET_OBJECT) {
                return@firstNotNullOfOrNull null
            }
            val ref = insn.ref<FieldReference>() ?: return@firstNotNullOfOrNull null
            if (ref.definingClass.startsWith("Ljava/")) return@firstNotNullOfOrNull null
            val candidate = context.classDefByOrNull(ref.definingClass) ?: return@firstNotNullOfOrNull null
            if (candidate.instanceFields.count { it.type == STRING_TYPE } >= 2 &&
                candidate.instanceFields.count { it.type == "Z" } >= 3 &&
                candidate.containsString("af;u;i;e;j;g;k") ||
                // Proto schema has 2 Strings + 3 booleans + double + list + VoiceAction
                (candidate.instanceFields.count { it.type == "D" } == 1 &&
                    candidate.instanceFields.count { it.type == STRING_TYPE } == 2 &&
                    candidate.instanceFields.count { it.type == "Z" } == 3)
            ) {
                ref.definingClass
            } else {
                null
            }
        } ?: throw PatchException("Could not resolve FinalizedSpan (abib) class")

        val isFinalField = voiceTextImpl.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.IGET_BOOLEAN) return@firstNotNullOfOrNull null
            val ref = insn.ref<FieldReference>() ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == spanDesc) ref.name else null
        } ?: throw PatchException("Could not resolve isFinal field on $spanDesc")

        val spanTextField = voiceTextImpl.firstNotNullOfOrNull { insn ->
            if (insn.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
            val ref = insn.ref<FieldReference>() ?: return@firstNotNullOfOrNull null
            if (ref.definingClass == spanDesc && ref.type == STRING_TYPE) ref.name else null
        } ?: throw PatchException("Could not resolve text field on $spanDesc")

        var voiceActionDesc: String? = null
        var spanVoiceActionField: String? = null
        var voiceActionIntentField: String? = null
        for (insn in voiceTextImpl) {
            if (insn.opcode == Opcode.IGET_OBJECT) {
                val ref = insn.ref<FieldReference>() ?: continue
                if (ref.definingClass == spanDesc &&
                    ref.type.startsWith("L") &&
                    ref.type != STRING_TYPE
                ) {
                    val fDef = context.classDefByOrNull(ref.type) ?: continue
                    // VoiceAction (abia) has 1 String field (full transcript), int intent, and EditedText field
                    val strCount = fDef.instanceFields.count { it.type == STRING_TYPE }
                    val intCount = fDef.instanceFields.count { it.type == "I" }
                    val objFields = fDef.instanceFields.filter {
                        it.type.startsWith("L") && it.type != STRING_TYPE
                    }
                    if (strCount == 1 && intCount == 2 && objFields.size == 1) {
                        spanVoiceActionField = ref.name
                        voiceActionDesc = ref.type
                        break
                    }
                }
            }
        }
        val resolvedActionDesc = voiceActionDesc
            ?: throw PatchException("Could not resolve VoiceAction (abia) field on $spanDesc")
        val actionDef = context.classDefByOrNull(resolvedActionDesc)!!

        // In fiu.j, the intent int field (not bitmask) is passed before "Voice action: user_intent=%s"
        for (insn in voiceTextImpl) {
            if (insn.opcode == Opcode.IGET) {
                val ref = insn.ref<FieldReference>() ?: continue
                if (ref.definingClass == resolvedActionDesc && ref.type == "I") {
                    voiceActionIntentField = ref.name
                    break
                }
            }
        }
        val resolvedIntentField = voiceActionIntentField
            ?: actionDef.instanceFields.last { it.type == "I" }.name

        val editedTextField = actionDef.instanceFields.first {
            it.type.startsWith("L") && it.type != STRING_TYPE
        }
        val editedDesc = editedTextField.type
        val editedDef = context.classDefByOrNull(editedDesc)
            ?: throw PatchException("Missing EditedText class $editedDesc")
        val editedStrFields = editedDef.instanceFields.filter { it.type == STRING_TYPE }
        if (editedStrFields.size < 3) {
            throw PatchException("Expected >=3 String fields on $editedDesc, found ${editedStrFields.size}")
        }

        return RamblerS3Targets(
            networkRecognizerClass = descriptorToJavaName(inyCls.type),
            startListeningMethod = startListening.name,
            cancelMethod = cancelMethod.name,
            recognitionParamsClass = descriptorToJavaName(iomDesc),
            headerProducerIntf = descriptorToJavaName(ioeDesc),
            headerMutatorClass = descriptorToJavaName(kupDesc),
            callbackInterface = descriptorToJavaName(inoDesc),
            audioDumperClass = descriptorToJavaName(tliDesc),
            audioHelperClass = descriptorToJavaName(kppDesc),
            sessionParamsClass = descriptorToJavaName(resolvedKttDesc),
            fallbackReasonEnum = descriptorToJavaName(ktsDesc),
            languageTagClass = descriptorToJavaName(skwDesc),
            languageTagFromLocaleMethod = skwFromLocale,
            surroundingTextClass = descriptorToJavaName(pgoDesc),
            surroundingTextOfMethod = pgoOf,
            immutableListCopyMethod = listCopyMethod,
            futuresClass = descriptorToJavaName(timeoutCallClass),
            futuresImmediateMethod = immediateMethod,
            onResultsMethod = onResultsName,
            onPartialsMethod = onPartialsName,
            onErrorMethod = onErrorName,
            onFinishedMethod = onFinishedName,
            onTerminatedMethod = onTerminatedName,
            spanClass = descriptorToJavaName(spanDesc),
            spanTextField = spanTextField,
            spanIsFinalField = isFinalField,
            spanVoiceActionField = spanVoiceActionField!!,
            voiceActionClass = descriptorToJavaName(resolvedActionDesc),
            voiceActionIntentField = resolvedIntentField,
            voiceActionEditedTextField = editedTextField.name,
            editedTextClass = descriptorToJavaName(editedDesc),
            editedTextBeforeField = editedStrFields[0].name,
            editedTextTargetField = editedStrFields[1].name,
            editedTextAfterField = editedStrFields[2].name,
        )
    }

    private fun findRequireNonNullBefore(
        insns: List<Instruction>,
        iputIdx: Int,
        targetReg: Int,
    ): Int? {
        for (idx in (iputIdx - 1) downTo maxOf(0, iputIdx - 10)) {
            val insn = insns[idx]
            if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) {
                continue
            }
            val ref = insn.ref<MethodReference>() ?: continue
            if (ref.name == "requireNonNull") {
                val argReg = (insn as? OneRegisterInstruction)?.registerA
                    ?: (insn as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction)?.registerC
                if (argReg == targetReg) {
                    return idx
                }
            }
        }
        return null
    }

    internal fun descriptorToJavaName(descriptor: String): String {
        require(descriptor.startsWith("L") && descriptor.endsWith(";")) {
            "Expected class descriptor, got $descriptor"
        }
        return descriptor.substring(1, descriptor.length - 1).replace('/', '.')
    }

    private fun BytecodePatchContext.classDefByOrNull(type: String): ClassDef? =
        runCatching { classDefBy(type) }.getOrNull()

    private fun ClassDef.containsString(needle: String): Boolean =
        methods.any { it.containsString(needle) }

    private fun Method.containsString(needle: String): Boolean =
        implementation?.instructions?.any {
            (it.ref<StringReference>())?.string == needle
        } == true

    private fun Method.hasWideLiteral(value: Long): Boolean =
        implementation?.instructions?.any { it.wideLiteralValue() == value } == true

    private fun Instruction.wideLiteralValue(): Long? = when (opcode) {
        Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE ->
            (this as? WideLiteralInstruction)?.wideLiteral
        else -> null
    }

    private inline fun <reified T> Instruction.ref(): T? =
        (this as? ReferenceInstruction)?.reference as? T
}
