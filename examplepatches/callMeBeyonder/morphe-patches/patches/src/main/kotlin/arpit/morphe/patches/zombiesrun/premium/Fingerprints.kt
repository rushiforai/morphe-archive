package arpit.morphe.patches.zombiesrun.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Highest constant of the Zombies, Run! membership tier enum (ordinal 3). */
internal const val ZOMBIES_RUN_TOP_TIER = "Vip"

/** Highest constant of the Marvel Move membership tier enum (ordinal 2). */
internal const val MARVEL_TOP_TIER = "Founder"

/**
 * Upper bound for the number of concrete tier accessors a single enum may have.
 *
 * 12.5.4 has two for Zombies, Run! and three for Marvel Move (see
 * [tierAccessorFingerprint]); the bound lets a future build add an implementation
 * without breaking the patch, while a runaway match set still fails loudly instead of
 * rewriting unrelated methods.
 */
internal const val MAX_TIER_ACCESSORS = 8

/**
 * Matches the Zombies, Run! membership tier enum — `Lc1c;` in 12.5.4 (`classes.dex`).
 *
 * The class name is obfuscated, so the enum is identified by its `<clinit>` content: a
 * four-constant enum whose constants are `Free`, `Legacy`, `Subscriber` and `Vip`, in
 * that order. Verified against `smali/classes/c1c.smali`:
 *
 * ```smali
 * .class public final enum Lc1c;
 * .super Ljava/lang/Enum;
 * .field public static final enum X:Lc1c;   # Free
 * .field public static final enum Y:Lc1c;   # Legacy
 * .field public static final enum Z:Lc1c;   # Subscriber
 * .field public static final enum i0:Lc1c;  # Vip
 * .method static constructor <clinit>()V
 *     const-string v1, "Free"   / sput-object v0, Lc1c;->X:Lc1c;
 *     const-string v2, "Legacy" / sput-object v1, Lc1c;->Y:Lc1c;
 *     const-string v3, "Subscriber" / sput-object v2, Lc1c;->Z:Lc1c;
 *     const-string v4, "Vip"    / sput-object v3, Lc1c;->i0:Lc1c;
 * ```
 *
 * The four literals only ever co-occur in this class: a scan over all 13,754 smali files
 * of the 12.5.4 build returns `c1c` alone. The similarly named enums are no risk —
 * `Lpl6;` (`NONE PRO LEGACY VIP`), `Lnl6;` (`NONE PREVIOUS_APP_PURCHASE …`) and `Lhg3;`
 * (`VIP`, `Founder`) use upper-case constants and never contain all four literals.
 *
 * `<clinit>`, `values()` and `valueOf()` keep their names under R8 (they are required by
 * the runtime and by `java.lang.Enum`), which is why `name`/`returnType`/`superclass` can
 * be pinned here.
 */
object ZrTierEnumFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    superclass = "Ljava/lang/Enum;",
    strings = listOf("Free", "Legacy", "Subscriber", "Vip"),
)

/**
 * Matches the Marvel Move membership tier enum — `Lfe6;` in 12.5.4 (`classes.dex`).
 *
 * Same shape as [ZrTierEnumFingerprint] with three constants. Verified against
 * `smali/classes/fe6.smali`:
 *
 * ```smali
 * .class public final enum Lfe6;
 * .field public static final enum X:Lfe6;   # Free
 * .field public static final enum Y:Lfe6;   # Subscriber
 * .field public static final enum Z:Lfe6;   # Founder
 * ```
 *
 * `Free` + `Subscriber` + `Founder` co-occur only here across the whole 12.5.4 smali
 * tree. `Lhg3;` (the entitlement add-on enum) defines `Founder` but not `Free` or
 * `Subscriber`, so it cannot match.
 */
object MarvelTierEnumFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    superclass = "Ljava/lang/Enum;",
    strings = listOf("Free", "Subscriber", "Founder"),
)

/**
 * Builds the fingerprint for every concrete accessor that answers "what is the
 * account's membership tier?" for [tierType].
 *
 * The accessors are named `i()` in 12.5.4 but the name is obfuscated and meaningless, so
 * they are matched structurally: a `public final` no-argument method returning the tier
 * enum whose body only reads a field of that enum type and returns it. That shape is
 * exactly what R8 emits for a Kotlin interface-implementation getter, and it excludes
 * everything else that touches the enum:
 *
 * - `values()` returns `[L<enum>;` (array, not the enum);
 * - `valueOf(String)` takes a parameter;
 * - `compareTo(Object)` is `bridge synthetic` and calls the interface method;
 * - the interface declarations `Ld1c;->i()` / `Lge6;->i()` are abstract, so they have no
 *   instructions and fail the [readsTierField] check.
 *
 * Expected matches, all verified by scanning every `)Lc1c;` / `)Lfe6;` method in 12.5.4:
 *
 * | Enum | Accessors | Where the same object can come from |
 * |---|---|---|
 * | `Lc1c;` (Zombies, Run!) | 2 | `gw6.i()` — the synced membership; `l40.i()` — the paywall's rebuild of it |
 * | `Lfe6;` (Marvel Move) | 3 | `he6.i()` — synced; `bl6.i()` — the hard-coded `Free` default; `k40.i()` — the paywall's rebuild |
 *
 * All of them have to answer the top tier: the membership paywall (`Lkb;`) constructs
 * `l40`/`k40` from its own tier resolver and unconditionally writes the resulting
 * `Lwo6;` into the live `StateFlow` of the membership repository (`Lkl6;->j0`), so
 * patching only the synced accessors lets the paywall swap the app back to `Free`.
 *
 * The number of matches is not asserted here — the caller checks it against
 * [MAX_TIER_ACCESSORS] and reports the tier it was resolving, so a model change fails
 * with a message that names the enum.
 */
