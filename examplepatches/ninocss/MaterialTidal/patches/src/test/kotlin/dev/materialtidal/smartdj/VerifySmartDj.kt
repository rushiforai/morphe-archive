package dev.materialtidal.smartdj

import java.io.File
import java.net.URLClassLoader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

fun main(args: Array<String>) {
    require(args.isNotEmpty()) { "Usage: VerifySmartDjKt <extensionsTidalClassesDir>" }
    val classesDir = File(args[0])
    require(classesDir.isDirectory) { "Missing compiled extension classes dir: $classesDir" }

    val loader = URLClassLoader(arrayOf(classesDir.toURI().toURL()), object {}.javaClass.classLoader)

    testHarmonicCompatibilityAndSerialization(loader)
    testAudioAnalyzerSilenceAndBpm(loader)
    testAudioAnalyzerCamelotKeys(loader)
    testTransitionPlannerAndCurves(loader)
    testDspPcmFormatsRoundTrip(loader)
    testDspBassSwapAttenuation(loader)
    testDspVocalIsolationMidSide(loader)
    testDspEchoOutAndLimiter(loader)
    testSmartDjConfigAndPrefsOverrides(loader)

    println("ALL SMART DJ UNIT TESTS PASSED.")
}

private fun testHarmonicCompatibilityAndSerialization(loader: ClassLoader) {
    val profileCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjTrackProfile")
    val ctor = profileCls.constructors.first()
    val compat = profileCls.getMethod("computeHarmonicCompatibility", profileCls, profileCls)
    val toBytes = profileCls.getMethod("toBytes")
    val fromBytes = profileCls.getMethod("fromBytes", ByteArray::class.java)
    val formatCamelot = profileCls.getMethod("formatCamelot", Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)

    check(formatCamelot.invoke(null, 8, true) == "8B")
    check(formatCamelot.invoke(null, 8, false) == "8A")
    check(formatCamelot.invoke(null, 0, true) == "—")

    fun makeProfile(id: String, camNum: Int, maj: Boolean, conf: Float = 0.85f): Any = ctor.newInstance(
        id, 124f, 0.9f, 500L, 180000L, camNum, maj, conf,
        200L, 1200L, 0.55f, 0.50f, 0.45f, 0.40f, 0.25f, 200000L, false,
    )

    val p8A = makeProfile("t1", 8, false)
    val p9A = makeProfile("t2", 9, false)
    val p8B = makeProfile("t3", 8, true)
    val p2B = makeProfile("t4", 2, true)
    val pUnknown = makeProfile("t5", 0, true, 0.0f)

    check(abs((compat.invoke(null, p8A, p8A) as Float) - 1.0f) < 1e-4f)
    check((compat.invoke(null, p8A, p9A) as Float) >= 0.85f)
    check((compat.invoke(null, p8A, p8B) as Float) >= 0.85f)
    check((compat.invoke(null, p8A, p2B) as Float) <= 0.30f)
    check(abs((compat.invoke(null, p8A, pUnknown) as Float) - 0.5f) < 1e-4f)

    // Round-trip binary cache serialization
    val bytes = toBytes.invoke(p8B) as ByteArray
    val restored = fromBytes.invoke(null, bytes)
    check(restored != null) { "Expected non-null restored profile" }
    check(profileCls.getField("trackId").get(restored) == "t3")
    check(profileCls.getField("camelotNumber").getInt(restored) == 8)
    check(profileCls.getField("camelotMajor").getBoolean(restored))
    check(fromBytes.invoke(null, byteArrayOf(1, 2, 3, 4)) == null)
}

