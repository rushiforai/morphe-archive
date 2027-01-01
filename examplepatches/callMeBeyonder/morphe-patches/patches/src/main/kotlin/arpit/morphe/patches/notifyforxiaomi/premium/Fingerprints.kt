package arpit.morphe.patches.notifyforxiaomi.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Fingerprint anchors for Notify for Xiaomi's generated license modules.
 *
 * Every gated feature calls a generated module entry `(Context[, Z])I` that returns
 * an obfuscated integer license state; callers compare it against a value decoded
 * by a static `(I)I` byte-table decoder in the same class. The entry wrappers are
 * thin junk-loop shells delegating to a `(Context;Z)I` worker on `this`.
 *
 * Identification strategy (no obfuscated class/method names anywhere): each entry
 * is matched by its public-final signature, the two leading `iget int` field reads
 * on `this`, its junk-loop template (SDK calls in smali order), and one
 * module-unique junk string or literal from the wrapper body (verified to occur
 * exactly once in classes3 smali). Worker methods are pinned through the entry
 * fingerprint with `classFingerprint`. Compatibility is pinned to 25.0.4, so the
 * per-build junk anchors are deterministic for the only supported target.
 *
 * Return values (see UnlockPremiumPatch):
 * - "valid-encoded" modules return the specific byte their licensed callers compare
 *   against, read from the smali fill-array-data tables.
 * - "blocked-encoded" modules return -1, which can never equal any table byte
 *   (tables only contain 0x00..0x7f), so every `== blocked` gate opens.
 * - Three modules have a second decoder whose valid encoding differs at one
 *   external call site; those single decoder indices are aligned by conditional
 *   decoder patches.
 */

private fun igetIntField() = fieldAccess(
    opcode = Opcode.IGET,
    definingClass = "this",
    type = "I",
)

private fun delegateToWorker() = methodCall(
    definingClass = "this",
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "I",
)

private fun bundleInit() = methodCall(
    definingClass = "Landroid/os/Bundle;",
    name = "<init>",
    parameters = emptyList(),
    returnType = "V",
)

private fun stringValueOf() = methodCall(
    definingClass = "Ljava/lang/String;",
    name = "valueOf",
    parameters = listOf("I"),
    returnType = "Ljava/lang/String;",
)

private fun bundlePutString() = methodCall(
    definingClass = "Landroid/os/BaseBundle;",
    name = "putString",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

private fun bundlePutInt() = methodCall(
    definingClass = "Landroid/os/BaseBundle;",
    name = "putInt",
    parameters = listOf("Ljava/lang/String;", "I"),
)

private fun stringSplit() = methodCall(
    definingClass = "Ljava/lang/String;",
    name = "split",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "[Ljava/lang/String;",
)

private fun stringContains() = methodCall(
    definingClass = "Ljava/lang/String;",
    name = "contains",
    parameters = listOf("Ljava/lang/CharSequence;"),
    returnType = "Z",
)

private fun classForName() = methodCall(
    definingClass = "Ljava/lang/Class;",
    name = "forName",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Ljava/lang/Class;",
)

private fun getDeclaredMethod() = methodCall(
    definingClass = "Ljava/lang/Class;",
    name = "getDeclaredMethod",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Class;"),
    returnType = "Ljava/lang/reflect/Method;",
)

private fun currentTimeMillis() = methodCall(
    definingClass = "Ljava/lang/System;",
    name = "currentTimeMillis",
    parameters = emptyList(),
    returnType = "J",
)

// ---------------------------------------------------------------------------
// Valid-encoded modules: callers compare `entry == decoder(validIndex)`, so the
// entry must return that exact decoded byte.
// ---------------------------------------------------------------------------

/**
 * `Laq4;->O(Landroid/content/Context;)I` (classes3 `aq4.smali:21443`): EXT license
 * entry. Decoder `p` table: p(52)=p(78)=p(120)=0x5d, the value every licensed
 * caller compares against (za5 power-nap/EXT flow, tz, Watchfaces banner hide).
 * Patch return: 0x5d.
 */
object Aq4ExtEntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        literal(0x2f),
        string("RkE4"),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "substring",
            parameters = listOf("I"),
            returnType = "Ljava/lang/String;",
        ),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "concat",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "Ljava/lang/String;",
        ),
        delegateToWorker(),
    ),
)

/**
 * `Laq4;->P(Landroid/content/Context;Z)I` (classes3 `aq4.smali:21519`): EXT worker,
 * called directly by the power-nap extras caller (tz). Same class as
 * [Aq4ExtEntryFingerprint]; junk strings "stkQ"/"fIBL" precede the first
 * `BaseBundle.putString`. Patch return: 0x5d.
 */
object Aq4ExtWorkerFingerprint : Fingerprint(
    classFingerprint = Aq4ExtEntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        bundleInit(),
        string("stkQ"),
        string("fIBL"),
        bundlePutString(),
    ),
)

