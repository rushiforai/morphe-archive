// Based on dh6k/morphe-patches (GPL-3.0), https://github.com/dh6k/morphe-patches:
// patches/src/main/kotlin/app/morphe/patches/brave/CustomNtpWallpaperPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: the image is an asset and the decode of the bundled image
// is redirected to it.

package app.template.patches.brave.ntp.wallpaper

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE_EXPERIMENTAL
import app.template.patches.shared.addInstructionsChecked
import app.morphe.patcher.util.findFreeRegister
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File

/** Larger images are refused: Brave decodes the wallpaper into memory on every cold start. */
internal const val MAX_WALLPAPER_BYTES = 20L * 1024 * 1024

private val wallpaperFileOption = filePathOption(
    key = "wallpaperFile",
    default = "",
    title = "Wallpaper image",
    description = "PNG, JPG or WebP image to show behind the new tab page.",
    required = true,
    allowedExtensions = listOf("png", "jpg", "jpeg", "webp"),
) { !it.isNullOrBlank() }

/** PNG, JPEG or WebP, by content: Android's decoder ignores the file name. */
private fun ByteArray.isSupportedImage(): Boolean {
    fun at(offset: Int, vararg bytes: Int) =
        size >= offset + bytes.size && bytes.indices.all { this[offset + it] == bytes[it].toByte() }
    return at(0, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A) ||
        at(0, 0xFF, 0xD8, 0xFF) ||
        (at(0, 0x52, 0x49, 0x46, 0x46) && at(8, 0x57, 0x45, 0x42, 0x50))
}

internal fun readWallpaperImage(path: String?): ByteArray {
    val trimmed = path?.trim().orEmpty()
    if (trimmed.isEmpty()) throw PatchException("Custom new tab wallpaper: no image file was chosen")
    val file = File(trimmed)
    if (!file.isFile) throw PatchException("Custom new tab wallpaper: image file not found: $file")
    if (!file.canRead()) throw PatchException("Custom new tab wallpaper: image file is not readable: $file")
    if (file.length() > MAX_WALLPAPER_BYTES) {
        throw PatchException("Custom new tab wallpaper: $file is larger than 20 MB")
    }
    val bytes = runCatching { file.readBytes() }
        .getOrElse { throw PatchException("Custom new tab wallpaper: cannot read $file: ${it.message}") }
    if (!bytes.isSupportedImage()) throw PatchException("Custom new tab wallpaper: $file is not a PNG, JPG or WebP image")
    return bytes
}

// Stores the image as an asset. Assets are copied raw, so Brave's resource table is not decoded and rebuilt.
private val newTabWallpaperAssetPatch = resourcePatch(
    description = "Stores the chosen new tab wallpaper image in the app.",
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    execute {
        val bytes = readWallpaperImage(wallpaperFileOption.value)
        val path = "assets/$NTP_WALLPAPER_ASSET"
        if (listApkEntries("assets/").any { it == path }) throw PatchException("$path already exists in the APK")
        get(path, false).apply { parentFile?.mkdirs() }.writeBytes(bytes)
    }
}

/**
 * Brave's NTP asks native for its background image (Brave's own photos or a sponsored image) through a chain of
 * org.chromium.base.Callback.onResult(Object) callbacks. When native has none, the callbacks take an image from
 * the bundled catalog instead: a BackgroundImage holding a drawable id, which the loader task decodes with
 * BitmapFactory.decodeResource. Whether the image is shown at all is still decided by the NTP layout from
 * Brave's own "Show background images" setting, so that setting keeps working.
 * 0. (dependency) The image goes in as an asset, so the resource table stays untouched.
 * 1. Every catalog callback treats native's answer as empty, so the catalog image is always used.
 * 2. The catalog image loses its photographer credit (its credit line would name the bundled photo).
 * 3. The loader decodes the asset instead of the bundled drawable (falling back to the drawable if the asset
 *    cannot be read), downsampled to about the screen size.
 */
