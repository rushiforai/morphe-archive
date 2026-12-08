/* Zaxor Discord X0R Zero-Hardcoded-Metro-ID Hermes Runtime (Pure 7-bit ASCII, Fail-Open) */
(function (G) {
  "use strict";
  if (G.__ZAXOR_DISCORD_LOADED__) return;
  G.__ZAXOR_DISCORD_LOADED__ = true;

  var BUILD_FEATURES = /*__ZAXOR_FEATURES__*/{};
  var liveCfg = {
    paused: false,
    features: Object.create(null),
    keywords: []
  };
  for (var bk in BUILD_FEATURES) {
    if (Object.prototype.hasOwnProperty.call(BUILD_FEATURES, bk)) {
      liveCfg.features[bk] = !!BUILD_FEATURES[bk];
    }
  }

  var hits = Object.create(null);
  var hookedModules = Object.create(null);
  var quietSeen = typeof WeakSet === "function" ? new WeakSet() : null;
  var wrappedFns = typeof WeakSet === "function" ? new WeakSet() : null;
  var voiceState = {
    joinedAt: 0,
    joinedMonoMs: 0,
    channelId: null,
    mutedChannelId: null,
    selfUserId: null,
    selfDeaf: false,
    timerHandle: null,
    emptyTimerHandle: null,
    deafTimerHandle: null,
    alerted60m: false,
    peersByChannel: Object.create(null)
  };
  var draftsMap = Object.create(null);
  var voiceMuteFn = null;
  var selectVoiceChannelFn = null;
  var getVoiceStatesForChannelFn = null;
  var updateGuildNotifFn = null;
  var collapseFoldersFn = null;
  var linkingOpenUrlFn = null;
  var linkingCanOpenUrlFn = null;
  var pinMessageFn = null;
  var unpinMessageFn = null;
  var clipboardSetStringFn = null;
  var cachedFileModule = null;
  var initialSyncFired = false;
  var lastCfgRefreshMs = 0;
  var connectionOpenMonoMs = -1;
  var lastAutoMuteMonoMs = -1;
  var knownGuilds = Object.create(null);
  var autoMutedGuilds = Object.create(null);
  var pendingInviteConfirm = { channelId: null, content: null, atMonoMs: -1 };
  var pendingMentionConfirm = { channelId: null, content: null, atMonoMs: -1 };
  var lastSentRecord = { channelId: null, content: null, atMonoMs: -1 };

  function seedGuildVoiceStates(guild) {
    if (!guild) return;
    var list = Array.isArray(guild.voice_states) ? guild.voice_states : (Array.isArray(guild.voiceStates) ? guild.voiceStates : null);
    if (!list) return;
    for (var i = 0; i < list.length; i++) {
      var vs = list[i];
      var uid = vs && (vs.user_id || vs.userId);
      var chId = vs && (vs.channel_id || vs.channelId);
      if (uid && chId) {
        if (!voiceState.peersByChannel[chId]) voiceState.peersByChannel[chId] = Object.create(null);
        voiceState.peersByChannel[chId][String(uid)] = true;
      }
    }
  }

  function countOtherVoicePeers(channelId) {
    if (!channelId) return 0;
    if (typeof getVoiceStatesForChannelFn === "function") {
      try {
        var states = getVoiceStatesForChannelFn(channelId);
        if (states && typeof states === "object") {
          var cnt = 0;
          var keys = Object.keys(states);
          for (var k = 0; k < keys.length; k++) {
            var uid = keys[k];
            if (uid && uid !== voiceState.selfUserId) cnt++;
          }
          return cnt;
        }
      } catch (_) {}
    }
    var peers = voiceState.peersByChannel[channelId];
    var other = 0;
    if (peers) {
      for (var pUid in peers) {
        if (Object.prototype.hasOwnProperty.call(peers, pUid) && pUid !== voiceState.selfUserId) other++;
      }
    }
    return other;
  }

  function setPropSafe(obj, key, value) {
    if (!obj || typeof obj !== "object") return obj;
    try {
      var desc = Object.getOwnPropertyDescriptor(obj, key);
      if (!Object.isFrozen(obj) && (!desc || desc.writable)) {
        obj[key] = value;
        return obj;
      }
    } catch (_) {}
    var patch = {};
    patch[key] = value;
    return Object.assign({}, obj, patch);
  }

  function monoNowMs() {
    try {
      if (G.performance && typeof G.performance.now === "function") {
        var t = Math.floor(G.performance.now());
        if (isFinite(t) && t >= 0) return t;
      }
    } catch (_) {}
    return Date.now();
  }

  function stopVoiceTimerHandle() {
    if (voiceState.timerHandle && typeof clearInterval === "function") {
      try { clearInterval(voiceState.timerHandle); } catch (_) {}
    }
    voiceState.timerHandle = null;
  }

  function clearVoiceTimer() {
    stopVoiceTimerHandle();
    voiceState.alerted60m = false;
  }

  function clearVoiceAutoLeaveTimers() {
    if (voiceState.emptyTimerHandle && typeof clearTimeout === "function") {
      try { clearTimeout(voiceState.emptyTimerHandle); } catch (_) {}
    }
    voiceState.emptyTimerHandle = null;
    if (voiceState.deafTimerHandle && typeof clearTimeout === "function") {
      try { clearTimeout(voiceState.deafTimerHandle); } catch (_) {}
    }
    voiceState.deafTimerHandle = null;
  }

  function scheduleEmptyVoiceLeave() {
    if (voiceState.emptyTimerHandle && typeof clearTimeout === "function") {
      try { clearTimeout(voiceState.emptyTimerHandle); } catch (_) {}
    }
    voiceState.emptyTimerHandle = null;
    if (!isOn("leave_empty_voice") || !voiceState.channelId || typeof setTimeout !== "function") return;
    var targetChannel = voiceState.channelId;
    voiceState.emptyTimerHandle = setTimeout(function () {
      voiceState.emptyTimerHandle = null;
      if (!isOn("leave_empty_voice") || voiceState.channelId !== targetChannel) return;
      if (countOtherVoicePeers(targetChannel) === 0 && typeof selectVoiceChannelFn === "function") {
        recordHit("leave_empty_voice");
        try { selectVoiceChannelFn(null); } catch (_) {}
      }
    }, 90000);
  }

  function scheduleDeafVoiceLeave() {
    if (voiceState.deafTimerHandle && typeof clearTimeout === "function") {
      try { clearTimeout(voiceState.deafTimerHandle); } catch (_) {}
    }
    voiceState.deafTimerHandle = null;
    if (!isOn("leave_when_deafened") || !voiceState.channelId || !voiceState.selfDeaf || typeof setTimeout !== "function") return;
    var targetChannel = voiceState.channelId;
    voiceState.deafTimerHandle = setTimeout(function () {
      voiceState.deafTimerHandle = null;
      if (!isOn("leave_when_deafened") || voiceState.channelId !== targetChannel || !voiceState.selfDeaf) return;
      if (typeof selectVoiceChannelFn === "function") {
        recordHit("leave_when_deafened");
        try { selectVoiceChannelFn(null); } catch (_) {}
      }
    }, 900000);
  }

  function startVoiceTimer() {
    clearVoiceTimer();
    if (!isOn("voice_call_timer_alert") || typeof setInterval !== "function") return;
    voiceState.timerHandle = setInterval(function () {
      if (!voiceState.channelId || !voiceState.joinedMonoMs) {
        clearVoiceTimer();
        return;
      }
      var elapsedSec = Math.floor((monoNowMs() - voiceState.joinedMonoMs) / 1000);
      if (elapsedSec >= 3600 && !voiceState.alerted60m) {
        voiceState.alerted60m = true;
        stopVoiceTimerHandle();
        recordHit("voice_call_timer_alert");
        bridgeCall("voice_elapsed", String(elapsedSec), "");
      }
    }, 30000);
  }

  function safeStoreListen(store, listener) {
    if (!store || typeof listener !== "function") return function () {};
    try {
      if (typeof store.addChangeListener === "function") {
        store.addChangeListener(listener);
        return function () {
          try {
            if (typeof store.removeChangeListener === "function") store.removeChangeListener(listener);
          } catch (_) {}
        };
      }
    } catch (_) {}
    return function () {};
  }

  function safeWrap(obj, key, makeWrapper) {
    try {
      var orig = obj[key];
      if (typeof orig !== "function") return false;
      if (wrappedFns && wrappedFns.has(orig)) return false;
      var wrapped = makeWrapper(orig);
      if (wrappedFns) wrappedFns.add(wrapped);
      var desc = Object.getOwnPropertyDescriptor(obj, key);
      if (desc && !desc.writable && desc.configurable) {
        Object.defineProperty(obj, key, { configurable: true, enumerable: !!desc.enumerable, writable: true, value: wrapped });
        return true;
      }
      if (!desc || desc.writable) {
        obj[key] = wrapped;
        return true;
      }
    } catch (_) {}
    return false;
  }

  function refreshConfigIfStale() {
    var now = Date.now();
    if (now - lastCfgRefreshMs > 8000) {
      lastCfgRefreshMs = now;
      refreshConfig();
    }
  }

  var TRACKING_PARAMS = Object.create(null);
  var TP_LIST = [
    "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
    "fbclid", "gclid", "dclid", "msclkid", "igsh", "igshid", "si", "ref_src",
    "_ga", "_gl", "mc_cid", "mc_eid", "pp", "ved", "ei"
  ];
  for (var tpi = 0; tpi < TP_LIST.length; tpi++) TRACKING_PARAMS[TP_LIST[tpi]] = 1;

  function isOn(id) {
    if (liveCfg.paused) return false;
    return !!liveCfg.features[id];
  }

  function recordHit(tag) {
    hits[tag] = (hits[tag] || 0) + 1;
    if (hits[tag] === 1 || hits[tag] % 25 === 0) {
      bridgeCall("hit", tag, String(hits[tag]));
    }
  }

  function getFileModule() {
    if (cachedFileModule && typeof cachedFileModule.moveFile === "function") return cachedFileModule;
    var names = ["NativeFileModule", "RTNFileManager", "FileModule", "DCDFileManager"];
    try {
      if (G.__turboModuleProxy) {
        for (var i = 0; i < names.length; i++) {
          var fm = G.__turboModuleProxy(names[i]);
          if (fm && typeof fm.moveFile === "function") {
            cachedFileModule = fm;
            return fm;
          }
        }
      }
      if (G.nativeModuleProxy) {
        for (var j = 0; j < names.length; j++) {
          var fm2 = G.nativeModuleProxy[names[j]];
          if (fm2 && typeof fm2.moveFile === "function") {
            cachedFileModule = fm2;
            return fm2;
          }
        }
      }
      if (G.NativeModules) {
        for (var k = 0; k < names.length; k++) {
          var fm3 = G.NativeModules[names[k]];
          if (fm3 && typeof fm3.moveFile === "function") {
            cachedFileModule = fm3;
            return fm3;
          }
        }
      }
    } catch (_) {}
    return null;
  }

  function bridgeCall(cmd, arg1, arg2, cb) {
    try {
      var fm = getFileModule();
      if (!fm || typeof fm.moveFile !== "function") return;
      var p = fm.moveFile("zaxor-discord-v1:" + cmd, arg1 || "", arg2 || "");
      if (p && typeof p.then === "function" && typeof cb === "function") {
        p.then(function (val) { try { cb(val); } catch (_) {} }, function () {});
      }
    } catch (_) {}
  }

  function refreshConfig() {
    bridgeCall("config", "", "", function (raw) {
      if (typeof raw !== "string" || !raw) return;
      try {
        var parsed = JSON.parse(raw);
        if (typeof parsed.paused === "boolean") liveCfg.paused = parsed.paused;
        if (parsed.features && typeof parsed.features === "object") {
          for (var k in parsed.features) {
            if (Object.prototype.hasOwnProperty.call(parsed.features, k)) {
              liveCfg.features[k] = !!parsed.features[k];
            }
          }
        }
        if (typeof parsed.keywords === "string") {
          var parts = parsed.keywords.split(",");
          var out = [];
          for (var i = 0; i < parts.length; i++) {
            var kw = parts[i].trim().toLowerCase();
            if (kw.length >= 2) out.push(kw);
          }
          liveCfg.keywords = out;
        }
      } catch (_) {}
    });
  }

  function cleanUrl(url) {
    if (typeof url !== "string" || url.indexOf("?") < 0) return url;
    var hashIdx = url.indexOf("#");
    var qIdx = url.indexOf("?");
    if (hashIdx >= 0 && hashIdx < qIdx) return url;
    var base = url.slice(0, qIdx);
    var query = hashIdx >= 0 ? url.slice(qIdx + 1, hashIdx) : url.slice(qIdx + 1);
    var frag = hashIdx >= 0 ? url.slice(hashIdx) : "";
    if (!query) return base + frag;
    var pairs = query.split("&");
    var kept = [];
    for (var i = 0; i < pairs.length; i++) {
      var pair = pairs[i];
      if (!pair) continue;
      var eq = pair.indexOf("=");
      var key = (eq >= 0 ? pair.slice(0, eq) : pair).toLowerCase();
      if (TRACKING_PARAMS[key] || key.indexOf("utm_") === 0) continue;
      kept.push(pair);
    }
    return kept.length ? (base + "?" + kept.join("&") + frag) : (base + frag);
  }

  function cleanTextUrls(text) {
    if (typeof text !== "string" || text.indexOf("http") < 0) return text;
    return text.replace(/https?:\/\/[^\s<>()]+/gi, function (u) {
      var cleaned = cleanUrl(u);
      if (cleaned !== u) recordHit("clean_tracking_links");
      return cleaned;
    });
  }

  function rewriteEmbedSegment(seg) {
    var changed = false;
    var out = seg
      .replace(/(^|\s)https?:\/\/(?:www\.|mobile\.)?(?:twitter\.com|x\.com)(\/[A-Za-z0-9_]+\/status\/\d+)/gi, function (_, pre, rest) {
        changed = true;
        return pre + "https://fxtwitter.com" + rest;
      })
      .replace(/(^|\s)https?:\/\/(?:www\.)?instagram\.com(\/(?:p|reel|reels)\/[A-Za-z0-9_-]+)/gi, function (_, pre, rest) {
        changed = true;
        return pre + "https://ddinstagram.com" + rest;
      })
      .replace(/(^|\s)https?:\/\/(?:www\.|vm\.|vt\.)?tiktok\.com(\/[^\s<>()]+)/gi, function (_, pre, rest) {
        changed = true;
        return pre + "https://vxtiktok.com" + rest;
      })
      .replace(/(^|\s)https?:\/\/(?:www\.|old\.|np\.)?reddit\.com(\/r\/[^\s<>()]+)/gi, function (_, pre, rest) {
        changed = true;
        return pre + "https://rxddit.com" + rest;
      });
    if (changed) recordHit("fix_social_embeds");
    return out;
  }

  function fixSocialEmbeds(text) {
    if (typeof text !== "string" || text.indexOf("http") < 0) return text;
    var parts = text.split(/(```[\s\S]*?```)/g);
    for (var i = 0; i < parts.length; i += 2) {
      parts[i] = rewriteEmbedSegment(parts[i]);
    }
    return parts.join("");
  }

  function expandTimestamps(text) {
    if (typeof text !== "string" || text.indexOf("@") < 0) return text;
    var nowSec = Math.floor(Date.now() / 1000);
    var changed = false;
    var out = text.replace(/@now\b/gi, function () {
      changed = true;
      return "<t:" + nowSec + ":R>";
    }).replace(/@(?:\+|in\s+)(\d+)([mhd])\b/gi, function (full, nStr, unit) {
      var n = parseInt(nStr, 10);
      if (!isFinite(n) || n <= 0) return full;
      var u = unit.toLowerCase();
      var mult = u === "d" ? 86400 : (u === "h" ? 3600 : 60);
      changed = true;
      return "<t:" + (nowSec + n * mult) + ":R>";
    });
    if (changed) recordHit("timestamp_shortcuts");
    return out;
  }

  function luhnValid(digits) {
    if (!digits || digits.length < 13 || digits.length > 19) return false;
    var sum = 0;
    var dbl = false;
    for (var i = digits.length - 1; i >= 0; i--) {
      var n = digits.charCodeAt(i) - 48;
      if (n < 0 || n > 9) return false;
      if (dbl) {
        n *= 2;
        if (n > 9) n -= 9;
      }
      sum += n;
      dbl = !dbl;
    }
    return (sum % 10) === 0;
  }

  function hasSecretRisk(text) {
    if (typeof text !== "string" || !text) return null;
    if (/mfa\.[A-Za-z0-9_-]{20,}/.test(text)) {
      return "Discord MFA authentication token";
    }
    if (/[A-Za-z0-9_-]{24,28}\.[A-Za-z0-9_-]{6}\.[A-Za-z0-9_-]{25,45}/.test(text)) {
      return "Discord authentication token";
    }
    if (/https?:\/\/(?:ptb\.|canary\.)?discord(?:app)?\.com\/api\/webhooks\/\d+\/[A-Za-z0-9_-]{20,}/i.test(text)) {
      return "Discord webhook secret URL";
    }
    if (/-----BEGIN [A-Z ]*PRIVATE KEY-----/.test(text)) {
      return "Private cryptographic key";
    }
    if (/\b(?:AKIA|ASIA)[0-9A-Z]{16}\b/.test(text)) {
      return "AWS access key ID";
    }
    if (/\b(?:ghp|gho|ghu|ghs|ghr)_[A-Za-z0-9]{36}\b/.test(text) || /\bgithub_pat_[A-Za-z0-9_]{22,}\b/.test(text)) {
      return "GitHub personal access token";
    }
    if (/\bsk-(?:proj-|ant-|live-|test-)?[A-Za-z0-9_-]{20,}\b/.test(text)) {
      return "API secret key";
    }
    if (/\bBearer\s+[A-Za-z0-9._~+/=-]{20,}\b/i.test(text)) {
      return "Bearer authorization token";
    }
    var cardMatches = text.match(/\b(?:\d[ -]?){13,19}\b/g);
    if (cardMatches) {
      for (var ci = 0; ci < cardMatches.length; ci++) {
        var digits = cardMatches[ci].replace(/[ -]/g, "");
        if (/^(?:4\d{12}(?:\d{3})?|5[1-5]\d{14}|2(?:22[1-9]|2[3-9]\d|[3-6]\d{2}|7[01]\d|720)\d{12}|3[47]\d{13})$/.test(digits) && luhnValid(digits)) {
          return "Payment card number";
        }
      }
    }
    return null;
  }

  function splitMessageText(text, limit, maxChunks) {
    var chunks = [];
    var remaining = text;
    while (remaining.length > limit && chunks.length < maxChunks - 1) {
      var cut = remaining.lastIndexOf("\n", limit);
      if (cut < Math.floor(limit * 0.5)) cut = remaining.lastIndexOf(" ", limit);
      if (cut < Math.floor(limit * 0.5)) cut = limit;
      chunks.push(remaining.slice(0, cut).trimEnd());
      remaining = remaining.slice(cut).trimStart();
    }
    if (remaining.length > 0) chunks.push(remaining.slice(0, limit));
    return chunks;
  }

  function delayMs(ms) {
    return new Promise(function (resolve) {
      if (typeof setTimeout === "function") setTimeout(resolve, ms);
      else resolve();
    });
  }

  function stripCdnDownscale(url) {
    if (typeof url !== "string") return url;
    if (!/^https:\/\/(?:cdn\.discordapp\.com|media\.discordapp\.net)\//i.test(url)) return url;
    var qIdx = url.indexOf("?");
    if (qIdx < 0) return url;
    var hashIdx = url.indexOf("#");
    if (hashIdx >= 0 && hashIdx < qIdx) return url;
    var base = url.slice(0, qIdx);
    var query = hashIdx >= 0 ? url.slice(qIdx + 1, hashIdx) : url.slice(qIdx + 1);
    var frag = hashIdx >= 0 ? url.slice(hashIdx) : "";
    var pairs = query.split("&");
    var kept = [];
    var stripped = false;
    for (var i = 0; i < pairs.length; i++) {
      var p = pairs[i];
      var eq = p.indexOf("=");
      var k = (eq >= 0 ? p.slice(0, eq) : p).toLowerCase();
      if (k === "width" || k === "height" || k === "format" || k === "quality") {
        stripped = true;
        continue;
      }
      if (p) kept.push(p);
    }
    if (stripped) recordHit("full_res_images");
    return kept.length ? (base + "?" + kept.join("&") + frag) : (base + frag);
  }

  function anonymizeFilename(name) {
    if (typeof name !== "string" || !name) return name;
    var dot = name.lastIndexOf(".");
    var ext = (dot > 0 && dot >= name.length - 8) ? name.slice(dot).toLowerCase().replace(/[^a-z0-9.]/g, "") : "";
    var rnd = Math.floor(Math.random() * 1e9).toString(36) + Date.now().toString(36).slice(-4);
    recordHit("anonymous_file_names");
    return "media_" + rnd + ext;
  }

  function divideDecimalString(decStr, divisor) {
    var rem = 0;
    var quot = 0;
    for (var i = 0; i < decStr.length; i++) {
      var d = decStr.charCodeAt(i) - 48;
      if (d < 0 || d > 9) return NaN;
      rem = rem * 10 + d;
      var q = Math.floor(rem / divisor);
      quot = quot * 10 + q;
      rem = rem - q * divisor;
    }
    return quot;
  }

  function decodeSnowflakeDate(id) {
    if (typeof id !== "string" || !/^\d{17,20}$/.test(id)) return null;
    try {
      var offsetMs = divideDecimalString(id, 4194304);
      if (!isFinite(offsetMs) || offsetMs < 0) return null;
      var ms = offsetMs + 1420070400000;
      if (!isFinite(ms)) return null;
      return new Date(ms).toISOString().slice(0, 10);
    } catch (_) {
      return null;
    }
  }

  function applyKeywordSpoiler(msg) {
    if (!msg || typeof msg.content !== "string" || !liveCfg.keywords.length) return msg;
    var lower = msg.content.toLowerCase();
    for (var i = 0; i < liveCfg.keywords.length; i++) {
      if (lower.indexOf(liveCfg.keywords[i]) >= 0) {
        if (msg.content.indexOf("||") !== 0) {
          recordHit("local_bookmarks_filter");
          return setPropSafe(msg, "content", "||" + msg.content + "||");
        }
        return msg;
      }
    }
    return msg;
  }

  function extractHost(url) {
    var m = /^https?:\/\/([^/?#\s>]+)/i.exec(url);
    if (!m) return null;
    var authority = m[1];
    var atIdx = authority.lastIndexOf("@");
    if (atIdx >= 0) authority = authority.slice(atIdx + 1);
    return authority.toLowerCase();
  }

  function revealMarkdownLinks(msg) {
    if (!msg || typeof msg.content !== "string" || msg.content.indexOf("](") < 0) return msg;
    var next = msg.content.replace(/\[([^\]\[\r\n]{1,512})\]\(<?(https?:\/\/[^>\s)]+)>?(?:\s+"[^"]*")?\)/gi, function (full, label, url) {
      var host = extractHost(url);
      if (!host || label.toLowerCase().indexOf(host) >= 0) return full;
      recordHit("reveal_masked_links");
      return "[" + label + " (" + host + ")](" + url + ")";
    });
    if (next !== msg.content) return setPropSafe(msg, "content", next);
    return msg;
  }

  // Linear-time code splitter: preserves fenced ```...``` and inline `...` code spans untouched.
  function transformOutsideCode(text, fn) {
    if (typeof text !== "string" || !text) return text;
    var out = "";
    var i = 0;
    var n = text.length;
    var plainStart = 0;
    while (i < n) {
      if (text.charCodeAt(i) === 96) {
        var ticks = 1;
        while (i + ticks < n && text.charCodeAt(i + ticks) === 96) ticks++;
        var fence = text.slice(i, i + ticks);
        var closeIdx = text.indexOf(fence, i + ticks);
        if (closeIdx >= 0) {
          if (i > plainStart) out += fn(text.slice(plainStart, i));
          out += text.slice(i, closeIdx + ticks);
          i = closeIdx + ticks;
          plainStart = i;
          continue;
        }
        i += ticks;
        continue;
      }
      i++;
    }
    if (plainStart < n) out += fn(text.slice(plainStart));
    return out;
  }

  function hasInviteLink(text) {
    var found = false;
    transformOutsideCode(text, function (seg) {
      if (!found && /(?:https?:\/\/)?(?:www\.)?(?:discord\.gg|discord(?:app)?\.com\/invite)\/[A-Za-z0-9-]{2,}/i.test(seg)) {
        found = true;
      }
      return seg;
    });
    return found;
  }

  function hasMassMention(text) {
    var found = false;
    transformOutsideCode(text, function (seg) {
      if (!found && (/(^|[\s([{"'])@(?:everyone|here)(?=$|[\s.,!?;:\])}"'])/i.test(seg) || /<@&\d{17,20}>/.test(seg))) {
        found = true;
      }
      return seg;
    });
    return found;
  }

  function normalizeAllCaps(text) {
    if (typeof text !== "string" || text.length < 12) return text;
    var upper = 0;
    var letters = 0;
    transformOutsideCode(text, function (seg) {
      var noUrl = seg.replace(/https?:\/\/[^\s<>()]+/gi, " ");
      for (var i = 0; i < noUrl.length; i++) {
        var c = noUrl.charCodeAt(i);
        if (c >= 65 && c <= 90) { upper++; letters++; }
        else if (c >= 97 && c <= 122) { letters++; }
      }
      return seg;
    });
    if (letters < 12 || (upper / letters) < 0.85) return text;
    recordHit("caps_lock_guard");
    return transformOutsideCode(text, function (seg) {
      var tokens = seg.split(/(https?:\/\/[^\s<>()]+|<[@#a:!?&][^>]+>)/gi);
      for (var ti = 0; ti < tokens.length; ti += 2) {
        var low = tokens[ti].toLowerCase();
        low = low.replace(/(^|[.!?]\s+)([a-z])/g, function (_, pre, ch) { return pre + ch.toUpperCase(); });
        low = low.replace(/(^|[\s([{"'])i(?=$|[\s.,!?;:'\])}"'])/g, "$1I");
        tokens[ti] = low;
      }
      return tokens.join("");
    });
  }

  function wrapLinksSuppressEmbeds(text) {
    if (typeof text !== "string" || text.indexOf("http") < 0) return text;
    var changed = false;
    var res = transformOutsideCode(text, function (seg) {
      return seg.replace(/(^|[\s])(https?:\/\/[^\s<>()]+)/gi, function (full, pre, url) {
        changed = true;
        return pre + "<" + url + ">";
      });
    });
    if (changed) recordHit("suppress_link_embeds");
    return res;
  }

  function capitalizeFirstLetter(text) {
    if (typeof text !== "string" || !text) return text;
    if (/^\s*(?:\/|@|#|https?:\/\/|<|`)/i.test(text)) return text;
    var changed = false;
    var out = text.replace(/^(\s*)([a-z])/, function (_, sp, ch) {
      changed = true;
      return sp + ch.toUpperCase();
    });
    if (changed) recordHit("capitalize_first_letter");
    return out;
  }

  var EMOTICON_MAP = {
    ":)": ":slight_smile:",
    ":-)": ":slight_smile:",
    ":(": ":frowning:",
    ":-(": ":frowning:",
    ":D": ":grin:",
    ":-D": ":grin:",
    ";)": ":wink:",
    ";-)": ":wink:",
    ":P": ":stuck_out_tongue:",
    ":-P": ":stuck_out_tongue:",
    "<3": ":heart:",
    ":/": ":confused:"
  };

  function convertEmoticons(text) {
    if (typeof text !== "string" || !text) return text;
    var changed = false;
    var out = transformOutsideCode(text, function (seg) {
      var parts = seg.split(/(https?:\/\/[^\s<>()]+)/gi);
      for (var i = 0; i < parts.length; i += 2) {
        parts[i] = parts[i].replace(/(^|\s)(:-?\)|:-?\(|:-?D|;-?\)|:-?P|<3|:\/)(?=$|\s|[.,!?])/g, function (_, pre, emo) {
          var rep = EMOTICON_MAP[emo];
          if (!rep) return pre + emo;
          changed = true;
          return pre + rep;
        });
      }
      return parts.join("");
    });
    if (changed) recordHit("emoticons_to_emoji");
    return out;
  }

  function stripTrailingHorizontalWs(s) {
    var lines = s.split("\n");
    for (var li = 0; li < lines.length; li++) {
      var line = lines[li];
      var hasCr = line.length > 0 && line.charCodeAt(line.length - 1) === 13;
      var origEnd = hasCr ? line.length - 1 : line.length;
      var end = origEnd;
      while (end > 0) {
        var c = line.charCodeAt(end - 1);
        if (c !== 32 && c !== 9) break;
        end--;
      }
      if (end !== origEnd) {
        lines[li] = line.slice(0, end) + (hasCr ? "\r" : "");
      }
    }
    return lines.join("\n");
  }

  function tidyOutgoingText(text) {
    if (typeof text !== "string" || !text) return text;
    var changed = false;
    var parts = text.split(/(```[\s\S]*?```)/g);
    for (var i = 0; i < parts.length; i += 2) {
      var cleaned = stripTrailingHorizontalWs(parts[i]).replace(/\n{3,}/g, "\n\n");
      if (cleaned !== parts[i]) {
        changed = true;
        parts[i] = cleaned;
      }
    }
    if (changed) recordHit("tidy_outgoing_text");
    return parts.join("");
  }

  function clampRepeatedChars(text) {
    if (typeof text !== "string" || text.length < 6) return text;
    var changed = false;
    var out = transformOutsideCode(text, function (seg) {
      var parts = seg.split(/(https?:\/\/[^\s<>()]+|<[@#a:!?&][^>]+>)/gi);
      for (var i = 0; i < parts.length; i += 2) {
        var next = parts[i].replace(/([A-Za-z])\1{5,}/g, function (_, ch) {
          changed = true;
          return ch + ch + ch + ch + ch;
        });
        parts[i] = next;
      }
      return parts.join("");
    });
    if (changed) recordHit("clamp_repeated_chars");
    return out;
  }

  function expandDiceAndCoin(text, rngFn) {
    if (typeof text !== "string" || text.indexOf("@") < 0) return text;
    var rand = typeof rngFn === "function" ? rngFn : Math.random;
    var changed = false;
    var out = transformOutsideCode(text, function (seg) {
      var s = seg.replace(/(^|\s)@flip\b/gi, function (_, pre) {
        changed = true;
        return pre + "[Flip: " + (rand() < 0.5 ? "Heads" : "Tails") + "]";
      });
      s = s.replace(/(^|\s)@roll(?:\s+(\d{1,2})d(\d{1,4}))?\b/gi, function (_, pre, cntStr, sidesStr) {
        var count = cntStr ? parseInt(cntStr, 10) : 1;
        var sides = sidesStr ? parseInt(sidesStr, 10) : 6;
        if (!isFinite(count) || count < 1) count = 1;
        if (count > 20) count = 20;
        if (!isFinite(sides) || sides < 2) sides = 6;
        if (sides > 1000) sides = 1000;
        var rolls = [];
        var sum = 0;
        for (var r = 0; r < count; r++) {
          var v = Math.floor(rand() * sides) + 1;
          rolls.push(v);
          sum += v;
        }
        changed = true;
        if (count === 1) return pre + "[Roll 1d" + sides + ": " + sum + "]";
        return pre + "[Roll " + count + "d" + sides + ": " + rolls.join(" + ") + " = " + sum + "]";
      });
      return s;
    });
    if (changed) recordHit("dice_and_coin_shortcuts");
    return out;
  }

  function expandSpoilerShortcut(text) {
    if (typeof text !== "string" || text.indexOf("!!") < 0) return text;
    var changed = false;
    var out = transformOutsideCode(text, function (seg) {
      return seg.replace(/!!([^\r\n!]{1,500})!!/g, function (_, inner) {
        changed = true;
        return "||" + inner + "||";
      });
    });
    if (changed) recordHit("spoiler_wrap_shortcut");
    return out;
  }

  var QUICK_SNIPPETS = {
    ";brb": "Be right back",
    ";omw": "On my way",
    ";ty": "Thank you!",
    ";afk": "Away from keyboard",
    ";gtg": "Got to go",
    ";lgtm": "Looks good to me"
  };

  function expandQuickSnippets(text) {
    if (typeof text !== "string" || text.indexOf(";") < 0) return text;
    var changed = false;
    var out = transformOutsideCode(text, function (seg) {
      return seg.replace(/(^|\s)(;(?:brb|omw|ty|afk|gtg|lgtm))(?=$|\s|[.,!?])/gi, function (_, pre, tok) {
        var rep = QUICK_SNIPPETS[tok.toLowerCase()];
        if (!rep) return pre + tok;
        changed = true;
        return pre + rep;
      });
    });
    if (changed) recordHit("quick_reply_snippets");
    return out;
  }

  function applySilentPrefix(text) {
    if (typeof text !== "string" || !text) return text;
    if (/^\s*(?:@silent\b|\/)/i.test(text)) return text;
    recordHit("silent_messages_default");
    return "@silent " + text;
  }

  function formatMessageWithMeta(msg) {
    if (!msg || typeof msg !== "object") return null;
    var content = typeof msg.content === "string" ? msg.content : "";
    var author = "Unknown";
    if (msg.author && typeof msg.author === "object") {
      author = msg.author.globalName || msg.author.username || author;
    } else if (typeof msg.authorName === "string" && msg.authorName) {
      author = msg.authorName;
    }
    var ts = "";
    try {
      var d = msg.timestamp ? new Date(msg.timestamp) : new Date();
      if (!isNaN(d.getTime())) {
        ts = d.toISOString().slice(0, 16).replace("T", " ");
      }
    } catch (_) {}
    recordHit("copy_with_metadata");
    return (ts ? "[" + ts + "] " : "") + author + ": " + content;
  }

  function rewriteSpotifyDeepLink(url) {
    if (typeof url !== "string") return url;
    var m = /^https?:\/\/open\.spotify\.com\/(?:intl-[a-z-]+\/)?(track|album|playlist|artist|episode|show)\/([A-Za-z0-9]{10,40})(?:[/?#].*)?$/i.exec(url);
    if (!m) return url;
    recordHit("open_spotify_in_app");
    return "spotify:" + m[1].toLowerCase() + ":" + m[2];
  }

  function openSpotifyOrFallback(deepUrl, httpUrl, openExternalFn, openFallbackFn) {
    if (typeof openExternalFn !== "function") {
      return openFallbackFn(httpUrl);
    }
    if (typeof linkingCanOpenUrlFn === "function") {
      try {
        var canRes = linkingCanOpenUrlFn(deepUrl);
        if (canRes && typeof canRes.then === "function") {
          return canRes.then(function (ok) {
            if (ok) {
              return Promise.resolve(openExternalFn(deepUrl)).catch(function () {
                return openFallbackFn(httpUrl);
              });
            }
            return openFallbackFn(httpUrl);
          }, function () {
            return openFallbackFn(httpUrl);
          });
        }
        if (!canRes) return openFallbackFn(httpUrl);
      } catch (_) {
        return openFallbackFn(httpUrl);
      }
    }
    try {
      var res = openExternalFn(deepUrl);
      if (res && typeof res.catch === "function") {
        return res.catch(function () { return openFallbackFn(httpUrl); });
      }
      return res;
    } catch (_) {
      return openFallbackFn(httpUrl);
    }
  }

  function softenRoleColor(hex) {
    if (typeof hex !== "string" || !/^#[0-9a-fA-F]{6}$/.test(hex)) return hex;
    var r = parseInt(hex.slice(1, 3), 16);
    var g = parseInt(hex.slice(3, 5), 16);
    var b = parseInt(hex.slice(5, 7), 16);
    var luma = 0.299 * r + 0.587 * g + 0.114 * b;
    if (luma >= 56) return hex;
    var nr = Math.round(r * 0.45 + 226 * 0.55);
    var ng = Math.round(g * 0.45 + 232 * 0.55);
    var nb = Math.round(b * 0.45 + 240 * 0.55);
    function toHex2(v) {
      var h = Math.max(0, Math.min(255, v)).toString(16);
      return h.length < 2 ? "0" + h : h;
    }
    recordHit("pastel_role_colors");
    return "#" + toHex2(nr) + toHex2(ng) + toHex2(nb);
  }

  function applyOutgoingTransforms(content, isEdit) {
    var out = content;
    if (isOn("tidy_outgoing_text")) out = tidyOutgoingText(out);
    if (isOn("clean_tracking_links")) out = cleanTextUrls(out);
    if (isOn("fix_social_embeds")) out = fixSocialEmbeds(out);
    if (isOn("suppress_link_embeds")) out = wrapLinksSuppressEmbeds(out);
    if (isOn("timestamp_shortcuts")) out = expandTimestamps(out);
    if (isOn("dice_and_coin_shortcuts")) out = expandDiceAndCoin(out);
    if (isOn("spoiler_wrap_shortcut")) out = expandSpoilerShortcut(out);
    if (isOn("quick_reply_snippets")) out = expandQuickSnippets(out);
    if (isOn("emoticons_to_emoji")) out = convertEmoticons(out);
    if (isOn("clamp_repeated_chars")) out = clampRepeatedChars(out);
    if (isOn("caps_lock_guard")) out = normalizeAllCaps(out);
    if (isOn("capitalize_first_letter")) out = capitalizeFirstLetter(out);
    if (!isEdit && isOn("silent_messages_default")) out = applySilentPrefix(out);
    return out;
  }

  function patchExportObject(exp, modId) {
    if (!exp || (typeof exp !== "object" && typeof exp !== "function")) return;

    // 1. FluxDispatcher detection (safeWrap supports frozen/sealed exports)
    if (typeof exp.dispatch === "function" && typeof exp.subscribe === "function" && typeof exp.register === "function") {
      if (safeWrap(exp, "dispatch", function (origDispatch) {
        return function (action) {
          var outAction = action;
          try {
            if (action && typeof action.type === "string") {
              var t = action.type;
              if (t === "LOGOUT") {
                draftsMap = Object.create(null);
                voiceState.selfUserId = null;
                voiceState.channelId = null;
                voiceState.joinedAt = 0;
                voiceState.joinedMonoMs = 0;
                voiceState.mutedChannelId = null;
                voiceState.selfDeaf = false;
                voiceState.peersByChannel = Object.create(null);
                connectionOpenMonoMs = -1;
                lastAutoMuteMonoMs = -1;
                knownGuilds = Object.create(null);
                autoMutedGuilds = Object.create(null);
                pendingInviteConfirm = { channelId: null, content: null, atMonoMs: -1 };
                pendingMentionConfirm = { channelId: null, content: null, atMonoMs: -1 };
                lastSentRecord = { channelId: null, content: null, atMonoMs: -1 };
                clearVoiceTimer();
                clearVoiceAutoLeaveTimers();
              } else if (t === "CONNECTION_OPEN" && action.user && action.user.id) {
                voiceState.selfUserId = action.user.id;
                connectionOpenMonoMs = monoNowMs();
                knownGuilds = Object.create(null);
                if (Array.isArray(action.guilds)) {
                  for (var gi = 0; gi < action.guilds.length; gi++) {
                    var g = action.guilds[gi];
                    if (g && g.id) {
                      knownGuilds[String(g.id)] = true;
                      seedGuildVoiceStates(g);
                    }
                  }
                }
                refreshConfig();
                if (isOn("collapse_folders_on_launch") && typeof collapseFoldersFn === "function") {
                  try {
                    collapseFoldersFn();
                    recordHit("collapse_folders_on_launch");
                  } catch (_) {}
                }
              } else if (t === "GUILD_DELETE" && action.guild && action.guild.id && !action.guild.unavailable) {
                delete knownGuilds[String(action.guild.id)];
              } else if (t === "GUILD_CREATE" && action.guild && action.guild.id) {
                var gId = String(action.guild.id);
                seedGuildVoiceStates(action.guild);
                var wasKnown = !!knownGuilds[gId];
                knownGuilds[gId] = true;
                if (isOn("auto_mute_new_servers") && !wasKnown && !action.guild.unavailable && !autoMutedGuilds[gId] &&
                    connectionOpenMonoMs >= 0 && (monoNowMs() - connectionOpenMonoMs > 5000) &&
                    typeof updateGuildNotifFn === "function") {
                  var joinedRaw = action.guild.joined_at || action.guild.joinedAt;
                  var joinedMs = joinedRaw ? Date.parse(joinedRaw) : NaN;
                  var joinedFresh = isFinite(joinedMs) && (Date.now() - joinedMs <= 60000);
                  var nowMute = monoNowMs();
                  var rateOk = lastAutoMuteMonoMs < 0 || (nowMute - lastAutoMuteMonoMs >= 3000);
                  if (joinedFresh && rateOk) {
                    autoMutedGuilds[gId] = true;
                    lastAutoMuteMonoMs = nowMute;
                    try {
                      updateGuildNotifFn(gId, { muted: true, suppress_everyone: true, suppress_roles: true });
                      recordHit("auto_mute_new_servers");
                    } catch (_) {}
                  }
                }
              } else if (t === "TYPING_START" && isOn("hide_typing_clutter")) {
                recordHit("hide_typing_clutter");
                return;
              } else if (t === "APP_STATE_UPDATE" && action.state === "active") {
                refreshConfig();
              } else if (isOn("block_analytics") && (t === "TRACK" || t.indexOf("ANALYTICS_") === 0 || t === "IMPRESSION_EVENT")) {
                recordHit("block_analytics");
                return;
              } else if ((t === "MESSAGE_CREATE" || t === "MESSAGE_UPDATE") && action.message) {
                if (t === "MESSAGE_CREATE" && isOn("hide_system_messages") && (action.message.type >= 7 && action.message.type <= 11)) {
                  recordHit("hide_system_messages");
                  return;
                }
                var updatedMsg = action.message;
                try {
                  if (isOn("reveal_masked_links")) updatedMsg = revealMarkdownLinks(updatedMsg);
                } catch (_) {}
                try {
                  if (isOn("local_bookmarks_filter")) updatedMsg = applyKeywordSpoiler(updatedMsg);
                } catch (_) {}
                if (updatedMsg !== action.message) {
                  outAction = setPropSafe(action, "message", updatedMsg);
                }
              } else if (t === "LOAD_MESSAGES_SUCCESS" && Array.isArray(action.messages)) {
                var list = action.messages;
                var listChanged = false;
                if (isOn("hide_system_messages")) {
                  var filtered = [];
                  for (var fi = 0; fi < list.length; fi++) {
                    var fm = list[fi];
                    var drop = fm && fm.type >= 7 && fm.type <= 11;
                    if (drop) {
                      recordHit("hide_system_messages");
                      listChanged = true;
                    } else {
                      filtered.push(fm);
                    }
                  }
                  if (listChanged) list = filtered;
                }
                var outList = listChanged ? list : list.slice();
                for (var mi = 0; mi < outList.length; mi++) {
                  var origM = outList[mi];
                  var curM = origM;
                  try {
                    if (isOn("reveal_masked_links")) curM = revealMarkdownLinks(curM);
                  } catch (_) {}
                  try {
                    if (isOn("local_bookmarks_filter")) curM = applyKeywordSpoiler(curM);
                  } catch (_) {}
                  if (curM !== origM) {
                    outList[mi] = curM;
                    listChanged = true;
                  }
                }
                if (listChanged) {
                  outAction = setPropSafe(action, "messages", outList);
                }
              } else if (t === "DRAFT_CHANGE" && isOn("persistent_drafts") && action.channelId) {
                if (action.draft) draftsMap[action.channelId] = action.draft;
                else delete draftsMap[action.channelId];
                recordHit("persistent_drafts");
              } else if (t === "VOICE_STATE_UPDATES" && Array.isArray(action.voiceStates)) {
                for (var vi = 0; vi < action.voiceStates.length; vi++) {
                  var vs = action.voiceStates[vi];
                  if (!vs || !vs.userId) continue;
                  var prevCh = null;
                  for (var cid in voiceState.peersByChannel) {
                    if (Object.prototype.hasOwnProperty.call(voiceState.peersByChannel, cid) && voiceState.peersByChannel[cid][vs.userId]) {
                      prevCh = cid;
                      delete voiceState.peersByChannel[cid][vs.userId];
                    }
                  }
                  if (vs.channelId) {
                    if (!voiceState.peersByChannel[vs.channelId]) voiceState.peersByChannel[vs.channelId] = Object.create(null);
                    voiceState.peersByChannel[vs.channelId][vs.userId] = true;
                  }
                  if (!voiceState.selfUserId || vs.userId !== voiceState.selfUserId) {
                    if (voiceState.channelId && isOn("leave_empty_voice")) {
                      var peerLeftOurCh = (prevCh === voiceState.channelId && vs.channelId !== voiceState.channelId);
                      var peerJoinedOurCh = (vs.channelId === voiceState.channelId);
                      if (peerJoinedOurCh && voiceState.emptyTimerHandle && typeof clearTimeout === "function") {
                        try { clearTimeout(voiceState.emptyTimerHandle); } catch (_) {}
                        voiceState.emptyTimerHandle = null;
                      } else if (peerLeftOurCh && countOtherVoicePeers(voiceState.channelId) === 0) {
                        scheduleEmptyVoiceLeave();
                      }
                    }
                    continue;
                  }
                  if (!vs.channelId) {
                    voiceState.channelId = null;
                    voiceState.joinedAt = 0;
                    voiceState.joinedMonoMs = 0;
                    voiceState.mutedChannelId = null;
                    voiceState.selfDeaf = false;
                    clearVoiceTimer();
                    clearVoiceAutoLeaveTimers();
                  } else {
                    var changedCh = vs.sessionId && voiceState.channelId !== vs.channelId;
                    if (changedCh) {
                      voiceState.channelId = vs.channelId;
                      voiceState.joinedAt = Date.now();
                      voiceState.joinedMonoMs = monoNowMs();
                      clearVoiceAutoLeaveTimers();
                      if (isOn("voice_call_timer_alert")) {
                        recordHit("voice_call_timer_alert");
                        startVoiceTimer();
                      }
                      if (isOn("auto_mute_voice_join") && voiceState.mutedChannelId !== vs.channelId && !vs.selfMute && typeof voiceMuteFn === "function") {
                        voiceState.mutedChannelId = vs.channelId;
                        try {
                          voiceMuteFn();
                          recordHit("auto_mute_voice_join");
                        } catch (_) {}
                      }
                    }
                    var isDeafNow = !!(vs.selfDeaf || vs.deaf);
                    if (isDeafNow && !voiceState.selfDeaf) {
                      voiceState.selfDeaf = true;
                      scheduleDeafVoiceLeave();
                    } else if (!isDeafNow && voiceState.selfDeaf) {
                      voiceState.selfDeaf = false;
                      if (voiceState.deafTimerHandle && typeof clearTimeout === "function") {
                        try { clearTimeout(voiceState.deafTimerHandle); } catch (_) {}
                        voiceState.deafTimerHandle = null;
                      }
                    }
                  }
                }
              } else if (t === "CALL_IDLE_TIMEOUT" && isOn("prevent_afk_disconnect")) {
                recordHit("prevent_afk_disconnect");
                return;
              }
            }
          } catch (_) {}
          if (outAction !== action) {
            return origDispatch.call(this, outAction);
          }
          return origDispatch.apply(this, arguments);
        };
      })) {
        recordHit("flux_hooked");
      }
    }

    // 2. Voice AudioActions, VoiceStateStore, ChannelActions, PinActions & GuildNotificationSettingsActions
    if (typeof exp.toggleSelfMute === "function" && typeof exp.toggleSelfDeaf === "function" && !voiceMuteFn) {
      voiceMuteFn = function () { exp.toggleSelfMute(); };
    }
    if (typeof exp.selectVoiceChannel === "function" && !selectVoiceChannelFn) {
      selectVoiceChannelFn = function (chId) { return exp.selectVoiceChannel(chId); };
    }
    if (typeof exp.getVoiceStatesForChannel === "function" && !getVoiceStatesForChannelFn) {
      getVoiceStatesForChannelFn = function (chId) { return exp.getVoiceStatesForChannel(chId); };
    }
    if (typeof exp.updateGuildNotificationSettings === "function" && !updateGuildNotifFn) {
      updateGuildNotifFn = function (guildId, settings) { return exp.updateGuildNotificationSettings(guildId, settings); };
    }
    if (typeof exp.pinMessage === "function" && !pinMessageFn) {
      pinMessageFn = function (chId, msgId) { return exp.pinMessage(chId, msgId); };
    }
    if (typeof exp.unpinMessage === "function" && !unpinMessageFn) {
      unpinMessageFn = function (chId, msgId) { return exp.unpinMessage(chId, msgId); };
    }

    // 3. Call confirmation guard (DM call / startCall)
    if (typeof exp.call === "function" && typeof exp.stopRinging === "function") {
      safeWrap(exp, "call", function (origCall) {
        var lastCallTap = -1;
        return function () {
          if (isOn("confirm_calls_reactions")) {
            var now = monoNowMs();
            if (lastCallTap < 0 || (now - lastCallTap > 3500)) {
              lastCallTap = now;
              recordHit("confirm_calls_reactions");
              return;
            }
            lastCallTap = -1;
          }
          return origCall.apply(this, arguments);
        };
      });
    }

    // 4. Upload filename anonymizer
    if (typeof exp.uploadFiles === "function") {
      safeWrap(exp, "uploadFiles", function (origUpload) {
        return function (payload) {
          try {
            if (isOn("anonymous_file_names") && payload && Array.isArray(payload.uploads)) {
              for (var ui = 0; ui < payload.uploads.length; ui++) {
                var u = payload.uploads[ui];
                if (u && typeof u.filename === "string") u.filename = anonymizeFilename(u.filename);
              }
            }
          } catch (_) {}
          return origUpload.apply(this, arguments);
        };
      });
    }

    // 5. MessageActions (sendMessage & editMessage -- strict-mode frozen-object safe!)
    if (typeof exp.sendMessage === "function" && typeof exp.editMessage === "function") {
      var wrappedMsg = false;
      if (safeWrap(exp, "editMessage", function (origEdit) {
        return function (channelId, messageId, message) {
          var outMsg = message;
          try {
            if (message && typeof message.content === "string") {
              var nextContent = applyOutgoingTransforms(message.content, true);
              if (isOn("send_safety_guard")) {
                var editRisk = hasSecretRisk(nextContent);
                if (editRisk) {
                  recordHit("send_safety_guard");
                  return Promise.resolve();
                }
              }
              if (nextContent !== message.content) {
                outMsg = setPropSafe(message, "content", nextContent);
              }
            }
          } catch (_) {}
          if (outMsg !== message) {
            return origEdit.call(this, channelId, messageId, outMsg);
          }
          return origEdit.apply(this, arguments);
        };
      })) {
        wrappedMsg = true;
      }
      if (safeWrap(exp, "sendMessage", function (origSend) {
        return function (channelId, message, arg2, options) {
          var outMsg = message;
          var outOptions = options;
          try {
            if (message && typeof message.content === "string") {
              var nowMono = monoNowMs();
              var rawContent = message.content;
              var content = applyOutgoingTransforms(rawContent, false);
              if (isOn("send_safety_guard")) {
                var risk = hasSecretRisk(content);
                if (risk) {
                  recordHit("send_safety_guard");
                  return Promise.resolve();
                }
              }
              if (isOn("invite_guard") && hasInviteLink(content)) {
                if (pendingInviteConfirm.channelId === channelId && pendingInviteConfirm.content === rawContent &&
                    pendingInviteConfirm.atMonoMs >= 0 && (nowMono - pendingInviteConfirm.atMonoMs <= 4000)) {
                  pendingInviteConfirm.atMonoMs = -1;
                } else {
                  pendingInviteConfirm = { channelId: channelId, content: rawContent, atMonoMs: nowMono };
                  recordHit("invite_guard");
                  return Promise.resolve();
                }
              }
              if (isOn("mention_guard") && hasMassMention(content)) {
                if (pendingMentionConfirm.channelId === channelId && pendingMentionConfirm.content === rawContent &&
                    pendingMentionConfirm.atMonoMs >= 0 && (nowMono - pendingMentionConfirm.atMonoMs <= 4000)) {
                  pendingMentionConfirm.atMonoMs = -1;
                } else {
                  pendingMentionConfirm = { channelId: channelId, content: rawContent, atMonoMs: nowMono };
                  recordHit("mention_guard");
                  return Promise.resolve();
                }
              }
              if (isOn("duplicate_send_guard") && content.length > 0) {
                if (lastSentRecord.channelId === channelId && lastSentRecord.content === rawContent &&
                    lastSentRecord.atMonoMs >= 0 && (nowMono - lastSentRecord.atMonoMs <= 4000)) {
                  recordHit("duplicate_send_guard");
                  return Promise.resolve();
                }
                lastSentRecord = { channelId: channelId, content: rawContent, atMonoMs: nowMono };
              }
              if (channelId && draftsMap[channelId]) delete draftsMap[channelId];
              if (content !== message.content) {
                outMsg = setPropSafe(message, "content", content);
              }
              if (isOn("quiet_replies_default") && options && options.messageReference && (!quietSeen || !quietSeen.has(options))) {
                if (quietSeen) quietSeen.add(options);
                var am = options.allowedMentions;
                if (!am || am.replied_user === undefined) {
                  var nextAm = am ? setPropSafe(am, "replied_user", false) : { replied_user: false };
                  outOptions = setPropSafe(options, "allowedMentions", nextAm);
                  recordHit("quiet_replies_default");
                }
              }
              refreshConfigIfStale();
              if (isOn("split_long_messages") && content.length > 1990) {
                var parts = splitMessageText(content, 1950, 5);
                if (parts.length > 1) {
                  recordHit("split_long_messages");
                  var self = this;
                  var chain = Promise.resolve();
                  for (var pi = 0; pi < parts.length; pi++) {
                    (function (chunk, idx) {
                      chain = chain.then(function () {
                        var sendNext = function () {
                          var cloneMsg = { content: chunk, tts: false };
                          return origSend.call(self, channelId, idx === 0 ? Object.assign({}, outMsg, { content: chunk }) : cloneMsg, arg2, idx === 0 ? outOptions : undefined);
                        };
                        return idx === 0 ? sendNext() : delayMs(750).then(sendNext);
                      });
                    })(parts[pi], pi);
                  }
                  return chain;
                }
              }
            } else if (channelId && draftsMap[channelId]) {
              delete draftsMap[channelId];
            }
          } catch (_) {}
          if (outMsg !== message || outOptions !== options) {
            return origSend.call(this, channelId, outMsg, arg2, outOptions);
          }
          return origSend.apply(this, arguments);
        };
      })) {
        wrappedMsg = true;
      }
      if (wrappedMsg) recordHit("msg_actions_hooked");
    }

    // 6. Analytics / Sentry JS sinks
    var promiseNoops = ["drainEventsQueue", "submitEventsImmediately", "flushQueuedEvents", "sendTelemetryEvent"];
    for (var pn = 0; pn < promiseNoops.length; pn++) {
      var fnName = promiseNoops[pn];
      if (typeof exp[fnName] === "function") {
        safeWrap(exp, fnName, function (orig) {
          return function () {
            if (isOn("block_analytics")) {
              recordHit("block_analytics");
              return Promise.resolve();
            }
            return orig.apply(this, arguments);
          };
        });
      }
    }

    if (typeof exp.shouldShowGiftButton === "function") {
      safeWrap(exp, "shouldShowGiftButton", function (origGift) {
        return function () {
          if (isOn("hide_gift_button") || isOn("hide_nitro_upsells")) {
            recordHit("hide_gift_button");
            return false;
          }
          return origGift.apply(this, arguments);
        };
      });
    }

    if (typeof exp.isQuestBarVisible === "function") {
      safeWrap(exp, "isQuestBarVisible", function (origQ) {
        return function () {
          if (isOn("hide_quest_banner")) {
            recordHit("hide_quest_banner");
            return false;
          }
          return origQ.apply(this, arguments);
        };
      });
    }

    if (typeof exp.getAvatarDecoration === "function") {
      safeWrap(exp, "getAvatarDecoration", function (origDec) {
        return function () {
          if (isOn("hide_cosmetics_flair")) {
            recordHit("hide_cosmetics_flair");
            return null;
          }
          return origDec.apply(this, arguments);
        };
      });
    }

    if (typeof exp.isBlocked === "function" && typeof exp.isIgnored === "function") {
      safeWrap(exp, "isBlocked", function (origB) {
        return function () {
          var res = origB.apply(this, arguments);
          if (res && isOn("hide_blocked_messages")) recordHit("hide_blocked_messages");
          return res;
        };
      });
    }

    if (typeof exp.getChannelName === "function") {
      safeWrap(exp, "getChannelName", function (origCn) {
        return function () {
          var name = origCn.apply(this, arguments);
          if (isOn("clean_channel_names") && typeof name === "string" && name.indexOf("-") >= 0) {
            recordHit("clean_channel_names");
            return name.replace(/-/g, " ").trim();
          }
          return name;
        };
      });
    }

    if (typeof exp.collapseAllFolders === "function" && !collapseFoldersFn) {
      collapseFoldersFn = function () { exp.collapseAllFolders(); };
    }

    var upsellUiFns = ["shouldShowNitroUpsell", "isNitroUpsellVisible", "canShowUpsell", "shouldShowShopTab"];
    for (var uu = 0; uu < upsellUiFns.length; uu++) {
      var uName = upsellUiFns[uu];
      if (typeof exp[uName] === "function") {
        safeWrap(exp, uName, function (origUpsell) {
          return function () {
            if (isOn("hide_nitro_upsells")) {
              recordHit("hide_nitro_upsells");
              return false;
            }
            return origUpsell.apply(this, arguments);
          };
        });
      }
    }

    if (typeof exp.shouldTruncateBio === "function") {
      safeWrap(exp, "shouldTruncateBio", function (origTrunc) {
        return function () {
          if (isOn("always_expand_bios")) {
            recordHit("always_expand_bios");
            return false;
          }
          return origTrunc.apply(this, arguments);
        };
      });
    }

    if (typeof exp.getUserProfile === "function") {
      safeWrap(exp, "getUserProfile", function (origProf) {
        return function (userId) {
          var p = origProf.apply(this, arguments);
          try {
            if (p && typeof p === "object") {
              var outP = (Object.isFrozen(p) || !Object.isExtensible(p)) ? Object.assign({}, p) : p;
              if (typeof userId === "string" && isOn("snowflake_creation_dates") && !outP._zaxorDateAdded) {
                var created = decodeSnowflakeDate(userId);
                if (created) {
                  var badge = "Created " + created;
                  if (typeof outP.bio === "string" && outP.bio.indexOf(badge) < 0) {
                    outP.bio = outP.bio.length > 0 ? (outP.bio + "\n" + badge) : badge;
                  }
                  outP._zaxorDateAdded = true;
                  recordHit("snowflake_creation_dates");
                }
              }
              if (isOn("always_expand_bios") && !outP._zaxorBioExpanded) {
                outP._zaxorBioExpanded = true;
                if (outP.truncated === true) outP.truncated = false;
                recordHit("always_expand_bios");
              }
              return outP;
            }
          } catch (_) {}
          return p;
        };
      });
    }

    if (typeof exp.confirmDelete === "function") {
      safeWrap(exp, "confirmDelete", function (origDel) {
        return function (channel, msg) {
          if (isOn("quick_delete_messages") && exp.deleteMessage && channel && msg) {
            recordHit("quick_delete_messages");
            return exp.deleteMessage(channel.id, msg.id);
          }
          return origDel.apply(this, arguments);
        };
      });
    }

    if (typeof exp.confirmPin === "function") {
      safeWrap(exp, "confirmPin", function (origPin) {
        return function (channel, msg) {
          var pinFn = typeof exp.pinMessage === "function" ? exp.pinMessage : pinMessageFn;
          if (isOn("skip_pin_confirmation") && typeof pinFn === "function" && channel && msg) {
            recordHit("skip_pin_confirmation");
            return pinFn(channel.id, msg.id);
          }
          return origPin.apply(this, arguments);
        };
      });
    }

    if (typeof exp.confirmUnpin === "function") {
      safeWrap(exp, "confirmUnpin", function (origUnpin) {
        return function (channel, msg) {
          var unpinFn = typeof exp.unpinMessage === "function" ? exp.unpinMessage : unpinMessageFn;
          if (isOn("skip_pin_confirmation") && typeof unpinFn === "function" && channel && msg) {
            recordHit("skip_pin_confirmation");
            return unpinFn(channel.id, msg.id);
          }
          return origUnpin.apply(this, arguments);
        };
      });
    }

    // Clipboard tracking parameter cleaner & cross-module clipboard capture
    if (typeof exp.setString === "function" && typeof exp.getString === "function") {
      if (!clipboardSetStringFn) {
        clipboardSetStringFn = function (s) { return exp.setString(s); };
      }
      safeWrap(exp, "setString", function (origSetStr) {
        return function (val) {
          if (isOn("clean_copied_links") && typeof val === "string" && val.indexOf("http") >= 0) {
            var cleaned = cleanTextUrls(val);
            if (cleaned !== val) {
              recordHit("clean_copied_links");
              return origSetStr.call(this, cleaned);
            }
          }
          return origSetStr.apply(this, arguments);
        };
      });
    }

    // Reduced motion, animated stickers, onboarding, in-call notifications, role colors & copy metadata
    var reducedMotionFns = ["useReducedMotion", "isReducedMotionEnabled", "shouldReduceMotion"];
    for (var rm = 0; rm < reducedMotionFns.length; rm++) {
      if (typeof exp[reducedMotionFns[rm]] === "function") {
        safeWrap(exp, reducedMotionFns[rm], function (origRm) {
          return function () {
            if (isOn("reduce_chat_animations")) {
              recordHit("reduce_chat_animations");
              return true;
            }
            return origRm.apply(this, arguments);
          };
        });
      }
    }

    var stickerAnimFns = ["shouldAnimateStickers", "isStickerAnimationEnabled"];
    for (var sa = 0; sa < stickerAnimFns.length; sa++) {
      if (typeof exp[stickerAnimFns[sa]] === "function") {
        safeWrap(exp, stickerAnimFns[sa], function (origSa) {
          return function () {
            if (isOn("freeze_animated_stickers")) {
              recordHit("freeze_animated_stickers");
              return false;
            }
            return origSa.apply(this, arguments);
          };
        });
      }
    }

    if (typeof exp.getStickerRenderMode === "function") {
      safeWrap(exp, "getStickerRenderMode", function (origMode) {
        return function () {
          if (isOn("freeze_animated_stickers")) {
            recordHit("freeze_animated_stickers");
            return 0;
          }
          return origMode.apply(this, arguments);
        };
      });
    }

    var onboardingFns = ["shouldShowOnboarding", "isOnboardingPromptVisible", "isGuildOnboardingVisible"];
    for (var ob = 0; ob < onboardingFns.length; ob++) {
      if (typeof exp[onboardingFns[ob]] === "function") {
        safeWrap(exp, onboardingFns[ob], function (origOb) {
          return function () {
            if (isOn("hide_server_onboarding")) {
              recordHit("hide_server_onboarding");
              return false;
            }
            return origOb.apply(this, arguments);
          };
        });
      }
    }

    var notifBannerFns = ["showNotification", "displayInAppNotification", "showInAppNotification"];
    for (var nb = 0; nb < notifBannerFns.length; nb++) {
      if (typeof exp[notifBannerFns[nb]] === "function") {
        safeWrap(exp, notifBannerFns[nb], function (origNb) {
          return function () {
            if (isOn("quiet_call_notifications") && voiceState.channelId) {
              recordHit("quiet_call_notifications");
              return;
            }
            return origNb.apply(this, arguments);
          };
        });
      }
    }

    var roleColorFns = ["getRoleColor", "getMemberColorString"];
    for (var rc = 0; rc < roleColorFns.length; rc++) {
      if (typeof exp[roleColorFns[rc]] === "function") {
        safeWrap(exp, roleColorFns[rc], function (origRc) {
          return function () {
            var res = origRc.apply(this, arguments);
            return isOn("pastel_role_colors") ? softenRoleColor(res) : res;
          };
        });
      }
    }

    if (typeof exp.formatCopiedMessage === "function") {
      safeWrap(exp, "formatCopiedMessage", function (origFmt) {
        return function (msg) {
          if (isOn("copy_with_metadata") && msg && typeof msg === "object") {
            var formatted = formatMessageWithMeta(msg);
            if (formatted !== null) return formatted;
          }
          return origFmt.apply(this, arguments);
        };
      });
    }

    if (typeof exp.copyMessageText === "function") {
      safeWrap(exp, "copyMessageText", function (origCopy) {
        return function (msg) {
          if (isOn("copy_with_metadata") && msg && typeof msg === "object") {
            var formatted = formatMessageWithMeta(msg);
            if (formatted !== null) {
              if (typeof clipboardSetStringFn === "function") {
                try { clipboardSetStringFn(formatted); } catch (_) {}
                return formatted;
              }
              return origCopy.call(this, setPropSafe(msg, "content", formatted));
            }
          }
          return origCopy.apply(this, arguments);
        };
      });
    }

    if (typeof exp.getMediaProxyUrl === "function") {
      safeWrap(exp, "getMediaProxyUrl", function (origProxy) {
        return function () {
          var res = origProxy.apply(this, arguments);
          return isOn("full_res_images") ? stripCdnDownscale(res) : res;
        };
      });
    }

    if (typeof exp.openURL === "function" && typeof exp.canOpenURL === "function") {
      if (!linkingCanOpenUrlFn) linkingCanOpenUrlFn = exp.canOpenURL.bind(exp);
      safeWrap(exp, "openURL", function (origOpen) {
        if (!linkingOpenUrlFn) linkingOpenUrlFn = origOpen.bind(exp);
        return function (url) {
          var self = this;
          var httpUrl = isOn("clean_tracking_links") ? cleanUrl(url) : url;
          if (isOn("open_spotify_in_app")) {
            var deepUrl = rewriteSpotifyDeepLink(httpUrl);
            if (deepUrl !== httpUrl) {
              return openSpotifyOrFallback(
                deepUrl,
                httpUrl,
                function (u) { return origOpen.call(self, u); },
                function (u) { return origOpen.call(self, u); }
              );
            }
          }
          return origOpen.call(self, httpUrl);
        };
      });
    }

    // Capture NativeFileModule dynamically as Metro loads it (zero hardcoded Metro module IDs!)
    if (!cachedFileModule && typeof exp.moveFile === "function" &&
        (typeof exp.readAsset === "function" || typeof exp.fileExists === "function" || typeof exp.removeFile === "function")) {
      cachedFileModule = exp;
      if (!initialSyncFired) {
        initialSyncFired = true;
        refreshConfig();
      }
    }

    // External browser override for Discord's in-app URL opener (never feeds spotify: into WebView!)
    if (typeof exp.openUrl === "function") {
      safeWrap(exp, "openUrl", function (origCustomOpen) {
        return function (url) {
          var self = this;
          var httpUrl = isOn("clean_tracking_links") ? cleanUrl(url) : url;
          var fallbackOpen = function (u) {
            if (isOn("open_links_externally") && typeof u === "string" && /^https?:\/\//i.test(u) && typeof linkingOpenUrlFn === "function") {
              recordHit("open_links_externally");
              return linkingOpenUrlFn(u);
            }
            return origCustomOpen.call(self, u);
          };
          if (isOn("open_spotify_in_app")) {
            var deepUrl = rewriteSpotifyDeepLink(httpUrl);
            if (deepUrl !== httpUrl && typeof linkingOpenUrlFn === "function") {
              return openSpotifyOrFallback(deepUrl, httpUrl, linkingOpenUrlFn, fallbackOpen);
            }
          }
          return fallbackOpen(httpUrl);
        };
      });
    }
  }

  // Wrap global.__d (Metro module definer) -- zero hardcoded numeric module IDs!
  function installMetroHook() {
    if (typeof G.__d !== "function" || G.__d.__zaxorWrapped) return false;
    var origDefine = G.__d;
    function wrappedDefine(factory, modId, depMap) {
      if (typeof factory !== "function" || hookedModules[modId]) {
        return origDefine.call(this, factory, modId, depMap);
      }
      hookedModules[modId] = true;
      var wrappedFactory = function (globalObj, requireFn, metroImportDefault, metroImportAll, moduleObj, exportsObj, depMapArg) {
        var ret = factory.apply(this, arguments);
        try {
          if (moduleObj && moduleObj.exports) {
            patchExportObject(moduleObj.exports, modId);
            if (moduleObj.exports.default && moduleObj.exports.default !== moduleObj.exports) {
              patchExportObject(moduleObj.exports.default, modId);
            }
          }
        } catch (_) {}
        return ret;
      };
      return origDefine.call(this, wrappedFactory, modId, depMap);
    }
    wrappedDefine.__zaxorWrapped = true;
    G.__d = wrappedDefine;
    return true;
  }

  if (!installMetroHook()) {
    try {
      var realD;
      Object.defineProperty(G, "__d", {
        configurable: true,
        enumerable: true,
        get: function () { return realD; },
        set: function (fn) {
          realD = fn;
          if (typeof fn === "function" && !fn.__zaxorWrapped) {
            delete G.__d;
            G.__d = fn;
            installMetroHook();
          }
        }
      });
    } catch (_) {}
  }

  /*__ZAXOR_TEST_HOOKS_START__*/
  if (G.__ZAXOR_ENABLE_TEST_HOOKS__ === true && typeof G.__ZAXOR_NODE_TEST_ENV__ === "boolean") {
    Object.defineProperty(G, "__ZAXOR_DISCORD_TEST__", {
      configurable: true,
      enumerable: false,
      value: {
        liveCfg: liveCfg,
        hits: hits,
        voiceState: voiceState,
        cleanUrl: cleanUrl,
        cleanTextUrls: cleanTextUrls,
        fixSocialEmbeds: fixSocialEmbeds,
        expandTimestamps: expandTimestamps,
        hasSecretRisk: hasSecretRisk,
        splitMessageText: splitMessageText,
        stripCdnDownscale: stripCdnDownscale,
        anonymizeFilename: anonymizeFilename,
        decodeSnowflakeDate: decodeSnowflakeDate,
        applyKeywordSpoiler: applyKeywordSpoiler,
        revealMarkdownLinks: revealMarkdownLinks,
        patchExportObject: patchExportObject,
        safeStoreListen: safeStoreListen,
        clearVoiceTimer: clearVoiceTimer,
        clearVoiceAutoLeaveTimers: clearVoiceAutoLeaveTimers,
        hasInviteLink: hasInviteLink,
        hasMassMention: hasMassMention,
        normalizeAllCaps: normalizeAllCaps,
        wrapLinksSuppressEmbeds: wrapLinksSuppressEmbeds,
        capitalizeFirstLetter: capitalizeFirstLetter,
        convertEmoticons: convertEmoticons,
        tidyOutgoingText: tidyOutgoingText,
        clampRepeatedChars: clampRepeatedChars,
        expandDiceAndCoin: expandDiceAndCoin,
        expandSpoilerShortcut: expandSpoilerShortcut,
        expandQuickSnippets: expandQuickSnippets,
        applySilentPrefix: applySilentPrefix,
        formatMessageWithMeta: formatMessageWithMeta,
        rewriteSpotifyDeepLink: rewriteSpotifyDeepLink,
        softenRoleColor: softenRoleColor
      }
    });
  }
  /*__ZAXOR_TEST_HOOKS_END__*/

  if (typeof setTimeout === "function") {
    try {
      setTimeout(refreshConfig, 1500);
      setTimeout(refreshConfig, 5000);
    } catch (_) {}
  }
})(typeof globalThis !== "undefined" ? globalThis : this);