/**
 * `Laq4;->g(I)I` (classes3 `aq4.smali:8327`): secondary EXT decoder. Its valid
 * encoding g(63)=0x5a differs from the primary p-table valid byte 0x5d (used by
 * the workout laps caller in e61). The patch aligns only index 63 to 0x5d.
 */
object Aq4SecondaryDecoderFingerprint : Fingerprint(
    classFingerprint = Aq4ExtEntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("I"),
    filters = listOf(
        currentTimeMillis(),
        string("E"),
        string("p"),
        literal(0x57),
        literal(0x80),
        opcode(Opcode.FILL_ARRAY_DATA),
        opcode(Opcode.AGET_BYTE),
    ),
)

/**
 * `Le05;->E(Landroid/content/Context;)I` (classes3 `e05.smali:12808`): PRO entry.
 * Decoder `n` table: n(76)=0x5b (za5 addons/apps/games prerequisite check).
 * Patch return: 0x5b.
 */
object E05ProEntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        bundleInit(),
        literal(0x32),
        stringValueOf(),
        string("WPQbpb"),
        string("G2g"),
        bundlePutString(),
        literal(0x7a),
        bundlePutInt(),
        delegateToWorker(),
    ),
)

/**
 * `Le05;->F(Landroid/content/Context;Z)I` (classes3 `e05.smali:12943`): PRO worker.
 * Same class as [E05ProEntryFingerprint]; junk strings "rnTRrGM3"/"0orxezdN"
 * bracket the toLowerCase/split/contains junk loop. Patch return: 0x5b.
 */
object E05ProWorkerFingerprint : Fingerprint(
    classFingerprint = E05ProEntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        string("rnTRrGM3"),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "toLowerCase",
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
        ),
        string("m"),
        stringSplit(),
        string("0orxezdN"),
        stringContains(),
    ),
)

/**
 * `Le05;->j(I)I` (classes3 `e05.smali:8545`): secondary PRO decoder. Its table
 * value j(76)=0x53 differs from the primary n-table valid byte 0x5b (used by the
 * SMS listener caller). The patch aligns only index 76 to 0x5b. Verified
 * discrepancy from smali: j-table is a distinct byte array (j[76]=0x53) while
 * n[76]=0x5b, so no single entry return can satisfy both external callers.
 */
object E05SecondaryDecoderFingerprint : Fingerprint(
    classFingerprint = E05ProEntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("I"),
    filters = listOf(
        currentTimeMillis(),
        string("FamM"),
        string("JuksBr"),
        literal(0x2e),
        literal(0x80),
        opcode(Opcode.FILL_ARRAY_DATA),
        opcode(Opcode.AGET_BYTE),
    ),
)

/**
 * `Lvs4;->U(Landroid/content/Context;)I` (classes3 `vs4.smali:24207`): entry whose
 * licensed callers compare `== z(123)` (dg0). Decoder `z` table: z(123)=0x58.
 * The secondary decoder value u(115)=0x1a is the blocked encoding, so returning
 * 0x58 satisfies both callers with no alignment. Patch return: 0x58.
 */
object Vs4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        methodCall(
            definingClass = "Ljava/lang/Object;",
            name = "getClass",
            parameters = emptyList(),
            returnType = "Ljava/lang/Class;",
        ),
        string("I90d"),
        methodCall(
            definingClass = "Ljava/lang/Class;",
            name = "getDeclaredField",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "Ljava/lang/reflect/Field;",
        ),
        methodCall(
            definingClass = "Ljava/lang/reflect/AccessibleObject;",
            name = "setAccessible",
            parameters = listOf("Z"),
            returnType = "V",
        ),
        string("G2Mv"),
        methodCall(
            definingClass = "Ljava/lang/reflect/Field;",
            name = "set",
            parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            returnType = "V",
        ),
        delegateToWorker(),
    ),
)

/**
 * `Lrs4;->l0(Landroid/content/Context;)I` (classes3 `rs4.smali:29509`): entry whose
 * licensed callers compare `== P(105)` (fj5/li5 GMaps style flows). Decoder `P`
 * table: P(105)=0x63. The secondary decoder blocked value I(6)=0x3d differs, so
 * returning 0x63 satisfies all callers. Patch return: 0x63.
 */
object Rs4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("vHIgT"),
        classForName(),
        string("Jbpk5"),
        getDeclaredMethod(),
        delegateToWorker(),
    ),
)

/**
 * `Lcy4;->V(Landroid/content/Context;Z)I` (classes3 `cy4.smali:23901`): workout
 * settings worker entry. Licensed caller compares `== w(27)` (t55). Decoder `w`
 * table: w(27)=0x2e. Patch return: 0x2e.
 */
