package app.plexseek.patches.plex.buffering

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intSliderOption
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import app.plexseek.patches.shared.Constants.COMPATIBILITY_PLEX
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import java.util.logging.Logger

private const val EXTENSION_CLASS = "Lapp/plexseek/extension/PlexBuffers;"

// Values Plex hardcodes in LoadControl.shouldStartPlayback() (2026.23.1 and 2026.24.1).
private const val STOCK_START_BUFFER_MS = 2500L
private const val STOCK_REBUFFER_MS = 5000L

private const val NATIVE_LIBRARY_NAME = "/libPlexVideoNext.so"

private val logger = Logger.getLogger("FasterSeekBufferingPatch")

@Suppress("unused")
val fasterSeekBufferingPatch = patch(
    name = "Faster seek buffering",
    description = "Starts playback sooner after a seek, and sizes the player's buffers and its read-ahead " +
        "cache from the memory that is free, in both directions, so more seeks need no network.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLEX)

    extendWith("extensions/plexseek.mpe")

    val startBufferMs by intSliderOption(
        key = "startBufferMs",
        min = 100,
        max = 2500,
        default = 500,
        step = 100,
        title = "Buffer before playback starts (ms)",
        description = "How much media must be buffered after a seek or at the start before playback begins. " +
            "Plex uses 2500. Lower starts faster, too low can cause a stall right after the seek on a slow link."
    )

    val rebufferMs by intSliderOption(
        key = "rebufferMs",
        min = 1000,
        max = 5000,
        default = 3000,
        step = 500,
        title = "Buffer after a stall (ms)",
        description = "How much media must be buffered before playback resumes after it ran out of data. " +
            "Plex uses 5000."
    )

    val seekPrefillMb by intSliderOption(
        key = "seekPrefillMb",
        min = 0,
        max = 15,
        default = 1,
        step = 1,
        title = "Read-ahead cache prefill after a seek (MiB)",
        description = "After a seek the read-ahead cache holds back the first read until this much is " +
            "downloaded, for up to 2 seconds. Plex uses 15 on most devices. Only the new player."
    )

    val demuxCacheMb by intSliderOption(
        key = "demuxCacheMb",
        min = 64,
        max = 512,
        default = 192,
        step = 32,
        title = "Largest read-ahead cache (MiB)",
        description = "Size of the read-ahead cache when plenty of memory is free. Half of it is used when " +
            "less is free, and Plex's own 50 MiB when memory is short. Plex uses 50 at most. " +
            "Only the new player."
    )

    val demuxCacheBackPercent by intSliderOption(
        key = "demuxCacheBackPercent",
        min = 10,
        max = 60,
        default = 40,
        step = 5,
        title = "Read-ahead cache kept for seeking back (%)",
        description = "Share of the read-ahead cache that keeps data behind the playback position. " +
            "The rest is read ahead. Plex uses 30."
    )

    val backBufferSeconds by intSliderOption(
        key = "backBufferSeconds",
        min = 0,
        max = 120,
        default = 60,
        step = 10,
        title = "Back buffer (seconds)",
        description = "Longest stretch of already played media kept decoded-ready, so a jump back inside it " +
            "is instant. It never takes more than a third of the player's buffer, so it is shorter on " +
            "high bitrates. Plex keeps none. 0 leaves Plex's behaviour."
    )

    val targetSeconds by intSliderOption(
        key = "targetSeconds",
        min = 60,
        max = 600,
        default = 180,
        step = 30,
        title = "Forward buffer goal (seconds)",
        description = "How much media the player tries to hold when memory allows. Plex aims for 120 " +
            "and stops at 140 MiB."
    )

    val maxSampleBufferMb by intSliderOption(
        key = "maxSampleBufferMb",
        min = 128,
        max = 768,
        default = 384,
        step = 32,
        title = "Largest player buffer (MiB)",
        description = "Upper limit of the player's buffer of demuxed media. It is also limited to half of " +
            "the free app heap. Plex stops at 140."
    )

    val ramReserveMb by intSliderOption(
        key = "ramReserveMb",
        min = 200,
        max = 1000,
        default = 400,
        step = 50,
        title = "Memory left free (MiB)",
        description = "Free memory that is never used for buffers. Buffers get a share of what is free above it."
    )

    val ramSharePercent by intSliderOption(
        key = "ramSharePercent",
        min = 20,
        max = 80,
        default = 50,
        step = 5,
        title = "Share of free memory for buffers (%)",
        description = "Share of the free memory above the reserve that the read-ahead cache and the " +
            "player's buffer may use together."
    )

    val ioChunkKb by intSliderOption(
        key = "ioChunkKb",
        min = 8,
        max = 1024,
        default = 256,
        step = 8,
        title = "Network to demuxer transfer size (KiB)",
        description = "Data moves from the network into the demuxer in pieces of this size, each with a " +
            "hand-over between two threads. Plex uses 8."
    )

    execute {
        fun setExtensionOption(name: String, value: Int) = Fingerprint(
            definingClass = EXTENSION_CLASS,
            name = name,
            returnType = "I",
        ).method.returnEarly(value)

        setExtensionOption("optReserveMb", ramReserveMb!!)
        setExtensionOption("optRamSharePercent", ramSharePercent!!)
        setExtensionOption("optMaxSampleBufferMb", maxSampleBufferMb!!)
        setExtensionOption("optTargetSeconds", targetSeconds!!)
        setExtensionOption("optBackBufferMaxMs", backBufferSeconds!! * 1000)

        // The load controls of the legacy and the "next" player.
        PlexLoadControlShouldContinueLoadingFingerprint.matchAll().forEach { match ->
            val loadControl = match.classDef
            val shouldContinueLoading = match.originalMethod
            val parametersType = shouldContinueLoading.parameterTypes.single().toString()

            // shouldStartPlayback(Parameters) is the only other boolean method taking Parameters.
            val shouldStartPlayback = loadControl.methods.singleOrNull {
                it.returnType == "Z" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(parametersType) &&
                    it.name != shouldContinueLoading.name
            } ?: throw PatchException("${loadControl.type}: shouldStartPlayback not found")

            val replacedStart = shouldStartPlayback.replaceLiteral(STOCK_START_BUFFER_MS, startBufferMs!!.toLong())
            val replacedResume = shouldStartPlayback.replaceLiteral(STOCK_REBUFFER_MS, rebufferMs!!.toLong())
            if (replacedStart == 0 || replacedResume == 0) {
                throw PatchException(
                    "${loadControl.type}: buffer thresholds not found " +
                        "(start: $replacedStart, rebuffer: $replacedResume)"
                )
            }

            val fields = loadControl.hookTargetBufferBytes()
            if (backBufferSeconds!! > 0) loadControl.enableBackBuffer(fields)
        }

        // The tier of the native demuxer cache, chosen when a media source is created.
        DemuxCacheTierFingerprint.match().let { match ->
            val method = match.method
            val instructions = method.implementation!!.instructions
            val storeIndex = (match.instructionMatches.first().index downTo 0).firstOrNull { index ->
                val instruction = instructions[index]
                instruction.opcode == Opcode.IPUT &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).type == "I"
            } ?: throw PatchException("Demuxer cache tier store not found")

            val store = instructions[storeIndex] as TwoRegisterInstruction
            val field = (store as ReferenceInstruction).reference as FieldReference

            // Store the tier again after the original store, so no jump into the original is missed.
            method.addInstructions(
                storeIndex + 1,
                """
                    invoke-static/range { v${store.registerA} .. v${store.registerA} }, $EXTENSION_CLASS->demuxCacheTier(I)I
                    move-result v${store.registerA}
                    iput v${store.registerA}, v${store.registerB}, $field
                """
            )
        }

        // The transfer buffer between the data source and the native demuxer.
        val ioChunkBytes = ioChunkKb!! * 1024L
        if (ioChunkBytes != STOCK_IO_CHUNK_BYTES.toLong()) {
            val methods = IoChunkBindingFingerprint.matchAll().map { it.method } +
                IoChunkExtractorReadFingerprint.matchAll().map { it.method }
            val replaced = methods.sumOf { it.replaceLiteral(STOCK_IO_CHUNK_BYTES.toLong(), ioChunkBytes) }
            // Per player: the direct buffer, the byte array and the clamp in the read loop.
            if (replaced % 3 != 0 || replaced == 0) {
                throw PatchException("Unexpected number of transfer buffer sizes: $replaced")
            }
        }

        // The size table of the native demuxer cache.
        val large = demuxCacheMb!! * MIB
        val medium = maxOf(large / 2, 64 * MIB)
        fun tier(capacity: Long, readAheadSeek: Long): DemuxCacheTier {
            val reserve = capacity * demuxCacheBackPercent!! / 100
            val ahead = capacity - reserve
            return DemuxCacheTier(
                capacity = capacity,
                reserve = reserve,
                // The ring keeps 4 MiB of slack while it is resized.
                prefill = minOf(seekPrefillMb!! * MIB, ahead - 4 * MIB),
                readAheadSeek = minOf(readAheadSeek, ahead / 2),
            )
        }

        val tiers = listOf(
            tier(large, 16 * MIB),
            tier(medium, 12 * MIB),
            // With little memory free the cache keeps Plex's largest size, only the prefill changes.
            STOCK_DEMUX_CACHE_TIERS[0].let { it.copy(prefill = minOf(seekPrefillMb!! * MIB, it.prefill)) },
        )

        val libraries = listApkEntries("lib/").filter { it.endsWith(NATIVE_LIBRARY_NAME) }
        libraries.forEach { entry ->
            // Native libraries stay in the archive until a patch asks for them.
            val file = resourceFile(entry)
            val patched = file.readBytes().withDemuxCacheTiers(tiers)
                ?: throw PatchException("$entry: the demuxer cache size table was not found")
            file.writeBytes(patched)
        }

        if (libraries.isEmpty()) {
            // A base APK without its ABI split: the Java side still works with Plex's cache sizes.
            logger.warning(
                "No lib/*$NATIVE_LIBRARY_NAME in this APK, the read-ahead cache keeps Plex's sizes. " +
                    "Patch the full split set (APKM/XAPK) to change them."
            )
        } else {
            setExtensionOption("optDemuxCacheLargeMb", (tiers[0].capacity / MIB).toInt())
            setExtensionOption("optDemuxCacheMediumMb", (tiers[1].capacity / MIB).toInt())
            setExtensionOption("optDemuxCacheSmallMb", (tiers[2].capacity / MIB).toInt())
        }
    }
}

