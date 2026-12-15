package dev.abotmaker.ramblerenhancements;

import java.util.Arrays;

/**
 * 240 Hz braided dual-trace dot-matrix oscilloscope simulation ported from Hex by Anomaly
 * ({@code spring.rs}, {@code dot_scope.rs}, {@code scope.rs}, {@code DotScope.swift}).
 * All per-frame buffers are pre-allocated when grid dimensions change (0 allocs/frame).
 */
public final class HexDotScopeSimulation {
    public enum Stage { RECORDING, PROCESSING, DONE, FAILED }
    public enum ProcessingMode { FLOW, PULSE, SWEEP }

    static final float STEP = 1.0f / 240.0f;
    static final float TAU = (float) (2.0 * Math.PI);
    static final float PI = (float) Math.PI;
    static final float MIN_SPACING_DP = 2.2f;
    static final float MAX_SPACING_DP = 4.5f;

    private static final int MAX_COLUMNS = 160;
    private static final int MAX_ROWS = 13;
    private static final int MAX_DOTS = 2048;
    private static final int HISTORY = 512;
    private static final int SAMPLES_PER_COLUMN = 3;

    private static final float[] SPEEDS = {0.8f, 1.25f, 1.85f, 2.6f};
    private static final float[] BASE = {0.55f, 0.42f, 0.30f, 0.20f};
    private static final float[] SPATIAL = {1.4f, 2.4f, 3.8f, 5.6f};

    private static final float ENTER = 0.42f, WIPE = 0.30f, PASS_INSET = 9.0f;
    private static final float PHOSPHOR_HEAD = 0.15f, PHOSPHOR_TAIL = 0.60f, BREATH_PERIOD = 5.5f;
    private static final float HIDDEN_SCALE = 0.90f, HIDDEN_SOFTNESS = 3.0f, WORK_HELIX = 2.6f;
    private static final float FLOW_SPACING = 0.70f, CARRIER_REST = 0.14f, RING_BIRTH = 0.15f, BEAM_FADE = 0.14f;
    private static final float RESPONSE_HZ = 6.5f, RELEASE_S = 0.15f, SHIMMER_PASS_S = 0.55f, SHIMMER = 1.0f;
    private static final float GAIN = 1.18f, AUTO_RELEASE_S = 3.0f, NOISE_FLOOR_DB = -60.0f;
    private static final float TRANSITION_S = 0.28f, REDUCED_FADE_S = 0.16f, DEFAULT_SPACING_DP = 3.5f;

    private int columns, rows;
    private float spacingDp = DEFAULT_SPACING_DP, widthDp = 340.0f, heightDp = 44.0f;
    private float helixCycles = 2.1f, historySpeed = 210.0f, voiceResponse = 1.0f;
    private ProcessingMode processingMode = ProcessingMode.FLOW;

    private Stage stage = Stage.RECORDING;
    private float elapsed, speedAtDone, doneFrom, flowOffset, flowTurn;
    private final AutoLevel autoLevel = new AutoLevel();
    private float level, live, carrier, time, pending, grid;
    private long steps;
    private boolean reduceMotion;

    private final Voice[] voices = {new Voice(), new Voice()};
    private final Trace[] traces = {new Trace(0.1f, 1.7f, 3.3f, 4.6f), new Trace(2.4f, 0.6f, 5.1f, 1.9f)};
    private final Spring opacity = Spring.at(0.0f);
    private final Spring scale = Spring.at(HIDDEN_SCALE);
    private final Spring softness = Spring.at(HIDDEN_SOFTNESS);
    private final Spring cool = Spring.at(0.0f);
    private final Spring fail = Spring.at(0.0f);

    private float[] head0 = new float[0], head1 = new float[0];
    private float[] tail0 = new float[0], tail1 = new float[0];
    private float[] dotPower = new float[0], dotFresh = new float[0];
    private float[] ys0 = new float[0], ys1 = new float[0];
    private float[] bright0 = new float[0], bright1 = new float[0];

    private final ScanState scan = new ScanState();
    private final float[] scanEval = new float[3];
    private float lastInstant;

    public HexDotScopeSimulation() {
        configureForBounds(1020, 132, 3.0f);
    }

    public static float loudnessFromSpeechLevel(int speechLevel) {
        return -64.0f + 54.0f * clamp(speechLevel / 100.0f, 0.0f, 1.0f);
    }