object Cy4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        string("ZIUrW"),
        classForName(),
        string("OUdmJ"),
        getDeclaredMethod(),
    ),
)

/**
 * `Lcy4;->y(I)I` (classes3 `cy4.smali:15846`): secondary decoder. Its valid
 * encoding y(118)=0x66 differs from the primary w-table valid byte 0x2e (used by
 * the notification-settings caller in yh). The patch aligns only index 118 to 0x2e.
 */
object Cy4SecondaryDecoderFingerprint : Fingerprint(
    classFingerprint = Cy4EntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("I"),
    filters = listOf(
        string("wt469z"),
        classForName(),
        string("sk5V"),
        literal(0x80),
        opcode(Opcode.FILL_ARRAY_DATA),
        opcode(Opcode.AGET_BYTE),
    ),
)

// ---------------------------------------------------------------------------
// Blocked-encoded modules: every known caller is `entry == decoder(blockedIndex)`
// (or equivalently `entry != decoder(validIndex)` where the blocked byte repeats
// at all blocked indices). Returning -1 opens all of them.
// ---------------------------------------------------------------------------

/**
 * `Lxm4;->O(Landroid/content/Context;)I` (classes3 `xm4.smali:21891`): BodyLab PRO
 * calls compare `== i(117)`; decoder `i` table: i(117)=i(42)=0x7a (blocked).
 * Junk-loop literals 0x5b4f/0xbb/0x7d are module-unique. Patch return: -1.
 */
object Xm4BodyLabFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        literal(0x5b4f),
        literal(0xbb),
        literal(0x7d),
        delegateToWorker(),
    ),
)

/**
 * `Ltq4;->X(Landroid/content/Context;)I` (classes3 `tq4.smali:25496`): widget PRO
 * gates compare `== D(31/32/44/45/61/78)`; decoder `D` table: all = 0x6f
 * (blocked). Patch return: -1.
 */
object Tq4WidgetFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("TGCa8rhM"),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "toLowerCase",
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
        ),
        string("p"),
        stringSplit(),
        string("YVDlnZcB"),
        stringContains(),
        delegateToWorker(),
    ),
)

/**
 * `Lpp4;->Q(Landroid/content/Context;)I` (classes3 `pp4.smali:22435`): settings
 * gates compare `== w(80)` (blocked; w(11)/w(47) repeats verified same shape).
 * Patch return: -1.
 */
object Pp4SettingsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("SKqEeS9M"),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "toLowerCase",
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
        ),
        string("P"),
        stringSplit(),
        string("SQQlYOtQ"),
        stringContains(),
        delegateToWorker(),
    ),
)

/**
 * `Lhn4;->i0(Landroid/content/Context;)I` (classes3 `hn4.smali:28856`): callers are
 * `== E(50)` / `== E(74)` blocked shapes (lj5 buy-first toast, nh5). Decoder `E`
 * table: E(50)=E(74)=0x25 (blocked). Patch return: -1.
 */
object Hn4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("uFOEhe48"),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "toLowerCase",
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
        ),
        string("S"),
        stringSplit(),
        string("6oD20RHX"),
        stringContains(),
        delegateToWorker(),
    ),
)

/**
 * `Lfr4;->R(Landroid/content/Context;)I` (classes3 `fr4.smali:22328`): widget and
 * ug5 callers are `== q(6)` / `!= q(81)` blocked shapes. Decoder `q`: q(6)=0x37.
 * Patch return: -1.
 */
object Fr4WorkoutFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("4I03"),
        string("q"),
        stringSplit(),
        string("BzQ7I"),
        methodCall(
            definingClass = "Ljava/lang/Math;",
            name = "min",
            parameters = listOf("I", "I"),
            returnType = "I",
        ),
        methodCall(
            definingClass = "this",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "I",
        ),
        delegateToWorker(),
    ),
)

/**
 * `Lfn4;->E(Landroid/content/Context;)I` (classes3 `fn4.smali:12294`): PhoneLost
 * callers compare `== e(55)` / `== e(34)` (blocked shapes; e(55)=0x2d).
 * Patch return: -1.
 */
object Fn4PhoneLostFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("D4g6"),
        string("D"),
        stringSplit(),
        string("4UDCr"),
        methodCall(
            definingClass = "Ljava/lang/Math;",
            name = "min",
            parameters = listOf("I", "I"),
            returnType = "I",
        ),
        methodCall(
            definingClass = "this",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "I",
        ),
        delegateToWorker(),
    ),
)

/**
 * `Lcp4;->j0(Landroid/content/Context;)I` (classes3 `cp4.smali:28535`): callers
 * compare `== I(81)` / `== I(65)`; decoder `I`: I(81)=I(65)=0x19 (blocked).
 * Patch return: -1.
 */
