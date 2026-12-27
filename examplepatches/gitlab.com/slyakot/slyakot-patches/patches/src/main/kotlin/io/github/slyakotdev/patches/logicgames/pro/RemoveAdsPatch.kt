package io.github.slyakotdev.patches.logicgames.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import io.github.slyakotdev.patches.logicgames.shared.Constants.COMPATIBILITY_LOGICGAMES_FAMILY
import java.io.ByteArrayOutputStream

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Blocks all ads in the LogicGames family of apps (LogicGames, " +
        "LogicGames2-5, Parks: Seasons, Town and Country): disables the Google Mobile " +
        "Ads SDK and the in-app promotional banner by neutralising the banner, " +
        "interstitial, rewarded and SDK initialisation paths in the app's managed DLL, removes " +
        "the first-visit help labels that sit in the ad slot and the share/email " +
        "buttons on the main page, fixes bottom-anchored content (board buttons, " +
        "level-list and main-page buttons) being cut off at the bottom edge on modern " +
        "Android, and disables the Mobile Ads auto-initialisation provider.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)

    dependsOn(logicGamesExtension)

    execute {
        val blobFile = resourceFile(ASSEMBLIES_BLOB_PATH)
        val blob = blobFile.readBytes()
        val manifestText = try {
            resourceFile(ASSEMBLIES_MANIFEST_PATH).readBytes().decodeToString()
        } catch (e: Exception) {
            null
        }
        val profile = detectLogicGamesProfile(blob, manifestText)

        // Pad the first-launch page's content view by the navigation bar inset so
        // its bottom button is not hidden behind the gesture bar. (The manually
        // laid-out board/main pages must not be padded: their absolute frames are
        // already computed from the display size.)
        applicationOnCreateFingerprint(profile.applicationClass).method.addInstructions(
            0,
            """
                invoke-static {p0}, Lio/github/slyakotdev/extension/logicgames/InsetsHelper;->register(Landroid/app/Application;)V
            """,
        )

        blobFile.writeBytes(
            editLogicGamesDll(blob) { logicGamesDll ->
                profile.adStubs.forEach { patchIlMethod(logicGamesDll, it) }
                patchShareButtons(logicGamesDll, profile)
                patchSizeHelperInit(logicGamesDll, profile)
                patchRewardAds(logicGamesDll)
            },
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            val initProvider = manifest.elements("provider")
                .firstOrNull { it.attribute("android:name") == ADS_INIT_PROVIDER }
                ?: error("Could not locate $ADS_INIT_PROVIDER in AndroidManifest.xml")
            initProvider.setAttribute("android:enabled", "false")
        }
    }
}

// LogicGames 2-5 also preload a rewarded ad on every board and then offer it as a
// "hints bonanza" or a way to pause ads. Never create one.
private fun patchRewardAds(dll: ByteArray) = with(ManagedDll(dll)) {
    methods("AdHelper::InitializeRewardAds").forEach { it.rewrite("ret") }
    methods("AdHelper::PreloadRewardAds").forEach { it.rewrite("ret") }
    methods("AdHelper::get_IsRewardLoaded").forEach { it.rewrite("ldc 0; ret") }
}

private const val ADS_INIT_PROVIDER = "com.google.android.gms.ads.MobileAdsInitProvider"

// MainActivity.CreateLabels adds emailLink, shareLink1, shareLink2 and shareText to
// the main page. Replacing each AddView callvirt with pop/pop/nop/nop/nop keeps the
// evaluation stack balanced while leaving the views unattached (not shown).
private fun patchShareButtons(dll: ByteArray, profile: LogicGamesProfile) {
    val skipCall = byteArrayOf(0x26, 0x26, 0x00, 0x00, 0x00) // pop, pop, nop, nop, nop

    profile.shareSites.forEach { site ->
        val callOffset = site.callFileOffset
        val addViewCall = hexToBytes(site.addViewHex)
        val fieldLoad = hexToBytes(site.fieldLoadHex)
        check(callOffset - 6 >= 0 && callOffset + addViewCall.size <= dll.size) {
            "CreateLabels AddView site is outside the DLL of ${profile.assemblyName}"
        }
        check(dll[callOffset - 6].toInt() == 0x02) { // ldarg.0
            "Unexpected code before share button AddView in ${profile.assemblyName}"
        }
        check(
            dll.copyOfRange(callOffset - 5, callOffset).contentEquals(fieldLoad),
        ) {
            "Unexpected field before share button AddView in ${profile.assemblyName}"
        }
        check(
            dll.copyOfRange(callOffset, callOffset + addViewCall.size).contentEquals(addViewCall),
        ) {
            "Unexpected AddView call in ${profile.assemblyName}"
        }
        System.arraycopy(skipCall, 0, dll, callOffset, skipCall.size)
    }
}

