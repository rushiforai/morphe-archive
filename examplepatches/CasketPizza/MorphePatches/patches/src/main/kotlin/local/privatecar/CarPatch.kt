package local.privatecar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.*
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import patches.waze.WAZE_CUSTOMIZATION
import patches.waze.declareWazeToggle
import patches.waze.wazeCustomizationPatch

private const val ROW = "Llocal/privatecar/OverrideRow;"
private const val BASE = "Lcom/waze/settings/tree/d/i;"
private const val LABEL = "Lcom/waze/ui/aa/n;"
private const val PAGE = "Lcom/waze/settings/cy;"
private const val UI = "Llocal/privatecar/CarDialog;"
private const val RENDER = "Llocal/privatecar/Render;"
private const val MANAGER = "Lcom/waze/copilot/data/ab;"
private const val INFO = "Lcom/waze/jni/protos/copilot/data/CarRenderingInfo;"

private object MapDisplay : Fingerprint(
    definingClass = "Lcom/waze/settings/gi;", name = "N", parameters = emptyList(),
    returnType = "Lcom/waze/settings/tree/d/o;", strings = listOf("CAR_ICON_SETTINGS", "map_display")
)
private object Selection : Fingerprint(
    definingClass = "Lcom/waze/copilot/data/b/f;", name = "n", returnType = "V",
    parameters = listOf("Lcom/waze/copilot/data/c;"), strings = listOf("_model.obj")
)

private fun MutableMethod.anchor(ref: String): Int =
    implementation!!.instructions.withIndex().single {
        (it.value as? ReferenceInstruction)?.reference?.toString() == ref
    }.index

val privateCarPatch = bytecodePatch(
    name = "Override car icon",
    description = "Import an OBJ and a replaceable PNG texture in Map display. Adjust the size or restore the selected car.",
    default = true
) {
    compatibleWith(Compatibility(name = "Waze", packageName = "com.waze",
        apkFileType = ApkFileType.APKM, appIconColor = 0x33CCFF,
        targets = listOf(AppTarget(version = "5.27.0.1", minSdk = 32))))
    dependsOn(wazeCustomizationPatch)
    extendWith("extensions/privatecar.mpe")
    extendWith { rowDex() }
    execute {
        declareWazeToggle("customCar")
        // Only link the optional car extension when this patch was selected.
        mutableClassDefBy(WAZE_CUSTOMIZATION).methods.single { it.name == "bindCar" }
            .addInstructions(0, "invoke-static/range {p0 .. p0}, $UI->bind(Landroid/view/View;)V")
        // v5 holds the assembled page. Car icon is slot 5, before On the map.
        MapDisplay.method.apply {
            addInstructions(anchor("map_display"), """
                invoke-static {v5}, $ROW->insert(Ljava/util/List;)Ljava/util/List;
                move-result-object v5
            """.trimIndent())
        }
        Selection.method.apply {
            // p0 is reassigned to the native dispatcher before the final submit.
            val submit = anchor("$MANAGER->a($INFO)V")
            addInstructions(submit, """
                invoke-static {p0, p1}, $RENDER->select($MANAGER$INFO)$INFO
                move-result-object p1
            """.trimIndent())
            addInstructions(0, """
                iget-object v0, p0, Lcom/waze/copilot/data/b/f;->a:Landroid/content/Context;
                invoke-static {v0}, $RENDER->init(Landroid/content/Context;)V
            """.trimIndent())
        }
    }
}

// Waze has both a class and a package named settings.tree.d, and a synthetic
// constructor. Define just this adapter in dex instead of shipping host classes.
private fun rowDex(): java.io.InputStream {
    fun method(name: String, args: List<String>, result: String, flags: Int, count: Int, code: String) =
        MutableMethod(ImmutableMethod(ROW, name, args.map { ImmutableMethodParameter(it, null, null) },
            result, flags, null, null, MutableMethodImplementation(count))).apply {
            addInstructions(0, code.trimIndent())
        }
    val methods = listOf(
        method("<init>", emptyList(), "V", 0x10001, 8, """
            move-object v0, p0
            const-string v1, "local_private_car_override"
            const-string v2, "LOCAL_PRIVATE_CAR_OVERRIDE"
            const-string v3, "Override car icon"
            invoke-static {v3}, Lcom/waze/ui/o/u;->k(Ljava/lang/String;)$LABEL
            move-result-object v3
            const/4 v4, 0
            const/4 v5, 0
            const/16 v6, 0x30
            invoke-direct/range {v0 .. v6}, $BASE-><init>(Ljava/lang/String;Ljava/lang/String;$LABEL${LABEL}Lcom/waze/settings/tree/d;I)V
            return-void
        """),
        method("O", listOf(PAGE), "Landroid/view/View;", 4, 3, """
            invoke-super {p0, p1}, $BASE->O($PAGE)Landroid/view/View;
            move-result-object v0
            invoke-static {v0}, $UI->bind(Landroid/view/View;)V
            return-object v0
        """),
        method("insert", listOf("Ljava/util/List;"), "Ljava/util/List;", 9, 4, """
            new-instance v0, Ljava/util/ArrayList;
            invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
            new-instance v1, $ROW
            invoke-direct {v1}, $ROW-><init>()V
            const/4 v2, 6
            invoke-virtual {v0, v2, v1}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V
            return-object v0
        """)
    )
    val store = MemoryDataStore()
    try {
        DexPool.writeTo(store, ImmutableDexFile(Opcodes.forApi(32), listOf(ImmutableClassDef(
            ROW, 17, BASE, emptyList(), null, emptySet(), emptyList(), methods))))
        return store.data.inputStream()
    } finally { store.close() }
}
