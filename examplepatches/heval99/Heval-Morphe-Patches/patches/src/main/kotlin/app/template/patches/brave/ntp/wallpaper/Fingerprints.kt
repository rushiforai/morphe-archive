package app.template.patches.brave.ntp.wallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val BACKGROUND_IMAGE =
    "Lorg/chromium/chrome/browser/ntp_background_images/model/BackgroundImage;"
internal const val BITMAP_FACTORY = "Landroid/graphics/BitmapFactory;"
internal const val DECODE_RESOURCE_PARAMETERS = "Landroid/content/res/Resources;ILandroid/graphics/BitmapFactory\$Options;"
internal const val NTP_WALLPAPER_EXTENSION = "Lapp/template/extension/brave/ntp/NtpWallpaper;"

/** Asset the user's image is stored under (an asset, so the resource table is not rebuilt). */
internal const val NTP_WALLPAPER_ASSET = "heval_ntp_wallpaper"

/**
 * Brave's bundled background catalog (qfi.a() in 1.101.67): the static no-argument BackgroundImage getter
 * whose class builds the catalog in <clinit> (writes a drawable id into BackgroundImage's int field). The
 * NTP callbacks use it when native hands them no image. createWallpaper also returns a BackgroundImage but
 * takes three Strings.
 */
internal object NtpCatalogImageFingerprint : Fingerprint(
    isStatic = true,
    returnType = BACKGROUND_IMAGE,
    parameters = emptyList(),
    custom = { _, classDef ->
        classDef.methods.any { method ->
            method.name == "<clinit>" && method.implementation?.instructions?.any { insn ->
                val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
                insn.opcode == Opcode.IPUT && field?.definingClass == BACKGROUND_IMAGE && field.type == "I"
            } == true
        }
    },
)

/**
 * The NTP background loader task (bh7.b() in 1.101.67, tag cr_NTP): a catalog BackgroundImage (no file path)
 * is decoded with BitmapFactory.decodeResource(Resources, its drawable id, Options), then cropped for the screen.
 */
internal object NtpBackgroundLoaderFingerprint : Fingerprint(
    strings = listOf("getCalculatedBitmap: "),
    filters = listOf(
        methodCall(
            definingClass = BITMAP_FACTORY,
            name = "decodeResource",
            parameters = listOf("Landroid/content/res/Resources;", "I", "Landroid/graphics/BitmapFactory\$Options;"),
            returnType = "Landroid/graphics/Bitmap;",
        ),
    ),
)
