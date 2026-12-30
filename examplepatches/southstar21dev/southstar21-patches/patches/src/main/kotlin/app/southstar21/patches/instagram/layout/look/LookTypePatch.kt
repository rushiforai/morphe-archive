package app.southstar21.patches.instagram.layout.look

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.isOwnCode
import app.southstar21.util.optionalHook
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val LOOK_FONTS = "Lapp/southstar21/extension/instagram/look/LookFonts;"
private const val FILE_FONT =
    "$LOOK_FONTS->fileFont(Landroid/graphics/Typeface;Ljava/lang/Object;)Landroid/graphics/Typeface;"
private const val FILE_FONT_ITALIC =
    "$LOOK_FONTS->fileFont(Landroid/graphics/Typeface;Ljava/lang/Object;Z)Landroid/graphics/Typeface;"
private const val FONT_COMPOSE = "Lapp/southstar21/extension/instagram/look/FontCompose;"

/** Instagram's Application.onCreate: the first code of the process that is ours to run. */
private val ApplicationCreateFingerprint = Fingerprint(
    definingClass = "Lcom/instagram/app/InstagramAppShell;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/**
 * The end of Instagram's activity configuration change: it runs the activity's own
 * onConfigurationChanged and then puts the new configuration (the system's font scale) into its
 * own resources.
 */
private val IgActivityConfigurationFingerprint = Fingerprint(
    definingClass = "Lcom/instagram/base/activity/IgFragmentActivity;",
    returnType = "V",
    strings = listOf("IgFragmentActivity.onConfigurationChanged"),
)

/**
 * True for a method with no parameters that returns a Typeface and builds it with a
 * Typeface.Builder it sets variation settings on: the loaders of Instagram's variable fonts, one
 * for files and one for assets.
 */
private fun isVariableFontLoader(method: Method): Boolean {
    if (method.returnType != "Landroid/graphics/Typeface;" || method.parameterTypes.isNotEmpty()) return false
    return method.implementation?.instructions?.any { ins ->
        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
            (it.definingClass == "Landroid/graphics/Typeface${'$'}Builder;" && it.name == "setFontVariationSettings") ||
                (
                    it.definingClass == "Landroid/graphics/Typeface;" &&
                        (it.name == "createFromAsset" || it.name == "createFromFile")
                    )
        } == true
    } == true
}

/**
 * Instagram's typeface repository: gives out the typeface for one of its font descriptors, and
 * keeps what it loaded, some of it before the main activity exists.
 */
private val TypefaceRepositoryLoadFingerprint = Fingerprint(
    returnType = "Landroid/graphics/Typeface;",
    strings = listOf("TypefaceRepository:load_typeface"),
)

/**
 * AndroidX ResourcesCompat's font loader: looks the font resource up in AndroidX's typeface cache
 * first, under a key made from the resource, and throws " could not be retrieved." without one.
 */
private val ResourcesCompatLoadFontFingerprint = Fingerprint(
    returnType = "Landroid/graphics/Typeface;",
    strings = listOf("ResourcesCompat", " could not be retrieved."),
)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/**
 * Litho's text layout builder: a static method that makes the Layout of a Text component from its
 * colors, typeface, ellipsize mode and text, and falls back to Typeface.defaultFromStyle.
 */
private val LithoTextLayoutFingerprint = Fingerprint(
    returnType = "Landroid/text/Layout;",
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.take(3).map { it.toString() } == listOf(
                "Landroid/content/res/ColorStateList;",
                "Landroid/graphics/Typeface;",
                "Landroid/text/TextUtils\$TruncateAt;",
            ) &&
            method.parameterTypes.any { it.toString() == "Ljava/lang/CharSequence;" } &&
            method.implementation?.instructions?.any { ins ->
                ins.methodRef()?.let {
                    it.definingClass == "Landroid/graphics/Typeface;" && it.name == "defaultFromStyle"
                } == true
            } == true
    },
)

private const val GET_OFFSET_FOR_ADVANCE = "getOffsetForAdvance"
private const val OFFSET_FOR_ADVANCE =
    "$LOOK_FONTS->offsetForAdvance(Landroid/graphics/Paint;Ljava/lang/CharSequence;IIIIZF)I"

private fun Method.hasString(value: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value
} == true

