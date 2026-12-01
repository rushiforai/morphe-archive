package app.dieroboter.patches.flappybird

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.value.ImmutableEncodedValue

// Shared helpers for the enhancement patches (120 Hz, controller/keyboard,
// audio). They add small helper methods and fields to the game's own classes,
// the same way the widescreen patch adds its adaptive fields and setup helper.

/** The engine's sprite-pool scene class (holds the 50-sprite pool and the two sprite emitters). */
internal const val SPRITE_SCENE = "Lcom/dotgears/c;"

/** AndEngine's sound manager (creates the SoundPool) and sound (plays a sample). */
internal const val SOUND_MANAGER = "Lorg/andengine/a/c/c;"
internal const val SOUND = "Lorg/andengine/a/c/a;"

/** Adds a public static field, unless a field with that name already exists. */
internal fun MutableClass.addStaticField(name: String, type: String, initial: ImmutableEncodedValue? = null) {
    if (staticFields.any { it.name == name }) return
    staticFields.add(
        MutableField(
            ImmutableField(
                this.type,
                name,
                type,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                initial,
                emptySet(),
                emptySet(),
            ),
        ),
    )
}

/**
 * Adds a method whose body is [smali] (locals only: parameter registers are
 * added from [params]). Static unless [static] is false.
 */
internal fun MutableClass.addSmaliMethod(
    name: String,
    params: List<String>,
    returnType: String,
    locals: Int,
    smali: String,
    static: Boolean = true,
): MutableMethod {
    if (methods.any { it.name == name }) throw PatchException("$type already has a method named $name")
    val paramRegisters = params.sumOf { if (it == "J" || it == "D") 2 else 1 } + if (static) 0 else 1
    val flags = AccessFlags.PUBLIC.value or (if (static) AccessFlags.STATIC.value else 0)
    val method = MutableMethod(
        ImmutableMethod(
            type,
            name,
            params.map { ImmutableMethodParameter(it, emptySet(), null) },
            returnType,
            flags,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(locals + paramRegisters, emptyList(), emptyList(), emptyList()),
        ),
    )
    methods.add(method)
    method.addInstructions(0, smali)
    return method
}

/** The single method named [name] with exactly these parameter types, or throws. */
internal fun MutableClass.requireMethod(name: String, vararg params: String): MutableMethod =
    methods.singleOrNull { m -> m.name == name && m.parameterTypes.map { it.toString() } == params.toList() }
        ?: throw PatchException("Method $type->$name(${params.joinToString("")}) not found")
