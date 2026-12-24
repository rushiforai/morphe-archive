package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal object LongPressControllerResolveFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("D", "D", "D", "I"),
    strings = listOf(
        "const v=bp.v;if(!v)return null;const st=v.style;st.setProperty('transition','scale %dms ease-out, translate %dms ease-out','important');if(%f<=1.001&&Math.abs(%f)<0.5&&Math.abs(%f)<0.5){st.setProperty('scale','1','important');bp.move(st,0,0,1);}else{st.setProperty('scale','%f','important');bp.move(st,%f,%f,%f);}return true;",
    ),
)

internal object LongPressPlayerViewResolveFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("D"),
    strings = listOf("%d:%02d:%02d", "%d:%02d"),
)

@Suppress("unused")
val longPressSpeedPatch = bytecodePatch(
    name = "Long press for 2x-5x speed",
    description = "Hold on Bare Browser fullscreen player for 2x speed and slide right to ramp up to 5x, release to restore.",
    default = false,
) {
    execute {
        val controllerClass = LongPressControllerResolveFingerprint.classDef
        val controllerType = controllerClass.type
        val transformMethod = LongPressControllerResolveFingerprint.method
        val playerViewClass = LongPressPlayerViewResolveFingerprint.classDef
        val playerViewType = playerViewClass.type

        // 1. Wykryj GestureListener (ma onDown(MotionEvent)Z i pole typu playerViewType)
        val gestureListenerFingerprint = object : Fingerprint(
            name = "onDown",
            returnType = "Z",
            parameters = listOf("Landroid/view/MotionEvent;"),
            custom = { _, classDef ->
                classDef.fields.any { it.type == playerViewType }
            },
        ) {}
        val gestureClass = gestureListenerFingerprint.classDef
        val gestureType = gestureClass.type
        val gestureViewField = gestureClass.fields.first { it.type == playerViewType }

        // 2. Wykryj pola w PlayerView (controller, Handler, Runnable od chowania dymka, metody formatowania i dymka)
        val controllerField = playerViewClass.fields.firstOrNull { it.type == controllerType }
            ?: error("LongPressSpeed: nie znaleziono pola $controllerType w $playerViewType")
        val handlerField = playerViewClass.fields.firstOrNull { it.type == "Landroid/os/Handler;" }

        val showToastMethod = playerViewClass.methods.firstOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                method.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroid/os/Handler;" &&
                                (it.name == "removeCallbacks" || it.name == "postDelayed")
                        } == true
                } == true
        }

        val hideToastRunnableField = showToastMethod?.implementation?.instructions
            ?.filter { it.opcode == Opcode.IGET_OBJECT }
            ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            ?.firstOrNull { ref ->
                ref.definingClass == playerViewType &&
                    ref.type != "Landroid/os/Handler;" &&
                    ref.type != "Landroid/widget/TextView;" &&
                    ref.type != controllerType
            }

        val formatSpeedMethod = playerViewClass.methods.firstOrNull { method ->
            (method.accessFlags and AccessFlags.STATIC.value) != 0 &&
                method.returnType == "Ljava/lang/String;" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "D" &&
                method.name != LongPressPlayerViewResolveFingerprint.method.name
        }

        // 3. Wykryj mechanizm wywołania JS bezpośrednio z transformMethod (c81.d)
        val webContentsField = controllerClass.fields.firstOrNull {
            it.type == "Lorg/chromium/content_public/browser/WebContents;"
        } ?: error("LongPressSpeed: nie znaleziono pola WebContents w $controllerType")

        var bridgeRef: MethodReference? = null
        var jsWrapperRef: MethodReference? = null
        var frameIdFieldName: String? = null
        var noopCallbackCtor: MethodReference? = null

        for (insn in transformMethod.instructions) {
            when (insn.opcode) {
                Opcode.INVOKE_STATIC -> {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == "Lorg/chromium/chrome/browser/bare/player/BarePlayerBridge;" &&
                        ref.parameterTypes.size == 5 &&
                        ref.parameterTypes[0].toString() == "Lorg/chromium/content_public/browser/WebContents;" &&
                        ref.parameterTypes[1].toString() == "I" &&
                        ref.parameterTypes[2].toString() == "Ljava/lang/String;" &&
                        ref.parameterTypes[3].toString() == "Z" &&
                        ref.parameterTypes[4].toString() == "Lorg/chromium/base/Callback;"
                    ) {
                        bridgeRef = ref
                    } else if (ref.returnType == "Ljava/lang/String;" &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                        !ref.definingClass.startsWith("Ljava/") &&
                        !ref.definingClass.startsWith("Landroid/")
                    ) {
                        jsWrapperRef = ref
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

        val resolvedBridge = bridgeRef
            ?: error("LongPressSpeed: nie znaleziono wywołania BarePlayerBridge w $controllerType->${transformMethod.name}")
        val resolvedJsWrapper = jsWrapperRef
            ?: error("LongPressSpeed: nie znaleziono jsWrapperRef (e81.a) w $controllerType->${transformMethod.name}")
        val resolvedFrameId = frameIdFieldName
            ?: controllerClass.fields.firstOrNull { it.type == "I" && (it.accessFlags and AccessFlags.STATIC.value) == 0 }?.name
            ?: error("LongPressSpeed: nie znaleziono pola frameId (I) w $controllerType")
        val resolvedCallbackCtor = noopCallbackCtor
            ?: error("LongPressSpeed: nie znaleziono noopCallbackCtor w $controllerType->${transformMethod.name}")

        // 4. Dodaj własne pola stanu do PlayerView
        playerViewClass.fields.add(
            ImmutableField(playerViewType, "lpActive", "Z", AccessFlags.PUBLIC.value, null, null, null).toMutable(),
        )
        playerViewClass.fields.add(
            ImmutableField(playerViewType, "lpStartX", "F", AccessFlags.PUBLIC.value, null, null, null).toMutable(),
        )
        playerViewClass.fields.add(
            ImmutableField(playerViewType, "lpStep", "I", AccessFlags.PUBLIC.value, null, null, null).toMutable(),
        )

        // 5. Dodaj wspólną metodę pomocniczą evalPlayerJs(controller, js)
        val noopCallbackType = resolvedCallbackCtor.definingClass
        val noopParamType = if (resolvedCallbackCtor.parameterTypes.size == 1) {
            resolvedCallbackCtor.parameterTypes[0].toString()
        } else {
            null
        }

        val callbackSmali = if (noopParamType != null) {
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

        val evalJsMethod = ImmutableMethod(
            gestureType,
            "evalPlayerJs",
            listOf(
                ImmutableMethodParameter(controllerType, null, "controller"),
                ImmutableMethodParameter("Ljava/lang/String;", null, "js"),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(8, emptyList(), null, null),
        ).toMutable()

        evalJsMethod.addInstructions(
            0,
            """
                if-eqz p0, :end_eval
                iget-object v0, p0, $controllerType->${webContentsField.name}:Lorg/chromium/content_public/browser/WebContents;
                if-eqz v0, :end_eval
                iget v1, p0, $controllerType->$resolvedFrameId:I
                invoke-static { p1 }, ${resolvedJsWrapper.definingClass}->${resolvedJsWrapper.name}(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x0
                $callbackSmali
                invoke-static { v0, v1, v2, v3, v4 }, ${resolvedBridge.definingClass}->${resolvedBridge.name}(Lorg/chromium/content_public/browser/WebContents;ILjava/lang/String;ZLorg/chromium/base/Callback;)V
                :end_eval
                return-void
            """.trimIndent(),
        )

        val start2xJs = """
            const v=bp.v;if(!v)return null;
            if(bp.lpRate==null){bp.origRate=v.playbackRate;bp.origDefRate=v.defaultPlaybackRate;}
            bp.lpRate=2;v.defaultPlaybackRate=2;v.playbackRate=2;
            if(!bp.lpHooked)bp.lpHooked=new WeakSet();
            if(!bp.lpHooked.has(v)){bp.lpHooked.add(v);
            v.addEventListener('ratechange',()=>{if(bp.lpRate!=null&&bp.v===v&&Math.abs(v.playbackRate-bp.lpRate)>0.01){v.defaultPlaybackRate=bp.lpRate;v.playbackRate=bp.lpRate;}});}
            if(bp.lpTimer)clearInterval(bp.lpTimer);
            bp.lpTimer=setInterval(()=>{const c=bp.v;if(!c||!c.isConnected||bp.lpRate==null){clearInterval(bp.lpTimer);bp.lpTimer=null;return;}
            if(Math.abs(c.playbackRate-bp.lpRate)>0.01){c.defaultPlaybackRate=bp.lpRate;c.playbackRate=bp.lpRate;}},120);
            return true;
        """.lines().joinToString("") { it.trim() }

        val stop2xJs = """
            if(bp.lpTimer){clearInterval(bp.lpTimer);bp.lpTimer=null;}
            bp.lpRate=null;
            const v=bp.v;if(!v)return null;
            const r=bp.origRate||1;
            v.defaultPlaybackRate=bp.origDefRate||r;
            v.playbackRate=r;
            bp.origRate=null;bp.origDefRate=null;
            return true;
        """.lines().joinToString("") { it.trim() }

        val show2xToastSmali = if (showToastMethod != null) {
            """
                const-string v1, "2×"
                invoke-virtual { v0, v1 }, $playerViewType->${showToastMethod.name}(Ljava/lang/String;)V
            """.trimIndent()
        } else {
            ""
        }

        val cancelHideOnStartSmali = if (handlerField != null && hideToastRunnableField != null) {
            """
                iget-object v1, v0, $playerViewType->${handlerField.name}:Landroid/os/Handler;
                if-eqz v1, :run_js
                iget-object v2, v0, $playerViewType->${hideToastRunnableField.name}:${hideToastRunnableField.type}
                if-eqz v2, :run_js
                invoke-virtual { v1, v2 }, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V
                :run_js
            """.trimIndent()
        } else {
            ":run_js"
        }

        // 6. Dodaj onLongPress do GestureListener
        val onLongPressMethod = ImmutableMethod(
            gestureType,
            "onLongPress",
            listOf(ImmutableMethodParameter("Landroid/view/MotionEvent;", null, "motionEvent")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            ImmutableMethodImplementation(6, emptyList(), null, null),
        ).toMutable()

        onLongPressMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $gestureType->${gestureViewField.name}:$playerViewType
                if-eqz v0, :end_long_press
                iget-boolean v1, v0, $playerViewType->lpActive:Z
                if-nez v1, :end_long_press
                const/4 v1, 0x1
                iput-boolean v1, v0, $playerViewType->lpActive:Z
                invoke-virtual { p1 }, Landroid/view/MotionEvent;->getX()F
                move-result v1
                iput v1, v0, $playerViewType->lpStartX:F
                const/4 v1, 0x4
                iput v1, v0, $playerViewType->lpStep:I
                const/4 v1, 0x0
                invoke-virtual { v0, v1 }, Landroid/view/View;->performHapticFeedback(I)Z
                $show2xToastSmali
                $cancelHideOnStartSmali
                iget-object v0, v0, $playerViewType->${controllerField.name}:$controllerType
                const-string v1, "$start2xJs"
                invoke-static { v0, v1 }, $gestureType->evalPlayerJs(${controllerType}Ljava/lang/String;)V
                :end_long_press
                return-void
            """.trimIndent(),
        )

        val formatAndShowSlideSmali = if (showToastMethod != null) {
            if (formatSpeedMethod != null) {
                """
                    invoke-static { v2, v3 }, $playerViewType->${formatSpeedMethod.name}(D)Ljava/lang/String;
                    move-result-object v1
                    invoke-virtual { p0, v1 }, $playerViewType->${showToastMethod.name}(Ljava/lang/String;)V
                """.trimIndent()
            } else {
                """
                    new-instance v4, Ljava/lang/StringBuilder;
                    invoke-direct { v4 }, Ljava/lang/StringBuilder;-><init>()V
                    invoke-virtual { v4, v2, v3 }, Ljava/lang/StringBuilder;->append(D)Ljava/lang/StringBuilder;
                    const-string v5, "×"
                    invoke-virtual { v4, v5 }, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                    invoke-virtual { v4 }, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                    move-result-object v1
                    invoke-virtual { p0, v1 }, $playerViewType->${showToastMethod.name}(Ljava/lang/String;)V
                """.trimIndent()
            }
        } else {
            ""
        }

        val cancelHideOnSlideSmali = if (handlerField != null && hideToastRunnableField != null) {
            """
                iget-object v1, p0, $playerViewType->${handlerField.name}:Landroid/os/Handler;
                if-eqz v1, :send_slide_js
                iget-object v4, p0, $playerViewType->${hideToastRunnableField.name}:${hideToastRunnableField.type}
                if-eqz v4, :send_slide_js
                invoke-virtual { v1, v4 }, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V
                :send_slide_js
            """.trimIndent()
        } else {
            ":send_slide_js"
        }

        val postHideOnReleaseSmali = if (handlerField != null && hideToastRunnableField != null) {
            """
                iget-object v0, p0, $playerViewType->${handlerField.name}:Landroid/os/Handler;
                if-eqz v0, :release_js
                iget-object v1, p0, $playerViewType->${hideToastRunnableField.name}:${hideToastRunnableField.type}
                if-eqz v1, :release_js
                invoke-virtual { v0, v1 }, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V
                const-wide/16 v2, 0xfa
                invoke-virtual { v0, v1, v2, v3 }, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
                :release_js
            """.trimIndent()
        } else {
            ":release_js"
        }

        // 7. Dodaj handle2xTouch do GestureListener
        val handleTouchMethod = ImmutableMethod(
            gestureType,
            "handle2xTouch",
            listOf(
                ImmutableMethodParameter(playerViewType, null, "view"),
                ImmutableMethodParameter("Landroid/view/MotionEvent;", null, "event"),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(10, emptyList(), null, null),
        ).toMutable()

        handleTouchMethod.addInstructions(
            0,
            """
                iget-boolean v0, p0, $playerViewType->lpActive:Z
                if-eqz v0, :end_touch
                invoke-virtual { p1 }, Landroid/view/MotionEvent;->getActionMasked()I
                move-result v0
                const/4 v1, 0x1
                if-eq v0, v1, :do_release
                const/4 v1, 0x3
                if-eq v0, v1, :do_release
                const/4 v1, 0x5
                if-eq v0, v1, :do_release
                const/4 v1, 0x2
                if-ne v0, v1, :end_touch
                invoke-virtual { p1 }, Landroid/view/MotionEvent;->getX()F
                move-result v0
                iget v1, p0, $playerViewType->lpStartX:F
                sub-float/2addr v0, v1
                invoke-virtual { p0 }, Landroid/view/View;->getResources()Landroid/content/res/Resources;
                move-result-object v1
                invoke-virtual { v1 }, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
                move-result-object v1
                iget v1, v1, Landroid/util/DisplayMetrics;->density:F
                const v2, 0x42000000
                mul-float/2addr v1, v2
                div-float/2addr v0, v1
                float-to-int v0, v0
                add-int/lit8 v0, v0, 0x4
                const/4 v1, 0x4
                if-ge v0, v1, :check_max
                move v0, v1
                :check_max
                const/16 v1, 0xa
                if-le v0, v1, :check_changed
                move v0, v1
                :check_changed
                iget v1, p0, $playerViewType->lpStep:I
                if-eq v0, v1, :end_touch
                iput v0, p0, $playerViewType->lpStep:I
                int-to-double v2, v0
                const-wide v4, 0x3fe0000000000000L
                mul-double/2addr v2, v4
                $formatAndShowSlideSmali
                $cancelHideOnSlideSmali
                iget-object v0, p0, $playerViewType->${controllerField.name}:$controllerType
                new-instance v4, Ljava/lang/StringBuilder;
                invoke-direct { v4 }, Ljava/lang/StringBuilder;-><init>()V
                const-string v5, "const v=bp.v;if(!v)return null;const r="
                invoke-virtual { v4, v5 }, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual { v4, v2, v3 }, Ljava/lang/StringBuilder;->append(D)Ljava/lang/StringBuilder;
                const-string v5, ";bp.lpRate=r;v.defaultPlaybackRate=r;v.playbackRate=r;return true;"
                invoke-virtual { v4, v5 }, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual { v4 }, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object v1
                invoke-static { v0, v1 }, $gestureType->evalPlayerJs(${controllerType}Ljava/lang/String;)V
                return-void
                :do_release
                const/4 v0, 0x0
                iput-boolean v0, p0, $playerViewType->lpActive:Z
                $postHideOnReleaseSmali
                iget-object v0, p0, $playerViewType->${controllerField.name}:$controllerType
                const-string v1, "$stop2xJs"
                invoke-static { v0, v1 }, $gestureType->evalPlayerJs(${controllerType}Ljava/lang/String;)V
                :end_touch
                return-void
            """.trimIndent(),
        )

        gestureClass.methods.add(evalJsMethod)
        gestureClass.methods.add(onLongPressMethod)
        gestureClass.methods.add(handleTouchMethod)

        // 8. Podepnij handle2xTouch na początek onTouchEvent w PlayerView
        val onTouchMethod = playerViewClass.methods.firstOrNull { method ->
            method.name == "onTouchEvent" &&
                method.returnType == "Z" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Landroid/view/MotionEvent;"
        } ?: error("LongPressSpeed: nie znaleziono onTouchEvent(MotionEvent)Z w $playerViewType")

        onTouchMethod.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $gestureType->handle2xTouch(${playerViewType}Landroid/view/MotionEvent;)V
            """.trimIndent(),
        )
    }
}
