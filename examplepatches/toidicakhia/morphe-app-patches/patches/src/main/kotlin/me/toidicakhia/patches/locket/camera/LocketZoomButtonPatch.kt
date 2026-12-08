package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.HERMES_BUNDLE_PATH
import me.toidicakhia.patches.locket.HERMES_FUNCTION_HEADER_SIZE
import me.toidicakhia.patches.locket.HERMES_HEADER_SIZE
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.hermesStringId
import me.toidicakhia.patches.locket.replaceHermesFunctionBodyWithAppendedCopyAtHeader
import me.toidicakhia.patches.locket.requireHermes96
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.HermesBytecodeBuilder
import me.toidicakhia.patches.util.Label
import me.toidicakhia.patches.util.hexToByteArray
import me.toidicakhia.patches.util.readUInt32
import me.toidicakhia.patches.util.uniqueOffset

private const val CAMERA_ZOOM_BUTTON_FUNCTION_ID = 53099
private const val CAMERA_ZOOM_BUTTON_SIZE = 765
private const val CAMERA_ZOOM_BUTTON_PREFIX_SIZE = 0xFB

private const val CAMERA_ZOOM_PRESS_FUNCTION_ID = 53102
private const val CAMERA_ZOOM_PRESS_SIZE = 109

/**
 * Unused stock `getNextZoomValue` function, rebuilt as the picker anchor bridge.
 * It is also its own `measureInWindow` callback, so the picker follows the
 * zoom button on every preview layout instead of relying on fixed screen offsets.
 */
private const val CAMERA_ZOOM_ANCHOR_FUNCTION_ID = 53103
private const val CAMERA_ZOOM_ANCHOR_SIZE = 27

private const val ZOOM_OPTION_COUNT = 5
private const val ZOOM_OPTION_SIZE = 34
private const val ZOOM_OPTION_GAP = 6
private const val ZOOM_BUTTON_GAP = 4
private const val ZOOM_ROW_WIDTH =
    ZOOM_OPTION_COUNT * ZOOM_OPTION_SIZE + (ZOOM_OPTION_COUNT - 1) * ZOOM_OPTION_GAP
private const val ZOOM_ROW_LEFT_OFFSET = ZOOM_ROW_WIDTH + ZOOM_BUTTON_GAP

/** Matches the picker's 300 ms exit animation with a little scheduling slack. */
private const val ZOOM_CLOSE_DELAY_MS = 360

private const val OP_LESS = 0x12
private const val OP_LOAD_CONST_TRUE = 0x78.toByte()
private const val OP_JUMP = 0x8E

/** Home's camera overlay render condition (`minZoom < neutralZoom`). */
private val HOME_ZOOM_CONDITION = "12323b3a".hexToByteArray()

/**
 * HomeCamera's overlay props carry `minZoom`, `neutralZoom`, `zoom` and
 * `backFacing`, but not `maxZoom`. Pass the `useZoom()` result through the
 * `backFacing` slot (unused by the patched button) so the picker can clamp
 * picks to the device's maximum zoom.
 */
private const val HOME_ZOOM_PROPS_REGISTER = 79
private const val CAMERA_ZOOM_BUTTON_MAX_ZOOM_CACHE = 61

private val CAMERA_ZOOM_BUTTON_MARKER = "983706092e0d0109".hexToByteArray()

private val ZOOM_OPTIONS = doubleArrayOf(0.5, 1.0, 2.0, 3.0, 5.0)

private class ZoomButtonStrings(
    val text: Int,
    val view: Int,
    val jsx: Int,
    val useState: Int,
    val default: Int,
    val bind: Int,
    val onPress: Int,
    val children: Int,
    val style: Int,
    val position: Int,
    val absolute: Int,
    val top: Int,
    val left: Int,
    val current: Int,
    val ref: Int,
    val collapsable: Int,
    val useRef: Int,
    val measureInWindow: Int,
    val number: Int,
    val flexDirection: Int,
    val row: Int,
    val columnGap: Int,
    val width: Int,
    val height: Int,
    val fullSize: Int,
    val modal: Int,
    val visible: Int,
    val transparent: Int,
    val animationType: Int,
    val onRequestClose: Int,
    val fade: Int,
    val entering: Int,
    val exiting: Int,
    val fadeInRight: Int,
    val fadeOutRight: Int,
    val setTimeout: Int,
    val textStyle: Int,
    val times: Int,
    val cameraButton: Int,
    val maxZoom: Int
)