private fun testAudioAnalyzerSilenceAndBpm(loader: ClassLoader) {
    val analyzerCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjAudioAnalyzer")
    val introMethod = analyzerCls.getMethod(
        "analyzeIntroWindow",
        FloatArray::class.java,
        FloatArray::class.java,
        Int::class.javaPrimitiveType,
        Boolean::class.javaPrimitiveType,
    )
    val outroMethod = analyzerCls.getMethod(
        "analyzeOutroWindow",
        FloatArray::class.java,
        FloatArray::class.java,
        Int::class.javaPrimitiveType,
        Long::class.javaPrimitiveType,
        Boolean::class.javaPrimitiveType,
    )

    val sr = 22050
    val introSec = 10
    val leadSilence = (1.5 * sr).toInt()
    val introLen = introSec * sr
    val introL = FloatArray(introLen)
    val introR = FloatArray(introLen)
    val beatSamples = sr * 60.0 / 128.0 // 128 BPM

    for (i in leadSilence until introLen) {
        val posInBeat = (i - leadSilence) % beatSamples
        val env = exp(-posInBeat / (sr * 0.045))
        val kick = (0.75 * env * sin(2.0 * PI * 68.0 * (posInBeat / sr))).toFloat()
        introL[i] = kick
        introR[i] = kick
    }

    val introRes = introMethod.invoke(null, introL, introR, sr, true)
    val resCls = introRes.javaClass
    val introCueMs = resCls.getField("cueOrTrimMs").getLong(introRes)
    val bpm = resCls.getField("bpm").getFloat(introRes)
    val bass = resCls.getField("bassEnergy").getFloat(introRes)

    check(introCueMs in 1350L..1600L) { "Expected introCueMs ~1440ms, got $introCueMs" }
    check(bpm in 125f..131f) { "Expected BPM ~128 ± 3, got $bpm" }
    check(bass > 0.45f) { "Expected strong bass energy for kick track, got $bass" }

    // Outro with 2.0 s trailing silence
    val outroLen = 8 * sr
    val trailSilence = (2.0 * sr).toInt()
    val outroL = FloatArray(outroLen)
    val outroR = FloatArray(outroLen)
    for (i in 0 until (outroLen - trailSilence)) {
        val posInBeat = i % beatSamples
        val env = exp(-posInBeat / (sr * 0.045))
        val kick = (0.70 * env * sin(2.0 * PI * 68.0 * (posInBeat / sr))).toFloat()
        outroL[i] = kick
        outroR[i] = kick
    }

    val outroRes = outroMethod.invoke(null, outroL, outroR, sr, 120_000L, false)
    val outroTrimMs = resCls.getField("cueOrTrimMs").getLong(outroRes)
    check(outroTrimMs in 1850L..2400L) { "Expected outroTrimMs ~2000ms (plus kick decay tail), got $outroTrimMs" }
}

private fun testAudioAnalyzerCamelotKeys(loader: ClassLoader) {
    val analyzerCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjAudioAnalyzer")
    val introMethod = analyzerCls.getMethod(
        "analyzeIntroWindow",
        FloatArray::class.java,
        FloatArray::class.java,
        Int::class.javaPrimitiveType,
        Boolean::class.javaPrimitiveType,
    )

    val sr = 22050
    val len = sr * 4

    fun synthesizeChord(freqs: DoubleArray): Pair<FloatArray, FloatArray> {
        val l = FloatArray(len)
        val r = FloatArray(len)
        for (i in 0 until len) {
            val t = i.toDouble() / sr
            var acc = 0.0
            for (f in freqs) {
                acc += sin(2.0 * PI * f * t)
            }
            val s = (acc / freqs.size * 0.65).toFloat()
            l[i] = s
            r[i] = s
        }
        return l to r
    }

    // C Major triad: C4, E4, G4 -> Camelot 8B
    val (cmL, cmR) = synthesizeChord(doubleArrayOf(261.63, 329.63, 392.00))
    val cmRes = introMethod.invoke(null, cmL, cmR, sr, true)
    val resCls = cmRes.javaClass
    val cmCam = resCls.getField("camelotNumber").getInt(cmRes)
    val cmMaj = resCls.getField("camelotMajor").getBoolean(cmRes)
    val cmConf = resCls.getField("keyConfidence").getFloat(cmRes)
    check(cmCam == 8 && cmMaj && cmConf > 0.35f) {
        "Expected C major (8B) with high confidence, got num=$cmCam maj=$cmMaj conf=$cmConf"
    }

    // A Minor triad: A3, C4, E4 -> Camelot 8A
    val (amL, amR) = synthesizeChord(doubleArrayOf(220.00, 261.63, 329.63))
    val amRes = introMethod.invoke(null, amL, amR, sr, true)
    val amCam = resCls.getField("camelotNumber").getInt(amRes)
    val amMaj = resCls.getField("camelotMajor").getBoolean(amRes)
    check(amCam == 8 && !amMaj) {
        "Expected A minor (8A), got num=$amCam maj=$amMaj"
    }
}

