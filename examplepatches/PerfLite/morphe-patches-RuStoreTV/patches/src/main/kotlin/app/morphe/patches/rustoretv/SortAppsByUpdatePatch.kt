package app.morphe.patches.rustoretv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private val appsContentConstructorFingerprint = methodFingerprint(
    definingClass = "Ljd0/a\$a;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "Lru/vk/store/util/paging/model/PageLoadState;"),
)

private val statusedAppClassFingerprint = methodFingerprint(
    definingClass = "Lnd0/b;",
    name = "<init>",
    returnType = "V",
)

@Suppress("unused")
val sortAppsByUpdatePatch = bytecodePatch(
    name = "Сортировка приложений по обновлению",
    description = "Поднимает приложения с доступным обновлением в начало списка, затем установленные и остальные.",
    default = true,
) {
    compatibleWith(RUSTORE_TV_COMPATIBILITY)

    execute {
        val contentClass = appsContentConstructorFingerprint.classDef
        val appsField = contentClass.fields.single { it.type == "Ljava/util/List;" }.name
        val stateField = contentClass.fields.single { it.type == "Lru/vk/store/util/paging/model/PageLoadState;" }.name

        val statusedAppClass = statusedAppClassFingerprint.classDef
        val statusField = statusedAppClass.fields.single { it.type == "Lnd0/a;" }.name

        val constructor = appsContentConstructorFingerprint.method
        val newImpl = MutableMethodImplementation(7)
        val newConstructor = MutableMethod(
            ImmutableMethod(
                constructor.definingClass,
                constructor.name,
                constructor.parameters,
                constructor.returnType,
                constructor.accessFlags,
                constructor.annotations,
                constructor.hiddenApiRestrictions,
                newImpl,
            ),
        )
        contentClass.methods.remove(constructor)
        contentClass.methods.add(newConstructor)
        newConstructor.addInstructions(
            0,
            """
                invoke-direct {p0}, Ljava/lang/Object;-><init>()V
                const-string v0, "apps"
                invoke-static {p1, v0}, Lwv/k;->f(Ljava/lang/Object;Ljava/lang/String;)V
                const-string v0, "pageLoadState"
                invoke-static {p2, v0}, Lwv/k;->f(Ljava/lang/Object;Ljava/lang/String;)V

                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

                invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v1
                :loop_updates
                invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
                move-result v2
                if-eqz v2, :end_updates
                invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v2
                check-cast v2, Lnd0/b;
                iget-object v3, v2, Lnd0/b;->$statusField:Lnd0/a;
                instance-of v3, v3, Lnd0/a${'$'}g;
                if-eqz v3, :loop_updates
                invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :loop_updates
                :end_updates

                invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v1
                :loop_installed
                invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
                move-result v2
                if-eqz v2, :end_installed
                invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v2
                check-cast v2, Lnd0/b;
                iget-object v3, v2, Lnd0/b;->$statusField:Lnd0/a;
                instance-of v3, v3, Lnd0/a${'$'}d;
                if-eqz v3, :loop_installed
                invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :loop_installed
                :end_installed

                invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v1
                :loop_other
                invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
                move-result v2
                if-eqz v2, :end_other
                invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v2
                check-cast v2, Lnd0/b;
                iget-object v3, v2, Lnd0/b;->$statusField:Lnd0/a;
                instance-of v3, v3, Lnd0/a${'$'}g;
                if-nez v3, :loop_other
                iget-object v3, v2, Lnd0/b;->$statusField:Lnd0/a;
                instance-of v3, v3, Lnd0/a${'$'}d;
                if-nez v3, :loop_other
                invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :loop_other
                :end_other

                iput-object v0, p0, Ljd0/a${'$'}a;->$appsField:Ljava/util/List;
                iput-object p2, p0, Ljd0/a${'$'}a;->$stateField:Lru/vk/store/util/paging/model/PageLoadState;
                return-void
            """.trimIndent(),
        )
    }
}
