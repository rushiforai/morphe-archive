package dev.abotmaker.ramblerenhancements;

import java.util.Arrays;

/** Physics-driven 240 Hz simulation backing Hex by Anomaly's braided dual-trace dot-matrix scope. */
public final class HexDotScopeSimulation {
    public enum Stage { RECORDING, PROCESSING, DONE, FAILED }
    public enum ProcessingMode { FLOW, PULSE, SWEEP }

    static final float STEP = 1.0f / 240.0f, TAU = (float) (2.0 * Math.PI), PI = (float) Math.PI,
            MIN_SPACING_DP = 2.2f, MAX_SPACING_DP = 4.5f;
    private static final int MAX_COLUMNS = 160, MAX_ROWS = 13, MAX_DOTS = 2048, HISTORY = 512, SAMPLES_PER_COLUMN = 3;
    private static final float[] SPEEDS = {0.8f, 1.25f, 1.85f, 2.6f}, BASE = {0.55f, 0.42f, 0.30f, 0.20f}, SPATIAL = {1.4f, 2.4f, 3.8f, 5.6f};
    private static final float ENTER = 0.42f, WIPE = 0.30f, PASS_INSET = 9.0f, PHOSPHOR_HEAD = 0.15f, PHOSPHOR_TAIL = 0.60f,
            BREATH_PERIOD = 5.5f, HIDDEN_SCALE = 0.90f, HIDDEN_SOFTNESS = 3.0f, WORK_HELIX = 2.6f, FLOW_SPACING = 0.70f,
            CARRIER_REST = 0.14f, RING_BIRTH = 0.15f, BEAM_FADE = 0.14f, RESPONSE_HZ = 6.5f, RELEASE_S = 0.15f,
            SHIMMER_PASS_S = 0.55f, SHIMMER_SAFE = Math.max(SHIMMER_PASS_S, 0.05f), WORK_PERIOD = 2.0f * SHIMMER_SAFE,
            GAIN = 1.18f, AUTO_RELEASE_S = 3.0f, NOISE_FLOOR_DB = -60.0f, TRANSITION_S = 0.28f, REDUCED_FADE_S = 0.16f, DEFAULT_SPACING_DP = 3.5f;

    private int columns, rows;
    private float spacingDp = DEFAULT_SPACING_DP, widthDp = 340.0f, heightDp = 44.0f, helixCycles = 2.1f, historySpeed = 210.0f, voiceResponse = 1.0f;
    private ProcessingMode processingMode = ProcessingMode.FLOW;
    private Stage stage = Stage.RECORDING;
    private float elapsed, speedAtDone, doneFrom, flowOffset, flowTurn, level, live, carrier, time, pending, grid, lastInstant;
    private long steps;
    private boolean reduceMotion;

    private final AutoLevel autoLevel = new AutoLevel();
    private final Voice[] voices = {new Voice(), new Voice()};
    private final Trace[] traces = {new Trace(0.1f, 1.7f, 3.3f, 4.6f), new Trace(2.4f, 0.6f, 5.1f, 1.9f)};
    private final Spring opacity = Spring.at(0f), scale = Spring.at(HIDDEN_SCALE), softness = Spring.at(HIDDEN_SOFTNESS), cool = Spring.at(0f), fail = Spring.at(0f);
    private float[] dotPower = new float[0], dotFresh = new float[0];
    private final ScanState scan = new ScanState();
    private final float[] scanEval = new float[3];

    public HexDotScopeSimulation() { configureForBounds(Math.round(widthDp * 2.0f), Math.round(heightDp * 2.0f), 2.0f); }

    public static float loudnessFromSpeechLevel(int speechLevel) { return -64.0f + 54.0f * clamp(speechLevel / 100.0f, 0f, 1f); }

    public static float demoLevel(float timeSeconds) {
        float phrase = (float) Math.floor(timeSeconds / 2.4f), t = timeSeconds - phrase * 2.4f;
        if (t > 1.7f) return 0.04f;
        float shape = (float) Math.pow(Math.max(0f, (float) Math.sin(PI * t / 1.7f)), 0.4);
        float syllable = 0.5f + 0.5f * (float) Math.sin(TAU * (4.3f + 0.6f * (float) Math.sin(phrase * 1.7f)) * t + phrase);
        float stress = 0.75f + 0.25f * (float) Math.sin(TAU * 1.1f * t + 2.0f * phrase);
        return clamp(0.08f + 0.82f * shape * (float) Math.pow(syllable, 1.6) * stress, 0f, 1f);
    }