private fun testTransitionPlannerAndCurves(loader: ClassLoader) {
    val profileCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjTrackProfile")
    val plannerCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjTransitionPlanner")
    val pCtor = profileCls.constructors.first()

    val buildPlan = plannerCls.getMethod(
        "buildPlan",
        profileCls, profileCls,
        Float::class.javaPrimitiveType, Float::class.javaPrimitiveType,
        Int::class.javaPrimitiveType, Int::class.javaPrimitiveType,
        Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType,
        Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType,
        Int::class.javaPrimitiveType,
    )
    val planCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjTransitionPlanner\$TransitionPlan")
    val outGain = plannerCls.getMethod("computeOutGain", planCls, Float::class.javaPrimitiveType, Float::class.javaPrimitiveType)
    val inGain = plannerCls.getMethod("computeInGain", planCls, Float::class.javaPrimitiveType, Float::class.javaPrimitiveType)
    val speedAt = plannerCls.getMethod("computeIncomingSpeedAt", planCls, Float::class.javaPrimitiveType)

    // 1. Compatible club tracks (124 BPM 8A -> 126 BPM 9A) -> STYLE_BASS_SWAP + tempo sync
    val clubA = pCtor.newInstance("a", 124f, 0.9f, 500L, 190000L, 8, false, 0.85f, 100L, 1200L, 0.65f, 0.55f, 0.3f, 0.3f, 0.3f, 200000L, false)
    val clubB = pCtor.newInstance("b", 126f, 0.9f, 400L, 190000L, 9, false, 0.85f, 450L, 1000L, 0.60f, 0.62f, 0.3f, 0.3f, 0.3f, 200000L, false)
    val clubPlan = buildPlan.invoke(null, clubA, clubB, 0.6f, 0.3f, 0, 8, true, true, true, true, 0)
    val clubStyle = planCls.getField("resolvedStyle").getInt(clubPlan)
    val clubDur = planCls.getField("effectiveDurationMs").getLong(clubPlan)
    val clubSpeed = planCls.getField("initialIncomingSpeed").getFloat(clubPlan)
    check(clubStyle == 1) { "Expected STYLE_BASS_SWAP (1) for compatible club tracks, got $clubStyle" }
    check(clubDur >= 7500L) { "Expected long blend >= 7500ms, got $clubDur" }
    check(abs(clubSpeed - (124f / 126f)) < 0.01f) { "Expected tempo sync ~0.984x, got $clubSpeed" }
    check(abs((speedAt.invoke(null, clubPlan, 0.2f) as Float) - clubSpeed) < 1e-4f)
    check(abs((speedAt.invoke(null, clubPlan, 1.0f) as Float) - 1.0f) < 1e-4f)

    // 2. Clashing tracks (85 BPM 2A -> 142 BPM 8B) -> STYLE_ECHO_OUT, short duration, no tempo stretch
    val clashA = pCtor.newInstance("c", 85f, 0.9f, 500L, 190000L, 2, false, 0.85f, 0L, 0L, 0.45f, 0.45f, 0.5f, 0.5f, 0.25f, 200000L, false)
    val clashB = pCtor.newInstance("d", 142f, 0.9f, 500L, 190000L, 8, true, 0.85f, 0L, 0L, 0.50f, 0.50f, 0.5f, 0.5f, 0.25f, 200000L, false)
    val clashPlan = buildPlan.invoke(null, clashA, clashB, 0.45f, 0.25f, 0, 8, true, true, true, true, 1)
    val clashStyle = planCls.getField("resolvedStyle").getInt(clashPlan)
    val clashDur = planCls.getField("effectiveDurationMs").getLong(clashPlan)
    val clashSpeed = planCls.getField("initialIncomingSpeed").getFloat(clashPlan)
    val clashVocal = planCls.getField("vocalDuckDepth").getFloat(clashPlan)
    check(clashStyle == 3) { "Expected STYLE_ECHO_OUT (3) for clashing tracks, got $clashStyle" }
    check(clashDur <= 5500L) { "Expected short Echo-Out <= 5500ms, got $clashDur" }
    check(abs(clashSpeed - 1.0f) < 1e-4f) { "Expected no tempo stretch for huge BPM mismatch, got $clashSpeed" }
    check(clashVocal >= 0.80f) { "Expected vocal ducking >= 0.80 when both vocal tracks overlap, got $clashVocal" }

    // 3. Dry gain curves: boundary exactness, NaN safety, monotonicity, ReplayGain scaling
    for (style in listOf(1, 2, 3)) {
        val p = buildPlan.invoke(null, null, null, 0.5f, 0.3f, style, 8, true, false, false, false, 0)
        check(abs((outGain.invoke(null, p, 0f, 1f) as Float) - 1f) < 1e-5f)
        check(abs((outGain.invoke(null, p, 1f, 1f) as Float) - 0f) < 1e-5f)
        check(abs((inGain.invoke(null, p, 0f, 1f) as Float) - 0f) < 1e-5f)
        check(abs((inGain.invoke(null, p, 1f, 1f) as Float) - 1f) < 1e-5f)
        check(abs((outGain.invoke(null, p, Float.NaN, 0.7f) as Float) - 0.7f) < 1e-5f)
        check(abs((inGain.invoke(null, p, Float.NaN, 0.7f) as Float) - 0f) < 1e-5f)

        var prevOut = 1f
        var prevIn = 0f
        for (s in 0..50) {
            val t = s / 50f
            val curOut = outGain.invoke(null, p, t, 1f) as Float
            val curIn = inGain.invoke(null, p, t, 1f) as Float
            check(curOut <= prevOut + 1e-5f) { "Non-monotonic outGain for style=$style at t=$t" }
            check(curIn >= prevIn - 1e-5f) { "Non-monotonic inGain for style=$style at t=$t" }
            prevOut = curOut
            prevIn = curIn
        }
        val scaled = outGain.invoke(null, p, 0.3f, 0.5f) as Float
        val full = outGain.invoke(null, p, 0.3f, 1.0f) as Float
        check(abs(scaled - full * 0.5f) < 1e-5f)
    }
}

