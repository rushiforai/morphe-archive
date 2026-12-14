package app.fifix.patches

import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Exact, inspected HBC98 functions. No eval, runtime hook, remote loader or settings dependency. */
internal object HbcPrivacy {
    const val ORIGINAL_SHA256 = "bcfb913f073dd2c4d45243cafb10baa9cc3951edb6d92928bd31914f3df382f0"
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
            "Unsupported Discord JavaScript bundle; use the original 355.10 - Stable APKM"
        }
    }
    /** Same check, streamed: never holds the 55 MB bundle in memory on the patching device. */
    fun verifyOriginal(file: File) {
        require(streamDigest(file, "SHA-256", file.length()) == ORIGINAL_SHA256) {
            "Unsupported Discord JavaScript bundle; use the original 355.10 - Stable APKM"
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
    /** String table IDs of "Promise", "resolve" and "" in the pinned 355.10 bundle. */
    const val PROMISE_ID = 34; const val RESOLVE_ID = 208; const val EMPTY_STRING_ID = 255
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
        Target(39097, "increment", 30801463, 94, "0078ce000080000000000020", "311361b4f288641596e7e0cb31fff25814bf9242343de1a191b0ff2039393329", false, "9807efb1e8fc3b19e80e290b2cd5242ba08f91d25d70bee459eb809915aeb79d"),  // was 37559
        Target(39098, "distribution", 30801557, 112, "2878ce000080000000000020", "b399da32ce69576c7f7322c7178adeec354de14b95b9d61bbca29d21d0cb5e61", false, "6ff9231301a97c03a148673f93c7eb2124b68286b7e80be8be54eace2cbda13c"),  // was 37560
        Target(39099, "_flush", 30801669, 178, "5078ce000080000000000020", "4f30abf1fbb11b3a60cc0713270f285b80b9193e4ad36b18cad4b09c701617ff", false, "dfe5458efefda0b768edab5690840972e6cc4494afabfb8f892eda6df8b9fbfb"),  // was 37561
        Target(84401, "track", 39392368, 539, "dc37e9000080000000000020", "ad88e32ba892005305cdf8475cee7052fea4fdb2d955c70a3f2153b7643c4104", true, "c1b76268fcd737578f1b8e93d763ab4118c4c4081f864d25ea293809ecbf1d0d"),  // was 24981
        Target(84405, "drainEventsQueue", 39393059, 248, "7c38e9000080000000000020", "eea9ab0b3ad2f064e7448cc1df2dc732bf011060bb6cae44120d4de45604a551", true, "e8b018a276b4ee1230cfb3fe1d5c80939f8b5276f34f925ff1d1b47bdd31f77e"),  // was 88415
        Target(84406, "submitEventsImmediately", 39393307, 246, "a438e9000080000000000020", "afd617cbee888bad9e3b7d19eccaa3b1008899cd833f5cb6394d5006a739e932", true, "37555fa85a58ceb28aaabc9295be343d53b5842f9dfe8b02044857987d92656d"),  // was 88416
        Target(84407, "flushQueuedEvents", 39393553, 263, "cc38e9000080000000000020", "02439f49b2edb6942184b3c20f0afa40c8681341a795a5e44074caa3c9b03bc4", true, "3f352b5e4d8485b31e0876766dad1406228b46dab03df6ef19a793c3bc4bdd84"),  // was 88417
        Target(84408, "sendTelemetryEvent", 39393816, 339, "f438e9000080000000000020", "0c310ebb358e9e8668aa905d87bfd779866b04d1e7ec85eadaa9ec5ebda06440", true, "f9b2432bb0037db5d492daf409e0d46d6b9afc174eb0f84356388748a24eddfe"),  // was 88418
        Target(84404, "scheduleDrain", 39392907, 152, "5438e9000080000000000020", "d0e8fe3bd37da7bf6a01f41a8d75fb038598718ccb30e566bd70c2e724be2049", false, "50ac55e2610fc930dbc1fa165980267d5701179009116b65301d7302f5762838"),  // was 88414
        Target(26353, "startRecordingAnalyticsEvents", 29329669, 13, "6082c7000080000000000020", "645fedb3791434b0327d0906ba36e9092b6011627c08db439b28a0b7415f2037", false, "218470bc8df4d2fc08bc31952b657b70ddd8925ed4b0aab52be334e61b3117c8"),  // was 24984
        Target(26285, "addBreadcrumb", 29327597, 84, "3878c7000080000000000020", "db17147610b977769dfd2c5bfc8bd6473aa120a779f32acb184b76f1b2f13784", false, "e09632bea7096092ab2e40f99b9a9f5b1347beed7fed5fca1afb0d1cda5c43fe"),  // was 24916
        Target(26286, "expandEventProperties", 29327681, 714, "6078c7000080000000000020", "443e3bdcdc912f6465d5a5c1c388cd9c2149fe8ea8926c4af05ad48a21c6bb29", false, "753b304ca01559d5cb27c8af773a81f56bc84803cdecf7ce50b2015cd7bc7914"),  // was 24917
        Target(26287, "debugLogEvent", 29328395, 79, "8878c7000080000000000020", "0ca534a00e83ebfdd47be7ccd8ea84ec835eebbb27eb2ba8c4d4a86dfcbb45aa", false, "aac02733bf871c6862462234d485a38e4af0d52d9dd4d5626cf350322c286b52"),  // was 24918
        Target(26358, "trackNetworkAction", 29329776, 135, "2883c7000080000000000020", "5c980f02ec648856d8e711c08ca192b456c5278cb994a389e2ab10b2065b0a42", false, "7b9bd3ca495b4de57cb99df91e31577aec7159c8e918256c1775513d3dee2302"),  // was 24989
        Target(26361, "setCurrentImpression", 29329945, 52, "7883c7000080000000000020", "84ef213ada118c516a95329464217abca90af7c198c83212a5b6dedeeebf23be", false, "bed70a41f64bc7bfa4c6cc33dfbf5211ff1d035735c049493b5dd3b5fbd58699"),  // was 24992
        Target(26362, "cleanupImpression", 29329997, 52, "a083c7000080000000000020", "f8f82ba103f2479153302c22ded2d4fc72538c62a2b3d6c4a90639aabc845a69", false, "f1358ac0e905aa134867dbde884e2abb27d0d950911143e87dc023282f4e3e77"),  // was 24993
        Target(26363, "setDebugTrackedData", 29330049, 59, "c883c7000080000000000020", "b8ad0929c7b5f66e77a0b16bb40d5d8d4a9e20442acbc5adbdcc83fb627b27d6", false, "6553c49358a7769d1af3b5f0e063c4acdfc5764559304d291d4e36213ba8b692"),  // was 24994
        Target(26364, "getLocation", 29330108, 51, "f083c7000080000000000020", "5ae2d3c788bce9e05a1cad3ec4ca2f182cc1457fc5b8e176e47e1ef3accf594e", false, "3a0127eb0e71cee7c1a95f432bfe6ec5cb8f087ed9c40cc21ad03b2db5b20718"),  // was 24995
        Target(84507, "track", 39402685, 56, "e848e9000080000000000020", "8d2a08d84d12b82e4bdf7331601b117785663a9d9808d7213f914e5fed6c9ace", true, "58057a8e17e1161e354cc7b8eadd6b70be78db1320d41ed5139e15bfb1cd993b"),
        Target(47262, "_trackHeartbeat", 31944338, 61, "782dd3000080000000000020", "d2992150e5238b1fa3fc36aefd61dc1f10cf46b302cc8728531146736044a293", false, "4d9f380d7ab723d62609eab9fe0ed48bff7f9a420b564ddfe8485331e03e4dc0"),  // was 43121
        Target(47282, "isClickstreamEnabled", 31946554, 115, "9830d3000080000000000020", "0a4abf8baceba3fb0cbe255adf3a5ded994566a08ef9d7d034babb81d78e7daa", false, "87b96b167437c0e63fd7bd7e55376c25f78fa32dc672c739f33e54340fa6a01f"),  // was 43141
        Target(47285, "clickstreamExperimentEnabled", 31947061, 35, "2031d3000080000000000020", "2e5ba2e36112faa8ba259e0420e398a7712389fc50efd8d9999450f955504b89", false, "9791558b344311c719f2488157da69aecb744953ebfd830a046f2fbc019bf347"),  // was 43144
        Target(38559, "trackImpression", 30716020, 393, "8827ce000080000000000020", "987673cda78692436827ea3a3a5a10bd0ced8a0f5ba76e22f119902fed0fae79", false, "2c2f93e75f7d4f6c5c55994b966c0cc7794e186df82cb292880352151f2668b8"),  // was 50693
        Target(38560, "useTrackImpression", 30716413, 131, "b027ce000080000000000020", "eab8986855ad5898848e6a3549f1ffb4d9e6ae91181ff31f6b44a6a35929c845", false, "7e89b939b6fb304a62926d52ff530de1b0417137a1315bd0e93f4264afc1d34f"),  // was 50694
        Target(65296, "trackSearchOpened", 35260592, 206, "0c97dd000080000000000020", "7e4e2d1782a7133db072626e93aeaab50727f44a395129721979e3ce22afe0c9", false, "9007461ab982187c74115dfccb884cd05d3b37062589c4df24b8c910d1ff3898"),  // was 64411
        Target(65297, "trackSearchStarted", 35260798, 324, "3497dd000080000000000020", "625b02d3cb7d5eb86a7c2df98b182fb3d99a3b1a0b5e8891e105c7258b78e889", false, "b9cf6908e53c1add38fce9b9d5d7ad51a76d75c72c46e618f82e2f0483b88ea5"),  // was 64412
        Target(65298, "trackSearchResultClicked", 35261122, 431, "5c97dd000080000000000020", "13d04fca6061c0604828abf86f51b5a496ae1e21ce2888002609598bc4a77026", false, "566d2cd15ca9596a5ed9aa880d94bcdb19b729f0a33099faae48fde6b2b6a030"),  // was 64413
        Target(65299, "trackSearchResultReturned", 35261553, 431, "8497dd000080000000000020", "83ca89052cec8723d10908c70b3ec91b331d0826221337ce98dccf816626f597", false, "305e3a361df8b15bbad6df534505d4e184c809b8f0accb3f9fbe3d7490a4e33c"),  // was 64414
        Target(65300, "trackSearchEmptyResult", 35261984, 302, "ac97dd000080000000000020", "11c22d3521dfd369c2cd2cf73e7668f4df0133d47e7f0ea4a70df3cc4b5c7630", false, "0f48c43ab3b2b8f68409bb60ed83a28f6b79526e1c5abb6a1607d6b8e7381e7b"),  // was 64415
        Target(65301, "trackSearchEmptyMessageResult", 35262286, 302, "d497dd000080000000000020", "15546a5635b74e5ab808d47e5e6f8da3ffb18d898ee33c6ac6bafff261034091", false, "8cad8178176d9115b2266a1dfeb08bdf69cfe64244b0c13d851e54d340a31dcb"),  // was 64416
        Target(65302, "trackSearchClosed", 35262588, 73, "fc97dd000080000000000020", "18d4154678efed2cfccf83be5db6cc6cb9c7b88ea4b87e7d5e5abf7e43447b1b", false, "bcce3eb50732a19a5af7115269544e0f314e8681442118c8a35e66a7a6c30953"),  // was 64417
        Target(65303, "trackSearchIndexing", 35262661, 181, "2498dd000080000000000020", "78b36e5d816794f3a28b339170ca84454c1513c6793348511df85562b0584845", false, "dd4b7ab0526bbbc5df707c09cf40aadda26b7e6a1823db63fd21ff823023a968"),  // was 64418
        Target(65304, "trackSearchHistoryClicked", 35262842, 194, "4c98dd000080000000000020", "be80370af8a3157cbed0c8e761791fd9fdca3b894679b3a1b9eb258366b96b19", false, "de8d4b9bd2edda13010c66e65ebfdbb10f3f8a4623315caf9a20c3ec462bd708"),  // was 64419
        Target(65305, "trackSuggestedSearchClicked", 35263036, 176, "7498dd000080000000000020", "10d2c4d9462d7d4d31309aa37a97dd5f915c5b50f38973e849bec8568d5b93eb", false, "035396548c55c341d1d8aeee62d1133ea905889e3c0d83fab18a7180e6f555c2"),  // was 64420
        Target(65306, "trackSearchFilterAdd", 35263212, 298, "9c98dd000080000000000020", "506f0de2a5b9e666ee08486bb5d5970208927d309c64b84a466a1d0ae2dfc3c7", false, "70fda6c519028e75a6a5371ee3e3691da6c34937fe07754185d146d704e07947"),  // was 64421
        Target(65307, "trackSearchFilterRemove", 35263510, 299, "c498dd000080000000000020", "07128bda0829ef9da99bdd236893d81f2471f2b90b038e9a1c4b0dd4a8258fa5", false, "fadec1a1b8dc95c3a1ca850d74b0ee11d05b47a64d7f1f6af953938799d03fb4"),  // was 64422
        Target(65308, "trackSearchTabSelected", 35263809, 161, "ec98dd000080000000000020", "1dc9ca3b574eb6728d87a3541bf3af7ec6014438da154ae5251bd573428afec0", false, "671466af1ac3accb10f3424589106ea02415b791db8afadae12df5e5cfd90c3a"),  // was 64423
        Target(68203, "logReadyPayloadReceived", 36075989, 509, "bc60df000080000000000020", "0b2efd1a31b0a1d297757283eb8e784c7132e05fe14f069619ed44742026e8ca", false, "0fec2612adad58a04f6b5073f55f982c02ad53beb96ccbc0cdc0f367c3dd099b"),  // was 69330
        Target(68205, "getReadyPayloadByteSizeAnalytics", 36076599, 892, "1c61df000080000000000020", "95b6e5eb16690e26cbf8e79d432df86d63ac151a1c7697c78e54f73d15eee4ea", false, "6fb2a961587eec49419df99cd6dd7d26875c9826ac5797e4b9503ccb07498e95"),  // was 69332
        Target(68206, "logGatewayConnected", 36077491, 150, "4461df000080000000000020", "01fbcf6805ed314f87f08de5412cc9ec29a20d3790acf781169f45fd6f48f332", false, "253a7ff16c9650d89021bbb84aab2871243164c5a53fc87fb8b69803118069d0"),  // was 69333
        Target(68208, "logResumeAnalytics", 36077708, 323, "9461df000080000000000020", "b1cc7b1048f252d4f31dc107251179907e931eddb9b6326d642de2753db507e8", false, "19076984dee644de50077f69fa5af502951ef5a5ad4a808e63deb991bd09ea24"),  // was 69335
        Target(77117, "componentDidMount", 38043849, 401, "90d6e4000080000000000020", "ac1e51d8b39dc1b56cbd2c250ec4b9ff0e43268f6ac0002c5540b8da1ca627ed", false, "2846b945269240b12b3b98a11dca39aef31b949a4cbecddd090c3d217afc1d95"),  // was 80149
        Target(77118, "componentDidUpdate", 38044250, 1495, "b8d6e4000080000000000020", "649884c6dec1b060078f5ce886e77fd9fd62181e57f5e55084123087523cbbf8", false, "fff3088e455d4519b0fe52146913b87dcef192df531e6cf1810320000c898d3d"),  // was 80150
        Target(77120, "_trackWithMetadata", 38045797, 163, "08d7e4000080000000000020", "06743f1b62ce1ac0266ddde7d5bae6dce4e0f341627bdaa0f6ace512117d325d", false, "9c8f5f7252758f4855e85a879bff99761005a704f67e8dfb772805b90eacf5bb"),  // was 80152
        Target(78445, "_initialize", 38499012, 103, "98a6e5000080000000000020", "67ca688ad189da816c37e6c0fc2b69700c2b7272fc0ce7dd9661236a634fb5ee", false, "a9de171f914e331eb0e90297ec683653ed54d85814cdad2f3e24abeda2fc4926"),  // was 82069
        Target(78447, "_trackStartSpeaking", 38499170, 238, "e8a6e5000080000000000020", "f2ff6f4955d2676d127a12bc07172217ecb5b4eeaf3dd4b15cdb5aed0180594b", false, "65734dfc8c6a41c6938f377efedb81e43c5acf5e865bd751c91194674d8f059b"),  // was 82071
        Target(78448, "_trackStartListening", 38499408, 237, "10a7e5000080000000000020", "46e084f348dd89aaf6c1d55e75256bfa60f14beaded9211d86d6590200cf62e4", false, "c9369733c1b2a48230e5de21d0f853200b637d544a92934e8c96ea2883870a71"),  // was 82072
    )
        val telemetry = listOf(
        Target(34019, "shouldCollectMetrics", 30148860, 86, "bc8bcb000080000000000020", "d861acd8d009e7fd93386f5b19f5f314cefbfc1599622d23e18ced4510b55bad", false, "f325f1d70f50985fdcf84e6f6a79597a045b03a2bc34349084d6254910ab6fbc"),  // was 21365
        Target(80269, "installWebsocketTelemetryHook", 38901450, 181, "50c6e6000080000000000020", "a8daabb4ae965b69606a2036b5b9c133deb855be04dec57b73f66088e3da1a68", false, "5c5d09fad7af0be2a05931bf6c9c00d2b14785ec7780f8abe5b4d4f5f1a71b9e"),  // was 84266
        Target(28432, "append", 29677635, 88, "6496c8000080000000000020", "6bd225040f71fdca3c57c82f73903ee321fa285a19b310bb229604924e69e5fd", false, "c6ea0b1d7e2ff8da3053c1c909c36dfd0f91016bfdf225f89c0d6ceab394377c"),  // was 26961
        Target(28435, "append", 29677785, 52, "dc96c8000080000000000020", "a71607244e9ffc8c238c02b36dedd750c9a9f562a1bd43608c623ff66b25304a", false, "c4418f449c616d19a1f7d9169017bee090d79555a15bb83a523ff10479f15ce4"),  // was 26964
        Target(21077, "isTracing", 28595721, 79, "5894c4000080000000000020", "d4f5cc062c38de8bdf9c33e45571a4524e7f6f01a7591c4397159a7dddbc40f4", false, "1723672196bd608c49c247a63e2c5e53cb4d4a6e8c381f57659dd54fc8d9c5bd"),  // was 19668
        Target(26206, "_initialize", 29320762, 183, "646bc7000080000000000020", "c1888a3008d4c80dea358ed1e7a1ad753131f62c94dee10fbc8e305ae09b8878", false, "a4c76fbb0a4bf9bacdd93050ca99ba70f28f268708816e1e4afef8591b3c124a"),  // was 24862
        Target(26205, "_updateZoomedInExport", 29320618, 144, "3c6bc7000080000000000020", "90ba0b6cf3a018585de88aa89f5606d47019bb2743869a8c6f1843f6897727e6", false, "a37108eeb13bf87a4e129de14735427886a63c6bae082562779559b60eac9e4c"),
        Target(28410, "shouldRun", 29676557, 34, "1c93c8000080000000000020", "108551866358d0bb2b382843e433bfc27b6a500014558624089a52881e273aa2", false, "3500b4614550b89727257bd27ca44ee9c24ef01546353bc6c0cc39657d3fb2f6"),  // was 26939
        Target(28415, "isZoomedExperimentEnabled", 29676674, 35, "e493c8000080000000000020", "7bfe768cf58a93b024a5e5e360130ca70b5db15899b4c2be9ebd1b67b2ffb563", false, "1150f8d1eb662cc70ac7c095da87514bd3a03a5ed81961ec10780e496b191c51"),  // was 26944
        Target(28427, "_kick", 29677332, 118, "9c95c8000080000000000020", "2194e97484d0a95b346bfa62038382bc186777e7f8783600103107c7cce34cb6", true, "9aaa683f7631993c39fc1a1265ceb173b1e3e1c39b985630792db794a072c006"),  // was 26956
        Target(47303, "_trackAppUIViewed", 31948971, 61, "f033d3000080000000000020", "0b76a13206e3bb3d69ad0e8dd9a7e41fd7006f2c320bfa6ad053eb5a1ae54478", false, "117a75f6ef297880544f76e0c515280082400306c054bf95c0c23dd034a0c2eb"),  // was 43160
        Target(47307, "trackAppOpened", 31949215, 185, "a034d3000080000000000020", "1054248e4b106043224c1267299235b1a66f727a2ee0c67df4dbaf992b9e65d8", false, "aa78ec34bfc5dafa69872c7dc930c2f102e2d6e29bde602a783e89a496306d40"),  // was 43164
        Target(47308, "trackAppUIViewed", 31949400, 106, "c834d3000080000000000020", "fab19280ef73c92819b3f06b13323a9d520dabb9701c5b640f827abb058d5cac", false, "7b45e2aaf8f3528b3dba7568057f178f026239eaee74d2432fb92d4d6ff76ff9"),  // was 43165
        Target(47310, "trackAppLaunchCompleted", 31949506, 120, "1835d3000080000000000020", "be77f605c6dbb26505160cf2dadab089aa05ea3fc1313e3d810161c3b6abe364", false, "a69309878e2d09a0110f066077a2779a35370b824cb538e690182f72e55c301e"),  // was 43167
        Target(47452, "timeRequire", 31961234, 274, "784ad3000080000000000020", "73492ab0886c44df6b190f0269d6ab32dcecf84e62ebd242c194b5380aba4c8b", false, "615ac418cdb25550cdc696d052191132816d3de3b164f17b4df1656b56569d48"),  // was 43309
        Target(48344, "ttiRecorded", 32056072, 51, "a4d5d3000080000000000020", "0cfa512bfc8b937a5cf63b8036bfb7c41cb25c3aaa907dc9621319bde5386748", false, "ac67fc9eb24ea9847266d56ce422a2b267b61b1a10da2bedce464bd92c6671c1"),  // was 44557
        Target(48348, "trackAndroidArtProfileSnapshot", 32056299, 44, "44d6d3000080000000000020", "ca3fdb8f2f971c487c75240dfdc2006e1c9cf0944c2632a48b1cebe333744d59", false, "0a8b0d1e418fd21973ae97a2a241122151fb98efd0556fb23f669b27ae30befb"),  // was 44561
        Target(71325, "_initialize", 36586066, 30, "c84ae1000080000000000020", "5571c5e1da918bf4f9ab83a993f6c6880a92e4e07628bc58aec868d578915595", false, "1425c6e99d02592098c22292a6c3f60929380da8fca7fbc9067e5b56780a43ec"),  // was 72371
        Target(75240, "isJankScreenReportingEnabled", 37449384, 140, "10b0e3000080000000000020", "d7b93d503e7bc71278081983c4070000a26761954519619d98d02824c7580261", false, "d79478588700f195dbf3f826f3b5135b3f9759c278b713eff09960414015f1ea"),  // was 77580
        Target(76675, "isNavigationTTIEnabled", 37891238, 76, "2091e4000080000000000020", "92a2646660830c3cef03dba383dc1f379f97717996d79d3c8f042ed4b7e293c2", false, "0b350ad59daff1af8ab9a90de7adce83ca3229223a4659fe6532c288cfe6e587"),  // was 79388
        Target(64335, "beginNavigation", 35023843, 352, "6800dd000080000000000020", "bedc84b79e402935b659b7a5c51f6a71fc01e65d1109bc2e1d323244aed3a18e", false, "41db52fec48d683ab375339ef2081b42a62e914acb6e602a513ffaf2c3ef4343"),  // was 62856
        Target(64336, "recordComponentSpan", 35024195, 482, "9000dd000080000000000020", "12d95acc4fe4c00679776690dd8e2e34f1cd2e2beb92de6f99557908b98fb0de", false, "72c38a66178c3ffca118c0ce81a71d19144df1af5364106a07f98bea5d3dd40a"),  // was 62857
        Target(64344, "recordLateComponentLayout", 35025435, 246, "d001dd000080000000000020", "29650079c86902e9b134bdfbf01ed50b1c7b13c6041fb4ea98584b3d82523f7a", false, "aa9fe0f969bd3cd8d19df7ab432fca8bc82271edd0fa0d300b5a61af37fe1e3d"),  // was 62865
        Target(64348, "flush", 35026047, 236, "7002dd000080000000000020", "47db46ee3ca565c63396f2006617eace25745e9cdca8c56f537eb18577f900aa", false, "76b54ba90c545ae044786a063f7b1a5fa271218f4e2302ad8f86c1d1a798039d"),  // was 62869
        Target(78251, "trackHttpRequest", 38486390, 220, "3888e5000080000000000020", "a38e68516f04d35031a1a9beecf4cc8f09c495ff7813bdecdf9fc23180f45884", false, "c87ac5fd721d6bc45de8da81dce82fe21061ec555471fdbef44cb2418e0917b8"),  // was 81866
        Target(78748, "_initialize", 38543978, 71, "6cd6e5000080000000000020", "d85c70325cae2ef3d23b1ba5c869490f9fbed5fba0ddd4f9007eeacf272c8c35", false, "6b39fdc45fdc70b164b679f5a0a79e3f8e816a5e36b13b020f70c6c2374eb0bf"),  // was 82370
        Target(78751, "deliverPendingSessions", 38544197, 122, "e4d6e5000080000000000020", "3f35326dd2de097fc5f717b93f0038c65f9a04fa11b2459eccb34c7fb5d4b731", false, "21d588adecfced2df1c979bb8eb1c0851525c6f2417948d394d2aa5b7004d562"),  // was 82373
        Target(78753, "attach", 38544339, 120, "34d7e5000080000000000020", "bf100f5d21e8642bac89933ad9ccd0390a008aa0f70403a804f24c10ec628025", false, "d70a89633b39ce49b664f1bc77c36bf13f9b5541b07c58ad8d13029325f051c8"),  // was 82375
        Target(78754, "handleDispatch", 38544459, 188, "5cd7e5000080000000000020", "46294f4f0a53d2dbf79bc7a9124624c6218bbeef0ea464b296690247ad45a2ae", false, "b4662a244d642b0bcb17b317685f064e80fffa771f457443bacaa43b944fd5e7"),  // was 82376
        Target(78755, "handleStateSettled", 38544647, 184, "84d7e5000080000000000020", "1ebcee4ebe81a0774f0542619b6d1fbb98e5eba8936a6a5d3f3c3233f6a76e38", false, "8145ce93d2d4ce57c99e5675670e2d8d9616c0550d8a9b1d1f0225c170f63597"),  // was 82377
        Target(78761, "handleAppStateUpdate", 38545754, 119, "74d8e5000080000000000020", "9a6000d74d622ec1e58e03fd986def07fdfdeeb9f746b432f9d6fd62ae5ae113", false, "f4d033a161441ba3e34b691823ba171345163aef5db9af8abb2af46290b8ee44"),  // was 82384
        Target(78762, "handleConnectionOpenSupplemental", 38545873, 37, "9cd8e5000080000000000020", "4f9065cbefe72e1f2e1cae8f1ef76a46d73cc4225844bed2885dc13ea16c90fa", false, "cdeca575bc48e3195091edf47f56244c4e5af17d81de04056f1d22e9d7ef78be"),  // was 82385
        Target(78763, "scheduleReport", 38545910, 69, "c4d8e5000080000000000020", "cf2c122b0460e9fb353afae5dbf698a0d4300168c75926bb09eb48640a766a60", false, "f9e3cbcc5d760510c55e04516c89b250c13b86433e4a734ead7ed42b36d6a023"),  // was 82386
        Target(78764, "sendReport", 38545979, 211, "ecd8e5000080000000000020", "b4f1a6906e611f44fba0536825a861476e6e70057f679a1591c2733b36eb2b25", false, "96d0fd6c735195a97cfe863b848ac239c15b02b6d613559e51d9a8f67faf7649"),  // was 82387
        Target(80178, "handleChannelSelect", 38881067, 337, "5cb7e6000080000000000020", "27369c18a40894d3fb454940634d8d81c4eb13f76a2508e6b48c631edbb941bd", false, "548d00954ff1f45007b50f6b6e13872cd5c8c3f7fe3fdd6e838725bcc4639a01"),  // was 84145
        Target(80309, "flushDelayLogs", 38907858, 163, "cccce6000080000000000020", "36119192ee81edf8a96d2d85cf17fe0fa205880891ac73e2f7366450f8ea131b", false, "7b52c3f8b7b11bba7c29ccad405e241c8c5203d53841e5336b3aeb48acbc28d0"),  // was 84306
        Target(80310, "onTimersDelayCallback", 38908021, 246, "f4cce6000080000000000020", "a6be832eacb2e8ab32376e0fcca9f3717ebd548a6e34036f228f5d715a2b93ba", false, "059c932cdb8ee81ea577e4d0aa5ec70b82ca14ef9300499ab3a06cee1aa37fb6"),  // was 84307
        Target(80311, "setupLibdiscoreTimersMonitor", 38908267, 39, "1ccde6000080000000000020", "5f668ed621abdc85dd07a2eee807520b26347e84fd0318d79ada52d6ebbc1cad", false, "01e534849dbf28372ded9a9c3bc4fd857c45c184a96a20a74324eb148245a0f3"),  // was 84308
    )
        val crash = listOf(
        Target(26203, "initSentry", 29320497, 43, "ec6ac7000080000000000020", "5c136177780d2a883eb5d312f0786eb5948bdae0f5d21f0b85e6342d559ed0f8", false, "7d9ca87030dabd92208ac7a9e30cde0d5033e5f8303352886019b01e9ba9559e"),  // was 24859
        Target(23177, "addSentryBreadcrumb", 28877420, 96, "d4c1c5000080000000000020", "7fd0a6b5f47841ccf62043d1e386545de3576e10f192236e8acd054375d7f5cc", false, "8ef1a28803be6f3b1505d81ec8329e0cfaf0cc22a6d46687245781b491c312cb"),  // was 21828
        Target(26184, "setUser", 29317179, 104, "e467c7000080000000000020", "b1a7841430716ebf190e7e52c0881a6e05d21a720c34647986a732df9838b9e9", false, "f170ce9001c538408a32cc11364b358f56159a2bdd82deca93dffb831de3df36"),  // was 24840
        Target(26185, "clearUser", 29317283, 78, "0c68c7000080000000000020", "11363e72c274476da8a8ee75ebfa3a354d5d9f2d2a4375cf8c57213235b6df5f", false, "78f2df46b6bba0f7ef68d64233b0373de97fbe17e904a7b8215ba06fe442c72a"),  // was 24841
        Target(26186, "setTags", 29317361, 48, "3468c7000080000000000020", "cb85c338cefea4872342dbbe480da7117ac78e83013f82902571cac579c15969", false, "e3270e6d9fb0e56d60e1a9df935f3c29db99ec695ede7ed0aa71435acb3b3585"),  // was 24842
        Target(26187, "setExtra", 29317409, 48, "5c68c7000080000000000020", "7696051e03a9b124e3963541356ef47d7923d077bbbe5f5cbe8ae6e641a1a728", false, "3cb60e8dcb0a5033b40dfa21bcb7c4c7bb782f71eaf9ad7f3df777ff44464d2c"),  // was 24843
        Target(26188, "captureException", 29317457, 87, "8468c7000080000000000020", "3539c8a3e704194f93eff4113dba1a0b26981fbf0ea2cfa15daff289e61ebbb2", false, "a0716d21006aec6905b570b42973bfab278b368047536ea5160bc2ec923ac47c"),  // was 24844
        Target(26189, "captureCrash", 29317544, 161, "ac68c7000080000000000020", "97fcadf42e834eb851ef9caa425d0546108cbd275e0d9e979fd65511ae49f065", false, "44eb2accfd10421dbf6f9647caf06e6ad175df6575d9ffa46afea417a620d709"),  // was 24845
        Target(26190, "captureMessage", 29317705, 90, "d468c7000080000000000020", "83b033310934412334fdba39c356496c5b1193a0bf52991073f8d537f2c1d574", false, "bb06f3b41a4666d40ed32290aeed932254f2260fa0440bbb96036b4b48d248c9"),  // was 24846
        Target(26191, "addFeatureFlag", 29317795, 106, "fc68c7000080000000000020", "212bdfb2623e7409b1fa83fb83e3f4060c0eff01489b2591345bd8ae66b613d6", false, "568e82d726a368525d6fd9798a30f2f435c5fdb9b55396425da71d7f32a13884"),  // was 24847
        Target(26192, "addBreadcrumb", 29317901, 54, "2469c7000080000000000020", "10d1a345875f66be4a5b7806d952e5774fa70d4935524cf1dd2ec089d06626fd", false, "3d13720ad77f6516db2d227f614535019c639d165c64be841ffe63a84553016c"),  // was 24848
        Target(26197, "getLastCrashReport", 29318169, 35, "fc69c7000080000000000020", "3703cb34d563c69ae130d35aac6783744aed77ec2a5a3d62232cb91fd091c992", true, "c39a16401f597f0eac7b0417d59cadfd6e003a4492a6dbf60d4846b3f96579cb"),  // was 24853
        Target(26202, "trackCrash", 29319234, 1263, "c46ac7000080000000000020", "62991ce3a9b2cdf359759cfa3abe0c44c6d94a2f4e1c6907241f71f4551e87e6", false, "d94ba3c142191a70cb7c67ea71c69563b56d8dd88757048a58ee9dea5fe682c5"),  // was 24858
        Target(125884, "shouldCreateSpanForRequest", 43062454, 42, "741f020000c0000000000020", "3a0290d81df7dab56d5eec614c974c0221238f9456e01e35db7ddd63668fee5e", false, "fe55f4a6cdeb426f73d8912b007a8c704a108072cc2521943823553fd7575827"),
        Target(80312, "init", 38908306, 23, "44cde6000080000000000020", "fa3f69d722c5981c4614f7a7e40e22ad46c4fdee54c3e35b22a0cc26d9373ab8", false, "901a8569f248d8299acbc16494b6fcd3dd882b719307ecdcd17d32293ef22a80"),  // was 84309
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