object Cp4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("V7X7"),
        string("g"),
        stringSplit(),
        string("rqQfc"),
        methodCall(
            definingClass = "Ljava/lang/Math;",
            name = "min",
            parameters = listOf("I", "I"),
            returnType = "I",
        ),
        methodCall(
            definingClass = "this",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "I",
        ),
        delegateToWorker(),
    ),
)

/**
 * `Lzx4;->i0(Landroid/content/Context;)I` (classes3 `zx4.smali:28365`): sleep
 * stats caller compares `== H(88)` (blocked; H(88)=0x69). Patch return: -1.
 */
object Zx4SleepStatsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("QqX3"),
        string("b"),
        stringSplit(),
        string("XrWUt"),
        methodCall(
            definingClass = "Ljava/lang/Math;",
            name = "min",
            parameters = listOf("I", "I"),
            returnType = "I",
        ),
        methodCall(
            definingClass = "this",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "I",
        ),
        delegateToWorker(),
    ),
)

/**
 * `Lbp4;->Z(Landroid/content/Context;)I` (classes3 `bp4.smali:25882`): weight
 * widget / incoming-call callers compare `== A(runtime)` / `== F(11)` (blocked
 * shapes against both decoders). Patch return: -1.
 */
object Bp4WeightFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("Sb1LM"),
        classForName(),
        string("BKNuW"),
        getDeclaredMethod(),
        delegateToWorker(),
    ),
)

/**
 * `Lkp4;->Z(Landroid/content/Context;)I` (classes3 `kp4.smali:25285`): BodyLab
 * coffee / workout callers compare `== G(11)` / `!= G(70)` / `== G(28)` (blocked
 * shapes; G(11)=0x63). Patch return: -1.
 */
object Kp4CoffeeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("v00Scn"),
        classForName(),
        string("DXRj"),
        getDeclaredMethod(),
        delegateToWorker(),
    ),
)

/**
 * `Lsz4;->U(Landroid/content/Context;)I` (classes3 `sz4.smali:24069`): callers are
 * `== p(39)` / `!= p(26)` (blocked shapes; p(39)=0x6a). Patch return: -1.
 */
object Sz4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("R80hi"),
        classForName(),
        string("PdsLh"),
        getDeclaredMethod(),
        delegateToWorker(),
    ),
)

/**
 * `Lrt4;->B(Landroid/content/Context;)I` (classes3 `rt4.smali:10774`): GMaps style
 * callers are `!= g(77)` allowed / `== g(59)` grouped-locked shapes;
 * g(77)=g(59)=0x21 (blocked). Patch return: -1.
 */
object Rt4MapsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("LJSfHL"),
        classForName(),
        string("Lw2i"),
        getDeclaredMethod(),
        delegateToWorker(),
    ),
)

/**
 * `Lvq4;->b0(Landroid/content/Context;)I` (classes3 `vq4.smali:26243`): mode
 * widgets compare `== y(35)` / `== y(10)` / `== y(95)`; y(35)=y(10)=0x14 (blocked).
 * Patch return: -1.
 */
object Vq4ModesFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("FoQ8"),
        string("rc1M"),
        string("j7g0"),
        string("Rtad"),
        delegateToWorker(),
    ),
)

/**
 * `Ltt4;->Y(Landroid/content/Context;)I` (classes3 `tt4.smali:24429`): BodyLab
 * start caller compares `== u(61)`; u(61)=0x5d in this module's own table
 * (blocked shape). Patch return: -1.
 */
object Tt4BodyLabStartFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("msVZ"),
        string("xGCe"),
        string("Lmq6"),
        string("ZrhD"),
        delegateToWorker(),
    ),
)

/**
 * `Llq4;->J(Landroid/content/Context;)I` (classes3 `lq4.smali:21283`): notification
 * caller compares `== j(76)`; j(76)=0x2a (blocked). Patch return: -1.
 */
object Lq4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("D1Wv"),
        string("Xaph"),
        string("F4N8"),
        string("XgsN"),
        delegateToWorker(),
    ),
)

/**
 * `Lvm4;->d0(Landroid/content/Context;)I` (classes3 `vm4.smali:26685`): BodyLab
 * measure callers compare `== y(5)` / `!= y(16)` (blocked shapes; y(5)=0x67).
 * Patch return: -1.
 */
object Vm4BodyLabMeasureFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        bundleInit(),
        literal(0x26),
        stringValueOf(),
        string("R9LWW"),
        string("yN"),
        bundlePutString(),
        literal(0x87),
        bundlePutInt(),
        delegateToWorker(),
    ),
)

/**
 * `Lmr4;->G(Landroid/content/Context;)I` (classes3 `mr4.smali:16923`): callers
 * compare `== e(18)` / `== j(57)` against both decoders (blocked shapes;
 * e(18)=0x1c, j(57)=0x62). Patch return: -1.
 */