private fun testDspPcmFormatsRoundTrip(loader: ClassLoader) {
    val dspCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor")
    val stateCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor\$DeckDspState")
    val paramsCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor\$DspParams")
    val process = dspCls.getMethod(
        "processBuffer",
        stateCls, ByteBuffer::class.java,
        Int::class.javaPrimitiveType, Int::class.javaPrimitiveType,
        Int::class.javaPrimitiveType, paramsCls,
    )

    val sr = 44100
    val frames = 2048
    val encodings = listOf(2 to 2, 4 to 4, 0x20000000 to 3, 0x30000000 to 4)
    for ((enc, bps) in encodings) {
        val state = stateCls.getDeclaredConstructor().newInstance()
        val params = paramsCls.getDeclaredConstructor().newInstance()
        paramsCls.getField("bypass").setBoolean(params, false)
        paramsCls.getField("role").setInt(params, 1)
        paramsCls.getField("bassGain").setFloat(params, 1.0f)
        paramsCls.getField("midHighGain").setFloat(params, 1.0f)

        val buf = ByteBuffer.allocateDirect(frames * 2 * bps).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until frames) {
            val s = (0.4 * sin(2.0 * PI * 440.0 * i / sr)).toFloat()
            for (ch in 0..1) {
                when (enc) {
                    2 -> buf.putShort((s * 32767f).toInt().toShort())
                    4 -> buf.putFloat(s)
                    0x20000000 -> {
                        val v = (s * 8388607f).toInt()
                        buf.put((v and 0xFF).toByte())
                        buf.put(((v shr 8) and 0xFF).toByte())
                        buf.put(((v shr 16) and 0xFF).toByte())
                    }
                    0x30000000 -> buf.putInt((s * 2147483647.0).toInt())
                }
            }
        }
        buf.flip()
        val expectedBytes = buf.remaining()
        val out = process.invoke(null, state, buf, enc, sr, 2, params) as ByteBuffer
        check(out.remaining() == expectedBytes) { "Encoding $enc byte length mismatch: ${out.remaining()} vs $expectedBytes" }
    }
}