private fun ByteArray.functionHeaderOffset(functionId: Int): Int =
    HERMES_HEADER_SIZE + functionId * HERMES_FUNCTION_HEADER_SIZE

/**
 * Replaces Locket's press handler with one that applies the picked camera zoom
 * and then closes the picker after its exit animation. The picked level is
 * clamped to the device's minimum zoom so the 0.5x entry is harmless on
 * cameras without an ultra-wide lens.
 */
private fun buildZoomPressBody(
    setId: Int,
    mathId: Int,
    maxId: Int,
    minId: Int,
    strings: ZoomButtonStrings
): ByteArray = HermesBytecodeBuilder().apply {
    val maxZoomInvalid = Label()
    val selected = Label()

    getEnvironment(0, 0)
    loadFromEnvironment(5, 0, 3) // picked zoom
    getGlobalObject(6)
    tryGetById(7, 6, 2, mathId)

    // Clamp to maxZoom when the device reports a usable range. Some cameras
    // expose maxZoom <= 1 even though the native controller accepts larger
    // ratios, so keep the pick in that case instead of clamping everything
    // to 1x. Devices with a real maxZoom below 5x are clamped safely.
    getById(8, 7, 3, minId)
    loadFromEnvironment(9, 0, 4) // maxZoom
    loadConstUndefined(10)
    call3(11, 8, 10, 5, 9) // min(picked, maxZoom)
    loadConstUInt8(12, 1)
    greaterThan(13, 9, 12) // maxZoom > 1
    jmpFalse(maxZoomInvalid, 13)
    mov(14, 11)
    jmp(selected)
    mark(maxZoomInvalid)
    mov(14, 5)
    mark(selected)

    getById(8, 7, 4, maxId)
    loadFromEnvironment(9, 0, 2) // minZoom
    loadConstUndefined(10)
    call3(15, 8, 10, 9, 14)

    loadFromEnvironment(12, 0, 0) // zoom
    getById(13, 12, 1, setId)
    call2(14, 13, 12, 15)

    // Start the row's exit animation, then hide the modal when it finishes.
    loadFromEnvironment(1, 0, 5) // setClosing
    loadConstTrue(2)
    loadConstUndefined(3)
    call2(4, 1, 3, 2)
    getGlobalObject(5)
    getById(6, 5, 18, strings.setTimeout)
    loadFromEnvironment(7, 0, 1) // setOpen
    getById(8, 7, 17, strings.bind)
    loadConstUndefined(9)
    loadConstFalse(10)
    call3(11, 8, 7, 9, 10) // setOpen.bind(undefined, false)
    loadConstInt(12, ZOOM_CLOSE_DELAY_MS)
    call3(13, 6, 5, 11, 12) // setTimeout(..., ZOOM_CLOSE_DELAY_MS)

    loadConstUndefined(0)
    ret(0)
}.build()

/**
 * Adds a label like `2×` to a zoom button.
 */
private fun HermesBytecodeBuilder.emitZoomLabel(
    valueRegister: Int,
    destRegister: Int,
    rotate: Boolean,
    rotationRegister: Int,
    strings: ZoomButtonStrings,
    formatDisplayRegister: Int,
    stylesRegister: Int,
    textRegister: Int,
    jsxRegister: Int,
    undefinedRegister: Int
) {
    call2(54, formatDisplayRegister, undefinedRegister, valueRegister)
    loadConstStringLongIndex(55, strings.times)
    add(54, 54, 55)

    getById(56, stylesRegister, 40, strings.textStyle)
    if (rotate) {
        newArray(57, 2)
        putOwnByIndex(57, 56, 0)
        putOwnByIndex(57, rotationRegister, 1)
        newObject(58)
        putNewOwnById(58, 57, strings.style)
    } else {
        newObject(58)
        putNewOwnById(58, 56, strings.style)
    }
    putNewOwnById(58, 54, strings.children)
    call3(destRegister, jsxRegister, undefinedRegister, textRegister, 58)
}

