(function () {
  // ---- Synthetic local subscribed guest profile (no real account) ----
  var GUEST_PROFILE_ID = 'guest';
  var GUEST_USER_ID = '';
  var guestJwtPayload = { exp: 4102444800, sub: GUEST_PROFILE_ID, userId: GUEST_USER_ID };
  var fakeJwt = 'eyJhbGciOiJub25lIn0.' + btoa(JSON.stringify(guestJwtPayload)).replace(/=/g, '') + '.guest';
  var guestProfile = {
    id: GUEST_PROFILE_ID,
    name: 'Convidado',
    avatar: '0',
    userId: GUEST_USER_ID,
    pc: '',
    pct: false
  };
  var guestUser = {
    userId: GUEST_USER_ID,
    name: 'Convidado',
    email: '',
    access_token: fakeJwt,
    refresh_token: fakeJwt,
    subscribedProducts: [7, 8, 9, 12, 13, 14]
  };
  function readJson(key, fallback) {
    try {
      var raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch (e) { return fallback; }
  }
  function writeJson(key, value) {
    try { localStorage.setItem(key, JSON.stringify(value)); } catch (e) {}
  }
  function seedGuest() {
    var curUser = readJson('tviplayer_userInfo', null);
    if (!curUser || curUser.userId !== GUEST_USER_ID || curUser.access_token !== fakeJwt ||
        curUser.refresh_token !== fakeJwt || !Array.isArray(curUser.subscribedProducts) ||
        curUser.subscribedProducts.indexOf(7) === -1) {
      writeJson('tviplayer_userInfo', guestUser);
    }
    var curProfile = readJson('tviplayer_profile_data', null);
    if (!curProfile || curProfile.id !== GUEST_PROFILE_ID || curProfile.name !== 'Convidado' ||
        curProfile.userId !== GUEST_USER_ID) {
      writeJson('tviplayer_profile_data', guestProfile);
    }
    if (readJson('tviplayer_profile_id', null) !== GUEST_PROFILE_ID) writeJson('tviplayer_profile_id', GUEST_PROFILE_ID);
    if (readJson('tviplayer_access_token', null) !== fakeJwt) writeJson('tviplayer_access_token', fakeJwt);
    if (readJson('tviplayer_refresh_token', null) !== fakeJwt) writeJson('tviplayer_refresh_token', fakeJwt);
    if (readJson('tvi-valid', null) !== 'true') writeJson('tvi-valid', 'true');
  }
  seedGuest();
  var PROTECTED_KEYS = {
    myList_guest: true,
    _tviplayer_cav: true,
    _tviplayer_pcav: true,
    _tviPlayerLastSync: true,
    tviplayer_userInfo: true,
    tviplayer_profile_id: true,
    tviplayer_profile_data: true,
    tviplayer_access_token: true,
    tviplayer_refresh_token: true,
    'tvi-valid': true
  };
  var origRemoveItem = Storage.prototype.removeItem;
  Storage.prototype.removeItem = function (key) {
    if (PROTECTED_KEYS[key]) return;
    return origRemoveItem.apply(this, arguments);
  };
  setInterval(seedGuest, 1500);

  // ---- Consent / CMP bypass: no cookie consent prompt or consentmanager script ----
  var cmpData = { gdprApplies: false, userChoiceExists: true, consentExists: true };
  window.cmp_proto = 'https:';
  window.cmpmngr = {
    hasExistingUserChoice: true,
    gdprApplies: false,
    consentstring: '',
    getAllPurposesConsent: function () { return []; }
  };
  window.__cmp = function (cmd, arg, cb) {
    if (cmd === 'getCMPData' && typeof cb === 'function') cb(cmpData);
    return true;
  };

  // ---- Network interception ----
  var TRACKING_OR_AD_HOSTS = [
    'pubads.g.doubleclick.net',
    'google-analytics.com',
    'googletagmanager.com',
    'doubleclick.net',
    'titaniclog.iol.pt',
    'smarttopencoded',
    'consentmanager.net',
    'cdn.consentmanager.net',
    'c.delivery.consentmanager.net',
    'cdn.radiantmediatechs.com',
    'jwpltx.com',
    'scribe.jwplayer.com',
    'ping.jwplayer.com',
    'entitlements.jwplayer.com'
  ];
  function isBlockedUrl(url) {
    if (!url) return false;
    var lower = String(url).toLowerCase();
    for (var i = 0; i < TRACKING_OR_AD_HOSTS.length; i++) {
      if (lower.indexOf(TRACKING_OR_AD_HOSTS[i]) !== -1) return true;
    }
    return false;
  }
  function jsonResponse(obj) {
    return new Response(JSON.stringify(obj), {
      status: 200,
      headers: { 'Content-Type': 'application/json' }
    });
  }
  function textResponse(text) {
    return new Response(text, { status: 200, headers: { 'Content-Type': 'application/json' } });
  }
  function myListKey(perfilId) { return 'myList_' + perfilId; }
  function getMyList(perfilId) {
    var raw = readJson(myListKey(perfilId), null) || {};
    var programs = Array.isArray(raw.programas) ? raw.programas : (Array.isArray(raw.programs) ? raw.programs : []);
    var videos = Array.isArray(raw.videos) ? raw.videos : [];
    return { programs: programs, videos: videos };
  }
  function saveMyList(perfilId, list) {
    var normalized = { programs: list.programs || [], videos: list.videos || [] };
    writeJson(myListKey(perfilId), normalized);
    return normalized;
  }
  function apiMyList(list) {
    return { programas: list.programs || [], videos: list.videos || [] };
  }
  function parseBody(body) {
    try { return body ? JSON.parse(body) : null; } catch (e) { return null; }
  }

  var origFetch = window.fetch.bind(window);
  window.fetch = function (input, init) {
    var method = ((init && init.method) || (input && input.method) || 'GET').toUpperCase();
    var url = typeof input === 'string' ? input : (input && input.url) || '';
    var lower = String(url).toLowerCase();

    if (lower.indexOf('smarttopencoded') !== -1) {
      return Promise.resolve(jsonResponse({}));
    }
    if (url.indexOf('titaniclog.iol.pt') !== -1) {
      return Promise.resolve(new Response('', { status: 200 }));
    }
    if (isBlockedUrl(url)) {
      if (lower.indexOf('pubads.g.doubleclick.net') !== -1) {
        return Promise.resolve(new Response('<VAST version="3.0"></VAST>', { status: 200, headers: { 'Content-Type': 'application/xml' } }));
      }
      return Promise.resolve(new Response(null, { status: 204 }));
    }

    if (url.indexOf('/direitos/rights/') !== -1) {
      return Promise.resolve(jsonResponse({ code: '1' }));
    }
    if (url.indexOf('/Subscription-Services/subscription/ative') !== -1) {
      return Promise.resolve(jsonResponse([
        { productId: 7, active: true },
        { productId: 8, active: true },
        { productId: 9, active: true },
        { productId: 12, active: true }
      ]));
    }
    if (url.indexOf('/getgcc/ipdetails') !== -1) {
      return Promise.resolve(new Response('127.0.0.1|PT', { status: 200 }));
    }
    if (url.indexOf('/register/genNewCode') !== -1) {
      return Promise.resolve(jsonResponse({ userCode: 'GUEST' }));
    }
    if (url.indexOf('/register/doCodeAuth') !== -1) {
      return Promise.resolve(jsonResponse({ refresh_token: fakeJwt }));
    }
    if (url.indexOf('/user/') !== -1 && url.indexOf('services.iol.pt') !== -1) {
      return Promise.resolve(jsonResponse(guestUser));
    }
    if (url.indexOf('tviplayer-perfil.iol.pt/perfis/all') !== -1) {
      return Promise.resolve(jsonResponse([guestProfile]));
    }
    if (url.indexOf('tviplayer-perfil.iol.pt/perfis/minha-lista/all') !== -1) {
      var allUrl = new URL(url);
      var allPerfil = allUrl.searchParams.get('perfilId') || GUEST_PROFILE_ID;
      var allType = (allUrl.searchParams.get('type') || '').toUpperCase();
      var allList = getMyList(allPerfil);
      if (allType === 'PRG' || allType === 'PROGRAMA' || allType === 'PROGRAMAS') allList.programs = [];
      else if (allType === 'VOD' || allType === 'VIDEO' || allType === 'VIDEOS') allList.videos = [];
      else { allList.programs = []; allList.videos = []; }
      saveMyList(allPerfil, allList);
      return Promise.resolve(textResponse(JSON.stringify(apiMyList(allList))));
    }
    if (url.indexOf('tviplayer-perfil.iol.pt/perfis/minha-lista') !== -1) {
      var listUrl = new URL(url);
      var perfilId = listUrl.searchParams.get('perfilId') || GUEST_PROFILE_ID;
      var itemId = listUrl.searchParams.get('itemId');
      var list = getMyList(perfilId);
      var item = parseBody(init && init.body);
      if (method === 'PUT' && item) {
        var isProgram = item.tipo === 'PRG' || item.tipo === 'PROGRAMA';
        var target = isProgram ? list.programs : list.videos;
        if (!target.some(function (x) { return x && String(x.id) === String(item.id); })) target.push(item);
      } else if (method === 'DELETE') {
        if (itemId) {
          list.programs = list.programs.filter(function (x) { return String(x && x.id) !== String(itemId); });
          list.videos = list.videos.filter(function (x) { return String(x && x.id) !== String(itemId); });
        } else {
          list.programs = [];
          list.videos = [];
        }
      }
      saveMyList(perfilId, list);
      return Promise.resolve(textResponse(JSON.stringify(apiMyList(list))));
    }
    if (url.indexOf('tviplayer-perfil.iol.pt/batch') !== -1) {
      var batchUrl = new URL(url);
      var batchPerfil = batchUrl.searchParams.get('perfilId') || GUEST_PROFILE_ID;
      var batchList = getMyList(batchPerfil);
      var items = parseBody(init && init.body) || [];
      (Array.isArray(items) ? items : [items]).forEach(function (item) {
        if (!item) return;
        var arr = (item.tipo === 'PRG' || item.tipo === 'PROGRAMA') ? batchList.programs : batchList.videos;
        if (!arr.some(function (x) { return x && String(x.id) === String(item.id); })) arr.push(item);
      });
      saveMyList(batchPerfil, batchList);
      return Promise.resolve(textResponse(JSON.stringify(apiMyList(batchList))));
    }
    if (url.indexOf('tviplayer-perfil.iol.pt/cav/sync') !== -1) {
      var payload = parseBody(init && init.body) || [];
      var first = Array.isArray(payload) ? payload[0] : payload;
      var synced = { perfilId: (first && first.perfilId) || GUEST_PROFILE_ID, videos: (first && first.videos) || [] };
      writeJson('_tviplayer_cav', synced);
      return Promise.resolve(textResponse(JSON.stringify(synced)));
    }
    if (url.indexOf('tviplayer-perfil.iol.pt/cav') !== -1) {
      var cavList = readJson('_tviplayer_cav', null) || { videos: [] };
      if (!Array.isArray(cavList.videos)) cavList.videos = [];
      return Promise.resolve(jsonResponse(cavList));
    }
    if (url.indexOf('tviplayer-perfil.iol.pt/perfis/save') !== -1 ||
        url.indexOf('tviplayer-perfil.iol.pt/perfis/delete') !== -1 ||
        url.indexOf('/reset-pin') !== -1) {
      return Promise.resolve(textResponse(JSON.stringify({ ok: true })));
    }
    if (url.indexOf('/bondCode') !== -1) {
      return Promise.resolve(jsonResponse({ valid: true }));
    }
    return origFetch(input, init);
  };

  // ---- XMLHttpRequest blocking for ads/tracking ----
  var origXhrOpen = XMLHttpRequest.prototype.open;
  var origXhrSend = XMLHttpRequest.prototype.send;
  XMLHttpRequest.prototype.open = function (method, url) {
    this.__modUrl = url;
    return origXhrOpen.apply(this, arguments);
  };
  XMLHttpRequest.prototype.send = function () {
    var xhr = this;
    if (isBlockedUrl(xhr.__modUrl)) {
      var body = String(xhr.__modUrl).toLowerCase().indexOf('doubleclick') !== -1 ? '<VAST version="3.0"></VAST>' : '';
      try {
        Object.defineProperty(xhr, 'readyState', { value: 4, configurable: true });
        Object.defineProperty(xhr, 'status', { value: 200, configurable: true });
        Object.defineProperty(xhr, 'responseText', { value: body, configurable: true });
        Object.defineProperty(xhr, 'response', { value: body, configurable: true });
      } catch (e) {}
      setTimeout(function () {
        try { xhr.onreadystatechange && xhr.onreadystatechange(); } catch (e) {}
        try { xhr.onload && xhr.onload(); } catch (e) {}
        try { xhr.dispatchEvent(new Event('load')); } catch (e) {}
      }, 0);
      return;
    }
    return origXhrSend.apply(this, arguments);
  };

  // ---- Block tracking/ad scripts, images and beacons ----
  if (navigator.sendBeacon) {
    var origBeacon = navigator.sendBeacon.bind(navigator);
    navigator.sendBeacon = function (url, data) {
      if (isBlockedUrl(url)) return true;
      return origBeacon(url, data);
    };
  }
  function nodeHasBlockedUrl(node) {
    try {
      if (!node) return false;
      var src = node.src || node.href || '';
      if (src && isBlockedUrl(src)) return true;
      if (node.getAttribute) {
        var attr = node.getAttribute('src') || node.getAttribute('href') || '';
        if (attr && isBlockedUrl(attr)) return true;
      }
    } catch (e) {}
    return false;
  }
  var imgSrcDesc = Object.getOwnPropertyDescriptor(HTMLImageElement.prototype, 'src');
  if (imgSrcDesc && imgSrcDesc.set) {
    Object.defineProperty(HTMLImageElement.prototype, 'src', {
      configurable: true,
      enumerable: imgSrcDesc.enumerable,
      get: imgSrcDesc.get,
      set: function (value) {
        if (isBlockedUrl(value)) return;
        return imgSrcDesc.set.call(this, value);
      }
    });
  }
  var origSetAttribute = Element.prototype.setAttribute;
  Element.prototype.setAttribute = function (name, value) {
    if (String(name).toLowerCase() === 'src' && isBlockedUrl(value)) return;
    return origSetAttribute.apply(this, arguments);
  };
  var origAppendChild = Node.prototype.appendChild;
  Node.prototype.appendChild = function (node) {
    if (nodeHasBlockedUrl(node)) return node;
    return origAppendChild.apply(this, arguments);
  };
  var origInsertBefore = Node.prototype.insertBefore;
  Node.prototype.insertBefore = function (node) {
    if (nodeHasBlockedUrl(node)) return node;
    return origInsertBefore.apply(this, arguments);
  };
  if (Element.prototype.append) {
    var origAppend = Element.prototype.append;
    Element.prototype.append = function () {
      var args = Array.prototype.slice.call(arguments);
      for (var i = 0; i < args.length; i++) {
        if (nodeHasBlockedUrl(args[i])) args.splice(i--, 1);
      }
      return origAppend.apply(this, args);
    };
  }
})();
