/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.misc.glow

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.nyandex.patches.yandexmusic.misc.settings.nyandexSettingsPatch
import app.nyandex.patches.yandexmusic.shared.Constants.COMPATIBILITY_YANDEX_MUSIC
import app.nyandex.patches.yandexmusic.shared.OBJECT
import app.nyandex.patches.yandexmusic.util.fieldReference
import app.nyandex.patches.yandexmusic.util.hasStringConstant
import app.nyandex.patches.yandexmusic.util.instructionsList
import app.nyandex.patches.yandexmusic.util.methodReference
import app.nyandex.patches.yandexmusic.util.stringValue
import app.nyandex.patches.yandexmusic.util.typeReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexMusicCoverGlow")

internal const val GLOW_EXTENSION = "extensions/cover-glow.mpe"
internal const val GLOW_HOOK = "Lapp/nyandex/extension/yandexmusic/glow/CoverGlow;"
internal const val AUDIO_TRACK = "Landroid/media/AudioTrack;"

/** The method added next to the cover carousel: the glow view first, then the carousel. */
internal const val GLOW_CAROUSEL = "nyandexCoverGlow"

/** Test tags and labels of the player's cover carousel and of its data. */
internal const val CAROUSEL_TAG = "expanded_cover_carousel"
internal const val CAROUSEL_ANIMATION = "center item"
private const val QUEUE_TO_STRING = "Ready(queuePlayablesUiState="
private const val CURRENT_LABEL = ", currentPlayable="
private const val DATA_LABEL = "PlayerScreenPlayable(data="
private const val COVER_INFO_TO_STRING = "CoverInfoUiData(coverType="
private const val COVER_COLOR_LABEL = ", coverColor="

/**
 * The key of the group Compose starts in `AndroidView(factory, modifier, update)`. It is a hash
 * of the function's place in the Compose sources, so it is the same in every app built with this
 * Compose version, whatever R8 names the function.
 */
internal const val ANDROID_VIEW_KEY = -1783766393

private const val BYTE_BUFFER = "Ljava/nio/ByteBuffer;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val WRITE_PARAMETERS = "$AUDIO_TRACK${BYTE_BUFFER}II"

val coverGlowPatch = patch(
    name = "Пульсация под бит",
    description = "Обложка пульсирует под такт трека. Выключается в «Настройках Nyandex».",
) {
    compatibleWith(COMPATIBILITY_YANDEX_MUSIC)
    category("Кастомизация")

    dependsOn(nyandexSettingsPatch)

    extendWith(GLOW_EXTENSION)

    execute {
        hookAudioTrack()
        addGlowBehindCover()
    }
}

/**
 * The player (Media3's audio sink) hands its sound to the sound card with the platform call
 * `AudioTrack.write(ByteBuffer, int, int)`. Each such call becomes a call to the extension with
 * the same registers; the extension makes the original call first and then measures what was
 * written. These are framework names, so they survive app updates.
 */
private fun hookAudioTrack() {
    val callers = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith("Lapp/nyandex/") && classDef.methods.any { method ->
                method.implementation != null && method.instructionsList().any { it.isAudioTrackWrite() }
            }
        ) {
            callers += classDef.type
        }
    }

    var hooked = 0
    callers.forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            val instructions = method.instructionsList()
            instructions.indices.filter { instructions[it].isAudioTrackWrite() }.forEach { index ->
                val smali = when (val instruction = instructions[index]) {
                    is FiveRegisterInstruction ->
                        "invoke-static {v${instruction.registerC}, v${instruction.registerD}, " +
                            "v${instruction.registerE}, v${instruction.registerF}}, $GLOW_HOOK->write($WRITE_PARAMETERS)I"
                    is RegisterRangeInstruction -> {
                        val first = instruction.startRegister
                        "invoke-static/range {v$first .. v${first + 3}}, $GLOW_HOOK->write($WRITE_PARAMETERS)I"
                    }
                    else -> throw PatchException("Unexpected AudioTrack.write call in $type")
                }
                method.replaceInstruction(index, smali)
                hooked++
            }
        }
    }
    if (hooked == 0) throw PatchException("No AudioTrack.write call was found")
    logger.info("Cover glow: $hooked AudioTrack.write calls redirected in $callers")
}

/** `invoke-virtual AudioTrack.write(ByteBuffer, int, int)`, the call without a timestamp. */
private fun Instruction.isAudioTrackWrite(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val reference = methodReference() ?: return false
    return reference.definingClass == AUDIO_TRACK && reference.name == "write" && reference.returnType == "I" &&
        reference.parameterTypes.map { it.toString() } == listOf(BYTE_BUFFER, "I", "I")
}

