package io.github.forsigh.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/**
 * Unlock the driver-mood picker.
 *
 * WHAT WAZE GATES (measured on 5.25.0.1, `com/waze/MoodManager`):
 *
 *  1. `canSetMood(Context, String)Z` decides whether a mood may be set. It checks `isBaby()`, then
 *     compares the requested mood name against one string resource, and - for the beta list - reads
 *     `ConfigValues.CONFIG_VALUE_MOODS_BETA_ENABLED`. That config read happens *only here* in this class,
 *     so returning true makes the eligibility, beta and name checks all moot in one edit.
 *  2. `isBaby()Z` returns a field; the mood screen uses it to hide moods from "baby" (new-driver) accounts.
 *  3. `refreshMoodsList()V` asks the native catalogue twice:
 *         const/4 v0, 0x1 / const/4 v1, 0x0
 *         invoke-direct {p0, v1, v0}, getDefaultMoodListNTV(ZZ)
 *         invoke-direct {p0, v1, v1}, getCustomMoodListNTV(ZZ)
 *     Upstream's reading, kept here: the first flag of each call selects whether special/hidden entries
 *     are included, the second controls sorting. Forcing v1 = 1 asks for the unfiltered list.
 *
 * 5.25.90.900 renamed all three levers inside the same class: canSetMood -> t(), refreshMoodsList ->
 * r(), and the Java isBaby() is gone - the native value is read inline in p() and handed to the sync
 * payload (Lcom/waze/fu) as its boolean constructor argument, so the flag is overwritten right after
 * the isBabyNTV() move-result instead. Resolution goes through [resolveAnchor] with the older shape
 * first (AnchorOps.kt carries the ordering rule).
 *
 * This patch unlocks what is *already in the app*: moods in the local catalogue, including the ones the
 * picker hides. It does not invent artwork - a mood whose images Waze has never downloaded renders blank -
 * and it does not grant editor permissions or fetch campaigns.
 *
 * Mood images come from the skin assets (`CONFIG_VALUE_USER_MOOD_ASSET_TIMESTAMP` tracks them), so this
 * depends on [skinRefreshPatch]: without the versionCode refresh, a device that has already run Waze would
 * keep drawing its extracted copies.
 *
 * Mood memory (`keepMood` option, off by default):
 * the pick is written to Waze's own SharedPreferences (`ua_moods/saved`) from `s(String,Z,Z)`, the only
 * method a user's pick passes through. On every startup native pushes its profile mood into the app via
 * `refreshMoodJNI -> q() -> fp.run() -> o(MoodManager,Z,I,I,I,String,String)`, whose last argument is the
 * mood it decided on and whose body writes it into the holder the UI reads. The restore is therefore
 * injected at the END of `o()`, before its return: it re-applies the saved mood through `s()` and posts
 * at the end of o(), the write native itself performs, so the saved pick wins. 5.29 dropped the
 * delayed re-post helper this used to rely on (Lcom/waze/s;->k), so o() is now the only restore point
 * later. The first attempt (0.30.67) hooked the start of `q()`, i.e. before `o()` ran, so native wrote the
 * profile mood back straight after it and the tester saw the mood reset; that ordering is the bug.
 *
 * Ported from aaayd/waze-custom-patches (GPLv3, `DriverIconsPatch.kt`) - see `CREDITS.md`.
 * Re-anchored against this build: their finder matched a `(Context, String) -> Z` method by three mood-name
 * strings, which does not exist here (the same method compares against a string *resource* instead), so the
 * anchors are pinned by class, name and signature and the registers were read off this smali.
 */
private val INVOKE_OPS = setOf(
    Opcode.INVOKE_DIRECT, Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_STATIC, Opcode.INVOKE_INTERFACE,
)

private const val MOOD_MANAGER = "Lcom/waze/MoodManager;"
private const val MOOD_PREFS = "uaMoodPrefs"
private const val MOOD_SAVE = "uaSaveMood"
private const val MOOD_SAVED = "uaSavedMood"
private const val MOOD_RESTORE = "uaRestoreMood"

