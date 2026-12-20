package dev.jason.gboardpatches.tools.bindings

import java.nio.charset.StandardCharsets
import java.nio.file.CopyOption
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

object TargetBindingGenerator {
    @JvmStatic
    fun main(args: Array<String>) {
        require(args.size == 5) { "Expected bindings, catalog, optional PortBundle, bindings output, and admission output" }
        val (profile, catalog, bundleArg, bindingsOut, admissionOut) = args
        val compiled = GboardTargetBuildCompiler.compile(
            catalogText = Files.readString(Path.of(catalog), StandardCharsets.UTF_8),
            portBundleText = bundleArg.takeUnless { it == "-" }?.let { Files.readString(Path.of(it), StandardCharsets.UTF_8) },
            reviewedBindingsText = Files.readString(Path.of(profile), StandardCharsets.UTF_8),
        )
        listOf(Path.of(bindingsOut), Path.of(admissionOut)).also { outs ->
            outs.forEach { Files.createDirectories(it.parent) }
            writePairAtomically(listOf(outs[0] to compiled.bindingsKotlinSource, outs[1] to compiled.admissionKotlinSource))
        }
    }

    fun writePairAtomically(outputs: List<Pair<Path, String>>, atomicMove: AtomicMove = NIO_ATOMIC_MOVE) {
        val staged = outputs.associate { (out, src) ->
            out to Files.createTempFile(out.parent, out.fileName.toString(), ".staged").also {
                Files.writeString(it, src, StandardCharsets.UTF_8)
            }
        }
        val backups = mutableMapOf<Path, Path>()
        val installed = mutableSetOf<Path>()
        val retainedBackups = mutableSetOf<Path>()
        try {
            outputs.forEach { (out, _) ->
                if (Files.exists(out)) {
                    val backup = Files.createTempFile(out.parent, out.fileName.toString(), ".backup").also(Files::delete)
                    atomicMove.move(out, backup, ATOMIC_MOVE)
                    backups[out] = backup
                }
            }
            outputs.forEach { (out, _) ->
                atomicMove.move(staged.getValue(out), out, ATOMIC_MOVE, REPLACE_EXISTING)
                installed.add(out)
            }
        } catch (error: Exception) {
            installed.forEach { runCatching { Files.deleteIfExists(it) }.onFailure(error::addSuppressed) }
            backups.forEach { (out, backup) ->
                if (Files.exists(backup)) {
                    try { atomicMove.move(backup, out, ATOMIC_MOVE, REPLACE_EXISTING) }
                    catch (rb: Exception) { retainedBackups.add(backup); error.addSuppressed(rb) }
                }
            }
            throw error
        } finally {
            staged.values.forEach(Files::deleteIfExists)
            backups.values.filterNot(retainedBackups::contains).forEach(Files::deleteIfExists)
        }
    }

    fun interface AtomicMove { fun move(source: Path, target: Path, vararg options: CopyOption) }
    private val NIO_ATOMIC_MOVE = AtomicMove { s, t, opts -> Files.move(s, t, *opts) }
}
