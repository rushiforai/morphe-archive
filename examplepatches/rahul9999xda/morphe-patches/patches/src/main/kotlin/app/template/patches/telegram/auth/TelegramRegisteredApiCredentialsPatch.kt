package app.template.patches.telegram.auth

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private val telegram1346BuildVarsAndroidStaticInitializerFingerprint = Fingerprint(
    definingClass = "Lfy0;", name = "<clinit>", returnType = "V", parameters = emptyList(),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SPUT_BYTE && field?.definingClass == "Lfy0;" &&
                field.name == "d" && field.type == "B"
        } && instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SPUT_OBJECT && field?.definingClass == "Lfy0;" &&
                field.name == "e" && field.type == "Ljava/lang/String;"
        } && instructions.any { instruction ->
            val string = (instruction as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference
            string?.string == "13.4.6"
        }
    },
)
private val telegram1346BuildVarsWebStaticInitializerFingerprint = Fingerprint(
    definingClass = "Lcy0;", name = "<clinit>", returnType = "V", parameters = emptyList(),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SPUT_BYTE && field?.definingClass == "Lcy0;" &&
                field.name == "d" && field.type == "B"
        } && instructions.any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SPUT_OBJECT && field?.definingClass == "Lcy0;" &&
                field.name == "e" && field.type == "Ljava/lang/String;"
        } && instructions.any { instruction ->
            val string = (instruction as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference
            string?.string == "13.4.6"
        }
    },
)
private val telegram1346BuildVarsApiIdReadAndroidFingerprint = Fingerprint(
    filters = listOf(fieldAccess(definingClass = "Lfy0;", name = "d", type = "B", opcode = Opcode.SGET_BYTE)),
)
private val telegram1346BuildVarsApiIdReadWebFingerprint = Fingerprint(
    filters = listOf(fieldAccess(definingClass = "Lcy0;", name = "d", type = "B", opcode = Opcode.SGET_BYTE)),
)

