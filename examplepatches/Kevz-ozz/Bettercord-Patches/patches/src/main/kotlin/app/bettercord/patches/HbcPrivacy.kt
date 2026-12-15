package app.bettercord.patches

import app.morphe.patcher.patch.PatchException
import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Exact, inspected HBC98 functions. No eval, runtime hook, remote loader or settings dependency. */
internal object HbcPrivacy {
    const val ORIGINAL_SHA256 = "d13445048e91d544a630bd88f2fed60d7785bf2d85ea24eb5b790b358fd16202"
    data class Target(val id: Int, val name: String, val offset: Int, val size: Int,
                      val header: String, val sha256: String, val promise: Boolean, val expandedHeaderHash: String)
    private fun toHex(bytes: ByteArray): String {
        val hex = "0123456789abcdef"
        val out = CharArray(bytes.size * 2)
        for (i in 0 until bytes.size) {
            val v = bytes[i].toInt() and 255
            out[i * 2] = hex[v ushr 4]
            out[i * 2 + 1] = hex[v and 15]
        }
        return String(out)
    }
    fun digest(bytes: ByteArray, algorithm: String = "SHA-256") =
        toHex(MessageDigest.getInstance(algorithm).digest(bytes))
    fun hex(value: String): ByteArray {
        val len = value.length / 2
        val out = ByteArray(len)
        for (i in 0 until len) {
            val hi = Character.digit(value[i * 2], 16)
            val lo = Character.digit(value[i * 2 + 1], 16)
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }
    private inline fun checkSpec(condition: Boolean, message: () -> String) {
        if (!condition) throw PatchException(message())
    }

    fun verifyOriginal(bytes: ByteArray) {
        checkSpec(digest(bytes) == ORIGINAL_SHA256) {
            "Unsupported Discord JavaScript bundle; use the original 357.17 - Stable APKM"
        }
    }
    /** Same check, streamed: never holds the 55 MB bundle in memory on the patching device. */
    fun verifyOriginal(file: File) {
        checkSpec(streamDigest(file, "SHA-256", file.length()) == ORIGINAL_SHA256) {
            "Unsupported Discord JavaScript bundle; use the original 357.17 - Stable APKM"
        }
    }
    private fun streamDigest(file: File, algorithm: String, length: Long): String =
        toHex(streamDigestBytes(file, algorithm, length))
    private fun streamDigestBytes(file: File, algorithm: String, length: Long): ByteArray {
        val digest = MessageDigest.getInstance(algorithm)
        file.inputStream().use { input ->
            val buffer = ByteArray(1 shl 20)
            var left = length
            while (left > 0) {
                val read = input.read(buffer, 0, minOf(buffer.size.toLong(), left).toInt())
                if (read < 0) break
                digest.update(buffer, 0, read)
                left -= read
            }
        }
        return digest.digest()
    }

    // HBC98 opcodes (Hermes 250829098 BytecodeList.def) and the pinned bundle's string IDs.
    const val OP_NEW_OBJECT = 4; const val OP_GET_GLOBAL = 61; const val OP_GET_BY_ID = 69; const val OP_TRY_GET_BY_ID = 72
    const val OP_CALL1 = 108; const val OP_CALL2 = 110; const val OP_RET = 118
    const val OP_LOAD_PARAM = 137; const val OP_LOAD_CONST_STRING = 144; const val OP_LOAD_UNDEFINED = 147; const val OP_LOAD_FALSE = 150
    /** String table IDs of "Promise", "resolve" and "" in the pinned 357.17 bundle. */
    const val PROMISE_ID = 29; const val RESOLVE_ID = 202; const val EMPTY_STRING_ID = 255
    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }
    // GetGlobalObject r6; TryGetById r7,r6,cache0,Promise; GetById r8,r7,cache1,resolve; Call1 r6,r8,r7; Ret r6.
    // r6+ are GC-visible pointer-capable registers in all inspected Promise targets;
    // r0..r5 can be reserved number/non-pointer registers in Hermes V1.
    // Keep the Promise contract of track()/drain()/send(); do not return undefined to .then() callers.
    val resolvedPromise = bytes(OP_GET_GLOBAL, 6, OP_TRY_GET_BY_ID, 7, 6, 0, PROMISE_ID and 255, PROMISE_ID ushr 8,
        OP_GET_BY_ID, 8, 7, 1, RESOLVE_ID and 255, RESOLVE_ID ushr 8, OP_CALL1, 6, 8, 7, OP_RET, 6)
    // Match Sentry's own empty-envelope branch: Promise.resolve({}), not an undefined response.
    // NewObject is opcode 4. 1.3.6 and earlier wrote 9 (NewFastArray), which made the rest of the stub misdecode.
    val resolvedEmptyObject = bytes(OP_GET_GLOBAL, 6, OP_TRY_GET_BY_ID, 7, 6, 0, PROMISE_ID and 255, PROMISE_ID ushr 8,
        OP_GET_BY_ID, 8, 7, 1, RESOLVE_ID and 255, RESOLVE_ID ushr 8, OP_NEW_OBJECT, 9, OP_CALL2, 6, 8, 7, 9, OP_RET, 6)
    val returnFalse = bytes(OP_LOAD_FALSE, 6, OP_RET, 6)
    val returnEmptyObject = bytes(OP_NEW_OBJECT, 6, OP_RET, 6)
    val returnEmptyString = bytes(OP_LOAD_CONST_STRING, 6, EMPTY_STRING_ID and 255, EMPTY_STRING_ID ushr 8, OP_RET, 6)
    // LoadConstUndefined r6; LoadParam r7, 2; Call1 r6, r7, r6; Ret r6 (invokes callback parameter directly).
    val callParam2 = bytes(OP_LOAD_UNDEFINED, 6, OP_LOAD_PARAM, 7, 2, OP_CALL1, 6, 7, 6, OP_RET, 6)
    val returnUndefined = bytes(OP_LOAD_UNDEFINED, 6, OP_RET, 6) // LoadConstUndefined r6; Ret r6.
    private val falseTargets = setOf("shouldCollectMetrics", "isTracing", "shouldRun", "isZoomedExperimentEnabled",
        "isJankScreenReportingEnabled", "isNavigationTTIEnabled", "recordComponentSpan",
        "isClickstreamEnabled", "clickstreamExperimentEnabled")
    private val emptyObjectTargets = setOf("expandEventProperties", "getLocation", "getReadyPayloadByteSizeAnalytics")
    private val emptyStringTargets = setOf("captureException", "captureCrash")
    fun stub(target: Target) = when {
        target.name in falseTargets -> returnFalse
        target.name in emptyObjectTargets -> returnEmptyObject
        target.name in emptyStringTargets -> returnEmptyString
        target.name == "timeRequire" -> callParam2
        !target.promise -> when (target.name) {
            "startRecordingAnalyticsEvents" -> bytes(OP_LOAD_UNDEFINED, 1, OP_RET, 1)
            "trackCrash" -> bytes(OP_LOAD_UNDEFINED, 8, OP_RET, 8)
            "recordLateComponentLayout" -> bytes(OP_LOAD_FALSE, 7, OP_RET, 7)
            else -> returnUndefined
        }
        target.name == "send" -> resolvedEmptyObject
        else -> resolvedPromise
    }
    // Hermes shares one body between functions with identical bytecode. Every target here owns its body:
    // trackAppUIViewed2 shared createThread_'s (forum posts, #93), trackHeartbeat shared poll-vote and
    // stage-join code, and the module-2 Set.add and Date.now() closures shared other modules' helpers.
    val analytics = listOf(
        Target(36181, "increment", 18762298, 94, "741715000080000000000020", "e16970c3eef7bb80231878c5c621c7dc16e9e443c84ca913b45ae2fa0826fb02", false, "eb97809aadf07cf6e93501bd45ad943fc5807d3baac56957f7ffb7e448d441b0"),
        Target(36182, "distribution", 18762392, 112, "9c1715000080000000000020", "e45b82396cc2b93273430b22b3dc4fba5c18bd2ce89102677499d2fab1911660", false, "e31ed36955ad5f5d353bcc4a525b0c0c4328c127ded93204adc049c560c909c4"),
        Target(36183, "_flush", 18762504, 181, "c41715000080000000000020", "3f6df30d1ab0679dc36ad8b3b7d9a1bbeb369f4c61259f4b67dfa59505c06dff", false, "94e4b34f158c200338bcd11f021c03dd89162d1a9d243d7ec22e7bad708660b7"),
        Target(25804, "track", 17530669, 286, "2d7f0b071ec13910170e0006", "1307de3dfccfd441d5aa379baae816fb49cacbf282c88eb2ce1284f85e3c65af", true, ""),
        Target(81771, "track", 27479552, 539, "004ea3071bc279201d0e0006", "6f0551bd1bb02204a8e0dc00ce8bffb72719c113c23e7686d0fd3150b9bad9e6", true, ""),
        Target(81775, "drainEventsQueue", 27480243, 248, "4c1b2e000080000000000020", "c73165f8d1969c6b03fc7063d3b303d83df2fa288911e7c61032dc9a6ba23440", true, "eee928f6b0324442f2c1ceba7b1e378c104ae968dd43f7fe7cc2f5020486e515"),
        Target(81776, "submitEventsImmediately", 27480491, 250, "741b2e000080000000000020", "51065e3fe391037bdb66fb7930fa51ff0ec054932315d6a143369c8223695cad", true, "939cf3c8a7ce4e111e8094b59a29ab48b66f3df01bfad809a19b0ea0ab394682"),
        Target(81777, "flushQueuedEvents", 27480741, 266, "9c1b2e000080000000000020", "261c0615f0fc13ca2159f79f9c7a51b23e3acf945f84775db9eef4bea3440828", true, "6c64f0e0b21b307bb5b256d1a429cdd440518bb9806887bd3ab86154590e516f"),
        Target(81778, "sendTelemetryEvent", 27481007, 346, "c41b2e000080000000000020", "f7c7af446dda7b2af33573eda4069a09c0ec89ad8df808c84b267434086f14c9", true, "a0a43c3be5b786725c834563bcccfb8210fc95024c29ac94a6840fa2c9743ea1"),
        Target(81774, "scheduleDrain", 27480091, 152, "241b2e000080000000000020", "680979d8917b709e720d55396600f119fa32926528394b8d307ec24890880c78", false, "00dae93e7fb24484a5dc8ca94374911751b968c4b82067eb4a5005943784f991"),
        Target(25807, "startRecordingAnalyticsEvents", 17530991, 13, "e0710f000080000000000020", "645fedb3791434b0327d0906ba36e9092b6011627c08db439b28a0b7415f2037", false, "2a64fd7f038b838273a1f75155f9141c35f27280e8234a039e5de4adb1682d3e"),
        Target(25739, "addBreadcrumb", 17528908, 84, "b8670f000080000000000020", "5fa55c2448f3d9c4bf490e17e58fdc787c0dce04c68f0771be58d56ff24c067b", false, "44cc1b2171c4616bc61cb485eb77e73c4ee2a0e7affcd807ca9a6cdde24051c9"),
        Target(25740, "expandEventProperties", 17528992, 710, "e0670f000080000000000020", "7319c5385d84232e7a47e9894f5218b61d0034c7fe756d79fc945734432bf6ef", false, "d2a6bdfde9538e95eedaabf18ef1f37a896574daa00cc0c13f995897f694c7e1"),
        Target(25741, "debugLogEvent", 17529702, 79, "08680f000080000000000020", "3d3c59df082abf96b8dd91f3405c9a489f4395caeef98ca04838ae87dbe4f261", false, "07744ef87c4399eb4fe94f393f302486f2ac095af0c01f32afcab12f707c99c6"),
        Target(25812, "trackNetworkAction", 17531098, 135, "a8720f000080000000000020", "bea26e11002e58387938143654c1dce81f5ca70e140688a5e4fe9957e3c05ad5", false, "9c5329bf678a1137918917bfa3972f56607432209a86a17deb6ae77ae63f4c1f"),
        Target(25815, "setCurrentImpression", 17531267, 52, "f8720f000080000000000020", "e713dc89e2021ff8fc92a631e4a8edab3aa12a30f449ae2f3b2de4167c7c3778", false, "71d3d7855af4266821148fcb7b8d0b53aba66817c652579472f11f7c88770613"),
        Target(25816, "cleanupImpression", 17531319, 52, "20730f000080000000000020", "3f6c710f7f03af76dd659b4c06f9693b7f968e21da84a36a323428cb09e8a1a4", false, "2c982fc67b398388d65a00154b1a3a5962b44edc29265c0eab36062954a1d5ef"),
        Target(25817, "setDebugTrackedData", 17531371, 59, "48730f000080000000000020", "ba84f35c7b4e187bb0093d1377a573033352a580977c514a073cdaf630153112", false, "e94f9cbdfd105a809f1ef49f2b6df27a91f998c4ce5fadfa1db24a01fb0d41b1"),
        Target(25818, "getLocation", 17531430, 51, "70730f000080000000000020", "6e06e66537b13f59b2ad45234c6238f2d71aaf36d4a5a0ea1cc19b0e3f7ce603", false, "0295b7939d1a3a06532a2bf70fb49790c2b896ad23dbd51df84ba50e2c5c8958"),
        Target(39253, "_trackHeartbeat", 19152267, 61, "34e016000080000000000020", "d14cf51b268445c00d2e53e156379ed065150d904316b822b963ee45b9e3a1a3", false, "f0fb85ad42813255c7d5305f6b094ac963d1b974920fa79d3403ff8737b39a47"),
        Target(45343, "isClickstreamEnabled", 19945180, 114, "3c5b1a000080000000000020", "8762fffa19a83dfcdde426d1242d9dc364442c6e4f146c4f0edd15529049903c", false, "633b9326000d2afd6a398409b78f14447aaa7e12370a5e6ef6f05c7f80b25cb0"),
        Target(45346, "clickstreamExperimentEnabled", 19945689, 35, "c45b1a000080000000000020", "fc6e646d0d16414ac56905a8be79898c03a7e2c7ddebeee3d0d63f7cc1dd091d", false, "4d9904a2d362f28c11646abfdaf327007119680936ef54f4ad1512ec41652720"),
        Target(37989, "trackImpression", 18976216, 397, "582116000080000000000020", "ffb443a5d5688355e3ce403c6f13fe145ff0763ffd235f5882a4c6631e991670", false, "405a4d70cbea790250f6eb81ccf8c479a23310a31e37edfe355d38c0dc293d37"),
        Target(37990, "useTrackImpression", 18976613, 131, "802116000080000000000020", "7c360f1080152e5658aa717b19b4c67b8e76af2c1249fa581c8909472440f88e", false, "639f3a6f572fa04084c7114b906ae794e2d09581e2e1e11a10e483a0c9e18b6a"),
        Target(59870, "trackSearchOpened", 22721511, 206, "acb122000080000000000020", "af9ca01637883438e0af0e5cd9ae999bbbc57e7b8a2ebb884b37024099683b47", false, "d362aa36df7100efd3900a1a6bcec78c229b1e2a1a23c8ab035a06fcc55ffe93"),
        Target(59871, "trackSearchStarted", 22721717, 322, "d4b122000080000000000020", "6b368c14c96cb1e89c57480c66b6cd27c615a5aacba320e3b97ff80f23af9026", false, "44c515ebd83fd285fe0f0bf17afd95445d6fb7d9fdc3adb2174ad3565b06b7c6"),
        Target(59872, "trackSearchResultClicked", 22722039, 429, "fcb122000080000000000020", "dbfaf3ea4256cf2a6643b85f9ef035ff282d4d87323fef574c198363e920a3ec", false, "3f6d12992c3c3456d0a02944b1c75ed3fd18522e03421e767d83004eb18bb137"),
        Target(59873, "trackSearchResultReturned", 22722468, 429, "24b222000080000000000020", "7078588d2e3b33371ec1a2718f77b703b25860ec9c63a70a826940d439959359", false, "790a399ea5e36e50a24c5520d00c60e4153d4358de3e223dd9cfb0d6bab514d2"),
        Target(59874, "trackSearchEmptyResult", 22722897, 300, "4cb222000080000000000020", "101c2885d020b54355de97038c565e5acf3268bc1f21415a1365598a7de611f0", false, "340b49885ea346e17f567cb00bf669daf54f7c8c760f78b75f7247f3cfa9c7bf"),
        Target(59875, "trackSearchEmptyMessageResult", 22723197, 300, "74b222000080000000000020", "a7bbcef1b9e5a892ad09e0c12b4194a1e23e5f66c50ef4ac5276c5fadcd22fa8", false, "260a814fb3441dfc43d802db593b8b56c1dabe513a6a4fc35050b1f222185736"),
        Target(59876, "trackSearchClosed", 22723497, 73, "9cb222000080000000000020", "81ecd728c34f886209ea38882a5c8a3d4397eac8d48ff04d9e2c876d79ef2c5f", false, "73207e92cb374624c52f003c6b9b42958f811ec1bdfe3a52825db79df2b7dae2"),
        Target(59877, "trackSearchIndexing", 22723570, 181, "c4b222000080000000000020", "45bd87575ef3aa84a31b6996fe7245dd1562f9b49398d955390f5c0d80a1a259", false, "341298eea904ef981db16b5c108391290e1efae7bc7d9ea091dd28f7a022cdbe"),
        Target(59878, "trackSearchHistoryClicked", 22723751, 194, "ecb222000080000000000020", "e7a98b61fa9923729c34124cbab14955552b39a3ca93d29388a94dd345bf6d46", false, "50ad5938d4bcb94491c740b8c883b15838e346e0ec9fad33900995ee12e898cd"),
        Target(59879, "trackSuggestedSearchClicked", 22723945, 176, "14b322000080000000000020", "c9ab4bd77c941875b08d8ff148854ad187582642472f3fce371f1ef1ef2491ee", false, "a61abb055327213a518a51cdf76bfe5202bd080ee0b7aef97410c5a3839d961e"),
        Target(59880, "trackSearchFilterAdd", 22724121, 298, "3cb322000080000000000020", "886fb340d8e9190ba3b8f86fb45b11e764fca25061198a97efb14b2fdf064716", false, "a36632d4e0131b42157ade4facd29f863e1c3b3706c790b4676f912fa5349e17"),
        Target(59881, "trackSearchFilterRemove", 22724419, 299, "64b322000080000000000020", "66cfccd1d11533e870e7bfb21f65c22b61aba606815e9986d1b7f9c34d8cb5b4", false, "7b95cc7e29cbc4f21c36349d9286e388501666d67126d224eb9437107d3530f1"),
        Target(59882, "trackSearchTabSelected", 22724718, 161, "8cb322000080000000000020", "2759c36fd5402d3df9684fb8409d20d7e601a7a1a0cd1d7907c04335d9cea58d", false, "122eb576151cdea8a3349326fa94c819c5038916870bfd5639b03828fcf176f1"),
        Target(64544, "logReadyPayloadReceived", 23782111, 509, "643a25000080000000000020", "c4bb8ae4d01ae1c62e7138c29e06cae4ed850d96feb6c90f5e19460dce42702e", false, "aac2287bbc02c5d8a3bb90622ac4cf26d055ba87b86a96506f552d0d61f9baf0"),
        Target(64546, "getReadyPayloadByteSizeAnalytics", 23782721, 872, "c43a25000080000000000020", "fa2fab97e14db248aee2037699c1638b25dc0213a23d14dba4beadd08c1adc49", false, "17bb087d11e5c0972388accd2fa5c33d09bd21ef83831e06f1e90fb3ca932081"),
        Target(64547, "logGatewayConnected", 23783593, 150, "ec3a25000080000000000020", "31bb466d6b99a0470c03fe3002b56981ee71cbc2f8e3334dee00aa6ed25ce107", false, "104bbe9c954240f140417e9ae21c296f717386a582f3353dc8603ec81b08df3a"),
        Target(64549, "logResumeAnalytics", 23783810, 318, "3c3b25000080000000000020", "56b3624417f5b726d2db32fe0739ed15355fa8a190cf7bf06440416b88806cce", false, "b55ad2c0c6f4207a1359eea64112abfab261e382d4dac67036c28f09a7fe7fb8"),
        Target(74723, "componentDidMount", 26143612, 405, "98e32a000080000000000020", "2586d7fc265eb008bb63a9be848a9c6388c70c65fb4794d4740cbb6828352890", false, "89f9ac05d0dd26feb33171872d3cc9abaebcfb14a29935eb82c4135681441c76"),
        Target(74724, "componentDidUpdate", 26144017, 1499, "c0e32a000080000000000020", "4e2b0322e7e3b5a96f2d02e17759493ab427767b80255e38215d7cf78c1cb389", false, "f2cb1c711a470c69064460142e61a85f9c46e433a3daddb07ae3de8f63b77a6c"),
        Target(74726, "_trackWithMetadata", 26145568, 163, "10e42a000080000000000020", "fbc28924a3bf27643e6ece601fada3aef65eea388628a2f814704208f50faf95", false, "619a04777fcebe54e2d7533036deb4ed1a9bbbd429dad9c53f766bf8ee02042f"),
        Target(76021, "_initialize", 26588511, 103, "08ab2b000080000000000020", "9ee1ad62d574547bf7884f3c15b565b3f0d661c4a5005f540ce5c1e815124d64", false, "019edcfa5f60fb745852ea7eb24a8f76aba07f14110ed7393c6dac2b3f6e4220"),
        Target(76023, "_trackStartSpeaking", 26588669, 236, "58ab2b000080000000000020", "8185a6d3c867b004286b10ef026aba0efec94cf96dd03ff7bb168917d975dd9e", false, "bd735b6fddc3cf6eb3e34d54a8d94594e2ca383bfbfe27ac4ad2324b82e5b12f"),
        Target(76024, "_trackStartListening", 26588905, 235, "80ab2b000080000000000020", "01ab03b01a180894fae090c1ea5eebdea384a51c4d1d5af86c6dc418b177e820", false, "3f86ec228a2afce0c426af6ac8e2f5bc41366aeb737ed8a12857a630c15f52bc"),
        Target(69145, "trackPlayableEvent", 24684233, 143, "00b327000080000000000020", "af67ca9ee368739e13c4126614dfdd3000ac32fac2423e550066c8747e7896f5", false, "bde0df8f7fd7803353ec5c5cefad4adf62797672cb495cd4feccef277caa5f72"),
        Target(58792, "useCheckpointStartedAnalytics", 22423618, 46, "a41022000080000000000020", "41fde46601f4e79ed912edde2705e9a7da9d64197a64fcc201beb5d3517dae54", false, "6c1b028b65069c3a732b53dd73b47b9d73a1848f1948fc825acd3d091ed41173"),
        Target(58798, "useCheckpointScreenshotAnalytics", 22423969, 33, "941122000080000000000020", "c7a5e801f7a506d320550e4c50b6321e8a212e9ab1568970d6a1d66865eaa38a", false, "d1761b9ad2e5966f6964a6a9573e3abd8c47329f9b24e839c6e3213f8bbd4882"),
    )
    val telemetry = listOf(
        Target(32817, "shouldCollectMetrics", 18294741, 86, "843f13000080000000000020", "8764c9a6e8cf8a7c54372cd647fadc7641111ecb1cd82217997a0349d0c0ac4e", false, "3b2a777ecc92887d4fc6433d67667c770425de5f3920bd86638d750e1d1c67c9"),
        Target(78018, "installWebsocketTelemetryHook", 27031084, 181, "88dd2c000080000000000020", "e22b435b1766033ac02081b8314c918b0f61857d432d89de3428631b387e31e2", false, "d04b7421ee3bdc37394a4f2f3ab6a2733945717aaccee471830d524613d2684e"),
        Target(27891, "append", 17880417, 88, "907710000080000000000020", "4e532714839ea353b588adca9b3faa74b73ccacb91bf1775de02d4007c282a88", false, "831deebb6d0117b86ce4781b81c495f9a3c2afd8615d33331ae5abc4f7350856"),
        Target(27894, "append", 17880567, 52, "087810000080000000000020", "d231a2042e9df306ba3c1d3c1b1003da71c1131470d2075f02e6f69eab75ce11", false, "491cea77e2c3b2d330a0656498a6085daf08d41d494567c5032d284ac886af65"),
        Target(20687, "isTracing", 16824891, 79, "f0ae0c000080000000000020", "030502836aa76deb4e41da3c4216195b48212ee3198a8f308337582bef1d100a", false, "0497a449b475c329d6fb7d2f068df3445013839a298e90bd9302b2513bc2bbe5"),
        Target(25656, "_initialize", 17520826, 183, "185a0f000080000000000020", "868607191757ea036d8ac3a7b08fb5de31c5ea385b5d33d4034e8b29cf3208fa", false, "63155f54b694a0768f43e0031ee827f4902540920f4633543b303101ad2d83a7"),
        Target(27869, "shouldRun", 17879340, 34, "487410000080000000000020", "48c352475d3129f1f4771e841f5a8f7399c1b7cd583e037c171d4758c9bbb5d3", false, "6709e2af3d91878a999522ff7d46fd2fdd66a9661734bd1e8727950caeceab36"),
        Target(27874, "isZoomedExperimentEnabled", 17879457, 35, "107510000080000000000020", "bfecf34ace7db22d2fa08a6f9e0041710f22cb4fd8cca22a6ab674a653557b4d", false, "146e187d7dcd7247dda26e5af734e63db14aae58bb18a55282f13b6b4abb7989"),
        Target(27880, "start", 17879718, 102, "a6d2100366c035080f050105", "1e35505324627d80e2c8fe42185c9f4665c4e0c2992041d4d4a11da78776b637", false, ""),
        Target(27886, "_kick", 17880115, 117, "c87610000080000000000020", "73b32bd550e713a1edd9b44ebc8b62e4262b8d383577b0ffcf2d04344a1dbfcc", true, "e1672d37f55b00f1e02f73ca2124a2d0dbdabcf396577f37b3951e1b92d3f7c0"),
        Target(45872, "_trackAppUIViewed", 20028443, 61, "f4ab1a000080000000000020", "5864bc3908f728b55b86dcde5dcb89a87caa31848c1b6f833a3f295701a9932b", false, "c70495558592e0f281002654160258cfce1c223398e47463c85b20cf947ad510"),
        Target(45876, "trackAppOpened", 20028687, 184, "a4ac1a000080000000000020", "7577de656e457c088ca14a731d810b48767f416a74cbed7b992cfca5c74bd375", false, "e39d3a1b2201a5ffb9deb256b6d09a763fb1a569c620ab1caf294a9cf6eb6ba7"),
        Target(45877, "trackAppUIViewed", 20028871, 106, "ccac1a000080000000000020", "1fc4f448fbe0c7c65ade6bfc7b2f882c4b3ba4c6d266c757b7977fc808d14d0b", false, "ac0a5bace2ad6842d4aab2b5a8f77bcd8b10009064eaf76dba9845535461496e"),
        Target(45879, "trackAppLaunchCompleted", 20028977, 120, "1cad1a000080000000000020", "37b9b3cec3a27c934699f7f99c61fd09ca0546dcc2c58cea00ea094b117b2689", false, "fb7cf91864a1688f407223569d3f4553e44c409dba451e6a70dd706fe15feaec"),
        Target(46021, "timeRequire", 20040705, 274, "2cc21a000080000000000020", "c71795d781560a5ad8c95b72bb85a83d234a70512fda21553a1162bdd96c2385", false, "1bd575f168265d864fca1f5dc16ba5ca8c8836e5712fc7a211d5985fc30ed93c"),
        Target(46760, "ttiRecorded", 20115167, 51, "80361b000080000000000020", "800a6d181c0bd70f5d5d4c85eac79f2ce72646df13de26a8b9476686f9b2c917", false, "9a4911cb9a824afe50661f586b860d78e0c47fff381d51a7c169dca3a35d52a1"),
        Target(46764, "trackAndroidArtProfileSnapshot", 20115394, 43, "20371b000080000000000020", "3cdf9a160887b87c65ff180205a71741b082884bd8eeb8a661ff787aa731fe44", false, "185a6bf27711958609be1733bcbc90de8f44f1ffea08973f0f28998941bc167c"),
        Target(67685, "_initialize", 24303379, 30, "e8da26000080000000000020", "9b9981bde838be474f83870472cb3f8f03f57a21c580e5663fa8d190e4487ee2", false, "1cdd11fca307c5d7e1202379e7043e28380668bffb7d85b8f1c94ade075d6325"),
        Target(71700, "isJankScreenReportingEnabled", 25196591, 140, "303229000080000000000020", "3c25521ef6bd2e7436866dfd24ae141fbd53ed1908cb1e36c95afec6b2acfa77", false, "afc81eee3bf4a95dfbc8bf7178e8e93decfd5fe5056c2d2669a7cad9daa7a170"),
        Target(73149, "isNavigationTTIEnabled", 25649978, 76, "e0f029000080000000000020", "d678b9dde0bcfd12492083993ac726d2c1c30ef4336f8926ea8a81067da409f3", false, "bf5db876fe166051fbc7bbeea7935ec9baa0d761195357da0e5dd745f9f7cdb9"),
        Target(58591, "beginNavigation", 22384755, 352, "04f221000080000000000020", "2c2dfe8905cb812deffc794cfdb548d8fcd85a2c98168f5bbdde7a47084af25b", false, "57e08da5260c8aa6d30ade29f3772b1d43c2906d63e88045db20ec4e6d394d6e"),
        Target(58592, "recordComponentSpan", 22385107, 486, "2cf221000080000000000020", "d1677590d32bdf0a48d9743fdecbde2cedb9902f6102b443a292ab232e03b06c", false, "271ec50d54a47ee2be0fa89ad89c3c39e2dd8f4bb534eb31458f765ee4377de0"),
        Target(58600, "recordLateComponentLayout", 22386351, 246, "6cf321000080000000000020", "bc68b2dd3b1797adda8c451b3b462e160295bf21ac9c653a2808ea3a09140a14", false, "4f4b5cc7b01035e1be3774e5a7d5ea83cdc4ca27379b55dd51864cf764be670a"),
        Target(58604, "flush", 22386962, 236, "0cf421000080000000000020", "bb8762238d0d7295f567a20eb08b348fbfeed6ea39bdf5d37d4a620c9d80405e", false, "c0785577e2ae111c6948788adb56af91fefba8b60452ac1317a7182ae4dcc800"),
        Target(75826, "trackHttpRequest", 26575783, 220, "d08c2b000080000000000020", "05b9cdfa19495bde0bd9510b7bfb2c105262e3e590cb5c3d1d680b910d897789", false, "0255980af9059126edc52678b65c6e1f33ce713ad3a59b09e9be249a7d0f59f1"),
        Target(76305, "_initialize", 26626853, 71, "0cd82b000080000000000020", "7c86cee25b8a616d0ad69bfcbdd347e32ffff043063244161ec073dda3e9c957", false, "0f079e8a8c420521200286fc84efc2b8401f2253e8ffb9aa4d5f912fe8047837"),
        Target(76308, "deliverPendingSessions", 26627072, 121, "84d82b000080000000000020", "51e05075afdfc5fb41cebc0ab552a0ef2f1dfe3e7a6f95c3afef529ade6b4768", false, "50a839042550cd5c90588cacf969c64d34fe770812e56a666ababc0f23f09977"),
        Target(76310, "attach", 26627213, 120, "d4d82b000080000000000020", "da539b6f534e26e127d320f59c8e51dee2a6a1c91b5e678d6a87777690411d9b", false, "55291dea4151fe679d5f062094e750de8dc58c25ea33c8e275bb5bec3edb1844"),
        Target(76311, "handleDispatch", 26627333, 192, "fcd82b000080000000000020", "346ad5a91d18a155a5938e49ef8edc9c961e03506c3c38e26c53fe785f57d066", false, "0c4cf4e5ffbd8f32ff13bb00e2e5c2bdd73509f57a4cf6da872d1cda9a8237f1"),
        Target(76312, "handleStateSettled", 26627525, 188, "24d92b000080000000000020", "bae9edbdd06ab6cc618ea37e6eefd1bb089334ca17f07404d9dedfd6cf8b3ba1", false, "58a170b82420d5115bb02e8d21e6730cd0a6e44049a7ffd71ba373d2f629dd17"),
        Target(76318, "handleAppStateUpdate", 26628640, 119, "14da2b000080000000000020", "1756006a56508c0d937e3b33faf9f42a1376b3401a207ee37245f3a3e7f6f5bc", false, "735b4fe28703a7ca140e6315d7e85419d2f2a5158adda5e89ce3bbcbaa51a232"),
        Target(76319, "handleConnectionOpenSupplemental", 26628759, 37, "3cda2b000080000000000020", "10b377298be94538d5588fdc149ab8dde7d9a85bb307e2a127d8eed4c0e6dbbb", false, "fbec2577dda98a1a0e4d20983d92f7f4bcd4a8306e2903a7bef8cdecb9234bb6"),
        Target(76320, "scheduleReport", 26628796, 69, "64da2b000080000000000020", "684a671692ced5d267b1260734431f7e1d5a65be736a21d0238cce11dd9759dd", false, "9cd4dbef00f2b961d998d82a6f2a362d69367894fa242318ff1e4be0286d5fc9"),
        Target(76321, "sendReport", 26628865, 211, "8cda2b000080000000000020", "5cc7d8b6afa7ad0673ad7cc952673d7cd1e72754b22a91d0fd4299557e076eb9", false, "51d907b3d6a0abf6983c988b1653f4c7cdaff9aa73b61d91b9b132c8d1a70427"),
        Target(77929, "handleChannelSelect", 27010581, 337, "e4ce2c000080000000000020", "84b61c7c29461d65fa32114d1ba955440575915dbdc775f72119a898b53514ff", false, "bf3394ca79372e96e476aabdc300b58777d056c948deea23d2f7bfa28a75f814"),
        Target(78058, "flushDelayLogs", 27037515, 162, "04e42c000080000000000020", "66d5feb0606482aa3a7837359bb40e4de53c0f1a436b92ec1d611f85c2d7a65d", false, "6fea7369e50647b95dbaa1ed6d98729b88055775d4edcc4e193ffaed29061958"),
        Target(78059, "onTimersDelayCallback", 27037677, 245, "2ce42c000080000000000020", "cbf029c365e6b909a4c37143738dcbf978f7f30d88c9a71407f109ac26600914", false, "f6cd709b3b3dd6f092bfe50d380ea42c00b786dd73f62d26ce549f7075cb1f37"),
        Target(78060, "setupLibdiscoreTimersMonitor", 27037922, 39, "54e42c000080000000000020", "a905b8afeaeffda495c8ed0aaf6ba91619d6949333ba4eca8a6f80454306fc4b", false, "0e85281a40720accb5aff31a6f3b85b3f057b4002f9cf63099d1be42cd3e8c5d"),
        Target(76301, "trackImageLoadMetric", 26626161, 189, "5cd72b000080000000000020", "be0d48352b0098b52148a7adcab7654f561f66b4e0623541586e3a9304ca29b2", false, "703fb9f3e2e68333e5c2dd4017b6e6f0e6a05f28cbe8f433df56c834ce789ed7"),
        Target(119548, "handleImageLoadMetricsBatch", 30604407, 33, "48a633000080000000000020", "d5177dfe0b14ab9f77b256206e7374488128b95458a89f9c3f66f410f2fd9301", false, "3914010c009eedd34f88262988b2c560ec32b59b15ca0f02913a4658a5d2a0b2"),
    )
    val crash = listOf(
        Target(80288, "send", 27304730, 179, "88af2d000080000000000020", "ad7335edf56533291444b12c4e6844289ae64d410985d797c332de40cd003036", true, "38cea19c6db29f8228f0baf8c6920db5c8dafabef36a0422072d3311fce829c3"),
        Target(25653, "initSentry", 17520531, 73, "a0590f000080000000000020", "c903e07e1eabede7ce6a994f9c064b341ede789d0c9e02750cc2ded446656f33", false, "31e90a4dd26787b067a300607ea8adfbf9df1ce022b13876049c02937a73e9be"),
        Target(22789, "addSentryBreadcrumb", 17107072, 96, "6cdc0d000080000000000020", "378e7f866ebda7d81f2448cd60dabc28f28314723cff003245e67ea4125d07fb", false, "3d74cbce0ebc625b397b4d0c84303848ac40eee4a50f3d5ecb65164b4dc38493"),
        Target(25633, "setUser", 17517173, 104, "70560f000080000000000020", "dd11d514a88686bc125ab85ff7b80d6f36ab8dad43db8991aa7952ab5993fc2f", false, "a25b132dc38bbb8864c0dd910087ea0ec22ac885898e3fc8936a78d117d93681"),
        Target(25634, "clearUser", 17517277, 78, "98560f000080000000000020", "d8ddf57968ab5987f9fcf6374d34c7d995d05554eff26a87997eb11cdfea442a", false, "94c853ed0cd8a6cc41ae77a0a90d06030c375b652646dda9098fc3ee8777c0a7"),
        Target(25635, "setTags", 17517355, 48, "c0560f000080000000000020", "d04f4a6850b86493f799312ddd1362533fb4df1540f9c6156a8cde242efd9775", false, "e91da29f8372212e55b96bbf2b0b8f50d48f49c808057f03552248f5fa949266"),
        Target(25636, "setExtra", 17517403, 48, "e8560f000080000000000020", "dfa88effee656475dcbadd335c04695925b9f5df6d40d34d5f02e4fb647727e0", false, "a0fab920762608c0b5a23824f3b1e22c70db06354076661de736cba56ce652e5"),
        Target(25637, "captureException", 17517451, 87, "10570f000080000000000020", "6b4bf6f1313589e768f7fa16680b7b223ecc0c7ba038edb303206b69037c9a96", false, "b05358d7281363d53accbe434940d8afc79126d58566beb9503d2535c6eb0723"),
        Target(25638, "captureCrash", 17517538, 161, "38570f000080000000000020", "c13137b1bd056155caf76cc772658fdf5ffac9c08389ed24d1b1279c8ac7708c", false, "be404c16fd050b8752f8019e93b71274c1e4c58cc7ccd8c84a346eae6faacb75"),
        Target(25639, "captureMessage", 17517699, 90, "60570f000080000000000020", "8188a2a53775645030fffce732d943092091ce0b2008f000989f07b02f8d5bd8", false, "398bbcfc19620438215a614393037770da8bfa246f5a4452447aeef89eefdaa5"),
        Target(25640, "addFeatureFlag", 17517789, 106, "88570f000080000000000020", "17d757f1ba2469b8723058f9bb784b5880cf192e964f084d3cfd55ffa978cdaf", false, "3b0911ee180133d9bf5bd298355c0d877944b1800000639f20f91121ad183cd9"),
        Target(25641, "addBreadcrumb", 17517895, 54, "b0570f000080000000000020", "4b3d2bdc2a9fbf1ce0a2fce383d7a5b739b131edad9d1a57435ceb3c10de6d60", false, "2d44fd84e2fa5f2c1f98514f65277abf3c69d78aad1e1eb3fc6d945b71bf0b14"),
        Target(25647, "getLastCrashReport", 17518196, 35, "b0580f000080000000000020", "379c46f8a3cfb3871b6978ce95e9ff637035b1ba6e9673a520689ea0e07410f2", true, "de1e441d430e930b012026b42159acdd520e0a2dccab34af112086e5e0818067"),
        Target(25652, "trackCrash", 17519261, 1270, "78590f000080000000000020", "13537fcff5bf05ce257f2c31cb33afa3edaf6c3f02e718268d0f5993e7f17033", false, "368241d065471fec5a940d26d1ba6fe8094f183f12db10fc63176283a1b8e6de"),
        Target(78061, "init", 27037961, 23, "7ce42c000080000000000020", "268a12403bedf68c882206ffec300dd8a77fd77c373b1efc1e3b6bca7534f2d8", false, "ef5c67798ee9bc07c26c7f68925584add86087b216c52e826b6840af6cadb1fc"),
    )