/** Whether [ref] is AndroidX's builder of the font cache's key, by its parameters and what it calls. */
private fun BytecodePatchContext.buildsFontKey(ref: MethodReference): Boolean {
    val parameters = ref.parameterTypes.map { it.toString() }
    if (parameters != listOf("Landroid/content/res/Resources;", "Ljava/lang/String;", "I", "I", "I")) return false
    return classDefBy(ref.definingClass).methods.any { method ->
        method.name == ref.name && method.parameterTypes.map { it.toString() } == parameters &&
            method.implementation?.instructions?.any { it.methodRef()?.name == "getResourcePackageName" } == true
    }
}

/**
 * Fills in FontCompose with AndroidX's typeface cache (the first static the loader reads), its get,
 * put and resize, so the extension can seed Instagram's fonts into it. Compose's
 * resource fonts come from this cache.
 */
private fun BytecodePatchContext.hookComposeFontCache() {
    val loader = ResourcesCompatLoadFontFingerprint.method
    val list = loader.instructions.toList()
    val cacheIndex = list.indexOfFirst { it.opcode == Opcode.SGET_OBJECT }
    check(cacheIndex >= 0) { "no cache read in the font loader" }
    val cache = (list[cacheIndex] as ReferenceInstruction).reference as FieldReference
    val cacheType = cache.type
    // The key, (resources, path, id, cookie, style), is built inline on 459 and by a helper of the cache's
    // class on 460: FontCompose.key builds it the same way.
    val buildsKey = list.any { ins ->
        val ref = ins.methodRef() ?: return@any false
        ref.name == "getResourcePackageName" ||
            (ref.definingClass == cache.definingClass && ref.returnType == "Ljava/lang/String;" && buildsFontKey(ref))
    }
    check(buildsKey) { "no cache key in the font loader" }
    val get = list.firstOrNull { ins ->
        ins.opcode == Opcode.INVOKE_VIRTUAL && ins.methodRef()?.let {
            it.definingClass == cacheType && it.parameterTypes.size == 1 && it.returnType == "Ljava/lang/Object;"
        } == true
    }?.methodRef() ?: throw IllegalStateException("no cache get")
    val put = list.firstOrNull { ins ->
        ins.opcode == Opcode.INVOKE_VIRTUAL && ins.methodRef()?.let {
            it.definingClass == cacheType && it.parameterTypes.size == 2
        } == true
    }?.methodRef() ?: throw IllegalStateException("no cache put")
    // LruCache.resize: the one int setter that checks "maxSize <= 0" (trimToSize doesn't).
    val resize = classDefBy(cacheType).methods.firstOrNull {
        it.name != "<init>" && it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } == listOf("I") &&
            it.hasString("maxSize <= 0")
    }

    val stubs = mutableClassDefBy(FONT_COMPOSE).methods
    fun stub(name: String) = stubs.first { it.name == name }
    stub("cache").addInstructions(
        0,
        """
            sget-object v0, $cache
            return-object v0
        """,
    )
    stub("get").addInstructions(
        0,
        """
            check-cast p0, $cacheType
            invoke-virtual { p0, p1 }, $get
            move-result-object v0
            return-object v0
        """,
    )
    stub("put").addInstructions(
        0,
        """
            check-cast p0, $cacheType
            invoke-virtual { p0, p1, p2 }, $put
            return-void
        """,
    )
    if (resize != null) {
        stub("resize").addInstructions(
            0,
            """
                check-cast p0, $cacheType
                invoke-virtual { p0, p1 }, $cacheType->${resize.name}(I)V
                return-void
            """,
        )
    }
    println("Look: type: Compose font cache $cache" + if (resize == null) ", not resizable" else "")
}

/**
 * Routes the text of Litho's layout builder through LookFonts.layoutText, and every
 * Paint.getOffsetForAdvance(CharSequence) call in its class (the custom ellipsis) through
 * LookFonts.offsetForAdvance, which has the same arguments with the paint first.
 */
