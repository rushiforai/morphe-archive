/*
 * Copyright 2026 PrathxmOp
 * https://github.com/PrathxmOp/Prathxm-Patches
 *
 * Ported into Noam's chess.com patches (GPL-3.0).
 */

package app.noam.patches.chesscom.gamereview

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceContext
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.chesscom.misc.settings.settingsPatch
import app.noam.patches.chesscom.shared.Constants
import app.noam.patches.chesscom.shared.getterForLabel
import app.noam.patches.chesscom.shared.markFeaturePatched
import app.noam.patches.chesscom.upsell.NavigateFingerprint
import app.noam.patches.chesscom.upsell.ShowDialogDirectionFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val EXTENSION_CLASS = "${Constants.EXTENSION_PACKAGE}/gamereview/GameReviewExtension;"
private const val GAME_REVIEW = "${Constants.EXTENSION_PACKAGE}/gamereview/GameReview;"
private const val CHOOSER = "${Constants.EXTENSION_PACKAGE}/gamereview/ReviewChooser;"

private const val ANALYSIS_CONFIG = "Lcom/chess/entities/ComputerAnalysisConfiguration;"
private const val SESSION_STORE = "Lcom/chess/net/v1/users/SessionStore;"
/** The review navigation's "signed out" result: 4.10.18 calls it f$d, 4.10.23 f$c. */
private val GUEST_RESULTS = setOf(
    "Lcom/chess/gamereview/api/f\$c;",
    "Lcom/chess/gamereview/api/f\$d;",
)

/**
 * Where the review navigation's "signed in" check ends and the register it stored the answer in,
 * in the method that also builds the navigation's guest result; null anywhere else.
 */
private fun Method.guestCheck(): Pair<Int, Int>? {
    if (!parameterTypes.map(CharSequence::toString).contains(ANALYSIS_CONFIG)) return null
    val instructions = implementation?.instructions?.toList() ?: return null
    val buildsGuestResult = instructions.any { instruction ->
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        field != null && field.definingClass in GUEST_RESULTS
    }
    if (!buildsGuestResult) return null
    val check = instructions.indexOfFirst { instruction ->
        val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        call != null && call.definingClass == SESSION_STORE && call.returnType == "Z"
    }
    if (check < 0) return null
    val result = instructions.getOrNull(check + 1) as? OneRegisterInstruction ?: return null
    return (check + 2) to result.registerA
}

private const val LICHESS_MARKS = "chesscom/lichessreview"

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private val LICHESS_SCREENS = listOf(
    "app.noam.extension.chesscom.gamereview.LichessLoginActivity",
    "app.noam.extension.chesscom.gamereview.LichessActivity",
)

/** Lichess's move marks (?! ? ?? badges in its colors, and its words) and its pages. */
private val lichessMarksResourcePatch = patch(
    description = "Adds Lichess's move badges, colors and words, and the Lichess login and analysis pages, for Lichess reviews.",
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("The manifest has no application element")
            LICHESS_SCREENS.forEach { screen ->
                application.appendChild(
                    document.createElement("activity").apply {
                        setAttributeNS(ANDROID_NAMESPACE, "android:name", screen)
                        setAttributeNS(ANDROID_NAMESPACE, "android:exported", "false")
                        setAttributeNS(ANDROID_NAMESPACE, "android:label", "Lichess")
                        setAttributeNS(ANDROID_NAMESPACE, "android:theme", "@android:style/Theme.Material.NoActionBar")
                        setAttributeNS(
                            ANDROID_NAMESPACE, "android:configChanges",
                            "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden",
                        )
                    },
                )
            }
        }
        listOf("inaccuracy", "mistake", "blunder", "quiet").forEach { name ->
            val badge = object {}.javaClass.classLoader?.getResourceAsStream("$LICHESS_MARKS/morphe_lichess_$name.xml")
                ?: throw PatchException("The $name badge is missing from the patches")
            badge.use { input ->
                resourceFile("res/drawable/morphe_lichess_$name.xml", false).apply {
                    parentFile.mkdirs()
                }.outputStream().use { input.copyTo(it) }
            }
        }
        document("res/values/colors.xml").use { document ->
            mapOf("inaccuracy" to "#FF56B4E9", "mistake" to "#FFE69F00", "blunder" to "#FFDF5353").forEach { (name, color) ->
                document.documentElement.appendChild(
                    document.createElement("color").apply {
                        setAttribute("name", "morphe_lichess_$name")
                        textContent = color
                    },
                )
            }
        }
        document("res/values/strings.xml").use { document ->
            mapOf(
                "morphe_lichess_inaccuracy_phrase" to "?! Inaccuracy.",
                "morphe_lichess_mistake_phrase" to "? Mistake.",
                "morphe_lichess_blunder_phrase" to "?? Blunder.",
                "morphe_lichess_quiet" to "",
            ).forEach { (name, text) ->
                document.documentElement.appendChild(
                    document.createElement("string").apply {
                        setAttribute("name", name)
                        textContent = text
                    },
                )
            }
        }
    }
}

