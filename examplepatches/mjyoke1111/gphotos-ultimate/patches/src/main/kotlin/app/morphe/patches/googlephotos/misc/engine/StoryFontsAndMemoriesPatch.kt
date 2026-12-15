package app.morphe.patches.googlephotos.misc.engine

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.flags.MemoryViewBinderClinitFingerprint
import app.morphe.patches.googlephotos.misc.flags.SkottieFontLoaderDispatcherClassFingerprint
import app.morphe.patches.googlephotos.misc.flags.SkottieFontLoaderDispatcherFingerprint
import app.morphe.patches.googlephotos.misc.flags.SkottieFontUriResolverFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.ReturnVoidSafety
import app.morphe.util.findMutableMethodOf
import app.morphe.util.returnEarly
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

@Suppress("unused")
val storyFontsAndMemoriesPatch = bytecodePatch(
    name = "Story fonts & Memory carousel",
    description = "Fetches Google Sans story fonts on demand for Skottie rendering and enables the organic " +
        "scrapbook Memory carousel styling and typography.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch)

    execute {
        // 1. Fix Memory Style Font Loading
        val methodA = SkottieFontUriResolverFingerprint.methodOrNull
        if (methodA != null) {
            val mutableClass = mutableClassDefBy(methodA.definingClass)
            val methodB = mutableClass.methods.firstOrNull {
                it.returnType == "[B" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/net/Uri;"
            }

            // Patch font URI resolver: delegate to StoryFontResolver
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
                // Patch font data reader: delegate to StoryFontResolver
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

        val resolverType = "Lapp/morphe/extension/shared/patches/StoryFontResolver;"

        // No-arg method of the render target returning the enum that holds THUMB.
        fun findTargetEnumMethod(renderTargetType: String) =
            classDefByOrNull(renderTargetType)?.methods?.firstOrNull { m ->
                if (m.parameterTypes.isNotEmpty() || !m.returnType.startsWith("L")) return@firstOrNull false
                val retClass = classDefByOrNull(m.returnType) ?: return@firstOrNull false
                retClass.superclass == "Ljava/lang/Enum;" &&
                    retClass.methods.any { rm ->
                        rm.name == "<clinit>" && rm.implementation?.instructions?.any { ins ->
                            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "THUMB"
                        } == true
                    }
            }?.name

        // Dynamically bind StoryFontResolver target enum method and font descriptor fields.
        fun bindStoryFontResolver(fontDescType: String, renderTargetType: String) {
            val targetEnumMethod = findTargetEnumMethod(renderTargetType)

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

            val resolverClass = mutableClassDefBy(resolverType)
            fun bindFont(getter: String, value: String?) {
                if (!value.isNullOrEmpty()) {
                    resolverClass.methods.firstOrNull { it.name == getter }?.returnEarly(value)
                }
            }
            bindFont("getBoundRenderTargetEnumMethod", targetEnumMethod)
            bindFont("getBoundFontNameField", fontNameField)
            bindFont("getBoundFontWeightField", fontWeightField)
            bindFont("getBoundFontItalicField", fontItalicField)

            Logger.getLogger("StoryFontsAndMemoriesPatch").info(
                "Bound StoryFontResolver (target=$renderTargetType->$targetEnumMethod, desc=$fontDescType#$fontNameField,$fontWeightField,$fontItalicField)",
            )
        }

        // Up to 8.3 the font loader is a standalone dispatcher method; 8.4 inlined it into its callers.
        val methodLoaderQ = runCatching { SkottieFontLoaderDispatcherFingerprint.methodOrNull }.getOrNull()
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
                // Font descriptor is p4, render target is p6
                bindStoryFontResolver(
                    methodLoaderQ.parameterTypes[4].toString(),
                    methodLoaderQ.parameterTypes[6].toString(),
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
                        Logger.getLogger("StoryFontsAndMemoriesPatch").warning(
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
        } else {
            // The callers look up cached font bytes through a static ([B) helper taking the font
            // descriptor as its third argument and the resolved-fonts map last. Override its result
            // at every call site, where the render target is still available as a parameter.
            val renderGraphType = SkottieFontLoaderDispatcherClassFingerprint.methodOrNull?.definingClass
            val renderGraphClass = renderGraphType?.let { mutableClassDefBy(it) }
            val cacheLookup = renderGraphClass?.methods?.firstOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "[B" &&
                    it.parameterTypes.size == 5 &&
                    it.parameterTypes.all { type -> type.startsWith("L") } &&
                    it.parameterTypes[4].toString().endsWith("/ConcurrentHashMap;")
            }
            var hooked = 0
            if (renderGraphClass != null && cacheLookup != null) {
                var boundTargetType: String? = null
                renderGraphClass.methods.toList().forEach { caller ->
                    val instructions = caller.implementation?.instructions?.toList() ?: return@forEach
                    val callSites = instructions.indices.filter { i ->
                        val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
                        instructions[i].opcode.let { it == Opcode.INVOKE_STATIC || it == Opcode.INVOKE_STATIC_RANGE } &&
                            ref != null && ref.definingClass == renderGraphType && ref.name == cacheLookup.name &&
                            ref.parameterTypes.map { it.toString() } == cacheLookup.parameterTypes.map { it.toString() } && ref.returnType == "[B" &&
                            instructions.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
                    }
                    if (callSites.isEmpty()) return@forEach

                    val isStatic = AccessFlags.STATIC.isSet(caller.accessFlags)
                    val targetIndex = caller.parameterTypes.indexOfFirst { findTargetEnumMethod(it.toString()) != null }
                    if (targetIndex < 0) {
                        Logger.getLogger("StoryFontsAndMemoriesPatch").warning(
                            "Skipped StoryFontResolver hook in ${caller.definingClass}->${caller.name}: no render target parameter",
                        )
                        return@forEach
                    }
                    val targetType = caller.parameterTypes[targetIndex].toString()
                    val targetReg = (if (isStatic) 0 else 1) +
                        caller.parameterTypes.take(targetIndex).sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
                    val paramWords = (if (isStatic) 0 else 1) +
                        caller.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
                    val targetAbsReg = caller.implementation!!.registerCount - paramWords + targetReg
                    // The render target is read from its parameter register, so it must never be reassigned.
                    val targetReassigned = instructions.any { ins ->
                        val reg = (ins as? OneRegisterInstruction)?.registerA ?: return@any false
                        (ins.opcode.setsRegister() && reg == targetAbsReg) ||
                            (ins.opcode.setsWideRegister() && reg + 1 == targetAbsReg)
                    }
                    if (targetReassigned || (boundTargetType != null && boundTargetType != targetType)) {
                        Logger.getLogger("StoryFontsAndMemoriesPatch").warning(
                            "Skipped StoryFontResolver hook in ${caller.definingClass}->${caller.name}: unusable render target $targetType",
                        )
                        return@forEach
                    }
                    if (boundTargetType == null) {
                        bindStoryFontResolver(cacheLookup.parameterTypes[2].toString(), targetType)
                        boundTargetType = targetType
                    }

                    val mutableCaller = renderGraphClass.findMutableMethodOf(caller)
                    callSites.reversed().forEach { i ->
                        val descReg = when (val call = instructions[i]) {
                            is Instruction35c -> call.registerE
                            is Instruction3rc -> call.startRegister + 2
                            else -> return@forEach
                        }
                        val resultReg = (instructions[i + 1] as OneRegisterInstruction).registerA
                        // Keep the added calls away from try blocks so they add no exception edges:
                        // no try range may start or end anywhere from the lookup up to the insertion point.
                        val callAddress = instructions.take(i).sumOf { it.codeUnits }
                        val insertAddress = callAddress + instructions[i].codeUnits + instructions[i + 1].codeUnits
                        val inTryBlock = caller.implementation!!.tryBlocks.any {
                            it.startCodeAddress <= insertAddress && it.startCodeAddress + it.codeUnitCount >= callAddress
                        }
                        if (inTryBlock || resultReg == descReg || resultReg == targetAbsReg) {
                            Logger.getLogger("StoryFontsAndMemoriesPatch").warning(
                                "Skipped StoryFontResolver hook in ${caller.definingClass}->${caller.name}: unsafe call site",
                            )
                            return@forEach
                        }
                        mutableCaller.addInstructions(
                            i + 2,
                            """
                            invoke-static/range { p$targetReg .. p$targetReg }, $resolverType->setPendingRenderTarget(Ljava/lang/Object;)V
                            invoke-static/range { v$descReg .. v$descReg }, $resolverType->setPendingFontDescriptor(Ljava/lang/Object;)V
                            invoke-static/range { v$resultReg .. v$resultReg }, $resolverType->overridePendingFontBytes([B)[B
                            move-result-object v$resultReg
                            """.trimIndent(),
                        )
                        hooked++
                    }
                }
            }
            if (hooked == 0) {
                throw PatchException("Could not find the Skottie font loader")
            }
            Logger.getLogger("StoryFontsAndMemoriesPatch").info("Hooked $hooked inlined Skottie font loader call sites")
        }

        // 2. Memory Carousel Organic Wavy Scrapbook & Google Sans Typography
        val memoryViewBinderClinit = MemoryViewBinderClinitFingerprint.methodOrNull
        if (memoryViewBinderClinit != null) {
            val classDef = mutableClassDefBy(memoryViewBinderClinit.definingClass)
            val bindMethod = classDef.methods.firstOrNull {
                it.returnType == "V" &&
                    it.parameterTypes.size == 1 &&
                    (it.implementation?.instructions?.count() ?: 0) > 100
            }
            if (bindMethod != null) {
                val mutableBind = classDef.findMutableMethodOf(bindMethod)
                val instructions = bindMethod.implementation?.instructions?.toList()

                instructions?.forEachIndexed { index, instruction ->
                    if (instruction is Instruction35c && instruction.opcode == Opcode.INVOKE_STATIC) {
                        val ref = instruction.reference as? MethodReference
                        if (ref != null && ref.returnType == "Z" && ref.parameterTypes.size == 2 &&
                            !ref.parameterTypes[0].startsWith("Ljava/") && !ref.parameterTypes[1].startsWith("Ljava/") &&
                            (ref.name == "d" || ref.name == "k")
                        ) {
                            val next = instructions.getOrNull(index + 1)
                            if (next is OneRegisterInstruction && next.opcode == Opcode.MOVE_RESULT) {
                                val reg = next.registerA
                                if (ref.name == "d") {
                                    mutableBind.replaceInstruction(index, "nop")
                                    mutableBind.replaceInstruction(index + 1, "const/16 v$reg, 0x0")
                                } else if (ref.name == "k") {
                                    mutableBind.replaceInstruction(index, "nop")
                                    mutableBind.replaceInstruction(index + 1, "const/16 v$reg, 0x1")
                                }
                            }
                        }
                    }
                }

                // Force enable Gerwig and memory shape flags on the Memories Features class
                val memoriesFeaturesType = classDef.methods.firstNotNullOfOrNull { m ->
                    if (m.parameterTypes.isEmpty() && m.returnType.startsWith("L") && !m.returnType.startsWith("Landroid/")) {
                        val retCd = classDefByOrNull(m.returnType)
                        val isMemFeatures = retCd?.methods?.any { cm ->
                            cm.name == "<clinit>" && cm.implementation?.instructions?.any { ins ->
                                (ins as? ReferenceInstruction)?.reference.let {
                                    it is StringReference && it.string == "debug.photos.enable_new_shape_templates_in_fmc"
                                }
                            } == true
                        } == true
                        if (isMemFeatures) m.returnType else null
                    } else null
                }
                if (memoriesFeaturesType != null) {
                    try {
                        val lapouClassDef = mutableClassDefBy(memoriesFeaturesType)
                        for (m in lapouClassDef.methods) {
                            if (m.returnType == "Z" && m.parameterTypes.isEmpty() && m.name in listOf("n", "m", "A", "G", "v")) {
                                lapouClassDef.findMutableMethodOf(m).returnEarly(true)
                            }
                        }
                    } catch (e: Throwable) {
                        Logger.getLogger("StoryFontsAndMemoriesPatch").warning(
                            "Failed to patch MemoriesFeatures ($memoriesFeaturesType): ${e.message}",
                        )
                    }
                }

                // Inject Google Sans typography on memory card view at verified un-clobbered returns.
                val safeReturnIndices = ReturnVoidSafety.findSafeReturnIndices(mutableBind, Opcode.RETURN_VOID, 1)
                if (safeReturnIndices.isNotEmpty()) {
                    for (retIdx in safeReturnIndices) {
                        mutableBind.addInstructions(
                            retIdx,
                            """
                            invoke-static/range { p1 .. p1 }, Lapp/morphe/extension/shared/patches/StoryFontResolver;->applyMemoryCardFonts(Ljava/lang/Object;)V
                            """.trimIndent(),
                        )
                    }
                } else {
                    Logger.getLogger("StoryFontsAndMemoriesPatch").warning(
                        "Skipping applyMemoryCardFonts return hook: p1 clobbered or no RETURN_VOID in ${mutableBind.definingClass}->${mutableBind.name}",
                    )
                }
            }
        }

        setExtensionIsPatchIncluded("Lapp/morphe/extension/shared/patches/StoryFontResolver;")
    }
}