object Mr4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        bundleInit(),
        literal(0x1d),
        stringValueOf(),
        string("tZHy"),
        string("GWz"),
        bundlePutString(),
        literal(0xba),
        bundlePutInt(),
        delegateToWorker(),
    ),
)

/**
 * `Lez4;->Z(Landroid/content/Context;)I` (classes3 `ez4.smali:25857`): callers
 * compare `== A(40)` / `== I(3)` against both decoders (blocked shapes;
 * A(40)=0x63, I(3)=0x45). Patch return: -1.
 */
object Ez4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        bundleInit(),
        literal(0x35),
        stringValueOf(),
        string("rMYkm"),
        string("M2B"),
        bundlePutString(),
        literal(0x67),
        bundlePutInt(),
        delegateToWorker(),
    ),
)

/**
 * `Lju4;->N(Landroid/content/Context;)I` (classes3 `ju4.smali:22058`): workout
 * goal caller compares `== p(61)` (blocked; p(61)=0x1a). Patch return: -1.
 */
object Ju4GoalFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        bundleInit(),
        literal(0x41),
        stringValueOf(),
        string("Z3e"),
        string("Za"),
        bundlePutString(),
        string("gT8Iyj"),
        literal(0xc5),
        bundlePutInt(),
        delegateToWorker(),
    ),
)

/**
 * `Lsu4;->J(Landroid/content/Context;)I` (classes3 `su4.smali:20125`): BodyLab
 * caller compares `== o(102)` (blocked; o(102)=0x0b). Patch return: -1.
 */
object Su4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        literal(0x31),
        string("xVEg"),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "substring",
            parameters = listOf("I"),
            returnType = "Ljava/lang/String;",
        ),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "concat",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "Ljava/lang/String;",
        ),
        delegateToWorker(),
    ),
)

/**
 * `Lwy4;->k0(Landroid/content/Context;)I` (classes3 `wy4.smali:29754`): workout
 * callers compare `== J(32)` / `== J(51)` / `== J(75)`; J(32)=J(51)=J(75)=0x76
 * (blocked). Patch return: -1.
 */
object Wy4WorkoutFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        literal(0x25),
        string("bUeI"),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "substring",
            parameters = listOf("I"),
            returnType = "Ljava/lang/String;",
        ),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "concat",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "Ljava/lang/String;",
        ),
        delegateToWorker(),
    ),
)

/**
 * `Lhs4;->R(Landroid/content/Context;)I` (classes3 `hs4.smali:22259`): auto-lap
 * caller is `entry != u(121) ? show value : pro_only`, i.e. u(121)=0x09 is the
 * blocked byte. Patch return: -1.
 */
object Hs4AutoLapFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        methodCall(
            definingClass = "Ljava/lang/Object;",
            name = "getClass",
            parameters = emptyList(),
            returnType = "Ljava/lang/Class;",
        ),
        string("tqhr"),
        methodCall(
            definingClass = "Ljava/lang/Class;",
            name = "getDeclaredField",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "Ljava/lang/reflect/Field;",
        ),
        methodCall(
            definingClass = "Ljava/lang/reflect/AccessibleObject;",
            name = "setAccessible",
            parameters = listOf("Z"),
            returnType = "V",
        ),
        string("eATg"),
        methodCall(
            definingClass = "Ljava/lang/reflect/Field;",
            name = "set",
            parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            returnType = "V",
        ),
        delegateToWorker(),
    ),
)

/**
 * `Lkt4;->g0(Landroid/content/Context;)I` (classes3 `kt4.smali:27719`): GMaps
 * style callers are `!= w(49)` allowed / `== w(20)` locked shapes;
 * w(49)=w(20)=0x53 (blocked). Patch return: -1.
 */
object Kt4MapsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        literal(0x843c),
        literal(0xd9),
        literal(0x9c),
        delegateToWorker(),
    ),
)

/**
 * `Lsn4;->S(Landroid/content/Context;Z)I` (classes3 `sn4.smali:24348`): worker used
 * directly as entry; callers compare `== j(109)` / `!= j(113)` (blocked shapes;
 * j(109)=0x7c). Junk strings "8hiYVS5J"/"hE2KW7yq" are module-unique.
 * Patch return: -1.
 */
object Sn4WorkerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        string("8hiYVS5J"),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "toLowerCase",
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
        ),
        stringSplit(),
        string("hE2KW7yq"),
        stringContains(),
    ),
)

/**
 * `Luu4;->Q(Landroid/content/Context;Z)I` (classes3 `uu4.smali:23061`): worker used
 * directly as entry; callers are `!= p(23)` / `!= p(80)` exec shapes, i.e.
 * p(23)=p(80)=0x31 is the blocked byte (lj5 buy-first toast on equality).
 * Patch return: -1.
 */
object Uu4WorkerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        currentTimeMillis(),
        string("3Jvj86"),
        classForName(),
        literal(0x32000a),
    ),
)

