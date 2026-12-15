package app.degener.patches.layout

import app.degener.patches.xamarin.AssemblyStore
import app.degener.patches.xamarin.ClrImage
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Replaces the bytes at [offset], which must still be [expected], by [replacement] of the same length. */
internal class ByteEdit(val offset: Int, val expected: ByteArray, val replacement: ByteArray)

/**
 * The layout patches change the pages of the app, which Xamarin.Forms XAML compiled to IL in the assembly
 * ClickLearn.Mobile.Forms. Each layout patch registers its edits, then this patch writes the assembly back once.
 *
 * All edits keep the size and layout of the assembly: IL instructions are replaced by ones of the same length,
 * and the styles the patches add to the XAML resource App.xaml, which the app parses at runtime, take the place
 * of its comments.
 */
internal object ClickLearnForms {
    private const val ASSEMBLY = "ClickLearn.Mobile.Forms"
    private const val APP_XAML = "ClickLearn.Mobile.Forms.App.xaml"
    private const val BLOB = "assemblies/assemblies.blob"

    private var index = -1
    private val edits = mutableListOf<ByteEdit>()
    private val styles = mutableListOf<String>()
    private var appXamlFreeBytes = 0
    lateinit var image: ClrImage
        private set

    fun load() {
        index = AssemblyStore.indexOf(resourceFile("assemblies/assemblies.manifest").readText(), ASSEMBLY)
        image = ClrImage(AssemblyStore(resourceFile(BLOB).readBytes()).read(index))
        if (image.assemblyName != ASSEMBLY) throw PatchException("Assembly $index is ${image.assemblyName}, not $ASSEMBLY")
        edits.clear()
        styles.clear()
        appXamlFreeBytes = image.resource(APP_XAML).second - withoutComments(appXaml()).toByteArray(Charsets.UTF_8).size
    }

    /** Adds the [edits] of one patch and the [style] it adds to App.xaml, only if there is room for the style. */
    fun change(edits: List<ByteEdit>, style: String) {
        val size = style.toByteArray(Charsets.UTF_8).size
        if (size > appXamlFreeBytes) throw PatchException("App.xaml has no room for the style ($size bytes)")
        appXamlFreeBytes -= size
        this.edits += edits
        styles += style
    }

    fun save() {
        if (edits.isEmpty()) return
        val bytes = image.bytes
        edits.forEach { edit ->
            if (!bytes.copyOfRange(edit.offset, edit.offset + edit.expected.size).contentEquals(edit.expected)) {
                throw PatchException("Unexpected bytes at ${edit.offset} of $ASSEMBLY")
            }
            System.arraycopy(edit.replacement, 0, bytes, edit.offset, edit.replacement.size)
        }

        val (offset, length) = image.resource(APP_XAML)
        val text = withoutComments(appXaml()).let { xaml ->
            val end = xaml.lastIndexOf("</ResourceDictionary>")
            if (end < 0) throw PatchException("App.xaml has no resource dictionary")
            xaml.substring(0, end) + styles.joinToString("") + xaml.substring(end)
        }.toByteArray(Charsets.UTF_8)
        if (text.size > length) throw PatchException("App.xaml grew by ${text.size - length} bytes")
        System.arraycopy(text, 0, bytes, offset, text.size)
        bytes.fill(' '.code.toByte(), offset + text.size, offset + length)

        val blob = resourceFile(BLOB)
        blob.writeBytes(AssemblyStore(blob.readBytes()).replace(index, bytes))
    }

    private fun appXaml(): String {
        val (offset, length) = image.resource(APP_XAML)
        return String(image.bytes, offset, length, Charsets.UTF_8)
    }

    // Removing comments frees room without changing what the XAML means.
    private fun withoutComments(xaml: String) = xaml.replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
}

internal val clickLearnFormsAssemblyPatch = patch(
    description = "Writes the changes of the layout patches to the assembly ClickLearn.Mobile.Forms."
) {
    execute { ClickLearnForms.load() }
    finalize { ClickLearnForms.save() }
}