    public static float demoLevel(float timeSeconds) {
        float phrase = (float) Math.floor(timeSeconds / 2.4f);
        float t = timeSeconds - phrase * 2.4f;
        if (t > 1.7f) {
            return 0.04f;
        }
        float shape = (float) Math.pow(Math.max(0.0f, (float) Math.sin(PI * t / 1.7f)), 0.4);
        float rate = TAU * (4.3f + 0.6f * (float) Math.sin(phrase * 1.7f));
        float syllable = 0.5f + 0.5f * (float) Math.sin(rate * t + phrase);
        float stress = 0.75f + 0.25f * (float) Math.sin(TAU * 1.1f * t + 2.0f * phrase);
        return clamp(0.08f + 0.82f * shape * (float) Math.pow(syllable, 1.6) * stress, 0.0f, 1.0f);
    }

    public static float demoLoudness(float timeSeconds) {
        return -58.0f + 28.0f * demoLevel(timeSeconds);
    }

    public void setProcessingMode(ProcessingMode mode) {
        if (mode != null) {
            this.processingMode = mode;
        }
    }

    public ProcessingMode getProcessingMode() { return processingMode; }
    public void setVoiceResponse(float responseScale) { this.voiceResponse = clamp(responseScale, 0.5f, 2.0f); }
    public float getVoiceResponse() { return voiceResponse; }

    public void primeVisibleForHandoff() {
        opacity.jump(1.0f);
        scale.jump(1.0f);
        softness.jump(0.0f);
        grid = 1.0f;
    }

    public void configureForBounds(int pixelWidth, int pixelHeight, float rawDensity) {
        configureForBounds(pixelWidth, pixelHeight, rawDensity, DEFAULT_SPACING_DP);
    }

    public void configureForBounds(int pixelWidth, int pixelHeight, float rawDensity, float requestedSpacingDp) {
        if (pixelWidth <= 8 || pixelHeight <= 8) {
            return;
        }
        float density = Math.max(1.0f, rawDensity);
        float baseSpacingDp = clamp(requestedSpacingDp, MIN_SPACING_DP, MAX_SPACING_DP);
        float wDp = pixelWidth / density;
        float pxPitch = Math.max(3.0f, Math.round((wDp < 200.0f ? Math.min(baseSpacingDp, 3.0f) : baseSpacingDp) * density));

        int rawRows = Math.min(MAX_ROWS, Math.max(5, (int) Math.floor(pixelHeight / pxPitch) - 1));
        int oddRows = (rawRows % 2 == 0) ? Math.max(5, rawRows - 1) : rawRows;
        int cols = Math.max(11, Math.min(Math.min(MAX_COLUMNS, MAX_DOTS / Math.max(oddRows, 1)),
                (int) Math.floor(pixelWidth / pxPitch) - 1));

        spacingDp = pxPitch / density;
        widthDp = wDp;
        heightDp = pixelHeight / density;
        helixCycles = wDp >= 220.0f ? 2.1f : 1.6f;
        historySpeed = wDp >= 220.0f ? 210.0f : 150.0f;
        if (cols != columns || oddRows != rows) {
            resize(cols, oddRows);
        }
    }

    public void resetForNewSession(boolean reduceMotion) {
        stage = Stage.RECORDING;
        elapsed = speedAtDone = doneFrom = flowOffset = flowTurn = level = live = carrier = time = pending = grid = 0.0f;
        steps = 0L;
        this.reduceMotion = reduceMotion;
        voices[0].reset();
        voices[1].reset();
        traces[0].reset(0.1f, 1.7f, 3.3f, 4.6f);
        traces[1].reset(2.4f, 0.6f, 5.1f, 1.9f);
        opacity.jump(0.0f);
        scale.jump(reduceMotion ? 1.0f : HIDDEN_SCALE);
        softness.jump(reduceMotion ? 0.0f : HIDDEN_SOFTNESS);
        cool.jump(0.0f);
        fail.jump(0.0f);
        Arrays.fill(head0, 0.0f);
        Arrays.fill(head1, 0.0f);
        Arrays.fill(tail0, 0.0f);
        Arrays.fill(tail1, 0.0f);
        Arrays.fill(dotPower, 0.0f);
        Arrays.fill(dotFresh, 0.0f);
    }

