package local.ozon

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val TILES = APP + "product/tiles/tilegrid2/presentation/"
private const val STOREFRONT = APP + "storefront/widgets/"
internal const val MANAGER = "Lru/ozon/composer/ui/recycler/layout/ComposerGridLayoutManager;"
private const val LIST_TYPE = "Ljava/util/ArrayList;"
private const val SUBMIT_SIGNATURE = "(${LIST_TYPE}ZLkotlin/jvm/functions/Function0;)V"

// Match types at patch time. The extension sees only one byte per item, never product data.
private val models = mapOf(
    'T' to TILES + "data/TileGrid2VO;",
    '_' to TILES + "separator/TileGrid2SeparatorVO;",
    'C' to TILES + "multibutton/data/TileGrid2ButtonsVO;",
    'I' to "Lru/ozon/android/composerCommonViewKit/islandSeparator/presentation/IslandSeparatorVO;",
    'S' to APP + "separator/presentation/SeparatorVO;",
    'N' to STOREFRONT + "navigationSliderV2/presentation/NavigationSliderV2VO;",
    'A' to STOREFRONT + "scrollAnchor/presentation/ScrollAnchorVO;",
    'B' to STOREFRONT + "cms/banner/presentation/BannerVO;",
    'F' to APP + "pdp/widgets/badgeList/presentation/BadgeListVO;",
)

internal fun installLayoutFilter() {
    installTileMargins()
    // R8 swaps the owner and state arguments in Play builds and can rename the
    // entire state package. Identify the method by the adapter call it ends with.
    val manager = checkNotNull(classDefByOrNull(MANAGER))
    val candidates = manager.fields.map { it.type }.distinct()
        .filter { it.startsWith("L") && !it.startsWith("Ljava/") && !it.startsWith("Landroid") }
        .mapNotNull { classDefByOrNull(it) }
        .flatMap { it.methods }
        .filter { method ->
            val params = method.parameterTypes.map { it.toString() }
            if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "V" ||
                params.size != 2 || params.count { it == method.definingClass } != 1 ||
                params.any { !it.startsWith("L") }
            ) return@filter false
            val code = method.implementation?.instructions?.toList() ?: return@filter false
            val call = code.getOrNull(code.lastIndex - 1) as? ReferenceInstruction
            call?.opcode == Opcode.INVOKE_VIRTUAL && call.reference.toString().endsWith(SUBMIT_SIGNATURE)
        }
    val method = checkNotNull(candidates.singleOrNull()) {
        "Expected one Composer screen submission, found ${candidates.size}"
    }
    val owner = method.definingClass
    val params = method.parameterTypes.map { it.toString() }
    val state = params.single { it != owner }
    val submit = target(owner, method.name, "V", params[0], params[1])
    val at = submit.instructions.lastIndex - 1
    val args = submit.instructions[at] as? FiveRegisterInstruction
    val callback = submit.instructions[at - 1] as? FiveRegisterInstruction
    val init = (submit.instructions[at - 1] as? ReferenceInstruction)?.reference.toString()
    check(submit.implementation!!.registerCount == 11 &&
        init.endsWith("-><init>(Z$owner$LIST_TYPE)V") &&
        callback?.opcode == Opcode.INVOKE_DIRECT && callback.registerCount == 4 &&
        callback.registerC == 0 && callback.registerD == 1 &&
        callback.registerE == 9 + params.indexOf(owner) && callback.registerF == 2 &&
        args?.opcode == Opcode.INVOKE_VIRTUAL && args.registerCount == 4 &&
        args.registerC == 9 + params.indexOf(state) && args.registerD == 2 &&
        args.registerE == 1 && args.registerF == 0 &&
        submit.instructions.last().opcode == Opcode.RETURN_VOID
    ) { "Composer adapter submission changed" }

    val types = models.mapValues { (_, type) -> checkNotNull(classDefByOrNull(type)) { "Missing $type" } }
    val model = types.getValue('T').interfaces.intersect(types.getValue('_').interfaces.toSet()).single()
    val widget = checkNotNull(classDefByOrNull(state)).methods.single {
        it.parameterTypes.isEmpty() && it.returnType.startsWith("L") &&
            it.returnType != "Ljava/lang/String;" && !it.returnType.startsWith("Ljava/") &&
            classDefByOrNull(it.returnType)?.methods?.any { m -> m.returnType == model } == true
    }.returnType
    val getter = checkNotNull(classDefByOrNull(widget)).methods.singleOrNull { m ->
        m.parameterTypes.isEmpty() && m.returnType == model &&
            m.implementation?.instructions?.any {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass != widget && ref.returnType == model
            } == true
    } ?: error("Cannot identify Composer widget model getter")

    val classify = models.entries.joinToString("\n") { (key, type) ->
        """
            instance-of v7, v6, $type
            if-eqz v7, :skip${key.code}
            const/16 v7, ${key.code}
            aput-byte v7, v4, v5
            goto :next
            :skip${key.code}
        """.trimIndent()
    }
    // Both the adapter and its completion callback use this newly assembled list.
    // v3..v7 are dead between callback construction and the final submit call.
    submit.addInstructions(
        at,
        """
            invoke-virtual {v2}, Ljava/util/ArrayList;->size()I
            move-result v3
            new-array v4, v3, [B
            const/4 v5, 0x0
            :read
            if-ge v5, v3, :compact
            invoke-virtual {v2, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;
            move-result-object v6
            instance-of v7, v6, $widget
            if-eqz v7, :next
            check-cast v6, $widget
            invoke-virtual {v6}, $widget->${getter.name}()$model
            move-result-object v6
            $classify
            :next
            add-int/lit8 v5, v5, 0x1
            goto :read
            :compact
            invoke-static {v2, v4}, Llocal/ozon/FeedLayout;->compact(Ljava/util/ArrayList;[B)V
        """,
    )
}
