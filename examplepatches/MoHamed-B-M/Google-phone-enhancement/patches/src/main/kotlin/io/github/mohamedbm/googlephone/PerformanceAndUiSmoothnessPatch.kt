package io.github.mohamedbm.googlephone

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private val logger = Logger.getLogger("io.github.mohamedbm.googlephone.PerformanceAndUiSmoothnessPatch")

/**
 * A. Performance and UI smoothness.
 *
 * All changes are bytecode-only and use resilient fingerprints. Missing optional targets
 * are safe no-ops; a target that is found but cannot be edited raises a patch error.
 */
@Suppress("unused")
val performanceAndUiSmoothnessPatch = patch(
    name = "Performance and UI smoothness",
    description = "Skips non-critical blur work, halves animation scales and durations without setting them to zero, and avoids blocking contact sync on startup.",
    default = true,
) {
    compatibleWith(GOOGLE_PHONE_COMPATIBILITY)

    execute {
        requireGooglePhone("PerformanceAndUiSmoothnessPatch")
        halveAnimationDurations()
        halveAnimationScales()
        skipNonCriticalBlur()
        avoidStartupSyncBlocking()
    }
}

private fun halveAnimationDurations() {
    val fingerprints = listOf(
        Fingerprint(
            returnType = "J",
            parameters = emptyList(),
            custom = { method, classDef ->
                method.implementation != null &&
                    !method.isConstructor() &&
                    method.name.contains("duration", ignoreCase = true) &&
                    (classDef.type.contains("anim", ignoreCase = true) ||
                        classDef.type.contains("transition", ignoreCase = true) ||
                        classDef.type.contains("incall", ignoreCase = true) ||
                        classDef.type.contains("dialer", ignoreCase = true))
            },
        ),
    )

    var patched = 0
    fingerprints.forEach { fingerprint ->
        fingerprint.matchAllOrNull().orEmpty()
            .distinctBy { it.originalMethod.signature() }
            .take(16)
            .forEach { match ->
                halveLongReturns(match)
                patched++
            }
    }
    if (patched == 0) {
        logger.warning(
            "PerformanceAndUiSmoothnessPatch: no animation duration helpers found; " +
                "skipping (build may use obfuscated method names)",
        )
    }
}

private fun halveLongReturns(match: Match) {
    val instructions = match.originalMethod.implementation?.instructions?.toList().orEmpty()
    val returnIndices = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_WIDE }
    if (returnIndices.isEmpty()) return

    // Temporary registers may be appended to the method, shifting parameter registers.
    // Only rewrite returns whose value register is a local, below that boundary.
    val parameterStart = match.originalMethod.implementation?.registerCount?.let { count ->
        count - match.originalMethod.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } -
            if (match.originalMethod.isStatic()) 0 else 1
    } ?: return

    // Descending order keeps the original indices valid while instructions are inserted.
    returnIndices.sortedDescending().forEach { index ->
        val register = (instructions[index] as? OneRegisterInstruction)?.registerA ?: return@forEach
        if (register < 0 || register + 1 >= parameterStart) return@forEach
        val suffix = index
        match.method.addInstructions(
            index,
            """
                const-wide/16 t0, 0x2
                const-wide/16 t1, 0x1
                cmp-long t2, v$register, t0
                if-lt t2, :anim_min_$suffix
                div-long/2addr v$register, t0
                goto :anim_done_$suffix
                :anim_min_$suffix
                move-wide v$register, t1
                :anim_done_$suffix
            """.trimIndent(),
        )
    }
}

private fun halveAnimationScales() {
    val fingerprint = Fingerprint(
        returnType = "F",
        parameters = emptyList(),
        custom = { method, _ ->
            method.implementation != null &&
                !method.isConstructor() &&
                !method.isStatic() &&
                (method.name.contains("animationscale", ignoreCase = true) ||
                    method.name.contains("durationscale", ignoreCase = true) ||
                    method.name.contains("animationdurationfactor", ignoreCase = true) ||
                    method.name.contains("animationfactor", ignoreCase = true))
        },
    )

    val matches = fingerprint.matchAllOrNull().orEmpty()
        .distinctBy { it.originalMethod.signature() }
        .take(12)
    if (matches.isEmpty()) {
        logger.warning(
            "PerformanceAndUiSmoothnessPatch: no animation scale helpers found; " +
                "skipping (build may use obfuscated method names)",
        )
    }
    matches.forEach { match ->
        // 0x3f000000 is 0.5f. It never sets the scale to zero.
        match.method.addInstructions(0, "const/high16 t0, 0x3f000000\nreturn t0")
    }
}

private fun skipNonCriticalBlur() {
    val fingerprint = Fingerprint(
        custom = { method, classDef ->
            val isUiClass = classDef.type.contains("incall", ignoreCase = true) ||
                classDef.type.contains("dialer", ignoreCase = true) ||
                classDef.type.contains("callui", ignoreCase = true)
            val isBlurHelper = method.name.contains("blur", ignoreCase = true) ||
                method.name.contains("rendereffect", ignoreCase = true) ||
                method.parameterTypes.any { it.toString() == "Landroid/graphics/RenderEffect;" }
            method.implementation != null &&
                !method.isConstructor() &&
                isUiClass &&
                isBlurHelper &&
                method.returnType == "V"
        },
    )

    val matches = fingerprint.matchAllOrNull().orEmpty()
        .distinctBy { it.originalMethod.signature() }
        .take(12)
    if (matches.isEmpty()) {
        logger.warning(
            "PerformanceAndUiSmoothnessPatch: no non-critical blur helpers found; " +
                "skipping (build may use obfuscated class names or no blur on these surfaces)",
        )
    }
    matches.forEach { match -> match.method.addInstructions(0, "return-void") }
}

private fun avoidStartupSyncBlocking() {
    val anchors = listOf(
        "ContactSyncService",
        "ContactsSync",
        "SyncManager",
        "requestSync",
        "ContactSync",
        "syncContacts",
        "startupSync",
    )

    var patched = 0
    anchors.forEach { anchor ->
        val fingerprint = Fingerprint(
            filters = listOf(string(anchor)),
            custom = { method, classDef ->
                method.hasAnyString(anchor) &&
                    method.implementation != null &&
                    !method.isConstructor() &&
                    (classDef.type.contains("contact", ignoreCase = true) ||
                        classDef.type.contains("sync", ignoreCase = true) ||
                        classDef.type.contains("dialer", ignoreCase = true)) &&
                    method.hasAnyNamePart("sync", "load", "fetch", "startup") &&
                    (method.returnType == "V" || method.returnType == "Z")
            },
        )

        fingerprint.matchAllOrNull().orEmpty()
            .distinctBy { it.originalMethod.signature() }
            .take(4)
            .forEach { match ->
                match.method.addInstructions(0, earlyReturnSmali(match.originalMethod.returnType))
                patched++
            }
    }
    if (patched == 0) {
        logger.warning(
            "PerformanceAndUiSmoothnessPatch: no startup contact-sync blockers found; " +
                "skipping (build may use obfuscated identifiers)",
        )
    }
}
