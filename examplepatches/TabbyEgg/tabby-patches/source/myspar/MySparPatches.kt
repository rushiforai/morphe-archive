package app.tabby.patches.myspar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction31i
import org.w3c.dom.Element

private val mySpar = Compatibility(
    name = "MySPAR Hungary",
    packageName = "hu.spar.mobile",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xE3000F,
    targets = listOf(AppTarget(version = "7.15.0"))
)

private const val androidNs = "http://schemas.android.com/apk/res/android"
private fun Element.elements(tag: String): List<Element> =
    getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

private val telemetrySettings = resourcePatch {
    compatibleWith(mySpar)
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val app = root.elements("application").single()
            val switches = mapOf(
                "firebase_analytics_collection_deactivated" to true,
                "firebase_performance_collection_deactivated" to true,
                "firebase_crashlytics_collection_enabled" to false,
                "com.facebook.sdk.AutoLogAppEventsEnabled" to false,
                "com.facebook.sdk.AdvertiserIDCollectionEnabled" to false
            )
            for ((name, value) in switches) {
                val entry = app.elements("meta-data").firstOrNull { it.getAttributeNS(androidNs, "name") == name }
                    ?: manifest.createElement("meta-data").also {
                        it.setAttributeNS(androidNs, "android:name", name)
                        app.appendChild(it)
                    }
                entry.setAttributeNS(androidNs, "android:value", value.toString())
            }
            val permissions = setOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
                "android.permission.ACCESS_ADSERVICES_TOPICS"
            )
            root.elements("uses-permission")
                .filter { it.getAttributeNS(androidNs, "name") in permissions }
                .forEach { root.removeChild(it) }
        }
    }
}

