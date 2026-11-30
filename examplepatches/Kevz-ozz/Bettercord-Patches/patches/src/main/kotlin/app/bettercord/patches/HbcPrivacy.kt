package app.bettercord.patches

import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Exact, inspected HBC98 functions. No eval, runtime hook, remote loader or settings dependency. */
internal object HbcPrivacy {
    const val ORIGINAL_SHA256 = "09dcdd872df4fb7aa84b2a5ecc62946735de7a63447b848d549bd99d6f4505ee"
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
    fun verifyOriginal(bytes: ByteArray) {
        require(digest(bytes) == ORIGINAL_SHA256) {
            "Unsupported Discord JavaScript bundle; use the original 352.17 - Stable APKM"
        }
    }
    /** Same check, streamed: never holds the 55 MB bundle in memory on the patching device. */
    fun verifyOriginal(file: File) {
        require(streamDigest(file, "SHA-256", file.length()) == ORIGINAL_SHA256) {
            "Unsupported Discord JavaScript bundle; use the original 352.17 - Stable APKM"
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
    /** String table IDs of "Promise", "resolve" and "" in the pinned 352.17 bundle. */
    const val PROMISE_ID = 30; const val RESOLVE_ID = 34944; const val EMPTY_STRING_ID = 255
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
        Target(37559, "increment", 30813851, 96, "c8fa300000c0000000000020", "63be132e060293851feb5f4eb4b30f19a2c8dfd7714240976a3afca1e5a5cbc0", false, "f593951ba37cc21f255b20d9305d36bee047ae009db5b1535df9b8085fc8f1fd"),
        Target(37560, "distribution", 30813947, 114, "f4fa300000c0000000000020", "86673aae95ac33112128147ea0a997f2ef081a0758b467bdc17c1218d408bf54", false, "061086fe3b045cc8ea3b9b339eb9cd3125d11b4d0f62ac36b4860c3d9351649d"),
        Target(37561, "_flush", 30814061, 183, "20fb300000c0000000000020", "466bcc73cb116621c8acf29301d07e5a62d6432890be98dd468eb7a2f3fc2dd3", false, "15d4f5f01ef99796a5d8c7741959def0714259542d30cd65f7a4689a57e820f9"),
        Target(24981, "track", 29333558, 288, "4c92280000c0000000000020", "bb76c52a4343e5d1672c106da9b762142bf55e40ec04fe9aa37759887b07367c", true, "e07e8f56dc9527693c2b990d16dce690d4f368fcaff67d8a409e5e0b275688b4"),
        Target(88411, "track", 44433435, 544, "8822530000c0000000000020", "8e949ad47bfbba79e7c07860e4e996c9466fd9a01bb6d9d616dd8be255869e0e", true, "d1377b04d77d7938921969ad38a5d74aa7281811bf393989e0b1a345d6e329ee"),
        Target(88415, "drainEventsQueue", 44434131, 249, "3423530000c0000000000020", "47f3876795e091936ad089052c1a6b8ee2c587437e49f552d32cefb2322af07e", true, "67cb26322a53c087ce908e4f0dc1584aaafdbb5e62162b3d302e04467109e385"),
        Target(88416, "submitEventsImmediately", 44434380, 251, "6023530000c0000000000020", "b8933e811b1893e4198b812b9c0e9e19aaee7c12e1391169587247eafa82ef2b", true, "dd5fc3826dcd6a2d9cd9830062f5af8ea1fe8f16947658cbd71dd30aed400932"),
        Target(88417, "flushQueuedEvents", 44434631, 267, "8c23530000c0000000000020", "0e3d447701c8c79bde04844528c6307150a66f9303ef4a5309a215542d4d552e", true, "77fbe1fecc6b2d8670217c1bb4fdd20d6d4c1ed5efe49312a5369fe4d90a1c8b"),
        Target(88418, "sendTelemetryEvent", 44434898, 347, "b823530000c0000000000020", "8023eba5c3f593974b5f578b507b2efe12f4284d9e7baa6d5e781d50d4ae9029", true, "3218d40b35e900940dab37222fdfe4f1a82344dacd6080300263733d0c97b809"),
        Target(88414, "scheduleDrain", 44433979, 152, "0823530000c0000000000020", "cc45a492095fdc38f496e6fa09c6c2aa2d57cc5a91c9428c21533b85e3dc54fe", false, "4eb08569955f52914419442c6640393de7c341393df91325f4305a17ec53dea3"),
        Target(24984, "startRecordingAnalyticsEvents", 29333882, 13, "cc92280000c0000000000020", "645fedb3791434b0327d0906ba36e9092b6011627c08db439b28a0b7415f2037", false, "eec7b8357ff4930ba3d553fcdd526363aff57be5f456b8df50199d0fa567242b"),
        Target(24916, "addBreadcrumb", 29331795, 84, "6487280000c0000000000020", "7832f3fe331a1dee9143f98ee9947bde66d00a93de49c7dd67c1387f553f6a3a", false, "3e84f657df7a358103864f178e723c1d0561eb15b6eabfe68833e209b52469fc"),
        Target(24917, "expandEventProperties", 29331879, 712, "9087280000c0000000000020", "53f6034cebb00c98bc4795b73a4bf771fcbe9c52520f46b64b24d2fd10d382b3", false, "0711d7358a618daeae0dcda9e39efffd05a50ae2317f549e8e964d03577cd75d"),
        Target(24918, "debugLogEvent", 29332591, 79, "bc87280000c0000000000020", "7720e1c706e5fe29cc4df178e61f3d8df9842d6c88a02e734e0f83a56207e331", false, "ce67ea2ef6e54267dc31f0640db8579ce8abe23e13f3b7ad9b1fc270156c5b66"),
        Target(24989, "trackNetworkAction", 29333989, 135, "9c93280000c0000000000020", "6a95ac32477febfd4d30e7de4fc2cf2d6df1f53133e4afa33d82377be290b05b", false, "770d26c386d3348542f079c22e604a6d3fc66f60a63ca5f670aae919e336da1f"),
        Target(24992, "setCurrentImpression", 29334158, 52, "f493280000c0000000000020", "310df3ea385827628bd6c682d3f24059c63e5e6cb48bdd014f04432c01702b38", false, "2cab423dc373f56f4ffc676ddc5ed836aed80a52f6db193507f16bf0b769dd0d"),
        Target(24993, "cleanupImpression", 29334210, 52, "2094280000c0000000000020", "fd6a3ebf8be538d2c5e4258439d131441e897be2fd3ce450f6adb8167d01801e", false, "33c7f17a51b8acaf142952d91fbedb7a091a31516de6bbae82b84837fcc151d4"),
        Target(24994, "setDebugTrackedData", 29334262, 59, "4c94280000c0000000000020", "1eff83e4c7d45e90cca6f19567b48600ee8a6670db8bdb43d70a50f8d54c48ff", false, "3b9c0260c4c993ea8879e91965a5cc2ba73aed95b7828de5da829b25f6a5e14f"),
        Target(24995, "getLocation", 29334321, 51, "7894280000c0000000000020", "c1693069c6d82577d157e6dc4fb94606cab937e8be13ab7e5425fb75ac815a06", false, "5e25d89be9ec2dade3b02dcc7f6e42561a9da57713e91ea31dad81199c2d10fb"),
        Target(43121, "_trackHeartbeat", 31676616, 61, "60bc340000c0000000000020", "12a5aa56a1bb8349c4c48bcafacdc17423b5a8230061667da610b271746bc603", false, "e5c7ce5d5321d28d199c5f4329698bf7f71e4c082b27009c635ef0a464e4064c"),
        Target(43141, "isClickstreamEnabled", 31678838, 115, "c8bf340000c0000000000020", "c37207cc7920107a2ec7157636cc4dfe586955f7896393f5c42e7b33106e570a", false, "8db1cebfd4b2e1e113b43efdd6981483cd6b02896370e0528901240d1525cf53"),
        Target(43144, "clickstreamExperimentEnabled", 31679349, 35, "5cc0340000c0000000000020", "644f49c7cb5ecd9a5742967c96a7f51835a0e5e303044c00d87f7dd214cc77dd", false, "50df06176ccee54568d488236dfa3fd15b0674d986b1d76c8ee2a8db791f313f"),
        Target(50693, "trackImpression", 33115790, 398, "3cce390000c0000000000020", "a0a2311f4dd5a47f1d69e785ab03a37e0ef1a79674b3f4fff914d03485a31cba", false, "39014189245866ca288040d5113eead5413b025c772bbe6d97117b6dfe85a128"),
        Target(50694, "useTrackImpression", 33116188, 382, "68ce390000c0000000000020", "9c8eb0fd06063c68334db49fc9762baa270b495197565d21853eee7b9e57820f", false, "a544bb797bcf6e957e017552ea7eea92f232a9f7e2b1f44f5d4a287ef7bf942c"),
        Target(50695, "useTrackImpression", 33116570, 131, "94ce390000c0000000000020", "4520ddd0250d6b38efac594ff91a08827e654bd4995d16f7899da891b659e8ec", false, "48a0feb8c22f8a9c3664d3237953a4b0aabe2bcdb392851389a08210aaf01758"),
        Target(64411, "trackSearchOpened", 36928906, 206, "4c13430000c0000000000020", "3de1a2f9433f1930b1b4e325a937fe85aa26be6c35c0e24757e56e293601ac09", false, "6aafd89d65c2750c64268a6f3c21c9cead49e00b26c8f6388d7dd571486d1f16"),
        Target(64412, "trackSearchStarted", 36929112, 324, "7813430000c0000000000020", "a2651ac0a259371ac0e4dfa7644d3750fa7815a309f7c9a6a7a12cf412a08377", false, "38f0e56aa2bdb979e9a9f9c13fb08b5b7aa5806a3c1d74c673a32a2ab178d86c"),
        Target(64413, "trackSearchResultClicked", 36929436, 432, "a413430000c0000000000020", "b7fa8fa4e5180a58c1e039c6ce6bc887917a71f466a90a562efbacfc6ab0d170", false, "db7b9617f535c15c735d08d479d6df2ab32708ac6c950b664d802b2e86a64c1a"),
        Target(64414, "trackSearchResultReturned", 36929868, 415, "d013430000c0000000000020", "586fc5d500fdfaf4cb1bb2ec6679e00de1409d29e26a0840a47f78afe030aaa9", false, "eb5df4b96d1ec4df8b0475f9407f6caf63ab50e995a621b501cf91f1c642c736"),
        Target(64415, "trackSearchEmptyResult", 36930283, 302, "fc13430000c0000000000020", "b17d3252dd9cad15da250b56440fe112ae701008c5d845ce62160395e0abacaa", false, "665d6ad0933b7442cee31aaeb100251161f193896812b76d9a39b8dae23f7469"),
        Target(64416, "trackSearchEmptyMessageResult", 36930585, 302, "2814430000c0000000000020", "652d89ae57cf61398aa56c0e3c50775343006a6db831fe94653f3bcad62bd1b2", false, "7eeba5ed28b3d5e3e21fd5e036bed1406bdf9ecc6a18fb07f2af903f458b1ce2"),
        Target(64417, "trackSearchClosed", 36930887, 73, "5414430000c0000000000020", "bd8cbc64c48560778af44c5334df60b8666c3e31bc55f2a2eb0552e0a6e106ba", false, "0182aa294596c3f549a530c37d2bdac5edd0ffe8ac90bcc451c348f05a569089"),
        Target(64418, "trackSearchIndexing", 36930960, 181, "8014430000c0000000000020", "66032881c700f95c877b39a6f1837b16ddc3a3f17b99bb4525736080c5fd105a", false, "6966322d8d94de4aa2732813dafcbfe3e8133e0d6ffe82ee76c6b6ee268fb181"),
        Target(64419, "trackSearchHistoryClicked", 36931141, 194, "ac14430000c0000000000020", "abdbce1da593de944be46f077ad556a08f56cb4a9f9b611c4817b8ad15eed114", false, "036c37453378b609bef98d761a7c2f9644e3ac3e321501efb16909d32fd611fa"),
        Target(64420, "trackSuggestedSearchClicked", 36931335, 176, "d814430000c0000000000020", "d7a282194c16a935f10d111dc14de61effa1a994ca3a5b4e90573a200e82a9c5", false, "3c570c18b1f793556f594a4d16023f729a290f26a658b7a402fd2b352838af24"),
        Target(64421, "trackSearchFilterAdd", 36931511, 298, "0415430000c0000000000020", "8260c9f9cda87b5d7798091e9534b325748c994b5215a1d47d6d091ca6e12a09", false, "697f00d02714dc615339c150425645f9d89a5a283a3ee590a734b41331aeab87"),
        Target(64422, "trackSearchFilterRemove", 36931809, 299, "3015430000c0000000000020", "b8b52c3722eace9c3b2eff21ee639ff8983d7d8e2b3d45ea9db5a41c036ed5b6", false, "3c8d01f99fa26c31eed55a06f041f7ea1c8b67a5629a946423f2de9e211c5c30"),
        Target(64423, "trackSearchTabSelected", 36932108, 161, "5c15430000c0000000000020", "5586d951b63d141c9544c780cd6b09b8ea296eec681b60eee0f2d9f52bef54a5", false, "e53d5832a248ed7d2e51cd12e6f70d23fb5bd3e3a8d2ecfade2c02f816d7eb24"),
        Target(69330, "logReadyPayloadReceived", 38826725, 509, "e863460000c0000000000020", "ad96e727cd123a8fea0c761c2be27be2148855e1439f8ec5dd251432c53cf0b8", false, "149fd192fa56a70c5da017e7a4e78b6e724b1f53c057c45dbe46ad3741c8c599"),
        Target(69332, "getReadyPayloadByteSizeAnalytics", 38827335, 892, "5064460000c0000000000020", "1068e5203e908445888f289490caa94c55658c58c7dab7c66787802482ed5299", false, "edaa7371b0dc9164f747e79ebd1c291a6eae978a694efec7d3acde30ec3e8c11"),
        Target(69333, "logGatewayConnected", 38828227, 150, "7c64460000c0000000000020", "c13928f507538e717475f7d81632a18ee70a7976a31e796aaf33f8dbe0bfa733", false, "4462b8667ee856c75379dd6c15aaa6e10225ab162be032a4625d958809db5c30"),
        Target(69335, "logResumeAnalytics", 38828444, 323, "d464460000c0000000000020", "693e9e6864d7c8a2cdbf29f3fa7baf34931434d828e3543e321a8a18ef322603", false, "786fbf5af0ac308ecf99e974625627c407f36cd77a69ddd2a8fb1d66191cbe4a"),
        Target(80149, "componentDidMount", 42362961, 405, "64ac4d0000c0000000000020", "005a0c47afb80b427bf63fe906d3112175df6727dfcb20dec0140b74b41b59f9", false, "2003a74c67a83dc9749867b3df1b474d731d6daccbd1168c0fd15085182cfc27"),
        Target(80150, "componentDidUpdate", 42363366, 1503, "90ac4d0000c0000000000020", "7dd489c8e1c354b71357867049e4429602d6596b854a433088fc8c4f48491912", false, "e2aec3fc557aaf5a73b931ba102bad2b6cafd8610620e7d8b8d625064bf2aec4"),
        Target(80152, "_trackWithMetadata", 42364919, 163, "e8ac4d0000c0000000000020", "3c0b29717fe17b53dc5af2d208b418d3246866a3a00b89835a6b7794f011043c", false, "c72d6c3449d0c35f97a180ca1b17ff70433d404e865c3550d4c41b4e56d6337e"),
        Target(82069, "_initialize", 43214958, 103, "10f74e0000c0000000000020", "297cdb88807d4fb708b8385f1f8249bf8468f9c6e01a5fbd499de873d603d78a", false, "21d3af81f74aaf19a975df54a620f6a32ae944830bff2edc1c4eafb2fd853567"),
        Target(82071, "_trackStartSpeaking", 43215116, 238, "68f74e0000c0000000000020", "1bc185b2953ec4739cac0ec0efa994a93c7302cc7d50fde06c79503cf17acac5", false, "fd1118bc5053d50fca72a664c3a327e45b2086b2b8878c4d08458a4553f84330"),
        Target(82072, "_trackStartListening", 43215354, 237, "94f74e0000c0000000000020", "be8bf4739c55f603265f391836c60284d140c1a3117b59d9f1fa63b9e39db4ba", false, "763ded14d733dd54658ec578aa8e75d231dd84d71775fb062e79c76d26b44614"),
    )
    val telemetry = listOf(
        Target(21365, "shouldCollectMetrics", 28839704, 86, "6c15260000c0000000000020", "9cd8c53c1f20485a289deae6bc3c4f6974e0bdee404d8e33414b3807bf593f54", false, "4a147f0311116b5ffcb2f8dedeb8a8b794908bf75be7a357befe8c5f52448b39"),
        Target(84266, "installWebsocketTelemetryHook", 43939176, 183, "2072500000c0000000000020", "b9f5947286ca2ac019a657394f9b98d0b0ec8fbdfd5226d0b9558135c7f65c00", false, "982d0fb312de530979d15416652f0a226a9b8b392fb6e824c428765a872b1fbe"),
        Target(26961, "append", 29665580, 88, "60e6290000c0000000000020", "35907b1f9faceb51c872a4ff79be96280798a23a3c12a7d36d36268844f6c5bb", false, "f739f27baf6f12e6ac2b24e41fbf3a17449f5612041ad33383194064d5844e89"),
        Target(26964, "append", 29665730, 52, "e4e6290000c0000000000020", "2258b7f9b817db8cfa53a5de760d1d0edb8b3f92f51d4a7e29b97218be72b32f", false, "ed61e0d4193c8b2947e1a20d0c5b7984e4201e568b3bcc8e22d22746ac4507e8"),
        Target(19668, "isTracing", 28592593, 79, "70ef240000c0000000000020", "c4037212abc35713e1e7f59b38cd1d31450b7d8bebe32dc111b82bd8757c862b", false, "0c7184db00f5043ef3802a756de963f2e242a8dd6bb588ee2705ddb2a2f74ea5"),
        Target(24862, "_initialize", 29326250, 183, "dc7d280000c0000000000020", "17de4a907aa9af566908b8d2bca996a916cd0bdbadf1dfa051342ccb46870205", false, "6f7ec3a77837b0c61d75c79d06fb0e8913d9a626792ed652444bdcd7bb62e595"),
        Target(26939, "shouldRun", 29664501, 34, "ace2290000c0000000000020", "8097f8275516e7ceab4deb109fd2e2e4b2d71ebdc05037a10dc80cadfe58e3b1", false, "f576446d57f3eaa8ca44d3e54630eaf8a2eb9b975d7f1a03a0d8a3eb80205a55"),
        Target(26944, "isZoomedExperimentEnabled", 29664618, 35, "7ce3290000c0000000000020", "4f007b6b43bae3063bda9777a1c1b548ede07f3d14763fcd1111e639ff765f4f", false, "a958c3803e76f59f6aed9f07de2aaa550396220b00b9c90ea6c9250573f78413"),
        Target(26950, "start", 29664879, 102, "7ce4290000c0000000000020", "d7b18014ddeebd23c3b78108a9d3160e8ad6591ecc961ca78771e7d54c9bc0ad", false, "5cb48c695edfcf3dbfbaebb7f5bed421701ff0a18dd119147972fe1d952a838a"),
        Target(26956, "_kick", 29665276, 119, "84e5290000c0000000000020", "b0fc035ed0cc357c710caffaef420d9f15f40730868e04c646d6acedf18f8007", true, "8d979beffb7d0b59c363f1bd6e1f4f37da95bc2e1f4b536e9827d3c6640f56b0"),
        Target(43160, "_trackAppUIViewed", 31681257, 61, "10c3340000c0000000000020", "11ca3b09798cbb9e9baebc22ca10729aa7d7a21f91354c65cc6ce772afd7d033", false, "cc9537620421db2abd01d86937320af5721a51cca08ac09aa2a253c5f1cc2f48"),
        Target(43164, "trackAppOpened", 31681501, 185, "ccc3340000c0000000000020", "a527b9aa4fae47cd16532610ce57fd3048949ed7a4bf22bb7b1a28064cd71019", false, "cd7d64b6f06a157c43bbf1f3ad731345fe5884ca79fc4084c6818395c9b24883"),
        Target(43165, "trackAppUIViewed", 31681686, 106, "f8c3340000c0000000000020", "eb3097b3677b09e20f9341ce886001c20708d3e2235ac245dad67f32b7795842", false, "f66604fae40618c7a275f104139ad4b079cf07eeff3a03c83cb0a2577e769cb4"),
        Target(43167, "trackAppLaunchCompleted", 31681792, 120, "4cc4340000c0000000000020", "1064fb4da6b28b6f7a06dbe3d10e1624f56c38c26fd8f6996643b80587ec322d", false, "5d050851757f1040f5809c70428002f9d95c1c07e267640c9cd159c593e20936"),
        Target(43309, "timeRequire", 31693532, 274, "b0dd340000c0000000000020", "6591cee1aeecbb866843364451033f0b2b133973b877fad15cdf268856e2c262", false, "7e03f61c11a1c724318feca0e2a57c81746f433ef25703592887ff5fdc26e893"),
        Target(44557, "ttiRecorded", 31830714, 51, "ccb6350000c0000000000020", "82621e9947c9d549340884da5b193c7610e0088970c28a4d6d3509d49a52c1ed", false, "d3464151661a05c3787f76cf95910b91c454dc7be22307c804670233e0f684e6"),
        Target(44561, "trackAndroidArtProfileSnapshot", 31830941, 44, "7cb7350000c0000000000020", "592b61391616cb6a4d74248720ac963fa7d170a6bf9861cd6b4d6a4a8ae1f6e8", false, "4b3240f26e2d404a9e986788e4aaa5dc19d8911a463832f1ab0824f8b93e33ed"),
        Target(72371, "_initialize", 39481530, 30, "b471480000c0000000000020", "6ee8b279b5b230fcaf7ed70cb834ef347a78bedf86767b76870d16897b11e069", false, "7d48932fca3f8908c45c89c5a4a167d27baf87b88947060c21066ddef10ca63c"),
        Target(77580, "isJankScreenReportingEnabled", 41201195, 140, "98f14b0000c0000000000020", "9fdeb7ecf74c6d0706f2244ebe4447359fbd6ba97601d2df6c7a18bbdaac6ecf", false, "1edfa8cde668fd4984171346edca32cd43c181a4b059b00bd8847e735f833f5f"),
        Target(79388, "isNavigationTTIEnabled", 41979051, 76, "20294d0000c0000000000020", "d0cdb537ed6da91a4847c1713dab497a64e85586796f5da4682df9620b62365f", false, "df2cbf47f3a35fdb164d0861c4bd1fa540804250fc36625aaa2efaffe66f66bd"),
        Target(62856, "beginNavigation", 36423434, 352, "e007420000c0000000000020", "e8532f445838af675dbd6df22b35b19da6623fefd981e73a3c908bff0b231199", false, "79ee35387210d0cf857ba40ac611b14aeb7e364a7a07f72e483593c9061ba8ee"),
        Target(62857, "recordComponentSpan", 36423786, 486, "0c08420000c0000000000020", "dc881bfa000c6e61358f16d4678e70a271355fae3dfc4bb713819e746f63aa66", false, "ff79c7a14c67b7ec1fbcb88d1a39896a50d4bef795400251f502da8d10f9e0f0"),
        Target(62865, "recordLateComponentLayout", 36425030, 246, "6c09420000c0000000000020", "3ac7b18761ac57a05c545fb47534efd0580ad7af7f0cb43d4c7c6c3c657db088", false, "91ce8cd72be3866a19b9ace26523e49400e186b3cd495b22e21ee02fb5dcc775"),
        Target(62869, "flush", 36425642, 236, "1c0a420000c0000000000020", "d3af9b22ad4883a5fe34be508ffc1e1d8675fe3b000ec814060d9ddfdcd00ba5", false, "0e735f52ccc96008980bb28462e3df7316dde3eadb5e5a440454ce4419989f03"),
        Target(81866, "trackHttpRequest", 43189131, 220, "24d44e0000c0000000000020", "b74ca51803b2414d8c9ec0910a0d56c284d4cd39dcbd28ad1edd8136985e09fb", false, "6625a64abdf75080f51a53bdf9a8a4a81e22594a683284bfd998f11198b181d7"),
        Target(82370, "_initialize", 43278450, 71, "282b4f0000c0000000000020", "6c5a443aa0c65da2bed2b4f7fed8c48033b93492fee6972a666dad7829e572bf", false, "54f93c75776b2a3e9bf07fc8db6915b4255c602c3c98aa7d2816bb4260774889"),
        Target(82373, "deliverPendingSessions", 43278669, 122, "ac2b4f0000c0000000000020", "fc12be1eb3a8f286b285127513b4864a161730f94fb4c7a864e7c8ba5d8af4e6", false, "98dacd0cc1ea0f8eedf5d975bbe4a2855db38e79c17b90cab6767f3fdd6e66f3"),
        Target(82375, "attach", 43278811, 120, "042c4f0000c0000000000020", "a011cd9db6f9e369269cdb2e16f6f9f4dd6e3dca790320e599ee8f572c536bcd", false, "7cb234d73e5a0b99e61c4fb7c2262a45e1c35c732a2e29fa002a3cb1e650246f"),
        Target(82376, "handleDispatch", 43278931, 192, "302c4f0000c0000000000020", "0892ad29bb6ecd7331a223ec33345c9472815200c0935b2ddd4ee256b94c0b84", false, "8d63fe06909e2c5350c4403f7b1b3bc2bc41265dfa7eed5a404e88e20d0e3ee5"),
        Target(82377, "handleStateSettled", 43279123, 188, "5c2c4f0000c0000000000020", "b2f7b6f13e085a9cb914ba164d364c015663c443b58811443456c47a9543ca14", false, "c477957e195b9a437ba2fea24d223a8702ff645ef84e29e4bf92468829696d28"),
        Target(82384, "handleAppStateUpdate", 43280375, 119, "902d4f0000c0000000000020", "77aecd143ed9032585ac781c84b83cc0a0023067fe6dff00777988b0020ac977", false, "0069009bf432ad0ae31720c82f9c37676fc5a386cb1314822a13bf7beb82a1d7"),
        Target(82385, "handleConnectionOpenSupplemental", 43280494, 37, "bc2d4f0000c0000000000020", "5fd8f61f522ec5eb18a9b4d5c65b9609b78194fbf9f206bf96eb4724b1f10c9b", false, "47408cee4bd981398704ee736dea1904260fef9e661416e8ac07071827883a78"),
        Target(82386, "scheduleReport", 43280531, 69, "e82d4f0000c0000000000020", "a7f119ec3a2dae7db681657c83342d9ab8bd47d041afd493543d0b8f91054170", false, "d4e257bbd9bba38c2860c54f51155c20d8b9d25fc34045e06df21185e4cfc3b4"),
        Target(82387, "sendReport", 43280600, 211, "142e4f0000c0000000000020", "b5b3c638b79df5c7e1deb770d734457256097b7a7514e5e273939dee51fbe99f", false, "26ba601137511efd8ae16f88c3a290cdcfa1851a4a201b6497177aec2dd711a7"),
        Target(84145, "handleChannelSelect", 43901352, 337, "845c500000c0000000000020", "c14b113a92dd3f54354cdfb69c47c57e8077d54be82c01c0c5afe5c25784a8db", false, "bb90a2342446c99e31c2086ffe553179800670a136c8f564028c12fef19d214c"),
        Target(84306, "flushDelayLogs", 43945617, 164, "3c79500000c0000000000020", "1ce440abd0cde1cbb07b225514a5b324430b4e0fad202e28b0810e3cbb895a37", false, "9c51ea12c807a02562f9a3510656e0a47206921f402e0a7babf7fc05054e2706"),
        Target(84307, "onTimersDelayCallback", 43945781, 247, "6879500000c0000000000020", "da59e9c11a9d9b7b4d8f356d04605b7bd9eaa9d4b345e60d0fccf480efdd0a1a", false, "208ea82d349547ec362a292f6474a859ab6655f10d372f402213962094ef59cb"),
        Target(84308, "setupLibdiscoreTimersMonitor", 43946028, 39, "9479500000c0000000000020", "8d4af27c19756836c1ad223fdeeaea3a3db3a3bf4659c0c20675c6cd7f84963d", false, "347b51fe3220be86eee804bac8a5e7e49f93954353e6fd8ef4fa687062f87bea"),
    )
    val crash = listOf(
        Target(86542, "send", 44214429, 180, "18ee510000c0000000000020", "e42960e99788a304f7e1e1087e5f82ccd9d780f1084818850784749099235476", true, "d96ecc9c18be0e063f7633975370dab48330e01b1bc28785fa48e11497829662"),
        Target(115545, "send", 46426383, 181, "84e1640000c0000000000020", "4df75d6144892e7ccf0a7a3e8a95ba5ec75352765c122d7844ef0f46923fe3d1", true, "a0b58b62be99662c1fadc89a3bcfcb7935e7a8ac5bc5be741a41e0bf76d0855b"),
        Target(24859, "initSentry", 29325985, 43, "587d280000c0000000000020", "613c83b41c12af1362658d5ef400e24551cc5cf82f67d50838b6746e0acc36fe", false, "9792131ce6c6c54edb54cf27561ddee6223f88195bc33392d940c034c1d8bb62"),
        Target(21828, "addSentryBreadcrumb", 28877772, 97, "f46c260000c0000000000020", "ff4367afb7d7223eb24810ae0dfd6dff7977a76d844218642a2e6a81d4cb7918", false, "059ae1ae47c4c13976cc823fbd1c74d0581ba9cbaa929295ce10b8946b3ae60d"),
        Target(24840, "setUser", 29322654, 104, "047a280000c0000000000020", "67c00a47b4d97cd46a233f0026e46a73d4ef7dce3c646449612d2b6a45d2f317", false, "2347103100c9d6f7064d67b1f0f672aeddd4b8d4287d559ad0e5f1b1b8a05d08"),
        Target(24841, "clearUser", 29322758, 78, "307a280000c0000000000020", "ff58e93ef03746e07b7ef80fe12ffd8f3dd1f2f26d7fc46ad586737c43085404", false, "a6c78759345a1c0cd2b7736f1bce05911eeed8a6644232a03564479e93f5419e"),
        Target(24842, "setTags", 29322836, 48, "5c7a280000c0000000000020", "dd13073482bbf2c2b055b1687ce6cdb3608a58216a7220c913db580b3bcd2b3c", false, "96660ee5fbd0b1f9d96bb4ea5b72e298474483368bad20392b5dfef18c9b5e9d"),
        Target(24843, "setExtra", 29322884, 48, "887a280000c0000000000020", "e65d93642ec7cf28d2d07f673913c8027eae50b1a3340b80eaa027e04f4a8703", false, "27143cfafad284de039b078616f9c7754d15efa2128f6a32c38199dee5572b5b"),
        Target(24844, "captureException", 29322932, 87, "b47a280000c0000000000020", "12dce95156dfd50f2fb757bce66e7ebf772a04c2550a6c4de2aac0f9d2b1a0b7", false, "76f8586ab89534ea34547bf088e0e66633183781872e7be3b1be40382b1f97da"),
        Target(24845, "captureCrash", 29323019, 162, "e07a280000c0000000000020", "5992733bed6dcc7fbcf789805468bb89a1b8f1d1d0b44075d498c6dfd770fb49", false, "a4a9aadbcd4f85d6306a6898b00a5334dbefdd2c15855d49414c16e4d3b96ed6"),
        Target(24846, "captureMessage", 29323181, 90, "0c7b280000c0000000000020", "3747308d6634cbf2da99cc547ad08881a77ec695849b19a808e5eed3bba938d5", false, "00c449e75ce813f259a4b3e2cc17c2b9fe490d1bb386a5c4f62fc0efde50be7f"),
        Target(24847, "addFeatureFlag", 29323271, 106, "387b280000c0000000000020", "21632556cc95feca487987e17af10383e7109ae2305bb8ac62fd381929646ce6", false, "d77f1d8f401ade82bc689896289e15a275e13bc47f896c65326c1f38f2731aff"),
        Target(24848, "addBreadcrumb", 29323377, 54, "647b280000c0000000000020", "c38b7def0013f337c753d56aaf47a879e1aeda72b59a36356f23ead669faadc2", false, "5341779dbd091d8edb06223fb45f71468b636233091a80ea5492fe115ffe4642"),
        Target(24853, "getLastCrashReport", 29323646, 35, "507c280000c0000000000020", "089f64130a0094a2fa132a92d92f5729231ae48105f604af4dbdd16ded310f1e", true, "5687201bf2e65ad68b243aea245c6016c0a15bffbd6ee0e9ba4cfdd16cb10e38"),
        Target(24858, "trackCrash", 29324714, 1271, "2c7d280000c0000000000020", "42729615f3cf256c695fcedca7b076f0855dc12355ccab89001172c8dab31889", false, "9d76b5c86cbb5eaf18fd964ccb2500c9fec14293223bf2ac1cf0179c84b19324"),
        Target(84309, "init", 43946067, 23, "c079500000c0000000000020", "df107117dfd97b542f4c34fec1af6e0a8230e5eea4e765b78adf562c2f978c21", false, "96c99c86e834e4ced219f6abc5ca78441e8789de349d98a10af43f6065f0e770"),
    )

    fun rewrite(bytes: ByteArray, targets: List<Target>): ByteArray {
        require(bytes.size >= 148) { "Truncated Hermes asset" }
        val header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        require(header.getInt(8) == 98 && header.getInt(32) == bytes.size) { "Invalid HBC98 file header" }
        val inputFooter = MessageDigest.getInstance("SHA-1").apply { update(bytes, 0, bytes.size - 20) }.digest()
        require(inputFooter.contentEquals(bytes.copyOfRange(bytes.size - 20, bytes.size))) { "Invalid HBC footer" }
        // Validate all targets before changing anything; allow previously selected *other* privacy groups.
        for (target in targets) {
            require(bytes.copyOfRange(128 + target.id * 12, 140 + target.id * 12)
                .contentEquals(hex(target.header))) { "HBC header changed: ${target.name} #${target.id}" }
            val small = 128 + target.id * 12
            val expanded = (((header.getInt(small + 4) ushr 14) and 255) shl 24) or (header.getInt(small) and 0x1ffffff)
            require(digest(bytes.copyOfRange(expanded, expanded + 40)) == target.expandedHeaderHash) {
                "HBC expanded header changed: ${target.name} #${target.id}"
            }
            require(digest(bytes.copyOfRange(target.offset, target.offset + target.size)) == target.sha256) {
                "HBC body changed: ${target.name} #${target.id}"
            }
        }
        val result = bytes.copyOf()
        for (target in targets) {
            val stub = stub(target)
            require(stub.size <= target.size)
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
            require(length >= 148) { "Truncated Hermes asset" }
            fun read(offset: Long, size: Int) = ByteArray(size).also { raf.seek(offset); raf.readFully(it) }
            val header = ByteBuffer.wrap(read(0, 128)).order(ByteOrder.LITTLE_ENDIAN)
            require(header.getInt(8) == 98 && header.getInt(32).toLong() == length) { "Invalid HBC98 file header" }
            require(streamDigestBytes(file, "SHA-1", length - 20).contentEquals(read(length - 20, 20))) {
                "Invalid HBC footer"
            }
            for (target in targets) {
                val compact = read(128L + target.id * 12L, 12)
                require(compact.contentEquals(hex(target.header))) { "HBC header changed: ${target.name} #${target.id}" }
                val words = ByteBuffer.wrap(compact).order(ByteOrder.LITTLE_ENDIAN)
                val expanded = (((words.getInt(4) ushr 14) and 255) shl 24) or (words.getInt(0) and 0x1ffffff)
                require(digest(read(expanded.toLong(), 40)) == target.expandedHeaderHash) {
                    "HBC expanded header changed: ${target.name} #${target.id}"
                }
                require(digest(read(target.offset.toLong(), target.size)) == target.sha256) {
                    "HBC body changed: ${target.name} #${target.id}"
                }
            }
            for (target in targets) {
                val stub = stub(target)
                require(stub.size <= target.size)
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
