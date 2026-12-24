package app.template.patches.letterboxd

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.w3c.dom.Element

private const val RATING = "Lcom/letterboxd/letterboxd/ui/views/RatingView;"

private val ratingConstructor = Fingerprint(
    definingClass = RATING,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
)

private val watchedByStarResources = resourcePatch {
    execute {
        document("res/values/colors.xml").use { document ->
            document.documentElement.appendChild(document.createElement("color").apply {
                setAttribute("name", "morphe_watched_by_stars")
                textContent = "#99AABB"
            })
        }
        document("res/layout/item_member_film_relationship_icon.xml").use { document ->
            val views = document.getElementsByTagName("com.letterboxd.letterboxd.ui.views.RatingView")
            if (views.length == 0) throw PatchException("Watched-by rating view not found.")
            for (i in 0 until views.length) {
                (views.item(i) as Element).setAttribute("app:starColor", "@color/morphe_watched_by_stars")
            }
        }
    }
}

// The marker resource scopes the preference to Watched-by stars; other ratings stay unchanged.
internal val brighterWatchedByStarsPatch = bytecodePatch {
    dependsOn(watchedByStarResources)
    execute {
        val constructor = ratingConstructor.method
        val store = constructor.implementation!!.instructions.withIndex().last { (_, instruction) ->
            instruction.opcode == Opcode.IPUT &&
                (instruction as? ReferenceInstruction)?.reference.toString() == "$RATING->starColor:I"
        }
        val color = (store.value as OneRegisterInstruction).registerA
        constructor.addInstructions(store.index, """
            invoke-static {p0, v$color}, Lapp/template/extension/WatchedByStars;->colorResource(Landroid/view/View;I)I
            move-result v$color
        """)
    }
}