    public static float demoLoudness(float timeSeconds) { return -58.0f + 28.0f * demoLevel(timeSeconds); }
    public void setProcessingMode(ProcessingMode mode) { if (mode != null) processingMode = mode; }
    public ProcessingMode getProcessingMode() { return processingMode; }
    public void setVoiceResponse(float responseScale) { voiceResponse = clamp(responseScale, 0.5f, 2.0f); }
    public float getVoiceResponse() { return voiceResponse; }
    public void primeVisibleForHandoff() { opacity.jump(1f); scale.jump(1f); softness.jump(0f); grid = 1f; }
    public void configureForBounds(int pw, int ph, float rawDensity) { configureForBounds(pw, ph, rawDensity, DEFAULT_SPACING_DP); }

    public void configureForBounds(int pw, int ph, float rawDensity, float requestedSpacingDp) {
        if (pw <= 8 || ph <= 8) return;
        float density = Math.max(1f, rawDensity), base = clamp(requestedSpacingDp, MIN_SPACING_DP, MAX_SPACING_DP), wDp = pw / density;
        float pxPitch = Math.max(3f, Math.round((wDp < 200f ? Math.min(base, 3f) : base) * density));
        int rawRows = Math.min(MAX_ROWS, Math.max(5, (int) Math.floor(ph / pxPitch) - 1)), oddRows = (rawRows % 2 == 0) ? Math.max(5, rawRows - 1) : rawRows;
        int cols = Math.max(11, Math.min(Math.min(MAX_COLUMNS, MAX_DOTS / Math.max(oddRows, 1)), (int) Math.floor(pw / pxPitch) - 1));
        spacingDp = pxPitch / density; widthDp = wDp; heightDp = ph / density;
        helixCycles = wDp >= 220f ? 2.1f : 1.6f; historySpeed = wDp >= 220f ? 210f : 150f;
        if (cols != columns || oddRows != rows) resize(cols, oddRows);
    }

    public void resetForNewSession(boolean reduceMotion) {
        stage = Stage.RECORDING; elapsed = speedAtDone = doneFrom = flowOffset = flowTurn = level = live = carrier = time = pending = grid = 0f;
        steps = 0L; this.reduceMotion = reduceMotion;
        voices[0].reset(); voices[1].reset();
        traces[0].reset(0.1f, 1.7f, 3.3f, 4.6f); traces[1].reset(2.4f, 0.6f, 5.1f, 1.9f);
        opacity.jump(0f); scale.jump(reduceMotion ? 1f : HIDDEN_SCALE); softness.jump(reduceMotion ? 0f : HIDDEN_SOFTNESS);
        cool.jump(0f); fail.jump(0f); Arrays.fill(dotPower, 0f); Arrays.fill(dotFresh, 0f);
    }

    public void advance(float dtSeconds, Stage targetStage, boolean visible, float loudnessDb, boolean reduceMotion) {
        Stage next = targetStage == null ? Stage.RECORDING : targetStage;
        if (next != stage) {
            if (next == Stage.DONE) { speedAtDone = 1.5f * pulseSpeed(); doneFrom = stage == Stage.PROCESSING ? elapsed : 0f; }
            else if (next == Stage.PROCESSING) flowOffset = -widthDp * 0.5f - 4.0f;
            stage = next; elapsed = 0f;
        }
        this.reduceMotion = reduceMotion; pending += clamp(dtSeconds, 0f, 0.06f);
        while (pending >= STEP) { pending -= STEP; step(visible, loudnessDb, reduceMotion); }
    }

    public int getColumns() { return columns; }
    public int getRows() { return rows; }
    public float getSpacingDp() { return spacingDp; }
    public float getWidthDp() { return widthDp; }
    public float getHeightDp() { return heightDp; }
    public float[] getDotPower() { return dotPower; }
    public float[] getDotFresh() { return dotFresh; }
    public float getOpacity() { return clamp(opacity.x, 0f, 1f); }
    public float getCool() { return clamp(cool.x, 0f, 1f); }
    public float getFail() { return clamp(fail.x, 0f, 1f); }
    public float getGlow() { return (traces[0].glow + traces[1].glow) * 0.5f; }
    public float getGrid() { return grid; }
    public float getLive() { return live; }
    public float getVoiceLevel() { return clamp(voices[0].level, 0f, 1f); }
    public Stage getStage() { return stage; }

