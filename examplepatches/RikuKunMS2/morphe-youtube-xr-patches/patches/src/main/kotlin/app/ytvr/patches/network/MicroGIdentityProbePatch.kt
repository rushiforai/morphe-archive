package app.ytvr.patches.network

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.ytvr.patches.shared.Constants.COMPATIBILITY_YOUTUBE_XR
import com.android.tools.smali.dexlib2.iface.Method
import java.util.logging.Logger

/**
 * **Diagnostic-only probe pass (the `xr.27p` / `xr.27p2` builds — never ship).** Answers the
 * research brief-2 + RCA discriminator questions in one device run: the token mints (proven
 * xr.27) yet the account tile still renders "Sign in", and the tap-phase proved the XR app never
 * even touches the brief-2 classes (`huu`/`oko`: zero hits across cold start, navigations and
 * every tap). So xr.27p2 additionally traces the RCA's REAL classes (verified against the shipped
 * dex; the RCA's phone-deobfuscation names are letter-shifted here): `lvg` =
 * `DefaultSignInController` (its `g(Loki;Lqhz;)V` is the RCA's `Llvg.g()` commit handler, its
 * `d(Lltl;Llul;Lxni;)V` the 1-tap channel commit), `lsq.b` = the ONLY `account/accounts_list`
 * fetcher — gated on a non-null `Lqhn->b()` session + a non-empty local-account map — and `lty` =
 * the identity SQL store (`h` writes the row, `a`/`b` read).
 *
 * Probe set (all method-ENTRY inserts; nothing touches `huq.n`, nothing touches
 * `Application.onCreate` — inserting a SECOND block around the accounts rider's label-bearing
 * block there is device-proven fatal twice, HANDOFF-B §3):
 *
 * 1. `huu.b`/`huu.c` — auth/token ops with scope strings (+ once-per-process prefs dump if they
 *    ever run).
 * 2. `oko.b` — did the client ever build the `accounts_list` descriptor.
 * 3. `lsq.b` — the fetcher's GATE readout (local-account map + session.b() nullability): separates
 *    "fetcher never called" from "called but skipped at the gate" (the accounts-panel spinner
 *    chicken-and-egg: no accounts_list without a committed identity, no identity without
 *    accounts_list).
 * 4. `lvg.b/d/f/g/h` — DefaultSignInController: does the Sign-in tile invoke anything at all.
 * 5. `lty.a/b/h` — identity-store reads vs the commit write.
 * 6. Extension-side delayed self-dump (`bootstrap()` posts a 6 s task): shared_prefs inventory +
 *    every table of every database, sampling tables with a `datasync_id` column — the zero
 *    dex-patch-risk answer to hypothesis A (stale identity state), which the 27p run could not
 *    measure because its dump rode on the never-called huu.b.
 *
 * **Register discipline (measured 2026-11-20, this exact patch):** the patcher's assembler
 * resolves `pN` names against the method's own numbering and rejects the run when a resolved
 * register lands past v15 (`Invalid register: v19. Must be between v0 and v15` on lvg.h; the
 * `invalid reg index (3)` assembler failure is the same family). Every injected line therefore
 * computes the
 * *physical* `vN` itself from `registerCount` (params are the last N slots, wide-aware) and only
 * emits an arg-passing call when N ≤ 15; otherwise the site degrades to a bare zero-register
 * call-trace (still proves "was it invoked"), never poisoning the pass. No scratch registers at
 * all — `huu.b`'s old v5 scratch referenced a register outside its 5-wide file (accepted silently,
 * unprovable: the class never loaded — same trap).
 *
 * Shapes are unique across all dexes of stock XR 1.91.10 (measured 2026-11-20), pinned by
 * defining class + exact signature, `require`d exactly N — a rename must fail the run loudly.
 */