    public void advance(float dtSeconds, Stage targetStage, boolean visible, float loudnessDb, boolean reduceMotion) {
        Stage nextStage = targetStage == null ? Stage.RECORDING : targetStage;
        if (nextStage != stage) {
            if (nextStage == Stage.DONE) {
                speedAtDone = 1.5f * pulseSpeed();
                doneFrom = (stage == Stage.PROCESSING) ? elapsed : 0.0f;
            } else if (nextStage == Stage.PROCESSING) {
                flowOffset = -widthDp * 0.5f - 4.0f;
            }
            stage = nextStage;
            elapsed = 0.0f;
        }
        this.reduceMotion = reduceMotion;
        pending += clamp(dtSeconds, 0.0f, 0.06f);
        while (pending >= STEP) {
            pending -= STEP;
            step(visible, loudnessDb, reduceMotion);
        }
    }

    public int getColumns() { return columns; }
    public int getRows() { return rows; }
    public float getSpacingDp() { return spacingDp; }
    public float getWidthDp() { return widthDp; }
    public float getHeightDp() { return heightDp; }
    public float[] getDotPower() { return dotPower; }
    public float[] getDotFresh() { return dotFresh; }
    public float getOpacity() { return clamp(opacity.x, 0.0f, 1.0f); }
    public float getCool() { return clamp(cool.x, 0.0f, 1.0f); }
    public float getFail() { return clamp(fail.x, 0.0f, 1.0f); }
    public float getGlow() { return (traces[0].glow + traces[1].glow) * 0.5f; }
    public float getGrid() { return grid; }
    public float getLive() { return live; }
    public float getVoiceLevel() { return clamp(voices[0].level, 0.0f, 1.0f); }
    public Stage getStage() { return stage; }

    private void resize(int newCols, int newRows) {
        int oldCols = columns, oldRows = rows;
        int across = Math.floorDiv(newCols - oldCols, 2);
        int down = Math.floorDiv(newRows - oldRows, 2);
        int count = newCols * newRows;
        head0 = remapGrid(head0, oldCols, oldRows, newCols, across, down, count);
        head1 = remapGrid(head1, oldCols, oldRows, newCols, across, down, count);
        tail0 = remapGrid(tail0, oldCols, oldRows, newCols, across, down, count);
        tail1 = remapGrid(tail1, oldCols, oldRows, newCols, across, down, count);
        dotPower = remapGrid(dotPower, oldCols, oldRows, newCols, across, down, count);
        dotFresh = remapGrid(dotFresh, oldCols, oldRows, newCols, across, down, count);
        columns = newCols;
        rows = newRows;
        int samples = (newCols - 1) * SAMPLES_PER_COLUMN + 1;
        ys0 = new float[samples];
        ys1 = new float[samples];
        bright0 = new float[samples];
        bright1 = new float[samples];
    }

    private static float[] remapGrid(
            float[] oldGrid, int oldCols, int oldRows, int newCols, int across, int down, int count) {
        float[] next = new float[count];
        if (oldGrid == null || oldGrid.length == 0 || oldCols <= 0 || oldRows <= 0) {
            return next;
        }
        for (int n = 0; n < count; n++) {
            int i = (n % newCols) - across;
            int j = (n / newCols) - down;
            if (i >= 0 && i < oldCols && j >= 0 && j < oldRows) {
                next[n] = oldGrid[j * oldCols + i];
            }
        }
        return next;
    }

    private void step(boolean visible, float loudnessDb, boolean reduceMotionFlag) {
        float h = STEP;
        boolean recording = (stage == Stage.RECORDING) && visible;
        float inputLevel = 0.0f;
        if (recording) {
            level = autoLevel.step(loudnessDb, h, AUTO_RELEASE_S, NOISE_FLOOR_DB);
            inputLevel = clamp(level * (GAIN * voiceResponse), 0.0f, 1.0f);
        } else {
            level = 0.0f;
        }
        voices[0].step(inputLevel, h);
        voices[1].step(inputLevel * 0.85f, h);

        live = expLerp(live, recording ? 1.0f : 0.0f, h, 0.55f);
        float speed = reduceMotionFlag ? 0.0f : 1.0f;
        float responseHz = clamp(RESPONSE_HZ * voiceResponse, 3.0f, 14.0f);
        traces[0].tick(voices[0], live, speed, responseHz, h);
        traces[1].tick(voices[1], live, speed, responseHz, h);

        float energy = Math.max(voices[0].energy, voices[1].energy);
        boolean working = (stage == Stage.PROCESSING || stage == Stage.DONE);
        flowTurn = expLerp(flowTurn, (working && processingMode == ProcessingMode.FLOW) ? 1.0f : 0.0f, h, 0.25f);
        if (working) {
            flowOffset += flowSpeed() * h;
        }
        float restTurn = CARRIER_REST + 0.22f * energy;
        carrier = (carrier + h * TAU * (restTurn + (flowTurnHz() - restTurn) * flowTurn) * speed) % TAU;

        float coolTarget = working ? 1.0f : 0.0f;
        float failTarget = (stage == Stage.FAILED) ? 1.0f : 0.0f;
        float shownTarget = visible ? 1.0f : 0.0f;
        float fadeS = reduceMotionFlag ? REDUCED_FADE_S : TRANSITION_S;
        if (reduceMotionFlag) {
            scale.jump(1.0f);
            softness.jump(0.0f);
        } else {
            scale.stepTo(visible ? 1.0f : HIDDEN_SCALE, TRANSITION_S, 0.08f, h);
            softness.stepTo(visible ? 0.0f : HIDDEN_SOFTNESS, TRANSITION_S, 0.0f, h);
        }
        opacity.stepTo(shownTarget, fadeS, 0.0f, h);
        cool.stepTo(coolTarget, fadeS, 0.0f, h);
        fail.stepTo(failTarget, fadeS, 0.0f, h);

        elapsed += h;
        time += h;
        if ((++steps & 1L) == 0L) {
            beam(2.0f * h);
        }
    }

