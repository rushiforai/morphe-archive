package app.arham.patches.twoplayer

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.io.File
import java.io.RandomAccessFile

/**
 * Resolves Unity IL2CPP managed names and tokens to native function pointers from an ELF64
 * library. No game data, fixed version RVAs, or proprietary code are shipped in the patch.
 *
 * Deliberately limited to supported little-endian ARM64 and standard ELF RELA tables.
 * Unknown metadata layouts/code generation fail before any native byte is changed.
 */
internal object NativeHouseAdPatcher {
    data class Edit(val label: String, val offset: Int, val before: Int, val after: Int)
    data class Plan(val metadataVersion: Int, val edits: List<Edit>)
    enum class Mode {
        HOUSE_ADS, ONLINE_ADS, REPORT_REACHABLE, REWARDED_LOCAL,
        SKIP_STARTUP, DISABLE_REVIEWS, DISABLE_TELEMETRY, SKIP_AD_INITIALIZATION
    }

    private const val ASSEMBLY = "Assembly-CSharp.dll"
    private const val CORE_ASSEMBLY = "UnityEngine.CoreModule.dll"
    private const val NOP = 0xD503201F.toInt()

    private class Bytes(val data: ByteArray) {
        private val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        fun check(offset: Long, size: Long) {
            require(offset >= 0 && size >= 0 && offset <= data.size.toLong() - size) {
                "Truncated or invalid binary range: ${offset.toString(16)} + $size"
            }
        }
        fun u8(offset: Int): Int { check(offset.toLong(), 1); return data[offset].toInt() and 255 }
        fun u16(offset: Int): Int { check(offset.toLong(), 2); return buffer.getShort(offset).toInt() and 0xffff }
        fun i32(offset: Int): Int { check(offset.toLong(), 4); return buffer.getInt(offset) }
        fun i64(offset: Int): Long { check(offset.toLong(), 8); return buffer.getLong(offset) }
        fun cstr(offset: Int, end: Int): String {
            require(offset in 0 until end && end <= data.size) { "Invalid metadata string index" }
            var p = offset
            while (p < end && data[p] != 0.toByte()) p++
            require(p < end) { "Unterminated metadata string" }
            return String(data, offset, p - offset, Charsets.UTF_8)
        }
        fun exactStringPositions(value: String): List<Int> {
            val needle = (value + "\u0000").toByteArray(Charsets.UTF_8)
            val results = ArrayList<Int>()
            for (i in 0..data.size - needle.size) {
                if (data[i] != needle[0]) continue
                var j = 1
                while (j < needle.size && data[i + j] == needle[j]) j++
                if (j == needle.size) results.add(i)
            }
            return results
        }
    }