@Suppress("unused")
val telegramRegisteredApiCredentialsPatch = patch(
    name = "Use registered Telegram API credentials",
    description = "Uses the API ID and API hash of an app registered at my.telegram.org instead of Telegram's bundled credentials. This can help when Telegram rejects the bundled API ID during sign-in. Telegram still chooses the available login-code delivery methods.",
    default = false,
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY,
    )

    val apiIdOption by stringOption(
        key = "apiId",
        default = null,
        title = "API ID",
        description = "App api_id from https://my.telegram.org/apps. Leave both fields empty to keep Telegram's bundled credentials.",
        required = false,
    ) { value -> value == null || value.isBlank() || value.trim().toIntOrNull()?.let { it > 0 } == true }

    val apiHashOption by stringOption(
        key = "apiHash",
        default = null,
        title = "API hash",
        description = "App api_hash from https://my.telegram.org/apps. Keep this value private.",
        required = false,
    ) { value -> value == null || value.isBlank() || value.trim().matches(Regex("^[0-9a-fA-F]{32}$")) }

    execute {
        val apiIdText = apiIdOption?.trim()?.takeIf(String::isNotEmpty)
        val apiHash = apiHashOption?.trim()?.takeIf(String::isNotEmpty)

        if (apiIdText == null && apiHash == null) {
            println("Registered Telegram API credentials: both options are empty; bundled credentials retained.")
            return@execute
        }
        if (apiIdText == null || apiHash == null) {
            throw PatchException("Both apiId and apiHash must be supplied together. Leave both empty to retain Telegram's bundled credentials.")
        }

        val apiId = apiIdText.toIntOrNull()
            ?: throw PatchException("apiId must be a positive 32-bit integer.")
        if (apiId <= 0) throw PatchException("apiId must be a positive 32-bit integer.")
        if (!apiHash.matches(Regex("^[0-9a-fA-F]{32}$"))) {
            throw PatchException("apiHash must contain exactly 32 hexadecimal characters.")
        }

        val android1346BuildVars = telegram1346BuildVarsAndroidStaticInitializerFingerprint.methodOrNull
        val web1346BuildVars = telegram1346BuildVarsWebStaticInitializerFingerprint.methodOrNull
        val matchedBuildVars = listOfNotNull(android1346BuildVars, web1346BuildVars)
        if (matchedBuildVars.size != 1) {
            throw PatchException("Expected exactly one Telegram 13.4.6 BuildVars initializer; found Android=${android1346BuildVars != null}, Web=${web1346BuildVars != null}.")
        }
        val buildVarsType = if (android1346BuildVars != null) "Lfy0;" else "Lcy0;"
        val buildVarsMethod = matchedBuildVars.single()
        val apiIdFieldType = "B"
        val apiIdWriteOpcode = Opcode.SPUT_BYTE
        val instructions = buildVarsMethod.implementation?.instructions?.toList()
            ?: throw PatchException("Telegram BuildVars static initializer has no implementation.")

        val apiIdFieldIndex = instructions.indices.firstOrNull { index ->
            val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
            instructions[index].opcode == apiIdWriteOpcode &&
                field?.definingClass == buildVarsType && field.name == "d" && field.type == apiIdFieldType
        } ?: throw PatchException("Could not locate the API ID assignment in Telegram BuildVars.")

        val apiHashFieldIndex = instructions.indices.firstOrNull { index ->
            val field = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
            instructions[index].opcode == com.android.tools.smali.dexlib2.Opcode.SPUT_OBJECT &&
                field?.definingClass == buildVarsType && field.name == "e" && field.type == "Ljava/lang/String;"
        } ?: throw PatchException("Could not locate the API hash assignment in Telegram BuildVars.")

        if (apiIdFieldIndex == 0 || apiHashFieldIndex == 0) {
            throw PatchException("Telegram BuildVars assignments do not have the expected constant producers.")
        }

        val apiIdProducer = instructions[apiIdFieldIndex - 1] as? OneRegisterInstruction
            ?: throw PatchException("API ID assignment is not preceded by a register constant.")
        val apiHashProducer = instructions[apiHashFieldIndex - 1] as? OneRegisterInstruction
            ?: throw PatchException("API hash assignment is not preceded by a register constant.")

        val apiIdOpcode = instructions[apiIdFieldIndex - 1].opcode
        if (apiIdOpcode != Opcode.CONST_4 &&
            apiIdOpcode != Opcode.CONST_16 &&
            apiIdOpcode != Opcode.CONST) {
            throw PatchException("Unexpected API ID constant instruction: $apiIdOpcode")
        }

        val apiHashOpcode = instructions[apiHashFieldIndex - 1].opcode
        if (apiHashOpcode != Opcode.CONST_STRING &&
            apiHashOpcode != Opcode.CONST_STRING_JUMBO) {
            throw PatchException("Unexpected API hash constant instruction: $apiHashOpcode")
        }

        val apiIdRegister = apiIdProducer.registerA
        val apiHashRegister = apiHashProducer.registerA
        val escapedHash = apiHash.replace("\\", "\\\\").replace("\"", "\\\"")

        // The 13.4.6 APP_ID field is a signed byte. Patch every verified read
        // with a full-width const so registered API IDs above 127 are preserved.
        val apiIdReadFingerprint = if (android1346BuildVars != null)
            telegram1346BuildVarsApiIdReadAndroidFingerprint
        else telegram1346BuildVarsApiIdReadWebFingerprint
        val apiIdReadMatches = apiIdReadFingerprint.matchAllOrNull().orEmpty()
        val apiIdReadCount = apiIdReadMatches.sumOf { it.instructionMatches.size }
        if (apiIdReadCount != 6) {
            throw PatchException("Expected exactly 6 Telegram 13.4.6 APP_ID byte reads; found $apiIdReadCount.")
        }
        apiIdReadMatches.forEach { match ->
            match.instructionMatches.map { it.index }.distinct().sortedDescending().forEach { index ->
                val read = match.method.implementation?.instructions?.elementAtOrNull(index)
                    ?: throw PatchException("APP_ID read instruction $index disappeared before mutation.")
                if (read.opcode != Opcode.SGET_BYTE) {
                    throw PatchException("Unexpected APP_ID read opcode at $index: ${read.opcode}")
                }
                val register = (read as? OneRegisterInstruction)?.registerA
                    ?: throw PatchException("APP_ID read at $index has no destination register.")
                match.method.replaceInstruction(index, "const v$register, 0x${apiId.toString(16)}")
            }
        }

        buildVarsMethod.replaceInstruction(
            apiHashFieldIndex - 1,
            "const-string/jumbo v$apiHashRegister, \"$escapedHash\"",
        )

        println("Registered Telegram API credentials applied (API ID $apiId; hash not logged).")
    }
}
