package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.string
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.captions.locketCaptionSheetShortcutsPatch
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

// Every `System.currentTimeMillis` callable-reference singleton. The
// descriptor string lives in <clinit>; the boxed-millis invoke() is the
// sibling method we rewrite. The app's injected clocks are all built
// from these, so rewriting their result freezes app-level time.
private object CurrentTimeMillisReferenceFingerprint : Fingerprint(name = "<clinit>", parameters = listOf(),
    returnType = "V", filters = listOf(string("currentTimeMillis()J")))

// Locket's caption time formatter (`arf.P(Instant, ZoneId, Locale, boolean)`). Both the
// Captions time card (vc2.f) and the time overlay placed on the review photo (v17.m) go
// through it, so freezing the instant argument covers the visible time overlays.
private object TimeCaptionFormatterFingerprint : Fingerprint(
    definingClass = "Larf;",
    name = "P",
    parameters = listOf(
        "Ljava/time/Instant;",
        "Ljava/time/ZoneId;",
        "Ljava/util/Locale;",
        "Z",
    ),
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
)

/**
 * Clock references the spoof must not freeze: the upload engine times outbox retries with
 * its own System.currentTimeMillis reference, and a frozen clock there stalls uploads.
 */
private val UNSPOOFED_CLOCK_CLASSES = setOf("Lwxa;")

private const val SPOOFS = "Lme/toidicakhia/extension/locket/spoof/LocketSpoofs;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val EXTENSION_PACKAGE_PREFIX = "Lme/toidicakhia/extension/"

private const val INSTANT_NOW = "Ljava/time/Instant;->now()Ljava/time/Instant;"
private const val LOCAL_DATE_NOW = "Ljava/time/LocalDate;->now()Ljava/time/LocalDate;"
private const val ZONED_DATE_TIME_NOW = "Ljava/time/ZonedDateTime;->now()Ljava/time/ZonedDateTime;"
private const val CLOCK_SYSTEM_UTC = "Ljava/time/Clock;->systemUTC()Ljava/time/Clock;"
private const val CLOCK_SYSTEM_DEFAULT_ZONE = "Ljava/time/Clock;->systemDefaultZone()Ljava/time/Clock;"

@Suppress("unused")
val locketTimeSpoofPatch = patch(
    name = "Spoof time",
    description = "Freezes the app-level clock (time overlay, weather timestamps, caches) " +
        "at a custom date/time set in Locket Extra. Display/data only; the device clock " +
        "and server time are unchanged.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketCaptionSheetShortcutsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markTimeSpoofPatchApplied()V")
        }

        var hooked = 0
        for (match in CurrentTimeMillisReferenceFingerprint.matchAll()) {
            if (match.classDef.type in UNSPOOFED_CLOCK_CLASSES) {
                continue
            }
            val candidates = match.classDef.methods.filter { candidate ->
                candidate.name == "invoke" && candidate.parameterTypes.isEmpty()
            }
            for (method in candidates) {
                val body = method.instructions.toList()
                val millisIndex = body.indices.firstOrNull { index ->
                    (body[index] as? ReferenceInstruction)?.reference?.toString()
                        ?.contains("Ljava/lang/System;->currentTimeMillis()J") == true
                } ?: continue
                val moveIndex = (millisIndex + 1..minOf(body.lastIndex, millisIndex + 3))
                    .firstOrNull { candidate -> body[candidate].opcode == Opcode.MOVE_RESULT_WIDE }
                    ?: continue
                val register = (body[moveIndex] as OneRegisterInstruction).registerA
                method.addInstructions(
                    moveIndex + 1,
                    """
                        invoke-static {}, $SPOOFS->nowMillis()J
                        move-result-wide v$register
                    """.trimIndent(),
                )
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("No currentTimeMillis clock references found.")
        }

        // Captions time card + review time overlay: the formatter receives the real
        // Instant from the review clock/live state. Freeze it while Spoof time is active
        // (issue L115: the time overlay kept showing the real device time).
        TimeCaptionFormatterFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p0}, $SPOOFS->spoofInstant(Ljava/time/Instant;)Ljava/time/Instant;
                move-result-object p0
            """.trimIndent(),
        )

        // Freeze the app-level java.time clock: rewrite the app's own java.time sources to
        // the spoof-aware helpers (review clock Clock.systemUTC in Lr2e, weather timestamps,
        // caches). Extension classes are skipped so the helpers keep the real system clock.
        val replacements = mapOf(
            INSTANT_NOW to "$SPOOFS->nowInstant()Ljava/time/Instant;",
            LOCAL_DATE_NOW to "$SPOOFS->nowLocalDate()Ljava/time/LocalDate;",
            ZONED_DATE_TIME_NOW to "$SPOOFS->nowZonedDateTime()Ljava/time/ZonedDateTime;",
            CLOCK_SYSTEM_UTC to "$SPOOFS->clockUTC()Ljava/time/Clock;",
            CLOCK_SYSTEM_DEFAULT_ZONE to "$SPOOFS->clockDefaultZone()Ljava/time/Clock;",
        )
        var rewritten = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_PACKAGE_PREFIX)) {
                return@classDefForEach
            }
            for (method in classDef.methods) {
                val implementation = method.implementation ?: continue
                val sites = implementation.instructions.withIndex().filter { (_, instruction) ->
                    instruction.opcode == Opcode.INVOKE_STATIC &&
                        (instruction as? ReferenceInstruction)?.reference?.toString() in replacements
                }
                if (sites.isEmpty()) {
                    continue
                }
                val mutable = mutableClassDefBy(classDef.type).findMutableMethodOf(method)
                for ((index, instruction) in sites.reversed()) {
                    val reference = (instruction as ReferenceInstruction).reference.toString()
                    mutable.replaceInstruction(
                        index,
                        "invoke-static {}, ${replacements.getValue(reference)}",
                    )
                    rewritten++
                }
            }
        }
        if (rewritten == 0) {
            throw PatchException("No app-level java.time calls found to freeze.")
        }
    }
}