    private data class Method(
        val type: String, val namespace: String, val parent: String?, val name: String,
        val rid: Int, val arguments: Int, val returnType: Int,
        val parameterNames: List<String>, val parameterTypes: List<Int>
    )
    private class Metadata(private val bytes: Bytes, private val assembly: String = ASSEMBLY) {
        val version = bytes.i32(4)
        val methods = ArrayList<Method>()
        val maxRid: Int
        private val typeIndices = HashMap<Pair<String, String>, Int>()
        init {
            require(bytes.i32(0) == 0xFAB11BAF.toInt()) { "Not an IL2CPP global metadata file" }
            require(version == 27 || version == 29 || version == 31) {
                "Unsupported IL2CPP metadata version $version (supported: 27, 29, 31)"
            }
            val stringOffset = bytes.i32(24)
            val stringSize = bytes.i32(28)
            val methodOffset = bytes.i32(48)
            val methodSize = bytes.i32(52)
            val parameterOffset = bytes.i32(88)
            val parameterSize = bytes.i32(92)
            val typeOffset = bytes.i32(160)
            val typeSize = bytes.i32(164)
            val imageOffset = bytes.i32(168)
            val imageSize = bytes.i32(172)
            val recordSize = if (version == 31) 36 else 32
            val tokenOffset = if (version == 31) 24 else 20
            val argumentOffset = recordSize - 2
            for ((offset, size) in listOf(stringOffset to stringSize, methodOffset to methodSize,
                parameterOffset to parameterSize, typeOffset to typeSize, imageOffset to imageSize)) bytes.check(offset.toLong(), size.toLong())
            require(methodSize % recordSize == 0 && parameterSize % 12 == 0 && typeSize % 88 == 0 && imageSize % 40 == 0) {
                "Unexpected IL2CPP metadata record layout"
            }
            fun string(index: Int): String {
                require(index in 0 until stringSize)
                return bytes.cstr(stringOffset + index, stringOffset + stringSize)
            }
            for (typeId in 0 until typeSize / 88) {
                val p = typeOffset + typeId * 88
                val type = string(bytes.i32(p))
                val namespace = string(bytes.i32(p + 4))
                typeIndices[namespace to type] = bytes.i32(p + 8)
            }
            val assemblyImages = (0 until imageSize / 40).filter {
                val p = imageOffset + it * 40
                string(bytes.i32(p)) == assembly
            }
            require(assemblyImages.size == 1) { "Expected exactly one $assembly metadata image" }
            val image = imageOffset + assemblyImages.single() * 40
            val start = bytes.i32(image + 8)
            val count = bytes.i32(image + 12)
            require(start >= 0 && count > 0 && start.toLong() + count <= typeSize / 88)
            val typeNames = HashMap<Int, String>()
            for (typeId in start until start + count) {
                val p = typeOffset + typeId * 88
                val type = string(bytes.i32(p))
                val namespace = string(bytes.i32(p + 4))
                typeNames[bytes.i32(p + 8)] = if (namespace.isEmpty()) type else "$namespace.$type"
            }
            for (typeId in start until start + count) {
                val p = typeOffset + typeId * 88
                val type = string(bytes.i32(p))
                val namespace = string(bytes.i32(p + 4))
                val parent = typeNames[bytes.i32(p + 12)]
                val first = bytes.i32(p + 36)
                val length = bytes.u16(p + 64)
                if (length == 0) continue
                require(first >= 0 && first.toLong() + length <= methodSize / recordSize)
                for (id in first until first + length) {
                    val q = methodOffset + id * recordSize
                    require(bytes.i32(q + 4) == typeId) { "Method declaring type mismatch" }
                    val token = bytes.i32(q + tokenOffset)
                    require(token ushr 24 == 6 && token and 0xFFFFFF != 0) {
                        "Invalid managed method token"
                    }
                    val argumentCount = bytes.u16(q + argumentOffset)
                    val firstParameter = bytes.i32(q + if (version == 31) 16 else 12)
                    val parameterNames = ArrayList<String>()
                    val parameterTypes = ArrayList<Int>()
                    if (argumentCount > 0) {
                        require(firstParameter >= 0 && firstParameter.toLong() + argumentCount <= parameterSize / 12) {
                            "Invalid method parameter range"
                        }
                        for (i in 0 until argumentCount) {
                            val r = parameterOffset + (firstParameter + i) * 12
                            parameterNames.add(string(bytes.i32(r)))
                            parameterTypes.add(bytes.i32(r + 8))
                        }
                    }
                    methods.add(Method(type, namespace, parent, string(bytes.i32(q)),
                        token and 0xFFFFFF, argumentCount, bytes.i32(q + 8), parameterNames, parameterTypes))
                }
            }
            maxRid = methods.maxOfOrNull { it.rid } ?: error("No methods in $assembly")
            require(maxRid <= 1_000_000 && methods.map { it.rid }.toSet().size == methods.size) {
                "Unexpected or duplicate metadata method tokens"
            }
        }

        fun typeIndex(namespace: String, name: String): Int =
            typeIndices[namespace to name] ?: error("Type $namespace.$name missing from metadata")

        fun method(label: String, predicate: (Method) -> Boolean): Method {
            val matches = methods.filter(predicate)
            require(matches.size == 1) { "$label: expected one metadata match, found ${matches.size}" }
            return matches.single()
        }
    }

