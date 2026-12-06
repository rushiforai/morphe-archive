/* ============================================================================
   Omnivox — always-dark theme, colour engine.

   The vendor pages are server-rendered Intraflex + a React SPA. Between them
   they carry thousands of hardcoded light colours: <body bgcolor="#ffffff"
   text="#000000">, inline style="color:#000", #FFF table cells, light grey
   panels painted from CssGlobal.min.css / App.css. No selector list written by
   hand stays correct across modules, so the theme is applied by reading the
   computed style of every element and repainting only the colour channels.

   What it touches:
     background-color   light  -> the Material 3 surface/container roles
     background-image   near-white gradients -> removed (colour only)
     color              text -> on-surface, links -> primary, category hues ->
                        error/tertiary/primary
     border-color       light borders -> outline-variant
     sprite masks       module accent tints -> primary
     bgcolor/text/link/vlink/alink attributes -> removed (legacy HTML)

   What it never touches: layout, box model, font, size, spacing, viewport,
   vendor chrome, photographs. Monochrome artwork is filtered, never
   repainted: sprite layers by dark.css, icons and inline SVG here.

   Palette: Material 3 dark scheme from the device's own theme colours, read by
   the Java side and handed over as window.OVX_PALETTE (see the palette block).
   Nothing here is a fixed colour except the Material error role, which the
   wallpaper palette does not carry.

   Timing: the first pass runs when the script is inserted (onPageFinished) and
   the document is revealed at the end of it. After that the SPA swaps views in
   place, so every mutation repaints only the mutated subtree, on the next
   animation frame — no rescan of the whole page for an ordinary mutation, no
   visible light frame.
   ========================================================================== */