    private float workPeriod() { return 2.0f * Math.max(SHIMMER_PASS_S, 0.05f); }
    private float flowSpacing() { return FLOW_SPACING * widthDp; }
    private float flowSpeed() { return flowSpacing() / workPeriod(); }
    private float flowTurnHz() { return flowSpeed() * helixCycles / Math.max(widthDp, 1.0f); }
    private float pulseSpeed() { return (widthDp * 0.5f + 12.0f) / (1.4f * workPeriod()); }

    private static float processHead(float elapsedSec) {
        float pass = Math.max(SHIMMER_PASS_S, 0.05f);
        return (2.2f + Math.abs((float) Math.sin(PI * (elapsedSec / pass + 0.5f))))
                * smoothstep(0.0f, 0.14f, elapsedSec) * SHIMMER;
    }

    private static float processFront(float elapsedSec, float width) {
        float pass = Math.max(SHIMMER_PASS_S, 0.05f);
        float position = 0.5f - 0.5f * (float) Math.cos(PI * (elapsedSec / pass + 0.5f));
        return -width * 0.5f + PASS_INSET + (width - 2.0f * PASS_INSET) * position;
    }

    private void populateScan(float width) {
        float e = elapsed;
        scan.helix = scan.decay = scan.tail = scan.grid = 1.0f;
        if (stage == Stage.FAILED || reduceMotion) {
            scan.kind = ScanState.ENTER;
            scan.reach = 1e4f;
            scan.head = 0.0f;
            scan.unfold = 1.0f;
        } else if (stage == Stage.RECORDING) {
            scan.kind = ScanState.ENTER;
            scan.grid = Math.min(e / 0.3f, 1.0f);
            scan.reach = (width * 0.5f + 12.0f) * passPosition(e / ENTER);
            scan.head = 2.8f * (1.0f - smoothstep(0.08f, ENTER, e));
            scan.unfold = smoothstep(0.0f, 0.1f, e);
        } else if (stage == Stage.PROCESSING && processingMode != ProcessingMode.SWEEP) {
            float enter = smoothstep(0.0f, 0.35f, e);
            scan.kind = ScanState.WORK;
            scan.helix = 1.0f + (WORK_HELIX - 1.0f) * enter;
            scan.setWorkParams(processingMode == ProcessingMode.PULSE, e, workPeriod(), pulseSpeed(),
                    flowOffset, flowSpacing(), width * 0.5f);
            scan.head = 2.5f * smoothstep(0.05f, 0.3f, e) * SHIMMER;
            scan.swell = 0.9f * enter;
        } else if (stage == Stage.DONE) {
            boolean sweep = (processingMode == ProcessingMode.SWEEP);
            scan.kind = ScanState.CLEAR;
            scan.helix = sweep ? 0.0f : WORK_HELIX;
            scan.decay = 1.0f - 0.6f * smoothstep(0.0f, 0.12f, e);
            scan.tail = 1.0f - smoothstep(0.0f, 0.15f, e);
            scan.grid = 1.0f - smoothstep(0.2f, 0.4f, e);
            scan.front = hermite(0.0f, speedAtDone, width * 0.5f + 8.0f, e / WIPE);
            scan.head = 2.8f * smoothstep(0.0f, 0.04f, e) * (1.0f - smoothstep(0.22f, 0.32f, e));
            scan.beam = (sweep && doneFrom > 0.0f)
                    ? processHead(doneFrom + e) * (1.0f - smoothstep(0.0f, BEAM_FADE, e)) : 0.0f;
            scan.beamAt = processFront(doneFrom + e, width);
            scan.field = sweep ? 0.0f : 1.0f;
            scan.setWorkParams(processingMode == ProcessingMode.PULSE, doneFrom + e, workPeriod(), pulseSpeed(),
                    flowOffset, flowSpacing(), width * 0.5f);
            scan.glow = (sweep ? 0.0f : 2.5f) * SHIMMER * (1.0f - smoothstep(0.0f, 0.18f, e));
            scan.swell = 0.9f;
        } else {
            float iron = 1.0f - smoothstep(0.0f, 0.28f, e);
            scan.kind = ScanState.PROCESS;
            scan.helix = scan.iron = iron;
            scan.front = processFront(e, width);
            scan.head = processHead(e);
        }
    }

