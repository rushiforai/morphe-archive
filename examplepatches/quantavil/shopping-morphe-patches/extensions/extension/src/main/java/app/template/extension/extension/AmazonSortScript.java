package app.template.extension.extension;

/**
 * Page script injected into Amazon's WebView.
 *
 * <p>Safe to evaluate any number of times per page: the first evaluation
 * installs the UI and a MutationObserver, later ones only trigger a refresh.
 * It stays idle on pages without search result cards.
 *
 * <ul>
 *   <li>One small round button (drag it anywhere; it remembers where) opens a menu with
 *       these. "Sort" cycles off / "Most rated" / "Top rated". Most rated orders every
 *       loaded organic result by number of ratings (ties: higher average), Top
 *       rated by average rating (ties: more ratings), across all infinite-scroll
 *       chunks, and keeps doing so as new results stream in. Sponsored cards keep
 *       their slots; products with no number to sort by go last.</li>
 *   <li>"4&#9733;+" hides products rated below 4. Unrated ones are unknown, not
 *       "below 4", so they stay.</li>
 *   <li>"Hide ads" hides sponsored results, including ones loaded later.</li>
 *   <li>"Ranked (N)" opens a list of every product seen so far, across pages, in
 *       either order; "Load 5 more pages" fetches the following result pages with
 *       the page's own session (same origin) and adds them, so the ranking is not
 *       limited to what has been scrolled. Each row opens the product, and its chart button
 *       opens the product's price history in Price History.</li>
 *   <li>The toggles are remembered, so the next search is sorted / cleaned as
 *       soon as it renders.</li>
 * </ul>
 *
 * <p>Note: this is a Java text block, so every JS backslash is doubled.
 */
final class AmazonSortScript {

    private AmazonSortScript() {}

