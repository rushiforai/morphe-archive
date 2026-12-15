package app.pcx.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.pcx.patches.Constants.COMPATIBILITY_PCX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/** Night brand red for white text on red buttons and bars: #ee3124 gives 4.12:1, this gives 4.8:1 and is close to the app's own #e1251b. */
private const val NIGHT_RED = 0xFFDD281EL

private val darkImagesResourcePatch = resourcePatch(description = "Night placeholders for product photos and the delivery-time day header.") {
    compatibleWith(COMPATIBILITY_PCX)

    execute {
        val res = this["res"]
        fun nightFile(path: String) = res.resolve(path).also { it.parentFile.mkdirs() }
        // The loading box behind a product photo is #efefef (a bright square before the photo arrives): a dark grey one at night.
        nightFile("drawable-night/image_placeholder_rectangle.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<shape android:shape=\"rectangle\" xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
                "    <solid android:color=\"#ff242424\" />\n</shape>\n",
        )
        nightFile("drawable-night/image_placeholder_circle.xml").writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<shape android:shape=\"oval\" xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
                "    <solid android:color=\"#ff242424\" />\n</shape>\n",
        )
        // The delivery-time picker's day header ("Today, December 12"). Its dark background (pcx_surface, set by the dark mode patch) is a colour Android's
        // force dark inverts into a light strip behind light text, so at night the header draws no background of its own (the list's dark surface shows),
        // and the view and its price chip keep their own colours.
        document("res/values/colors.xml").use { doc ->
            val c = doc.createElement("color")
            c.setAttribute("name", "pcx_header_bg")
            c.textContent = "@color/global_white"
            doc.documentElement.appendChild(c)
        }
        document("res/values-night/colors.xml").use { doc ->
            val c = doc.createElement("color")
            c.setAttribute("name", "pcx_header_bg")
            c.textContent = "#00000000"
            doc.documentElement.appendChild(c)
        }
        document("res/layout/adapter_pickup_time_header.xml").use { doc ->
            val root = doc.documentElement
            root.setAttribute("android:forceDarkAllowed", "false")
            root.setAttribute("android:background", "@color/pcx_header_bg")
            val views = root.getElementsByTagName("*")
            for (i in 0 until views.length) {
                val v = views.item(i) as org.w3c.dom.Element
                if (v.getAttribute("android:id") == "@id/pickup_time_item_price") v.setAttribute("android:forceDarkAllowed", "false")
            }
        }
        // White text on the brand red (#ee3124, 4.12:1) in the view screens (product page Add to cart bar, steppers): a deeper red at night, 4.8:1.
        val night = "#ffdd281e"
        val reds = ArrayList<String>()
        document("res/values/colors.xml").use { doc ->
            val all = doc.getElementsByTagName("color")
            for (i in 0 until all.length) {
                val c = all.item(i) as org.w3c.dom.Element
                if (c.getAttribute("name") in BUTTON_REDS && c.textContent.trim().lowercase().removePrefix("#").removePrefix("ff") == "ee3124") reds += c.getAttribute("name")
            }
        }
        if (reds.isEmpty()) throw PatchException("no brand red colour resources found")
        document("res/values-night/colors.xml").use { doc ->
            for (name in reds) {
                val c = doc.createElement("color")
                c.setAttribute("name", name)
                c.textContent = night
                doc.documentElement.appendChild(c)
            }
        }
        println("pcx dark: night red on ${reds.joinToString()}")
    }
}

/** Colour resources that hold the brand red #ee3124 and are used for button and bar backgrounds (red text colours, discount_red and the like, are left alone). */
private val BUTTON_REDS = setOf("default_primary", "global_red", "market_red", "orangered", "orangey_red_dark", "pdp_stepper_red")