private fun testDspBassSwapAttenuation(loader: ClassLoader) {
    val dspCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor")
    val stateCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor\$DeckDspState")
    val paramsCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor\$DspParams")
    val process = dspCls.getMethod(
        "processBuffer",
        stateCls, ByteBuffer::class.java,
        Int::class.javaPrimitiveType, Int::class.javaPrimitiveType,
        Int::class.javaPrimitiveType, paramsCls,
    )

    fun measureGainDb(freqHz: Double): Double {
        val sr = 44100
        val frames = 16384
        val state = stateCls.getDeclaredConstructor().newInstance()
        val params = paramsCls.getDeclaredConstructor().newInstance()
        paramsCls.getField("bypass").setBoolean(params, false)
        paramsCls.getField("role").setInt(params, 1)
        paramsCls.getField("bassCrossoverHz").setFloat(params, 185f)
        paramsCls.getField("bassGain").setFloat(params, 0.0f)
        paramsCls.getField("midHighGain").setFloat(params, 1.0f)

        // Warm up parameter smoothing with one buffer so steady-state bassGain=0.0 is measured
        val warm = ByteBuffer.allocateDirect(2048 * 2 * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until 2048) {
            val s = (0.5 * sin(2.0 * PI * freqHz * i / sr)).toFloat()
            warm.putFloat(s)
            warm.putFloat(s)
        }
        warm.flip()
        process.invoke(null, state, warm, 4, sr, 2, params)

        val buf = ByteBuffer.allocateDirect(frames * 2 * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until frames) {
            val s = (0.5 * sin(2.0 * PI * freqHz * i / sr)).toFloat()
            buf.putFloat(s)
            buf.putFloat(s)
        }
        buf.flip()
        val out = process.invoke(null, state, buf, 4, sr, 2, params) as ByteBuffer
        var inSq = 0.0
        var outSq = 0.0
        val start = frames / 2
        for (i in start until frames) {
            val vIn = 0.5 * sin(2.0 * PI * freqHz * i / sr)
            val vOut = out.getFloat(i * 8).toDouble()
            inSq += vIn * vIn
            outSq += vOut * vOut
        }
        return 20.0 * log10(sqrt(outSq) / sqrt(inSq).coerceAtLeast(1e-12))
    }

    val lowDb = measureGainDb(80.0)
    val highDb = measureGainDb(2500.0)
    check(lowDb < -12.0) { "Expected 80 Hz attenuated by >12 dB during Bass-Swap, got $lowDb dB" }
    check(abs(highDb) < 2.0) { "Expected 2500 Hz preserved within 2 dB, got $highDb dB" }
}

