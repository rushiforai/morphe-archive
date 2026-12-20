package app.zen.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import java.util.logging.Logger

private const val CACHE_CLEANER = "Lapp/zen/extension/cache/CacheCleaner;"
private const val ZEN_APP = "Lcom/yandex/zen/ZenApp;"

/** Видеокэш ExoPlayer (два кэша по 256 МБ) → 40 МБ каждый. */
private const val VIDEO_CACHE_OLD = 0x10000000L
private const val VIDEO_CACHE_NEW = 40L * 1024 * 1024

/** Дисковые кэши картинок Glide и Coil (по 250 МБ) → 40 МБ. */
private const val IMAGE_CACHE_OLD = 0xFA00000L
private const val IMAGE_CACHE_NEW = 40L * 1024 * 1024

@Suppress("unused")
val autoClearCachePatch = patch(
    name = "Auto clear cache",
    description = "Кэш не разрастается: видеокэш 2×40 МБ вместо 2×256 МБ, кэши картинок 40 МБ вместо 250 МБ; " +
        "если кэш всё же больше 150 МБ или с прошлой очистки прошло 3 дня — он очищается сам при следующем запуске.",
    default = true,
) {
    compatibleWith(ZEN_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val logger = Logger.getLogger("ZenAutoClearCache")

        // 1. ZenApp.onCreate → CacheCleaner.onAppCreate (очистка до того, как приложение откроет кэши).
        val onCreate = mutableClassDefBy(ZEN_APP).methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.implementation != null
        } ?: fail("ZenApp.onCreate not found")
        onCreate.addInstructions(0, "invoke-static/range {p0 .. p0}, $CACHE_CLEANER->onAppCreate(Landroid/app/Application;)V")

        // 2. Лимиты кэшей. Имена классов обфусцированы, SourceFile сохранён.
        val targets = mapOf(
            "LeastRecentlyUsedCacheEvictor.java" to (VIDEO_CACHE_OLD to VIDEO_CACHE_NEW),
            "DiskLruCacheWrapper.java" to (IMAGE_CACHE_OLD to IMAGE_CACHE_NEW),
            "DiskCache.kt" to (IMAGE_CACHE_OLD to IMAGE_CACHE_NEW),
        )
        val classes = ArrayList<Pair<String, String>>()
        classDefForEach { classDef ->
            val file = classDef.sourceFile ?: return@classDefForEach
            if (file !in targets) return@classDefForEach
            val old = targets.getValue(file).first
            val hasLiteral = classDef.methods.any { m ->
                m.implementation?.instructions?.any { isWideConst(it, old) } == true
            }
            if (hasLiteral) classes += classDef.type to file
        }
        var replaced = 0
        classes.forEach { (type, file) ->
            val (old, new) = targets.getValue(file)
            mutableClassDefBy(type).methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                instructions.toList().forEachIndexed { index, instruction ->
                    if (!isWideConst(instruction, old)) return@forEachIndexed
                    val register = (instruction as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const-wide/32 v$register, $new")
                    replaced++
                }
            }
        }
        if (classes.none { it.second == "LeastRecentlyUsedCacheEvictor.java" }) {
            logger.warning("Auto clear cache: video cache limit not found")
        }
        logger.info("Auto clear cache: $replaced cache limits lowered in ${classes.map { it.second }.distinct()}")
    }
}

private fun isWideConst(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction, value: Long): Boolean {
    if (instruction.opcode != Opcode.CONST_WIDE_32 && instruction.opcode != Opcode.CONST_WIDE &&
        instruction.opcode != Opcode.CONST_WIDE_HIGH16
    ) return false
    val literal = when (instruction) {
        is WideLiteralInstruction -> instruction.wideLiteral
        is NarrowLiteralInstruction -> instruction.narrowLiteral.toLong()
        else -> return false
    }
    return literal == value
}