    private void beam(float hb) {
        int cols = columns, rws = rows;
        if (cols < 2 || rws < 2) {
            return;
        }
        int sub = SAMPLES_PER_COLUMN;
        int samples = (cols - 1) * sub + 1;
        float pitch = spacingDp;
        float width = Math.max(widthDp, heightDp);
        populateScan(width);
        grid = scan.grid;

        float mid = (rws - 1.0f) * 0.5f;
        float half = mid - 0.55f;
        float breath = reduceMotion ? 0.5f : (0.5f + 0.5f * (float) Math.sin(time * TAU / BREATH_PERIOD));
        float rest = (0.55f + 0.35f * breath) * (0.4f + 0.6f * live) * scan.helix;
        float halfWidth = width * 0.5f;
        float halfCols = (cols - 1.0f) * 0.5f;

        for (int k = 0; k < 2; k++) {
            Trace trace = traces[k];
            float sign = (k == 0) ? 1.0f : -1.0f;
            float[] ys = (k == 0) ? ys0 : ys1;
            float[] bright = (k == 0) ? bright0 : bright1;
            for (int s = 0; s < samples; s++) {
                float x = ((float) s / sub - halfCols) * pitch;
                float own = Math.abs(x);
                if (own > halfWidth) {
                    ys[s] = mid;
                    bright[s] = 0.0f;
                    continue;
                }
                scan.evalAt(x, scanEval);
                float amplitude = scanEval[0], scanBright = scanEval[1], swell = scanEval[2];
                float xn = (x + halfWidth) / width;
                float ends = Math.min(
                        smoothstep(-halfWidth + 3.0f, -halfWidth + 17.0f, x),
                        smoothstep(-halfWidth + 3.0f, -halfWidth + 17.0f, -x));
                float reach = 1.0f - 0.8f * smoothstep(14.0f, halfWidth, own);
                float delay = own / historySpeed;
                float a = trace.past(delay, 0);
                float spread = 0.0f;
                for (int c = 0; c < 4; c++) {
                    spread += trace.past(delay, 1 + c) * (float) Math.sin(TAU * SPATIAL[c] * xn - trace.phases[c]);
                }
                float helix = (rest + swell + half * 0.55f * a * reach) * (float) Math.sin(TAU * helixCycles * xn - carrier);
                float y = half * (float) Math.tanh((helix + half * 0.7f * spread * reach) / Math.max(half, 0.1f))
                        * ends * amplitude;
                ys[s] = mid - sign * y;
                float spatial = (0.3f + 0.7f * Math.min(a * 1.8f, 1.0f)) * (0.45f + 0.55f * ends);
                bright[s] = spatial * amplitude + 0.36f * Math.max(scanBright - amplitude, 0.0f);
            }
            for (int s = 0; s < samples; s++) {
                float slope = (ys[Math.min(s + 1, samples - 1)] - ys[Math.max(s - 1, 0)]) * sub * 0.5f;
                bright[s] *= 0.45f + 0.55f / (float) Math.sqrt(1.0f + 0.22f * slope * slope);
            }
        }

        float headKeep = (float) Math.exp(-hb / Math.max(PHOSPHOR_HEAD * scan.decay, 1e-4f));
        float tailKeep = (float) Math.exp(-hb / Math.max(PHOSPHOR_TAIL * scan.decay, 1e-4f));
        float dx = 1.0f / sub, dx2 = dx * dx;

        for (int i = 0; i < cols; i++) {
            int s0 = Math.max(0, i - 3) * sub;
            int s1 = Math.min((i + 3) * sub, samples - 1);
            for (int j = 0; j < rws; j++) {
                int n = j * cols + i;
                float lit0 = sampleTraceDot(i, j, n, s0, s1, dx, dx2, ys0, bright0, head0, tail0, headKeep, tailKeep, scan.tail);
                float now = lastInstant;
                float lit1 = sampleTraceDot(i, j, n, s0, s1, dx, dx2, ys1, bright1, head1, tail1, headKeep, tailKeep, scan.tail);
                now += lastInstant;
                float power = 1.0f - (1.0f - Math.min(lit0, 1.0f)) * (1.0f - Math.min(lit1, 1.0f));
                dotPower[n] = clamp(power, 0.0f, 1.0f);
                dotFresh[n] = Math.min(now / Math.max(lit0 + lit1, 1e-4f), 1.0f);
            }
        }
    }

