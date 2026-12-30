package app.scrl.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Ported from rushiforai's SCRL 1.33 patch. In 2.1 the old static
// isPremium(CustomerInfo) helper is gone. The equivalent local premium state is
// a dedicated three-input flow combiner: nullable override, persisted premium,
// and the secondary premium source. Its result feeds both the synchronous
// getter and the reactive UI flows.
private val premiumStateCombiner = Fingerprint(
    name = "invokeSuspend",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, classDef ->
        val fields = classDef.fields.filter {
            AccessFlags.SYNTHETIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        val fieldReads = instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.IGET_OBJECT || instruction.opcode == Opcode.IGET_BOOLEAN
        }.mapNotNull { (index, instruction) ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { index to it }
        }
        val booleanValueOfIndex = instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Ljava/lang/Boolean;" &&
                reference.name == "valueOf" &&
                reference.parameterTypes == listOf("Z") &&
                reference.returnType == "Ljava/lang/Boolean;"
        }

        fields.map { it.type } == listOf("Ljava/lang/Boolean;", "Z", "Z") &&
            fieldReads.map { it.second.type } == listOf("Ljava/lang/Boolean;", "Z", "Z") &&
            fieldReads.all { it.second.definingClass == classDef.type } &&
            booleanValueOfIndex > fieldReads.last().first
    },
)

@Suppress("unused")
val scrlUnlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Enable SCRL's local premium state. Does not grant server-side entitlements.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "SCRL",
            packageName = "com.appostrophe.scrl",
            apkFileType = ApkFileType.APKM,
            appIconColor = 0xEFC67A,
            targets = listOf(
                AppTarget(version = "2.1", versionCode = 324, isExperimental = false, minSdk = 32),
                AppTarget(version = "2.2.1", versionCode = 330, isExperimental = false, minSdk = 32),
            ),
        ),
    )

    execute {
        val supported = mapOf(
            "2.1" to "324",
            "2.2.1" to "330",
        )
        if (packageMetadata.packageName != "com.appostrophe.scrl" ||
            supported[packageMetadata.versionName] != packageMetadata.versionCode
        ) {
            throw PatchException(
                "Unlock premium supports only SCRL 2.1 (version code 324) " +
                    "and 2.2.1 (version code 330).",
            )
        }

        premiumStateCombiner.matchAll(1..1).single().method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent(),
        )
    }
}
