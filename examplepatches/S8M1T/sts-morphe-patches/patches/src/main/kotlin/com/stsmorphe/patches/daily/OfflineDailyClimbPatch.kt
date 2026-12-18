package com.stsmorphe.patches.daily

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.stsmorphe.patches.shared.Constants
import com.stsmorphe.patches.shared.findMutableMethod
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private const val SECONDS_PER_HALF_DAY = 43_200L
private val ISO_DATE_REGEX = Regex("""\d{4}-\d{2}-\d{2}""")

private fun parseUtcNoonEpoch(dateText: String): Long {
    val trimmed = dateText.trim()
    if (!ISO_DATE_REGEX.matches(trimmed)) {
        throw PatchException("Invalid UTC date '$dateText'. Expected YYYY-MM-DD.")
    }
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val parsed = formatter.parse(trimmed)
        ?: throw PatchException("Invalid UTC date '$dateText'. Expected YYYY-MM-DD.")
    return parsed.time / 1000L + SECONDS_PER_HALF_DAY
}

@Suppress("unused")
val offlineDailyClimbPatch = patch(
    name = "Offline Daily Climb",
    description = "Fixes Daily Climb offline by using the device UTC clock (or an optional spoofed date) instead of querying AWS.",
) {
    compatibleWith(Constants.COMPATIBILITY_SLAY_THE_SPIRE)
    category("Gameplay")
    extendWith("extensions/extension.mpe")

    val alwaysUseDeviceTime by booleanOption(
        key = "always-use-device-time",
        default = true,
        title = "Always use device clock",
        description = "Skip the AWS time request and always return current device UTC time.",
    )

    val customDateUtc by stringOption(
        key = "custom-date-utc",
        default = "",
        title = "Spoof Daily Climb date (YYYY-MM-DD)",
        description = "Optional UTC date override (e.g. 2025-01-15) to replay a specific Daily Climb seed. Leave blank for current time.",
    ) { value ->
        value.isNullOrBlank() || runCatching { parseUtcNoonEpoch(value) }.isSuccess
    }

    execute {
        val getUrlTimeMethod = findMutableMethod(
            classDescriptor = "Lcom/humble/SlayTheSpire/TimeRequest;",
            methodName = "getURLTime",
            parameterTypes = emptyList(),
            returnType = "J",
        )

        val dateOverride = customDateUtc?.trim().orEmpty()
        if (dateOverride.isNotEmpty()) {
            val epochSeconds = parseUtcNoonEpoch(dateOverride)
            getUrlTimeMethod.addInstructions(
                0,
                """
                const-wide v0, 0x${epochSeconds.toString(16)}L
                return-wide v0
                """.trimIndent(),
            )
            return@execute
        }

        if (alwaysUseDeviceTime == true) {
            getUrlTimeMethod.addInstructions(
                0,
                """
                invoke-static {}, Lcom/stsmorphe/extension/TimeHelper;->deviceEpochSeconds()J
                move-result-wide v0
                return-wide v0
                """.trimIndent(),
            )
            return@execute
        }

        val fallbackConstIndex = getUrlTimeMethod.instructions.indexOfFirst { instruction ->
            if (instruction.opcode != Opcode.CONST_STRING) return@indexOfFirst false
            val ref = (instruction as? ReferenceInstruction)?.reference as? StringReference
            ref?.string == "0"
        }
        if (fallbackConstIndex == -1) {
            throw PatchException("Could not locate offline \"0\" fallback instruction in TimeRequest.getURLTime().")
        }

        // Insert after const-string "0" so the exception catch target stays anchored cleanly.
        getUrlTimeMethod.addInstructions(
            fallbackConstIndex + 1,
            """
            invoke-static {}, Lcom/stsmorphe/extension/TimeHelper;->deviceEpochSeconds()J
            move-result-wide v0
            return-wide v0
            """.trimIndent(),
        )
    }
}
