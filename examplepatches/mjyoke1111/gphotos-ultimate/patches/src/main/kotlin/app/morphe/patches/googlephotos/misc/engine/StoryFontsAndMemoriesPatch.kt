package app.morphe.patches.googlephotos.misc.engine

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.googlephotos.misc.*
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.flags.*
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.*
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val RESOLVER_CLASS = "Lapp/morphe/extension/shared/patches/StoryFontResolver;"

@Suppress("unused")
val storyFontsAndMemoriesPatch = bytecodePatch(
    name = "Story fonts & Memory carousel",
    description = "Fetches Google Sans story fonts on demand for Skottie rendering and enables the organic scrapbook Memory carousel styling and typography.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(sharedExtensionPatch)

    execute {
        val logger = Logger.getLogger("StoryFontsAndMemoriesPatch")

        // 1. Memory style font URI resolver & byte reader
        SkottieFontUriResolverFingerprint.methodOrNull?.let { methodA ->
            val mc = mutableClassDefBy(methodA.definingClass)
            mc.findMutableMethodOf(methodA).addInstructions(
                0,
                "invoke-static { p1 }, $RESOLVER_CLASS->resolveFontUri(Ljava/lang/String;)Landroid/net/Uri;\nmove-result-object v0\nreturn-object v0",
            )
            mc.methods.firstOrNull { it.returnType == "[B" && it.parameterTypes.toList() == listOf("Landroid/net/Uri;") }?.let { methodB ->
                mc.findMutableMethodOf(methodB).addInstructions(
                    0,
                    "invoke-static { p1 }, $RESOLVER_CLASS->readFontBytes(Landroid/net/Uri;)[B\nmove-result-object v0\nreturn-object v0",
                )
            }
        }

        fun findTargetEnumMethod(renderTargetType: String): String? =
            classDefByOrNull(renderTargetType)?.methods?.firstOrNull { m ->
                m.parameterTypes.isEmpty() && m.returnType.startsWith("L") &&
                    classDefByOrNull(m.returnType)?.let { rc ->
                        rc.superclass == "Ljava/lang/Enum;" && rc.methods.any { it.name == "<clinit>" && it.referencesString("THUMB") }
                    } == true
            }?.name

        fun bindStoryFontResolver(fontDescType: String, renderTargetType: String) {
            val targetEnumMethod = findTargetEnumMethod(renderTargetType)
            val fdClass = classDefByOrNull(fontDescType)
            val fontNameField = fdClass?.fields?.firstOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/lang/String;" }?.name
            val fontWeightField = fdClass?.fields?.firstOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I" }?.name
            val fontItalicField = fdClass?.fields?.firstOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Z" }?.name
            mutableClassDefBy(RESOLVER_CLASS).bindGetters(
                "getBoundRenderTargetEnumMethod" to targetEnumMethod,
                "getBoundFontNameField" to fontNameField,
                "getBoundFontWeightField" to fontWeightField,
                "getBoundFontItalicField" to fontItalicField,
            )
            logger.info("Bound StoryFontResolver (target=$renderTargetType->$targetEnumMethod, desc=$fontDescType#$fontNameField,$fontWeightField,$fontItalicField)")
        }

        // Dispatcher exists <= 8.3; >= 8.4 inlines it into render-graph callers.
        val methodLoaderQ = runCatching { SkottieFontLoaderDispatcherFingerprint.methodOrNull }.getOrNull()
        if (methodLoaderQ != null) {
            val mutableQ = mutableClassDefBy(methodLoaderQ.definingClass).findMutableMethodOf(methodLoaderQ)
            val immediateFutureCall = methodLoaderQ.implementation?.instructions?.mapNotNull { ins ->
                if (ins is Instruction35c && ins.opcode == Opcode.INVOKE_STATIC) {
                    val r = ins.reference as? MethodReference
                    if (r != null && r.parameterTypes.size == 1 && r.returnType == methodLoaderQ.returnType) {
                        "${r.definingClass}->${r.name}(${r.parameterTypes.joinToString("")})${r.returnType}"
                    } else null
                } else null
            }?.firstOrNull()

            if (immediateFutureCall != null) {
                bindStoryFontResolver(methodLoaderQ.parameterTypes[4].toString(), methodLoaderQ.parameterTypes[6].toString())
                val totalRegsQ = mutableQ.implementation?.registerCount ?: 0
                val localsQ = totalRegsQ - mutableQ.paramRegisterWords()
                val hookSetup = when {
                    totalRegsQ < 16 -> "invoke-static { p0, p4, p6 }, $RESOLVER_CLASS->resolveFontBytesForTarget(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;)[B"
                    localsQ >= 3 -> "move-object/from16 v0, p0\nmove-object/from16 v1, p4\nmove-object/from16 v2, p6\n" +
                        "invoke-static { v0, v1, v2 }, $RESOLVER_CLASS->resolveFontBytesForTarget(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;)[B"
                    else -> {
                        logger.warning("Skipped StoryFontResolver hook in ${mutableQ.definingClass}->${mutableQ.name}: totalRegs=$totalRegsQ, locals=$localsQ")
                        null
                    }
                }
                if (hookSetup != null) {
                    mutableQ.addInstructions(
                        0,
                        "$hookSetup\nmove-result-object v0\nif-eqz v0, :cond_skip_custom_font\ninvoke-static { v0 }, $immediateFutureCall\nmove-result-object v0\nreturn-object v0\n:cond_skip_custom_font\nnop",
                    )
                }
            }
        } else {
            val renderGraphType = SkottieFontLoaderDispatcherClassFingerprint.methodOrNull?.definingClass
            val renderGraphClass = renderGraphType?.let(::mutableClassDefBy)
            val cacheLookup = renderGraphClass?.methods?.firstOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "[B" && it.parameterTypes.size == 5 &&
                    it.parameterTypes.all { t -> t.startsWith("L") } && it.parameterTypes[4].toString().endsWith("/ConcurrentHashMap;")
            }
            var hooked = 0
            if (renderGraphClass != null && cacheLookup != null) {
                var boundTargetType: String? = null
                renderGraphClass.methods.toList().forEach { caller ->
                    val insns = caller.implementation?.instructions?.toList() ?: return@forEach
                    val callSites = insns.indices.filter { i ->
                        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
                        (insns[i].opcode == Opcode.INVOKE_STATIC || insns[i].opcode == Opcode.INVOKE_STATIC_RANGE) &&
                            ref != null && ref.definingClass == renderGraphType && ref.name == cacheLookup.name &&
                            ref.parameterTypes.map { it.toString() } == cacheLookup.parameterTypes.map { it.toString() } &&
                            ref.returnType == "[B" && insns.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
                    }
                    if (callSites.isEmpty()) return@forEach

                    val targetIdx = caller.parameterTypes.indexOfFirst { findTargetEnumMethod(it.toString()) != null }
                    if (targetIdx < 0) {
                        logger.warning("Skipped StoryFontResolver hook in ${caller.definingClass}->${caller.name}: no render target parameter")
                        return@forEach
                    }
                    val targetType = caller.parameterTypes[targetIdx].toString()
                    val targetReg = (if (AccessFlags.STATIC.isSet(caller.accessFlags)) 0 else 1) +
                        caller.parameterTypes.take(targetIdx).sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
                    val targetAbsReg = caller.implementation!!.registerCount - caller.paramRegisterWords() + targetReg
                    val reassigned = insns.any { ins ->
                        val reg = (ins as? OneRegisterInstruction)?.registerA ?: return@any false
                        (ins.opcode.setsRegister() && reg == targetAbsReg) || (ins.opcode.setsWideRegister() && reg + 1 == targetAbsReg)
                    }
                    if (reassigned || (boundTargetType != null && boundTargetType != targetType)) {
                        logger.warning("Skipped StoryFontResolver hook in ${caller.definingClass}->${caller.name}: unusable render target $targetType")
                        return@forEach
                    }
                    if (boundTargetType == null) {
                        bindStoryFontResolver(cacheLookup.parameterTypes[2].toString(), targetType)
                        boundTargetType = targetType
                    }
                    val mutableCaller = renderGraphClass.findMutableMethodOf(caller)
                    callSites.reversed().forEach { i ->
                        val descReg = when (val call = insns[i]) {
                            is Instruction35c -> call.registerE
                            is Instruction3rc -> call.startRegister + 2
                            else -> return@forEach
                        }
                        val resReg = (insns[i + 1] as OneRegisterInstruction).registerA
                        val callAddr = insns.take(i).sumOf { it.codeUnits }
                        val insertAddr = callAddr + insns[i].codeUnits + insns[i + 1].codeUnits
                        val inTry = caller.implementation!!.tryBlocks.any { it.startCodeAddress <= insertAddr && it.startCodeAddress + it.codeUnitCount >= callAddr }
                        if (inTry || resReg == descReg || resReg == targetAbsReg) {
                            logger.warning("Skipped StoryFontResolver hook in ${caller.definingClass}->${caller.name}: unsafe call site")
                            return@forEach
                        }
                        mutableCaller.addInstructions(
                            i + 2,
                            """
                                invoke-static/range { p$targetReg .. p$targetReg }, $RESOLVER_CLASS->setPendingRenderTarget(Ljava/lang/Object;)V
                                invoke-static/range { v$descReg .. v$descReg }, $RESOLVER_CLASS->setPendingFontDescriptor(Ljava/lang/Object;)V
                                invoke-static/range { v$resReg .. v$resReg }, $RESOLVER_CLASS->overridePendingFontBytes([B)[B
                                move-result-object v$resReg
                            """.trimIndent(),
                        )
                        hooked++
                    }
                }
            }
            if (hooked == 0) throw PatchException("Could not find the Skottie font loader")
            logger.info("Hooked $hooked inlined Skottie font loader call sites")
        }

        // 2. Memory Carousel Organic Wavy Scrapbook & Google Sans Typography
        MemoryViewBinderClinitFingerprint.methodOrNull?.let { clinit ->
            val cls = mutableClassDefBy(clinit.definingClass)
            val bindMethod = cls.methods.firstOrNull {
                it.returnType == "V" && it.parameterTypes.size == 1 && (it.implementation?.instructions?.count() ?: 0) > 100
            } ?: return@let
            val mBind = cls.findMutableMethodOf(bindMethod)
            val insns = bindMethod.implementation?.instructions?.toList()
            insns?.forEachIndexed { idx, ins ->
                if (ins is Instruction35c && ins.opcode == Opcode.INVOKE_STATIC) {
                    val ref = ins.reference as? MethodReference
                    val next = insns.getOrNull(idx + 1)
                    if (ref != null && ref.returnType == "Z" && ref.parameterTypes.size == 2 &&
                        !ref.parameterTypes[0].startsWith("Ljava/") && !ref.parameterTypes[1].startsWith("Ljava/") &&
                        (ref.name == "d" || ref.name == "k") && next is OneRegisterInstruction && next.opcode == Opcode.MOVE_RESULT
                    ) {
                        mBind.replaceInstruction(idx, "nop")
                        mBind.replaceInstruction(idx + 1, "const/16 v${next.registerA}, ${if (ref.name == "d") "0x0" else "0x1"}")
                    }
                }
            }

            val memoriesFeaturesType = cls.methods.firstNotNullOfOrNull { m ->
                if (m.parameterTypes.isEmpty() && m.returnType.startsWith("L") && !m.returnType.startsWith("Landroid/")) {
                    val hit = classDefByOrNull(m.returnType)?.methods?.any {
                        it.name == "<clinit>" && it.referencesString("debug.photos.enable_new_shape_templates_in_fmc")
                    } == true
                    if (hit) m.returnType else null
                } else null
            }
            if (memoriesFeaturesType != null) {
                runCatching {
                    val lapou = mutableClassDefBy(memoriesFeaturesType)
                    lapou.methods.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() && it.name in setOf("n", "m", "A", "G", "v") }
                        .forEach { lapou.findMutableMethodOf(it).returnEarly(true) }
                }.onFailure { logger.warning("Failed to patch MemoriesFeatures ($memoriesFeaturesType): ${it.message}") }
            }

            val safeReturns = ReturnVoidSafety.findSafeReturnIndices(mBind, Opcode.RETURN_VOID, 1)
            if (safeReturns.isNotEmpty()) {
                safeReturns.forEach { mBind.addInstructions(it, "invoke-static/range { p1 .. p1 }, $RESOLVER_CLASS->applyMemoryCardFonts(Ljava/lang/Object;)V") }
            } else {
                logger.warning("Skipping applyMemoryCardFonts return hook: p1 clobbered or no RETURN_VOID in ${mBind.definingClass}->${mBind.name}")
            }
        }

        setExtensionIsPatchIncluded(RESOLVER_CLASS)
    }
}
