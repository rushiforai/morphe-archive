package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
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
    description = "Automatically enters Picture-in-Picture when leaving Bare Browser from its fullscreen video player.",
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
                const/4 v0, 0x1
                return v0
                :ret_pip_false
                const/4 v0, 0x0
                return v0
                :default_pip_check
                nop
            """.trimIndent(),
        )

        playerReadyMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $playerViewType->${playerViewActivityField.name}:${playerViewActivityField.type}
                if-eqz v0, :skip_pip_on
                new-instance v1, Landroid/app/PictureInPictureParams${'$'}Builder;
                invoke-direct { v1 }, Landroid/app/PictureInPictureParams${'$'}Builder;-><init>()V
                const/4 v2, 0x1
                invoke-virtual { v1, v2 }, Landroid/app/PictureInPictureParams${'$'}Builder;->setAutoEnterEnabled(Z)Landroid/app/PictureInPictureParams${'$'}Builder;
                move-result-object v1
                invoke-virtual { v1 }, Landroid/app/PictureInPictureParams${'$'}Builder;->build()Landroid/app/PictureInPictureParams;
                move-result-object v1
                invoke-virtual { v0, v1 }, Landroid/app/Activity;->setPictureInPictureParams(Landroid/app/PictureInPictureParams;)V
                :skip_pip_on
                nop
            """.trimIndent(),
        )

        hideMethod.addInstructions(
            0,
            """
                iget-object v0, p0, $controllerType->${playerViewField.name}:$playerViewType
                if-eqz v0, :skip_pip_off
                iget-object v0, p0, $controllerType->${controllerActivityField.name}:${controllerActivityField.type}
                if-eqz v0, :skip_pip_off
                new-instance v1, Landroid/app/PictureInPictureParams${'$'}Builder;
                invoke-direct { v1 }, Landroid/app/PictureInPictureParams${'$'}Builder;-><init>()V
                const/4 v2, 0x0
                invoke-virtual { v1, v2 }, Landroid/app/PictureInPictureParams${'$'}Builder;->setAutoEnterEnabled(Z)Landroid/app/PictureInPictureParams${'$'}Builder;
                move-result-object v1
                invoke-virtual { v1 }, Landroid/app/PictureInPictureParams${'$'}Builder;->build()Landroid/app/PictureInPictureParams;
                move-result-object v1
                invoke-virtual { v0, v1 }, Landroid/app/Activity;->setPictureInPictureParams(Landroid/app/PictureInPictureParams;)V
                :skip_pip_off
                nop
            """.trimIndent(),
        )
    }
}