@Suppress("unused")
val darkImagesPatch = bytecodePatch(
    name = "Dark product photos",
    description = "In dark mode, product photos lose their white background (edge-connected flood fill, off the main thread) and show on the dark tile; photos that are not packshots on white are dimmed on a rounded card. Also a deeper brand red for white-on-red buttons.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PCX)
    dependsOn(darkModePatch, darkImagesResourcePatch)
    extendWith("extensions/pcxdarkimg.mpe")
    extendWith("extensions/pcxprefs.mpe")

    execute {
        // 1. ImageRequest.Builder.build(): night product photos get the URL as disk cache key (what the fetcher uses anyway) and a software bitmap.
        val build = ImageRequestBuildFingerprint.method
        val bi = build.instructionList()
        fun fieldRead(owner: String, name: String) = bi.indexOfFirst { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.let { f -> f.definingClass == owner && f.name == name } == true }
        val dataRead = fieldRead("LA6/i;", "c")
        val keyRead = fieldRead("LA6/i;", "f")
        val cfgRead = fieldRead("LA6/c;", "g")
        if (dataRead < 0 || keyRead < 0 || cfgRead < 0) throw PatchException("ImageRequest.Builder.build(): field reads not found ($dataRead $keyRead $cfgRead)")
        val dataMove = (dataRead + 1 until bi.size).first { bi[it].opcode == Opcode.MOVE_OBJECT }
        val data = (bi[dataMove] as TwoRegisterInstruction).registerA
        val key = (bi[keyRead] as OneRegisterInstruction).registerA
        val cfg = (bi[cfgRead] as OneRegisterInstruction).registerA
        if (key > 15 || cfg > 15 || data > 15) throw PatchException("ImageRequest.Builder.build(): registers too high ($data $key $cfg)")
        // later index first so the earlier one does not move
        val late = maxOf(keyRead, cfgRead)
        val early = minOf(keyRead, cfgRead)
        fun hook(index: Int) =
            if (index == keyRead) "invoke-static {v$data, v$key}, Lapp/pcx/ext/PcxDarkImg;->diskKey(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$key"
            else "invoke-static {v$cfg, v$data}, Lapp/pcx/ext/PcxDarkImg;->config(Landroid/graphics/Bitmap\$Config;Ljava/lang/Object;)Landroid/graphics/Bitmap\$Config;\nmove-result-object v$cfg"
        if (dataMove > early) throw PatchException("ImageRequest.Builder.build(): data register is set after the hooks")
        build.addInstructions(late + 1, hook(late))
        build.addInstructions(early + 1, hook(early))

        // 2. Memory cache key (Coil EngineInterceptor.key): suffix for night product photos, so the light and the dark look never share an entry.
        val keyMethod = ImageMemoryKeyFingerprint.method
        val ki = keyMethod.instructionList()
        val makes = ki.indices.filter { i -> ki[i].methodRef()?.let { it.definingClass == "Ly6/a;" && it.name == "<init>" } == true }.reversed()
        if (makes.size != 2) throw PatchException("memory cache key: expected 2 Ly6/a; constructions, found ${makes.size}")
        for (i in makes) {
            val keyReg = (ki[i] as FiveRegisterInstruction).registerD
            keyMethod.addInstructionsAtLabel(i, "invoke-static {v$keyReg}, Lapp/pcx/ext/PcxDarkImg;->memKey(Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$keyReg")
        }

        // 3. Decoder: the bitmap BitmapFactory returned (after rotation) goes through the treatment before it becomes the BitmapDrawable.
        val decode = ImageDecodeFingerprint.method
        val di = decode.instructionList()
        val drawableInit = di.indexOfFirst { it.methodRef()?.let { m -> m.definingClass == "Landroid/graphics/drawable/BitmapDrawable;" && m.name == "<init>" } == true }
        if (drawableInit < 0) throw PatchException("decoder: BitmapDrawable construction not found")
        // the DecodeResult (Lr6/g;) is allocated just before the BitmapDrawable; code is inserted in front of that allocation (its register is dead there)
        val resultNew = (0 until drawableInit).last { i -> di[i].opcode == Opcode.NEW_INSTANCE && (di[i] as ReferenceInstruction).reference.toString() == "Lr6/g;" }
        val self = (di.first { it.opcode == Opcode.IGET && it.fieldRef()?.let { f -> f.definingClass == "Li0/D0;" && f.name == "g" } == true } as TwoRegisterInstruction).registerB
        val scratch = (di[resultNew] as OneRegisterInstruction).registerA
        val bitmap = (di[drawableInit] as FiveRegisterInstruction).registerE
        decode.addInstructionsAtLabel(
            resultNew,
            "iget-object v$scratch, v$self, Li0/D0;->h:Ljava/lang/Object;\ncheck-cast v$scratch, Lr6/e;\niget-object v$scratch, v$scratch, Lr6/e;->b:LA6/o;\n" +
                "iget-object v$scratch, v$scratch, LA6/o;->h:Ljava/lang/String;\n" +
                "invoke-static {v$bitmap, v$scratch}, Lapp/pcx/ext/PcxDarkImg;->process(Landroid/graphics/Bitmap;Ljava/lang/String;)Landroid/graphics/Bitmap;\nmove-result-object v$bitmap",
        )

        // 4. Application.onCreate: where the debug flag files live.
        LdAppOnCreateFingerprint.method.addInstructions(0, "invoke-static/range {p0 .. p0}, Lapp/pcx/ext/PcxDarkImg;->init(Landroid/app/Application;)V")

        // 5. White text on the brand red (#ee3124, 4.12:1): at night the getter returns a slightly deeper red (4.8:1).
        val red = BrandRedGetterFingerprint.method
        if (red.implementation!!.registerCount < 3) throw PatchException("bm.a.d: too few registers")
        red.addInstructionsWithLabels(
            0,
            "invoke-static {}, Lapp/pcx/ext/PcxDark;->night()Z\nmove-result v0\nif-eqz v0, :light\n" +
                "const-wide v0, 0x${(NIGHT_RED shl 32).toULong().toString(16)}L\nreturn-wide v0\n:light\nnop",
        )
    }
}
