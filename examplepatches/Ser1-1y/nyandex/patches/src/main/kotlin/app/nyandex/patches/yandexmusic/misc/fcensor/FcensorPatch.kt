/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.misc.fcensor

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.nyandex.patches.yandexmusic.misc.settings.nyandexSettingsPatch
import app.nyandex.patches.yandexmusic.shared.Constants.COMPATIBILITY_YANDEX_MUSIC
import app.nyandex.patches.yandexmusic.shared.OBJECT
import app.nyandex.patches.yandexmusic.shared.STRING
import app.nyandex.patches.yandexmusic.util.copyMethod
import app.nyandex.patches.yandexmusic.util.fieldReference
import app.nyandex.patches.yandexmusic.util.findTrackModel
import app.nyandex.patches.yandexmusic.util.hasSameSignature
import app.nyandex.patches.yandexmusic.util.instructionsList
import app.nyandex.patches.yandexmusic.util.methodReference
import app.nyandex.patches.yandexmusic.util.mutableMethodOf
import app.nyandex.patches.yandexmusic.util.parameterRegisterCount
import app.nyandex.patches.yandexmusic.util.replaceBody
import app.nyandex.patches.yandexmusic.util.requireField
import app.nyandex.patches.yandexmusic.util.returnVoidIndexes
import app.nyandex.patches.yandexmusic.util.stringValue
import app.nyandex.patches.yandexmusic.util.thisRegister
import app.nyandex.patches.yandexmusic.util.typeReference
import app.nyandex.patches.yandexmusic.util.writesRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexMusicFcensor")

internal const val FCENSOR_EXTENSION =
    "Lapp/nyandex/extension/yandexmusic/fcensor/Fcensor;"

private const val APPLICATION = "Lru/yandex/music/YMApplication;"
private const val FILE_INFO_API =
    "Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoApi;"
private const val SIGNATURE = "Ldalvik/annotation/Signature;"
private const val FCENSOR_API = "Lapp/nyandex/extension/yandexmusic/fcensor/FcensorApi;"
private const val RETROFIT_CALL = "Lretrofit2/Call;"
private const val RETROFIT_RESPONSE = "Lretrofit2/Response;"
private const val ADAPT_RESPONSE = "nyandexAdaptResponse"
private const val PARSE_RESPONSE = "nyandexParseResponse"
private const val ALBUM_API = "Lcom/yandex/music/shared/network/repositories/retrofit/AlbumApi;"
private const val ALBUM_WITH_TRACKS = "albums/{albumId}/with-tracks"
private const val TRACK_DTO = "Lcom/yandex/music/shared/dto/track/TrackDto;"

private const val CONTEXT = "Landroid/content/Context;"
private const val OBJECT_ARRAY = "[Ljava/lang/Object;"

/** Transports requested from the app's file-info endpoint; only its repository passes this. */
private const val ENCRAW = "encraw"

private const val TITLE_HELPER = "nyandexFcensorTitle"
private const val BADGE_HELPER = "nyandexFcensorBadge"
private const val ORIGINAL_MARKING = "nyandexOriginalMarking"

private val INT_CONSTANTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)

/** The badge value added to the app's track-marking enum; the extension matches this name. */
private const val BADGE_FIELD = "nyandexFcensor"
private const val BADGE_NAME = "Fcensor"

/** The "universal marking" exclamation icon, which the badge takes the place of. */
private const val MARKING_DRAWABLE = "ic_universal_marking_16"
internal const val BADGE_DRAWABLE = "nyandex_fcensor_16"

/**
 * A stop-sign octagon with an exclamation mark, drawn like the app's 16dp marking icons:
 * one black path that the app tints, an outline about 1.5dp wide. The branding patch replaces
 * this drawable with the Nyandex logo.
 */