/**
 * Chess.com's explanation engine scores the second line as a mate even when the played move
 * already wins, then marks the played move as missed. Its `Node::best()` returns that
 * alternative, so this patch makes it return the played child when the alternative is the mate
 * sentinel and the played child is not losing for the mover. The engine library is 52 MB, so it
 * is edited in place during patching instead of being shipped in the bundle.
 */
private val ceeLogger = java.util.logging.Logger.getLogger("Unlimited Game Review")

private val ceeBestMovePatch = patch(
    description = "Fixes a false missed move in the coach's review: when the best line is a mate " +
        "that the played move already avoids, the move is no longer called missed.",
) {
    execute {
        val apk = inputApk()
        if (apk == null) {
            ceeLogger.warning("The input APK is not reachable; the explanation engine fix is skipped")
            return@execute
        }
        val entry = listOf("lib/arm64-v8a/libcee.so", "lib/armeabi-v7a/libcee.so")
            .firstOrNull { candidate -> java.util.zip.ZipFile(apk).use { it.getEntry(candidate) != null } }
        if (entry == null) {
            ceeLogger.info("libcee.so is not in this APK; the explanation engine fix is skipped")
            return@execute
        }
        if (!entry.contains("arm64-v8a")) {
            ceeLogger.warning("libcee.so is 32-bit here; the explanation engine fix is not applied")
            return@execute
        }
        var bytes = java.util.zip.ZipFile(apk).use { zip ->
            val item = zip.getEntry(entry) ?: return@execute
            zip.getInputStream(item).use { it.readBytes() }
        }
        // The stub and the mock carry absolute addresses from the 4.10.33 library, so the older
        // supported versions are left untouched.
        if (bytes.size != CEE_41033_ARM64_SIZE) {
            ceeLogger.info("libcee.so is not the 4.10.33 arm64 build; the explanation engine fix is skipped")
            return@execute
        }
        val patched = patchCeeBest(bytes)
        if (patched == 0) {
            ceeLogger.warning("libcee.so has no known Node::best(); the explanation engine fix is skipped")
            return@execute
        }
        val mocked = patchCeeMock(bytes)
        if (mocked != null) {
            bytes = mocked
            ceeLogger.info("Embedded the compact mock into libcee.so")
        } else {
            ceeLogger.info("libcee.so is not the 4.10.33 arm64 build; the compact mock is not embedded")
        }
        val target = resourceFile(entry, false)
        target.parentFile.mkdirs()
        target.writeBytes(bytes)
        ceeLogger.info("Patched $patched Node::best() function(s) in libcee.so")
    }
}

/** The APK being patched; resource files alone do not include the native libraries. */
private fun inputApk(): java.io.File? = try {
    val context = resourceContext
    val field = context.javaClass.getDeclaredField("config")
    field.isAccessible = true
    val config = field.get(context)
    val method = config.javaClass.getDeclaredMethod("getApkFile\$morphe_patcher")
    method.isAccessible = true
    method.invoke(config) as? java.io.File
} catch (t: Throwable) {
    null
}

