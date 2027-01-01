/*
 * Brave Startup Performance Optimization (issue #16).
 *
 * OEM/carrier partner customizations run an async init on the startup path:
 * main-thread SharedPreferences reads, a background ThreadPool, ContentResolver
 * queries, and a 10s timeout that re-runs pending callbacks. On devices with no
 * partner package that is pure CPU/disk waste and can delay first paint.
 *
 * This patch marks PartnerBrowserCustomizations initialized immediately, drains
 * onInitializeAsyncFinished callbacks right away, and forces every partner gate
 * closed so no carrier homepage / incognito lockdown can apply.
 *
 * Target surface confirmed on com.brave.browser_nightly 1.98.21 (classes5.dex):
 *   c(Context)V  <- initializeAsync (obfuscated name, string-anchored)
 *   j(Runnable)V <- setOnInitializeAsyncFinished
 *   isIncognitoDisabled()Z, h(GURL)Z, i(...)Z
 */
package app.morphe.patches.brave

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val PARTNER_CLASS =
    "Lorg/chromium/chrome/browser/partnercustomizations/PartnerBrowserCustomizations;"

/** Preference-key anchors that uniquely identify initializeAsync(Context)V. */
internal val partnerInitAnchors = listOf(
    "Chrome.Homepage.PartnerCustomizedDefaultGurl",
    "Chrome.Homepage.PartnerCustomizedDefaultUri",
)

internal val partnerCallbackAnchors = listOf(
    "setOnInitializeAsyncFinished",
)

/**
 * Anchor for the partner-homepage length guard, `h(GURL)Z` in
 * `PartnerBrowserCustomizations`. The log line is built from two const-strings:
 * `"The homepage URL \""` + url + `"\" is too long."`. The anchor must be the
 * FULL const-string `"\" is too long."` — the bare fragment `"is too long."`
 * is not a standalone string in Brave (it only occurs inside two unrelated
 * strings), so under Patcher 2.0.0+ exact string matching the fingerprint
 * could never match. Verified standalone ×1 in classes5.dex of Brave 1.99.42
 * and 1.101.25. The full string also matches under pre-2.0.0 CONTAINS
 * semantics, so old Managers are unaffected.
 */
internal val partnerHomepageRejectAnchors = listOf(
    "\" is too long.",
)

internal val partnerDelegateUrlAnchors = listOf(
    "Partner homepage delegate URL read failed : ",
)

internal fun initializedFlagFieldName(fields: Sequence<Pair<String, String>>): String =
    fields.firstOrNull { it.second == "Ljava/lang/Boolean;" }?.first ?: "b"

internal fun partnerInitPrologueSmali(boolField: String): String =
    """
        sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        iput-object v0, p0, $PARTNER_CLASS->$boolField:Ljava/lang/Boolean;
        return-void
    """.trimIndent()

internal fun returnBooleanSmali(value: Boolean): String =
    if (value) "const/4 v0, 0x1\nreturn v0" else "const/4 v0, 0x0\nreturn v0"

/** Uses Brave's own PostTask async path when startup optimization is enabled. */
internal val useAsyncCallbackSmali =
    """
        if-nez v0, :keep_ready
        invoke-static {}, $MORPHE_PREFS_CLASS->isStartupOptEnabled()Z
        move-result v0
        :keep_ready
        nop
    """.trimIndent()

internal fun forceExtractNativeLibs(document: org.w3c.dom.Document) {
    val apps = document.getElementsByTagName("application")
    if (apps.length == 0) error("AndroidManifest.xml has no <application>")
    val app = apps.item(0) as Element
    app.setAttribute("android:extractNativeLibs", "true")
}

// 16 KB page / BTI compatibility: extracted libs load reliably across ARM64 devices.
private val braveNativeExtractionPatch = resourcePatch(
    name = "Brave Native Library Extraction Compatibility",
    description = "Enforces android:extractNativeLibs=true for 16 KB page and BTI compatibility.",
    default = true,
) {
    compatibleWith(*braveCompatibilities(stableExperimental = false).toTypedArray())
    execute {
        val manifestFile = get("AndroidManifest.xml")
        if (!manifestFile.exists()) {
            println("[Startup Performance] Skipped: AndroidManifest.xml not found.")
            return@execute
        }
        document(manifestFile.absolutePath).use(::forceExtractNativeLibs)
        writeMorphePatchMarker("startup_optimization")
        println("[Startup Performance] Enforced android:extractNativeLibs=true")
    }
}

