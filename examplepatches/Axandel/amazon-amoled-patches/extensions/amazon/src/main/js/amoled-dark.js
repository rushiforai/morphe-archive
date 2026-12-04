/*
 * AMOLED dark theme for Amazon's in-app web pages.
 *
 * This file is the readable source of WebAssets.DARK_JS. After editing it, run
 *     python3 scripts/embed_js.py
 * to regenerate extensions/amazon/src/main/java/app/axandel/extension/amazon/WebAssets.java.
 *
 * How it works: the whole page goes through a lightness inversion applied to the root
 * element (white #FFFFFF becomes pure black #000000, dark text becomes light, hues are kept),
 * then the content that must keep its real colors (product photos, banners, videos, Amazon's
 * yellow/orange buttons, badges) goes through the same inversion a second time. The inversion
 * is exact, so applying it twice gives the original pixels back: photos are shown exactly as
 * Amazon serves them, never dimmed or recolored. Only small icons stay inverted, so dark icons
 * become light and stay visible on the black background. It does not rely on Chromium's
 * automatic darkening, which never produces pure black and which pages can switch off.
 *
 * The page and body backgrounds are made transparent, so whatever the filter does not draw
 * shows the WebView's own background, which the extension sets to black.
 *
 * When the WebView is taller than the screen (a web page inside a native scrolling list), one
 * filter over the whole page would need an offscreen buffer larger than the GPU allows, and
 * everything past that limit would not be drawn. In that case the filter is put on blocks of
 * the page small enough to fit instead.
 *
 * Embedded pages (iframes) are drawn inside the inverted page, so they are inverted with it.
 * The script also runs in them (document-start scripts reach every frame): there it asks the
 * page around whether it is inverted and, if so, puts photos and kept buttons back the same way,
 * without a filter of its own. An embedded page that is dark by itself is shown as it is.
 *
 * Called as: (function () {...})()
 * Safe to run many times on the same document: later runs only switch it back on.
 */
