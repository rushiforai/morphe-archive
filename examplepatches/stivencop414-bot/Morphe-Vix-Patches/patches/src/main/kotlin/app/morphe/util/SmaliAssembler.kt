package app.morphe.util

import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.smali.SmaliOptions
import com.android.tools.smali.smali.smaliFlexLexer
import com.android.tools.smali.smali.smaliParser
import com.android.tools.smali.smali.smaliTreeWalker
import org.antlr.runtime.CommonTokenStream
import org.antlr.runtime.tree.CommonTreeNodeStream
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.StringReader

/**
 * Assembles one or more Smali `.class` sources into an in-memory DEX stream using the bundled
 * `smali` assembler, avoiding any compile-time Android SDK dependency.
 */
internal fun assembleSmaliClassesToDex(vararg classSources: String): InputStream {
    val opcodes = Opcodes.getDefault()
    val dexBuilder = DexBuilder(opcodes)
    val apiLevel = SmaliOptions().apply { apiLevel = opcodes.api }.apiLevel
    for (src in classSources) {
        val lexer = smaliFlexLexer(StringReader(src), apiLevel)
        val tokens = CommonTokenStream(lexer)
        val parser = smaliParser(tokens).apply {
            setVerboseErrors(true)
            setApiLevel(apiLevel)
        }
        val result = parser.smali_file()
        check(parser.numberOfSyntaxErrors == 0 && lexer.numberOfSyntaxErrors == 0) {
            "Smali syntax error assembling extension class"
        }
        val treeStream = CommonTreeNodeStream(result.tree).apply { tokenStream = tokens }
        val walker = smaliTreeWalker(treeStream).apply {
            setApiLevel(apiLevel)
            setDexBuilder(dexBuilder)
        }
        walker.smali_file()
        check(walker.numberOfSyntaxErrors == 0) { "Smali walker error assembling extension class" }
    }
    val dataStore = MemoryDataStore()
    dexBuilder.writeTo(dataStore)
    return ByteArrayInputStream(dataStore.data)
}
