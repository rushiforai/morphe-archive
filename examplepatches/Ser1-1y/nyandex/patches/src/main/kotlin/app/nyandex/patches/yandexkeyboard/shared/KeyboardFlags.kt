/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexKeyboardFlags")

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"

/** Static helper added to the flag value holder: `(name) -> forced value or null`. */
internal const val FORCED_FLAG_METHOD = "nyandexForcedFlag"

private var flagHolderType: String? = null

/**
 * A/B flags (`new g5(24, "<name>", "<description>", default)` and the Int/String variants) are
 * objects with a `getName()`. Every read goes through one value holder, whose single getter
 * returns the debug override, the remote value or the default. The getter is made to ask
 * [FORCED_FLAG_METHOD] first; patches add their names to that helper with [forceKeyboardFlags],
 * so neither the backend nor stored experiments can change a forced flag.
 */
internal val keyboardFlagsPatch = patch {
    execute {
        // The flag interface: getName(), getDescription() and a boolean b().
        val flagInterfaces = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (AccessFlags.INTERFACE.isSet(classDef.accessFlags) &&
                classDef.methods.any { it.name == "getName" && it.returnType == STRING && it.parameterTypes.isEmpty() } &&
                classDef.methods.any { it.name == "getDescription" && it.returnType == STRING && it.parameterTypes.isEmpty() } &&
                classDef.methods.any { it.returnType == "Z" && it.parameterTypes.isEmpty() }
            ) {
                flagInterfaces += classDef
            }
        }

        // The value holder: abstract, four Object fields, abstract `()L<flag>;` and a final `()Object`.
        val holders = mutableListOf<Pair<ClassDef, String>>()
        classDefForEach { classDef ->
            if (!AccessFlags.ABSTRACT.isSet(classDef.accessFlags) || AccessFlags.INTERFACE.isSet(classDef.accessFlags)) {
                return@classDefForEach
            }
            if (classDef.instanceFields.count { it.type == OBJECT } != 4) return@classDefForEach
            val flagType = flagInterfaces.firstOrNull { flag ->
                classDef.methods.any {
                    AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == flag.type
                }
            }?.type ?: return@classDefForEach
            holders += classDef to flagType
        }
        val (holder, flagType) = holders.singleOrNull()
            ?: throw PatchException("Expected one flag value holder, found ${holders.size}")

        val flagGetter = holder.methods.single {
            AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == flagType
        }
        val mutableClass = mutableClassDefBy(holder.type)
        val getter = mutableClass.methods.singleOrNull {
            !AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == OBJECT
        } ?: throw PatchException("Flag value getter was not found")

        // v0, v1 and p0 (v2): enough for the checks the patches prepend.
        val helper = ImmutableMethod(
            holder.type,
            FORCED_FLAG_METHOD,
            listOf(ImmutableMethodParameter(STRING, null, null)),
            OBJECT,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable()
        helper.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
        mutableClass.methods.add(helper)

        // The getter has a single free register (v0).
        getter.addInstructions(
            0,
            """
                invoke-virtual {p0}, ${holder.type}->${flagGetter.name}()$flagType
                move-result-object v0
                invoke-interface {v0}, $flagType->getName()$STRING
                move-result-object v0
                invoke-static {v0}, ${holder.type}->$FORCED_FLAG_METHOD($STRING)$OBJECT
                move-result-object v0
                if-eqz v0, :not_forced
                return-object v0
                :not_forced
                nop
            """,
        )

        flagHolderType = holder.type
        currentHelper = FORCED_FLAG_METHOD
        helperCount = 0
        logger.info("Hooked the flag value getter of ${holder.type}")
    }
}

/** The helper the getter currently calls; each [forceKeyboardFlags] call adds a new one in front. */
private var currentHelper = FORCED_FLAG_METHOD
private var helperCount = 0

/** Index of the `invoke-static` of the helper in the hooked getter. */
private const val GETTER_HELPER_CALL_INDEX = 4

/**
 * Force flags by name. Values are Boolean, Int or String. Call it from the `execute` of a patch that
 * `dependsOn(keyboardFlagsPatch)`.
 *
 * Every call adds a new static helper, assembled in one piece, that checks its names and otherwise
 * returns what the previous helper returns; the getter is pointed at the new helper. Prepending to
 * one helper again and again is avoided: branches of the earlier snippets then point into the
 * middle of instructions and ART rejects the whole class.
 */
internal fun forceKeyboardFlags(flags: Map<String, Any>) {
    if (flags.isEmpty()) return
    val holderType = flagHolderType ?: throw PatchException("keyboardFlagsPatch did not run")
    val mutableClass = mutableClassDefBy(holderType)

    val checks = flags.entries.mapIndexed { index, (name, value) ->
        val load = when (value) {
            is Boolean -> "sget-object v0, Ljava/lang/Boolean;->${if (value) "TRUE" else "FALSE"}:Ljava/lang/Boolean;"
            is Int -> """
                const v0, $value
                invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
            """
            is String -> "const-string/jumbo v0, \"$value\""
            else -> throw PatchException("Unsupported flag value $value")
        }
        """
            const-string/jumbo v1, "$name"
            invoke-virtual {v1, p0}, $STRING->equals($OBJECT)Z
            move-result v1
            if-eqz v1, :next_$index
            $load
            return-object v0
            :next_$index
        """
    }.joinToString("\n")

    val name = "$FORCED_FLAG_METHOD${++helperCount}"
    val helper = ImmutableMethod(
        holderType,
        name,
        listOf(ImmutableMethodParameter(STRING, null, null)),
        OBJECT,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable()
    helper.addInstructions(
        0,
        """
            $checks
            invoke-static {p0}, $holderType->$currentHelper($STRING)$OBJECT
            move-result-object v0
            return-object v0
        """,
    )
    mutableClass.methods.add(helper)

    val getter = mutableClass.methods.single {
        !AccessFlags.ABSTRACT.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameterTypes.isEmpty() && it.returnType == OBJECT
    }
    getter.replaceInstruction(
        GETTER_HELPER_CALL_INDEX,
        "invoke-static {v0}, $holderType->$name($STRING)$OBJECT",
    )
    currentHelper = name
    logger.info("Forced ${flags.size} flags with $name: ${flags.keys}")
}
