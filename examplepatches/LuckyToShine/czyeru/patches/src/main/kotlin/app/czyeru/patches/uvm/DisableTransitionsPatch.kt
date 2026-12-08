package app.czyeru.patches.uvm

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.czyeru.patches.shared.Constants.COMPATIBILITY_UVM
import java.util.logging.Logger

/** The compiled JavaScript of the app. */
private const val BUNDLE = "assets/index.android.bundle"

/**
 * Turns off the screen transitions of Conexión Lince UVM 1.0.63.
 *
 * `SceneView` of react-navigation's native stack reads `options.animation` into a register and, on Android,
 * passes it on as the `stackAnimation` of the screen. The read `GetById r5, r31, 22, 'animation'` (6 bytes) is
 * replaced by `LoadConstString r5, 'none'` (4 bytes) and a `Jmp` to the next instruction (2 bytes), so every
 * screen gets `stackAnimation: 'none'`. Nothing else reads that register before it is written again.
 * Nothing moves, and the patch stops instead of guessing when the code is not the expected one.
 */
internal object UvmTransitionsPatcher {
    private const val SCENE_VIEW_FUNCTION = 24527
    private const val SCENE_VIEW_SIZE = 2816

    private const val READ_AT = 0x84            // GetById r5, r31, 22, 'animation'
    private const val COPY_AT = 0x214           // Mov r62, r5
    private const val PUT_AT = 0x75F            // PutNewOwnById r4, r62, 'stackAnimation'

    private const val GET_BY_ID = 55
    private const val MOV = 8
    private const val LOAD_CONST_STRING = 115
    private const val PUT_NEW_OWN_BY_ID = 64
    private const val JMP = 142

    private const val ANIMATION_REGISTER = 5
    private const val OPTIONS_REGISTER = 31
    private const val CACHE_INDEX = 22
    private const val COPY_REGISTER = 62
    private const val PROPS_REGISTER = 4

    /** The bytes of [bundle] are edited in place. */
    fun apply(bundle: ByteArray) {
        val before = bundle.copyOf()
        val bytecode = HermesBundle(bundle)
        ensure(bytecode.sourceHash == UvmBundlePatcher.SOURCE_HASH) {
            "This is not the bundle of Conexión Lince UVM 1.0.63 (source ${bytecode.sourceHash})"
        }

        val firstId = HashMap<String, Int>()
        for (i in 0 until bytecode.stringCount) firstId.putIfAbsent(bytecode.string(i), i)
        fun id(text: String) = firstId[text] ?: throw BundleException("The string '$text' is not in the bundle")
        val animation = id("animation")
        val none = id("none")
        val stackAnimation = id("stackAnimation")

        val (start, size) = bytecode.function(SCENE_VIEW_FUNCTION)
        ensure(size == SCENE_VIEW_SIZE) { "The screen function has changed" }

        val read = start + READ_AT
        ensure(bytecode.readU8(read) == GET_BY_ID && bytecode.readU8(read + 1) == ANIMATION_REGISTER &&
            bytecode.readU8(read + 2) == OPTIONS_REGISTER && bytecode.readU8(read + 3) == CACHE_INDEX &&
            bytecode.readU16(read + 4) == animation) { "The read of the animation option is not where expected" }
        val copy = start + COPY_AT
        ensure(bytecode.readU8(copy) == MOV && bytecode.readU8(copy + 1) == COPY_REGISTER &&
            bytecode.readU8(copy + 2) == ANIMATION_REGISTER) { "The animation option is not passed on as expected" }
        val put = start + PUT_AT
        ensure(bytecode.readU8(put) == PUT_NEW_OWN_BY_ID && bytecode.readU8(put + 1) == PROPS_REGISTER &&
            bytecode.readU8(put + 2) == COPY_REGISTER && bytecode.readU16(put + 3) == stackAnimation) {
            "The stack animation is not set where expected"
        }

        bundle[read] = LOAD_CONST_STRING.toByte()
        bundle[read + 1] = ANIMATION_REGISTER.toByte()
        bytecode.putU16(read + 2, none)
        bundle[read + 4] = JMP.toByte()
        bundle[read + 5] = 2 // Relative to the jump itself: the next instruction.
        bytecode.refreshFooter()

        for (i in bundle.indices) {
            val planned = i in read until read + 6 || i >= bundle.size - HermesBundle.FOOTER_SIZE
            ensure(bundle[i] == before[i] || planned) { "Byte $i changed without being planned" }
        }
        // Every function must still decode to whole instructions.
        HermesBundle(bundle).forEachInstruction { _, _, _ -> }
    }
}

@Suppress("unused")
val disableTransitionsPatch = resourcePatch(
    name = "Disable screen transitions",
    description = "Opens every screen at once, without the sliding or fading animation between screens.",
    default = true
) {
    compatibleWith(COMPATIBILITY_UVM)

    execute {
        val bundle = get(BUNDLE, true)
        if (!bundle.isFile) throw PatchException("$BUNDLE was not found")
        val bytes = bundle.readBytes()
        try {
            UvmTransitionsPatcher.apply(bytes)
        } catch (e: BundleException) {
            throw PatchException("${e.message}. This patch only supports Conexión Lince UVM 1.0.63.")
        }
        bundle.writeBytes(bytes)

        Logger.getLogger("UvmTransitions").info("Screen transitions disabled")
    }
}