/**
 * Replaces every `const` loading [from] with one loading [to], keeping the register and width.
 *
 * @return The number of instructions replaced.
 */
private fun MutableMethod.replaceLiteral(from: Long, to: Long): Int {
    val indices = implementation!!.instructions.withIndex().filter { (_, instruction) ->
        instruction is WideLiteralInstruction && instruction.wideLiteral == from &&
            instruction.opcode in CONST_OPCODES
    }.map { it.index }

    indices.forEach { index ->
        val instruction = implementation!!.instructions[index]
        val register = (instruction as OneRegisterInstruction).registerA
        val wide = instruction.opcode in WIDE_CONST_OPCODES
        replaceInstruction(
            index,
            if (wide) "const-wide v$register, ${to}L" else "const v$register, $to"
        )
    }
    return indices.size
}

private val WIDE_CONST_OPCODES = setOf(Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE)
private val CONST_OPCODES = WIDE_CONST_OPCODES + setOf(Opcode.CONST_16, Opcode.CONST)
private val NARROW_CONST_OPCODES = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)

/** The fields of a load control the hooks read. */
private class LoadControlFields(val bitrateKbps: FieldReference, val targetBufferBytes: FieldReference)

private fun Method.isTargetBufferCalculationCall(type: String, index: Int): Boolean {
    val reference = (implementation!!.instructions.elementAt(index) as? ReferenceInstruction)
        ?.reference as? MethodReference ?: return false
    return reference.definingClass == type && reference.returnType == "J" &&
        reference.parameterTypes.map(CharSequence::toString) == listOf("I", "Z")
}

