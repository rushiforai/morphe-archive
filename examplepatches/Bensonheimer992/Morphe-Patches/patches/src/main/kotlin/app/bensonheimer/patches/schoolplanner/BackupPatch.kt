package app.bensonheimer.patches.schoolplanner

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val BACKUP = "Ldaldev/android/gradehelper/backup/"
private const val SCREEN = "${BACKUP}BackupActivity;"
private const val WORKER = "${BACKUP}workers/DriveRestoreWorker;"
private const val UI = "Lapp/bensonheimer/backup/PlannerBackup"
private const val FILES = "Lapp/bensonheimer/backup/BackupFiles;"
private const val STRING = "Ljava/lang/String;"
private const val FILE = "Ljava/io/File;"
private const val CONTEXT = "Landroid/content/Context;"
private const val PARAMETERS = "Landroidx/work/WorkerParameters;"

@Suppress("unused")
val localAndWebDavBackupPatch = patch(
    name = "Local and WebDAV backups",
    description = "Adds local file backups and automatic one-way WebDAV sync. Choose a WebDAV folder, a sender or a read-only receiver, " +
        "a background interval and whether to upload after edits. Receiving replaces local data.",
    default = false
) {
    compatibleWith(schoolPlanner)
    extendWith("school-planner-backup.mpe")

    execute {
        val create = Fingerprint(
            definingClass = SCREEN, name = "onCreate", parameters = listOf("Landroid/os/Bundle;"),
            filters = listOf(
                fieldAccess(SCREEN, "j0", "Lxi/c;", Opcode.IPUT_OBJECT),
                methodCall(SCREEN, "C1"), opcode(Opcode.RETURN_VOID, MatchAfterImmediately())
            )
        ).match()
        val result = Fingerprint(
            definingClass = SCREEN, name = "onActivityResult",
            parameters = listOf("I", "I", "Landroid/content/Intent;"),
            filters = listOf(methodCall("Landroidx/fragment/app/m;", "onActivityResult"))
        ).match()
        val model = Fingerprint(
            definingClass = "Ldi/r;", name = "y", returnType = "Z",
            filters = listOf(string("folder_id"), methodCall("Lu7/q0;", "d"),
                fieldAccess("Ldi/r;", "i", "Landroidx/lifecycle/n0;", Opcode.IGET_OBJECT))
        ).match()
        val realm = Fingerprint(
            definingClass = "Lio/realm/z0;", name = "n1",
            parameters = emptyList(), returnType = "Lio/realm/z0;"
        ).match()
        Fingerprint(
            definingClass = "Llk/p;", name = "a", parameters = listOf(CONTEXT),
            filters = listOf(string("planner-db.realm"))
        ).match()
        Fingerprint(
            definingClass = "Lio/realm/a;", name = "s0", returnType = "Lio/realm/internal/OsSharedRealm;"
        ).match()
        Fingerprint(
            definingClass = "Lio/realm/internal/OsSharedRealm;", name = "writeCopy", parameters = listOf(FILE, "[B")
        ).match()
        val worker = Fingerprint(
            definingClass = WORKER, name = "a", parameters = listOf("Ltm/e;"),
            filters = listOf(string("folder_id"), methodCall("Landroidx/work/b;", "f"),
                opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()), string("drive-restore"))
        ).match()
        val download = Fingerprint(
            definingClass = WORKER, name = "h", parameters = listOf(STRING, FILE, "Ltm/e;"),
            filters = listOf(string("backup-db.realm"), methodCall("Ldi/t;", "c"))
        ).match()

        // These helpers supply the screen theme and its Material bottom sheets.
        Fingerprint(
            definingClass = SCREEN, name = "j2",
            filters = listOf(methodCall(SCREEN, "p2"), methodCall("Lzi/x;", "o"))
        ).match()
        Fingerprint(
            definingClass = SCREEN, name = "D2", parameters = listOf(STRING),
            filters = listOf(methodCall("Li8/a;", "<init>"), methodCall("Lg8/c;", "show"))
        ).match()
        for (factory in listOf("i2", "C2")) {
            Fingerprint(
                definingClass = SCREEN, name = factory, parameters = listOf(SCREEN), returnType = "Lg8/c;",
                filters = listOf(methodCall("Ll8/a;", "b"))
            ).match()
        }
        create.classDef.addBackupUi()
        create.classDef.interfaces.add("$UI\$Host;")
        create.method.addInstructions(create.instructionMatches.last().index, """
            iget-object v0, p0, $SCREEN->j0:Lxi/c;
            iget-object v0, v0, Lxi/c;->j:Landroidx/appcompat/widget/LinearLayoutCompat;
            invoke-static {p0, v0}, $UI;->attach(Landroid/app/Activity;Landroid/view/ViewGroup;)V
        """)
        result.method.addInstructions(result.instructionMatches.first().index + 1, """
            invoke-static {p0, p1, p2, p3}, $UI;->result(Landroid/app/Activity;IILandroid/content/Intent;)V
        """)

        // Use the same configuration as the live planner. The extension opens and
        // closes this thread-confined Realm on its export thread.
        create.classDef.addMethod("openPlanner", returnType = "$UI\$Snapshot;", smali = """
            invoke-static {}, Lio/realm/z0;->n1()Lio/realm/z0;
            move-result-object v0
            return-object v0
        """)
        realm.classDef.interfaces.add("$UI\$Snapshot;")
        realm.classDef.addMethod("writeSnapshot", parameters = listOf(FILE), smali = """
            invoke-virtual {p0}, Lio/realm/a;->s0()Lio/realm/internal/OsSharedRealm;
            move-result-object v0
            const/4 v1, 0x0
            invoke-virtual {v0, p1, v1}, Lio/realm/internal/OsSharedRealm;->writeCopy(${FILE}[B)V
            return-void
        """)

        addWebDavSync(realm.classDef)
        addWebDavFolders()

        // Submit a separate request to the same WorkManager and LiveData that
        // the activity already observes. Never mutate the Drive folder or login state.
        create.classDef.addMethod("restorePlanner", parameters = listOf(STRING), smali = """
            invoke-direct {p0}, $SCREEN->r2()Ldi/r;
            move-result-object v0
            invoke-virtual {v0, p1}, Ldi/r;->restoreFile($STRING)V
            return-void
        """)
        model.classDef.addMethod("restoreFile", parameters = listOf(STRING), smali = """
            new-instance v0, Landroidx/work/b${'$'}a;
            invoke-direct {v0}, Landroidx/work/b${'$'}a;-><init>()V
            const-string v1, "folder_id"
            invoke-virtual {v0, v1, p1}, Landroidx/work/b${'$'}a;->b(${STRING}Ljava/lang/Object;)Landroidx/work/b${'$'}a;
            invoke-virtual {v0}, Landroidx/work/b${'$'}a;->a()Landroidx/work/b;
            move-result-object v0
            new-instance v1, Lu7/a0${'$'}a;
            const-class v2, $WORKER
            invoke-direct {v1, v2}, Lu7/a0${'$'}a;-><init>(Ljava/lang/Class;)V
            invoke-virtual {v1, v0}, Lu7/r0${'$'}a;->m(Landroidx/work/b;)Lu7/r0${'$'}a;
            invoke-virtual {v1}, Lu7/r0${'$'}a;->b()Lu7/r0;
            move-result-object v1
            invoke-virtual {p0}, Landroidx/lifecycle/a;->i()Landroid/app/Application;
            move-result-object v0
            invoke-static {v0}, Lu7/q0;->h($CONTEXT)Lu7/q0;
            move-result-object v0
            invoke-virtual {v0, v1}, Lu7/q0;->d(Lu7/r0;)Lu7/b0;
            iget-object v0, p0, Ldi/r;->i:Landroidx/lifecycle/n0;
            invoke-virtual {v1}, Lu7/r0;->a()Ljava/util/UUID;
            move-result-object v1
            invoke-virtual {v0, v1}, Landroidx/lifecycle/n0;->p(Ljava/lang/Object;)V
            return-void
        """)

        // Without Google sign-in there is no Drive worker factory. WorkManager
        // falls back to this constructor. Local jobs never touch the Drive client.
        worker.classDef.addMethod("<init>", listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
            parameters = listOf(CONTEXT, PARAMETERS), smali = """
            invoke-direct {p0, p1, p2}, Landroidx/work/CoroutineWorker;-><init>($CONTEXT$PARAMETERS)V
            invoke-static {}, Ljava/util/concurrent/Executors;->newSingleThreadExecutor()Ljava/util/concurrent/ExecutorService;
            move-result-object v0
            invoke-static {v0}, Lpn/t1;->c(Ljava/util/concurrent/ExecutorService;)Lpn/r1;
            move-result-object v0
            iput-object v0, p0, $WORKER->h:Lpn/r1;
            return-void
        """)
        val id = worker.instructionMatches[2].getInstruction<OneRegisterInstruction>().registerA
        val directory = worker.instructionMatches.last()
        val path = directory.getInstruction<OneRegisterInstruction>().registerA
        worker.method.replaceInstruction(directory.index, "invoke-static {v$id}, $FILES->directory($STRING)$STRING")
        worker.method.addInstructions(directory.index + 1, "move-result-object v$path")
        download.method.addInstructions(0, """
            invoke-static {p1}, $FILES->isLocal($STRING)Z
            move-result v0
            if-eqz v0, :drive
            invoke-static {p2}, $FILES->claim($FILE)$FILE
            move-result-object v0
            return-object v0
        """, ExternalLabel("drive", 0))
    }
}