    private void resize(int newCols, int newRows) {
        int oldCols = columns, oldRows = rows, across = Math.floorDiv(newCols - oldCols, 2), down = Math.floorDiv(newRows - oldRows, 2), count = newCols * newRows;
        int samples = (newCols - 1) * SAMPLES_PER_COLUMN + 1;
        for (Trace t : traces) {
            t.headBuf = remapGrid(t.headBuf, oldCols, oldRows, newCols, across, down, count);
            t.tailBuf = remapGrid(t.tailBuf, oldCols, oldRows, newCols, across, down, count);
            t.ys = new float[samples]; t.bright = new float[samples];
        }
        dotPower = remapGrid(dotPower, oldCols, oldRows, newCols, across, down, count);
        dotFresh = remapGrid(dotFresh, oldCols, oldRows, newCols, across, down, count);
        columns = newCols; rows = newRows;
    }

    private static float[] remapGrid(float[] old, int oldC, int oldR, int newC, int across, int down, int count) {
        float[] next = new float[count];
        if (old == null || old.length == 0 || oldC <= 0 || oldR <= 0) return next;
        for (int n = 0; n < count; n++) {
            int i = (n % newC) - across, j = (n / newC) - down;
            if (i >= 0 && i < oldC && j >= 0 && j < oldR) next[n] = old[j * oldC + i];
        }
        return next;
    }

    private void step(boolean visible, float loudnessDb, boolean reduceMotionFlag) {
        float h = STEP, inputLevel = 0f; boolean rec = stage == Stage.RECORDING && visible;
        if (rec) { level = autoLevel.step(loudnessDb, h, AUTO_RELEASE_S, NOISE_FLOOR_DB); inputLevel = clamp(level * GAIN * voiceResponse, 0f, 1f); }
        else level = 0f;
        voices[0].step(inputLevel, h); voices[1].step(inputLevel * 0.85f, h);
        live = expLerp(live, rec ? 1f : 0f, h, 0.55f);
        float speed = reduceMotionFlag ? 0f : 1f, responseHz = clamp(RESPONSE_HZ * voiceResponse, 3f, 14f);
        traces[0].tick(voices[0], live, speed, responseHz, h); traces[1].tick(voices[1], live, speed, responseHz, h);
        float energy = Math.max(voices[0].energy, voices[1].energy);
        boolean working = stage == Stage.PROCESSING || stage == Stage.DONE;
        flowTurn = expLerp(flowTurn, (working && processingMode == ProcessingMode.FLOW) ? 1f : 0f, h, 0.25f);
        if (working) flowOffset += flowSpeed() * h;
        float restTurn = CARRIER_REST + 0.22f * energy;
        carrier = (carrier + h * TAU * (restTurn + (flowTurnHz() - restTurn) * flowTurn) * speed) % TAU;
        float fadeS = reduceMotionFlag ? REDUCED_FADE_S : TRANSITION_S;
        if (reduceMotionFlag) { scale.jump(1f); softness.jump(0f); }
        else { scale.stepTo(visible ? 1f : HIDDEN_SCALE, TRANSITION_S, 0.08f, h); softness.stepTo(visible ? 0f : HIDDEN_SOFTNESS, TRANSITION_S, 0f, h); }
        opacity.stepTo(visible ? 1f : 0f, fadeS, 0f, h);
        cool.stepTo(working ? 1f : 0f, fadeS, 0f, h);
        fail.stepTo(stage == Stage.FAILED ? 1f : 0f, fadeS, 0f, h);
        elapsed += h; time += h;
        if ((++steps & 1L) == 0L) beam(2.0f * h);
    }

    private float flowSpacing() { return FLOW_SPACING * widthDp; }
    private float flowSpeed() { return flowSpacing() / WORK_PERIOD; }
    private float flowTurnHz() { return flowSpeed() * helixCycles / Math.max(widthDp, 1f); }
    private float pulseSpeed() { return (widthDp * 0.5f + 12f) / (1.4f * WORK_PERIOD); }
    private static float processHead(float e) { return (2.2f + Math.abs((float) Math.sin(PI * (e / SHIMMER_SAFE + 0.5f)))) * smoothstep(0f, 0.14f, e); }
    private static float processFront(float e, float w) { return -w * 0.5f + PASS_INSET + (w - 2.0f * PASS_INSET) * (0.5f - 0.5f * (float) Math.cos(PI * (e / SHIMMER_SAFE + 0.5f))); }

