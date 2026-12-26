import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.instruction.DualReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import java.io.File

private const val METADATA = "Lkotlin/Metadata;"

/** 本体に組み込む DEX と接続テストの DEX に、元の名前で Kotlin の型を要求する箇所がないか調べる。 */
fun main(args: Array<String>) {
    val dex = DexFileFactory.loadDexFile(File(args.single()), Opcodes.forApi(34))
    fun checkReference(reference: Any?) {
        check("Lkotlin/" !in reference.toString()) { "Kotlin への実行時参照があります: $reference" }
    }

    // 型テーブルは配列や外部メソッドの引数・戻り値も含む。Metadata は注釈としてだけ許可する。
    for (type in dex.typeReferences) {
        if (type.type != METADATA) checkReference(type.type)
    }
    dex.fieldSection.forEach(::checkReference)
    dex.methodSection.forEach(::checkReference)
    dex.protoSection.forEach(::checkReference)
    var annotations = 0
    for (owner in dex.classes) {
        annotations += owner.annotations.count { it.type == METADATA }
        checkReference(owner.type)
        checkReference(owner.superclass)
        owner.interfaces.forEach(::checkReference)
        for (method in owner.methods) {
            val body = method.implementation ?: continue
            for (block in body.tryBlocks) {
                for (handler in block.exceptionHandlers) checkReference(handler.exceptionType)
            }
            for (instruction in body.instructions) {
                if (instruction is ReferenceInstruction) checkReference(instruction.reference)
                if (instruction is DualReferenceInstruction) checkReference(instruction.reference2)
            }
        }
    }
    println("DEX 検査完了（${dex.classes.size} クラス、Kotlin 実行時参照 0 件、Metadata 注釈 ${annotations} 件）")
}
