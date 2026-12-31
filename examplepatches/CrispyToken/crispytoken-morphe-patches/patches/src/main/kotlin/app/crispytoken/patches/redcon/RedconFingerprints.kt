package app.crispytoken.patches.redcon

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Fingerprints for REDCON 2.3.2 (build 12030201).
 *
 * The update retained the game logic but R8 renamed most obfuscated classes into
 * the default package and renamed many members. These descriptors were checked
 * against the supplied base APK's baksmali output, not inferred from the old
 * 2.2.0 names.
 */

/** o3/m1.e(player) availability gate -> ee.g(je). */
object ItemAvailabilityFingerprint : Fingerprint(
    definingClass = "Lee;",
    name = "g",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lje;"),
    filters = listOf(
        methodCall(definingClass = "Lra;", name = "I"),
        fieldAccess(opcode = Opcode.IGET, type = "I"),
    ),
)

/** q3/b.E()I premium-tier getter, became o4/P()I. */
object PremiumTierFingerprint : Fingerprint(
    definingClass = "Lo4;",
    name = "P",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lra;", name = "I"),
        methodCall(definingClass = "Ljava/lang/Integer;", name = "numberOfLeadingZeros"),
    ),
)

/** c1/a installer collector, now lr/F with gate fields j and l. */
object InstallerGateFingerprint : Fingerprint(
    definingClass = "Llr;",
    name = "F",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        "Lnet/hexage/redcon/MainActivity;",
        "Landroid/content/pm/PackageManager;",
        "Landroid/content/pm/PackageInfo;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/pm/PackageManager;",
            name = "getInstallerPackageName",
        ),
    ),
)

/** mojo/GameLoop.nextFrame(J)V is unchanged. */
object GameLoopNextFrameFingerprint : Fingerprint(
    definingClass = "Lmojo/GameLoop;",
    name = "nextFrame",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("J"),
)

/** o3/p1.f(I)I XP-to-level scan, retained as je/f(I)I. */
object LevelFromXpFingerprint : Fingerprint(
    definingClass = "Lje;",
    name = "f",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("I"),
)

/** o3/m1.c(player) maximum count, now ee/e(je). */
object EquipmentMaxCountFingerprint : Fingerprint(
    definingClass = "Lee;",
    name = "e",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Lje;"),
)

/** o3/q1.readDatum, now me.readDatum(Log); turret cap is fe.h. */
object ItemDataLoaderFingerprint : Fingerprint(
    definingClass = "Lme;",
    name = "readDatum",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Log;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lfe;",
            name = "h",
            type = "I",
            opcode = Opcode.IPUT,
        ),
    ),
)

/** o3/z0.readDatum fort-ID reader, now y8/readDatum(Log). */
object FortIdReadFingerprint : Fingerprint(
    definingClass = "Ly8;",
    name = "readDatum",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Log;"),
    filters = listOf(
        methodCall(definingClass = "Log;", name = "s"),
    ),
)

/** m3/b.l() game-data loader, now dc/p()Z; global table is l6.b. */
object GameDataStoredFingerprint : Fingerprint(
    definingClass = "Ldc;",
    name = "p",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "Ll6;",
            name = "b",
            type = "[Ll6;",
            opcode = Opcode.SPUT_OBJECT,
        ),
    ),
)

/** q3/b.O(saved stream, variant) -> o4/Z(m4, int). */
object SavedFortLoadFingerprint : Fingerprint(
    definingClass = "Lo4;",
    name = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lm4;", "I"),
    filters = listOf(
        methodCall(definingClass = "Lm4;", name = "b"),
    ),
)

/** Five 32-cell array allocations expanded to 64 cells. */
object GridCapS0StaticFingerprint : Fingerprint(
    definingClass = "Lr8;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
)

object GridCapS0CtorFingerprint : Fingerprint(
    definingClass = "Lr8;",
    name = "<init>",
    returnType = "V",
    parameters = emptyList(),
)

object GridCapU0CtorFingerprint : Fingerprint(
    definingClass = "Lt8;",
    name = "<init>",
    returnType = "V",
    parameters = emptyList(),
)

object GridCapN3AStaticFingerprint : Fingerprint(
    definingClass = "La;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
)

object GridCapN3CQFingerprint : Fingerprint(
    definingClass = "Lq;",
    name = "v",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lr8;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lc;",
            name = "p",
            type = "[Ltg;",
            opcode = Opcode.SPUT_OBJECT,
        ),
    ),
)

/** mojo/Platform.g0(I)[B save reader, now o0(I)[B. */
object PlatformSaveReadFingerprint : Fingerprint(
    definingClass = "Lmojo/Platform;",
    name = "o0",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "[B",
    parameters = listOf("I"),
)

/** m3/b.q() save writer, now dc/u()V. */
object GameSaveWriterFingerprint : Fingerprint(
    definingClass = "Ldc;",
    name = "u",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
)
