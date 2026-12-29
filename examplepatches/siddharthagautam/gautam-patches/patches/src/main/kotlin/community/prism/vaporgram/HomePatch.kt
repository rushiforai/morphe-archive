package community.prism.vaporgram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.string
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private val home = "L${PACKAGE.replace('.', '/')}/ui/activities/extra/HomePageActivity;"
private val tabs = mapOf("Photo" to 0x7f0802a1, "Video" to 0x7f0802a7, "GIF" to 0x7f08029e)
private val backgrounds = mapOf(
    "Twilight" to 0xFF352955.toInt(),
    "Midnight" to 0xFF101523.toInt(),
    "Teal" to 0xFF008080.toInt(),
    "Plum" to 0xFF652E55.toInt()
)

private object InitialTab : Fingerprint(
    definingClass = home, name = "onCreate", isStatic = false,
    parameters = listOf("Landroid/os/Bundle;"), returnType = "V",
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_SUPER, name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"), returnType = "V"),
        string("state_selected_tab"),
        literal(tabs.getValue("Photo")),
        methodCall(smali = "Landroid/os/BaseBundle;->getInt(Ljava/lang/String;I)I"),
        fieldAccess(opcode = Opcode.IPUT, definingClass = home, type = "I")
    )
)

internal val tabHook = patch {
    dependsOn(prismExtension)
    execute {
        val match = InitialTab.matchAll(1..1).single()
        val code = checkNotNull(match.method.implementation).instructions
        val field = (code[match.instructionMatches.last().index] as ReferenceInstruction).reference as FieldReference
        // Read preferences after attachment, before the app restores a saved tab.
        match.method.addInstructions(match.instructionMatches.first().index + 1, """
            invoke-static {p0}, $PRISM->tab(Landroid/content/Context;)I
            move-result t0
            iput t0, p0, $home->${field.name}:I
        """.trimIndent())
    }
}

@Suppress("unused")
val startupTab = patch(
    name = "Choose startup tab",
    description = "Open Photo, Video or GIF on a fresh launch. Restored sessions keep their selected tab.",
    default = false
) {
    compatibleWith(vaporgram)
    dependsOn(tabHook)
    val tab by stringOption(
        key = "startupTab", title = "Startup tab", default = "Video",
        values = tabs.keys.associateWith { it }, required = true
    )
    execute {
        requireSupportedVersion()
        setFallback("defaultTab", tabs.getValue(requireNotNull(tab)))
    }
}

private object WallpaperLoader : Fingerprint(
    definingClass = home,
    isStatic = false,
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(
        methodCall(smali = "Ljava/util/Random;->nextInt(I)I"),
        methodCall(smali = "Lcom/bumptech/glide/RequestManager;->asGif()Lcom/bumptech/glide/RequestBuilder;"),
        literal(720),
        methodCall(smali = "Lcom/bumptech/glide/RequestBuilder;->into(Landroid/widget/ImageView;)" +
            "Lcom/bumptech/glide/request/target/ViewTarget;")
    )
)

internal val wallpaperHook = patch {
    dependsOn(prismExtension)
    execute {
        val method = WallpaperLoader.matchAll(1..1).single().method
        method.addInstructions(0, """
            invoke-static {p0}, $PRISM->background(Landroid/app/Activity;)Z
            move-result t0
            if-eqz t0, :original
            return-void
            :original
        """.trimIndent())
    }
}

@Suppress("unused")
val solidHome = patch(
    name = "Solid home background",
    description = "Replace the randomized home GIF with a solid color. Editor previews remain animated.",
    default = false
) {
    compatibleWith(vaporgram)
    dependsOn(wallpaperHook)
    val color by stringOption(
        key = "homeColor", title = "Home color", default = "Twilight",
        values = backgrounds.keys.associateWith { it }, required = true
    )
    execute {
        requireSupportedVersion()
        setFallback("defaultColor", backgrounds.getValue(requireNotNull(color)))
    }
}
