// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/CustomTabIconsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Zero-scratch-register custom & outlined tab icon swapper on TabBarPresenter

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_W3_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.jumpTargets
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val DRAWABLE_TYPE = "Landroid/graphics/drawable/Drawable;"

@Suppress("unused")
val customTabIconsPatch = bytecodePatch(
    name = "Custom & outlined tab icons",
    description = "Hooks TabBarPresenter.createRenderInfo so each bottom navigation tab can display custom PNG or outlined icons without touching any extra local registers. [Toggle in Settings: Restart]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CUSTOM_TAB_ICONS)
        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation != null && "TabBarPresenter.createRenderInfo" in m.stringConstants()) {
                    target = cls.type to m.hookId()
                    break
                }
            }
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger customTabIcons: Could not locate TabBarPresenter.createRenderInfo")

        val mutCls = mutableClassDefBy(clsType)
        val m = mutCls.methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val targets = m.jumpTargets()

        // Derive <Holder> from <init>(<Holder>, String, String, Z)V
        var holderType: String? = null
        for (ins in code) {
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.name == "<init>" && ref.parameterTypes.size == 4 &&
                ref.parameterTypes[0].toString().startsWith("L") &&
                ref.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                ref.parameterTypes[2].toString() == "Ljava/lang/String;" &&
                ref.parameterTypes[3].toString() == "Z"
            ) {
                holderType = ref.parameterTypes[0].toString()
                break
            }
        }
        val hType = holderType
            ?: throw PatchException("Messenger customTabIcons: Could not derive tab icon holder type")

        val sites = mutableListOf<Triple<Int, Int, String>>() // (index, drawReg, tabKey)
        for (i in code.indices) {
            if (i in targets) continue
            val ins = code[i]
            if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
            val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: continue
            if (ref.returnType != hType || ref.parameterTypes.firstOrNull()?.toString() != DRAWABLE_TYPE) continue
            val drawReg = ins.invokeRegisters().firstOrNull() ?: continue

            // Scan backward for nearest *TabContentImplementation; reference to infer tab key
            var key = "tab_$i"
            for (b in (i - 1) downTo maxOf(0, i - 45)) {
                val r = (code[b] as? ReferenceInstruction)?.reference
                val typeStr = when (r) {
                    is TypeReference -> r.type
                    is FieldReference -> r.definingClass
                    is MethodReference -> r.definingClass
                    else -> null
                } ?: continue
                if (typeStr.endsWith("TabContentImplementation;")) {
                    val simple = typeStr.substringAfterLast('/').removeSuffix("TabContentImplementation;").lowercase()
                    if (simple.isNotEmpty()) {
                        key = simple
                        break
                    }
                }
            }
            sites.add(Triple(i, drawReg, key))
        }
        if (sites.isEmpty()) {
            throw PatchException("Messenger customTabIcons: Found 0 Drawable->Holder icon build sites")
        }

        val synthMethods = LinkedHashMap<String, String>() // key -> methodName
        for ((idx, drawReg, key) in sites.sortedByDescending { it.first }) {
            val safeKey = key.replace(Regex("[^a-z0-9_]"), "_")
            val helperName = synthMethods.getOrPut(safeKey) {
                val name = "zaxorTabIcon_$safeKey"
                if (mutCls.methods.none { it.name == name }) {
                    val impl = MutableMethodImplementation(3)
                    val helper = ImmutableMethod(
                        clsType,
                        name,
                        listOf(ImmutableMethodParameter(DRAWABLE_TYPE, null, null)),
                        DRAWABLE_TYPE,
                        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                        null,
                        null,
                        impl,
                    ).toMutable()
                    helper.addInstructions(
                        0,
                        """
                            const-string v0, "$safeKey"
                            invoke-static {p0, v0}, $APPEARANCE_W3_CLASS->customizeTabIcon($DRAWABLE_TYPE Ljava/lang/String;)$DRAWABLE_TYPE
                            move-result-object v0
                            return-object v0
                        """.trimIndent().replace("$DRAWABLE_TYPE Ljava/lang/String;", "${DRAWABLE_TYPE}Ljava/lang/String;"),
                    )
                    mutCls.methods.add(helper)
                }
                name
            }
            m.addInstructions(
                idx,
                """
                    invoke-static/range {v$drawReg .. v$drawReg}, $clsType->$helperName($DRAWABLE_TYPE)$DRAWABLE_TYPE
                    move-result-object v$drawReg
                """.trimIndent(),
            )
        }
    }
}
