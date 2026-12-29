package app.ytvr.patches.network

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.registersUsed
import app.ytvr.patches.shared.Constants.COMPATIBILITY_YOUTUBE_XR
import app.ytvr.patches.shared.applicationOnCreateFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.util.logging.Logger

private const val GOOGLE_ACCOUNT_TYPE = "com.google"
private const val WORK_ACCOUNT_TYPE = "com.google.work"
private const val MICROG_ACCOUNT_TYPE = "app.revanced"
private const val PROVIDER_METHOD = "get_accounts"

/** The [Instruction.registersUsed] window the flow scan follows a const-string before giving up.
 *  Measured on XR 1.91.10: the farthest live site (klz) consumes it 16 instructions later. */
private const val FLOW_WINDOW = 64

/*
 * Exact-name anchors, keyed per verified XR build (docs/FINGERPRINTS.md § XR). R8 reassigns these
 * names on every release, so each pair below is measured against that build's stock dex — a name
 * not listed for the running build makes the anchor's `require` fail the run, never a silent miss.
 * 1.91.10 is the decode under work/base-smali; 1.94.08 was derived 2026-12-28 by dexdump-shape
 * comparison against the 1.91.10 originals (identical bodies and call-site counts at every site).
 */

/** The session-manager sign-in enumeration, `<cls>.<name>()[Landroid/accounts/Account;` (gyh.l / gvc.g). */
private val SIGNIN_ENUMERATORS = mapOf("Lgyh;" to "l", "Lgvc;" to "g")

/** Holder of the legacy-client account-type allow-list array, `<cls>->b:[Ljava/lang/String;` (gwk / hbz). */
private val LEGACY_ALLOW_LIST_CLASSES = setOf("Lgwk;", "Lhbz;")

/** The NEW GoogleAuthClient type the legacy-fetch gate switches on: static Z (String, <type>, Context) (gwz / hcn). */
private val NEW_AUTH_CLIENT_TYPES = setOf("Lgwz;", "Lhcn;")

/** The account-map constructor, class → (first param type, return type), method always `f`
 *  (gpn.f(Llsp;)Llsq; / gbr.f(Llua;)Llub;). */
private val ACCOUNT_MAP_BUILDERS = mapOf(
    "Lgpn;" to ("Llsp;" to "Llsq;"),
    "Lgbr;" to ("Llua;" to "Llub;"),
)

/** The deadlock telemetry methods to neutralize, `<cls>.<name>(I)V` (lug.q + lud.v / lvl.q + lvi.v). */
private val DEADLOCK_TELEMETRY = mapOf("Llug;" to "q", "Llud;" to "v", "Llvl;" to "q", "Llvi;" to "v")

/** The InnerTube request builder: class → name of its cached-headers `Ljava/util/Map;` field (oiw.v / omu.w). */
private val HEADERS_BUILDERS = mapOf("Loiw;" to "v", "Lomu;" to "w")

/** The protobuf request type the context hook's single-arg `a(…)` method takes (wlf / xfd). */
private val CONTEXT_METHOD_PARAMS = setOf("Lwlf;", "Lxfd;")

/** The serializer interface whose `a` the context hook anchors on, invoked as a(Object, Object) (mvq / mxa). */
private val SERIALIZER_IFACES = setOf("Lmvq;", "Lmxa;")