    private void populateScan(float width) {
        float e = elapsed; scan.helix = scan.decay = scan.tail = scan.grid = 1f;
        if (stage == Stage.FAILED || reduceMotion) { scan.kind = ScanState.ENTER; scan.reach = 1e4f; scan.head = 0f; scan.unfold = 1f; }
        else if (stage == Stage.RECORDING) {
            scan.kind = ScanState.ENTER; scan.grid = Math.min(e / 0.3f, 1f); scan.reach = (width * 0.5f + 12f) * passPosition(e / ENTER);
            scan.head = 2.8f * (1f - smoothstep(0.08f, ENTER, e)); scan.unfold = smoothstep(0f, 0.1f, e);
        } else if (stage == Stage.PROCESSING && processingMode != ProcessingMode.SWEEP) {
            float enter = smoothstep(0f, 0.35f, e); scan.kind = ScanState.WORK; scan.helix = 1f + (WORK_HELIX - 1f) * enter;
            scan.setWorkParams(processingMode == ProcessingMode.PULSE, e, WORK_PERIOD, pulseSpeed(), flowOffset, flowSpacing(), width * 0.5f);
            scan.head = 2.5f * smoothstep(0.05f, 0.3f, e); scan.swell = 0.9f * enter;
        } else if (stage == Stage.DONE) {
            boolean sweep = processingMode == ProcessingMode.SWEEP; scan.kind = ScanState.CLEAR; scan.helix = sweep ? 0f : WORK_HELIX;
            scan.decay = 1f - 0.6f * smoothstep(0f, 0.12f, e); scan.tail = 1f - smoothstep(0f, 0.15f, e); scan.grid = 1f - smoothstep(0.2f, 0.4f, e);
            scan.front = hermite(0f, speedAtDone, width * 0.5f + 8f, e / WIPE); scan.head = 2.8f * smoothstep(0f, 0.04f, e) * (1f - smoothstep(0.22f, 0.32f, e));
            scan.beam = (sweep && doneFrom > 0f) ? processHead(doneFrom + e) * (1f - smoothstep(0f, BEAM_FADE, e)) : 0f;
            scan.beamAt = processFront(doneFrom + e, width); scan.field = sweep ? 0f : 1f;
            scan.setWorkParams(processingMode == ProcessingMode.PULSE, doneFrom + e, WORK_PERIOD, pulseSpeed(), flowOffset, flowSpacing(), width * 0.5f);
            scan.glow = sweep ? 0f : 2.5f * (1f - smoothstep(0f, 0.18f, e)); scan.swell = 0.9f;
        } else {
            float iron = 1f - smoothstep(0f, 0.28f, e); scan.kind = ScanState.PROCESS; scan.helix = scan.iron = iron;
            scan.front = processFront(e, width); scan.head = processHead(e);
        }
    }

