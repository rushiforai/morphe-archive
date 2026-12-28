package duxxed

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val pkg = "com.edadeal.android"
private const val base = "Lcom/edadeal/android/"
private const val dead = "https://ads.invalid/v1.1/"
internal val target = Compatibility(name="Едадил", packageName=pkg, apkFileType=ApkFileType.APK,
    appIconColor=0x35C668,
    signatures=setOf("51ccadf967c6eec705ac6f62c7f0d98d79c6dc827dc6a947a9c1c15997c9442d"),
    targets=listOf(AppTarget(version="26.50.0", minSdk=26,
        versionCodes=mapOf(SupportedAbi.ARM64_V8A to 47103, SupportedAbi.ARMEABI_V7A to 47101),
        description="APKMirror · Свои Плюсы Едадил — кешбэк 26.50.0 · ARM64 47103 / ARM 47101")))

private object Assets
private fun asset(name: String) = checkNotNull(Assets::class.java.classLoader!!.getResourceAsStream(name)) { name }
private fun data(name: String) = asset(name).bufferedReader().use { it.readText() }
private fun quoted(s: String) = "\"" + s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n") + "\""
private fun method(cls: String, name: String) = mutableClassDefBy(cls).methods.single { it.name == name }
private fun MutableMethod.after(ref: String, code: String) {
    val items = implementation!!.instructions
    val i = items.indices.single { (items[it] as? ReferenceInstruction)?.reference?.toString() == ref }
    addInstructions(i+1, code)
}

private fun disableAds() {
    for (loader in listOf("nativeads/NativeAdLoader","nativeads/SliderAdLoader","banner/BannerAdView",
            "interstitial/InterstitialAdLoader","appopenad/AppOpenAdLoader","rewarded/RewardedAdLoader")) {
        val methods = mutableClassDefBy("Lcom/yandex/mobile/ads/$loader;").methods.filter {
            it.name == "loadAd" && it.returnType == "V" && it.accessFlags and 1 != 0
        }
        check(methods.isNotEmpty()) { loader }
        methods.forEach { it.addInstructions(0,"return-void") }
    }
    method("Lcom/yandex/mobile/ads/common/AdActivity;", "onCreate").addInstructions(0, """
        invoke-super {p0, p1}, Landroidx/activity/ComponentActivity;->onCreate(Landroid/os/Bundle;)V
        invoke-virtual {p0}, Landroid/app/Activity;->finish()V
        return-void
    """)
    for ((cls, name) in listOf("Lwo/i;" to "f", "Lwh/a;" to "a")) {
        method(cls,name).addInstructions(0, "const-string v0, \"$dead\"\nreturn-object v0")
    }
    mutableClassDefBy("Lwh/a;").methods.single { it.name == "<init>" && it.accessFlags and 2 != 0 }
        .addInstructions(0,"const-string p5, \"$dead\"")
    method(base+"ui/common/views/floater/AdFloaterView;", "d").addInstructions(0,"return-void")
    method(base+"model/webapp/handler/AdFloaterHandler;", "g").addInstructions(0,"return-void")
    val ad = base+"ui/common/bindings/ad/AdContainer;"
    mutableClassDefBy(ad).addMethod("onMeasure", listOf(AccessFlags.PROTECTED), parameters=listOf("I","I"), smali="""
        const/4 v0, 0
        invoke-virtual {p0, v0, v0}, $ad->setMeasuredDimension(II)V
        return-void
    """)
    val web = "Lhp/c\$b;"
    val hosts = data("hosts").lines().joinToString("\n") { """
        const-string v1, "$it"
        invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
        move-result v1
        if-nez v1, :blocked
    """ }
    method(web,"shouldInterceptRequest").addInstructions(0, """
        if-eqz p2, :ok
        invoke-interface {p2}, Landroid/webkit/WebResourceRequest;->getUrl()Landroid/net/Uri;
        move-result-object v0
        invoke-virtual {v0}, Landroid/net/Uri;->toString()Ljava/lang/String;
        move-result-object v0
        $hosts
        goto :ok
        :blocked
        const/4 v2, 0
        new-array v2, v2, [B
        new-instance v3, Ljava/io/ByteArrayInputStream;
        invoke-direct {v3, v2}, Ljava/io/ByteArrayInputStream;-><init>([B)V
        new-instance v0, Landroid/webkit/WebResourceResponse;
        const-string v1, "text/plain"
        const-string v2, "utf-8"
        invoke-direct {v0, v1, v2, v3}, Landroid/webkit/WebResourceResponse;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/io/InputStream;)V
        return-object v0
        :ok
        nop
    """)
    mutableClassDefBy(web).addMethod("duxxedClean", listOf(AccessFlags.STATIC,AccessFlags.PRIVATE),
        parameters=listOf("Landroid/webkit/WebView;"),smali="""
        const-string v0, ${quoted(data("clean"))}
        const/4 v1, 0
        invoke-virtual {p0, v0, v1}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
        return-void
    """)
    for (name in listOf("onPageStarted","onPageFinished"))
        method(web,name).addInstructions(0,"invoke-static {p1}, $web->duxxedClean(Landroid/webkit/WebView;)V")
}

private fun action(name: String, uri: String) {
    mutableClassDefBy(base+"ui/main/MainActivity;").addMethod(name, parameters=listOf("Landroid/view/View;"),smali="""
        const-string v0, "$uri"
        invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
        move-result-object v0
        new-instance v1, Landroid/content/Intent;
        const-string v2, "android.intent.action.VIEW"
        invoke-direct {v1, v2, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V
        invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
        move-result-object v2
        invoke-virtual {v1, v2}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
        invoke-virtual {p0, v1}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
        return-void
    """)
}