    // Two text blocks: one string constant may not exceed 65535 bytes.
    private static final String JS_A = """
(function () {
  'use strict';
  if (window.__morpheSort) { window.__morpheSort.refresh(); return; }

  var MODE_KEY = 'morphe.sortMode', LEGACY_SORT_KEY = 'morphe.sortByRatings';
  var FOUR_KEY = 'morphe.minFour', ADS_KEY = 'morphe.hideAds';
  var FAB_ID = 'morphe-fab', MENU_ID = 'morphe-menu', TOAST = 'morphe-toast', POS_KEY = 'morphe.fabPos';
  var PANEL = 'morphe-ranked-panel';
  var ORDER = 'data-morphe-order', HIDDEN = 'data-morphe-ad', LOW = 'data-morphe-low';
  var COUNT_RE = /([0-9][0-9,]*(?:[.][0-9]+)?) ?([kKmM])?/;
  var LABELLED_RE = /([0-9][0-9,.]* ?[kKmM]?) ?(?:global )?(?:ratings?|reviews?)/i;
  var BARE_RE = /^[(]? ?([0-9][0-9,.]* ?[kKmM]?) ?[)]?$/;
  // Mobile cards render "4.3 4.3 out of 5 stars. 4,962₹1,499" - the count
  // follows the stars, optionally in brackets and after a repeated score.
  var AFTER_STARS_RE = /out of 5 stars[.]? ?(?:[0-5][.][0-9] ?)?[(]? ?([0-9][0-9,]*(?:[.][0-9]+)? ?[kKmM]?)/i;
  var STARS_RE = /([0-5](?:[.][0-9]+)?) out of 5/i;
  var MIN_RATING = 4, PRIOR_COUNT = 50, PRIOR_RATING = 4.0;

  var seq = 0, loadSeq = 0, timer = null, observer = null;
  var cache = new WeakMap();
  var store = new Map();  // asin -> product, across every page seen or fetched

  function pref(key) { try { return localStorage.getItem(key) === '1'; } catch (e) { return false; } }
  function setPref(key, on) { try { localStorage.setItem(key, on ? '1' : '0'); } catch (e) {} }
  function loadMode() {
    try {
      var m = localStorage.getItem(MODE_KEY);
      if (m === 'off' || m === 'count' || m === 'rating' || m === 'best') return m;
      return localStorage.getItem(LEGACY_SORT_KEY) === '1' ? 'count' : 'off';
    } catch (e) { return 'off'; }
  }
  function saveMode(m) { try { localStorage.setItem(MODE_KEY, m); } catch (e) {} }
  // Remembered search filters: Amazon pushStates the applied rh= on every
  // filter tap and drops it on Clear, so href changes are the capture point.
  // A fresh search document first asks the bridge for the remembered URL and
  // replaces itself with it; later href changes are reported so Java can
  // remember or forget accordingly.
  var amazonFilter = { href: null, labelsSig: '', initialDone: false, autoApplied: false, ticks: 0, labelsDone: false };

  function amazonRhFacets() {
    var facets = [], rh = '';
    try { rh = new URL(location.href).searchParams.get('rh') || ''; } catch (e) { return facets; }
    rh.split(',').forEach(function (t) {
      var c = t.indexOf(':');
      if (c <= 0 || t.indexOf('i:') === 0 || t.indexOf('k:') === 0) return;
      var f = t.slice(0, c);
      if (facets.indexOf(f) < 0) facets.push(f);
    });
    return facets;
  }

  function amazonRealTokens(rh) {
    return String(rh || '').split(',').filter(function (t) {
      return t.indexOf(':') > 0 && t.indexOf('i:') !== 0 && t.indexOf('k:') !== 0;
    });
  }

  // Display names for facet values from the page's own filter links
  // (ribbons/dropdowns carry one rh token each with the value as its text).
  function collectAmazonLabels() {
    var labels = {};
    try {
      var currentRh = '';
      try { currentRh = new URL(location.href).searchParams.get('rh') || ''; } catch (e) {}
      var current = amazonRealTokens(currentRh);
      var anchors = document.querySelectorAll('a[href*="rh="]');
      for (var i = 0; i < anchors.length; i++) {
        var a = anchors[i], href = a.getAttribute('href') || '', m = /[?&]rh=([^&]*)/.exec(href);
        if (!m) continue;
        // Sort/quick ribbons preserve the applied rh instead of carrying their
        // own token; learning from them would name a value after the ribbon.
        // Our own injected sort links (and Amazon's sort menu) do the same.
        if (/[?&]s=/.test(href)) continue;
        if (a.id && a.id.indexOf('sort/') === 0) continue;
        if (a.getAttribute('data-morphe-sort-bound')) continue;
        var rh = m[1];
        try { rh = decodeURIComponent(rh); } catch (e) {}
        try { rh = decodeURIComponent(rh); } catch (e) {}
        var tokens = amazonRealTokens(rh);
        if (tokens.length !== 1 || current.indexOf(tokens[0]) >= 0) continue;
        var label = String(a.textContent || a.getAttribute('aria-label') || '')
          .replace(/[\\s ]+/g, ' ').trim();
        if (!label || label.length > 40 || label === '& Up') continue;
        if (!labels[tokens[0]]) labels[tokens[0]] = label;
      }
    } catch (e) {}
    return labels;
  }

  function reportAmazonFilters(initial) {
    try {
      if (!window.MorpheTools || !window.MorpheTools.amazonPageState) return false;
      var sig = JSON.stringify(collectAmazonLabels());
      if (!initial && location.href === amazonFilter.href && sig === amazonFilter.labelsSig) return true;
      amazonFilter.href = location.href;
      amazonFilter.labelsSig = sig;
      window.MorpheTools.amazonPageState(location.href, sig, !!initial);
      return true;
    } catch (e) { return false; }
  }

  function tryAutoApplyAmazonFilters() {
    try {
      if (amazonFilter.autoApplied) return;
      amazonFilter.autoApplied = true;
      if (!window.MorpheTools || !window.MorpheTools.amazonSavedUrl) return;
      if (amazonRhFacets().length > 0) return;
      var target = window.MorpheTools.amazonSavedUrl(location.href);
      if (target && target !== location.href) location.replace(target);
    } catch (e) {}
  }

  setInterval(function () {
    amazonFilter.ticks++;
    // The filter links render after the first report; learn their names once
    // the page has settled (labels only, no page-state change).
    if (!amazonFilter.labelsDone && amazonFilter.ticks >= 5) {
      try {
        if (window.MorpheTools && window.MorpheTools.amazonLabels) {
          window.MorpheTools.amazonLabels(JSON.stringify(collectAmazonLabels()));
          amazonFilter.labelsDone = true;
        }
      } catch (e) {}
    }
    if (!amazonFilter.initialDone) {
      if (reportAmazonFilters(true)) amazonFilter.initialDone = true;
      return;
    }
    if (location.href === amazonFilter.href) return;
    if (reportAmazonFilters(false)) schedule();
  }, 600);

  // Returning from a product page restores this document from the back/forward
  // cache with the same href we last reported, while the product document
  // cleared the native state — report again so Java re-captures this page.
  window.addEventListener('pageshow', function () {
    if (reportAmazonFilters(true)) amazonFilter.initialDone = true;
    schedule();
  });

  var state = { mode: loadMode(), four: pref(FOUR_KEY), ads: pref(ADS_KEY) };
  var panel = { mode: state.mode === 'rating' ? 'rating' : 'count', four: state.four, top: true, loadingMore: false, lastPage: 0 };
  var lastQuery = null;

  function text(el) {
    return String((el && el.textContent) || '').replace(/[\\s ]+/g, ' ').trim();
  }

  function parseCount(s) {
    var m = String(s || '').match(COUNT_RE);
    if (!m) return -1;
    var n = parseFloat(m[1].replace(/,/g, ''));
    if (!isFinite(n) || n <= 0) return -1;
    if (m[2]) n *= /k/i.test(m[2]) ? 1e3 : 1e6;
    return Math.round(n);
  }

  function readCount(card) {
    var i, m;
    var labelled = card.querySelectorAll('[aria-label]');
    for (i = 0; i < labelled.length; i++) {
      m = (labelled[i].getAttribute('aria-label') || '').match(LABELLED_RE);
      if (m) return parseCount(m[1]);
    }
    var holders = card.querySelectorAll('a[href*="customerReviews"], .s-underline-text');
    for (i = 0; i < holders.length; i++) {
      m = text(holders[i]).match(BARE_RE);
      if (m) return parseCount(m[1]);
    }
    var t = text(card);
    m = t.match(LABELLED_RE) || t.match(AFTER_STARS_RE);
    return m ? parseCount(m[1]) : -1;
  }

  // Average rating from "4.3 out of 5 stars"; -1 when the card shows none.
  function readRating(card) {
    var labelled = card.querySelectorAll('[aria-label]');
    for (var i = 0; i < labelled.length; i++) {
      var m = (labelled[i].getAttribute('aria-label') || '').match(STARS_RE);
      if (m) { var v = parseFloat(m[1]); if (v > 0 && v <= 5) return v; }
    }
    var t = text(card).match(STARS_RE);
    if (t) { var w = parseFloat(t[1]); if (w > 0 && w <= 5) return w; }
    return -1;
  }

  function isSponsored(card) {
    var h = String(card.className || '') + ' ' + (card.getAttribute('data-component-type') || '')
      + ' ' + (card.getAttribute('cel_widget_id') || '') + ' ' + (card.getAttribute('data-cel-widget') || '');
    if (/AdHolder|sponsored|sbv-ad|s-widget-sponsored/i.test(h)) return true;
    if (card.querySelector('.puis-sponsored-label-text, .s-sponsored-label-text, '
        + '.puis-sponsored-label-info-icon, [data-ad-feedback], [aria-label="Sponsored"]')) return true;
    return /^Sponsored/.test(text(card).slice(0, 40));
  }

  // Cards whose rating block has not rendered yet are re-read on later
  // passes (up to 5 times) instead of being stuck at "no ratings".
  function info(card) {
    var c = cache.get(card);
    if (!c) { c = { ad: isSponsored(card), n: -1, r: -1, tries: 0 }; cache.set(card, c); }
    if ((!c.ad || c.n < 0 || c.r < 0) && c.tries < 5) {
      c.tries++;
      if (!c.ad) c.ad = isSponsored(card);
      if (c.n < 0) c.n = readCount(card);
      if (c.r < 0) c.r = readRating(card);
    }
    return c;
  }

  function cardList(root) {
    var list = root.querySelectorAll('[data-component-type="s-search-result"]');
    if (!list.length) {
      list = root.querySelectorAll('.s-main-slot > [data-asin]:not([data-asin=""]), '
        + '.s-search-results > [data-asin]:not([data-asin=""])');
    }
    return list;
  }

  function findCards() {
    var list = cardList(document);
    var out = [];
    for (var i = 0; i < list.length; i++) {
      var el = list[i];
      if (!el.parentNode || !el.parentElement) continue;
      // Skip cards nested in another result or inside a carousel widget:
      // only the main list is sorted, so nothing swaps into a carousel slot.
      if (el.parentElement.closest('[data-component-type="s-search-result"], .s-widget')) continue;
      if (!el.hasAttribute(ORDER)) el.setAttribute(ORDER, String(seq++));
      out.push(el);
    }
    return out;
  }

  // Amazon lazy-loads: the live src can be a grey placeholder while the real picture sits in
  // data-src or srcset. Score candidates so product photos beat small compare/action icons.
  function thumbnail(card) {
    var imgs = card.querySelectorAll('img'), best = '', bestScore = -1;
    for (var i = 0; i < imgs.length; i++) {
      var im = imgs[i];
      if (im.closest && im.closest('button, [role="button"], [class*="compare" i], [data-action*="compare" i], [aria-label*="compare" i]')) continue;
      if (/compare|similar/i.test(im.getAttribute('alt') || '')) continue;
      var w = im.naturalWidth || im.width || (im.getBoundingClientRect ? im.getBoundingClientRect().width : 0);
      if (w > 0 && w < 60) continue;
      var inBox = !!(im.closest && im.closest('.s-product-image-container, .s-image-container, [data-component-type="s-product-image"], [data-cy="image-container"]'));
      var isSImg = im.classList && im.classList.contains('s-image');
      var srcs = [im.getAttribute('data-src'), im.getAttribute('data-a-hires'),
        im.currentSrc, im.getAttribute('src')];
      var set = im.getAttribute('srcset');
      if (set) srcs.push(set.split(',')[0].trim().split(' ')[0]);
      for (var j = 0; j < srcs.length; j++) {
        var u = srcs[j] || '';
        if (!u || u.indexOf('data:') === 0) continue;
        try { u = new URL(u, location.href).href; } catch (e) { continue; }
        if (u.indexOf('http') !== 0 || /pixel|transparent|grey|gif$/i.test(u)) continue;
        var score = (u.indexOf('/images/I/') >= 0 ? 100 : 10)
          + (isSImg ? 50 : 0) + (inBox ? 40 : 0)
          + (/\\.(jpe?g|webp)(\\?|$)/i.test(u) ? 30 : (/\\.(png|svg)(\\?|$)/i.test(u) ? -80 : 0))
          + (w >= 80 ? 60 : 0);
        if (score > bestScore) { bestScore = score; best = u; }
      }
    }
    return best;
  }

  function readPrice(card) {
    var els = card.querySelectorAll('.a-price:not([data-a-strike="true"]):not(.a-text-price) .a-offscreen');
    for (var i = 0; i < els.length; i++) {
      var raw = text(els[i]).split(/[-–]/)[0];
      var n = parseFloat(raw.replace(/[^0-9.]/g, ''));
      if (isFinite(n) && n > 0) return n;
    }
    return -1;
  }

  // Everything the page says about a card, for the ranked list.
  function describe(card) {
    var asin = card.getAttribute('data-asin') || '';
    if (!asin) return null;
    var heads = card.querySelectorAll('h2'), parts = [];
    for (var i = 0; i < heads.length; i++) { var t = text(heads[i]); if (t) parts.push(t); }
    var price = readPrice(card);
    var c = info(card);
    // The thumbnail: the live image's current source, or the markup's own for fetched pages.
    var img = thumbnail(card);
    return { id: asin, title: parts.join(' ') || 'Product', price: price,
      r: c.r, n: c.n, url: '/dp/' + asin, img: img };
  }

  function remember(card) {
    if (info(card).ad) return;
    var p = describe(card);
    if (!p) return;
    var old = store.get(p.id);
    if (!old) { store.set(p.id, p); return; }
    var merged = {
      id: p.id,
      title: p.title !== 'Product' ? p.title : old.title,
      price: p.price > 0 ? p.price : old.price,
      r: p.r > 0 ? p.r : old.r,
      n: p.n > 0 ? p.n : old.n,
      url: p.url || old.url,
      img: p.img || old.img
    };
    store.set(p.id, merged);
  }

  function bayes(r, n) {
    return (r > 0 && n > 0) ? (n * r + PRIOR_COUNT * PRIOR_RATING) / (n + PRIOR_COUNT) : -1;
  }

  // Higher first; unknown (-1) last. Best uses Bayesian score; rating/count modes break ties on the other metric.
  function cmp(mode, a, b) {
    if (mode === 'best') return (bayes(b.r, b.n) - bayes(a.r, a.n)) || (b.n - a.n);
    var a1 = mode === 'rating' ? a.r : a.n, b1 = mode === 'rating' ? b.r : b.n;
    var a2 = mode === 'rating' ? a.n : a.r, b2 = mode === 'rating' ? b.n : b.r;
    return (b1 - a1) || (b2 - a2);
  }

  function isLow(r) { return r > 0 && r < MIN_RATING; }

  // Hides organic cards rated below 4 (unrated ones are unknown, not "below 4", and stay).
  function applyMinRating(cards, on) {
    var hidden = 0;
    cards.forEach(function (c) {
      var low = on && !info(c).ad && isLow(info(c).r);
      if (low) {
        if (!c.hasAttribute(LOW)) { c.setAttribute(LOW, '1'); c.style.setProperty('display', 'none', 'important'); }
        hidden++;
      } else if (c.hasAttribute(LOW)) {
        c.removeAttribute(LOW);
        if (!c.hasAttribute(HIDDEN)) c.style.removeProperty('display');
      }
    });
    return hidden;
  }

  // Sorts the organic cards globally. Each card is dropped into one of the
  // slots the organic cards occupied before, so ads, headers and chunk
  // containers stay exactly where the page put them.
  function arrange(cards, mode) {
    var organic = cards.filter(function (c) { return !info(c).ad && !c.hasAttribute(LOW); });
    if (organic.length < 2) return organic.length;
    var items = organic.map(function (c) {
      var i = info(c);
      return { el: c, n: i.n, r: i.r, o: +c.getAttribute(ORDER) };
    });
    items.sort(function (a, b) { return (mode === 'off' ? 0 : cmp(mode, a, b)) || (a.o - b.o); });
    var same = true;
    for (var i = 0; i < items.length && same; i++) same = items[i].el === organic[i];
    if (same) return organic.length;
    var marks = organic.map(function (c) {
      var m = document.createComment('morphe');
      c.parentNode.insertBefore(m, c);
      return m;
    });
    items.forEach(function (it, idx) { marks[idx].parentNode.insertBefore(it.el, marks[idx]); });
    marks.forEach(function (m) { m.parentNode.removeChild(m); });
    return organic.length;
  }

  // Sponsored carousels: a .s-widget whose header carries the sponsored label.
  function adWidgets() {
    var out = [], labels = document.querySelectorAll('.s-widget-sponsored-label-text');
    for (var i = 0; i < labels.length; i++) {
      var w = labels[i].closest('.s-widget');
      if (w && out.indexOf(w) < 0) out.push(w);
    }
    // Sponsored-brand / sponsored-video banners sit outside the results list
    // (data-cel-widget="sb-..." / "sbv-..."); hide the outermost one.
    var sb = document.querySelectorAll('[data-cel-widget^="sb-"], [data-cel-widget^="sbv-"]');
    for (var j = 0; j < sb.length; j++) {
      var outer = sb[j].parentElement && sb[j].parentElement.closest('[data-cel-widget^="sb-"], [data-cel-widget^="sbv-"]');
      if (!outer && out.indexOf(sb[j]) < 0) out.push(sb[j]);
    }
    return out;
  }

  function setAdsHidden(cards, hide) {
    var n = 0;
    var shown = document.querySelectorAll('[' + HIDDEN + '="w"]');
    for (var s = 0; s < shown.length; s++) {
      if (!hide) { shown[s].removeAttribute(HIDDEN); shown[s].style.removeProperty('display'); }
    }
    if (hide) {
      adWidgets().forEach(function (w) {
        if (w.getAttribute(HIDDEN) !== 'w') { w.setAttribute(HIDDEN, 'w'); w.style.setProperty('display', 'none', 'important'); }
        n++;
      });
    }
    cards.forEach(function (c) {
      if (hide && info(c).ad) {
        if (!c.hasAttribute(HIDDEN)) { c.setAttribute(HIDDEN, '1'); c.style.setProperty('display', 'none', 'important'); }
        n++;
      } else if (!hide && c.hasAttribute(HIDDEN)) {
        c.removeAttribute(HIDDEN);
        if (!c.hasAttribute(LOW)) c.style.removeProperty('display');
      }
    });
    return n;
  }

  /* ------------------------------------------------------------------ look */

  var FONT = 'system-ui,-apple-system,Roboto,"Segoe UI",sans-serif';
  var FAB_SIZE = 48, EDGE = 8, MENU_MS = 7000;
  var ui = { fab: null, menu: null, rows: null, timer: null, dragging: false, product: null };

  function el(tag, css, txt) {
    var e = document.createElement(tag);
    if (css) e.style.cssText = css;
    if (txt != null) e.textContent = txt;
    return e;
  }
  function tap(node, fn) {
    node.addEventListener('click', function (e) { e.preventDefault(); e.stopPropagation(); fn(e); });
  }

  // Stroked (and optionally filled) vector icons on a 24x24 viewBox, matching native Drawables.
  function svgIcon(pathData, color, size, filled) {
    var NS = 'http://www.w3.org/2000/svg';
    var svg = document.createElementNS(NS, 'svg');
    svg.setAttribute('viewBox', '0 0 24 24');
    svg.setAttribute('width', size);
    svg.setAttribute('height', size);
    var line = document.createElementNS(NS, 'path');
    line.setAttribute('d', pathData);
    line.setAttribute('fill', filled ? color : 'none');
    line.setAttribute('stroke', color);
    line.setAttribute('stroke-width', '2');
    line.setAttribute('stroke-linecap', 'round');
    line.setAttribute('stroke-linejoin', 'round');
    svg.appendChild(line);
    return svg;
  }
  function trendSvg(color, size) { return svgIcon('__TREND_SVG__', color, size, false); }
  function trashSvg(color, size) { return svgIcon('__TRASH_SVG__', color, size, false); }
  function sendSvg(color, size) { return svgIcon('__SEND_SVG__', color, size, false); }
  function bookmarkSvg(color, size, filled) { return svgIcon('__BOOKMARK_SVG__', color, size, !!filled); }
  function copySvg(color, size) { return svgIcon('__COPY_SVG__', color, size, false); }
  function gridSvg(color, size) { return svgIcon('__GRID_SVG__', color, size, false); }
  function listSvg(color, size) { return svgIcon('__LIST_SVG__', color, size, false); }

""";

