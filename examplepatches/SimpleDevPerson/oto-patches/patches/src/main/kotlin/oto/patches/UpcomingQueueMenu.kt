package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.smali.ExternalLabel

private const val MENU = "Lcom/piyush/music/dialogs/bottomsheet/menu/MediaItemMenuDialog;"
private const val VIEW_MODEL = "Lcom/piyush/music/activities/main/MainActivityViewModel;"
private const val ACTIONS = "Ljִ;->ã:Ljava/util/List;"
private const val LABEL = "Landroid/content/res/Resources;->getString(I)Ljava/lang/String;"
private const val RUNTIME = "Loto/queue/QueueMenu;"

internal fun addUpcomingMenu() {
    val menu = method("menu dei brani in coda", MENU, "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V",
        ACTIONS, "$ROW->getSong()$SONG", "$MENU->ḁ:Landroid/os/Parcelable;")
    val queueActions = menu.reference("lista delle azioni per QueueSong", ACTIONS, 2, 3)
    menu.addInstructions(queueActions + 1, """
        invoke-static {v2, v0}, $RUNTIME->actions(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
        move-result-object v2
    """)

    val row = method("testo della voce del menu", "Lі⵿;", "à(Lо̸;Ljava/lang/Object;)V",
        LABEL, "Ljֲ;->â:I")
    row.replaceInstruction(row.reference("risoluzione del testo nel menu", LABEL),
        "invoke-static {v0, p2}, $RUNTIME->label(Landroid/content/res/Resources;I)Ljava/lang/String;")

    val action = method("azione del menu brano", VIEW_MODEL, "ā(Landroid/os/Parcelable;I)V",
        "Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;", "Lι͍;->a̿(Ljava/lang/Object;)V")
    action.addInstructions(0, """
        invoke-static {p1, p2}, $RUNTIME->handle(Ljava/lang/Object;I)Z
        move-result v0
        if-eqz v0, :original
        return-void
    """, ExternalLabel("original", action.implementation!!.instructions.first()))
}