    private void beam(float hb) {
        int cols = columns, rws = rows; if (cols < 2 || rws < 2) return;
        int sub = SAMPLES_PER_COLUMN, samples = (cols - 1) * sub + 1;
        float pitch = spacingDp, width = Math.max(widthDp, heightDp); populateScan(width); grid = scan.grid;
        float mid = (rws - 1f) * 0.5f, half = mid - 0.55f, breath = reduceMotion ? 0.5f : (0.5f + 0.5f * (float) Math.sin(time * TAU / BREATH_PERIOD));
        float rest = (0.55f + 0.35f * breath) * (0.4f + 0.6f * live) * scan.helix, halfW = width * 0.5f, halfCols = (cols - 1f) * 0.5f;

        for (int k = 0; k < 2; k++) {
            Trace tr = traces[k]; float sign = k == 0 ? 1f : -1f; float[] ys = tr.ys, bright = tr.bright;
            for (int s = 0; s < samples; s++) {
                float x = ((float) s / sub - halfCols) * pitch, own = Math.abs(x);
                if (own > halfW) { ys[s] = mid; bright[s] = 0f; continue; }
                scan.evalAt(x, scanEval);
                float amp = scanEval[0], scanBr = scanEval[1], swell = scanEval[2], xn = (x + halfW) / width;
                float ends = Math.min(smoothstep(-halfW + 3f, -halfW + 17f, x), smoothstep(-halfW + 3f, -halfW + 17f, -x));
                float reach = 1f - 0.8f * smoothstep(14f, halfW, own), delay = own / historySpeed, a = tr.past(delay, 0), spread = 0f;
                for (int c = 0; c < 4; c++) spread += tr.past(delay, 1 + c) * (float) Math.sin(TAU * SPATIAL[c] * xn - tr.phases[c]);
                float helix = (rest + swell + half * 0.55f * a * reach) * (float) Math.sin(TAU * helixCycles * xn - carrier);
                ys[s] = mid - sign * (half * (float) Math.tanh((helix + half * 0.7f * spread * reach) / Math.max(half, 0.1f)) * ends * amp);
                bright[s] = (0.3f + 0.7f * Math.min(a * 1.8f, 1f)) * (0.45f + 0.55f * ends) * amp + 0.36f * Math.max(scanBr - amp, 0f);
            }
            for (int s = 0; s < samples; s++) {
                float slope = (ys[Math.min(s + 1, samples - 1)] - ys[Math.max(s - 1, 0)]) * sub * 0.5f;
                bright[s] *= 0.45f + 0.55f / (float) Math.sqrt(1f + 0.22f * slope * slope);
            }
        }
        float headKeep = (float) Math.exp(-hb / Math.max(PHOSPHOR_HEAD * scan.decay, 1e-4f));
        float tailKeep = (float) Math.exp(-hb / Math.max(PHOSPHOR_TAIL * scan.decay, 1e-4f));
        float dx = 1f / sub, dx2 = dx * dx;
        for (int i = 0; i < cols; i++) {
            int s0 = Math.max(0, i - 3) * sub, s1 = Math.min((i + 3) * sub, samples - 1);
            for (int j = 0; j < rws; j++) {
                int n = j * cols + i;
                float lit0 = sampleTraceDot(i, j, n, s0, s1, dx, dx2, traces[0], headKeep, tailKeep, scan.tail), now = lastInstant;
                float lit1 = sampleTraceDot(i, j, n, s0, s1, dx, dx2, traces[1], headKeep, tailKeep, scan.tail); now += lastInstant;
                dotPower[n] = clamp(1f - (1f - Math.min(lit0, 1f)) * (1f - Math.min(lit1, 1f)), 0f, 1f);
                dotFresh[n] = Math.min(now / Math.max(lit0 + lit1, 1e-4f), 1f);
            }
        }
    }

    private float sampleTraceDot(int i, int j, int n, int s0, int s1, float dx, float dx2, Trace tr, float hKeep, float tKeep, float sTail) {
        float best = Float.MAX_VALUE; int nearest = i * SAMPLES_PER_COLUMN;
        for (int s = s0; s < s1; s++) {
            float ay = tr.ys[s], dy = tr.ys[s + 1] - ay, px = i - s * dx, py = j - ay;
            float t = clamp((px * dx + py * dy) / (dx2 + dy * dy), 0f, 1f), ex = px - t * dx, ey = py - t * dy, d2 = ex * ex + ey * ey;
            if (d2 < best) { best = d2; nearest = s; }
        }
        float b = tr.bright[nearest], onBeam = (float) Math.exp(-best / 0.25f), core = onBeam * b;
        float inst = Math.min(onBeam + 0.5f * (float) Math.exp(-Math.sqrt(best) / 0.8f), 1.2f) * b;
        float hVal = Math.max(tr.headBuf[n] * hKeep, core), tVal = Math.max(tr.tailBuf[n] * tKeep, core);
        tr.headBuf[n] = hVal; tr.tailBuf[n] = tVal; lastInstant = inst;
        return Math.max(Math.max(inst, hVal), 0.55f * sTail * tVal);
    }

    static float smoothstep(float a, float b, float x) { float t = clamp((x - a) / Math.max(b - a, 1e-4f), 0f, 1f); return t * t * (3f - 2f * t); }
    static float clamp(float v, float min, float max) { return Math.max(min, Math.min(max, v)); }
    private static float expLerp(float cur, float target, float dt, float tau) { return cur + (target - cur) * (1f - (float) Math.exp(-dt / Math.max(tau, 1e-4f))); }
    private static float bump(float d, float w) { float u = d / Math.max(w, 1e-4f); return 1f / (1f + u * u); }
    private static float hermite(float a, float sp, float b, float tIn) { float t = clamp(tIn, 0f, 1f), s = t * t; return (2f * s * t - 3f * s + 1f) * a + (s * t - 2f * s + t) * sp + (-2f * s * t + 3f * s) * b; }
    private static float passPosition(float p) { return 0.5f - 0.5f * (float) Math.cos(PI * clamp(p, 0f, 1f)); }

