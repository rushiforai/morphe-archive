package dev.filmcraft.patches.neofilm.export

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object CentralGalleryExportFingerprint : Fingerprint(
    isStatic = true,
    parameters = galleryBitmapParameters,
    filters = listOf(
        string("gallery_staging"),
        literal(95),
        methodCall(
            definingClass = "Landroid/graphics/Bitmap;",
            name = "compress",
            returnType = "Z"
        ),
        string("_display_name"),
        string("Pictures/NeoFilm")
    )
)

internal object ModularGalleryExportFingerprint : Fingerprint(
    isStatic = true,
    parameters = galleryBitmapParameters,
    strings = listOf(".jpg", "image/jpeg"),
    filters = listOf(
        literal(95),
        methodCall(
            parameters = listOf(
                "Landroid/graphics/Bitmap;",
                "I",
                "Ljava/io/BufferedOutputStream;",
                "Lcom/zerodev/neofilm/data/film/ExifMetadata;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "I"
            ),
            returnType = "J",
            location = MatchAfterWithin(5)
        )
    )
)

private val galleryBitmapParameters = listOf(
    "Landroid/content/Context;",
    "Landroid/graphics/Bitmap;",
    "Ljava/lang/String;",
    "J",
    "Lcom/zerodev/neofilm/data/film/ExifMetadata;"
)

internal object SaveDngToMediaStoreFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/camera/CameraManagerImpl\$saveDngToMediaStore\$2;",
    name = "invokeSuspend",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("NeoFilm_"),
        string(".dng"),
        string("_display_name"),
        methodCall(
            definingClass = "Landroid/content/ContentValues;",
            name = "put",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "V",
            location = MatchAfterWithin(4)
        ),
        string("image/x-adobe-dng"),
        string("Pictures/NeoFilm")
    )
)

internal object TakePhotoDirectExportFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/camera/CameraManagerImpl;",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("NeoFilm_"),
        string("_display_name"),
        methodCall(
            definingClass = "Landroid/content/ContentValues;",
            name = "put",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "V",
            location = MatchAfterWithin(4)
        ),
        string("Pictures/NeoFilm")
    )
)

internal object CollageExportFingerprint : Fingerprint(
    isStatic = false,
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("NeoFilm_Collage_"),
        string("_display_name"),
        methodCall(
            definingClass = "Landroid/content/ContentValues;",
            name = "put",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "V",
            location = MatchAfterWithin(4)
        ),
        string("Pictures/NeoFilm")
    )
)

internal object FilmToneEngineApplyFilterFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/film/FilmToneEngine;",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Landroid/graphics/Bitmap;",
        "[F",
        "Lcom/zerodev/neofilm/data/film/CustomRecipe;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Long;",
        "Lcom/zerodev/neofilm/data/film/ExifMetadata;",
        "Landroid/graphics/Bitmap;",
        "I",
        "L"
    )
)

internal object SetSelectedFilmIdFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/data/settings/SettingsRepositoryImpl;",
    name = "setSelectedFilmId",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "L")
)