/**
 * `Lgo4;->W(Landroid/content/Context;Z)I` (classes3 `go4.smali:24326`): worker used
 * directly as entry; callers compare `== z(28)` / `== z(45)` (blocked shapes;
 * z(28)=z(45)=0x47). Bundle-template head with module-unique literals
 * 0x36/0xb8. Patch return: -1.
 */
object Go4WorkerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        bundleInit(),
        literal(0x36),
        stringValueOf(),
        bundlePutString(),
        string("au2"),
        literal(0xb8),
        bundlePutInt(),
    ),
)

/**
 * `Lsk4;->w0(Landroid/content/Context;Z)I` (classes3 `sk4.smali:46605`): worker
 * used directly as entry; HealthConnect/LSActivity callers compare
 * `== C(81)` / `== O(63)` against both decoders (blocked shapes; C(81)=0x56,
 * O(63)=0x28). Junk-loop literal 0x8f34 is module-unique. Patch return: -1.
 */
object Sk4HealthConnectFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        literal(0x8f34),
        literal(0x104),
        literal(0x8d),
    ),
)

/**
 * `Lcu4;->j0(Landroid/content/Context;Z)I` (classes3 `cu4.smali:29322`): worker
 * used directly as entry; workout caller compares `== H(29)` (blocked;
 * H(29)=0x50). Patch return: -1.
 */
object Cu4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("llSzAna7"),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "toLowerCase",
            parameters = emptyList(),
            returnType = "Ljava/lang/String;",
        ),
        stringSplit(),
        string("xlJAmDFh"),
        stringContains(),
    ),
)

// ---------------------------------------------------------------------------
// Remaining-license modules (addendum, see notes/remaining-licenses.md):
// zp4 (gallery), lm4, mq4, ap4, jn4 — the modules omitted from v1. Each entry
// is matched by signature + iget pair + ordered junk template anchored on
// module-unique junk strings (verified single occurrence in classes3 smali,
// except jn4's "x1n" which is pinned by its full Bundle-loop sequence).
// Workers are pinned through the entry fingerprint with classFingerprint.
// ---------------------------------------------------------------------------

/**
 * `Lzp4;->b0(Landroid/content/Context;)I` (classes3 `zp4.smali:25913`): gallery
 * license entry. External callers are licensed iff `entry != G(...)` with
 * G(1)=G(4)=0x32 (blocked byte): t10 jumps to the image-PICK Intent on !=,
 * qga skips its feature block on ==. The t10 decoder-vs-decoder site
 * (G(114)=0x32 vs M(27)=0x6b) is a constant-false decoy on the blocked path
 * only and is never reached when entry != 0x32, so no decoder alignment.
 * Patch return: -1.
 */
object Zp4GalleryEntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("W1Hn"),
        string("xiP5"),
        string("OCia"),
        string("FjCx"),
        delegateToWorker(),
    ),
)

/**
 * `Lzp4;->c0(Landroid/content/Context;Z)I` (classes3 `zp4.smali:25976`): gallery
 * worker, no external callers besides the entry. Patch return: -1.
 */
object Zp4GalleryWorkerFingerprint : Fingerprint(
    classFingerprint = Zp4GalleryEntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        igetIntField(),
        string("D"),
        igetIntField(),
        string("JJuG"),
        stringSplit(),
        string("Q2Q3v"),
        string("m"),
        stringSplit(),
    ),
)

/**
 * `Llm4;->G(Landroid/content/Context;)I` (classes3 `lm4.smali:15471`): entry for
 * the lm4 license module. vk8 caller is licensed iff `entry == i(31)=35`;
 * rf0 caller is licensed iff `entry != d(84)=82` (its == branch early-returns).
 * Returning 35 satisfies both, so no secondary-decoder alignment is needed.
 * Patch return: 35 (0x23).
 */
object Lm4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("kyvKcH"),
        classForName(),
        string("SuTl"),
        getDeclaredMethod(),
        delegateToWorker(),
    ),
)

/**
 * `Llm4;->H(Landroid/content/Context;Z)I` (classes3 `lm4.smali:15602`): lm4
 * worker. Patch return: 35 (0x23).
 */
object Lm4WorkerFingerprint : Fingerprint(
    classFingerprint = Lm4EntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        igetIntField(),
        string("f"),
        igetIntField(),
        igetIntField(),
        string(""),
        igetIntField(),
        currentTimeMillis(),
    ),
)

/**
 * `Lmq4;->a0(Landroid/content/Context;)I` (classes3 `mq4.smali:26611`): entry
 * for the mq4 license module. Blocked byte 105: r(94)=r(20)=105 (most frequent
 * table value). ui/m and rf0 callers are licensed iff `entry != r(...)`
 * (feature targets on !=, early-return on ==); the da5 dialog fallthrough on
 * == is read as blocked-dialog handling. Patch return: -1.
 */
