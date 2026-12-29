package app.vibegram.patches.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.vibegram.patches.settings.vibeGramSettingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

/**
 * Applies a true-black AMOLED theme across Telegram, chat wallpapers (true #000000 canvas
 * with a softly visible lighter doodle pattern), and VibeGram Settings whenever a dark
 * Telegram theme is active and the AMOLED toggle in VibeGram Settings is enabled.
 *
 * Verified against Telegram Android org.telegram.messenger 13.4.6 (build 74211).
 */
@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED Theme",
    description = "True-black AMOLED theme across Telegram, chat wallpapers, and VibeGram Settings with a live toggle.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Telegram Android",
            packageName = "org.telegram.messenger",
            targets = listOf(AppTarget(version = "13.4.6"))
        )
    )

    dependsOn(vibeGramSettingsPatch)

    execute {
        val appCreateMatch = appOnCreateFingerprint.matchAll(1..1).single()
        val initIndex = appCreateMatch.instructionMatches.first().index + 1
        appCreateMatch.method.addInstructions(
            initIndex,
            """
                invoke-static {p0}, LVibeGramAmoledTheme;->init(Landroid/content/Context;)V
            """
        )

        // Override LaunchActivity cold-start window background to true black when AMOLED
        // and dark theme (or system night mode before Theme loads) are active.
        val launchCreateMatch = launchActivityOnCreateFingerprint.matchAll(1..1).single()
        val setBgIndex = launchCreateMatch.instructionMatches.first().index + 1
        launchCreateMatch.method.addInstructions(
            setBgIndex,
            """
                invoke-static/range {p0 .. p0}, LVibeGramAmoledTheme;->applyDarkSplashWindow(Landroid/app/Activity;)V
            """
        )

        // Android 12-16 draws the cold-start splash screen from APK resources before
        // Application/LaunchActivity code executes. Telegram 13.4.6 stores the #1f2732
        // dark start background (including android:windowSplashScreenBackground) in
        // res/values-night-v29/styles.xml as well as res/values-night/styles.xml.
        listOf(
            "res/values/styles.xml" to false,
            "res/values-night/styles.xml" to false,
            "res/values-v29/styles.xml" to true,
            "res/values-night-v29/styles.xml" to true,
            "res/values-v31/styles.xml" to true,
            "res/values-night-v31/styles.xml" to true
        ).forEach { (path, includeSplashAttr) ->
            if (resourceFile(path).exists()) {
                val updates = linkedMapOf(
                    "android:colorBackground" to "@android:color/black",
                    "android:windowBackground" to "@android:color/black",
                    "android:statusBarColor" to "@android:color/black",
                    "android:navigationBarColor" to "@android:color/black"
                )
                if (includeSplashAttr) {
                    updates["android:windowSplashScreenBackground"] = "@android:color/black"
                }
                document(path).use { doc ->
                    val styles = doc.getElementsByTagName("style")
                    for (i in 0 until styles.length) {
                        val style = styles.item(i) as? Element ?: continue
                        if (style.getAttribute("name") != "Theme.TMessages.Start") continue
                        val items = style.getElementsByTagName("item")
                        val existing = mutableMapOf<String, Element>()
                        for (j in 0 until items.length) {
                            val item = items.item(j) as? Element ?: continue
                            existing[item.getAttribute("name")] = item
                        }
                        for ((attr, value) in updates) {
                            val node = existing[attr]
                            if (node != null) {
                                node.textContent = value
                            } else {
                                val created = doc.createElement("item")
                                created.setAttribute("name", attr)
                                created.textContent = value
                                style.appendChild(created)
                            }
                        }
                    }
                }
            }
        }

        val providerColorMatch = themeGetColorProviderFingerprint.matchAll(1..1).single()
        // Lhjb.w0(I, Ldjb;)I has regs=3, ins=2 (v0 local, p0=v1, p1=v2).
        providerColorMatch.method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, LVibeGramAmoledTheme;->resolveColor(ILdjb;)I
                move-result v0
                if-eqz v0, :vg_amoled_w0
                return v0
                :vg_amoled_w0
            """
        )

        val coreColorMatch = themeGetColorCoreFingerprint.matchAll(1..1).single()
        // Lhjb.x0([ZIZ)I has regs=4, ins=3 (v0 local, p0=v1, p1=v2, p2=v3).
        coreColorMatch.method.addInstructions(
            0,
            """
                invoke-static {p1}, LVibeGramAmoledTheme;->resolveColorNoProvider(I)I
                move-result v0
                if-eqz v0, :vg_amoled_x0
                return v0
                :vg_amoled_x0
            """
        )

        val sectionCardMatch = sectionCardColorFingerprint.matchAll(1..1).single()
        // Lz39.getSectionColorForDecoration()I has regs=2, ins=1 (v0 local, p0=v1).
        sectionCardMatch.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lz39;->o2:Ldjb;
                invoke-static {v0}, LVibeGramAmoledTheme;->resolveSectionCardColor(Ldjb;)I
                move-result v0
                if-eqz v0, :vg_amoled_section
                return v0
                :vg_amoled_section
            """
        )

        // Hook MotionBackgroundDrawable.setPatternBitmap (Lid7;->u(ILandroid/graphics/Bitmap;)V)
        // so patterned chat wallpapers switch to pure #000000 canvas + visible lighter pattern.
        val motionPatternMatch = motionSetPatternFingerprint.matchAll(1..1).single()
        val motionInsns = motionPatternMatch.method.implementation!!.instructions
        val motionReturnIdx = motionInsns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        require(motionReturnIdx >= 0) { "Expected return-void in Lid7.u(I, Bitmap)V" }
        motionPatternMatch.method.addInstructions(
            motionReturnIdx,
            """
                invoke-static {p0}, LVibeGramAmoledTheme;->applyAmoledMotion(Lid7;)V
            """
        )

        // Hook Theme.loadWallpaper (Lhjb;->p1(...)Drawable) before caching into Lhjb;->d0.
        val loadWallpaperMatch = loadWallpaperFingerprint.matchAll(1..1).single()
        val p1Insns = loadWallpaperMatch.method.implementation!!.instructions
        val sputD0Indices = p1Insns.indices.filter { idx ->
            val insn = p1Insns[idx]
            if (insn.opcode == Opcode.SPUT_OBJECT && insn is ReferenceInstruction && insn is OneRegisterInstruction) {
                val ref = insn.reference as? FieldReference
                ref != null && ref.definingClass == "Lhjb;" && ref.name == "d0"
            } else {
                false
            }
        }
        require(sputD0Indices.isNotEmpty()) { "Expected sput-object Lhjb;->d0 in Lhjb.p1" }
        for (idx in sputD0Indices.asReversed()) {
            val reg = (p1Insns[idx] as OneRegisterInstruction).registerA
            loadWallpaperMatch.method.addInstructions(
                idx,
                """
                    invoke-static/range {v$reg .. v$reg}, LVibeGramAmoledTheme;->applyAmoledWallpaper(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
                    move-result-object v$reg
                """
            )
        }

        // Hook Theme.createDefaultWallpaper (Lhjb;->Y0(Z)Drawable) before every return-object.
        val defaultWallpaperMatch = createDefaultWallpaperFingerprint.matchAll(1..1).single()
        val y0Insns = defaultWallpaperMatch.method.implementation!!.instructions
        val y0Returns = y0Insns.indices.filter { y0Insns[it].opcode == Opcode.RETURN_OBJECT }
        require(y0Returns.isNotEmpty()) { "Expected return-object in Lhjb.Y0(Z)Drawable" }
        for (idx in y0Returns.asReversed()) {
            val reg = (y0Insns[idx] as OneRegisterInstruction).registerA
            defaultWallpaperMatch.method.addInstructions(
                idx,
                """
                    invoke-static/range {v$reg .. v$reg}, LVibeGramAmoledTheme;->applyAmoledWallpaper(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
                    move-result-object v$reg
                """
            )
        }
    }
}