(function () {
  try {
    var w = window;
    var d = document;
    var inFrame;
    try { inFrame = w.top !== w; } catch (e) { inFrame = true; }
    if (w.__amoledDark) {
      w.__amoledDark.on();
      return;
    }

    var STYLE_ID = 'amoled-dark-style';
    var SVG_ID = 'amoled-dark-svg';
    var FILTER_ID = 'amoled-dark-lightness';
    var ROOT_FILTER_ID = 'amoled-dark-lightness-root';
    var ATTR = 'data-amoled';
    var NATIVE = 'data-amoled-native';
    var ICON = 'data-amoled-icon';
    var SEEN = 'data-amoled-seen';
    var BG = 'data-amoled-bg';
    var TALL = 'data-amoled-tall';
    var SPLIT = 'data-amoled-split';
    // Set when the inversions really applied above a photo do not add up (shadow trees, the
    // page's own filters...): "inv" adds one, "none" removes this element's own.
    var FIX = 'data-amoled-fix';
    // On an iframe element: the page inside is dark by itself, show it as it is.
    var FRAME_DARK = 'data-amoled-frame-dark';
    var MESSAGE_KEY = '__amoledDark';
    var KEEP_ATTR = 'data-amoled-keep';
    // Amazon's own marker for blocks that keep their original look in its dark mode (home page
    // cards with product tiles): shown as they are, like banners, when not page-sized.
    var AMAZON_KEEP_CLASS = 'aok-sf-theme-mode-reset';
    var SVG_NS = 'http://www.w3.org/2000/svg';

    // For every pixel, out = x - min(r,g,b) + (1 - max(r,g,b)). White becomes pure black,
    // hue and saturation are kept, every step stays inside [0,1], and applying it twice gives
    // the original colors back exactly (the classic invert + hue-rotate does not: it fades
    // photos, which is why it is not used).
    var INV = 'url(#' + FILTER_ID + ')';
    // Same filter with a region that is not limited to the root element's box: on pages
    // whose root element is one screen tall, content scrolled past it must still be drawn.
    // Only the root uses it: on small elements a huge region would cost a large buffer each.
    var ROOT_INV = 'url(#' + ROOT_FILTER_ID + ')';
    var INVERT_TABLE = '1 0';
    var FILTER_PRIMITIVES = [
      // The arithmetic below is only exact on opaque pixels: work on the color made opaque,
      // then give the pixel its transparency back at the end (text edges, transparent
      // backgrounds and shadows stay exact too).
      ['feColorMatrix', { 'in': 'SourceGraphic', result: 'op', type: 'matrix',
        values: '1 0 0 0 0 0 1 0 0 0 0 0 1 0 0 0 0 0 0 1' }],
      ['feColorMatrix', { 'in': 'op', result: 'r', type: 'matrix',
        values: '1 0 0 0 0 1 0 0 0 0 1 0 0 0 0 0 0 0 0 1' }],
      ['feColorMatrix', { 'in': 'op', result: 'g', type: 'matrix',
        values: '0 1 0 0 0 0 1 0 0 0 0 1 0 0 0 0 0 0 0 1' }],
      ['feColorMatrix', { 'in': 'op', result: 'b', type: 'matrix',
        values: '0 0 1 0 0 0 0 1 0 0 0 0 1 0 0 0 0 0 0 1' }],
      ['feBlend', { 'in': 'r', in2: 'g', mode: 'lighten', result: 'mx1' }],
      ['feBlend', { 'in': 'mx1', in2: 'b', mode: 'lighten', result: 'mx' }],
      ['feBlend', { 'in': 'r', in2: 'g', mode: 'darken', result: 'mn1' }],
      ['feBlend', { 'in': 'mn1', in2: 'b', mode: 'darken', result: 'mn' }],
      // 1 - min
      ['feComponentTransfer', { 'in': 'mn', result: 'mninv' }, true],
      // x + (1 - min) - 1 = x - min. Coefficients add up to 1 so alpha stays 1.
      ['feComposite', { 'in': 'op', in2: 'mninv', operator: 'arithmetic',
        k1: '0', k2: '1', k3: '1', k4: '-1', result: 'shifted' }],
      // 1 - max
      ['feComponentTransfer', { 'in': 'mx', result: 'mxinv' }, true],
      // (x - min) + (1 - max)
      ['feComposite', { 'in': 'shifted', in2: 'mxinv', operator: 'arithmetic',
        k1: '0', k2: '1', k3: '1', k4: '0', result: 'inv' }],
      // Original transparency.
      ['feComposite', { 'in': 'inv', in2: 'SourceGraphic', operator: 'in' }]
    ];
    var FILTER_REGIONS = {};
    FILTER_REGIONS[FILTER_ID] = { x: '0', y: '0', width: '1', height: '1',
      filterUnits: 'objectBoundingBox' };
    FILTER_REGIONS[ROOT_FILTER_ID] = { x: '-10000', y: '-10000', width: '100000',
      height: '100000000', filterUnits: 'userSpaceOnUse' };

    // Elements that keep their original colors (inverted twice).
    var KEEP = [
      '.a-button-primary',
      '.a-button-oneclick',
      '.a-button-preorder',
      '.a-button-buybox',
      '.a-badge',
      '.a-badge-label',
      '[data-amoled-keep]'
    ];
    // Media that must look like the original (photos, banners, videos, maps...).
    var MEDIA = [
      'img:not([' + ICON + '])',
      'picture',
      'video',
      'canvas',
      'embed',
      'object',
      'svg image',
      '[' + BG + ']',
      '[' + FRAME_DARK + ']'
    ];
    // Inside an element that is already inverted twice, these must not be inverted again.
    var INNER = [
      'img', 'picture', 'video', 'canvas', 'embed', 'object', 'svg image', '[' + BG + ']',
      '[' + FRAME_DARK + ']'
    ].concat(KEEP);
    var MEDIA_TAGS = { IMG: 1, PICTURE: 1, VIDEO: 1, CANVAS: 1, EMBED: 1, OBJECT: 1, SVG: 1,
      svg: 1, IFRAME: 1 };

    // Repeated so these rules outrank every other rule of this sheet.
    function fixSelector(value) {
      var one = '[' + FIX + '="' + value + '"]';
      return one + one + one + one;
    }

    function prefix(list) {
      return list.map(function (s) { return 'html[' + ATTR + '] ' + s; }).join(',');
    }

    function buildCss() {
      var containers = KEEP.concat(MEDIA).join(',');
      var tall = 'html[' + ATTR + '][' + TALL + '] ';
      // In an embedded page the page around does the inverting: no filter of its own.
      var root = inFrame ? ['html[' + ATTR + ']{color-scheme:only light!important}'] : [
        // Invert everything. The root element is the one place where a filter does not
        // break position:fixed (sticky "Add to cart" bars, headers, bottom sheets). The page
        // and body backgrounds become transparent: inverted white is black anyway, and any
        // area the filter does not draw then shows the WebView's black background.
        'html[' + ATTR + ']{filter:' + ROOT_INV + '!important;background-color:transparent!important;' +
          'background-image:none!important;color-scheme:only light!important}',
        'html[' + ATTR + '] body{background-color:transparent!important;background-image:none!important}'
      ];
      return root.concat([
        // Re-invert photos and media: they come back exactly as served, untouched. Amazon
        // blends product photos into their light gray tile (multiply); against the dark tile
        // that blend would lift their shadows, so it is turned off.
        prefix(MEDIA) + '{filter:' + INV + '!important;mix-blend-mode:normal!important}',
        // Re-invert Amazon's colored call-to-action buttons and badges.
        prefix(KEEP) + '{filter:' + INV + '!important}',
        // Never re-invert something that is already inside a re-inverted element.
        'html[' + ATTR + '] :is(' + containers + ') :is(' + INNER.join(',') + '){filter:none!important}',
        // Tall WebView: no filter on the root, one on each block of the page instead. Blocks
        // too tall to fit are split into their children (SPLIT), and lose their own background
        // so the black WebView background shows between the inverted blocks.
        tall.trim() + '{filter:none!important}',
        tall + '[' + SPLIT + ']>*{filter:' + INV + '!important}',
        tall + '[' + SPLIT + ']{filter:none!important;background-color:transparent!important;' +
          'background-image:none!important}',
        // Media and buttons sitting directly in a split block are not inverted at all.
        tall + '[' + SPLIT + ']>:is(' + containers + '){filter:none!important}',
        'html[' + ATTR + '] ' + fixSelector('inv') + '{filter:' + INV + '!important}',
        'html[' + ATTR + '] ' + fixSelector('none') + '{filter:none!important}',
        'html[' + ATTR + '] ::selection{background:#ffd814!important;color:#000!important}',
        // Pages that are already dark get a pure black background instead of the inversion.
        'html[' + NATIVE + '],html[' + NATIVE + '] body{background-color:#000!important}'
      ]).join('\n');
    }

    function buildShadowCss() {
      var containers = KEEP.concat(MEDIA).join(',');
      return [
        MEDIA.join(',') + '{filter:' + INV + '!important;mix-blend-mode:normal!important}',
        KEEP.join(',') + '{filter:' + INV + '!important}',
        ':is(' + containers + ') :is(' + INNER.join(',') + '){filter:none!important}',
        fixSelector('inv') + '{filter:' + INV + '!important}',
        fixSelector('none') + '{filter:none!important}'
      ].join('\n');
    }

    var state = { active: false };
    // Embedded page: is the page around inverting it (until told otherwise, assume it is), and
    // is this page dark by itself.
    var frameInverted = true;
    var frameDark = false;
    var shadowSheet = null;
    var shadowRoots = [];
    var hostRoots = w.WeakMap ? new WeakMap() : null;
    var sheet = null;      // constructable stylesheet (not subject to CSP style-src)
    var styleEl = null;    // fallback <style> element
    var observer = null;
    var messaging = false;
    var sizeObserver = null;
    var pending = false;
    var queue = [];
    var queueHead = 0;
    var blocksTimer = 0;
    var blocksRun = 0;
    var KEEP_SELECTOR = KEEP.join(',');
    // Cached "does this element invert what it draws", valid until an attribute of ours changes.
    var inversionCache = w.WeakMap ? new WeakMap() : null;
    var inversionGeneration = 0;

    function now() {
      return w.performance && w.performance.now ? w.performance.now() : Date.now();
    }

    function ensureFilter() {
      if (d.getElementById(SVG_ID)) return;
      var holder = d.body || d.documentElement;
      if (!holder) return;
      holder.appendChild(makeFilterSvg());
    }

    function makeFilterSvg() {
      var svg = d.createElementNS(SVG_NS, 'svg');
      svg.setAttribute('id', SVG_ID);
      svg.setAttribute('aria-hidden', 'true');
      svg.setAttribute('width', '0');
      svg.setAttribute('height', '0');
      svg.style.position = 'absolute';
      svg.style.width = '0';
      svg.style.height = '0';
      svg.style.overflow = 'hidden';
      svg.style.pointerEvents = 'none';
      [FILTER_ID, ROOT_FILTER_ID].forEach(function (id) {
        var filter = d.createElementNS(SVG_NS, 'filter');
        var fa = FILTER_REGIONS[id];
        filter.setAttribute('id', id);
        filter.setAttribute('color-interpolation-filters', 'sRGB');
        for (var k in fa) filter.setAttribute(k, fa[k]);
        FILTER_PRIMITIVES.forEach(function (p) {
          var el = d.createElementNS(SVG_NS, p[0]);
          for (var a in p[1]) el.setAttribute(a, p[1][a]);
          if (p[2]) {
            ['feFuncR', 'feFuncG', 'feFuncB'].forEach(function (f) {
              var fn = d.createElementNS(SVG_NS, f);
              fn.setAttribute('type', 'table');
              fn.setAttribute('tableValues', INVERT_TABLE);
              el.appendChild(fn);
            });
          }
          filter.appendChild(el);
        });
        svg.appendChild(filter);
      });
      return svg;
    }

    // A filter reference inside a shadow tree only finds filters of that tree.
    function ensureShadowFilter(root) {
      try {
        if (!root.querySelector('#' + SVG_ID)) root.appendChild(makeFilterSvg());
      } catch (e) { /* closed or detached */ }
    }

    function ensureStyle() {
      var root = d.documentElement;
      if (!root) return;
      ensureFilter();
      var text = buildCss();
      if (!sheet && !styleEl) {
        try {
          if ('adoptedStyleSheets' in d) {
            sheet = new CSSStyleSheet();
            sheet.__amoledText = '';
          }
        } catch (e) { sheet = null; }
      }
      if (sheet) {
        if (sheet.__amoledText !== text) {
          sheet.replaceSync(text);
          sheet.__amoledText = text;
        }
        var list = d.adoptedStyleSheets;
        if (list.indexOf(sheet) < 0) d.adoptedStyleSheets = list.concat([sheet]);
        return;
      }
      if (!styleEl || !styleEl.isConnected) {
        styleEl = d.getElementById(STYLE_ID) || d.createElement('style');
        styleEl.id = STYLE_ID;
        (d.head || root).appendChild(styleEl);
      }
      if (styleEl.textContent !== text) styleEl.textContent = text;
    }

    function setStyleDisabled(disabled) {
      if (sheet) sheet.disabled = disabled;
      else if (styleEl && styleEl.sheet) styleEl.sheet.disabled = disabled;
    }

    function luminance(color) {
      var m = /rgba?\(([^)]+)\)/.exec(color || '');
      if (!m) return null;
      var p = m[1].split(/[ ,\/]+/).filter(Boolean).map(parseFloat);
      if (p.length > 3 && p[3] === 0) return null; // transparent
      return (0.2126 * p[0] + 0.7152 * p[1] + 0.0722 * p[2]) / 255;
    }

    // Decide whether the page is light (invert it) or already dark (only blacken it).
    function checkNativeDark() {
      var root = d.documentElement;
      var body = d.body;
      if (!root || !body || !state.active) return;
      setStyleDisabled(true);
      var l = luminance(getComputedStyle(body).backgroundColor);
      if (l === null) l = luminance(getComputedStyle(root).backgroundColor);
      setStyleDisabled(false);
      if (inFrame) {
        var dark = l !== null && l < 0.3;
        if (dark !== frameDark) {
          frameDark = dark;
          postToParent(dark ? 'dark-frame' : 'light-frame');
        }
        applyFrameState();
        return;
      }
      if (l !== null && l < 0.3) {
        root.removeAttribute(ATTR);
        root.setAttribute(NATIVE, '');
      } else {
        root.removeAttribute(NATIVE);
        root.setAttribute(ATTR, '');
      }
      syncShadowSheet();
      notifyFrames();
    }

    // region Embedded pages.

    function postToParent(message) {
      try {
        var data = {};
        data[MESSAGE_KEY] = message;
        w.parent.postMessage(data, '*');
      } catch (e) { /* detached */ }
    }

    // In an embedded page: our attribute only while the page around inverts us.
    function applyFrameState() {
      var root = d.documentElement;
      if (!root || !inFrame) return;
      var on = state.active && frameInverted && !frameDark;
      if (on !== root.hasAttribute(ATTR)) {
        setFlag(root, ATTR, on);
        syncShadowSheet();
        enqueue(root, true);
      }
    }

    function frames() {
      var list = [];
      var add = function (nodes) { for (var i = 0; i < nodes.length; i++) list.push(nodes[i]); };
      add(d.getElementsByTagName('iframe'));
      add(d.getElementsByTagName('frame'));
      for (var r = 0; r < shadowRoots.length; r++) add(shadowRoots[r].querySelectorAll('iframe,frame'));
      return list;
    }

    // Tells an embedded page whether it ends up inverted: our own filters and the page's
    // above it, plus ours if we are embedded and inverted ourselves.
    function sendFrameState(frame) {
      try {
        var root = d.documentElement;
        var count = inFrame && root && root.hasAttribute(ATTR) ? 1 : 0;
        for (var n = frame; n && n.nodeType === 1; n = renderedParent(n)) {
          if (invertsSelf(n)) count++;
        }
        var data = {};
        data[MESSAGE_KEY] = 'state';
        data.inverted = count % 2 === 1;
        frame.contentWindow.postMessage(data, '*');
      } catch (e) { /* gone */ }
    }

    function notifyFrames() {
      var list = frames();
      for (var i = 0; i < list.length; i++) if (list[i].__amoledFrame) sendFrameState(list[i]);
    }

    function onMessage(e) {
      var data = e.data;
      if (!data || typeof data !== 'object' || !(MESSAGE_KEY in data)) return;
      var message = data[MESSAGE_KEY];
      if (message === 'state') {
        if (inFrame && e.source === w.parent) {
          frameInverted = !!data.inverted;
          applyFrameState();
        }
        return;
      }
      // From one of our embedded pages: find its element.
      var list = frames();
      for (var i = 0; i < list.length; i++) {
        var frame = list[i];
        if (frame.contentWindow !== e.source) continue;
        frame.__amoledFrame = true;
        if (message === 'dark-frame' || message === 'light-frame') {
          setFlag(frame, FRAME_DARK, message === 'dark-frame');
          fixParity(frame);
        }
        sendFrameState(frame);
        return;
      }
    }

    // endregion

    // Elements without a size yet (hidden carousel slides, images not laid out) are looked at
    // again once they get one.
    function watchSize(el) {
      if (el.__amoledWatched) return;
      if (!sizeObserver) {
        if (!w.ResizeObserver) return;
        sizeObserver = new ResizeObserver(function (entries) {
          for (var i = 0; i < entries.length; i++) {
            var t = entries[i].target;
            var r = entries[i].contentRect;
            if (t.tagName === 'IMG') {
              t.removeAttribute(SEEN);
              enqueue(t, false);
            } else if (r.width > 0 && r.height > 0) {
              sizeObserver.unobserve(t);
              t.__amoledWatched = false;
              enqueue(t, false);
            }
          }
        });
      }
      el.__amoledWatched = true;
      sizeObserver.observe(el);
    }

    // Layout size, which transforms (entrance animations, carousel zoom) do not change.
    function layoutSize(el) {
      if (typeof el.offsetWidth === 'number') return Math.max(el.offsetWidth, el.offsetHeight);
      var r = el.getBoundingClientRect();
      return Math.max(r.width, r.height);
    }

    function setFlag(el, attr, on) {
      if (on) {
        if (!el.hasAttribute(attr)) { el.setAttribute(attr, ''); inversionGeneration++; return true; }
      } else if (el.hasAttribute(attr)) {
        el.removeAttribute(attr);
        inversionGeneration++;
        return true;
      }
      return false;
    }

    // Whether the element inverts what it draws: one of our filters, or the page's own invert().
    function invertsSelf(el) {
      if (inversionCache) {
        var hit = inversionCache.get(el);
        if (hit && hit.g === inversionGeneration) return hit.v;
      }
      var v = false;
      var f = getComputedStyle(el).filter;
      if (f && f !== 'none') {
        if (f.indexOf(FILTER_ID) >= 0) {
          v = true;
        } else {
          var m = /invert\(\s*([\d.]+)(%?)\s*\)/.exec(f);
          if (m) v = parseFloat(m[1]) / (m[2] ? 100 : 1) >= 0.5;
        }
      }
      if (inversionCache) inversionCache.set(el, { g: inversionGeneration, v: v });
      return v;
    }

    // Parent in the rendered (flat) tree: through slots and out of shadow roots.
    function renderedParent(n) {
      if (n.assignedSlot) return n.assignedSlot;
      if (n.parentElement) return n.parentElement;
      var p = n.parentNode;
      return p && p.host ? p.host : null;
    }

    // Photos, banners and kept buttons must end up with an even number of inversions (shown as
    // served). The CSS gets this right in ordinary pages; this checks what is really applied,
    // so nesting the CSS cannot see (shadow trees, the page's own filters) is corrected too.
    function countInversions(el) {
      var count = (invertsSelf(el) ? 1 : 0) + (inFrame ? 1 : 0);
      for (var n = renderedParent(el); n && n.nodeType === 1; n = renderedParent(n)) {
        if (invertsSelf(n)) count++;
      }
      return count;
    }

    function setInlineFilter(el, value) {
      if (value) {
        el.style.setProperty('filter', value, 'important');
        el.__amoledInline = value;
        el.setAttribute(FIX, value === 'none' ? 'none' : 'inv');
      } else {
        if (el.__amoledInline) el.style.removeProperty('filter');
        el.__amoledInline = null;
        el.removeAttribute(FIX);
      }
      inversionGeneration++;
    }

    // Photos, banners and kept buttons must end up with an even number of inversions (shown as
    // served). The CSS gets this right in ordinary pages; this checks what is really applied, so
    // nesting the CSS cannot see (shadow trees, the page's own filters) and page rules that beat
    // ours are corrected too. The correction goes in the element's own style with !important,
    // which no stylesheet rule can override.
    function fixParity(el) {
      var root = d.documentElement;
      if (!root || !root.hasAttribute(ATTR)) {
        if (el.hasAttribute(FIX) || el.__amoledInline) setInlineFilter(el, null);
        return;
      }
      if (countInversions(el) % 2 === 0) return;
      var hadFix = !!el.__amoledInline || el.hasAttribute(FIX);
      if (hadFix) {
        // Our earlier correction no longer fits: start again from the page's own state.
        setInlineFilter(el, null);
        if (countInversions(el) % 2 === 0) return;
      }
      setInlineFilter(el, invertsSelf(el) ? 'none' : INV);
      // What is inside counts this element too: check it again.
      if (el.firstElementChild) enqueue(el, true);
    }

    // Small images and SVGs are icons: they stay inverted, so dark icons become light.
    // Classified again whenever the image changes: lazy loading shows a tiny placeholder
    // first, then swaps in the real photo.
    function classifyImage(img) {
      var src = img.currentSrc || img.src || '';
      if (img.__amoledSrc === src && img.hasAttribute(SEEN)) {
        if (!img.hasAttribute(ICON)) fixParity(img);
        return;
      }
      var svg = /\.svg([?#]|$)/i.test(src) || /^data:image\/svg/i.test(src);
      var shown = layoutSize(img);
      watchSize(img);
      var natural = Math.max(img.naturalWidth || 0, img.naturalHeight || 0);
      var icon;
      if (/\/images\/I\//.test(src)) {
        // Amazon serves product and content photos from /images/I/: never icons.
        icon = false;
      } else if (shown > 0) {
        icon = shown <= (svg ? 64 : 40) || (natural >= 8 && natural <= 48 && shown <= 96);
      } else if (natural > 0 || svg) {
        icon = svg || (natural >= 8 && natural <= 40);
      } else {
        // Not loaded and not laid out: decided on load (see the load listener) or resize.
        return;
      }
      img.__amoledSrc = src;
      setFlag(img, SEEN, true);
      setFlag(img, ICON, icon);
      if (!icon) fixParity(img);
      else if (img.hasAttribute(FIX) || img.__amoledInline) setInlineFilter(img, null);
    }

    // Banners and photos drawn as CSS background images, from a stylesheet class rather
    // than an inline style. Small ones (sprites) are icons and stay inverted; big sections
    // with many children are page backgrounds, not pictures, and stay inverted too.
    function classifyBackground(el) {
      var bi = getComputedStyle(el).backgroundImage;
      if (!bi || bi.indexOf('url(') < 0) {
        setFlag(el, BG, false);
        return;
      }
      var width = typeof el.offsetWidth === 'number' ? el.offsetWidth : el.getBoundingClientRect().width;
      var height = typeof el.offsetHeight === 'number' ? el.offsetHeight : el.getBoundingClientRect().height;
      if (!width || !height) {
        watchSize(el);
        return;
      }
      var text = (el.textContent || '').replace(/\s+/g, '');
      var picture = Math.max(width, height) > 40 && height <= 900 &&
        el.getElementsByTagName('*').length <= 40 && text.length <= 60;
      if (setFlag(el, BG, picture) && el.firstElementChild) enqueue(el, true);
      if (picture || el.__amoledInline) fixParity(el);
    }

    function syncShadowSheet() {
      if (!shadowSheet) return;
      var root = d.documentElement;
      shadowSheet.disabled = !(state.active && root && root.hasAttribute(ATTR));
    }

    function adoptSheet(root) {
      try {
        var list = root.adoptedStyleSheets;
        // Components often replace their adopted sheets after attaching the root.
        if (list.indexOf(shadowSheet) < 0) root.adoptedStyleSheets = list.concat([shadowSheet]);
      } catch (e) { /* old engine */ }
    }

    function watchShadowRoot(root) {
      if (!root) return;
      if (!root.__amoledDark) {
        if (!shadowSheet) {
          try {
            shadowSheet = new CSSStyleSheet();
            shadowSheet.replaceSync(buildShadowCss());
          } catch (e) { return; }
          syncShadowSheet();
        }
        root.__amoledDark = true;
        shadowRoots.push(root);
        if (w.MutationObserver) {
          new MutationObserver(function (records) {
            adoptSheet(root);
            ensureShadowFilter(root);
            onMutations(records);
          }).observe(root, { childList: true, subtree: true, attributes: true,
            attributeFilter: ['src', 'srcset', 'class', 'style'] });
        }
        root.addEventListener('load', onLoadCapture, true);
        ensureShadowFilter(root);
        var kids = root.children;
        for (var i = 0; i < kids.length; i++) enqueue(kids[i], true);
      }
      adoptSheet(root);
    }

    function shadowRootOf(el) {
      return el.shadowRoot || (hostRoots && hostRoots.get(el)) || null;
    }

    // A card whose background is a video, with its title written over it (Amazon's video
    // cards): the title is meant to be read on the video, so the whole card keeps its look,
    // like a banner. The card is the highest ancestor that covers the same box as the video.
    function keepVideoCard(video) {
      var vr = video.getBoundingClientRect();
      if (vr.width < 120 || vr.height < 120) return;
      var card = null;
      // Wrappers of another size (an empty box around an absolutely placed video) are passed
      // over; the walk stops at the first clearly larger block.
      for (var n = video.parentElement, depth = 0; n && n !== d.body && depth < 12; n = n.parentElement, depth++) {
        var r = n.getBoundingClientRect();
        if (r.width * r.height > vr.width * vr.height * 1.3) break;
        if (Math.abs(r.width - vr.width) <= 8 && Math.abs(r.height - vr.height) <= 8) card = n;
      }
      if (!card) return;
      var text = (card.textContent || '').replace(/\s+/g, '');
      if (!text || text.length > 160 || card.getElementsByTagName('*').length > 80) return;
      if (setFlag(card, KEEP_ATTR, true)) {
        fixParity(card);
        enqueue(card, true);
      }
    }

    function checkElement(el) {
      if (!el.isConnected) return;
      var sr = shadowRootOf(el);
      if (sr) watchShadowRoot(sr);
      if (el.tagName === 'IMG') {
        classifyImage(el);
        return;
      }
      if (el === d.documentElement || el === d.body) return;
      if (el.namespaceURI === SVG_NS) {
        if (el.localName === 'image') fixParity(el);
        return;
      }
      if (el.classList && el.classList.contains(AMAZON_KEEP_CLASS)) {
        var big = el.offsetHeight > 1200 || el.offsetWidth > w.innerWidth * 1.2;
        if (setFlag(el, KEEP_ATTR, !big) && el.firstElementChild) enqueue(el, true);
      }
      var tag = el.tagName;
      if (tag === 'VIDEO') keepVideoCard(el);
      if (tag === 'IFRAME' || tag === 'FRAME') {
        if (el.hasAttribute(FRAME_DARK)) fixParity(el);
        if (el.__amoledFrame) sendFrameState(el);
        return;
      }
      if (tag === 'PICTURE' || tag === 'VIDEO' || tag === 'CANVAS' || tag === 'EMBED' ||
          tag === 'OBJECT' || (el.matches && el.matches(KEEP_SELECTOR))) {
        fixParity(el);
        return;
      }
      classifyBackground(el);
    }

    function enqueue(node, deep) {
      if (!node || node.nodeType !== 1) return;
      queue.push(node);
      if (deep && node.firstElementChild) {
        var all = node.getElementsByTagName('*');
        for (var i = 0; i < all.length; i++) queue.push(all[i]);
      }
      // Elements in a shadow tree are reached through their host (see checkElement).
      schedule();
    }

    // Works through the queue a few milliseconds per frame, so a big page never freezes.
    function processQueue() {
      pending = false;
      if (!state.active) return;
      var root = d.documentElement;
      if (!root) return;
      ensureStyle();
      if (!inFrame && !root.hasAttribute(ATTR) && !root.hasAttribute(NATIVE)) root.setAttribute(ATTR, '');
      var start = now();
      while (queueHead < queue.length) {
        var el = queue[queueHead++];
        try { checkElement(el); } catch (e) { /* keep going */ }
        if ((queueHead & 31) === 0 && now() - start > 8) break;
      }
      if (queueHead >= queue.length) {
        queue = [];
        queueHead = 0;
      } else {
        schedule();
      }
    }

    function schedule() {
      if (pending) return;
      pending = true;
      if (w.requestAnimationFrame) w.requestAnimationFrame(processQueue);
      else setTimeout(processQueue, 16);
    }

    function isTallViewport() {
      if (inFrame) return false;
      var dpr = w.devicePixelRatio || 1;
      var screenHeight = (w.screen && w.screen.height) || 0;
      return screenHeight > 0 && w.innerHeight > screenHeight * 1.25 && w.innerHeight * dpr > 3500;
    }

    // Tall WebView: mark the blocks that are too tall to be filtered in one piece.
    function layoutBlocks() {
      blocksTimer = 0;
      var root = d.documentElement;
      var body = d.body;
      if (!root || !body || !state.active) return;
      var marked = d.querySelectorAll('[' + SPLIT + ']');
      if (!isTallViewport()) {
        setFlag(root, TALL, false);
        for (var m = 0; m < marked.length; m++) marked[m].removeAttribute(SPLIT);
        return;
      }
      var run = ++blocksRun;
      var limit = Math.floor(3500 / (w.devicePixelRatio || 1));
      var stack = [body];
      while (stack.length) {
        var el = stack.pop();
        el.__amoledBlocks = run;
        setFlag(el, SPLIT, true);
        var kids = el.children;
        for (var i = 0; i < kids.length; i++) {
          var k = kids[i];
          if (MEDIA_TAGS[k.tagName] || !k.firstElementChild) continue;
          if (k.getBoundingClientRect().height > limit) stack.push(k);
        }
      }
      for (var j = 0; j < marked.length; j++) {
        if (marked[j].__amoledBlocks !== run) marked[j].removeAttribute(SPLIT);
      }
      setFlag(root, TALL, true);
    }

    function scheduleBlocks() {
      if (blocksTimer) return;
      blocksTimer = setTimeout(layoutBlocks, 250);
    }

    function onMutations(records) {
      for (var i = 0; i < records.length; i++) {
        var rec = records[i];
        if (rec.type === 'childList') {
          for (var j = 0; j < rec.addedNodes.length; j++) enqueue(rec.addedNodes[j], true);
        } else if (rec.attributeName === 'style') {
          if (rec.target.__amoledInline) enqueue(rec.target, false);
        } else {
          var t = rec.target;
          // A class change can show a background on the element or on a few children.
          enqueue(t, rec.attributeName === 'class' && t.getElementsByTagName('*').length <= 50);
          if (t.tagName === 'IMG') t.removeAttribute(SEEN);
        }
      }
      scheduleBlocks();
    }

    function onLoadCapture(e) {
      var t = e.target;
      if (t && (t.tagName === 'IFRAME' || t.tagName === 'FRAME')) {
        // A new page in the frame: it says hello again if the script runs there.
        t.__amoledFrame = false;
        t.removeAttribute(FRAME_DARK);
        return;
      }
      if (t && t.tagName === 'IMG') {
        t.removeAttribute(SEEN);
        enqueue(t, false);
      }
    }

    function on() {
      state.active = true;
      var root = d.documentElement;
      if (!root) {
        // Injected before the document element exists: wait for it.
        if (w.MutationObserver) {
          var wait = new MutationObserver(function () {
            if (d.documentElement) { wait.disconnect(); on(); }
          });
          wait.observe(d, { childList: true });
        }
        return;
      }
      ensureStyle();
      if (inFrame) applyFrameState();
      else if (!root.hasAttribute(NATIVE)) root.setAttribute(ATTR, '');
      syncShadowSheet();
      if (!messaging) {
        messaging = true;
        w.addEventListener('message', onMessage);
        if (inFrame) postToParent('hello');
      }
      if (!observer && w.MutationObserver) {
        observer = new MutationObserver(onMutations);
        observer.observe(root, { childList: true, subtree: true, attributes: true,
          attributeFilter: ['src', 'srcset', 'class', 'style'] });
        d.addEventListener('load', onLoadCapture, true);
        w.addEventListener('resize', scheduleBlocks);
      }
      var ready = function () { checkNativeDark(); enqueue(root, true); layoutBlocks(); };
      // Page styles can arrive late and change what applies: check everything again a few times.
      [1500, 4000, 8000, 15000].forEach(function (delay) {
        setTimeout(function () { if (state.active && d.documentElement) enqueue(d.documentElement, true); }, delay);
      });
      if (d.readyState === 'loading') {
        d.addEventListener('DOMContentLoaded', ready, { once: true });
      } else {
        checkNativeDark();
      }
      w.addEventListener('load', ready, { once: true });
      enqueue(root, true);
      scheduleBlocks();
    }

    function off() {
      state.active = false;
      if (observer) { observer.disconnect(); observer = null; }
      if (sizeObserver) { sizeObserver.disconnect(); sizeObserver = null; }
      d.removeEventListener('load', onLoadCapture, true);
      w.removeEventListener('resize', scheduleBlocks);
      var root = d.documentElement;
      if (root) { root.removeAttribute(ATTR); root.removeAttribute(NATIVE); root.removeAttribute(TALL); }
      syncShadowSheet();
      if (sheet) {
        d.adoptedStyleSheets = d.adoptedStyleSheets.filter(function (s) { return s !== sheet; });
      }
      if (styleEl && styleEl.parentNode) styleEl.parentNode.removeChild(styleEl);
      var svg = d.getElementById(SVG_ID);
      if (svg && svg.parentNode) svg.parentNode.removeChild(svg);
    }

    var Proto = w.Element && w.Element.prototype;
    if (Proto && Proto.attachShadow && !Proto.attachShadow.__amoledDark) {
      var attachShadow = Proto.attachShadow;
      var patched = function () {
        var root = attachShadow.apply(this, arguments);
        try {
          if (hostRoots) hostRoots.set(this, root);
          if (state.active) watchShadowRoot(root);
        } catch (e) { /* never break the component */ }
        return root;
      };
      patched.__amoledDark = true;
      Proto.attachShadow = patched;
    }

    // firstReadyState: 'loading' when injected at document start, later otherwise (diagnostics).
    w.__amoledDark = { on: on, off: off, firstReadyState: d.readyState };
    on();
  } catch (e) {
    // Never break the page.
  }
})