/** ARM64 replacement for `Node::best()`: keep the played child for a bogus mate alternative. */
private val CEE_BEST_STUB = byteArrayOf(
    0x01.toByte(), 0x08.toByte(), 0x40.toByte(), 0xf9.toByte(), 0xc1.toByte(), 0x01.toByte(), 0x00.toByte(), 0xb4.toByte(),
    0x22.toByte(), 0x10.toByte(), 0x40.toByte(), 0xf9.toByte(), 0x82.toByte(), 0x01.toByte(), 0x00.toByte(), 0xb4.toByte(),
    0x43.toByte(), 0x48.toByte(), 0x40.toByte(), 0xb9.toByte(), 0x24.toByte(), 0xe4.toByte(), 0x9f.toByte(), 0x52.toByte(),
    0xe4.toByte(), 0xff.toByte(), 0xaf.toByte(), 0x72.toByte(), 0x7f.toByte(), 0x00.toByte(), 0x04.toByte(), 0x6b.toByte(),
    0xa1.toByte(), 0x00.toByte(), 0x00.toByte(), 0x54.toByte(), 0x25.toByte(), 0x50.toByte(), 0x41.toByte(), 0x39.toByte(),
    0x65.toByte(), 0x00.toByte(), 0x00.toByte(), 0x34.toByte(), 0x26.toByte(), 0x48.toByte(), 0x40.toByte(), 0xb9.toByte(),
    0x66.toByte(), 0x00.toByte(), 0xf8.toByte(), 0x37.toByte(), 0xe0.toByte(), 0x03.toByte(), 0x02.toByte(), 0xaa.toByte(),
    0xc0.toByte(), 0x03.toByte(), 0x5f.toByte(), 0xd6.toByte(), 0xe0.toByte(), 0x03.toByte(), 0x01.toByte(), 0xaa.toByte(),
    0xc0.toByte(), 0x03.toByte(), 0x5f.toByte(), 0xd6.toByte(),
)

private data class ElfSection(
    val type: Int,
    val addr: Long,
    val offset: Long,
    val size: Long,
    val link: Int,
    val entsize: Long,
)

private fun patchCeeBest(data: ByteArray): Int {
    if (data.size < 64) return 0
    if (data[0] != 0x7f.toByte() || data[1] != 'E'.code.toByte() ||
        data[2] != 'L'.code.toByte() || data[3] != 'F'.code.toByte()
    ) return 0
    if (data[4] != 2.toByte() || data[5] != 1.toByte()) return 0

    val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
    val sectionOffset = buffer.getLong(0x28)
    val sectionSize = buffer.getShort(0x3a).toInt() and 0xffff
    val sectionCount = buffer.getShort(0x3c).toInt() and 0xffff
    if (sectionOffset <= 0 || sectionCount <= 0 || sectionSize < 64) return 0

    val sections = ArrayList<ElfSection>(sectionCount)
    for (i in 0 until sectionCount) {
        val base = (sectionOffset + i.toLong() * sectionSize).toInt()
        if (base < 0 || base + 64 > data.size) return 0
        sections.add(
            ElfSection(
                type = buffer.getInt(base + 4),
                addr = buffer.getLong(base + 16),
                offset = buffer.getLong(base + 24),
                size = buffer.getLong(base + 32),
                link = buffer.getInt(base + 40),
                entsize = buffer.getLong(base + 56),
            ),
        )
    }

    // The library is stripped: its symbols are in .dynsym (SHT_DYNSYM, 11), not .symtab.
    val symbols = sections.firstOrNull { it.type == 2 }
        ?: sections.firstOrNull { it.type == 11 }
        ?: return 0
    val strings = sections.getOrNull(symbols.link) ?: return 0
    val entrySize = if (symbols.entsize > 0) symbols.entsize else 24
    val wanted = setOf("_ZNK3TEP4Node4bestEv", "_ZN3TEP4Node4bestEv")
    val offsets = LinkedHashSet<Int>()

    var index = 0L
    while (index * entrySize + 24 <= symbols.size) {
        val base = (symbols.offset + index * entrySize).toInt()
        if (base < 0 || base + 24 > data.size) return 0
        val nameOffset = buffer.getInt(base)
        val value = buffer.getLong(base + 8)
        val size = buffer.getLong(base + 16)
        index++
        if (nameOffset <= 0 || size != 84L) continue
        val name = cString(data, (strings.offset + nameOffset).toInt())
        if (name !in wanted) continue
        val fileOffset = valueToFileOffset(sections, value) ?: continue
        offsets.add(fileOffset)
    }

    var patched = 0
    for (offset in offsets) {
        if (offset < 0 || offset + 84 > data.size) continue
        if (data[offset] != 0x00.toByte() || data[offset + 1] != 0x08.toByte() ||
            data[offset + 2] != 0x40.toByte() || data[offset + 3] != 0xf9.toByte()
        ) continue
        if (data[offset + 0x4c] != 0x00.toByte() || data[offset + 0x4d] != 0x10.toByte() ||
            data[offset + 0x4e] != 0x40.toByte() || data[offset + 0x4f] != 0xf9.toByte()
        ) continue
        CEE_BEST_STUB.copyInto(data, offset)
        var fill = CEE_BEST_STUB.size
        while (fill < 84) {
            data[offset + fill] = 0x1f
            data[offset + fill + 1] = 0x20
            data[offset + fill + 2] = 0x03
            data[offset + fill + 3] = 0xd5.toByte()
            fill += 4
        }
        patched++
    }
    return patched
}