private val BADGE_VECTOR = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="16dp"
        android:height="16dp"
        android:viewportWidth="16"
        android:viewportHeight="16">
        <path
            android:fillColor="#ff000000"
            android:fillType="evenOdd"
            android:pathData="M5.17,1.16L10.83,1.16L14.84,5.17L14.84,10.83L10.83,14.84L5.17,14.84L1.16,10.83L1.16,5.17Z M5.78,2.64L2.64,5.78L2.64,10.22L5.78,13.36L10.22,13.36L13.36,10.22L13.36,5.78L10.22,2.64Z M7.25,5.35a0.75,0.75 0,0 1,1.5 0v2.9a0.75,0.75 0,0 1,-1.5 0Z M7.15,11a0.85,0.85 0,1 0,1.7 0a0.85,0.85 0,1 0,-1.7 0Z" />
    </vector>
""".trimIndent()

/**
 * Audio and titles from the F_ckCensor list.
 *
 * The player receives its audio through the file-info repository: for every track it calls
 * `resources/v2/file-info` (or the old `get-file-info`) and converts the answer into the
 * download-info model. The patch short-circuits that repository before the request: for a
 * track from the list, a response object with the replacement URL and an empty key is handed
 * to the app's own converter, which marks the stream as "no key". The player then downloads
 * the replacement MP3 as is, without decryption.
 *
 * Titles are replaced in the track model constructor, so the player, the notification and the
 * lists show the original name. The list itself is downloaded and cached by the extension.
 */
val fcensorPatch = patch(
    name = "F_ckCensor",
    description = "Подставляет звук и названия цензурированных/удалённых треков из списка F_ckCensor.",
) {
    compatibleWith(COMPATIBILITY_YANDEX_MUSIC)
    category("Главные")

    dependsOn(nyandexSettingsPatch)

    extendWith("extensions/fcensor.mpe")

    execute {
        // The response DTO is a stable class in some builds and an obfuscated one in others;
        // its type comes from the API signature, and the extension builds it by that name.
        val dtoType = findFileInfoDtoType()
        hookApplication(dtoType)
        val trackType = hookTrackTitle()
        hookTrackDto(trackType)
        hookBadge(trackType)
        hookAlbums()
        hookTabSearch(trackType)
        hookResponses()
        hookFileInfo(dtoType)
    }
}

/**
 * The response type of the new file-info endpoint, its class name differs between builds (a readable `FileInfoDto` in some, an obfuscated name in others).
 *
 * Retrofit keeps it in the generic signature of the API method, which R8 does not rewrite,
 * so the patch does not depend on the DTO class name or package.
 */
private fun findFileInfoDtoType(): String {
    val api = classDefBy(FILE_INFO_API)
    val method = api.methods.singleOrNull { it.returnType == RETROFIT_CALL }
        ?: throw PatchException("FileInfoApi method was not found")
    val signature = method.annotations.firstOrNull { it.type == SIGNATURE }
        ?: throw PatchException("FileInfoApi method has no signature")
    val value = signature.elements.firstOrNull { it.name == "value" }?.value as? ArrayEncodedValue
        ?: throw PatchException("FileInfoApi signature has no value")
    return value.value
        .mapNotNull { (it as? StringEncodedValue)?.value }
        .lastOrNull { it.startsWith("L") && it.endsWith(";") }
        ?: throw PatchException("FileInfoApi response type was not found")
}

/** Start the background list refresh as early as possible, before the first track is built. */
private fun hookApplication(dtoType: String) {
    val application = mutableClassDefBy(APPLICATION)
    val onCreate = application.methods.singleOrNull { method ->
        method.name == "onCreate" && method.parameterTypes.isEmpty() && method.returnType == "V"
    } ?: throw PatchException("YMApplication.onCreate was not found")
    if (onCreate.implementation!!.registerCount - onCreate.parameterRegisterCount() < 2) {
        throw PatchException("YMApplication.onCreate has fewer than 2 free registers")
    }

    val dtoClassName = dtoType.removePrefix("L").removeSuffix(";").replace('/', '.')
    onCreate.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            const-string v1, "$dtoClassName"
            invoke-static {v0, v1}, $FCENSOR_EXTENSION->install($CONTEXT$STRING)V
        """,
    )
    logger.info("Hooked YMApplication.onCreate, response type $dtoType")
}

