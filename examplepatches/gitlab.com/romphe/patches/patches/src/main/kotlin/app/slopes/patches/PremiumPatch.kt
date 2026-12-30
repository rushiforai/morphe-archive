package app.slopes.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Slopes keeps its pass/membership status in one obfuscated controller class
// (2026.16: Li3/d;, 2026.19: Lr3/d;, 2026.21/2026.22/2026.23: Lz2;). Class and method names are renamed on
// every build, so all fingerprints anchor on ordered calls into stable,
// non-obfuscated types: java.time.Instant and the app's Moshi data classes
// AccountPurchases / UnusedPass, whose class names survive R8 because Moshi's
// generated adapters reference them by string.
//
// Three gates are patched:
//   expiration ()Ljava/time/Instant;  - pass expiration instant
//   active     ()Z                    - "has an active, non-expired pass"
//   anyPass    ()Z                    - "has any pass/membership on file"

private fun orderedInstructionsMatch(
    instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
    matchers: List<(com.android.tools.smali.dexlib2.iface.instruction.Instruction) -> Boolean>,
): Boolean {
    var index = 0
    for (instruction in instructions) {
        if (index < matchers.size && matchers[index](instruction)) index++
    }
    return index == matchers.size
}

private fun instantCall(name: String): (com.android.tools.smali.dexlib2.iface.instruction.Instruction) -> Boolean =
    { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == "Ljava/time/Instant;" && reference.name == name
    }

private fun accountPurchasesField(
    opcode: Opcode,
    type: String,
    definingClass: String = "Lcom/consumedbycode/slopes/data/AccountPurchases;",
): (com.android.tools.smali.dexlib2.iface.instruction.Instruction) -> Boolean =
    { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        instruction.opcode == opcode && reference?.definingClass == definingClass && reference.type == type
    }

// The expiration getter has two paths, both present in program order:
// debug/simulated: Instant.now().plusSeconds(5184000), real: reads
// AccountPurchases' Instant field (passRangeExpiration).
private val passExpirationFingerprint = Fingerprint(
    returnType = "Ljava/time/Instant;",
    parameters = emptyList(),
    custom = { method, _ ->
        orderedInstructionsMatch(
            method.implementation?.instructions?.toList().orEmpty(),
            listOf(
                instantCall("now"),
                instantCall("plusSeconds"),
                accountPurchasesField(Opcode.IGET_OBJECT, "Ljava/time/Instant;"),
            ),
        )
    },
)

// The active-pass gate calls the expiration getter and compares it against
// Instant.now() via isAfter.
private val isSubscribedFingerprint = Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, _ ->
        orderedInstructionsMatch(
            method.implementation?.instructions?.toList().orEmpty(),
            listOf(instantCall("now"), instantCall("isAfter")),
        )
    },
)

// The has-any-pass gate reads an AccountPurchases List field, then iterates
// UnusedPass checking a boolean field. Field names are obfuscated, so the
// match is on definingClass + type only.
private val hasAnyPassFingerprint = Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, _ ->
        orderedInstructionsMatch(
            method.implementation?.instructions?.toList().orEmpty(),
            listOf(
                accountPurchasesField(Opcode.IGET_OBJECT, "Ljava/util/List;"),
                accountPurchasesField(
                    Opcode.IGET_BOOLEAN,
                    "Z",
                    "Lcom/consumedbycode/slopes/vo/UnusedPass;",
                ),
            ),
        )
    },
)

val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Use a perpetual local pass status. Does not grant server-side entitlements.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "Slopes",
            packageName = "com.consumedbycode.slopes",
            appIconColor = 0x1565C0,
            targets = listOf(
                AppTarget(version = "2026.16", versionCode = 2821, isExperimental = false, minSdk = 26),
                AppTarget(version = "2026.19", versionCode = 3662, isExperimental = false, minSdk = 26),
                AppTarget(version = "2026.21", versionCode = 3915, isExperimental = false, minSdk = 32),
                AppTarget(version = "2026.22", versionCode = 4091, isExperimental = false, minSdk = 32),
                AppTarget(version = "2026.23", versionCode = 4131, isExperimental = false, minSdk = 32),
            ),
        ),
    )

    execute {
        val supported = mapOf(
            "2026.16" to "2821",
            "2026.19" to "3662",
            "2026.21" to "3915",
            "2026.22" to "4091",
            "2026.23" to "4131",
        )
        if (packageMetadata.packageName != "com.consumedbycode.slopes" ||
            supported[packageMetadata.versionName] != packageMetadata.versionCode
        ) {
            throw PatchException(
                "Unlock premium supports only Slopes 2026.16 (version code 2821), " +
                    "2026.19 (version code 3662), 2026.21 (version code 3915), " +
                    "2026.22 (version code 4091), and 2026.23 (version code 4131).",
            )
        }

        // Inject a far-future expiration (now + ~63 years, 2_000_000_000
        // seconds) so every downstream status computation treats the pass as
        // perpetually current. Using p0 and (v0, v1) requires only .locals 2
        // (2026.21 declares .locals 2; 2026.16/2026.19 declare .locals 3).
        passExpirationFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            """
                invoke-static { }, Ljava/time/Instant;->now()Ljava/time/Instant;
                move-result-object p0
                const-wide/32 v0, 0x77359400
                invoke-virtual { p0, v0, v1 }, Ljava/time/Instant;->plusSeconds(J)Ljava/time/Instant;
                move-result-object p0
                return-object p0
            """.trimIndent(),
        )

        // Force the "has an active, non-expired pass" gate to true.
        isSubscribedFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // Force the "has any pass/membership on file" gate to true.
        hasAnyPassFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
    }
}
