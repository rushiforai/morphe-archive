package app.template.patches.bcrgui

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.rawResourcePatch

private val COMPATIBILITY_BCR_GUI = Compatibility(
    name = "BCR-GUI",
    packageName = "com.github.nicorac.bcrgui",
    description = "Companion app for managing and organizing call recordings.",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x43A047,
    targets = listOf(AppTarget(version = null), AppTarget(version = "1.16.3"))
)

// JavaScript used by both patches.
private val COMMON_JS = """
var root = document.documentElement;
  function load(k, d) { try { var v = localStorage.getItem(k); return v === null ? d : v; } catch (e) { return d; } }
  function save(k, v) { try { localStorage.setItem(k, v); } catch (e) {} }
  function addStyle(css) { var s = document.createElement('style'); s.textContent = css; document.head.appendChild(s); }

  // Both patches share one "Theme" section; whichever runs first creates it.
  function onSettings(id, html, setup, first) {
    function build() {
      var list = document.querySelector('app-settings ion-list');
      if (!list || list.querySelector('#' + id)) return;
      var section = list.querySelector('#morphe-look');
      if (!section) {
        section = document.createElement('div');
        section.id = 'morphe-look';
        section.innerHTML = '<ion-item-divider><h4>KH Patches</h4></ion-item-divider>';
        list.appendChild(section);
      }
      var box = document.createElement('div');
      box.id = id;
      box.innerHTML = html;
      section.insertBefore(box, first ? section.children[1] || null : null);
      setup(box);
    }
    new MutationObserver(build).observe(root, { childList: true, subtree: true });
  }
"""

private val AMOLED_JS = """
  var amoled = load('morphe.amoled', '1') === '1';
  var css = 'html.morphe-amoled body, html.morphe-amoled body.dark { color-scheme: dark;';
  var vars = { 'background-color': '#000', 'background-color-rgb': '0,0,0', 'text-color': '#dfdfdf',
    'text-color-rgb': '223,223,223', 'toolbar-background': '#000', 'toolbar-color': '#dfdfdf',
    'toolbar-color-rgb': '223,223,223', 'item-background': '#000', 'item-background-selected': '#0d0d0d',
    'card-background': '#000' };
  Object.keys(vars).forEach(function (k) { css += '--ion-' + k + ':' + vars[k] + ' !important;'; });
  for (var i = 1; i < 20; i++) {
    var g = Math.floor(i * 255 / 20);
    css += '--ion-color-step-' + i * 50 + ':rgb(' + g + ',' + g + ',' + g + ') !important;';
  }
  css += '--player-background-color:#000 !important;}' +
    'html.morphe-amoled ion-toolbar { --background: #000 !important; }' +
    'html.morphe-amoled .items .item { border: 1px solid #222; }';
  addStyle(css + '#morphe-amoled input { width: 22px; height: 22px; margin-left: auto; accent-color: var(--ion-color-primary); }');
  function apply() { root.classList.toggle('morphe-amoled', amoled); }
  apply();
  onSettings('morphe-amoled', '<ion-item><span>AMOLED Black Theme</span><input type="checkbox" aria-label="AMOLED Black Theme"></ion-item>', function (box) {
    var check = box.querySelector('input');
    check.checked = amoled;
    check.onchange = function () { amoled = check.checked; save('morphe.amoled', amoled ? '1' : '0'); apply(); };
  }, true);
"""