@Suppress("unused")
val reduceTelemetry = bytecodePatch(
    name = "MySPAR telemetry controls",
    description = "Turns off the app analytics opt-in, Firebase collection, Facebook automatic events and advertising ID access.",
    default = true
) {
    compatibleWith(mySpar)
    dependsOn(telemetrySettings)
    execute {
        val settings = mutableClassDefBy("Lplus/spar/si/api/SettingsManager;")
        val getter = settings.methods.singleOrNull {
            it.name == "isAllowAnalytics" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("MySPAR analytics setting was not found.")
        getter.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}

private val amoledResources = resourcePatch {
    compatibleWith(mySpar)
    execute {
        val surface = "#ff191919"
        val black = "#ff000000"
        val text = "#fff2f2f2"
        document("res/values/styles.xml").use { styles ->
            val byName = styles.documentElement.elements("style").associateBy { it.getAttribute("name") }
            fun setItem(style: String, key: String, value: String) {
                val element = byName.getValue(style)
                val item = element.elements("item").firstOrNull { it.getAttribute("name") == key }
                    ?: styles.createElement("item").also {
                        it.setAttribute("name", key)
                        element.appendChild(it)
                    }
                item.textContent = value
            }
            setItem("AppThemeBase", "android:windowBackground", black)
            setItem("AppThemeBase", "android:navigationBarColor", black)
            setItem("AppThemeBase", "android:windowLightNavigationBar", "false")
            setItem("AppThemeBase", "android:statusBarColor", black)
            setItem("AppThemeBase", "android:windowLightStatusBar", "false")
            setItem("AppTheme.Splash", "windowSplashScreenBackground", black)
            setItem("ToolbarLarge", "android:textColor", text)
            setItem("ToolbarSmall", "android:textColor", text)
            setItem("LandingLocationPermissionButton", "android:textColor", text)
            val toolbar = styles.createElement("style").also {
                it.setAttribute("name", "TabbyMySparToolbar")
                it.setAttribute("parent", "@style/ThemeOverlay.AppCompat.ActionBar")
                styles.documentElement.appendChild(it)
            }
            for (name in listOf("android:textColorPrimary", "android:textColorSecondary", "android:textColor")) {
                styles.createElement("item").also {
                    it.setAttribute("name", name)
                    it.textContent = text
                    toolbar.appendChild(it)
                }
            }
        }
        document("res/values/colors.xml").use { xml ->
            val colors = xml.documentElement.elements("color").associateBy { it.getAttribute("name") }
            colors.getValue("toolbar_background").textContent = black
            colors.getValue("coupon_date_green").textContent = "#ff88d39a"
        }

        val white = "@color/spar_white"
        val darkInk = setOf("@color/spar_black", "@color/spar_dark_gray", "@color/theme_text", "#686868", "#ff686868")
        val tintedLayouts = listOf(
            "item_catalog", "item_catalogs", "item_ipapers", "item_tag", "item_tags", "item_landing_news", "item_landing_news_title", "item_location",
            "item_coupons_header", "item_coupons_footer", "item_coupon_plain", "item_coupon_image",
            "item_coupon_slider", "item_coupon_container", "item_cms_coupon_slider"
        )
        for (layout in tintedLayouts) {
            document("res/layout/$layout.xml").use { xml ->
                val root = xml.documentElement
                for (element in listOf(root) + root.elements("*")) {
                    for (key in listOf("background", "backgroundTint")) {
                        val color = element.getAttributeNS(androidNs, key)
                        if (color == white || color == "@color/location_item_bg") {
                            element.setAttributeNS(androidNs, "android:$key", surface)
                        }
                    }
                    val color = element.getAttributeNS(androidNs, "textColor")
                    val isText = element.tagName.endsWith("TextView")
                    if (color in darkInk || (color.isEmpty() && isText && !element.hasAttributeNS(androidNs, "textAppearance"))) {
                        element.setAttributeNS(androidNs, "android:textColor", text)
                    }
                    if (element.getAttributeNS(androidNs, "id").endsWith("/iv_leaflet_background")) {
                        element.setAttributeNS(androidNs, "android:tint", black)
                    }
                }
            }
        }
        for (layout in listOf("activity_main", "fragment_landing_fragment", "fragment_my_spar")) {
            document("res/layout/$layout.xml").use {
                it.documentElement.setAttributeNS(androidNs, "android:background", black)
            }
        }
        document("res/layout/partial_navigation_bar.xml").use { xml ->
            val floating = xml.documentElement.elements("com.google.android.material.card.MaterialCardView")
                .single { it.getAttributeNS(androidNs, "id").endsWith("/navbar_floating") }
            floating.setAttributeNS("http://schemas.android.com/apk/res-auto", "app:cardBackgroundColor", surface)
        }
        document("res/layout/partial_toolbar_main.xml").use { xml ->
            val artwork = xml.documentElement.elements("ImageView")
                .single { it.getAttributeNS(androidNs, "id").endsWith("/landing_coupons_background") }
            artwork.setAttributeNS(androidNs, "android:background", black)
            artwork.setAttributeNS(androidNs, "android:tint", black)
            val toolbar = xml.documentElement.elements("plus.spar.si.ui.controls.SparToolbar").single()
            toolbar.setAttributeNS(androidNs, "android:theme", "@style/TabbyMySparToolbar")
        }
        document("res/layout/partial_scrolling_toolbar.xml").use { xml ->
            xml.documentElement.elements("com.google.android.material.appbar.CollapsingToolbarLayout").single()
                .setAttributeNS(androidNs, "android:background", black)
        }
        document("res/drawable/news_shadow.xml").use { xml ->
            val gradient = xml.documentElement.elements("gradient").firstOrNull()
            gradient?.setAttributeNS(androidNs, "android:startColor", "#ff222222")
            gradient?.setAttributeNS(androidNs, "android:endColor", black)
        }
        for (icon in listOf("landing", "my_spar", "digital_receipts", "shopping_lists", "more")) {
            document("res/drawable/navbar_ic_${icon}_normal.xml").use { xml ->
                xml.documentElement.elements("path").forEach { path ->
                    if (path.getAttributeNS(androidNs, "fillColor").equals("#7b7b7b", ignoreCase = true)) {
                        path.setAttributeNS(androidNs, "android:fillColor", "#ffbcbcbc")
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val amoledTheme = bytecodePatch(
    name = "MySPAR AMOLED dark mode",
    description = "Uses a black background and dark cards on Home and the coupon list, even when Android is in light mode.",
    default = true
) {
    compatibleWith(mySpar)
    dependsOn(amoledResources)
    execute {
        val fragment = mutableClassDefBy("Lplus/spar/si/ui/BaseFragment;")
        val main = mutableClassDefBy("Lplus/spar/si/ui/main/MainActivity;")
        val defaultToolbar = fragment.methods.singleOrNull {
            it.name == "d1" && it.parameterTypes.isEmpty() && it.returnType == "I"
        }?.implementation ?: throw PatchException("The default toolbar color getter was not found.")
        val scrollToolbar = main.methods.singleOrNull {
            it.name == "P0" && it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.returnType == "V"
        }?.implementation ?: throw PatchException("The scrolling toolbar update was not found.")
        for (toolbar in listOf(defaultToolbar, scrollToolbar)) {
            val index = toolbar.instructions.indexOfFirst {
                it is Instruction31i && it.narrowLiteral == 0x7f0503d9
            }
            if (index < 0) throw PatchException("The original white toolbar color was not found.")
            val color = toolbar.instructions[index] as Instruction31i
            toolbar.replaceInstruction(index, BuilderInstruction31i(Opcode.CONST, color.registerA, 0x7f0503fd))
        }
    }
}

@Suppress("unused")
val autoActivateCoupons = bytecodePatch(
    name = "Auto activate MySPAR coupons",
    description = "Activates eligible standard coupons when the signed-in MySPAR coupon list loads.",
    default = false
) {
    compatibleWith(mySpar)
    extendWith("extensions/myspar.mpe")
    execute {
        val presenter = mutableClassDefBy("Lplus/spar/si/ui/myspar/k;")
        val renderCoupons = presenter.methods.singleOrNull {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(
                "Lsi/inova/inuit/android/ui/recyclerview/RecyclerViewAdapter;",
                "Ljava/lang/String;",
                "Ljava/util/List;",
                "Lplus/spar/si/ui/catalog/CouponMarginType;"
            )
        } ?: throw PatchException("The MySPAR coupon list renderer was not found.")
        val implementation = renderCoupons.implementation ?: throw PatchException("Coupon renderer has no bytecode.")
        if (implementation.registerCount <= 5) throw PatchException("Coupon renderer has no local register for the exception handler.")
        // The first non-local register holds the presenter. Use the existing parameter range without moving it.
        renderCoupons.addInstructions(0, """
            invoke-static/range {p0 .. p4}, Lapp/tabby/extension/myspar/AutoActivate;->onCouponsLoaded(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/util/List;Ljava/lang/Object;)V
            goto :resume
            move-exception v0
            :resume
            nop
        """.trimIndent())
        val start = implementation.newLabelForIndex(0)
        val end = implementation.newLabelForIndex(1)
        val handler = implementation.newLabelForIndex(2)
        implementation.addCatch("Ljava/lang/Exception;", start, end, handler)
        implementation.addCatch("Ljava/lang/LinkageError;", start, end, handler)
    }
}