// SizeHelper.Init computes ScreenHeight from the display size. On API 35+ the
// original code sets ScreenHeight = displayHeight - navigation_bar_height.
// Display.GetSize under enforced edge-to-edge returns the full panel height, so the
// status bar height is never subtracted and the navigation bar dimen is 0 with
// gesture navigation; content anchored to ScreenHeight (board bottom bar, level
// list, main-page buttons) therefore runs underneath the gesture bar. The rewrite
// below keeps the navigation bar subtraction and also subtracts an approximate
// status bar height (height / 12, leaving headroom for the cutout top padding
// the extension applies at runtime). Only the height shrinks: no content padding
// is applied to these pages, whose absolute frames are computed from
// ScreenHeight (padding them squeezes the board's bottom bar, which measures
// against the remaining parent height).
//
// Two layouts exist in the family: variant 1 (LogicGames, LogicGames2) sets
// ScreenWidth/ScreenHeight after the navigation-bar lookup, so the SDK < 35
// branch must skip the lookup (branch operand rewritten); variant 2 (the rest)
// sets them before the check and only adjusts ScreenHeight afterwards, so the
// branch target is unchanged. Both rewrites dup the Resources instance for
// GetDimensionPixelSize instead of storing/reloading the identifier (callvirt
// consumes its receiver, so it cannot be reused); the fat header maxstack is
// raised to 8 for the deeper stack peak this creates.
private fun patchSizeHelperInit(dll: ByteArray, profile: LogicGamesProfile) {
    val site = profile.sizeHelper
    val base = site.fileOffset
    check(base + site.segmentIlOffset + site.segmentSize <= dll.size) {
        "SizeHelper.Init segment is outside the DLL of ${profile.assemblyName}"
    }
    // Fat header: flags 0x301B, expected maxstack/code size per app.
    check(dll[base].toInt() == 0x1B && dll[base + 1].toInt() == 0x30) {
        "Unexpected SizeHelper.Init header in ${profile.assemblyName}"
    }
    check(dll.u16le(base + 2) == site.maxStack && dll.u32le(base + 4) == site.codeSize) {
        "Unexpected SizeHelper.Init maxstack/code size in ${profile.assemblyName}"
    }

    val getResources = hexToBytes(site.getResourcesHex)
    val ldstrNavigationBarHeight = hexToBytes(site.navigationBarHeightStrHex)
    val ldstrDimen = hexToBytes(site.dimenStrHex)
    val ldstrAndroid = hexToBytes(site.androidStrHex)
    val getIdentifier = hexToBytes(site.getIdentifierHex)
    val getDimensionPixelSize = hexToBytes(site.getDimensionPixelSizeHex)
    val setSystemNavBarHeight = hexToBytes(site.setSystemNavBarHeightHex)
    val getPointX = hexToBytes(site.getPointXHex)
    val setScreenWidth = hexToBytes(site.setScreenWidthHex)
    val getPointY = hexToBytes(site.getPointYHex)
    val getSystemNavBarHeight = hexToBytes(site.getSystemNavBarHeightHex)
    val setScreenHeight = hexToBytes(site.setScreenHeightHex)
    val getScreenHeight = hexToBytes(site.getScreenHeightHex)
    val pointLocal = hexToBytes(site.pointLocalHex)
    val idStore = hexToBytes(site.idStoreHex)
    val idLoad = hexToBytes(site.idLoadHex)

    fun concat(vararg parts: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        parts.forEach { out.write(it) }
        return out.toByteArray()
    }

    val originalSegment: ByteArray
    val newSegment: ByteArray
    if (site.variant == 1) {
        // blt.s at IL 0x2C (SDK < 35 check); its operand is rewritten below.
        check(dll[base + 0x2C].toInt() == 0x32) {
            "Unexpected SizeHelper.Init SDK check in ${profile.assemblyName}"
        }
        originalSegment = concat(
            byteArrayOf(0x02), getResources, ldstrNavigationBarHeight, ldstrDimen, ldstrAndroid,
            getIdentifier, idStore, byteArrayOf(0x02), getResources,
            idLoad, getDimensionPixelSize, setSystemNavBarHeight,
            pointLocal, getPointX, setScreenWidth,
            pointLocal, getPointY, getSystemNavBarHeight, byteArrayOf(0x59), setScreenHeight,
        )
        newSegment = concat(
            // navigation_bar_height lookup. dup keeps a Resources instance on the
            // stack for GetDimensionPixelSize (callvirt consumes its receiver).
            byteArrayOf(0x02), getResources, byteArrayOf(0x25),
            ldstrNavigationBarHeight, ldstrDimen, ldstrAndroid,
            getIdentifier, getDimensionPixelSize, setSystemNavBarHeight,
            // ScreenWidth = point.X
            pointLocal, getPointX, setScreenWidth,
            // ScreenHeight = point.Y - point.Y / 12 - navigation_bar_height
            pointLocal, getPointY,
            byteArrayOf(0x25, 0x1F, 0x0C, 0x5B, 0x59), // dup, ldc.i4.s 12, div, sub
            getSystemNavBarHeight, byteArrayOf(0x59), setScreenHeight,
        )
    } else {
        // blt.s at IL 0x42 (SDK < 35 check) with operand 0x3C (target = segment end).
        check(dll[base + 0x42].toInt() == 0x32 && dll[base + 0x43].toInt() == 0x3C) {
            "Unexpected SizeHelper.Init SDK check in ${profile.assemblyName}"
        }
        originalSegment = concat(
            byteArrayOf(0x02), getResources, ldstrNavigationBarHeight, ldstrDimen, ldstrAndroid,
            getIdentifier, idStore, byteArrayOf(0x02), getResources,
            idLoad, getDimensionPixelSize, setSystemNavBarHeight,
            getScreenHeight, getSystemNavBarHeight, byteArrayOf(0x59), setScreenHeight,
        )
        newSegment = concat(
            // navigation_bar_height lookup (dup for GetDimensionPixelSize).
            byteArrayOf(0x02), getResources, byteArrayOf(0x25),
            ldstrNavigationBarHeight, ldstrDimen, ldstrAndroid,
            getIdentifier, getDimensionPixelSize, setSystemNavBarHeight,
            // ScreenHeight = point.Y - point.Y / 12 - navigation_bar_height
            // (ScreenHeight was already set to point.Y before the SDK check).
            pointLocal, getPointY,
            byteArrayOf(0x25, 0x1F, 0x0C, 0x5B, 0x59), // dup, ldc.i4.s 12, div, sub
            getSystemNavBarHeight, byteArrayOf(0x59), setScreenHeight,
        )
    }
    check(originalSegment.size == site.segmentSize) {
        "Unexpected SizeHelper.Init segment length ${originalSegment.size} for ${profile.assemblyName}"
    }
    val segmentOffset = base + site.segmentIlOffset
    check(
        dll.copyOfRange(segmentOffset, segmentOffset + site.segmentSize)
            .contentEquals(originalSegment),
    ) {
        "SizeHelper.Init code does not match the supported build of ${profile.assemblyName}"
    }

    val paddedNewSegment = newSegment + ByteArray(site.segmentSize - newSegment.size)
    check(paddedNewSegment.size == site.segmentSize) {
        "Rewritten SizeHelper.Init segment length mismatch for ${profile.assemblyName}"
    }
    System.arraycopy(paddedNewSegment, 0, dll, segmentOffset, paddedNewSegment.size)

    // The dup above peaks at stack depth 5 (resources, resources, 3 strings);
    // raise the fat header's maxstack to 8.
    dll[base + 2] = 0x08
    dll[base + 3] = 0x00

    if (site.variant == 1) {
        // Redirect the SDK < 35 branch (blt.s at IL 0x2C) to the ScreenWidth
        // assignment, which now starts right after the shorter lookup
        // (segment start + 37 bytes of lookup code).
        val screenWidthIl = site.segmentIlOffset + 37
        dll[site.bltOperandFileOffset] = (screenWidthIl - (0x2C + 2)).toByte()
    }
}
