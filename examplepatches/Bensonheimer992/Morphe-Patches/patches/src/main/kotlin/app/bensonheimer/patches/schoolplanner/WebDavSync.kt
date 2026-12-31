package app.bensonheimer.patches.schoolplanner

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val APPLICATION = "Ldaldev/android/gradehelper/utilities/MyApplication;"
private const val REALM = "Lio/realm/z0;"
private const val TRANSACTION = "Lio/realm/z0\$b;"
private const val RUNNER = "Lio/realm/z0\$a;"
private const val BUILDER = "Lio/realm/i1\$a;"
private const val SYNC = "Lapp/bensonheimer/backup/PlannerSync;"
private const val DATA = "Lapp/bensonheimer/backup/PlannerData"
private const val DATABASE = "$DATA\$Database;"
private const val CLASS = "Ljava/lang/Class;"
private const val TEXT = "Ljava/lang/String;"

internal fun addWebDavSync(realm: MutableClass) {
    val application = Fingerprint(
        definingClass = APPLICATION, name = "onCreate", parameters = emptyList(),
        filters = listOf(methodCall(REALM, "v1"), methodCall(REALM, "n1"),
            methodCall(APPLICATION, "z"), opcode(Opcode.RETURN_VOID))
    ).match()
    val foreground = Fingerprint(
        definingClass = "Lxk/f;", name = "onStart", parameters = listOf("Landroidx/lifecycle/b0;"),
        filters = listOf(methodCall("Lpk/d0;", "b"))
    ).match()
    Fingerprint(definingClass = "Lpk/f0;", name = "W", parameters = listOf(TEXT),
        filters = listOf(string("pref_selected_planner_id"))).match()

    // All app transactions in build 720 use this runner, including read queries.
    // Mark just the writes, including cascading deletes and the batch event update.
    val callbacks = Fingerprint(interfaces = listOf(TRANSACTION), name = "a",
        parameters = listOf(REALM), returnType = "V").matchAll(80..80)
    val writes = callbacks.filter { callback ->
        callback.method.implementation!!.instructions.any { instruction ->
            val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@any false
            when (call.definingClass) {
                REALM -> call.name == "e1" || call.name == "f1"
                "Lio/realm/v1;" -> call.name == "d"
                "Lio/realm/s1;" -> call.name == "x0"
                "Lok/l;" -> call.name == "F0"
                "Lok/j;", "Lok/o;", "Lok/t;" -> call.name == "G0" && call.returnType == "V"
                "Lpk/s;" -> call.name == "o"
                else -> false
            }
        }
    }
    check(writes.size == 65) { "Unexpected School Planner mutation callbacks: ${writes.size}" }
    writes.forEach { it.addReadOnlyResult() }
    val runner = Fingerprint(
        definingClass = RUNNER, name = "run", parameters = emptyList(),
        filters = listOf(methodCall(REALM, "beginTransaction"),
            fieldAccess(RUNNER, "b", TRANSACTION, Opcode.IGET_OBJECT),
            methodCall(TRANSACTION, "a"), methodCall(REALM, "B"))
    ).match()
    val commit = runner.instructionMatches.last().index
    runner.method.replaceInstruction(commit, "iget-object v1, p0, $RUNNER->b:$TRANSACTION")
    runner.method.addInstructions(commit + 1, """
        invoke-static {v0, v1}, $SYNC->finishTransaction(${DATABASE}Ljava/lang/Object;)V
    """)

    val invoke = runner.instructionMatches[2].index
    runner.method.addInstructions(invoke, """
        invoke-static {v0, v1}, $SYNC->rejectEdit(${DATABASE}Ljava/lang/Object;)Z
        move-result v2
        if-nez v2, :skip
    """, ExternalLabel("skip", invoke + 1))

    application.classDef.addSyncHost()
    realm.addSyncDatabase()
    application.method.addInstructions(application.instructionMatches.last().index, """
        invoke-static {p0}, $SYNC->start(Landroid/app/Application;)V
    """)
    foreground.method.addInstructions(0, "invoke-static {}, $SYNC->onOpen()V")

    resourceXml("AndroidManifest.xml").use { manifest ->
        manifest.root.children("application").single().appendChild("service") {
            setAttribute("android:name", "app.bensonheimer.backup.PlannerSync")
            setAttribute("android:permission", "android.permission.BIND_JOB_SERVICE")
            setAttribute("android:exported", "true")
        }
    }
}

// These callbacks normally resume their coroutine *before* committing Realm.
// Complete it with the same no-change value as a failed write, rather than
// returning a new ID for an object that will never exist on this receiver.
private fun Match.addReadOnlyResult() {
    classDef.interfaces.add("$DATA\$Edit;")
    if (classDef.type == "Lpk/r;") { // Fire-and-forget batch, no continuation.
        classDef.addMethod("rejectEdit", smali = "return-void")
        return
    }
    val continuation = classDef.fields.single { it.type == "Ltm/e;" }
    val refs = method.implementation!!.instructions.mapNotNull {
        (it as? ReferenceInstruction)?.reference?.toString()
    }
    val result = when {
        refs.any { it.startsWith("Ljava/lang/Boolean;->") } ->
            "sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
        "Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;" in refs -> """
            const/4 v0, 0x0
            invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
        """
        "Lom/n0;->a:Lom/n0;" in refs -> "sget-object v0, Lom/n0;->a:Lom/n0;"
        "Lpm/v;->m()Ljava/util/List;" in refs -> """
            invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
            move-result-object v0
        """
        "Lpm/n;->a1([Ljava/lang/Long;)[J" in refs -> """
            const/4 v0, 0x0
            new-array v0, v0, [J
        """
        else -> "const/4 v0, 0x0" // Nullable insert ID or updated object.
    }
    classDef.addMethod("rejectEdit", smali = """
        $result
        iget-object v1, p0, ${classDef.type}->${continuation.name}:Ltm/e;
        invoke-interface {v1, v0}, Ltm/e;->resumeWith(Ljava/lang/Object;)V
        return-void
    """)
}