private val ACCENT_JS = """
  var accent = load('morphe.accent', '');
  addStyle(
    'html.morphe-accent body, html.morphe-accent body.dark {' +
    '--ion-color-primary: var(--morphe) !important; --ion-color-primary-rgb: var(--morphe-rgb) !important;' +
    '--ion-color-primary-contrast: var(--morphe-text) !important; --ion-color-primary-contrast-rgb: var(--morphe-text-rgb) !important;' +
    '--ion-color-primary-shade: color-mix(in srgb, var(--morphe), #000 15%) !important;' +
    '--ion-color-primary-tint: color-mix(in srgb, var(--morphe), #fff 15%) !important;' +
    '--ion-color-primary-darker: color-mix(in srgb, var(--morphe), #000 30%) !important; }' +
    'html.morphe-accent:not(.morphe-amoled) body:not(.dark) app-header ion-toolbar { --background: var(--morphe) !important; }' +
    'html.morphe-accent:not(.morphe-amoled) ion-item-divider { --background: color-mix(in srgb, var(--morphe) 15%, transparent) !important; }' +
    'html.morphe-accent:not(.morphe-amoled) body:not(.dark) app-header ion-toolbar { --color: var(--morphe-text) !important; }' +
    '#morphe-accent .pick { padding: 12px 16px 24px; display: flex; flex-direction: column; align-items: center; gap: 14px; }' +
    '#morphe-accent .row { display: flex; width: 100%; align-items: center; justify-content: space-between; }' +
    '#morphe-accent .dot { width: 32px; height: 32px; border-radius: 50%; border: 1px solid #777; }' +
    '#morphe-accent .orig { padding: 8px 16px; border-radius: 8px; border: 1px solid #777; background: transparent; color: inherit; }' +
    '.mp { position: fixed; inset: 0; z-index: 100000; background: #000; color: #fff; overflow: auto; display: flex; padding: 16px; }' +
    '.mp .in { margin: auto; width: 100%; max-width: 420px; display: flex; flex-direction: column; gap: 14px; }' +
    '.mp h2 { margin: 0; text-align: center; }' +
    '.mp .top { display: flex; gap: 12px; align-items: center; }' +
    '.mp .pre { width: 56px; height: 56px; flex: none; border-radius: 50%; }' +
    '.mp input { flex: 1; min-width: 0; height: 56px; padding: 0 16px; border-radius: 12px; border: 1px solid #444; background: #000; color: #fff; font-size: 16px; }' +
    '.mp .sw { display: grid; grid-template-columns: repeat(8, 1fr); gap: 8px; }' +
    '.mp .sw button { height: 38px; border-radius: 12px; border: 1px solid #555; }' +
    '.mp .sv, .mp .hue { position: relative; border-radius: 12px; touch-action: none; }' +
    '.mp .sv { height: 200px; }' +
    '.mp .hue { height: 28px; background: linear-gradient(to right, red, yellow, lime, cyan, blue, magenta, red); }' +
    '.mp .mark { position: absolute; width: 20px; height: 20px; margin: -10px; border-radius: 50%; border: 3px solid #fff; box-sizing: border-box; pointer-events: none; }' +
    '.mp .btns { display: flex; gap: 12px; }' +
    '.mp .btns button { flex: 1; height: 48px; border-radius: 24px; border: 1px solid #555; background: #000; color: #fff; }');

  function apply() {
    root.classList.toggle('morphe-accent', accent !== '');
    var n = parseInt(accent.slice(1), 16);
    root.style.setProperty('--morphe', accent);
    var r = n >> 16, g = (n >> 8) & 255, b = n & 255;
    var dark = r * 0.299 + g * 0.587 + b * 0.114 > 150;
    root.style.setProperty('--morphe-rgb', [r, g, b].join(','));
    root.style.setProperty('--morphe-text', dark ? '#000' : '#fff');
    root.style.setProperty('--morphe-text-rgb', dark ? '0,0,0' : '255,255,255');
  }

  function toHex(h, s, v) {
    function f(n) {
      var k = (n + h / 60) % 6;
      var c = Math.round(255 * v * (1 - s * Math.max(0, Math.min(k, 4 - k, 1))));
      return (c < 16 ? '0' : '') + c.toString(16);
    }
    return '#' + f(5) + f(3) + f(1);
  }

  function toHsv(hex) {
    var n = parseInt(hex.slice(1), 16), r = (n >> 16) / 255, g = ((n >> 8) & 255) / 255, b = (n & 255) / 255;
    var max = Math.max(r, g, b), d = max - Math.min(r, g, b), h = 0;
    if (d) h = max === r ? (g - b) / d : max === g ? (b - r) / d + 2 : (r - g) / d + 4;
    return [(h * 60 + 360) % 360, max ? d / max : 0, max];
  }

  function picker(start, done) {
    var hsv = toHsv(start);
    var colors = ['#c23f38','#de742d','#f6c443','#afb446','#5e9e52','#456445','#6ee5b8','#3b877c',
      '#51b4ce','#2860a0','#5f6bba','#62519f','#832ca5','#c43360','#76564a','#596d79'];
    var el = document.createElement('div');
    el.className = 'mp';
    el.innerHTML = '<div class="in"><h2>Accent color</h2><div class="top"><div class="pre"></div>' +
      '<input maxlength="7" spellcheck="false" aria-label="Hex color"></div><div class="sw"></div>' +
      '<div class="sv"><div class="mark"></div></div><div class="hue"><div class="mark"></div></div>' +
      '<div class="btns"><button type="button">Cancel</button><button type="button">Save</button></div></div>';
    var input = el.querySelector('input'), sv = el.querySelector('.sv'), hue = el.querySelector('.hue');
    function draw(keep) {
      var hex = toHex(hsv[0], hsv[1], hsv[2]);
      el.querySelector('.pre').style.background = hex;
      if (!keep) input.value = hex.toUpperCase();
      sv.style.background = 'linear-gradient(to top, #000, transparent), linear-gradient(to right, #fff, ' + toHex(hsv[0], 1, 1) + ')';
      sv.firstChild.style.left = hsv[1] * 100 + '%';
      sv.firstChild.style.top = (1 - hsv[2]) * 100 + '%';
      hue.firstChild.style.left = hsv[0] / 3.6 + '%';
      hue.firstChild.style.top = '50%';
    }
    function drag(area, set) {
      function move(e) {
        var r = area.getBoundingClientRect();
        set(Math.max(0, Math.min(1, (e.clientX - r.left) / r.width)), Math.max(0, Math.min(1, (e.clientY - r.top) / r.height)));
        draw();
      }
      area.onpointerdown = function (e) { area.setPointerCapture(e.pointerId); move(e); };
      area.onpointermove = function (e) { if (area.hasPointerCapture(e.pointerId)) move(e); };
    }
    drag(sv, function (x, y) { hsv[1] = x; hsv[2] = 1 - y; });
    drag(hue, function (x) { hsv[0] = Math.min(359.9, x * 360); });
    colors.forEach(function (color) {
      var b = document.createElement('button');
      b.type = 'button';
      b.style.background = color;
      b.setAttribute('aria-label', color);
      b.onclick = function () { hsv = toHsv(color); draw(); };
      el.querySelector('.sw').appendChild(b);
    });
    input.oninput = function () {
      var v = input.value.replace('#', '');
      if (/^[0-9a-f]{6}$/i.test(v)) { hsv = toHsv('#' + v); draw(true); }
    };
    var buttons = el.querySelectorAll('.btns button');
    buttons[0].onclick = function () { el.remove(); };
    buttons[1].onclick = function () { el.remove(); done(toHex(hsv[0], hsv[1], hsv[2])); };
    draw();
    document.body.appendChild(el);
  }

  apply();
  onSettings('morphe-accent', '<div class="pick"><div class="row"><span>Accent color</span><button type="button" class="dot" aria-label="Pick accent color"></button></div>' +
      '<button type="button" class="orig">Original color</button></div>', function (box) {
    var dot = box.querySelector('.dot');
    function show() { dot.style.background = accent || '#43a047'; }
    dot.onclick = function () {
      picker(accent || '#43a047', function (color) { accent = color; save('morphe.accent', color); apply(); show(); });
    };
    box.querySelector('.orig').onclick = function () { accent = ''; save('morphe.accent', ''); apply(); show(); };
    show();
  });
"""

private fun ResourcePatchContext.addScript(fileName: String, js: String) {
    get("assets/public/$fileName").writeText("(function () {\n" + COMMON_JS + js + "})();\n")

    val index = get("assets/public/index.html")
    val html = index.readText()
    check("</head>" in html) { "BCR-GUI index.html has no </head>" }
    index.writeText(html.replaceFirst("</head>", "<script src=\"$fileName\"></script></head>"))
}

@Suppress("unused")
val amoledThemePatch = rawResourcePatch(
    name = "AMOLED Black Theme",
    description = "Adds an AMOLED black switch to the KH Patches section of the settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BCR_GUI)

    execute { addScript("morphe-amoled.js", AMOLED_JS) }
}

@Suppress("unused")
val accentColorPatch = rawResourcePatch(
    name = "Accent Color",
    description = "Adds an accent color picker to the KH Patches section of the settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BCR_GUI)

    execute { addScript("morphe-accent.js", ACCENT_JS) }
}