/**
 * The full-screen player is written in Compose. Its cover carousel is one composable function
 * `(playing, .., queue, .., size, .., modifier, composer, changed)`, called from the player's layout.
 * The layout puts it in a Column, under the top bar and above the track title.
 *
 * A new function with the same parameters is added next to it and the layout calls that instead.
 * It emits Compose's `AndroidView` with the glow view and then the carousel, so the view is the
 * Column's child just before the carousel and is drawn before it: behind the cover, above the
 * player's background. The view's modifier is
 * `Modifier.height(0.dp).requiredHeight(span).then(modifier)`, where `modifier` is the carousel's:
 * the Column gives the view no room, so nothing moves, but the view is `span` high and centred on
 * the top of the carousel's slot. It also gets the carousel's top padding and fade, so the top of
 * the cover is always in the middle of `span`. A 0 px high view would not be drawn at all.
 *
 * The carousel also calls itself from its own recomposition lambda. That call stays: it repeats
 * the carousel alone, in the carousel's own group.
 */
private fun addGlowBehindCover() {
    val carouselClass = classDefByStrings(CAROUSEL_TAG, StringComparisonType.EQUALS)
        .filter { classDef -> classDef.methods.any { it.isCarousel() } }
        .singleOrNull() ?: throw PatchException("The cover carousel was not found")
    val carousel = carouselClass.methods.single { it.isCarousel() }
    val types = carousel.parameterTypes.map { it.toString() }
    val owner = carouselClass.type
    val signature = "$owner->${carousel.name}(${types.joinToString("")})V"

    // (playing, .., queue, .., size, .., modifier, composer, changed)
    if (types.size < 5 || types.last() != "I" || types.count { it == "F" } != 1 || types.any { it == "J" || it == "D" }) {
        throw PatchException("Unexpected cover carousel: $signature")
    }
    val composer = types[types.lastIndex - 1]
    val modifier = types[types.lastIndex - 2]
    val queue = types.indexOfFirst { type ->
        type.startsWith("L") && classDefBy(type).hasStringConstant(QUEUE_TO_STRING)
    }
    if (queue < 0) throw PatchException("The cover carousel does not take the queue: $signature")
    // The side of the square cover in dp: the carousel is as high as the cover.
    val size = types.indexOf("F")

    // The colour of the current cover: queue.playables.currentPlayable.data.cover.coverColor.
    val playables = classDefBy(types[queue]).fieldPrintedAfter(QUEUE_TO_STRING)
    val current = classDefBy(playables.type).fieldPrintedAfter(CURRENT_LABEL)
    val data = classDefBy(current.type).fieldPrintedAfter(DATA_LABEL)
    val coverInfo = classDefByStrings(COVER_INFO_TO_STRING, StringComparisonType.EQUALS).singleOrNull()
        ?: throw PatchException("CoverInfoUiData was not found")
    val coverColor = coverInfo.fieldPrintedAfter(COVER_COLOR_LABEL)
    if (coverColor.type.length == 1) throw PatchException("Unexpected cover colour ${coverColor.smali()}")
    val playable = findPlayableInterface(coverInfo.type)

    val androidView = findAndroidView(composer, modifier)
    val emptyModifier = findEmptyModifier(modifier)
    val then = classDefBy(modifier).methods.singleOrNull { method ->
        method.returnType == modifier && method.parameterTypes.map { it.toString() } == listOf(modifier)
    } ?: throw PatchException("Modifier.then was not found in $modifier")
    val height = findHeight(carousel, modifier)
    val requiredHeight = findRequiredHeight(height, modifier)

    // Its arguments go to v4..v9 in the order R8 left them in; both functions are the same proxy
    // and both numbers are 0 ("nothing known about the arguments", "no defaults").
    val viewArguments = androidView.parameterTypes.map { it.toString() }.mapIndexed { index, type ->
        val register = "v${4 + index}"
        when (type) {
            "I" -> "const/4 $register, 0x0"
            composer -> "move-object/from16 $register, p${types.lastIndex - 1}"
            modifier -> "move-object $register, v3"
            else -> "move-object $register, v2"
        }
    }.joinToString("\n")
    val viewSignature = "${androidView.definingClass}->${androidView.name}" +
        "(${androidView.parameterTypes.joinToString("")})V"

    val locals = 10
    val wrapper = ImmutableMethod(
        owner,
        GLOW_CAROUSEL,
        types.map { ImmutableMethodParameter(it, null, null) },
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
        null,
        null,
        MutableMethodImplementation(locals + types.size),
    ).toMutable()
    // One addInstructions call: the labels are resolved together.
    wrapper.addInstructions(
        0,
        """
            const/4 v0, 0x0
            move-object/from16 v1, p$queue
            iget-object v1, v1, ${playables.smali()}
            if-eqz v1, :bind
            iget-object v1, v1, ${current.smali()}
            if-eqz v1, :bind
            iget-object v1, v1, ${data.smali()}
            instance-of v2, v1, ${playable.definingClass}
            if-eqz v2, :bind
            check-cast v1, ${playable.definingClass}
            invoke-interface {v1}, ${playable.definingClass}->${playable.name}()${coverInfo.type}
            move-result-object v1
            if-eqz v1, :bind
            iget-object v0, v1, ${coverColor.smali()}
            :bind
            move/from16 v1, p$size
            invoke-static {v0, v1}, $GLOW_HOOK->bind(${OBJECT}F)$OBJECT
            move-result-object v2
            if-eqz v2, :carousel
            check-cast v2, $FUNCTION1
            sget-object v3, ${emptyModifier.smali()}
            const/4 v1, 0x0
            invoke-static {v3, v1}, ${height.definingClass}->${height.name}(${modifier}F)$modifier
            move-result-object v3
            move/from16 v1, p$size
            invoke-static {v1}, $GLOW_HOOK->span(F)F
            move-result v1
            invoke-static {v3, v1}, ${requiredHeight.definingClass}->${requiredHeight.name}(${modifier}F)$modifier
            move-result-object v3
            move-object/from16 v1, p${types.lastIndex - 2}
            invoke-interface {v3, v1}, $modifier->${then.name}($modifier)$modifier
            move-result-object v3
        """.trimIndent() + "\n" + viewArguments + "\n" + """
            invoke-static/range {v4 .. v9}, $viewSignature
            :carousel
            invoke-static/range {p0 .. p${types.lastIndex}}, $signature
            return-void
        """.trimIndent(),
    )

    // The carousel's own lambdas (its recomposition) keep calling the carousel.
    val ownLambdas = carousel.instructionsList()
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { it.typeReference() }
        .toSet()
    val callers = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (classDef.type !in ownLambdas && classDef.type != owner && !classDef.type.startsWith("Lapp/nyandex/") &&
            classDef.methods.any { method ->
                method.implementation != null && method.instructionsList().any { it.calls(carousel) }
            }
        ) {
            callers += classDef.type
        }
    }
    var redirected = 0
    callers.forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            val instructions = method.instructionsList()
            instructions.indices.filter { instructions[it].calls(carousel) }.forEach { index ->
                val instruction = instructions[index] as? RegisterRangeInstruction
                    ?: throw PatchException("Unexpected call of the cover carousel in $type")
                val first = instruction.startRegister
                method.replaceInstruction(
                    index,
                    "invoke-static/range {v$first .. v${first + types.lastIndex}}, " +
                        "$owner->$GLOW_CAROUSEL(${types.joinToString("")})V",
                )
                redirected++
            }
        }
    }
    if (redirected != 1) throw PatchException("Expected one call of the cover carousel $signature, found $redirected")

    mutableClassDefBy(owner).methods.add(wrapper)
    logger.info("Cover glow: view added before $signature (called in $callers), AndroidView is $viewSignature")
}