private fun HermesBytecodeBuilder.emitZoomOption(
    value: Double,
    index: Int,
    strings: ZoomButtonStrings,
    optionsRegister: Int,
    undefinedRegister: Int,
    jsxRegister: Int,
    buttonRegister: Int,
    textRegister: Int,
    stylesRegister: Int,
    formatDisplayRegister: Int,
    maxZoomRegister: Int
) {
    if (value % 1.0 == 0.0) {
        loadConstInt(54, value.toInt())
    } else {
        loadConstDouble(54, value)
    }

    // Each option gets its own closure environment with the target zoom in
    // slot 3. The press handler reads it as a plain number. Environment and
    // closure stay out of the scratch registers used by emitZoomLabel.
    createEnvironment(44)
    loadFromEnvironment(45, 12, 0) // zoom
    storeToEnvironment(44, 0, 45)
    storeToEnvironment(44, 1, 13) // setOpen
    loadFromEnvironment(45, 12, 2) // minZoom
    storeToEnvironment(44, 2, 45)
    storeToEnvironment(44, 3, 54) // picked zoom
    storeToEnvironment(44, 4, maxZoomRegister)
    loadFromEnvironment(45, 12, 5) // setClosing
    storeToEnvironment(44, 5, 45)
    createClosure(48, 44, CAMERA_ZOOM_PRESS_FUNCTION_ID)

    emitZoomLabel(
        valueRegister = 54,
        destRegister = 60,
        rotate = false,
        rotationRegister = 0,
        strings = strings,
        formatDisplayRegister = formatDisplayRegister,
        stylesRegister = stylesRegister,
        textRegister = textRegister,
        jsxRegister = jsxRegister,
        undefinedRegister = undefinedRegister
    )

    newObject(50)
    putNewOwnById(50, 48, strings.onPress)
    putNewOwnById(50, 60, strings.children)
    call3(61, jsxRegister, undefinedRegister, buttonRegister, 50)
    putOwnByIndex(optionsRegister, 61, index)
}

/**
 * Doubles as the zoom button's `onPress`, its `measureInWindow` callback and
 * the picker's close handler. A numeric first argument identifies the callback
 * (`x`), while a press event is an object or undefined. The close-mode closure
 * sets slot 5 so the same body can dismiss the picker from `onRequestClose`.
 */
private fun buildZoomAnchorBridge(strings: ZoomButtonStrings): ByteArray =
    HermesBytecodeBuilder().apply {
        val press = Label()
        val close = Label()
        val done = Label()

        getEnvironment(0, 0)
        loadFromEnvironment(1, 0, 5) // close-mode closure
        jmpTrueLong(close, 1)
        loadFromEnvironment(1, 0, 3) // open
        jmpTrueLong(close, 1)

        loadParam(1, 1)
        typeOf(2, 1)
        loadConstString(3, strings.number)
        strictEq(4, 2, 3)
        jmpFalse(press, 4)

        // Callback: x=param1, y=param2. Store [top, left] relative to the modal.
        loadParam(5, 1)
        loadConstInt(6, ZOOM_ROW_LEFT_OFFSET)
        sub(7, 5, 6)
        loadParam(9, 2)
        newArray(8, 2)
        putOwnByIndex(8, 9, 0)
        putOwnByIndex(8, 7, 1)
        loadFromEnvironment(9, 0, 1) // anchor ref
        putById(9, 8, 0, strings.current)
        loadFromEnvironment(10, 0, 6) // setClosing
        loadConstFalse(11)
        loadConstUndefined(12)
        call2(13, 10, 12, 11)
        loadFromEnvironment(14, 0, 2) // setOpen
        loadConstTrue(15)
        call2(16, 14, 12, 15)
        jmp(done)

        // Press: measure the button, then re-enter this closure as the callback.
        mark(press)
        loadFromEnvironment(17, 0, 0) // button ref
        getById(18, 17, 1, strings.current)
        jmpFalse(done, 18)
        getById(19, 18, 2, strings.measureInWindow)
        jmpFalse(done, 19)
        loadFromEnvironment(20, 0, 4) // self
        call2(21, 19, 18, 20)
        jmp(done)

        // Close: let the row play its exit animation, then hide the modal.
        mark(close)
        loadFromEnvironment(1, 0, 6) // setClosing
        loadConstTrue(2)
        loadConstUndefined(3)
        call2(4, 1, 3, 2)
        getGlobalObject(5)
        getById(6, 5, 4, strings.setTimeout)
        loadFromEnvironment(7, 0, 2) // setOpen
        getById(8, 7, 3, strings.bind)
        loadConstUndefined(9)
        loadConstFalse(10)
        call3(11, 8, 7, 9, 10) // setOpen.bind(undefined, false)
        loadConstInt(12, ZOOM_CLOSE_DELAY_MS)
        call3(13, 6, 5, 11, 12) // setTimeout(..., ZOOM_CLOSE_DELAY_MS)

        mark(done)
        loadConstUndefined(0)
        ret(0)
    }.build()