/**
 * Replace the track title at the end of the track model constructor.
 *
 * The model is the Parcelable whose `toString()` starts with `Track{id='`; its fields
 * `a` (id) and `c` (title) have kept their names across builds, and the lyrics patch relies on
 * the same layout. The replacement runs through a static helper on the model, so the
 * constructor needs no free registers of its own.
 *
 * The same helper unblocks tracks from the list: the app refuses to play a track that the
 * catalog marks as unavailable (the Roskomnadzor dialog), so the file-info hook would never
 * run for it.
 */
private fun hookTrackTitle(): String {
    val track = findTrackModel()
    track.requireField("a", STRING)
    track.requireField("c", STRING)

    val mutableTrack = mutableClassDefBy(track.type)
    val helper = ImmutableMethod(
        track.type,
        TITLE_HELPER,
        listOf(ImmutableMethodParameter(track.type, null, null)),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable()
    helper.addInstructions(
        0,
        """
            iget-object v0, p0, ${track.type}->a:$STRING
            iget-object v1, p0, ${track.type}->c:$STRING
            invoke-static {v0, v1}, $FCENSOR_EXTENSION->title($STRING$STRING)$STRING
            move-result-object v1
            iput-object v1, p0, ${track.type}->c:$STRING
            invoke-static {v0, p0}, $FCENSOR_EXTENSION->unblock($STRING$OBJECT)V
            return-void
        """,
    )
    mutableTrack.methods.add(helper)

    // The primary constructor assigns the id field itself; the default-arguments overload
    // only delegates to it.
    val constructor = mutableTrack.methods.singleOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.size > 5 &&
            method.instructionsList().any { instruction ->
                instruction.opcode == Opcode.IPUT_OBJECT &&
                    instruction.fieldReference()?.let { field ->
                        field.definingClass == track.type && field.name == "a"
                    } == true
            }
    } ?: throw PatchException("Track model constructor was not found")

    val returns = constructor.returnVoidIndexes()
    if (returns.isEmpty()) throw PatchException("Track model constructor has no return")
    // The helper call reads `this` at every return, so the constructor must not reuse its register.
    if (constructor.writesRegister(constructor.thisRegister())) {
        throw PatchException("Track model constructor reuses the this register")
    }

    returns.asReversed().forEach { index ->
        constructor.addInstructions(
            index,
            "invoke-static/range {p0 .. p0}, ${track.type}->$TITLE_HELPER(${track.type})V",
        )
    }
    logger.info("Hooked track title in ${track.type} (${returns.size} return(s))")
    return track.type
}

/**
 * Mark tracks with replacement audio with a stop-sign badge next to the title.
 *
 * The app shows one marking icon per track (explicit, 18+ or the "universal marking"
 * exclamation), chosen by an enum the track model computes. The patch adds a fourth value to
 * that enum with the exclamation's ordinal, so every `when` over it keeps working, and the
 * track returns it for tracks with a replacement. Wherever the app loads the exclamation
 * drawable for a marking, the extension swaps in the badge drawable for that value.
 */