internal val MoodEligibilityFingerprint = Fingerprint(
    definingClass = MOOD_MANAGER,
    name = "canSetMood",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "Z",
)

/** 5.25.90.900: canSetMood re-lettered to t() (same signature, reads the same config key). */
internal val MoodEligibilityV2Fingerprint = Fingerprint(
    definingClass = MOOD_MANAGER,
    name = "t",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "Z",
)

/** 5.26.90.901: canSetMood re-lettered again, t() -> v() (same signature and same string resource). */
internal val MoodEligibilityV3Fingerprint = Fingerprint(
    definingClass = MOOD_MANAGER,
    name = "v",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "Z",
)

/** 5.30.0.0: eligibility dropped the Context parameter and kept t(), now t(String)Z. */
internal val MoodEligibilityV4Fingerprint = Fingerprint(
    definingClass = MOOD_MANAGER,
    name = "t",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Z",
)

internal val BabyGateFingerprint = Fingerprint(
    definingClass = MOOD_MANAGER,
    name = "isBaby",
    parameters = listOf(),
    returnType = "Z",
)

/** 5.25.90.900: the Java isBaby() is gone; p() reads the native flag for the sync payload. */
internal val MoodSyncV2Fingerprint = Fingerprint(
    definingClass = MOOD_MANAGER,
    name = "p",
    parameters = listOf(),
    returnType = "V",
)

/**
 * 5.26.90.901: the sync payload builder kept its body but took the letter r(), which on older
 * builds means the catalogue refresh. Pinned by the native call it makes, not by its name, so the
 * two cannot be confused again.
 */
internal val MoodSyncV3Fingerprint = Fingerprint(
    definingClass = MOOD_MANAGER,
    parameters = listOf(),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = MOOD_MANAGER,
            name = "isBabyNTV",
            returnType = "Z",
        ),
    ),
)

internal val MoodCatalogueFingerprint = Fingerprint(
    definingClass = MOOD_MANAGER,
    name = "refreshMoodsList",
    parameters = listOf(),
    returnType = "V",
)

/** 5.25.90.900: refreshMoodsList re-lettered to r() (same native-catalogue call pattern). */
internal val MoodCatalogueV2Fingerprint = Fingerprint(
    definingClass = MOOD_MANAGER,
    name = "r",
    parameters = listOf(),
    returnType = "V",
)

/**
 * 5.26.90.901: the catalogue refresh took the letter t(). Anchored by the native list call rather
 * than by name, and tried before the name-based shapes, so the two builds cannot be swapped.
 */
internal val MoodCatalogueByListCallFingerprint = Fingerprint(
    definingClass = MOOD_MANAGER,
    parameters = listOf(),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = MOOD_MANAGER,
            name = "getDefaultMoodListNTV",
            returnType = "[Lcom/waze/Mood;",
        ),
    ),
)

/** Same anchor for builds whose catalogue only asks for the custom list. */
internal val MoodCatalogueByCustomListFingerprint = Fingerprint(
    definingClass = MOOD_MANAGER,
    parameters = listOf(),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = MOOD_MANAGER,
            name = "getCustomMoodListNTV",
            returnType = "[Lcom/waze/Mood;",
        ),
    ),
)

/**
 * 5.27.90.900: the catalogue refresh moved out of MoodManager into its JNI base class
 * (`MoodManagerBase.refreshMoodsListJNI()`), and the native calls now return protobuf bytes
 * (`getDefaultMoodListProtosNTV(ZZ)[B`, `getCustomMoodListProtosNTV(ZZ)[B`). Pinned by the native
 * call it makes, so the move and the rename are both covered.
 */
internal val MoodCatalogueProtosFingerprint = Fingerprint(
    definingClass = "Lcom/waze/MoodManagerBase;",
    parameters = listOf(),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = MOOD_MANAGER,
            name = "getDefaultMoodListProtosNTV",
            returnType = "[B",
        ),
    ),
)

