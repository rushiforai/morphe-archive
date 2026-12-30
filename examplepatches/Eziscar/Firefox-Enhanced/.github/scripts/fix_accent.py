"""Finds Firefox's color classes by name too, because Nightly's source file names do not match."""
import pathlib

path = next(pathlib.Path("patches/src/main/kotlin/app/fxaccent").rglob("AccentColorPatch.kt"))
text = path.read_text()

def swap(old, new):
    global text
    assert text.count(old) == 1, old
    text = text.replace(old, new)

swap("classDefForEach { if (it.sourceFile in COLOR_SOURCE_FILES) classes += it }",
     """val grays = setOf(
        0xFF1D1B1FL, 0xFF252428L, 0xFF312F33L, 0xFF171519L, 0xFFF7F6FBL, 0xFFEFEDF2L, 0xFFE3E2E7L, 0xFFFCFBFFL,
    )
    // Nightly copies these grays into classes with no source file name, so also find classes by value.
    classDefForEach { c ->
        val hasGray = c.methods.any { m ->
            m.implementation?.instructions?.any { i ->
                val v = (i as? WideLiteralInstruction)?.wideLiteral
                v != null && (v in grays || (v and 0xFFFFFFFFL == 0L && (v ushr 32) in grays))
            } == true
        }
        if (hasGray || c.sourceFile in COLOR_SOURCE_FILES || c.type.startsWith("Lmozilla/components/ui/colors/")) {
            classes += c
        }
    }""")
start = text.index("    val novaClass = classes.firstOrNull")
end = text.index("    // The helpers are added to NovaColors", start)
text = text[:start] + """    val withPurple = classes.filter { c -> c.methods.any { findColorLiterals(it, remapper).isNotEmpty() } }
    val novaClass = withPurple.firstOrNull { it.type == "Lmozilla/components/ui/colors/NovaColors;" }
        ?: withPurple.firstOrNull { it.sourceFile == NOVA_COLORS_SOURCE_FILE }
        ?: withPurple.maxByOrNull { c -> c.methods.sumOf { findColorLiterals(it, remapper).size } }
        ?: throw PatchException(
            "No purple colors found. Color classes seen: " + classes.joinToString { "${it.type} ${it.sourceFile}" },
        )

""" + text[end:]
# Colors that R8 stored in packed form must follow the palette too.
swap("""        LiteralKind.PACKED -> method.replaceInstruction(
            literal.index,
            BuilderInstruction51l(Opcode.CONST_WIDE, register, packed(literal.recolored)),
        )""", """        LiteralKind.PACKED -> {
            if (dynamicColor == null || palette == null) {
                method.replaceInstruction(
                    literal.index,
                    BuilderInstruction51l(Opcode.CONST_WIDE, register, packed(literal.recolored)),
                )
                return
            }
            val key = SystemColors.dynamicKey(palette, literal.original)
            val encoded = (key.toLong() shl 32) or (literal.recolored.toLong() and 0xFFFFFFFFL)
            method.replaceInstruction(literal.index, BuilderInstruction51l(Opcode.CONST_WIDE, register, encoded))
            val helper = SystemColors.packedHelper(host)
            method.addInstructions(
                literal.index + 1,
                '''
                    invoke-static/range { v$register .. v${register + 1} }, $helper
                    move-result-wide v$register
                '''.trimIndent(),
            )
        }""".replace("'" * 3, '"' * 3))

# Nightly has no "AcornColors.kt" name; the color scheme call itself is unique enough.
line = 'if (classDef.sourceFile != "AcornColors.kt") return@classDefForEach'
assert text.count(line) == 1 or text.count(line) == 2
text = text.replace(line, "")
line = 'if (schemeType != null || classDef.sourceFile != "AcornColors.kt") return@classDefForEach'
text = text.replace(line, "if (schemeType != null) return@classDefForEach")

path.write_text(text)
print("Accent patch adjusted")