private fun testDspVocalIsolationMidSide(loader: ClassLoader) {
    val dspCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor")
    val stateCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor\$DeckDspState")
    val paramsCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor\$DspParams")
    val process = dspCls.getMethod(
        "processBuffer",
        stateCls, ByteBuffer::class.java,
        Int::class.javaPrimitiveType, Int::class.javaPrimitiveType,
        Int::class.javaPrimitiveType, paramsCls,
    )

    fun measureVocalDuckDb(antiPhaseSide: Boolean): Double {
        val sr = 44100
        val frames = 16384
        val state = stateCls.getDeclaredConstructor().newInstance()
        val params = paramsCls.getDeclaredConstructor().newInstance()
        paramsCls.getField("bypass").setBoolean(params, false)
        paramsCls.getField("role").setInt(params, 1)
        paramsCls.getField("vocalDuck").setFloat(params, 0.85f)

        // Warm up parameter smoothing so steady-state vocalDuck=0.85 is measured
        val warm = ByteBuffer.allocateDirect(2048 * 2 * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until 2048) {
            val s = (0.5 * sin(2.0 * PI * 1200.0 * i / sr)).toFloat()
            warm.putFloat(s)
            warm.putFloat(if (antiPhaseSide) -s else s)
        }
        warm.flip()
        process.invoke(null, state, warm, 4, sr, 2, params)

        val buf = ByteBuffer.allocateDirect(frames * 2 * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until frames) {
            val s = (0.5 * sin(2.0 * PI * 1200.0 * i / sr)).toFloat()
            buf.putFloat(s)
            buf.putFloat(if (antiPhaseSide) -s else s)
        }
        buf.flip()
        val out = process.invoke(null, state, buf, 4, sr, 2, params) as ByteBuffer
        var inSq = 0.0
        var outSq = 0.0
        val start = frames / 2
        for (i in start until frames) {
            val vIn = 0.5 * sin(2.0 * PI * 1200.0 * i / sr)
            val vOut = out.getFloat(i * 8).toDouble()
            inSq += vIn * vIn
            outSq += vOut * vOut
        }
        return 20.0 * log10(sqrt(outSq) / sqrt(inSq).coerceAtLeast(1e-12))
    }

    val centerDb = measureVocalDuckDb(false)
    val sideDb = measureVocalDuckDb(true)
    check(centerDb < -8.0) { "Expected mono center 1200 Hz vocal attenuated >8 dB, got $centerDb dB" }
    check(abs(sideDb) < 0.5) { "Expected stereo anti-phase side signal untouched, got $sideDb dB" }
}

private fun testDspEchoOutAndLimiter(loader: ClassLoader) {
    val dspCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor")
    val stateCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor\$DeckDspState")
    val paramsCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjDspProcessor\$DspParams")
    val process = dspCls.getMethod(
        "processBuffer",
        stateCls, ByteBuffer::class.java,
        Int::class.javaPrimitiveType, Int::class.javaPrimitiveType,
        Int::class.javaPrimitiveType, paramsCls,
    )

    val sr = 44100
    val delayMs = 200f
    val delaySamples = (delayMs * sr / 1000f).toInt()
    val frames = sr / 2 // 500 ms

    val state = stateCls.getDeclaredConstructor().newInstance()
    val params = paramsCls.getDeclaredConstructor().newInstance()
    paramsCls.getField("bypass").setBoolean(params, false)
    paramsCls.getField("role").setInt(params, 1)
    paramsCls.getField("echoSend").setFloat(params, 0.70f)
    paramsCls.getField("echoDelayMs").setFloat(params, delayMs)

    // Warm up echoSend smoothing so the impulse enters an open echo send (like real playback)
    val warm = ByteBuffer.allocateDirect(1024 * 2 * 4).order(ByteOrder.LITTLE_ENDIAN)
    warm.position(0)
    warm.limit(warm.capacity())
    process.invoke(null, state, warm, 4, sr, 2, params)

    val buf = ByteBuffer.allocateDirect(frames * 2 * 4).order(ByteOrder.LITTLE_ENDIAN)
    for (i in 0 until frames) {
        val v = if (i in 0..63) 0.8f else 0f
        buf.putFloat(v)
        buf.putFloat(v)
    }
    buf.flip()
    val out = process.invoke(null, state, buf, 4, sr, 2, params) as ByteBuffer
    var peakEcho = 0f
    val searchStart = delaySamples - 200
    val searchEnd = (delaySamples + 400).coerceAtMost(frames)
    for (i in searchStart until searchEnd) {
        val v = abs(out.getFloat(i * 8))
        if (v > peakEcho) peakEcho = v
    }
    check(peakEcho > 0.08f) { "Expected audible Echo-Out repeat near ${delayMs}ms, got peak=$peakEcho" }

    // Soft-clip limiter safety on extreme +6 dB overdrive
    val softClip = dspCls.getMethod("softClip", Float::class.javaPrimitiveType)
    val over = softClip.invoke(null, 2.0f) as Float
    val negOver = softClip.invoke(null, -2.0f) as Float
    val nanOut = softClip.invoke(null, Float.NaN) as Float
    check(over in 0.90f..1.0f && negOver in -1.0f..-0.90f && nanOut == 0f) {
        "Unexpected softClip output: over=$over neg=$negOver nan=$nanOut"
    }
}