@Suppress("unused")
val microGIdentityProbePatch = bytecodePatch(
    name = "microG identity probe (diagnostic)",
    description = "Development-only: logs the app's persisted identity state, every auth scope " +
        "op, the sign-in controller, the gated accounts_list fetcher, the identity store and " +
        "whether the accounts_list RPC is built. Never enable for a shipped build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_XR)

    execute {
        val log = Logger.getLogger(this::class.java.name)
        val boot = "Lapp/ytvr/extension/MicroGAccountBootstrap;"

        // ACC_STATIC
        @Suppress("MagicNumber")
        val accStatic = 0x0008

        @Suppress("MagicNumber")
        val expectedSigninProbes = 5

        var scopeProbes = 0
        var accountProbes = 0
        var rpcProbes = 0
        var lsqProbes = 0
        var signinProbes = 0
        var identityWriteProbes = 0
        var identityReadProbes = 0
        var qknErrorProbes = 0
        var qknSuccessProbes = 0
        // Instance-method allowance: oko.b (27p) + the xr.27p2 RCA-trace set — lsq (the ONLY
        // accounts_list fetcher, gated), lvg (DefaultSignInController), lty (identity SQL store:
        // h = row write, a/b = reads), qkn (accounts_list RPC future callback).
        val instanceHosts = setOf("Loko;", "Llsq;", "Llvg;", "Llty;", "Lqkn;")
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/ytvr/")) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            for (method in mutable.methods) {
                if (method.accessFlags and accStatic == 0 && classDef.type !in instanceHosts) {
                    continue // huu's two probes are static; the rest are the instanceHosts set
                }
                val params = method.parameters.map { it.type }
                when {
                    classDef.type == "Lhuu;" &&
                        method.name == "b" &&
                        method.returnType == "Lgwv;" &&
                        params == listOf("Ljava/lang/String;", "Ljava/lang/String;", "Landroid/os/Bundle;") -> {
                        method.addInstructions(
                            0,
                            """
                                invoke-static {}, $boot->logIdentityOnce()V
                            """,
                        )
                        insertArgOrBare(method, 1, boot, "logAuthScopeB", { scopeProbes++ })
                    }

                    classDef.type == "Lhuu;" &&
                        method.name == "c" &&
                        method.returnType == "Lgwv;" &&
                        params == listOf(
                            "Landroid/accounts/Account;",
                            "Ljava/lang/String;",
                            "Lgwz;",
                            "Landroid/os/Bundle;",
                        ) -> {
                        method.addInstructions(
                            0,
                            """
                                invoke-static {}, $boot->logIdentityOnce()V
                            """,
                        )
                        insertTwoArgsOrBare(
                            method,
                            0,
                            1,
                            "$boot->logAuthAccount(Ljava/lang/Object;Ljava/lang/String;)V",
                            { accountProbes++ },
                        )
                    }

                    classDef.type == "Loko;" &&
                        method.name == "b" &&
                        method.returnType == "Lokm;" &&
                        params == listOf(
                            "Lqhm;",
                            "Lqhm;",
                            "Ljava/lang/String;",
                            "I",
                            "Lyoo;",
                            "Ljava/lang/String;",
                        ) -> {
                        method.addInstructions(
                            0,
                            """
                                invoke-static {}, $boot->logRpcBuild()V
                            """,
                        )
                        rpcProbes++
                    }

                    classDef.type == "Llsq;" &&
                        method.name == "b" &&
                        method.returnType == "V" &&
                        params.isEmpty() -> {
                        // Instance method with no parameters: `this` is the LAST register.
                        val self = "v${method.implementation!!.registerCount - 1}"
                        require((self.toIntRegOrNull() ?: -1) in 0..MAX_LITERAL_REG) {
                            "lsq.b register file too big for the this-arg ($self)"
                        }
                        method.addInstructions(
                            0,
                            """
                                invoke-static {$self}, $boot->logLsqB(Ljava/lang/Object;)V
                            """,
                        )
                        lsqProbes++
                    }

                    classDef.type == "Llvg;" &&
                        method.name == "b" &&
                        method.returnType == "V" &&
                        params == listOf("Lqhm;") -> {
                        insertArgOrBare(method, 0, boot, "logSigninB", { signinProbes++ })
                    }

                    classDef.type == "Llvg;" &&
                        method.name == "d" &&
                        method.returnType == "V" &&
                        params == listOf("Lltl;", "Llul;", "Lxni;") -> {
                        insertArgOrBare(method, 0, boot, "logSigninD", { signinProbes++ })
                    }

                    classDef.type == "Llvg;" &&
                        method.name == "f" &&
                        method.returnType == "V" &&
                        params == listOf("Llvj;", "Lxni;") -> {
                        insertArgOrBare(method, 0, boot, "logSigninF", { signinProbes++ })
                    }

                    classDef.type == "Llvg;" &&
                        method.name == "g" &&
                        method.returnType == "V" &&
                        params == listOf("Loki;", "Lqhz;") -> {
                        insertArgOrBare(method, 0, boot, "logSigninG", { signinProbes++ })
                    }

                    classDef.type == "Llvg;" &&
                        method.name == "h" &&
                        method.returnType == "V" &&
                        params == listOf("Z", "Z") -> {
                        insertTwoArgsOrBare(
                            method,
                            0,
                            1,
                            "$boot->logSigninH(II)V",
                            { signinProbes++ },
                        )
                    }

                    classDef.type == "Llty;" &&
                        method.name == "h" &&
                        method.returnType == "V" &&
                        params == listOf("Lltl;") -> {
                        insertArgOrBare(method, 0, boot, "logIdentityWrite", { identityWriteProbes++ })
                    }

                    classDef.type == "Llty;" &&
                        method.name == "a" &&
                        method.returnType == "Lvbw;" &&
                        params.isEmpty() -> {
                        method.addInstructions(
                            0,
                            """
                                invoke-static {}, $boot->logIdentityReadA()V
                            """,
                        )
                        identityReadProbes++
                    }

                    classDef.type == "Llty;" &&
                        method.name == "b" &&
                        method.returnType == "Lvbw;" &&
                        params.isEmpty() -> {
                        method.addInstructions(
                            0,
                            """
                                invoke-static {}, $boot->logIdentityReadB()V
                            """,
                        )
                        identityReadProbes++
                    }

                    classDef.type == "Lqkn;" &&
                        method.name == "a" &&
                        method.returnType == "V" &&
                        params == listOf("Lnko;") -> {
                        insertArgOrBare(method, 0, boot, "logQknError", { qknErrorProbes++ })
                    }

                    classDef.type == "Lqkn;" &&
                        method.name == "b" &&
                        method.returnType == "V" &&
                        params == listOf("Ljava/lang/Object;") -> {
                        insertArgOrBare(method, 0, boot, "logQknSuccess", { qknSuccessProbes++ })
                    }
                }
            }
        }
        require(scopeProbes == 1) {
            "probed $scopeProbes scope-op methods (stock XR 1.91.10: exactly 1, huu.b) — " +
                "the auth-scope trace would be blind; refusing"
        }
        require(accountProbes == 1) {
            "probed $accountProbes token-op methods (stock XR 1.91.10: exactly 1, huu.c) — " +
                "the token-op trace would be blind; refusing"
        }
        require(rpcProbes == 1) {
            "probed $rpcProbes accounts_list builders (stock XR 1.91.10: exactly 1, oko.b) — " +
                "the RPC-build trace would be blind; refusing"
        }
        require(lsqProbes == 1) {
            "probed $lsqProbes gated accounts_list fetchers (stock XR 1.91.10: exactly 1, lsq.b) — " +
                "the fetcher-gate trace would be blind; refusing"
        }
        require(signinProbes == expectedSigninProbes) {
            "probed $signinProbes DefaultSignInController methods (stock XR 1.91.10: exactly 5, " +
                "lvg.b/d/f/g/h) — the sign-in-flow trace would be blind; refusing"
        }
        require(identityWriteProbes == 1) {
            "probed $identityWriteProbes identity-store writes (stock XR 1.91.10: exactly 1, " +
                "lty.h) — the commit-write trace would be blind; refusing"
        }
        require(identityReadProbes == 2) {
            "probed $identityReadProbes identity-store reads (stock XR 1.91.10: exactly 2, " +
                "lty.a/b) — the store-read trace would be blind; refusing"
        }
        require(qknErrorProbes == 1) {
            "probed $qknErrorProbes qkn.a RPC error handlers (stock XR 1.91.10: exactly 1) — refusing"
        }
        require(qknSuccessProbes == 1) {
            "probed $qknSuccessProbes qkn.b RPC success handlers (stock XR 1.91.10: exactly 1) — refusing"
        }
        log.info(
            "microG identity probe 27p2: 27p set (huu dump/scope/token + oko build) + " +
                "lsq.b gate readout + lvg.b/d/f/g/h sign-in-flow trace + lty.h/a/b store trace + " +
                "extension-side delayed prefs/DB dump",
        )
    }
}

