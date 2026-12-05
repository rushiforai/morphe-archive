package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import java.security.MessageDigest
import me.toidicakhia.patches.locket.HERMES_BUNDLE_PATH
import me.toidicakhia.patches.locket.hermesStringId
import me.toidicakhia.patches.locket.replaceHermesFunctionBodyWithAppendedCopy
import me.toidicakhia.patches.locket.replaceHermesString
import me.toidicakhia.patches.locket.requireHermes96
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.HermesBytecodeBuilder
import me.toidicakhia.patches.util.Label

/**
 * `boom-gate-outline` in the untouched 1.247.3 bundle. It is only stored as
 * an unused icon name and owns its own storage range, so it can be rewritten
 * without changing any visible icon or touching a neighbouring string.
 */
private const val MODULE_NAME_SOURCE = "boom-gate-outline"
private const val MODULE_NAME = "LocketMic"

/**
 * Module 2099 of the untouched 1.247.3 bundle is the camera UI components
 * module; it exports `IonIconButton`. Module 2100 is the vector-icons barrel.
 */
private const val ICON_BUTTON_MODULE_ID = 2099

/** `Home` in the untouched Locket 1.247.3 bundle. */
private const val HOME_OFFSET = 9_758_565
private const val HOME_SIZE = 7_313

/**
 * SHA-256 of the original 7,313-byte `Home` body. The render tree has to match
 * this exact body; fail loudly instead of adding a button to a different screen.
 */
private const val HOME_SHA256 =
    "03b5942f6e0d217b8f89726c4a24e66069ac2d8cc93b13d7989e02273c5436c8"

/**
 * The same body after "Default to back camera" rewrites the initial facing
 * lookup. Patch order is not guaranteed when only a subset is selected, so
 * accept either version of the untouched render tree.
 */
private const val HOME_SHA256_AFTER_BACK_CAMERA =
    "61eb8e2b9345b6650f02bb24cd6665a278e198b0a283b35d490358bb6aae8319"

/**
 * Adds a React mic toggle to the camera screen's top-right corner while the
 * camera is in video/record mode, level with the flash button. The button state
 * is kept in React and mirrored to the native Locket Extra preference, so no
 * Activity-level overlay is involved.
 */