    private data class Segment(val offset: Long, val address: Long, val size: Long, val flags: Int)
    private data class Rela(val offset: Long, val size: Long)
    private class Elf(private val bytes: Bytes, maxRid: Int, assembly: String = ASSEMBLY) {
        private val segments = ArrayList<Segment>()
        private val relocations = ArrayList<Rela>()
        val pointers: LongArray
        init {
            require(bytes.i32(0) == 0x464C457F && bytes.u8(4) == 2 && bytes.u8(5) == 1 &&
                    bytes.u16(18) == 183) { "Only little-endian ARM64 ELF libraries are supported" }
            val phOffset = bytes.i64(32)
            val phSize = bytes.u16(54)
            val phCount = bytes.u16(56)
            val shOffset = bytes.i64(40)
            val shSize = bytes.u16(58)
            val shCount = bytes.u16(60)
            require(phSize >= 56 && shSize >= 64 && phCount > 0 && shCount > 0) { "Missing ELF headers" }
            bytes.check(phOffset, phSize.toLong() * phCount)
            bytes.check(shOffset, shSize.toLong() * shCount)
            for (i in 0 until phCount) {
                val p = (phOffset + i.toLong() * phSize).toInt()
                if (bytes.i32(p) != 1) continue // PT_LOAD
                val offset = bytes.i64(p + 8)
                val address = bytes.i64(p + 16)
                val size = bytes.i64(p + 32)
                bytes.check(offset, size)
                require(address >= 0 && address <= Long.MAX_VALUE - size)
                segments.add(Segment(offset, address, size, bytes.i32(p + 4)))
            }
            for (i in 0 until shCount) {
                val p = (shOffset + i.toLong() * shSize).toInt()
                if (bytes.i32(p + 4) != 4) continue // SHT_RELA
                val offset = bytes.i64(p + 24)
                val size = bytes.i64(p + 32)
                require(size % 24 == 0L) { "Invalid ELF64 RELA section" }
                bytes.check(offset, size)
                relocations.add(Rela(offset, size))
            }
            require(relocations.isNotEmpty()) { "ELF RELA relocations missing (unknown format)" }
            val names = bytes.exactStringPositions(assembly).mapNotNull { position ->
                segments.firstOrNull { position.toLong() in it.offset until it.offset + it.size }
                    ?.let { it.address + position - it.offset }
            }.toSet()
            require(names.isNotEmpty()) { "Assembly name missing from native library" }
            // Native module starts with { const char* name, size_t methodPointerCount, MethodPointer* table }.
            val moduleAddresses = ArrayList<Long>()
            relativeRelocations { location, addend ->
                if (addend in names) {
                    val p = fileOffsetOrNull(location, 24)
                    if (p != null && bytes.i64(p + 8) == maxRid.toLong()) moduleAddresses.add(location)
                }
            }
            require(moduleAddresses.distinct().size == 1) { "Could not uniquely resolve $assembly codegen module" }
            val module = moduleAddresses.first()
            var table = bytes.i64(fileOffset(module + 16, 8))
            relativeRelocations { location, addend -> if (location == module + 16) table = addend }
            require(table > 0) { "Module has no method pointer table" }
            val tableOffset = fileOffset(table, maxRid * 8)
            pointers = LongArray(maxRid) { bytes.i64(tableOffset + it * 8) }
            relativeRelocations { location, addend ->
                val delta = location - table
                if (delta >= 0 && delta < maxRid.toLong() * 8 && delta % 8 == 0L)
                    pointers[(delta / 8).toInt()] = addend
            }
            require(pointers.count { it > 0 && isExecutable(it) } > maxRid / 2) {
                "Method pointer table did not resolve to executable addresses"
            }
        }

        private inline fun relativeRelocations(action: (Long, Long) -> Unit) {
            for (r in relocations) {
                var p = r.offset.toInt()
                val end = (r.offset + r.size).toInt()
                while (p < end) {
                    // R_AARCH64_RELATIVE: addend is the link-time VA.
                    if (bytes.i64(p + 8) and 0xffffffffL == 1027L)
                        action(bytes.i64(p), bytes.i64(p + 16))
                    p += 24
                }
            }
        }