@Suppress("unused")
val customNewTabWallpaperPatch = bytecodePatch(
    name = "Custom new tab wallpaper",
    description = "Shows an image you choose as the new tab page background. Choose an image first and keep Brave's \"Show Background Images\" setting on.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)
    dependsOn(newTabWallpaperAssetPatch)
    extendWith("extensions/brave.mpe")

    wallpaperFileOption()

    execute {
        val catalog = NtpCatalogImageFingerprint.method
        val catalogClass = NtpCatalogImageFingerprint.originalClassDef.type
        fun MethodReference.isCatalogGetter() =
            definingClass == catalogClass && name == catalog.name && parameterTypes.isEmpty() &&
                returnType == BACKGROUND_IMAGE

        // ── 1. Native's image is ignored: p1 (the image) is cleared on entry, the stock null branch ─────────────
        //       then takes the catalog image (kjc.onResult and tfi.onResult in 1.101.67).
        val callbacks = mutableListOf<String>()
        classDefForEach { classDef ->
            val targets = classDef.methods.filter { method ->
                method.name == "onResult" && method.returnType == "V" &&
                    method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
                    method.implementation?.instructions?.any { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.isCatalogGetter() == true
                    } == true
            }
            if (targets.isEmpty()) return@classDefForEach
            mutableClassDefBy(classDef).methods.filter { m -> targets.any { it.name == m.name && it.parameterTypes == m.parameterTypes } }
                .forEach { callback ->
                    // Clearing p1 is only safe where the stock code already handles a null image: require an early
                    // null test on p1 (the last register of this one-argument instance method).
                    val p1 = callback.implementation!!.registerCount - 1
                    val nullTest = callback.implementation!!.instructions.take(8).any { insn ->
                        (insn.opcode == Opcode.IF_EQZ || insn.opcode == Opcode.IF_NEZ) &&
                            (insn as OneRegisterInstruction).registerA == p1
                    }
                    if (!nullTest) throw PatchException("${classDef.type}->onResult does not null-check the image first")
                    callback.requireNoBranchTargetAt(0, "image callback entry")
                    callback.addInstructionsChecked(0, "const/4 p1, 0x0")
                    callbacks += classDef.type
                }
        }
        if (callbacks.isEmpty()) throw PatchException("no NTP image callback falls back to the catalog image")

        // ── 2. No photographer credit on the catalog image: null its single credit-object field before returning.
        val creditField = classDefBy(BACKGROUND_IMAGE).fields.filter { field ->
            field.accessFlags and 0x8 == 0 && field.type.startsWith("L") && field.type != "Ljava/lang/String;"
        }.singleOrNull() ?: throw PatchException("BackgroundImage has no single credit field")
        // ART rejects a write to a final field from another class.
        if (creditField.accessFlags and 0x10 != 0) throw PatchException("BackgroundImage credit field is final")
        val creditRef = "$BACKGROUND_IMAGE->${creditField.name}:${creditField.type}"
        val returns = catalog.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
        if (returns.isEmpty()) throw PatchException("catalog getter has no return-object")
        for (index in returns.sortedDescending()) {
            val image = (catalog.implementation!!.instructions.elementAt(index) as OneRegisterInstruction).registerA
            val scratch = catalog.findFreeRegister(index, image)
            catalog.requireNoBranchTargetAt(index, "catalog return")
            catalog.addInstructionsChecked(
                index,
                """
                    const/4 v$scratch, 0x0
                    iput-object v$scratch, v$image, $creditRef
                """,
            )
        }

        // ── 3. The loader decodes the user's image: decodeResource -> NtpWallpaper.decodeResource, same registers.
        val loader = NtpBackgroundLoaderFingerprint.method
        val decodeCalls = loader.implementation!!.instructions.withIndex().filter { (_, insn) ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            insn.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) && ref?.definingClass == BITMAP_FACTORY &&
                ref.name == "decodeResource" && ref.parameterTypes.joinToString("") == DECODE_RESOURCE_PARAMETERS
        }
        if (decodeCalls.isEmpty()) throw PatchException("NTP loader no longer calls BitmapFactory.decodeResource")
        val target = "$NTP_WALLPAPER_EXTENSION->decodeResource($DECODE_RESOURCE_PARAMETERS)Landroid/graphics/Bitmap;"
        for ((index, insn) in decodeCalls) {
            val call = when (insn) {
                is FiveRegisterInstruction ->
                    "invoke-static {v${insn.registerC}, v${insn.registerD}, v${insn.registerE}}, $target"
                is RegisterRangeInstruction ->
                    "invoke-static/range {v${insn.startRegister} .. v${insn.startRegister + insn.registerCount - 1}}, $target"
                else -> throw PatchException("unexpected decodeResource call format ${insn.opcode}")
            }
            loader.replaceInstruction(index, call)
            val written = (loader.implementation!!.instructions.elementAt(index) as ReferenceInstruction).reference as MethodReference
            if (written.definingClass != NTP_WALLPAPER_EXTENSION) throw PatchException("loader hook was not written at $index")
        }
    }
}