private fun hookBadge(trackType: String) {
    resourceFile("res/drawable/$BADGE_DRAWABLE.xml", copy = false).apply {
        parentFile?.mkdirs()
        writeText(BADGE_VECTOR)
    }

    // The enum of track markings: values "explicit", "age18" and "exclamation".
    val markings = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.superclass != "Ljava/lang/Enum;") return@classDefForEach
        val initializer = classDef.methods.singleOrNull { it.name == "<clinit>" } ?: return@classDefForEach
        val strings = initializer.instructionsList().mapNotNull { it.stringValue() }
        if (strings.containsAll(listOf("explicit", "age18", "exclamation"))) markings += classDef
    }
    val marking = markings.singleOrNull()
        ?: throw PatchException("Track marking enum was not found (${markings.size} candidates)")
    val markingType = marking.type
    val constructor = marking.methods.singleOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.map(Any::toString) == listOf(STRING, "I", STRING)
    } ?: throw PatchException("$markingType constructor was not found")

    // The exclamation's ordinal is the int loaded last before its "exclamation" value string.
    var lastInt: Int? = null
    var exclamationOrdinal: Int? = null
    marking.methods.single { it.name == "<clinit>" }.instructionsList().forEach { instruction ->
        if (instruction is NarrowLiteralInstruction && instruction.opcode in INT_CONSTANTS) {
            lastInt = instruction.narrowLiteral
        }
        if (instruction.stringValue() == "exclamation") exclamationOrdinal = lastInt
    }
    val ordinal = exclamationOrdinal
        ?: throw PatchException("Exclamation ordinal of $markingType was not found")

    val mutableMarking = mutableClassDefBy(markingType)
    mutableMarking.fields.add(
        ImmutableField(
            markingType,
            BADGE_FIELD,
            markingType,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
            null,
            null,
            null,
        ).toMutable(),
    )
    val initializer = mutableMarking.methods.single { it.name == "<clinit>" }
    if (initializer.implementation!!.registerCount < 4) {
        throw PatchException("$markingType initializer has too few registers")
    }
    initializer.returnVoidIndexes().asReversed().forEach { index ->
        initializer.addInstructions(
            index,
            """
                new-instance v0, $markingType
                const-string v1, "$BADGE_NAME"
                const v2, $ordinal
                const-string v3, "fcensor"
                invoke-direct {v0, v1, v2, v3}, $markingType-><init>(${STRING}I$STRING)V
                sput-object v0, $markingType->$BADGE_FIELD:$markingType
            """,
        )
    }

    // The track's marking getter returns the badge for tracks with a replacement.
    val mutableTrack = mutableClassDefBy(trackType)
    val getter = mutableTrack.methods.singleOrNull { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.isEmpty() &&
            method.returnType == markingType
    } ?: throw PatchException("Track marking getter was not found")
    // R8 reuses `this` for the result inside the getter, so the getter is not patched in place:
    // its code moves to a new method, and the getter only calls the helper, which calls it.
    copyMethod(mutableTrack, getter, ORIGINAL_MARKING)
    val helper = ImmutableMethod(
        trackType,
        BADGE_HELPER,
        listOf(ImmutableMethodParameter(trackType, null, null)),
        markingType,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable()
    helper.addInstructions(
        0,
        """
            invoke-virtual {p0}, $trackType->$ORIGINAL_MARKING()$markingType
            move-result-object v0
            iget-object v1, p0, $trackType->a:$STRING
            invoke-static {v1}, $FCENSOR_EXTENSION->showBadge($STRING)Z
            move-result v1
            if-eqz v1, :keep
            sget-object v0, $markingType->$BADGE_FIELD:$markingType
            :keep
            return-object v0
        """,
    )
    mutableTrack.methods.add(helper)
    replaceBody(
        mutableTrack,
        getter,
        locals = 1,
        """
            invoke-static {p0}, $trackType->$BADGE_HELPER($trackType)$markingType
            move-result-object v0
            return-object v0
        """,
    )

    // Renderers: every method that takes a marking and loads the exclamation drawable.
    val markingIcon = resourceId(ResourceType.DRAWABLE, MARKING_DRAWABLE).toInt()
    var renderers = 0
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.implementation == null) return@forEach
            val parameterIndex = method.parameterTypes.indexOfFirst { it.toString() == markingType }
            if (parameterIndex < 0) return@forEach
            val loads = method.instructionsList().withIndex().filter { (_, instruction) ->
                instruction is NarrowLiteralInstruction && instruction.narrowLiteral == markingIcon &&
                    instruction.opcode in INT_CONSTANTS
            }
            if (loads.isEmpty()) return@forEach
            hookRenderer(classDef.type, method, parameterIndex, loads.map { it.index })
            renderers++
        }
    }
    if (renderers == 0) throw PatchException("No marking renderer was found")
    logger.info("Hooked track badge: $markingType, getter ${getter.name}, $renderers renderer(s)")
}