@Suppress("unused")
val unlockMoodsPatch = bytecodePatch(
    name = "Unlock driver moods",
    description = "Unlocks all moods on the device.",
    default = true,
) {
    // 5.27.90.900 kept every lever in a new home: eligibility is t(Context,String)Z, the baby flag is read
    // by q() and handed to fp as a constructor argument, and the catalogue refresh moved to
    // MoodManagerBase.refreshMoodsListJNI() calling the *ProtosNTV natives. All three are anchored below.
    compatibleWith(COMPATIBILITY_WAZE)
    category("UI Customization")

    val keepMood by booleanOption(
        "keepMood", false,
        title = "Keep my mood after a restart",
        description = "Puts the mood you picked back when Waze starts again.",
    )

    dependsOn(skinRefreshPatch)
    execute {
    markPresent("unlock-driver-moods")
        val canSet = resolveAnchor(
            "mood eligibility", MoodEligibilityV4Fingerprint, MoodEligibilityFingerprint,
            MoodEligibilityV2Fingerprint, MoodEligibilityV3Fingerprint,
        )
        canSet.addInstructions(0, "const/4 v0, 0x1\n\nreturn v0\n")

        val babyGate = boundMethodOrNull(BabyGateFingerprint)
        if (babyGate != null) {
            babyGate.addInstructions(0, "const/4 p0, 0x0\n\nreturn p0\n")
            println("unlockMoodsPatch: baby gate (isBaby) forced off")
        } else {
            // 5.25.90.900: no Java gate to force. p() reads isBabyNTV() and passes the result as
            // the boolean argument of the Lcom/waze/fu sync payload, so overwrite it right after
            // the move-result - every downstream consumer (m/n/o field writers) sees "not baby".
            // 5.25-5.28 read the flag with invoke-direct inside p(); 5.29 made that method a
            // Runnable factory and reads it with invoke-virtual. Find the call by what it targets,
            // not by which invoke opcode the build happens to use, and zero the result register.
            val moods = mutableClassDefBy(MOOD_MANAGER)
            var patchedBaby = false
            for (method in moods.methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                val callIndex = instructions.withIndex().firstOrNull { (_, instruction) ->
                    instruction.opcode in INVOKE_OPS &&
                        instruction is ReferenceInstruction &&
                        (instruction.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == MOOD_MANAGER && ref.name in setOf("isBabyNTV", "isBabyNativeNTV")
                        } == true
                }?.index ?: continue
                val moved = instructions.getOrNull(callIndex + 1)
                if (moved == null || moved.opcode != Opcode.MOVE_RESULT || moved !is OneRegisterInstruction) {
                    throw PatchException(
                        "unlockMoodsPatch: isBabyNTV() in ${method.name} is not followed by move-result - " +
                            "refusing to guess"
                    )
                }
                method.addInstructions(callIndex + 2, "const/4 v${moved.registerA}, 0x0")
                println("unlockMoodsPatch: baby flag overwritten at its source (${method.name} -> payload)")
                patchedBaby = true
                break
            }
            if (!patchedBaby) {
                throw PatchException("unlockMoodsPatch: no method reads isBabyNTV() - refusing to guess")
            }
        }

        val moodBase = runCatching { mutableClassDefBy("Lcom/waze/MoodManagerBase;") }.getOrNull()
        val listDefault = moodBase?.methods?.firstOrNull {
            it.name == "z" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z") &&
                it.returnType == "Lcom/waze/jni/protos/MoodListProto;" && it.implementation != null
        }
        val listCustom = moodBase?.methods?.firstOrNull {
            it.name == "C" && it.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                it.returnType == "Lcom/waze/jni/protos/MoodListProto;" && it.implementation != null
        }
        if (listDefault != null && listCustom != null) {
            // 5.30: the two catalogue filters take one flag each on MoodManagerBase, called from
            // MoodManager.r(). Forcing the first argument to 1 asks for the unfiltered lists.
            listDefault.addInstructions(0, "const/4 p1, 0x1\n")
            listCustom.addInstructions(0, "const/4 p1, 0x1\n")
            println("unlockMoodsPatch: mood eligibility, baby gate and catalogue filters opened (5.30)")
        } else {
            val refresh = resolveAnchor(
                "mood catalogue", MoodCatalogueProtosFingerprint, MoodCatalogueByListCallFingerprint,
                MoodCatalogueByCustomListFingerprint, MoodCatalogueFingerprint, MoodCatalogueV2Fingerprint,
            )
            val instructions = refresh.implementation?.instructions?.toList()
                ?: throw PatchException("unlockMoodsPatch: refreshMoodsList() has no implementation")
            val catalogueCalls = setOf(
                "getDefaultMoodListNTV", "getCustomMoodListNTV",
                "getDefaultMoodListProtosNTV", "getCustomMoodListProtosNTV",
            )
            // 5.27.90.900 calls the natives through the MoodManager instance (invoke-virtual) from the
            // JNI base class; older builds call them on `this` (invoke-direct). Accept both.
            val callOps = setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_VIRTUAL)
            val sites = instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode in callOps &&
                    instruction is ReferenceInstruction &&
                    (instruction.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == MOOD_MANAGER &&
                            ref.name in catalogueCalls &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
                    } == true
            }.map { it.index }
            if (sites.size != 2) {
                throw PatchException(
                    "unlockMoodsPatch: expected the two native mood-catalogue calls, found ${sites.size} - " +
                        "refusing to report the picker as unlocked"
                )
            }
            // The unlock lever is the FIRST argument of each native call, whatever register this build put
            // it in: 5.27.4.900 passed it in v1, 5.27.90.900 passes it in v0. Read the register off the
            // call instead of hardcoding one, or the second shape patches a register the callee ignores.
            // Descending: inserting at a later site first keeps the earlier indexes valid.
            for (site in sites.sortedDescending()) {
                val register = firstParameterRegister(instructions[site])
                    ?: throw PatchException(
                        "unlockMoodsPatch: catalogue call at instruction $site has no readable parameter " +
                            "register - refusing to guess"
                    )
                val hint = if (register > 15) "const/16 v$register, 0x1" else "const/4 v$register, 0x1"
                refresh.addInstructions(site, hint + "\n")
            }
            println("unlockMoodsPatch: mood eligibility, baby gate and ${sites.size} catalogue filters opened")
        }

        if (keepMood != true) {
            println("unlockMoodsPatch: mood memory off")
            return@execute
        }
        // Waze keeps the pick in memory only: MoodManager holds it in an observable holder and pushes
        // it to native, and on every startup native calls refreshMoodJNI -> q() -> fp.run() -> o(),
        // which overwrites that holder with the mood from the account profile. A mood the account does
        // not own therefore disappears on the next launch. v1 of this option re-applied the pick at the
        // top of q(), i.e. BEFORE o() ran, so native put the profile mood back right after us and the
        // tester saw no change. This version stores the pick in Waze's own SharedPreferences and
        // re-applies it at the END of o(), plus twice more on a delay, so it lands after native.
        val moodsClass = mutableClassDefBy(MOOD_MANAGER)
        listOf(MOOD_PREFS, MOOD_SAVE, MOOD_SAVED, MOOD_RESTORE).forEach { name ->
            if (moodsClass.methods.any { it.name == name }) {
                throw PatchException("unlockMoodsPatch: $name already exists")
            }
        }

        listOf("uaMoodSelf" to MOOD_MANAGER, "uaMoodValue" to "Ljava/lang/String;").forEach { (name, type) ->
            if (moodsClass.staticFields.none { it.name == name }) {
                moodsClass.staticFields.add(
                    ImmutableField(
                        MOOD_MANAGER, name, type,
                        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                        null, null, null,
                    ).toMutable(),
                )
            }
        }
        // A Context source for the prefs helper, per build. 5.29's constructor takes the Application; 5.28's
        // constructor is ()V but three instance methods take a Context first (`c`, `A`, `g` - the icon
        // builders). Every method whose first parameter is a Context/Application stashes it, so whichever
        // one Waze calls first is the one that fills the field. No guessing at a context holder: 5.29.5.0
        // removed the `Lcom/waze/lo;->a()` accessor the old helper used, and on 5.28 that class never had it.
        val contextHooks = moodsClass.methods.filter { method ->
            method.implementation != null && method.parameterTypes.firstOrNull()?.toString() in
                setOf("Landroid/app/Application;", "Landroid/content/Context;")
        }
        if (contextHooks.isEmpty()) throw PatchException(
            "unlockMoodsPatch: MoodManager exposes no Context/Application parameter - the prefs helper cannot " +
                "be written without one",
        )
        if (moodsClass.staticFields.none { it.name == "uaMoodContext" }) {
            moodsClass.staticFields.add(
                ImmutableField(
                    MOOD_MANAGER, "uaMoodContext", "Landroid/content/Context;",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null, null, null,
                ).toMutable(),
            )
        }
        for (method in contextHooks) {
            val register = if (AccessFlags.STATIC.isSet(method.accessFlags)) "p0" else "p1"
            method.addInstructions(0, "sput-object $register, $MOOD_MANAGER->uaMoodContext:Landroid/content/Context;")
        }
        println(
            "unlockMoodsPatch: context stashed from ${contextHooks.size} method(s) " +
                "(${contextHooks.joinToString { it.name }}())",
        )

        fun addHelper(name: String, params: List<String>, registers: Int, body: String) {
            val helper = MutableMethod(
                ImmutableMethod(
                    MOOD_MANAGER, name,
                    params.map { ImmutableMethodParameter(it, emptySet(), null) }, "V",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    emptySet(), emptySet(),
                    ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
                ),
            )
            helper.addInstructions(0, body.trimIndent())
            moodsClass.methods.add(helper)
        }

        val prefsMethod = MutableMethod(
            ImmutableMethod(
                MOOD_MANAGER, MOOD_PREFS, emptyList(), "Landroid/content/SharedPreferences;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(), emptySet(),
                ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
            ),
        )
        val prefsBody = """
            sget-object v0, Lcom/waze/MoodManager;->uaMoodContext:Landroid/content/Context;
            if-eqz v0, :prefs_none
            const-string v1, "ua_moods"
            const/4 v2, 0x0
            invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
            move-result-object v0
            return-object v0
            :prefs_none
            const/4 v0, 0x0
            return-object v0
        """.trimIndent()
        prefsMethod.addInstructions(0, prefsBody)
        moodsClass.methods.add(prefsMethod)

        addHelper(MOOD_SAVE, listOf("Ljava/lang/String;"), 3, """
            if-eqz p0, :save_done
            invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z
            move-result v0
            if-nez v0, :save_done
            invoke-static {}, Lcom/waze/MoodManager;->$MOOD_PREFS()Landroid/content/SharedPreferences;
            move-result-object v0
            if-nez v0, :save_done
            invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v0
            const-string v1, "saved"
            invoke-interface {v0, v1, p0}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v0
            invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
            :save_done
            return-void
        """)

        val savedMethod = MutableMethod(
            ImmutableMethod(
                MOOD_MANAGER, MOOD_SAVED, emptyList(), "Ljava/lang/String;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(), emptySet(),
                ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
            ),
        )
        savedMethod.addInstructions(0, """
            invoke-static {}, Lcom/waze/MoodManager;->$MOOD_PREFS()Landroid/content/SharedPreferences;
            move-result-object v0
            if-nez v0, :saved_none
            const-string v1, "saved"
            const-string v2, ""
            invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            return-object v0
            :saved_none
            const-string v0, ""
            return-object v0
        """.trimIndent())
        moodsClass.methods.add(savedMethod)

        addHelper(MOOD_RESTORE, emptyList(), 4, """
            invoke-static {}, Lcom/waze/MoodManager;->$MOOD_SAVED()Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :res_done
            invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
            move-result v1
            if-nez v1, :res_done
            sget-object v1, Lcom/waze/MoodManager;->uaMoodValue:Ljava/lang/String;
            if-eqz v1, :res_done
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            # Apply the saved mood only when native's own value differs; when they already match
            # there is nothing to restore. (This branch used to be inverted, which made the whole
            # memory a no-op: it re-applied the value Waze had just pushed and skipped the case it
            # existed for.)
            if-eqz v1, :res_done
            sget-object v1, Lcom/waze/MoodManager;->uaMoodSelf:Lcom/waze/MoodManager;
            if-eqz v1, :res_done
            const/4 v2, 0x0
            const/4 v3, 0x1
            invoke-virtual {v1, v0, v2, v3}, Lcom/waze/MoodManager;->s(Ljava/lang/String;ZZ)V
            :res_done
            return-void
        """)

        val setMoodMethod = mutableClassDefBy(MOOD_MANAGER).methods.firstOrNull {
            it.name == "s" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "Z", "Z")
        } ?: throw PatchException("unlockMoodsPatch: MoodManager.s(String,Z,Z) is missing - refusing to guess where the pick is saved")
        setMoodMethod.addInstructions(0, "invoke-static {p1}, $MOOD_MANAGER->$MOOD_SAVE(Ljava/lang/String;)V")

        // o(MoodManager, Z, I, I, I, String, String) is the native refresh: its last argument is the
        // mood native reported, and its body writes that into the holder the UI reads. Restoring after
        // it is what makes the saved pick win instead of being overwritten a moment later.
        val applyNative = mutableClassDefBy(MOOD_MANAGER).methods.firstOrNull {
            it.name == "o" && it.parameterTypes.map(CharSequence::toString) ==
                listOf(MOOD_MANAGER, "Z", "I", "I", "I", "Ljava/lang/String;", "Ljava/lang/String;")
        } ?: throw PatchException("unlockMoodsPatch: MoodManager.o(...) is missing - refusing to guess where native applies the mood")
        // Insert BEFORE the closing return, never after it: an instruction appended past return-void
        // is valid dex that never executes, which is how a "restored" mood can silently do nothing.
        val applyBody = applyNative.implementation ?: throw PatchException("unlockMoodsPatch: o(...) has no body")
        // o() is `static (MoodManager, Z, I, I, I, String, String)V` with `.locals 0`, so p0 IS v0 and the
        // body's `iget-object v0, v0, MoodManager->g` replaces the manager with its holder. Passing p0 at the
        // return then hands a `shared_infra/s/d` to a MoodManager parameter and the verifier rejects the whole
        // class (issue #47: VerifyError on launch, MoodManager.o [0x17] register v0). Keeping the manager in a
        // register of our own would need a free one, and with no locals there is none on this build.
        // Stash both arguments in statics while they are still the real values; the no-argument helper reads
        // them back at the end, so no register is ever aliased.
        applyNative.addInstructions(
            0,
            """
                sput-object p0, Lcom/waze/MoodManager;->uaMoodSelf:Lcom/waze/MoodManager;
                sput-object p6, Lcom/waze/MoodManager;->uaMoodValue:Ljava/lang/String;
            """.trimIndent(),
        )
        val returnAfterEntry = applyNative.implementation?.instructions?.indexOfLast { it.opcode == Opcode.RETURN_VOID } ?: -1
        if (returnAfterEntry < 0) throw PatchException("unlockMoodsPatch: o(...) lost its return-void after the entry block")
        applyNative.addInstructions(
            returnAfterEntry,
            "invoke-static {}, $MOOD_MANAGER->$MOOD_RESTORE()V",
        )
        println(
            "unlockMoodsPatch: mood memory on - pick kept in own prefs, manager stashed at o() entry and " +
                "re-applied through a no-argument helper before its return",
        )
    }
}
