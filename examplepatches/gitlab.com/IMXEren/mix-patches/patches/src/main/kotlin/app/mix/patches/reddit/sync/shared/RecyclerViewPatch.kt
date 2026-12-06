/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.shared

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.settings.references
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

private const val RECYCLER_VIEWS = "Lapp/mix/extension/syncforreddit/RecyclerViews;"
private const val ROWS = "Lapp/mix/extension/syncforreddit/RecyclerViews\$Rows;"
private const val ADAPTER = "Lapp/mix/extension/syncforreddit/RecyclerViews\$Adapter;"
private const val HOLDER = "Lapp/mix/extension/syncforreddit/RecyclerViews\$Holder;"
private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"
private const val LINEAR_LAYOUT = "Landroidx/recyclerview/widget/LinearLayoutManager;"
private const val VIEW_GROUP = "Landroid/view/ViewGroup;"
private const val CONTEXT = "Landroid/content/Context;"
private val STATIC = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value

private fun Method.parameters() = parameterTypes.map { it.toString() }
private fun Method.isAbstract() = AccessFlags.ABSTRACT.isSet(accessFlags)
private fun Method.isPublic() = AccessFlags.PUBLIC.isSet(accessFlags)

/**
 * Gives extension screens Sync's RecyclerView. Its adapter, view holder and methods are renamed in
 * Sync, so each is found by what it is: the adapter is the abstract class creating holders for a
 * ViewGroup, the rest by their signatures and by how Sync's own code calls them.
 */
internal val recyclerViewPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        val adapter = classDefBy { definition ->
            definition.type.startsWith(RECYCLER_VIEW.removeSuffix(";") + "$") &&
                AccessFlags.ABSTRACT.isSet(definition.accessFlags) &&
                definition.methods.any { it.isAbstract() && it.parameters() == listOf(VIEW_GROUP, "I") }
        }
        val create = adapter.methods.single { it.isAbstract() && it.parameters() == listOf(VIEW_GROUP, "I") }
        val holder = create.returnType
        val bind = adapter.methods.single {
            it.isAbstract() && it.returnType == "V" && it.parameters() == listOf(holder, "I")
        }
        val count = adapter.methods.single { it.isAbstract() && it.returnType == "I" && it.parameters().isEmpty() }
        val type = adapter.methods.single {
            !it.isAbstract() && it.isPublic() && it.returnType == "I" && it.parameters() == listOf("I")
        }
        // notifyDataSetChanged: the final method telling the adapter's observers that everything changed.
        val changed = adapter.methods.single { method ->
            AccessFlags.FINAL.isSet(method.accessFlags) && method.returnType == "V" && method.parameters().isEmpty() &&
                method.implementation != null && method.references().any { reference ->
                    reference.parameterTypes.isEmpty() && reference.returnType == "V" &&
                        reference.definingClass.startsWith(RECYCLER_VIEW.removeSuffix(";")) &&
                        classDefBy(reference.definingClass).superclass == "Landroid/database/Observable;"
                }
        }

        val recycler = classDefBy(RECYCLER_VIEW)
        val linear = classDefBy(LINEAR_LAYOUT)
        val layoutManager = linear.superclass!!
        val setAdapter = recycler.methods.single {
            it.isPublic() && it.returnType == "V" && it.parameters() == listOf(adapter.type)
        }
        val setLayout = recycler.methods.single {
            it.isPublic() && it.returnType == "V" && it.parameters() == listOf(layoutManager)
        }
        // The layout's XML constructor sets reverse layout, then stack from end.
        val stackFromEnd = linear.methods.single {
            it.name == "<init>" && it.parameters() == listOf(CONTEXT, "Landroid/util/AttributeSet;", "I", "I")
        }.references().filter { it.definingClass == LINEAR_LAYOUT && it.parameterTypes.map(CharSequence::toString) == listOf("Z") }[1]
        val scrollWithOffset = linear.methods.single {
            it.isPublic() && it.name != "<init>" && it.returnType == "V" && it.parameters() == listOf("I", "I")
        }

        mutableClassDefBy(HOLDER).apply {
            setSuperClass(holder)
            define("<init>", listOf("Landroid/view/View;"), "V", """
                invoke-direct {p0, p1}, $holder-><init>(Landroid/view/View;)V
                iput-object p1, p0, $HOLDER->view:Landroid/view/View;
                return-void
            """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value)
        }
        mutableClassDefBy(ADAPTER).apply {
            setSuperClass(adapter.type)
            define("<init>", listOf(ROWS), "V", """
                invoke-direct {p0}, ${adapter.type}-><init>()V
                iput-object p1, p0, $ADAPTER->rows:$ROWS
                return-void
            """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value)
            define(count.name, listOf(), "I", """
                invoke-virtual {p0}, $ADAPTER->count()I
                move-result v0
                return v0
            """.trimIndent())
            define(type.name, listOf("I"), "I", """
                invoke-virtual {p0, p1}, $ADAPTER->type(I)I
                move-result v0
                return v0
            """.trimIndent())
            define(create.name, listOf(VIEW_GROUP, "I"), holder, """
                invoke-virtual {p0, p1, p2}, $ADAPTER->holder(${VIEW_GROUP}I)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $holder
                return-object v0
            """.trimIndent())
            define(bind.name, listOf(holder, "I"), "V", """
                invoke-virtual {p0, p1, p2}, $ADAPTER->bind(Ljava/lang/Object;I)V
                return-void
            """.trimIndent())
        }
        mutableClassDefBy(RECYCLER_VIEWS).apply {
            define("layout", listOf(CONTEXT, "Z"), "Ljava/lang/Object;", """
                new-instance v0, $LINEAR_LAYOUT
                invoke-direct {v0, p0}, $LINEAR_LAYOUT-><init>($CONTEXT)V
                invoke-virtual {v0, p1}, $LINEAR_LAYOUT->${stackFromEnd.name}(Z)V
                return-object v0
            """.trimIndent(), STATIC)
            define("fromEnd", listOf("Ljava/lang/Object;", "Z"), "V", """
                check-cast p0, $LINEAR_LAYOUT
                invoke-virtual {p0, p1}, $LINEAR_LAYOUT->${stackFromEnd.name}(Z)V
                return-void
            """.trimIndent(), STATIC)
            define("list", listOf(CONTEXT, "Ljava/lang/Object;", ADAPTER), VIEW_GROUP, """
                new-instance v0, $RECYCLER_VIEW
                invoke-direct {v0, p0}, $RECYCLER_VIEW-><init>($CONTEXT)V
                check-cast p1, $layoutManager
                invoke-virtual {v0, p1}, $RECYCLER_VIEW->${setLayout.name}($layoutManager)V
                invoke-virtual {v0, p2}, $RECYCLER_VIEW->${setAdapter.name}(${adapter.type})V
                return-object v0
            """.trimIndent(), STATIC)
            define("changed", listOf(ADAPTER), "V", """
                invoke-virtual {p0}, ${adapter.type}->${changed.name}()V
                return-void
            """.trimIndent(), STATIC)
            define("scrollTo", listOf("Ljava/lang/Object;", "I", "I"), "V", """
                check-cast p0, $LINEAR_LAYOUT
                invoke-virtual {p0, p1, p2}, $LINEAR_LAYOUT->${scrollWithOffset.name}(II)V
                return-void
            """.trimIndent(), STATIC)
        }
    }
}