/**
 * Physical `vN` of the i-th parameter (0-based, wide-aware), or null when it lands past v15 or
 * out of range. Params occupy the LAST registerCount-N slots of a method's register file.
 */
private fun argRegOrNull(method: Method, argIndex: Int): String? {
    val rc = method.implementation?.registerCount
    val plist = method.parameters.toList()
    var result: String? = null
    if (rc != null && argIndex in plist.indices) {
        var slot = rc - plist.size
        for (j in 0 until argIndex) {
            val wide = plist[j].type == "J" || plist[j].type == "D"
            slot += if (wide) 2 else 1
        }
        if (slot <= MAX_LITERAL_REG) result = "v$slot"
    }
    return result
}

/** "vN" → N (null if malformed). */
private fun String.toIntRegOrNull(): Int? = removePrefix("v").toIntOrNull()

/** Assembler ceiling for a literal register in an injected block (measured 2026-11-20). */
@Suppress("MagicNumber")
private const val MAX_LITERAL_REG = 15

/** Entry-insert helper: the imported addInstructions extension against the proxy receiver. */
private fun MutableMethod.addIns(smali: String) {
    addInstructions(0, smali)
}

/** Pass `params[argIndex]` as the single Object arg; past-v15 degrade to `name + "Bare"()V`. */
private fun insertArgOrBare(
    method: MutableMethod,
    argIndex: Int,
    boot: String,
    name: String,
    onInsert: () -> Unit,
) {
    val reg = argRegOrNull(method, argIndex)
    if (reg != null) {
        method.addIns("invoke-static {$reg}, $boot->$name(Ljava/lang/Object;)V")
    } else {
        method.addIns("invoke-static {}, $boot->${name}Bare()V")
    }
    onInsert()
}

/** Pass params[i0] and params[i1]; past-v15 degrade to `<name-of-sig>Bare()V`. */
private fun insertTwoArgsOrBare(
    method: MutableMethod,
    i0: Int,
    i1: Int,
    target: String,
    onInsert: () -> Unit,
) {
    val r0 = argRegOrNull(method, i0)
    val r1 = argRegOrNull(method, i1)
    if (r0 != null && r1 != null) {
        method.addIns("invoke-static {$r0, $r1}, $target")
    } else {
        val noBoot = target.substringAfterLast('/')
        val bare = noBoot.substringBefore('(') + "Bare()V"
        method.addIns("invoke-static {}, ${target.substringBeforeLast('/')}//$bare")
    }
    onInsert()
}