        private fun fileOffsetOrNull(address: Long, size: Int): Int? {
            val segment = segments.firstOrNull {
                address >= it.address && address - it.address <= it.size - size
            } ?: return null
            return (segment.offset + address - segment.address).toInt()
        }
        fun fileOffset(address: Long, size: Int): Int = fileOffsetOrNull(address, size)
            ?: error("Native address outside a file-backed ELF segment: ${address.toString(16)}")
        fun isExecutable(address: Long): Boolean = segments.any {
            it.flags and 1 != 0 && address >= it.address && address - it.address < it.size
        }
        fun address(method: Method): Long {
            val addr = pointers.getOrNull(method.rid - 1) ?: 0
            require(addr > 0 && addr % 4 == 0L && isExecutable(addr)) { "${method.name}: no ARM64 method body" }
            require(pointers.count { it == addr } == 1) { "${method.name}: shared native body" }
            return addr
        }
        fun read(address: Long): Int = bytes.i32(fileOffset(address, 4))
        fun methodEnd(address: Long): Long {
            val next = pointers.filter { it > address && isExecutable(it) }.minOrNull()
                ?: error("Cannot safely bound native method")
            require(next - address in 4..32768 && (next - address) % 4 == 0L) {
                "Unexpected native method extent"
            }
            return next
        }
    }

    private fun signed(value: Int, bits: Int): Long =
        (value shl (32 - bits) shr (32 - bits)).toLong()
    private fun blTarget(address: Long, instruction: Int): Long? =
        if (instruction ushr 26 == 0b100101) address + signed(instruction and 0x3ffffff, 26) * 4 else null
    private fun branch(address: Long, target: Long): Int {
        val delta = target - address
        require(delta % 4 == 0L && delta / 4 in -(1L shl 25) until (1L shl 25)) { "Invalid ARM64 branch target" }
        return 0x14000000 or ((delta / 4).toInt() and 0x03ffffff)
    }

    private fun houseAdGate(elf: Elf, start: Long, call: Long, label: String): Edit {
        // Match the timer comparison against 300.0f used by the offline fallback.
        // movz wN, #0x4396, lsl #16; fmov sX, wN; fcmp sY, sX; b.le existing no-ad path.
        // Register identities are matched, not fixed. One optional intervening instruction
        // is allowed before FMOV, since compiler register reloads can move there.
        val candidates = ArrayList<Pair<Long, Long>>()
        var p = start + 12
        while (p < call) {
            val cond = elf.read(p)
            if (cond and 0xff00001f.toInt() == 0x5400000d) { // B.LE
                val cmp = elf.read(p - 4)
                val fmov = elf.read(p - 8)
                if (cmp and 0xffe0fc1f.toInt() == 0x1e202000 &&
                    fmov and 0xfffffc00.toInt() == 0x1e270000 &&
                    ((cmp ushr 16) and 31) == (fmov and 31)) {
                    val reg = (fmov ushr 5) and 31
                    val mov = 0x52a872c0 or reg
                    if (elf.read(p - 12) == mov || (p >= start + 16 && elf.read(p - 16) == mov)) {
                        val target = p + signed((cond ushr 5) and 0x7ffff, 19) * 4
                        // Existing no-ad continuation must be inside the same coroutine,
                        // outside the house-ad fall-through region.
                        if (target in start until p || target > call && target < elf.methodEnd(start))
                            candidates.add(p to target)
                    }
                }
            }
            p += 4
        }
        require(candidates.isNotEmpty()) { "$label: offline house-ad timer fingerprint not found" }
        val (at, destination) = candidates.maxByOrNull { it.first }!!
        require(call - at in 4..512) { "$label: timer gate too far from verified house-ad call" }
        return Edit(label, elf.fileOffset(at, 4), elf.read(at), branch(at, destination))
    }

    private fun callSite(elf: Elf, start: Long, target: Long, label: String): Long {
        val end = elf.methodEnd(start)
        val matches = ArrayList<Long>()
        var p = start
        while (p < end) {
            if (blTarget(p, elf.read(p)) == target) matches.add(p)
            p += 4
        }
        require(matches.size == 1) { "$label: expected one native call, found ${matches.size}" }
        return matches.single()
    }