private fun navigation() {
    val dto = base+"dto/"
    val adapter = dto+"CalibratorResponse_NavigationConfigJsonAdapter;"
    val json = "Lcom/squareup/moshi/JsonAdapter;"
    method(adapter,"o").after("Lcom/squareup/moshi/f;->p()V","""
        iget-object v2, p0, $adapter->b:$json
        const-string p1, ${quoted(data("tabs"))}
        invoke-virtual {v2, p1}, $json->c(Ljava/lang/String;)Ljava/lang/Object;
        move-result-object v2
        check-cast v2, ${dto}TabBarConfig;
        iget-object v3, p0, $adapter->c:$json
        const-string p1, ${quoted(data("searchBar"))}
        invoke-virtual {v3, p1}, $json->c(Ljava/lang/String;)Ljava/lang/Object;
        move-result-object v3
        check-cast v3, ${dto}CalibratorResponse${'$'}SearchBar;
        and-int/lit8 v0, v0, -0x4
    """)
    method(base+"model/calibrator/h;", "Z").addInstructions(0,"""
        const-string v0, "${data("page")}"
        invoke-static {v0}, Ljava/util/Collections;->singleton(Ljava/lang/Object;)Ljava/util/Set;
        move-result-object v0
        return-object v0
    """)
    val view = base+"ui/mosaictabs/d;"
    method(view,"<init>").after("$view->h0:Lko/h;", """
        const-string v3, "${data("slug")}"
        invoke-virtual {v3, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v3
        if-eqz v3, :done
        invoke-virtual {v1}, $view->z1()Lch/c3;
        move-result-object v3
        invoke-virtual {v3}, Lch/c3;->getRoot()Landroid/view/View;
        move-result-object v3
        const-string v4, "catalogActions"
        invoke-virtual {v3, v4}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
        move-result-object v3
        if-eqz v3, :done
        const/4 v4, 0
        invoke-virtual {v3, v4}, Landroid/view/View;->setVisibility(I)V
        :done
        nop
    """)
}

private fun edit(path: String, transform: (String)->String) {
    val file = resourceFile(path)
    val old = file.readText()
    val new = transform(old)
    check(old != new) { "Unexpected layout: $path" }
    file.writeText(new)
}

private fun rename() {
    val id = "$pkg.duxxed"
    edit("AndroidManifest.xml") { text ->
        check("package=\"$pkg\"" in text)
        text.replace("package=\"$pkg\"", "package=\"$id\"")
            .replace(Regex("""android:authorities="[^"]+"""")) { it.value.replace(pkg,id) }
            .replace("$pkg.DYNAMIC_RECEIVER","$id.DYNAMIC_RECEIVER")
            .replace("android:scheme=\"$pkg.passport\"", "android:scheme=\"$id.passport\"")
            .replace("com.yandex.permission.READ_CREDENTIALS.edadeal\"", "com.yandex.permission.READ_CREDENTIALS.edadeal.duxxed\"")
    }
    edit("res/values/strings.xml") { text ->
        text.replace("com.yandex.passport.sync.$pkg","com.yandex.passport.sync.$id")
            .replace(">com.yandex.passport.edadeal<",">com.yandex.passport.edadeal.duxxed<")
            .replace(Regex("""(<string [^>]*name="commonAppName"[^>]*>)[^<]*"""),"$1Едадил (без рекламы)")
    }
}

private fun shortcuts(catalog: Boolean) {
    val layout = if (catalog) "mosaic_tabs" else "home"
    val attr = if(catalog) """android:tag="catalogActions" android:visibility="gone" app:layout_constraintBottom_toBottomOf="parent"""" else """android:layout_gravity="bottom""""
    fun button(name:String, label:String, icon:String="") = """
        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:minHeight="48dp"
          android:gravity="center" android:paddingLeft="14dp" android:paddingRight="14dp" android:layout_marginHorizontal="2dp"
          android:background="@drawable/duxxed_action" android:textColor="#FFFFFFFF" android:textSize="14sp"
          android:text="$label" android:focusable="true" android:onClick="$name" $icon />
    """
    val search = if(catalog) button("duxxedSearch","Поиск") else ""
    val receipt = button("duxxedScanner","Загрузить чек", """android:drawableStart="@drawable/ic_home_header_scanner" android:drawableTint="#FFFFFFFF" android:drawablePadding="6dp"""")
    edit("res/layout/$layout.xml") { xml ->
        xml.substringBeforeLast("</") + """
        <LinearLayout $attr android:layout_width="match_parent" android:layout_height="wrap_content"
          android:gravity="center" android:orientation="horizontal" android:paddingBottom="20dp"
          android:layout_marginBottom="@dimen/bottomNavHeight">$search$receipt</LinearLayout>
        </""" + xml.substringAfterLast("</")
    }
}

internal fun applyStandard() {
    disableAds()
    action("duxxedScanner","edadeal://scanner")
    rename()
    val bg = resourceFile("res/drawable/duxxed_action.xml",false)
    bg.parentFile!!.mkdirs()
    bg.writeText("""<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle"><solid android:color="#FF303E4B"/><corners android:radius="32dp"/></shape>""")
    shortcuts(false)
}

internal fun applyCatalog() {
    navigation()
    action("duxxedSearch",data("search"))
    shortcuts(true)
    for (density in listOf("mdpi","hdpi","xhdpi","xxhdpi","xxxhdpi")) {
        for ((kind,ext) in listOf("drawable" to "webp","mipmap" to "png")) {
            if (density=="mdpi" && kind=="mipmap") continue
            val path = "res/$kind-$density/ic_launcher_alternative.$ext"
            val file = resourceFile(path)
            check(file.isFile) { path }
            asset("duck/$density.$ext").use { input -> file.outputStream().use { input.copyTo(it) } }
        }
    }
}