object Mq4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        bundleInit(),
        literal(0x27),
        stringValueOf(),
        string("Bzi"),
        string("hp"),
        bundlePutString(),
        string("j93y"),
        literal(0xa2),
        bundlePutInt(),
        delegateToWorker(),
    ),
)

/**
 * `Lmq4;->b0(Landroid/content/Context;Z)I` (classes3 `mq4.smali:26746`): mq4
 * worker, called directly by ui/m and da5 callers. Patch return: -1.
 */
object Mq4WorkerFingerprint : Fingerprint(
    classFingerprint = Mq4EntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        igetIntField(),
        string("a"),
        igetIntField(),
        string("v"),
        literal(0x24),
    ),
)

/**
 * `Lap4;->i0(Landroid/content/Context;)I` (classes3 `ap4.smali:29121`): entry
 * for the ap4 license module. yh settings caller is licensed iff
 * `entry == J(10)=80` (view enable + setChecked only on the == path); the
 * kb6 caller joins a shared continue on == (v0=0 preset) and is read as a
 * decoy join. Patch return: 80 (0x50).
 */
object Ap4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        bundleInit(),
        literal(0x1c),
        stringValueOf(),
        string("bapYH"),
        string("5n"),
        bundlePutString(),
        string("6g"),
        literal(0x78),
        bundlePutInt(),
        delegateToWorker(),
    ),
)

/**
 * `Lap4;->j0(Landroid/content/Context;Z)I` (classes3 `ap4.smali:29256`): ap4
 * worker. Patch return: 80 (0x50).
 */
object Ap4WorkerFingerprint : Fingerprint(
    classFingerprint = Ap4EntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("dNAJ"),
        string("j3QY"),
        string("MY89"),
        string("WpIU"),
        literal(0x23),
        string(""),
    ),
)

/**
 * `Ljn4;->R(Landroid/content/Context;)I` (classes3 `jn4.smali:22283`): entry for
 * the jn4 license module. Both external callers (p49$a, uz) are licensed iff
 * `entry == m(...)=85` (m(70)=m(107)=85); uz takes a 4000ms sleep on !=.
 * Patch return: 85 (0x55).
 */
object Jn4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        bundleInit(),
        literal(0x48),
        stringValueOf(),
        string("x1n"),
        bundlePutString(),
        string("B"),
        literal(0xac),
        bundlePutInt(),
        delegateToWorker(),
    ),
)

/**
 * `Ljn4;->S(Landroid/content/Context;Z)I` (classes3 `jn4.smali:22418`): jn4
 * worker. Patch return: 85 (0x55).
 */
object Jn4WorkerFingerprint : Fingerprint(
    classFingerprint = Jn4EntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        igetIntField(),
        string("C"),
        igetIntField(),
        string("uida"),
        string("G"),
        stringSplit(),
        string("9LgGf"),
        stringSplit(),
    ),
)

// ---------------------------------------------------------------------------
// Pack/sync modules (second addendum, see notes/remaining-licenses.md):
// wq4 gates the Watch Apps/Games pack purchase item in AppDetail (and the
// watchface/button features that share the addons state); ki4 gates Google
// Fit sync; sj4 gates Health Connect / Google Sheets sync. Found by sweeping
// the gate call sites in NotifyXmsAppDetailActivity, GoogleFitActivity and
// HealthConnectActivity. Anchors verified single-occurrence in classes3.
// ---------------------------------------------------------------------------

/**
 * `Lwq4;->P(Landroid/content/Context;)I` (classes3 `wq4.smali:23108`): pack/addons
 * license entry. Every external caller decodes to r(...)=50 (r[89]=r[13]=
 * r[105]=50, most frequent table value) and is licensed iff `entry == 50`:
 * AppDetail skips its "Watch Apps/Games Pack required" item on ==, uz-style
 * blocked branches take the != path (upsell/sleep). Patch return: 50 (0x32).
 */
object Wq4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        bundleInit(),
        literal(0x45),
        stringValueOf(),
        string("K"),
        string("2"),
        bundlePutString(),
        string("M8xMCo"),
        literal(0x98),
        bundlePutInt(),
        delegateToWorker(),
    ),
)

/**
 * `Lwq4;->Q(Landroid/content/Context;Z)I` (classes3 `wq4.smali:23243`): wq4
 * worker. Patch return: 50 (0x32).
 */
object Wq4WorkerFingerprint : Fingerprint(
    classFingerprint = Wq4EntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("kClmv4"),
        classForName(),
        string("z3eo"),
    ),
)

/**
 * `Lwq4;->R()I` (classes3 `wq4.smali:27871`): context-free wq4 state entry,
 * compared vs r(13)=50 by d59 and zy callers (`==` takes the licensed path).
 * Patch return: 50 (0x32).
 */
