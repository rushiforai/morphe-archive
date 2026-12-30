package app.ra1nify.f4t.keyboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.inputStreamFromBundledResource
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SOUNDS_RESOURCE_DIR = "keyboard_sounds"
private const val SOUNDS_ASSET_DIR = "assets/keyboard_sounds"

// Every unique file referenced by the style table in the extension's KeyboardSounds engine.
private val SOUND_FILES = listOf(
    "calm_keyboard.ogg",
    "calm_keyboard_back.ogg",
    "calm_keyboard_function.ogg",
    "fun_keyboard.ogg",
    "fun_keyboard_back.ogg",
    "fun_keyboard_function.ogg",
    "pink_keyboard.ogg",
    "pink_keyboard_back.ogg",
    "retro_keyboard.ogg",
    "retro_keyboard_back.ogg",
    "retro_keyboard_function.ogg",
    "space_keyboard.ogg",
    "space_keyboard_back.ogg",
    "water_drop_sound.mp3",
)

/** Bundles sound assets and wires the touch entry. */
internal fun injectKeyboardSounds(): String {
        // ---- bundle the sound styles into the host assets ----
        for (fileName in SOUND_FILES) {
            val bytes = inputStreamFromBundledResource(SOUNDS_RESOURCE_DIR, fileName)?.use { it.readBytes() }
                ?: throw PatchException(
                    "bundled sound resource \"$SOUNDS_RESOURCE_DIR/$fileName\" is missing from the patch bundle"
                )
            if (bytes.isEmpty()) {
                throw PatchException("bundled sound resource \"$fileName\" is empty")
            }
            val destination = resourceFile("$SOUNDS_ASSET_DIR/$fileName", false)
            destination.parentFile?.mkdirs()
            destination.writeBytes(bytes)
            if (!destination.isFile || destination.length() != bytes.size.toLong()) {
                throw PatchException(
                    "failed to stage sound asset \"$SOUNDS_ASSET_DIR/$fileName\" " +
                        "(staged ${destination.length()} of ${bytes.size} bytes)"
                )
            }
        }
        println("[keyboard] staged ${SOUND_FILES.size} sound asset(s) into $SOUNDS_ASSET_DIR/")

        // ---- touch entry: bg method owner declares the body view's onTouchEvent ----
        var bodyClassType: String? = null
        var bgCount = 0
        // Newer hosts renamed the pressed key (bgKeyPressedBlur -> bgKeyPressed); try the
        // pairs in order and stop at the first pair with candidates.
        for (pressedKey in listOf("bgKeyPressedBlur", "bgKeyPressed")) {
            var pairCount = 0
            var pairType: String? = null
            classDefForEach { classDef ->
                classDef.methods.forEach { method ->
                    if (AccessFlags.STATIC.isSet(method.accessFlags) &&
                        method.parameterTypes.size == 2 &&
                        method.parameterTypes[1] == "Z" &&
                        method.returnType == "Landroid/graphics/drawable/Drawable;" &&
                        method.usesString("bgKeyNormalBlur") &&
                        method.usesString(pressedKey)
                    ) {
                        pairCount += 1
                        pairType = classDef.type
                    }
                }
            }
            if (pairCount > 0) {
                bgCount = pairCount
                bodyClassType = pairType
                break
            }
        }
        if (bgCount != 1 || bodyClassType == null) {
            throw PatchException(
                "found $bgCount key background method(s) (static (_,boolean)->Drawable using " +
                    "bgKeyNormalBlur + bgKeyPressedBlur/bgKeyPressed), expected exactly 1"
            )
        }

        val bodyClass = mutableClassDefBy(bodyClassType)
        val touchMethods = bodyClass.methods.filterIsInstance<MutableMethod>().filter { method ->
            method.name == "onTouchEvent" &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes == listOf("Landroid/view/MotionEvent;") &&
                method.returnType == "Z"
        }
        if (touchMethods.size != 1) {
            throw PatchException(
                "found ${touchMethods.size} onTouchEvent(MotionEvent) method(s) declared in " +
                    "$bodyClassType, expected exactly 1"
            )
        }
        touchMethods.single().addInstructions(
            0,
            "invoke-static {p0, p1}, " +
                "Lapp/ra1nify/f4t/extension/keyboard/KeyboardTouch;->" +
                "onKeyboardTouch(Landroid/view/View;Landroid/view/MotionEvent;)V",
        )
        println("[keyboard] touch entry injected into $bodyClassType->onTouchEvent()")
        return bodyClassType
}

private fun Method.usesString(value: String): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is StringReference && reference.string == value
    } == true
