package app.dabrogost.patches.twitch.player

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.constStrings
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.indexOfFirstInsn
import app.dabrogost.patches.twitch.common.methodRef
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val UI_FILTER_HELPERS_TYPE = "Lapp/dabrogost/extension/twitch/ui/UiFilterHelpers;"

internal fun BytecodePatchContext.enableRnOverlayHideFlag(getterName: String) {
    val helpersClass = mutableClassDefBy(UI_FILTER_HELPERS_TYPE)
    replaceMethodBody(
        targetClass = helpersClass,
        methodName = getterName,
        localsCount = 1,
        smaliBody = """
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
    )
}

internal val rnPlayerOverlayBasePatch = bytecodePatch {
    compatibleWith(TWITCH_COMPATIBILITY)
    extendWith("extensions/twitch.mpe")

    execute {
        val baseViewManager = mutableClassDefByOrNull(
            "Lcom/facebook/react/uimanager/BaseViewManager;",
        ) ?: throw PatchException("React Native BaseViewManager not found")
        val setTestIdMethod = baseViewManager.methods.firstOrNull { m ->
            m.name == "setTestId" &&
                m.parameters.size == 2 &&
                m.parameters[0].type == "Landroid/view/View;" &&
                m.parameters[1].type == "Ljava/lang/String;" &&
                m.returnType == "V"
        } ?: throw PatchException("BaseViewManager.setTestId(View, String) not found")
        val returnIdx = setTestIdMethod.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIdx < 0) {
            throw PatchException("RETURN_VOID missing in BaseViewManager.setTestId")
        }
        setTestIdMethod.addInstructions(
            returnIdx,
            "invoke-static/range {p1 .. p2}, $UI_FILTER_HELPERS_TYPE->onRnViewTestId(Landroid/view/View;Ljava/lang/String;)V",
        )
    }
}

internal data class LiveOverlaySymbols(
    val overlayClass: MutableClass,
    val ctor: MutableMethod,
    val renderMethod: MutableMethod,
    val bindingField: Field,
    val castEnabledField: Field,
    val createClipBindingField: FieldReference,
    val castBindingField: FieldReference,
    val shareBindingField: FieldReference,
)

internal data class SeekableOverlaySymbols(
    val viewDelegateClass: MutableClass,
    val viewDelegateCtor: MutableMethod,
    val presenterClass: MutableClass,
    val createClipField: FieldReference,
    val castField: FieldReference,
    val updateCastMethod: MutableMethod,
)

internal object PlayerOverlayResolver {
    fun resolveLiveOverlay(ctx: BytecodePatchContext): LiveOverlaySymbols {
        val overlayClass = ctx.findSingleClass("LivePlayerOverlayViewDelegate (Lbyx;)") { cls ->
            cls.superclass == "Ltv/twitch/android/core/mvp/viewdelegate/RxViewDelegate;" &&
                cls.fields.count { it.type == "Landroidx/compose/ui/platform/ComposeView;" } == 2 &&
                cls.fields.count { it.type == "Z" } == 1 &&
                cls.methods.any { m ->
                    m.name == "<init>" &&
                        m.parameters.size == 3 &&
                        m.implementation?.instructions?.let { insns ->
                            insns.any { ins ->
                                ins.opcode == Opcode.CHECK_CAST &&
                                    ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                                    "Landroidx/mediarouter/app/MediaRouteButton;"
                            } && insns.any { ins ->
                                ins.opcode == Opcode.INVOKE_VIRTUAL &&
                                    ins.methodRef()?.let {
                                        it.definingClass == "Ltv/twitch/android/core/ui/kit/primitives/Button;" &&
                                            it.name == "setOnClickListener"
                                    } == true
                            }
                        } == true
                }
        }
        val ctor = overlayClass.methods.first { it.name == "<init>" && it.parameters.size == 3 }
        val renderMethod = overlayClass.methods.firstOrNull { m ->
            m.parameters.size == 1 &&
                m.parameters[0].type == "Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;" &&
                m.returnType == "V"
        } ?: throw PatchException("render(ViewDelegateState) not found on ${overlayClass.type}")

        val bindingType = ctor.parameters[0].type
        val bindingField = overlayClass.fields.firstOrNull { it.type == bindingType }
            ?: throw PatchException("Binding field of type $bindingType not found on ${overlayClass.type}")
        val castEnabledField = overlayClass.fields.firstOrNull { it.type == "Z" }
            ?: throw PatchException("castEnabled boolean field not found on ${overlayClass.type}")

        val ctorInsns = ctor.instructions
        var clipField: FieldReference? = null
        var castField: FieldReference? = null
        val imageViewFields = mutableListOf<FieldReference>()

        for (i in 0 until ctorInsns.size - 1) {
            val ins = ctorInsns[i]
            val next = ctorInsns[i + 1]
            if (ins.opcode == Opcode.IGET_OBJECT && next.opcode == Opcode.CHECK_CAST) {
                val fRef = ins.fieldRef() ?: continue
                if (fRef.definingClass != bindingType) continue
                val castType = ((next as ReferenceInstruction).reference as? TypeReference)?.type ?: continue
                when (castType) {
                    "Landroidx/compose/ui/platform/ComposeView;" -> {
                        if (clipField == null) clipField = fRef
                    }
                    "Landroidx/mediarouter/app/MediaRouteButton;" -> {
                        if (castField == null) castField = fRef
                    }
                    "Landroid/widget/ImageView;" -> {
                        imageViewFields += fRef
                    }
                }
            }
        }

        if (clipField == null) {
            throw PatchException("Create Clip binding field not found in ${overlayClass.type}.<init>")
        }
        if (castField == null) {
            throw PatchException("Cast binding field not found in ${overlayClass.type}.<init>")
        }
        // In Lbyx.<init>, the 5 ImageView fields in order are:
        // [0]=collapse(f), [1]=audioOnly(e), [2]=popout(n), [3]=share(s), [4]=settings(r).
        if (imageViewFields.size < 5) {
            throw PatchException("Expected >=5 ImageView binding fields in ${overlayClass.type}.<init>, found ${imageViewFields.size}")
        }
        val shareField = imageViewFields[3]

        return LiveOverlaySymbols(
            overlayClass = overlayClass,
            ctor = ctor,
            renderMethod = renderMethod,
            bindingField = bindingField,
            castEnabledField = castEnabledField,
            createClipBindingField = clipField,
            castBindingField = castField,
            shareBindingField = shareField,
        )
    }

    fun resolveSeekableOverlay(ctx: BytecodePatchContext): SeekableOverlaySymbols {
        val viewDelegateClass = ctx.findSingleClass("SeekableOverlayViewDelegate") { cls ->
            cls.superclass == "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;" &&
                cls.fields.any { it.type == "Landroidx/mediarouter/app/MediaRouteButton;" } &&
                cls.fields.any { it.type == "Ltv/twitch/android/core/ui/kit/primitives/Button;" } &&
                cls.fields.count { it.type == "Landroidx/compose/ui/platform/ComposeView;" } >= 2
        }
        val ctor = viewDelegateClass.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("Constructor not found on ${viewDelegateClass.type}")
        val firstClipPutIdx = ctor.indexOfFirstInsn("create_clip_button_compose_view IPUT_OBJECT") { ins ->
            ins.opcode == Opcode.IPUT_OBJECT &&
                ins.fieldRef()?.let {
                    it.definingClass == viewDelegateClass.type &&
                        it.type == "Landroidx/compose/ui/platform/ComposeView;"
                } == true
        }
        val createClipField = ctor.instructions[firstClipPutIdx].fieldRef()
            ?: throw PatchException("Create Clip field ref missing on ${viewDelegateClass.type}")
        val castFieldDef = viewDelegateClass.fields.first { it.type == "Landroidx/mediarouter/app/MediaRouteButton;" }
        val updateCastMethod = viewDelegateClass.methods.firstOrNull { m ->
            m.parameters.isEmpty() &&
                m.returnType == "V" &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.IGET_OBJECT &&
                        ins.fieldRef()?.let {
                            it.definingClass == viewDelegateClass.type && it.name == castFieldDef.name
                        } == true
                } == true
        } ?: throw PatchException("Cast visibility update method not found on ${viewDelegateClass.type}")
        val castFieldRef = updateCastMethod.instructions
            .first { ins ->
                ins.opcode == Opcode.IGET_OBJECT &&
                    ins.fieldRef()?.let {
                        it.definingClass == viewDelegateClass.type && it.name == castFieldDef.name
                    } == true
            }.fieldRef()!!

        val presenterClass = ctx.findSingleClass("SeekableOverlayPresenter (Lyvy;)") { cls ->
            cls.methods.any { m ->
                m.name == "<init>" &&
                    m.constStrings().any { it.contains("SeekableOverlayPresenter") }
            }
        }

        return SeekableOverlaySymbols(
            viewDelegateClass = viewDelegateClass,
            viewDelegateCtor = ctor,
            presenterClass = presenterClass,
            createClipField = createClipField,
            castField = castFieldRef,
            updateCastMethod = updateCastMethod,
        )
    }

    /**
     * Finds the IGET_BOOLEAN inside Lbyx->v()'s visible branch that determines visibility for the
     * given Lgt6 binding field (e.g. share_button or create_clip_text_button).
     */
    fun findVisibleBranchFlagIdx(
        renderMethod: MutableMethod,
        targetBindingField: FieldReference,
    ): Int {
        // The visible branch starts right after the INSTANCE_OF check on the controls model (Lnwt;).
        val insns = renderMethod.instructions
        val visibleBranchStart = renderMethod.indexOfFirstInsn("visible controls branch INSTANCE_OF") { ins ->
            ins.opcode == Opcode.INSTANCE_OF
        }
        val fieldReadIdx = renderMethod.indexOfFirstInsn(
            "read ${targetBindingField.definingClass}->${targetBindingField.name} in visible branch",
            startIndex = visibleBranchStart,
        ) { ins ->
            ins.opcode == Opcode.IGET_OBJECT &&
                ins.fieldRef()?.let {
                    it.definingClass == targetBindingField.definingClass && it.name == targetBindingField.name
                } == true
        }
        val flagIdx = renderMethod.indexOfFirstInsn(
            "visibility boolean after ${targetBindingField.name}",
            startIndex = fieldReadIdx + 1,
        ) { ins ->
            ins.opcode == Opcode.IGET_BOOLEAN
        }
        if (flagIdx - fieldReadIdx > 4) {
            throw PatchException(
                "Unexpected distance (${flagIdx - fieldReadIdx}) between ${targetBindingField.name} read and visibility boolean in ${renderMethod.definingClass}->${renderMethod.name}",
            )
        }
        return flagIdx
    }
}