private fun buildZoomButtonBody(
    prefix: ByteArray,
    strings: ZoomButtonStrings,
    cameraButtonRegister: Int,
    formatDisplayRegister: Int,
    stylesRegister: Int
): ByteArray = HermesBytecodeBuilder().apply {
    // The stock prefix overwrites r0 (the component's closure environment)
    // with the old press-handler closure at 0xD2. Move that closure to r11
    // so our option closures can still read zoom/minZoom from r0.
    if (prefix[0xD0].toInt() and 0xFF != 0x8E ||
        prefix[0xD2].toInt() and 0xFF != 0x64 ||
        prefix[0xEA].toInt() and 0xFF != 0x08
    ) {
        throw PatchException("Unexpected Locket zoom button prefix.")
    }
    // The cache-hit jump at 0xD0 skips the closure setup and lands on the
    // rotation hook, so the environment save must move to 0xEA.
    prefix[0xD1] = 0x1A // Jmp target: 0xEA instead of 0xED
    prefix[0xD3] = 0x0B // CreateClosure destination: r11
    prefix[0xE9] = 0x0B // PutByVal value: r11
    // Save the component environment in r12; r0 is reused by the rotation
    // hook at 0xED and no longer holds the environment afterwards.
    prefix[0xEA] = 0x08 // Mov
    prefix[0xEB] = 0x0C // destination: r12
    prefix[0xEC] = 0x00 // source: r0
    append(prefix)

    val showMenu = Label()
    val menuDone = Label()
    val noRow = Label()
    val showWrapper = Label()

    loadConstUndefined(21)
    getEnvironment(33, 0)
    // The stock prefix loaded the `backFacing` prop into r10. Home passes its
    // useZoom() result there so this component can read the camera's maxZoom.
    getById(62, 10, CAMERA_ZOOM_BUTTON_MAX_ZOOM_CACHE, strings.maxZoom)
    loadFromEnvironment(22, 33, 3) // react-native
    loadFromEnvironment(23, 33, 9) // jsx runtime
    loadFromEnvironment(cameraButtonRegister, 33, 8) // CameraOverlayButton module
    getById(25, cameraButtonRegister, 21, strings.cameraButton)
    loadFromEnvironment(stylesRegister, 33, 14) // styles
    loadFromEnvironment(formatDisplayRegister, 33, 13) // formatDisplay

    getById(28, 22, 31, strings.text)
    loadFromEnvironment(52, 33, 5)
    getById(50, 52, 37, strings.default)
    getById(29, 50, 32, strings.view)
    getById(30, 23, 33, strings.jsx)
    getById(38, 22, 41, strings.modal)

    // const [open, setOpen] = useState(false)
    loadFromEnvironment(34, 33, 2) // react
    getById(35, 34, 30, strings.useState)
    loadConstFalse(36)
    call2(37, 35, 21, 36)
    loadConstZero(36)
    getByVal(31, 37, 36)
    loadConstUInt8(36, 1)
    getByVal(32, 37, 36)
    mov(13, 32) // keep setOpen safe across JS calls

    // const [closing, setClosing] = useState(false)
    getById(35, 34, 30, strings.useState)
    loadConstFalse(36)
    call2(39, 35, 21, 36)
    loadConstZero(36)
    getByVal(40, 39, 36)
    loadConstUInt8(36, 1)
    getByVal(39, 39, 36)
    storeToEnvironment(12, 4, 40) // closing
    storeToEnvironment(12, 5, 39) // setClosing

    // The button ref gives the picker its real anchor; the anchor ref carries
    // the measured [top, left] into the modal without another state update.
    getById(35, 34, 41, strings.useRef)
    call2(15, 35, 21, 21)
    call2(16, 35, 21, 21)
    createEnvironment(17)
    storeToEnvironment(17, 0, 15) // button ref
    storeToEnvironment(17, 1, 16) // anchor ref
    storeToEnvironment(17, 2, 32) // setOpen
    storeToEnvironment(17, 3, 31) // open
    createClosure(14, 17, CAMERA_ZOOM_ANCHOR_FUNCTION_ID)
    storeToEnvironment(17, 4, 14) // self, used as the measure callback
    loadConstFalse(54)
    storeToEnvironment(17, 5, 54) // open/close mode
    loadFromEnvironment(45, 12, 5) // setClosing
    storeToEnvironment(17, 6, 45)

    // A second closure of the same body, flagged to always close. The modal
    // uses it for the Android back button.
    createEnvironment(18)
    storeToEnvironment(18, 0, 15)
    storeToEnvironment(18, 1, 16)
    storeToEnvironment(18, 2, 32)
    storeToEnvironment(18, 3, 31)
    createClosure(19, 18, CAMERA_ZOOM_ANCHOR_FUNCTION_ID)
    storeToEnvironment(18, 4, 19)
    loadConstTrue(54)
    storeToEnvironment(18, 5, 54) // always close
    loadFromEnvironment(45, 12, 5) // setClosing
    storeToEnvironment(18, 6, 45)

    emitZoomLabel(
        valueRegister = 6,
        destRegister = 41,
        rotate = true,
        rotationRegister = 7,
        strings = strings,
        formatDisplayRegister = formatDisplayRegister,
        stylesRegister = stylesRegister,
        textRegister = 28,
        jsxRegister = 30,
        undefinedRegister = 21
    )

    newObject(50)
    putNewOwnById(50, 14, strings.onPress)
    putNewOwnById(50, 41, strings.children)
    call3(42, 30, 21, 25, 50)

    // Only build the picker while it is open.
    not(50, 31)
    jmpTrueLong(menuDone, 50)

    // While closing, keep the modal mounted for the row's exit animation but
    // stop rendering the row itself.
    loadFromEnvironment(50, 12, 4) // closing
    jmpTrueLong(noRow, 50)

    newArray(43, ZOOM_OPTIONS.size)
    ZOOM_OPTIONS.forEachIndexed { index, value ->
        emitZoomOption(
            value = value,
            index = index,
            strings = strings,
            optionsRegister = 43,
            undefinedRegister = 21,
            jsxRegister = 30,
            buttonRegister = 25,
            textRegister = 28,
            stylesRegister = stylesRegister,
            formatDisplayRegister = formatDisplayRegister,
            maxZoomRegister = 62
        )
    }

    // Reanimated's Animated.View drives the opening animation, so the row
    // slides out of the button instead of appearing in one frame.
    loadFromEnvironment(58, 33, 4) // react-native-reanimated
    getById(59, 58, 63, strings.default)
    getById(60, 59, 64, strings.view)
    getById(61, 58, 65, strings.fadeInRight)
    getById(62, 58, 66, strings.fadeOutRight)

    // Horizontal row anchored to the measured zoom button. Using left/top
    // instead of screen-edge offsets keeps it on the same line on tall phones,
    // notches and split-screen layouts.
    newObject(44)
    loadConstString(54, strings.absolute)
    putNewOwnById(44, 54, strings.position)
    getById(55, 16, 42, strings.current)
    loadConstZero(54)
    getByVal(56, 55, 54)
    putNewOwnById(44, 56, strings.top)
    loadConstUInt8(54, 1)
    getByVal(57, 55, 54)
    putNewOwnById(44, 57, strings.left)
    loadConstString(54, strings.row)
    putNewOwnById(44, 54, strings.flexDirection)
    loadConstInt(54, ZOOM_OPTION_GAP)
    putNewOwnById(44, 54, strings.columnGap)

    newObject(50)
    putNewOwnById(50, 44, strings.style)
    putNewOwnById(50, 61, strings.entering)
    putNewOwnById(50, 62, strings.exiting)
    putNewOwnById(50, 43, strings.children)
    call3(45, 30, 21, 60, 50) // picker row Animated.View

    mov(40, 45) // row stays as the wrapper's child while opening
    jmp(showWrapper)

    // Reanimated keeps the unmounted row alive here to play FadeOutRight.
    mark(noRow)
    loadConstUndefined(40)

    // Full-screen wrapper so the row's absolute offset is screen-relative.
    mark(showWrapper)
    newObject(50)
    loadConstString(54, strings.fullSize)
    putNewOwnById(50, 54, strings.width)
    putNewOwnById(50, 54, strings.height)
    newObject(51)
    putNewOwnById(51, 50, strings.style)
    putNewOwnById(51, 40, strings.children)
    call3(50, 30, 21, 29, 51) // wrapper View

    // Modal keeps the row outside the 34x34 camera overlay and touchable.
    newObject(51)
    putNewOwnById(51, 31, strings.visible)
    loadConstTrue(52)
    putNewOwnById(51, 52, strings.transparent)
    loadConstString(52, strings.fade)
    putNewOwnById(51, 52, strings.animationType)
    putNewOwnById(51, 19, strings.onRequestClose)
    putNewOwnById(51, 50, strings.children)
    call3(46, 30, 21, 38, 51) // Modal

    newArray(47, 2)
    putOwnByIndex(47, 42, 0)
    putOwnByIndex(47, 46, 1)
    mov(53, 47)
    jmpLong(showMenu)

    mark(menuDone)
    mov(53, 42)

    mark(showMenu)
    newObject(48)
    loadConstInt(54, ZOOM_OPTION_SIZE)
    putNewOwnById(48, 54, strings.width)
    putNewOwnById(48, 54, strings.height)

    newObject(49)
    putNewOwnById(49, 48, strings.style)
    putNewOwnById(49, 15, strings.ref)
    loadConstFalse(54)
    putNewOwnById(49, 54, strings.collapsable)
    putNewOwnById(49, 53, strings.children)
    call3(50, 30, 21, 29, 49)
    ret(50)
}.build()

