package app.morphe.patches.googlephotos.misc.engine

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.flags.SkottieFontLoaderDispatcherClassFingerprint
import app.morphe.patches.googlephotos.misc.flags.SkottieFontUriResolverFingerprint
import app.morphe.util.findMutableMethodOf
import app.morphe.util.returnEarly
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

/**
 * Internal dependency of GmsCore support: loads Google Sans story fonts locally/on-demand for
 * Skottie rendering because GmsCore does not serve Google Play Services' Downloadable Fonts.
 */
internal val storyFontsPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        val methodA = SkottieFontUriResolverFingerprint.methodOrNull
        if (methodA != null) {
            val mutableClass = mutableClassDefBy(methodA.definingClass)
            val methodB = mutableClass.methods.firstOrNull {
                it.returnType == "[B" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/net/Uri;"
            }

            val mutableMethodA = mutableClass.findMutableMethodOf(methodA)
            mutableMethodA.addInstructions(
                0,
                """
                invoke-static { p1 }, Lapp/morphe/extension/shared/patches/StoryFontResolver;->resolveFontUri(Ljava/lang/String;)Landroid/net/Uri;
                move-result-object v0
                return-object v0
                """.trimIndent(),
            )

            if (methodB != null) {
                val mutableMethodB = mutableClass.findMutableMethodOf(methodB)
                mutableMethodB.addInstructions(
                    0,
                    """
                    invoke-static { p1 }, Lapp/morphe/extension/shared/patches/StoryFontResolver;->readFontBytes(Landroid/net/Uri;)[B
                    move-result-object v0
                    return-object v0
                    """.trimIndent(),
                )
            }
        }

        // Safe lookup: 8.4.0+ refactored the 8-param dispatcher into coroutine methods.
        val methodLoaderQ =
            SkottieFontLoaderDispatcherClassFingerprint.classDefOrNull?.methods?.firstOrNull { method ->
                method.parameterTypes.size == 8 &&
                    method.parameterTypes[0] == "Landroid/content/Context;" &&
                    method.parameterTypes.any { it.contains("ConcurrentHashMap") } &&
                    method.returnType != "V"
            }
        if (methodLoaderQ != null) {
            val mutableClassQ = mutableClassDefBy(methodLoaderQ.definingClass)
            val mutableMethodQ = mutableClassQ.findMutableMethodOf(methodLoaderQ)

            val immediateFutureCall = methodLoaderQ.implementation?.instructions?.mapNotNull { inst ->
                if (inst is Instruction35c && inst.opcode == Opcode.INVOKE_STATIC) {
                    val ref = inst.reference as? MethodReference
                    if (ref != null && ref.parameterTypes.size == 1 && ref.returnType == methodLoaderQ.returnType) {
                        "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
                    } else null
                } else null
            }?.firstOrNull()

            if (immediateFutureCall != null) {
                val fontDescType = methodLoaderQ.parameterTypes[4].toString()
                val renderTargetType = methodLoaderQ.parameterTypes[6].toString()

                val targetEnumMethod = classDefByOrNull(renderTargetType)?.methods?.firstOrNull { m ->
                    if (m.parameterTypes.isNotEmpty() || !m.returnType.startsWith("L")) return@firstOrNull false
                    val retClass = classDefByOrNull(m.returnType) ?: return@firstOrNull false
                    retClass.superclass == "Ljava/lang/Enum;" &&
                        retClass.methods.any { rm ->
                            rm.name == "<clinit>" && rm.implementation?.instructions?.any { ins ->
                                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "THUMB"
                            } == true
                        }
                }?.name

                val fontDescClass = classDefByOrNull(fontDescType)
                val fontNameField = fontDescClass?.fields?.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/String;"
                }?.name
                val fontWeightField = fontDescClass?.fields?.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I"
                }?.name
                val fontItalicField = fontDescClass?.fields?.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Z"
                }?.name

                val resolverClass = mutableClassDefBy("Lapp/morphe/extension/shared/patches/StoryFontResolver;")
                fun bindFont(getter: String, value: String?) {
                    if (!value.isNullOrEmpty()) {
                        resolverClass.methods.firstOrNull { it.name == getter }?.returnEarly(value)
                    }
                }
                bindFont("getBoundRenderTargetEnumMethod", targetEnumMethod)
                bindFont("getBoundFontNameField", fontNameField)
                bindFont("getBoundFontWeightField", fontWeightField)
                bindFont("getBoundFontItalicField", fontItalicField)

                Logger.getLogger("StoryFontsPatch").info(
                    "Bound StoryFontResolver (target=$renderTargetType->$targetEnumMethod, desc=$fontDescType#$fontNameField,$fontWeightField,$fontItalicField)",
                )

                val implQ = mutableMethodQ.implementation
                val paramRegsQ = (if (AccessFlags.STATIC.isSet(mutableMethodQ.accessFlags)) 0 else 1) +
                    mutableMethodQ.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
                val totalRegsQ = implQ?.registerCount ?: 0
                val localsQ = totalRegsQ - paramRegsQ
                val hookSetup = when {
                    totalRegsQ < 16 -> "invoke-static { p0, p4, p6 }, Lapp/morphe/extension/shared/patches/StoryFontResolver;->resolveFontBytesForTarget(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;)[B"
                    localsQ >= 3 -> """
                        move-object/from16 v0, p0
                        move-object/from16 v1, p4
                        move-object/from16 v2, p6
                        invoke-static { v0, v1, v2 }, Lapp/morphe/extension/shared/patches/StoryFontResolver;->resolveFontBytesForTarget(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;)[B
                    """.trimIndent()
                    else -> {
                        Logger.getLogger("StoryFontsPatch").warning(
                            "Skipped StoryFontResolver hook in ${mutableMethodQ.definingClass}->${mutableMethodQ.name}: totalRegs=$totalRegsQ, locals=$localsQ",
                        )
                        null
                    }
                }
                if (hookSetup != null) {
                    mutableMethodQ.addInstructions(
                        0,
                        """
                        $hookSetup
                        move-result-object v0
                        if-eqz v0, :cond_skip_custom_font
                        invoke-static { v0 }, $immediateFutureCall
                        move-result-object v0
                        return-object v0
                        :cond_skip_custom_font
                        nop
                        """.trimIndent(),
                    )
                }
            }
        }

        setExtensionIsPatchIncluded("Lapp/morphe/extension/shared/patches/StoryFontResolver;")
    }
}