/** The carousel composable: the only static method with the carousel's test tag and animation label. */
private fun Method.isCarousel() =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" && implementation != null &&
        hasStringConstant(CAROUSEL_TAG) && hasStringConstant(CAROUSEL_ANIMATION)

/**
 * The interface of the player's playables (track, video clip, ..): the one whose abstract getter
 * returns the cover info and which also has `getTitle()`.
 */
private fun findPlayableInterface(coverInfo: String): Method {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (!AccessFlags.INTERFACE.isSet(classDef.accessFlags)) return@classDefForEach
        if (classDef.methods.none { it.name == "getTitle" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" }) {
            return@classDefForEach
        }
        found += classDef.methods.filter { method ->
            method.parameterTypes.isEmpty() && method.returnType == coverInfo && method.implementation == null
        }
    }
    return found.singleOrNull()
        ?: throw PatchException("Expected one playable interface, found ${found.map { it.definingClass + it.name }}")
}

/**
 * `Modifier.requiredHeight(dp)`: next to [height] and made the same way, but its size element does not
 * enforce the incoming size, so its content may be higher than the room it gets.
 */
private fun findRequiredHeight(height: Method, modifier: String): Method {
    val found = classDefBy(height.definingClass).methods.filter { method ->
        method != height && AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == modifier &&
            method.parameterTypes.map { it.toString() } == listOf(modifier, "F") &&
            method.makesSizeElement() && method.literals().let { 5 in it && 0 in it && 1 !in it }
    }
    return found.singleOrNull()
        ?: throw PatchException("Expected one Modifier.requiredHeight next to ${height.name}, found ${found.map { it.name }}")
}

