package io.github.sabopura.violatv.hooks

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder
import com.android.tools.smali.smali.smaliFlexLexer
import com.android.tools.smali.smali.smaliParser
import com.android.tools.smali.smali.smaliTreeWalker
import org.antlr.runtime.CommonTokenStream
import org.antlr.runtime.TokenSource
import org.antlr.runtime.tree.CommonTreeNodeStream
import org.antlr.runtime.tree.TreeNodeStream
import java.io.StringReader

/** Assembles one smali class for a test. */
fun assemble(source: String): ClassDef {
    val lexer = smaliFlexLexer(StringReader(source.trimIndent()), 15)
    val tokens = CommonTokenStream(lexer as TokenSource)
    val parser = smaliParser(tokens)
    val tree = parser.smali_file()
    check(parser.numberOfSyntaxErrors == 0 && lexer.numberOfSyntaxErrors == 0) { "smali syntax error" }
    val walker = smaliTreeWalker(CommonTreeNodeStream(tree.tree).apply { tokenStream = tokens } as TreeNodeStream)
    walker.setDexBuilder(DexBuilder(Opcodes.getDefault()))
    return walker.smali_file().also { check(walker.numberOfSyntaxErrors == 0) { "smali semantic error" } }
}

/** A [Host] over a few classes, as a patching run sees them. */
class TestHost(vararg sources: String) : Host {
    val classes = sources.map { MutableClass(assemble(it)) }.associateBy { it.type }

    override fun classDef(type: String) = classes[type]

    override fun replaceMethod(original: MutableMethod, replacement: MutableMethod) {
        classes.getValue(original.definingClass).methods.apply {
            check(remove(original)) { "${original.name} is not in its class" }
            add(replacement)
        }
    }

    override fun mutableClass(type: String) = classes.getValue(type)

    fun method(type: String, name: String) = classes.getValue(type).methods.single { it.name == name }
}
