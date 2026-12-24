package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal object ChromeTabbedOnConfigChangedFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/ChromeTabbedActivity;",
    returnType = "V",
    parameters = listOf("Landroid/content/res/Configuration;"),
    strings = listOf("ChromeTabbedActivity.performOnConfigurationChanged"),
)

internal object BarePlayerBridgeOnResultFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/bare/player/BarePlayerBridge;",
    name = "onResult",
    returnType = "V",
    parameters = listOf("Lorg/chromium/base/Callback;", "Ljava/lang/String;"),
)

internal object AutoFsControllerResolveFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("D", "D", "D", "I"),
    strings = listOf(
        "const v=bp.v;if(!v)return null;const st=v.style;st.setProperty('transition','scale %dms ease-out, translate %dms ease-out','important');if(%f<=1.001&&Math.abs(%f)<0.5&&Math.abs(%f)<0.5){st.setProperty('scale','1','important');bp.move(st,0,0,1);}else{st.setProperty('scale','%f','important');bp.move(st,%f,%f,%f);}return true;",
    ),
)

internal object AutoFsPlayerViewResolveFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("D"),
    strings = listOf("%d:%02d:%02d", "%d:%02d"),
)

private fun hasExactParams(method: Method, vararg expected: String): Boolean {
    if (method.parameterTypes.size != expected.size) return false
    for (i in expected.indices) {
        if (method.parameterTypes[i].toString() != expected[i]) return false
    }
    return true
}