/**
 * Passes every result of `calculateTargetBufferBytes(bitrateKbps, log)` through the extension,
 * which sizes the buffer from free memory instead of the memory class of the device.
 *
 * @return The bitrate and target bytes fields, found at the call in `onTracksSelected`.
 */
private fun MutableClass.hookTargetBufferBytes(): LoadControlFields {
    var fields: LoadControlFields? = null
    var hooked = 0

    methods.filter { it.implementation != null }.forEach { method ->
        val instructions = method.implementation!!.instructions
        val callIndices = instructions.indices.filter { method.isTargetBufferCalculationCall(type, it) }

        // onTracksSelected(Parameters, TrackGroupArray, ExoTrackSelection[]) does:
        //   targetBufferBytes = calculateTargetBufferBytes(bitrateKbps, true)
        if (method.returnType == "V" && method.parameterTypes.size == 3 && callIndices.isNotEmpty()) {
            val callIndex = callIndices.first()
            fun fieldAt(index: Int, opcode: Opcode, fieldType: String): FieldReference? {
                val instruction = instructions.getOrNull(index) ?: return null
                if (instruction.opcode != opcode) return null
                val reference = (instruction as ReferenceInstruction).reference as FieldReference
                return reference.takeIf { it.definingClass == type && it.type == fieldType }
            }
            val bitrate = (callIndex - 1 downTo 0).firstNotNullOfOrNull { fieldAt(it, Opcode.IGET, "I") }
            val target = (callIndex + 1 until instructions.size)
                .firstNotNullOfOrNull { fieldAt(it, Opcode.IPUT_WIDE, "J") }
            if (bitrate != null && target != null) fields = LoadControlFields(bitrate, target)
        }

        // Later indices first, so earlier ones stay valid.
        callIndices.sortedDescending().forEach { callIndex ->
            val call = instructions[callIndex] as? FiveRegisterInstruction
                ?: throw PatchException("$type.${method.name}: unexpected call form")
            val result = instructions[callIndex + 1]
            if (result.opcode != Opcode.MOVE_RESULT_WIDE) {
                throw PatchException("$type.${method.name}: result of the target buffer calculation is not used")
            }
            val resultRegister = (result as OneRegisterInstruction).registerA
            // invoke-virtual { this, bitrateKbps, log }
            val bitrateRegister = call.registerD

            method.addInstructions(
                callIndex + 2,
                """
                    invoke-static/range { v$resultRegister .. v${resultRegister + 1} }, $EXTENSION_CLASS->targetBufferBytes(J)J
                    move-result-wide v$resultRegister
                """
            )
            // Before the call, and reachable by jumps to it: the result may overwrite the bitrate register.
            method.addInstructionsAtControlFlowLabel(
                callIndex,
                "invoke-static/range { v$bitrateRegister .. v$bitrateRegister }, $EXTENSION_CLASS->setBitrate(I)V"
            )
            hooked++
        }
    }

    if (hooked == 0) throw PatchException("$type: target buffer calculation not found")
    return fields ?: throw PatchException("$type: bitrate and target buffer fields not found")
}

