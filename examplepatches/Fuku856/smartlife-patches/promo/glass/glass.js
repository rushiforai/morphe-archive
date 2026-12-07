/*
 * WebGL2 renderer and motion model for the SmartLife Liquid Glass bar, ported from
 * extensions/smartlife/src/main/java/app/smartlife/extension/glass (GlassBackdrop,
 * GlassPyramid, GlassDrawable, GlassLensDrawable, GlassController, GlassTouch,
 * GlassSurfaceMotion, GlassSpring), itself adapted from nich87-patches (GPLv3).
 */
'use strict';
(() => {

const { CONFIG, drawContent, drawTabPage, TAB_PAGES, smartSubAt, loadAssets, drawTabs, drawBefore, drawUnder, roundRect, tabWeight, springOut } = window.GlassScene;
const S = window.GlassShaders;

/* ------------------------------------------------------------------ springs */

class Spring {
    constructor(stiffness, dampingRatio, tolerance) {
        this.stiffness = stiffness;
        this.damping = 2 * dampingRatio * Math.sqrt(stiffness);
        this.tolerance = tolerance;
        this.value = 0; this.target = 0; this.velocity = 0;
    }
    snap(v) { this.value = this.target = v; this.velocity = 0; }
    advance(seconds) {
        const steps = Math.max(1, Math.ceil(seconds / 0.004));
        const dt = seconds / steps;
        for (let i = 0; i < steps; i++) {
            this.velocity += (this.stiffness * (this.target - this.value) - this.damping * this.velocity) * dt;
            this.value += this.velocity * dt;
        }
        if (Math.abs(this.target - this.value) < this.tolerance && Math.abs(this.velocity) < this.tolerance * 20) {
            this.snap(this.target);
        }
    }
}

/* -------------------------------------------------------------- bar layout */

function barLayout(density) {
    const W = CONFIG.screenW, H = CONFIG.screenH;
    const wdp = Math.min(W - 2 * CONFIG.sideMargin, Math.max(1, CONFIG.tabs.length) * 96 + 8);
    const leftDp = (W - wdp) / 2;
    const topDp = H - CONFIG.navInset - CONFIG.bottomGap - CONFIG.barH;
    const pad = Math.ceil(64 * density);           // GlassBackdrop.SAMPLE_PADDING_DP
    const w = wdp * density, h = CONFIG.barH * density;
    const align = 64;                               // GlassPyramid.ALIGN
    const capW = Math.ceil((Math.ceil(w) + pad * 2) / align) * align;
    const capH = Math.ceil((Math.ceil(h) + pad * 2) / align) * align;
    // Tabs share the width by weight (see tabWeight), read live so a tab can be removed
    // mid-clip. Item positions in the clips count only the room the tabs take.
    const weights = () => CONFIG.tabs.map(tabWeight);
    const slotWdp = () => (wdp - 8) / Math.max(1, weights().reduce((a, b) => a + b, 0));
    return {
        wdp, leftDp, topDp, pad, w, h, capW, capH,
        left: leftDp * density, top: topDp * density,
        get itemWdp() { return slotWdp(); },
        get itemWidth() { return slotWdp() * density; },
        itemCenter(i) {
            const ws = weights();
            let before = 0;
            for (let k = 0; k < i; k++) before += ws[k];
            return (4 + (before + ws[i] / 2) * slotWdp()) * density;
        },
    };
}

/* ------------------------------------------------------------ motion model */

/** GlassController + GlassTouch + GlassSurfaceMotion, driven by synthetic pointer events. */
class Motion {
    constructor(density) {
        this.d = density;
        this.L = barLayout(density);
        this.position = new Spring(520, 0.78, 0.15);
        this.width = new Spring(520, 0.85, 0.15);
        this.pressure = new Spring(400, 0.72, 0.001);
        this.shape = new Spring(360, 0.38, 0.001);
        this.engagement = new Spring(400, 0.72, 0.001);
        this.parallax = new Spring(320, 0.82, 0.001);
        this.selected = CONFIG.selected;
        this.position.snap(this.L.itemCenter(this.selected));
        this.width.snap(this.L.itemWidth);
        this.held = -1;
        this.samples = [];
        this.time = 0;
        this.publish();
    }
    itemAt(x) {
        let best = 0, dist = Infinity;
        for (let i = 0; i < CONFIG.tabs.length; i++) {
            if (tabWeight(CONFIG.tabs[i]) < 0.5) continue;
            const d = Math.abs(x - this.L.itemCenter(i));
            if (d < dist) { dist = d; best = i; }
        }
        return best;
    }
    speed() {
        const s = this.samples;
        if (s.length < 2) return 0;
        const a = s[0], b = s[s.length - 1];
        const dt = b.t - a.t;
        const v = dt > 0 ? (b.x - a.x) / dt : 0;
        const max = 8000 * this.d;
        return Math.max(-max, Math.min(max, v));
    }
    track(x) {
        this.samples.push({ t: this.time, x });
        while (this.samples.length > 2 && this.time - this.samples[0].t > 0.1) this.samples.shift();
    }
    moveTo(i) { this.position.target = this.L.itemCenter(i); this.width.target = this.L.itemWidth; }
    surfaceMove(x) {
        this.parallax.target = Math.max(-1, Math.min(1, x * 2 / this.L.w - 1));
    }
    down(x) {
        this.held = this.itemAt(x);
        this.downX = x;
        this.dragging = false;
        this.samples = [];
        this.track(x);
        this.moveTo(this.held);
        this.pressure.target = 1;
        this.engagement.target = 1;
        this.surfaceMove(x);
    }
    move(x) {
        if (this.held < 0) return;
        this.track(x);
        this.surfaceMove(x);
        const slop = 8 * this.d;
        if (!this.dragging && Math.abs(x - this.downX) > slop) this.dragging = true;
        if (this.dragging) this.drag(x, this.speed());
    }
    drag(x, speed) {
        const d = this.d;
        const half = this.selectionWidth * 0.625;
        const constrained = Math.max(half, Math.min(this.L.w - half, x));
        const overshoot = x - constrained;
        this.position.target = constrained + Math.sign(overshoot) * d * 4
            * (1 - Math.exp(-Math.abs(overshoot) / (d * 20)));
        let deformation = Math.min(0.14, Math.abs(speed) / (d * 12000));
        if (Math.abs(overshoot) > d) {
            if (this.shape.target >= 0) this.shape.velocity -= Math.min(3, Math.abs(speed) / (d * 1000));
            deformation = -0.12;
        }
        this.shape.target = deformation;
    }
    up(x) {
        if (this.held < 0) return;
        this.track(x);
        const slop = 8 * this.d;
        this.dragging = this.dragging || Math.abs(x - this.downX) > slop;
        const destination = this.dragging ? this.itemAt(x) : this.held;
        const velocity = this.speed();
        this.held = -1;
        this.selected = destination;
        this.pressure.target = 0;
        this.engagement.target = 0;
        this.parallax.target = 0;
        this.shape.target = 0;
        this.shape.velocity -= Math.min(2.8, Math.abs(velocity) / (this.d * 1500));
        this.moveTo(this.selected);
    }
    step(dt) {
        this.time += dt;
        for (const s of [this.position, this.width, this.pressure, this.shape, this.engagement, this.parallax]) {
            s.advance(dt);
        }
        this.publish();
    }
    publish() {
        this.center = this.position.value;
        this.selectionWidth = this.width.value;
        this.press = Math.max(0, Math.min(1, this.pressure.value));
        this.deformation = Math.max(-0.16, Math.min(0.16, this.shape.value));
        this.engage = Math.max(0, Math.min(1, this.engagement.value));
        this.par = Math.max(-1, Math.min(1, this.parallax.value));
    }
}

/* ---------------------------------------------------------------- timeline */

const ease = (t) => t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;

/** Value of a keyframe track [[t, v], ...] at time t, eased between keys. */
function trackAt(keys, t) {
    if (t <= keys[0][0]) return keys[0][1];
    for (let i = 1; i < keys.length; i++) {
        if (t <= keys[i][0]) {
            const [t0, v0] = keys[i - 1], [t1, v1] = keys[i];
            const easing = keys[i][2] || ease;
            return v0 + (v1 - v0) * easing((t - t0) / (t1 - t0));
        }
    }
    return keys[keys.length - 1][1];
}

/**
 * A clip: strokes are finger contacts on the bar (x in "item index" units, so -0.4 means
 * past the left edge), scroll is the content scroll in dp.
 */
const CLIPS = {
    demo: {
        duration: 8,
        selected: 0,
        scroll: [[0, 0], [3.6, 330], [6.2, 330], [7.6, 140]],
        strokes: [
            { keys: [[0.8, 0], [1.05, 0], [2.25, 3], [2.55, 3], [3.15, 1], [3.35, 1]] },
            { keys: [[4.1, 3], [4.24, 3]] },
            { keys: [[5.1, 3], [5.3, 3], [5.85, -0.45, (t) => t * t], [6.0, -0.45]] },
        ],
    },
    // "Show tab labels" off: labels fade out and the icons settle in the middle, then a drag.
    labels: {
        duration: 6,
        selected: 0,
        scroll: [[0, 0], [6, 200]],
        labels: [[0, 1], [1.0, 1], [1.9, 0]],
        strokes: [
            { keys: [[2.6, 0], [2.85, 0], [4.0, 2], [4.3, 2]] },
        ],
    },
    // "Hide navigation tabs": the stock five tabs, then Mall shrinks away and the other four
    // spread out to share the bar; a swipe shows the bar working with four.
    tabs: {
        duration: 6.5,
        selected: 0,
        scroll: [[0, 0], [6.5, 260]],
        remove: { Mall: [1.3, 1.3] },
        strokes: [
            { keys: [[3.2, 0], [3.45, 0], [4.7, 3], [5.0, 3]] },
        ],
    },
    // The same, Mall and then Explore, leaving Home / Smart / Me.
    tabs2: {
        duration: 7.5,
        selected: 0,
        scroll: [[0, 0], [7.5, 300]],
        remove: { Mall: [1.2, 1.3], Explore: [2.15, 1.3] },
        strokes: [
            { keys: [[4.1, 0], [4.35, 0], [5.6, 2], [5.9, 2]] },
        ],
    },
    // Before/after on the home tab: the unpatched app (AI Plus badge, recommendations, Hey
    // Tuya AI bar, stock bottom bar), each removed in turn, then the glass bar rises in place
    // of the stock one and gets a swipe. before: { piece: [start, duration] }.
    cleanup: {
        duration: 10.2,
        selected: 0,
        home: 'short',
        scroll: [[0, 0]],
        before: { plus: [0.9, 1.2], rec: [2.3, 1.3], ai: [3.8, 1.2], nav: [5.2, 1.9] },
        strokes: [
            { keys: [[7.7, 0], [7.95, 0], [9.2, 3], [9.5, 3]] },
        ],
    },
    // Before/after on the Smart tab, Automation selected: the Smart App tab pops while
    // Tap-to-Run and Automation slide over; then down the list, "Recommend" pops and the page
    // settles back to its new end. The AI bar and stock bar are already gone (shown on Home),
    // so the glass bar is there from the start.
    smartTab: {
        duration: 7.4,
        selected: 1,
        page: 'automation',
        scroll: [[0, 0], [2.3, 0], [3.5, 480], [5.2, 480], [6.3, 85]],
        before: { app: [0.6, 1.4], recommend: [3.8, 1.3] },
        strokes: [],
    },
    // A tour of the tabs: tap Smart, Explore and Me (each shows its own page), then drag the
    // lens back to Home.
    tour: {
        duration: 8.6,
        selected: 0,
        scroll: [[0, 0], [1.0, 120]],
        strokes: [
            { keys: [[1.4, 1], [1.56, 1]] },
            { keys: [[3.0, 2], [3.16, 2]] },
            { keys: [[4.6, 3], [4.76, 3]] },
            { keys: [[6.1, 3], [6.35, 3], [7.25, 0], [7.5, 0]] },
        ],
    },
    drag: {
        duration: 6,
        selected: 0,
        scroll: [[0, 120], [6, 420]],
        strokes: [
            { keys: [[0.6, 0], [0.85, 0], [2.4, 3], [2.7, 3], [4.2, 1.2], [4.5, 1]] },
        ],
    },
};

class Timeline {
    constructor(clip, motion) {
        this.clip = clip;
        this.motion = motion;
        this.active = new Set();
        // Start with the tabs as the clip has them at 0 s, the selection on its tab.
        this.applyWeights(0);
        motion.position.snap(motion.L.itemCenter(motion.selected));
        motion.width.snap(motion.L.itemWidth);
        motion.publish();
    }
    applyWeights(t) {
        // clip.remove: { label: [start, duration] }. Progress runs linearly in time; the
        // easing lives in GlassScene's removal().
        const remove = this.clip.remove || {};
        let changed = false;
        for (const tab of CONFIG.tabs) {
            const r = remove[tab.label];
            const out = r ? Math.max(0, Math.min(1, (t - r[0]) / r[1])) : undefined;
            if (out !== tab.out) { tab.out = out; changed = true; }
        }
        return changed;
    }
    itemX(v) {
        const L = this.motion.L;
        // Fractional item positions, extrapolated past both ends.
        return (4 + (v + 0.5) * L.itemWdp) * this.motion.d;
    }
    apply(t) {
        const m = this.motion;
        // When tabs move, the selection follows its tab on the springs.
        if (this.applyWeights(t) && m.held < 0) m.moveTo(m.selected);
        this.clip.strokes.forEach((stroke, i) => {
            const start = stroke.keys[0][0], end = stroke.keys[stroke.keys.length - 1][0];
            const x = this.itemX(trackAt(stroke.keys, Math.min(t, end)));
            if (t >= start && t < end) {
                if (!this.active.has(i)) { this.active.add(i); m.down(x); } else m.move(x);
            } else if (t >= end && this.active.has(i)) {
                this.active.delete(i);
                m.up(x);
            }
        });
        CONFIG.labelMix = this.clip.labels ? trackAt(this.clip.labels, t) : 1;
        const before = this.clip.before;
        CONFIG.before = before ? Object.fromEntries(['plus', 'rec', 'ai', 'nav', 'app', 'recommend'].map((k) =>
            [k, before[k] ? Math.max(0, Math.min(1, (t - before[k][0]) / before[k][1])) : 1])) : null;
        // As the glass bar comes in, its tabs spring up one after another.
        let k = 0;
        for (const tab of CONFIG.tabs) {
            if (!before || tabWeight(tab) < 0.5) { tab.pop = undefined; continue; }
            tab.pop = Math.max(0, Math.min(1, (CONFIG.before.nav - 0.55 - 0.07 * k++) / 0.38));
        }
        return trackAt(this.clip.scroll, t);
    }
}

/* ---------------------------------------------------------------- renderer */

class GlassRenderer {
    constructor(canvas) {
        this.canvas = canvas;
        const gl = canvas.getContext('webgl2', { premultipliedAlpha: true, alpha: false, antialias: false,
            preserveDrawingBuffer: true });
        if (!gl) throw new Error('WebGL2 is not available');
        this.gl = gl;
        gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL, true);
        gl.pixelStorei(gl.UNPACK_PREMULTIPLY_ALPHA_WEBGL, true);
        this.quad = gl.createBuffer();
        gl.bindBuffer(gl.ARRAY_BUFFER, this.quad);
        gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([0, 0, 1, 0, 0, 1, 1, 1]), gl.STATIC_DRAW);
        this.programs = {};
        for (const name of ['BLIT', 'CONTENT', 'DOWNSAMPLE', 'MIP', 'REGULAR', 'LENS', 'LENS_CONTENT']) {
            this.programs[name] = this.program(S[name]);
        }
        this.density = 0;
    }

    program(fs) {
        const gl = this.gl;
        const compile = (type, src) => {
            const sh = gl.createShader(type);
            gl.shaderSource(sh, src);
            gl.compileShader(sh);
            if (!gl.getShaderParameter(sh, gl.COMPILE_STATUS)) throw new Error(gl.getShaderInfoLog(sh));
            return sh;
        };
        const p = gl.createProgram();
        gl.attachShader(p, compile(gl.VERTEX_SHADER, S.VS));
        gl.attachShader(p, compile(gl.FRAGMENT_SHADER, fs));
        gl.bindAttribLocation(p, 0, 'aPos');
        gl.linkProgram(p);
        if (!gl.getProgramParameter(p, gl.LINK_STATUS)) throw new Error(gl.getProgramInfoLog(p));
        const uniforms = {};
        const n = gl.getProgramParameter(p, gl.ACTIVE_UNIFORMS);
        for (let i = 0; i < n; i++) {
            const info = gl.getActiveUniform(p, i);
            const name = info.name.replace(/\[0\]$/, '');
            uniforms[name] = gl.getUniformLocation(p, info.name);
        }
        return { p, u: uniforms };
    }

    texture(w, h, source) {
        const gl = this.gl;
        const tex = gl.createTexture();
        gl.bindTexture(gl.TEXTURE_2D, tex);
        if (source) gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, gl.RGBA, gl.UNSIGNED_BYTE, source);
        else gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA8, w, h, 0, gl.RGBA, gl.UNSIGNED_BYTE, null);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.LINEAR);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
        gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
        return tex;
    }

    target(w, h) {
        const gl = this.gl;
        const tex = this.texture(w, h);
        const fb = gl.createFramebuffer();
        gl.bindFramebuffer(gl.FRAMEBUFFER, fb);
        gl.framebufferTexture2D(gl.FRAMEBUFFER, gl.COLOR_ATTACHMENT0, gl.TEXTURE_2D, tex, 0);
        return { tex, fb, w, h };
    }

    upload(tex, canvas) {
        const gl = this.gl;
        gl.bindTexture(gl.TEXTURE_2D, tex);
        gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, gl.RGBA, gl.UNSIGNED_BYTE, canvas);
    }

    async setDensity(density) {
        if (this.density === density) return;
        this.density = density;
        const L = this.L = barLayout(density);
        this.assets = await loadAssets();
        const contentCanvas = await drawContent(density);
        this.contentSize = [contentCanvas.width, contentCanvas.height];
        this.content = this.texture(0, 0, contentCanvas);
        // The Smart, Explore and Me pages, shown while the selection is on their tab (by tab index).
        this.tabPages = {};
        for (const key of Object.keys(TAB_PAGES)) {
            const pageCanvas = await drawTabPage(key, density);
            this.tabPages[key] = { size: [pageCanvas.width, pageCanvas.height],
                tex: this.texture(0, 0, pageCanvas), maxScroll: TAB_PAGES[key].maxScroll };
        }
        this.smartSub = 'tapRun';

        // GlassBackdrop.recordBackdrop: the largest blur radius decides the pyramid depth.
        const sizeDp = Math.min(L.w, L.h) / density;
        const t = Math.max(0, Math.min(1, (sizeDp - 48) / 112));
        const faceRadius = (1.5 + 4.5 * t) * density * 0.4;
        const bleedRadius = t > 0 ? Math.min(0.7 * sizeDp, 160) * 0.5 * density * 0.4 : 0;
        const shadowRadius = t > 0 ? 8 * density : 0;
        const maxRadius = Math.max(faceRadius, bleedRadius, shadowRadius);
        const lod = Math.log2(maxRadius < 2 ? 1 + 0.5 * maxRadius : maxRadius);
        this.levelCount = Math.min(6, Math.ceil(lod) + 1);

        this.capture = this.target(L.capW, L.capH);
        this.levels = [];
        let w = L.capW / 4, h = L.capH / 4;
        for (let i = 0; i < this.levelCount; i++) {
            this.levels.push(this.target(w, h));
            w = Math.max(1, Math.floor(w / 2));
            h = Math.max(1, Math.floor(h / 2));
        }
        this.surface = this.target(L.capW, L.capH);
        this.scene = this.target(L.capW, L.capH);
        this.lens = this.target(L.capW, L.capH);
        this.bar = this.target(L.capW, L.capH);

        this.overlayCanvas = document.createElement('canvas');
        this.overlayCanvas.width = L.capW;
        this.overlayCanvas.height = L.capH;
        this.overlay = this.texture(L.capW, L.capH);
        this.inkCanvas = document.createElement('canvas');
        this.inkCanvas.width = L.capW;
        this.inkCanvas.height = L.capH;
        this.ink = this.texture(L.capW, L.capH);
        this.inkSelected = -1;

        // The unpatched chrome (scene.js drawBefore), over everything, at screen size.
        this.screenCanvas = document.createElement('canvas');
        this.screenCanvas.width = Math.round(CONFIG.screenW * density);
        this.screenCanvas.height = Math.round(CONFIG.screenH * density);
        this.screenTex = this.texture(this.screenCanvas.width, this.screenCanvas.height);
        // Unpatched pieces of the page itself (scene.js drawUnder), under the bar.
        this.underCanvas = document.createElement('canvas');
        this.underCanvas.width = this.screenCanvas.width;
        this.underCanvas.height = this.screenCanvas.height;
        this.underTex = this.texture(this.underCanvas.width, this.underCanvas.height);
    }

    /**
     * The page on screen: 'clip' (the clip's own content) while the selection is on the clip's
     * starting tab, else that tab's page from TAB_PAGES ('Smart', 'Smart/automation', ...).
     */
    pageKey(m) {
        if (m.selected === CONFIG.selected) return 'clip';
        const label = CONFIG.tabs[m.selected].label;
        if (label === 'Smart') return this.smartSub === 'automation' ? 'Smart/automation' : 'Smart';
        return this.tabPages[label] ? label : 'clip';
    }
    maxScroll(key) {
        return key === 'clip' ? Math.max(0, CONFIG.contentH - CONFIG.screenH) : this.tabPages[key].maxScroll;
    }
    /** A tap on the page at (x, y) screen dp: on the Smart page, switches Tap-to-Run / Automation. */
    tapContent(m, x, y, scrollDp) {
        const key = this.pageKey(m);
        if (!key.startsWith('Smart')) return false;
        const sub = smartSubAt(x, y + scrollDp);
        if (!sub || sub === this.smartSub) return false;
        this.smartSub = sub;
        return true;
    }

    pass(name, target, uniforms, textures, blend, rect) {
        const gl = this.gl;
        const prog = this.programs[name];
        gl.useProgram(prog.p);
        const w = target ? target.w : this.canvas.width;
        const h = target ? target.h : this.canvas.height;
        gl.bindFramebuffer(gl.FRAMEBUFFER, target ? target.fb : null);
        gl.viewport(0, 0, w, h);
        if (blend) {
            gl.enable(gl.BLEND);
            gl.blendFunc(gl.ONE, gl.ONE_MINUS_SRC_ALPHA);
        } else gl.disable(gl.BLEND);
        const u = prog.u;
        if (u.uRect) gl.uniform4fv(u.uRect, rect || [0, 0, w, h]);
        if (u.uTarget) gl.uniform2f(u.uTarget, w, h);
        if (u.uOut) gl.uniform2f(u.uOut, w, h);
        let unit = 0;
        for (const [key, tex] of Object.entries(textures || {})) {
            if (!u[key]) continue;
            gl.activeTexture(gl.TEXTURE0 + unit);
            gl.bindTexture(gl.TEXTURE_2D, tex);
            gl.uniform1i(u[key], unit++);
        }
        for (const [key, v] of Object.entries(uniforms || {})) {
            const loc = u[key];
            if (!loc) continue;
            if (typeof v === 'number') gl.uniform1f(loc, v);
            else if (v.length === 2) gl.uniform2fv(loc, v);
            else if (v.length === 4) gl.uniform4fv(loc, v);
            else if (v.length === 12) gl.uniform2fv(loc, v);
        }
        gl.bindBuffer(gl.ARRAY_BUFFER, this.quad);
        gl.enableVertexAttribArray(0);
        gl.vertexAttribPointer(0, 2, gl.FLOAT, false, 0, 0);
        gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4);
    }

    clear(target) {
        const gl = this.gl;
        gl.bindFramebuffer(gl.FRAMEBUFFER, target.fb);
        gl.viewport(0, 0, target.w, target.h);
        gl.clearColor(0, 0, 0, 0);
        gl.clear(gl.COLOR_BUFFER_BIT);
    }

    drawOverlay(m) {
        const L = this.L, d = this.density;
        const ctx = this.overlayCanvas.getContext('2d');
        ctx.setTransform(1, 0, 0, 1, 0, 0);
        ctx.clearRect(0, 0, L.capW, L.capH);
        // GlassDrawable: the resting selection pill under the tab items.
        const inset = 4 * d;
        if (m.selectionWidth > 0) {
            const width = Math.min(L.w - inset * 2, m.selectionWidth);
            const left = Math.max(inset, Math.min(L.w - inset - width, m.center - width / 2));
            const alpha = 0.045 * (1 - m.press);
            ctx.fillStyle = `rgba(0,0,0,${alpha})`;
            const hh = L.h - 2 * inset;
            roundRect(ctx, L.pad + left, L.pad + inset, width, hh, hh / 2);
            ctx.fill();
        }
        drawTabs(this.overlayCanvas, L, d, m.selected, null, this.assets.icons);
        this.upload(this.overlay, this.overlayCanvas);
        const inkKey = m.selected + ':' + CONFIG.labelMix + ':' + CONFIG.tabs.map((tab) => tab.out + '/' + tab.pop).join();
        if (this.inkSelected !== inkKey) {
            const ic = this.inkCanvas.getContext('2d');
            ic.setTransform(1, 0, 0, 1, 0, 0);
            ic.clearRect(0, 0, L.capW, L.capH);
            drawTabs(this.inkCanvas, L, d, m.selected, CONFIG.activeColor, this.assets.icons);
            this.upload(this.ink, this.inkCanvas);
            this.inkSelected = inkKey;
        }
    }

    /**
     * Renders one frame. view = {x, y, w, h} in dp: the part of the screen shown in the canvas,
     * whose size must be view.w/h times the density.
     */
    render(m, scrollDp, view) {
        const L = this.L, d = this.density;
        // The page follows the selected tab: away from the clip's own tab, Smart, Explore and Me
        // show their own (unscrolled) pages.
        const key = this.pageKey(m);
        const tabPage = key === 'clip' ? undefined : this.tabPages[key];
        const onTabPage = !!tabPage;
        const content = onTabPage ? tabPage.tex : this.content;
        const contentSize = onTabPage ? tabPage.size : this.contentSize;
        if (onTabPage) scrollDp = Math.max(0, Math.min(tabPage.maxScroll, scrollDp));
        const bg = CONFIG.background;
        const originX = L.left - L.pad, originY = L.top - L.pad;

        const under = !onTabPage && drawUnder(this.underCanvas, d, scrollDp, this.assets.before);
        if (under) this.upload(this.underTex, this.underCanvas);
        const underRect = (x, y) => [-x, -y, this.underCanvas.width, this.underCanvas.height];

        // GlassPyramid.record: the capture around the bar, its 1/4 base and the mip chain.
        this.pass('CONTENT', this.capture, {
            uContentSize: contentSize, uOrigin: [originX, originY + scrollDp * d], uBackground: bg,
        }, { uContent: content });
        if (under) this.pass('BLIT', this.capture, { uAlpha: 1 }, { uTex: this.underTex }, true, underRect(originX, originY));
        this.pass('DOWNSAMPLE', this.levels[0], { sceneSize: [L.capW, L.capH] }, { scene: this.capture.tex });
        for (let i = 1; i < this.levelCount; i++) {
            const prev = this.levels[i - 1];
            this.pass('MIP', this.levels[i], { sceneSize: [prev.w, prev.h] }, { scene: prev.tex });
        }

        // GlassBackdrop.recordBackdrop: the glass face.
        const levelSize = [];
        const textures = {};
        for (let i = 0; i < 6; i++) {
            const lv = this.levels[Math.min(i, this.levelCount - 1)];
            levelSize.push(lv.w, lv.h);
            textures['uL' + i] = lv.tex;
        }
        this.pass('REGULAR', this.surface, {
            levelSize, lastLevel: this.levelCount - 1, captureSize: [L.capW, L.capH],
            extent: [L.w, L.h], cornerRadius: Math.min(L.w, L.h) / 2,
            center: [L.pad + L.w / 2, L.pad + L.h / 2], density: d, dark: 0,
            light: [-0.35 + m.par * 0.45, -0.85], interaction: m.engage, parallax: m.par * 8 * d,
        }, textures);

        // The bar layer: glass face, selection pill and tabs, then the lifted lens.
        this.drawOverlay(m);
        this.clear(this.bar);
        this.pass('BLIT', this.bar, { uAlpha: 1 }, { uTex: this.surface.tex }, true);
        this.pass('BLIT', this.bar, { uAlpha: 1 }, { uTex: this.overlay }, true);

        if (m.press > 0.001) {
            // GlassLensDrawable: lens bounds; GlassBackdrop.drawLens: what the lens sees.
            const inset = 4 * d;
            const expansion = 16 * d * m.press;
            const lw = (m.selectionWidth + expansion) * (1 + m.deformation);
            const lh = (L.h - 2 * inset + expansion) / (1 + m.deformation);
            const center = [L.pad + m.center, L.pad + L.h / 2];
            this.pass('BLIT', this.scene, { uAlpha: 1 }, { uTex: this.capture.tex }, false);
            this.pass('BLIT', this.scene, { uAlpha: 1 }, { uTex: this.surface.tex }, true);
            this.pass('LENS', this.lens, { extent: [lw, lh], center, density: d, lift: m.press, dark: 0 },
                { scene: this.scene.tex });
            this.pass('LENS_CONTENT', this.lens, { extent: [lw, lh], center, density: d, lift: m.press },
                { scene: this.ink }, true);
            this.pass('BLIT', this.bar, { uAlpha: m.press }, { uTex: this.lens.tex }, true);
        }

        // Screen: content, then the bar layer with GlassSurfaceMotion's scale and shift.
        const vx = view.x * d, vy = view.y * d;
        this.pass('CONTENT', null, {
            uContentSize: contentSize, uOrigin: [vx, vy + scrollDp * d], uBackground: bg,
        }, { uContent: content });
        if (under) this.pass('BLIT', null, { uAlpha: 1 }, { uTex: this.underTex }, true, underRect(vx, vy));
        // In a before/after clip the glass bar springs up as the stock bar sinks away:
        // from below and smaller, overshooting a little before it settles.
        const nav = CONFIG.before ? CONFIG.before.nav : 1;
        const q = Math.max(0, Math.min(1, (nav - 0.42) / 0.58));
        const spring = springOut(q);
        const rise = Math.min(1, q * 5);
        const grow = 0.82 + 0.18 * spring;
        const sx = (1 + 0.018 * m.engage) * grow, sy = (1 + 0.06 * m.engage) * grow;
        const cx = L.left + L.w / 2 + m.par * 6 * d, cy = L.top + L.h / 2 + (1 - spring) * 46 * d;
        const rx = cx + (originX - (L.left + L.w / 2)) * sx;
        const ry = cy + (originY - (L.top + L.h / 2)) * sy;
        if (rise > 0) {
            this.pass('BLIT', null, { uAlpha: rise }, { uTex: this.bar.tex }, true,
                [rx - vx, ry - vy, L.capW * sx, L.capH * sy]);
        }
        if (CONFIG.before && !onTabPage) {
            drawBefore(this.screenCanvas, d, scrollDp, this.assets.before);
            this.upload(this.screenTex, this.screenCanvas);
            this.pass('BLIT', null, { uAlpha: 1 }, { uTex: this.screenTex }, true,
                [-vx, -vy, this.screenCanvas.width, this.screenCanvas.height]);
        }
    }
}

/* ------------------------------------------------------------------- views */

const VIEWS = {
    // The whole phone screen.
    screen: (d) => ({ x: 0, y: 0, w: CONFIG.screenW, h: CONFIG.screenH }),
    // A close-up around the bar, 16:9.
    closeup: (d) => {
        const L = barLayout(d);
        const w = CONFIG.screenW, h = w * 9 / 16;
        return { x: 0, y: L.topDp + CONFIG.barH / 2 - h * 0.62, w, h };
    },
};

window.Glass = { GlassRenderer, Motion, Timeline, CLIPS, VIEWS, CONFIG, barLayout };
})();