internal val locketMicrophoneViewCodePatch = resourcePatch(
    description = "Adds the React microphone button to Locket's camera controls."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        var bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        bytecode.replaceHermesString(
            oldValue = MODULE_NAME_SOURCE,
            newValue = MODULE_NAME,
            label = "the unused camera module-name icon string"
        )

        val original = bytecode.copyOfRange(HOME_OFFSET, HOME_OFFSET + HOME_SIZE)
        val originalSha256 = MessageDigest.getInstance("SHA-256")
            .digest(original)
            .joinToString("") { "%02x".format(it) }
        if (originalSha256 != HOME_SHA256 &&
            originalSha256 != HOME_SHA256_AFTER_BACK_CAMERA
        ) {
            throw PatchException(
                "Home does not match Locket 1.247.3 (sha256=$originalSha256)."
            )
        }

        val jsxId = bytecode.hermesStringId("jsx")
        val propsId = bytecode.hermesStringId("props")
        val testId = bytecode.hermesStringId("testID")
        val childrenId = bytecode.hermesStringId("children")
        val useStateId = bytecode.hermesStringId("useState")
        val videoId = bytecode.hermesStringId("VIDEO")
        val nativeModuleProxyId = bytecode.hermesStringId("nativeModuleProxy")
        val moduleNameId = bytecode.hermesStringId(MODULE_NAME)
        val enabledId = bytecode.hermesStringId("enabled")
        val setEnabledId = bytecode.hermesStringId("setEnabled")
        val bindId = bytecode.hermesStringId("bind")
        val requireId = bytecode.hermesStringId("__r")
        val cloneElementId = bytecode.hermesStringId("cloneElement")
        val iconButtonId = bytecode.hermesStringId("IonIconButton")
        val defaultId = bytecode.hermesStringId("default")
        val viewId = bytecode.hermesStringId("View")
        val iconNameId = bytecode.hermesStringId("iconName")
        val sizeId = bytecode.hermesStringId("size")
        val onPressId = bytecode.hermesStringId("onPress")
        val accessibilityLabelId = bytecode.hermesStringId("accessibilityLabel")
        val accessibleId = bytecode.hermesStringId("accessible")
        val styleId = bytecode.hermesStringId("style")
        val positionId = bytecode.hermesStringId("position")
        val absoluteId = bytecode.hermesStringId("absolute")
        val topId = bytecode.hermesStringId("top")
        val rightId = bytecode.hermesStringId("right")
        val widthId = bytecode.hermesStringId("width")
        val heightId = bytecode.hermesStringId("height")
        val borderRadiusId = bytecode.hermesStringId("borderRadius")
        val backgroundColorId = bytecode.hermesStringId("backgroundColor")
        val alignItemsId = bytecode.hermesStringId("alignItems")
        val justifyContentId = bytecode.hermesStringId("justifyContent")
        val micId = bytecode.hermesStringId("mic")
        val micOffId = bytecode.hermesStringId("mic-off")
        val microphoneId = bytecode.hermesStringId("microphone")
        val microphoneOffId = bytecode.hermesStringId("microphone-off")
        val centerId = bytecode.hermesStringId("center")
        val scrimId = bytecode.hermesStringId("rgba(0, 0, 0, 0.2)")

        val bodyWithoutReturn = original.copyOfRange(0, original.size - 2)
        val offLabel = Label()
        val iconReady = Label()
        val videoLabel = Label()

        val button = HermesBytecodeBuilder().apply {
            getEnvironment(100)
            loadFromEnvironment(101, 100, 7) // react-native
            loadFromEnvironment(102, 100, 4) // react

            // const [enabled, setEnabled] = useState(
            //     global.nativeModuleProxy.LocketMic.enabled
            // )
            getGlobalObject(95)
            getById(95, 95, 174, nativeModuleProxyId)
            getById(96, 95, 175, moduleNameId)
            getById(90, 96, 176, enabledId)
            getById(93, 102, 25, useStateId)
            loadConstUndefined(99)
            call2(92, 93, 99, 90)
            loadConstZero(117)
            getByVal(90, 92, 117)
            loadConstInt(117, 1)
            getByVal(91, 92, 117)

            // Only show the button while the camera is in video/record mode.
            // The original body keeps the camera type string in r65; compare
            // it directly because calls clobber the frame's highest registers.
            loadConstString(121, videoId)
            strictEq(122, 65, 121)
            jmpTrueLong(videoLabel, 122)
            ret(0)
            mark(videoLabel)

            // const onPress = setEnabled.bind(undefined, !enabled)
            getById(105, 91, 178, bindId)
            loadConstUndefined(99)
            not(107, 90)
            call3(88, 105, 91, 99, 107)

            // Persist the state for the next recording. Writing it during
            // render keeps the native method's boolean argument intact.
            getById(98, 96, 177, setEnabledId)
            mov(107, 90)
            call2(117, 98, 99, 107)

            // enabled ? 'mic' : 'mic-off'
            jmpFalse(offLabel, 90)
            loadConstString(104, micId)
            loadConstString(118, microphoneId)
            jmp(iconReady)
            mark(offLabel)
            loadConstString(104, micOffId)
            loadConstString(118, microphoneOffId)
            mark(iconReady)

            getById(103, 101, 165, defaultId)
            getById(103, 103, 166, viewId)

            // 34x34 scrim at the flash button's vertical position.
            newObject(114)
            loadConstString(117, absoluteId)
            putNewOwnById(114, 117, positionId)
            loadConstInt(117, 147)
            putNewOwnById(114, 117, topId)
            loadConstInt(117, 24)
            putNewOwnById(114, 117, rightId)
            loadConstInt(117, 34)
            putNewOwnById(114, 117, widthId)
            putNewOwnById(114, 117, heightId)
            loadConstInt(117, 17)
            putNewOwnById(114, 117, borderRadiusId)
            loadConstString(117, scrimId)
            putNewOwnById(114, 117, backgroundColorId)
            loadConstString(117, centerId)
            putNewOwnById(114, 117, alignItemsId)
            putNewOwnById(114, 117, justifyContentId)

            // const IonIconButton = global.__r(2099).IonIconButton
            getGlobalObject(110)
            getById(111, 110, 171, requireId)
            loadConstInt(112, ICON_BUTTON_MODULE_ID)
            loadConstUndefined(99)
            call2(110, 111, 99, 112)
            getById(112, 110, 172, iconButtonId)

            newObject(115)
            mov(117, 104)
            putNewOwnById(115, 117, iconNameId)
            loadConstInt(117, 16)
            putNewOwnById(115, 117, sizeId)
            mov(117, 88)
            putNewOwnById(115, 117, onPressId)

            loadFromEnvironment(107, 100, 78)
            getById(107, 107, 167, jsxId)
            loadConstUndefined(108)
            call3(109, 107, 108, 112, 115)

            newObject(106)
            putNewOwnById(106, 114, styleId)
            putNewOwnById(106, 109, childrenId)
            putNewOwnById(106, 118, accessibilityLabelId)
            loadConstTrue(105)
            putNewOwnById(106, 105, accessibleId)
            loadConstString(117, moduleNameId)
            putNewOwnById(106, 117, testId)
            call3(109, 107, 108, 103, 106)

            getById(111, 102, 168, cloneElementId)
            getById(112, 0, 169, propsId)
            getById(113, 112, 170, childrenId)

            newArray(115, 2)
            putOwnByIndex(115, 113, 0)
            putOwnByIndex(115, 109, 1)
            newObject(116)
            putNewOwnById(116, 115, childrenId)

            loadConstUndefined(99)
            call3(0, 111, 99, 0, 116)
            ret(0)
        }.build()

        val replacement = bodyWithoutReturn + button
        bytecode = bytecode.replaceHermesFunctionBodyWithAppendedCopy(
            pattern = original,
            replacement = replacement,
            highestReadCacheIndex = 179,
            label = "Home"
        )

        bundle.writeBytes(bytecode)
    }
}