    private fun coroutine(md: Metadata, owner: String, name: String): Method = md.method("$owner.$name.MoveNext") {
        it.parent == owner && it.type.startsWith("<$name>d__") && it.name == "MoveNext" && it.arguments == 0
    }

    private fun planHouseAds(metadata: ByteArray, library: ByteArray): Plan {
        val md = Metadata(Bytes(metadata))
        val elf = Elf(Bytes(library), md.maxRid)
        fun coroutine(prefix: String) = md.method(prefix) {
            it.parent == "Controller" && it.type.startsWith("<$prefix>d__") && it.name == "MoveNext" && it.arguments == 0
        }
        val menuOpen = elf.address(md.method("MenuHouseAd.Open") {
            it.type == "MenuHouseAd" && it.name == "Open" && it.arguments == 2
        })
        val changes = ArrayList<Edit>()
        for (name in listOf("ShowAdsAfterGameCo", "ShowAdsBetweenLevelsCo")) {
            val start = elf.address(coroutine(name))
            val call = callSite(elf, start, menuOpen, name)
            changes.add(houseAdGate(elf, start, call, name))
        }
        // Startup cross-promotion is separate from recurring non-rewarded house ads.
        // Scope the change to InitializeCo; preserve the other initialization calls.
        val startupMethod = md.method("CrossPromotion.MostraAppCrossPromotion") {
            it.type == "CrossPromotion" && it.name == "MostraAppCrossPromotion" && it.arguments == 1
        }
        val startup = elf.address(coroutine("InitializeCo"))
        val startupCall = callSite(elf, startup, elf.address(startupMethod), "Startup cross-promotion")
        changes.add(Edit("Startup cross-promotion", elf.fileOffset(startupCall, 4), elf.read(startupCall), NOP))
        require(changes.map { it.offset }.distinct().size == changes.size)
        return Plan(md.version, changes)
    }

    private const val RET = 0xD65F03C0.toInt()
    private const val MOV_W0_0 = 0x52800000

    private fun named(md: Metadata, owner: String, name: String, args: Int): Method {
        val type = owner.substringAfterLast('.')
        val namespace = owner.substringBeforeLast('.', "")
        return md.method("$owner.$name/$args") {
            it.type == type && it.namespace == namespace && it.name == name && it.arguments == args
        }
    }

    private fun entryWords(elf: Elf, method: Method, words: IntArray, label: String): List<Edit> {
        val start = elf.address(method)
        val end = elf.methodEnd(start)
        require(end - start >= words.size * 4L) { "$label: native method too short" }
        val head = elf.read(start)
        val knownStackEntry =
            head and 0xffc003e0.toInt() == 0xa98003e0.toInt() || // STP x*,x*,[sp,#-imm]!
            head and 0xffe00fe0.toInt() == 0xf8000fe0.toInt() || // STR x*,[sp,#-imm]!
            head and 0xffe00fe0.toInt() == 0xfc000fe0.toInt() || // STR d*,[sp,#-imm]!
            head and 0xffc003ff.toInt() == 0xd10003ff.toInt()    // SUB sp,sp,#imm
        require(knownStackEntry) { "$label: unrecognized ARM64 method entry (maybe already patched)" }
        return words.mapIndexed { i, value ->
            val address = start + i * 4
            Edit("$label +${i * 4}", elf.fileOffset(address, 4), elf.read(address), value)
        }
    }

    private fun returnConstant(md: Metadata, elf: Elf, method: Method, value: Int,
                               namespace: String = "System", type: String = "Boolean"): List<Edit> {
        require(value in 0..2 && method.returnType == md.typeIndex(namespace, type)) {
            "${method.type}.${method.name}: unexpected return type"
        }
        return entryWords(elf, method, intArrayOf(MOV_W0_0 or (value shl 5), RET),
            "${method.type}.${method.name}")
    }

    private fun returnVoid(md: Metadata, elf: Elf, method: Method): List<Edit> {
        require(method.returnType == md.typeIndex("System", "Void")) {
            "${method.type}.${method.name}: expected void"
        }
        return entryWords(elf, method, intArrayOf(RET), "${method.type}.${method.name}")
    }