/**
 * Shows Locket's built-in camera zoom overlay on every device. Tapping the
 * button opens a picker with 0.5x, 1x, 2x, 3x and 5x options; pinch-to-zoom is
 * unchanged. The 0.5x entry clamps to the camera's minimum zoom on devices
 * without an ultra-wide lens.
 *
 * Resource patches run their finalize blocks in reverse name order. The
 * "Camera..." name makes this block run after the patches that replace Home
 * ("Locket..." and "Microphone...") so it edits their final Home body.
 */
internal val locketZoomButtonPatch = resourcePatch(
    name = "Camera zoom picker",
    description = "Shows Locket's camera zoom button on every device. Tapping it opens a " +
        "picker for 0.5x, 1x, 2x, 3x and 5x; pinch-to-zoom still works continuously.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketCameraZoomClampPatch)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        var bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        // Home only renders the overlay when the camera exposes an ultra-wide
        // zoom. Include devices where minZoom == neutralZoom too.
        val conditionOffset = bytecode.uniqueOffset(
            HOME_ZOOM_CONDITION,
            "Home's zoom-button condition"
        )
        if (bytecode[conditionOffset] != OP_LESS.toByte()) {
            throw PatchException("Unexpected Home zoom-button condition opcode.")
        }
        // The stock condition only shows the button when the camera has an
        // ultra-wide lens (minZoom < neutralZoom). Show it unconditionally:
        // replace the 4-byte comparison with `true` and jump over the operands.
        bytecode[conditionOffset] = OP_LOAD_CONST_TRUE
        bytecode[conditionOffset + 2] = OP_JUMP.toByte()
        bytecode[conditionOffset + 3] = 2

        // Home builds `overlayZoomButtonProps` with minZoom, neutralZoom, zoom
        // and backFacing. The patched button replaces the stock one, so the
        // backFacing value can carry Home's useZoom() result instead; the
        // component reads maxZoom from it to keep zoom picks in range.
        val backFacingId = bytecode.hermesStringId("backFacing")
        val propsPattern = byteArrayOf(
            0x40,
            0x37,
            0x38,
            backFacingId.toByte(),
            (backFacingId ushr 8).toByte()
        )
        val propsOffset = bytecode.uniqueOffset(
            propsPattern,
            "Home camera zoom overlay props"
        )
        bytecode[propsOffset + 2] = HOME_ZOOM_PROPS_REGISTER.toByte()

        val strings = ZoomButtonStrings(
            text = bytecode.hermesStringId("Text"),
            view = bytecode.hermesStringId("View"),
            jsx = bytecode.hermesStringId("jsx"),
            useState = bytecode.hermesStringId("useState"),
            default = bytecode.hermesStringId("default"),
            bind = bytecode.hermesStringId("bind"),
            onPress = bytecode.hermesStringId("onPress"),
            children = bytecode.hermesStringId("children"),
            style = bytecode.hermesStringId("style"),
            position = bytecode.hermesStringId("position"),
            absolute = bytecode.hermesStringId("absolute"),
            top = bytecode.hermesStringId("top"),
            left = bytecode.hermesStringId("left"),
            current = bytecode.hermesStringId("current"),
            ref = bytecode.hermesStringId("ref"),
            collapsable = bytecode.hermesStringId("collapsable"),
            useRef = bytecode.hermesStringId("useRef"),
            measureInWindow = bytecode.hermesStringId("measureInWindow"),
            number = bytecode.hermesStringId("number"),
            flexDirection = bytecode.hermesStringId("flexDirection"),
            row = bytecode.hermesStringId("row"),
            columnGap = bytecode.hermesStringId("columnGap"),
            width = bytecode.hermesStringId("width"),
            height = bytecode.hermesStringId("height"),
            fullSize = bytecode.hermesStringId("100%"),
            modal = bytecode.hermesStringId("Modal"),
            visible = bytecode.hermesStringId("visible"),
            transparent = bytecode.hermesStringId("transparent"),
            animationType = bytecode.hermesStringId("animationType"),
            onRequestClose = bytecode.hermesStringId("onRequestClose"),
            fade = bytecode.hermesStringId("fade"),
            entering = bytecode.hermesStringId("entering"),
            exiting = bytecode.hermesStringId("exiting"),
            fadeInRight = bytecode.hermesStringId("FadeInRight"),
            fadeOutRight = bytecode.hermesStringId("FadeOutRight"),
            setTimeout = bytecode.hermesStringId("setTimeout"),
            textStyle = bytecode.hermesStringId("text"),
            times = bytecode.hermesStringId("×"),
            cameraButton = bytecode.hermesStringId("CameraOverlayButton"),
            maxZoom = bytecode.hermesStringId("maxZoom")
        )

        // `getNextZoomValue` is unused by the patched button; rebuild it as the
        // press/measure bridge used by the picker.
        val anchorHeader = bytecode.functionHeaderOffset(CAMERA_ZOOM_ANCHOR_FUNCTION_ID)
        val anchorOffset = bytecode.readUInt32(anchorHeader) and 0x01FFFFFF
        val anchorSize = bytecode.readUInt32(anchorHeader + 4) and 0x7FFF
        val anchorBody = bytecode.copyOfRange(anchorOffset, anchorOffset + anchorSize)
        if (anchorSize != CAMERA_ZOOM_ANCHOR_SIZE ||
            !anchorBody.copyOfRange(0, 3).contentEquals(byteArrayOf(0x6C, 0x00, 0x01))
        ) {
            throw PatchException("Unexpected Locket zoom anchor helper.")
        }
        bytecode = bytecode.replaceHermesFunctionBodyWithAppendedCopyAtHeader(
            headerOffset = anchorHeader,
            functionOffset = anchorOffset,
            functionSize = anchorSize,
            replacement = buildZoomAnchorBridge(strings),
            highestReadCacheIndex = 4,
            label = "CameraOverlayZoomButton anchor bridge",
            frameSize = 32,
            environmentSize = 7
        )

        // Replace the press handler first; the component's closure table still
        // points at this function ID.
        val pressHeader = bytecode.functionHeaderOffset(CAMERA_ZOOM_PRESS_FUNCTION_ID)
        val pressOffset = bytecode.readUInt32(pressHeader) and 0x01FFFFFF
        val pressSize = bytecode.readUInt32(pressHeader + 4) and 0x7FFF
        val pressBody = bytecode.copyOfRange(pressOffset, pressOffset + pressSize)
        if (pressSize != CAMERA_ZOOM_PRESS_SIZE ||
            !pressBody.copyOfRange(0, 4).contentEquals(byteArrayOf(0x29, 0x00, 0x00, 0x2E))
        ) {
            throw PatchException("Unexpected Locket zoom press handler.")
        }
        bytecode = bytecode.replaceHermesFunctionBodyWithAppendedCopyAtHeader(
            headerOffset = pressHeader,
            functionOffset = pressOffset,
            functionSize = pressSize,
            replacement = buildZoomPressBody(
                setId = bytecode.hermesStringId("set"),
                mathId = bytecode.hermesStringId("Math"),
                maxId = bytecode.hermesStringId("max"),
                minId = bytecode.hermesStringId("min"),
                strings = strings
            ),
            highestReadCacheIndex = 18,
            label = "CameraOverlayZoomButton press handler",
            frameSize = 32,
            environmentSize = 6
        )

        val buttonHeader = bytecode.functionHeaderOffset(CAMERA_ZOOM_BUTTON_FUNCTION_ID)
        val buttonOffset = bytecode.readUInt32(buttonHeader) and 0x01FFFFFF
        val buttonSize = bytecode.readUInt32(buttonHeader + 4) and 0x7FFF
        val original = bytecode.copyOfRange(buttonOffset, buttonOffset + buttonSize)
        if (buttonSize != CAMERA_ZOOM_BUTTON_SIZE ||
            !original.copyOfRange(0, 2).contentEquals(byteArrayOf(0x32, 0x00)) ||
            !original.containsBytes(CAMERA_ZOOM_BUTTON_MARKER)
        ) {
            throw PatchException("Unexpected Locket camera zoom button component.")
        }

        val prefix = original.copyOfRange(0, CAMERA_ZOOM_BUTTON_PREFIX_SIZE)
        bytecode = bytecode.replaceHermesFunctionBodyWithAppendedCopyAtHeader(
            headerOffset = buttonHeader,
            functionOffset = buttonOffset,
            functionSize = buttonSize,
            replacement = buildZoomButtonBody(
                prefix = prefix,
                strings = strings,
                cameraButtonRegister = 24,
                formatDisplayRegister = 27,
                stylesRegister = 26
            ),
            // The picker animations add property caches 63..66.
            highestReadCacheIndex = 66,
            label = "CameraOverlayZoomButton",
            frameSize = 64,
            environmentSize = 7
        )

        bundle.writeBytes(bytecode)
    }
}

private fun ByteArray.containsBytes(needle: ByteArray): Boolean {
    if (needle.isEmpty() || needle.size > size) return false
    for (index in 0..size - needle.size) {
        if (copyOfRange(index, index + needle.size).contentEquals(needle)) return true
    }
    return false
}