private val appOnCreateFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Application;",
            name = "onCreate",
            parameters = emptyList(),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/messenger/a;" &&
            method.name == "onCreate" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val themeGetColorProviderFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lhjb;",
            name = "x0",
            parameters = listOf("[Z", "I", "Z"),
            returnType = "I"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lhjb;" &&
            method.name == "w0" &&
            method.parameterTypes.map { it.toString() } == listOf("I", "Ldjb;") &&
            method.returnType == "I"
    }
)

private val themeGetColorCoreFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lhjb;",
            name = "km",
            type = "Landroid/util/SparseIntArray;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lhjb;" &&
            method.name == "x0" &&
            method.parameterTypes.map { it.toString() } == listOf("[Z", "I", "Z") &&
            method.returnType == "I"
    }
)

private val sectionCardColorFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lz39;",
            name = "o2",
            type = "Ldjb;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lz39;" &&
            method.name == "getSectionColorForDecoration" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "I"
    }
)

private val motionSetPatternFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "Lid7;",
            name = "t",
            type = "Landroid/graphics/Bitmap;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lid7;" &&
            method.name == "u" &&
            method.parameterTypes.map { it.toString() } == listOf("I", "Landroid/graphics/Bitmap;") &&
            method.returnType == "V"
    }
)

private val loadWallpaperFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SPUT_OBJECT,
            definingClass = "Lhjb;",
            name = "d0",
            type = "Landroid/graphics/drawable/Drawable;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lhjb;" &&
            method.name == "p1" &&
            method.parameterTypes.size == 6 &&
            method.returnType == "Landroid/graphics/drawable/Drawable;"
    }
)

private val createDefaultWallpaperFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lid7;",
            name = "u",
            parameters = listOf("I", "Landroid/graphics/Bitmap;"),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lhjb;" &&
            method.name == "Y0" &&
            method.parameterTypes.map { it.toString() } == listOf("Z") &&
            method.returnType == "Landroid/graphics/drawable/Drawable;"
    }
)

private val launchActivityOnCreateFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "setBackgroundDrawable",
            parameters = listOf("Landroid/graphics/drawable/Drawable;"),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/ui/LaunchActivity;" &&
            method.name == "onCreate" &&
            method.parameterTypes.map { it.toString() } == listOf("Landroid/os/Bundle;") &&
            method.returnType == "V"
    }
)