/**
 * Rewrites the Google **account type** literal to the renamed one the device's microG fork
 * registered — measured against `dumpsys account`, not guessed.
 *
 * Why this exists (all measured 2026-11-20 on the target device): Android binds one authenticator
 * per account type, and with real Play services installed the stock type `com.google` belongs to
 * **real GMS** — whose accounts AccountManager then hides from this clone (different signing
 * signature, Android-R account-visibility rules). The coexisting MicroG RE deliberately registers
 * its authenticator under the renamed type `app.revanced` to avoid the collision, so its account
 * (`getAccountsByTypeForPackage("com.google")` never sees it) is invisible to the app. Pointing the
 * app's own account handling at the renamed type makes the microG account visible (package
 * visibility for it is established by the manifest half) and every follow-up call —
 * `getAuthToken` on an `Account` object, the reconstructed accounts below — then routes through
 * microG's own `GoogleLoginService`, which issues the tokens.
 *
 * Only account-flow consumers are rewritten, never the bare literal: `"com.google"` occurs in this
 * dex in non-account roles (GNP/vendor ids, installer identity) that a global rewrite would corrupt.
 * A site qualifies only when the const-string's register reaches an AccountManager account method
 * or the two-arg `Account.<init>` before that register is overwritten or consumed by anything else
 * — the exact inventory that rule yields on stock 1.91.10 is eleven sites (all verified in the
 * patched dex): the `getAccountsByTypeForPackage` type lookup (`klz`), the sign-in-flow entry
 * `AccountManager.addAccount` (`gfj` — routes the "Sign in" UI to microG's authenticator), and nine
 * `Account(name, "com.google")` constructions (the GMS client account classes `gwa`/`gwk`/`hay`/
 * `hcv`/`hdk` and the sign-in UI `lsl`/`lsm`/`ltv`/`ltx`). Consumer detection must expand the
 * range-invoke (`{vX .. vY}`) operand lists (`Instruction.registersUsed` does; a textual scan that
 * only splits `{a, b, c}` lists silently misses `gfj` — cost one debug cycle). The separate
 * chromium `HttpNegotiateAuthenticator` account call feeds its type from a field, holds no
 * `"com.google"` const at all, and is deliberately not touched. The lookup is required (`require`):
 * if a future version moves to a different account mechanism, this patch must fail loudly for
 * re-measurement rather than half-redirect.
 *
 * The flow rule alone is NOT sufficient: sign-in additionally sticks only via the auth-accounts
 * provider handshake, whose type argument lives outside any AccountManager flow (see the
 * `PROVIDER_METHOD` anchored pass below — measured to be the mechanism MicroG RE uses to grant
 * account visibility to the caller, i.e. the thing that makes "added the account in microG → app
 * is logged in" work at all).
 *
 * Two further breaks sit BETWEEN this rewrite set and a signed-in session, each measured
 * on-device 2026-11-20 and handled by an anchored pass below: the account screen enumerates
 * through the GMS session manager `gyh.l()`, whose modern branch calls MicroG RE's UNIMPLEMENTED
 * GoogleAuthClient service (empty answer → the UI launches add-account despite a present
 * account), and the token plumbing's `huu.g(Account)` guard throws on any type other than
 * `com.google`/`com.google.work`, i.e. on every `app.revanced` account.
 */