    private float sampleTraceDot(
            int i, int j, int n, int s0, int s1, float dx, float dx2,
            float[] ys, float[] bright, float[] headBuf, float[] tailBuf,
            float headKeep, float tailKeep, float scanTail) {
        float best = Float.MAX_VALUE;
        int nearest = i * SAMPLES_PER_COLUMN;
        for (int s = s0; s < s1; s++) {
            float ay = ys[s], dy = ys[s + 1] - ay;
            float px = i - s * dx, py = j - ay;
            float t = clamp((px * dx + py * dy) / (dx2 + dy * dy), 0.0f, 1.0f);
            float ex = px - t * dx, ey = py - t * dy;
            float d2 = ex * ex + ey * ey;
            if (d2 < best) {
                best = d2;
                nearest = s;
            }
        }
        float b = bright[nearest];
        float onBeam = (float) Math.exp(-best / 0.25f);
        float instant = Math.min(onBeam + 0.5f * (float) Math.exp(-Math.sqrt(best) / 0.8f), 1.2f) * b;
        float core = onBeam * b;
        float hVal = Math.max(headBuf[n] * headKeep, core);
        float tVal = Math.max(tailBuf[n] * tailKeep, core);
        headBuf[n] = hVal;
        tailBuf[n] = tVal;
        lastInstant = instant;
        return Math.max(Math.max(instant, hVal), 0.55f * scanTail * tVal);
    }

    static float smoothstep(float a, float b, float x) {
        float denom = b - a;
        if (Math.abs(denom) < 1e-6f) {
            return x >= b ? 1.0f : 0.0f;
        }
        float t = clamp((x - a) / denom, 0.0f, 1.0f);
        return t * t * (3.0f - 2.0f * t);
    }

    static float clamp(float value, float min, float max) { return Math.max(min, Math.min(max, value)); }

    private static float expLerp(float cur, float target, float dt, float tau) {
        return cur + (target - cur) * (1.0f - (float) Math.exp(-dt / Math.max(tau, 1e-4f)));
    }

    private static float bump(float d, float w) {
        float r = d / w;
        return (float) Math.exp(-(r * r));
    }

    private static float hermite(float start, float speed, float end, float tIn) {
        float t = clamp(tIn, 0.0f, 1.0f), t2 = t * t, t3 = t2 * t;
        return (2.0f * t3 - 3.0f * t2 + 1.0f) * start
                + (t3 - 2.0f * t2 + t) * WIPE * speed
                + (3.0f * t2 - 2.0f * t3) * end;
    }

    private static float passPosition(float p) { return 0.5f - 0.5f * (float) Math.cos(PI * clamp(p, 0.0f, 1.0f)); }

    private static final class AutoLevel {
        private float peak = -30.0f, room = -55.0f;

        float step(float loudnessDb, float dt, float release, float noiseFloor) {
            float db = Math.max(loudnessDb, -120.0f);
            room = expLerp(room, db, dt, db < room ? 0.30f : 6.0f);
            float lowest = Math.max(room, noiseFloor) + 16.0f;
            peak = Math.max(db > peak ? expLerp(peak, db, dt, 0.04f) : expLerp(peak, lowest, dt, release), lowest);
            float low = Math.max(Math.max(room, noiseFloor) + 5.0f, peak - 24.0f);
            return clamp((db - low) / Math.max(peak - low, 1.0f), 0.0f, 1.0f);
        }
    }

    private static final class Voice {
        float level, reservoir, energy, kick, kickVelocity, band;

        void reset() { level = reservoir = energy = kick = kickVelocity = band = 0.0f; }

