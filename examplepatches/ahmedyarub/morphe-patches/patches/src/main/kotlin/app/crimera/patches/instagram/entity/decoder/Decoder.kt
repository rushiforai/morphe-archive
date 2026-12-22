/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.entity.decoder

import app.crimera.patches.instagram.utils.Constants.EDIT_MEDIA_INFO_FRAGMENT_CLASS
import app.crimera.utils.changeString
import app.morphe.library.instagram.patches.instagramExtensionPatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import kotlin.properties.Delegates

var MEDIA_CLASS_NAME: String by Delegates.notNull()
    private set

var USER_MODEL_CLASS_NAME: String by Delegates.notNull()
    private set

var MEDIA_ADD_INFO_CLASS_NAME: String by Delegates.notNull()
    private set

var CURRENT_MEDIA_FIELD: FieldReference by Delegates.notNull()
    private set

/** Resolves [MEDIA_CLASS_NAME] and [USER_MODEL_CLASS_NAME] alone, for patches that need those classes and nothing else. */
val mediaClassEntity =
    bytecodePatch(
        description = "Resolves the media class",
    ) {
        execute {
            // The media class kept its name up to 457. 458 renamed it; it is still the one model
            // holding both a LiveTree and an ExtendedImageUrl field (User holds the LiveTree only).
            MEDIA_CLASS_NAME = classDefByOrNull(MEDIA_CLASS)?.type ?: run {
                val candidates = mutableListOf<String>()
                classDefForEach { classDef ->
                    val fieldTypes = classDef.fields.map { it.type }.toSet()
                    if (LIVE_TREE_CLASS in fieldTypes && EXTENDED_IMAGE_URL_CLASS in fieldTypes) candidates += classDef.type
                }
                candidates.singleOrNull()
                    ?: throw PatchException("Expected one media class, found ${candidates.size}: $candidates")
            }

            // The user class, renamed alike: the type of the media's "user".
            USER_MODEL_CLASS_NAME = mediaValueType("user")
        }
    }

val decoderEntity =
    bytecodePatch(
        description = "This patch is used hold class and field names that are commonly used",
    ) {
        dependsOn(instagramExtensionPatch, mediaClassEntity)

        execute {
            // 458 inlined the media and user getters into their callers. The models' by-hash
            // accessor is left: the one method of the media's interfaces taking a key hash and
            // returning the value.
            val accessor = classDefBy(MEDIA_CLASS_NAME).interfaces
                .mapNotNull { classDefByOrNull(it) }
                .flatMap { it.methods }
                .singleOrNull { it.parameterTypes.map { type -> type.toString() } == listOf("I") && it.returnType == "Ljava/lang/Object;" }
                ?: throw PatchException("Could not identify the media's by-hash accessor")
            EntityByHashExtensionFingerprint.changeString("pandoAccessor", accessor.name)

            // The carousel index lives on a helper object the fragment holds. piko reads it
            // from the first IGET in the fragment's media id getter, but 446 rewrote that
            // getter and it no longer touches the helper at all.
            //
            // The field is still read elsewhere in the same class, so the whole class is
            // searched instead, for an int field of the helper: an obfuscated class the fragment
            // holds in one of its own fields. 460 also reads an int off an obfuscated result
            // object it gets from an intent, which the fragment does not hold.
            val fragmentClass = classDefBy(EDIT_MEDIA_INFO_FRAGMENT_CLASS)
            val heldTypes = fragmentClass.fields.map { it.type }.toSet()

            CURRENT_MEDIA_FIELD = fragmentClass.methods
                .asSequence()
                .flatMap { method -> method.implementation?.instructions?.asSequence() ?: emptySequence() }
                .filter { instruction -> instruction.opcode == Opcode.IGET }
                .mapNotNull { instruction -> (instruction as? ReferenceInstruction)?.reference as? FieldReference }
                .distinct()
                .singleOrNull { field ->
                    field.definingClass != fragmentClass.type && field.definingClass.isObfuscated() &&
                        field.definingClass in heldTypes
                } ?: throw PatchException("Could not identify the carousel index field")

            MEDIA_ADD_INFO_CLASS_NAME = CURRENT_MEDIA_FIELD.definingClass
        }
    }

/**
 * The type of the media's value for [jsonKey]: the parameter of its setter, the instance method
 * taking one value and carrying the key's hashCode. 458 inlined the getters, so the setters are
 * what is left naming each key beside its type.
 */
fun BytecodePatchContext.mediaValueType(jsonKey: String): String = modelValueType(MEDIA_CLASS_NAME, jsonKey)

/** [mediaValueType] for any LiveTree model, such as the user. */
fun BytecodePatchContext.modelValueType(modelClass: String, jsonKey: String): String {
    val hash = jsonKey.hashCode()
    return classDefBy(modelClass).methods.singleOrNull { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
            method.parameterTypes.size == 1 && method.parameterTypes[0].toString() != "I" &&
            method.implementation?.instructions?.any {
                it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).narrowLiteral == hash
            } == true
    }?.parameterTypes?.single()?.toString() ?: throw PatchException("$modelClass has no \"$jsonKey\" setter")
}

/**
 * Fails unless [modelClass]'s by-hash accessor answers [jsonKey]: its `(I)Object` method, or the
 * static `(Self, I)Object` helpers it hands the hash to, switch on or compare with the key's hash.
 * Unlike [modelValueType] this holds for keys the model answers from its own fields, which have
 * no setter (the media's "pk" and "id", and the user's "strong_id__" from 459).
 */
fun BytecodePatchContext.checkModelAnswersKey(modelClass: String, jsonKey: String) {
    val hashes = classDefBy(modelClass).methods.filter { method ->
        val parameters = method.parameterTypes.map { it.toString() }
        method.returnType == "Ljava/lang/Object;" && (
            (!AccessFlags.STATIC.isSet(method.accessFlags) && parameters == listOf("I")) ||
                (AccessFlags.STATIC.isSet(method.accessFlags) && parameters == listOf(modelClass, "I"))
            )
    }.flatMap { method ->
        method.implementation?.instructions?.flatMap { instruction ->
            when (instruction) {
                is SwitchPayload -> instruction.switchElements.map { it.key }
                is NarrowLiteralInstruction -> listOf(instruction.narrowLiteral)
                else -> emptyList()
            }
        } ?: emptyList()
    }.toSet()
    if (jsonKey.hashCode() !in hashes) throw PatchException("$modelClass's accessor does not answer \"$jsonKey\"")
}

/**
 * A class R8 renamed, as opposed to one that kept a real package such as android or
 * com.instagram. Only renamed classes are candidates for the app's internal helpers.
 */
private fun String.isObfuscated() = !startsWith("Landroid") &&
    !startsWith("Lcom/instagram") &&
    !startsWith("Ljava") &&
    !startsWith("Lkotlin")