/**
 * The explanation engine's mock: the Java side sends one compact entry per position, and this
 * stub makes the engine's search read those entries instead of running its own depth-8 search.
 * It is tied to the 4.10.33 arm64 library: the addresses in the stub are absolute, so the library
 * size and the four call sites are checked before anything is written.
 */
private const val CEE_MOCK_ADDRESS = 0x3870000L
private const val CEE_MOCK_SIZE = 0x1000L
private const val CEE_MOCK_ALIGN = 0x4000L
/** libcee.so 1.212.69 from chess.com 4.10.33, arm64. */
private const val CEE_41033_ARM64_SIZE = 52_780_896

private fun ceeMockBlob(): ByteArray {
    val stream = object {}.javaClass.classLoader
        ?.getResourceAsStream("chesscom/cee/compact-mock-arm64.bin")
        ?: throw PatchException("The compact mock for libcee.so is missing from the patches")
    return stream.use { it.readBytes() }
}

/**
 * Appends the mock stub as a new RX segment (the unused PT_NOTE entry becomes its program
 * header) and points the engine's mock hooks at it. Returns the patched library, or null when
 * this is not the checked 4.10.33 arm64 build.
 */
private fun patchCeeMock(data: ByteArray): ByteArray? {
    if (data.size != CEE_41033_ARM64_SIZE) return null
    if (data.size < 64) return null
    if (data[0] != 0x7f.toByte() || data[1] != 'E'.code.toByte() ||
        data[2] != 'L'.code.toByte() || data[3] != 'F'.code.toByte()
    ) return null
    if (data[4] != 2.toByte() || data[5] != 1.toByte()) return null

    val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
    val programOffset = buffer.getLong(0x20)
    val programSize = buffer.getShort(0x36).toInt() and 0xffff
    val programCount = buffer.getShort(0x38).toInt() and 0xffff
    if (programOffset <= 0 || programCount <= 0 || programSize != 56) return null

    var noteIndex = -1
    var fileEnd = 0L
    var addressEnd = 0L
    for (i in 0 until programCount) {
        val base = (programOffset + i.toLong() * programSize).toInt()
        if (base < 0 || base + 56 > data.size) return null
        val type = buffer.getInt(base)
        val offset = buffer.getLong(base + 8)
        val address = buffer.getLong(base + 16)
        val fileSize = buffer.getLong(base + 32)
        val memorySize = buffer.getLong(base + 40)
        if (type == 1) {
            fileEnd = maxOf(fileEnd, offset + fileSize)
            addressEnd = maxOf(addressEnd, address + memorySize)
        }
        if (type == 4) noteIndex = i
    }
    if (noteIndex < 0) return null
    if (addressEnd > CEE_MOCK_ADDRESS) return null

    val fileOffset = (fileEnd + CEE_MOCK_ALIGN - 1) and (CEE_MOCK_ALIGN - 1).inv()
    if (fileOffset < data.size || fileOffset + CEE_MOCK_SIZE > Int.MAX_VALUE) return null

    val sites = longArrayOf(0x1e6ec54, 0x1e6ecf8, 0x2422b64, 0x2422b88)
    val words = intArrayOf(0x52800f00, 0x90009fc8L.toInt(), 0x9416e917L.toInt(), 0x9416781eL.toInt())
    for (i in sites.indices) {
        val pc = sites[i].toInt()
        if (pc < 0 || pc + 4 > data.size || buffer.getInt(pc) != words[i]) return null
    }

    val blob = ceeMockBlob()
    if (blob.size > CEE_MOCK_SIZE) return null

    val result = ByteArray((fileOffset + CEE_MOCK_SIZE).toInt())
    data.copyInto(result)
    blob.copyInto(result, fileOffset.toInt())

    val header = ByteBuffer.wrap(result).order(ByteOrder.LITTLE_ENDIAN)
    val base = (programOffset + noteIndex.toLong() * programSize).toInt()
    header.putInt(base, 1)
    header.putInt(base + 4, 5)
    header.putLong(base + 8, fileOffset)
    header.putLong(base + 16, CEE_MOCK_ADDRESS)
    header.putLong(base + 24, CEE_MOCK_ADDRESS)
    header.putLong(base + 32, CEE_MOCK_SIZE)
    header.putLong(base + 40, CEE_MOCK_SIZE)
    header.putLong(base + 48, CEE_MOCK_ALIGN)

    ceeBranch(result, 0x1e6ec54, 0x3870200, false)
    ceeBranch(result, 0x1e6ecf8, 0x3870220, false)
    ceeBranch(result, 0x2422b64, 0x3870700, true)
    ceeBranch(result, 0x2422b88, 0x3870800, true)
    return result
}