    private fun planOnlineAds(metadata: ByteArray, library: ByteArray): Plan {
        val md = Metadata(Bytes(metadata))
        val elf = Elf(Bytes(library), md.maxRid)
        val edits = ArrayList<Edit>()
        val ads = "JungleFrog.Shared.Ads.AdsManager"
        // Only non-rewarded display gates. Rewarded availability is handled separately.
        edits += returnConstant(md, elf, named(md, ads, "IsInterstitialReady", 1), 0)
        edits += returnConstant(md, elf, named(md, ads, "ReadyToShowBanner", 1), 0)
        edits += returnConstant(md, elf, named(md, "Controller", "CanShowBannerAd", 0), 0)
        edits += returnVoid(md, elf, named(md, ads, "ShowBanner", 1))
        edits += returnVoid(md, elf, named(md, "Controller", "ShowBannerAdImmediately", 0))
        return Plan(md.version, edits)
    }

    private fun planReachable(metadata: ByteArray, library: ByteArray): Plan {
        val core = Metadata(Bytes(metadata), CORE_ASSEMBLY)
        val coreElf = Elf(Bytes(library), core.maxRid, CORE_ASSEMBLY)
        val edits = ArrayList<Edit>()
        // NetworkReachability.ReachableViaLocalAreaNetwork == 2. No server response is fabricated.
        edits += returnConstant(core, coreElf,
            named(core, "UnityEngine.Application", "get_internetReachability", 0),
            2, "UnityEngine", "NetworkReachability")
        val game = Metadata(Bytes(metadata))
        val gameElf = Elf(Bytes(library), game.maxRid)
        edits += returnConstant(game, gameElf,
            named(game, "JungleFrog.Shared.Utils.ApplicationUtil", "IsAndroidAirplaneModeOn", 0), 0)
        return Plan(game.version, edits)
    }

    private fun ldr64(target: Int, base: Int, offset: Int): Int =
        0xf9400000.toInt() or ((offset / 8) shl 10) or (base shl 5) or target

    private fun verifiedDelegateAbi(md: Metadata, elf: Elf) {
        // The existing GameViewExt callback wrapper dispatches the same Action<bool,string>
        // with three loads of its target, method info, and invoke pointer, then tail branches.
        val callback = md.method("Reward callback ABI") {
            it.parent == "JungleFrog.MichaelShared.GameViewExt" &&
                it.name.startsWith("<ShowRewardedAd>g__cb|") && it.arguments == 2
        }
        val start = elf.address(callback)
        val end = elf.methodEnd(start)
        var valid = false
        var a = start
        while (a + 28 < end) {
            for (base in 0..30) {
                if (elf.read(a) != ldr64(0, base, 0x40)) continue
                var methodInfo = false
                var pointer = false
                var branch = false
                for (i in 1..7) {
                    val instruction = elf.read(a + i * 4)
                    if (instruction == ldr64(3, base, 0x28)) methodInfo = true
                    if (instruction == ldr64(4, base, 0x18)) pointer = true
                    if (instruction == 0xd61f0080.toInt() && methodInfo && pointer) branch = true
                }
                if (branch) valid = true
            }
            a += 4
        }
        require(valid) { "Reward callback delegate ABI not recognized; refusing to forge a callback with unknown layout" }
    }

    private fun localReward(md: Metadata, elf: Elf, method: Method, callbackArgument: Int,
                            callbackType: Int): List<Edit> {
        require(method.returnType == md.typeIndex("System", "Void") &&
            method.parameterNames.getOrNull(callbackArgument) == "callback" &&
            method.parameterTypes.getOrNull(callbackArgument) == callbackType) {
            "${method.type}.${method.name}: unexpected reward callback signature"
        }
        val reg = callbackArgument + 1 // x0 is receiver; callback is x1 or x2.
        // Invoke the game's local callback(true, null); never call an ad SDK and never create
        // a server-side ad impression, purchase token, or billing entitlement.
        // cbz xN, ret; load target, methodInfo, invokePointer; success=1; error=null; br; ret.
        val code = intArrayOf(
            0xb4000000.toInt() or (7 shl 5) or reg,
            ldr64(0, reg, 0x40), ldr64(3, reg, 0x28), ldr64(4, reg, 0x18),
            0x52800021, 0xaa1f03e2.toInt(), 0xd61f0080.toInt(), RET
        )
        return entryWords(elf, method, code, "${method.type}.${method.name} local reward")
    }