    private static final class AutoLevel {
        private float peak = -30f, room = -55f;
        float step(float loudnessDb, float dt, float release, float noiseFloor) {
            float db = Math.max(loudnessDb, -120f); room = expLerp(room, db, dt, db < room ? 0.30f : 6.0f);
            float lowest = Math.max(room, noiseFloor) + 16f;
            peak = Math.max(expLerp(peak, db > peak ? db : lowest, dt, db > peak ? 0.04f : release), lowest);
            float low = Math.max(Math.max(room, noiseFloor) + 5f, peak - 24f);
            return clamp((db - low) / Math.max(peak - low, 1f), 0f, 1f);
        }
    }

    private static final class Voice {
        float level, reservoir, energy, kick, kickVelocity, band;
        void reset() { level = reservoir = energy = kick = kickVelocity = band = 0f; }
        void step(float raw, float h) {
            float prev = level; level = expLerp(level, raw, h, raw > level ? 0.035f : 0.095f);
            reservoir += (1.75f * level * level - reservoir / 1.8f) * h; energy = 1f - (float) Math.exp(-reservoir * 1.45f);
            float w = TAU * 1.3f, rise = Math.max((level - prev) / h, 0f);
            kickVelocity += (-w * w * kick - 2f * 0.22f * w * kickVelocity + 15f * rise + 2.2f * level) * h;
            kick += kickVelocity * h; band = expLerp(band, raw, h, raw > band ? 0.025f : 0.14f);
        }
    }

    private static final class Trace {
        float envelope, amplitude, amplitudeVelocity, glowFast, glowSpring, glowSpringVelocity, glowSlow, glow;
        final float[] phases = new float[4], history = new float[HISTORY * 5];
        float[] headBuf = new float[0], tailBuf = new float[0], ys = new float[0], bright = new float[0];
        int head;
        Trace(float p0, float p1, float p2, float p3) { reset(p0, p1, p2, p3); }
        void reset(float p0, float p1, float p2, float p3) {
            envelope = amplitude = amplitudeVelocity = glowFast = glowSpring = glowSpringVelocity = glowSlow = glow = 0f;
            phases[0] = p0; phases[1] = p1; phases[2] = p2; phases[3] = p3;
            Arrays.fill(history, 0f); Arrays.fill(headBuf, 0f); Arrays.fill(tailBuf, 0f); head = 0;
        }
        void tick(Voice v, float live, float speed, float responseHz, float h) {
            envelope = expLerp(envelope, v.level, h, v.level > envelope ? 0.022f : RELEASE_S);
            float w = TAU * responseHz; amplitudeVelocity += (-w * w * (amplitude - envelope) - 2f * 0.52f * w * amplitudeVelocity) * h; amplitude += amplitudeVelocity * h;
            glowFast = expLerp(glowFast, v.level, h, v.level > glowFast ? 0.045f : 0.13f);
            float gw = TAU * 3.6f; glowSpringVelocity += (-gw * gw * (glowSpring - glowFast) - gw * glowSpringVelocity) * h; glowSpring += glowSpringVelocity * h;
            glowSlow = expLerp(glowSlow, v.level, h, v.level > glowSlow ? 0.15f : 0.70f);
            float swell = 0.8f * Math.max(glowSpring - 0.25f, 0f) + 0.04f * Math.max(v.kick, -0.5f);
            glow = Math.min(Math.max(swell, 0f) + 0.42f * glowSlow + 0.20f * v.energy, 1.15f) * live;
            float go = 0.6f + 1.1f * Math.min(envelope * 1.6f, 1f), emphasis = 0.35f + 0.65f * Math.min(v.band / (v.band + 0.06f), 2f), amp = Math.max(amplitude, 0f) * live;
            int offset = head * 5; history[offset] = amp;
            for (int c = 0; c < 4; c++) { phases[c] = (phases[c] + h * TAU * SPEEDS[c] * go * speed) % TAU; history[offset + 1 + c] = amp * BASE[c] * emphasis; }
            head = (head + 1) % HISTORY;
        }
        float past(float delay, int channel) {
            float d = Math.min(delay / STEP, HISTORY - 2); int i = (int) Math.floor(d); float k = d - i;
            int a = (head + 2 * HISTORY - 1 - i) % HISTORY, b = (a + HISTORY - 1) % HISTORY;
            return history[a * 5 + channel] * (1f - k) + history[b * 5 + channel] * k;
        }
    }

