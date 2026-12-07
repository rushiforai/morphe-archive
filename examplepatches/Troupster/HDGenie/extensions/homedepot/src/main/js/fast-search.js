// Source of the script in FastSearchPageScript.java. After changing it, run:
//   python3 scripts/embed_js.py
//
// The search results, drawn from the site's data service instead of the site's own page.
// window.HDG = { keyword: the words searched (as in the address), url: the address, cookies: the site's cookies }.
(function () {
  var cfg = window.HDG || {};
  var GREY = '#666', ORANGE = '#f96302';
  // The page and its rows: a soft off-white, easier on the eyes than plain white.
  var PAPER = '#f1eee8';
  var API = '/federation-gateway/graphql';
  var PAGE = 24;
  var done = false;

  function el(tag, css, text) {
    var node = document.createElement(tag);
    if (css) node.style.cssText = css;
    if (text != null) node.textContent = text;
    return node;
  }

  // A house that leads to the app's home screen; the app routes the home address there itself.
  function homeLink() {
    var link = el('a', 'flex:0 0 auto;display:flex;align-items:center;justify-content:center;width:30px;height:30px;'
      + 'margin:-4px 0;background:#fff;border:1px solid #d9d9d9;border-radius:50%;');
    link.href = 'https://www.homedepot.com/';
    link.setAttribute('aria-label', 'Home');
    // The standalone app goes to its own start screen.
    link.addEventListener('click', function (e) {
      try {
        if (window.HDGenieApp && window.HDGenieApp.home) { e.preventDefault(); window.HDGenieApp.home(); }
      } catch (x) { /* the plain link */ }
    });
    var ns = 'http://www.w3.org/2000/svg', svg = document.createElementNS(ns, 'svg'), path = document.createElementNS(ns, 'path');
    svg.setAttribute('viewBox', '0 0 24 24');
    svg.setAttribute('width', '18');
    svg.setAttribute('height', '18');
    path.setAttribute('d', 'M3 11L12 3l9 8v10h-6v-7h-6v7H3z');
    path.setAttribute('fill', 'none');
    path.setAttribute('stroke', ORANGE);
    path.setAttribute('stroke-width', '2');
    path.setAttribute('stroke-linejoin', 'round');
    svg.appendChild(path);
    link.appendChild(svg);
    return link;
  }

  // Code 128 symbols 0-105 as bar and space widths, six digits each.
  var C128 = '212222222122222221121223121322131222122213122312132212221213221312231212112232122132122231113222123122123221223211221132221231213212223112312131311222321122321221312212322112322211212123212321232121111323131123131321112313132113132311211313231113231311112133112331132131113123113321133121313121211331231131213113213311213131311123311321331121312113312311332111314111221411431111111224111422121124121421141122141221112214112412122114122411142112142211241211221114413111241112134111111242121142121241114212124112124211411212421112421211212141214121412121111143111341131141114113114311411113411311113141114131311141411131211412211214211232';
  var C128_STOP = '2331112';
  function widthsToBits(widths) {
    var bits = '';
    for (var i = 0; i < widths.length; i++) bits += new Array(+widths[i] + 1).join(i % 2 ? '0' : '1');
    return bits;
  }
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

  function cookie(name) {
    var all = String(cfg.cookies || '') + ';' + (document.cookie || ''), parts = all.split(';');
    for (var i = 0; i < parts.length; i++) {
      var at = parts[i].indexOf('=');
      if (at > 0 && parts[i].slice(0, at).trim() === name) return parts[i].slice(at + 1).trim();
    }
    return '';
  }
  function decode(text) {
    try { return decodeURIComponent(text); } catch (e) { return text; }
  }
  // The store and zip code the app is set to, from the site's cookies.
  function place() {
    var out = { store: '', name: '', zip: '' };
    try {
      var raw = cookie('THD_LOCALIZER');
      if (raw) {
        var data = JSON.parse(decode(raw));
        var parts = String(data.THD_LOCSTORE || '').split('+');
        if (/^\d{3,5}$/.test(parts[0])) {
          out.store = parts[0];
          out.name = (parts[1] || '').split(' - ')[0].trim();
        }
        if (/^\d{5}$/.test(String(data.THD_STRFINDERZIP || ''))) out.zip = String(data.THD_STRFINDERZIP);
      }
    } catch (e) { /* the plain cookies below are tried */ }
    if (!out.store) {
      var plain = decode(cookie('THD_LOCSTORE') || cookie('THD-LOC-STORE')).split('+')[0];
      if (/^\d{3,5}$/.test(plain)) out.store = plain;
    }
    var zip = decode(cookie('DELIVERY_ZIP'));
    if (/^\d{5}$/.test(zip)) out.zip = zip;
    return out;
  }

  function unpack(text) {
    text = String(text || '');
    for (var i = 0; i < 2 && /%[0-9a-f]{2}/i.test(text); i++) text = decode(text);
    return text.replace(/\+/g, ' ').replace(/\s+/g, ' ').trim();
  }

  // What the address asks for: words (/s/words), or a category the site sent a search to
  // (/b/Name/N-code?searchRedirect=words). The code after "N-" is what the data service takes.
  function target(address) {
    var out = { keyword: '', nav: '', title: '' };
    address = String(address || '');
    var words = address.match(/^(?:https?:\/\/[^\/]+)?\/s\/([^\/?#]+)/);
    var category = address.match(/^(?:https?:\/\/[^\/]+)?\/b\/(?:[^?#]*?\/)?N-([A-Za-z0-9]+)/);
    if (words) {
      out.keyword = unpack(words[1]);
      out.title = out.keyword;
    } else if (category) {
      out.nav = category[1];
      var from = address.match(/[?&]searchRedirect=([^&#]*)/);
      out.title = from ? unpack(from[1]) : '';
    } else if (cfg.keyword) {
      out.keyword = unpack(cfg.keyword);
      out.title = out.keyword;
    }
    return out;
  }

  // The site's own results page, for sorting and filters.
  function full(replace) {
    var url = String(cfg.url || location.href).split('#')[0];
    url += (url.indexOf('?') < 0 ? '?' : '&') + 'hdgfull=1';
    try {
      if (window.HDGenieApp && window.HDGenieApp.full) { window.HDGenieApp.full(); return; }
    } catch (e) { /* the plain way below */ }
    if (replace) location.replace(url); else location.href = url;
  }
  // Something failed: the reason is shown for a moment, then the site's own page opens.
  function giveUp(reason) {
    if (done) return;
    done = true;
    try {
      document.body.textContent = '';
      document.body.appendChild(el('div', 'padding:24px 14px;font-size:14px;line-height:1.5;color:' + GREY + ';text-align:center;',
        'HDGenie could not load this (' + (reason || 'unknown') + ').' + (cfg.standalone ? '' : ' Opening the full page\u2026')));
      // The standalone app has no site page to fall back to: the reason stays, with a way home.
      if (cfg.standalone) {
        var again = el('div', 'margin:0 14px;padding:11px;text-align:center;border:2px solid ' + ORANGE + ';border-radius:6px;'
          + 'font-size:15px;font-weight:700;color:' + ORANGE + ';', 'Back to search');
        again.addEventListener('click', function () { try { window.HDGenieApp.home(); } catch (x) { /* ignored */ } });
        document.body.appendChild(again);
        return;
      }
    } catch (e) { /* ignored */ }
    setTimeout(function () { full(true); }, 2500);
  }

  function ask(name, query, variables) {
    return fetch(API + '?opname=' + name, {
      method: 'POST',
      credentials: 'include',
      headers: { 'content-type': 'application/json', 'x-experience-name': 'general-merchandise' },
      body: JSON.stringify({ operationName: name, variables: variables, query: query })
    }).then(function (reply) {
      if (!reply.ok) throw new Error('HTTP ' + reply.status);
      return reply.json();
    }).then(function (json) {
      if (!json || !json.data) throw new Error('no data');
      return json.data;
    });
  }

  var SEARCH = 'query searchModel($keyword:String,$navParam:String,$storeId:String,$zipCode:String,$startIndex:Int,$pageSize:Int,$orderBy:ProductSort){'
    + 'searchModel(keyword:$keyword,navParam:$navParam,storeId:$storeId){metadata{searchRedirect} '
    + 'dimensions{label refinements{label refinementKey recordCount selected url}} '
    + 'taxonomy{breadCrumbs{label}} searchReport{totalProducts keyword correctedKeyword} '
    + 'products(startIndex:$startIndex,pageSize:$pageSize,orderBy:$orderBy){itemId '
    + 'identifiers{storeSkuNumber specialOrderSku productLabel brandName modelNumber upc canonicalUrl} '
    + 'pricing(storeId:$storeId){value original unitOfMeasure promotion{savingsCenter}} media{images{url}} '
    + 'reviews{ratingsReviews{averageRating}} '
    + 'fulfillment(storeId:$storeId,zipCode:$zipCode){fulfillmentOptions{type services{type deliveryTimeline deliveryDates{startDate endDate} '
    + 'locations{isAnchor inventory{quantity}}}}}}}}';
  var BAY = 'query AisleBayInformationModel($storeSkuIds:[String!],$storeId:String!,$isPrimary:String!){'
    + 'aislebay(storeSkuIds:$storeSkuIds,storeId:$storeId,isPrimary:$isPrimary){storeSkus{storeSkuId '
    + 'aisleBayInfo{primaryLocation invLocDescFriendly bay aisle}}}}';

  var DETAILS = 'query product($itemId:String!,$storeId:String){product(itemId:$itemId){itemId details{description highlights additionalResources{infoAndGuides{name url}}} '
    + 'bundleSpecificationDetails(storeId:$storeId){type components{id defaultProductId quantity}} '
    + 'specificationGroup{specTitle specifications{specName specValue}}}}';
  var PART = '{itemId identifiers{storeSkuNumber specialOrderSku productLabel brandName modelNumber} '
    + 'pricing(storeId:$storeId){value unitOfMeasure} media{images{url}} '
    + 'fulfillment(storeId:$storeId,zipCode:$zipCode){fulfillmentOptions{type services{type deliveryTimeline '
    + 'deliveryDates{startDate endDate} locations{isAnchor inventory{quantity}}}}}}';

  // The items of a set or combo, each with its own SKU, barcode, stock and bay.
  function parts(components, into) {
    var wanted = [];
    for (var i = 0; i < components.length && wanted.length < 12; i++) {
      var id = String(components[i].defaultProductId || '');
      if (/^\d{6,12}$/.test(id)) wanted.push({ id: id, count: +components[i].quantity || 1 });
    }
    var holder = itemList('In this set', wanted);
    if (holder) into.insertBefore(holder, into.firstChild);
  }

  var DEALS = 'query promotionProducts($itemId:String!){promotionProducts(itemId:$itemId){promotions{promotionId experienceTag '
    + 'subExperienceTag description{shortDesc longDesc} dates{start end} eligibilityCriteria{itemGroup minPurchaseQuantity itemIds} '
    + 'reward{tiers{minPurchaseQuantity rewardPercent rewardAmountPerItem rewardFixedPrice}}}}}';

  // The item's deals (buy one get one free and the like): what the deal says, and the items on its
  // other side, each with SKU, barcode, price, stock and bay.
  function deals(item, into) {
    ask('promotionProducts', DEALS, { itemId: String(item) }).then(function (data) {
      var found = (data.promotionProducts && data.promotionProducts.promotions) || [];
      for (var p = found.length - 1; p >= 0; p--) {
        var deal = found[p], text = (deal.description && (deal.description.shortDesc || deal.description.longDesc)) || '';
        if (!text) continue;
        var card = el('div', 'margin:0 0 10px;padding:8px 10px;background:#fff8e1;border-left:4px solid #f9a825;border-radius:6px;');
        card.appendChild(el('div', 'font-size:14px;font-weight:700;line-height:1.3;', text));
        if (deal.dates && deal.dates.end) card.appendChild(el('div', 'font-size:12px;color:' + GREY + ';', 'Through ' + deal.dates.end));
        // The side this item is not on: bought items get the free ones listed, and the other way round.
        var groups = deal.eligibilityCriteria || [], mine = '', other = null;
        for (var g = 0; g < groups.length; g++) {
          if ((groups[g].itemIds || []).indexOf(String(item)) >= 0) mine = String(groups[g].itemGroup || '');
        }
        for (g = 0; g < groups.length; g++) {
          if (String(groups[g].itemGroup || '') !== mine && (groups[g].itemIds || []).length) other = groups[g];
        }
        if (other) {
          var wanted = [];
          for (var i = 0; i < other.itemIds.length && wanted.length < 16; i++) {
            if (/^\d{6,12}$/.test(String(other.itemIds[i]))) wanted.push({ id: String(other.itemIds[i]), count: 1 });
          }
          var free = /^TGT/i.test(String(other.itemGroup || ''));
          var listed = itemList((free ? 'Choose from' : 'With the purchase of') + (other.itemIds.length > wanted.length ? ' (first ' + wanted.length + ' of ' + other.itemIds.length + ')' : ''), wanted);
          if (listed) { listed.style.margin = '8px 0 0'; card.appendChild(listed); }
        }
        into.insertBefore(card, into.firstChild);
      }
    }).catch(function () { /* no deals shown */ });
  }

  // A titled list of items, fetched in one request: picture, name, SKU, barcode, price, stock and bay.
  function itemList(title, wanted) {
    if (!wanted.length) return null;
    var holder = el('div', 'margin:0 0 10px;');
    holder.appendChild(el('div', 'font-size:12px;font-weight:700;color:' + GREY + ';margin:2px 0 4px;text-transform:uppercase;letter-spacing:.04em;',
      title));
    var wait = el('div', 'font-size:13px;color:' + GREY + ';', 'Loading the items\u2026');
    holder.appendChild(wait);
    // One request for all of them, each under its own name.
    var query = 'query product($storeId:String,$zipCode:String){';
    for (var w = 0; w < wanted.length; w++) query += 'p' + w + ':product(itemId:"' + wanted[w].id + '")' + PART + ' ';
    ask('product', query + '}', { storeId: where.store, zipCode: where.zip || null }).then(function (data) {
      wait.remove();
      var skus = [];
      for (var n = 0; n < wanted.length; n++) {
        var item = data['p' + n];
        if (!item) continue;
        var ids = item.identifiers || {}, state = stockOf(item);
        var sku = String(ids.storeSkuNumber || ids.specialOrderSku || '').replace(/\D/g, '');
        var row = el('div', 'display:flex;flex-wrap:wrap;align-items:center;gap:6px 10px;padding:8px;margin-top:6px;background:#fff;border-radius:6px;');
        var images = (item.media && item.media.images) || [];
        if (images.length && images[0].url) {
          var img = el('img', 'flex:0 0 auto;width:48px;height:48px;object-fit:contain;');
          img.alt = '';
          img.src = images[0].url.replace('<SIZE>', '100');
          row.appendChild(img);
        }
        var text = el('div', 'flex:1 1 120px;min-width:0;');
        text.appendChild(el('div', 'font-size:12px;line-height:1.25;font-weight:700;display:-webkit-box;-webkit-line-clamp:2;'
          + '-webkit-box-orient:vertical;overflow:hidden;', (wanted[n].count > 1 ? wanted[n].count + ' \u00d7 ' : '') + (ids.productLabel || '')));
        text.appendChild(el('div', 'font-size:17px;line-height:1.25;font-weight:700;', sku || ('Internet # ' + item.itemId)));
        if (ids.modelNumber) text.appendChild(el('div', 'font-size:12px;color:' + GREY + ';overflow-wrap:anywhere;', 'Model # ' + ids.modelNumber));
        var bay = el('div', 'display:none;margin-top:3px;padding:2px 6px;background:#fff1e6;border-left:3px solid ' + ORANGE + ';'
          + 'border-radius:4px;font-size:13px;font-weight:700;width:fit-content;');
        if (sku) {
          bay.setAttribute('data-sku', sku);
          if (bays[sku]) { bay.textContent = bays[sku]; bay.style.display = 'block'; }
        }
        text.appendChild(bay);
        row.appendChild(text);
        var side = el('div', 'flex:0 0 auto;margin-left:auto;text-align:center;');
        var bits = sku ? code128(sku) : null;
        if (bits) side.appendChild(barcodeSvg(bits, 150));
        var price = item.pricing && item.pricing.value;
        var status = 'font-size:13px;line-height:1.3;font-weight:700;';
        if (price != null) side.appendChild(el('div', status + 'color:#c8102e;', '$' + (+price).toFixed(2)));
        side.appendChild(el('div', status + 'color:' + (state.stock ? '#2e7d32' : '#c8102e') + ';', state.stock || 'Not in stock'));
        row.appendChild(side);
        holder.appendChild(row);
        if (sku && state.stock && ids.storeSkuNumber) skus.push(sku);
      }
      fillBays(skus);
    }).catch(function () {
      wait.textContent = 'The items could not be loaded.';
    });
    return holder;
  }

  // What drops down under a result when it is pressed: the barcode and numbers at once, then the
  // details and specifications, fetched the first time.
  function panel(product, sku) {
    var ids = product.identifiers || {};
    var wrap = el('div', 'display:none;padding:4px 12px 14px;background:#e9e5dd;border-top:1px solid #dcd8cf;');
    // The picture, large: it grows out of the small one when the result opens and shrinks back when it closes.
    var images = (product.media && product.media.images) || [];
    var big = el('div', 'height:0;overflow:hidden;background:#fff;border-radius:6px;transition:height .25s ease,margin .25s ease;');
    var photo = el('img', 'display:block;width:100%;height:280px;object-fit:contain;transform:scale(.25);transform-origin:0 0;'
      + 'transition:transform .25s ease;');
    photo.alt = '';
    if (images.length && images[0].url) big.appendChild(photo);
    wrap.appendChild(big);
    wrap.__grow = function (open) {
      if (!photo.parentNode) return;
      if (open && !photo.getAttribute('src')) photo.src = images[0].url.replace('<SIZE>', '600');
      big.style.height = open ? '280px' : '0';
      big.style.marginTop = open ? '8px' : '0';
      photo.style.transform = open ? 'scale(1)' : 'scale(.25)';
    };
    var bits = sku ? code128(sku) : null;
    if (bits) {
      var frame = el('div', 'margin:8px auto;padding:8px 0;background:#fff;border-radius:6px;display:flex;justify-content:center;');
      frame.appendChild(barcodeSvg(bits, 300));
      wrap.appendChild(frame);
    }
    var line = 'font-size:13px;line-height:1.5;color:' + GREY + ';overflow-wrap:anywhere;';
    wrap.appendChild(el('div', line, 'Internet # ' + product.itemId));
    if (ids.modelNumber) wrap.appendChild(el('div', line, 'Model # ' + ids.modelNumber));
    if (ids.upc) wrap.appendChild(el('div', line, 'UPC ' + ids.upc));
    // The standalone app can send the item to the sign queue on hdgeni.us, to print at a store PC.
    if (cfg.standalone && window.HDGShell && window.HDGShell.signButton) {
      // Everything a sign needs goes along, so the sign maker does not have to look the item up again.
      var cost = product.pricing || {}, stars = product.reviews && product.reviews.ratingsReviews;
      wrap.appendChild(window.HDGShell.signButton({
        sku: String(ids.storeSkuNumber || '').replace(/\D/g, '') || sku || String(product.itemId),
        soSku: String(ids.specialOrderSku || '').replace(/\D/g, ''),
        internet: String(product.itemId), store: where.store,
        title: ids.productLabel || '', brand: ids.brandName || '', model: ids.modelNumber || '',
        price: cost.value != null ? (+cost.value).toFixed(2) : '',
        original: cost.original != null ? (+cost.original).toFixed(2) : '',
        savingsCenter: (cost.promotion && cost.promotion.savingsCenter) || '',
        image: images.length && images[0].url ? images[0].url : '',
        stars: stars && stars.averageRating != null ? String(stars.averageRating) : ''
      }));
    }
    var dealsBox = el('div', 'margin-top:8px;');
    wrap.appendChild(dealsBox);
    var more = el('div', 'margin-top:8px;font-size:13px;color:' + GREY + ';', '');
    wrap.appendChild(more);
    var asked = false;
    wrap.__open = function () {
      if (asked) return;
      asked = true;
      more.textContent = 'Loading details\u2026';
      deals(product.itemId, dealsBox);
      ask('product', DETAILS, { itemId: String(product.itemId), storeId: where.store }).then(function (data) {
        var found = data.product || {}, info = found.details || {}, points = info.highlights || [];
        more.textContent = '';
        more.style.color = '#222';
        var papers = guides(info);
        if (papers) more.appendChild(papers);
        var set = found.bundleSpecificationDetails;
        if (set && set.components && set.components.length) parts(set.components, more);
        if (points.length) {
          var list = el('ul', 'margin:0 0 8px;padding-left:20px;font-size:14px;line-height:1.5;');
          for (var p = 0; p < points.length; p++) list.appendChild(el('li', '', points[p]));
          more.appendChild(list);
        }
        if (info.description) more.appendChild(el('div', 'font-size:14px;line-height:1.5;white-space:pre-line;', info.description));
        var groups = found.specificationGroup || [];
        for (var g = 0; g < groups.length; g++) {
          var entries = groups[g].specifications || [];
          if (!entries.length) continue;
          more.appendChild(el('div', 'font-size:12px;font-weight:700;color:' + GREY + ';margin:10px 0 2px;text-transform:uppercase;letter-spacing:.04em;', groups[g].specTitle || ''));
          for (var e = 0; e < entries.length; e++) {
            var row = el('div', 'display:flex;gap:10px;padding:4px 0;border-top:1px solid #e4e4e4;font-size:13px;line-height:1.35;');
            row.appendChild(el('div', 'flex:0 0 45%;color:' + GREY + ';overflow-wrap:anywhere;', entries[e].specName || ''));
            row.appendChild(el('div', 'flex:1 1 0;min-width:0;font-weight:700;overflow-wrap:anywhere;', String(entries[e].specValue || '').replace(/,(?=\S)/g, ', ')));
            more.appendChild(row);
          }
        }
      }).catch(function () {
        asked = false;
        more.textContent = 'Details could not be loaded. Close and open to try again.';
      });
    };
    return wrap;
  }

  // The item's documents (installation guide, data sheets, warranty), as links that open the PDF.
  function guides(info) {
    var found = (info && info.additionalResources && info.additionalResources.infoAndGuides) || [], wrap = null;
    for (var i = 0; i < found.length; i++) {
      var url = String(found[i].url || '');
      if (!/^https:\/\//.test(url)) continue;
      if (!wrap) wrap = el('div', 'display:flex;flex-wrap:wrap;gap:6px;margin:0 0 10px;');
      var link = el('a', 'padding:6px 10px;border:1px solid ' + ORANGE + ';border-radius:16px;background:#fff;color:' + ORANGE + ';'
        + 'font-size:13px;font-weight:700;line-height:1.2;text-decoration:none;', '\u2913 ' + (found[i].name || 'Document'));
      link.href = url;
      link.target = '_blank';
      link.rel = 'noopener';
      // The app opens it in the phone's browser or PDF viewer; a plain link would be misrouted by the app.
      (function (address) {
        link.addEventListener('click', function (e) {
          try {
            if (window.HDGenieApp && window.HDGenieApp.openDocument) {
              e.preventDefault();
              e.stopPropagation();
              window.HDGenieApp.openDocument(address);
            }
          } catch (x) { /* the plain link */ }
        });
      })(url);
      wrap.appendChild(link);
    }
    return wrap;
  }

  function stockOf(product) {
    var out = { stock: '', none: false, delivery: '' };
    var soon = '', soonWhen = '', later = '';
    var options = (product.fulfillment && product.fulfillment.fulfillmentOptions) || [], pickup = false;
    for (var i = 0; i < options.length; i++) {
      var services = options[i].services || [];
      if (options[i].type === 'pickup') pickup = true;
      for (var s = 0; s < services.length; s++) {
        var spots = services[s].locations || [];
        if (options[i].type === 'pickup') {
          for (var l = 0; l < spots.length; l++) {
            if (!spots[l].isAnchor) continue;
            var count = spots[l].inventory ? +spots[l].inventory.quantity || 0 : 0;
            if (count > 0) out.stock = count.toLocaleString('en-US') + ' in stock';
          }
        } else if (options[i].type === 'delivery' && spots.length) {
          var amount = spots[0].inventory ? +spots[0].inventory.quantity || 0 : 0;
          var when = String(services[s].deliveryTimeline || '').toUpperCase();
          if (amount <= 0) continue;
          // From the store today or tomorrow is what counts in the aisle; shipping later is the fallback.
          if (when === 'TODAY' || when === 'TOMORROW') {
            if (!soon || (when === 'TODAY' && soonWhen !== 'TODAY')) { soon = amount.toLocaleString('en-US') + ' ' + when; soonWhen = when; }
          } else if (!later) {
            var dates = services[s].deliveryDates, date = dates && String(dates.startDate || '').match(/^\d{4}-(\d\d)-(\d\d)/);
            later = amount.toLocaleString('en-US') + ' ship' + (date ? ' by ' + (+date[1]) + '/' + (+date[2]) : '');
          }
        }
      }
    }
    out.delivery = soon || later;
    if (!out.stock) out.none = true;
    return out;
  }

  var where, aim, moved = false, list, more, note, head, shown = 0, total = 0, busy = false, seen = {}, bays = {};
  var order = null, dims = [], seq = 0, barBox, shellBox, chipsBox, panelBox, panelOpen = false, openGroup = '';
  var SORTS = [['Best match', null], ['Price: low to high', { field: 'PRICE', order: 'ASC' }],
    ['Price: high to low', { field: 'PRICE', order: 'DESC' }], ['Top sellers', { field: 'TOP_SELLERS', order: 'DESC' }],
    ['Top rated', { field: 'TOP_RATED', order: 'DESC' }]];

  function sameOrder(a, b) {
    return (!a && !b) || (a && b && a.field === b.field && a.order === b.order);
  }

  // Starts the list over with the sorting and filters as they are now.
  function refresh() {
    shown = 0;
    total = 0;
    seen = {};
    list.textContent = '';
    load(false, true);
  }

  // A filter's address says what the list is with that filter switched: the code after "N-" is taken over.
  function apply(url) {
    var next = target(url);
    aim.nav = next.nav || '';
    refresh();
  }

  function chip(text, on, press) {
    var node = el('div', 'flex:0 0 auto;padding:6px 10px;border-radius:16px;font-size:13px;font-weight:700;line-height:1.2;'
      + (on ? 'background:' + ORANGE + ';color:#fff;border:1px solid ' + ORANGE + ';' : 'background:#fff;color:#333;border:1px solid #ccc;'), text);
    node.addEventListener('click', press);
    return node;
  }

  // The row under the bar: "In stock today" at a press, and what is switched on, each removed by a press.
  function drawChips() {
    chipsBox.textContent = '';
    var any = false;
    for (var d = 0; d < dims.length; d++) {
      var found = dims[d].refinements || [];
      for (var r = 0; r < found.length; r++) {
        var quick = /pick ?up today/i.test(found[r].label || '');
        if (!quick && !found[r].selected) continue;
        (function (ref) {
          chipsBox.appendChild(chip(quick ? 'In stock today' : ref.label + ' \u00d7', !!ref.selected, function () { apply(ref.url); }));
        })(found[r]);
        any = true;
      }
    }
    if (order) {
      for (var i = 0; i < SORTS.length; i++) {
        if (sameOrder(SORTS[i][1], order)) chipsBox.appendChild(chip(SORTS[i][0] + ' \u00d7', true, function () { order = null; refresh(); }));
      }
      any = true;
    }
    chipsBox.style.display = any ? 'flex' : 'none';
  }

  // Sorting and every filter the site offers for these results.
  function drawPanel() {
    panelBox.textContent = '';
    panelBox.style.display = panelOpen ? 'block' : 'none';
    if (!panelOpen) return;
    var title = 'font-size:12px;font-weight:700;color:' + GREY + ';text-transform:uppercase;letter-spacing:.04em;margin:0 0 6px;';
    panelBox.appendChild(el('div', title, 'Sort'));
    var sorts = el('div', 'display:flex;flex-wrap:wrap;gap:6px;margin-bottom:12px;');
    SORTS.forEach(function (entry) {
      sorts.appendChild(chip(entry[0], sameOrder(entry[1], order), function () { order = entry[1]; refresh(); }));
    });
    panelBox.appendChild(sorts);
    panelBox.appendChild(el('div', title, 'Filter'));
    dims.forEach(function (dim) {
      var found = dim.refinements || [], picked = 0;
      if (!found.length) return;
      for (var r = 0; r < found.length; r++) if (found[r].selected) picked++;
      var open = openGroup === dim.label;
      var headRow = el('div', 'display:flex;align-items:center;gap:8px;padding:9px 0;border-top:1px solid #ddd;font-size:14px;font-weight:700;');
      headRow.appendChild(el('div', 'flex:1 1 0;min-width:0;', dim.label || ''));
      if (picked) headRow.appendChild(el('div', 'flex:0 0 auto;color:' + ORANGE + ';', String(picked)));
      headRow.appendChild(el('div', 'flex:0 0 auto;color:' + GREY + ';', open ? '\u25b2' : '\u25bc'));
      headRow.addEventListener('click', function () { openGroup = open ? '' : dim.label; drawPanel(); });
      panelBox.appendChild(headRow);
      if (!open) return;
      var choices = el('div', 'display:flex;flex-wrap:wrap;gap:6px;padding:0 0 10px;');
      found.forEach(function (ref) {
        choices.appendChild(chip((ref.label || '') + (ref.recordCount ? ' (' + ref.recordCount + ')' : ''), !!ref.selected, function () { apply(ref.url); }));
      });
      panelBox.appendChild(choices);
    });
    var shut = el('div', 'margin-top:10px;padding:10px;text-align:center;background:' + ORANGE + ';color:#fff;border-radius:6px;font-size:15px;font-weight:700;', 'Done');
    shut.addEventListener('click', function () { panelOpen = false; drawPanel(); });
    panelBox.appendChild(shut);
  }

  function row(product) {
    var ids = product.identifiers || {}, state = stockOf(product);
    var sku = String(ids.storeSkuNumber || '').replace(/\D/g, ''), special = false;
    if (!sku && ids.specialOrderSku) { sku = String(ids.specialOrderSku).replace(/\D/g, ''); special = true; }
    var outer = el('div', 'border-bottom:1px solid #dcd8cf;background:' + PAPER + ';');
    var node = el('div', 'display:flex;align-items:center;gap:10px;padding:10px 12px;color:#222;');
    var drop = panel(product, sku);
    node.addEventListener('click', function () {
      var shut = drop.style.display === 'none' || drop.__closing;
      clearTimeout(drop.__timer);
      drop.__closing = !shut;
      // While open, the result's own line stays under the bar as the page scrolls through its
      // details, so it can be closed from anywhere in them.
      var under = (shellBox ? shellBox.offsetHeight : 0) + (barBox ? barBox.offsetHeight : 0);
      if (shut) {
        node.style.position = 'sticky';
        node.style.top = 'calc(var(--hdg-shell,0px) + ' + (barBox ? barBox.offsetHeight : 0) + 'px)';
        node.style.zIndex = '5';
        node.style.background = PAPER;
        node.style.boxShadow = '0 2px 4px rgba(0,0,0,.12)';
        drop.style.display = 'block';
        drop.__open();
        // On the next frame, so the picture is seen growing.
        setTimeout(function () { drop.__grow(true); }, 20);
      } else {
        node.style.position = '';
        node.style.top = '';
        node.style.zIndex = '';
        node.style.boxShadow = '';
        // Closed from deep inside its details: the page comes back up to the result.
        var top = outer.getBoundingClientRect().top;
        if (top < under) window.scrollTo(0, Math.max(0, (window.pageYOffset || 0) + top - under));
        drop.__grow(false);
        drop.__timer = setTimeout(function () { drop.style.display = 'none'; drop.__closing = false; }, 260);
      }
    });
    outer.appendChild(node);
    outer.appendChild(drop);
    var images = (product.media && product.media.images) || [];
    var frame = el('div', 'flex:0 0 72px;width:72px;height:72px;');
    if (images.length && images[0].url) {
      var img = el('img', 'width:72px;height:72px;object-fit:contain;');
      img.loading = 'lazy';
      img.alt = '';
      img.src = images[0].url.replace('<SIZE>', '145');
      frame.appendChild(img);
    }
    node.appendChild(frame);

    var text = el('div', 'flex:1 1 0;min-width:0;');
    text.appendChild(el('div', 'font-size:13px;line-height:1.25;font-weight:700;display:-webkit-box;-webkit-line-clamp:2;'
      + '-webkit-box-orient:vertical;overflow:hidden;', ((ids.brandName ? ids.brandName + ' ' : '') + (ids.productLabel || '')).trim()));
    text.appendChild(el('div', 'font-size:18px;line-height:1.25;font-weight:700;margin-top:2px;', sku ? (special ? 'SO ' : '') + sku : 'Internet # ' + product.itemId));
    if (ids.modelNumber) text.appendChild(el('div', 'font-size:12px;line-height:1.3;color:' + GREY + ';overflow-wrap:anywhere;', 'Model # ' + ids.modelNumber));
    var bay = el('div', 'display:none;margin-top:3px;padding:2px 6px;background:#fff1e6;border-left:3px solid ' + ORANGE + ';'
      + 'border-radius:4px;font-size:13px;font-weight:700;width:fit-content;');
    if (sku) {
      if (bays[sku]) { bay.textContent = bays[sku]; bay.style.display = 'block'; }
      bay.setAttribute('data-sku', sku);
    }
    text.appendChild(bay);
    node.appendChild(text);

    var right = el('div', 'flex:0 0 auto;text-align:right;');
    var price = product.pricing && product.pricing.value;
    if (price != null) {
      var unit = String(product.pricing.unitOfMeasure || '');
      right.appendChild(el('div', 'font-size:18px;line-height:1.2;font-weight:700;color:#c8102e;',
        '$' + (+price).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',') + (unit && unit !== 'each' ? '/' + unit : '')));
    }
    var status = 'font-size:13px;line-height:1.3;font-weight:700;';
    if (state.stock) right.appendChild(el('div', status + 'color:#2e7d32;', state.stock));
    else right.appendChild(el('div', status + 'color:#c8102e;', 'Not in stock'));
    if (state.delivery) right.appendChild(el('div', status + 'color:#1565c0;', state.delivery));
    node.appendChild(right);
    return { node: outer, sku: state.stock && !special ? sku : '' };
  }

  // The bays of the items in stock, asked for in one go and filled into their rows.
  function fillBays(skus) {
    if (!skus.length) return;
    ask('AisleBayInformationModel', BAY, { storeSkuIds: skus, storeId: where.store, isPrimary: 'true' }).then(function (data) {
      var found = (data.aislebay && data.aislebay.storeSkus) || [];
      for (var i = 0; i < found.length; i++) {
        var spots = found[i].aisleBayInfo, text = '';
        if (!spots) continue;
        if (!Array.isArray(spots)) spots = [spots];
        for (var s = 0; s < spots.length && !text; s++) {
          var spot = spots[s] || {};
          if (spot.aisle && spot.bay) text = 'Aisle ' + String(spot.aisle).replace(/^0+(?=.)/, '') + ' \u00b7 Bay ' + spot.bay;
          else if (spot.invLocDescFriendly) text = spot.invLocDescFriendly;
        }
        if (!text) continue;
        var sku = String(found[i].storeSkuId || '');
        bays[sku] = text;
        var chips = list.querySelectorAll('[data-sku="' + sku.replace(/\D/g, '') + '"]');
        for (var c = 0; c < chips.length; c++) { chips[c].textContent = text; chips[c].style.display = 'block'; }
      }
    }).catch(function () { /* no bays shown */ });
  }

  function load(first, fresh) {
    if (busy && !fresh) return;
    busy = true;
    var mine = first || fresh ? ++seq : seq;
    more.style.display = 'none';
    note.textContent = 'Loading\u2026';
    var slow = first ? setTimeout(function () { giveUp('no answer in 8 s'); }, 8000) : 0;
    ask('searchModel', SEARCH, { keyword: aim.keyword || null, navParam: aim.nav || null, storeId: where.store, zipCode: where.zip || null, startIndex: shown, pageSize: PAGE, orderBy: order }).then(function (data) {
      clearTimeout(slow);
      // Answers to a list that has been started over since are dropped.
      if (mine !== seq) return;
      busy = false;
      if (first && done) return;
      var model = data.searchModel;
      if (!model) { if (first) giveUp('no results in the data'); return; }
      var report = model.searchReport || {}, products = model.products || [], skus = [], added = 0;
      // The site sends some words to a category instead of listing results: the category is asked for.
      var onward = model.metadata && model.metadata.searchRedirect;
      if (first && !products.length && onward && !moved) {
        var next = target(onward);
        if (next.nav) {
          moved = true;
          aim = { keyword: '', nav: next.nav, title: aim.title };
          return load(true);
        }
      }
      if (first) done = true;
      var crumbs = (model.taxonomy && model.taxonomy.breadCrumbs) || [];
      if (!aim.title && crumbs.length) aim.title = crumbs[crumbs.length - 1].label || '';
      total = +report.totalProducts || 0;
      if (first || fresh) {
        dims = model.dimensions || [];
        drawChips();
        drawPanel();
      }
      for (var i = 0; i < products.length; i++) {
        if (!products[i] || seen[products[i].itemId]) continue;
        seen[products[i].itemId] = 1;
        var made = row(products[i]);
        list.appendChild(made.node);
        if (made.sku) skus.push(made.sku);
        added++;
      }
      shown += products.length;
      head.textContent = total.toLocaleString('en-US') + (total === 1 ? ' result' : ' results') + (aim.title || report.correctedKeyword ? ' for \u201c' + (aim.title || report.correctedKeyword) + '\u201d' : '');
      note.textContent = total ? '' : 'Nothing found.';
      if (added && shown < total) more.style.display = 'block';
      fillBays(skus);
    }).catch(function (e) {
      clearTimeout(slow);
      if (mine !== seq) return;
      busy = false;
      if (first) return giveUp('request failed: ' + (e && e.message));
      note.textContent = 'Could not load more. Tap to try again.';
      note.onclick = function () { note.onclick = null; load(false, !shown); };
    });
  }

  function start() {
    where = place();
    aim = target(cfg.url || location.href);
    if (!aim.keyword && !aim.nav) return giveUp('no search words');
    if (!where.store) return giveUp('store not found in cookies');
    if (!window.fetch) return giveUp('no fetch');
    document.title = aim.title || 'Results';
    document.documentElement.style.background = PAPER;
    document.body.style.background = PAPER;

    var bar = el('div', 'position:sticky;top:0;z-index:10;display:flex;align-items:center;gap:8px;padding:8px 12px;'
      + 'background:#f5f5f5;border-bottom:1px solid #ddd;box-shadow:0 2px 6px rgba(0,0,0,.15);');
    head = el('div', 'flex:1 1 0;min-width:0;font-size:13px;font-weight:700;overflow-wrap:anywhere;', 'Searching' + (aim.title ? ' \u201c' + aim.title + '\u201d' : '') + '\u2026');
    barBox = bar;
    bar.insertBefore(homeLink(), null);
    bar.appendChild(head);
    if (where.name) bar.appendChild(el('div', 'flex:0 0 auto;font-size:12px;color:' + GREY + ';', where.name));
    var filters = el('div', 'flex:0 0 auto;font-size:13px;font-weight:700;color:' + ORANGE + ';text-decoration:underline;', 'Sort & filter');
    filters.addEventListener('click', function () {
      panelOpen = !panelOpen;
      drawPanel();
      if (panelOpen) window.scrollTo(0, 0);
    });
    bar.appendChild(filters);
    document.body.appendChild(bar);
    // The standalone app puts its own header (logo, search box, history) above the list.
    if (cfg.standalone && window.HDGShell) {
      shellBox = window.HDGShell.header(aim.title || '');
      document.body.insertBefore(shellBox, bar);
      // The header stays at the top and changes height as the page scrolls; it keeps its height in
      // --hdg-shell, so the bar stays right under it.
      bar.style.top = 'var(--hdg-shell,0px)';
    }
    chipsBox = el('div', 'display:none;flex-wrap:wrap;gap:6px;padding:8px 12px;background:#fafafa;border-bottom:1px solid #e4e4e4;');
    document.body.appendChild(chipsBox);
    panelBox = el('div', 'display:none;padding:12px;background:#f5f5f5;border-bottom:1px solid #ddd;');
    document.body.appendChild(panelBox);

    list = el('div', '');
    document.body.appendChild(list);
    note = el('div', 'padding:16px 12px;font-size:14px;color:' + GREY + ';text-align:center;', '');
    document.body.appendChild(note);
    more = el('div', 'display:none;margin:4px 12px 12px;padding:11px;text-align:center;background:#fff;border:2px solid ' + ORANGE + ';'
      + 'border-radius:6px;font-size:15px;font-weight:700;color:' + ORANGE + ';', 'Show more');
    more.addEventListener('click', function () { load(false); });
    document.body.appendChild(more);
    // Developer mode: says that this script came from the repository, not from the patch.
    document.body.appendChild(el('div', 'height:110px;padding:6px 12px;font-size:11px;color:#aaa;text-align:center;', cfg.live ? 'HDGenie \u00b7 live script' : ''));
    load(true);
  }

  // The load this page replaced is dropped from the history, so Back leaves the page in one press.
  try { if (window.HDGenieApp && window.HDGenieApp.ready) window.HDGenieApp.ready(); } catch (e) { /* ignored */ }
  try { start(); } catch (e) { giveUp('error: ' + (e && e.message)); }
})();
