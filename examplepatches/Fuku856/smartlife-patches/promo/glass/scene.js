/*
 * The SmartLife screen behind and inside the Liquid Glass bar.
 *
 * Tab labels, icons, colors and font come from the SmartLife 7.12.6 APK (copied to
 * assets/, which git ignores). The content behind the bar is a real screenshot of the
 * app: put it at CONFIG.contentImage (a tall PNG, without the bottom bar; any width,
 * it is scaled to the screen width).
 */
'use strict';
(() => {

const CONFIG = {
    // Logical screen, in dp, measured on the user's device (1256x2760 px screenshot, where
    // the 64dp bar is 190 px tall: about 2.97 px/dp).
    screenW: 423,
    screenH: 930,
    contentH: 930,
    // The bar there is 1132 px wide with 62 px on each side and 45 px below it.
    sideMargin: 21,
    bottomGap: 8,
    // Gesture navigation inset below the bar.
    navInset: 7,
    // GlassLayout: natural tab height (42dp icon + label - 4dp overlap) + 2 * 4dp padding, at least 64dp.
    barH: 64,
    // tab_config.json order and the app's English strings (thing_home_nav_family,
    // thing_home_nav_intelligence/home_nav_smart, home_nav_agent, thing_home_nav_me).
    // Mall (thing_home_nav_mall) is hidden, as with the "Hide navigation tabs" patch; the
    // `tabs` clip shows it being removed.
    tabs: [
        // res/drawable tab icons (tab_icon_home/scene/smart/me selectors, Mall:
        // thing_tabbar_mall_normal/select). A tab may instead use `glyph: [normal, active]`
        // from res/font/iconfont.ttf.
        { label: 'Home', normal: 'assets/tabs/ic_home_normal.png', selected: 'assets/tabs/ic_home_selected.png' },
        { label: 'Smart', normal: 'assets/tabs/ic_scene_normal.png', selected: 'assets/tabs/ic_scene_selected.png' },
        { label: 'Explore', normal: 'assets/tabs/ic_smart_normal.png', selected: 'assets/tabs/ic_smart_selected.png' },
        { label: 'Mall', normal: 'assets/tabs/ic_mall_normal.png', selected: 'assets/tabs/ic_mall_selected.png', hidden: true },
        { label: 'Me', normal: 'assets/tabs/ic_me_normal.png', selected: 'assets/tabs/ic_me_selected.png' },
    ],
    selected: 0,
    // string/tab_selected_color. Selected icons are drawn in it (the APK's artwork is orange).
    activeColor: '#1F7EFF',
    tintSelected: true,
    // color/ab_bottom_tab_bar_normal_color; glyph icons are N1 (thing_theme_color_b3_n1).
    inactiveColor: 'rgba(0,0,0,0.5)',
    inactiveIcon: 'rgba(0,0,0,0.9)',
    labelSize: 11,
    // 1 = labels shown, 0 = "Show tab labels" off (icon centered). In between is only a
    // video transition: the app applies the setting after a restart.
    labelMix: 1,
    font: 'Manrope',
    background: [0.949, 0.953, 0.965, 1],
    contentImage: null, // e.g. 'assets/home.png'
    // 'full' (19 cards, scrolls) or 'short' (the screenshot's first ten, for the before/after).
    homeVariant: 'full',
    // Which tab the content shows: 'home' or 'smart' (the Tap-to-Run list).
    page: 'home',
    // Unpatched app chrome over the screen, by removal progress 0..1: { plus, rec, ai, nav }.
    // null when the clip starts patched.
    before: null,
};

function roundRect(ctx, x, y, w, h, r) {
    ctx.beginPath();
    ctx.roundRect(x, y, w, h, r);
}

function loadImage(src) {
    return new Promise((resolve, reject) => {
        const img = new Image();
        img.onload = () => resolve(img);
        img.onerror = () => reject(new Error('Cannot load ' + src));
        img.src = src;
    });
}

/** Loads the tab icons and the label font once. */
let assets;
function loadAssets() {
    if (!assets) {
        assets = (async () => {
            const faces = [[CONFIG.font, '400', 'assets/fonts/Manrope-Regular.ttf'],
                [CONFIG.font, '500', 'assets/fonts/Manrope-Medium.ttf'], [CONFIG.font, '700', 'assets/fonts/Manrope-Bold.ttf'],
                ['HomeIcons', '400', 'assets/fonts/home-iconfont.ttf']];
            for (const [family, weight, url] of faces) {
                const face = new FontFace(family, `url(${url})`, { weight });
                document.fonts.add(await face.load());
            }
            const icons = [];
            for (const tab of CONFIG.tabs) {
                icons.push(tab.glyph ? null
                    : { normal: await loadImage(tab.normal), selected: await loadImage(tab.selected) });
            }
            const home = {};
            for (const name of ['house', 'plus', 'chevron', 'dev_door', 'dev_ac', 'dev_bulb', 'dev_ir', 'dev_gateway']) {
                home[name] = await loadImage(`assets/home/${name}.png`);
            }
            const shots = {
                home: await loadImage('assets/before/home-light.jpg'),
                smart: await loadImage('assets/before/smart-light.jpg'),
                automation: await loadImage('assets/before/automation-light.jpg'),
            };
            const pages = {};
            for (const name of ['me', 'explore']) pages[name] = await loadImage(`assets/before/${name}-light.jpg`);
            const before = {};
            for (const [name, r] of Object.entries(BEFORE.crops)) before[name] = cropShot(shots[r.src], r);
            return { icons, home, before, pages };
        })();
    }
    return assets;
}

/*
 * The home tab, redrawn in English after the user's light-mode screenshot
 * (assets/home-light-ja.jpg, 1256x2760 at 2.97 px/dp). Positions, sizes and colors are
 * measured from it; device pictures and header icons are cut out of it. Names are examples.
 */
const HOME = {
    height: 1400,
    gradient: [[0, '#dbeaf9'], [40, '#dbeaf9'], [81, '#ddeaf8'], [121, '#e1ecf9'], [162, '#e1ecf7'],
        [202, '#e5effa'], [242, '#e9f1fb'], [283, '#ebf1f9'], [323, '#eef3fa'], [364, '#f1f3f9'],
        [444, '#f4f5f9'], [485, '#f5f6f8']],
    font: 'Roboto, sans-serif',
    ink: '#141517',
    name: '#181818',
    sub: '#7e7e7e',
    tabOff: '#6e7479',
    colX: [15.8, 217.5],
    colW: 189.9,
    top: 141.4,
    cell: 58.4,
    step: 69.6, // cell + 11.2dp gap; a device card spans two cells (128dp)
    scene: {
        peach: ['#fae7d3', '#f9ddc3', '#eca461'],
        gray: ['#d9dbe1', '#cacfd6', '#77818a'],
        blue: ['#d3e6f2', '#c3def0', '#6fa3c4'],
        green: ['#d0ecdf', '#bfe6d3', '#52bb88'],
    },
    // [column, row, kind, name, room or scene color, picture, status]
    items: [
        [0, 0, 'device', 'Front Door', 'Entrance', 'dev_door'],
        [1, 0, 'device', 'Living Room AC', 'Living Room', 'dev_ac'],
        [0, 2, 'device', 'Ceiling Light', 'Living Room', 'dev_bulb'],
        [1, 2, 'device', 'IR Remote', 'Living Room', 'dev_ir'],
        [0, 4, 'scene', 'Lights On', 'peach'],
        [1, 4, 'scene', 'Lights Off', 'gray'],
        [0, 5, 'scene', 'Cool Down', 'blue'],
        [1, 5, 'scene', 'AC Off', 'gray'],
        [0, 6, 'scene', 'Quick Cool 15 min', 'green'],
        [1, 6, 'device', 'Zigbee Gateway', 'Living Room', 'dev_gateway'],
        [0, 7, 'scene', 'Good Night', 'gray'],
        [0, 8, 'device', 'Bedside Lamp', 'Bedroom', 'dev_bulb'],
        [1, 8, 'device', 'Bedroom AC', 'Bedroom', 'dev_ac'],
        [0, 10, 'scene', 'Movie Night', 'peach'],
        [1, 10, 'scene', 'Away', 'green'],
        [0, 11, 'device', 'Window Sensor', 'Bedroom', 'dev_door'],
        [1, 11, 'device', 'TV Remote', 'Living Room', 'dev_ir'],
        [0, 13, 'device', 'Desk Lamp', 'Study', 'dev_bulb'],
        [1, 13, 'device', 'Hallway Light', 'Hallway', 'dev_bulb', 'Offline'],
    ],
};

/*
 * The unpatched app's extra chrome, cut from the user's light-mode screenshots with every
 * patch setting off (assets/before/, 1256x2760, 2.97 px/dp; their text is already English).
 * Rectangles are in screenshot px. A `pill` is keyed out of its background: opaque inside,
 * outside only what differs from the background (antialiasing and the drop shadow).
 */
const BEFORE = {
    scale: 2.97,
    crops: {
        // AI "Plus" badge left of the header "+" (46x24dp, black).
        plus: { src: 'home', x: 938, y: 162, w: 152, h: 86, pill: [946, 170, 1082, 240] },
        // "Recommended for You" and the top of its "Indoor Environment" card, below the cards.
        rec: { src: 'home', x: 0, y: 2130, w: 1256, h: 370, cut: [44, 2404, 1212, 2578] },
        // The Hey Tuya AI bar ("How can I help?"), taken from the Smart tab where nothing is behind it.
        ai: { src: 'smart', x: 0, y: 2368, w: 1256, h: 244, pill: [48, 2408, 1208, 2574] },
        // The stock bottom navigation (flat, labels, black selection), Home selected.
        nav: { src: 'home', x: 0, y: 2612, w: 1256, h: 148 },
        // Smart tab (smart-light.jpg): Tap-to-Run selected, every patch setting off.
        navSmart: { src: 'smart', x: 0, y: 2612, w: 1256, h: 148 },
        // Tab texts keyed to translucent black, so they can move over the gradient.
        smartApp: { src: 'smart', x: 40, y: 292, w: 300, h: 80, key: true },
        tapRun: { src: 'smart', x: 372, y: 292, w: 322, h: 80, key: true },
        automation: { src: 'smart', x: 726, y: 292, w: 330, h: 80, key: true },
        notes: { src: 'smart', x: 1018, y: 164, w: 76, h: 78 },
        filter: { src: 'smart', x: 1140, y: 412, w: 64, h: 62 },
        // Tap-to-Run cards (562x363 px), their Japanese names painted out (see SMART).
        card0: { src: 'smart', x: 48, y: 520, w: 562, h: 363, erase: [40, 250, 540, 325] },
        card1: { src: 'smart', x: 646, y: 520, w: 562, h: 363, erase: [40, 250, 540, 325] },
        card2: { src: 'smart', x: 48, y: 919, w: 562, h: 363, erase: [40, 250, 540, 325] },
        card3: { src: 'smart', x: 646, y: 919, w: 562, h: 363, erase: [40, 250, 540, 325] },
        card4: { src: 'smart', x: 48, y: 1318, w: 562, h: 363, erase: [40, 250, 540, 325] },
        card5: { src: 'smart', x: 646, y: 1318, w: 562, h: 363, erase: [40, 250, 540, 325] },
        // Smart tab, Automation selected (automation-light.jpg, a long screenshot 1256x4282).
        aSmartApp: { src: 'automation', x: 40, y: 292, w: 300, h: 80, key: true },
        aTapRun: { src: 'automation', x: 372, y: 292, w: 322, h: 80, key: true },
        aAutomation: { src: 'automation', x: 708, y: 292, w: 350, h: 80, key: true },
        // Automation cards (1160x417 px, corners masked); Japanese names painted out (see AUTO).
        aCard0: { src: 'automation', x: 48, y: 520, w: 1160, h: 417, round: 48, erase: [40, 236, 700, 300] },
        aCard1: { src: 'automation', x: 48, y: 967, w: 1160, h: 417, round: 48 },
        aCard2: { src: 'automation', x: 48, y: 1414, w: 1160, h: 417, round: 48 },
        aCard3: { src: 'automation', x: 48, y: 1861, w: 1160, h: 417, round: 48, erase: [40, 236, 700, 300] },
        aCard4: { src: 'automation', x: 48, y: 2308, w: 1160, h: 417, round: 48, erase: [40, 236, 700, 300] },
        // "Recommend" and its two cards below the list: cards opaque, the heading keyed to black.
        recommend: { src: 'automation', x: 0, y: 2752, w: 1256, h: 1158, round: 48,
            cards: [[47, 2845, 1209, 3359], [47, 3387, 1209, 3901]] },
    },
};

/*
 * The Smart tab with Automation selected, from automation-light.jpg: the Smart tab's header,
 * five automation cards (on: dark name, off: gray name and toggle) and, unpatched, the
 * "Recommend" section below them. The names that were Japanese are drawn in English.
 */
const AUTO = {
    height: 1442,
    // [card, name, on]; the other two cards keep their own (English) names.
    names: [[0, 'Door Left Open', true], [3, 'Lights On When Home', false], [4, 'Lights Off When Away', false]],
    nameX: 16.5, nameBaseline: 95, nameSize: 15, on: '#181818', off: '#7e7e7e',
};

/*
 * The Smart tab (Tap-to-Run), from smart-light.jpg: same header and background as Home,
 * a "Living Room" room chip (pill #dbe6f1, 25dp), the filter icon and six scene cards.
 * The Smart App / Tap-to-Run / Automation row is drawn over the screen (drawBefore) so the
 * Smart App tab can leave and the others slide over.
 */
const SMART = {
    names: ['Quick Cool 15 min', 'AC Off', 'Cool Down', 'Lights On', 'Lights Off', 'Night Light'],
    chip: { x: 59 / 2.97, y: 405 / 2.97, h: 74 / 2.97, pad: 58 / 2.97, color: '#dbe6f1', text: '#43484e' },
};

function cropShot(img, r) {
    const c = document.createElement('canvas');
    c.width = r.w;
    c.height = r.h;
    const ctx = c.getContext('2d', { willReadFrequently: true });
    ctx.drawImage(img, r.x, r.y, r.w, r.h, 0, 0, r.w, r.h);
    if (r.round && !r.cards) {
        ctx.globalCompositeOperation = 'destination-in';
        roundRect(ctx, 0, 0, r.w, r.h, r.round);
        ctx.fill();
        ctx.globalCompositeOperation = 'source-over';
    }
    if (r.erase) {
        const [x0, y0, x1, y1] = r.erase;
        const p = ctx.getImageData(20, y0, 1, 1).data;
        ctx.fillStyle = `rgb(${p[0]},${p[1]},${p[2]})`;
        ctx.fillRect(x0, y0, x1 - x0, y1 - y0);
    }
    if (r.cut) {
        const [x0, y0, x1, y1] = r.cut;
        ctx.globalCompositeOperation = 'destination-out';
        roundRect(ctx, x0 - r.x, y0 - r.y, x1 - x0, y1 - y0, (y1 - y0) / 2);
        ctx.fill();
        ctx.globalCompositeOperation = 'source-over';
    }
    if (r.key || r.cards) {
        // Dark text on the background: black at the coverage that gives the same color.
        // With `cards`, their rounded rectangles stay as they are.
        const inCard = (x, y) => (r.cards || []).some(([x0, y0, x1, y1]) => {
            const R = r.round;
            const cx = Math.max(x0 + R, Math.min(x1 - R, x)), cy = Math.max(y0 + R, Math.min(y1 - R, y));
            return x >= x0 && x <= x1 && y >= y0 && y <= y1 && (x - cx) ** 2 + (y - cy) ** 2 <= R * R;
        });
        const data = ctx.getImageData(0, 0, r.w, r.h);
        const p = data.data;
        for (let y = 0; y < r.h; y++) {
            const i0 = y * r.w * 4;
            const bg = (p[i0] + p[i0 + 1] + p[i0 + 2]) / 3;
            for (let x = 0; x < r.w; x++) {
                if (r.cards && inCard(x + r.x + 0.5, y + r.y + 0.5)) continue;
                const i = i0 + x * 4;
                const diff = bg - (p[i] + p[i + 1] + p[i + 2]) / 3;
                p[i + 3] = diff > 2 ? Math.round(Math.min(1, diff / bg) * 255) : 0;
                p[i] = p[i + 1] = p[i + 2] = 0;
            }
        }
        ctx.putImageData(data, 0, 0);
        return c;
    }
    if (!r.pill) return c;
    const data = ctx.getImageData(0, 0, r.w, r.h);
    const p = data.data;
    const [x0, y0, x1, y1] = r.pill.map((v, i) => v + (i < 2 ? 1.5 : -1.5));
    const rad = (y1 - y0) / 2;
    const inside = (x, y) => {
        const cx = Math.max(x0 + rad, Math.min(x1 - rad, x));
        const cy = Math.max(y0 + rad, Math.min(y1 - rad, y));
        return (x - cx) ** 2 + (y - cy) ** 2 <= rad * rad;
    };
    const lum = (i) => (p[i] + p[i + 1] + p[i + 2]) / 3;
    for (let y = 0; y < r.h; y++) {
        const bg = lum(y * r.w * 4); // the crop's left column is background
        for (let x = 0; x < r.w; x++) {
            if (inside(x + r.x, y + r.y)) continue;
            const i = (y * r.w + x) * 4;
            const diff = lum(i) - bg;
            let alpha = 0, v = 0;
            if (diff < -1.2) alpha = Math.min(1, -diff / bg);
            else if (diff > 1.2) { alpha = Math.min(1, diff / (255 - bg)); v = 255; }
            p[i] = p[i + 1] = p[i + 2] = v;
            p[i + 3] = Math.round(alpha * 255);
        }
    }
    ctx.putImageData(data, 0, 0);
    return c;
}

/*
 * How a piece leaves, by progress p (0..1): it is picked out first (a blue ring, a springy
 * swell), then pops: a little wind-up, a snap down to nothing and a ring of sparks flying
 * out. Pieces with `drop` (the stock bar) sink away instead, as the glass bar takes over.
 */
/** 0 → 1 on a bouncy spring (about 10% overshoot), exactly 1 from t = 1. */
function springOut(t) {
    if (t <= 0) return 0;
    if (t >= 1) return 1;
    return 1 - Math.exp(-5 * t) * Math.cos(2 * Math.PI * 1.1 * t);
}
const springIn = (a) => 1 - Math.exp(-6 * a) * Math.cos(2 * Math.PI * 1.25 * a);
function pop(p, drop, halfWidth) {
    // The swell grows a piece by at most 6dp a side, so wide ones stay on screen.
    const amp = Math.min(0.06, 6 / halfWidth);
    const pick = 0.3;
    if (p < pick) {
        const a = p / pick;
        return { scale: 1 + amp * springIn(a), alpha: 1, glow: smoothstep(0, 0.6, a), burst: 0, drop: 0 };
    }
    const b = clamp01((p - pick) / 0.3);
    if (drop) {
        return { scale: 1 + amp - 0.08 * b, alpha: 1 - smoothstep(0.15, 1, b), glow: 1 - smoothstep(0, 0.5, b),
            burst: 0, drop: 34 * b * b };
    }
    const back = b * b * (2.7 * b - 1.7);
    return { scale: Math.max(0, (1 + amp) * (1 - back)), alpha: 1 - smoothstep(0.75, 1, b),
        glow: 1 - smoothstep(0, 0.6, b), burst: clamp01((p - 0.56) / 0.44), drop: 0 };
}

/** Pieces of chrome: their crop, outline (screenshot px) and corner radius ('pill' = half height). */
const PIECES = {
    rec: { crop: 'rec', shape: [40, 2142, 1216, 2398], radius: 16 * 2.97, scrolls: true },
    plus: { crop: 'plus', shape: [946, 170, 1082, 240], radius: 'pill', scrolls: true },
    ai: { crop: 'ai', shape: [48, 2408, 1208, 2574], radius: 'pill' },
    nav: { crop: 'nav', shape: [14, 2618, 1242, 2752], radius: 22 * 2.97, drop: true },
    navSmart: { crop: 'navSmart', shape: [14, 2618, 1242, 2752], radius: 22 * 2.97, drop: true },
    smartApp: { crop: 'smartApp', shape: [36, 294, 344, 370], radius: 14 * 2.97, scrolls: true },
    aSmartApp: { crop: 'aSmartApp', shape: [36, 294, 344, 370], radius: 14 * 2.97, scrolls: true },
    recommend: { crop: 'recommend', shape: [47, 2756, 1209, 3901], radius: 16 * 2.97, scrolls: true },
};
const ACCENT = '#1F7EFF';

function drawPiece(ctx, d, name, p, scrollDp, crops) {
    const P = PIECES[name], r = BEFORE.crops[P.crop], s = BEFORE.scale;
    const dy = P.scrolls ? -scrollDp : 0;
    const [x0, y0, x1, y1] = [P.shape[0] / s, P.shape[1] / s + dy, P.shape[2] / s, P.shape[3] / s + dy];
    const rad = P.radius === 'pill' ? (y1 - y0) / 2 : P.radius / s;
    const cx = (x0 + x1) / 2, cy = (y0 + y1) / 2;
    const v = pop(p, P.drop, (x1 - x0) / 2);
    if (v.alpha > 0 && v.scale > 0) {
        ctx.save();
        ctx.translate(cx * d, (cy + v.drop) * d);
        ctx.scale(v.scale, v.scale);
        ctx.translate(-cx * d, -cy * d);
        ctx.globalAlpha = v.alpha;
        ctx.drawImage(crops[P.crop], r.x / s * d, (r.y / s + dy) * d, r.w / s * d, r.h / s * d);
        if (v.glow > 0) {
            ctx.globalAlpha = v.alpha * v.glow;
            roundRect(ctx, (x0 - 3) * d, (y0 - 3) * d, (x1 - x0 + 6) * d, (y1 - y0 + 6) * d, (rad + 3) * d);
            ctx.fillStyle = 'rgba(31,126,255,0.10)';
            ctx.fill();
            ctx.shadowColor = 'rgba(31,126,255,0.55)';
            ctx.shadowBlur = 14 * d;
            ctx.lineWidth = 2.5 * d / v.scale;
            ctx.strokeStyle = ACCENT;
            ctx.stroke();
        }
        ctx.restore();
    }
    if (v.burst > 0 && v.burst < 1) {
        // Sparks from the outline, flying outward from the nearest point of its core.
        const ix0 = x0 + rad, ix1 = x1 - rad, iy0 = y0 + rad, iy1 = y1 - rad;
        const n = Math.round(14 + (x1 - x0) / 18);
        const out = 1 - (1 - v.burst) ** 3;
        ctx.save();
        ctx.fillStyle = ACCENT;
        for (let k = 0; k < n; k++) {
            const th = (k / n) * Math.PI * 2 + 0.3;
            const px = cx + Math.cos(th) * (x1 - x0) / 2, py = cy + Math.sin(th) * (y1 - y0) / 2;
            const qx = Math.max(ix0, Math.min(ix1, px)), qy = Math.max(iy0, Math.min(iy1, py));
            let nx = px - qx, ny = py - qy;
            const len = Math.hypot(nx, ny) || 1;
            nx /= len; ny /= len;
            const jitter = 0.7 + 0.6 * ((k * 37) % 11) / 10;
            const dist = rad * 0.9 + (6 + 16 * jitter) * out;
            const size = (2.6 + (k % 3) * 0.6) * (1 - 0.6 * v.burst);
            ctx.globalAlpha = 1 - v.burst;
            ctx.beginPath();
            ctx.arc((qx + nx * dist) * d, (qy + ny * dist) * d, size * d / 2, 0, Math.PI * 2);
            ctx.fill();
        }
        ctx.restore();
    }
}

/**
 * Draws the unpatched chrome over the screen (canvas at screen size), each piece by its
 * removal progress in CONFIG.before (see pop()). The glass bar's entry is in glass.js.
 */
function drawBefore(canvas, density, scrollDp, crops) {
    const b = CONFIG.before;
    const ctx = canvas.getContext('2d');
    ctx.setTransform(1, 0, 0, 1, 0, 0);
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    ctx.imageSmoothingQuality = 'high';
    if (CONFIG.page === 'smart' || CONFIG.page === 'automation') {
        // Tap-to-Run and Automation slide over to where Smart App was, on a spring.
        const auto = CONFIG.page === 'automation';
        const q = clamp01((b.app - 0.52) / 0.48);
        const slide = q >= 1 ? 1 : 1 - Math.exp(-6 * q) * Math.cos(2 * Math.PI * 0.9 * q);
        const shift = -(383 - 50) / BEFORE.scale * slide;
        for (const name of auto ? ['aTapRun', 'aAutomation'] : ['tapRun', 'automation']) {
            const r = BEFORE.crops[name], s = BEFORE.scale;
            ctx.drawImage(crops[name], (r.x / s + shift) * density, (r.y / s - scrollDp) * density,
                r.w / s * density, r.h / s * density);
        }
        if (b.app < 1) drawPiece(ctx, density, auto ? 'aSmartApp' : 'smartApp', b.app, scrollDp, crops);
    }
    const order = CONFIG.page === 'home' ? ['rec', 'plus', 'ai', 'nav'] : ['ai', 'navSmart'];
    for (const name of order) {
        const key = name === 'navSmart' ? 'nav' : name;
        if (b[key] < 1) drawPiece(ctx, density, name, b[key], scrollDp, crops);
    }
}

/**
 * Unpatched pieces that belong to the page, under the glass bar (glass.js blits this before
 * the bar, into the bar's backdrop too). Returns false when there is nothing to draw.
 */
function drawUnder(canvas, density, scrollDp, crops) {
    const b = CONFIG.before;
    const ctx = canvas.getContext('2d');
    ctx.setTransform(1, 0, 0, 1, 0, 0);
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    if (!b || CONFIG.page !== 'automation' || b.recommend >= 1) return false;
    ctx.imageSmoothingQuality = 'high';
    drawPiece(ctx, density, 'recommend', b.recommend, scrollDp, crops);
    return true;
}

/** A clean status bar (time, Wi-Fi, battery), in dp. */
function drawStatus(ctx) {
    const W = CONFIG.screenW, ink = HOME.ink;
    ctx.font = `600 13px ${HOME.font}`;
    ctx.fillStyle = ink;
    ctx.fillText('9:41', 23.6, 32);
    roundRect(ctx, W - 44, 22.5, 22, 11, 3);
    ctx.lineWidth = 1.2;
    ctx.strokeStyle = ink;
    ctx.stroke();
    roundRect(ctx, W - 42, 24.5, 15, 7, 1.5);
    ctx.fill();
    ctx.fillRect(W - 21.5, 26, 1.6, 4);
    ctx.beginPath();
    ctx.moveTo(W - 59, 33);
    ctx.arc(W - 59, 33, 10, -Math.PI * 0.75, -Math.PI * 0.25);
    ctx.closePath();
    ctx.fill();
}

/*
 * The Me and Explore tabs, the user's light-mode screenshots (assets/before/, 1256x2760, already
 * English): the status bar is replaced by the clean one and the stock bottom bar painted out
 * with the page background (flat #f6f7f9 below the cards, which end above y 2240 px). Explore's
 * home name ("Room", 157-285 x 189-224 px, as on Home) becomes "My Home" like the other pages.
 * These pages do not scroll. Shown whenever the bar's selection is on that tab (glass.js).
 */
const TAB_PAGES = {
    // The Smart tab as patched, Smart App tab gone (as smartTab ends): the redrawn Tap-to-Run
    // page, and the Automation page (automation-light.jpg) without "Recommend", whose list ends
    // at y 917dp, so it scrolls 85dp to clear the bar. Tapping the two texts switches them.
    Smart: { redrawn: 'smart', tabs: ['tapRun', 'automation'], maxScroll: 0 },
    'Smart/automation': { redrawn: 'automation', tabs: ['aTapRun', 'aAutomation'], height: AUTO.height, maxScroll: 85 },
    Me: { shot: 'me', maxScroll: 0 },
    Explore: { shot: 'explore', homeName: [150, 180, 300, 236], maxScroll: 0 },
};

/** Which Smart sub-tab text is at a point of the Smart page (content dp), or null. */
function smartSubAt(x, y) {
    const s = 2.97, shift = (383 - 50) / s;
    if (y < 292 / s || y > 372 / s) return null;
    if (x >= 372 / s - shift && x <= 694 / s - shift) return 'tapRun';
    if (x >= 708 / s - shift && x <= 1058 / s - shift) return 'automation';
    return null;
}

async function drawTabPage(label, density) {
    const { pages, home, before } = await loadAssets();
    const page = TAB_PAGES[label];
    const me = pages[page.shot];
    const s = 2.97;
    const canvas = document.createElement('canvas');
    canvas.width = Math.round(CONFIG.screenW * density);
    canvas.height = Math.round((page.height || CONFIG.screenH) * density);
    const ctx = canvas.getContext('2d');
    if (page.redrawn) {
        const was = CONFIG.page;
        CONFIG.page = page.redrawn;
        drawHome(ctx, density, home, before);
        CONFIG.page = was;
        // Tap-to-Run and Automation where they settle once Smart App is gone (see drawBefore).
        const shift = -(383 - 50) / s;
        for (const name of page.tabs) {
            const r = BEFORE.crops[name];
            ctx.drawImage(before[name], (r.x / s + shift) * density, r.y / s * density,
                r.w / s * density, r.h / s * density);
        }
        return canvas;
    }
    ctx.scale(density, density);
    ctx.imageSmoothingQuality = 'high';
    ctx.drawImage(me, 0, 0, me.width / s, me.height / s);
    // Status bar rows: the background there is the flat top of the gradient.
    ctx.drawImage(me, 20, 0, 1, 150, 0, 0, CONFIG.screenW, 150 / s);
    ctx.fillStyle = '#f6f7f9';
    ctx.fillRect(0, 2240 / s, CONFIG.screenW, CONFIG.screenH - 2240 / s);
    drawStatus(ctx);
    if (page.homeName) {
        const [x0, y0, x1, y1] = page.homeName;
        ctx.drawImage(me, 20, y0, 1, y1 - y0, x0 / s, y0 / s, (x1 - x0) / s, (y1 - y0) / s);
        ctx.font = `700 17px ${HOME.font}`;
        ctx.fillStyle = HOME.ink;
        ctx.fillText('My Home', 52.6, 75.4);
    }
    return canvas;
}

function drawHome(ctx, density, img, crops) {
    const W = CONFIG.screenW;
    const H = HOME;
    const font = (weight, size) => `${weight} ${size}px ${H.font}`;
    const text = (s, f, color, x, y) => { ctx.font = f; ctx.fillStyle = color; ctx.fillText(s, x, y); };
    ctx.save();
    ctx.scale(density, density);
    ctx.imageSmoothingQuality = 'high';

    const g = ctx.createLinearGradient(0, 0, 0, 485);
    for (const [y, c] of H.gradient) g.addColorStop(y / 485, c);
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, W, H.height);

    drawStatus(ctx);

    // Header: home name between the house and plus icons; room tabs with the chevron.
    ctx.drawImage(img.house, 58 / 2.97, 172 / 2.97, 73 / 2.97, 65 / 2.97);
    ctx.drawImage(img.plus, 1142 / 2.97, 175 / 2.97, 61 / 2.97, 61 / 2.97);
    text('My Home', font(700, 17), H.ink, 52.6, 75.4);
    if (CONFIG.page === 'smart' || CONFIG.page === 'automation') {
        const place = (name) => {
            const r = BEFORE.crops[name];
            ctx.drawImage(crops[name], r.x / 2.97, r.y / 2.97, r.w / 2.97, r.h / 2.97);
        };
        place('notes');
        place('filter');
        const c = SMART.chip;
        ctx.font = font(400, 13);
        const tw = ctx.measureText('Living Room').width;
        ctx.fillStyle = c.color;
        roundRect(ctx, c.x, c.y, tw + c.pad * 2, c.h, c.h / 2);
        ctx.fill();
        ctx.textBaseline = 'middle';
        text('Living Room', font(400, 13), c.text, c.x + c.pad, c.y + c.h / 2 + 0.5);
        ctx.textBaseline = 'alphabetic';
        if (CONFIG.page === 'automation') {
            for (let i = 0; i < 5; i++) place('aCard' + i);
            for (const [i, name, on] of AUTO.names) {
                const r = BEFORE.crops['aCard' + i];
                text(name, font(700, AUTO.nameSize), on ? AUTO.on : AUTO.off,
                    r.x / 2.97 + AUTO.nameX, r.y / 2.97 + AUTO.nameBaseline);
            }
            ctx.restore();
            return;
        }
        SMART.names.forEach((name, i) => {
            place('card' + i);
            const r = BEFORE.crops['card' + i];
            text(name, font(700, 15), H.name, r.x / 2.97 + 17.5, r.y / 2.97 + 103.5);
        });
        ctx.restore();
        return;
    }
    ctx.drawImage(img.chevron, 1148 / 2.97, 321 / 2.97, 49 / 2.97, 31 / 2.97);
    text('Favorites', font(700, 22), H.ink, 17, 122);
    ctx.font = font(700, 22);
    const tab2 = 17 + ctx.measureText('Favorites').width + 24;
    text('Living Room', font(400, 22), H.tabOff, tab2, 122);

    // Cards.
    const items = CONFIG.homeVariant === 'short' ? H.items.filter((it) => it[1] < 8) : H.items;
    for (const [col, row, kind, name, extra, pic, status] of items) {
        const x = H.colX[col], y = H.top + row * H.step, w = H.colW;
        if (kind === 'device') {
            ctx.fillStyle = '#fff';
            roundRect(ctx, x, y, w, 128, 16);
            ctx.fill();
            ctx.drawImage(img[pic], x + 12, y + 12, 40, 40);
            text(name, font(700, 15), H.name, x + 12, y + 87);
            text(extra, font(400, 11.5), H.sub, x + 12.5, y + 108.5);
            if (status) {
                ctx.font = font(400, 11.5);
                const rw = ctx.measureText(extra).width;
                text('|', font(300, 11.5), '#c4c4c4', x + 12.5 + rw + 9, y + 108);
                text(status, font(400, 11.5), H.sub, x + 12.5 + rw + 21, y + 108.5);
            }
        } else {
            const [bg, circle, dots] = H.scene[extra];
            const h = H.cell;
            ctx.fillStyle = bg;
            roundRect(ctx, x, y, w, h, 16);
            ctx.fill();
            text(name, font(700, 15), H.name, x + 17.5, y + h / 2 + 5.3);
            const cx = x + w - 24.2, cy = y + h / 2;
            ctx.fillStyle = circle;
            ctx.beginPath(); ctx.arc(cx, cy, 12, 0, Math.PI * 2); ctx.fill();
            ctx.fillStyle = dots;
            for (const dx of [-5, 0, 5]) { ctx.beginPath(); ctx.arc(cx + dx, cy, 1.5, 0, Math.PI * 2); ctx.fill(); }
        }
    }
    ctx.restore();
}

/** The content page: a screenshot if one is set, else the redrawn home tab. */
async function drawContent(density) {
    const canvas = document.createElement('canvas');
    canvas.width = Math.round(CONFIG.screenW * density);
    if (CONFIG.contentImage) {
        const img = await loadImage(CONFIG.contentImage);
        canvas.height = Math.round(img.height * canvas.width / img.width);
        canvas.getContext('2d').drawImage(img, 0, 0, canvas.width, canvas.height);
    } else {
        canvas.height = Math.round((CONFIG.page === 'automation' ? AUTO.height
            : CONFIG.homeVariant === 'short' || CONFIG.page === 'smart' ? CONFIG.screenH : HOME.height) * density);
const a = await loadAssets();
        drawHome(canvas.getContext('2d'), density, a.home, a.before);
    }
    CONFIG.contentH = canvas.height / density;
    return canvas;
}

/** An icon drawn in one color (the shape of its alpha). */
function tinted(img, color, size) {
    const c = document.createElement('canvas');
    c.width = c.height = Math.max(1, Math.round(size));
    const ctx = c.getContext('2d');
    ctx.drawImage(img, 0, 0, c.width, c.height);
    ctx.globalCompositeOperation = 'source-in';
    ctx.fillStyle = color;
    ctx.fillRect(0, 0, c.width, c.height);
    return c;
}

/**
 * Draws the tab items into a canvas laid out like the bar layer (bar at layout.pad px from
 * the top-left). With `ink`, every item is drawn in that color: the lens content layer,
 * which GlassBackdrop draws through a SRC_IN filter of the active color.
 * Layout follows GlassTabItem: a 42dp icon at the item top, the label 38dp below it.
 */
function drawTabs(canvas, layout, density, selected, ink, icons) {
    const ctx = canvas.getContext('2d');
    ctx.save();
    ctx.setTransform(1, 0, 0, 1, 0, 0);
    ctx.translate(layout.pad, layout.pad);
    const d = density;
    const itemTop = Math.max(4, (CONFIG.barH - 52) / 2);
    CONFIG.tabs.forEach((tab, i) => {
        // A tab being removed: see removal().
        const out = tab.out ?? (tab.hidden ? 1 : 0);
        if (out >= 1) return;
        const r = removal(out);
        // A tab arriving (the glass bar's entry) springs up from nothing.
        const arrive = tab.pop === undefined ? 1 : springOut(tab.pop);
        if (arrive <= 0) return;
        r.scale *= arrive;
        r.alpha *= Math.min(1, (tab.pop ?? 1) * 4);
        r.label *= Math.min(1, (tab.pop ?? 1) * 2);
        ctx.save();
        const isSelected = i === selected;
        const cx = layout.itemCenter(i);
        const iconSize = 42 * d;
        const mix = Math.max(0, Math.min(1, CONFIG.labelMix));
        const smooth = mix * mix * (3 - 2 * mix);
        const iconTop = ((CONFIG.barH - 42) / 2 + (itemTop - (CONFIG.barH - 42) / 2) * smooth) * d;
        const iconCenterY = iconTop + iconSize / 2;
        ctx.globalAlpha = r.alpha;
        ctx.translate(cx, iconCenterY);
        ctx.scale(r.scale, r.scale);
        ctx.translate(-cx, -iconCenterY);
        if (tab.glyph) {
            // A 28dp glyph in the app's 32dp icon view, which GlassTabItem enlarges to 42dp.
            ctx.fillStyle = ink || (isSelected ? CONFIG.activeColor : CONFIG.inactiveIcon);
            ctx.font = `${28 * 42 / 32 * d}px HomeIcons`;
            ctx.textAlign = 'center';
            ctx.textBaseline = 'middle';
            ctx.fillText(String.fromCodePoint(tab.glyph[isSelected ? 1 : 0]), cx, iconTop + iconSize / 2);
        } else {
            let icon = isSelected ? icons[i].selected : icons[i].normal;
            if (ink) icon = tinted(icon, ink, iconSize);
            else if (isSelected && CONFIG.tintSelected) icon = tinted(icon, CONFIG.activeColor, iconSize);
            ctx.imageSmoothingQuality = 'high';
            ctx.drawImage(icon, cx - iconSize / 2, iconTop, iconSize, iconSize);
        }
        if (mix > 0 && r.label > 0) {
            // The label leaves first, unscaled, sinking a little.
            ctx.setTransform(1, 0, 0, 1, layout.pad, layout.pad);
            ctx.globalAlpha = smooth * r.label;
            ctx.fillStyle = ink || (isSelected ? CONFIG.activeColor : CONFIG.inactiveColor);
            ctx.font = `${isSelected ? 700 : 500} ${CONFIG.labelSize * d}px ${CONFIG.font}, sans-serif`;
            ctx.textAlign = 'center';
            ctx.textBaseline = 'top';
            ctx.fillText(tab.label, cx, (itemTop + 38 + 6 * (1 - smooth) + 4 * (1 - r.label)) * d);
        }
        ctx.restore();
    });
    ctx.restore();
}

const clamp01 = (v) => Math.max(0, Math.min(1, v));
const smoothstep = (a, b, v) => { const t = clamp01((v - a) / (b - a)); return t * t * (3 - 2 * t); };

/**
 * A tab's removal, by progress p (0 shown, 1 gone, linear in time). The label fades and
 * sinks; the icon swells a touch, then shrinks and fades; once it is small the tab's room
 * closes on a damped spring, so the neighbors overshoot a little before they settle.
 */
function removal(p) {
    const swell = 0.16;
    let scale;
    if (p < swell) {
        const t = p / swell;
        scale = 1 + 0.1 * (1 - (1 - t) * (1 - t));
    } else {
        const t = clamp01((p - swell) / 0.46);
        scale = 1.1 * (1 - t * t * t);
    }
    const q = clamp01((p - 0.28) / 0.72);
    const spring = q >= 1 ? 1 : 1 - Math.exp(-5 * q) * Math.cos(2 * Math.PI * 0.9 * q);
    return {
        label: 1 - smoothstep(0, 0.26, p),
        scale: Math.max(0, scale),
        alpha: 1 - smoothstep(0.3, 0.62, p),
        weight: 1 - spring,
    };
}

/** How much room a tab takes: 1 shown, 0 hidden, in between while it is being removed. */
function tabWeight(tab) {
    return tab.out !== undefined ? removal(tab.out).weight : (tab.hidden ? 0 : 1);
}

window.GlassScene = { CONFIG, drawContent, drawTabPage, TAB_PAGES, smartSubAt, loadAssets, drawTabs, drawBefore, drawUnder, roundRect, tabWeight, springOut };
})();
