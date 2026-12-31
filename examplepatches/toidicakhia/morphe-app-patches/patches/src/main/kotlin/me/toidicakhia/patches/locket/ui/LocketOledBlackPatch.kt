package me.toidicakhia.patches.locket.ui

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val OLED_THEME = "Lme/toidicakhia/extension/locket/ui/LocketOledTheme;"
private const val THEME_STUDIO = "Lme/toidicakhia/extension/locket/theme/LocketThemeStudio;"
internal const val COMPOSE_COLOR_FACTORY_REF = "Lzs2;->d(J)J"

private val EXCLUDED_OLED_PACKAGES = listOf("Lme/toidicakhia/", "Landroidx/", "Lkotlin/", "Lkotlinx/", "Landroid/",
    "Ljava/", "Ljavax/", "Lcom/google/", "Lokhttp3/", "Lio/sentry/", "Lorg/", "Lcom/appsflyer/", "Lcom/amplitude/")

@Suppress("unused")
val locketOledBlackPatch = patch(
    name = "Pure black for OLED screens",
    description = "Applies pure #000000 black backgrounds to dark surfaces and system bars for OLED displays. Toggleable in Locket Extra.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markOledBlackPatchApplied()V")
        }
        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val returnIndex = lastReturnVoidIndex(onCreate, "MainActivity.onCreate")
        onCreate.addInstruction(returnIndex,
            "invoke-static/range {p0 .. p0}, $OLED_THEME->apply(Landroid/app/Activity;)V")

        // Locket builds its Compose UI with hard-coded near-black Color literals
        // (0xFF242424, 0xFF060505, ...). Scope rewrites strictly to Locket UI
        // packages or obfuscated methods that call Compose's Color(long) factory
        // (`Lzs2;->d(J)J`) so third-party/non-color wide constants are untouched.
        classDefForEach { classDef ->
            if (!isEligibleOledClass(classDef.type)) {
                return@classDefForEach
            }
            val darkMethods = classDef.methods.mapNotNull { method ->
                val implementation = method.implementation ?: return@mapNotNull null
                val instructions = implementation.instructions.toList()
                val indices = findOledDarkLiteralIndices(classDef.type, instructions)
                if (indices.isEmpty()) null else Triple(method, instructions, indices)
            }
            if (darkMethods.isEmpty()) return@classDefForEach

            val mutableClass = mutableClassDefBy(classDef)
            for ((originalMethod, originalInstructions, indices) in darkMethods) {
                val method = mutableClass.methods.firstOrNull {
                    it.name == originalMethod.name &&
                        it.parameterTypes == originalMethod.parameterTypes &&
                        it.returnType == originalMethod.returnType
                } ?: continue
                for (index in indices.sortedDescending()) {
                    val instruction = originalInstructions[index]
                    val register = (instruction as? OneRegisterInstruction)?.registerA ?: continue
                    val nextRegister = register + 1
                    val next = originalInstructions.getOrNull(index + 1) as? ReferenceInstruction
                    if (next?.reference?.toString() == "$THEME_STUDIO->resolveComposeColor(J)J") {
                        // Theme Studio ran first and would overwrite the darkened value while it is off.
                        method.replaceInstruction(index + 1,
                            "invoke-static/range {v$register .. v$nextRegister}, " +
                                "$THEME_STUDIO->resolveComposeAfterOled(J)J")
                        continue
                    }
                    method.addInstructions(
                        index + 1,
                        "invoke-static/range {v$register .. v$nextRegister}, $OLED_THEME->darken(J)J\n" +
                            "move-result-wide v$register",
                    )
                }
            }
        }
    }
}

internal fun isEligibleOledClass(classType: String): Boolean {
    if (EXCLUDED_OLED_PACKAGES.any { classType.startsWith(it) }) return false
    if (classType.startsWith("Lcom/locket/")) return true
    // Allow R8-obfuscated root-package classes only; reject all other third-party packages.
    return classType.startsWith("L") && classType.endsWith(";") && '/' !in classType
}

internal fun isLocketUiPackage(classType: String): Boolean = classType.startsWith("Lcom/locket/app/") ||
    classType.startsWith("Lcom/locket/ui/") ||
    classType.startsWith("Lcom/locket/theme/")

internal fun findOledDarkLiteralIndices(classType: String, instructions: List<Instruction>): List<Int> {
    if (!isEligibleOledClass(classType)) return emptyList()
    val inUiPackage = isLocketUiPackage(classType)
    val callsComposeColor = instructions.any { instruction ->
        (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            (instruction as? ReferenceInstruction)?.reference?.toString() == COMPOSE_COLOR_FACTORY_REF
    }
    if (!inUiPackage && !callsComposeColor) return emptyList()

    return instructions.withIndex().mapNotNull { (index, instruction) ->
        if (instruction.opcode != Opcode.CONST_WIDE) return@mapNotNull null
        val literal = (instruction as? WideLiteralInstruction)?.wideLiteral ?: 0L
        if (isDarkSurfaceLiteral(literal)) index else null
    }
}

internal fun isDarkSurfaceLiteral(color: Long): Boolean {
    if ((color ushr 32) != 0L) return false
    if (((color ushr 24) and 0xFFL) != 0xFFL) return false
    val r = ((color ushr 16) and 0xFFL).toInt()
    val g = ((color ushr 8) and 0xFFL).toInt()
    val b = (color and 0xFFL).toInt()
    val hi = maxOf(r, g, b)
    val lo = minOf(r, g, b)
    return hi > 0 && hi <= 0x40 && hi - lo <= 0x10
}
