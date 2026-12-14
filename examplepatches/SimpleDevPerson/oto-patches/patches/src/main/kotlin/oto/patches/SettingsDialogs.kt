package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch

private const val BRIDGE = "Loto/settings/OtoDialogs;"
private const val SPEC = "Loto/settings/OtoDialogs\$Spec;"
private const val BUILDER = "Lιܴ;"
private const val BASE_BUILDER = "Lρ́;"
private const val PARAMS = "La߬;"
private const val NATIVE_DIALOG = "La߰;"
private const val CONTROLLER = "La߯;"
private const val STYLE = "Leؕ;"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val TEXT = "Ljava/lang/CharSequence;"
private const val BUTTON = "$CONTROLLER->â(I${TEXT}Landroid/content/DialogInterface\$OnClickListener;)V"
private const val CREATE = "$BASE_BUILDER->ã()$NATIVE_DIALOG"

internal val settingsDialogs = patch {
    extendWith("extensions/settings.mpe")
    execute {
        method("stile dei popup di Oto", "Lć;", "ạ()$BUILDER",
            "$BUILDER-><init>(Landroid/content/Context;I)V", "$BUILDER->â:$DRAWABLE", "$STYLE->à(IF)I")
        method("titolo, contenuto e azioni del popup di Oto", BASE_BUILDER, "ã()$NATIVE_DIALOG",
            "$BASE_BUILDER->á:Ljava/lang/Object;", "$PARAMS->ã:$TEXT", "$PARAMS->a̅:$TEXT",
            "$PARAMS->ă:$TEXT", "$PARAMS->ä:$TEXT", "$PARAMS->a̎:Landroid/view/View;", BUTTON)
        method("bottoni del popup di Oto", NATIVE_DIALOG, "onCreate(Landroid/os/Bundle;)V", "$NATIVE_DIALOG->ä:$CONTROLLER")
        method("azione neutra del popup di Oto", CONTROLLER, "â(I${TEXT}Landroid/content/DialogInterface\$OnClickListener;)V",
            "$CONTROLLER->ȁ:$TEXT")
        val create = method("collegamento ai popup nativi", BRIDGE,
            "createNative(Landroid/content/Context;${DRAWABLE}IF$SPEC)Landroid/app/Dialog;")
        val stub = create.implementation!!.instructions.size
        create.addInstructions(0, """
            new-instance t0, $STYLE
            invoke-direct {t0, p0}, $STYLE-><init>(Landroid/content/Context;)V
            invoke-virtual {t0, p2, p3}, $STYLE->à(IF)I
            move-result p2
            iput p2, p4, $SPEC->surface:I
            invoke-virtual {p1, p2}, $DRAWABLE->setTint(I)V
            new-instance t0, $BUILDER
            const p2, 0x7f150260
            invoke-direct {t0, p0, p2}, $BUILDER-><init>(Landroid/content/Context;I)V
            iput-object p1, t0, $BUILDER->â:$DRAWABLE
            iget-object p1, t0, $BASE_BUILDER->á:Ljava/lang/Object;
            check-cast p1, $PARAMS
            iget-object p0, p4, $SPEC->title:Ljava/lang/String;
            iput-object p0, p1, $PARAMS->ã:$TEXT
            iget-object p0, p4, $SPEC->message:Ljava/lang/String;
            iput-object p0, p1, $PARAMS->a̅:$TEXT
            iget-object p0, p4, $SPEC->content:Landroid/view/View;
            iput-object p0, p1, $PARAMS->a̎:Landroid/view/View;
            iget-object p0, p4, $SPEC->negative:Ljava/lang/String;
            iput-object p0, p1, $PARAMS->ä:$TEXT
            iget-object p0, p4, $SPEC->positive:Ljava/lang/String;
            iput-object p0, p1, $PARAMS->ă:$TEXT
            invoke-virtual {t0}, $CREATE
            move-result-object t0
            iget-object p0, p4, $SPEC->neutral:Ljava/lang/String;
            if-eqz p0, :done
            iget-object p1, t0, $NATIVE_DIALOG->ä:$CONTROLLER
            const/4 p2, -0x3
            const/4 p3, 0x0
            invoke-virtual {p1, p2, p0, p3}, $BUTTON
            :done
            return-object t0
        """)
        create.removeInstructions(create.implementation!!.instructions.size - stub, stub)
    }
}