@Suppress("unused")
val microGAccountsPatch = bytecodePatch(
    name = "Use microG accounts",
    description = "Points the app's Google-account handling at the account type its MicroG " +
        "registers (app.revanced), so a microG account shows the app as signed in even beside " +
        "real Play services, whose own accounts are hidden from a re-signed clone. Pair with the " +
        "'Use microG GmsCore' patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_XR)

    execute {
        val log = Logger.getLogger(this::class.java.name)
        var lookups = 0
        var accountObjects = 0

        fun isAccountConsumer(reference: MethodReference): Boolean = (
            reference.definingClass == "Landroid/accounts/AccountManager;" &&
                reference.name in setOf(
                    "getAccountsByType",
                    "getAccountsByTypeForPackage",
                    "getAccountsByTypeAndFeatures",
                    "addAccount",
                    "addAccountExplicitly",
                    "getAuthToken",
                    "removeAccount",
                    "renameAccount",
                    "setAccountsVisibility",
                )
            ) ||
            (reference.definingClass == "Landroid/accounts/Account;" && reference.name == "<init>")

        for (classDef in classDefByStrings(GOOGLE_ACCOUNT_TYPE).also {
            log.info("microG accounts: ${it.size} classes hold const \"$GOOGLE_ACCOUNT_TYPE\"")
        }) {
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                val implementation = method.implementation ?: continue
                val instructions = implementation.instructions
                for (index in instructions.indices) {
                    val instruction = instructions[index]
                    if (instruction.opcode != Opcode.CONST_STRING &&
                        instruction.opcode != Opcode.CONST_STRING_JUMBO
                    ) {
                        continue
                    }
                    val literal = (instruction as ReferenceInstruction).reference as StringReference
                    if (literal.string != GOOGLE_ACCOUNT_TYPE) continue
                    val register = (instruction as OneRegisterInstruction).registerA

                    var consumer: MethodReference? = null
                    var consumed = false
                    var probe = index + 1
                    while (probe < instructions.size && probe <= index + FLOW_WINDOW && !consumed) {
                        val target = instructions[probe]
                        // Opcode.name in smali-dexlib2 is the lowercase instruction mnemonic
                        // ("invoke-virtual", "const/16", "move-object/16") — NOT the enum label.
                        // (The uppercase form silently matched nothing and cost a cycle.)
                        if (target.opcode.name.startsWith("invoke") && target is ReferenceInstruction &&
                            register in target.registersUsed
                        ) {
                            consumed = true
                            consumer = target.reference as? MethodReference
                        } else if (target.opcode.name.startsWith("const") ||
                            target.opcode.name.startsWith("move")
                        ) {
                            // const/move/move-result/move-exception forms are single-destination;
                            // iget/array-read deliberately not treated as writes (they also *read*
                            // and would over-break the scan conservatively).
                            if ((target as? OneRegisterInstruction)?.registerA == register) consumed = true
                        }
                        probe++
                    }
                    if (consumer == null || !isAccountConsumer(consumer)) continue

                    val replacement = if (instruction.opcode == Opcode.CONST_STRING) {
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            register,
                            ImmutableStringReference(MICROG_ACCOUNT_TYPE),
                        )
                    } else {
                        BuilderInstruction31c(
                            Opcode.CONST_STRING_JUMBO,
                            register,
                            ImmutableStringReference(MICROG_ACCOUNT_TYPE),
                        )
                    }
                    method.replaceInstruction(index, replacement)
                    if (consumer.definingClass.endsWith("AccountManager;")) lookups++ else accountObjects++
                }
            }
        }

        require(lookups >= 1) {
            "no account-type lookup (getAccountsByType*) consuming \"$GOOGLE_ACCOUNT_TYPE\" was " +
                "found — the app's account mechanism changed; re-measure against the stock decode"
        }
        require(accountObjects >= 1) {
            "the type lookup was rewritten but no Account(name, \"$GOOGLE_ACCOUNT_TYPE\") " +
                "construction matched ($accountObjects found; stock 1.91.10 measured 9) — " +
                "partial redirect would desync the account objects, refusing"
        }

        // The visibility machinery (measured on MicroG RE 7.3.1, org.microg.gms.auth.
        // AccountContentProvider): when an app does ContentProviderClient.call("get_accounts",
        // <accountType>, …) against the auth-accounts provider, microG lists the accounts AND
        // — only when the passed type equals its own — calls setAccountVisibility(account,
        // callingPackage, …). That call is the ONLY sanctioned way for the foreign-signed clone
        // to become able to see the account (nothing else in microG RE grants it, and `am`/`cmd
        // account` cannot set it), and it is what produces the "added the account in microG ->
        // app is simply logged in" behaviour. The app's side of that handshake is gwk.f()
        // (called by the session manager gyh), which passes the raw account type — a plain
        // flow-scan cannot reach it (the first invoke touching the register is checkNotNull,
        // and `call` is not an AccountManager API), so anchor on the unique method holding the
        // "get_accounts" method-name literal and rewrite the type constant within it.
        var providerTypeArgs = 0
        val typeHolders = classDefByStrings(GOOGLE_ACCOUNT_TYPE).map { it.type }.toSet() +
            classDefByStrings(MICROG_ACCOUNT_TYPE).map { it.type }
        // Only gwk holds both constants: the provider method-name literal *and* the bare account
        // type passed as its argument (fqm/kbz enumerate provider authorities with fully-qualified
        // type strings and must not be touched — matching on get_accounts alone caught them).
        val handshakes = classDefByStrings(PROVIDER_METHOD).filter {
            it.type in typeHolders && !it.type.startsWith("Lapp/ytvr/") // our injected extension
        }
        for (classDef in handshakes) {
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                val implementation = method.implementation ?: continue
                val instructions = implementation.instructions
                if (!instructions.any {
                        it.opcode == Opcode.CONST_STRING &&
                            ((it as ReferenceInstruction).reference as StringReference).string == PROVIDER_METHOD
                    }
                ) {
                    continue // only the handshake method (stock gwk.f) — other methods'
                } // "com.google" consts are account objects, not provider arguments
                val sites = instructions.withIndex().filter { (_, instruction) ->
                    (
                        instruction.opcode == Opcode.CONST_STRING ||
                            instruction.opcode == Opcode.CONST_STRING_JUMBO
                        ) &&
                        ((instruction as ReferenceInstruction).reference as StringReference).string in
                        setOf(GOOGLE_ACCOUNT_TYPE, MICROG_ACCOUNT_TYPE)
                }
                require(sites.size == 1) {
                    "the \"$PROVIDER_METHOD\" method holds ${sites.size} account-type constants " +
                        "(stock 1.91.10: exactly 1 in gwk.f) — re-measure the auth-accounts " +
                        "provider handshake before rewriting"
                }
                val (index, instruction) = sites.single()
                if (((instruction as ReferenceInstruction).reference as StringReference).string !=
                    GOOGLE_ACCOUNT_TYPE
                ) {
                    // Already the microG type (the flow pass rewrote it first — it also reaches an
                    // Account ctor); the handshake is satisfied.
                    providerTypeArgs++
                    continue
                }
                val register = (instruction as OneRegisterInstruction).registerA
                val replacement = if (instruction.opcode == Opcode.CONST_STRING) {
                    BuilderInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference(MICROG_ACCOUNT_TYPE))
                } else {
                    BuilderInstruction31c(
                        Opcode.CONST_STRING_JUMBO,
                        register,
                        ImmutableStringReference(MICROG_ACCOUNT_TYPE),
                    )
                }
                method.replaceInstruction(index, replacement)
                providerTypeArgs++
            }
        }
        require(providerTypeArgs == 1) {
            "no auth-accounts provider get_accounts type argument was rewritten " +
                "($providerTypeArgs found; stock 1.91.10 measured 1, gwk.f) — without it microG " +
                "never grants account visibility to the clone and sign-in cannot stick"
        }

        // Phone-parity gate redirect (2026-11-20, follow-up-3): the device's own AccountManagerService
        // (decompiled from /system/framework/services.jar, sdk 36) hard-gates
        // getAccountsByTypeForPackage to EMPTY for any caller that is not system uid and does not
        // share the authenticator's signature (isAccountManagedByCaller → hasSignatureCapability) —
        // before any visibility logic, so no toggle or row can ever satisfy klz's call
        // (`klz:290` measured live: 0 accounts with a non-null type while the rider's
        // getAccountsByType sees 1). Phone ReVanced/Morphe never hit this because phone YouTube
        // enumerates through the GMS auth-accounts provider, which the GmsCore patch already routes
        // to microG. Replace every platform gate call with the extension helper (provider first —
        // true phone parity; getAccountsByType fallback — honours the microG wildcard toggle and is
        // the no-microG no-op). Instruction35c only: same 3-code-unit size as the invoke-static
        // replacement, receiver/register-C and first-arg/register-D carried over; a /range site
        // would size-change and is refused loudly instead of silently skipped.
        var gateRedirects = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/ytvr/")) return@classDefForEach // probe call is ours
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                val implementation = method.implementation ?: continue
                val instructions = implementation.instructions
                for (index in instructions.indices) {
                    val instruction = instructions[index]
                    if (!instruction.opcode.name.startsWith("invoke-virtual")) continue
                    val reference =
                        (instruction as? ReferenceInstruction)?.reference as? MethodReference
                            ?: continue
                    if (reference.definingClass != "Landroid/accounts/AccountManager;" ||
                        reference.name != "getAccountsByTypeForPackage"
                    ) {
                        continue
                    }
                    require(instruction is Instruction35c) {
                        "getAccountsByTypeForPackage called via non-35c form in ${classDef.type} — " +
                            "size-changing replacement would corrupt the method; re-measure"
                    }
                    method.replaceInstruction(
                        index,
                        BuilderInstruction35c(
                            Opcode.INVOKE_STATIC,
                            2,
                            instruction.registerC,
                            instruction.registerD,
                            0,
                            0,
                            0,
                            ImmutableMethodReference(
                                "Lapp/ytvr/extension/MicroGAccountBootstrap;",
                                "accounts",
                                listOf(
                                    "Landroid/accounts/AccountManager;",
                                    "Ljava/lang/String;",
                                ),
                                "[Landroid/accounts/Account;",
                            ),
                        ),
                    )
                    gateRedirects++
                }
            }
        }
        require(gateRedirects >= 1) {
            "no getAccountsByTypeForPackage call site was redirected (found $gateRedirects; " +
                "stock 1.91.10 measured 1, klz) — the gated platform enumeration would leave the " +
                "account screen permanently empty on this OS, refusing a silent no-op"
        }

        // Sign-in enumeration redirect (xr.24, device-measured 2026-11-20): the account screen's
        // aggregator (lwk.b(), and the switcher lst) enumerates the signed-in accounts through the
        // GMS session manager gyh.l(). Its modern branch (Phenotype flag 45688934, Laebb.e()) calls
        // the GoogleAuthClient API, and MicroG RE 7.3.1 does not implement that service AT ALL
        // (org.microg.gms.auth.account.data.GoogleAuthServiceImpl: every method logs "Not yet
        // implemented" and answers INTERNAL_ERROR + emptyList) — so gyh.l() returns Account[0],
        // lvr takes the empty branch, and gfj.b() launches microG LoginActivity's add-account flow
        // even with a microG account present (logcat: START …/LoginActivity … from the clone uid).
        // Rewriting the type literal on that branch cannot help — the stub ignores the request.
        // Replace every gyh.l() call site with the extension's provider-first helper (same
        // mechanism as the gate redirect above): zero-register invoke-static, identical 35c
        // 2-code-unit size, result register/consumers untouched.
        var signinRedirects = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/ytvr/")) return@classDefForEach // helper's own refs
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                val implementation = method.implementation ?: continue
                val instructions = implementation.instructions
                for (index in instructions.indices) {
                    val instruction = instructions[index]
                    if (!instruction.opcode.name.startsWith("invoke-virtual")) continue
                    val reference =
                        (instruction as? ReferenceInstruction)?.reference as? MethodReference
                            ?: continue
                    if (SIGNIN_ENUMERATORS[reference.definingClass] != reference.name ||
                        reference.returnType != "[Landroid/accounts/Account;" ||
                        reference.parameterTypes.isNotEmpty()
                    ) {
                        continue
                    }
                    require(instruction is Instruction35c) {
                        "gyh.l() called via non-35c form in ${classDef.type} — size-changing " +
                            "replacement would corrupt the method; re-measure"
                    }
                    method.replaceInstruction(
                        index,
                        BuilderInstruction35c(
                            Opcode.INVOKE_STATIC,
                            0,
                            0,
                            0,
                            0,
                            0,
                            0,
                            ImmutableMethodReference(
                                "Lapp/ytvr/extension/MicroGAccountBootstrap;",
                                "accountsForSignin",
                                emptyList(),
                                "[Landroid/accounts/Account;",
                            ),
                        ),
                    )
                    signinRedirects++
                }
            }
        }
        require(signinRedirects == 3) {
            "redirected $signinRedirects sign-in-enumeration call sites (gyh.l in 1.91.10, gvc.g " +
                "in 1.94.08; stock: exactly 3 — lwk x2 and lst / lxo x2 and lud) — the account " +
                "enumeration would silently keep dead-ending in the unimplemented GoogleAuthClient; " +
                "refusing"
        }

        // Account-type guard in the token plumbing (xr.24): huu.g(Account) — called by the
        // token-request sites ltv/ltx — throws IllegalArgumentException for any account whose type
        // is neither "com.google" nor "com.google.work". The flow rewrite above cannot see this
        // const because its consumer is String.equals, not an AccountManager API (measured:
        // huu.smali:1962, the only guard of this shape in the dex). Structural anchor: static
        // void method taking exactly one Account and holding BOTH guard constants; rewrite only
        // the non-work one so real work accounts would still pass. Requiring both constants
        // (not a class/method name) survives the next R8 rename.
        var typeGuards = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/ytvr/")) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                val implementation = method.implementation ?: continue
                if (method.accessFlags and 0x0008 == 0) continue // ACC_STATIC
                if (method.returnType != "V") continue
                if (method.parameters.map { it.type } != listOf("Landroid/accounts/Account;")) continue
                val instructions = implementation.instructions
                val guardSites = instructions.withIndex().filter { (_, instruction) ->
                    (
                        instruction.opcode == Opcode.CONST_STRING ||
                            instruction.opcode == Opcode.CONST_STRING_JUMBO
                        ) &&
                        ((instruction as ReferenceInstruction).reference as StringReference).string in
                        setOf(GOOGLE_ACCOUNT_TYPE, WORK_ACCOUNT_TYPE)
                }
                if (guardSites.count {
                        ((it.value as ReferenceInstruction).reference as StringReference).string ==
                            GOOGLE_ACCOUNT_TYPE
                    } != 1 ||
                    guardSites.none {
                        ((it.value as ReferenceInstruction).reference as StringReference).string ==
                            WORK_ACCOUNT_TYPE
                    }
                ) {
                    continue
                }
                val (index, instruction) = guardSites.first {
                    ((it.value as ReferenceInstruction).reference as StringReference).string ==
                        GOOGLE_ACCOUNT_TYPE
                }
                // The one com.google const must reach String.equals before its register dies —
                // the guard shape, not a same-named coincidence.
                val register = (instruction as OneRegisterInstruction).registerA
                var verified = false
                var probe = index + 1
                while (probe < instructions.size && probe <= index + FLOW_WINDOW && !verified) {
                    val target = instructions[probe]
                    if (target.opcode.name.startsWith("invoke") && target is ReferenceInstruction &&
                        register in target.registersUsed
                    ) {
                        verified =
                            (target.reference as? MethodReference)?.let {
                                it.definingClass == "Ljava/lang/String;" && it.name == "equals"
                            } == true
                        break
                    } else if (target.opcode.name.startsWith("const") ||
                        target.opcode.name.startsWith("move")
                    ) {
                        if ((target as? OneRegisterInstruction)?.registerA == register) break
                    }
                    probe++
                }
                require(verified) {
                    "the com.google/com.google.work guard in ${classDef.type}.${method.name} does " +
                        "not feed the constant into String.equals as measured (huu.g, " +
                        "stock 1.91.10) — re-measure before rewriting"
                }
                val replacement = if (instruction.opcode == Opcode.CONST_STRING) {
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        register,
                        ImmutableStringReference(MICROG_ACCOUNT_TYPE),
                    )
                } else {
                    BuilderInstruction31c(
                        Opcode.CONST_STRING_JUMBO,
                        register,
                        ImmutableStringReference(MICROG_ACCOUNT_TYPE),
                    )
                }
                method.replaceInstruction(index, replacement)
                typeGuards++
            }
        }
        require(typeGuards == 1) {
            "rewrote $typeGuards account-type guards of the huu.g shape (stock 1.91.10: exactly " +
                "1) — app.revanced accounts would throw IllegalArgumentException inside the " +
                "token plumbing (ltv/ltx), refusing"
        }

        // The SECOND account-type guard, found by tracing the silence: ltx's token path calls
        // gwk.b (GoogleAuthUtil blocking getToken) immediately after the legacy-fetch gate, and
        // gwk.b's FIRST instruction is gwk.i(account) — a private allow-list check over the
        // static array Lgwk;->b: built in gwk's <clinit> by
        // `filled-new-array {com.google, com.google.work, cn.google}` + sput. Array ELEMENTS are
        // not the exact-literal "com.google" the rewrite pass above targets, so every Account we
        // construct (type app.revanced) threw IllegalArgumentException("Account type not
        // supported") at gwk.i — swallowed by ltx's catch, which is exactly why the token path
        // went silent right after the legacy-fetch entry with zero GetToken binds (the throw
        // happens before gwk.g ever reaches the IAuthManagerService binder). Rewrite ONLY the
        // com.google element to app.revanced; com.google.work and cn.google stay. Structural
        // anchor: gwk's <clinit>, a const of the exact value whose register the following
        // filled-new-array consumes, whose result is stored to Lgwk;->b:.
        var legacyTypeLists = 0
        classDefForEach { classDef ->
            if (classDef.type !in LEGACY_ALLOW_LIST_CLASSES) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                if (method.name != "<clinit>" || method.accessFlags and 0x0008 == 0) continue
                val implementation = method.implementation ?: continue
                val instructions = implementation.instructions
                for ((index, instruction) in instructions.withIndex()) {
                    if (instruction.opcode != Opcode.CONST_STRING) continue
                    if (((instruction as ReferenceInstruction).reference as StringReference)
                            .string != GOOGLE_ACCOUNT_TYPE
                    ) {
                        continue
                    }
                    val register = (instruction as OneRegisterInstruction).registerA
                    // The array builder consumes the register within a couple of instructions
                    // (measured: const-string +1, filled-new-array +1, sput +2), and the array
                    // lands in the field gwk.i reads its allow-list from.
                    val builds = instructions.subList(
                        index + 1,
                        minOf(instructions.size, index + 1 + FLOW_WINDOW),
                    ).any { it is Instruction35c && register in it.registersUsed } &&
                        instructions.subList(
                            index + 1,
                            minOf(instructions.size, index + 1 + FLOW_WINDOW),
                        ).any { inner ->
                            inner.opcode.name == "sput-object" && inner is ReferenceInstruction &&
                                (inner.reference as? FieldReference)?.let {
                                    it.definingClass == classDef.type && it.name == "b" &&
                                        it.type == "[Ljava/lang/String;"
                                } == true
                        }
                    if (!builds) continue
                    method.replaceInstruction(
                        index,
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            register,
                            ImmutableStringReference(MICROG_ACCOUNT_TYPE),
                        ),
                    )
                    legacyTypeLists++
                }
            }
        }
        require(legacyTypeLists == 1) {
            "rewrote $legacyTypeLists com.google elements of the gwk.b legacy allow-list array " +
                "(stock 1.91.10: exactly 1, gwk <clinit>) — gwk.i would keep throwing " +
                "IllegalArgumentException for app.revanced accounts before the GetToken binder " +
                "call; refusing"
        }

        // Force the legacy-fetch gate to answer `false` at entry. Measured + research-confirmed
        // (2026-11-20): huu.d selects the NEW GoogleAuthClient API (`gwz`) when true — whose
        // MicroG RE implementation (GoogleAuthServiceImpl) is entirely stubbed ("Not yet
        // implemented" → callbacks never fire), so an open gate hangs the caller thread forever
        // in Tasks.await — while phone ReVanced/microG RE's healthy path is exactly `false`
        // ("not served by the new client; run the IAuthManagerService GetToken binder route").
        // Forced false here, ltx proceeds to gwk.b and microG answers: device-proven token mint
        // (GmsAuthManagerSvc getToken → ya29, xr.27). The old Phenotype-gated body becomes dead
        // code (verifier-legal). v0 is a genuine locals register here (.locals 4, three params),
        // so the static-early-return `v0` trap in docs/INTERNALS.md (register traps) does not
        // bite through the normalizing assembler (return shape device-proven).
        var legacyForced = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/ytvr/")) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                val implementation = method.implementation ?: continue
                if (method.accessFlags and 0x0008 == 0) continue // ACC_STATIC
                if (method.returnType != "Z") continue
                val gateParams = method.parameters.map { it.type }
                if (gateParams.size != 3) continue
                if (gateParams[0] != "Ljava/lang/String;" ||
                    gateParams[1] !in NEW_AUTH_CLIENT_TYPES ||
                    gateParams[2] != "Landroid/content/Context;"
                ) {
                    continue
                }
                method.addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        return v0
                    """,
                )
                legacyForced++
            }
        }
        require(legacyForced == 1) {
            "forced the legacy-fetch gate (huu.d shape) in $legacyForced method(s) (stock " +
                "1.91.10: exactly 1) — the GoogleAuthClient stub path would keep hanging the " +
                "sign-in thread; refusing"
        }

        // Account-map fallback (xr.28): gpn.f constructs Llsq; with an in-memory account map
        // (p2). When the accounts panel opens, lvs passes an empty HashMap, which causes lsq.b
        // to see 0 local accounts and gate off the accounts_list fetch, spinning forever.
        // Hook gpn.f entry to populate the map with the primordial AccountIdentity if empty.
        var gpnRedirects = 0
        classDefForEach { classDef ->
            val mapBuilder = ACCOUNT_MAP_BUILDERS[classDef.type] ?: return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                if (method.name != "f" || method.returnType != mapBuilder.second) continue
                val params = method.parameters.map { it.type }
                if (params != listOf(mapBuilder.first, "Ljava/util/Map;")) continue
                // locals 6, p0=v6 (this), p1=v7, p2=v8 (Map). Register v8 <= v15 is safe.
                method.addInstructions(
                    0,
                    """
                        invoke-static {p2}, Lapp/ytvr/extension/MicroGAccountBootstrap;->populateAccountMapIfEmpty(Ljava/lang/Object;)V
                    """,
                )
                gpnRedirects++
            }
        }
        require(gpnRedirects == 1) {
            "gpn.f not found or not patched (found $gpnRedirects; stock 1.91.10: exactly 1) — " +
                "account map cannot be seeded; refusing"
        }

        // Startup deadlock bypass (xr.29): When a primordial AccountIdentity is seeded in
        // youtube.xml, lug.s() runs on a background thread at startup and evaluates the account stream.
        // In clean/offline state, experiment flag 0x80000 is false, so lug.s() invokes lug.q(I)
        // synchronously while holding the lug monitor lock. lug.q(I) calls this.m.hP() to resolve
        // the Dagger telemetry logger (dkg), which requires Dagger's singleton provider lock (aeaq).
        // Meanwhile, the main thread is initializing the Dagger graph (holding aeaq) and calls
        // lug.b(), which requires the lug monitor lock — causing an unrecoverable ABBA deadlock
        // and ANR crash. lug.q(I) and lud.v(I) only record client event telemetry (Lyre/wpv).
        // Neutralize both methods by inserting return-void at entry 0.
        var deadlockPatched = 0
        classDefForEach { classDef ->
            val targetName = DEADLOCK_TELEMETRY[classDef.type] ?: return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                if (method.name != targetName || method.returnType != "V") continue
                val params = method.parameters.map { it.type }
                if (params != listOf("I")) continue
                method.addInstructions(0, "return-void")
                deadlockPatched++
            }
        }
        require(deadlockPatched == 2) {
            "lug.q and lud.v deadlock bypass not found or not patched (found $deadlockPatched; expected 2) — refusing"
        }

        // InnerTube Selective Routing (xr.32):
        // Enforce the strict binary invariant: NEVER send client ANDROID_VR (28) paired with
        // the phone Bearer token on any endpoint.
        // Route 1 (Phone Auth): account/accounts_list, account/account_menu, like/*,
        //   subscription/*, browse/edit_playlist, feedback, player -> ANDROID (3, 20.44.38)
        //   + Bearer token.
        // Route 2 (VR Unauth Default): browse, search, next, guide, and other background RPCs ->
        //   ANDROID_VR (28, 1.91.10), strip Bearer token and companion headers.
        //
        // 1. Headers Hook: In Loiw;->m()Ljava/util/Map;,
        //    right before iput-object v0, p0, Loiw;->v:Ljava/util/Map;
        // 2. Protobuf Context Hook: In Loiw;->a(Lwlf;)Lcom/google/protobuf/MessageLite;,
        //    right before invoke-interface {v0, p1, v1}, Lmvq;->a
        var headersHooked = 0
        var contextHooked = 0
        classDefForEach { classDef ->
            val headersField = HEADERS_BUILDERS[classDef.type] ?: return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                if (method.name == "m" && method.returnType == "Ljava/util/Map;" && method.parameters.isEmpty()) {
                    val instructions = method.implementation?.instructions ?: continue
                    for (i in instructions.indices) {
                        val inst = instructions[i]
                        if (inst.opcode == Opcode.IPUT_OBJECT && inst is ReferenceInstruction) {
                            val ref = inst.reference as? FieldReference ?: continue
                            if (ref.definingClass == classDef.type && ref.name == headersField) {
                                val mapReg = (inst as TwoRegisterInstruction).registerA
                                method.addInstructions(
                                    i + 1,
                                    "invoke-static {v$mapReg, p0}, Lapp/ytvr/extension/InnerTubeRoutingHelper;" +
                                        "->sanitizeHeaders(Ljava/util/Map;Ljava/lang/Object;)V",
                                )
                                headersHooked++
                                break
                            }
                        }
                    }
                } else if (method.name == "a" && method.returnType == "Lcom/google/protobuf/MessageLite;" &&
                    method.parameters.singleOrNull()?.type in CONTEXT_METHOD_PARAMS
                ) {
                    val instructions = method.implementation?.instructions ?: continue
                    for (i in instructions.indices) {
                        val inst = instructions[i]
                        if (inst.opcode == Opcode.INVOKE_INTERFACE && inst is ReferenceInstruction) {
                            val ref = inst.reference as? MethodReference ?: continue
                            if (ref.definingClass in SERIALIZER_IFACES && ref.name == "a") {
                                val builderReg = (inst as Instruction35c).registerE
                                method.addInstructions(
                                    i,
                                    "invoke-static {v$builderReg, p0}, Lapp/ytvr/extension/InnerTubeRoutingHelper;" +
                                        "->sanitizeContext(Ljava/lang/Object;Ljava/lang/Object;)V",
                                )
                                contextHooked++
                                break
                            }
                        }
                    }
                }
            }
        }
        require(headersHooked == 1) {
            "oiw.m headers hook not applied (found $headersHooked; expected 1) — refusing"
        }
        require(contextHooked == 1) {
            "oiw.a protobuf context hook not applied (found $contextHooked; expected 1) — refusing"
        }

        // The rewrites alone cannot log the app in on THIS device: the enumerated-account gate is
        // visibility-filtered, and measured here (2026-11-20, MicroG RE 7.3.1) no path fires
        // automatically — provider grant needs visibility==ALL (platform default isn't), the
        // service grant needs signature-based extended access, the LoginActivity grant is gated
        // off. The authenticator's own token flow is the one live grant
        // (setPermitted/setAuthToken → setAccountVisibility(caller, 1)), so ride Application.onCreate
        // with the extension's guarded bootstrap (reads the account via the provider handshake
        // above, then requests one auth token to drive that grant; silent no-op where no microG
        // authority exists). Details + failure measurements: extensions/src/MicroGAccountBootstrap.
        applicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                :try_start_ytvr_acct
                invoke-static {p0}, Lapp/ytvr/extension/MicroGAccountBootstrap;->bootstrap(Landroid/content/Context;)V
                :try_end_ytvr_acct
                .catch Ljava/lang/NoClassDefFoundError; {:try_start_ytvr_acct .. :try_end_ytvr_acct} :catch_ytvr_acct
                goto :goto_ytvr_acct_done
                :catch_ytvr_acct
                nop
                :goto_ytvr_acct_done
            """,
        )
        Logger.getLogger(this::class.java.name).info(
            "microG accounts: rewrote $lookups account-type lookup(s), $accountObjects " +
                "Account-object construction(s) and $providerTypeArgs provider-handshake type " +
                "arg(s) to '$MICROG_ACCOUNT_TYPE' (stock 1.91.10: 2 + 9 + 1); redirected " +
                "$gateRedirects gated getAccountsByTypeForPackage call site(s) to the " +
                "provider-first helper (stock 1.91.10: 1, klz), $signinRedirects gyh.l() " +
                "sign-in enumeration site(s) to the provider-first sign-in helper (stock " +
                "1.91.10: 3, lwk x2 + lst), and $typeGuards token-plumbing account-type " +
                "guard(s) (stock 1.91.10: 1, huu.g); rewrote the com.google element of the " +
                "legacy-client account-type allow-list (gwk.b clinit array, stock 1.91.10: 1); " +
                "forced the legacy-fetch gate (huu.d → false, microG RE has no GoogleAuthClient) " +
                "in $legacyForced method(s); gpn.f=$gpnRedirects, deadlock=$deadlockPatched, " +
                "headers=$headersHooked, context=$contextHooked",
        )
    }
}
