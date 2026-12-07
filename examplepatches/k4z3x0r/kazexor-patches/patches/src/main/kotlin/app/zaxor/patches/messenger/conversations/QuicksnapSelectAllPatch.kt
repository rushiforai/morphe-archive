// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/QuicksnapSelectAllPatch.kt
// Kotlin / Morphe Patcher 2.7 / 1-tap Select All & Clear All (with auto-pagination) for Quicksnap audience pickers

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.QUICKSNAP_AUDIENCE_PICKER_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.QUICKSNAP_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.QUICKSNAP_LIST_EDITOR_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.indexAfterSuperCall
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val MIG_COLOR_SCHEME = "Lcom/facebook/mig/scheme/interfaces/MigColorScheme;"
private const val KOTLIN_FN0 = "Lkotlin/jvm/functions/Function0;"
private const val KOTLIN_FN3 = "Lkotlin/jvm/functions/Function3;"

@Suppress("unused")
val quicksnapSelectAllPatch = bytecodePatch(
    name = "Quicksnap Select All recipients",
    description = "Adds a 1-tap draggable ✓ Select All / Clear All pill (with automatic multi-page loading) to both Quicksnap Audience Picker and Audience List Editor so you can select all friends at once instead of tapping each person one by one. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.QUICKSNAP_SELECT_ALL)

        // 1) Structurally discover the obfuscated friend row class (e.g. X.L8D) and its selected boolean field (e.g. A06)
        //    from MsgrQuicksnapListEditorFragment.onCreate (which checks instanceof L8D and reads l8d.A06).
        var discoveredRowFqcn: String? = null
        var discoveredSelectedField: String? = null
        classDefByOrNull(QUICKSNAP_LIST_EDITOR_CLASS)?.let { listEditorCls ->
            val onCreate = listEditorCls.methods.firstOrNull { m ->
                m.name == "onCreate" &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/os/Bundle;") &&
                    m.implementation != null
            }
            if (onCreate != null) {
                val insns = onCreate.implementation!!.instructions.toList()
                val rowDescriptor = insns.firstNotNullOfOrNull { ins ->
                    if (ins.opcode != Opcode.INSTANCE_OF) return@firstNotNullOfOrNull null
                    val typeRef = (ins as? ReferenceInstruction)?.reference as? TypeReference ?: return@firstNotNullOfOrNull null
                    if (typeRef.type.startsWith("LX/")) typeRef.type else null
                }
                if (rowDescriptor != null) {
                    discoveredSelectedField = insns.firstNotNullOfOrNull { ins ->
                        if (ins.opcode != Opcode.IGET_BOOLEAN) return@firstNotNullOfOrNull null
                        val fRef = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
                        if (fRef.definingClass == rowDescriptor) fRef.name else null
                    }
                    discoveredRowFqcn = rowDescriptor.removePrefix("L").removeSuffix(";").replace('/', '.')
                }
            }
        }

        // 2) Structurally discover the shared audience list Litho component constructor (C1919L3i.<init>)
        //    invoked by MsgrQuicksnapAudiencePickerFragment.onCreateView.
        val pickerCls = classDefByOrNull(QUICKSNAP_AUDIENCE_PICKER_CLASS)
            ?: throw PatchException("Messenger quicksnapSelectAll: Missing $QUICKSNAP_AUDIENCE_PICKER_CLASS")

        val pickerOnCreateView = pickerCls.methods.firstOrNull { m ->
            m.name == "onCreateView" && m.implementation != null
        } ?: throw PatchException("Messenger quicksnapSelectAll: Missing onCreateView on $QUICKSNAP_AUDIENCE_PICKER_CLASS")

        val componentInitRef = pickerOnCreateView.implementation!!.instructions.firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.INVOKE_DIRECT && ins.opcode != Opcode.INVOKE_DIRECT_RANGE) {
                return@firstNotNullOfOrNull null
            }
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
            if (ref.name != "<init>") return@firstNotNullOfOrNull null
            val params = ref.parameterTypes.map { it.toString() }
            if (params.size < 12) return@firstNotNullOfOrNull null
            val hasSession = FB_USER_SESSION in params
            val hasScheme = MIG_COLOR_SCHEME in params
            val fn3Count = params.count { it == KOTLIN_FN3 }
            val fn0Count = params.count { it == KOTLIN_FN0 }
            val trailing4 = params.takeLast(4)
            val hasFourTrailingFlows = trailing4.size == 4 && trailing4.toSet().size == 1
            if (hasSession && hasScheme && fn3Count == 1 && fn0Count >= 4 && hasFourTrailingFlows) ref else null
        } ?: throw PatchException("Messenger quicksnapSelectAll: Could not locate shared audience Litho component constructor")

        val componentCls = mutableClassDefBy(componentInitRef.definingClass)

        // Structurally discover isSearchMode boolean field (e.g. C1454KtJ.A0C) from componentCls.render (first IGET_BOOLEAN on an LX/ state class)
        val discoveredSearchModeField = componentCls.methods.firstOrNull { m ->
            m.name == "render" && m.implementation != null
        }?.implementation?.instructions?.firstNotNullOfOrNull { ins ->
            if (ins.opcode != Opcode.IGET_BOOLEAN) return@firstNotNullOfOrNull null
            val fRef = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
            if (fRef.definingClass.startsWith("LX/")) fRef.name else null
        }

        if (discoveredRowFqcn != null && discoveredSelectedField != null) {
            val appOnCreate = ensureMessengerLifecycleHooked()
            if (appOnCreate.localRegisterCount() >= 1) {
                val packed = buildString {
                    append(discoveredRowFqcn).append('|').append(discoveredSelectedField)
                    if (!discoveredSearchModeField.isNullOrEmpty()) {
                        append('|').append(discoveredSearchModeField)
                    }
                }
                appOnCreate.addInstructions(
                    0,
                    """
                        const-string v0, "$packed"
                        invoke-static {v0}, $QUICKSNAP_CLASS->registerAudienceRowMetaPacked(Ljava/lang/String;)V
                    """.trimIndent(),
                )
            }
        }

        val initMethod = componentCls.methods.firstOrNull { m ->
            m.name == "<init>" &&
                m.parameterTypes.map { it.toString() } == componentInitRef.parameterTypes.map { it.toString() } &&
                m.implementation != null
        } ?: throw PatchException("Messenger quicksnapSelectAll: Missing implementation for ${componentInitRef.definingClass}.<init>")

        if (initMethod.localRegisterCount() < 5) {
            throw PatchException("Messenger quicksnapSelectAll: ${initMethod.hookId()} needs >= 5 local registers")
        }

        val params = initMethod.parameterTypes.map { it.toString() }
        // 1-based parameter indices (p0 is `this`)
        val fl0ParamIdx = params.size - 3 // 1st of last 4 StateFlows: main friend rows
        val fl1ParamIdx = params.size - 2 // 2nd of last 4 StateFlows: search friend rows
        val fl2ParamIdx = params.size - 1 // 3rd of last 4 StateFlows: uiState (contains isSearchMode)
        val fl3ParamIdx = params.size     // 4th of last 4 StateFlows: isLoadingMore
        val fn3ParamIdx = params.indexOf(KOTLIN_FN3) + 1
        val fn0Indices = params.indices.filter { params[it] == KOTLIN_FN0 }
        // Second-to-last Function0 (function7 -> C1919L3i.A0E -> C1899L2o.A05) is the onLoadMore pagination callback
        val loadMoreParamIdx = fn0Indices[fn0Indices.size - 2] + 1

        val fl0Reg = initMethod.parameterRegister(fl0ParamIdx)
        val fl1Reg = initMethod.parameterRegister(fl1ParamIdx)
        val fl2Reg = initMethod.parameterRegister(fl2ParamIdx)
        val fl3Reg = initMethod.parameterRegister(fl3ParamIdx)
        val fn3Reg = initMethod.parameterRegister(fn3ParamIdx)
        val loadMoreReg = initMethod.parameterRegister(loadMoreParamIdx)

        // Safe at index 0: v0..v4 are uninitialized scratch locals and p0 (`this`) is never touched before super.<init>()
        initMethod.addInstructions(
            0,
            """
                move-object/from16 v0, v$fl0Reg
                move-object/from16 v1, v$fl1Reg
                move-object/from16 v2, v$fl2Reg
                move-object/from16 v3, v$fl3Reg
                move-object/from16 v4, v$fn3Reg
                invoke-static {v0, v1, v2, v3, v4}, $QUICKSNAP_CLASS->bindAudiencePicker(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
                move-object/from16 v0, v$loadMoreReg
                invoke-static {v0}, $QUICKSNAP_CLASS->bindAudienceLoadMore(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 3) Attach draggable ✓ Select All / Clear All overlay on BOTH Audience Picker & List Editor fragments
        var uiHooked = 0
        for (fragClass in listOf(QUICKSNAP_AUDIENCE_PICKER_CLASS, QUICKSNAP_LIST_EDITOR_CLASS)) {
            val frag = mutableClassDefByOrNull(fragClass) ?: continue
            val onViewCreated = frag.methods.firstOrNull { m ->
                m.name == "onViewCreated" &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                    m.returnType == "V" &&
                    m.implementation != null
            } ?: continue
            // Insert right after super.onViewCreated(view, bundle), while p1 is still the untouched FrameLayout root view
            val insertIdx = onViewCreated.indexAfterSuperCall("onViewCreated")
            onViewCreated.addInstruction(
                insertIdx,
                "invoke-static/range {p0 .. p1}, $QUICKSNAP_CLASS->attachSelectAllOverlay(Ljava/lang/Object;Landroid/view/View;)V",
            )
            uiHooked++
        }

        if (uiHooked == 0) {
            throw PatchException("Messenger quicksnapSelectAll: Failed to hook onViewCreated on audience picker fragments")
        }
    }
}