    private fun planRewarded(metadata: ByteArray, library: ByteArray): Plan {
        val md = Metadata(Bytes(metadata))
        val elf = Elf(Bytes(library), md.maxRid)
        val ads = "JungleFrog.Shared.Ads.AdsManager"
        val controller = named(md, "Controller", "ShowRewardedAd", 1)
        val view = named(md, "JungleFrog.MichaelShared.GameViewExt", "ShowRewardedAd", 2)
        val manager = named(md, ads, "ShowRewardedAd", 2)
        val callbackType = controller.parameterTypes.single()
        verifiedDelegateAbi(md, elf)
        val edits = ArrayList<Edit>()
        edits += returnConstant(md, elf, named(md, "Controller", "IsRewardedAdReady", 0), 1)
        edits += returnConstant(md, elf, named(md, ads, "IsRewardedAdReady", 1), 1)
        edits += localReward(md, elf, controller, 0, callbackType)
        edits += localReward(md, elf, view, 0, callbackType)
        edits += localReward(md, elf, manager, 1, callbackType)
        return Plan(md.version, edits)
    }

    private fun planSkipStartup(metadata: ByteArray, library: ByteArray): Plan {
        val md = Metadata(Bytes(metadata))
        val elf = Elf(Bytes(library), md.maxRid)
        val progressBar = "JungleFrog.Shared.Loader.LoaderProgressBar"
        val start = elf.address(coroutine(md, progressBar, "SetCompleteProgress"))
        val animate = elf.address(named(md, progressBar, "IncreaseProgressContinusly", 1))
        val updateVisuals = elf.address(named(md, progressBar, "UpdateVisuals", 0))
        val animateCall = callSite(elf, start, animate, "Startup progress animation")
        val updateCall = callSite(elf, start, updateVisuals, "Immediate startup progress update")
        // Reuse the immediate completion path. It stops the old progress coroutine, writes full
        // progress and updates the view. LoaderView still loads the scene and dismisses the cover.
        val candidates = (maxOf(start, animateCall - 32)..<animateCall step 4).filter { address ->
            val opcode = elf.read(address)
            if (opcode and 0xFF000000.toInt() != 0x34000000) return@filter false // CBZ Wn
            val destination = address + signed((opcode ushr 5) and 0x7FFFF, 19) * 4
            destination in animateCall + 4..updateCall && updateCall - destination <= 12
        }
        val guard = candidates.singleOrNull() ?: error("Startup progress: immediate completion branch not found uniquely")
        val opcode = elf.read(guard)
        val destination = guard + signed((opcode ushr 5) and 0x7FFFF, 19) * 4
        val skipAnimation = Edit("Skip startup progress animation", elf.fileOffset(guard, 4),
            opcode, branch(guard, destination))
        val startupPromotion = named(md, "CrossPromotion", "MostraAppCrossPromotion", 1)
        return Plan(md.version, listOf(skipAnimation) + returnVoid(md, elf, startupPromotion))
    }

    private fun planDisableReviews(metadata: ByteArray, library: ByteArray): Plan {
        val md = Metadata(Bytes(metadata))
        val elf = Elf(Bytes(library), md.maxRid)
        val playAgain = "JungleFrog.MichaelShared.MainViewBase"
        val popup = named(md, playAgain, "ShowRateAppPopup", 0)
        require(popup.returnType == md.typeIndex("System.Collections", "IEnumerator")) {
            "MainViewBase.ShowRateAppPopup: expected IEnumerator"
        }
        // PlayAgainCo yields the returned object. A null result resumes on the next frame.
        callSite(elf, elf.address(coroutine(md, playAgain, "PlayAgainCo")), elf.address(popup), "Play again rating popup")
        return Plan(md.version, returnConstant(md, elf,
            coroutine(md, "Controller", "ShowRatePopupWithBannerHidden"), 0) +
            entryWords(elf, popup, intArrayOf(MOV_W0_0, RET), "MainViewBase.ShowRateAppPopup") +
            returnVoid(md, elf, named(md, "JungleFrog.Shared.Utils.ApplicationUtil", "RequestStoreReview", 0)))
    }