/**
 * Makes `getBackBufferDurationUs()` return a bitrate aware duration instead of 0, and
 * `retainBackBufferFromKeyframe()` return true so a seek into the back buffer can decode.
 */
private fun MutableClass.enableBackBuffer(fields: LoadControlFields) {
    // getBackBufferDurationUs(PlayerId) and retainBackBufferFromKeyframe(PlayerId): Plex keeps no
    // back buffer, so they are the only one-parameter methods that just return 0L and false.
    val getBackBufferDurationUs = methods.singleOrNull { it.returnsConstant("J", 0) }
        ?: throw PatchException("$type: getBackBufferDurationUs (a method returning 0L) not found")
    val playerIdType = getBackBufferDurationUs.parameterTypes.single().toString()
    val retainBackBufferFromKeyframe = methods.singleOrNull {
        it.returnsConstant("Z", 0) && it.parameterTypes.single().toString() == playerIdType
    } ?: throw PatchException("$type: retainBackBufferFromKeyframe (a method returning false) not found")

    // The new bodies use registers of their own below the parameters, and the methods are rebuilt
    // with exactly that many. Plex 2026.23.1 compiled the stock getters with two spare registers,
    // 2026.24.1 with none (`const-wide/16 p0, 0x0` over `this` and the parameter).
    replaceMethodBody(
        getBackBufferDurationUs,
        locals = 3,
        """
            iget v0, p0, ${fields.bitrateKbps}
            iget-wide v1, p0, ${fields.targetBufferBytes}
            invoke-static { v1, v2, v0 }, $EXTENSION_CLASS->backBufferUs(JI)J
            move-result-wide v0
            return-wide v0
        """
    )

    replaceMethodBody(
        retainBackBufferFromKeyframe,
        locals = 1,
        """
            const/4 v0, 0x1
            return v0
        """
    )
}

/**
 * True for a method of one parameter whose whole body returns [value]: a `const` into a register
 * and a `return` of it, the wide forms for `long`. Which register differs between builds.
 */
private fun Method.returnsConstant(returnType: String, value: Long): Boolean {
    if (this.returnType != returnType || parameterTypes.size != 1) return false
    val instructions = implementation?.instructions?.toList() ?: return false
    if (instructions.size != 2) return false

    val (load, result) = instructions
    val wide = returnType == "J" || returnType == "D"
    if (load.opcode !in (if (wide) WIDE_CONST_OPCODES else NARROW_CONST_OPCODES)) return false
    if (result.opcode != (if (wide) Opcode.RETURN_WIDE else Opcode.RETURN)) return false
    return (load as WideLiteralInstruction).wideLiteral == value &&
        (load as OneRegisterInstruction).registerA == (result as OneRegisterInstruction).registerA
}

/**
 * Replaces [method] of this class with a copy whose whole body is [smali].
 *
 * The copy has [locals] registers (v0 to v<locals - 1>) followed by the parameter registers, so
 * the body does not depend on how many registers the compiler gave the original.
 */
private fun MutableClass.replaceMethodBody(method: MutableMethod, locals: Int, smali: String) {
    val replacement = ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        ImmutableMethodImplementation(
            locals + method.numberOfParameterRegisters,
            emptyList<Instruction>(),
            null,
            null
        ),
    ).toMutable()
    replacement.addInstructions(0, smali)

    // A class holds one method per signature, so the original goes before its copy is added.
    if (!methods.remove(method) || !methods.add(replacement)) {
        throw PatchException("$type: could not replace ${method.name}")
    }
}
