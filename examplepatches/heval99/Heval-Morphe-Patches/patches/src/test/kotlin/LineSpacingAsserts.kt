import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue

private const val WEB_VIEW_HELPER = "Lcom/kaldorgroup/pugpigbolt/ui/webview/WebViewHelper;"
private const val ARTICLE_CLIENT = "Lcom/kaldorgroup/pugpigbolt/ui/views/ContentWebLayout\$ContentWebViewClient;"
private val PAGE_PARAMETERS = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;")

/** "Article line spacing" in the four PugPig readers: the article page gets one style rule for paragraphs, right after the app's own font size. */
internal fun assertArticleLineSpacing(classes: List<ClassDef>, spacing: String) {
    assertEquals(false, app.template.patches.nordjyske.misc.linespacing.articleLineSpacingPatch.default, "Manager default")
    // 1. The script: only on the pages the app itself runs scripts on, once per page, paragraphs only.
    val helper = classes.single { it.type == WEB_VIEW_HELPER }
    val method = helper.method("hevalLineSpacing", PAGE_PARAMETERS)
    assertNull(StockMethods.find(method), "a method of ours")
    assertEquals(AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, method.accessFlags, "called from another package, without an instance")
    assertEquals(
        listOf(
            "invoke-static[3] $WEB_VIEW_HELPER->isBridgeSafeUrl(Ljava/lang/String;)Z",
            "move-result v0",
            "if-eqz v0",
            "const-string v0 (function(){var d=document,i='heval-line-spacing';if(d.getElementById(i))return;" +
                "var s=d.createElement('style');s.id=i;s.textContent='p{line-height:$spacing!important}';" +
                "(d.head||d.documentElement).appendChild(s);})()",
            "const/4 v1 #0",
            "invoke-virtual[2, 0, 1] Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V",
            "return-void",
        ),
        method.code(), "the line spacing script",
    )
    assertEquals(6, branchTargetOf(method.instructions(), 2), "another page: nothing")

    // 2. The article page's client calls it when the page shows and when it is loaded, on the same page and address.
    val client = classes.single { it.type == ARTICLE_CLIENT }
    for (name in listOf("onPageCommitVisible", "onPageFinished")) {
        val callback = client.method(name, PAGE_PARAMETERS)
        val stock = stockOf(callback).code()
        val fontSize = stock.indices.single { "$WEB_VIEW_HELPER->injectFontSize(" in stock[it] }
        assertTrue(stock[fontSize].startsWith("invoke-static["), "$name: ${stock[fontSize]}")
        assertInserted(name, callback, mapOf(fontSize + 1 to listOf(stock[fontSize].replace("->injectFontSize(", "->hevalLineSpacing("))), takesJumps = false)
    }

    // 3. No other page gets it, and the font size script is stock.
    assertEquals(2, classes.methodsWithCodeWhere { m -> m.instructions().any { it.methodRef()?.name == "hevalLineSpacing" } }.size, "callers")
    val fontSize = helper.method("injectFontSize", PAGE_PARAMETERS)
    assertNotNull(StockMethods.find(fontSize))
    assertEquals(stockOf(fontSize).code(), fontSize.code(), "injectFontSize")
}