private fun MutableClass.addSyncHost() {
    interfaces.add("$DATA\$Host;")
    // Only the pinned schema is valid for sync. Do not run migration callbacks
    // on a remote file. Older user-selected imports use the original worker.
    addMethod("openDatabase", parameters = listOf("Ljava/io/File;"), returnType = DATABASE, smali = """
        if-nez p1, :remote
        invoke-static {}, $REALM->n1()$REALM
        move-result-object v0
        return-object v0
        :remote
        new-instance v0, $BUILDER
        invoke-direct {v0}, $BUILDER-><init>()V
        const-wide/16 v1, 0x5
        invoke-virtual {v0, v1, v2}, $BUILDER->f(J)$BUILDER
        invoke-virtual {p1}, Ljava/io/File;->getParentFile()Ljava/io/File;
        move-result-object v1
        invoke-virtual {v0, v1}, $BUILDER->b(Ljava/io/File;)$BUILDER
        invoke-virtual {p1}, Ljava/io/File;->getName()$TEXT
        move-result-object v1
        invoke-virtual {v0, v1}, $BUILDER->e($TEXT)$BUILDER
        invoke-virtual {v0}, $BUILDER->a()Lio/realm/i1;
        move-result-object v0
        invoke-static {v0}, $REALM->p1(Lio/realm/i1;)$REALM
        move-result-object v0
        return-object v0
    """)
    addMethod("selectedPlanner", returnType = TEXT, smali = """
        invoke-virtual {p0}, $APPLICATION->s()Lpk/f0;
        move-result-object v0
        invoke-virtual {v0}, Lpk/f0;->I()$TEXT
        move-result-object v0
        return-object v0
    """)
    addMethod("selectPlanner", parameters = listOf(TEXT), smali = """
        invoke-virtual {p0}, $APPLICATION->s()Lpk/f0;
        move-result-object v0
        invoke-virtual {v0, p1}, Lpk/f0;->W($TEXT)V
        return-void
    """)
}

private fun MutableClass.addSyncDatabase() {
    interfaces.add(DATABASE)
    addMethod("revision", returnType = "J", smali = """
        invoke-virtual {p0}, Lio/realm/a;->s0()Lio/realm/internal/OsSharedRealm;
        move-result-object v0
        invoke-virtual {v0}, Lio/realm/internal/OsSharedRealm;->getVersionID()Lio/realm/internal/OsSharedRealm${'$'}a;
        move-result-object v1
        iget-wide v0, v1, Lio/realm/internal/OsSharedRealm${'$'}a;->a:J
        return-wide v0
    """)
    // The 13 non-embedded models in DefaultRealmModuleMediator.p, planner first.
    // Embedded records must be copied through their parents.
    val models = "laefghjknorst"
    addMethod("models", returnType = "[$CLASS", smali = buildString {
        appendLine("const/16 v0, ${models.length}")
        appendLine("new-array v0, v0, [$CLASS")
        models.forEachIndexed { index, type ->
            appendLine("const-class v1, Lok/$type;")
            appendLine("const/16 v2, $index")
            appendLine("aput-object v1, v0, v2")
        }
        appendLine("return-object v0")
    })
    addMethod("plannerId", parameters = listOf("Ljava/lang/Object;"), returnType = TEXT, smali = """
        check-cast p1, Lok/l;
        invoke-virtual {p1}, Lok/l;->b()$TEXT
        move-result-object v0
        return-object v0
    """)
    val query = """
        invoke-virtual {p0, p1}, $REALM->w1($CLASS)Lio/realm/RealmQuery;
        move-result-object v0
        invoke-virtual {v0}, Lio/realm/RealmQuery;->j()Lio/realm/v1;
        move-result-object v0
    """
    addMethod("rows", parameters = listOf(CLASS), returnType = "Ljava/util/List;",
        smali = query + "return-object v0")
    addMethod("clearRows", parameters = listOf(CLASS), smali = query + """
        invoke-virtual {v0}, Lio/realm/v1;->d()Z
        return-void
    """)
    addMethod("copyRows", parameters = listOf("Ljava/lang/Iterable;"), smali = """
        const/4 v0, 0x0
        new-array v0, v0, [Lio/realm/b0;
        invoke-virtual {p0, p1, v0}, $REALM->f1(Ljava/lang/Iterable;[Lio/realm/b0;)Ljava/util/List;
        return-void
    """)
    for ((alias, name) in listOf("commitSync" to "B", "cancelSync" to "b")) {
        addMethod(alias, smali = """
            invoke-virtual {p0}, $REALM->$name()V
            return-void
        """)
    }
}
