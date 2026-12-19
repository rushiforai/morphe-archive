package app.fxaccent.patches.firefox.accent

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder
import com.android.tools.smali.smali.LexerErrorInterface
import com.android.tools.smali.smali.smaliFlexLexer
import com.android.tools.smali.smali.smaliParser
import com.android.tools.smali.smali.smaliTreeWalker
import org.antlr.runtime.CommonTokenStream
import org.antlr.runtime.TokenSource
import org.antlr.runtime.tree.CommonTreeNodeStream
import java.io.StringReader

/**
 * Adds a method written as a complete smali method body to [this] class.
 *
 * Unlike `addMethod()` of the patcher (2.9.0), which keeps only the instructions of the compiled code,
 * this keeps the try blocks, so `.catch` and `.catchall` work.
 *
 * @param signature The method declaration after `.method`, such as `public static foo(I)I`.
 * @param body The body, including `.registers`.
 */
internal fun MutableClass.addSmaliMethod(signature: String, body: String) {
    val source = """
        .class public L${'$'}FxAccentCompiler;
        .super Ljava/lang/Object;
        .method $signature
        ${body.trimIndent()}
        .end method
    """.trimIndent()

    val lexer = smaliFlexLexer(StringReader(source), 15)
    val tokens = CommonTokenStream(lexer as TokenSource)
    val parser = smaliParser(tokens)
    val result = parser.smali_file()
    if (parser.numberOfSyntaxErrors > 0 || (lexer as LexerErrorInterface).numberOfSyntaxErrors > 0) {
        throw PatchException("Could not parse the smali of $signature:\n$source")
    }

    val errors = mutableListOf<String>()
    val walker = object : smaliTreeWalker(CommonTreeNodeStream(result.tree).apply { tokenStream = tokens }) {
        override fun emitErrorMessage(msg: String) {
            errors += msg
        }
    }
    walker.setDexBuilder(DexBuilder(Opcodes.getDefault()))
    val compiled = walker.smali_file().methods.first()
    if (errors.isNotEmpty()) {
        throw PatchException("Could not compile $signature:\n${errors.joinToString("\n")}\n$source")
    }

    if (methods.any { it.name == compiled.name && it.parameterTypes == compiled.parameterTypes }) {
        throw PatchException("Class $type already has method ${compiled.name}")
    }

    methods.add(
        ImmutableMethod(
            type,
            compiled.name,
            compiled.parameters.map { ImmutableMethodParameter(it.type, null, null) },
            compiled.returnType,
            compiled.accessFlags,
            null,
            null,
            MutableMethodImplementation(compiled.implementation!!),
        ).toMutable(),
    )
}
