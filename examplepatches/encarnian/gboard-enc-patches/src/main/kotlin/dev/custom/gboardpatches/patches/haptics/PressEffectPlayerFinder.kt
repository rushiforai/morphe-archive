package dev.custom.gboardpatches.patches.haptics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Matches PressEffectPlayerImpl's haptic-only play method (`d(View, int)V`)
 * via its permanent Android Trace section marker.
 */
internal object PressEffectPlayerHapticFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "I"),
    strings = listOf("PressEffectPlayerImpl.performBasicTapEffect")
)

/**
 * Resolved bytecode signatures for Gboard's native PressEffectPlayer module.
 */
data class PressEffectPlayerBindings(
    val getterClass: String,
    val getterMethod: String,
    val playerInterface: String,
    val playHapticMethod: String,
    val performDirectHapticMethod: String?,
    val isHapticEnabledMethod: String?,
    val vibrateDurationMethod: String?
)

/**
 * Resolved bytecode signatures for reading keyCode from ActionDef -> KeyData.
 */
data class ActionDefKeyCodeBindings(
    val getKeyDataMethod: String,
    val keyDataClass: String,
    val keyCodeField: String
)

object PressEffectPlayerFinder {

    private const val ACTION_DEF_TYPE = "Lcom/google/android/libraries/inputmethod/metadata/ActionDef;"
    private const val SOFT_KEY_VIEW_TYPE = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;"

    /**
     * Dynamically locates the field storing `SoftKeyView` in PointerTracker
     * (`m` in 18.0.3, `n` in 18.8.3).
     */
    fun findSoftKeyViewFieldName(ownerClass: MutableClass): String {
        return ownerClass.fields.firstOrNull { it.type == SOFT_KEY_VIEW_TYPE }?.name
            ?: error("SoftKeyView field not found on ${ownerClass.type}")
    }

    /**
     * Dynamically resolves `ActionDef.getKeyData()` (`b()Lpnu;` / `b()Lqey;`) and
     * `KeyData.keyCode` (`c:I`) directly from the repeat-dispatch method's own bytecode.
     */
    fun findActionDefKeyCodeBindings(repeatMethod: Method): ActionDefKeyCodeBindings {
        val instrs = repeatMethod.implementation?.instructions?.toList()
            ?: error("No implementation in repeat dispatch method ${repeatMethod.name}")

        var getKeyDataMethod: String? = null
        var keyDataClass: String? = null
        var keyCodeField: String? = null

        for (ins in instrs) {
            if (ins is ReferenceInstruction) {
                if (getKeyDataMethod == null && ins.opcode == Opcode.INVOKE_VIRTUAL) {
                    val mr = ins.reference as? MethodReference
                    if (mr != null &&
                        mr.definingClass == ACTION_DEF_TYPE &&
                        mr.parameterTypes.isEmpty() &&
                        mr.returnType.startsWith("L")
                    ) {
                        getKeyDataMethod = mr.name
                        keyDataClass = mr.returnType
                    }
                } else if (keyDataClass != null && keyCodeField == null && ins.opcode == Opcode.IGET) {
                    val fr = ins.reference as? FieldReference
                    if (fr != null && fr.definingClass == keyDataClass && fr.type == "I") {
                        keyCodeField = fr.name
                    }
                }
            }
        }

        return ActionDefKeyCodeBindings(
            getKeyDataMethod = getKeyDataMethod
                ?: error("Could not resolve ActionDef.getKeyData() from ${repeatMethod.name}"),
            keyDataClass = keyDataClass
                ?: error("Could not resolve KeyData class from ${repeatMethod.name}"),
            keyCodeField = keyCodeField
                ?: error("Could not resolve KeyData.keyCode field from ${repeatMethod.name}")
        )
    }