    private static final class Spring {
        float x, v, target;
        static Spring at(float v) { Spring s = new Spring(); s.x = s.target = v; return s; }
        void jump(float value) { x = target = value; v = 0f; }
        void stepTo(float nextTarget, float duration, float bounce, float dt) {
            target = nextTarget; if (dt <= 0f || !Float.isFinite(dt)) return;
            float omega = TAU / Math.max(duration, 0.01f), zeta = bounce >= 0f ? Math.max(1f - bounce, 0f) : 1f / Math.max(1f + bounce, 0.01f), x0 = x - target, v0 = v;
            if (zeta < 1f - 1e-4f) {
                float decay = zeta * omega, omegaD = omega * (float) Math.sqrt(1f - zeta * zeta);
                float exp = (float) Math.exp(-decay * dt), cos = (float) Math.cos(omegaD * dt), sinD = (float) Math.sin(omegaD * dt) / omegaD;
                x = target + exp * (x0 * (cos + decay * sinD) + v0 * sinD); v = exp * (-x0 * omega * omega * sinD + v0 * (cos - decay * sinD));
            } else if (zeta > 1f + 1e-4f) {
                float rs = zeta + (float) Math.sqrt(zeta * zeta - 1f), r1 = -omega / rs, r2 = -omega * rs, den = r1 - r2;
                float e1 = (float) Math.exp(r1 * dt), e2 = (float) Math.exp(r2 * dt);
                x = target + ((-r2 * e1 + r1 * e2) * x0 + (e1 - e2) * v0) / den; v = (r1 * r2 * (e2 - e1) * x0 + (r1 * e1 - r2 * e2) * v0) / den;
            } else {
                float exp = (float) Math.exp(-omega * dt), c = v0 + omega * x0;
                x = target + (x0 + c * dt) * exp; v = (v0 - omega * c * dt) * exp;
            }
        }
    }

    private static final class ScanState {
        static final int ENTER = 0, PROCESS = 1, WORK = 2, CLEAR = 3;
        int kind; boolean isPulse;
        float helix, decay, tail, grid, reach, head, unfold, iron, front, beam, beamAt, field, glow, swell, hw, wt, wp, ws, fo, fs;
        void setWorkParams(boolean pulse, float t, float p, float s, float o, float sp, float h) { isPulse = pulse; wt = t; wp = p; ws = s; fo = o; fs = sp; hw = h; }
        void evalAt(float x, float[] out) {
            if (kind == ENTER) {
                float d = Math.abs(x), drawn = unfold * (1f - smoothstep(Math.max(reach - 14f, 0f), Math.max(reach, 0.001f), d));
                float amp = drawn * (1f - smoothstep(Math.max(reach - 22f, 0f), Math.max(reach - 3f, 0.001f), d));
                out[0] = amp; out[1] = amp + head * bump(d - reach, 6f); out[2] = 1.8f * unfold * (head / 2.8f) * bump(d - Math.max(reach - 14f, 0f), 14f);
            } else if (kind == PROCESS) {
                out[0] = iron; out[1] = iron + head * bump(x - front, 5f); out[2] = 0f;
            } else {
                float d = Math.abs(x), keep = kind == WORK ? 1f : field * smoothstep(front - 12f, front - 2f, d), light = evalWorkingLight(x);
                out[0] = keep;
                out[1] = kind == WORK ? (1f + head * light) : (keep * (1f + glow * light) + head * bump(d - front, 6f) + beam * bump(x - beamAt, 5f));
                out[2] = keep * swell * light;
            }
        }
        private float evalWorkingLight(float x) {
            if (!isPulse) { float sp = Math.max(fs, 1f); return bump(RamblerWaveformPrimitives.positiveMod(x - fo + sp * 0.5f, sp) - sp * 0.5f, 7f); }
            float d = Math.abs(x), light = 0f, age = RamblerWaveformPrimitives.positiveMod(wt, Math.max(wp, 0.05f));
            while (age * ws < hw + 12f && age <= wt + 1e-4f) {
                float r = age * ws; light += bump(d - r, 6f) * smoothstep(0f, RING_BIRTH, age) * (1f - 0.6f * smoothstep(0.3f * hw, hw, r)); age += wp;
            }
            return Math.min(light, 1f);
        }
    }
}
