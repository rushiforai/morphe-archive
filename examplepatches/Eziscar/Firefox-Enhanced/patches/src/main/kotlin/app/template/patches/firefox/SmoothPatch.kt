package app.template.patches.firefox

import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXT = "Lapp/template/extension"

private fun app(name: String, packageName: String) = Compatibility(
    name = name,
    packageName = packageName,
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF7139,
    targets = listOf(AppTarget(version = null, isExperimental = true)),
)

private fun Method.types() = parameterTypes.map { it.toString() }
private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

/** Settings pages slide and fade. Entering parts wait a moment so the two pages don't blur. */
private fun slide(from: String, to: String, fromAlpha: Int, toAlpha: Int, fade: Int, wait: Int) =
    """<set xmlns:android="http://schemas.android.com/apk/res/android" android:shareInterpolator="false">
    <translate android:fromXDelta="$from" android:toXDelta="$to" android:duration="350"
        android:interpolator="@android:interpolator/fast_out_slow_in" />
    <alpha android:fromAlpha="$fromAlpha.0" android:toAlpha="$toAlpha.0" android:duration="$fade"
        android:startOffset="$wait" />
</set>
"""

@Suppress("unused")
val smoothPatch = patch(
    name = "Smooth motion and suggestion cards",
    description = "Animated pages and toolbars, and address bar suggestions in Material You cards.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    extendWith("extensions/extension.mpe")

    execute {
        val home = mutableClassDefBy("Lorg/mozilla/fenix/HomeActivity;").methods
            .firstOrNull { it.name == "onCreate" && it.types() == listOf("Landroid/os/Bundle;") }
            ?: throw PatchException("HomeActivity.onCreate not found.")
        home.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $EXT/Motion;->install(Landroid/app/Activity;)V",
        )

        // Settings page transitions.
        val slides = mapOf(
            "slide_in_right" to slide("12%", "0%", 0, 1, 250, 50),
            "slide_out_left" to slide("0%", "-8%", 1, 0, 120, 0),
            "slide_in_left" to slide("-8%", "0%", 0, 1, 250, 50),
            "slide_out_right" to slide("0%", "12%", 1, 0, 120, 0),
        )
        val files = listDecodableFiles("res/**").filter {
            it.startsWith("res/anim") && it.substringAfterLast('/').substringBefore('.') in slides
        }
        if (files.isEmpty()) throw PatchException("Slide animations not found.")
        files.forEach {
            resourceFile(it).writeText(slides.getValue(it.substringAfterLast('/').substringBefore('.')))
        }

        // Find everything by source file and shape: the class names change every build.
        val bySource = mutableMapOf<String, MutableList<ClassDef>>()
        val wanted = setOf(
            "ViewYTranslationStrategy.kt", "Padding.kt", "RoundedCornerShape.kt", "Background.kt",
            "Suggestion.kt", "Suggestions.kt", "ClipboardSuggestionBar.kt", "BrowserToolbarState.kt",
        )
        val clips = mutableListOf<Method>()
        classDefForEach { classDef ->
            classDef.sourceFile?.let { if (it in wanted) bySource.getOrPut(it) { mutableListOf() }.add(classDef) }
        }
        fun methods(source: String) = bySource[source].orEmpty().flatMap { it.methods }

        // Both toolbars' hide and show animation.
        var tuned = false
        bySource["ViewYTranslationStrategy.kt"].orEmpty().forEach { classDef ->
            val field = classDef.fields.firstOrNull { it.type == "Landroid/animation/ValueAnimator;" }
                ?: return@forEach
            val init = mutableClassDefBy(classDef.type).methods.first { it.name == "<init>" }
            val end = init.instructionsOrNull!!.toList().indexOfLast { it.opcode == Opcode.RETURN_VOID }
            init.addInstructions(
                end,
                """
                    iget-object v0, p0, ${classDef.type}->${field.name}:Landroid/animation/ValueAnimator;
                    invoke-static { v0 }, $EXT/Motion;->bars(Landroid/animation/ValueAnimator;)V
                """,
            )
            tuned = true
        }
        if (!tuned) throw PatchException("Toolbar animation not found.")

        // Scrolling: glide the bars instead of moving them with the finger.
        val strategies = bySource["ViewYTranslationStrategy.kt"].orEmpty()
        val base = strategies.firstOrNull { c ->
            c.fields.any { it.type == "Landroid/animation/ValueAnimator;" }
        } ?: throw PatchException("Toolbar animation not found.")
        val animator = base.fields.first { it.type == "Landroid/animation/ValueAnimator;" }
        val read = "iget-object v0, p0, ${base.type}->${animator.name}:Landroid/animation/ValueAnimator;"
        fun Method.isScroll() = types() == listOf("Landroid/view/ViewGroup;", "F") && returnType == "V"
        // Snapping is the one that compares the position with half the height.
        fun Method.isSnap() = types() == listOf("Landroid/view/View;") && returnType == "V" &&
            instructionsOrNull?.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x40000000 } == true
        var glides = 0
        strategies.forEach { classDef ->
            // The class for a top bar replaces the scrolling of the base class.
            val side = if (classDef.type != base.type && classDef.methods.any { it.isScroll() }) "Top" else "Bottom"
            mutableClassDefBy(classDef.type).methods.forEach { method ->
                if (method.instructionsOrNull == null) return@forEach
                if (method.isScroll()) {
                    method.addInstructions(
                        0,
                        """
                            $read
                            invoke-static { p1, p2, v0 }, $EXT/Motion;->scroll$side(Landroid/view/View;FLandroid/animation/ValueAnimator;)V
                            return-void
                        """,
                    )
                    glides++
                } else if (method.isSnap()) {
                    method.addInstructions(
                        0,
                        """
                            $read
                            invoke-static { p1, v0 }, $EXT/Motion;->settle$side(Landroid/view/View;Landroid/animation/ValueAnimator;)V
                            return-void
                        """,
                    )
                }
            }
        }
        if (glides == 0) throw PatchException("Toolbar scrolling not found.")

        // Tells whether the search page is open, even with the keyboard closed.
        var watched = false
        bySource["BrowserToolbarState.kt"].orEmpty().forEach { classDef ->
            mutableClassDefBy(classDef.type).methods
                .filter { it.name == "<init>" && it.parameterTypes.size == 4 }
                .forEach { init ->
                    val code = init.instructionsOrNull!!.toList()
                    val parent = code.indexOfFirst {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == "Ljava/lang/Object;" &&
                            ((it as ReferenceInstruction).reference as MethodReference).name == "<init>"
                    }
                    if (parent < 0) return@forEach
                    init.addInstructions(
                        parent + 1,
                        "invoke-static/range { p0 .. p0 }, $EXT/Motion;->toolbar(Ljava/lang/Object;)V",
                    )
                    watched = true
                }
        }
        if (!watched) throw PatchException("Address bar state not found.")

        // Compose's padding, shape, background and clip.
        val padding = methods("Padding.kt").firstOrNull {
            val t = it.types()
            it.isStatic() && t.size == 5 && t.drop(1).all { type -> type == "F" } &&
                t[0].startsWith("L") && it.returnType == t[0]
        } ?: throw PatchException("Compose padding not found.")
        val modifier = padding.types()[0]
        val rounded = methods("RoundedCornerShape.kt").firstOrNull {
            it.isStatic() && it.types() == listOf("F", "F", "F", "F", "I")
        } ?: throw PatchException("Compose rounded shape not found.")
        val background = methods("Background.kt").firstOrNull {
            val t = it.types()
            it.isStatic() && t.size == 3 && t[0] == modifier && t[1] == "J" && it.returnType == modifier
        } ?: throw PatchException("Compose background not found.")
        val shape = background.types()[2]
        classDefForEach { classDef ->
            classDef.methods.filterTo(clips) {
                it.isStatic() && it.returnType == modifier && it.types() == listOf(modifier, shape)
            }
        }
        val clip = clips.singleOrNull() ?: throw PatchException("Compose clip not found.")
        val spec = listOf(padding, rounded, background, clip).joinToString(";") {
            it.definingClass.removeSurrounding("L", ";").replace('/', '.') + "#" + it.name
        }
        mutableClassDefBy("$EXT/Cards;").methods.first { it.name == "spec" }.addInstructions(
            0,
            """
                const-string v0, "$spec"
                return-object v0
            """,
        )

        // Which rows start and end each group.
        val list = methods("Suggestions.kt").firstOrNull {
            it.types().firstOrNull() == "Ljava/util/SortedMap;"
        } ?: throw PatchException("Suggestion list not found.")
        mutableClassDefBy(list.definingClass).methods
            .first { it.name == list.name && it.types() == list.types() }
            .addInstructions(0, "invoke-static/range { p0 .. p0 }, $EXT/Cards;->groups(Ljava/util/Map;)V")

        // Each row: hand Firefox's "clickable" a card to build on instead of an empty modifier.
        val row = methods("Suggestion.kt").firstOrNull { it.isStatic() && it.parameterTypes.size == 8 }
            ?: throw PatchException("Suggestion row not found.")
        val mutable = mutableClassDefBy(row.definingClass).methods
            .first { it.name == row.name && it.types() == row.types() }
        val code = mutable.instructionsOrNull!!.toList()
        val companion = "${modifier.dropLast(1)}\$a;"
        val load = code.indexOfFirst {
            val field = (it as? ReferenceInstruction)?.reference as? FieldReference
            it.opcode == Opcode.SGET_OBJECT && field?.definingClass == companion
        }
        if (load < 0) throw PatchException("Suggestion row layout not found.")
        val register = (code[load] as OneRegisterInstruction).registerA
        val click = (load until code.size).firstOrNull {
            val call = (code[it] as? ReferenceInstruction)?.reference as? MethodReference
            call?.returnType == modifier && (code[it] as? Instruction3rc)?.startRegister == register
        } ?: throw PatchException("Suggestion row click not found.")
        val result = code[click + 1] as? OneRegisterInstruction
            ?: throw PatchException("Suggestion row result not found.")
        val field = (code[load] as ReferenceInstruction).reference as FieldReference
        // Later code uses the same register as an empty modifier, so put that back.
        if (result.registerA != register) {
            mutable.addInstructions(
                click + 2,
                "sget-object v$register, $companion->${field.name}:${field.type}",
            )
        }
        mutable.addInstructions(
            click,
            """
                invoke-static/range { p0 .. p0 }, $EXT/Cards;->next(Ljava/lang/Object;)V
                invoke-static/range { v$register .. v$register }, $EXT/Cards;->row(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$register
                check-cast v$register, $modifier
            """,
        )

        // The "link you copied" bar.
        val bar = methods("ClipboardSuggestionBar.kt").firstOrNull {
            it.isStatic() && it.types().getOrNull(1) == modifier
        } ?: throw PatchException("Copied link bar not found.")
        mutableClassDefBy(bar.definingClass).methods
            .first { it.name == bar.name && it.types() == bar.types() }
            .addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $EXT/Cards;->bar(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p1
                    check-cast p1, $modifier
                """,
            )
    }
}