private fun BytecodePatchContext.hookLithoTextMeasure() {
    val builder = LithoTextLayoutFingerprint.method
    val textIndex = builder.parameterTypes.indexOfFirst { it.toString() == "Ljava/lang/CharSequence;" }
    val textClass = LithoTextLayoutFingerprint.classDef

    // Parameter registers come after the locals; p0 is the first parameter of a static method.
    fun size(type: CharSequence) = if (type.toString() == "J" || type.toString() == "D") 2 else 1
    val first = builder.implementation!!.registerCount - builder.parameterTypes.sumOf { size(it) }
    val textReg = first + builder.parameterTypes.take(textIndex).sumOf { size(it) }
    check(textReg < 256) { "the text register is out of reach" }
    builder.addInstructions(
        0,
        """
            invoke-static/range { v$textReg .. v$textReg }, $LOOK_FONTS->layoutText(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
            move-result-object v$textReg
        """,
    )

    var sites = 0
    val mutable = mutableClassDefBy(textClass)
    for (method in mutable.methods) {
        val list = method.implementation?.instructions?.toList() ?: continue
        for (i in list.indices.reversed()) {
            val ref = list[i].methodRef() ?: continue
            if (ref.definingClass != "Landroid/graphics/Paint;" || ref.name != GET_OFFSET_FOR_ADVANCE ||
                ref.parameterTypes.firstOrNull()?.toString() != "Ljava/lang/CharSequence;"
            ) {
                continue
            }
            val range = list[i] as? RegisterRangeInstruction ?: continue
            val start = range.startRegister
            val end = start + range.registerCount - 1
            method.replaceInstruction(i, "invoke-static/range { v$start .. v$end }, $OFFSET_FOR_ADVANCE")
            sites++
        }
    }
    println("Look: type: Litho text layout ${textClass.type}->${builder.name}, $sites ellipsis measures")
}

/**
 * The boolean field a variable font loader keeps its italic flag in: the one its setter stores
 * next to adding an 'ital' axis.
 */
private fun italicField(classDef: ClassDef): FieldReference? {
    val setter = classDef.methods.firstOrNull {
        it.returnType == "V" && it.parameterTypes.map { p -> p.toString() } == listOf("Z") && it.hasString("ital")
    } ?: return null
    return setter.implementation?.instructions?.firstOrNull { it.opcode == Opcode.IPUT_BOOLEAN }
        ?.let { (it as ReferenceInstruction).reference as FieldReference }
}

private fun Method.sameTypeSignature(other: Method) = name == other.name && returnType == other.returnType &&
    parameterTypes.map { it.toString() } == other.parameterTypes.map { it.toString() }

/**
 * The accessor in LookFonts for each of the framework's default typeface fields. Whole references, so
 * the build's extension reference check can resolve them.
 */
private val DEFAULT_TYPEFACE_ACCESSORS = mapOf(
    "DEFAULT" to "$LOOK_FONTS->defaultTypeface()Landroid/graphics/Typeface;",
    "DEFAULT_BOLD" to "$LOOK_FONTS->defaultBold()Landroid/graphics/Typeface;",
    "SANS_SERIF" to "$LOOK_FONTS->sansSerif()Landroid/graphics/Typeface;",
)

private fun defaultTypefaceField(ins: Instruction): String? {
    if (ins.opcode != Opcode.SGET_OBJECT) return null
    val field = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: return null
    return if (field.definingClass == "Landroid/graphics/Typeface;") DEFAULT_TYPEFACE_ACCESSORS[field.name] else null
}

/**
 * Look's type. The font and the text size are set up once per process start, at the top of
 * Application.onCreate, before Instagram builds any typeface or screen: the extension swaps the places where
 * Android keeps its default fonts and the cache of Instagram's font resources. Instagram's own
 * typeface repository hands out its fonts (loaded early, so too soon for that swap), so each
 * answer it gives passes through LookFonts.font once, which returns at its first line while the
 * font is Instagram's. Compose's resource fonts come from AndroidX's typeface cache, which the
 * extension seeds through FontCompose.
 */