/**
 * Swap the exclamation drawable for the badge drawable in one marking renderer.
 *
 * When the marking parameter is still intact where the drawable is loaded, the load is
 * followed by a check of the marking. A legacy image view method that reuses the parameter
 * register first instead asks the extension to set the badge at its start.
 */
private fun hookRenderer(owner: String, method: Method, parameterIndex: Int, loads: List<Int>) {
    val mutable = mutableMethodOf(owner, method)
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val parameterWidths = method.parameterTypes.map { type ->
        if (type.toString() == "J" || type.toString() == "D") 2 else 1
    }
    // The first parameter register: `this` in an instance method, the first parameter in a static one.
    val firstParameter = mutable.implementation!!.registerCount - method.parameterRegisterCount()
    val markingRegister = firstParameter + (if (isStatic) 0 else 1) + parameterWidths.take(parameterIndex).sum()
    val instructions = mutable.instructionsList()

    fun writtenBefore(index: Int) = instructions.take(index).any { instruction ->
        instruction.opcode.setsRegister() &&
            (instruction as? OneRegisterInstruction)?.registerA == markingRegister
    }

    if (loads.all { !writtenBefore(it) }) {
        val targets = loads.associateWith { (instructions[it] as OneRegisterInstruction).registerA }
        if (markingRegister > 15 || targets.values.any { it > 15 }) {
            throw PatchException("Marking register of $owner.${method.name} is too high")
        }
        // Labels of an inserted snippet only resolve correctly at index 0, so the
        // swap is a plain call: the extension returns the badge or the original drawable.
        loads.sortedDescending().forEach { index ->
            val target = targets.getValue(index)
            mutable.addInstructions(
                index + 1,
                """
                    invoke-static {v$markingRegister, v$target}, $FCENSOR_EXTENSION->markingIcon(${OBJECT}I)I
                    move-result v$target
                """,
            )
        }
        return
    }

    if (isStatic || method.returnType != "V" || firstParameter < 1 || markingRegister > 15 || firstParameter > 15) {
        throw PatchException("Cannot hook marking renderer $owner.${method.name}")
    }
    mutable.addInstructions(
        0,
        """
            invoke-static {p0, p${markingRegister - firstParameter}}, $FCENSOR_EXTENSION->markingView($OBJECT$OBJECT)Z
            move-result v0
            if-eqz v0, :original
            return-void
            :original
            nop
        """,
    )
}

/**
 * Serve albums that only the list has: the list's own albums and the one-track albums of
 * removed tracks, which the app needs because it opens a track inside its album.
 *
 * Every album repository method takes the album id first, requests the album API, converts the
 * `AlbumDto` with one of the app's mappers and wraps the result in the success wrapper. At the
 * start of each, the extension is asked for the DTO; when it has one, the method returns the
 * mapped album without a request. The methods are suspend functions that their continuations
 * re-enter with a null id, which skips the check.
 */
