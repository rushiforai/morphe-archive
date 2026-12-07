// Source of the script in WebItemPageScript.java. After changing it, run:
//   python3 scripts/embed_js.py
(function () {
  if (window.__hdgenieSku) return;
  window.__hdgenieSku = 1;

  var ID = 'hdgenie-sku';
  var LABELS = /(Store SO SKU #|Store SKU #|Internet #|Model #|UPC Code #)/;
  var GREY = '#666';
  var timer = 0;

  // Code 128 symbols 0-105 as bar and space widths, six digits each.
  var C128 = '212222222122222221121223121322131222122213122312132212221213221312231212112232122132122231113222123122123221223211221132221231213212223112312131311222321122321221312212322112322211212123212321232121111323131123131321112313132113132311211313231113231311112133112331132131113123113321133121313121211331231131213113213311213131311123311321331121312113312311332111314111221411431111111224111422121124121421141122141221112214112412122114122411142112142211241211221114413111241112134111111242121142121241114212124112124211411212421112421211212141214121412121111143111341131141114113114311411113411311113141114131311141411131211412211214211232';
  var C128_STOP = '2331112';
  function widthsToBits(widths) {
    var bits = '';
    for (var i = 0; i < widths.length; i++) {
      bits += new Array(+widths[i] + 1).join(i % 2 ? '0' : '1');
    }
    return bits;
  }

  // Code 128: set C for an even number of digits, otherwise set B.
  function code128(text) {
    var values = [], i;
    if (/^(\d\d)+$/.test(text)) {
      values.push(105);
      for (i = 0; i < text.length; i += 2) values.push(+text.substr(i, 2));
    } else {
      values.push(104);
      for (i = 0; i < text.length; i++) {
        var v = text.charCodeAt(i) - 32;
        if (v < 0 || v > 94) return null;
        values.push(v);
      }
    }
    var sum = values[0];
    for (i = 1; i < values.length; i++) sum += values[i] * i;
    values.push(sum % 103);
    var widths = '';
    for (i = 0; i < values.length; i++) widths += C128.substr(values[i] * 6, 6);
    return widthsToBits(widths + C128_STOP);
  }

  function barcodeSvg(bits, cap) {
    var quiet = 10, modules = bits.length + quiet * 2, height = 44;
    var ratio = window.devicePixelRatio || 1;
    // A whole number of screen pixels per bar, so the bars stay sharp.
    var unit = Math.max(1, Math.round(1.6 * ratio)) / ratio;
    while (modules * unit > (cap || 200) && unit * ratio > 1) unit = (unit * ratio - 1) / ratio;
    var ns = 'http://www.w3.org/2000/svg';
    var svg = document.createElementNS(ns, 'svg');
    svg.setAttribute('viewBox', '0 0 ' + modules + ' ' + height);
    svg.setAttribute('width', modules * unit);
    svg.setAttribute('height', height);
    svg.setAttribute('preserveAspectRatio', 'none');
    svg.setAttribute('shape-rendering', 'crispEdges');
    svg.style.display = 'block';
    for (var i = 0; i < bits.length; i++) {
      if (bits[i] !== '1') continue;
      var start = i;
      while (bits[i + 1] === '1') i++;
      var bar = document.createElementNS(ns, 'rect');
      bar.setAttribute('x', quiet + start);
      bar.setAttribute('y', 0);
      bar.setAttribute('width', i - start + 1);
      bar.setAttribute('height', height);
      bar.setAttribute('fill', '#000');
      svg.appendChild(bar);
    }
    return svg;
  }

  // Every line of item numbers on the page: for each "Internet #" text, the smallest element
  // that also holds another number. Some pages have one line at the bottom, some one at the top
  // without the store SKU, some both.
  function findLines() {
    var lines = [];
    var found = document.evaluate("//body//text()[contains(.,'Internet #')]", document, null, 7, null);
    for (var i = 0; i < found.snapshotLength; i++) {
      var e = found.snapshotItem(i).parentElement;
      if (!e || e.closest('#' + ID + ',script,style,noscript')) continue;
      for (var up = 0; e && up < 6; up++, e = e.parentElement) {
        var text = e.textContent || '';
        if (text.length > 400) break;
        if (/Store SKU #|Model #/.test(text)) {
          if (lines.indexOf(e) < 0) lines.push(e);
          break;
        }
      }
    }
    return lines;
  }

  // The numbers on a line: {sku, soSku, internet, model, upc}.
  function read(line) {
    var parts = (line.textContent || '').split(LABELS), out = {};
    for (var i = 1; i + 1 < parts.length; i += 2) {
      var value = parts[i + 1].replace(/\s+/g, ' ').trim();
      if (!value) continue;
      var name = /SO SKU/.test(parts[i]) ? 'soSku' : /SKU/.test(parts[i]) ? 'sku'
        : /Internet/.test(parts[i]) ? 'internet' : /Model/.test(parts[i]) ? 'model' : 'upc';
      if (!out[name]) out[name] = value;
    }
    return out;
  }

  function merge(into, from) {
    for (var name in from) if (from[name] && !into[name]) into[name] = from[name];
  }

  // The item's "identifiers" record in the data the page was built from, for pages that do not
  // print the store SKU. The page keeps that data in window.__APOLLO_STATE__ and in the script
  // tags it was sent in; both are searched for the record whose itemId is the Internet #.
  var lookups = {};

  function lookup(internet) {
    var state = lookups[internet] || (lookups[internet] = { tries: 0, at: 0, found: null });
    if (state.found || state.tries >= 6 || Date.now() - state.at < 2000) return state.found;
    state.tries++;
    state.at = Date.now();
    var record = null;
    try { record = searchObject(window.__APOLLO_STATE__, internet); } catch (e) { }
    if (!record) {
      try { record = searchScripts(internet); } catch (e) { }
    }
    if (record) {
      state.found = {
        sku: record.storeSkuNumber ? String(record.storeSkuNumber) : '',
        soSku: record.specialOrderSku ? String(record.specialOrderSku) : '',
        model: record.modelNumber ? String(record.modelNumber) : '',
        upc: record.upc ? String(record.upc) : ''
      };
    } else if (state.tries < 6) {
      // The data may arrive after the page; look again a little later.
      setTimeout(later, 2100);
    }
    return state.found;
  }

  function isRecord(o, internet) {
    return o && typeof o === 'object' && String(o.itemId) === internet
      && ('storeSkuNumber' in o || 'specialOrderSku' in o);
  }

  function searchObject(root, internet) {
    if (!root || typeof root !== 'object') return null;
    var stack = [root], seen = 0;
    while (stack.length && seen++ < 50000) {
      var o = stack.pop();
      if (isRecord(o, internet)) return o;
      for (var k in o) {
        var v = o[k];
        if (v && typeof v === 'object') stack.push(v);
      }
    }
    return null;
  }

  function searchScripts(internet) {
    var scripts = document.querySelectorAll('script:not([src])');
    for (var i = 0; i < scripts.length; i++) {
      var text = scripts[i].textContent || '';
      if (text.indexOf('storeSkuNumber') < 0 && text.indexOf('specialOrderSku') < 0) continue;
      // The data is sometimes a string inside a string, with its quotes escaped.
      if (text.indexOf('\\"storeSkuNumber') >= 0) text = text.replace(/\\+"/g, '"');
      var records = text.match(/\{[^{}]*"(?:storeSkuNumber|specialOrderSku)"[^{}]*\}/g) || [];
      for (var j = 0; j < records.length; j++) {
        try {
          var o = JSON.parse(records[j]);
          if (isRecord(o, internet)) return o;
        } catch (e) { }
      }
    }
    return null;
  }

  // A SKU as it is keyed and scanned: digits only, without leading zeros.
  function plainSku(value) {
    return (value || '').replace(/\D/g, '').replace(/^0+/, '');
  }

  // A place above the first thing on the page: the breadcrumb, or else the title.
  function findSpot() {
    var title = document.querySelector('h1');
    if (!title) return null;
    var crumb = document.querySelector("nav[aria-label*='readcrumb'],[class*='breadcrumb'],[class*='Breadcrumb'],[data-component*='readcrumb']");
    var spot = (crumb && (crumb.compareDocumentPosition(title) & 4) && !crumb.contains(title)) ? crumb : title;
    // Step out of rows, so the card gets a line of its own.
    for (var up = 0; up < 6 && spot.parentElement && spot.parentElement !== document.body; up++) {
      var style = getComputedStyle(spot.parentElement), display = style.display;
      var row = (display.indexOf('flex') >= 0 && style.flexDirection.indexOf('row') === 0)
        || display.indexOf('grid') >= 0 || display.indexOf('inline') === 0;
      if (!row) break;
      spot = spot.parentElement;
    }
    return spot;
  }

  function el(tag, css, text) {
    var node = document.createElement(tag);
    if (css) node.style.cssText = css;
    if (text != null) node.textContent = text;
    return node;
  }

  // The item's own number of the page: the last long number of /p/name/203414066.
  function pageId() {
    var m = location.pathname.match(/\/p\/.*?(\d{6,})\/?$/);
    return m ? m[1] : '';
  }

  // The bay of the item in the store, e.g. "Aisle 24, Bay 003".
  var BAY = /Aisle\s*([A-Za-z0-9-]+)\W{0,4}Bay\s*([A-Za-z0-9-]+)/i;

  function findBay() {
    var found = document.evaluate("//body//text()[contains(.,'Aisle')]", document, null, 7, null);
    var out = null;
    for (var i = 0; i < found.snapshotLength; i++) {
      var e = found.snapshotItem(i).parentElement;
      if (!e || e.closest('#' + ID + ',script,style,noscript')) continue;
      for (var up = 0; e && up < 4; up++, e = e.parentElement) {
        var text = (e.textContent || '').replace(/\s+/g, ' ');
        if (text.length > 160) break;
        var m = text.match(BAY);
        if (m) {
          out = out || { text: 'Aisle ' + m[1] + ' \u00b7 Bay ' + m[2], els: [] };
          // Hidden when it holds nothing but the bay (and a link to the store map).
          if (text.replace(m[0], '').trim().length <= 25) out.els.push(e);
          break;
        }
      }
    }
    return out;
  }

  // The "Store Map" links.
  function hideMapLinks() {
    var links = document.querySelectorAll('a,button');
    for (var j = 0; j < links.length; j++) {
      var link = links[j], text = (link.textContent || '').trim();
      if (text.length < 40 && /\bstore map\b|^\W*map\W*$/i.test(text)
        && !link.closest('#' + ID + ',footer,[data-component^="Footer"],[data-component^="Header"]')) {
        link.style.setProperty('display', 'none', 'important');
      }
    }
  }

  // The Pickup and Delivery tiles. Delivery gives "56 TOMORROW" for the card; both tiles are hidden.
  function readTiles() {
    var buttons = document.querySelectorAll('[data-component^="fulfillment:FulfillmentTiles"] button');
    var delivery = '';
    for (var i = 0; i < buttons.length; i++) {
      var tile = buttons[i], text = (tile.textContent || '').replace(/\s+/g, ' ').trim();
      if (text.length > 120 || !/^(Pickup|Delivery|Ship)/i.test(text) || !/(in stock|available)/i.test(text)) continue;
      tile.style.setProperty('display', 'none', 'important');
      var m = text.match(/^Delivery\s*(.*?)\s*(\d[\d,]*)\s+available/i);
      if (m && !delivery) delivery = m[2] + (m[1] ? ' ' + m[1].toUpperCase() : '');
    }
    return delivery;
  }

  // The store the page is for, as "Pickup at Costa Mesa". The page's own line is hidden; the
  // link in the card presses the page's link, which opens the store choice.
  function storeLink() {
    var links = document.querySelectorAll('[data-component^="fulfillment:FulfillmentTiles"] a');
    for (var i = 0; i < links.length; i++) {
      var line = links[i].closest('p');
      if (line && /^\s*Pickup at/i.test(line.textContent || '')) return links[i];
    }
    return null;
  }

  function readStore() {
    var link = storeLink();
    var line = link && link.closest('p');
    if (!line) return '';
    var text = (line.textContent || '').replace(/\s+/g, ' ').trim();
    line.style.setProperty('display', 'none', 'important');
    return text.length < 80 ? text : '';
  }

  // "Delivering to 92626": the zip code is a link; the page's line is hidden.
  function zipLink() {
    var lines = document.querySelectorAll('[data-component^="fulfillment:FulfillmentTiles"] p');
    for (var i = 0; i < lines.length; i++) {
      if (!/^\s*Delivering to/i.test(lines[i].textContent || '')) continue;
      // The innermost element that holds the zip: the click handler is on it, not on the wrapper.
      var inner = lines[i].querySelectorAll('a,button,[role="button"],span'), hit = null;
      for (var j = 0; j < inner.length; j++) {
        if (!inner[j].children.length && /\d/.test(inner[j].textContent || '')) hit = inner[j];
      }
      if (!hit) hit = lines[i].querySelector('a,button,[role="button"],span');
      if (hit) return hit;
    }
    return null;
  }

  function readZip() {
    var link = zipLink(), zip = link && (link.textContent || '').trim();
    if (!zip) return '';
    var line = link.closest('p');
    line.style.setProperty('display', 'none', 'important');
    var box = line.closest('[data-automation-id="deliveryToLabel"]');
    if (box) box.style.setProperty('display', 'none', 'important');
    return zip.length < 12 ? zip : '';
  }

  // Breadcrumbs: the last two, shown in the card; the page's own row is hidden.
  var crumbLinks = [];
  function readCrumbs() {
    var nav = document.querySelector('[data-component^="breadcrumbs"]');
    if (!nav) return '';
    var links = nav.querySelectorAll('a'), found = [];
    for (var i = 0; i < links.length; i++) {
      var t = (links[i].textContent || '').trim();
      if (t && t !== '...' && t !== '\u2026' && !/^home$/i.test(t)) found.push({ t: t, a: links[i] });
    }
    if (!found.length) return '';
    found = found.slice(-2);
    crumbLinks = found.map(function (f) { return f.a; });
    nav.style.setProperty('display', 'none', 'important');
    return found.map(function (f) { return f.t; }).join('\u2002/\u2002');
  }

  // The page's collapsible sections, reached from the tabs in the card.
  var SECTIONS = [['Details', 'Product Details'], ['Specs', 'Specifications'], ['Q&A', 'Questions & Answers'], ['Reviews', 'Customer Reviews']];
  function sectionButton(title) {
    var r = document.evaluate("//body//text()[normalize-space(.)='" + title + "']", document, null, 7, null);
    for (var i = 0; i < r.snapshotLength; i++) {
      var p = r.snapshotItem(i).parentElement;
      if (!p || p.closest('#' + ID)) continue;
      var b = p.closest('button,[role="button"],[aria-expanded],summary');
      if (b) return b;
      var node = p;
      for (var n = 0; n < 4 && node.parentElement && (node.parentElement.textContent || '').length < 150; n++) node = node.parentElement;
      return node;
    }
    return null;
  }
  function sectionsFound() {
    var out = [];
    for (var i = 0; i < SECTIONS.length; i++) if (sectionButton(SECTIONS[i][1])) out.push(i);
    return out;
  }
  function openSection(i, box) {
    var b = sectionButton(SECTIONS[i][1]);
    if (!b) return;
    if (b.getAttribute('aria-expanded') !== 'true') b.click();
    setTimeout(function () {
      var top = b.getBoundingClientRect().top + (window.pageYOffset || 0) - box.offsetHeight - 8;
      window.scrollTo({ top: Math.max(0, top), behavior: 'smooth' });
    }, 250);
  }

  // "Check Nearby Stores", moved into the card.
  function nearbyLink() {
    var links = document.querySelectorAll('[data-component^="fulfillment:FulfillmentTiles"] a,[data-component^="fulfillment:FulfillmentTiles"] button');
    for (var i = 0; i < links.length; i++) {
      if (/^\s*Check Nearby Stores/i.test(links[i].textContent || '') && !links[i].closest('#' + ID)) return links[i];
    }
    return null;
  }

  function readNearby() {
    var link = nearbyLink();
    if (!link) return false;
    link.style.setProperty('display', 'none', 'important');
    return true;
  }

  // The stars and the number of ratings. The page's own stars are hidden; the card's press them.
  function ratingButton() {
    var stars = document.querySelector('[data-component^="product-details:ProductDetailsRatings"] [role="img"][aria-label*="Star"]');
    return stars && (stars.closest('button') || stars.closest('a') || stars);
  }

  function readRating() {
    var stars = document.querySelector('[data-component^="product-details:ProductDetailsRatings"] [role="img"][aria-label*="Star"]');
    if (!stars) return null;
    var value = parseFloat(stars.getAttribute('aria-label'));
    var scope = stars.closest('button') || stars.parentElement;
    var count = ((scope && scope.textContent) || '').match(/\((\d[\d,]*)\)/);
    var link = stars.closest('a');
    if (link) link.style.setProperty('display', 'none', 'important');
    return isNaN(value) ? null : { value: value, count: count ? count[1] : '' };
  }

  // How many are in stock at the store, e.g. "6 in stock".
  function findStock() {
    var found = document.evaluate("//body//text()[contains(.,'in stock')]", document, null, 7, null);
    var result = '';
    for (var i = 0; i < found.snapshotLength; i++) {
      var e = found.snapshotItem(i).parentElement;
      if (!e || e.closest('#' + ID + ',script,style,noscript')) continue;
      for (var up = 0; e && up < 5; up++, e = e.parentElement) {
        var text = (e.textContent || '').replace(/\s+/g, ' ').trim();
        if (text.length > 80) break;
        var m = text.match(/(\d[\d,]*)\s+in stock/i);
        if (!m) continue;
        if (!result) result = m[1] + ' in stock';
        // "Costa Mesa Store 49 in stock": the card shows it, so this row goes.
        if (/Store\W*\d[\d,]*\s+in stock$/i.test(text)) {
          e.style.setProperty('display', 'none', 'important');
          break;
        }
      }
    }
    return result;
  }

  // The picture that goes with a block of Product Details: the selected one of the pictures
  // nearest above it.
  function itemImage(line) {
    var scope = line, images;
    for (var up = 0; scope && up < 10; up++, scope = scope.parentElement) {
      images = scope.querySelectorAll('img');
      if (images.length) break;
    }
    if (!scope || !images || !images.length) return '';
    var best = null, bestScore = -1;
    for (var i = 0; i < images.length; i++) {
      var im = images[i], src = im.currentSrc || im.src || '';
      if (!src || /^data:/.test(src) || im.closest('#' + ID)) continue;
      var score = 1, mark = im.closest('[aria-selected],[aria-current],[aria-pressed],[aria-checked]');
      if (mark) {
        var flag = mark.getAttribute('aria-selected') || mark.getAttribute('aria-current')
          || mark.getAttribute('aria-pressed') || mark.getAttribute('aria-checked');
        if (flag === 'true' || flag === 'page' || flag === 'step') score = 3;
      }
      // The chosen picture is the one with the darkest, thickest frame.
      var frame = im.closest('button') || im.parentElement;
      if (frame && score < 3) {
        var style = getComputedStyle(frame), colors = (style.borderTopColor || '').match(/\d+/g) || [];
        if (parseFloat(style.borderTopWidth) >= 2 && colors.length >= 3 && +colors[0] + +colors[1] + +colors[2] < 200) score = 2;
      }
      if (score > bestScore) { bestScore = score; best = src; }
    }
    return best || '';
  }

  // The first picture of the item, for the card.
  function findImage() {
    var gallery = document.querySelector('[data-component*="MediaGallery"]');
    var images = (gallery || document).querySelectorAll('img');
    for (var i = 0; i < images.length; i++) {
      var im = images[i], src = im.currentSrc || im.src || '';
      if (!src || /^data:/.test(src) || im.closest('#' + ID)) continue;
      if (!gallery && src.indexOf('thdstatic') < 0) continue;
      if (im.complete && im.naturalWidth && im.naturalWidth < 60) continue;
      return src;
    }
    return '';
  }

  // Hidden with a style sheet, so they stay hidden when the page draws them again.
  function addStyle() {
    if (document.getElementById(ID + '-style') || !document.head) return;
    var style = document.createElement('style');
    style.id = ID + '-style';
    var F = '[data-component^="fulfillment:FulfillmentTiles"]';
    style.textContent = '[data-component*="ProductDetailsBadge"],[data-component*="ProductDetailsBrandCollection"],'
      + '[data-component*="CountdownTimer"],[data-component^="product-info-bar"]'
      + ',[data-component^="sponsored-content"],[data-component*="ProductDetailsRatings"],[data-component^="returns-messaging"]'
      + '{display:none !important}'
      + 'html.hdgenie-nogallery [data-component*="MediaGallery"]{display:none !important}';
    document.head.appendChild(style);
  }

  // Leftovers the style sheet does not know: a "Best Seller" label or a "Shop ..." link by the title.
  function hideExtras() {
    hidePromo();
    var title = document.querySelector('h1');
    var area = title && (title.closest('[data-component*="ProductDetails"]') || title.parentElement);
    for (var up = 0; area && up < 3 && area.parentElement && area.parentElement !== document.body; up++) {
      if (area.querySelector('a[href]')) break;
      area = area.parentElement;
    }
    if (!area) return;
    var all = area.querySelectorAll('a,span,div,p');
    for (var i = 0; i < all.length; i++) {
      var e = all[i];
      if (e.closest('#' + ID) || e.children.length > 2) continue;
      var text = (e.textContent || '').replace(/\s+/g, ' ').trim();
      if ((e.tagName === 'A' && /^Shop (at )?(the )?\S/i.test(text) && text.length < 60)
        || /^best seller$/i.test(text)) {
        e.style.setProperty('display', 'none', 'important');
      }
    }
  }

  // The Pro Xtra credit card offer ("Pay $44.97 after $25 OFF ... Apply for a Pro Xtra Credit Card"):
  // the smallest block that holds the whole offer goes.
  function hidePromo() {
    var found = document.evaluate("//body//text()[contains(.,'Pro Xtra Credit') or contains(.,'qualifying purchase upon')]", document, null, 7, null);
    for (var i = 0; i < found.snapshotLength; i++) {
      var e = found.snapshotItem(i).parentElement;
      if (!e || e.closest('#' + ID + ',script,style,noscript,[data-component^="header" i]')) continue;
      var block = e;
      for (var up = 0; up < 6 && block.parentElement && block.parentElement !== document.body; up++) {
        var parent = block.parentElement, t = (parent.textContent || '').replace(/\s+/g, ' ').trim();
        if (t.length > 260 || parent.contains(document.getElementById(ID)) || parent.querySelector('h1,button:not([aria-label*="nfo"])')) break;
        block = parent;
      }
      block.style.setProperty('display', 'none', 'important');
    }
  }

  // The price of the item: the first price block of the page, as "$69.67" or "$248.00/bundle".
  function findPrice() {
    var blocks = document.querySelectorAll('[data-component^="price:Price"]');
    for (var i = 0; i < blocks.length; i++) {
      if (blocks[i].closest('#' + ID)) continue;
      var m = (blocks[i].textContent || '').match(/\$\s?[\d,]+(?:\.\d{2})?(?:\s*\/\s*[A-Za-z]+)?/);
      if (m) return { text: m[0].replace(/\s+/g, ''), block: blocks[i] };
    }
    return null;
  }

  // The child of the page's tall container that holds the spot, so a sticky card has the whole
  // page to stay in.
  function stickyAnchor(spot) {
    var tall = document.documentElement.scrollHeight * 0.8;
    for (var up = 0; up < 12; up++) {
      var parent = spot.parentElement;
      if (!parent || parent === document.body) break;
      var style = getComputedStyle(parent), display = style.display;
      // Never become one cell of a row or grid, where the card would be squeezed.
      var row = (display.indexOf('flex') >= 0 && style.flexDirection.indexOf('row') === 0)
        || display.indexOf('grid') >= 0 || display.indexOf('inline') === 0;
      if (row || parent.getBoundingClientRect().height < tall) spot = parent;
      else break;
    }
    return spot;
  }

  function fill(box, numbers) {
    while (box.firstChild) box.removeChild(box.firstChild);

    // The store SKU, or else the special order SKU.
    var sku = plainSku(numbers.sku), label = 'SKU';
    if (!sku) {
      sku = plainSku(numbers.soSku);
      label = 'SO SKU';
    }

    // The store at the top left and the stars at the top right.
    if (numbers.store || numbers.zip || numbers.crumbs) {
      var top = el('div', 'flex:1 1 100%;min-width:0;display:flex;align-items:center;justify-content:space-between;gap:8px;');
      // "Pickup at Costa Mesa | 92626": each part presses the page's own link.
      var left2 = el('div', 'flex:0 1 auto;min-width:0;display:flex;align-items:center;gap:6px;font-size:13px;font-weight:700;'
        + 'white-space:nowrap;overflow:hidden;');
      var place = el('div', 'min-width:0;overflow:hidden;text-overflow:ellipsis;color:#f96302;text-decoration:underline;', numbers.store || '');
      place.addEventListener('click', function () { var l = storeLink(); if (l) l.click(); });
      left2.appendChild(place);
      if (numbers.zip) {
        left2.appendChild(el('div', 'flex:0 0 auto;color:' + GREY + ';', '|'));
        var zip = el('div', 'flex:0 0 auto;color:#f96302;text-decoration:underline;', numbers.zip);
        zip.addEventListener('click', function () { var l = zipLink(); if (l) l.click(); });
        left2.appendChild(zip);
      }
      top.appendChild(left2);
      if (numbers.crumbs) {
        var crumb = el('div', 'flex:1 1 0;min-width:0;font-size:11px;line-height:1.2;color:' + GREY + ';white-space:normal;overflow-wrap:anywhere;text-align:right;', numbers.crumbs);
        crumb.addEventListener('click', function () { var l = crumbLinks[crumbLinks.length - 1]; if (l) l.click(); });
        top.appendChild(crumb);
      }
      box.appendChild(top);
    }

    // Picture and numbers in one block, the barcode beside it or, on a narrow screen, below it.
    var left = el('div', 'display:flex;align-items:center;gap:10px;flex:1 1 190px;min-width:0;');
    if (numbers.img) {
      var thumb = el('img', 'flex:0 0 auto;width:64px;height:64px;object-fit:contain;background:#fff;border-radius:6px;');
      thumb.src = numbers.img;
      thumb.alt = '';
      thumb.addEventListener('click', toggleGallery);
      left.appendChild(thumb);
    }

    var text = el('div', 'flex:1 1 0;min-width:0;');
    var caption = 'font-size:11px;line-height:1.2;letter-spacing:.06em;text-transform:uppercase;color:' + GREY + ';';
    var large = 'font-size:22px;line-height:1.2;font-weight:700;overflow-wrap:anywhere;';
    var small = 'font-size:12px;line-height:1.4;color:' + GREY + ';overflow-wrap:anywhere;';
    // The item's title first, also on items without a SKU such as bundles.
    if (numbers.title) {
      text.appendChild(el('div', 'font-size:13px;line-height:1.25;font-weight:700;margin-bottom:3px;display:-webkit-box;'
        + '-webkit-line-clamp:3;-webkit-box-orient:vertical;overflow:hidden;', numbers.title));
    }
    if (sku) {
      text.appendChild(el('div', large + 'margin-bottom:4px;', (label === 'SO SKU' ? 'SO ' : '') + sku));
      if (numbers.internet) text.appendChild(el('div', small, 'Internet # ' + numbers.internet));
    } else if (numbers.internet) {
      text.appendChild(el('div', caption, 'Internet #'));
      text.appendChild(el('div', large + 'margin-bottom:4px;', numbers.internet));
    }
    if (numbers.model) text.appendChild(el('div', small, 'Model # ' + numbers.model));
    if (numbers.upc) text.appendChild(el('div', small, 'UPC ' + numbers.upc));
    left.appendChild(text);
    box.appendChild(left);

    // The items of a bundle, once their Product Details have been opened.
    var ids = numbers.items ? Object.keys(numbers.items) : [];
    if (ids.length) {
      var list = el('div', 'flex:1 1 100%;border-top:1px solid #ddd;padding-top:6px;');
      list.appendChild(el('div', caption, 'In this bundle'));
      for (var n = 0; n < ids.length; n++) {
        var item = numbers.items[ids[n]], itemSku = plainSku(item.sku) || plainSku(item.soSku);
        var row = el('div', 'display:flex;flex-wrap:wrap;align-items:center;gap:6px 10px;padding:6px 0;'
          + (n ? 'border-top:1px solid #e4e4e4;' : ''));
        if (item.img) {
          var pic = el('img', 'flex:0 0 auto;width:48px;height:48px;object-fit:contain;background:#fff;border-radius:6px;');
          pic.src = item.img;
          pic.alt = '';
          row.appendChild(pic);
        }
        var info = el('div', 'flex:1 1 110px;min-width:0;');
        info.appendChild(el('div', 'font-size:18px;line-height:1.2;font-weight:700;overflow-wrap:anywhere;',
          itemSku || ('Internet # ' + ids[n])));
        if (item.model) info.appendChild(el('div', small, 'Model # ' + item.model));
        row.appendChild(info);
        var itemBits = itemSku ? code128(itemSku) : null;
        if (itemBits) {
          var frame = el('div', 'flex:0 0 auto;margin-left:auto;background:#fff;border-radius:6px;padding:4px 0;');
          frame.appendChild(barcodeSvg(itemBits, 150));
          row.appendChild(frame);
        }
        list.appendChild(row);
      }
      box.appendChild(list);
    }

    var bits = sku ? code128(sku) : null;
    if (!bits && !numbers.price && !numbers.stock && !numbers.delivery) return;
    // Price above the barcode.
    var right = el('div', 'flex:0 0 auto;margin-left:auto;display:flex;flex-direction:column;align-items:stretch;gap:6px;');
    if (numbers.price) {
      right.appendChild(el('div', 'font-size:22px;line-height:1.1;font-weight:700;text-align:center;color:#c8102e;', numbers.price));
    }
    if (bits) {
      var panel = el('div', 'background:#fff;border-radius:6px;padding:6px 0;');
      panel.appendChild(barcodeSvg(bits));
      right.appendChild(panel);
    }
    // In stock below the barcode.
    if (numbers.stock) {
      right.appendChild(el('div', 'font-size:15px;line-height:1.2;font-weight:700;text-align:center;color:#2e7d32;', numbers.stock));
    }
    // Delivery below that, e.g. "56 TOMORROW".
    if (numbers.delivery) {
      right.appendChild(el('div', 'font-size:15px;line-height:1.2;font-weight:700;text-align:center;color:#1565c0;', numbers.delivery));
    }
    box.appendChild(right);
  }

  var galleryOpen = false, lastKey = '', lastPid = '';

  function toggleGallery() {
    galleryOpen = !galleryOpen;
    document.documentElement.classList.toggle('hdgenie-nogallery', !galleryOpen);
    if (galleryOpen) {
      var gallery = document.querySelector('[data-component*="MediaGallery"]');
      if (gallery && gallery.scrollIntoView) gallery.scrollIntoView({ block: 'center' });
    }
  }

  // Nothing to see in it: no text, no picture or control, no border or background.
  var blanked = [];
  function blank(e) {
    if (!e || e.nodeType !== 1) return false;
    if ((e.textContent || '').replace(/\s+/g, '') !== '') return false;
    if (e.querySelector('img,svg,input,button,canvas,video,picture,iframe,select,textarea,hr,[data-component*="MediaGallery"]')) return false;
    var cs = getComputedStyle(e);
    if (parseFloat(cs.borderTopWidth) > 0 || parseFloat(cs.borderBottomWidth) > 0) return false;
    return cs.backgroundColor === 'rgba(0, 0, 0, 0)' || cs.backgroundColor === 'transparent';
  }

  // Blank space right under the card goes: empty blocks after it, and empty blocks leading the next ones.
  function trimLeading(node) {
    var kids = node.children;
    for (var i = 0; i < kids.length; i++) {
      var kid = kids[i];
      if (/^(SCRIPT|STYLE|NOSCRIPT|LINK)$/.test(kid.tagName) || getComputedStyle(kid).display === 'none') continue;
      if (blank(kid)) { kid.style.setProperty('display', 'none', 'important'); blanked.push(kid); continue; }
      if (kid.children.length && !kid.querySelector('[data-component*="MediaGallery"]')) trimLeading(kid);
      return;
    }
  }

  function trimGap(box) {
    // Blocks that were blank but have been filled since come back.
    for (var b = blanked.length - 1; b >= 0; b--) {
      if (!blank(blanked[b])) { blanked[b].style.removeProperty('display'); blanked.splice(b, 1); }
    }
    var node = box;
    for (var up = 0; node && up < 6 && node !== document.body; up++, node = node.parentElement) {
      var next = node.nextElementSibling;
      while (next) {
        if (!/^(SCRIPT|STYLE|NOSCRIPT|LINK)$/.test(next.tagName) && getComputedStyle(next).display !== 'none') {
          if (blank(next)) { next.style.setProperty('display', 'none', 'important'); blanked.push(next); }
          else { trimLeading(next); return; }
        }
        next = next.nextElementSibling;
      }
    }
  }

  // A wrapper whose contents were all hidden would still hold its margins and heights: it goes too,
  // so what is left moves up under the card.
  function collapseEmpty(box) {
    var gone = document.querySelectorAll('[style*="display: none"],[data-component*="ProductDetailsBadge"],[data-component*="ProductDetailsBrandCollection"],'
      + '[data-component*="CountdownTimer"],[data-component^="product-info-bar"],[data-component^="sponsored-content"],[data-component*="ProductDetailsRatings"],'
      + '[data-component*="MediaGallery"]');
    for (var i = 0; i < gone.length; i++) {
      var node = gone[i];
      if (node.closest('#' + ID) || getComputedStyle(node).display !== 'none') continue;
      for (var up = 0; up < 8; up++) {
        var parent = node.parentElement;
        if (!parent || parent === document.body || parent === document.documentElement || parent.contains(box)) break;
        // The picture gallery comes back when the card's picture is tapped, so its wrappers stay.
        if (parent.querySelector('[data-component*="MediaGallery"]')) break;
        var empty = true;
        for (var c = 0; c < parent.childNodes.length && empty; c++) {
          var child = parent.childNodes[c];
          if (child === node) continue;
          if (child.nodeType === 3) { if (/\S/.test(child.nodeValue)) empty = false; }
          else if (child.nodeType === 1 && !/^(SCRIPT|STYLE|NOSCRIPT|LINK)$/.test(child.tagName)
              && getComputedStyle(child).display !== 'none' && !blank(child)) empty = false;
        }
        if (!empty) break;
        parent.style.setProperty('display', 'none', 'important');
        node = parent;
      }
    }
  }

  // What was learned about each item. The page draws its sections lazily and may take the line
  // with the numbers away again, so a number once found is kept and never replaced by less.
  var known = {}, bays = {};

  function sync() {
    timer = 0;
    addStyle();
    var box = document.getElementById(ID), bay = null;
    var lines = findLines(), fresh = {}, i;
    // A line that prints a store SKU is read first.
    lines.sort(function (a, b) {
      return (/SKU #/.test(b.textContent) ? 1 : 0) - (/SKU #/.test(a.textContent) ? 1 : 0);
    });
    // On a bundle, the Product Details of each item print that item's own numbers. Those lines are
    // kept apart from the bundle's own, by their Internet #.
    var pid = pageId(), parts = [];
    // Another style or size was chosen: the page moved to the other item without a new load, and its
    // old numbers linger. A fresh load of the new address starts the card clean.
    if (pid && lastPid && pid !== lastPid) {
      lastPid = pid;
      document.documentElement.classList.add('hdgenie-hide');
      try { location.reload(); } catch (e) { /* ignored */ }
      return;
    }
    if (pid) lastPid = pid;
    for (i = 0; i < lines.length; i++) {
      var r = read(lines[i]);
      if (pid && r.internet && r.internet !== pid) { r.line = lines[i]; parts.push(r); }
      else merge(fresh, r);
    }
    var key = pid || fresh.internet || '';
    if (key !== lastKey) {
      lastKey = key;
      galleryOpen = false;
    }
    var numbers = key ? (known[key] || (known[key] = {})) : fresh;
    merge(numbers, fresh);
    for (i = 0; i < parts.length; i++) {
      numbers.items = numbers.items || {};
      var item = numbers.items[parts[i].internet] || (numbers.items[parts[i].internet] = {});
      merge(item, parts[i]);
      // The picture shown with these numbers: it changes with the item chosen in Product Details.
      var picture = itemImage(parts[i].line);
      if (picture) item.img = picture;
    }
    if (!numbers.internet && !numbers.sku && !numbers.soSku && !(pid && document.querySelector('h1'))) {
      if (box) box.remove();
      document.documentElement.classList.remove('hdgenie-nogallery');
      return;
    }
    if (numbers.internet && !numbers.sku) {
      var extra = lookup(numbers.internet);
      if (extra) merge(numbers, extra);
    }
    var img = findImage();
    if (img) numbers.img = img;

    if (!box || !box.isConnected) {
      var spot = findSpot();
      if (!spot || !spot.parentElement) return;
      spot = stickyAnchor(spot);
      // Sticky: the card stays at the top of the screen while the page scrolls.
      box = el('div', 'position:sticky;top:0;z-index:2147483000;width:100%;flex-shrink:0;min-width:0;display:flex;flex-wrap:wrap;align-items:center;gap:10px 12px;'
        + 'box-sizing:border-box;margin:0 0 8px;padding:10px 12px;background:#f5f5f5;border-bottom:1px solid #ddd;'
        + 'box-shadow:0 2px 6px rgba(0,0,0,.15);color:#222;text-align:left;user-select:text;-webkit-user-select:text;');
      box.id = ID;
      spot.parentElement.insertBefore(box, spot);
      bay = null;
    }

    // The page grew after the card was placed: move it up to a container that spans the page, so it stays put.
    if (box.parentElement && box.parentElement !== document.body
        && box.parentElement.getBoundingClientRect().height < document.documentElement.scrollHeight * 0.8) {
      var higher = stickyAnchor(box);
      if (higher !== box && higher.parentElement) higher.parentElement.insertBefore(box, higher);
    }

    // The page's own line above the title repeats the card and wraps badly beside the breadcrumb.
    var title = document.querySelector('h1');
    for (i = 0; title && i < lines.length; i++) {
      if ((lines[i].compareDocumentPosition(title) & 4) && lines[i].style.display !== 'none') {
        lines[i].style.setProperty('display', 'none', 'important');
      }
    }
    hideExtras();
    // The big pictures stay hidden until the one in the card is tapped.
    document.documentElement.classList.toggle('hdgenie-nogallery', !!numbers.img && !galleryOpen);

    // The price moves into the card, and the page's own copy is hidden.
    var heading = document.querySelector('h1');
    if (heading && !heading.closest('#' + ID)) {
      var name = (heading.textContent || '').replace(/\s+/g, ' ').trim();
      if (name) {
        numbers.title = name;
        // Moved into the card, so the page's own title goes.
        var own = heading.closest('[data-component*="ProductDetailsTitle"]') || heading;
        own.style.setProperty('display', 'none', 'important');
      }
    }
    var store = readStore();
    if (store) numbers.store = store;
    var zip = readZip();
    if (zip) numbers.zip = zip;
    if (readNearby()) numbers.nearby = true;
    var rating = readRating();
    if (rating) numbers.rating = rating.value;
    var crumbs = readCrumbs();
    if (crumbs) numbers.crumbs = crumbs;
    var stock = findStock();
    var delivery = readTiles();
    if (delivery) numbers.delivery = delivery;
    hideMapLinks();
    // Delivery Details, the checkout box and the rest of the tiles go once the card holds what they said.
    if (numbers.store) {
      var tiles = document.querySelector('[data-component^="fulfillment:FulfillmentTiles"]');
      if (tiles) tiles.style.setProperty('display', 'none', 'important');
    }
    if (stock) numbers.stock = stock;
    var price = findPrice();
    if (price) {
      numbers.price = price.text;
      price.block.style.setProperty('display', 'none', 'important');
    }

    var stamp = JSON.stringify(numbers);
    // The card is drawn, so the page can be shown.
    if (!window.__hdgenieReady) setTimeout(reveal, 120);
    if (box.getAttribute('data-key') !== stamp) {
      box.setAttribute('data-key', stamp);
      fill(box, numbers);
      bay = null;
    }

    // The bay, right under the card. It is known once the store's stock has loaded.
    var place = findBay();
    if (place) {
      bays[key || '_'] = place.text;
      // The page's own copy repeats the card; hidden when it holds nothing else.
      for (var b = 0; b < place.els.length; b++) place.els[b].style.setProperty('display', 'none', 'important');
    }
    var where = bays[key || '_'];
    bay = box.querySelector('#' + ID + '-bay');
    var version = (where || '') + '|' + (numbers.nearby ? 1 : 0);
    if (where || numbers.nearby) {
      if (!bay || bay.getAttribute('data-v') !== version) {
        if (bay) bay.remove();
        // The bay on the left, and "Check Nearby" on the right.
        bay = el('div', 'flex:1 1 100%;box-sizing:border-box;display:flex;align-items:center;gap:10px;padding:6px 10px;'
          + 'background:#fff1e6;border-left:4px solid #f96302;border-radius:6px;font-size:15px;font-weight:700;');
        bay.id = ID + '-bay';
        bay.setAttribute('data-v', version);
        bay.appendChild(el('div', 'flex:1 1 auto;min-width:0;', where || ''));
        if (numbers.nearby) {
          var near = el('div', 'flex:0 0 auto;margin-left:auto;font-size:13px;color:#f96302;text-decoration:underline;', 'Check Nearby');
          near.addEventListener('click', function () { var l = nearbyLink(); if (l) l.click(); });
          bay.appendChild(near);
        }
        box.appendChild(bay);
      }
    } else if (bay) {
      bay.remove();
    }

    // The tabs for the page's sections, last in the card.
    var found = sectionsFound(), tabKey = found.join(',') + '|' + (numbers.rating || '');
    var tabs = box.querySelector('#' + ID + '-tabs');
    if (tabs && tabs.getAttribute('data-k') !== tabKey) { tabs.remove(); tabs = null; }
    if (!tabs && found.length) {
      tabs = el('div', 'flex:1 1 100%;display:flex;gap:6px;');
      tabs.id = ID + '-tabs';
      tabs.setAttribute('data-k', tabKey);
      found.forEach(function (idx) {
        var tab = el('div', 'flex:1 1 0;text-align:center;padding:7px 2px;background:#fff;border:1px solid #d9d9d9;border-radius:6px;'
          + 'font-size:13px;font-weight:700;color:#333;', SECTIONS[idx][0]);
        if (idx === 3 && numbers.rating) {
          var filled = Math.max(0, Math.min(5, Math.round(numbers.rating)));
          tab.appendChild(el('div', 'font-size:11px;line-height:1;color:#f96302;margin-top:2px;', new Array(filled + 1).join('\u2605') + new Array(6 - filled).join('\u2606')));
        }
        tab.addEventListener('click', function () { openSection(idx, box); });
        tabs.appendChild(tab);
      });
    }
    if (tabs && box.lastChild !== tabs) box.appendChild(tabs);

    collapseEmpty(box);
    trimGap(box);

    // While one of the page's windows (the store choice, say) is open, the card steps aside.
    box.style.display = modalOpen() ? 'none' : 'flex';
  }

  // True while a dialog or drawer of the page is open, or the page's scrolling is locked for one.
  function modalOpen() {
    var dialogs = document.querySelectorAll('[role="dialog"],[aria-modal="true"]');
    for (var i = 0; i < dialogs.length; i++) {
      var d = dialogs[i];
      if (d.closest('#' + ID)) continue;
      var rect = d.getBoundingClientRect();
      if (rect.width > 40 && rect.height > 40 && getComputedStyle(d).visibility !== 'hidden') return true;
    }
    return document.body && getComputedStyle(document.body).overflow === 'hidden';
  }

  // Shows the page again; it was hidden when the load started, so it does not flash while it is changed.
  function reveal() {
    document.documentElement.classList.remove('hdgenie-hide');
    window.__hdgenieReady = 1;
    clearTimeout(window.__hdgenieHideT);
  }

  function later() {
    if (!timer) timer = setTimeout(sync, 150);
  }

  // The page changes address without a load when another style is chosen. Caught at that moment, the
  // page is hidden and loaded afresh before the new item is drawn, so the old and the new never show.
  ['pushState', 'replaceState'].forEach(function (name) {
    var original = history[name];
    if (!original || original.__hdgenie) return;
    var wrapped = function () {
      var result = original.apply(this, arguments);
      try {
        var now = pageId();
        if (now && lastPid && now !== lastPid) {
          lastPid = now;
          document.documentElement.classList.add('hdgenie-hide');
          location.reload();
        }
      } catch (e) { /* ignored */ }
      return result;
    };
    wrapped.__hdgenie = true;
    history[name] = wrapped;
  });

  new MutationObserver(later).observe(document.documentElement, { childList: true, subtree: true, characterData: true });
  later();
  // No card by then: not an item page, or an item without numbers.
  setTimeout(reveal, 2500);
})();