@Suppress("unused")
val autoFullscreenLandscapePatch = bytecodePatch(
    name = "Auto fullscreen on landscape",
    description = "Automatically enters fullscreen when rotating to landscape while a video is playing and keeps fullscreen across rotations.",
    default = false,
) {
    execute {
        val activityClass = ChromeTabbedOnConfigChangedFingerprint.classDef
        val bridgeClass = BarePlayerBridgeOnResultFingerprint.classDef
        val bridgeType = bridgeClass.type

        val bridgeEvalAllMethod = bridgeClass.methods.firstOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
                method.returnType == "V" &&
                hasExactParams(
                    method,
                    "Lorg/chromium/content_public/browser/WebContents;",
                    "Ljava/lang/String;",
                    "Lorg/chromium/base/Callback;",
                )
        } ?: error("AutoFs: nie znaleziono bridgeEvalAllMethod w $bridgeType")

        val bridgeEvalFrameMethod = bridgeClass.methods.firstOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
                method.returnType == "V" &&
                hasExactParams(
                    method,
                    "Lorg/chromium/content_public/browser/WebContents;",
                    "I",
                    "Ljava/lang/String;",
                    "Z",
                    "Lorg/chromium/base/Callback;",
                )
        } ?: error("AutoFs: nie znaleziono bridgeEvalFrameMethod w $bridgeType")

        val controllerClass = AutoFsControllerResolveFingerprint.classDef
        val controllerType = controllerClass.type
        val transformMethod = AutoFsControllerResolveFingerprint.method
        val playerViewType = AutoFsPlayerViewResolveFingerprint.classDef.type

        val controllerMapField = controllerClass.fields.firstOrNull { field ->
            (field.accessFlags and AccessFlags.STATIC.value) != 0 &&
                field.type == "Ljava/util/WeakHashMap;"
        } ?: error("AutoFs: nie znaleziono mapy instancji WeakHashMap w $controllerType")

        val overlayField = controllerClass.fields.firstOrNull { field ->
            (field.accessFlags and AccessFlags.STATIC.value) == 0 &&
                field.type == playerViewType
        } ?: error("AutoFs: nie znaleziono pola nakładki $playerViewType w $controllerType")

        val webContentsField = controllerClass.fields.firstOrNull { field ->
            (field.accessFlags and AccessFlags.STATIC.value) == 0 &&
                field.type == "Lorg/chromium/content_public/browser/WebContents;"
        } ?: error("AutoFs: nie znaleziono pola WebContents w $controllerType")

        val probeMethod = controllerClass.methods.firstOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
                hasExactParams(method, "Ljava/lang/String;", "Z") &&
                method.returnType.startsWith("L") &&
                method.returnType != "Ljava/lang/String;"
        } ?: error("AutoFs: nie znaleziono probeMethod (String,Z) w $controllerType")
        val probeResultType = probeMethod.returnType

        var probeIntFieldName = "a"
        var probeJsonFieldName = "b"
        for (method in controllerClass.methods) {
            val insns = method.implementation?.instructions ?: continue
            for (insn in insns) {
                if (insn.opcode == Opcode.IGET || insn.opcode == Opcode.IGET_OBJECT) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (ref.definingClass == probeResultType) {
                        if (ref.type == "I") probeIntFieldName = ref.name
                        if (ref.type == "Lorg/json/JSONObject;") probeJsonFieldName = ref.name
                    }
                }
            }
        }

        var wrapJsRef: MethodReference? = null
        var frameIdFieldName: String? = null
        var noopCallbackCtor: MethodReference? = null
        for (insn in transformMethod.instructions) {
            when (insn.opcode) {
                Opcode.INVOKE_STATIC -> {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.returnType == "Ljava/lang/String;" &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                        !ref.definingClass.startsWith("Ljava/") &&
                        !ref.definingClass.startsWith("Landroid/")
                    ) {
                        wrapJsRef = ref
                    }
                }
                Opcode.IGET -> {
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (ref.definingClass == controllerType && ref.type == "I") {
                        frameIdFieldName = ref.name
                    }
                }
                Opcode.INVOKE_DIRECT -> {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val paramCount = ref.parameterTypes.size
                    val singleParam = if (paramCount == 1) ref.parameterTypes[0].toString() else ""
                    if (ref.name == "<init>" &&
                        !ref.definingClass.startsWith("Ljava/") &&
                        !ref.definingClass.startsWith("Landroid/") &&
                        (paramCount == 0 || singleParam == "B" || singleParam == "I")
                    ) {
                        noopCallbackCtor = ref
                    }
                }
                else -> Unit
            }
        }

        val resolvedWrapJsRef = wrapJsRef
            ?: error("AutoFs: nie znaleziono wrapJsRef w $controllerType->${transformMethod.name}")
        val scriptsType = resolvedWrapJsRef.definingClass
        val resolvedFrameId = frameIdFieldName
            ?: controllerClass.fields.firstOrNull {
                (it.accessFlags and AccessFlags.STATIC.value) == 0 && it.type == "I"
            }?.name
            ?: error("AutoFs: nie znaleziono pola frameId (I) w $controllerType")
        val resolvedCallbackCtor = noopCallbackCtor
            ?: error("AutoFs: nie znaleziono noopCallbackCtor w $controllerType->${transformMethod.name}")

        val closeOverlayMethod = controllerClass.methods.firstOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == "Landroid/os/Handler;" &&
                                ref.name == "removeCallbacksAndMessages"
                        } == true
                } == true
        } ?: error("AutoFs: nie znaleziono closeOverlayMethod (k) w $controllerType")

        val userExitMethod = controllerClass.methods.firstOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.let { insns ->
                    val callsIsDestroyed = insns.any { insn ->
                        (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                ref.definingClass == "Lorg/chromium/content_public/browser/WebContents;" &&
                                    ref.name == "isDestroyed"
                            } == true
                    }
                    val callsBridge = insns.any { insn ->
                        (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == bridgeType
                    }
                    callsIsDestroyed && !callsBridge
                } == true
        } ?: error("AutoFs: nie znaleziono userExitMethod (c) w $controllerType")

        val enterFsMethod = controllerClass.methods.firstOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                method.returnType == "V" &&
                hasExactParams(
                    method,
                    "Lorg/chromium/chrome/browser/tab/Tab;",
                    "Lorg/chromium/chrome/browser/fullscreen/FullscreenOptions;",
                )
        } ?: error("AutoFs: nie znaleziono enterFsMethod (e) w $controllerType")

        var runnableCtor: MethodReference? = null
        for (insn in enterFsMethod.instructions) {
            if (insn.opcode == Opcode.INVOKE_DIRECT) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.name == "<init>" &&
                    ref.parameterTypes.size == 1 &&
                    (ref.parameterTypes[0].toString() == "B" || ref.parameterTypes[0].toString() == "I") &&
                    !ref.definingClass.startsWith("Ljava/") &&
                    !ref.definingClass.startsWith("Landroid/")
                ) {
                    runnableCtor = ref
                    break
                }
            }
        }
        val resolvedRunnableCtor = runnableCtor
            ?: error("AutoFs: nie znaleziono runnableCtor (q71) w $controllerType->${enterFsMethod.name}")
        val runnableType = resolvedRunnableCtor.definingClass
        val runnableCtorParam = resolvedRunnableCtor.parameterTypes[0].toString()

        val runnableFingerprint = object : Fingerprint(
            definingClass = runnableType,
            name = "run",
            returnType = "V",
            parameters = emptyList(),
        ) {}
        val runnableClass = runnableFingerprint.classDef
        val runnableRunMethod = runnableFingerprint.method
        val runnableKindField = runnableClass.fields.firstOrNull { field ->
            (field.accessFlags and AccessFlags.STATIC.value) == 0 &&
                field.type == runnableCtorParam
        } ?: error("AutoFs: nie znaleziono pola selektora ($runnableCtorParam) w $runnableType")

        val noopCallbackType = resolvedCallbackCtor.definingClass
        val noopParamType = if (resolvedCallbackCtor.parameterTypes.size == 1) {
            resolvedCallbackCtor.parameterTypes[0].toString()
        } else {
            null
        }

        val createCallbackV4 = if (noopParamType != null) {
            """
                new-instance v4, $noopCallbackType
                const/4 v5, 0x0
                invoke-direct { v4, v5 }, $noopCallbackType-><init>($noopParamType)V
            """.trimIndent()
        } else {
            """
                new-instance v4, $noopCallbackType
                invoke-direct { v4 }, $noopCallbackType-><init>()V
            """.trimIndent()
        }

        val createCallbackV2 = if (noopParamType != null) {
            """
                new-instance v2, $noopCallbackType
                const/4 v3, 0x0
                invoke-direct { v2, v3 }, $noopCallbackType-><init>($noopParamType)V
            """.trimIndent()
        } else {
            """
                new-instance v2, $noopCallbackType
                invoke-direct { v2 }, $noopCallbackType-><init>()V
            """.trimIndent()
        }

        val allowedTabReceivers = setOfNotNull(activityClass.type, activityClass.superclass)
        val tabGetterCounts = mutableMapOf<MethodReference, Int>()
        for (method in activityClass.methods) {
            val insns = method.implementation?.instructions ?: continue
            for (insn in insns) {
                if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass in allowedTabReceivers &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == "Lorg/chromium/chrome/browser/tab/Tab;"
                    ) {
                        tabGetterCounts[ref] = (tabGetterCounts[ref] ?: 0) + 1
                    }
                }
            }
        }
        val getActivityTabRef = tabGetterCounts.maxByOrNull { it.value }?.key
            ?: error("AutoFs: nie znaleziono getActivityTab() w ${activityClass.type}")

        val probePlayingJs = """
            const vids=bp.all(document,[]);
            let best=null,score=-1;
            for(const v of vids){
            if(v.paused||v.ended)continue;
            const r=v.getBoundingClientRect();
            const s=bp.area(v)+(r.width*r.height)*0.001+1;
            if(s>score){score=s;best=v;}
            }
            if(!best)return null;
            bp.v=best;
            const i=bp.info(best);
            i.k='video';i.playing=true;i.a=score;
            return i;
        """.lines().joinToString("") { it.trim() }

        val enterFsJs = """
            const v=bp.v;
            if(!v||!v.isConnected)return 'gone';
            if(bp.isFs(v))return 'already';
            bp.err=null;
            bp.hideControls(v);
            const fn=v.requestFullscreen||v.webkitRequestFullscreen;
            const fallback=()=>{
            try{if(typeof v.webkitEnterFullscreen==='function'){v.webkitEnterFullscreen();return;}}catch(e){}
            const c=(v.closest&&v.closest('.video-js,#movie_player,.html5-video-player,.jwplayer,.plyr'))||v.parentElement;
            if(c&&c!==v){
            const cf=c.requestFullscreen||c.webkitRequestFullscreen;
            if(cf){try{cf.call(c,{navigationUI:'hide'}).catch(()=>{});return;}catch(e){}}
            }
            try{const b=c&&c.querySelector('.vjs-fullscreen-control,.ytp-fullscreen-button');if(b)b.click();}catch(e){}
            };
            if(fn){
            try{
            const p=fn.call(v,{navigationUI:'hide'});
            if(p&&typeof p.catch==='function')p.catch(e=>{bp.err=String(e);fallback();});
            }catch(e){bp.err=String(e);fallback();}
            }else{fallback();}
            return 'requested';
        """.lines().joinToString("") { it.trim() }

        val reenterFsJs = """
            let v=bp.v;
            if(!v||!v.isConnected)v=bp.pick(document);
            if(!v||!v.isConnected){
            let best=null,score=-1;
            for(const x of bp.all(document,[])){
            const r=x.getBoundingClientRect();
            const s=bp.area(x)+(r.width*r.height)*0.001+(x.paused?0:1e9)+1;
            if(s>score){score=s;best=x;}
            }
            v=best;
            }
            if(!v||!v.isConnected)return 'gone';
            bp.v=v;
            if(bp.isFs(v))return 'already';
            bp.err=null;
            bp.hideControls(v);
            const fn=v.requestFullscreen||v.webkitRequestFullscreen;
            if(fn){
            try{
            const p=fn.call(v,{navigationUI:'hide'});
            if(p&&typeof p.catch==='function')p.catch(()=>{try{fn.call(v);}catch(_){}});
            }catch(e){try{fn.call(v);}catch(_){}}
            }
            return 'requested';
        """.lines().joinToString("") { it.trim() }

        // Pola stanu na BarePlayerBridge
        bridgeClass.fields.add(
            ImmutableField(bridgeType, "autoFsCb", "Lorg/chromium/base/Callback;", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )
        bridgeClass.fields.add(
            ImmutableField(bridgeType, "autoFsWc", "Lorg/chromium/content_public/browser/WebContents;", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )
        bridgeClass.fields.add(
            ImmutableField(bridgeType, "lastOrientation", "I", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )
        bridgeClass.fields.add(
            ImmutableField(bridgeType, "fsGuardUntilMs", "J", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )
        bridgeClass.fields.add(
            ImmutableField(bridgeType, "fsGuardReenterCount", "I", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )
        bridgeClass.fields.add(
            ImmutableField(bridgeType, "fsGuardUserExit", "Z", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )
        bridgeClass.fields.add(
            ImmutableField(bridgeType, "lastUnexpectedExitMs", "J", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )
        bridgeClass.fields.add(
            ImmutableField(bridgeType, "lastUnexpectedExitWc", "Lorg/chromium/content_public/browser/WebContents;", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )
        bridgeClass.fields.add(
            ImmutableField(bridgeType, "lastUnexpectedExitFrameId", "I", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )
        bridgeClass.fields.add(
            ImmutableField(bridgeType, "reenterWc", "Lorg/chromium/content_public/browser/WebContents;", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )
        bridgeClass.fields.add(
            ImmutableField(bridgeType, "reenterFrameId", "I", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null).toMutable(),
        )

        val armFsGuardMethod = ImmutableMethod(
            bridgeType,
            "armFsGuard",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(6, emptyList(), null, null),
        ).toMutable()

        armFsGuardMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                sput-boolean v0, $bridgeType->fsGuardUserExit:Z
                sput v0, $bridgeType->fsGuardReenterCount:I
                invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
                move-result-wide v0
                const-wide/16 v2, 0x5dc
                add-long/2addr v0, v2
                sput-wide v0, $bridgeType->fsGuardUntilMs:J
                return-void
            """.trimIndent(),
        )

        val isPlayerActiveMethod = ImmutableMethod(
            bridgeType,
            "isPlayerActive",
            listOf(ImmutableMethodParameter("Landroid/app/Activity;", null, "activity")),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(6, emptyList(), null, null),
        ).toMutable()

        isPlayerActiveMethod.addInstructions(
            0,
            """
                if-eqz p0, :not_active
                sget-object v0, $controllerType->${controllerMapField.name}:Ljava/util/WeakHashMap;
                if-eqz v0, :not_active
                invoke-virtual { v0, p0 }, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $controllerType
                if-eqz v0, :not_active
                iget-object v1, v0, $controllerType->${overlayField.name}:$playerViewType
                if-eqz v1, :not_active
                const/4 v0, 0x1
                return v0
                :not_active
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        val scheduleReenterFsMethod = ImmutableMethod(
            bridgeType,
            "scheduleReenterFs",
            listOf(
                ImmutableMethodParameter("Lorg/chromium/content_public/browser/WebContents;", null, "wc"),
                ImmutableMethodParameter("I", null, "frameId"),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(8, emptyList(), null, null),
        ).toMutable()

        scheduleReenterFsMethod.addInstructions(
            0,
            """
                if-eqz p0, :end_sched
                invoke-interface { p0 }, Lorg/chromium/content_public/browser/WebContents;->isDestroyed()Z
                move-result v0
                if-nez v0, :end_sched
                sput-object p0, $bridgeType->reenterWc:Lorg/chromium/content_public/browser/WebContents;
                sput p1, $bridgeType->reenterFrameId:I
                new-instance v0, Landroid/os/Handler;
                invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
                move-result-object v1
                invoke-direct { v0, v1 }, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V
                new-instance v1, $runnableType
                const/16 v2, 0x63
                invoke-direct { v1, v2 }, $runnableType-><init>($runnableCtorParam)V
                const-wide/16 v2, 0x78
                invoke-virtual { v0, v1, v2, v3 }, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
                :end_sched
                return-void
            """.trimIndent(),
        )

        val onControllerEnteringMethod = ImmutableMethod(
            bridgeType,
            "onControllerEntering",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        onControllerEnteringMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                sput-boolean v0, $bridgeType->fsGuardUserExit:Z
                const-wide/16 v0, 0x0
                sput-wide v0, $bridgeType->lastUnexpectedExitMs:J
                const/4 v0, 0x0
                sput-object v0, $bridgeType->lastUnexpectedExitWc:Lorg/chromium/content_public/browser/WebContents;
                return-void
            """.trimIndent(),
        )

        val onUserExitFsMethod = ImmutableMethod(
            bridgeType,
            "onUserExitFs",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        onUserExitFsMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                sput-boolean v0, $bridgeType->fsGuardUserExit:Z
                const-wide/16 v0, 0x0
                sput-wide v0, $bridgeType->fsGuardUntilMs:J
                sput-wide v0, $bridgeType->lastUnexpectedExitMs:J
                const/4 v0, 0x0
                sput-object v0, $bridgeType->lastUnexpectedExitWc:Lorg/chromium/content_public/browser/WebContents;
                sput-object v0, $bridgeType->reenterWc:Lorg/chromium/content_public/browser/WebContents;
                return-void
            """.trimIndent(),
        )

        val onControllerClosingMethod = ImmutableMethod(
            bridgeType,
            "onControllerClosing",
            listOf(ImmutableMethodParameter(controllerType, null, "ctrl")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(8, emptyList(), null, null),
        ).toMutable()

        onControllerClosingMethod.addInstructions(
            0,
            """
                if-eqz p0, :end_close
                iget-object v0, p0, $controllerType->${overlayField.name}:$playerViewType
                if-eqz v0, :end_close
                sget-boolean v0, $bridgeType->fsGuardUserExit:Z
                if-nez v0, :end_close
                iget-object v5, p0, $controllerType->${webContentsField.name}:Lorg/chromium/content_public/browser/WebContents;
                if-eqz v5, :end_close
                invoke-interface { v5 }, Lorg/chromium/content_public/browser/WebContents;->isDestroyed()Z
                move-result v0
                if-nez v0, :end_close
                iget v6, p0, $controllerType->$resolvedFrameId:I
                invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
                move-result-wide v2
                sget-wide v0, $bridgeType->fsGuardUntilMs:J
                cmp-long v4, v2, v0
                if-gez v4, :record_unexpected
                sget v0, $bridgeType->fsGuardReenterCount:I
                const/4 v1, 0x2
                if-ge v0, v1, :end_close
                add-int/lit8 v0, v0, 0x1
                sput v0, $bridgeType->fsGuardReenterCount:I
                invoke-static { v5, v6 }, $bridgeType->scheduleReenterFs(Lorg/chromium/content_public/browser/WebContents;I)V
                return-void
                :record_unexpected
                sput-wide v2, $bridgeType->lastUnexpectedExitMs:J
                sput-object v5, $bridgeType->lastUnexpectedExitWc:Lorg/chromium/content_public/browser/WebContents;
                sput v6, $bridgeType->lastUnexpectedExitFrameId:I
                :end_close
                return-void
            """.trimIndent(),
        )

        val onOrientationChangedMethod = ImmutableMethod(
            bridgeType,
            "onOrientationChanged",
            listOf(
                ImmutableMethodParameter("Landroid/app/Activity;", null, "activity"),
                ImmutableMethodParameter("I", null, "orientation"),
            ),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(9, emptyList(), null, null),
        ).toMutable()

        onOrientationChangedMethod.addInstructions(
            0,
            """
                sget v0, $bridgeType->lastOrientation:I
                if-ne v0, p1, :orient_changed
                const/4 v0, 0x1
                return v0
                :orient_changed
                sput p1, $bridgeType->lastOrientation:I
                invoke-static { p0 }, $bridgeType->isPlayerActive(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :check_case_b
                invoke-static {}, $bridgeType->armFsGuard()V
                const/4 v0, 0x1
                return v0
                :check_case_b
                sget-boolean v0, $bridgeType->fsGuardUserExit:Z
                if-nez v0, :check_landscape
                sget-wide v0, $bridgeType->lastUnexpectedExitMs:J
                const-wide/16 v2, 0x0
                cmp-long v4, v0, v2
                if-lez v4, :check_landscape
                invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
                move-result-wide v2
                sub-long/2addr v2, v0
                const-wide/16 v0, 0x5dc
                cmp-long v4, v2, v0
                if-gez v4, :check_landscape
                sget-object v5, $bridgeType->lastUnexpectedExitWc:Lorg/chromium/content_public/browser/WebContents;
                if-eqz v5, :check_landscape
                const-wide/16 v0, 0x0
                sput-wide v0, $bridgeType->lastUnexpectedExitMs:J
                const/4 v0, 0x0
                sput-object v0, $bridgeType->lastUnexpectedExitWc:Lorg/chromium/content_public/browser/WebContents;
                invoke-static {}, $bridgeType->armFsGuard()V
                const/4 v0, 0x1
                sput v0, $bridgeType->fsGuardReenterCount:I
                sget v6, $bridgeType->lastUnexpectedExitFrameId:I
                invoke-static { v5, v6 }, $bridgeType->scheduleReenterFs(Lorg/chromium/content_public/browser/WebContents;I)V
                const/4 v0, 0x1
                return v0
                :check_landscape
                const/4 v0, 0x2
                if-ne p1, v0, :skip_probe
                const/4 v0, 0x0
                return v0
                :skip_probe
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        val runReenterFsMethod = ImmutableMethod(
            bridgeType,
            "runReenterFs",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(7, emptyList(), null, null),
        ).toMutable()

        runReenterFsMethod.addInstructions(
            0,
            """
                sget-boolean v0, $bridgeType->fsGuardUserExit:Z
                if-nez v0, :end_reenter
                sget-object v0, $bridgeType->reenterWc:Lorg/chromium/content_public/browser/WebContents;
                const/4 v1, 0x0
                sput-object v1, $bridgeType->reenterWc:Lorg/chromium/content_public/browser/WebContents;
                if-eqz v0, :end_reenter
                invoke-interface { v0 }, Lorg/chromium/content_public/browser/WebContents;->isDestroyed()Z
                move-result v1
                if-nez v1, :end_reenter
                sget v1, $bridgeType->reenterFrameId:I
                const-string v2, "$reenterFsJs"
                invoke-static { v2 }, $scriptsType->${resolvedWrapJsRef.name}(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x1
                $createCallbackV4
                invoke-static { v0, v1, v2, v3, v4 }, $bridgeType->${bridgeEvalFrameMethod.name}(Lorg/chromium/content_public/browser/WebContents;ILjava/lang/String;ZLorg/chromium/base/Callback;)V
                :end_reenter
                return-void
            """.trimIndent(),
        )

        val callbackHelperMethod = ImmutableMethod(
            bridgeType,
            "onAutoFsResult",
            listOf(
                ImmutableMethodParameter("Lorg/chromium/base/Callback;", null, "cb"),
                ImmutableMethodParameter("Ljava/lang/String;", null, "res"),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(8, emptyList(), null, null),
        ).toMutable()

        callbackHelperMethod.addInstructions(
            0,
            """
                sget-object v0, $bridgeType->autoFsCb:Lorg/chromium/base/Callback;
                if-eqz v0, :end_cb
                if-ne p0, v0, :end_cb
                const/4 v1, 0x0
                sput-object v1, $bridgeType->autoFsCb:Lorg/chromium/base/Callback;
                sget-object v0, $bridgeType->autoFsWc:Lorg/chromium/content_public/browser/WebContents;
                sput-object v1, $bridgeType->autoFsWc:Lorg/chromium/content_public/browser/WebContents;
                if-eqz v0, :end_cb
                invoke-interface { v0 }, Lorg/chromium/content_public/browser/WebContents;->isDestroyed()Z
                move-result v1
                if-nez v1, :end_cb
                if-eqz p1, :end_cb
                const/4 v1, 0x1
                invoke-static { p1, v1 }, $controllerType->${probeMethod.name}(Ljava/lang/String;Z)$probeResultType
                move-result-object v1
                if-eqz v1, :end_cb
                iget-object v2, v1, $probeResultType->$probeJsonFieldName:Lorg/json/JSONObject;
                if-eqz v2, :end_cb
                const-string v3, "playing"
                invoke-virtual { v2, v3 }, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z
                move-result v2
                if-eqz v2, :end_cb
                invoke-static {}, $bridgeType->armFsGuard()V
                iget v1, v1, $probeResultType->$probeIntFieldName:I
                const-string v2, "$enterFsJs"
                invoke-static { v2 }, $scriptsType->${resolvedWrapJsRef.name}(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x1
                $createCallbackV4
                invoke-static { v0, v1, v2, v3, v4 }, $bridgeType->${bridgeEvalFrameMethod.name}(Lorg/chromium/content_public/browser/WebContents;ILjava/lang/String;ZLorg/chromium/base/Callback;)V
                :end_cb
                return-void
            """.trimIndent(),
        )

        bridgeClass.methods.add(armFsGuardMethod)
        bridgeClass.methods.add(isPlayerActiveMethod)
        bridgeClass.methods.add(scheduleReenterFsMethod)
        bridgeClass.methods.add(onControllerEnteringMethod)
        bridgeClass.methods.add(onUserExitFsMethod)
        bridgeClass.methods.add(onControllerClosingMethod)
        bridgeClass.methods.add(onOrientationChangedMethod)
        bridgeClass.methods.add(runReenterFsMethod)
        bridgeClass.methods.add(callbackHelperMethod)

        BarePlayerBridgeOnResultFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $bridgeType->onAutoFsResult(Lorg/chromium/base/Callback;Ljava/lang/String;)V
            """.trimIndent(),
        )

        enterFsMethod.addInstructions(
            0,
            """
                invoke-static {}, $bridgeType->onControllerEntering()V
            """.trimIndent(),
        )

        userExitMethod.addInstructions(
            0,
            """
                invoke-static {}, $bridgeType->onUserExitFs()V
            """.trimIndent(),
        )

        closeOverlayMethod.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $bridgeType->onControllerClosing($controllerType)V
            """.trimIndent(),
        )

        val kindGetOpcode = if (runnableCtorParam == "B") "iget-byte" else "iget"
        runnableRunMethod.addInstructions(
            0,
            """
                $kindGetOpcode v0, p0, $runnableType->${runnableKindField.name}:$runnableCtorParam
                const/16 v1, 0x63
                if-ne v0, v1, :orig_run
                invoke-static {}, $bridgeType->runReenterFs()V
                return-void
                :orig_run
            """.trimIndent(),
        )

        val helperMethod = ImmutableMethod(
            activityClass.type,
            "autoFullscreenOnLandscape",
            listOf(ImmutableMethodParameter("Landroid/content/res/Configuration;", null, "config")),
            "V",
            AccessFlags.PRIVATE.value,
            null,
            null,
            ImmutableMethodImplementation(8, emptyList(), null, null),
        ).toMutable()

        helperMethod.addInstructions(
            0,
            """
                if-eqz p1, :end_auto_fs
                iget v0, p1, Landroid/content/res/Configuration;->orientation:I
                if-eqz v0, :end_auto_fs
                invoke-static { p0, v0 }, $bridgeType->onOrientationChanged(Landroid/app/Activity;I)Z
                move-result v0
                if-nez v0, :end_auto_fs
                invoke-virtual { p0 }, Landroid/app/Activity;->isInPictureInPictureMode()Z
                move-result v0
                if-nez v0, :end_auto_fs
                invoke-virtual { p0 }, Landroid/app/Activity;->isInMultiWindowMode()Z
                move-result v0
                if-nez v0, :end_auto_fs
                invoke-virtual { p0 }, ${getActivityTabRef.definingClass}->${getActivityTabRef.name}()Lorg/chromium/chrome/browser/tab/Tab;
                move-result-object v0
                if-eqz v0, :end_auto_fs
                invoke-interface { v0 }, Lorg/chromium/chrome/browser/tab/Tab;->isDestroyed()Z
                move-result v1
                if-nez v1, :end_auto_fs
                invoke-interface { v0 }, Lorg/chromium/chrome/browser/tab/Tab;->getWebContents()Lorg/chromium/content_public/browser/WebContents;
                move-result-object v1
                if-eqz v1, :end_auto_fs
                invoke-interface { v1 }, Lorg/chromium/content_public/browser/WebContents;->isDestroyed()Z
                move-result v0
                if-nez v0, :end_auto_fs
                $createCallbackV2
                sput-object v2, $bridgeType->autoFsCb:Lorg/chromium/base/Callback;
                sput-object v1, $bridgeType->autoFsWc:Lorg/chromium/content_public/browser/WebContents;
                const-string v3, "$probePlayingJs"
                invoke-static { v3 }, $scriptsType->${resolvedWrapJsRef.name}(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v3
                invoke-static { v1, v3, v2 }, $bridgeType->${bridgeEvalAllMethod.name}(Lorg/chromium/content_public/browser/WebContents;Ljava/lang/String;Lorg/chromium/base/Callback;)V
                :end_auto_fs
                return-void
            """.trimIndent(),
        )

        activityClass.methods.add(helperMethod)

        ChromeTabbedOnConfigChangedFingerprint.method.addInstructions(
            0,
            """
                invoke-direct/range { p0 .. p1 }, ${activityClass.type}->autoFullscreenOnLandscape(Landroid/content/res/Configuration;)V
            """.trimIndent(),
        )
    }
}