private fun hookAlbums() {
    val api = classDefBy(ALBUM_API)
    val withTracks = api.methods.singleOrNull { method ->
        method.annotations.any { annotation ->
            annotation.elements.any { (it.value as? StringEncodedValue)?.value == ALBUM_WITH_TRACKS }
        }
    } ?: throw PatchException("Album API method $ALBUM_WITH_TRACKS was not found")
    // Call<Response<AlbumDto>>: the DTO class is renamed in some builds, the generic signature is not.
    val signature = withTracks.annotations.firstOrNull { it.type == SIGNATURE }
        ?.elements?.firstOrNull { it.name == "value" }?.value as? ArrayEncodedValue
        ?: throw PatchException("Album API method has no signature")
    val parts = signature.value.mapNotNull { (it as? StringEncodedValue)?.value }
    val callIndex = parts.indexOf("Lretrofit2/Call<")
    val albumDto = parts.getOrNull(callIndex + 2)?.takeIf { it.startsWith("L") && it.endsWith(";") }
        ?: throw PatchException("Album DTO type was not found in $parts")

    val repositories = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (AccessFlags.STATIC.isSet(method.accessFlags) || method.implementation == null) return@forEach
            if (method.parameterTypes.firstOrNull()?.toString() != STRING) return@forEach
            val callsApi = method.instructionsList().any { instruction ->
                instruction.methodReference()?.let { it.definingClass == ALBUM_API && it.returnType == RETROFIT_CALL } == true
            }
            if (callsApi) repositories += classDef to method
        }
    }

    var hooked = 0
    repositories.forEach { (owner, method) ->
        val references = method.instructionsList().mapNotNull { it.methodReference() }
        val mapper = references.filter { reference ->
            reference.parameterTypes.map(Any::toString) == listOf(albumDto) &&
                reference.returnType.startsWith("L")
        }.distinctBy { "${it.definingClass}->${it.name}" }.singleOrNull() ?: return@forEach
        val wrapper = references.filter { reference ->
            reference.name == "<init>" && reference.parameterTypes.map(Any::toString) == listOf(OBJECT)
        }.map { it.definingClass }.distinct().singleOrNull() ?: return@forEach

        val mutable = mutableMethodOf(owner.type, method)
        if (mutable.implementation!!.registerCount - method.parameterRegisterCount() < 2) {
            throw PatchException("Album repository ${owner.type}.${method.name} has no free registers")
        }
        mutable.addInstructions(
            0,
            """
                move-object/from16 v0, p1
                if-eqz v0, :original
                const-class v1, $albumDto
                invoke-static {v0, v1}, $FCENSOR_EXTENSION->albumDto(${STRING}Ljava/lang/Class;)$OBJECT
                move-result-object v0
                if-eqz v0, :original
                check-cast v0, $albumDto
                invoke-static {v0}, ${mapper.definingClass}->${mapper.name}($albumDto)${mapper.returnType}
                move-result-object v0
                if-eqz v0, :original
                new-instance v1, $wrapper
                invoke-direct {v1, v0}, $wrapper-><init>($OBJECT)V
                return-object v1
                :original
                nop
            """,
        )
        hooked++
    }
    if (hooked == 0) throw PatchException("No album repository method was found")
    logger.info("Hooked $hooked album repository method(s), DTO $albumDto")
}

/**
 * Let the extension add the list's releases to API responses, like the desktop addon's
 * response hook: removed tracks and the list's albums on their artists' pages.
 *
 * Retrofit's own call class (`OkHttpCall`, renamed) keeps the call arguments in an `Object[]`;
 * the extension cleans them before the request is built. The app wraps that call in an adapter
 * that turns the raw body into its backend response, in the only `Response -> Response` method
 * of a call class. That method moves to a new name; the original calls it and then passes the
 * adapter (which holds the inner call) and the response to the extension.
 */