internal const val LDARG_0 = 0x02
internal const val LDLOC_S = 0x11
internal const val LDC_I4_0 = 0x16
internal const val LDC_I4_1 = 0x17
internal const val POP = 0x26
internal const val CALLVIRT = 0x6F
internal const val LDSTR = 0x72
internal const val STFLD = 0x7D
internal const val LDSFLD = 0x7E
internal const val BOX = 0x8C
internal const val UNBOX_ANY = 0xA5
internal const val SET_VALUE = "Xamarin.Forms.BindableObject::SetValue"

internal fun op(opcode: Int): (ClrImage.Instruction) -> Boolean = { it.opcode == opcode }

internal fun ClrImage.Method.ref(opcode: Int, name: String): (ClrImage.Instruction) -> Boolean =
    { it.opcode == opcode && nameOf(it) == name }

internal fun ClrImage.Method.ldstr(value: String): (ClrImage.Instruction) -> Boolean =
    { it.opcode == LDSTR && stringOf(it) == value }

/** Fails unless the method registers each of [names], which the setters of a style find elements by. */
internal fun ClrImage.Method.requireNames(vararg names: String) = names.forEach { name ->
    single(
        "Name $name",
        op(LDLOC_S),
        ldstr(name),
        { it.opcode in 0x06..0x09 || it.opcode == LDLOC_S }, // ldloc.0-3 or ldloc.s
        ref(CALLVIRT, "Xamarin.Forms.Internals.INameScope::RegisterName")
    )
}

/** `ldloc.s; ldsfld property; <value>; box; callvirt SetValue`: sets [property] of a local to a constant. */
internal fun ClrImage.Method.setValue(property: String, value: (ClrImage.Instruction) -> Boolean) =
    arrayOf(op(LDLOC_S), ref(LDSFLD, property), value, op(BOX), ref(CALLVIRT, SET_VALUE))

/** Drops the arguments of the call at [index] instead of calling it, so a property keeps the value it has. */
internal fun ClrImage.Method.skipCall(index: Int, arguments: Int): ByteEdit {
    val call = instructions[index]
    check(call.opcode == CALLVIRT && call.size == 5)
    return edit(call, ByteArray(5) { if (it < arguments) POP.toByte() else 0 })
}

/** Makes `ldstr` at [index] load [value], a string the assembly has. */
internal fun ClrImage.Method.loadString(index: Int, value: String): ByteEdit {
    val token = image.userStringToken(value)
    return edit(instructions[index], byteArrayOf(LDSTR.toByte(), token.toByte(), (token shr 8).toByte(), (token shr 16).toByte(), (token shr 24).toByte()))
}

/** Makes `ldloc.s` at [index] load local [local]. */
internal fun ClrImage.Method.loadLocal(index: Int, local: Long): ByteEdit =
    edit(instructions[index], byteArrayOf(LDLOC_S.toByte(), local.toByte()))

/**
 * Replaces the [count] instructions from [index], which start with `ldloc.s`, by registering that local under [name]
 * like the `ldloc.s; ldstr; ldloc.s; callvirt RegisterName` at [registration] does, followed by `nop`.
 */
internal fun ClrImage.Method.registerName(index: Int, count: Int, registration: Int, name: String): ByteEdit {
    val local = instructions[index]
    check(local.opcode == LDLOC_S)
    val start = local.offset
    val end = instructions[index + count - 1].let { it.offset + it.size }
    val replacement = ByteBuffer.allocate(end - start).order(ByteOrder.LITTLE_ENDIAN)
        .put(LDLOC_S.toByte()).put(instructions[registration].operand.toByte())
        .put(LDSTR.toByte()).putInt(image.userStringToken(name))
        .put(LDLOC_S.toByte()).put(local.operand.toByte())
        .put(CALLVIRT.toByte()).putInt(instructions[registration + 3].operand.toInt())
        .array()
    return ByteEdit(start, image.bytes.copyOfRange(start, end), replacement)
}

private fun ClrImage.Method.edit(instruction: ClrImage.Instruction, replacement: ByteArray): ByteEdit {
    val expected = image.bytes.copyOfRange(instruction.offset, instruction.offset + instruction.size)
    check(expected.size == replacement.size)
    return ByteEdit(instruction.offset, expected, replacement)
}
