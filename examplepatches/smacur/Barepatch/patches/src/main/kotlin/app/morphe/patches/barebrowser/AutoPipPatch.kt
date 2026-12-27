package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal object PipControllerResolveFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("cr_VideoPersist", "Error setting PiP params"),
)

internal object AutoPipControllerResolveFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("D", "D", "D", "I"),
    strings = listOf(
        "const v=bp.v;if(!v)return null;const st=v.style;st.setProperty('transition','scale %dms ease-out, translate %dms ease-out','important');if(%f<=1.001&&Math.abs(%f)<0.5&&Math.abs(%f)<0.5){st.setProperty('scale','1','important');bp.move(st,0,0,1);}else{st.setProperty('scale','%f','important');bp.move(st,%f,%f,%f);}return true;",
    ),
)

internal object AutoPipPlayerViewResolveFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("D"),
    strings = listOf("%d:%02d:%02d", "%d:%02d"),
)

private fun findActivityField(
    ownerType: String,
    fields: Iterable<Field>,
    methods: Iterable<Method>,
    preferredTypes: List<String>,
): Field? {
    val instanceFields = fields.filter { (it.accessFlags and AccessFlags.STATIC.value) == 0 }
    for (type in preferredTypes.distinct()) {
        val match = instanceFields.firstOrNull { it.type == type }
        if (match != null) return match
    }

    val fieldByKey = instanceFields.associateBy { it.name to it.type }
    val activityCallNames = setOf(
        "getWindow",
        "setRequestedOrientation",
        "isChangingConfigurations",
        "isFinishing",
    )

    for (method in methods) {
        val insns = method.implementation?.instructions?.toList() ?: continue
        val regToField = mutableMapOf<Int, FieldReference>()
        for (insn in insns) {
            if (insn.opcode == Opcode.IGET_OBJECT) {
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                val dest = (insn as? OneRegisterInstruction)?.registerA
                if (dest != null) {
                    if (ref != null && ref.definingClass == ownerType && (ref.name to ref.type) in fieldByKey) {
                        regToField[dest] = ref
                    } else {
                        regToField.remove(dest)
                    }
                }
            } else if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                if (ref != null && ref.definingClass == "Landroid/app/Activity;" && ref.name in activityCallNames) {
                    val reg = when (insn) {
                        is FiveRegisterInstruction -> insn.registerC
                        is RegisterRangeInstruction -> insn.startRegister
                        else -> -1
                    }
                    val fieldRef = regToField[reg]
                    if (fieldRef != null) {
                        val found = fieldByKey[fieldRef.name to fieldRef.type]
                        if (found != null) return found
                    }
                }
            } else if (insn.opcode.setsRegister() && insn is OneRegisterInstruction) {
                regToField.remove(insn.registerA)
            }
        }
    }
    return null
}