        void step(float raw, float h) {
            float previous = level;
            level = expLerp(level, raw, h, raw > level ? 0.035f : 0.095f);
            float rise = Math.max((level - previous) / h, 0.0f);
            reservoir += (1.75f * level * level - reservoir / 1.8f) * h;
            energy = 1.0f - (float) Math.exp(-reservoir * 1.45f);
            float w = TAU * 1.3f;
            kickVelocity += (-w * w * kick - 2.0f * 0.22f * w * kickVelocity + 15.0f * rise + 2.2f * level) * h;
            kick += kickVelocity * h;
            band = expLerp(band, raw, h, raw > band ? 0.025f : 0.14f);
        }
    }

    private static final class Trace {
        float envelope, amplitude, amplitudeVelocity, glowFast, glowSpring, glowSpringVelocity, glowSlow, glow;
        final float[] phases = new float[4];
        final float[] history = new float[HISTORY * 5];
        int head;

        Trace(float p0, float p1, float p2, float p3) { reset(p0, p1, p2, p3); }

        void reset(float p0, float p1, float p2, float p3) {
            envelope = amplitude = amplitudeVelocity = glowFast = glowSpring = glowSpringVelocity = glowSlow = glow = 0.0f;
            phases[0] = p0; phases[1] = p1; phases[2] = p2; phases[3] = p3;
            Arrays.fill(history, 0.0f);
            head = 0;
        }

        void tick(Voice voice, float live, float speed, float responseHz, float h) {
            envelope = expLerp(envelope, voice.level, h, voice.level > envelope ? 0.022f : RELEASE_S);
            float w = TAU * responseHz;
            amplitudeVelocity += (-w * w * (amplitude - envelope) - 2.0f * 0.52f * w * amplitudeVelocity) * h;
            amplitude += amplitudeVelocity * h;

            glowFast = expLerp(glowFast, voice.level, h, voice.level > glowFast ? 0.045f : 0.13f);
            float gw = TAU * 3.6f;
            glowSpringVelocity += (-gw * gw * (glowSpring - glowFast) - 2.0f * 0.50f * gw * glowSpringVelocity) * h;
            glowSpring += glowSpringVelocity * h;
            glowSlow = expLerp(glowSlow, voice.level, h, voice.level > glowSlow ? 0.15f : 0.70f);

            float swell = 0.8f * Math.max(glowSpring - 0.25f, 0.0f) + 0.04f * Math.max(voice.kick, -0.5f);
            glow = Math.min(Math.max(swell, 0.0f) + 0.42f * glowSlow + 0.20f * voice.energy, 1.15f) * live;

            float go = 0.6f + 1.1f * Math.min(envelope * 1.6f, 1.0f);
            for (int c = 0; c < 4; c++) {
                phases[c] = (phases[c] + h * TAU * SPEEDS[c] * go * speed) % TAU;
            }
            float emphasis = 0.35f + 0.65f * Math.min(voice.band / (voice.band + 0.06f), 2.0f);
            int offset = head * 5;
            float amp = Math.max(amplitude, 0.0f) * live;
            history[offset] = amp;
            for (int c = 0; c < 4; c++) {
                history[offset + 1 + c] = amp * BASE[c] * emphasis;
            }
            head = (head + 1) % HISTORY;
        }

        float past(float delay, int channel) {
            float d = Math.min(delay / STEP, HISTORY - 2);
            int i = (int) Math.floor(d);
            float k = d - i;
            int a = (head + 2 * HISTORY - 1 - i) % HISTORY;
            int b = (a + HISTORY - 1) % HISTORY;
            return history[a * 5 + channel] * (1.0f - k) + history[b * 5 + channel] * k;
        }
    }

    private static final class Spring {
        private static final float CRITICAL_TOLERANCE = 1e-4f;
        float x, v, target;

        static Spring at(float value) {
            Spring s = new Spring();
            s.x = s.target = value;
            return s;
        }

        void jump(float value) { x = target = value; v = 0.0f; }

