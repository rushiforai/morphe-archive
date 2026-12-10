package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val GRID = "Lapp/template/extension/zalo/navigation/SearchRecentContactsGrid;"

private object RecentContactSection : Fingerprint(
    definingClass = "Lecl;", name = "<init>", parameters = listOf("Lun1;", "Llvb;"), returnType = "V",
)
private object RecentContactBinding : Fingerprint(
    definingClass = "Lwub;", name = "D", parameters = listOf("Landroidx/recyclerview/widget/o;", "I"), returnType = "V",
)
private object RecentContactTile : Fingerprint(
    definingClass = "Lytb;", name = "F", parameters = listOf("Landroid/view/ViewGroup;", "I"),
    returnType = "Landroidx/recyclerview/widget/o;",
)

private object RecentContactsStorageLimit : Fingerprint(
    definingClass = "Lfvb;", name = "g", parameters = emptyList(), returnType = "I",
)
private object RecentContactsDisplayLimit : Fingerprint(
    definingClass = "Lc0d;", name = "g", parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val searchRecentContactsGridPatch = bytecodePatch(
    name = "Lưới liên hệ đã tìm",
    description = "Hiển thị tối đa 10 liên hệ đã tìm trong Global Search V3 theo lưới 5 cột × 2 hàng, giữ thao tác mở liên hệ và sửa lịch sử.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(name = "Zalo", packageName = "com.zing.zalo",
        targets = listOf(AppTarget(version = "26.12.01"))))
    extendWith("extensions/extension.mpe")
    execute {
        val storageLimit = RecentContactsStorageLimit.matchAll(1..1).single().method
        val storageCode = checkNotNull(storageLimit.implementation).instructions.toList()
        check(storageCode.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "features@globalsearch@globalsearch_v3@recent_search@max_recent_contact"
        })
        val returns = storageCode.indices.filter { storageCode[it].opcode == Opcode.RETURN }
        check(returns.isNotEmpty())
        for (index in returns.asReversed()) {
            val register = (storageCode[index] as OneRegisterInstruction).registerA
            storageLimit.replaceInstruction(index, "invoke-static/range {v$register .. v$register}, $GRID->contactLimit(I)I")
            storageLimit.addInstructions(index + 1, "move-result v$register\nreturn v$register")
        }

        val displayLimit = RecentContactsDisplayLimit.matchAll(1..1).single().method
        val displayCode = checkNotNull(displayLimit.implementation).instructions.toList()
        val displayKey = displayCode.indices.single {
            ((displayCode[it] as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "features@globalsearch@globalsearch_v3@recent_search@contact_shown"
        }
        val take = (displayKey + 1 until displayCode.size).first {
            displayCode[it].callName() == "Lpc5;->N0(Ljava/lang/Iterable;I)"
        }
        val count = (displayCode[take] as FiveRegisterInstruction).registerD
        val items = (displayCode[take] as FiveRegisterInstruction).registerC
        val result = (displayCode[take + 1] as OneRegisterInstruction).registerA
        check(displayCode[take + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        displayLimit.replaceInstruction(take, "invoke-static/range {v$count .. v$count}, $GRID->contactLimit(I)I")
        displayLimit.replaceInstruction(take + 1, "move-result v$count")
        displayLimit.addInstructions(take + 2, """
            invoke-static {v$items, v$count}, Lpc5;->N0(Ljava/lang/Iterable;I)Ljava/util/List;
            move-result-object v$result
        """.trimIndent())
        val section = RecentContactSection.matchAll(1..1).single().method
        val setup = checkNotNull(section.implementation).instructions.toList()
        val decoration = setup.indices.single {
            setup[it].callName() == "Landroidx/recyclerview/widget/RecyclerView;->C(Landroidx/recyclerview/widget/h;)"
        }
        val decorate = setup[decoration] as FiveRegisterInstruction
        val adapter = setup.single {
            it.callName() == "Landroidx/recyclerview/widget/RecyclerView;->setAdapter(Landroidx/recyclerview/widget/g;)"
        } as FiveRegisterInstruction
        check(decorate.registerC == adapter.registerC)
        section.replaceInstruction(decoration,
            "invoke-static {v${decorate.registerC}, v${decorate.registerD}, v${adapter.registerD}}, $GRID->install(Landroid/view/View;Ljava/lang/Object;Ljava/lang/Object;)V")

        val binding = RecentContactBinding.matchAll(1..1).single().method
        val binds = checkNotNull(binding.implementation).instructions.toList()
        val submit = binds.indices.single { index ->
            binds[index].callName() == "Lade;->Q(Ljava/util/List;)" &&
                (binds.getOrNull(index - 1) as? ReferenceInstruction)?.reference.toString().startsWith("Lw9b;->a:")
        }
        val list = (binds[submit] as FiveRegisterInstruction).registerD
        binding.replaceInstruction(submit,
            "invoke-static {v$list}, $GRID->firstTen(Ljava/util/List;)Ljava/util/List;")
        val original = binds[submit] as FiveRegisterInstruction
        binding.addInstructions(submit + 1, """
            move-result-object v$list
            invoke-virtual {v${original.registerC}, v$list}, Lade;->Q(Ljava/util/List;)V
        """.trimIndent())

        val tile = RecentContactTile.matchAll(1..1).single().method
        val tiles = checkNotNull(tile.implementation).instructions.toList()
        val inflate = tiles.indices.single {
            tiles[it].callName() == "Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)"
        }
        check(tiles[inflate + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val view = (tiles[inflate + 1] as OneRegisterInstruction).registerA
        check(tile.implementation!!.registerCount <= 16)
        tile.addInstructions(inflate + 2,
            "invoke-static {p0, v$view}, $GRID->fitTile(Ljava/lang/Object;Landroid/view/View;)V")
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.callName(): String? {
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})"
}