private fun hookResponses() {
    // Retrofit's own call: builds the HTTP request from the argument array.
    val calls = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (RETROFIT_CALL in classDef.interfaces &&
            classDef.fields.any { it.type == OBJECT_ARRAY && !AccessFlags.STATIC.isSet(it.accessFlags) }
        ) {
            calls += classDef
        }
    }
    val call = calls.singleOrNull()
        ?: throw PatchException("Retrofit call class was not found (${calls.size} candidates)")
    val argumentFields = call.fields.filter { it.type == OBJECT_ARRAY && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val argumentsField = argumentFields.singleOrNull()
        ?: throw PatchException("Retrofit call class has ${argumentFields.size} Object[] fields instead of one")
    // The request builder reads the arguments and returns the raw HTTP call, kept in a field too.
    val fieldTypes = call.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.map { it.type }.toSet()
    val mutableCall = mutableClassDefBy(call.type)
    val builders = mutableCall.methods.filter { candidate ->
        candidate.parameterTypes.isEmpty() && candidate.returnType in fieldTypes &&
            candidate.returnType != argumentsField.type &&
            !AccessFlags.STATIC.isSet(candidate.accessFlags) &&
            candidate.instructionsList().any { instruction ->
                instruction.opcode == Opcode.IGET_OBJECT &&
                    instruction.fieldReference()?.let { it.name == argumentsField.name && it.type == argumentsField.type } == true
            }
    }
    val builder = builders.singleOrNull()
        ?: throw PatchException("Retrofit request builder was not found (${builders.size} candidates)")
    builder.addInstructions(0, "invoke-static/range {p0 .. p0}, $FCENSOR_API->request($OBJECT)V")

    // Its parser converts the body for calls that the app passes through unchanged.
    val parsers = call.methods.filter { method ->
        method.implementation != null && method.returnType == RETROFIT_RESPONSE &&
            method.parameterTypes.size == 1 && method.parameterTypes[0].toString() != RETROFIT_RESPONSE
    }
    val parser = parsers.singleOrNull()
        ?: throw PatchException("Retrofit response parser was not found (${parsers.size} candidates)")
    if (AccessFlags.STATIC.isSet(parser.accessFlags)) throw PatchException("Retrofit response parser is static")
    val parameterType = parser.parameterTypes[0].toString()
    val mutableParser = mutableCall.methods.single { it.hasSameSignature(parser) }
    copyMethod(mutableCall, mutableParser, PARSE_RESPONSE)
    replaceBody(
        mutableCall,
        mutableParser,
        locals = 2,
        """
            invoke-virtual {p0, p1}, ${call.type}->$PARSE_RESPONSE($parameterType)$RETROFIT_RESPONSE
            move-result-object v0
            invoke-static {p0, v0}, $FCENSOR_API->response($OBJECT$OBJECT)V
            return-object v0
        """,
    )

    // The backend adapter wraps that call and turns the raw body into the backend response.
    val adapters = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (RETROFIT_CALL !in classDef.interfaces) return@classDefForEach
        classDef.methods.filter { method ->
            method.implementation != null && method.returnType == RETROFIT_RESPONSE &&
                method.parameterTypes.map(Any::toString) == listOf(RETROFIT_RESPONSE)
        }.forEach { adapters += classDef to it }
    }
    val (adapter, adapt) = adapters.singleOrNull()
        ?: throw PatchException("Backend response adapter was not found (${adapters.size} candidates)")
    if (AccessFlags.STATIC.isSet(adapt.accessFlags)) throw PatchException("Backend response adapter method is static")
    val mutableAdapter = mutableClassDefBy(adapter.type)
    val original = mutableAdapter.methods.single { it.hasSameSignature(adapt) }
    copyMethod(mutableAdapter, original, ADAPT_RESPONSE)
    replaceBody(
        mutableAdapter,
        original,
        locals = 2,
        """
            invoke-virtual {p0, p1}, ${adapter.type}->$ADAPT_RESPONSE($RETROFIT_RESPONSE)$RETROFIT_RESPONSE
            move-result-object v0
            invoke-static {p0, v0}, $FCENSOR_API->response($OBJECT$OBJECT)V
            return-object v0
        """,
    )
    logger.info("Hooked Retrofit request builder ${call.type}.${builder.name}, adapter ${adapter.type}.${adapt.name}")
}

/**
 * Merge the list's metadata into the API track before the app maps it to its model.
 *
 * A track removed from the catalog comes from the API with an error and no title, artists or
 * album, and the app shows "track not found" for it. The mapper is the static method taking
 * the API's `TrackDto` and returning the track model; the extension returns the DTO itself or
 * a copy with the list's data, so only the argument register changes.
 */