private fun testSmartDjConfigAndPrefsOverrides(loader: ClassLoader) {
    val prefsCls = loader.loadClass("dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs")
    val cfgCls = loader.loadClass("dev.materialtidal.extension.tidal.smartdj.SmartDjConfig")
    val resetAll = prefsCls.getMethod("resetAll")
    resetAll.invoke(null)

    val setBool = prefsCls.getMethod("setBoolean", Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)
    val setInt = prefsCls.getMethod("setInt", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
    val setStr = prefsCls.getMethod("setString", Int::class.javaPrimitiveType, String::class.java)

    check(cfgCls.getMethod("isSmartDjEnabled").invoke(null) as Boolean)
    check(!(cfgCls.getMethod("isSmartDjActive").invoke(null) as Boolean)) { "Unpatched Smart DJ must report inactive" }
    check((cfgCls.getMethod("getMixStyle").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getBaseDurationSeconds").invoke(null) as Int) == 8)
    check(!(cfgCls.getMethod("isBeatKeyEngineEnabled").invoke(null) as Boolean))
    check(!(cfgCls.getMethod("isTempoSyncEnabled").invoke(null) as Boolean))
    check((cfgCls.getMethod("getStemIsolationMode").invoke(null) as Int) == 0)

    setInt.invoke(null, prefsCls.getField("OPT_SMART_DJ_STYLE").getInt(null), 3)
    setInt.invoke(null, prefsCls.getField("OPT_SMART_DJ_DURATION").getInt(null), 10)
    setBool.invoke(null, prefsCls.getField("OPT_SMART_DJ_BEAT_KEY").getInt(null), true)
    setBool.invoke(null, prefsCls.getField("OPT_SMART_DJ_TEMPO_SYNC").getInt(null), true)
    setInt.invoke(null, prefsCls.getField("OPT_SMART_DJ_STEM_MODE").getInt(null), 2)
    setStr.invoke(null, prefsCls.getField("OPT_SMART_DJ_STEM_URL").getInt(null), "http://127.0.0.1:8787")

    check((cfgCls.getMethod("getMixStyle").invoke(null) as Int) == 3)
    check((cfgCls.getMethod("getBaseDurationSeconds").invoke(null) as Int) == 10)
    check(cfgCls.getMethod("isBeatKeyEngineEnabled").invoke(null) as Boolean)
    check(cfgCls.getMethod("isTempoSyncEnabled").invoke(null) as Boolean)
    check((cfgCls.getMethod("getStemIsolationMode").invoke(null) as Int) == 2)
    check((cfgCls.getMethod("getLocalStemServerUrl").invoke(null) as String) == "http://127.0.0.1:8787")

    resetAll.invoke(null)
    check((cfgCls.getMethod("getMixStyle").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getBaseDurationSeconds").invoke(null) as Int) == 8)
    check((cfgCls.getMethod("getLocalStemServerUrl").invoke(null) as String) == "")
}
