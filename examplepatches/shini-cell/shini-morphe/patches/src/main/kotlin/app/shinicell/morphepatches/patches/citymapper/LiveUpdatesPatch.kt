package app.shinicell.morphepatches.patches.citymapper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.shinicell.morphepatches.patches.shared.Constants.COMPATIBILITY_CITYMAPPER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val CHIP_FORMATTER_CLASS =
    "Lapp/shinicell/morphepatches/extension/citymapper/LiveUpdateChipFormatter;"

internal object FamiliarFlagInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("familiar"),
)

internal object UseLiveUpdateNotificationFingerprint : Fingerprint(
    strings = listOf("useLiveUpdateNotification"),
)

internal class FamiliarLiveUpdateEnabledFingerprint(
    familiarFlagClass: String,
) : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = familiarFlagClass,
            type = "[Lkotlin/reflect/KProperty;",
            opcode = Opcode.SGET_OBJECT,
        ),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue",
            returnType = "Z",
        ),
    ),
)

internal object SetShortCriticalTextFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("android.shortCriticalText"),
)

internal object NotificationBuilderFromNotificationFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/app/Notification;"),
    filters = listOf(
        string("android.title"),
        opcode(Opcode.IPUT_OBJECT),
        string("android.text"),
        opcode(Opcode.IPUT_OBJECT),
    ),
)

@Suppress("unused")
val citymapperLiveUpdatesPatch = bytecodePatch(
    name = "Enable Live Updates",
    description = "Forces Citymapper's familiar GO trip notification to use Android 16 Live Updates and formats status bar chip text across all travel modes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CITYMAPPER)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Force familiar.useLiveUpdateNotification reader to return true.
        val flagMatches = FamiliarFlagInitFingerprint.matchAllOrNull()
            ?.filter { UseLiveUpdateNotificationFingerprint.matchOrNull(it.classDef) != null }
            .orEmpty()
        require(flagMatches.size == 1) {
            "FamiliarFlagInitFingerprint + UseLiveUpdateNotificationFingerprint matched ${flagMatches.size} classes: " +
                flagMatches.joinToString { "${it.classDef.type}->${it.method.name}" }
        }
        val familiarFlagClass = flagMatches.single().classDef.type

        val gateMatches = FamiliarLiveUpdateEnabledFingerprint(familiarFlagClass)
            .matchAllOrNull()
            .orEmpty()
        require(gateMatches.size == 1) {
            "FamiliarLiveUpdateEnabledFingerprint matched ${gateMatches.size} methods for $familiarFlagClass: " +
                gateMatches.joinToString { "${it.classDef.type}->${it.method.name}" }
        }

        gateMatches.single().method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // 2. Hook NotificationCompat.Builder.setShortCriticalText(String) to format chip text cleanly.
        val chipMatches = SetShortCriticalTextFingerprint.matchAllOrNull().orEmpty()
        require(chipMatches.size == 1) {
            "SetShortCriticalTextFingerprint matched ${chipMatches.size} methods: " +
                chipMatches.joinToString { "${it.classDef.type}->${it.method.name}" }
        }
        val chipMatch = chipMatches.single()
        val builderClass = chipMatch.classDef.type

        val builderCtorMatch = NotificationBuilderFromNotificationFingerprint
            .matchOrNull(chipMatch.classDef)
            ?: error("NotificationBuilderFromNotificationFingerprint did not match on $builderClass")

        val titleField = (builderCtorMatch.instructionMatches[1].instruction as ReferenceInstruction)
            .reference as FieldReference
        val textField = (builderCtorMatch.instructionMatches[3].instruction as ReferenceInstruction)
            .reference as FieldReference

        chipMatch.method.addInstructions(
            0,
            """
                iget-object v0, p0, $builderClass->${titleField.name}:${titleField.type}
                iget-object v1, p0, $builderClass->${textField.name}:${textField.type}
                invoke-static {p1, v0, v1}, $CHIP_FORMATTER_CLASS->format(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
                move-result-object p1
            """.trimIndent(),
        )
    }
}