private fun hookTrackDto(trackType: String) {
    val mappers = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.implementation != null &&
                method.returnType == trackType &&
                method.parameterTypes.map(Any::toString) == listOf(TRACK_DTO)
            ) {
                mappers += classDef to method
            }
        }
    }
    val (owner, method) = mappers.singleOrNull()
        ?: throw PatchException("$TRACK_DTO mapper was not found (${mappers.size} candidates)")

    val mutable = mutableMethodOf(owner.type, method)
    if (mutable.implementation!!.registerCount < 2) {
        throw PatchException("$TRACK_DTO mapper has no free register")
    }
    mutable.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $FCENSOR_EXTENSION->trackDto($OBJECT)$OBJECT
            move-result-object v0
            check-cast v0, $TRACK_DTO
            move-object/from16 p0, v0
        """,
    )
    logger.info("Hooked $TRACK_DTO mapper ${owner.type}.${method.name}")
}

/**
 * Short-circuit the file-info repository for tracks with a replacement.
 *
 * The repository is the only method that mentions both the `encraw` transport and the
 * file-info API type. Its result is one of the app's result wrappers; the success wrapper is
 * the class with an `(Object)` constructor used in that method. The app's own
 * `FileInfoDto -> download info` converter is kept, so quality, codec and the key marker stay
 * exactly as the player expects them.
 */
private fun hookFileInfo(dtoType: String) {
    val candidates = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.implementation == null) return@forEach
            val instructions = method.instructionsList()
            if (instructions.none { it.stringValue() == ENCRAW }) return@forEach
            val hasFileInfoApi = instructions.any { instruction ->
                instruction.typeReference() == FILE_INFO_API
            }
            if (hasFileInfoApi) candidates += classDef to method
        }
    }
    val (owner, method) = candidates.singleOrNull()
        ?: throw PatchException("File-info repository method was not found (${candidates.size} candidates)")

    if (AccessFlags.STATIC.isSet(method.accessFlags) || method.parameterTypes.isEmpty()) {
        throw PatchException("File-info repository method has an unexpected signature")
    }

    val converterCandidates = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { candidate ->
            if (!AccessFlags.STATIC.isSet(candidate.accessFlags)) return@forEach
            if (candidate.parameterTypes.map(Any::toString) != listOf(dtoType, "Z")) return@forEach
            converterCandidates += classDef to candidate
        }
    }
    val (converterOwner, converter) = converterCandidates.singleOrNull()
        ?: throw PatchException("$dtoType converter was not found (${converterCandidates.size} candidates)")
    val downloadInfoType = converter.returnType
    if (!downloadInfoType.startsWith("L")) {
        throw PatchException("Unexpected download-info type $downloadInfoType")
    }

    // The success wrapper of the repository result: `new Wrapper(downloadInfo)`.
    val wrapperType = method.instructionsList()
        .mapNotNull { it.methodReference() }
        .filter { reference ->
            reference.name == "<init>" &&
                reference.parameterTypes.map(Any::toString) == listOf(OBJECT)
        }
        .map { it.definingClass }
        .distinct()
        .singleOrNull()
        ?: throw PatchException("File-info result wrapper was not found")

    // The repository takes a one-field track id wrapper.
    val trackIdType = method.parameterTypes.first().toString()
    val trackIdField = classDefBy(trackIdType).fields.singleOrNull { field ->
        !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == STRING
    } ?: throw PatchException("Track id field of $trackIdType was not found")

    val mutable = mutableMethodOf(owner.type, method)
    val locals = mutable.implementation!!.registerCount - method.parameterRegisterCount()
    if (locals < 3) {
        throw PatchException("File-info repository method has only $locals free registers")
    }

    // The repository is a suspend function: its continuation re-enters it with null arguments
    // (and the continuation last) and restores the real ones from its own fields. Only the
    // first call carries the track id, so a null wrapper means "resume" and goes straight to
    // the original code.
    mutable.addInstructions(
        0,
        """
            move-object/from16 v0, p1
            if-eqz v0, :original
            iget-object v0, v0, $trackIdType->${trackIdField.name}:$STRING
            invoke-static {v0}, $FCENSOR_EXTENSION->fileInfo($STRING)$OBJECT
            move-result-object v0
            if-eqz v0, :original
            check-cast v0, $dtoType
            const/4 v1, 0x1
            invoke-static {v0, v1}, ${converterOwner.type}->${converter.name}(${dtoType}Z)$downloadInfoType
            move-result-object v1
            if-eqz v1, :original
            new-instance v2, $wrapperType
            invoke-direct {v2, v1}, $wrapperType-><init>($OBJECT)V
            return-object v2
            :original
            nop
        """,
    )
    logger.info("Hooked file-info repository ${owner.type}.${method.name}, wrapper $wrapperType")
}