private const val VIEW = "Landroid/view/View;"
private const val DIALOG = "Landroid/app/Dialog;"
private const val FIELD = "Lcom/google/android/material/textfield/TextInputLayout;"

// Use build 720's own Material Dialogs implementation and card tint, including
// the user's chosen palette. Only the backup activity gets these entry points.
private fun MutableClass.addBackupUi() {
    addMethod("tintBackupRow", parameters = listOf(VIEW), smali = """
        invoke-direct {p0}, $SCREEN->p2()I
        move-result v0
        invoke-static {p1, v0}, Lzi/x;->o(${VIEW}I)V
        return-void
    """)
    addMethod("configureBackupField", parameters = listOf(VIEW, STRING, STRING, "Z"), smali = """
        check-cast p1, $FIELD
        invoke-virtual {p1, p2}, $FIELD->setHint(Ljava/lang/CharSequence;)V
        invoke-virtual {p1, p3}, $FIELD->setHelperText(Ljava/lang/CharSequence;)V
        if-eqz p4, :done
        const/4 v0, 0x1
        invoke-virtual {p1, v0}, $FIELD->setEndIconMode(I)V
        :done
        return-void
    """)
    addMethod("backupFieldError", parameters = listOf(VIEW, STRING), smali = """
        check-cast p1, $FIELD
        invoke-virtual {p1, p2}, $FIELD->setError(Ljava/lang/CharSequence;)V
        return-void
    """)
    addMethod("backupError", parameters = listOf(STRING), smali = """
        invoke-direct {p0, p1}, $SCREEN->D2($STRING)V
        return-void
    """)
    addMethod("backupProgress", parameters = listOf("Z"), returnType = DIALOG, smali = """
        if-eqz p1, :export
        invoke-static {p0}, $SCREEN->C2($SCREEN)Lg8/c;
        move-result-object v0
        return-object v0
        :export
        invoke-static {p0}, $SCREEN->i2($SCREEN)Lg8/c;
        move-result-object v0
        return-object v0
    """)
    // PlannersActivity.K2 uses the floating Material dialog for text entry.
    // Its window wraps the scrollable content instead of filling the display
    // like the backup sheet. Keep the original sheet for confirmations.
    addMethod("backupSheet", parameters = listOf(STRING, STRING, VIEW, STRING), returnType = DIALOG, smali = """
        if-eqz p3, :sheet
        new-instance v0, Lg8/c;
        const/4 v1, 0x0
        const/4 v2, 0x2
        invoke-direct {v0, p0, v1, v2, v1}, Lg8/c;-><init>(${CONTEXT}Lg8/a;ILkotlin/jvm/internal/k;)V
        goto :style
        :sheet
        new-instance v0, Lg8/c;
        new-instance v1, Li8/a;
        sget-object v2, Lg8/b;->b:Lg8/b;
        invoke-direct {v1, v2}, Li8/a;-><init>(Lg8/b;)V
        invoke-direct {v0, p0, v1}, Lg8/c;-><init>(${CONTEXT}Lg8/a;)V
        :style
        const/4 v1, 0x0
        const v2, 0x7f07005b
        invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v2
        invoke-virtual {v0, v1, v2}, Lg8/c;->d(Ljava/lang/Float;Ljava/lang/Integer;)Lg8/c;
        invoke-virtual {v0, v1, p1}, Lg8/c;->C(Ljava/lang/Integer;Ljava/lang/String;)Lg8/c;
        if-nez p3, :form
        invoke-virtual {v0, v1, p2, v1}, Lg8/c;->r(Ljava/lang/Integer;Ljava/lang/CharSequence;Lcn/k;)Lg8/c;
        goto :buttons
        :form
        move-object v2, p3
        const/4 v3, 0x1
        const/4 v4, 0x0
        const/4 v5, 0x0
        const/4 v6, 0x0
        invoke-static/range {v0 .. v6}, Ll8/a;->a(Lg8/c;Ljava/lang/Integer;Landroid/view/View;ZZZZ)Lg8/c;
        :buttons
        const v2, 0x7f14018a
        invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v2
        invoke-virtual {v0, v2, v1, v1}, Lg8/c;->t(Ljava/lang/Integer;Ljava/lang/CharSequence;Lcn/k;)Lg8/c;
        invoke-virtual {v0, v1, p4, v1}, Lg8/c;->z(Ljava/lang/Integer;Ljava/lang/CharSequence;Lcn/k;)Lg8/c;
        return-object v0
    """)
}