        void stepTo(float nextTarget, float duration, float bounce, float dt) {
            target = nextTarget;
            if (dt <= 0.0f || !Float.isFinite(dt)) {
                return;
            }
            float omega = TAU / Math.max(duration, 0.01f);
            float zeta = bounce >= 0.0f ? Math.max(1.0f - bounce, 0.0f) : 1.0f / Math.max(1.0f + bounce, 0.01f);
            float x0 = x - target, v0 = v;
            if (zeta < 1.0f - CRITICAL_TOLERANCE) {
                float decay = zeta * omega;
                float omegaD = omega * (float) Math.sqrt(1.0f - zeta * zeta);
                float exp = (float) Math.exp(-decay * dt);
                float cos = (float) Math.cos(omegaD * dt);
                float sinOverD = (float) Math.sin(omegaD * dt) / omegaD;
                x = target + exp * (x0 * (cos + decay * sinOverD) + v0 * sinOverD);
                v = exp * (-x0 * omega * omega * sinOverD + v0 * (cos - decay * sinOverD));
            } else if (zeta > 1.0f + CRITICAL_TOLERANCE) {
                float rootSum = zeta + (float) Math.sqrt(zeta * zeta - 1.0f);
                float slowRoot = -omega / rootSum, fastRoot = -omega * rootSum;
                float denom = slowRoot - fastRoot;
                float slowExp = (float) Math.exp(slowRoot * dt), fastExp = (float) Math.exp(fastRoot * dt);
                x = target + ((-fastRoot * slowExp + slowRoot * fastExp) * x0 + (slowExp - fastExp) * v0) / denom;
                v = (slowRoot * fastRoot * (fastExp - slowExp) * x0 + (slowRoot * slowExp - fastRoot * fastExp) * v0) / denom;
            } else {
                float exp = (float) Math.exp(-omega * dt);
                float c = v0 + omega * x0;
                x = target + (x0 + c * dt) * exp;
                v = (v0 - omega * c * dt) * exp;
            }
        }
    }

    private static final class ScanState {
        static final int ENTER = 0, PROCESS = 1, WORK = 2, CLEAR = 3;
        int kind;
        float helix, decay, tail, grid, reach, head, unfold, iron, front, beam, beamAt, field, glow, swell;
        float halfWidth, workTime, workPeriod, workSpeed, flowOffset, flowSpacing;
        boolean isPulse;

        void setWorkParams(boolean pulse, float wTime, float wPeriod, float wSpeed, float fOffset, float fSpacing, float halfW) {
            isPulse = pulse; workTime = wTime; workPeriod = wPeriod; workSpeed = wSpeed;
            flowOffset = fOffset; flowSpacing = fSpacing; halfWidth = halfW;
        }

        void evalAt(float x, float[] out) {
            if (kind == ENTER) {
                float d = Math.abs(x);
                float drawn = unfold * (1.0f - smoothstep(Math.max(reach - 14.0f, 0.0f), Math.max(reach, 0.001f), d));
                float amp = drawn * (1.0f - smoothstep(Math.max(reach - 22.0f, 0.0f), Math.max(reach - 3.0f, 0.001f), d));
                out[0] = amp;
                out[1] = amp + head * bump(d - reach, 6.0f);
                out[2] = 1.8f * unfold * (head / 2.8f) * bump(d - Math.max(reach - 14.0f, 0.0f), 14.0f);
            } else if (kind == PROCESS) {
                out[0] = iron;
                out[1] = iron + head * bump(x - front, 5.0f);
                out[2] = 0.0f;
            } else if (kind == WORK) {
                float light = evalWorkingLight(x);
                out[0] = 1.0f;
                out[1] = 1.0f + head * light;
                out[2] = swell * light;
            } else {
                float d = Math.abs(x);
                float keep = field * smoothstep(front - 12.0f, front - 2.0f, d);
                float light = evalWorkingLight(x);
                out[0] = keep;
                out[1] = keep * (1.0f + glow * light) + head * bump(d - front, 6.0f) + beam * bump(x - beamAt, 5.0f);
                out[2] = keep * swell * light;
            }
        }

        private float evalWorkingLight(float x) {
            if (!isPulse) {
                float sp = Math.max(flowSpacing, 1.0f);
                return bump(RamblerWaveformPrimitives.positiveMod(x - flowOffset + sp * 0.5f, sp) - sp * 0.5f, 7.0f);
            }
            float d = Math.abs(x), light = 0.0f;
            float age = RamblerWaveformPrimitives.positiveMod(workTime, Math.max(workPeriod, 0.05f));
            while (age * workSpeed < halfWidth + 12.0f && age <= workTime + 1e-4f) {
                float radius = age * workSpeed;
                float fade = smoothstep(0.0f, RING_BIRTH, age)
                        * (1.0f - 0.6f * smoothstep(0.3f * halfWidth, halfWidth, radius));
                light += bump(d - radius, 6.0f) * fade;
                age += workPeriod;
            }
            return Math.min(light, 1.0f);
        }
    }
}