internal val lookTypePatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        ApplicationCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $LOOK_FONTS->start(Landroid/app/Application;)V",
        )

        // Optional: without it, the text size falls back to the system's after a size change.
        optionalHook(LOOK_PATCH, "type configuration change") {
            IgActivityConfigurationFingerprint.method.apply {
                val returns = instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }
                    .map { it.index }
                check(returns.isNotEmpty()) { "the configuration change never returns" }
                returns.asReversed().forEach { index ->
                    // Replaced rather than inserted before, so branches to the return reach it too.
                    replaceInstruction(
                        index,
                        "invoke-static/range { p0 .. p0 }, $LOOK_FONTS->configurationChanged(Landroid/app/Activity;)V",
                    )
                    addInstruction(index + 1, "return-void")
                }
            }
        }

        // Optional: without it, only the fonts Instagram loads after the swap are changed.
        optionalHook(LOOK_PATCH, "type typeface repository") {
            TypefaceRepositoryLoadFingerprint.method.apply {
                val returns = instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                    .map { it.index }
                check(returns.isNotEmpty()) { "the typeface lookup returns no object" }
                returns.asReversed().forEach { index ->
                    val reg = (instructions[index] as OneRegisterInstruction).registerA
                    check(reg < 16) { "register v$reg is out of reach" }
                    // The descriptor is the first argument after this.
                    replaceInstruction(
                        index,
                        "invoke-static { v$reg, p1 }, $LOOK_FONTS->" +
                            "font(Landroid/graphics/Typeface;Ljava/lang/Object;)Landroid/graphics/Typeface;",
                    )
                    addInstructions(
                        index + 1,
                        """
                            move-result-object v$reg
                            return-object v$reg
                        """,
                    )
                }
            }
        }

        // Optional as well: the variable fonts Instagram loads from files and from its assets.
        optionalHook(LOOK_PATCH, "type variable font loaders") {
            val loaders = mutableListOf<Pair<ClassDef, Method>>()
            classDefForEach { classDef ->
                if (isOwnCode(classDef.type)) return@classDefForEach
                classDef.methods.forEach { if (isVariableFontLoader(it)) loaders += classDef to it }
            }
            check(loaders.isNotEmpty() && loaders.size <= 8) { "${loaders.size} variable font loaders" }
            for ((classDef, loader) in loaders) {
                val target = mutableClassDefBy(classDef)
                // The loader's italic flag, read at each return when the registers allow it.
                val italic = italicField(classDef)
                target.methods.first { it.name == loader.name && it.parameterTypes.isEmpty() }.apply {
                    val returns = instructions.withIndex()
                        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                        .map { it.index }
                    check(returns.isNotEmpty()) { "the font loader returns no object" }
                    val withItalic = italic != null && implementation!!.registerCount in 3..16
                    returns.asReversed().forEach { index ->
                        val reg = (instructions[index] as OneRegisterInstruction).registerA
                        check(reg < 16) { "register v$reg is out of reach" }
                        if (withItalic) {
                            // Any register but the result is free at a return.
                            val flag = if (reg == 0) 1 else 0
                            replaceInstruction(index, "iget-boolean v$flag, p0, $italic")
                            addInstructions(
                                index + 1,
                                """
                                    invoke-static { v$reg, p0, v$flag }, $FILE_FONT_ITALIC
                                    move-result-object v$reg
                                    return-object v$reg
                                """,
                            )
                        } else {
                            replaceInstruction(index, "invoke-static { v$reg, p0 }, $FILE_FONT")
                            addInstructions(
                                index + 1,
                                """
                                    move-result-object v$reg
                                    return-object v$reg
                                """,
                            )
                        }
                    }
                }
                val note = if (italic == null) " (no italic flag)" else ""
                println("Look: type: hooked ${classDef.type}->${loader.name}$note")
            }
        }

        // Optional: Instagram draws names bold with spans that only apply while drawing, so Litho lays
        // them out at the regular weight. The text each Litho layout is made from passes through
        // LookFonts first, and Litho's own ellipsis measures the text with its spans.
        optionalHook(LOOK_PATCH, "type Litho text layout") {
            hookLithoTextMeasure()
        }

        // Optional: Instagram's Compose text loads its IGUI fonts through AndroidX's typeface cache.
        optionalHook(LOOK_PATCH, "type Compose font cache") {
            hookComposeFontCache()
        }

        // Typeface.DEFAULT and friends are final statics that can't be swapped on newer Android, and
        // Compose, Litho and others read them directly. Each read goes through LookFonts, which
        // answers the framework's own field while the font is Instagram's.
        optionalHook(LOOK_PATCH, "type default typeface reads") {
            var sites = 0
            val hits = mutableListOf<Pair<ClassDef, Method>>()
            classDefForEach { classDef ->
                if (isOwnCode(classDef.type)) return@classDefForEach
                classDef.methods.forEach { m ->
                    if (m.implementation?.instructions?.any { defaultTypefaceField(it) != null } == true) {
                        hits += classDef to m
                    }
                }
            }
            for ((classDef, method) in hits) {
                mutableClassDefBy(classDef).methods.first { it.sameTypeSignature(method) }.apply {
                    for (i in instructions.indices.reversed()) {
                        val accessor = defaultTypefaceField(instructions[i]) ?: continue
                        val reg = (instructions[i] as OneRegisterInstruction).registerA
                        replaceInstruction(i, "invoke-static {}, $accessor")
                        addInstruction(i + 1, "move-result-object v$reg")
                        sites++
                    }
                }
            }
            println("Look: type: $sites default typeface reads in ${hits.size} methods")
        }
    }
}
