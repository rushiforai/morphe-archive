package com.nmnvan.extension.moonsift.web;

/**
 * The script injected into every moonsift.com page. {@code __CFG__} is replaced with a JSON object of
 * the enabled features. It adds the "Morphe Patches" menu row and applies the page tweaks.
 * <p>
 * The page is Moonsift's website; its CSS-module class names (_xxx_hash) change when they redeploy,
 * so the script matches on text, structure and the stable plain class names only, and fails quietly.
 */
final class WebScript {

    private WebScript() {
    }

    static final String TEMPLATE = """
(function () {
  if (window.__morphe) return;
  var cfg = __CFG__;
  var M = window.__morphe = { cfg: cfg };

  var style = document.createElement('style');
  style.id = 'morphe-style';
  (document.head || document.documentElement).appendChild(style);

  function buildCss() {
    var c = [];
    c.push('.morphe-hide{display:none!important}');
    if (cfg.hideProfile) {
      c.push('.Profile-heading:has(~ .Profile-tabs){display:none!important}');
    }
    if (cfg.tiles) {
      c.push('.morphe-tile-row{display:grid!important;grid-template-columns:repeat(2,minmax(0,1fr))!important;gap:8px!important;justify-content:stretch!important}');
      c.push('.morphe-tile-row>*{width:auto!important;max-width:none!important;min-width:0!important;height:auto!important}');
      c.push('.morphe-tile-row>*>*,.morphe-tile-row>*>*>*{width:100%!important;max-width:none!important;min-width:0!important;height:auto!important;box-sizing:border-box}');
    }
    if (cfg.reorder) {
      c.push('#morphe-reorder-btn{position:fixed;left:12px;bottom:12px;z-index:2147483000;padding:8px 14px;border-radius:999px;border:1px solid #888;background:#fff;color:#111;font:600 13px sans-serif;box-shadow:0 1px 4px rgba(0,0,0,.3)}');
      c.push('#morphe-reorder-btn.on{background:#111;color:#fff}');
      c.push('.morphe-editing>*{position:relative}');
      c.push('.morphe-ctl{position:absolute;top:4px;left:4px;right:4px;display:flex;justify-content:space-between;z-index:50;pointer-events:none}');
      c.push('.morphe-ctl button{pointer-events:auto;width:36px;height:36px;border-radius:50%;border:1px solid #888;background:#fff;color:#111;font:700 20px sans-serif;line-height:1;padding:0}');
    }
    if (cfg.dark) {
      c.push('html.morphe-dark{background:#fff!important;filter:invert(1) hue-rotate(180deg) contrast(.8)}');
      c.push('html.morphe-dark img,html.morphe-dark video,html.morphe-dark picture,html.morphe-dark canvas,html.morphe-dark svg image,html.morphe-dark [style*="background-image"]{filter:invert(1) hue-rotate(180deg) contrast(1.25)}');
    }
    return c.join('\\n');
  }
  style.textContent = buildCss();
  if (cfg.dark) document.documentElement.classList.add('morphe-dark');

  // ---- Morphe Patches row in the hamburger menu ----
  function addMenuRow() {
    if (!cfg.menu || !window.MorpheBridge) return;
    var all = document.querySelectorAll('a,button,li,[role=menuitem]');
    for (var i = 0; i < all.length; i++) {
      var el = all[i];
      if (el.hasAttribute('data-morphe-menu')) continue;
      var t = (el.textContent || '').trim();
      if (t !== 'Settings & Preferences') continue;
      if (el.parentNode && el.parentNode.querySelector('[data-morphe-menu]')) continue;
      var row = el.cloneNode(true);
      row.setAttribute('data-morphe-menu', '1');
      row.removeAttribute('href');
      row.style.cursor = 'pointer';
      var walker = document.createTreeWalker(row, NodeFilter.SHOW_TEXT);
      var n;
      while ((n = walker.nextNode())) {
        if (n.nodeValue.trim()) { n.nodeValue = 'Morphe Patches'; break; }
      }
      row.addEventListener('click', function (e) {
        e.preventDefault();
        e.stopPropagation();
        try { window.MorpheBridge.openSettings(); } catch (err) { }
      }, true);
      el.parentNode.insertBefore(row, el.nextSibling);
    }
  }

  // ---- Hide the Feedback tab ----
  function hideFeedback() {
    if (!cfg.hideFeedback) return;
    var bs = document.querySelectorAll('button');
    for (var i = 0; i < bs.length; i++) {
      var b = bs[i];
      if (b.classList.contains('morphe-hide')) continue;
      if ((b.textContent || '').trim() !== 'Feedback') continue;
      if (getComputedStyle(b).position === 'fixed') b.classList.add('morphe-hide');
    }
  }

  // ---- Two items per row inside collections ----
  function tileRows() {
    if (!cfg.tiles) return;
    var hs = document.querySelectorAll('.CollectionSubSection-subsectionName');
    for (var i = 0; i < hs.length; i++) {
      var sec = hs[i].parentElement && hs[i].parentElement.parentElement;
      var row = sec && sec.children[1];
      if (row && row.children.length && !row.classList.contains('morphe-tile-row')) {
        row.classList.add('morphe-tile-row');
      }
    }
  }

  // ---- Reorder collections on the profile page (saved on this device) ----
  var KEY = 'morphe_collection_order';
  var editing = false;

  function loadOrder() {
    try { return JSON.parse(localStorage.getItem(KEY) || '[]'); } catch (e) { return []; }
  }
  function saveOrder(ids) {
    try { localStorage.setItem(KEY, JSON.stringify(ids)); } catch (e) { }
  }
  function cardId(el) {
    var a = el.querySelector('a[href*="/collection/"]');
    if (!a) return null;
    var parts = (a.getAttribute('href') || '').split('?')[0].split('/').filter(Boolean);
    var id = parts[parts.length - 1];
    return id && id !== 'new' ? id : null;
  }
  function listCards(list) {
    var out = [];
    for (var i = 0; i < list.children.length; i++) {
      var id = cardId(list.children[i]);
      out.push({ el: list.children[i], id: id, dom: i });
    }
    return out;
  }
  // Cards in on-screen order.
  function sortedCards(list) {
    return listCards(list).filter(function (c) { return c.id; }).sort(function (a, b) {
      var oa = parseInt(a.el.style.order || '0', 10), ob = parseInt(b.el.style.order || '0', 10);
      return oa - ob || a.dom - b.dom;
    });
  }
  function applyOrder(list) {
    var saved = loadOrder();
    var cards = listCards(list);
    var unknownBase = -1000;
    cards.forEach(function (c) {
      var want;
      if (!c.id) want = c.dom === 0 ? -2000 : 100000 + c.dom; // New Collection tile first, filler tiles last.
      else {
        var idx = saved.indexOf(c.id);
        want = idx >= 0 ? idx : unknownBase + c.dom; // collections not ordered yet go first
      }
      if (c.el.style.order !== String(want)) c.el.style.order = String(want);
    });
  }
  function move(list, id, delta) {
    var ids = sortedCards(list).map(function (c) { return c.id; });
    var i = ids.indexOf(id), j = i + delta;
    if (i < 0 || j < 0 || j >= ids.length) return;
    var t = ids[i]; ids[i] = ids[j]; ids[j] = t;
    saveOrder(ids);
    applyOrder(list);
  }
  function mkBtn(label, title, fn) {
    var b = document.createElement('button');
    b.type = 'button';
    b.textContent = label;
    b.title = title;
    b.addEventListener('click', function (e) { e.preventDefault(); e.stopPropagation(); fn(); }, true);
    return b;
  }
  function syncControls(list) {
    listCards(list).forEach(function (c) {
      var ctl = c.el.querySelector(':scope > .morphe-ctl');
      if (!editing || !c.id) { if (ctl) ctl.remove(); return; }
      if (ctl) return;
      ctl = document.createElement('div');
      ctl.className = 'morphe-ctl';
      ctl.appendChild(mkBtn('\u2039', 'Move earlier', function () { move(list, c.id, -1); }));
      ctl.appendChild(mkBtn('\u203A', 'Move later', function () { move(list, c.id, 1); }));
      c.el.appendChild(ctl);
    });
    list.classList.toggle('morphe-editing', editing);
  }
  function blockClicksWhileEditing(e) {
    if (!editing) return;
    if (e.target.closest && e.target.closest('.morphe-ctl')) return;
    e.preventDefault();
    e.stopPropagation();
  }
  function reorder() {
    if (!cfg.reorder) return;
    var list = document.querySelector('.Profile-collectionListContainer');
    var btn = document.getElementById('morphe-reorder-btn');
    if (!list) {
      if (btn) btn.remove();
      editing = false;
      return;
    }
    if (!list.__morpheClicks) {
      list.__morpheClicks = true;
      list.addEventListener('click', blockClicksWhileEditing, true);
    }
    applyOrder(list);
    if (!btn) {
      btn = document.createElement('button');
      btn.id = 'morphe-reorder-btn';
      btn.type = 'button';
      btn.textContent = 'Reorder';
      btn.addEventListener('click', function () {
        editing = !editing;
        btn.textContent = editing ? 'Done' : 'Reorder';
        btn.classList.toggle('on', editing);
        var l = document.querySelector('.Profile-collectionListContainer');
        if (l) syncControls(l);
      });
      document.body.appendChild(btn);
    }
    syncControls(list);
  }

  function scan() {
    try { addMenuRow(); } catch (e) { }
    try { hideFeedback(); } catch (e) { }
    try { tileRows(); } catch (e) { }
    try { reorder(); } catch (e) { }
  }

  var timer = null;
  function schedule() {
    if (timer) return;
    timer = setTimeout(function () { timer = null; scan(); }, 80);
  }
  var mo = new MutationObserver(schedule);
  mo.observe(document.documentElement, { childList: true, subtree: true });
  M.stop = function () {
    mo.disconnect();
    style.remove();
    document.documentElement.classList.remove('morphe-dark');
    var b = document.getElementById('morphe-reorder-btn');
    if (b) b.remove();
    delete window.__morphe;
  };
  scan();
})();
""";
}
