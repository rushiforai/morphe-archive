package util

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.smali.smaliFlexLexer
import com.android.tools.smali.smali.smaliParser
import com.android.tools.smali.smali.smaliTreeWalker
import org.antlr.runtime.CommonTokenStream
import org.antlr.runtime.tree.CommonTreeNodeStream
import java.io.InputStream

internal object SmaliExtension {
    // 补丁运行时汇编完整 Smali 类，不生成临时文件。
    fun compile(vararg resources: String): InputStream {
        require(resources.isNotEmpty())
        val api = 26
        val builder = DexBuilder(Opcodes.forApi(api))
        for (resource in resources) {
            val source = javaClass.classLoader.getResourceAsStream(resource)
                ?: throw PatchException("Missing Smali extension: $resource")
            try {
                source.bufferedReader(Charsets.UTF_8).use { reader ->
                    val lexer = smaliFlexLexer(reader, api)
                    val tokens = CommonTokenStream(lexer)
                    val parser = smaliParser(tokens).apply { setApiLevel(api) }
                    val result = parser.smali_file()
                    if (lexer.numberOfSyntaxErrors != 0 || parser.numberOfSyntaxErrors != 0) {
                        throw PatchException("Invalid Smali extension: $resource")
                    }
                    val tree = CommonTreeNodeStream(result.tree).apply { tokenStream = tokens }
                    val walker = smaliTreeWalker(tree).apply {
                        setApiLevel(api)
                        setDexBuilder(builder)
                    }
                    walker.smali_file()
                    if (walker.numberOfSyntaxErrors != 0) {
                        throw PatchException("Failed to assemble Smali extension: $resource")
                    }
                }
            } catch (e: PatchException) {
                throw e
            } catch (e: Exception) {
                throw PatchException("Failed to assemble Smali extension: $resource", e)
            }
        }
        val output = MemoryDataStore()
        builder.writeTo(output)
        return output.data.inputStream()
    }
}