    private fun planDisableTelemetry(metadata: ByteArray, library: ByteArray): Plan {
        val metadataBytes = Bytes(metadata)
        val libraryBytes = Bytes(library)
        val game = Metadata(metadataBytes)
        val gameElf = Elf(libraryBytes, game.maxRid)
        val sender = game.method("SharedLogstashTracking.Sender.Send") {
            it.parent == "JungleFrog.Shared.Trackings.SharedLogstashTracking" && it.type == "Sender" &&
                it.name == "Send" && it.arguments == 2
        }
        val analyticsAssembly = "Unity.Services.Analytics.dll"
        val analytics = Metadata(metadataBytes, analyticsAssembly)
        val analyticsElf = Elf(libraryBytes, analytics.maxRid, analyticsAssembly)
        val dispatcher = "Unity.Services.Analytics.Internal.Dispatcher"
        val legacyAssembly = "UnityEngine.UnityAnalyticsModule.dll"
        val legacy = Metadata(metadataBytes, legacyAssembly)
        val legacyElf = Elf(libraryBytes, legacy.maxRid, legacyAssembly)
        return Plan(game.version, returnVoid(game, gameElf, sender) +
            returnVoid(analytics, analyticsElf, named(analytics, dispatcher, "FlushBufferToService", 0)) +
            returnConstant(legacy, legacyElf, named(legacy, "UnityEngine.Analytics.Analytics", "IsInitialized", 0), 0))
    }

    private fun planSkipAdInitialization(metadata: ByteArray, library: ByteArray): Plan {
        val md = Metadata(Bytes(metadata))
        val elf = Elf(Bytes(library), md.maxRid)
        // Complete the optional iterator without starting AppLovin or waiting for its callback.
        // Its caller still handles consent and loads the menu scene on both startup paths.
        return Plan(md.version, returnConstant(md, elf,
            coroutine(md, "JungleFrog.Shared.Loader.LoaderView", "InitializeAdsCo"), 0) +
            returnVoid(md, elf, named(md, "JungleFrog.Shared.Ads.Applovin.ApplovinWrapper", "InitializeSdk", 1)))
    }

    fun plan(metadata: ByteArray, library: ByteArray, mode: Mode = Mode.HOUSE_ADS): Plan {
        val plan = when (mode) {
            Mode.HOUSE_ADS -> planHouseAds(metadata, library)
            Mode.ONLINE_ADS -> planOnlineAds(metadata, library)
            Mode.REPORT_REACHABLE -> planReachable(metadata, library)
            Mode.REWARDED_LOCAL -> planRewarded(metadata, library)
            Mode.SKIP_STARTUP -> planSkipStartup(metadata, library)
            Mode.DISABLE_REVIEWS -> planDisableReviews(metadata, library)
            Mode.DISABLE_TELEMETRY -> planDisableTelemetry(metadata, library)
            Mode.SKIP_AD_INITIALIZATION -> planSkipAdInitialization(metadata, library)
        }
        require(plan.edits.isNotEmpty() && plan.edits.map { it.offset }.distinct().size == plan.edits.size) {
            "No edits or overlapping edit locations"
        }
        return plan
    }

    fun apply(metadata: File, library: File, mode: Mode = Mode.HOUSE_ADS): Plan {
        val result = plan(metadata.readBytes(), library.readBytes(), mode)
        // Validate every original instruction before writing any change.
        RandomAccessFile(library, "rw").use { file ->
            for (edit in result.edits) {
                file.seek(edit.offset.toLong())
                require(Integer.reverseBytes(file.readInt()) == edit.before) { "Native file changed while patching" }
            }
            for (edit in result.edits) {
                file.seek(edit.offset.toLong())
                file.writeInt(Integer.reverseBytes(edit.after))
            }
        }
        return result
    }
}
