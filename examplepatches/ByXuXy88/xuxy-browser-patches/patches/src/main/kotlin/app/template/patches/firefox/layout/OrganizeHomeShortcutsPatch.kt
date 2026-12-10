package app.template.patches.firefox.layout

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.firefox.shared.concreteMethod
import app.template.patches.firefox.shared.methodRef
import app.template.patches.firefox.shared.firefoxClass
import app.template.patches.firefox.shared.params
import app.template.patches.firefox.shared.readClass
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val HOME = "Lorg/mozilla/fenix/home/HomeFragment;"
private const val TOP_SITES = "Lorg/mozilla/fenix/home/topsites/TopSitesKt;"
private const val CONTROLLER = "Lorg/mozilla/fenix/home/topsites/controller/DefaultTopSiteController;"
private const val SITE = "Lmozilla/components/feature/top/sites/TopSite;"
private const val EXTENSION = "Lapp/template/extension/firefoxdials/FirefoxDials;"

@Suppress("unused")
val firefoxDialsPatch = bytecodePatch(
    name = "Organize home shortcuts",
    description = "Adds folders with native folder icons and persistent ordering to Firefox's native home shortcuts. " +
        "Long press a pinned shortcut and choose Edit to organize it. " +
        "Original shortcuts and bookmarks are not rewritten.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)
    extendWith("extensions/firefoxdials.mpe")

    execute {
        addFolderGlyph()
        val home = concreteMethod(HOME, "onViewCreated", listOf("Landroid/view/View;", "Landroid/os/Bundle;"))
        val gridCaller = concreteMethod(TOP_SITES, "TopSites", listOf(
            "Lorg/mozilla/fenix/home/topsites/TopSiteState;",
            "Lorg/mozilla/fenix/home/topsites/interactor/TopSiteInteractor;",
            "Lkotlin/jvm/functions/Function0;", "Lkotlin/jvm/functions/Function0;",
            "Landroidx/compose/runtime/Composer;", "I",
        ))
        val gridInvoke = gridCaller.implementation!!.instructions.withIndex().singleOrNull { (_, insn) ->
            val ref = insn.methodRef()
            insn.opcode == Opcode.INVOKE_STATIC_RANGE && ref?.definingClass == TOP_SITES &&
                ref.name == "TopSites" && ref.parameterTypes.firstOrNull()?.toString() == "Ljava/util/List;" &&
                ref.parameterTypes.size == 18 && ref.returnType == "V"
        } ?: throw PatchException("Expected one native Firefox home shortcut grid invocation.")
        val listRegister = (gridInvoke.value as RegisterRangeInstruction).startRegister
        val actions = listOf("Edit", "Remove", "Select")
        val methods = actions.map { kind ->
            val name = if (kind == "Select") "handleSelectTopSite" else "handle${kind}TopSiteClicked"
            val params = if (kind == "Select") listOf(SITE, "I") else listOf(SITE)
            concreteMethod(CONTROLLER, name, params).also {
                if (it.returnType != "V" || it.implementation!!.registerCount <= params.size + 1)
                    throw PatchException("$name no longer has the expected return type or free register.")
            }
        }
        if (home.returnType != "V" || home.implementation!!.registerCount <= 3 ||
            listRegister >= 256)
            throw PatchException("Firefox home shortcut register layout has changed.")

        home.addInstructionsChecked(
            0,
            """
                invoke-virtual/range { p1 .. p1 }, Landroid/view/View;->getContext()Landroid/content/Context;
                move-result-object v0
                invoke-static { v0 }, $EXTENSION->initialize(Landroid/content/Context;)V
            """,
        )
        // Project inside the caller's restart scope. Do not overwrite the renderer's input
        // inside its own scope: that scope would capture the projection and lose hidden children.
        gridCaller.addInstructionsAtControlFlowLabelChecked(
            gridInvoke.index,
            """
                invoke-static/range { v$listRegister .. v$listRegister }, $EXTENSION->project(Ljava/util/List;)Ljava/util/List;
                move-result-object v$listRegister
            """,
        )
        methods.zip(actions).forEach { (method, kind) ->
            // The false path falls through to Firefox's original implementation.
            method.addInstructionsChecked(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $EXTENSION->on$kind(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                    :original
                    nop
                """,
            )
        }
    }
}

private const val FAVICON = "Lorg/mozilla/fenix/compose/FaviconKt;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val MODIFIER = "Landroidx/compose/ui/Modifier;"
private const val SHAPE = "Landroidx/compose/ui/graphics/Shape;"
private const val URL_FAVICON = "Favicon-RfXq3Jk"
private const val DRAWABLE_FAVICON = "Favicon-DzVHIIc"

private fun BytecodePatchContext.addFolderGlyph() {
    val type = firefoxClass(TOP_SITES)
    val favicon = type.methods.singleOrNull { method ->
        method.name.startsWith("TopSiteFavicon-") &&
            method.params() == listOf(SITE, "F", COMPOSER, "I") && method.returnType == "V"
    } ?: throw PatchException("Expected one native Firefox shortcut favicon renderer.")
    val drawable = readClass(FAVICON).methods.singleOrNull {
        it.name == DRAWABLE_FAVICON && it.params() == listOf("I", "F", MODIFIER, SHAPE, COMPOSER, "I") &&
            it.returnType == "V"
    } ?: throw PatchException("Firefox drawable favicon compositor is missing.")
    val body = favicon.implementation ?: throw PatchException("Firefox favicon renderer has no bytecode.")
    val original = body.instructions.withIndex().singleOrNull { (_, insn) ->
        val ref = insn.methodRef()
        insn.opcode == Opcode.INVOKE_STATIC_RANGE && ref?.definingClass == FAVICON &&
            ref.name == URL_FAVICON && ref.parameterTypes.map(CharSequence::toString) == listOf(
                "Ljava/lang/String;", "F", MODIFIER, "Z", "Ljava/lang/String;", SHAPE, COMPOSER, "I", "I",
            ) && ref.returnType == "V"
    } ?: throw PatchException("Expected one native Firefox URL favicon invocation.")
    val af = original.value as RegisterRangeInstruction
    val finish = body.instructions.getOrNull(original.index + 1)
        ?: throw PatchException("Firefox URL favicon no longer finishes a Compose group.")
    val end = finish.methodRef()
    if (body.registerCount != 15 || af.startRegister != 1 || af.registerCount != 9 ||
        finish.opcode != Opcode.INVOKE_VIRTUAL || end?.definingClass != "Landroidx/compose/runtime/GapComposer;" ||
        end.name != "end" || end.parameterTypes.map(CharSequence::toString) != listOf("Z"))
        throw PatchException("Firefox shortcut favicon register or Compose group layout changed.")
    favicon.requireNoBranchTargetAt(original.index, "choosing a local folder favicon")
    // v1 is the URL, v2 the size, v3 the modifier and v7 the composer in the stock call.
    // Replace only virtual folders' render path. Ordinary websites still use the untouched
    // stock URL compositor, including the default Firefox cache and placeholder.
    favicon.addInstructionsWithLabelsChecked(
        original.index,
        """
            invoke-static { p0 }, $EXTENSION->folderIconResource(Ljava/lang/Object;)I
            move-result v0
            if-eqz v0, :website
            move v1, v0
            const/4 v4, 0x0
            move-object v5, v7
            const/4 v6, 0x0
            invoke-static/range { v1 .. v6 }, $FAVICON->${drawable.name}(IF$MODIFIER$SHAPE${COMPOSER}I)V
            goto :end_group
        """,
        ExternalLabel("website", original.value),
        ExternalLabel("end_group", finish),
    )
}

