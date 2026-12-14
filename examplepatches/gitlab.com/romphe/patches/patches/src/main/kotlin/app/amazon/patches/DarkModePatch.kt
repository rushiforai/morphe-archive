package app.amazon.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

// Self-contained per patch file: cross-file top-level references break
// dependsOn/class-init resolution in the patcher.

private const val AMAZON_PACKAGE = "com.amazon.mShop.android.shopping"
private const val AMAZON_VERSION = "32.21.0.100"
private const val AMAZON_VERSION_CODE = "1243270506"

private val amazonDarkModeCompatibility = Compatibility(
    name = "Amazon Shopping",
    packageName = AMAZON_PACKAGE,
    appIconColor = 0xFF9900,
    targets = listOf(
        AppTarget(
            version = AMAZON_VERSION,
            versionCode = AMAZON_VERSION_CODE.toInt(),
            isExperimental = false,
            minSdk = 31,
        ),
    ),
)

private fun guardAmazonDarkModeVersion(target: String) {
    if (packageMetadata.packageName != AMAZON_PACKAGE ||
        packageMetadata.versionName != AMAZON_VERSION ||
        packageMetadata.versionCode != AMAZON_VERSION_CODE
    ) {
        throw PatchException(
            "$target supports only Amazon Shopping $AMAZON_VERSION (version code $AMAZON_VERSION_CODE).",
        )
    }
}

// Ported from rushiforai/morphe-patches (Amazon Shopping 32.19.0.100) to
// 32.21.0.100. WebView CSS injection and tab icon tint approach unchanged;
// the WebView injection site moved to the end of onPageFinished so the live
// p1 (url) register is not clobbered before the method's "about:blank" check.

private const val DARK_MODE_HELPER = "Ldev/romphe/extension/AmazonHelper;"

private val mShopWebViewContainerOnPageFinishedFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/mShop/web/MShopWebViewContainer;",
    name = "onPageFinished",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("about:blank"),
)

private val baseTabControllerGetTabIconFingerprint = Fingerprint(
    definingClass = "Lcom/amazon/mShop/chrome/bottomtabs/BaseTabController;",
    name = "getTabIcon",
    returnType = "Landroid/widget/ImageView;",
    accessFlags = listOf(AccessFlags.PROTECTED),
)

private val amazonDarkModeResourcePatch = resourcePatch {
    execute {
        // v32.13+: forceDarkAllowed lives in res/values/styles.xml; older
        // builds kept it in res/values-v29/styles.xml. Try both so the
        // patch does not crash on either layout.
        val candidates = listOf("res/values-v29/styles.xml", "res/values/styles.xml")
        var patched = 0
        for (path in candidates) {
            runCatching {
                document(path).use { doc ->
                    val items = doc.getElementsByTagName("item")
                    for (i in 0 until items.length) {
                        val item = items.item(i) as? Element ?: continue
                        if (item.getAttribute("name") == "android:forceDarkAllowed") {
                            item.textContent = "true"
                            patched++
                        }
                    }
                }
            }
        }
        if (patched == 0) throw Exception(
            "android:forceDarkAllowed not found in any styles.xml — " +
                "check resource layout for this version",
        )
    }
}

@Suppress("unused")
val amazonDarkModePatch = bytecodePatch(
    name = "Dark mode",
    description = "Force dark mode for Amazon Shopping.",
    default = true,
) {
    compatibleWith(amazonDarkModeCompatibility)
    dependsOn(amazonDarkModeResourcePatch)
    extendWith("extensions/extension.mpe")

    val mode by stringOption(
        key = "amazonDarkMode",
        default = "follow_system",
        values = mapOf(
            "Off" to "off",
            "Follow system" to "follow_system",
            "Always on" to "on",
        ),
        title = "Dark mode",
        description = "Off / Follow system / Always on.",
    )

    execute {
        guardAmazonDarkModeVersion("Dark mode")

        val m = mode ?: "follow_system"
        if (m == "off") return@execute

        // WebView CSS fixes. p1 is live until the final RETURN_VOID, so inject
        // at the last return instead of the top (index 0 would clobber the
        // "about:blank" comparison that still runs in the method body).
        val pageFinished = mShopWebViewContainerOnPageFinishedFingerprint
            .matchAll(1..1).single().method
        val lastReturn = pageFinished.implementation!!.instructions
            .mapIndexedNotNull { i, instr -> if (instr.opcode == Opcode.RETURN_VOID) i else null }
            .last()
        pageFinished.addInstructions(
            lastReturn,
            """
                iget-object v0, p0, Lcom/amazon/mShop/web/MShopWebViewContainer;->mWebView:Lcom/amazon/mShop/web/MShopWebView;
                const-string p1, "$m"
                invoke-static {v0, p1}, $DARK_MODE_HELPER->injectDarkMode(Landroid/webkit/WebView;Ljava/lang/String;)V
            """.trimIndent(),
        )

        // Tab bar icon tint — inject before every return-object in getTabIcon()
        // so the returned ImageView has a white SRC_IN filter applied. Work in
        // reversed order to preserve instruction indices.
        val tabMethod = baseTabControllerGetTabIconFingerprint.matchAll(1..1).single().method
        val returnIndices = tabMethod.implementation!!.instructions
            .mapIndexedNotNull { i, instr -> if (instr.opcode == Opcode.RETURN_OBJECT) i else null }
            .reversed()

        for (idx in returnIndices) {
            val reg = tabMethod.getInstruction<OneRegisterInstruction>(idx).registerA
            tabMethod.addInstructions(
                idx,
                """
                    const-string v0, "$m"
                    invoke-static {v$reg, v0}, $DARK_MODE_HELPER->tintTabIconIfDark(Landroid/widget/ImageView;Ljava/lang/String;)V
                """.trimIndent(),
            )
        }
    }
}
