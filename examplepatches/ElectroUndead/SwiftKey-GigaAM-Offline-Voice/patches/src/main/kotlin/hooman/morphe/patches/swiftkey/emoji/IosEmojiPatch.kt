package hooman.morphe.patches.swiftkey.emoji

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

private const val FONT = "fonts/AppleColorEmoji.ttf"
private const val RUNTIME = "Lapp/morphe/extension/swiftkey/emoji/IosEmojiFont;"

private val iosEmojiResourcesPatch = resourcePatch {
    execute {
        val font = object {}.javaClass.classLoader.getResourceAsStream("swiftkey/$FONT")
            ?: error("Missing bundled resource: swiftkey/$FONT")
        val target = get("assets/$FONT", copy = false)
        target.parentFile.mkdirs()
        font.use { input -> target.outputStream().use { input.copyTo(it) } }
    }
}

@Suppress("unused")
val iosEmojiPatch = bytecodePatch(
    name = "iOS emoji",
    description = "Uses Apple Color Emoji in the SwiftKey emoji picker, including skin tone variants.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(iosEmojiResourcesPatch)
    extendWith("extensions/swiftkey.mpe")

    execute {
        // Resolve the emoji bitmap renderer and cache classes structurally across SwiftKey versions
        // (e.g. Lif0/c; + Lif0/b; in 9.13.22.5).
        val rendererCandidates = mutableListOf<Pair<String, String>>()
        val cacheCandidates = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            val hasKbCtor = cls.methods.any {
                it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == "Lcom/touchtype/KeyboardService;"
            }
            if (hasKbCtor) {
                for (m in cls.methods) {
                    if (m.returnType == "Landroid/graphics/Bitmap;" &&
                        m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
                    ) {
                        val impl = m.implementation ?: continue
                        val hasTypefaceCast = impl.instructions.any { insn ->
                            insn.opcode == Opcode.CHECK_CAST &&
                                (insn as ReferenceInstruction).reference.toString() == "Landroid/graphics/Typeface;"
                        }
                        if (hasTypefaceCast) {
                            rendererCandidates += cls.type to m.toString()
                        }
                    }
                }
            }
            for (m in cls.methods) {
                if (m.name == "invoke" && m.parameterTypes.isEmpty()) {
                    val impl = m.implementation ?: continue
                    val hasCacheDir = impl.instructions.any { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "emoji_cache_v2"
                    }
                    if (hasCacheDir) {
                        cacheCandidates += cls.type to m.toString()
                    }
                }
            }
        }
        val (rendererType, renderSig) = rendererCandidates.singleOrNull()
            ?: error("SwiftKey emoji renderer class was not unique (${rendererCandidates.size} found)")
        val (cacheType, cacheSig) = cacheCandidates.singleOrNull()
            ?: error("SwiftKey emoji cache class was not unique (${cacheCandidates.size} found)")

        val renderer = mutableClassDefBy(rendererType)
        renderer.methods.single {
            it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == "Lcom/touchtype/KeyboardService;"
        }.addInstructions(0, "invoke-static/range {p1 .. p1}, $RUNTIME->load(Landroid/content/Context;)V")

        val render = renderer.methods.single { it.toString() == renderSig }
        val cast = render.instructions.withIndex().single { (_, instruction) ->
            instruction.opcode == Opcode.CHECK_CAST &&
                (instruction as ReferenceInstruction).reference.toString() == "Landroid/graphics/Typeface;"
        }
        val typeface = (cast.value as OneRegisterInstruction).registerA
        render.addInstructions(cast.index + 1, """
            invoke-static {v$typeface}, $RUNTIME->resolve(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;
            move-result-object v$typeface
        """.trimIndent())

        // Keep stock bitmaps intact so unselecting the patch restores the original appearance.
        val cache = mutableClassDefBy(cacheType).methods.single { it.toString() == cacheSig }
        val directory = cache.instructions.withIndex().single { (_, instruction) ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "emoji_cache_v2"
        }
        val register = (directory.value as OneRegisterInstruction).registerA
        cache.replaceInstruction(directory.index, "const-string v$register, \"emoji_cache_ios_v1\"")
    }
}