@Suppress("unused")
val autoPipPatch = bytecodePatch(
    name = "Auto PiP in fullscreen player",
    description = "Automatically enters Picture-in-Picture when leaving Bare Browser from its fullscreen video player (only while playing).",
    default = false,
) {
    execute {
        val pipClass = PipControllerResolveFingerprint.classDef
        val pipUpdateMethod = PipControllerResolveFingerprint.method

        val shouldAttemptMethod = pipClass.methods.firstOrNull {
            it.returnType == "Z" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Z"
        } ?: error("AutoPip: nie znaleziono shouldAttemptMethod w ${pipClass.type}")

        val pipActivityField = pipUpdateMethod.instructions.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.IGET_OBJECT) {
                val ref = (insn as ReferenceInstruction).reference as? FieldReference
                if (ref != null && ref.definingClass == pipClass.type) ref else null
            } else {
                null
            }
        } ?: error("AutoPip: nie znaleziono pipActivityField w ${pipClass.type}->${pipUpdateMethod.name}")

        val preferredActivityTypes = listOf(
            "Lorg/chromium/chrome/browser/ChromeTabbedActivity;",
            pipActivityField.type,
            "Landroid/app/Activity;",
            "Landroidx/fragment/app/FragmentActivity;",
            "Landroidx/appcompat/app/AppCompatActivity;",
        )

        val controllerClass = AutoPipControllerResolveFingerprint.classDef
        val controllerType = controllerClass.type
        val weakMapField = controllerClass.fields.firstOrNull {
            it.type == "Ljava/util/WeakHashMap;" &&
                (it.accessFlags and AccessFlags.STATIC.value) != 0
        } ?: error("AutoPip: nie znaleziono statycznego weakMapField w $controllerType")

        val controllerActivityField = findActivityField(
            controllerType,
            controllerClass.fields,
            controllerClass.methods,
            preferredActivityTypes,
        ) ?: error(
            "AutoPip: nie znaleziono controllerActivityField w $controllerType " +
                "(pipActivity=${pipActivityField.type}, pola=" +
                controllerClass.fields.joinToString(",") { "${it.name}:${it.type}" } + ")",
        )

        val playerViewClass = AutoPipPlayerViewResolveFingerprint.classDef
        val playerViewType = playerViewClass.type
        val playerViewField = controllerClass.fields.firstOrNull { it.type == playerViewType }
            ?: error(
                "AutoPip: nie znaleziono playerViewField ($playerViewType) w $controllerType " +
                    "(pola=" + controllerClass.fields.joinToString(",") { "${it.name}:${it.type}" } + ")",
            )

        val playerViewActivityField = findActivityField(
            playerViewType,
            playerViewClass.fields,
            playerViewClass.methods,
            preferredActivityTypes,
        ) ?: error(
            "AutoPip: nie znaleziono playerViewActivityField w $playerViewType " +
                "(pipActivity=${pipActivityField.type}, pola=" +
                playerViewClass.fields.joinToString(",") { "${it.name}:${it.type}" } + ")",
        )

        val playerReadyMethod = playerViewClass.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any { insn ->
                    (insn is WideLiteralInstruction && insn.wideLiteral == 0x154L) ||
                        (insn is NarrowLiteralInstruction && insn.narrowLiteral == 0x154)
                } == true
        } ?: error("AutoPip: nie znaleziono playerReadyMethod w $playerViewType")

        val hideMethod = controllerClass.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "removeCallbacksAndMessages"
                } == true
        } ?: error("AutoPip: nie znaleziono hideMethod w $controllerType")

        fun findMethodInHierarchy(
            startType: String?,
            name: String,
            params: List<String>,
        ): MutableMethod? {
            var currentType = startType
            while (currentType != null && currentType != "Ljava/lang/Object;") {
                val cls = runCatching { mutableClassDefBy(currentType) }.getOrNull() ?: break
                val found = cls.methods.firstOrNull {
                    it.name == name &&
                        it.returnType == "V" &&
                        it.parameterTypes.map(CharSequence::toString) == params
                }
                if (found != null) return found
                currentType = cls.superclass
            }
            return null
        }

        // 1. Statyczne pole przechowujące dokładny stan Play/Pause z Chromium MediaSessionImpl
        controllerClass.fields.add(
            ImmutableField(
                controllerType,
                "autoPipMediaPlaying",
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.VOLATILE.value,
                null,
                null,
                null,
            ).toMutable(),
        )

        // 2. Helpery aktualizujące stan Play/Pause z MediaSessionImpl
        val onMediaStateHelper = ImmutableMethod(
            controllerType,
            "onAutoPipMediaState",
            listOf(
                ImmutableMethodParameter("Z", null, "isControllable"),
                ImmutableMethodParameter("Z", null, "isSuspended"),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(3, emptyList(), null, null),
        ).toMutable()

        onMediaStateHelper.addInstructions(
            0,
            """
                if-eqz p0, :set_paused
                if-nez p1, :set_paused
                const/4 v0, 0x1
                goto :store_state
                :set_paused
                const/4 v0, 0x0
                :store_state
                sput-boolean v0, $controllerType->autoPipMediaPlaying:Z
                return-void
            """.trimIndent(),
        )

        val onMediaDestroyedHelper = ImmutableMethod(
            controllerType,
            "onAutoPipMediaDestroyed",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(1, emptyList(), null, null),
        ).toMutable()

        onMediaDestroyedHelper.addInstructions(
            0,
            """
                const/4 v0, 0x0
                sput-boolean v0, $controllerType->autoPipMediaPlaying:Z
                return-void
            """.trimIndent(),
        )

        // 3. Podepnij pod Chromium MediaSessionImpl (@CalledByNative — nieobfuskowane)
        val mediaSessionClass = runCatching {
            mutableClassDefBy("Lorg/chromium/content/browser/MediaSessionImpl;")
        }.getOrNull()

        val mediaStateChangedMethod = mediaSessionClass?.methods?.firstOrNull {
            it.name == "mediaSessionStateChanged" &&
                it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
        }

        val mediaSessionHooked = mediaStateChangedMethod != null
        if (mediaStateChangedMethod != null) {
            mediaStateChangedMethod.addInstructions(
                0,
                "invoke-static/range { p1 .. p2 }, $controllerType->onAutoPipMediaState(ZZ)V",
            )
            mediaSessionClass.methods.firstOrNull {
                it.name == "mediaSessionDestroyed" &&
                    it.returnType == "V" &&
                    it.parameterTypes.isEmpty()
            }?.addInstructions(
                0,
                "invoke-static {}, $controllerType->onAutoPipMediaDestroyed()V",
            )
        }

        // 4. Helper sprawdzający, czy wideo aktualnie gra (bez opóźnienia AudioManager)
        val isPlayingHelper = ImmutableMethod(
            controllerType,
            "isAutoPipPlaying",
            listOf(ImmutableMethodParameter("Landroid/app/Activity;", null, "activity")),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(3, emptyList(), null, null),
        ).toMutable()

        if (mediaSessionHooked) {
            isPlayingHelper.addInstructions(
                0,
                """
                    sget-boolean v0, $controllerType->autoPipMediaPlaying:Z
                    return v0
                """.trimIndent(),
            )
        } else {
            isPlayingHelper.addInstructions(
                0,
                """
                    if-eqz p0, :ret_not_playing
                    const-string v0, "audio"
                    invoke-virtual { p0, v0 }, Landroid/app/Activity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
                    move-result-object v0
                    instance-of v1, v0, Landroid/media/AudioManager;
                    if-eqz v1, :ret_not_playing
                    check-cast v0, Landroid/media/AudioManager;
                    invoke-virtual { v0 }, Landroid/media/AudioManager;->isMusicActive()Z
                    move-result v0
                    return v0
                    :ret_not_playing
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
            )
        }

        // 5. Helper wymuszający setAutoEnterEnabled(false), żeby OS nie wchodził w PiP na pauzie
        val disableAutoEnterHelper = ImmutableMethod(
            controllerType,
            "disableOsAutoPip",
            listOf(ImmutableMethodParameter("Landroid/app/Activity;", null, "activity")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(3, emptyList(), null, null),
        ).toMutable()

        disableAutoEnterHelper.addInstructions(
            0,
            """
                if-eqz p0, :end_disable_pip
                sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 v1, 0x1f
                if-lt v0, v1, :end_disable_pip
                new-instance v0, Landroid/app/PictureInPictureParams${'$'}Builder;
                invoke-direct { v0 }, Landroid/app/PictureInPictureParams${'$'}Builder;-><init>()V
                const/4 v1, 0x0
                invoke-virtual { v0, v1 }, Landroid/app/PictureInPictureParams${'$'}Builder;->setAutoEnterEnabled(Z)Landroid/app/PictureInPictureParams${'$'}Builder;
                move-result-object v0
                invoke-virtual { v0 }, Landroid/app/PictureInPictureParams${'$'}Builder;->build()Landroid/app/PictureInPictureParams;
                move-result-object v0
                invoke-virtual { p0, v0 }, Landroid/app/Activity;->setPictureInPictureParams(Landroid/app/PictureInPictureParams;)V
                :end_disable_pip
                return-void
            """.trimIndent(),
        )

        // 6. Helper wywoływany w onUserLeaveHint(): ręcznie wchodzi w PiP TYLKO gdy player jest otwarty i film gra
        val onUserLeaveHelper = ImmutableMethod(
            controllerType,
            "onAutoPipUserLeaveHint",
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, "activity")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(5, emptyList(), null, null),
        ).toMutable()

        onUserLeaveHelper.addInstructions(
            0,
            """
                instance-of v0, p0, Landroid/app/Activity;
                if-eqz v0, :end_leave_pip
                check-cast p0, Landroid/app/Activity;
                invoke-virtual { p0 }, Landroid/app/Activity;->isInPictureInPictureMode()Z
                move-result v0
                if-nez v0, :end_leave_pip
                invoke-virtual { p0 }, Landroid/app/Activity;->isChangingConfigurations()Z
                move-result v0
                if-nez v0, :end_leave_pip
                invoke-virtual { p0 }, Landroid/app/Activity;->isFinishing()Z
                move-result v0
                if-nez v0, :end_leave_pip
                sget-object v0, $controllerType->${weakMapField.name}:Ljava/util/WeakHashMap;
                invoke-virtual { v0, p0 }, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :end_leave_pip
                check-cast v0, $controllerType
                iget-object v0, v0, $controllerType->${playerViewField.name}:$playerViewType
                if-eqz v0, :end_leave_pip
                invoke-static { p0 }, $controllerType->isAutoPipPlaying(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :end_leave_pip
                new-instance v0, Landroid/app/PictureInPictureParams${'$'}Builder;
                invoke-direct { v0 }, Landroid/app/PictureInPictureParams${'$'}Builder;-><init>()V
                invoke-virtual { v0 }, Landroid/app/PictureInPictureParams${'$'}Builder;->build()Landroid/app/PictureInPictureParams;
                move-result-object v0
                invoke-virtual { p0, v0 }, Landroid/app/Activity;->enterPictureInPictureMode(Landroid/app/PictureInPictureParams;)Z
                :end_leave_pip
                return-void
            """.trimIndent(),
        )

        controllerClass.methods.add(onMediaStateHelper)
        controllerClass.methods.add(onMediaDestroyedHelper)
        controllerClass.methods.add(isPlayingHelper)
        controllerClass.methods.add(disableAutoEnterHelper)
        controllerClass.methods.add(onUserLeaveHelper)

        // 7. Podepnij onAutoPipUserLeaveHint pod onUserLeaveHint() w ChromeTabbedActivity / ChromeActivity
        val userLeaveMethod = findMethodInHierarchy(
            "Lorg/chromium/chrome/browser/ChromeTabbedActivity;",
            "onUserLeaveHint",
            emptyList(),
        ) ?: findMethodInHierarchy(
            pipActivityField.type,
            "onUserLeaveHint",
            emptyList(),
        ) ?: error("AutoPip: nie znaleziono onUserLeaveHint() w hierarchii Activity")

        userLeaveMethod.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $controllerType->onAutoPipUserLeaveHint(Ljava/lang/Object;)V",
        )

        // 8. shouldAttemptMethod: wpuszcza tylko, gdy film gra
        shouldAttemptMethod.addInstructions(
            0,
            """
                iget-object v0, p0, ${pipActivityField.definingClass}->${pipActivityField.name}:${pipActivityField.type}
                if-eqz v0, :default_pip_check
                sget-object v1, $controllerType->${weakMapField.name}:Ljava/util/WeakHashMap;
                invoke-virtual { v1, v0 }, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v1
                if-eqz v1, :default_pip_check
                check-cast v1, $controllerType
                iget-object v1, v1, $controllerType->${playerViewField.name}:$playerViewType
                if-eqz v1, :default_pip_check
                if-eqz p1, :check_pip_state
                invoke-virtual { v0 }, Landroid/app/Activity;->isInPictureInPictureMode()Z
                move-result v1
                if-eqz v1, :check_pip_state
                const/4 v0, 0x0
                return v0
                :check_pip_state
                invoke-virtual { v0 }, Landroid/app/Activity;->isChangingConfigurations()Z
                move-result v1
                if-nez v1, :ret_pip_false
                invoke-virtual { v0 }, Landroid/app/Activity;->isFinishing()Z
                move-result v1
                if-nez v1, :ret_pip_false
                invoke-static { v0 }, $controllerType->isAutoPipPlaying(Landroid/app/Activity;)Z
                move-result v1
                if-eqz v1, :ret_pip_false
                const/4 v0, 0x1
                return v0
                :ret_pip_false
                const/4 v0, 0x0
                return v0
                :default_pip_check
                nop
            """.trimIndent(),
        )

        // 9. Wyłącz systemowe auto-enter przy otwarciu playera
        playerReadyMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $playerViewType->${playerViewActivityField.name}:${playerViewActivityField.type}
                invoke-static { v0 }, $controllerType->disableOsAutoPip(Landroid/app/Activity;)V
            """.trimIndent(),
        )

        // 10. Wyłącz systemowe auto-enter również po każdej aktualizacji parametrów PiP w Chromium
        val pipUpdateImpl = pipUpdateMethod.implementation
        val pipP0Reg = if (pipUpdateImpl != null) pipUpdateImpl.registerCount - 1 else -1
        val pipP0Written = pipUpdateImpl?.instructions?.any { insn ->
            insn.opcode.setsRegister() && insn is OneRegisterInstruction && insn.registerA == pipP0Reg
        } ?: true
        val pipReturnIndices = pipUpdateMethod.instructions
            .withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
            .asReversed()

        if (!pipP0Written && pipReturnIndices.isNotEmpty()) {
            for (index in pipReturnIndices) {
                pipUpdateMethod.addInstructions(
                    index,
                    """
                        iget-object v0, p0, ${pipActivityField.definingClass}->${pipActivityField.name}:${pipActivityField.type}
                        invoke-static { v0 }, $controllerType->disableOsAutoPip(Landroid/app/Activity;)V
                    """.trimIndent(),
                )
            }
        }

        // 11. Wyłącz auto-enter przy zamknięciu playera
        hideMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $controllerType->${playerViewField.name}:$playerViewType
                if-eqz v0, :skip_pip_off
                iget-object v0, p0, $controllerType->${controllerActivityField.name}:${controllerActivityField.type}
                invoke-static { v0 }, $controllerType->disableOsAutoPip(Landroid/app/Activity;)V
                :skip_pip_off
                nop
            """.trimIndent(),
        )
    }
}