internal fun tierAccessorFingerprint(tierType: String): Fingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = tierType,
    parameters = emptyList(),
    custom = { method, _ -> method.readsTierField(tierType) },
)

/**
 * `true` when [this] is a pure getter of a [tierType] field: it reads a field whose type
 * is the tier enum, returns an object, and calls nothing.
 *
 * The "calls nothing" half is what pins the shape. In 12.5.4 the ZR accessors are
 * `.registers 2` bodies (`iget` of the sealed-class discriminator → `packed-switch` →
 * `iget-object` → `return-object`), the Marvel ones either the same shape or the
 * two-instruction `iget-object` → `return-object` of `bl6.i()`; none of them contains an
 * `invoke`. A method that computes a tier by *calling* something else is not an accessor
 * and must not be rewritten to a constant.
 */
private fun Method.readsTierField(tierType: String): Boolean {
    val instructions = implementation?.instructions ?: return false

    if (instructions.any { instruction -> instruction.opcode.name.startsWith("INVOKE") }) {
        return false
    }

    val readsTier = instructions.any { instruction ->
        instruction.opcode == Opcode.IGET_OBJECT &&
            instruction.getReference<FieldReference>()?.type == tierType
    }

    return readsTier && instructions.any { instruction -> instruction.opcode == Opcode.RETURN_OBJECT }
}

/**
 * Matches the `Memberships` value class — `Lwo6;` in 12.5.4 (`classes.dex`), the holder of
 * the two derived tier objects (`a: Ld1c;` = Zombies, Run!, `b: Lge6;` = Marvel Move).
 *
 * `toString()` keeps its name (the app formats this object into logs and analytics) and its
 * literals `"Memberships(zr="` / `", marvel="` only ever occur in this class, so the anchor
 * survives a rebuild. Verified against `smali/classes/wo6.smali:334`.
 */
object MembershipsClassFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Memberships(zr=", ", marvel="),
)

/**
 * Matches `Lwo6;->c(Ljava/util/Set;)Z` — "does the account own any entitlement in this
 * set?" — the single content-authorisation function of the app.
 *
 * Only three call sites exist in 12.5.4 (`Lm8b;->y`, the per-content unlock flow behind
 * `Lu8b;`; `Lpab;->a`, virtual-race unlock; `Ld6a;`, its Flow variant), and the run-queue
 * builder (`Ls36;`) skips anything they reject with `" is locked for player, skipping"`.
 *
 * Anchors, all verified against `smali/classes/wo6.smali:43`:
 * - class pinned by [MembershipsClassFingerprint];
 * - `public final (Ljava/util/Set;)Z` is unique in the class;
 * - the ordered filters follow the body: `check-cast Iterable` → `Iterable.iterator()` →
 *   `Enum.ordinal()` → `packed-switch` over the 21 entitlement ids →
 *   `Enum.compareTo(Enum)` for the tier comparisons.
 */
object ContentUnlockFingerprint : Fingerprint(
    classFingerprint = MembershipsClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Ljava/util/Set;"),
    filters = listOf(
        checkCast("Ljava/lang/Iterable;"),
        methodCall(
            definingClass = "Ljava/lang/Iterable;",
            name = "iterator",
            parameters = emptyList(),
            returnType = "Ljava/util/Iterator;",
        ),
        methodCall(
            definingClass = "Ljava/lang/Enum;",
            name = "ordinal",
            parameters = emptyList(),
            returnType = "I",
        ),
        opcode(Opcode.PACKED_SWITCH),
        methodCall(
            definingClass = "Ljava/lang/Enum;",
            name = "compareTo",
            returnType = "I",
        ),
    ),
)

/**
 * Recovers the static field that holds [constant] in the enum whose `<clinit>` is
 * [clinit].
 *
 * Enum constants are compiled as `const-string "Name"` → `invoke-direct Enum.<init>` →
 * `sput-object <field>`, so the constant's own `const-string` is followed by the store of
 * that constant (the `values()` array is stored later, and its field type is an array, not
 * the enum). The field name is therefore resolved from the bytecode instead of being
 * hardcoded — `Vip` is `i0` and `Founder` is `Z` in 12.5.4, but neither name is stable.
 *
 * @throws PatchException when no constant called [constant] exists or when the store that
 * follows it is not a field of [enumType] on [enumType].
 */
internal fun resolveEnumConstantField(
    clinit: Method,
    enumType: String,
    constant: String,
): FieldReference {
    val instructions = clinit.implementation?.instructions?.toList()
        ?: throw PatchException(
            "The <clinit> of $enumType has no implementation; cannot resolve \"$constant\".",
        )

    val constantIndex = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.CONST_STRING &&
            instruction.getReference<StringReference>()?.string == constant
    }
    if (constantIndex < 0) {
        throw PatchException("$enumType does not define a \"$constant\" constant.")
    }

    return instructions.subList(constantIndex + 1, instructions.size)
        .asSequence()
        .filter { instruction -> instruction.opcode == Opcode.SPUT_OBJECT }
        .mapNotNull { instruction -> instruction.getReference<FieldReference>() }
        .firstOrNull { field -> field.definingClass == enumType && field.type == enumType }
        ?: throw PatchException(
            "Could not find the static $enumType field that stores the \"$constant\" " +
                "constant of $enumType.",
        )
}