(function () {
  'use strict';

  function reveal() {
    try {
      document.documentElement.style.removeProperty('visibility');
    } catch (e) {}
  }

  if (window.__omnivoxDark) {
    // second injection into the same document (re-fired onPageFinished)
    reveal();
    return;
  }
  window.__omnivoxDark = true;

  // --- palette -------------------------------------------------------------
  // Material 3 dark scheme, resolved from the device's own tonal palettes. The
  // Java side reads android.R.color system_neutral1/neutral2/accent1/2/3 — the
  // colour derivation the system makes from the wallpaper palette chosen in
  // Settings > Wallpaper & style > Colors — and writes them to
  // window.OVX_PALETTE. Those resources exist from Android 12; on older builds
  // the Material 3 baseline ramps below are used, so the roles are identical
  // and only the hue is fixed.
  //
  // A ramp is 13 colours indexed by the platform's tone index (0 = white,
  // 1000 = black). rampRgb() walks to any MD3 tone between those stops.

  var RAMP_INDEX = [0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000];

  var BASELINE = {
    n1: ['#ffffff', '#fefbff', '#f1f0f7', '#e2e2e9', '#c6c6cd', '#ababb1', '#909097',
         '#76777d', '#5d5e64', '#45464c', '#2f3036', '#1a1b20', '#000000'],
    n2: ['#ffffff', '#fefbff', '#f0f0fa', '#e1e2ec', '#c5c6d0', '#a9abb4', '#8f9099',
         '#757780', '#5c5e67', '#44464f', '#2e3038', '#191b23', '#000000'],
    a1: ['#ffffff', '#fefbff', '#eef0ff', '#d9e2ff', '#b0c6ff', '#94aae4', '#7a90c8',
         '#6076ac', '#475d92', '#2f4578', '#152e60', '#001945', '#000000'],
    a2: ['#ffffff', '#fefbff', '#eef0ff', '#dce2f9', '#c0c6dc', '#a4abc1', '#8a90a5',
         '#70778b', '#575e71', '#404659', '#2a3042', '#151b2c', '#000000'],
    a3: ['#ffffff', '#fffbff', '#ffebfa', '#fdd7fa', '#e0bbdd', '#c3a0c1', '#a886a6',
         '#8c6d8c', '#725572', '#593d59', '#412742', '#2a122c', '#000000']
  };

  function rampRgb(ramp, tone) {
    var idx = (100 - tone) * 10;
    var hi = 0;
    while (hi < RAMP_INDEX.length - 1 && RAMP_INDEX[hi] < idx) hi++;
    var b = parse(ramp[hi]);
    if (!b) b = { r: 0, g: 0, b: 0, a: 1 };
    if (hi === 0 || RAMP_INDEX[hi] === idx) return b;
    var a = parse(ramp[hi - 1]);
    if (!a) return b;
    var f = (idx - RAMP_INDEX[hi - 1]) / (RAMP_INDEX[hi] - RAMP_INDEX[hi - 1]);
    return { r: a.r + (b.r - a.r) * f, g: a.g + (b.g - a.g) * f, b: a.b + (b.b - a.b) * f, a: 1 };
  }

  function cssColor(c) {
    return 'rgb(' + Math.round(c.r) + ',' + Math.round(c.g) + ',' + Math.round(c.b) + ')';
  }

  function sameColor(a, b) {
    return a && b && Math.abs(a.r - b.r) < 1.5 && Math.abs(a.g - b.g) < 1.5
      && Math.abs(a.b - b.b) < 1.5;
  }

  var PAL = window.OVX_PALETTE || BASELINE;
  var N1 = PAL.n1 || BASELINE.n1;
  var N2 = PAL.n2 || BASELINE.n2;
  var A1 = PAL.a1 || BASELINE.a1;
  var A2 = PAL.a2 || BASELINE.a2;
  var A3 = PAL.a3 || BASELINE.a3;

  // Material 3 dark roles, by tone:
  //   background 6, containers 12/17, on-surface 90, variant 80, outline 50/30,
  //   primary 80 with container 30, tertiary 80 with container 30.
  var R = {
    bg: rampRgb(N1, 6),
    surface: rampRgb(N1, 12),
    surfaceHigh: rampRgb(N1, 17),
    surfaceHighest: rampRgb(N1, 22),
    onSurface: rampRgb(N1, 90),
    onSurfaceVariant: rampRgb(N2, 80),
    outline: rampRgb(N2, 50),
    outlineVariant: rampRgb(N2, 30),
    primary: rampRgb(A1, 80),
    primaryContainer: rampRgb(A1, 30),
    onPrimaryContainer: rampRgb(A1, 90),
    tertiary: rampRgb(A3, 80),
    tertiaryContainer: rampRgb(A3, 30),
    secondary: rampRgb(A2, 80),
    secondaryContainer: rampRgb(A2, 30),
    onSecondaryContainer: rampRgb(A2, 90),
    // The wallpaper palette carries no error ramp; these are Material's own
    // dark-scheme error values and are the same on every device.
    error: { r: 242, g: 184, b: 181, a: 1 },
    errorContainer: { r: 140, g: 29, b: 24, a: 1 }
  };

  var TEXT = cssColor(R.onSurface);
  var MUTED = cssColor(R.onSurfaceVariant);
  var PANEL = cssColor(R.surface); // gradient panels are containers, not canvas
  var LINK = cssColor(R.primary);
  var BORDER = cssColor(R.outlineVariant);

  function applyPaletteVars(doc) {
    var s = doc.documentElement.style;
    s.setProperty('--ovx-bg', cssColor(R.bg));
    s.setProperty('--ovx-surface', PANEL);
    s.setProperty('--ovx-surface-high', cssColor(R.surfaceHigh));
    s.setProperty('--ovx-text', TEXT);
    s.setProperty('--ovx-muted', MUTED);
    s.setProperty('--ovx-link', LINK);
    s.setProperty('--ovx-border', BORDER);
    s.setProperty('--ovx-outline', cssColor(R.outline));
    s.setProperty('--ovx-primary-container', cssColor(R.primaryContainer));
    s.setProperty('--ovx-on-primary-container', cssColor(R.onPrimaryContainer));
    s.setProperty('--ovx-secondary-container', cssColor(R.secondaryContainer));
    s.setProperty('--ovx-on-secondary-container', cssColor(R.onSecondaryContainer));
  }

  // --- colour helpers ------------------------------------------------------

  function parse(c) {
    if (!c) return null;
    var hex = /^#([0-9a-f]{3,8})$/i.exec(c.trim());
    if (hex) {
      var s = hex[1];
      if (s.length === 3 || s.length === 4) {
        s = s.split('').map(function (ch) { return ch + ch; }).join('');
      }
      var r = parseInt(s.slice(0, 2), 16);
      var g = parseInt(s.slice(2, 4), 16);
      var b = parseInt(s.slice(4, 6), 16);
      var a = s.length >= 8 ? parseInt(s.slice(6, 8), 16) / 255 : 1;
      if (isNaN(r) || isNaN(g) || isNaN(b)) return null;
      return { r: r, g: g, b: b, a: a };
    }
    var m = /rgba?\(([^)]+)\)/.exec(c);
    if (!m) return null;
    var p = m[1].split(',').map(function (v) { return parseFloat(v); });
    if (p.length < 3 || isNaN(p[0])) return null;
    return { r: p[0], g: p[1], b: p[2], a: p.length > 3 ? p[3] : 1 };
  }

  function lin(v) {
    v /= 255;
    return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
  }

  function lum(c) {
    return 0.2126 * lin(c.r) + 0.7152 * lin(c.g) + 0.0722 * lin(c.b);
  }

  function toHsl(c) {
    var r = c.r / 255, g = c.g / 255, b = c.b / 255;
    var max = Math.max(r, g, b), min = Math.min(r, g, b);
    var h = 0, s = 0, l = (max + min) / 2;
    var d = max - min;
    if (d) {
      s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
      if (max === r) h = ((g - b) / d + (g < b ? 6 : 0));
      else if (max === g) h = (b - r) / d + 2;
      else h = (r - g) / d + 4;
      h *= 60;
    }
    return { h: h, s: s, l: l };
  }

  // Where a scrim should end: the element's own surface if it has an opaque one, the
  // filled-card tone when the vendor raised this element with a shadow, and the plain
  // container role otherwise. Computed from the value before this pass, so the second
  // pass sees the tone the first pass wrote and leaves it alone.
  function scrimTarget(card, bg) {
    if (bg && bg.a > 0.9) return bg;
    return card ? R.surfaceHighest : R.surface;
  }

  // A shadow the vendor drew for a white page is grey (#999 on the Actualités cards)
  // and reads as a glow around the card once the page is dark. Material 3 dark
  // elevates with tone, not with shadow, so a shadow that is not dark is dropped.
  function shadowIsLight(shadow) {
    var tokens = shadow.match(/rgba?\([^)]*\)|#[0-9a-fA-F]{3,8}/g);
    // No colour at all means currentColor, which the theme has already made light.
    if (!tokens || !tokens.length) return true;
    for (var i = 0; i < tokens.length; i++) {
      var c = parse(tokens[i]);
      if (!c || lum(c) > 0.25) return true;
    }
    return false;
  }

  // A light surface becomes a Material 3 one, and the vendor's hierarchy is kept
  // by keeping its direction: the lighter the original, the higher the container
  // step. The white card is the raised container, the page background sits on the
  // canvas, and a band the vendor drew darker than the page lands between them.
  // A coloured surface is a category chip or band, not a neutral surface, so it
  // keeps its meaning in the container role of its hue family.
  //
  // Which backgrounds are a themed surface at all: anything light, and anything
  // strongly coloured — a category band keeps its meaning in a container role even
  // when the vendor painted it mid-dark (#00864E is not light by luminance, but it
  // is a category colour all the same).
  function isThemedSurface(c) {
    if (lum(c) > 0.42) return true;
    return c.a >= 0.95 && toHsl(c).s > 0.35;
  }

  function darkSurface(c) {
    if (c.a < 0.95) {
      return 'rgba(' + Math.round(R.onSurface.r) + ',' + Math.round(R.onSurface.g) + ','
        + Math.round(R.onSurface.b) + ',' + Math.min(0.08, 0.03 + c.a * 0.05).toFixed(3) + ')';
    }
    var l = lum(c);
    var h = toHsl(c);
    if (h.s > 0.22) {
      if (h.h < 45 || h.h > 330) return cssColor(R.errorContainer);
      if (h.h > 80 && h.h < 170) return cssColor(R.tertiaryContainer);
      return cssColor(R.primaryContainer);
    }
    return cssColor(rampRgb(N1, l >= 0.96 ? 17 : l >= 0.88 ? 12 : l >= 0.72 ? 8 : 6));
  }

  // One foreground role per meaning: text is on-surface, links are primary, and
  // the vendor's category hues keep their meaning (red/orange -> error,
  // green -> tertiary). Everything else the vendor tinted with a module accent —
  // headings, counters, page titles — is text, so it takes on-surface: in
  // Material 3 an accent in body text reads as a link.
  function isRedHue(h) {
    return h < 45 || h > 330;
  }

  function isGreenHue(h) {
    return h > 80 && h < 170;
  }

  // Material 3 has one text colour per role: body text is on-surface, supporting text
  // is on-surface-variant. The vendor tints course titles, counters and headings with a
  // module or category colour, which on a dark page reads as a status it does not carry,
  // so a coloured label takes the supporting tone. Only the very darkest neutral is body
  // text; links are coloured by the caller.
  function lightText(c) {
    var h = toHsl(c);
    if (h.s <= 0.15 && lum(c) < 0.10) return TEXT;
    return MUTED;
  }

  // The three places an icon can live, each with its own Material 3 role. The navigation
  // bar's selected item is an indicator (secondary container) with its icon on it
  // (on-secondary container), which is what the vendor's cyan bar and tint stand in for.
  // The tab row itself is not painted from here; see isTabRowItem().
  function chromeRole(el) {
    for (var p = el.parentNode; p && p.nodeType === 1; p = p.parentNode) {
      if (p.id === 'divFooter') {
        return {
          color: R.onSecondaryContainer,
          css: cssColor(R.onSecondaryContainer),
          indicator: cssColor(R.secondaryContainer)
        };
      }
      if (p.id === 'divHeader') {
        return { color: R.onSurface, css: TEXT, indicator: LINK };
      }
    }
    return { color: R.onSurfaceVariant, css: MUTED, indicator: LINK };
  }

  // The tab row recolours itself: the vendor moves a class (divMenuItemSelected) on the
  // item and that one class paints the cell, the rule under it and the icon mask. An
  // inline colour written by this script outranks the vendor's class rule and cannot be
  // taken back, so the colour would stay on the tab after the selection moved to
  // another one. Those elements are left to the tab row rules in dark.css, which follow
  // the class the vendor keeps current. The notification badge is not a state colour and
  // keeps the normal pass.
  function isTabRowItem(el) {
    var doc = el.ownerDocument || document;
    var footer = doc.getElementById('divFooter');
    if (!footer || !footer.contains(el)) return false;
    for (var p = el; p && p !== footer; p = p.parentNode) {
      if (p.nodeType !== 1 || !p.classList) continue;
      if (p.classList.contains('pastille')) return false;
      if (p.classList.contains('divMenuItem') || p.classList.contains('divMenuItemIcone')) {
        return true;
      }
    }
    return false;
  }

  // A gradient is a light surface when every visible colour stop is light.
  // The vendor writes them in every notation there is - #fff, rgb(255,255,255),
  // rgba(237, 241, 247, 0.5) - so the decision is made on the stops, not on a
  // string match.
  function gradientIsLight(image) {
    var tokens = image.match(/rgba?\([^)]*\)|#[0-9a-fA-F]{3,8}/g);
    if (!tokens || !tokens.length) return false;
    var light = 0, dark = 0;
    for (var i = 0; i < tokens.length; i++) {
      var c = parse(tokens[i]);
      if (!c || c.a < 0.2) continue; // a transparent stop does not lighten anything
      if (lum(c) > 0.5) light++;
      else dark++;
    }
    return light > 0 && dark === 0;
  }

  // The other kind of gradient is the vendor's black scrim: a photograph fading into
  // black under a card title. The fade is what a flat dark card does not want, and black
  // is not a surface, so the scrim is rebuilt with a hard edge instead: transparent until
  // the stop where the vendor's own gradient became solid, then the card's container
  // colour. The photograph stays whole, the title sits on the card body, and there is no
  // visible gradient. Direction and stop position are kept.
  // Returns null when there is nothing to do, so a repaint never rewrites the value it
  // just wrote (which would re-trigger the observer forever).
  function scrimGradient(image, target, el) {
    var tokens = image.match(/rgba?\([^)]*\)|#[0-9a-fA-F]{3,8}/g);
    if (!tokens || !tokens.length) return null;
    for (var i = 0; i < tokens.length; i++) {
      var probe = parse(tokens[i]);
      if (!probe || lum(probe) > 0.2) return null;   // not a black scrim
    }
    var token = /rgba?\([^)]*\)|#[0-9a-fA-F]{3,8}/g;
    var m, end = 0, first = -1;
    while ((m = token.exec(image)) !== null) {
      if (first < 0) first = m.index;
      end = m.index + m[0].length;
    }
    if (first < 0) return null;
    // "linear-gradient(" plus any direction, kept as it is.
    var head = image.slice(0, first);
    var pos = /(\d+(?:\.\d+)?)%/.exec(image.slice(end));
    var cut = pos ? parseFloat(pos[1]) : 70;
    var tint = Math.round(target.r) + ',' + Math.round(target.g) + ',' + Math.round(target.b);
    var clear = 'rgba(' + tint + ',0)';
    var solid = cssColor(target);

    // A photograph that fills its box (the front page's leading article) has its title
    // over the picture, so a hard edge would crop the picture and cut the text. It keeps a
    // scrim, in the palette's colour instead of the vendor's black, which is what keeps
    // white text legible on a bright photo.
    var layout = photoLayout(el);
    if (layout.photo >= 0.9) {
      return head + clear + ' 0%, rgba(' + tint + ',0.45) 55%, rgba(' + tint + ',0.9) 100%)';
    }
    // A card with the photograph above the text the vendor printed over its lower edge
    // (a long title): the body starts just above that text, never on top of it.
    var at = layout.photo > 0.05 ? layout.photo * 100 : cut;
    if (layout.title > 0 && layout.title * 100 - 1 < at) at = layout.title * 100 - 1;
    at = Math.round(Math.max(0, at) * 10) / 10;
    return head + clear + ' 0%, ' + clear + ' ' + at + '%, ' + solid + ' ' + at + '%)';
  }

  // How much of the element the photograph beside it covers (1 for a full-bleed picture,
  // about 0.7 for "image on top, title below"), and where the first line of text starts.
  // The photograph may be wrapped in a div of its own (.imgWrapper), so siblings are
  // searched one level down as well.
  function photoLayout(el) {
    var h = el.offsetHeight;
    var out = { photo: 0, title: 0 };
    if (!h) return out;
    var box = el.getBoundingClientRect();
    var imgs = photoImages(el);
    for (var p = 0; p < imgs.length; p++) {
      var ih = imgs[p].getBoundingClientRect().height;
      if (ih > out.photo * h) out.photo = ih / h;
    }
    var nodes = el.querySelectorAll('*');
    for (var i = 0; i < nodes.length && i < 200; i++) {
      var n = nodes[i];
      if (!n.firstChild || n.firstChild.nodeType !== 3) continue; // only leaf text
      if (!/\S/.test(n.textContent || '')) continue;
      var r = n.getBoundingClientRect();
      if (r.height <= 0) continue;
      var top = (r.top - box.top) / h;
      if (top >= 0 && (out.title === 0 || top < out.title)) out.title = top;
    }
    return out;
  }

  // Every image the element is drawn over: its siblings, plus one level inside them.
  function photoImages(el) {
    var out = [];
    if (!el.parentNode) return out;
    for (var c = el.parentNode.firstElementChild; c; c = c.nextElementSibling) {
      if (c === el) continue;
      if (c.tagName === 'IMG') {
        out.push(c);
      } else if (c.querySelectorAll) {
        var inner = c.querySelectorAll('img');
        for (var i = 0; i < inner.length && i < 6; i++) out.push(inner[i]);
      }
    }
    return out;
  }

  // The vendor bottom-anchors the title block over the photograph's lower edge, so a long
  // title starts above it. Rather than cut the picture, the card grows: the title moves down
  // until it clears the photograph, and the photograph keeps its full height.
  function growForTitle(el) {
    var layout = photoLayout(el);
    if (layout.photo <= 0.05 || layout.photo >= 0.9) return false;
    var card = el.parentNode;
    if (!card || !card.style) return false;
    var grew = false;

    // The vendor fits every picture into a shorter box with object-fit: cover, so a 16:9
    // photograph loses a few pixels top and bottom, and the article shows more of it than
    // the card does. The picture takes its own aspect ratio instead, and the card grows by
    // the difference.
    var imgs = photoImages(el);
    for (var i = 0; i < imgs.length; i++) {
      var img = imgs[i];
      var nw = img.naturalWidth, nh = img.naturalHeight;
      if (!nw || !nh) continue;
      var want = Math.round(img.getBoundingClientRect().width * nh / nw);
      var have = Math.round(img.offsetHeight);
      if (want <= have + 1 || want > img.getBoundingClientRect().width * 2) continue;
      img.style.setProperty('height', want + 'px', 'important');
      img.style.setProperty('max-height', 'none', 'important');
      card.style.setProperty('min-height', Math.round(card.offsetHeight + (want - have)) + 'px', 'important');
      grew = true;
    }

    // The vendor bottom-anchors the title over the picture's lower edge: lift the card until
    // the text clears it.
    var after = photoLayout(el);
    if (after.title > 0 && after.title < after.photo) {
      var h = el.offsetHeight;
      var delta = Math.round((after.photo - after.title) * h) + 8;
      if (delta >= 2 && delta <= h) {
        card.style.setProperty('min-height', Math.round(card.offsetHeight + delta) + 'px', 'important');
        grew = true;
      }
    }
    return grew;
  }

  // The photograph's own rounded bottom corners were hidden by the vendor's gradient; with
  // a flat body they show as a separate tile, so they are squared off.
  function squarePhotoBottom(el) {
    var imgs = photoImages(el);
    for (var i = 0; i < imgs.length; i++) {
      var img = imgs[i];
      var cs = window.getComputedStyle(img);
      if (cs.borderBottomLeftRadius === '0px' && cs.borderBottomRightRadius === '0px') continue;
      img.style.setProperty('border-bottom-left-radius', '0', 'important');
      img.style.setProperty('border-bottom-right-radius', '0', 'important');
    }
  }

  var SKIP_TAGS = {
    HTML: 1, HEAD: 1, SCRIPT: 1, STYLE: 1, LINK: 1, META: 1, TITLE: 1,
    IMG: 1, VIDEO: 1, CANVAS: 1, IFRAME: 1, OBJECT: 1, EMBED: 1,
    SVG: 1, PATH: 1, G: 1, RECT: 1, CIRCLE: 1, ELLIPSE: 1, LINE: 1, POLYGON: 1,
    POLYLINE: 1, USE: 1, TEXT: 1, DEFS: 1, LINEARGRADIENT: 1,
  };

  // --- monochrome artwork --------------------------------------------------
  // Icons and illustrations are painted dark (they were designed for a white
  // page) and would vanish on a dark canvas. Invert only the ones that are
  // actually monochrome: inline SVG whose fills are dark, and images whose own
  // pixels are dark and flat (sampled on a canvas, same-origin only).

  var INVERT = 'invert(1) hue-rotate(180deg) brightness(1.05)';
  // A server-rendered chart is a white sheet of paper with coloured series. A full
  // inversion turns the paper pure black, which is darker than any Material 3 surface;
  // a partial inversion lands it on the card tone and leaves the labels light.
  var CHART = 'invert(0.8) hue-rotate(180deg)';

  // --- placeholder avatars -------------------------------------------------
  // A member without a profile photo gets the vendor's default tile: a bright
  // blue silhouette on a light blue square. Blue is an accent in this theme, so
  // a missing photo must not read as one. The tile carries no photograph, so it
  // is treated as artwork: desaturated and inverted into a dark grey tile with a
  // grey silhouette, the same value steps the theme uses for raised surfaces.
  // The tile keeps its box, so the vendor's float-and-margin row layout does not
  // move and rows with and without a photo stay aligned.
  var AVATAR_PLACEHOLDER = 'grayscale(1) invert(1) brightness(1.7)';

  // Images this script painted as a placeholder, so a node the vendor reuses can be
  // given back to the vendor when it stops being one (the photo overlay copies a row's
  // data-src onto its own image and is never rebuilt).
  var avatarPainted = typeof WeakSet === 'function' ? new WeakSet() : null;

  function isPlaceholderAvatar(img) {
    var fallback;
    try {
      fallback = img.getAttribute('data-default-image');
    } catch (e) {
      return false;
    }
    if (!fallback) return false;
    // The SPA points data-src at the fallback itself when the sender has no
    // photo, and at GetPhotoEtudiant when they do.
    var wanted = img.getAttribute('data-src');
    return !wanted || wanted === fallback;
  }

  function unpaintAvatar(img) {
    if (!avatarPainted || !avatarPainted.has(img)) return 0;
    avatarPainted.delete(img);
    if (img.style.getPropertyValue('filter') === AVATAR_PLACEHOLDER) {
      img.style.removeProperty('filter');
    }
    return 1;
  }

  function alreadyInverted(cs) {
    return /invert\(/.test(cs.filter || 'none');
  }

  function svgIsMonochromeDark(svg, view) {
    var shapes;
    try {
      shapes = svg.querySelectorAll('path,circle,rect,polygon,ellipse,line,polyline,use');
    } catch (e) {
      return false;
    }
    if (!shapes.length) return false;
    var dark = 0, light = 0;
    for (var i = 0; i < shapes.length && i < 200; i++) {
      var cs;
      try {
        cs = view.getComputedStyle(shapes[i]);
      } catch (e) {
        continue;
      }
      var paints = [cs.fill, cs.stroke];
      for (var p = 0; p < 2; p++) {
        var c = parse(paints[p]);
        if (!c || c.a < 0.1) continue;
        if (lum(c) < 0.45) dark++;
        else light++;
      }
    }
    return dark > 0 && dark >= light * 2;
  }

  function imgIsIcon(img) {
    var src = (img.currentSrc || img.src || '').toLowerCase();
    if (!src) return false;
    if (/\.svg(\?|$)/.test(src)) return true;
    return /(icone|icon|glyph|picto|symbole|sprite|fleche|chevron)/.test(src);
  }

  var imgStatsCache = {};
  var imgWatch = typeof WeakSet === 'function' ? new WeakSet() : null;

  function imgStats(img) {
    var src = img.currentSrc || img.src || '';
    if (!src) return null;
    if (src in imgStatsCache) return imgStatsCache[src];
    var out = null;
    try {
      var w = img.naturalWidth, h = img.naturalHeight;
      if (w > 0 && h > 0) {
        var c = document.createElement('canvas');
        c.width = Math.min(w, 48);
        c.height = Math.min(h, 48);
        var ctx = c.getContext('2d');
        ctx.drawImage(img, 0, 0, c.width, c.height);
        var d = ctx.getImageData(0, 0, c.width, c.height).data;
        var lumSum = 0, satSum = 0, n = 0;
        for (var i = 0; i < d.length; i += 4) {
          if (d[i + 3] < 40) continue; // transparent: not painted
          var r = d[i], g = d[i + 1], b = d[i + 2];
          lumSum += 0.2126 * r + 0.7152 * g + 0.0722 * b;
          var max = Math.max(r, g, b), min = Math.min(r, g, b);
          satSum += max ? (max - min) / max : 0;
          n++;
        }
        if (n > 4) out = { lum: lumSum / n / 255, sat: satSum / n };
      }
    } catch (e) {
      // tainted canvas or decode failure: leave the image alone
      out = null;
    }
    // Cache only a real sample: an image that is not decoded yet is retried by a
    // later pass instead of falling back to the name guess for good.
    if (out) imgStatsCache[src] = out;
    return out;
  }

  function isChart(img) {
    var src = (img.currentSrc || img.src || '').toLowerCase();
    return /graphi/.test(src);
  }

  function imgShouldInvert(img) {
    var s = imgStats(img);
    if (s) return s.lum < 0.42 && s.sat < 0.25;
    // Not decoded yet, or the canvas refused the pixels. The name is the only signal left,
    // so it decides now; a load we have not seen yet re-runs the pass for this element.
    if (imgWatch && !imgWatch.has(img)) {
      imgWatch.add(img);
      try {
        img.addEventListener('load', function () { schedule(img); }, false);
      } catch (e) {}
    }
    return imgIsIcon(img);
  }

  // --- one element ---------------------------------------------------------

  // An icon tucked into background-image is a dark bitmap on transparency (the list's
  // "Aller à la page 2" arrow is btnFlecheBas.png). A bitmap cannot be recoloured the way a
  // mask can, so the element is inverted; its own label inverts with it, so the label colour
  // is pre-inverted and lands back on the role colour.
  function iconBitmap(image) {
    var m = /url\(["']?([^"')]+)/i.exec(image);
    if (!m) return false;
    return /(btn|bouton|fleche|arrow|chevron|icone|icon|suivant|precedent|next|prev|plus|moins|close|fermer)/i.test(m[1]);
  }

  function preInvertLabel(el, cs) {
    var original = parse(cs.color);
    if (!original) return;
    var target = parse(lightText(original));
    if (!target) return;
    el.style.setProperty('color',
      'rgb(' + (255 - Math.round(target.r)) + ',' + (255 - Math.round(target.g)) + ','
        + (255 - Math.round(target.b)) + ')', 'important');
    try {
      el.setAttribute('data-ovx-inverted-label', '1');
    } catch (e) {}
  }

  function isPreInverted(el) {
    try {
      return el.getAttribute('data-ovx-inverted-label') === '1';
    } catch (e) {
      return false;
    }
  }

  function paintElement(el, view) {
    var tag = el.tagName ? el.tagName.toUpperCase() : '';
    if (SKIP_TAGS[tag]) return 0;
    if (isTabRowItem(el)) return 0;

    var cs;
    try {
      cs = view.getComputedStyle(el);
    } catch (e) {
      return 0;
    }
    if (!cs || cs.display === 'none') return 0;

    // Mask layers are painted through background-color, and a saturated tint is the
    // vendor marking importance: the selected tab, the module icon, a category
    // glyph. Material 3 gives each of those a chrome role — primary for the
    // navigation bar's selected item, on-surface for an app bar action, and
    // on-surface-variant for an icon inside content.
    if (cs.webkitMaskImage && cs.webkitMaskImage !== 'none') {
      var tint = parse(cs.backgroundColor);
      if (tint && tint.a > 0.05 && toHsl(tint).s > 0.35) {
        var role = chromeRole(el);
        if (!sameColor(tint, role.color)) {
          el.style.setProperty('background-color', role.css, 'important');
          return 1;
        }
      }
      return 0;
    }

    var changed = 0;
    var bg = parse(cs.backgroundColor);
    var bgImage = cs.backgroundImage || 'none';
    var shadow = cs.boxShadow;
    // Material 3 depicts elevation with a tone step, not a shadow. An element the vendor
    // raised with a drop shadow is a filled card: it loses the shadow and its body takes
    // the highest container tone, so it reads as its own surface on a page whose
    // container tone is the one below it. Remembered on the element, because the shadow
    // is gone from the second pass on and the scrim must not fall back to the page tone.
    var card = false;
    try {
      card = el.getAttribute('data-ovx-card') === '1';
    } catch (e) {}
    if (!card && shadow && shadow !== 'none' && shadowIsLight(shadow)) {
      card = true;
      try {
        el.setAttribute('data-ovx-card', '1');
      } catch (e) {}
      el.style.setProperty('box-shadow', 'none', 'important');
      changed = 1;
    }
    // A card whose body is a photograph scrim gets its tone from the scrim's opaque end;
    // painting it here would cover the photograph, which sits in a sibling below.
    if (card && !/gradient/i.test(bgImage)) {
      el.style.setProperty('background-color', cssColor(R.surfaceHighest), 'important');
      changed = 1;
    }

    if (bg && bg.a > 0.05 && isThemedSurface(bg)) {
      el.style.setProperty('background-color', darkSurface(bg), 'important');
      changed = 1;
    }

    // A light gradient is a light surface, so it is removed. A black scrim is the
    // vendor's photograph fade, so it is repainted in the container colour of the card
    // it fades into (the filled-card tone when the vendor raised it with a shadow).
    if (bgImage !== 'none' && /gradient/i.test(bgImage)) {
      if (gradientIsLight(bgImage)) {
        el.style.setProperty('background-image', 'none', 'important');
        el.style.setProperty('background-color', PANEL, 'important');
        changed = 1;
      } else {
        growForTitle(el);
        var scrim = scrimGradient(bgImage, scrimTarget(card, bg), el);
        if (scrim) {
          el.style.setProperty('background-image', scrim, 'important');
          squarePhotoBottom(el);
          changed = 1;
        }
      }
    }

    // An icon bitmap with a label in the same element (the list's pagination arrow): invert
    // the element and pre-invert the label so it comes back to its role colour.
    if (bgImage !== 'none' && !/gradient/i.test(bgImage) && iconBitmap(bgImage)
        && !alreadyInverted(cs)) {
      el.style.setProperty('filter', INVERT, 'important');
      preInvertLabel(el, cs);
      changed = 1;
    }

    var fg = parse(cs.color);
    if (fg && fg.a > 0.05 && !isPreInverted(el)) {
      // Dark text, muted text, and any strongly coloured text: the vendor's accent
      // headings, links and category labels carry meaning as a role, not as a hue.
      var fh = toHsl(fg);
      if (lum(fg) < 0.42 || fh.s > 0.45) {
        el.style.setProperty('color', tag === 'A' ? LINK : lightText(fg), 'important');
      }
    }

    var sides = ['Top', 'Right', 'Bottom', 'Left'];
    for (var s = 0; s < 4; s++) {
      var w = cs['border' + sides[s] + 'Width'];
      if (!w || w === '0px') continue;
      var bc = parse(cs['border' + sides[s] + 'Color']);
      if (!bc || bc.a < 0.05) continue;
      // Already one of ours: a saturated accent border (the tab bar's selection bar,
      // #01CBFF) sits just under the light threshold, so testing luminance alone left
      // it cyan. An accent border is a selected state, so it takes primary; a light
      // neutral one is an outline.
      if (sameColor(bc, R.primary) || sameColor(bc, R.secondaryContainer)
          || sameColor(bc, R.outlineVariant)) continue;
      if (toHsl(bc).s > 0.35) {
        el.style.setProperty('border-' + sides[s].toLowerCase() + '-color',
          chromeRole(el).indicator, 'important');
      } else if (lum(bc) > 0.5) {
        el.style.setProperty('border-' + sides[s].toLowerCase() + '-color', BORDER, 'important');
      }
    }

    return changed;
  }

  function paintArtwork(el, view) {
    var tag = el.tagName ? el.tagName.toUpperCase() : '';
    if (tag !== 'SVG' && tag !== 'IMG') return 0;
    var cs;
    try {
      cs = view.getComputedStyle(el);
    } catch (e) {
      return 0;
    }
    if (!cs) return 0;

    if (tag === 'IMG') {
      if (isPlaceholderAvatar(el)) {
        if (avatarPainted) avatarPainted.add(el);
        if (/grayscale\(/.test(cs.filter || 'none')) return 0;
        el.style.setProperty('filter', AVATAR_PLACEHOLDER, 'important');
        return 1;
      }
      if (unpaintAvatar(el)) return 1;
    }

    if (alreadyInverted(cs)) return 0;
    if (tag === 'IMG' && isChart(el)) {
      el.style.setProperty('filter', CHART, 'important');
      return 1;
    }
    if (tag === 'SVG' ? svgIsMonochromeDark(el, view) : imgShouldInvert(el)) {
      el.style.setProperty('filter', INVERT, 'important');
      return 1;
    }
    return 0;
  }

  // A document inside <iframe>/<frame>: reachable only when same-site (these
  // pages set document.domain=omnivox.ca, so the -lea host's cvir tables are).
  // Painting the iframe element alone does nothing - its children live in
  // another document - so the frame document is painted and watched on its own.
  // A frame can navigate after we first see it: about:blank already has a body, so a
  // loaded-looking document is not proof. One load listener per frame element, once,
  // repaints whatever document the frame holds at that moment.
  var watchedFrames = typeof WeakSet === 'function' ? new WeakSet() : null;

  function watchFrame(el) {
    if (watchedFrames) {
      if (watchedFrames.has(el)) return;
      watchedFrames.add(el);
    }
    try {
      el.addEventListener('load', function () { schedule(el); }, false);
    } catch (e) {}
  }

  function paintFrameEl(el) {
    var d = null;
    try {
      d = el.contentDocument;
    } catch (e) {
      return 0; // cross-origin: not ours to repaint
    }
    watchFrame(el);
    if (!d || !d.documentElement) {
      return 0;
    }
    // A frame the SPA creates after onPageFinished never gets the stylesheet the Java side
    // adds per document, and a legacy page inside it paints its own html/body with no
    // background, so the frame's default white shows through. The document is same-origin,
    // so the parent's stylesheet is copied into it; the palette custom properties travel
    // with it.
    ensureFrameStyle(d);
    paintDocument(d);
    // A frame is a block inside a themed card, so its own canvas would read as a band of a
    // different tone (the notes page: a dark strip under the chart). The frame's background
    // and the iframe element's own white are made transparent, and the card behind shows
    // through.
    try {
      d.documentElement.style.setProperty('--ovx-bg', 'transparent');
      el.style.setProperty('background-color', 'transparent', 'important');
    } catch (e) {}
    watchDoc(d);
    return 1;
  }

  function ensureFrameStyle(d) {
    try {
      if (d.getElementById('omnivox-dark-style')) return;
      var source = document.getElementById('omnivox-dark-style');
      if (!source) return;
      var style = d.createElement('style');
      style.id = 'omnivox-dark-style';
      style.textContent = source.textContent;
      (d.head || d.documentElement).appendChild(style);
    } catch (e) {}
  }

  function paintSubtree(root) {
    if (!root) return 0;
    var doc = root.ownerDocument || root;
    var view = (doc.defaultView || window);
    var nodes;
    try {
      nodes = root.querySelectorAll ? root.querySelectorAll('*') : [];
    } catch (e) {
      return 0;
    }
    var n = 0;
    if (root.nodeType === 1) n += paintElement(root, view) + paintArtwork(root, view);
    var limit = Math.min(nodes.length, 8000);
    for (var i = 0; i < limit; i++) {
      n += paintElement(nodes[i], view) + paintArtwork(nodes[i], view);
    }
    // frames inside the painted range: the SPA creates them on route changes
    var tag = root.tagName ? root.tagName.toUpperCase() : '';
    if (tag === 'IFRAME' || tag === 'FRAME') n += paintFrameEl(root);
    var inner;
    try {
      inner = root.querySelectorAll ? root.querySelectorAll('iframe,frame') : [];
    } catch (e) {
      inner = [];
    }
    for (var f = 0; f < inner.length && f < 8; f++) n += paintFrameEl(inner[f]);
    return n;
  }

  function stripAttributes(doc) {
    var els;
    try {
      els = doc.querySelectorAll('[bgcolor],[text],[link],[vlink],[alink]');
    } catch (e) {
      return;
    }
    for (var i = 0; i < els.length; i++) {
      els[i].removeAttribute('bgcolor');
      els[i].removeAttribute('text');
      els[i].removeAttribute('link');
      els[i].removeAttribute('vlink');
      els[i].removeAttribute('alink');
    }
  }

  // Paint a window and every same-origin frame under it, once per document.
  var watchedDocs = typeof WeakSet === 'function' ? new WeakSet() : null;

  function paintDocTree(win, depth) {
    if (!win || depth > 4) return 0;
    var d;
    try {
      d = win.document;
    } catch (e) {
      return 0;
    }
    if (!d || !d.documentElement) return 0;
    var n = paintDocument(d);
    watchDoc(d);
    var frames = 0;
    try {
      frames = win.frames.length;
    } catch (e) {
      frames = 0;
    }
    for (var i = 0; i < frames; i++) {
      try {
        n += paintDocTree(win.frames[i], depth + 1);
      } catch (e) {
        /* cross-origin frame: skip */
      }
    }
    return n;
  }

  function paintDocument(doc) {
    if (!doc || !doc.documentElement) return 0;
    applyPaletteVars(doc);
    stripAttributes(doc);
    return paintSubtree(doc.documentElement);
  }

  // Every document gets its own observer: a change inside an iframe never
  // reaches the parent's observer.
  function watchDoc(doc) {
    if (!doc || !doc.documentElement) return;
    if (watchedDocs) {
      if (watchedDocs.has(doc)) return;
      watchedDocs.add(doc);
    }
    try {
      var mo = new MutationObserver(queueRecords);
      mo.observe(doc.documentElement, {
        childList: true,
        subtree: true,
        attributes: true,
        attributeFilter: ['style', 'class', 'bgcolor', 'text', 'src', 'data-src'],
      });
    } catch (e) {
      /* older WebView: the settled pass still covers the first render */
    }
  }

  function queueRecords(records) {
    for (var i = 0; i < records.length; i++) {
      var r = records[i];
      if (r.type === 'attributes') {
        schedule(r.target);
      } else {
        for (var j = 0; j < r.addedNodes.length; j++) {
          if (r.addedNodes[j].nodeType === 1) schedule(r.addedNodes[j]);
        }
      }
    }
  }

  // --- scheduling ----------------------------------------------------------
  // The SPA re-renders in place, so a mutation costs one subtree pass on the
  // next animation frame: the new view is painted dark before it is shown.

  var queued = [];
  var raf = 0;

  function isCovered(el) {
    for (var i = 0; i < queued.length; i++) {
      if (queued[i] === el || (queued[i].contains && queued[i].contains(el))) return true;
    }
    return false;
  }

  function flush() {
    raf = 0;
    var roots = queued;
    queued = [];
    for (var i = 0; i < roots.length; i++) {
      var doc = roots[i].ownerDocument || document;
      if (roots[i].isConnected === false && doc.documentElement !== roots[i]) continue;
      paintSubtree(roots[i]);
    }
  }

  function schedule(root) {
    if (!root || root.nodeType !== 1) return;
    if (!isCovered(root)) queued.push(root);
    if (queued.length > 64) {          // pathological DOM churn: one full pass instead
      queued = [document.documentElement];
    }
    if (!raf) {
      raf = (window.requestAnimationFrame || function (f) { return setTimeout(f, 16); })(flush);
    }
  }

  // --- run -----------------------------------------------------------------

  // Registered before any painting below, so a throw cannot leave the document hidden.
  // Watchdog: reveal even if the pass never finishes.
  setTimeout(reveal, 1200);

  var t0 = (window.performance && performance.now) ? performance.now() : 0;
  paintDocTree(window, 0);
  reveal();
  try {
    if (window.console && console.log && t0) {
      console.log('OMNIVOX-DARK first paint ' + Math.round(performance.now() - t0) + 'ms');
    }
  } catch (e) {}

  // One settled pass for content that arrives after onPageFinished (fonts,
  // images, a second render of the SPA shell, an iframe that loaded late).
  setTimeout(function () {
    paintDocTree(window, 0);
  }, 1200);

  watchDoc(document);

  window.addEventListener('hashchange', function () {
    schedule(document.documentElement);
  }, false);
  window.addEventListener('load', function () {
    schedule(document.documentElement);
  }, false);

  // Read by the Java side to tell a pass that ran from one that threw before finishing.
  window.__omnivoxReady = true;
})();
