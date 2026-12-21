package io.github.wunderwungiel.patches.eduvulcan

import io.github.wunderwungiel.patches.shared.native.*

/** Local Messages gates and request paths. The subscription checks used by other features stay untouched. */
internal object MessageEdits {
    private val gates = listOf(
        // NavBarLocation: reuse the open restriction, already loaded for the visibility field, for the lock field.
        NativeEdit(
            name = "Messages tab lock",
            pattern = NativePattern(hex("62274091423047f902f001b8a1035ef8013002b86183409121fc45f9")),
            before = hex("013002b8"),
            replacement = NativeReplacement.Bytes(hex("023002b8")),
            offset = 16,
        ),
        // MessageComponent.getBoxes: keep every account that has a mailbox.
        NativeEdit(
            name = "mailbox filter",
            pattern = NativePattern(hex("3f00166ba0000054612b4091213041f93f0e0e9402000014c0c20091")),
            before = hex("3f0e0e94"),
            replacement = NativeReplacement.Bytes(hex("c0820091")),
            offset = 16,
        ),
        // VanillaSyncInjector: give the Messages worker the existing OpenCapabilityCheck constant.
        NativeEdit(
            name = "Messages sync worker",
            pattern = NativePattern(hex("612b4091212c41f907000094612b4091213041f901b000b8")),
            before = hex("612b4091213041f9"),
            replacement = NativeReplacement.Bytes(hex("6127409121dc45f9")),
            offset = 12,
        ),
        NativeEdit(
            name = "Messages widget refresh",
            pattern = NativePattern(hex("a38311f8612b4091213041f9ec121d9460002036e00316aa")),
            before = hex("ec121d94"),
            replacement = NativeReplacement.Bytes(hex("c0820091")),
            offset = 12,
        ),
        NativeEdit(
            name = "Messages widget action",
            pattern = NativePattern(hex("a2835df8612b4091213041f9cc4f1d9460002036e00316aa")),
            before = hex("cc4f1d94"),
            replacement = NativeReplacement.Bytes(hex("c0820091")),
            offset = 12,
        ),
        NativeEdit(
            name = "Messages data sync",
            pattern = NativePattern(hex("a2835ef8612b4091213041f96496f697c0062037a0835bf8")),
            before = hex("6496f697"),
            replacement = NativeReplacement.Bytes(hex("c0820091")),
            offset = 12,
        ),
        NativeEdit(
            name = "Messages dashboard lock",
            pattern = NativePattern(hex("1a020094e10300aaa2035ef8309b0694a2035ef8610f4191")),
            before = hex("309b0694"),
            replacement = NativeReplacement.Bytes(hex("c0c20091")),
            offset = 12,
        ),
        NativeEdit(
            name = "Message notification details",
            pattern = NativePattern(hex("a2835df8612b4091213041f94aa30594c00920377912e697")),
            before = hex("4aa30594"),
            replacement = NativeReplacement.Bytes(hex("c0820091")),
            offset = 12,
        ),
        NativeEdit(
            name = "Messages push deep link",
            pattern = NativePattern(hex("a2835ef8612b4091213041f9fa14f59760002036e00316aa")),
            before = hex("fa14f597"),
            replacement = NativeReplacement.Bytes(hex("c0820091")),
            offset = 12,
        ),
        // The account picker serves all widget types. The leaf routine compares AccountWidget's canonical type
        // string against the Messages entry-point constant. Other types use the original predicate.
        // The routine occupies 36 originally zero bytes after the Dart image in the executable ELF segment.
        NativeEdit(
            name = "Messages widget selector tap",
            pattern = NativePattern(hex("a2835ef861174191211046f9cf1b0394e0002037a3035ef8")),
            before = hex("cf1b0394"),
            replacement = NativeReplacement.Bytes(hex("d4cc0e94")),
            offset = 12,
        ),
        NativeEdit(
            name = "Widget selector code in executable segment padding",
            pattern = NativePattern(hex("5f7f03f9b80340f95b9f43f97b0700d1553b40f960025fd6000020d4000020d4000000000000000000000000000000000000000000000000000000000000000000000000")),
            before = ByteArray(36),
            replacement = NativeReplacement.Bytes(hex("a0835ff800f040b87033409110ca46f91f00106b61000054c0c20091c0035fd6f34ef417")),
            offset = 32,
        ),
        NativeEdit(
            name = "Extend executable segment to include widget selector code",
            pattern = NativePattern(hex("0100000005000000000076000000000000007600000000000000760000000000a0e3b30000000000a0e3b300000000000000010000000000")),
            before = hex("a0e3b30000000000a0e3b30000000000"),
            replacement = NativeReplacement.Bytes(hex("c4e3b30000000000c4e3b30000000000")),
            offset = 32,
        ),
        NativeEdit(
            name = "Extend text section to include widget selector code",
            pattern = NativePattern(hex("1400000001000000060000000000000000007600000000000000760000000000a0e3b30000000000000000000000000040000000000000000000000000000000")),
            before = hex("a0e3b30000000000"),
            replacement = NativeReplacement.Bytes(hex("c4e3b30000000000")),
            offset = 32,
        ),
        // _MessageItemContent: name the recipients only in Sent. Deleted then shows the sender, like its avatar.
        NativeEdit(
            name = "Deleted list sender",
            pattern = NativePattern(hex("02f040f8a28319f85f0400f121010054a0035df8")),
            before = hex("5f0400f121010054"),
            replacement = NativeReplacement.Bytes(hex("5f0800f120010054")),
            offset = 8,
        ),
    )

    /**
     * Requests must never reach the mobile Messages endpoints, even if the app falls back to another HTTP client.
     * The renamed paths exist only inside MessagesEngine. Each pattern starts with the snapshot's length byte.
     */
    private val paths = listOf(
        "mobile/messages/received/byBox", "mobile/messages/sent/byBox", "mobile/messages/deleted/byBox", "mobile/addressbook",
        "mobile/messages/status", "mobile/messages/statuses", "mobile/messages/importance", "mobile/message/withdrawn", "mobile/messages",
    ).map { path ->
        NativeEdit(
            name = path,
            pattern = NativePattern(byteArrayOf((path.length * 2 or 0x80).toByte()) + path.toByteArray(Charsets.US_ASCII)),
            before = "mobile".toByteArray(Charsets.US_ASCII),
            replacement = NativeReplacement.Bytes("webmsg".toByteArray(Charsets.US_ASCII)),
            offset = 1,
        )
    }

    private val build = EduVulcanBuild.nativeBuild(
        EduVulcanBuild.messagesSha256, gates + paths, mapOf(EduVulcanBuild.premiumSha256 to EduVulcanBuild.combinedSha256),
    )

    fun apply(library: ByteArray): ByteArray = NativePatcher.apply(library, listOf(build))
}
