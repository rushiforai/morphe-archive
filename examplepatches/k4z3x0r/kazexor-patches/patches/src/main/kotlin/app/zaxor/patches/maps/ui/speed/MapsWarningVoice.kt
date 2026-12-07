package app.zaxor.patches.maps.ui.speed

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload
import java.security.MessageDigest
import app.zaxor.patches.maps.car.validateMapsGuidanceComponent

private const val COORDINATOR="Lorg/ungoogled/ui/MapsGuidanceCoordinator;"
internal data class MapsVoiceContract(val registers:Int,val count:Int,val flags:Int,val hash:String)
/**
 * 26.44 pins only the 6 methods the binder actually rewrites (matching mapsVoiceContracts2647),
 * so unrelated Vibrator/helper classes touched by other patches (e.g. DisableHapticsPatch on Lbnaq)
 * do not cause false-positive order-dependent failures.
 */
internal val mapsVoiceContracts=mapOf(
    "Lbmyo;->b(Ljava/lang/Object;)V" to MapsVoiceContract(19, 526, 4113, "04302b3ab2fb565c42a5046ce07af2dc6c7a4cc42a607c52f793a50bad706718"),
    "Lbmyh;->g(Lbnbc;I)Z" to MapsVoiceContract(7, 66, 17, "b4a62b52cf33e5c34b5691270852bacac5cc33e15d50d0f6d53d51f84fc06068"),
    "Lbmzz;->a(Lbnau;)V" to MapsVoiceContract(4, 35, 17, "423721b487ed75e3d94f085edf5fc968246cc71a9a5e713b1c521bf1e9e2a601"),
    "Lbmon;-><init>(Lbmnv;Lbmoa;Landroid/content/Context;Lbnkt;Lcqvj;Lcqvj;Ljava/util/concurrent/Executor;Lazqf;Lawxs;Lbmkk;)V" to MapsVoiceContract(14, 41, 65537, "6323aafae395825a01d23eb2543fc3e3dfea21cd09db169a01d7a9596df4b1ed"),
    "Lbmon;->u(Lycx;)V" to MapsVoiceContract(6, 44, 17, "7b8f49115e961a51f5179f2ba8d1d852fd75b0e252fa82ed035122ec8f327369"),
    "Lbmon;->v()V" to MapsVoiceContract(2, 10, 17, "d02d46d4105767f96dbdb132bfc6c11f7c7abe340fc027c389d022a38e7072e5"),
)

/**
 * 26.47 pins only the methods the binder actually rewrites: the dispatch, the audio-focus request,
 * the terminal listener, and the route preview's constructor, resume and reset. Every other 26.44 row
 * was an integrity pin on a class no hook touches, and those classes were renamed without any
 * structural relationship worth pinning. Values generated with the offline `VoiceHash` inspector.
 */
internal val mapsVoiceContracts2647=mapOf(
    "Lbmcw;->b(Ljava/lang/Object;)V" to MapsVoiceContract(19, 572, 4113, "09ba86d69e2d5e8e74ae658eec03f784a67e88805e41ef3209cd4550cb39cfe6"),
    "Lbnfz;->g(Lbnit;I)Z" to MapsVoiceContract(7, 66, 17, "89568148f4c274a04d3624d31ffe7d20c00d0473bb4eb3959b486407645a8123"),
    "Lbnhq;->a(Lbnil;)V" to MapsVoiceContract(4, 35, 17, "2d91231720aff588751b4c71b07b4056fde9750998ce53a2328bea52e66e19a0"),
    "Lbmvq;-><init>(Lbmuy;Lbmvd;Landroid/content/Context;Lbnsr;Lcrhl;Lcrhl;Ljava/util/concurrent/Executor;Lbabo;Laxju;Lbmrq;)V" to MapsVoiceContract(13, 41, 65537, "270267dfd07a2b2715bb9fd6042d14f97bb65b66544667b5afa408a11324fd6d"),
    "Lbmvq;->s(Lyga;)V" to MapsVoiceContract(6, 44, 17, "a4ccc52122f1c5438d127933fcb571f035fac9d44d1c640dece133f6429ff62f"),
    "Lbmvq;->t()V" to MapsVoiceContract(2, 10, 17, "a514128393f4d71637ed57a32981be8ba9f57b2de7b96e80ac7aec0f83fc26da"),
)