    fun rewrite(bytes: ByteArray, targets: List<Target>): ByteArray {
        checkSpec(bytes.size >= 148) { "Truncated Hermes asset" }
        val header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        checkSpec(header.getInt(8) == 98 && header.getInt(32) == bytes.size) { "Invalid HBC98 file header" }
        val inputFooter = MessageDigest.getInstance("SHA-1").apply { update(bytes, 0, bytes.size - 20) }.digest()
        checkSpec(inputFooter.contentEquals(bytes.copyOfRange(bytes.size - 20, bytes.size))) { "Invalid HBC footer" }
        // Validate all targets before changing anything; allow previously selected *other* privacy groups.
        for (target in targets) {
            checkSpec(bytes.copyOfRange(128 + target.id * 12, 140 + target.id * 12)
                .contentEquals(hex(target.header))) { "HBC header changed: ${target.name} #${target.id}" }
            val small = 128 + target.id * 12
            if (target.expandedHeaderHash.isNotEmpty()) {
                val expanded = (((header.getInt(small + 4) ushr 14) and 255) shl 24) or (header.getInt(small) and 0x1ffffff)
                checkSpec(digest(bytes.copyOfRange(expanded, expanded + 40)) == target.expandedHeaderHash) {
                    "HBC expanded header changed: ${target.name} #${target.id}"
                }
            }
            checkSpec(digest(bytes.copyOfRange(target.offset, target.offset + target.size)) == target.sha256) {
                "HBC body changed: ${target.name} #${target.id}"
            }
        }
        val result = bytes.copyOf()
        for (target in targets) {
            val stub = stub(target)
            checkSpec(stub.size <= target.size) { "Stub exceeds target body size: ${target.name} #${target.id}" }
            // Unreachable (opcode 0) padding removes the old body and leaves valid instruction boundaries.
            result.fill(0, target.offset, target.offset + target.size)
            stub.copyInto(result, target.offset)
        }
        // Same length/tables/debug maps; only selected function bodies and the mandatory footer change.
        val footer = MessageDigest.getInstance("SHA-1").apply { update(result, 0, result.size - 20) }.digest()
        footer.copyInto(result, result.size - 20)
        return result
    }
    /**
     * Identical result to [rewrite], applied in place: validates every target first, then only
     * the selected function bodies and the SHA-1 footer are written. Streams the footer hashes
     * instead of loading and copying the whole bundle once per selected privacy group.
     */
    fun apply(file: File, targets: List<Target>) {
        RandomAccessFile(file, "rw").use { raf ->
            val length = raf.length()
            checkSpec(length >= 148) { "Truncated Hermes asset" }
            fun read(offset: Long, size: Int) = ByteArray(size).also { raf.seek(offset); raf.readFully(it) }
            val header = ByteBuffer.wrap(read(0, 128)).order(ByteOrder.LITTLE_ENDIAN)
            checkSpec(header.getInt(8) == 98 && header.getInt(32).toLong() == length) { "Invalid HBC98 file header" }
            checkSpec(streamDigestBytes(file, "SHA-1", length - 20).contentEquals(read(length - 20, 20))) {
                "Invalid HBC footer"
            }
            for (target in targets) {
                val compact = read(128L + target.id * 12L, 12)
                checkSpec(compact.contentEquals(hex(target.header))) { "HBC header changed: ${target.name} #${target.id}" }
                val words = ByteBuffer.wrap(compact).order(ByteOrder.LITTLE_ENDIAN)
                if (target.expandedHeaderHash.isNotEmpty()) {
                    val expanded = (((words.getInt(4) ushr 14) and 255) shl 24) or (words.getInt(0) and 0x1ffffff)
                    checkSpec(digest(read(expanded.toLong(), 40)) == target.expandedHeaderHash) {
                        "HBC expanded header changed: ${target.name} #${target.id}"
                    }
                }
                checkSpec(digest(read(target.offset.toLong(), target.size)) == target.sha256) {
                    "HBC body changed: ${target.name} #${target.id}"
                }
            }
            for (target in targets) {
                val stub = stub(target)
                checkSpec(stub.size <= target.size) { "Stub exceeds target body size: ${target.name} #${target.id}" }
                val body = ByteArray(target.size)
                stub.copyInto(body)
                raf.seek(target.offset.toLong())
                raf.write(body)
            }
            // Same-process writes are visible to the streamed read; no flush to disk needed.
            val footer = streamDigestBytes(file, "SHA-1", length - 20)
            raf.seek(length - 20)
            raf.write(footer)
        }
    }
}
