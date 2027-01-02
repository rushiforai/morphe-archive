package app.classicbudget.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val BUDGET = "Lcom/youneedabudget/ynab/core/c/f;"

/**
 * After every import the original recalculates the balance of every category, month by month, and holds the budget for
 * all that time. Its tables have no index on the category, so each category reads all entries of the budget again.
 * SyncGate.categoryIndexes adds the two missing indexes; the original queries and their results stay as they are.
 */
internal val quickBalancesPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        // DbTableCategory: all categories (after an import) and only the given ones (after an edit).
        val table = mutableClassDefBy("Lcom/youneedabudget/ynab/core/c/m;")
        for (parameters in listOf(listOf(BUDGET), listOf(BUDGET, "Ljava/lang/Iterable;"))) {
            val name = if (parameters.size == 1) "b" else "a"
            table.methods.single {
                it.name == name && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == parameters
            }.addInstructions(0, "invoke-static {p1}, Lapp/classicbudget/extension/SyncGate;->categoryIndexes(Ljava/lang/Object;)V")
        }
    }
}
