package semicoloncolonel.mobilestream.patches.theathletic.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.theathletic.shared.Constants

// The Athletic has three kinds of ads.
//
// Articles and live blogs are web pages that load Google ads with their own
// scripts, so nothing in the app's native ad code sees them.
// - The app downloads an article's page and hands it to a WebView. The page has
//   its own switch for ads, which the patch turns off before the page is shown.
// - A live blog loads from its address, so its ad slots are hidden once the
//   page has loaded. The patch adds that to the style the app puts on the page.
//
// Banner and native ads in feeds load through one method, which the patch
// stops. It is found by the consent preferences it sets before an ad
// request, and by the AdManagerAdView for the request. The app checks the
// request there and, when data is missing, reports that the ad failed and
// requests nothing. The feed collapses a slot only after that report. Do not
// turn off the app's own ADS_ON_ switches instead: the feed then never gets the
// report, and it keeps an empty "Advertisement" box. The check differs between
// versions:
// - Up to 13.162.0, the first flag the method reads says whether the request
//   has its privacy data.
// - From 13.163.0, the method checks that the targeting has all the required
//   keys. Its first flag is only about refreshing old ads, so it must not be
//   used.
private const val ARTICLE_PAGE = "Lsemicoloncolonel/mobilestream/extension/theathletic/ArticlePage;"

internal object LoadAdFingerprint : Fingerprint(
    strings = listOf("gad_has_consent_for_cookies", "gad_rdp"),
    custom = { method, _ ->
        method.parameterTypes.any { it.toString() == "Lcom/google/android/gms/ads/admanager/AdManagerAdView;" } ||
            method.implementation?.instructions?.any {
                it is ReferenceInstruction &&
                    it.reference.toString().contains("Lcom/google/android/gms/ads/admanager/AdManagerAdView;")
            } == true
    },
)

internal object LoadArticlePageFingerprint : Fingerprint(
    definingClass = "Lcom/theathletic/article/ui/webview/ArticleWebView;",
    custom = { method, _ -> method.implementation?.instructions?.any { it.readsArticlePage() } == true },
)

private fun Instruction.readsArticlePage() = opcode == Opcode.INVOKE_VIRTUAL &&
    (this as ReferenceInstruction).reference.toString().endsWith("/WebArticle;->getBody()Ljava/lang/String;")

private const val PAGE_STYLE_END = "px; }';document.head.appendChild(style);"

// Video ads play before videos through Google IMA. The video player's play
// method takes the video's ad configuration and plays the video without an ad
// tag when it is null. The patch clears its copy of that argument. The method
// is found by the app's default ad unit.
internal object PlayVideoFingerprint : Fingerprint(
    strings = listOf("/29390238/nyt/theathletic"),
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.firstOrNull()?.toString() == "Landroid/view/ViewGroup;" },
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the ads from feeds, articles, and live blogs, and the video ads before videos.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        LoadArticlePageFingerprint.method.apply {
            val result = implementation!!.instructions.indexOfFirst { it.readsArticlePage() } + 1
            val page = (implementation!!.instructions.elementAt(result) as OneRegisterInstruction).registerA
            addInstructions(
                result + 1,
                """
                    invoke-static { v$page }, $ARTICLE_PAGE->withoutAds(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$page
                """,
            )
        }

        // Two page clients add this style, and live blogs use both.
        val pageStyles = Fingerprint(
            name = "onPageFinished",
            strings = listOf(PAGE_STYLE_END),
        ).matchAll()
        pageStyles.forEach { match ->
            match.method.apply {
                val index = implementation!!.instructions.indexOfFirst {
                    it.opcode == Opcode.CONST_STRING &&
                        ((it as ReferenceInstruction).reference as StringReference).string == PAGE_STYLE_END
                }
                val register = (implementation!!.instructions.elementAt(index) as OneRegisterInstruction).registerA
                replaceInstruction(
                    index,
                    "const-string v$register, \"px; } div[data-live-blog-ad-slot], .ad-wrapper { display: none !important; }';" +
                        "document.head.appendChild(style);\"",
                )
            }
        }

        LoadAdFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val targetingCheck = instructions.indexOfFirst {
                it is ReferenceInstruction && it.reference.toString().endsWith("->containsAll(Ljava/util/Collection;)Z")
            }
            val flagRead = if (targetingCheck >= 0) {
                targetingCheck + 1
            } else {
                instructions.indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
            }
            if (flagRead < 0 || (targetingCheck >= 0 && instructions[flagRead].opcode != Opcode.MOVE_RESULT)) {
                throw PatchException("Ad request check not found")
            }
            val register = (instructions[flagRead] as OneRegisterInstruction).registerA
            addInstruction(flagRead + 1, "const/16 v$register, 0x0")
        }

        PlayVideoFingerprint.method.apply {
            val implementation = implementation!!
            // p0 is `this`; the ad configuration is the second parameter (p2).
            val parameterRegisters = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
            val adConfigRegister = implementation.registerCount - parameterRegisters + 1
            val instructions = implementation.instructions.toList()
            val copy = instructions.indexOfFirst {
                it.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
                    (it as TwoRegisterInstruction).registerB == adConfigRegister
            }
            if (copy < 0) throw PatchException("Video ad configuration copy not found")
            val register = (instructions[copy] as TwoRegisterInstruction).registerA
            addInstruction(copy + 1, "const/16 v$register, 0x0")
        }
    }
}