    private static final String JS_B = """
  // '/dp/<ASIN>' when the page is a product page, else null.
  function productPath() {
    var m = /\\/(?:dp|gp\\/product)\\/([A-Z0-9]{10})(?:[\\/?]|$)/i.exec(location.pathname);
    return m ? '/dp/' + m[1].toUpperCase() : null;
  }

  // Light or dark follows the page the way the app does, not the phone's night mode.
  function pageIsDark() {
    try {
      var nodes = [document.body, document.documentElement];
      for (var i = 0; i < nodes.length; i++) {
        if (!nodes[i]) continue;
        var m = getComputedStyle(nodes[i]).backgroundColor.match(/[0-9.]+/g);
        if (m && m.length >= 3 && (m.length < 4 || parseFloat(m[3]) > 0.5)) {
          return (0.299 * m[0] + 0.587 * m[1] + 0.114 * m[2]) / 255 < 0.5;
        }
      }
    } catch (e) {}
    return false;
  }

  function colors() {
    var d = pageIsDark();
    return {
      dark: d, accent: '#067D62', onAccent: '#FFFFFF',
      accentTint: d ? 'rgba(6,125,98,0.18)' : 'rgba(6,125,98,0.10)',
      surface: d ? '#1F2125' : '#FFFFFF', onSurface: d ? '#ECEFF1' : '#1F2328',
      subtle: d ? '#9AA3AD' : '#68717B', chip: d ? '#2C2F35' : '#F0F2F4',
      stroke: d ? 'rgba(255,255,255,.2)' : 'rgba(0,0,0,.12)'
    };
  }

  function toast(msg) {
    var c = colors(), t = document.getElementById(TOAST);
    if (!t) { t = el('div'); t.id = TOAST; document.documentElement.appendChild(t); }
    t.style.cssText = 'position:fixed;left:50%;bottom:96px;transform:translateX(-50%);max-width:80%;'
      + 'z-index:2147483647;padding:10px 16px;border-radius:20px;text-align:center;pointer-events:none;'
      + 'font:13px ' + FONT + ';background:' + (c.dark ? '#ECEFF1' : '#323232') + ';color:' + (c.dark ? '#1F2328' : '#fff');
    t.textContent = msg;
    clearTimeout(t._h);
    t._h = setTimeout(function () { t.style.display = 'none'; }, 2200);
  }

  /* ------------------------------------------------------------------ floating button + menu */

  function loadPos() {
    try {
      var p = JSON.parse(localStorage.getItem(POS_KEY));
      if (p && isFinite(p.x) && isFinite(p.y)) return p;
    } catch (e) {}
    return null;
  }

  function place() {
    var f = ui.fab;
    if (!f) return;
    var w = window.innerWidth, h = window.innerHeight, p = loadPos(), x, y;
    if (p) { x = p.x * Math.max(1, w - FAB_SIZE); y = p.y * Math.max(1, h - FAB_SIZE); }
    else { x = w - FAB_SIZE - EDGE; y = h - FAB_SIZE - 76; }
    f.style.left = Math.max(0, Math.min(w - FAB_SIZE, x)) + 'px';
    f.style.top = Math.max(0, Math.min(h - FAB_SIZE, y)) + 'px';
  }

  function menuOpen() { return !!ui.menu && ui.menu.style.display === 'block'; }
  function closeMenu() { clearTimeout(ui.timer); if (ui.menu) ui.menu.style.display = 'none'; }

  // The menu opens above or below the button, toward the side that has room.
  function positionMenu() {
    var f = ui.fab, m = ui.menu, gap = 8, w = window.innerWidth, h = window.innerHeight;
    var fx = parseFloat(f.style.left) || 0, fy = parseFloat(f.style.top) || 0;
    var mw = m.offsetWidth, mh = m.offsetHeight;
    var right = fx + FAB_SIZE / 2 > w / 2, low = fy + FAB_SIZE / 2 > h / 2;
    var mx = right ? fx + FAB_SIZE - mw : fx, my = low ? fy - mh - gap : fy + FAB_SIZE + gap;
    m.style.left = Math.max(gap, Math.min(w - mw - gap, mx)) + 'px';
    m.style.top = Math.max(gap, Math.min(h - mh - gap, my)) + 'px';
  }

  function openMenu() {
    if (!ui.menu) return;
    ui.menu.style.display = 'block';
    positionMenu();
    clearTimeout(ui.timer);
    ui.timer = setTimeout(closeMenu, MENU_MS);
  }

  // Tap opens the menu (or Price History on a PDP; hold on a PDP opens the menu); drag moves the button.
  function attachDrag(f) {
    var down = null, moved = false, held = false, holdTimer = null, SLOP = 8;
    f.addEventListener('pointerdown', function (e) {
      down = { x: e.clientX, y: e.clientY, l: parseFloat(f.style.left) || 0, t: parseFloat(f.style.top) || 0 };
      moved = false; held = false;
      clearTimeout(holdTimer);
      if (ui.product) {
        holdTimer = setTimeout(function () {
          if (!moved && down) { held = true; openPdpCard(); }
        }, 500);
      }
      try { f.setPointerCapture(e.pointerId); } catch (x) {}
    });
    f.addEventListener('pointermove', function (e) {
      if (!down) return;
      var dx = e.clientX - down.x, dy = e.clientY - down.y;
      if (!moved && Math.sqrt(dx * dx + dy * dy) > SLOP) {
        moved = true; ui.dragging = true; clearTimeout(holdTimer); closeMenu();
      }
      if (!moved) return;
      f.style.left = Math.max(0, Math.min(window.innerWidth - FAB_SIZE, down.l + dx)) + 'px';
      f.style.top = Math.max(0, Math.min(window.innerHeight - FAB_SIZE, down.t + dy)) + 'px';
    });
    function up() {
      clearTimeout(holdTimer);
      if (!down) return;
      down = null;
      if (moved) {
        try {
          localStorage.setItem(POS_KEY, JSON.stringify({
            x: (parseFloat(f.style.left) || 0) / Math.max(1, window.innerWidth - FAB_SIZE),
            y: (parseFloat(f.style.top) || 0) / Math.max(1, window.innerHeight - FAB_SIZE) }));
        } catch (x) {}
      } else if (!held) {
        if (ui.product) priceHistory(ui.product);
        else if (menuOpen()) closeMenu(); else openMenu();
      }
      ui.dragging = false;
    }
    f.addEventListener('pointerup', up);
    f.addEventListener('pointercancel', function () {
      clearTimeout(holdTimer); down = null; ui.dragging = false; place();
    });
    f.addEventListener('click', function (e) { e.preventDefault(); e.stopPropagation(); });
  }

  function compactRow(menu, label, fn) {
    var r = el('div', 'display:flex;align-items:center;min-height:40px;padding:6px 10px;border-radius:10px;'
      + 'box-sizing:border-box;cursor:pointer;-webkit-tap-highlight-color:transparent;font:13.5px/1.2 ' + FONT);
    var t = el('div', 'flex:1;white-space:nowrap', label);
    var p = el('span', 'margin-left:8px;padding:2px 8px;border-radius:99px;font:11.5px/1.3 ' + FONT
      + ';white-space:nowrap');
    r.appendChild(t); r.appendChild(p);
    tap(r, fn);
    menu.appendChild(r);
    return { root: r, title: t, pill: p };
  }

  function paintCompact(row, c, on, pillText) {
    row.root.style.background = on ? 'rgba(6,125,98,.12)' : 'transparent';
    row.title.style.color = on ? c.accent : c.onSurface;
    row.title.style.fontWeight = on ? '700' : '400';
    if (pillText == null) {
      row.pill.style.display = 'none';
    } else {
      row.pill.style.display = 'inline-block';
      row.pill.textContent = pillText;
      row.pill.style.background = on ? c.accent : c.chip;
      row.pill.style.color = on ? c.onAccent : c.subtle;
      row.pill.style.fontWeight = on ? '700' : '400';
    }
  }

  function ensureUi() {
    if (ui.fab && ui.fab.isConnected && ui.menu && ui.menu.isConnected) return;
    [FAB_ID, MENU_ID].forEach(function (id) {
      var old = document.getElementById(id);
      if (old && old.parentNode) old.parentNode.removeChild(old);
    });
    var f = el('div', 'position:fixed;z-index:2147483646;width:' + FAB_SIZE + 'px;height:' + FAB_SIZE + 'px;'
      + 'border-radius:50%;box-shadow:0 2px 8px rgba(0,0,0,.3);display:flex;align-items:center;justify-content:center;'
      + 'touch-action:none;-webkit-user-select:none;user-select:none;cursor:pointer;-webkit-tap-highlight-color:transparent');
    f.id = FAB_ID;
    f.setAttribute('role', 'button');
    f.setAttribute('aria-label', 'Sort and filter');
    var glyph = el('div', 'display:flex;flex-direction:column;gap:4.5px;width:18px');
    f._bars = [18, 13, 8].map(function (w) {
      var b = el('div', 'height:2.5px;border-radius:2px');
      b.style.width = w + 'px';
      glyph.appendChild(b);
      return b;
    });
    f.appendChild(glyph);
    f._glyph = glyph;
    f._trend = trendSvg('#067D62', 24);
    f._trend.style.display = 'none';
    f.appendChild(f._trend);
    var dot = el('div', 'position:absolute;top:5px;right:5px;width:8.5px;height:8.5px;border-radius:50%;'
      + 'border:2px solid transparent;box-sizing:content-box;display:none;pointer-events:none');
    f.appendChild(dot);
    f._dot = dot;
    attachDrag(f);

    var m = el('div', 'position:fixed;z-index:2147483646;display:none;width:208px;max-width:calc(100vw - 16px);'
      + 'box-sizing:border-box;padding:6px;border-radius:14px;box-shadow:0 6px 20px rgba(0,0,0,.18);'
      + 'font-family:' + FONT + ';-webkit-user-select:none;user-select:none');
    m.id = MENU_ID;
    m.addEventListener('click', function (e) { e.stopPropagation(); });
    var menuHead = el('div', 'display:flex;align-items:center;justify-content:space-between;padding:1px 2px 3px 6px');
    var menuTitle = el('span', 'font:700 11px/1 ' + FONT + ';white-space:nowrap', 'Morphe');
    var gearBtn = el('span', 'width:24px;height:24px;display:flex;align-items:center;justify-content:center;'
      + 'border-radius:6px;font:13px/1 ' + FONT + ';cursor:pointer;-webkit-tap-highlight-color:transparent', '⚙');
    gearBtn.setAttribute('role', 'button');
    gearBtn.setAttribute('aria-label', 'Settings');
    tap(gearBtn, function () {
      closeMenu();
      if (window.MorpheTools && window.MorpheTools.openSettings) window.MorpheTools.openSettings();
      else toast('Settings unavailable on this page.');
    });
    menuHead.appendChild(menuTitle);
    menuHead.appendChild(gearBtn);
    m.appendChild(menuHead);

    var fourRow = compactRow(m, '4★+ only', function () {
      state.four = !state.four; setPref(FOUR_KEY, state.four);
      toast(state.four ? '4★+: products rated below 4 are hidden' : '4★+: off');
      if (menuOpen()) openMenu();
      refresh();
    });
    var adsRow = compactRow(m, 'Hide ads', function () {
      state.ads = !state.ads; setPref(ADS_KEY, state.ads);
      toast(state.ads ? 'Ads: hidden' : 'Ads: shown again');
      if (menuOpen()) openMenu();
      refresh();
    });
    adsRow.root.style.marginTop = '2px';
    var filtersRow = compactRow(m, 'Filters', function () {
      closeMenu();
      // Re-sync native active state if returning from a PDP fragment cleared it without firing pageshow.
      if (amazonRhFacets().length > 0 && window.MorpheTools && window.MorpheTools.amazonPageState) {
        window.MorpheTools.amazonPageState(location.href, JSON.stringify(collectAmazonLabels()), false);
      }
      if (window.MorpheTools && window.MorpheTools.openFilters) window.MorpheTools.openFilters();
      else toast('Filters are not available on this page.');
    });
    filtersRow.root.style.marginTop = '2px';
    var div = el('div', 'height:1px;margin:4px 4px');
    m.appendChild(div);

    function compactBox(parent, label, onTap) {
      var box = el('div', 'flex:1;min-width:0;min-height:40px;padding:9px 10px;border-radius:10px;'
        + 'display:flex;align-items:center;justify-content:center;gap:5px;cursor:pointer;'
        + 'box-sizing:border-box;-webkit-tap-highlight-color:transparent;font:700 13px/1 ' + FONT);
      var t = el('span', 'white-space:nowrap', label);
      var cnt = el('span', 'font:700 11px/1 ' + FONT + ';padding:2px 6px;border-radius:99px');
      box.appendChild(t); box.appendChild(cnt);
      tap(box, onTap);
      parent.appendChild(box);
      return { root: box, title: t, count: cnt };
    }
    var inlineRow = el('div', 'display:flex;gap:5px');
    m.appendChild(inlineRow);
    var rankedBox = compactBox(inlineRow, 'List', function () { closeMenu(); panel.inChat = false; panel.inSaved = false; togglePanel(false); });
    var savedBox = compactBox(inlineRow, 'Saved', function () {
      closeMenu();
      panel.inChat = false;
      panel.inSaved = true;
      togglePanel(false);
    });
    var askAiBtn = el('div', 'margin-top:5px;min-height:40px;padding:10px 10px;border-radius:10px;text-align:center;'
      + 'box-sizing:border-box;display:flex;align-items:center;justify-content:center;'
      + 'font:700 13px/1 ' + FONT + ';cursor:pointer;-webkit-tap-highlight-color:transparent', '✦ Ask AI');
    tap(askAiBtn, function () {
      closeMenu();
      panel.inChat = true;
      panel.inSaved = false;
      if (document.getElementById(PANEL)) drawPanel(true);
      else togglePanel(true);
    });
    m.appendChild(askAiBtn);
    ui.rows = { headTitle: menuTitle, gear: gearBtn, four: fourRow, ads: adsRow, filters: filtersRow, div: div, ranked: rankedBox, saved: savedBox, askAi: askAiBtn };
    document.documentElement.appendChild(f);
    document.documentElement.appendChild(m);
    if (!document.__morpheMenuOut) {
      document.__morpheMenuOut = true;
      document.addEventListener('pointerdown', function (e) {
        if (menuOpen() && ui.menu && ui.fab && !ui.menu.contains(e.target) && !ui.fab.contains(e.target)) closeMenu();
      });
    }
    ui.fab = f; ui.menu = m;
    place();
  }

  function render(cards, sorted, hidden, low) {
    ui.product = productPath();
    var show = cards.length >= 2 || !!ui.product;
    ensureUi();
    var c = colors(), f = ui.fab, m = ui.menu, r = ui.rows;
    var active = state.mode !== 'off' || state.four || state.ads;
    f.style.display = show ? 'flex' : 'none';
    if (!show) closeMenu();
    // On a product page the button is the price-history shortcut; elsewhere it is the sort button.
    f._glyph.style.display = ui.product ? 'none' : 'flex';
    f._trend.style.display = ui.product ? 'block' : 'none';
    f.setAttribute('aria-label', ui.product ? 'Price history' : 'Sort and filter');
    f.style.background = c.surface;
    // A ring in the brand colour, so a white button does not vanish on a white page.
    f.style.border = '2px solid ' + c.accent;
    f._bars.forEach(function (b) { b.style.background = c.accent; });
    m.style.background = c.surface;
    m.style.border = '1px solid ' + c.accent;
    r.headTitle.style.color = c.subtle;
    r.gear.style.color = c.subtle;
    paintCompact(r.four, c, state.four, state.four ? String(low) : null);
    paintCompact(r.ads, c, state.ads, state.ads ? String(hidden) : null);
    var filterCount = ui.product ? 0 : amazonRhFacets().length;
    f._dot.style.display = filterCount > 0 ? 'block' : 'none';
    f._dot.style.background = c.accent;
    f._dot.style.borderColor = c.surface;
    r.filters.root.style.display = filterCount > 0 ? 'flex' : 'none';
    if (filterCount > 0) paintCompact(r.filters, c, true, String(filterCount));
    r.div.style.background = c.stroke;
    [r.ranked, r.saved].forEach(function (b) {
      b.root.style.background = c.chip;
      b.root.style.border = '1px solid ' + c.stroke;
      b.title.style.color = c.onSurface;
      b.count.style.color = c.subtle;
      b.count.style.background = c.dark ? 'rgba(255,255,255,0.12)' : 'rgba(0,0,0,0.07)';
    });
    r.ranked.count.textContent = String(store.size);
    var savedN = (window.MorpheTools && window.MorpheTools.savedCount) ? window.MorpheTools.savedCount() : 0;
    r.saved.count.textContent = String(savedN);
    r.askAi.style.background = c.accentTint;
    r.askAi.style.border = '1px solid ' + c.accent;
    r.askAi.style.color = c.accent;
    var aiEnabled = !!(window.MorpheTools && window.MorpheTools.isAiEnabled && window.MorpheTools.isAiEnabled());
    r.askAi.style.display = aiEnabled ? 'flex' : 'none';
    if (!ui.dragging) place();
    if (menuOpen()) positionMenu();
  }

  /* ------------------------------------------------------------------ ranked list */

  function fmt(n) { try { return Number(n).toLocaleString('en-IN'); } catch (e) { return String(n); } }

  function trimNum(v) { var s = v.toFixed(1); return s.slice(-2) === '.0' ? s.slice(0, -2) : s; }

  // "46.3k ratings", "812 ratings", "1 rating"; '' when unknown.
  function countText(n) {
    if (!(n > 0)) return '';
    var num = n >= 1e6 ? trimNum(n / 1e6) + 'M' : n >= 1e3 ? trimNum(n / 1e3) + 'k' : String(n);
    return num + (n === 1 ? ' rating' : ' ratings');
  }

  function ranked() {
    var list = [];
    store.forEach(function (p) { if (!(panel.four && isLow(p.r))) list.push(p); });
    var i = 0;
    list.forEach(function (p) { p.o = i++; });
    list.sort(function (a, b) { return cmp(panel.mode, a, b) || (a.o - b.o); });
    return list;
  }

  // Colours of one style share a rating and a rating count; with a large count the brand
  // (first word) is enough to tell, with a small one the whole title has to match.
  function variantKey(p) {
    if (!(p.r > 0) && !(p.n > 0)) return null;
    var name = p.title.toLowerCase().replace(/[^a-z0-9]+/g, ' ').trim();
    if (p.n >= 1000) { var s = name.indexOf(' '); if (s >= 0) name = name.substring(0, s); }
    return name + '|' + (p.r > 0 ? p.r.toFixed(1) : '-1.0') + '|' + p.n;
  }

  function collapse(list) {
    var first = {}, rows = [];
    list.forEach(function (p) {
      var key = variantKey(p);
      if (key !== null && first.hasOwnProperty(key)) { rows[first[key]].variants++; return; }
      if (key !== null) first[key] = rows.length;
      rows.push({ p: p, variants: 0 });
    });
    return rows;
  }

  function subtitleText(total, after, rows) {
    var s = after === total ? total + (total === 1 ? ' product' : ' products') : after + ' of ' + total + ' products';
    var merged = after - rows;
    if (merged > 0) s += ' · ' + merged + (merged === 1 ? ' colour merged' : ' colours merged');
    return s;
  }

  function segBtn(c, label, on, fn) {
    var b = el('div', 'flex:1;height:36px;line-height:36px;text-align:center;border-radius:20px;cursor:pointer;'
      + 'font:700 13px/36px ' + FONT + ';background:' + (on ? c.accent : 'transparent') + ';color:' + (on ? c.onAccent : c.onSurface), label);
    tap(b, fn);
    return b;
  }

  function openPdpCard() {
    var url = location.href;
    if (window.MorpheTools && window.MorpheTools.openPdpTools) {
      var titleEl = document.querySelector('#productTitle, #title, h1');
      var title = titleEl ? titleEl.textContent.trim() : '';
      var asinM = url.match(/\\/(?:dp|gp\\/product)\\/([A-Z0-9]{10})/i);
      var id = asinM ? asinM[1].toUpperCase() : url;
      var found = store.get(id);
      var prod = found ? { id: found.id, title: found.title, price: found.price, rating: found.r, count: found.n, url: found.url, imageUrl: found.img }
        : { id: id, title: title || 'Product', price: -1, rating: -1, count: -1, url: url, imageUrl: '' };
      if (prod.price <= 0) {
        var pe = document.querySelector('#corePrice_feature_div .a-price-whole, .a-price .a-offscreen');
        if (pe) {
          var pv = parseFloat((pe.textContent || '').replace(/[^0-9.]/g, ''));
          if (pv > 0) prod.price = pv;
        }
      }
      var details = [];
      document.querySelectorAll('#feature-bullets li, #productFactsDesktopExpander li, #productDetails_techSpec_section_1 tr, #detailBullets_feature_div li, #poExpander tr, #productDescription').forEach(function (el) {
        var t = (el.textContent || '').replace(/\\s+/g, ' ').trim();
        if (t.length >= 4 && details.join(' · ').length < 1500) details.push(t);
      });
      var rankSummary = '';
      if (store.size > 0 && found) {
        var ordered = ranked();
        var pos = ordered.findIndex(function (x) { return x.id === id; });
        if (pos >= 0) rankSummary = '#' + (pos + 1) + ' of ' + ordered.length + ' in search';
      }
      window.MorpheTools.openPdpTools(url, JSON.stringify(prod), rankSummary, details.join(' · ').slice(0, 1500));
      return;
    }
    openMenu();
  }

  // Price history of a product, through the Price History app. The Java bridge reaches pages loaded
  // after it was added; on the first page there is none, so copy the link and open the site's page.
  function priceHistory(path) {
    var url;
    try { url = new URL(path, location.href).href; } catch (e) { return; }
    if (window.MorpheHistory && window.MorpheHistory.open) { window.MorpheHistory.open(url); return; }
    try {
      var box = el('textarea', 'position:fixed;left:-9999px;opacity:0');
      box.value = url;
      document.body.appendChild(box);
      box.select();
      document.execCommand('copy');
      box.remove();
      toast('Link copied: paste it in the box on the page.');
      window.open('https://pricehistoryapp.com/amazon-price-history', '_blank');
    } catch (e) { toast('Price history is not available here.'); }
  }

  // Grid layout: two photo cards per row, Save and Price history on the photo.
  function cellEl(c, item, i) {
    var p = item.p;
    var a = el('a', 'display:flex;flex-direction:column;min-width:0;border-radius:12px;overflow:hidden;'
      + 'text-decoration:none;color:' + c.onSurface + ';background:' + c.chip);
    a.href = p.url;
    var th = el('div', 'position:relative;width:100%;padding-top:130%;background:#fff');
    if (p.img) {
      var im = el('img', 'position:absolute;left:0;top:0;width:100%;height:100%;object-fit:cover;display:block');
      im.alt = ''; im.referrerPolicy = 'no-referrer'; im.src = p.img;
      th.appendChild(im);
    }
    th.appendChild(el('div', 'position:absolute;left:6px;top:6px;min-width:22px;padding:2px 7px;border-radius:11px;text-align:center;'
      + 'font:700 11px ' + FONT + ';color:#fff;background:rgba(0,0,0,.62)', String(i + 1)));
    if (p.r > 0) th.appendChild(el('div', 'position:absolute;left:6px;bottom:6px;padding:2px 7px;border-radius:8px;'
      + 'font:700 11px ' + FONT + ';color:#fff;background:rgba(46,139,87,.92)', '★ ' + p.r.toFixed(1)));
    var saved = !!(window.MorpheTools && window.MorpheTools.isSaved && window.MorpheTools.isSaved(p.id));
    var saveBtn = el('span', 'position:absolute;right:6px;top:6px;width:36px;height:36px;border-radius:18px;display:flex;'
      + 'align-items:center;justify-content:center;background:rgba(255,255,255,.92)');
    saveBtn.appendChild(bookmarkSvg(saved ? c.accent : '#555', 18, saved));
    saveBtn.setAttribute('role', 'button');
    saveBtn.setAttribute('aria-label', 'Save item');
    tap(saveBtn, function () {
      if (window.MorpheTools && window.MorpheTools.toggleSaved) {
        var payload = JSON.stringify({ id: p.id, title: p.title, price: p.price, rating: p.r, count: p.n,
          url: new URL(p.url, location.href).href, imageUrl: p.img });
        var added = window.MorpheTools.toggleSaved(payload);
        toast(added ? 'Saved to shortlist' : 'Removed from Saved');
        saveBtn.textContent = '';
        saveBtn.appendChild(bookmarkSvg(added ? c.accent : '#555', 18, added));
        if (panel.inSaved) drawPanel(true);
      }
    });
    th.appendChild(saveBtn);
    var hist = el('span', 'position:absolute;right:6px;bottom:6px;width:36px;height:36px;border-radius:18px;display:flex;'
      + 'align-items:center;justify-content:center;background:rgba(255,255,255,.92)');
    hist.appendChild(trendSvg(c.accent, 20));
    hist.setAttribute('role', 'button');
    hist.setAttribute('aria-label', 'Price history');
    tap(hist, function () { priceHistory(p.url); });
    th.appendChild(hist);
    a.appendChild(th);
    var info = el('div', 'padding:6px 8px 8px');
    if (p.price > 0) info.appendChild(el('div', 'font:700 14px ' + FONT + ';white-space:nowrap;overflow:hidden;text-overflow:ellipsis',
      '₹' + fmt(Math.round(p.price))));
    info.appendChild(el('div', 'font:12px ' + FONT + ';display:-webkit-box;-webkit-line-clamp:2;'
      + '-webkit-box-orient:vertical;overflow:hidden;margin-top:2px', p.title));
    var ct = countText(p.n);
    var extra = (ct || !(p.r > 0) ? (ct || 'no rating shown') : '') + (item.variants > 0 ? (ct || !(p.r > 0) ? ' · ' : '') + '+' + item.variants : '');
    if (extra) info.appendChild(el('div', 'font:11px ' + FONT + ';color:' + c.subtle + ';margin-top:3px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis', extra));
    a.appendChild(info);
    return a;
  }

  function rowEl(c, item, i) {
    var p = item.p;
    var a = el('a', 'display:flex;align-items:center;padding:10px 16px 10px 12px;text-decoration:none;'
      + 'border-bottom:1px solid ' + c.stroke + ';color:' + c.onSurface);
    a.href = p.url;
    a.appendChild(el('div', 'flex:none;width:28px;text-align:center;font:700 12px ' + FONT + ';color:' + c.subtle, String(i + 1)));
    var th = el('div', 'flex:none;width:64px;height:80px;margin-right:12px;border-radius:8px;overflow:hidden;background:#fff');
    if (p.img) {
      var im = el('img', 'width:100%;height:100%;object-fit:contain;display:block');
      im.alt = ''; im.referrerPolicy = 'no-referrer'; im.src = p.img;
      th.appendChild(im);
    }
    a.appendChild(th);
    var col = el('div', 'flex:1;min-width:0');
    col.appendChild(el('div', 'font:700 14px ' + FONT + ';display:-webkit-box;-webkit-line-clamp:2;'
      + '-webkit-box-orient:vertical;overflow:hidden', p.title));
    var meta = el('div', 'display:flex;align-items:center;flex-wrap:wrap;gap:6px;margin-top:6px');
    if (p.price > 0) meta.appendChild(el('span', 'font:700 13px ' + FONT + ';color:' + c.onSurface, '₹' + fmt(Math.round(p.price))));
    if (p.r > 0) meta.appendChild(el('span', 'font:700 12px ' + FONT + ';color:#fff;background:#2E8B57;border-radius:6px;padding:2px 6px', '★ ' + p.r.toFixed(1)));
    var ct = countText(p.n);
    if (ct || !(p.r > 0)) meta.appendChild(el('span', 'font:12px ' + FONT + ';color:' + c.subtle, ct || 'no rating shown'));
    if (item.variants > 0) meta.appendChild(el('span', 'font:700 12px ' + FONT + ';color:' + c.accent, '+' + item.variants));
    col.appendChild(meta);
    a.appendChild(col);
    var saved = !!(window.MorpheTools && window.MorpheTools.isSaved && window.MorpheTools.isSaved(p.id));
    var saveBtn = el('span', 'flex:none;margin-left:8px;width:38px;height:38px;border-radius:19px;display:flex;'
      + 'align-items:center;justify-content:center;background:' + c.chip + ';opacity:' + (saved ? '1' : '0.65'));
    saveBtn.appendChild(bookmarkSvg(saved ? c.accent : c.subtle, 18, saved));
    saveBtn.setAttribute('role', 'button');
    saveBtn.setAttribute('aria-label', 'Save item');
    tap(saveBtn, function () {
      if (window.MorpheTools && window.MorpheTools.toggleSaved) {
        var payload = JSON.stringify({ id: p.id, title: p.title, price: p.price, rating: p.r, count: p.n, url: p.url, imageUrl: p.img });
        var added = window.MorpheTools.toggleSaved(payload);
        toast(added ? 'Saved to shortlist' : 'Removed from Saved');
        saveBtn.style.opacity = added ? '1' : '0.65';
        saveBtn.innerHTML = '';
        saveBtn.appendChild(bookmarkSvg(added ? c.accent : c.subtle, 18, added));
        if (panel.inSaved) drawPanel(true);
      }
    });
    a.appendChild(saveBtn);
    var hist = el('span', 'flex:none;margin-left:6px;width:38px;height:38px;border-radius:19px;display:flex;'
      + 'align-items:center;justify-content:center;background:' + c.chip);
    var svg = trendSvg(c.accent, 20);
    hist.appendChild(svg);
    hist.setAttribute('role', 'button');
    hist.setAttribute('aria-label', 'Price history');
    tap(hist, function () { priceHistory(p.url); });
    a.appendChild(hist);
    return a;
  }

  // Dragging the handle or title down closes the sheet, like any bottom sheet.
  function attachSheetDrag(zone, sheet) {
    var y0 = null, dy = 0;
    zone.style.touchAction = 'none';
    zone.addEventListener('pointerdown', function (e) {
      y0 = e.clientY; dy = 0; sheet.style.transition = 'none';
      try { zone.setPointerCapture(e.pointerId); } catch (x) {}
    });
    zone.addEventListener('pointermove', function (e) {
      if (y0 === null) return;
      dy = Math.max(0, e.clientY - y0);
      sheet.style.transform = 'translateY(' + dy + 'px)';
    });
    function end() {
      if (y0 === null) return;
      y0 = null;
      sheet.style.transition = 'transform .15s';
      if (dy > 110) closePanel(); else sheet.style.transform = 'translateY(0)';
    }
    zone.addEventListener('pointerup', end);
    zone.addEventListener('pointercancel', end);
  }

  function stripPickPrefix(ln) {
    return String(ln || '').trim().replace(/^[\\*\\-•`#\\s]+/, '');
  }

  function parsePicks(raw, list) {
    var out = [], lines = String(raw || '').split(/\\r?\\n/);
    for (var i = lines.length - 1; i >= 0; i--) {
      var ln = stripPickPrefix(lines[i]);
      if (ln.toLowerCase().indexOf('picks:') === 0) {
        var ms = ln.slice(6).match(/\\d+/g) || [];
        ms.forEach(function (tok) {
          var idx = parseInt(tok, 10) - 1;
          if (idx >= 0 && idx < list.length && out.indexOf(idx) < 0 && out.length < 4) out.push(idx);
        });
        break;
      }
    }
    if (!out.length) {
      var refs = String(raw || '').match(/#(\\d+)/g) || [];
      refs.forEach(function (tok) {
        var idx = parseInt(tok.slice(1), 10) - 1;
        if (idx >= 0 && idx < list.length && out.indexOf(idx) < 0 && out.length < 4) out.push(idx);
      });
    }
    return out;
  }

  function stripPicks(raw) {
    return String(raw || '').split(/\\r?\\n/).filter(function (ln) {
      return stripPickPrefix(ln).toLowerCase().indexOf('picks:') !== 0;
    }).join('\\n').trim();
  }

  function chatPickCard(c, p, rankNum) {
    var a = el('a', 'display:flex;align-items:center;padding:9px 10px;margin-top:6px;border-radius:12px;'
      + 'background:' + c.surface + ';text-decoration:none;color:' + c.onSurface);
    a.href = p.url;
    var th = el('div', 'flex:none;width:48px;height:60px;margin-right:10px;border-radius:6px;overflow:hidden;background:#fff');
    if (p.img) {
      var im = el('img', 'width:100%;height:100%;object-fit:contain;display:block');
      im.alt = ''; im.referrerPolicy = 'no-referrer'; im.src = p.img;
      th.appendChild(im);
    }
    a.appendChild(th);
    var col = el('div', 'flex:1;min-width:0');
    col.appendChild(el('div', 'font:700 13px ' + FONT + ';display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden',
      '#' + rankNum + ' ' + p.title));
    var meta = el('div', 'display:flex;align-items:center;flex-wrap:wrap;gap:6px;margin-top:5px');
    if (p.price > 0) meta.appendChild(el('span', 'font:700 12px ' + FONT + ';color:' + c.onSurface, '₹' + fmt(Math.round(p.price))));
    if (p.r > 0) meta.appendChild(el('span', 'font:700 11px ' + FONT + ';color:#fff;background:#2E8B57;border-radius:6px;padding:1px 5px', '★ ' + p.r.toFixed(1)));
    var ct = countText(p.n);
    if (ct || !(p.r > 0)) meta.appendChild(el('span', 'font:11px ' + FONT + ';color:' + c.subtle, ct || 'no rating shown'));
    col.appendChild(meta);
    a.appendChild(col);
    var saved = !!(window.MorpheTools && window.MorpheTools.isSaved && window.MorpheTools.isSaved(p.id));
    var saveBtn = el('span', 'flex:none;margin-left:6px;width:34px;height:34px;border-radius:17px;display:flex;'
      + 'align-items:center;justify-content:center;background:' + c.chip + ';opacity:' + (saved ? '1' : '0.65'));
    saveBtn.appendChild(bookmarkSvg(saved ? c.accent : c.subtle, 16, saved));
    saveBtn.setAttribute('role', 'button');
    saveBtn.setAttribute('aria-label', 'Save item');
    tap(saveBtn, function () {
      if (window.MorpheTools && window.MorpheTools.toggleSaved) {
        var added = window.MorpheTools.toggleSaved(JSON.stringify({
          id: p.id, title: p.title, price: p.price, rating: p.r, count: p.n,
          url: new URL(p.url, location.href).href, imageUrl: p.img
        }));
        saveBtn.style.opacity = added ? '1' : '0.65';
        saveBtn.textContent = '';
        saveBtn.appendChild(bookmarkSvg(added ? c.accent : c.subtle, 16, added));
        toast(added ? 'Saved to shortlist' : 'Removed from Saved');
      }
    });
    a.appendChild(saveBtn);
    var hist = el('span', 'flex:none;margin-left:5px;width:34px;height:34px;border-radius:17px;display:flex;'
      + 'align-items:center;justify-content:center;background:' + c.chip);
    hist.setAttribute('role', 'button');
    hist.setAttribute('aria-label', 'Price history');
    hist.appendChild(trendSvg(c.accent, 16));
    tap(hist, function () { priceHistory(p.url); });
    a.appendChild(hist);
    return a;
  }

  function savedList() {
    if (!window.MorpheTools || !window.MorpheTools.getSavedJson) return [];
    try {
      var raw = JSON.parse(window.MorpheTools.getSavedJson() || '[]');
      var out = raw.map(function (x) {
        return { id: x.id, title: x.title || '', price: Number(x.price) || 0, r: Number(x.rating) || 0, n: Number(x.count) || 0, url: x.url || '', img: x.imageUrl || '' };
      });
      out.sort(function (a, b) { return cmp(panel.mode, a, b); });
      return out;
    } catch (e) { return []; }
  }

  function drawPanel(force) {
    var box = document.getElementById(PANEL);
    if (!box) return;
    var sheet = box.firstChild, c = colors();
    var isSaved = !!panel.inSaved;
    var aiOn = !!(window.MorpheTools && window.MorpheTools.isAiEnabled && window.MorpheTools.isAiEnabled());
    var list = isSaved ? savedList() : ranked();
    var rows = isSaved ? list.map(function (p) { return { p: p, variants: 0 }; }) : collapse(list);
    var all = isSaved ? list.length : store.size;
    var chat = panel.chat || (panel.chat = []);
    // Amazon changes the page all the time: redraw only when something shown has changed,
    // so the list keeps its scroll position.
    var sig = [all, list.length, rows.length, panel.mode, panel.four, !!panel.loadingMore,
      !!panel.inChat, isSaved, aiOn, chat.length, c.dark, !!panel.grid].join('|');
    if (!force && box.getAttribute('data-sig') === sig) return;
    box.setAttribute('data-sig', sig);
    var oldBody = sheet.querySelector('[data-body]');
    var keep = oldBody ? oldBody.scrollTop : 0;
    sheet.textContent = '';
    sheet.style.background = c.surface;
    sheet.style.color = c.onSurface;

    var header = el('div', 'position:relative;flex:none');
    var zone = el('div');
    var handleRow = el('div', 'padding:10px 0 6px');
    handleRow.appendChild(el('div', 'width:36px;height:4px;border-radius:2px;margin:0 auto;background:' + c.stroke));
    zone.appendChild(handleRow);
    if (panel.inChat) {
      var back = el('div', 'position:absolute;top:10px;left:8px;width:40px;height:44px;display:flex;align-items:center;'
        + 'justify-content:center;font:700 20px ' + FONT + ';color:' + c.onSurface + ';cursor:pointer', '←');
      back.setAttribute('aria-label', 'Back to list');
      tap(back, function () { panel.inChat = false; drawPanel(true); });
      header.appendChild(back);
    }
    var titles = el('div', 'padding:0 100px 4px ' + (panel.inChat ? '52px' : '20px'));
    titles.appendChild(el('div', 'font:700 18px ' + FONT, panel.inChat ? '✦ AI Chat' : (isSaved ? 'Saved' : 'Ranked')));
    var scopeTag = isSaved ? '@saved' : '@ranked';
    var sub = panel.inChat ? (scopeTag + ' · ' + list.length + (list.length === 1 ? ' item' : ' items') + ' in context')
      : (isSaved ? (all + (all === 1 ? ' saved item' : ' saved items') + ' · kept across sessions')
        : subtitleText(all, list.length, rows.length));
    titles.appendChild(el('div', 'font:12px ' + FONT + ';color:' + c.subtle + ';margin-top:2px', sub));
    zone.appendChild(titles);
    header.appendChild(zone);
    var headerBtns = el('div', 'position:absolute;top:8px;right:6px;display:flex;align-items:center');
    var canClear = panel.inChat ? chat.length > 0 : (!isSaved && all > 0);
    var trash = el('div', 'width:44px;height:48px;display:flex;align-items:center;justify-content:center;cursor:pointer'
      + (!canClear ? ';opacity:.35;pointer-events:none' : ''));
    trash.setAttribute('role', 'button');
    trash.setAttribute('aria-label', 'Clear ranked list');
    trash.appendChild(trashSvg(c.subtle, 20));
    tap(trash, function () {
      if (panel.inChat) {
        panel.chat = [];
        drawPanel(true);
        return;
      }
      if (!store.size) return;
      loadSeq++; panel.loadingMore = false; panel.lastPage = 0; store.clear(); drawPanel(true);
      toast('Cleared. Products you scroll to from now on are collected again.');
    });
    headerBtns.appendChild(trash);
    var close = el('div', 'width:44px;height:48px;display:flex;align-items:center;'
      + 'justify-content:center;font:20px ' + FONT + ';color:' + c.subtle + ';cursor:pointer', '✕');
    close.setAttribute('aria-label', 'Close');
    tap(close, closePanel);
    headerBtns.appendChild(close);
    header.appendChild(headerBtns);
    sheet.appendChild(header);
    attachSheetDrag(zone, sheet);

    var segWrap = el('div', 'padding:4px 16px 8px;flex:none');
    var seg = el('div', 'display:flex;border-radius:20px;background:' + c.chip);
    var savedCount = (window.MorpheTools && window.MorpheTools.savedCount) ? window.MorpheTools.savedCount() : 0;
    var rankedLabel = panel.inChat ? ('@ranked (' + store.size + ')') : 'Ranked';
    var savedLabel = panel.inChat ? ('@saved (' + savedCount + ')') : 'Saved';
    seg.appendChild(segBtn(c, rankedLabel, !isSaved, function () { panel.inSaved = false; panel.top = true; drawPanel(true); }));
    seg.appendChild(segBtn(c, savedLabel, isSaved, function () { panel.inSaved = true; panel.top = true; drawPanel(true); }));
    segWrap.appendChild(seg);
    sheet.appendChild(segWrap);

    if (!panel.inChat) {
      var chipRow = el('div', 'display:flex;align-items:center;gap:6px;padding:0 16px 8px;flex:none;overflow-x:auto;-webkit-overflow-scrolling:touch');
      [['count', 'Most rated'], ['rating', 'Top rated'], ['best', 'Best rated']].forEach(function (pair) {
        var on = panel.mode === pair[0];
        var ch = el('span', 'flex:none;padding:5px 10px;border-radius:14px;font:700 11px ' + FONT + ';cursor:pointer;white-space:nowrap;'
          + 'background:' + (on ? c.accent : c.chip) + ';color:' + (on ? c.onAccent : c.onSurface), pair[1]);
        tap(ch, function () { panel.mode = pair[0]; panel.top = true; drawPanel(true); });
        chipRow.appendChild(ch);
      });
      var spacer = el('div', 'flex:1');
      chipRow.appendChild(spacer);
      var viewBtn = el('div', 'flex:none;width:30px;height:30px;border-radius:15px;display:flex;align-items:center;justify-content:center;'
        + 'background:' + c.chip + ';cursor:pointer');
      viewBtn.setAttribute('role', 'button');
      viewBtn.setAttribute('aria-label', panel.grid ? 'Show as list' : 'Show as grid');
      viewBtn.appendChild(panel.grid ? listSvg(c.subtle, 15) : gridSvg(c.subtle, 15));
      tap(viewBtn, function () { panel.grid = !panel.grid; drawPanel(true); });
      chipRow.appendChild(viewBtn);
      var copyBtn = el('div', 'flex:none;margin-left:0;width:30px;height:30px;border-radius:15px;display:flex;align-items:center;justify-content:center;'
        + 'background:' + c.chip + ';cursor:pointer' + (!list.length ? ';opacity:.35' : ''));
      copyBtn.setAttribute('role', 'button');
      copyBtn.setAttribute('aria-label', 'Copy JSON');
      copyBtn.appendChild(copySvg(c.subtle, 15));
      tap(copyBtn, function () {
        if (!list.length) { toast('Nothing to copy yet'); return; }
        var out = list.map(function (p) {
          var fullUrl = p.url;
          try { fullUrl = new URL(p.url, location.href).href; } catch (e) {}
          return { id: p.id, title: p.title, price: p.price, rating: p.r, count: p.n, url: fullUrl, imageUrl: p.img };
        });
        var json = JSON.stringify(out, null, 2);
        var ok = !!(window.MorpheTools && window.MorpheTools.copyText && window.MorpheTools.copyText(isSaved ? 'Morphe Saved JSON' : 'Morphe Ranked JSON', json));
        if (ok) { toast('Copied ' + out.length + ' items as JSON'); return; }
        try {
          var ta = el('textarea', 'position:fixed;left:-9999px;opacity:0');
          ta.value = json; document.body.appendChild(ta); ta.select();
          document.execCommand('copy'); ta.remove();
          toast('Copied ' + out.length + ' items as JSON');
        } catch (e) { toast('Failed to copy JSON'); }
      });
      chipRow.appendChild(copyBtn);
      sheet.appendChild(chipRow);
    }

    var body = el('div', 'flex:1;min-height:0;overflow-y:auto;-webkit-overflow-scrolling:touch;overscroll-behavior:contain;'
      + 'border-top:1px solid ' + c.stroke + (panel.inChat ? ';padding:12px 14px' : ''));
    body.setAttribute('data-body', '1');
    if (panel.inChat) {
      chat.forEach(function (msg) {
        if (msg.role === 'user') {
          var row = el('div', 'display:flex;justify-content:flex-end;margin-bottom:8px');
          row.appendChild(el('div', 'max-width:85%;padding:9px 12px;border-radius:14px;background:' + c.accent
            + ';color:' + c.onAccent + ';font:13px/1.4 ' + FONT, msg.text));
          body.appendChild(row);
        } else {
          var wrap = el('div', 'margin-bottom:12px');
          wrap.appendChild(el('div', 'padding:10px 12px;border-radius:14px;background:' + c.chip
            + ';color:' + c.onSurface + ';font:13px/1.4 ' + FONT + ';white-space:pre-wrap', msg.text));
          (msg.picks || []).forEach(function (idx) {
            if (list[idx]) wrap.appendChild(chatPickCard(c, list[idx], idx + 1));
          });
          body.appendChild(wrap);
        }
      });
      sheet.appendChild(body);
      body.scrollTop = body.scrollHeight;
    } else {
      if (!rows.length) {
        body.appendChild(el('div', 'padding:48px 32px;text-align:center;font:14px ' + FONT + ';color:' + c.subtle,
          isSaved ? 'No saved items yet. Tap the bookmark icon on any product to save it here.'
            : 'Nothing collected yet. Scroll the results and products show up here.'));
      }
      if (panel.grid) {
        var gridBox = el('div', 'display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:8px;padding:8px 10px');
        rows.slice(0, 300).forEach(function (item, i) { gridBox.appendChild(cellEl(c, item, i)); });
        body.appendChild(gridBox);
      } else {
        rows.slice(0, 300).forEach(function (item, i) { body.appendChild(rowEl(c, item, i)); });
      }
      if (rows.length > 300) {
        body.appendChild(el('div', 'padding:14px 16px;text-align:center;font:12px ' + FONT + ';color:' + c.subtle,
          'Showing top 300 of ' + rows.length + ' rows'));
      }
      if (!isSaved && rows.length > 0) {
        var lmWrap = el('div', 'padding:12px 16px 14px;display:flex;justify-content:center');
        var lmBtn = el('span', 'padding:8px 18px;border-radius:16px;background:' + c.chip + ';color:' + c.onSurface
          + ';font:700 12px ' + FONT + ';cursor:pointer;' + (panel.loadingMore ? 'opacity:.65;pointer-events:none' : ''),
          panel.loadingMore ? 'Loading…' : 'Load more');
        tap(lmBtn, loadMorePages);
        lmWrap.appendChild(lmBtn);
        body.appendChild(lmWrap);
      }
      sheet.appendChild(body);
      body.scrollTop = panel.top ? 0 : keep;
      panel.top = false;
    }

    if (!aiOn) return;

    // Thumb-Footer AI Dock (clean full-width input bar, no status/settings pill inside)
    var dock = el('div', 'flex:none;padding:8px 14px 12px;border-top:1px solid ' + c.stroke + ';background:' + c.surface);
    var chips = el('div', 'display:flex;gap:6px;overflow-x:auto;margin-bottom:8px;-webkit-overflow-scrolling:touch');
    var presets = isSaved
      ? ['Best bang for buck', 'Pick winner', 'Compare saved']
      : ['Best bang for buck', 'Most reliable', 'Compare top 3'];
    presets.forEach(function (label) {
      var ch = el('span', 'flex:none;padding:5px 10px;border-radius:14px;background:' + c.chip + ';color:' + c.onSurface
        + ';font:700 11px ' + FONT + ';cursor:pointer;white-space:nowrap', label);
      tap(ch, function () { sendAi(label); });
      chips.appendChild(ch);
    });
    dock.appendChild(chips);

    var hasKey = (window.MorpheTools && window.MorpheTools.hasAiKey) ? window.MorpheTools.hasAiKey() : false;
    var hasApiKey = (window.MorpheTools && window.MorpheTools.hasAiApiKey) ? window.MorpheTools.hasAiApiKey() : false;
    var inRow = el('div', 'display:flex;align-items:center;background:' + c.chip + ';border-radius:22px;padding:4px 4px 4px 14px');
    var inp = el('input', 'flex:1;min-width:0;border:none;outline:none;background:transparent;font:13px ' + FONT + ';color:' + c.onSurface);
    inp.type = 'text';
    inp.placeholder = hasKey
      ? (panel.inChat ? ('Ask ' + scopeTag + '…') : ('Ask ' + scopeTag + ' (' + list.length + ' items)…'))
      : (hasApiKey ? 'Select AI model in Settings…' : 'Set API key in Settings to use AI…');
    var send = el('div', 'flex:none;width:34px;height:34px;border-radius:17px;display:flex;align-items:center;justify-content:center;'
      + 'background:' + c.accent + ';cursor:pointer');
    send.setAttribute('role', 'button');
    send.setAttribute('aria-label', 'Send');
    send.appendChild(sendSvg(c.onAccent, 18));
    function sendAi(q) {
      var text = (q || inp.value || '').trim();
      if (!window.MorpheTools || !window.MorpheTools.askAi) { toast('AI bridge unavailable'); return; }
      if (window.MorpheTools.hasAiKey && !window.MorpheTools.hasAiKey()) {
        var needModel = window.MorpheTools.hasAiApiKey && window.MorpheTools.hasAiApiKey();
        toast(needModel ? 'Select an AI model in Settings first' : 'Set your API key in Settings first');
        window.MorpheTools.openSettings();
        return;
      }
      if (!text) return;
      if (!q) inp.value = '';
      if (!list.length) { toast(isSaved ? 'Save some items first' : 'No products to analyze yet'); return; }
      var reqId = String(Date.now());
      panel.aiReq = reqId;
      panel.inChat = true;
      chat.push({ role: 'user', text: scopeTag + ' · ' + text });
      var pending = { role: 'ai', text: 'Analyzing ' + Math.min(list.length, 25) + ' items…', picks: [] };
      chat.push(pending);
      drawPanel(true);
      var payload = list.slice(0, 25).map(function (p) {
        return { id: p.id, title: p.title, price: p.price, rating: p.r, count: p.n, url: p.url, imageUrl: p.img };
      });
      window.__morpheAiReply = function (id, ans, err) {
        if (id !== panel.aiReq) return;
        if (err) {
          pending.text = 'Error: ' + err;
          pending.picks = [];
        } else {
          pending.text = stripPicks(ans || '');
          pending.picks = parsePicks(ans || '', list);
        }
        drawPanel(true);
      };
      if (window.MorpheTools.askAiScoped) window.MorpheTools.askAiScoped(reqId, JSON.stringify(payload), text, isSaved);
      else window.MorpheTools.askAi(reqId, JSON.stringify(payload), text);
    }
    tap(send, function () { sendAi(); });
    inp.addEventListener('keydown', function (e) { if (e.key === 'Enter') sendAi(); });
    inRow.appendChild(inp); inRow.appendChild(send);
    dock.appendChild(inRow);
    sheet.appendChild(dock);
  }

  function closePanel() {
    loadSeq++;
    panel.loadingMore = false;
    window.__morpheKb = null;
    var box = document.getElementById(PANEL);
    if (box) {
      if (box._vvCleanup) box._vvCleanup();
      if (box.parentNode) box.parentNode.removeChild(box);
    }
  }

  function togglePanel(startInChat) {
    if (document.getElementById(PANEL)) { closePanel(); return; }
    closeMenu();
    panel.inChat = !!startInChat;
    var box = el('div', 'position:fixed;left:0;top:0;right:0;bottom:0;z-index:2147483647;background:rgba(0,0,0,.45)');
    box.id = PANEL;
    tap(box, closePanel);
    function applyVisH(visDp) {
      if (!(visDp > 0)) return;
      var maxH = window.innerHeight > 0 ? Math.min(visDp, window.innerHeight) : visDp;
      box.style.top = '0px';
      box.style.bottom = 'auto';
      box.style.height = maxH + 'px';
    }
    window.__morpheKb = applyVisH;
    var bridgeH = (window.MorpheTools && window.MorpheTools.getVisibleHeightDp)
      ? window.MorpheTools.getVisibleHeightDp() : 0;
    if (bridgeH > 0) {
      applyVisH(bridgeH);
    } else if (window.visualViewport) {
      var syncVv = function () {
        var vv = window.visualViewport;
        if (!vv) return;
        box.style.top = vv.offsetTop + 'px';
        box.style.bottom = 'auto';
        box.style.height = vv.height + 'px';
      };
      window.visualViewport.addEventListener('resize', syncVv);
      window.visualViewport.addEventListener('scroll', syncVv);
      box._vvCleanup = function () {
        window.visualViewport.removeEventListener('resize', syncVv);
        window.visualViewport.removeEventListener('scroll', syncVv);
      };
      syncVv();
    }
    var sheet = el('div', 'position:absolute;left:0;right:0;bottom:0;height:88%;max-height:100%;display:flex;flex-direction:column;'
      + 'overflow:hidden;border-radius:20px 20px 0 0;box-shadow:0 -4px 18px rgba(0,0,0,.25);'
      + 'transform:translateY(100%);transition:transform .2s ease-out');
    // Taps inside the sheet must not reach the dimmed backdrop (which closes it); links still navigate.
    sheet.addEventListener('click', function (e) { e.stopPropagation(); });
    box.appendChild(sheet);
    document.documentElement.appendChild(box);
    findCards().forEach(remember);
    if (state.mode !== 'off') panel.mode = state.mode;
    panel.four = state.four;
    panel.top = true;
    drawPanel(true);
    void sheet.offsetHeight;
    sheet.style.transform = 'translateY(0)';
  }

  function currentPage() {
    try { var p = parseInt(new URL(location.href).searchParams.get('page') || '1', 10); return p > 0 ? p : 1; } catch (e) { return 1; }
  }

  function loadMorePages() {
    if (panel.loadingMore || panel.inSaved || panel.inChat) return;
    panel.loadingMore = true;
    var mySeq = ++loadSeq;
    var startPage = Math.max(panel.lastPage || 0, currentPage());
    var target = startPage + 3;
    var stagedCards = [];
    drawPanel(true);
    function finish(fallbackMsg) {
      if (mySeq !== loadSeq) return;
      var before = store.size;
      stagedCards.forEach(remember);
      var added = Math.max(0, store.size - before);
      panel.loadingMore = false;
      drawPanel(true);
      toast(added > 0 ? ('+' + added + ' new products') : fallbackMsg);
    }
    function step(page) {
      if (mySeq !== loadSeq || !document.getElementById(PANEL)) return;
      if (page > target) {
        finish('No more products loaded');
        return;
      }
      var url;
      try { var u = new URL(location.href); u.searchParams.set('page', String(page)); url = u.toString(); }
      catch (e) { finish('Could not build next page URL'); return; }
      fetch(url, { credentials: 'include' }).then(function (r) {
        if (!r.ok) throw new Error('HTTP ' + r.status);
        return r.text();
      }).then(function (html) {
        if (mySeq !== loadSeq || !document.getElementById(PANEL)) return;
        var doc = new DOMParser().parseFromString(html.replace(/<script[\\s\\S]*?<\\/script>/gi, ''), 'text/html');
        var found = 0;
        Array.prototype.forEach.call(cardList(doc), function (card) {
          if (!card.getAttribute('data-asin')) return;
          if (card.parentElement && card.parentElement.closest('[data-component-type="s-search-result"], .s-widget')) return;
          found++;
          stagedCards.push(card);
        });
        if (!found) {
          finish('No more result pages');
          return;
        }
        panel.lastPage = page;
        step(page + 1);
      }).catch(function () {
        finish('Failed to load next page');
      });
    }
    step(startPage + 1);
  }

  // Amazon's own Sort sheet is a list of links (<a id="sort/review-rank" href="...&s=review-rank">).
  // Add "Most rated" / "Top rated" / "Best rated" next to them. Each new link is a copy of an existing one.
  var SORT_ENTRIES = [['count', 'Most rated'], ['rating', 'Top rated'], ['best', 'Best rated']];

  function markSortLink(link, mode, label) {
    var on = state.mode === mode;
    var text = link.querySelector('span');
    if (text) text.textContent = on ? label + ' \u2713' : label;
    link.setAttribute('data-csa-c-selected', on ? 'true' : 'false');
    link.setAttribute('aria-current', on ? 'true' : 'false');
  }

  function injectSortLinks() {
    var links = document.querySelectorAll('a[id^="sort/"]');
    if (!links.length) return;
    var hosts = [];
    for (var i = 0; i < links.length; i++) {
      var host = links[i].parentNode;
      if (host && hosts.indexOf(host) < 0) hosts.push(host);
      if (links[i].id.indexOf('sort/morphe-') === 0 || links[i].getAttribute('data-morphe-sort-bound')) continue;
      links[i].setAttribute('data-morphe-sort-bound', '1');
      links[i].addEventListener('click', function () { state.mode = 'off'; saveMode('off'); }, true);
    }
    hosts.forEach(function (host) {
      var source = host.querySelector('a[id="sort/relevanceblender"]') || host.querySelector('a[id^="sort/"]:not([id^="sort/morphe-"])');
      if (!source) return;
      SORT_ENTRIES.forEach(function (entry) {
        var mode = entry[0], label = entry[1], id = 'sort/morphe-' + mode;
        var link = host.querySelector('a[id="' + id + '"]');
        if (!link) {
          link = source.cloneNode(true);
          link.id = id;
          link.setAttribute('data-csa-c-content-id', id);
          link.setAttribute('aria-label', 'Apply the filter ' + label + ' to narrow results');
          link.setAttribute('data-morphe-sort-bound', '1');
          // The default order: the same search without a sort (and its signature).
          try {
            var url = new URL(source.getAttribute('href'), location.href);
            url.searchParams.delete('s'); url.searchParams.delete('ds');
            link.setAttribute('href', url.pathname + url.search);
          } catch (e) {}
          link.addEventListener('click', function () { state.mode = mode; saveMode(mode); }, true);
          host.appendChild(link);
        }
        markSortLink(link, mode, label);
      });
      if (state.mode !== 'off') {
        var others = host.querySelectorAll('a[id^="sort/"]:not([id^="sort/morphe-"])');
        for (var k = 0; k < others.length; k++) {
          others[k].setAttribute('data-csa-c-selected', 'false');
          others[k].setAttribute('aria-current', 'false');
        }
      }
    });
  }

  // A different search starts a fresh ranked list.
  function checkQuery() {
    var q = '';
    try { q = new URL(location.href).searchParams.get('k') || ''; } catch (e) {}
    if (lastQuery !== null && q !== lastQuery) { loadSeq++; panel.loadingMore = false; store.clear(); panel.lastPage = 0; }
    lastQuery = q;
  }

  function refresh() {
    timer = null;
    checkQuery();
    tryAutoApplyAmazonFilters();
    injectSortLinks();
    var cards = findCards();
    cards.forEach(remember);
    var hidden = setAdsHidden(cards, state.ads);
    var low = applyMinRating(cards, state.four);
    var sorted = arrange(cards, state.mode);
    render(cards, state.mode === 'off' ? 0 : sorted, hidden, low);
    panel.four = state.four;
    if (document.getElementById(PANEL)) drawPanel();
    // Drop the records our own DOM moves produced so they cannot re-trigger us.
    if (observer) observer.takeRecords();
  }

  // Throttled (not debounced): Amazon mutates the DOM constantly, a debounce
  // would never fire while carousels animate. Use 50ms until the FAB is shown
  // so search/PDP pages surface the button immediately.
  function schedule() {
    if (!timer) timer = setTimeout(refresh, (ui.fab && ui.fab.style.display === 'flex') ? 350 : 50);
  }

  // A tap outside the menu closes it.
  document.addEventListener('pointerdown', function (e) {
    if (menuOpen() && !ui.menu.contains(e.target) && !ui.fab.contains(e.target)) closeMenu();
  }, true);
  window.addEventListener('resize', schedule);

  observer = new MutationObserver(schedule);
  observer.observe(document.documentElement, { childList: true, subtree: true });
  window.__morpheSort = { refresh: refresh, store: store, state: state, panel: panel };
  refresh();
})();
""";

    static final String JS = JS_A.concat(JS_B)
        .replace("__TREND_SVG__", TrendIcon.SVG_PATH)
        .replace("__TRASH_SVG__", TrashIcon.SVG_PATH)
        .replace("__SEND_SVG__", SendIcon.SVG_PATH)
        .replace("__BOOKMARK_SVG__", BookmarkIcon.SVG_PATH)
        .replace("__COPY_SVG__", CopyIcon.SVG_PATH)
        .replace("__GRID_SVG__", ViewModeIcon.SVG_GRID)
        .replace("__LIST_SVG__", ViewModeIcon.SVG_LIST);
}
