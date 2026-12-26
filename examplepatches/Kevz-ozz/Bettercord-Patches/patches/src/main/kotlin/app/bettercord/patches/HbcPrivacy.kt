package app.bettercord.patches

import app.morphe.patcher.patch.PatchException
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

/** Exact, inspected HBC98 functions. No eval, runtime hook, remote loader or settings dependency. */
internal object HbcPrivacy {
    const val ORIGINAL_SHA256 = "6626d0171410cd04ee263e5ca3143c394aa3e9bb02de7149f07f846041c93271"
    data class Target(
        val id: Int,
        val name: String,
        val offset: Int,
        val size: Int,
        val header: String,
        val sha256: String,
        val promise: Boolean,
        val expandedHeaderHash: String,
    )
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
    fun digest(bytes: ByteArray, algorithm: String = "SHA-256") = toHex(MessageDigest.getInstance(algorithm).digest(bytes))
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
            "Unsupported Discord JavaScript bundle; use the original 359.24 - Stable APKM"
        }
    }

    /** Same check, streamed: never holds the 55 MB bundle in memory on the patching device. */
    fun verifyOriginal(file: File) {
        checkSpec(streamDigest(file, "SHA-256", file.length()) == ORIGINAL_SHA256) {
            "Unsupported Discord JavaScript bundle; use the original 359.24 - Stable APKM"
        }
    }
    private fun streamDigest(file: File, algorithm: String, length: Long): String = toHex(streamDigestBytes(file, algorithm, length))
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
    const val OP_NEW_OBJECT = 4
    const val OP_GET_GLOBAL = 61
    const val OP_GET_BY_ID = 69
    const val OP_TRY_GET_BY_ID = 72
    const val OP_CALL1 = 108
    const val OP_CALL2 = 110
    const val OP_RET = 118
    const val OP_LOAD_PARAM = 137
    const val OP_LOAD_CONST_STRING = 144
    const val OP_LOAD_UNDEFINED = 147
    const val OP_LOAD_FALSE = 150

    /** String table IDs of "Promise", "resolve" and "" in the pinned 358.15 bundle. */
    const val PROMISE_ID = 29
    const val RESOLVE_ID = 201
    const val EMPTY_STRING_ID = 255
    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    // GetGlobalObject r6; TryGetById r7,r6,cache0,Promise; GetById r8,r7,cache1,resolve; Call1 r6,r8,r7; Ret r6.
    // r6+ are GC-visible pointer-capable registers in all inspected Promise targets;
    // r0..r5 can be reserved number/non-pointer registers in Hermes V1.
    // Keep the Promise contract of track()/drain()/send(); do not return undefined to .then() callers.
    val resolvedPromise = bytes(
        OP_GET_GLOBAL, 6, OP_TRY_GET_BY_ID, 7, 6, 0, PROMISE_ID and 255, PROMISE_ID ushr 8,
        OP_GET_BY_ID, 8, 7, 1, RESOLVE_ID and 255, RESOLVE_ID ushr 8, OP_CALL1, 6, 8, 7, OP_RET, 6,
    )

    // Match Sentry's own empty-envelope branch: Promise.resolve({}), not an undefined response.
    // NewObject is opcode 4. 1.3.6 and earlier wrote 9 (NewFastArray), which made the rest of the stub misdecode.
    val resolvedEmptyObject = bytes(
        OP_GET_GLOBAL, 6, OP_TRY_GET_BY_ID, 7, 6, 0, PROMISE_ID and 255, PROMISE_ID ushr 8,
        OP_GET_BY_ID, 8, 7, 1, RESOLVE_ID and 255, RESOLVE_ID ushr 8, OP_NEW_OBJECT, 9, OP_CALL2, 6, 8, 7, 9, OP_RET, 6,
    )
    val returnFalse = bytes(OP_LOAD_FALSE, 6, OP_RET, 6)
    val returnEmptyObject = bytes(OP_NEW_OBJECT, 6, OP_RET, 6)
    val returnEmptyString = bytes(OP_LOAD_CONST_STRING, 6, EMPTY_STRING_ID and 255, EMPTY_STRING_ID ushr 8, OP_RET, 6)

    // LoadConstUndefined r6; LoadParam r7, 2; Call1 r6, r7, r6; Ret r6 (invokes callback parameter directly).
    val callParam2 = bytes(OP_LOAD_UNDEFINED, 6, OP_LOAD_PARAM, 7, 2, OP_CALL1, 6, 7, 6, OP_RET, 6)
    val returnUndefined = bytes(OP_LOAD_UNDEFINED, 6, OP_RET, 6) // LoadConstUndefined r6; Ret r6.
    private val falseTargets = setOf(
        "shouldCollectMetrics", "isTracing", "shouldRun", "isZoomedExperimentEnabled",
        "isJankScreenReportingEnabled", "isNavigationTTIEnabled", "recordComponentSpan",
        "isClickstreamEnabled", "clickstreamExperimentEnabled",
    )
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
        Target(39183, "increment", 18979026, 96, "b0501d000080000000000020", "90156b3ecca5521e878ff9d332611d4e09f41094ac456c050d4c3548b90793aa", false, "3470bd56c6d7c2b95c87716561d7b6a96f5fc2a7027df5e809455e334277b789"),
        Target(39184, "distribution", 18979122, 114, "d8501d000080000000000020", "76858244b2399ad58fde90e2f0b73d1ae73de4ee4df119bcd6cea331223305ad", false, "db83814ea899d9d3e731c238cf522b4c1e87f09e1fab9f4dcdbcdd3626e6cf2d"),
        Target(39185, "_flush", 18979236, 181, "00511d000080000000000020", "6f27fa5857b646b2a2b06eb23b2db6398eb3b31530d45b82c8732ea71360bdfc", false, "414850e1ee38cc2df5821623e1b7ff888d1ea7c2a760328d1ad49100be9498a1"),
        Target(26414, "track", 17537846, 286, "369b0b071e813910170e0006", "49f25683aae7625290000b335f02ec8add563e2824308db650c139f27868ee75", true, ""),
        Target(83675, "track", 27738556, 539, "bc41a7071b8279201d0e0006", "55dd0a64c5e306b9f8b1bf212d615195944878668c00979d6edd8f92828d87e5", true, ""),
        Target(83679, "drainEventsQueue", 27739247, 248, "68c735000080000000000020", "f17706522c3b25ef194964eb4a23f0bd02d94aaf3a952b65db0a767fc95d0798", true, "0e3b93cdd4117985db5f89452f907457ac25dc4e543aa6f881bce6f36acfe1cc"),
        Target(83680, "submitEventsImmediately", 27739495, 250, "90c735000080000000000020", "90e1c7856b8d9355256df1aa4894de63a02c681e21e7198407090d6bf9598ddb", true, "87f4fc2c16fea2497b1cb8a4c85ae3354b8d1f45df568cc9193afcb17434694c"),
        Target(83681, "flushQueuedEvents", 27739745, 266, "b8c735000080000000000020", "d4373100fbfb02c1a73ca6e2e4689b1514a20fb79cd2be4a0e843948782bf782", true, "41d7a92a7dd550e340f620ba2c27eb8d9d8add05ec98cfa5d8c30e6c0182f590"),
        Target(83682, "sendTelemetryEvent", 27740011, 346, "e0c735000080000000000020", "ac6e58b76b0d31bad2d75fa83b29b6f0c7d2ee8c047eeec8da2d69d9b0d853f7", true, "951f6857e8532464e2a8fddb664f9533aa9ae3a164ee994dce384d5677f8cffd"),
        Target(83678, "scheduleDrain", 27739095, 152, "40c735000080000000000020", "c21b9e846bbc83aa5cb568ec5d0e9f2d78520d6f6a16144074a9fd24a7533095", false, "0f1ec99b9d06053df74fd8fcc32d33b01ecf1b17d1f4039980734295446aa56f"),
        Target(26417, "startRecordingAnalyticsEvents", 17538168, 13, "e41c16000080000000000020", "645fedb3791434b0327d0906ba36e9092b6011627c08db439b28a0b7415f2037", false, "3ca6987718dbf4c47fd09498840e546b57563e9b67be1f28b065bcfe81512f91"),
        Target(26349, "addBreadcrumb", 17536085, 84, "bc1216000080000000000020", "0299c454120b5e78289d0c32eb97143cf8f71af04626966e7af10b11b9e7bd77", false, "d94b3baec206a12e51b06c1a906d45cea072104f40c851256e4d5c26e6fcd750"),
        Target(26350, "expandEventProperties", 17536169, 710, "e41216000080000000000020", "d8e55dcb07659f812019546a0054d820e9d232773f02bd92461b7b5e9f900d22", false, "8a3cbac4c2c3b5015558eaf972dbebb47e0deb1d82dc6fbc35a12fcd215d1fc3"),
        Target(26351, "debugLogEvent", 17536879, 79, "0c1316000080000000000020", "1f90f51dc19eb9763f4257940b9561c71fdc92857f7a6188596bd8477ba0b826", false, "54e327029ee81d799d43e6bcf3bd62fce4fa7053ac63ebc6949a1cf27d8272b4"),
        Target(26422, "trackNetworkAction", 17538284, 135, "ac1d16000080000000000020", "a2b38dbaa5959bd73b9e6c38c51d055be6461fb02ec194d46bad73d031a0e77e", false, "1013c5fdfa649de0646d64f0d011abac5eda37aa9cef86b06872aafceac15d91"),
        Target(26425, "setCurrentImpression", 17538453, 52, "fc1d16000080000000000020", "5b4cc9a254166882ed8f22face4235ee5368b49fc936493582bc115edf8f2361", false, "696b98fb161833a96056aa046a3ca7fd5d6a07f4645a124903053333dce27ef1"),
        Target(26426, "cleanupImpression", 17538505, 52, "241e16000080000000000020", "83c0a68ebbc7e29dc31c58844492ae69624fd5ce808bb7547600eb74a8c4dd6c", false, "16d0d916252465e212635b54449a2c8899933c6a614965348cf2592e380f124f"),
        Target(26427, "setDebugTrackedData", 17538557, 59, "4c1e16000080000000000020", "b3dc778d5fdba18e5530f5d81a897956d2a7fbb50830722d96f8a99117013c64", false, "b29714778f974c11e1dd996cdbfa3481a0266f51e34a94cc6146b6ca68c27dae"),
        Target(26428, "getLocation", 17538616, 51, "741e16000080000000000020", "fe2a8db37f32845741acecdd3d41590207e2d7705ab813ab852ebdb697469a84", false, "b4410f32863543c19aa2c839277960b98c1c05e9afa58f6311f01640ee0d8a29"),
        Target(39723, "_trackHeartbeat", 19042420, 61, "a4a01d000080000000000020", "3378017622788d293aa0e6fe811766bf9dd9c90dd5bf49b8503493425f34f76c", false, "4c6bdc97ba73e477bad678b67b02d55b0bb009a6a49144783910a3d0675018c7"),
        Target(45981, "isClickstreamEnabled", 19944048, 114, "103021000080000000000020", "4ba6c6c824ec81edb021baf0de0c387e9b44864835267dc3e60815694184cf3e", false, "48bea9252bcaa80f2c845f1c9033a8a56b1a31ff35c77e57681db1bc680b6534"),
        Target(45984, "clickstreamExperimentEnabled", 19944555, 35, "983021000080000000000020", "f9875bb6e989800f451d7eaed866039ae48919390cf82fa956504bc3ff6dde9e", false, "ed2b799e467aacc4251fc399b6b557ac782bed33a36a5ce51640f2c6bb17279c"),
        Target(37575, "trackImpression", 18746767, 397, "4c641c000080000000000020", "5dde6a6d1286a69766f43036433097c15aac50083b8cbe8d8e2ccf9ffae05dae", false, "4add34612aabac9ff837c2ce1e2cbaf5f2811ae93ff15dd68ff5ea40dc06c6dc"),
        Target(37576, "useTrackImpression", 18747164, 193, "74641c000080000000000020", "bf7bfb3d566d758125857653b6f8f30d623ae8ece51628fff5eedcd383f41219", false, "de3f6d6eb0538a39c50a4f0579b3c662bde8411c6a399afeec1d01024797ee40"),
        Target(60234, "trackSearchOpened", 22593457, 206, "c87629000080000000000020", "9c1245b7222b63f541ac113518f4813e8f00ec4f0e87af9eb467448a95e14fe3", false, "5ef0d9a62a4098bec9264364a016d621c9ed02f1e7a93142cc218bd09450c786"),
        Target(60235, "trackSearchStarted", 22593663, 442, "f07629000080000000000020", "f5becf7ccc60f6274c5344ac8676b371e21dd855b5a910f0140bc4686b215125", false, "cd645bdaa4ba8982293aa0be98754f36cd9432f9b8af65fead4b1d82e9cd963b"),
        Target(60236, "trackSearchResultClicked", 22594105, 429, "187729000080000000000020", "c91f6703eec20df37823ab21e0ae53c586ccdd147cac3eda66c9e1e37ee531cb", false, "613f45c4d4566ed0e3719bc1e3830e373b6f692d749d36b303078462df49ff50"),
        Target(60237, "trackSearchResultReturned", 22594534, 429, "407729000080000000000020", "d10bb5d362b20f16cdb7bf124509524f47bbb57a5b3588ee6335c4223979f3e8", false, "02bc2299680288ff093d5b3cc124ce26626110cb6e288190ee15296d2684e4ea"),
        Target(60238, "trackSearchEmptyResult", 22594963, 300, "687729000080000000000020", "0eeb7b41819d89116057f83501302d58cc5cc3755ef38acf47c1b8f75ee2827a", false, "630161360be9b3ade789ae881557147758303bd876a38ec47efa1e9161ceaf8a"),
        Target(60239, "trackSearchEmptyMessageResult", 22595263, 300, "907729000080000000000020", "bd1e181a0c503832d4552592824aa2cce19db1e7f0de00f1b9559d400efd1316", false, "b2dc0bacc88af5d3137b73cc78c0ea4aca99286c32f0497f94b0ab4c841054c5"),
        Target(60240, "trackSearchClosed", 22595563, 73, "b87729000080000000000020", "6d32fdac11f42d534c5ac2c6b9847195f42b0d740fb67cd009aae191d7a7007b", false, "f6859f8c8a6fdaf16da718b466601652b3e7e2911938f64592c086e14e1196ae"),
        Target(60241, "trackSearchIndexing", 22595636, 181, "e07729000080000000000020", "7f7eea1af48a98e1b7235c9176131a2caee3fb450f8e9b5c8d072a59d1624b0b", false, "cb121837e9612fa7193013ce15c379aee7573df46d8a7a17f1fb994bae830d44"),
        Target(60242, "trackSearchHistoryClicked", 22595817, 194, "087829000080000000000020", "0892927b2d05a6c176c848898e59ed516be6d6d9527ce9f01e5f1d6391b3dc8b", false, "f8aec650305d9316bb6a1d20cd58ea600cdf2cdf464cd481782fc8251fcda661"),
        Target(60243, "trackSuggestedSearchClicked", 22596011, 176, "307829000080000000000020", "2106bc6b28c91dc3ff443b052e6d6327da1b2678d501d6d8a7238cc7efc42ce6", false, "b5d107b8f2a3ba6fca7ae498a8eaee98d880415689bf1a1d9896a45387f4548d"),
        Target(60244, "trackSearchFilterAdd", 22596187, 298, "587829000080000000000020", "b227e4a9a2fb6c3cf6b16cdad596d1ee3425cd56554a6aeee54f291b889d0217", false, "f1510d9bb65bfce7f93c2435aedaceae4507b6ba7cc0466a70e0b284ef73e24c"),
        Target(60245, "trackSearchFilterRemove", 22596485, 299, "807829000080000000000020", "682bb745b6256fc095ebd1cbbf86e9953d69424a4164f12a64699e793632f288", false, "00ce17797302807deea1a3174ab295df4f67350fe36dba15b80e2a9bec6ead5e"),
        Target(60246, "trackSearchTabSelected", 22596784, 161, "a87829000080000000000020", "7bb17ff1023c87a0f6dfaf53bdd09383b20d8cc459fcf714efcb3cd6f4d4482d", false, "da95b66ce6e0bbe0d376ec9c65086d18afe59985042ffeb3ef440fcec2f7bdd9"),
        Target(65826, "logReadyPayloadReceived", 23904762, 509, "60832c000080000000000020", "551ffc77bdad73d351d5819f9a2a753c7d2a538895aa0054c28615d17a6084e3", false, "cec744b9671ca9a8c65676438579a780c6125aadc6467695335f9b508d35d04c"),
        Target(65828, "getReadyPayloadByteSizeAnalytics", 23905372, 872, "c0832c000080000000000020", "30fd3f040ac86520ba2af72c2b4ac96ad7c90f7e1b2661e98bd58eafc3fc0865", false, "3a2ca4460d82a070535ccd51d711bfbb9ddccd29593defcb06d63a215601267f"),
        Target(65829, "logGatewayConnected", 23906244, 150, "e8832c000080000000000020", "21d6861c3e409ebcb6d61b3f226adb6cce4c2576c976829a661a2aec8347f7cf", false, "f47fb3ed12e2af16f1973a269b94cf968fbab7308add09fa55d11bb203119ddb"),
        Target(65831, "logResumeAnalytics", 23906461, 318, "38842c000080000000000020", "b09e0082a168441b2a854f0d00b1c634b62cee2e8eb5e9254f30a7f4ff9d34a5", false, "40974d0839a11390b2e0ce6c8d333c3cfaa7ff9d4e9e8216d71909d67b5d810e"),
        Target(76542, "componentDidMount", 26388086, 405, "e88232000080000000000020", "1ce06a5af7214aa128ff12a52e74dcd093efdab51e189e1623bd93a19cd381b1", false, "4acf32582400a3a3cab385b5468479bc0c9ee79646c2eacff81af3a9d3897d0b"),
        Target(76543, "componentDidUpdate", 26388491, 1499, "108332000080000000000020", "a18e38e05d1e14573a63561ea7f84d6d4266cc806ce97f17b55b655114ea5c65", false, "350b15f18d524c9507793f47ce30df1f1970dd0267eeb60f48c3876afd63b6ad"),
        Target(76545, "_trackWithMetadata", 26390042, 163, "608332000080000000000020", "1f5a7c4caf5a783c1bed7e60165f2d2752368e36011355032fdfea411e97d0b9", false, "0a5148177bb340d2ce407c451b3df29b3d3968950928aa14a1c0cd8a0ca5269c"),
        Target(77875, "_initialize", 26842380, 103, "b84f33000080000000000020", "b9aade9e4d91b5f564d02def7ba391fde8e5ce8e6dcb1249cf839e6b09a6ca76", false, "8d4638063ce2fff531d44baf98fb78ee6a24b60a6a4d74b14c3e6e04c2d7e893"),
        Target(77877, "_trackStartSpeaking", 26842538, 238, "085033000080000000000020", "eea00dec5804feabd7ce5ad4fd139b63df9eed031b638297bc7c591a2b1dcedb", false, "e515f8a3d7fa707b45d0331115868dd1c486536896554ed049a99e8e5739b33c"),
        Target(77878, "_trackStartListening", 26842776, 237, "305033000080000000000020", "55869c0391a3333e507325e298aaf8fa7b554cd92a912aab8ef5af68869822ac", false, "776be6e7fccde6c022c0eb35031cadb375136b88974774861b9e381e4c408988"),
        Target(70768, "trackPlayableEvent", 24852974, 143, "70342f000080000000000020", "967a31254c2ba4be13ac6bb134f8143b395804ecf788c5577fdfc7e9f155bd98", false, "d4bc1122ab8f5f5beca20dc344f0faa56cfc808ab09348ad5ae0e317a2c5d0ce"),
        Target(59118, "useCheckpointStartedAnalytics", 22290296, 46, "78d028000080000000000020", "5cfa699afad3a206407924cf4915a476a749497251c44ea5ab1dd3f67e3ae2ab", false, "80460cb4f0c80f4dee0bea1a20d278bdd2426d91915e9763086e0f5c47fca3c0"),
        Target(59124, "useCheckpointScreenshotAnalytics", 22290647, 33, "68d128000080000000000020", "5ef987146c0ad49b6218db3da8c785cb6fa3553a5289611f8b6fa45edf0abad7", false, "d66b39297fb92a50efb975d53d28db960b0c724263d24f4f05ff86ece252d0a0"),
    )
    val telemetry = listOf(
        Target(33638, "shouldCollectMetrics", 18316341, 86, "e8171a000080000000000020", "866f21b012bf2d29f21b6637071fa0ca9bf03a1884c56ade2fb53b610e8ba43d", false, "b083a966711d036ae4447ec524d24ade5b0622d5fc5f15da5e4350884a891dac"),
        Target(79913, "installWebsocketTelemetryHook", 27289489, 181, "6c8934000080000000000020", "7f398672f0d40f18b94019dc3ea711ccc3d6cc9dd3abfc38fdf7273e1b35d175", false, "6741aae54d46124e1ca6089a754bd16171adda8156ad956533390074aece968e"),
        Target(28517, "append", 17889718, 88, "843317000080000000000020", "198cdf72aac05c3d2f3980ac4fabddf7e6fc40e5f4c11cda88e01c0dd216369a", false, "5fd7c194979bdbd19aea2a9eec423abb636c9db71e4cd33787314260d1be2688"),
        Target(28520, "append", 17889867, 52, "fc3317000080000000000020", "59a4530ae1ba0b00f6458f7b2208395a0d2ae7d65c2b5b1e6884fc05ae4e4aa2", false, "e0579c20ab9a6cca3125e8406eb5c0db24a143932c4582d6b125955df3212893"),
        Target(21291, "isTracing", 16829031, 79, "4c4213000080000000000020", "457b1701a267803a664a9b53f84124613c33cd9dedfdceb78321f8de15779e4f", false, "4ce63de88eea1399f5e4eb7f4c85c675f176d27fb15d8f2590e5045e9712f59c"),
        Target(26266, "_initialize", 17528006, 183, "1c0516000080000000000020", "47efa8324249dea803154272d47a571658f0b17bcbf6a9759e7f68fe1bd7acb5", false, "7c28ed11c5a50823d798fc1900ec96000d7db3d717c84b18108a16df6792bc22"),
        Target(28495, "shouldRun", 17888641, 34, "3c3017000080000000000020", "893a0adc5b3bef5b4f9fc1039e680c5300141ed5f8f7b3e46b2cde1721e339f4", false, "00ebb5f45bb7d5564e24a75c37bf1397f40103fc78de9e5d8d1354a4c7945554"),
        Target(28500, "isZoomedExperimentEnabled", 17888758, 35, "043117000080000000000020", "c88b87f0d15b56be7d712908438e431b270ec8960ae61f86cf8b0365069b3887", false, "fa44a79ee2887e3c00fcd0dae31b0440eeddb58fa21a89ad83084083ca0c3df8"),
        Target(28506, "start", 17889019, 102, "fbf61003668035080f050105", "07d00518933d4fe5a7c7b50f27334bd9436415297ec1afc3e1d650ab69361093", false, ""),
        Target(28512, "_kick", 17889416, 117, "bc3217000080000000000020", "517bfb7a0faf2edf1207bfb2fc95bda99948f7eec54b320a25cfe559f5475600", true, "f8c8511d4764c4eadaae61567d15089dfa958d93b7a405625f5ab6ab8c9d2092"),
        Target(51602, "_trackAppUIViewed", 20915123, 61, "f47824000080000000000020", "ef93a88c5270f5e86c1bb41040edab9ccc10a971e823d95548ee120f50f341ef", false, "5948e49b83196fdc05330d112fe1cf9f8d85e59c07c8c17ca98b266216ddaad5"),
        Target(51606, "trackAppOpened", 20915367, 184, "a47924000080000000000020", "189cd067917c7403379b4a45a2c80c275906ac890ccb2091f0746c722d30f427", false, "689d3c7d203c6214cbdf62601cf785dc6a7d8964da1bd9872c12f6d5cb14f677"),
        Target(51607, "trackAppUIViewed", 20915551, 106, "cc7924000080000000000020", "32e4041500e3ff2f3399a897f4765bb70b36e774b56d54d652783c873480c917", false, "b3fa8a171f793722a2287b4451afa5dba74e6d783b63e91f551451f1a18ceb3f"),
        Target(51609, "trackAppLaunchCompleted", 20915657, 120, "1c7a24000080000000000020", "ff3ca3041232773d2da8646ea8f411f199607c0f582abd2acbe581e8779ff766", false, "eca50cc71b4f73c67a7a362b98d1242689d69d9230e86ebd7d1d8f1507cde782"),
        Target(51751, "timeRequire", 20927380, 274, "dc8e24000080000000000020", "505a3fd68f7be531605884de47ed50945f4f8fa3a64d58b24440c60c1dc84056", false, "039ebc1f87c7b59030a0793f61d5c5176ce6312625ec074942ecd1dcc7a172e9"),
        Target(52338, "ttiRecorded", 20986658, 51, "d0eb24000080000000000020", "62e5a367256bf583f61b3bdc5420b6c38da3424c151f42c445f7a02fd6b8533f", false, "98d9d544b5afc543291469ffdc2a7ec538b9e9c6a9b5662e92bd3d497665fcca"),
        Target(52342, "trackAndroidArtProfileSnapshot", 20986913, 43, "70ec24000080000000000020", "43e9447719c15a39859e0d41ba28fef996712a4f44763fcd797e5b795dd8151f", false, "84e9af7b3708891e3f96612027ea0400088f9d80b1333aedc11853b206bd0053"),
        Target(69285, "_initialize", 24471924, 30, "08582e000080000000000020", "bd3a6fc42dde002aa5ecfbcb314ce28650e2fc8cefaf47b9ce0f561327f38052", false, "1b3609c9078f0277e14092b9bf39b6aed0ab16a4636be0055a36682cac6a9cc2"),
        Target(73362, "isJankScreenReportingEnabled", 25381354, 140, "48b930000080000000000020", "540091a0ecd2ee257e30532904ef1b618195e99c240c0ab5f7fe4fb0f35a9d88", false, "f28275dad7039d3af944875e142bda152b2d278dbcbf2e6c468c13b6b65d6675"),
        Target(74910, "isNavigationTTIEnabled", 25877530, 76, "d08631000080000000000020", "efca9088ba20037464eea75db6a4a97c95290d899ad2acbe6ef4e47e15fefc39", false, "eccbcae1869db83a80a13a85e088e71bf2ee21f7922eb13c9149a89d3ddb6c94"),
        Target(58103, "beginNavigation", 22082389, 352, "303528000080000000000020", "c25015c02971f0c0df063728b55d9ea353d212a9349eb1d543a84d5fb8fb750e", false, "c7d473ec1924b3b5dba5d642e6f2dbcbb79277d587f2774f34661098a9cc7d19"),
        Target(58104, "recordComponentSpan", 22082741, 486, "583528000080000000000020", "49cc682a5791668c3f2dff27a95c260929991cda83315dcd8c2315d6178eef46", false, "7220723856759e93095bb75680e750311a8fc8e572013aa94db97ce65231dc20"),
        Target(58112, "recordLateComponentLayout", 22083985, 246, "983628000080000000000020", "b7b06fd1fc69b1d047ab24e310958ec675edd2bf0c1620935e504f797e74782d", false, "ba4c42348ebdeb1d49dcda5a00628726215846116f4abde44d4e901e9db328c9"),
        Target(58116, "flush", 22084596, 236, "383728000080000000000020", "de10bf96b612543e4ac05dfbd6777fcc88f38d93309861c9413afe01aab41b70", false, "04158836deef8a98fcde8989001cee444957d13f67a64294e1f0d58d2fc61eb5"),
        Target(77674, "trackHttpRequest", 26829296, 220, "903033000080000000000020", "65fec2060881a626726a7e47b092e13f2235c3850d7e9036da496570a612f03a", false, "3f4c1cec3016160100438cee8b48f8f1d10294511606a11d98a544c4b61283e3"),
        Target(78177, "_initialize", 26882329, 71, "b87f33000080000000000020", "96d0dcf28dae545e243da61a6ce5fb38edbe067ffa3de22855d8d88d264e6290", false, "bf4373d0475a49a9fc661df1a4796034d3e4c7942c78d2b9d0f43e3cc376a229"),
        Target(78180, "deliverPendingSessions", 26882548, 121, "308033000080000000000020", "dd20f1f9b88c3cc835d4c470e582d22b866283d2f5399a275877ea854254b580", false, "d308c4083d116c81e4d1ba7d1c2bb964b563cdb3c60b67a823022fa573dd9a1c"),
        Target(78182, "attach", 26882689, 120, "808033000080000000000020", "a593ebda552dad30627d546ed09c52a7f2f3fd1372bc162c76caa30bc6d3c601", false, "5e4889821a88c95f0bbb8ded7fe05b062b0739ec9f7ed38d2ccf868be51a6f25"),
        Target(78183, "handleDispatch", 26882809, 192, "a88033000080000000000020", "98f92ba62bb5d16a55d60e2356e8ce5daa863513a022c2369b365b0dd4bb9a08", false, "e11d4bec4a465948c19a6e69d7c908cad457a404c4056258a793ae5fc369b2bc"),
        Target(78184, "handleStateSettled", 26883001, 188, "d08033000080000000000020", "af9f987486bf5b277862625d27f0fb21f2f23ef7e62419ac2ee3c746bedb22ca", false, "f62dd8d120fca2e458d247d5558edc46ac744ab2ca3fe493fe5f76d2b5fa0541"),
        Target(78190, "handleAppStateUpdate", 26884116, 119, "c08133000080000000000020", "a665615c6071fc4c73906fc12139dca311156a6cad98e349999b2fd9ed20d94b", false, "29ee0a4d54cf9de4cd0d5fe7849a04d3a44678d6c8390d1de3f4c67e373473b9"),
        Target(78191, "handleConnectionOpenSupplemental", 26884235, 37, "e88133000080000000000020", "7502c5c00c5022f9abfacf1f89357bd20d463ac8af2e881ab5ea6d0dd7a4f1ee", false, "2fcf886d134204aed0a5610a640d0eae54ba9065826b72a2b1b3b21b7837cab2"),
        Target(78192, "scheduleReport", 26884272, 69, "108233000080000000000020", "0d7ef36cc256cb81e31a754b43dc30dbe5674bcb97fd63642b1ff29039273bef", false, "52e815223f766cb3c58077c8ebcf5483a0e954027c4f095e2a0b7ec2e4ad665f"),
        Target(78193, "sendReport", 26884341, 211, "388233000080000000000020", "92941e1b73f5e215bf133098b23086f0388c059faca4851b86fd5a0bd256bb1f", false, "b7034c8d9973eb6b9e29785bb91168a1bc27659ad155dbb9839f01ad966ef3b0"),
        Target(79825, "handleChannelSelect", 27269585, 337, "f07a34000080000000000020", "67ac4d1b045cea162e9c2e071ef9bdb97fb3babffdc39d9727d0075117e80220", false, "896b55408cbd90a9d3e31ca5a93b8a3c3dcfa808572eb70bf9a351b161b405c1"),
        Target(79954, "flushDelayLogs", 27295943, 162, "109034000080000000000020", "2e375d806188ff2be54e070fe482dac1f084c49357ec650576d49f28ec629235", false, "5ded93b36af7c6d2e802cb2c077c92c181cba8ff76ee75443f3675f4cfa4cc80"),
        Target(79955, "onTimersDelayCallback", 27296105, 245, "389034000080000000000020", "f348028aa29f0a478d40fc32a5827ea87ecd1afb857714923de94a96fa535c07", false, "4981967120fec4f21dfc3b6552bc0c6d8e3acfefa59b5e47b2999bcaa6f92031"),
        Target(79956, "setupLibdiscoreTimersMonitor", 27296350, 39, "609034000080000000000020", "e36cc6bd02fd0bbbbcb2a1bfad46011c81a3fa9f627fcd073fc9e17e3c775566", false, "ce370f603d228fdac25a11ccec0db4d7015e9749ff9c97be9b5560025b2505d2"),
        Target(78173, "trackImageLoadMetric", 26881637, 189, "087f33000080000000000020", "9ba85d92a891cc6bd7a60b1965818b8deee523d2b26e06c2635059a239efffe9", false, "c848de21d5363eb5b051c2f74375c33cde4c8e16d8ed48f7023990b4ad2d7b3f"),
        Target(122510, "handleImageLoadMetricsBatch", 30935175, 33, "ac6c3b000080000000000020", "6b40d4c3ad21aec84a6e9ecd58473011cb4553d7ef9f2e84f38bf5aa0dc713a6", false, "9e22be25b3df135fb66508d3238a5555a6b9939d5cd04f91b534449b56d7b71a"),
    )
    val crash = listOf(
        Target(82185, "send", 27563728, 179, "945b35000080000000000020", "2d43c6416c7c2da65107cdb6439ddc60bf442e77814f43246323b58812b8e6c9", true, "ff1745c500027a07f61ac7d15bdaafbd2e1d805655dba52af5704decec42ec07"),
        Target(26263, "initSentry", 17527711, 73, "a40416000080000000000020", "642cc0d641f5cae88f2d3f84ab0576d6fb8a138fbde506f6b2e49a7e26ddc969", false, "5fb12d9a4317b0c0aecbe76efff8edd6c982090980607de8488c7c68853e62d0"),
        Target(23393, "addSentryBreadcrumb", 17111218, 96, "786f14000080000000000020", "38bccc600ab700ec8efffaad9f31701c208990f66d78d96f3246c2cf1c866a69", false, "c250f184e7fc654f58dcec68dbcd221f35a5d557c3d0095d6e3f83502d17d009"),
        Target(26243, "setUser", 17524352, 104, "740116000080000000000020", "14f08f0863d466c3ddf18de1d9e45d25beba31e43550615778ab77f53966fd40", false, "4ac61ad07ad160404c76c4245cbb6e63b187de0a6260365068b2d92ff240dfbc"),
        Target(26244, "clearUser", 17524456, 78, "9c0116000080000000000020", "12466488c60d661eb3efab972b355bd4830da99d6fe0a6bc3f405b9e054571e5", false, "07c76db58ad03fca3fce50913d823ef536c9cf93c699d1e66d554d15cd629afb"),
        Target(26245, "setTags", 17524534, 48, "c40116000080000000000020", "71935f337670f2a7550ef4b35862b05d61a413da5bb9ef6cc226045a9556a61a", false, "a548fcdfca2edf4784bf0721265f2919512111edea3ea2cb7571c0a7b36848a4"),
        Target(26246, "setExtra", 17524582, 48, "ec0116000080000000000020", "e3a0e191225d43ac54b3adffdcafb83bd2513deadf80adf37a28f9f7ca3bbe4d", false, "d01f092320956c570bd99f1894a8f9638135f6b0b2eab53fae31557395da1448"),
        Target(26247, "captureException", 17524630, 87, "140216000080000000000020", "982fdc078301bcbd461abcf6b4fd623b5ce96937b80d7b86f38ad5ef76e629ba", false, "884399ac63724cb7d4495bdaf9f0b83a3ffcde8dafbd947c8fee508f30f3e342"),
        Target(26248, "captureCrash", 17524717, 161, "3c0216000080000000000020", "cb425c27c1ea938b6764869f42a64558f97c7d4d8cbe672765d9f5a5af521036", false, "5194b2e08ff0bfe36ca36610982be27e807ba5d0a9dbe8fe4a01652a75848e62"),
        Target(26249, "captureMessage", 17524878, 90, "640216000080000000000020", "3c8434808f45ac9130b9f3b682f0cb8b4c08924627f6ca5bdb688e215d951415", false, "0b01f6dd9bd1c8cb325a1fef63e984490a06a152973c5991235df086f2c6b1fc"),
        Target(26250, "addFeatureFlag", 17524968, 106, "8c0216000080000000000020", "49d8e0e9886391766e60ecf201b9138a2023526267b7841baa051ed32cf06ac5", false, "56c24b02dd214391a674004ccbf4a7d3570975921a396d60ee0af1c937692688"),
        Target(26251, "addBreadcrumb", 17525074, 54, "b40216000080000000000020", "ed2903c8ba6fc87be223c2f7fdbff400fed564a4c4da4b5f1bf5a26ff8ec2d26", false, "e69f919665e3ff45d618234c448a0b213a7877f9ce60cda7e78c3b36f4b0fe75"),
        Target(26257, "getLastCrashReport", 17525375, 35, "b40316000080000000000020", "6a70d647a2e8a59a872133c3ce915f58a3e11f6805b2f70bd68e99f424fb4a3d", true, "91a73b1dc8e753af3d0174abd57fe7bfcbcb23e59eb1c3a557a6890838601f33"),
        Target(26262, "trackCrash", 17526440, 1271, "7c0416000080000000000020", "fe4a5c44434f29f1cabc161e8edfd9a5780bfbcb65f87d332f83976520613b72", false, "a24575539725b216a7af12420022c809091e2b941cedfeb8471df5186d4ab159"),
        Target(79957, "init", 27296389, 23, "889034000080000000000020", "6b4b3ea06c881e4e7d15165fc2074425e56563da2ad1270c39bb3833ee580cd7", false, "b19f95828dbe3f5a0fe584812fec9dd7796a5c6c2efbace17a20f53f35eaabe9"),
    )

    fun rewrite(bytes: ByteArray, targets: List<Target>): ByteArray {
        checkSpec(bytes.size >= 148) { "Truncated Hermes asset" }
        val header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        checkSpec(header.getInt(8) == 98 && header.getInt(32) == bytes.size) { "Invalid HBC98 file header" }
        val inputFooter = MessageDigest.getInstance("SHA-1").apply { update(bytes, 0, bytes.size - 20) }.digest()
        checkSpec(inputFooter.contentEquals(bytes.copyOfRange(bytes.size - 20, bytes.size))) { "Invalid HBC footer" }
        // Validate all targets before changing anything; allow previously selected *other* privacy groups.
        for (target in targets) {
            checkSpec(
                bytes.copyOfRange(128 + target.id * 12, 140 + target.id * 12)
                    .contentEquals(hex(target.header)),
            ) { "HBC header changed: ${target.name} #${target.id}" }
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
            fun read(offset: Long, size: Int) = ByteArray(size).also {
                raf.seek(offset)
                raf.readFully(it)
            }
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
