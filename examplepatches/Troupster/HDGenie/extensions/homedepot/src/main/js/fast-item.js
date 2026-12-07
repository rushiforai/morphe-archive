// Source of the script in FastItemPageScript.java. After changing it, run:
//   python3 scripts/embed_js.py
//
// The whole item page, drawn from the site's data service instead of the site's own page.
// window.HDG = { item: Internet #, url: the item's address, cookies: the site's cookies }.
(function () {
  var cfg = window.HDG || {};
  var GREY = '#666', ORANGE = '#f96302';
  var API = '/federation-gateway/graphql';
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

  // The store and zip code the app is set to, from the site's cookies.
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
  function place() {
    var out = { store: '', name: '', zip: '' };
    try {
      var raw = cookie('THD_LOCALIZER');
      if (raw) {
        var data = JSON.parse(decode(raw));
        // "6628+Laguna Hills - Laguna Hills, CA+"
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

  // The site's own page of this item, for what this page does not have.
  function full(replace) {
    var url = String(cfg.url || location.href).split('#')[0];
    url += (url.indexOf('?') < 0 ? '?' : '&') + 'hdgfull=1';
    // The app loads it itself where it can: a link pressed in the page would be routed elsewhere by the app.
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
        'HDGenie fast page could not load (' + (reason || 'unknown') + '). Opening the full page\u2026'));
    } catch (e) { /* ignored */ }
    setTimeout(function () { full(true); }, 2500);
  }

  function ask(name, query, variables) {
    return fetch(API + '?opname=' + name, {
      method: 'POST',
      credentials: 'include',
      headers: { 'content-type': 'application/json', 'x-experience-name': 'general-merchandise' },
      body: JSON.stringify({ operationName: name, variables: variables, query: query })
    }).then(function (reply) { return reply.json(); }).then(function (json) {
      if (!json || !json.data) throw new Error('no data');
      return json.data;
    });
  }

  var ITEM = 'query product($itemId:String!,$storeId:String,$zipCode:String){product(itemId:$itemId){itemId '
    + 'identifiers{storeSkuNumber specialOrderSku modelNumber productLabel brandName upc isSuperSku} '
    + 'pricing(storeId:$storeId){value unitOfMeasure} media{images{url sizes}} '
    + 'reviews{ratingsReviews{averageRating totalReviews}} taxonomy{breadCrumbs{label url}} '
    + 'fulfillment(storeId:$storeId,zipCode:$zipCode){fulfillmentOptions{type services{type deliveryTimeline deliveryDates{startDate endDate} '
    + 'locations{locationId isAnchor storeName inventory{quantity isInStock}}}}} '
    + 'bundleSpecificationDetails(storeId:$storeId){type components{id defaultProductId quantity}} '
    + 'details{description highlights additionalResources{infoAndGuides{name url}}} specificationGroup{specTitle specifications{specName specValue}}}}';
  var BAY = 'query AisleBayInformationModel($storeSkuIds:[String!],$storeId:String!,$isPrimary:String!){'
    + 'aislebay(storeSkuIds:$storeSkuIds,storeId:$storeId,isPrimary:$isPrimary){storeSkus{storeSkuId '
    + 'aisleBayInfo{primaryLocation invLocDescFriendly bay aisle}}}}';

  var QA = 'query QuestionsAnswers($itemId:String!,$startindex:Int,$pagesize:Int){questionsAnswers(itemId:$itemId,'
    + 'startindex:$startindex,pagesize:$pagesize){TotalResults Results{UserNickname TotalAnswerCount AnswerIds '
    + 'QuestionDetails QuestionSummary SubmissionTime Id} Includes{Answers{AnswerId Answer{AnswerText IsBrandAnswer '
    + 'UserNickname Id QuestionId}}}}}';
  var REVIEWS = 'query reviews($itemId:String!,$startIndex:Int,$pagesize:String,$sortBy:String){reviews(itemId:$itemId,'
    + 'startIndex:$startIndex,pagesize:$pagesize,sortBy:$sortBy){TotalResults Results{Rating Title ReviewText '
    + 'UserNickname SubmissionTime}}}';
  var PAGE = 8;

  function day(text) {
    var m = String(text || '').match(/^(\d{4})-(\d\d)-(\d\d)/);
    return m ? (+m[2]) + '/' + (+m[3]) + '/' + m[1] : '';
  }
  function starsOf(value) {
    var n = Math.max(0, Math.min(5, Math.round(parseFloat(value) || 0)));
    return new Array(n + 1).join('\u2605') + new Array(6 - n).join('\u2606');
  }

  // A section that fills itself page by page: the first page when its tab is pressed, more on request.
  function feed(title, load) {
    var wrap = section(title), list = el('div', ''), note = el('div', 'font-size:14px;color:' + GREY + ';', '');
    var more = el('div', 'display:none;margin-top:10px;padding:9px;text-align:center;border:1px solid #d9d9d9;border-radius:6px;'
      + 'font-size:14px;font-weight:700;color:' + ORANGE + ';', 'Show more');
    wrap.appendChild(list);
    wrap.appendChild(note);
    wrap.appendChild(more);
    var page = 0, busy = false, seen = {}, shown = 0;
    function next() {
      if (busy) return;
      busy = true;
      more.style.display = 'none';
      note.textContent = 'Loading\u2026';
      load(++page).then(function (result) {
        busy = false;
        var added = 0;
        for (var i = 0; i < result.rows.length; i++) {
          if (seen[result.rows[i].key]) continue;
          seen[result.rows[i].key] = 1;
          list.appendChild(result.rows[i].node);
          added++;
        }
        shown += added;
        note.textContent = shown ? '' : 'Nothing here yet.';
        if (added && shown < result.total) more.style.display = 'block';
      }).catch(function () {
        busy = false;
        page--;
        note.textContent = 'Could not load. Tap to try again.';
        note.onclick = function () { note.onclick = null; next(); };
      });
    }
    more.addEventListener('click', next);
    wrap.__open = function () { if (!page && !busy) next(); };
    return wrap;
  }

  function questions(item) {
    return feed('Questions & Answers', function (page) {
      return ask('QuestionsAnswers', QA, { itemId: item, startindex: page, pagesize: PAGE }).then(function (data) {
        var qa = data.questionsAnswers || {}, answers = {}, rows = [];
        var given = (qa.Includes && qa.Includes.Answers) || [];
        for (var a = 0; a < given.length; a++) {
          var parts = given[a] && given[a].Answer;
          if (!parts) continue;
          if (!Array.isArray(parts)) parts = [parts];
          for (var p = 0; p < parts.length; p++) {
            var key = String(parts[p].QuestionId || '');
            (answers[key] = answers[key] || []).push(parts[p]);
          }
        }
        var found = qa.Results || [];
        for (var i = 0; i < found.length; i++) {
          var q = found[i], node = el('div', 'padding:9px 0;border-top:1px solid #eee;font-size:14px;line-height:1.4;');
          node.appendChild(el('div', 'font-weight:700;', q.QuestionSummary || q.QuestionDetails || ''));
          node.appendChild(el('div', 'font-size:12px;color:' + GREY + ';', [q.UserNickname, day(q.SubmissionTime)].filter(Boolean).join(' \u00b7 ')));
          var replies = answers[String(q.Id)] || [];
          for (var r = 0; r < replies.length && r < 3; r++) {
            var reply = el('div', 'margin-top:6px;padding-left:10px;border-left:3px solid #ddd;');
            reply.appendChild(el('div', '', replies[r].AnswerText || ''));
            reply.appendChild(el('div', 'font-size:12px;color:' + GREY + ';',
              (replies[r].UserNickname || '') + (replies[r].IsBrandAnswer ? ' \u00b7 Manufacturer' : '')));
            node.appendChild(reply);
          }
          if (!replies.length) node.appendChild(el('div', 'margin-top:4px;font-size:13px;color:' + GREY + ';', 'No answer yet.'));
          rows.push({ key: String(q.Id), node: node });
        }
        return { rows: rows, total: +qa.TotalResults || 0 };
      });
    });
  }

  function opinions(item) {
    return feed('Customer Reviews', function (page) {
      return ask('reviews', REVIEWS, { itemId: item, startIndex: page, pagesize: String(PAGE), sortBy: 'photoreview' }).then(function (data) {
        var reviews = data.reviews || {}, rows = [], found = reviews.Results || [];
        for (var i = 0; i < found.length; i++) {
          var v = found[i], node = el('div', 'padding:9px 0;border-top:1px solid #eee;font-size:14px;line-height:1.4;');
          var head = el('div', 'display:flex;gap:8px;align-items:baseline;');
          head.appendChild(el('div', 'flex:0 0 auto;color:' + ORANGE + ';', starsOf(v.Rating)));
          head.appendChild(el('div', 'flex:1 1 0;min-width:0;font-weight:700;', v.Title || ''));
          node.appendChild(head);
          if (v.ReviewText) node.appendChild(el('div', 'white-space:pre-line;', v.ReviewText));
          node.appendChild(el('div', 'font-size:12px;color:' + GREY + ';', [v.UserNickname, day(v.SubmissionTime)].filter(Boolean).join(' \u00b7 ')));
          rows.push({ key: [v.UserNickname, v.SubmissionTime, v.Rating].join('|'), node: node });
        }
        return { rows: rows, total: +reviews.TotalResults || 0 };
      });
    });
  }

  var PART = '{itemId identifiers{storeSkuNumber specialOrderSku productLabel brandName modelNumber} '
    + 'pricing(storeId:$storeId){value unitOfMeasure} media{images{url}} '
    + 'fulfillment(storeId:$storeId,zipCode:$zipCode){fulfillmentOptions{type services{type deliveryTimeline '
    + 'deliveryDates{startDate endDate} locations{locationId isAnchor storeName inventory{quantity isInStock}}}}}}';

  function bayText(spots) {
    if (!spots) return '';
    if (!Array.isArray(spots)) spots = [spots];
    for (var s = 0; s < spots.length; s++) {
      var spot = spots[s] || {};
      if (spot.aisle && spot.bay) return 'Aisle ' + String(spot.aisle).replace(/^0+(?=.)/, '') + ' \u00b7 Bay ' + spot.bay;
      if (spot.invLocDescFriendly) return spot.invLocDescFriendly;
    }
    return '';
  }

  // The items of a set or combo, each with its own SKU, barcode, price, stock and bay.
  function parts(components, where) {
    var wanted = [];
    for (var i = 0; i < components.length && wanted.length < 12; i++) {
      var id = String(components[i].defaultProductId || '');
      if (/^\d{6,12}$/.test(id)) wanted.push({ id: id, count: +components[i].quantity || 1 });
    }
    if (!wanted.length) return null;
    var holder = section('In this set');
    var wait = el('div', 'font-size:13px;color:' + GREY + ';', 'Loading the items\u2026');
    holder.appendChild(wait);
    // One request for all of them, each under its own name.
    var query = 'query product($storeId:String,$zipCode:String){';
    for (var w = 0; w < wanted.length; w++) query += 'p' + w + ':product(itemId:"' + wanted[w].id + '")' + PART + ' ';
    ask('product', query + '}', { storeId: where.store, zipCode: where.zip || null }).then(function (data) {
      wait.remove();
      var skus = [], chips = {};
      for (var n = 0; n < wanted.length; n++) {
        var item = data['p' + n];
        if (!item) continue;
        var ids = item.identifiers || {}, state = stockOf(item);
        var sku = String(ids.storeSkuNumber || ids.specialOrderSku || '').replace(/\D/g, '');
        var row = el('div', 'display:flex;flex-wrap:wrap;align-items:center;gap:6px 10px;padding:8px 0;border-top:1px solid #eee;');
        var small = picture(item, '100');
        if (small) {
          var img = el('img', 'flex:0 0 auto;width:48px;height:48px;object-fit:contain;');
          img.alt = '';
          img.src = small;
          row.appendChild(img);
        }
        var text = el('div', 'flex:1 1 120px;min-width:0;');
        text.appendChild(el('div', 'font-size:12px;line-height:1.25;font-weight:700;display:-webkit-box;-webkit-line-clamp:2;'
          + '-webkit-box-orient:vertical;overflow:hidden;', (wanted[n].count > 1 ? wanted[n].count + ' \u00d7 ' : '') + (ids.productLabel || '')));
        text.appendChild(el('div', 'font-size:17px;line-height:1.25;font-weight:700;', sku || ('Internet # ' + item.itemId)));
        if (ids.modelNumber) text.appendChild(el('div', 'font-size:12px;color:' + GREY + ';overflow-wrap:anywhere;', 'Model # ' + ids.modelNumber));
        var bay = el('div', 'display:none;margin-top:3px;padding:2px 6px;background:#fff1e6;border-left:3px solid ' + ORANGE + ';'
          + 'border-radius:4px;font-size:13px;font-weight:700;width:fit-content;');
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
        if (sku && state.stock && ids.storeSkuNumber) { skus.push(sku); chips[sku] = bay; }
      }
      if (!skus.length) return;
      ask('AisleBayInformationModel', BAY, { storeSkuIds: skus, storeId: where.store, isPrimary: 'true' }).then(function (found) {
        var list = (found.aislebay && found.aislebay.storeSkus) || [];
        for (var b = 0; b < list.length; b++) {
          var chip = chips[String(list[b].storeSkuId || '').replace(/\D/g, '')], place = bayText(list[b].aisleBayInfo);
          if (chip && place) { chip.textContent = place; chip.style.display = 'block'; }
        }
      }).catch(function () { /* no bays shown */ });
    }).catch(function () {
      wait.textContent = 'The items could not be loaded.';
    });
    return holder;
  }

  // The stock of this item at the stores around the zip code: the site's store finder gives the
  // stores, then one request asks for the item at each of them.
  function nearby(item, where) {
    var wrap = section('Nearby stores');
    wrap.style.display = 'none';
    // The zip code the stores are looked up around; another one can be typed.
    var bar = el('div', 'display:flex;align-items:center;gap:8px;margin-bottom:8px;font-size:14px;');
    bar.appendChild(el('div', 'flex:0 0 auto;color:' + GREY + ';', 'Near zip'));
    var zipBox = el('input', 'flex:0 1 110px;min-width:0;padding:6px 8px;border:1px solid #bbb;border-radius:6px;font-size:16px;');
    zipBox.type = 'text';
    zipBox.setAttribute('inputmode', 'numeric');
    zipBox.maxLength = 5;
    zipBox.value = where.zip || '';
    bar.appendChild(zipBox);
    var go = el('div', 'flex:0 0 auto;padding:7px 14px;background:' + ORANGE + ';color:#fff;border-radius:6px;font-weight:700;', 'Go');
    bar.appendChild(go);
    wrap.appendChild(bar);
    var note = el('div', 'font-size:14px;color:' + GREY + ';', '');
    wrap.appendChild(note);
    var rows = el('div', '');
    wrap.appendChild(rows);
    var home = where.home || where;
    var loaded = '';
    function load() {
      var zip = String(zipBox.value || '').trim();
      if (!/^\d{5}$/.test(zip)) { note.textContent = 'Type a 5-digit zip code.'; return; }
      if (zip === loaded) return;
      loaded = zip;
      rows.textContent = '';
      note.textContent = 'Finding stores near ' + zip + '\u2026';
      fetch('/StoreSearchServices/v2/storesearch?address=' + encodeURIComponent(zip) + '&radius=50&pagesize=10', {
        credentials: 'include', headers: { accept: 'application/json' }
      }).then(function (reply) { return reply.json(); }).then(function (found) {
        var stores = [], all = (found && found.stores) || [];
        for (var i = 0; i < all.length && stores.length < 10; i++) {
          if (/^\d{3,5}$/.test(String(all[i].storeId || ''))) stores.push(all[i]);
        }
        if (!stores.length) throw new Error('no stores');
        var query = 'query product($itemId:String!){product(itemId:$itemId){itemId ';
        for (var q = 0; q < stores.length; q++) {
          query += 's' + q + ':fulfillment(storeId:"' + stores[q].storeId + '"){fulfillmentOptions{type services{type '
            + 'locations{locationId isAnchor inventory{quantity}}}}} ';
        }
        return ask('product', query + '}}', { itemId: String(item) }).then(function (data) {
          var product = data.product || {};
          note.textContent = 'Tap a store to see this item there.';
          for (var n = 0; n < stores.length; n++) {
            var options = (product['s' + n] && product['s' + n].fulfillmentOptions) || [], count = 0;
            for (var o = 0; o < options.length; o++) {
              if (options[o].type !== 'pickup') continue;
              var services = options[o].services || [];
              for (var v = 0; v < services.length; v++) {
                var spots = services[v].locations || [];
                for (var l = 0; l < spots.length; l++) {
                  if (spots[l].isAnchor && spots[l].inventory) count = Math.max(count, +spots[l].inventory.quantity || 0);
                }
              }
            }
            var mine = +stores[n].storeId === +home.store, shown = +stores[n].storeId === +where.store;
            var row = el('div', 'display:flex;align-items:baseline;gap:8px;padding:7px 0;border-top:1px solid #eee;font-size:14px;line-height:1.3;');
            var name = el('div', 'flex:1 1 0;min-width:0;font-weight:700;' + (shown ? '' : 'color:' + ORANGE + ';'),
              (stores[n].name || 'Store') + (mine ? ' (your store)' : '') + (shown ? ' \u2713' : ''));
            name.appendChild(el('div', 'font-size:12px;font-weight:400;color:' + GREY + ';',
              '#' + (+stores[n].storeId) + (stores[n].distance != null ? ' \u00b7 ' + (+stores[n].distance).toFixed(1) + ' mi' : '')
              + (stores[n].phone ? ' \u00b7 ' + stores[n].phone : '')));
            row.appendChild(name);
            row.appendChild(el('div', 'flex:0 0 auto;font-weight:700;color:' + (count ? '#2e7d32' : '#c8102e') + ';',
              count ? count.toLocaleString('en-US') + ' in stock' : 'Not in stock'));
            // A press shows the whole item (price, stock, bay) as that store has it.
            if (!shown) (function (store) {
              row.addEventListener('click', function () {
                note.textContent = 'Loading ' + (store.name || 'the store') + '\u2026';
                var digits = String(store.storeId).replace(/^0+(?=\d{4})/, '');
                view({ store: digits, name: store.name || '', zip: where.zip, home: home }, false).catch(function () {
                  note.textContent = 'That store could not be loaded.';
                });
              });
            })(stores[n]);
            rows.appendChild(row);
          }
        });
      }).catch(function () {
        loaded = '';
        note.textContent = 'Nearby stores could not be loaded. Press Go to try again.';
      });
    }
    go.addEventListener('click', load);
    zipBox.addEventListener('keydown', function (e) { if (e.key === 'Enter') { zipBox.blur(); load(); } });
    // Opens the section (it stays open), optionally with the zip code box ready for typing.
    wrap.__open = function (typing) {
      wrap.style.display = 'block';
      jump(wrap);
      if (typing) { zipBox.focus(); zipBox.select(); } else load();
    };
    wrap.__toggle = function () {
      if (wrap.style.display === 'none') wrap.__open(false);
      else wrap.style.display = 'none';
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

  function picture(product, size) {
    var images = (product.media && product.media.images) || [];
    if (!images.length || !images[0].url) return '';
    return images[0].url.replace('<SIZE>', size);
  }

  function stockOf(product) {
    var out = { stock: '', none: false, delivery: '', name: '' };
    var soon = '', soonWhen = '', later = '';
    var options = (product.fulfillment && product.fulfillment.fulfillmentOptions) || [];
    for (var i = 0; i < options.length; i++) {
      var services = options[i].services || [];
      for (var s = 0; s < services.length; s++) {
        var spots = services[s].locations || [];
        if (options[i].type === 'pickup') {
          for (var l = 0; l < spots.length; l++) {
            if (!spots[l].isAnchor) continue;
            var count = spots[l].inventory ? +spots[l].inventory.quantity || 0 : 0;
            out.name = spots[l].storeName || out.name;
            if (count > 0) out.stock = count.toLocaleString('en-US') + ' in stock';
            else out.none = true;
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
    if (!out.stock && !options.some(function (o) { return o.type === 'pickup'; })) out.none = true;
    return out;
  }

  var box, bayRow, bigPicture;

  function section(title) {
    var wrap = el('div', 'margin:10px 12px 0;padding:12px;background:#fff;border:1px solid #d9d9d9;border-radius:6px;');
    wrap.appendChild(el('div', 'font-size:17px;font-weight:700;margin-bottom:8px;', title));
    return wrap;
  }
  function jump(node) {
    if (!node) return;
    var top = node.getBoundingClientRect().top + (window.pageYOffset || 0) - box.offsetHeight - 8;
    window.scrollTo({ top: Math.max(0, top), behavior: 'smooth' });
  }
  function link(css, text, press) {
    var node = el('div', css + 'color:' + ORANGE + ';text-decoration:underline;', text);
    node.addEventListener('click', press);
    return node;
  }

  function draw(product, where) {
    var ids = product.identifiers || {};
    var state = stockOf(product);
    var sku = String(ids.storeSkuNumber || '').replace(/\D/g, ''), special = false;
    if (!sku && ids.specialOrderSku) { sku = String(ids.specialOrderSku).replace(/\D/g, ''); special = true; }
    document.title = ids.productLabel || 'Item';
    document.body.textContent = '';

    box = el('div', 'position:sticky;top:0;z-index:10;display:flex;flex-wrap:wrap;align-items:center;gap:10px 12px;'
      + 'box-sizing:border-box;padding:10px 12px;background:#f5f5f5;border-bottom:1px solid #ddd;'
      + 'box-shadow:0 2px 6px rgba(0,0,0,.15);color:#222;user-select:text;-webkit-user-select:text;');

    // Another store than the app's own is shown: a press goes back.
    if (where.home && +where.home.store !== +where.store) {
      var back = el('div', 'flex:1 1 100%;padding:6px 10px;background:#1565c0;color:#fff;border-radius:6px;font-size:13px;font-weight:700;text-align:center;',
        'Showing ' + (where.name || 'store ' + where.store) + ' \u00b7 tap to return to ' + (where.home.name || 'your store'));
      back.addEventListener('click', function () { view(where.home, false).catch(function () { /* stays */ }); });
      box.appendChild(back);
    }

    // The store and zip code on the left, the last two breadcrumbs on the right.
    var top = el('div', 'flex:1 1 100%;min-width:0;display:flex;align-items:center;justify-content:space-between;gap:8px;');
    var left = el('div', 'flex:0 1 auto;min-width:0;display:flex;align-items:center;gap:6px;font-size:13px;font-weight:700;white-space:nowrap;overflow:hidden;');
    left.appendChild(homeLink());
    var storeName = where.name || state.name || ('Store ' + where.store);
    if (!where.name) where.name = storeName;
    left.appendChild(link('min-width:0;overflow:hidden;text-overflow:ellipsis;', 'Pickup at ' + storeName, function () { around.__open(false); }));
    if (where.zip) {
      left.appendChild(el('div', 'flex:0 0 auto;color:' + GREY + ';', '|'));
      left.appendChild(link('flex:0 0 auto;', where.zip, function () { around.__open(true); }));
    }
    top.appendChild(left);
    var crumbs = ((product.taxonomy && product.taxonomy.breadCrumbs) || []).slice(-2);
    if (crumbs.length) {
      var crumb = el('div', 'flex:1 1 0;min-width:0;font-size:11px;line-height:1.2;color:' + GREY + ';overflow-wrap:anywhere;text-align:right;',
        crumbs.map(function (c) { return c.label; }).join('\u2002/\u2002'));
      top.appendChild(crumb);
    }
    box.appendChild(top);

    // Picture, title and numbers.
    var main = el('div', 'display:flex;align-items:center;gap:10px;flex:1 1 190px;min-width:0;');
    var small = picture(product, '100');
    if (small) {
      var thumb = el('img', 'flex:0 0 auto;width:64px;height:64px;object-fit:contain;background:#fff;border-radius:6px;');
      thumb.src = small;
      thumb.alt = '';
      thumb.addEventListener('click', function () {
        if (!bigPicture || !large) return;
        // The big picture is fetched on the first tap only.
        if (!bigPicture.getAttribute('src')) bigPicture.src = large;
        var shown = bigPicture.style.display !== 'none';
        bigPicture.style.display = shown ? 'none' : 'block';
        if (!shown) window.scrollTo({ top: 0, behavior: 'smooth' });
      });
      main.appendChild(thumb);
    }
    var text = el('div', 'flex:1 1 0;min-width:0;');
    var line = 'font-size:12px;line-height:1.4;color:' + GREY + ';overflow-wrap:anywhere;';
    if (ids.productLabel) {
      text.appendChild(el('div', 'font-size:13px;line-height:1.25;font-weight:700;margin-bottom:3px;display:-webkit-box;'
        + '-webkit-line-clamp:3;-webkit-box-orient:vertical;overflow:hidden;', ids.productLabel));
    }
    if (sku) text.appendChild(el('div', 'font-size:22px;line-height:1.2;font-weight:700;margin-bottom:4px;', (special ? 'SO ' : '') + sku));
    text.appendChild(el('div', line, 'Internet # ' + (product.itemId || cfg.item)));
    if (ids.modelNumber) text.appendChild(el('div', line, 'Model # ' + ids.modelNumber));
    if (ids.upc) text.appendChild(el('div', line, 'UPC ' + ids.upc));
    main.appendChild(text);
    box.appendChild(main);

    // Price, barcode, stock and delivery.
    var right = el('div', 'flex:0 0 auto;margin-left:auto;display:flex;flex-direction:column;align-items:stretch;gap:6px;');
    var price = product.pricing && product.pricing.value;
    if (price != null) {
      var unit = String(product.pricing.unitOfMeasure || '');
      right.appendChild(el('div', 'font-size:22px;line-height:1.1;font-weight:700;text-align:center;color:#c8102e;',
        '$' + (+price).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',') + (unit && unit !== 'each' ? '/' + unit : '')));
    }
    var bits = sku ? code128(sku) : null;
    if (bits) {
      var panel = el('div', 'background:#fff;border-radius:6px;padding:6px 0;');
      panel.appendChild(barcodeSvg(bits));
      right.appendChild(panel);
    }
    var status = 'font-size:15px;line-height:1.2;font-weight:700;text-align:center;';
    if (state.stock) right.appendChild(el('div', status + 'color:#2e7d32;', state.stock));
    else if (state.none) right.appendChild(el('div', status + 'color:#c8102e;', 'Not in stock'));
    if (state.delivery) right.appendChild(el('div', status + 'color:#1565c0;', state.delivery));
    if (right.firstChild) box.appendChild(right);

    // The bay, filled in when its own answer arrives, and "Check Nearby".
    bayRow = el('div', 'flex:1 1 100%;box-sizing:border-box;display:flex;align-items:center;gap:10px;padding:6px 10px;'
      + 'background:#fff1e6;border-left:4px solid ' + ORANGE + ';border-radius:6px;font-size:15px;font-weight:700;min-height:32px;');
    bayRow.appendChild(el('div', 'flex:1 1 auto;min-width:0;', ''));
    bayRow.appendChild(link('flex:0 0 auto;margin-left:auto;font-size:13px;', 'Check Nearby', function () { around.__toggle(); }));
    box.appendChild(bayRow);

    // Below the card: the big picture (shown by a tap on the small one), details and specifications.
    var large = picture(product, '600');
    bigPicture = el('img', 'display:none;width:100%;max-height:420px;object-fit:contain;background:#fff;');

    var around = nearby(String(product.itemId || cfg.item), where);

    var details = section('Product Details');
    var info = product.details || {};
    var points = info.highlights || [];
    var papers = guides(info);
    if (papers) details.appendChild(papers);
    if (points.length) {
      var list = el('ul', 'margin:0 0 8px;padding-left:20px;font-size:14px;line-height:1.5;');
      for (var p = 0; p < points.length; p++) list.appendChild(el('li', '', points[p]));
      details.appendChild(list);
    }
    if (info.description) details.appendChild(el('div', 'font-size:14px;line-height:1.5;white-space:pre-line;', info.description));
    if (!points.length && !info.description) details.appendChild(el('div', 'font-size:14px;color:' + GREY + ';', 'No details listed.'));

    var specs = section('Specifications');
    var groups = product.specificationGroup || [], rows = 0;
    for (var g = 0; g < groups.length; g++) {
      var entries = groups[g].specifications || [];
      if (!entries.length) continue;
      specs.appendChild(el('div', 'font-size:13px;font-weight:700;color:' + GREY + ';margin:8px 0 2px;text-transform:uppercase;letter-spacing:.04em;', groups[g].specTitle || ''));
      for (var e = 0; e < entries.length; e++) {
        var row = el('div', 'display:flex;gap:10px;padding:5px 0;border-top:1px solid #eee;font-size:14px;line-height:1.35;');
        row.appendChild(el('div', 'flex:0 0 45%;color:' + GREY + ';overflow-wrap:anywhere;', entries[e].specName || ''));
        row.appendChild(el('div', 'flex:1 1 0;min-width:0;font-weight:700;overflow-wrap:anywhere;', String(entries[e].specValue || '').replace(/,(?=\S)/g, ', ')));
        specs.appendChild(row);
        rows++;
      }
    }
    if (!rows) specs.appendChild(el('div', 'font-size:14px;color:' + GREY + ';', 'No specifications listed.'));

    var asked = questions(String(product.itemId || cfg.item)), said = opinions(String(product.itemId || cfg.item));

    // The tabs jump down this page; Q&A and Reviews are fetched when first pressed.
    var tabs = el('div', 'flex:1 1 100%;display:flex;gap:6px;');
    var rating = product.reviews && product.reviews.ratingsReviews;
    var stars = rating ? Math.max(0, Math.min(5, Math.round(parseFloat(rating.averageRating) || 0))) : 0;
    [['Details', function () { jump(details); }], ['Specs', function () { jump(specs); }],
      ['Q&A', function () { asked.__open(); jump(asked); }], ['Reviews', function () { said.__open(); jump(said); }]].forEach(function (entry, index) {
      var tab = el('div', 'flex:1 1 0;text-align:center;padding:7px 2px;background:#fff;border:1px solid #d9d9d9;border-radius:6px;'
        + 'font-size:13px;font-weight:700;color:#333;', entry[0]);
      if (index === 3 && stars) {
        tab.appendChild(el('div', 'font-size:11px;line-height:1;color:' + ORANGE + ';margin-top:2px;',
          starsOf(stars) + (rating.totalReviews ? ' (' + rating.totalReviews + ')' : '')));
      }
      tab.addEventListener('click', entry[1]);
      tabs.appendChild(tab);
    });
    box.appendChild(tabs);

    document.body.appendChild(box);
    document.body.appendChild(bigPicture);
    document.body.appendChild(around);
    if (ids.isSuperSku) {
      var options = el('div', 'margin:10px 12px 0;padding:10px 12px;background:#fff;border:1px solid #d9d9d9;border-radius:6px;font-size:14px;');
      options.appendChild(link('font-weight:700;', 'Other sizes and colors (opens the Home Depot page)', function () { full(); }));
      document.body.appendChild(options);
    }
    var set = product.bundleSpecificationDetails;
    var inside = set && set.components && set.components.length ? parts(set.components, where) : null;
    if (inside) document.body.appendChild(inside);
    document.body.appendChild(details);
    document.body.appendChild(specs);
    document.body.appendChild(asked);
    document.body.appendChild(said);
    var more = el('div', 'margin:12px;padding:12px;text-align:center;background:#fff;border:2px solid ' + ORANGE + ';border-radius:6px;'
      + 'font-size:15px;font-weight:700;color:' + ORANGE + ';', 'Open the full Home Depot page');
    more.addEventListener('click', function () { full(); });
    document.body.appendChild(more);
    // Developer mode: says that this script came from the repository, not from the patch.
    document.body.appendChild(el('div', 'height:110px;padding:6px 12px;font-size:11px;color:#aaa;text-align:center;', cfg.live ? 'HDGenie \u00b7 live script' : ''));

    return sku;
  }

  function showBay(data) {
    if (!bayRow) return;
    var list = (data.aislebay && data.aislebay.storeSkus) || [], text = '';
    for (var i = 0; i < list.length && !text; i++) {
      var spots = list[i].aisleBayInfo;
      if (!spots) continue;
      if (!Array.isArray(spots)) spots = [spots];
      for (var s = 0; s < spots.length && !text; s++) {
        var spot = spots[s] || {};
        if (spot.aisle && spot.bay) text = 'Aisle ' + String(spot.aisle).replace(/^0+(?=.)/, '') + ' \u00b7 Bay ' + spot.bay;
        else if (spot.invLocDescFriendly) text = spot.invLocDescFriendly;
      }
    }
    bayRow.firstChild.textContent = text;
  }

  // Asks for the item as one store has it and draws the page. The first time a failure opens the
  // site's own page; later (another store picked) the page stays as it is.
  function view(where, first) {
    var slow = first ? setTimeout(function () { giveUp('no answer in 7 s'); }, 7000) : 0;
    var variables = { itemId: String(cfg.item), storeId: where.store, zipCode: where.zip || null };
    return ask('product', ITEM, variables).then(function (data) {
      clearTimeout(slow);
      if (first && done) return;
      var product = data.product;
      if (!product || !product.identifiers || !product.identifiers.productLabel) {
        if (first) return giveUp('item not in the data');
        throw new Error('no item');
      }
      done = true;
      var sku = draw(product, where);
      window.scrollTo(0, 0);
      if (!sku) return;
      ask('AisleBayInformationModel', BAY, { storeSkuIds: [sku], storeId: where.store, isPrimary: 'true' })
        .then(showBay).catch(function () { /* no bay shown */ });
    }, function (e) {
      clearTimeout(slow);
      if (first) return giveUp('request failed: ' + (e && e.message));
      throw e;
    });
  }

  function start() {
    var where = place();
    if (!cfg.item) return giveUp('no item number');
    if (!where.store) return giveUp('store not found in cookies');
    if (!window.fetch) return giveUp('no fetch');
    document.body.appendChild(el('div', 'padding:24px 12px;font-size:14px;color:' + GREY + ';text-align:center;', 'Loading item ' + cfg.item + '\u2026'));
    view(where, true);
  }

  // The load this page replaced is dropped from the history, so Back leaves the page in one press.
  try { if (window.HDGenieApp && window.HDGenieApp.ready) window.HDGenieApp.ready(); } catch (e) { /* ignored */ }
  try { start(); } catch (e) { giveUp('error: ' + (e && e.message)); }
})();