@Suppress("unused")
val braveStartupPerformanceOptimizationPatch = bytecodePatch(
    name = "Brave Startup Performance Optimization",
    description = "Optimizes startup time and eliminates background CPU/disk overhead by disabling " +
        "unused OEM carrier partner customizations. Marks PartnerBrowserCustomizations initialized " +
        "without SharedPreferences/ContentResolver/ThreadPool/timeout work, drains init callbacks " +
        "asynchronously, and forces partner homepage and incognito lockdown gates closed.",
    default = true,
) {
    compatibleWith(*braveCompatibilities(stableExperimental = false).toTypedArray())
    dependsOn(braveNativeExtractionPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val hooks = mutableListOf<String>()

        fun hasLocalReg(method: com.android.tools.smali.dexlib2.iface.Method): Boolean {
            val impl = method.implementation ?: return false
            val paramSlots = (if (com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1) +
                method.parameterTypes.sumOf { p ->
                    val t = p.toString()
                    if (t == "J" || t == "D") 2 else 1
                }
            return impl.registerCount - paramSlots >= 1
        }

        // 1. initializeAsync(Context)V — skip all partner I/O and mark initialized when toggle is ON.
        val initFp = Fingerprint(
            definingClass = PARTNER_CLASS,
            returnType = "V",
            parameters = listOf("Landroid/content/Context;"),
            strings = partnerInitAnchors,
        )
        val boolField = initializedFlagFieldName(
            initFp.originalClassDef.fields.asSequence().map { it.name to it.type },
        )
        if (hasLocalReg(initFp.method)) {
            initFp.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p1 .. p1}, $MORPHE_PREFS_CLASS->isStartupOptEnabled(Landroid/content/Context;)Z
                    move-result v0
                    if-eqz v0, :morphe_orig_init
                    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    iput-object v0, p0, $PARTNER_CLASS->$boolField:Ljava/lang/Boolean;
                    return-void
                    :morphe_orig_init
                    nop
                """.trimIndent(),
            )
        } else {
            initFp.method.addInstructions(0, partnerInitPrologueSmali(boolField))
        }
        hooks.add("init(${initFp.method.name})")

        // 2. setOnInitializeAsyncFinished — drain callbacks via Brave's PostTask async branch when toggle is ON.
        Fingerprint(
            definingClass = PARTNER_CLASS,
            returnType = "V",
            parameters = listOf("Ljava/lang/Runnable;"),
            strings = partnerCallbackAnchors,
        ).methodOrNull?.let { m ->
            val insns = m.implementation?.instructions?.toList() ?: return@let
            val firstRef = (insns.firstOrNull() as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            val second = insns.getOrNull(1) as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
            val third = insns.getOrNull(2) as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
            val usesPostTask = insns.any { insn ->
                val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
                ref?.definingClass == "Lorg/chromium/base/task/PostTask;"
            }
            if (hasLocalReg(m) &&
                firstRef?.definingClass == PARTNER_CLASS &&
                firstRef.returnType == "Z" &&
                second?.opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT &&
                second.registerA == 0 &&
                third?.opcode == com.android.tools.smali.dexlib2.Opcode.IF_EQZ &&
                third.registerA == 0 &&
                usesPostTask
            ) {
                m.addInstructionsWithLabels(2, useAsyncCallbackSmali)
                hooks.add("callback(${m.name})")
            }
        }

        val guardedReturnFalse = """
            invoke-static {}, $MORPHE_PREFS_CLASS->isStartupOptEnabled()Z
            move-result v0
            if-eqz v0, :morphe_orig_bool
            const/4 v0, 0x0
            return v0
            :morphe_orig_bool
            nop
        """.trimIndent()

        // 3. Partner can disable incognito via device config — never allow it when toggle is ON.
        Fingerprint(
            definingClass = PARTNER_CLASS,
            name = "isIncognitoDisabled",
            returnType = "Z",
            parameters = emptyList(),
        ).methodOrNull?.let { m ->
            if (hasLocalReg(m)) {
                m.addInstructionsWithLabels(0, guardedReturnFalse)
            } else {
                m.addInstructions(0, returnBooleanSmali(false))
            }
            hooks.add("incognito")
        }

        // 4. Reject partner homepage URLs when toggle is ON.
        Fingerprint(
            definingClass = PARTNER_CLASS,
            returnType = "Z",
            parameters = listOf("Lorg/chromium/url/GURL;"),
            strings = partnerHomepageRejectAnchors,
        ).methodOrNull?.let { m ->
            if (hasLocalReg(m)) {
                m.addInstructionsWithLabels(0, guardedReturnFalse)
            } else {
                m.addInstructions(0, returnBooleanSmali(false))
            }
            hooks.add("homepage")
        }

        // 5. Partner homepage delegate reader — never accept a delegate URL when toggle is ON.
        Fingerprint(
            definingClass = PARTNER_CLASS,
            returnType = "Z",
            strings = partnerDelegateUrlAnchors,
        ).methodOrNull?.let { m ->
            if (hasLocalReg(m)) {
                m.addInstructionsWithLabels(0, guardedReturnFalse)
            } else {
                m.addInstructions(0, returnBooleanSmali(false))
            }
            hooks.add("delegate")
        }

        if (hooks.isEmpty()) error("no PartnerBrowserCustomizations hooks applied")
        println(
            "[Startup Performance] Neutralized OEM partner customizations via ${hooks.size} hooks " +
                "($boolField; ${hooks.joinToString(", ")})",
        )
    }
}