private fun Method.literals() = instructionsList().mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }

/** Makes a size element `(minWidth, minHeight, maxWidth, maxHeight, enforceIncoming, defaults mask)`. */
private fun Method.makesSizeElement() = instructionsList().any { instruction ->
    instruction.opcode.let { it == Opcode.INVOKE_DIRECT || it == Opcode.INVOKE_DIRECT_RANGE } &&
        instruction.methodReference()?.let { reference ->
            reference.name == "<init>" && reference.parameterTypes.joinToString("") == "FFFFZI"
        } == true
}

/** `Modifier` itself, the empty modifier: the object of the modifier type that prints "Modifier". */
private fun findEmptyModifier(modifier: String): FieldReference {
    val found = mutableListOf<FieldReference>()
    classDefForEach { classDef ->
        if (modifier !in classDef.interfaces) return@classDefForEach
        val printsModifier = classDef.methods.any { method ->
            method.name == "toString" && method.parameterTypes.isEmpty() &&
                method.instructionsList().any { it.stringValue() == "Modifier" }
        }
        if (!printsModifier) return@classDefForEach
        classDef.fields
            .filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == classDef.type }
            .forEach { found += it }
    }
    return found.singleOrNull() ?: throw PatchException("Expected one empty Modifier, found ${found.map { it.smali() }}")
}

/**
 * `Modifier.height(dp)` among the (modifier, float) functions the carousel calls: it makes the size
 * element `(minWidth, minHeight, maxWidth, maxHeight, enforceIncoming)` with both widths left out,
 * which is the default mask 5 of the element's constructor. `fillMaxWidth` makes no such element,
 * `width` leaves out the heights (mask 10) and `requiredHeight` does not enforce the incoming size.
 */
private fun findHeight(carousel: Method, modifier: String): Method {
    val candidates = carousel.instructionsList()
        .mapNotNull { it.methodReference() }
        .filter { it.returnType == modifier && it.parameterTypes.map { type -> type.toString() } == listOf(modifier, "F") }
        .map { reference ->
            classDefBy(reference.definingClass).methods.single { method ->
                method.name == reference.name && method.parameterTypes.map { it.toString() } == listOf(modifier, "F")
            }
        }
        .distinct()
    val found = candidates.filter { method ->
        method.makesSizeElement() && method.literals().let { 5 in it && 1 in it }
    }
    return found.singleOrNull()
        ?: throw PatchException("Expected one Modifier.height among ${candidates.map { it.definingClass + it.name }}")
}

private fun Instruction.calls(method: Method): Boolean {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val reference = methodReference() ?: return false
    return reference.definingClass == method.definingClass && reference.name == method.name &&
        reference.returnType == method.returnType &&
        reference.parameterTypes.map { it.toString() } == method.parameterTypes.map { it.toString() }
}

/**
 * Compose's `AndroidView(factory, modifier, update)` after R8: a static function of two numbers,
 * the composer, a modifier and two functions, in any order, that starts the group [ANDROID_VIEW_KEY].
 */
private fun findAndroidView(composer: String, modifier: String): Method {
    val expected = listOf("I", "I", composer, modifier, FUNCTION1, FUNCTION1).sorted()
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.size == expected.size &&
                method.parameterTypes.map { it.toString() }.sorted() == expected &&
                method.implementation != null &&
                method.instructionsList().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == ANDROID_VIEW_KEY }
            ) {
                found += method
            }
        }
    }
    return found.singleOrNull()
        ?: throw PatchException("Expected one AndroidView function, found ${found.map { it.definingClass + it.name }}")
}

/**
 * The field of this class that its `toString()` prints right after the literal [label]. Data
 * classes keep these literals although R8 renames their fields.
 */
private fun ClassDef.fieldPrintedAfter(label: String): FieldReference {
    val instructions = methods
        .singleOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }
        ?.instructionsList()
        .orEmpty()
    val labelIndex = instructions.indexOfFirst { it.stringValue() == label }
    if (labelIndex < 0) throw PatchException("$type.toString() does not print '$label'")
    return instructions
        .drop(labelIndex + 1)
        // The closing ")" may be loaded before the last field.
        .takeWhile { it.stringValue() == null || it.stringValue() == ")" }
        .firstNotNullOfOrNull { it.fieldReference() }
        ?.takeIf { it.definingClass == type }
        ?: throw PatchException("$type.toString() does not print a field after '$label'")
}

private fun FieldReference.smali() = "$definingClass->$name:$type"
