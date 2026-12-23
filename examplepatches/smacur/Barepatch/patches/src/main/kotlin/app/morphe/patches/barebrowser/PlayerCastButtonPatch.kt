package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal object CastControllerResolveFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("D", "D", "D", "I"),
    strings = listOf(
        "const v=bp.v;if(!v)return null;const st=v.style;st.setProperty('transition','scale %dms ease-out, translate %dms ease-out','important');if(%f<=1.001&&Math.abs(%f)<0.5&&Math.abs(%f)<0.5){st.setProperty('scale','1','important');bp.move(st,0,0,1);}else{st.setProperty('scale','%f','important');bp.move(st,%f,%f,%f);}return true;",
    ),
)

internal object CastPlayerViewResolveFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("D"),
    strings = listOf("%d:%02d:%02d", "%d:%02d"),
)

private fun findJsWrapperIn(insns: Iterable<Instruction>): MethodReference? =
    insns.filter { it.opcode == Opcode.INVOKE_STATIC }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull { ref ->
            ref.parameterTypes.size == 1 &&
                ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                ref.returnType == "Ljava/lang/String;" &&
                !ref.definingClass.startsWith("Ljava/") &&
                !ref.definingClass.startsWith("Landroid/")
        }

@Suppress("unused")
val playerCastButtonPatch = bytecodePatch(
    name = "Cast button in fullscreen player",
    description = "Adds a native Cast button to the Bare Browser fullscreen player top bar supporting Cast SDK v1/v3, Presentation API, visible player Cast buttons, and Remote Playback.",
    default = false,
) {
    execute {
        val controllerClass = CastControllerResolveFingerprint.classDef
        val controllerType = controllerClass.type
        val playerClass = CastPlayerViewResolveFingerprint.classDef
        val playerType = playerClass.type

        if (!playerClass.interfaces.contains("Landroid/view/View\$OnClickListener;")) {
            playerClass.interfaces.add("Landroid/view/View\$OnClickListener;")
        }
        if (!playerClass.interfaces.contains("Lorg/chromium/base/Callback;")) {
            playerClass.interfaces.add("Lorg/chromium/base/Callback;")
        }

        val controllerField = playerClass.fields.firstOrNull { it.type == controllerType }
            ?: error("PlayerCastButton: nie znaleziono pola $controllerType w $playerType")

        val webContentsField = controllerClass.fields.firstOrNull {
            it.type == "Lorg/chromium/content_public/browser/WebContents;"
        } ?: error("PlayerCastButton: nie znaleziono pola WebContents w $controllerType")

        var bridgeRef: MethodReference? = null
        var frameIdFieldName: String? = null

        val bridgeCallerInsns = controllerClass.methods.firstNotNullOfOrNull { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@firstNotNullOfOrNull null
            val bIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Lorg/chromium/chrome/browser/bare/player/BarePlayerBridge;" &&
                            ref.parameterTypes.size == 5 &&
                            ref.parameterTypes[0].toString() == "Lorg/chromium/content_public/browser/WebContents;" &&
                            ref.parameterTypes[1].toString() == "I" &&
                            ref.parameterTypes[2].toString() == "Ljava/lang/String;" &&
                            ref.parameterTypes[3].toString() == "Z" &&
                            ref.parameterTypes[4].toString() == "Lorg/chromium/base/Callback;"
                    } == true
            }
            if (bIdx == -1) return@firstNotNullOfOrNull null
            bridgeRef = (insns[bIdx] as ReferenceInstruction).reference as MethodReference
            insns.subList(0, bIdx)
        } ?: error("PlayerCastButton: nie znaleziono wywołania BarePlayerBridge w $controllerType")

        for (insn in bridgeCallerInsns) {
            if (insn.opcode == Opcode.IGET) {
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (ref.definingClass == controllerType && ref.type == "I") {
                    frameIdFieldName = ref.name
                }
            }
        }

        val jsWrapperRef = findJsWrapperIn(CastControllerResolveFingerprint.method.instructions)
            ?: controllerClass.methods.firstNotNullOfOrNull { method ->
                method.implementation?.instructions?.let { findJsWrapperIn(it) }
            }

        val resolvedBridge = bridgeRef!!
        val resolvedFrameId = frameIdFieldName
            ?: controllerClass.fields.firstOrNull { it.type == "I" && (it.accessFlags and AccessFlags.STATIC.value) == 0 }?.name
            ?: error("PlayerCastButton: nie znaleziono pola frameId (I) w $controllerType")

        val showToastMethod = playerClass.methods.firstOrNull { method ->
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

        val topBarFieldName = playerClass.fields.firstOrNull {
            (it.accessFlags and AccessFlags.STATIC.value) == 0 &&
                it.type == "Landroid/widget/LinearLayout;"
        }?.name ?: error("PlayerCastButton: nie znaleziono pola LinearLayout w $playerType")

        val castJsBody =
            "const g=(w)=>{try{if(w&&w.cast&&w.cast.framework&&w.cast.framework.CastContext){" +
                "w.cast.framework.CastContext.getInstance().requestSession().catch(()=>{});return 'Cast SDK v3';}}catch(e){}" +
                "try{if(w&&w.chrome&&w.chrome.cast&&typeof w.chrome.cast.requestSession==='function'){" +
                "w.chrome.cast.requestSession(()=>{},()=>{});return 'Cast SDK v1';}}catch(e){}" +
                "try{if(w&&w.navigator&&w.navigator.presentation&&w.navigator.presentation.defaultRequest){" +
                "w.navigator.presentation.defaultRequest.start().catch(()=>{});return 'Cast API';}}catch(e){}" +
                "return null;};" +
                "let r=g(window);if(r)return r;" +
                "try{if(window.top&&window.top!==window){r=g(window.top);if(r)return r;}}catch(e){}" +
                "const sels=['google-cast-launcher','.ytp-remote-button'," +
                "'button[aria-label*=Cast i]','button[aria-label*=Prześlij i]'," +
                "'button[title*=Cast i]','button[title*=Prześlij i]'," +
                "'button[class*=cast i]:not([class*=podcast i])'];" +
                "const clk=(doc)=>{for(const s of sels){const els=doc.querySelectorAll(s);" +
                "for(const b of els){if(b.disabled)continue;" +
                "const st=getComputedStyle(b);if(st.display==='none'||st.visibility==='hidden')continue;" +
                "b.click();return 'Btn: '+s;}}return null;};" +
                "r=clk(document);if(r)return r;" +
                "const v=(typeof bp!=='undefined'&&bp&&bp.v)?bp.v:document.querySelector('video');if(!v)return 'No video';" +
                "v.disableRemotePlayback=false;v.removeAttribute('disableremoteplayback');" +
                "if(v.remote&&typeof v.remote.prompt==='function'){" +
                "v.remote.prompt().catch(()=>{});" +
                "const u=v.currentSrc||v.src||'';" +
                "return u.startsWith('blob:')?'Remote (blob)':'Remote (src)';}" +
                "return 'No Cast API';"

        val castJs = if (jsWrapperRef != null) {
            castJsBody
        } else {
            "(function(){$castJsBody})()"
        }

        val wrapJsSmali = if (jsWrapperRef != null) {
            """
                invoke-static { v3 }, ${jsWrapperRef.definingClass}->${jsWrapperRef.name}(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v3
            """.trimIndent()
        } else {
            ""
        }

        val onClickMethod = ImmutableMethod(
            playerType,
            "onClick",
            listOf(ImmutableMethodParameter("Landroid/view/View;", null, "view")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            ImmutableMethodImplementation(8, emptyList(), null, null),
        ).toMutable()

        onClickMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $playerType->${controllerField.name}:$controllerType
                if-eqz v0, :end_click
                iget-object v1, v0, $controllerType->${webContentsField.name}:Lorg/chromium/content_public/browser/WebContents;
                if-eqz v1, :end_click
                iget v2, v0, $controllerType->$resolvedFrameId:I
                const-string v3, "$castJs"
                $wrapJsSmali
                const/4 v4, 0x1
                move-object v5, p0
                invoke-static { v1, v2, v3, v4, v5 }, ${resolvedBridge.definingClass}->${resolvedBridge.name}(Lorg/chromium/content_public/browser/WebContents;ILjava/lang/String;ZLorg/chromium/base/Callback;)V
                :end_click
                return-void
            """.trimIndent(),
        )

        val showResultSmali = if (showToastMethod != null) {
            "invoke-virtual { p0, v0 }, $playerType->${showToastMethod.name}(Ljava/lang/String;)V"
        } else {
            ""
        }

        val onResultMethod = ImmutableMethod(
            playerType,
            "onResult",
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, "result")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            null,
            null,
            ImmutableMethodImplementation(5, emptyList(), null, null),
        ).toMutable()

        onResultMethod.addInstructions(
            0,
            """
                instance-of v0, p1, Ljava/lang/String;
                if-eqz v0, :end_cb
                check-cast p1, Ljava/lang/String;
                const-string v0, "\""
                const-string v1, ""
                invoke-virtual { p1, v0, v1 }, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
                move-result-object v0
                invoke-virtual { v0 }, Ljava/lang/String;->trim()Ljava/lang/String;
                move-result-object v0
                invoke-virtual { v0 }, Ljava/lang/String;->isEmpty()Z
                move-result v1
                if-nez v1, :end_cb
                $showResultSmali
                :end_cb
                return-void
            """.trimIndent(),
        )

        val addCastButtonMethod = ImmutableMethod(
            playerType,
            "addCastButton",
            listOf(ImmutableMethodParameter(playerType, null, "player")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(7, emptyList(), null, null),
        ).toMutable()

        addCastButtonMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $playerType->$topBarFieldName:Landroid/widget/LinearLayout;
                if-eqz v0, :end_add
                const-string v1, "bare_cast_btn"
                invoke-virtual { v0, v1 }, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
                move-result-object v2
                if-nez v2, :end_add
                invoke-virtual { p0 }, Landroid/view/View;->getContext()Landroid/content/Context;
                move-result-object v2
                new-instance v3, Landroid/widget/TextView;
                invoke-direct { v3, v2 }, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V
                invoke-virtual { v3, v1 }, Landroid/view/View;->setTag(Ljava/lang/Object;)V
                const-string v1, "CAST"
                invoke-virtual { v3, v1 }, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
                const/4 v1, -0x1
                invoke-virtual { v3, v1 }, Landroid/widget/TextView;->setTextColor(I)V
                const/4 v1, 0x2
                const/high16 v2, 0x41400000
                invoke-virtual { v3, v1, v2 }, Landroid/widget/TextView;->setTextSize(IF)V
                const/16 v1, 0x11
                invoke-virtual { v3, v1 }, Landroid/widget/TextView;->setGravity(I)V
                invoke-virtual { p0 }, Landroid/view/View;->getResources()Landroid/content/res/Resources;
                move-result-object v4
                invoke-virtual { v4 }, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
                move-result-object v4
                iget v4, v4, Landroid/util/DisplayMetrics;->density:F
                const/high16 v1, 0x41200000
                mul-float/2addr v1, v4
                float-to-int v1, v1
                const/high16 v2, 0x40c00000
                mul-float/2addr v2, v4
                float-to-int v2, v2
                invoke-virtual { v3, v1, v2, v1, v2 }, Landroid/view/View;->setPadding(IIII)V
                const/4 v1, 0x1
                invoke-virtual { v3, v1 }, Landroid/view/View;->setClickable(Z)V
                invoke-virtual { v3, p0 }, Landroid/view/View;->setOnClickListener(Landroid/view/View${'$'}OnClickListener;)V
                invoke-virtual { v0, v3 }, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V
                :end_add
                return-void
            """.trimIndent(),
        )

        playerClass.methods.add(onClickMethod)
        playerClass.methods.add(onResultMethod)
        playerClass.methods.add(addCastButtonMethod)

        val existingAttach = playerClass.methods.firstOrNull {
            it.name == "onAttachedToWindow" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }

        if (existingAttach != null) {
            existingAttach.addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $playerType->addCastButton($playerType)V",
            )
        } else {
            val superType = playerClass.superclass ?: "Landroid/view/View;"
            val onAttachMethod = ImmutableMethod(
                playerType,
                "onAttachedToWindow",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                ImmutableMethodImplementation(2, emptyList(), null, null),
            ).toMutable()
            onAttachMethod.addInstructions(
                0,
                """
                    invoke-super { p0 }, $superType->onAttachedToWindow()V
                    invoke-static { p0 }, $playerType->addCastButton($playerType)V
                    return-void
                """.trimIndent(),
            )
            playerClass.methods.add(onAttachMethod)
        }
    }
}