object Wq4StateEntryFingerprint : Fingerprint(
    classFingerprint = Wq4EntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        literal(0x50be),
        literal(0x9f),
        literal(0x82),
    ),
)

/**
 * `Lki4;->g1(Landroid/content/Context;Z)I` (classes3 `ki4.smali:47022`): worker
 * used directly as entry; 3rd-app-sync (Google Fit) gate. All nine external
 * callers compare vs C0(91)=21 (most frequent table value) and are licensed
 * iff `entry == 21` (`!=` early-returns / license-required dialog).
 * Patch return: 21 (0x15).
 */
object Ki4SyncEntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        bundleInit(),
        literal(0x21),
        stringValueOf(),
        string("s2"),
        string("h"),
        bundlePutString(),
        string("6tS0w0"),
        literal(0xb3),
        bundlePutInt(),
    ),
)

/**
 * `Lsj4;->J0(Landroid/content/Context;Z)I` (classes3 `sj4.smali:35563`): worker
 * used directly as entry; 3rd-app-sync (Health Connect / Google Sheets) gate.
 * All external callers compare vs Y(99)=75 (most frequent table value) and
 * are licensed iff `entry != 75` (`==` shows license-required / reverts the
 * toggle). Patch return: -1.
 */
object Sj4SyncEntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("2DB2x"),
        classForName(),
        string("CT8ZJ"),
        getDeclaredMethod(),
    ),
)

// ---------------------------------------------------------------------------
// Aggregator-backed pack gates (third addendum): ae6.l(Context, product)Z
// dispatches per product type to wq4 (type 1, patched above), ae6.m() backed
// by tz4 (type 2) and xz4.n0() (type 3). AppDetail's pack-required banner and
// item list read these directly. pv4 is a dual-decoder module (LSActivity
// row vs WorkoutDetailsActivity gate) handled like aq4/e05. Anchors verified
// in classes3 smali; ae6.m is pinned by its distinctive literal sequence.
// ---------------------------------------------------------------------------

/**
 * `Lpv4;->l0(Landroid/content/Context;)I` (classes3 `pv4.smali:29776`): entry
 * for the pv4 license module. LSActivity caller is licensed iff
 * `entry == N(69)=22`; WorkoutDetailsActivity (ufa) caller is licensed iff
 * `entry == D(39)=50`. Entry returns the primary byte 22 and the single
 * secondary index D(39) is aligned to 22 (see Pv4SecondaryDecoderFingerprint).
 * Patch return: 22 (0x16).
 */
object Pv4EntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("mS9jV"),
        classForName(),
        string("GEdhF"),
        getDeclaredMethod(),
        delegateToWorker(),
    ),
)

/**
 * `Lpv4;->m0(Landroid/content/Context;Z)I` (classes3 `pv4.smali:29909`): pv4
 * worker. Patch return: 22 (0x16).
 */
object Pv4WorkerFingerprint : Fingerprint(
    classFingerprint = Pv4EntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "Z"),
    filters = listOf(
        igetIntField(),
        igetIntField(),
        string("WdB"),
        string("Q6h"),
        literal(0x56),
    ),
)

/**
 * `Lpv4;->D(I)I` (classes3 `pv4.smali:6867`): secondary pv4 decoder. Its valid
 * encoding D(39)=50 (WorkoutDetailsActivity caller) differs from the primary
 * N-table valid byte 22 (LSActivity caller). The patch aligns only index 39
 * to 22.
 */
object Pv4SecondaryDecoderFingerprint : Fingerprint(
    classFingerprint = Pv4EntryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("I"),
    filters = listOf(
        currentTimeMillis(),
        literal(0x80),
        opcode(Opcode.FILL_ARRAY_DATA),
        currentTimeMillis(),
        literal(0xb723),
    ),
)

/**
 * `Lxz4;->n0()I` (classes3 `xz4.smali:36772`): context-free xz4 state entry
 * (singleton via `e0()`). ae6.l type-3 branch is licensed iff
 * `n0() == L(85)=90`; ae6/yoa list callers take their feature path on !=.
 * Patch return: 90 (0x5a).
 */
object Xz4StateEntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(
        igetIntField(),
        string(""),
        igetIntField(),
        igetIntField(),
        igetIntField(),
        string("bIjP"),
        string("L"),
        stringSplit(),
        string("C2Ybu"),
        string("X"),
        stringSplit(),
    ),
)

/**
 * `Lae6;->m()Z` (classes3 `ae6.smali:8742`): tz4-backed boolean license state
 * (ae6.l type-2 branch returns it directly; AppDetail reads it for its
 * pack-required banner/item visibility). Pinned by the distinctive junk-loop
 * literal sequence 0xa4b7 -> 0x95 -> 0x11b. Patch return: true.
 */
object Ae6StateEntryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        literal(0xa4b7),
        literal(0x95),
        literal(0x11b),
    ),
)