/** Same primitive JSON body representation as the independent original-DEX inspector. */
internal fun mapsVoiceFingerprint(method:Method):String {
    val body=method.implementation ?: error("Missing Maps voice body")
    val rows=mutableListOf<Any?>()
    body.instructions.forEach { i ->
        // Opcode exposes a lowercase mnemonic field also named `name`; the oracle uses Enum.name().
        val row=mutableListOf<Any?>(i.opcode.toString(),i.codeUnits)
        if(i is OneRegisterInstruction)row.add(listOf("a",i.registerA))
        if(i is TwoRegisterInstruction)row.add(listOf("b",i.registerB))
        if(i is ThreeRegisterInstruction)row.add(listOf("c",i.registerC))
        if(i is FiveRegisterInstruction)row.add(listOf("invoke",i.registerCount,i.registerC,i.registerD,i.registerE,i.registerF,i.registerG))
        if(i is RegisterRangeInstruction)row.add(listOf("range",i.startRegister,i.registerCount))
        if(i is WideLiteralInstruction)row.add(listOf("literal",i.wideLiteral))
        if(i is OffsetInstruction)row.add(listOf("offset",i.codeOffset))
        if(i is ReferenceInstruction)row.add(listOf("reference",i.reference.toString()))
        if(i is DualReferenceInstruction)row.add(listOf("reference2",i.reference2.toString()))
        if(i is SwitchPayload)i.switchElements.forEach { row.add(listOf("switch",it.key,it.offset)) }
        if(i is ArrayPayload)row.add(listOf("array",i.elementWidth,i.arrayElements))
        rows.add(row)
    }
    body.tryBlocks.forEach { b -> rows.add(listOf("try",b.startCodeAddress,b.codeUnitCount,b.exceptionHandlers.map { listOf(it.exceptionType,it.handlerCodeAddress) })) }
    fun json(value:Any?):String=when(value) {
        null -> "null"
        is String -> buildString {
            append('"');value.forEach { c -> when(c) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\b' -> append("\\b")
                '\u000c' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if(c<' ' || c=='\u2028' || c=='\u2029')append("\\u%04x".format(c.code)) else append(c)
            } };append('"')
        }
        is Iterable<*> -> value.joinToString(",","[","]") { json(it) }
        else -> value.toString()
    }
    return MessageDigest.getInstance("SHA-256").digest(json(rows).toByteArray(Charsets.UTF_8)).joinToString(""){"%02x".format(it.toInt() and 255)}
}

internal fun validateMapsWarningVoice(classes:Iterable<ClassDef>):Map<String,Method> {
    val byType=classes.associateBy { it.type }
    validateMapsGuidanceComponent { byType.getValue(it) }
    // 26.47 warning model (verified by field type on the target APK). Detect it by the shape of the
    // route preview: several 26.44 classes reuse these obfuscated names, so names alone are unsafe.
    if (byType["Lbmvq;"]?.methods?.any {
            it.name=="s" && it.parameterTypes.map(CharSequence::toString)==listOf("Lyga;") && it.returnType=="V"
        }==true) {
        listOf(
            Triple("Lngt;","hU","Lcrkc;"),
            Triple("Lbnfl;","f","Lbngz;"),
            Triple("Lbnfl;","j","Lbzyj;"),
            Triple("Lbnfl;","p","Lcrhl;"),
            Triple("Lbnfl;","q","Lcrhl;"),
            Triple("Lbnhu;","s","Ljava/util/concurrent/atomic/AtomicBoolean;"),
            Triple("Lbnhu;","w","Lbnij;"),
            Triple("Lbnhq;","a","Lbnhu;"),
            Triple("Lbmvq;","a","Lcrhl;"),
            Triple("Lbmvq;","b","Lcrhl;"),
            Triple("Lbmvq;","c","Lbmuy;"),
            Triple("Lbmvq;","d","Landroid/content/Context;"),
            Triple("Lbmvq;","e","Lbmca;"),
            Triple("Lbmvq;","o","Lyga;"),
            Triple("Lbngu;","a","Landroid/media/MediaPlayer;"),
            Triple("Lbnid;","a","Lbnil;"),
            Triple("Lbngr;","a","[Lbnil;"),
        ).forEach { (owner,name,type) ->
            check(byType.getValue(owner).fields.count { it.name==name && it.type==type }==1) { "Changed Maps warning field $owner->$name" }
        }
        listOf(Triple("Lbmca;","b","Lyfm;"),Triple("Lyfm;","k","Lbjws;")).forEach { (owner,name,type) ->
            check(byType.getValue(owner).fields.count { it.name==name && it.type==type }==1) { "Changed Maps native route geometry field $owner->$name" }
        }
        return mapsVoiceContracts2647.mapValues { (descriptor,c) ->
            val m=byType.getValue(descriptor.substringBefore("->")).methods.single { it.toString()==descriptor }
            check(m.accessFlags==c.flags && m.implementation?.registerCount==c.registers && m.implementation!!.instructions.count()==c.count && mapsVoiceFingerprint(m)==c.hash) { "Changed or already patched Maps warning voice $descriptor" }
            m
        }
    }
    listOf(
        Triple("Lnjz;","hU","Lcqya;"),
        Triple("Lbmxs;","f","Lbmzi;"),
        Triple("Lbmxs;","j","Ljava/util/concurrent/Executor;"),
        Triple("Lbmxs;","p","Lbnad;"),
        Triple("Lbmxs;","q","Lbnad;"),
        Triple("Lbnad;","s","Ljava/util/concurrent/atomic/AtomicBoolean;"),
        Triple("Lbnad;","w","Lbnas;"),
        Triple("Lbmzz;","a","Lbnad;"),
        Triple("Lbmon;","a","Lcqvj;"),
        Triple("Lbmon;","b","Lcqvj;"),
        Triple("Lbmon;","d","Landroid/content/Context;"),
        Triple("Lbmon;","c","Lbmnv;"),
        Triple("Lbmon;","e","Lblvb;"),
        Triple("Lbmon;","o","Lycx;"),
        Triple("Lbmzd;","a","Landroid/media/MediaPlayer;"),
        Triple("Lbnam;","a","Lbnau;"),
        Triple("Lbmza;","a","[Lbnau;"),
    ).forEach { (owner,name,type) ->
        check(byType.getValue(owner).fields.count { it.name==name && it.type==type }==1) { "Changed Maps warning field $owner->$name" }
    }
    listOf(Triple("Lblvb;","b","Lycj;"),Triple("Lycj;","k","Lbjpp;")).forEach { (owner,name,type) ->
        check(byType.getValue(owner).fields.count { it.name==name && it.type==type }==1) { "Changed Maps native route geometry field $owner->$name" }
    }
    return mapsVoiceContracts.mapValues { (descriptor,c) ->
        val m=byType.getValue(descriptor.substringBefore("->")).methods.single { it.toString()==descriptor }
        check(m.accessFlags==c.flags && m.implementation?.registerCount==c.registers && m.implementation!!.instructions.count()==c.count && mapsVoiceFingerprint(m)==c.hash) { "Changed or already patched Maps warning voice $descriptor" }
        m
    }
}