private fun ceeBranch(data: ByteArray, pc: Int, target: Long, link: Boolean) {
    val offset = target - pc
    val opcode = if (link) 0x94000000L else 0x14000000L
    val word = opcode or ((offset shr 2) and 0x03FFFFFFL)
    ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).putInt(pc, word.toInt())
}

private fun valueToFileOffset(sections: List<ElfSection>, value: Long): Int? {
    for (section in sections) {
        if (section.type != 1 && section.type != 2) continue
        if (value >= section.addr && value < section.addr + section.size) {
            return (section.offset + value - section.addr).toInt()
        }
    }
    return value.toInt()
}

private fun cString(data: ByteArray, offset: Int): String {
    if (offset < 0 || offset >= data.size) return ""
    var end = offset
    while (end < data.size && data[end] != 0.toByte() && end - offset < 512) end++
    return String(data, offset, end - offset, Charsets.UTF_8)
}

@Suppress("unused")
val gameReviewPatch = bytecodePatch(
    name = "Unlimited Game Review",
    description = "Game Review asks who reviews the game: chess.com, Lichess's servers (online, with your " +
        "Lichess account) or, with the Stockfish analysis patch, Stockfish on your phone (offline, no daily " +
        "limit). The phone and Lichess judge moves the Lichess way (?! inaccuracies, ? mistakes, ?? blunders, " +
        "accuracy and centipawn loss) in chess.com's own review screen, and the phone marks the moves Lichess " +
        "leaves unmarked Best, Excellent or Good, as chess.com does. Finished games only; a live game on " +
        "screen is never analysed. Two more patches in this bundle add Stockfish on your computer and Great " +
        "(!) and Brilliant (!!) marks. Select Unlimited Game Review from this bundle only: a second one from " +
        "another source cannot be applied to the same app. Lichess's review in the app's own browser does not " +
        "work with root mounting.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, lichessMarksResourcePatch, ceeBestMovePatch)

    execute {
        markFeaturePatched("gameReviewPatched")

        // Opening Game Review asks who reviews: navigate(activity, directions) for the full
        // screen and show(router, direction, fragmentManager) for the dialog are held back
        // until a reviewer is picked.
        listOf(NavigateFingerprint, ShowDialogDirectionFingerprint).forEach { fingerprint ->
            fingerprint.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p2 }, $CHOOSER->intercept(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_review_chooser
                    return-void
                """,
                ExternalLabel("morphe_review_chooser", fingerprint.method.getInstruction(0)),
            )
        }

        // A signed-out user never reaches the chooser: the review navigation view model answers with
        // its "guest" result as soon as SessionStore says the session is anonymous, which the app
        // turns into the "Sign up to use this feature." screen. When a reviewer on the phone or on the
        // computer is available, the guest may open the review and pick it. The check is the "signed
        // in" call in the method that also builds that guest result; the class and the method names
        // differ between 4.10.18 and 4.10.23, so both are found by what they reference.
        val guestClass = classDefByOrNull { classDef ->
            classDef.type.startsWith("Lcom/chess/gamereview/") && classDef.methods.any { it.guestCheck() != null }
        } ?: throw PatchException("The Game Review guest check was not found")
        val guestMethod = mutableClassDefBy(guestClass).methods.single { it.guestCheck() != null }
        val (checkEnd, signedIn) = guestMethod.guestCheck()
            ?: throw PatchException("The Game Review guest check was not found in ${guestMethod.name}")
        guestMethod.addInstructions(
            checkEnd,
            """
                invoke-static { v$signedIn }, $EXTENSION_CLASS->allowGuestReview(Z)Z
                move-result v$signedIn
            """,
        )

        // A Lichess-style review shows Lichess's move types, plus chess.com's Book and Miss and, from
        // Local Stockfish, Best, Excellent and Good: the overview's other summary rows and the
        // board's other badges are not drawn. The rows stay in the data, as the overview looks
        // each one up and fails on a missing one.
        val classification = "Lcom/chess/compengine/AnalysisMoveClassification;"
        val overview = mutableClassDefByOrNull("Lcom/chess/gamereview/ui/GameReviewOverviewScreenKt;")
        // 4.10.23 rewrote the overview; its rows and badges are skipped there.
        if (overview != null) {
        val overviewModel = "Lcom/chess/gamereview/ui/u1;"
        val tallyRow = overview.methods.singleOrNull { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.map { it.toString() }.let {
                    it.size == 5 && it[0] == overviewModel && it[2] == classification
                }
        } ?: throw PatchException("The review's summary rows were not found")
        val badges = mutableClassDefBy("Lcom/chess/gamereview/ui/chessboard/d;").methods.filter { method ->
            method.returnType == "V" && method.parameterTypes.map { it.toString() }.let {
                it.size >= 3 && it[0] == "Landroid/graphics/Canvas;" && it[2] == classification
            }
        }
        if (badges.size != 2) throw PatchException("Expected two badge painters, found ${badges.size}")
        (badges.map { it to "p3" } + (tallyRow to "p2")).forEach { (method, register) ->
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { $register .. $register }, $GAME_REVIEW->shows(Ljava/lang/Object;)Z
                    move-result v0
                    if-nez v0, :morphe_shown
                    return-void
                """,
                ExternalLabel("morphe_shown", method.getInstruction(0)),
            )
        }

        // Lichess shows all of its marks at once: the summary's rows are always unfolded.
        mutableClassDefBy(overviewModel).getterForLabel(", isMoveTallyExpanded=").apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $GAME_REVIEW->lichessStyle()Z
                    move-result v0
                    if-eqz v0, :morphe_folded
                    return v0
                """,
                ExternalLabel("morphe_folded", getInstruction(0)),
            )
        }
        }

        // In a Lichess-style review chess.com's mark lookups (color, phrase, icon per move type) answer
        // with Lichess's own; everywhere else they answer as before.
        // 4.10.23 inlines the mark resources; the lookups are skipped there.
        if (classDefByOrNull("Lcom/chess/colors/a;") != null) {
        val marks = mutableClassDefBy("Lcom/chess/features/analysis/d;").methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "I" &&
                method.parameterTypes.map { it.toString() } == listOf(classification)
        }
        fun mark(reads: String, name: String? = null) = marks.singleOrNull { method ->
            (name == null || method.name == name) && method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == reads
            } == true
        } ?: throw PatchException("The review's $reads mark lookup was not found")
        mapOf(
            mark("Lcom/chess/colors/a;") to "lichessColor",
            mark("Lcom/chess/palette/drawables/a;") to "lichessIcon",
            mark("Lcom/chess/appstrings/c;", "b") to "lichessPhrase",
        ).forEach { (method, lookup) ->
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $GAME_REVIEW->$lookup(Ljava/lang/Object;)I
                    move-result v0
                    if-eqz v0, :morphe_chess_mark
                    return v0
                """,
                ExternalLabel("morphe_chess_mark", method.getInstruction(0)),
            )
        }
        }

        // The extension builds the permissions object by reflection (all capabilities on). A build
        // that changes how many flags the class carries would otherwise fail mid-review with the
        // app's "couldn't review your game" message; fail here instead, with a clear reason.
        // 4.10.31 added advanced stats and unlimited reviews, so the shape is not fixed either.
        val permissionCtors = mutableClassDefBy("Lcom/chess/entities/GameAnalysisPermissions;")
            .methods.filter { method ->
                method.name == "<init>" && method.parameterTypes.size >= 5 &&
                    method.parameterTypes.all { type ->
                        type.toString() == "Z" ||
                            type.toString() == "Lcom/chess/entities/GameAnalysisPermissions\$QuotaType;"
                    }
            }
        if (permissionCtors.isEmpty()) {
            throw PatchException("GameAnalysisPermissions has no all-capabilities constructor")
        }

        // The five quota/permission flags Game Review's UI reads before it will render full
        // content. getCanViewAccuracyAndMoves() genuinely reads the same backing field as
        // getCanCreate() in chess.com's own code (confirmed against this build, not a typo).
        for (fingerprint in listOf(
            GameAnalysisPermissionsGetCanCreateFingerprint,
            GameAnalysisPermissionsGetCanMoveFeedbackFingerprint,
            GameAnalysisPermissionsGetCanMoveStrengthFingerprint,
            GameAnalysisPermissionsGetCanViewAccuracyAndMovesFingerprint,
            GameAnalysisPermissionsGetCanViewCoachCommentaryFingerprint,
        )) {
            val field = when (fingerprint) {
                GameAnalysisPermissionsGetCanCreateFingerprint,
                GameAnalysisPermissionsGetCanViewAccuracyAndMovesFingerprint -> "canCreate"
                GameAnalysisPermissionsGetCanMoveFeedbackFingerprint -> "canMoveFeedback"
                GameAnalysisPermissionsGetCanMoveStrengthFingerprint -> "canMoveStrength"
                else -> "canViewCoachCommentary"
            }
            val name = fingerprint.method.name
            fingerprint.method.addInstructions(
                0,
                """
                    iget-boolean v0, p0, Lcom/chess/entities/GameAnalysisPermissions;->$field:Z
                    const-string v1, "$name"
                    invoke-static { v0, v1 }, $EXTENSION_CLASS->getAnalysisPermission(ZLjava/lang/String;)Z
                    move-result v0
                    return v0
                """,
            )
        }

        // CEE experiment: remember the review repository that owns the explanation engine. This
        // changes no behaviour.
        fun hookCeeConstructor(type: String, entry: String) {
            val classDef = mutableClassDefByOrNull(type) ?: return
            val ctor = classDef.methods.firstOrNull { it.name == "<init>" } ?: return
            val instructions = ctor.implementation?.instructions ?: return
            ctor.addInstructions(
                instructions.count() - 1,
                "invoke-static { p0 }, $EXTENSION_CLASS->$entry(Ljava/lang/Object;)V",
            )
        }
        hookCeeConstructor("Lcom/chess/gamereview/repository/GameReviewRepositoryImpl;", "noteCeeRepository")

        // Keep the coach text asset the app builds, so the CEE experiment can run the review with
        // speech instead of downloading the text itself. Nothing here changes behaviour.
        fun hookCeeMethod(
            type: String, name: String, params: Int, entry: String, registers: String, descriptor: String,
        ) {
            val classDef = mutableClassDefByOrNull(type) ?: return
            val method = classDef.methods.firstOrNull {
                it.name == name && it.parameterTypes.size == params
            } ?: return
            method.addInstructions(
                0,
                "invoke-static { $registers }, $EXTENSION_CLASS->$entry$descriptor",
            )
        }
        hookCeeMethod(
            "Lcom/chess/compengine/binary/StatelessBinaryEngine;", "x", 3, "noteCoachAssets",
            "p1, p2, p3", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V",
        )
        hookCeeMethod(
            "Lcom/chess/compengine/b0;", "i", 2, "noteCoachRequest", "p1", "(Ljava/lang/Object;)V",
        )
        hookCeeMethod(
            "Lcom/chess/compengine/t;", "h", 2, "noteCoachRequest", "p1", "(Ljava/lang/Object;)V",
        )

        // Replace chess.com's own (quota-limited) Game Review data source with the local
        // review flow. Off, or chess.com picked in the chooser: falls through to the original
        // method, so Game Review works normally against chess.com's server.
        val repoMethod = GameAnalysisRepositoryGetGameAnalysisFingerprint.method
        val repoReturnType = repoMethod.returnType
        val pgnReg = if (repoMethod.parameterTypes[0] == "Lcom/chess/entities/ComputerAnalysisConfiguration;") "p1" else "p2"
        repoMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $GAME_REVIEW->local()Z
                move-result v0
                if-eqz v0, :original
                const-class v0, $repoReturnType
                move-object/from16 v1, $pgnReg
                invoke-static { v0, v1 }, $EXTENSION_CLASS->getLocalAnalysisFlowForConfig(Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $repoReturnType
                return-object v0
            """,
            ExternalLabel("original", repoMethod.getInstruction(0)),
        )

        // In our own reviews the engine-line preview, which the app rebuilds from the eval PV, is
        // left out: returning null makes the review fall back to the (always valid) played/best
        // move. chess.com's own reviews show theirs.
        GameReviewV2V0DFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $GAME_REVIEW->local()Z
                move-result v0
                if-eqz v0, :morphe_continuation
                const/4 v0, 0
                return-object v0
            """,
            ExternalLabel("morphe_continuation", GameReviewV2V0DFingerprint.method.getInstruction(0)),
        )

        // If the app is about to build an item of our own review from data it cannot replay (no
        // played move / unconvertible suggestion), return a neutral "book" item instead of
        // crashing. chess.com's own reviews build theirs as before.
        GameReviewV2V0JFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                invoke-static { v0, v1 }, $EXTENSION_CLASS->shouldUseDummyMove(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :proceed
                const-class v0, Lcom/chess/gamereview/api/d;
                move-object/from16 v1, p1
                invoke-static { v0, v1 }, $EXTENSION_CLASS->buildDummyMoveResult(Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :proceed
                check-cast v0, Lcom/chess/gamereview/api/d;
                return-object v0
                :proceed
                nop
            """,
        )

        // The initial "what can I do with this game" permissions fetch, so the Review button
        // itself does not stay gated before the user even opens the screen. The review navigation
        // asks once more after it has seen a signed-out session, and a guest who can pick a local
        // reviewer needs the full set there too.
        GameAnalysisServiceImplGetPermissionsFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $GAME_REVIEW->localPermissions()Z
                move-result v0
                if-eqz v0, :original
                invoke-static { }, $EXTENSION_CLASS->getFullGameAnalysisPermissions()Ljava/lang/Object;
                move-result-object v0
                return-object v0
            """,
            ExternalLabel("original", GameAnalysisServiceImplGetPermissionsFingerprint.method.getInstruction(0)),
        )
    }
}