    /**
     * Dynamically discovers Gboard's native `PressEffectPlayer` interface, implementation,
     * haptic-only play method (`d(View, int)`), haptic-enabled check (`h()Z`),
     * custom duration vibrate method (`f(int)`), and static getter (`phk.a()` / `pxk.a()`).
     */
    fun findPressEffectPlayer(
        context: BytecodePatchContext,
        ownerClass: MutableClass
    ): PressEffectPlayerBindings? {
        val match = with(context) { PressEffectPlayerHapticFingerprint.matchOrNull() }
            ?: return findFallbackFromPointerTracker(ownerClass)

        val implClass: ClassDef = match.classDef
        val implPlayMethod: Method = match.method
        val playHapticMethodName = implPlayMethod.name

        // 2. Find the PressEffectPlayer interface implemented by implClass that declares playHapticMethod(View, I)V
        val playerInterfaceDef = implClass.interfaces.firstNotNullOfOrNull { ifaceType ->
            val iface = context.classDefByOrNull(ifaceType) ?: return@firstNotNullOfOrNull null
            val declaresPlay = iface.methods.any { m ->
                m.name == playHapticMethodName &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString() == "Landroid/view/View;" &&
                    m.parameterTypes[1].toString() == "I"
            }
            if (declaresPlay) iface else null
        } ?: return findFallbackFromPointerTracker(ownerClass)

        val playerInterfaceType = playerInterfaceDef.type

        // 3. Discover isHapticEnabled()Z (called after performHapticTextHandleEffect) and
        //    vibrateDuration(I)V (called after performBasicTapEffect) inside implPlayMethod
        var isHapticEnabledMethod: String? = null
        var vibrateDurationMethod: String? = null
        var section: String? = null

        for (ins in implPlayMethod.implementation?.instructions ?: emptyList()) {
            if (ins is ReferenceInstruction) {
                val ref = ins.reference
                if (ref is StringReference) {
                    if (ref.string.startsWith("PressEffectPlayerImpl.")) {
                        section = ref.string
                    }
                } else if (ins.opcode == Opcode.INVOKE_VIRTUAL && ref is MethodReference && ref.definingClass == implClass.type) {
                    if (section == "PressEffectPlayerImpl.performHapticTextHandleEffect" &&
                        isHapticEnabledMethod == null &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == "Z" &&
                        playerInterfaceDef.methods.any {
                            it.name == ref.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
                        }
                    ) {
                        isHapticEnabledMethod = ref.name
                    } else if (section == "PressEffectPlayerImpl.performBasicTapEffect" &&
                        vibrateDurationMethod == null &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "I" &&
                        ref.returnType == "V" &&
                        playerInterfaceDef.methods.any {
                            it.name == ref.name &&
                                it.parameterTypes.size == 1 &&
                                it.parameterTypes[0].toString() == "I" &&
                                it.returnType == "V"
                        }
                    ) {
                        vibrateDurationMethod = ref.name
                    }
                }
            }
        }

        // 3b. Discover performDirectHapticMethod (e(View, int)V): gated by vibrate toggle WITHOUT
        //     Gboard's slider-must-be-default veto, calls View.performHapticFeedback(I)Z directly.
        val performDirectHapticMethod = implClass.methods.firstOrNull { m ->
            m.name != playHapticMethodName &&
                m.returnType == "V" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == "Landroid/view/View;" &&
                m.parameterTypes[1].toString() == "I" &&
                playerInterfaceDef.methods.any { ifaceM ->
                    ifaceM.name == m.name &&
                        ifaceM.returnType == "V" &&
                        ifaceM.parameterTypes.size == 2 &&
                        ifaceM.parameterTypes[0].toString() == "Landroid/view/View;" &&
                        ifaceM.parameterTypes[1].toString() == "I"
                } &&
                m.implementation?.instructions?.let { instrs ->
                    val callsPerformHaptic = instrs.any { ins ->
                        ins.opcode == Opcode.INVOKE_VIRTUAL &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                                mr.definingClass == "Landroid/view/View;" &&
                                    mr.name == "performHapticFeedback"
                            } == true
                    }
                    val hasTraceString = instrs.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string
                            ?.startsWith("PressEffectPlayerImpl.") == true
                    }
                    callsPerformHaptic && !hasTraceString
                } == true
        }?.name

        // 4. Find static getter ()playerInterfaceType (first scan PointerTracker, then all classes)
        val getter = findStaticGetterInClass(ownerClass, playerInterfaceType)
            ?: findStaticGetterGlobal(context, playerInterfaceType)
            ?: return null

        return PressEffectPlayerBindings(
            getterClass = getter.first,
            getterMethod = getter.second,
            playerInterface = playerInterfaceType,
            playHapticMethod = playHapticMethodName,
            performDirectHapticMethod = performDirectHapticMethod,
            isHapticEnabledMethod = isHapticEnabledMethod,
            vibrateDurationMethod = vibrateDurationMethod
        )
    }

    private fun findStaticGetterInClass(ownerClass: MutableClass, playerInterfaceType: String): Pair<String, String>? {
        for (method in ownerClass.methods) {
            val instrs = method.implementation?.instructions ?: continue
            for (ins in instrs) {
                if (ins.opcode == Opcode.INVOKE_STATIC && ins is ReferenceInstruction) {
                    val mr = ins.reference as? MethodReference ?: continue
                    if (mr.returnType == playerInterfaceType && mr.parameterTypes.isEmpty()) {
                        return mr.definingClass to mr.name
                    }
                }
            }
        }
        return null
    }

    private fun findStaticGetterGlobal(context: BytecodePatchContext, playerInterfaceType: String): Pair<String, String>? {
        var found: Pair<String, String>? = null
        context.classDefForEach { cls ->
            if (found != null) return@classDefForEach
            for (m in cls.methods) {
                if ((m.accessFlags and AccessFlags.STATIC.value) == 0) continue
                if (m.returnType != playerInterfaceType || m.parameterTypes.isNotEmpty()) continue
                val instrs = m.implementation?.instructions ?: continue
                val readsAtomicRef = instrs.any { ins ->
                    ins.opcode == Opcode.SGET_OBJECT &&
                        ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let { fr ->
                            fr.definingClass == playerInterfaceType &&
                                fr.type == "Ljava/util/concurrent/atomic/AtomicReference;"
                        } == true
                }
                if (readsAtomicRef) {
                    found = cls.type to m.name
                    return@classDefForEach
                }
            }
        }
        return found
    }

    private fun findFallbackFromPointerTracker(ownerClass: MutableClass): PressEffectPlayerBindings? {
        for (method in ownerClass.methods) {
            val instructions = method.implementation?.instructions?.toList() ?: continue
            for (i in instructions.indices) {
                val inst = instructions[i]
                if (inst.opcode == Opcode.INVOKE_INTERFACE) {
                    val methodRef = (inst as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val paramTypes = methodRef.parameterTypes.map { it.toString() }
                    if (paramTypes.size == 2 &&
                        paramTypes[0] == "Landroid/view/View;" &&
                        paramTypes[1] == "I" &&
                        methodRef.returnType == "V"
                    ) {
                        val playerInterface = methodRef.definingClass
                        val playMethod = methodRef.name
                        for (j in (i - 1) downTo 0) {
                            val prevInst = instructions[j]
                            if (prevInst.opcode == Opcode.INVOKE_STATIC) {
                                val prevRef = (prevInst as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                                if (prevRef.returnType == playerInterface && prevRef.parameterTypes.isEmpty()) {
                                    return PressEffectPlayerBindings(
                                        getterClass = prevRef.definingClass,
                                        getterMethod = prevRef.name,
                                        playerInterface = playerInterface,
                                        playHapticMethod = playMethod,
                                        performDirectHapticMethod = null,
                                        isHapticEnabledMethod = null,
                                        vibrateDurationMethod = null
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        return null
    }
}