context(context:BytecodePatchContext)
internal fun bindMapsWarningVoice() {
    val is2647=runCatching {
        context.classDefBy("Lbmvq;").methods.any {
            it.name=="s" && it.parameterTypes.map(CharSequence::toString)==listOf("Lyga;") && it.returnType=="V"
        }
    }.getOrDefault(false)
    val bindingTypes=if(is2647) listOf(
        "Lcom/google/android/apps/gmm/base/app/GoogleMapsApplication;",
        "Lnuq;", "Lnbh;", "Lnup;", "Lnbe;", "Lnbn;", "Lcrin;", "Lngt;", "Lblxy;", "Lblxx;",
        "Lbnfl;", "Lbnhu;", "Lbnhq;", "Lbmvq;", "Lbngu;", "Lbnid;", "Lbngr;", "Lbmca;", "Lyfm;",
    ) else listOf(
        "Lcom/google/android/apps/gmm/base/app/GoogleMapsApplication;",
        "Lnsn;", "Lngb;", "Lnsm;", "Lcqwl;", "Lnjz;", "Lblrb;", "Lblra;",
        "Lbmxs;", "Lbnad;", "Lbmzz;", "Lbmon;", "Lbmzd;", "Lbnam;", "Lbmza;", "Lblvb;", "Lycj;", "Lbjpp;",
    )
    val contracts=if(is2647)mapsVoiceContracts2647 else mapsVoiceContracts
    val classes=(contracts.keys.map { it.substringBefore("->") }+bindingTypes).distinct().map { context.classDefBy(it) }
    val originals=validateMapsWarningVoice(classes)
    val methods=originals.keys.associateWith { descriptor -> context.mutableClassDefBy(descriptor.substringBefore("->")).methods.single { it.toString()==descriptor } }
    val extension=context.mutableClassDefBy(COORDINATOR)
    listOf("dispatch(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V", "terminal(Ljava/lang/Object;Ljava/lang/Object;)V", "captureRoute(Ljava/lang/Object;)V", "routeEnded(Ljava/lang/Object;)V", "hooksInstalled()Z", "requestNativeFocus(Landroid/media/AudioManager;Landroid/media/AudioFocusRequest;)I", "cancelPreparedCallback(Ljava/lang/Object;)Z").forEach { signature ->
        check(extension.methods.count { it.toString()=="$COORDINATOR->$signature" }==1) { "Missing Maps warning extension $signature" }
    }
    val replay=context.classDefBy(MAPS_NATIVE_REPLAY)
    check(replay.methods.count { it.name==MAPS_CAN_RESUME_VOICE && it.parameterTypes.isEmpty() && it.returnType=="Z" }==1 &&
        replay.methods.count { it.name==MAPS_RESUME_VOICE && it.parameterTypes.isEmpty() && it.returnType=="V" }==1) {
        "Missing Maps native voice-only recovery interface"
    }
    val routeOwner=if(is2647)"Lbmvq;" else "Lbmon;"
    bindMapsVoiceResume(context.mutableClassDefBy(routeOwner),originals.getValue(if(is2647)"Lbmvq;->s(Lyga;)V" else "Lbmon;->u(Lycx;)V"))
    bindMapsNativeVoice(methods,is2647)
    val installed=extension.methods.single { it.name=="hooksInstalled" }
    installed.replaceInstruction(0,"const/4 v0, 0x1")
}

internal fun bindMapsNativeVoice(methods:Map<String,MutableMethod>,is2647:Boolean) {
    fun pick(owner:String,name:String)=methods.values.single { it.definingClass==owner && it.name==name }
    // 26.47 renamed the whole voice engine; every hook below keeps its 26.44 role, verified by body.
    val dispatchOwner=if(is2647)"Lbmcw;" else "Lbmyo;"
    val anchorInvoke=if(is2647)"Lbnil;->d(Lbnij;)V" else "Lbnau;->d(Lbnas;)V"
    val anchorField=if(is2647)"Lbnhu;->w:Lbnij;" else "Lbnad;->w:Lbnas;"
    val anchorIndex=if(is2647)370 else 366
    val focusOwner=if(is2647)"Lbnfz;" else "Lbmyh;"
    val terminalOwner=if(is2647)"Lbnhq;" else "Lbmzz;"
    val routeOwner=if(is2647)"Lbmvq;" else "Lbmon;"
    val routeEndName=if(is2647)"t" else "v"
    val dispatch=pick(dispatchOwner,"b")
    val anchors=dispatch.instructions.withIndex().filter { (it.value as? ReferenceInstruction)?.reference?.toString()==anchorInvoke }
    check(anchors.size==1)
    val at=anchors.single().index;val call=anchors.single().value as FiveRegisterInstruction
    check(at==anchorIndex && call.registerCount==2 && call.registerC==1 && call.registerD==3)
    check((dispatch.instructions[at-1] as ReferenceInstruction).reference.toString()==anchorField)
    check((dispatch.instructions[at-1] as TwoRegisterInstruction).registerB==0)
    // Replace the existing invoke so all incoming branches run the final asynchronous fence.
    dispatch.replaceInstruction(at,"invoke-static {v0, v1, v3}, $COORDINATOR->dispatch(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V")
    dispatch.addInstructionsWithLabels(0,"""
        invoke-static/range {p0 .. p0}, $COORDINATOR->cancelPreparedCallback(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :maps_native_ready_callback
        return-void
    """,ExternalLabel("maps_native_ready_callback",dispatch.getInstruction(0)))
    val focus=pick(focusOwner,"g")
    val outlineSuffix="->m\$1(Landroid/media/AudioManager;Landroid/media/AudioFocusRequest;)I"
    val focusAt=focus.instructions.withIndex().filter { (it.value as? ReferenceInstruction)?.reference?.toString()?.endsWith(outlineSuffix)==true }.single().index
    val focusCall=focus.instructions[focusAt] as FiveRegisterInstruction
    check(focusCall.registerCount==2 && focus.instructions[focusAt].opcode==Opcode.INVOKE_STATIC)
    focus.replaceInstruction(focusAt,"invoke-static {v${focusCall.registerC}, v${focusCall.registerD}}, $COORDINATOR->requestNativeFocus(Landroid/media/AudioManager;Landroid/media/AudioFocusRequest;)I")
    pick(terminalOwner,"a").addInstruction(0,"invoke-static/range {p0 .. p1}, $COORDINATOR->terminal(Ljava/lang/Object;Ljava/lang/Object;)V")
    val route=pick(routeOwner,"<init>")
    route.instructions.withIndex().filter { it.value.opcode==Opcode.RETURN_VOID }.map { it.index }.reversed().forEach { route.addInstruction(it,"invoke-static/range {p0 .. p0}, $COORDINATOR->captureRoute(Ljava/lang/Object;)V") }
    pick(routeOwner,routeEndName).addInstruction(0,"invoke-static/range {p0 .. p0}, $COORDINATOR->routeEnded(Ljava/lang/Object;)V")
}
