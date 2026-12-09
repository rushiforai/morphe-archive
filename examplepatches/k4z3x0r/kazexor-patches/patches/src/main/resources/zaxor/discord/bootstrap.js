/* Zaxor Discord X0R Zero-Hardcoded-Metro-ID Hermes Runtime (Pure 7-bit ASCII, Fail-Open) */
(function (G) {
  "use strict";
  if (G.__ZAXOR_DISCORD_LOADED__) return;
  G.__ZAXOR_DISCORD_LOADED__ = true;

  var BUILD_FEATURES = /*__ZAXOR_FEATURES__*/{};
  var liveCfg = {
    paused: false,
    features: Object.create(null),
    keywords: [],
    animSpeedPct: 100,
    metered: false,
    batteryPct: 100,
    thermalStatus: 0,
    powerSave: false,
    btAudio: "speaker",
    voiceMutedByKey: false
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
    selfMute: false,
    selfDeaf: false,
    peakParticipants: 0,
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

  function bridgeCallPromise(cmd, arg1, arg2) {
    try {
      var fm = getFileModule();
      if (!fm || typeof fm.moveFile !== "function") return Promise.resolve(null);
      var p = fm.moveFile("zaxor-discord-v1:" + cmd, arg1 || "", arg2 || "");
      if (p && typeof p.then === "function") {
        return p.then(function (val) { return val; }, function () { return null; });
      }
      return Promise.resolve(p);
    } catch (_) {
      return Promise.resolve(null);
    }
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
        var rawWordMuteRules = (typeof parsed.wordMuteRules === "string" || Array.isArray(parsed.wordMuteRules))
          ? parsed.wordMuteRules
          : (typeof parsed.keywords === "string" ? parsed.keywords : null);
        if (rawWordMuteRules !== null) {
          waveO.wordMuteRules = compileWordRules(rawWordMuteRules);
        }
        if (parsed.wordMuteMode === "hide" || parsed.wordMuteMode === "collapse") {
          waveO.wordMuteMode = parsed.wordMuteMode;
        }
        if (typeof parsed.wordMuteMaxChars === "number" && isFinite(parsed.wordMuteMaxChars)) {
          waveO.wordMuteMaxChars = Math.max(0, Math.min(8000, Math.floor(parsed.wordMuteMaxChars)));
        }
        if (typeof parsed.wordMuteMaxLines === "number" && isFinite(parsed.wordMuteMaxLines)) {
          waveO.wordMuteMaxLines = Math.max(0, Math.min(200, Math.floor(parsed.wordMuteMaxLines)));
        }
        if (typeof parsed.animSpeedPct === "number" && isFinite(parsed.animSpeedPct)) {
          liveCfg.animSpeedPct = Math.max(10, Math.min(150, Math.floor(parsed.animSpeedPct)));
        }
        if (typeof parsed.metered === "boolean") liveCfg.metered = parsed.metered;
        if (typeof parsed.batteryPct === "number" && isFinite(parsed.batteryPct)) liveCfg.batteryPct = parsed.batteryPct;
        if (typeof parsed.thermalStatus === "number" && isFinite(parsed.thermalStatus)) liveCfg.thermalStatus = parsed.thermalStatus;
        if (typeof parsed.powerSave === "boolean") liveCfg.powerSave = parsed.powerSave;
        if (typeof parsed.btAudio === "string") liveCfg.btAudio = parsed.btAudio;
        if (typeof parsed.voiceMutedByKey === "boolean") liveCfg.voiceMutedByKey = parsed.voiceMutedByKey;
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
    if (isOn("custom_text_macros")) out = applyCustomTextMacros(out);
    if (isOn("quick_text_transforms")) out = applyQuickTextTransform(out);
    if (isOn("emoticons_to_emoji")) out = convertEmoticons(out);
    if (isOn("clamp_repeated_chars")) out = clampRepeatedChars(out);
    if (isOn("caps_lock_guard")) out = normalizeAllCaps(out);
    if (isOn("capitalize_first_letter")) out = capitalizeFirstLetter(out);
    if (!isEdit && isOn("silent_messages_default")) out = applySilentPrefix(out);
    return out;
  }

  // ==================== Wave O State & Core Pure-ASCII Helpers ====================

  var waveO = {
    pinnedDmIds: Object.create(null),
    favoriteChannelIds: Object.create(null),
    recentChannels: [],
    hiddenSlotIds: Object.create(null),
    hiddenMessageIds: Object.create(null),
    localEditedMessages: Object.create(null),
    localUserNicknames: Object.create(null),
    localServerEdits: Object.create(null),
    userTimezones: Object.create(null),
    customMacros: Object.create(null),
    statusPresets: [],
    reminders: [],
    watchlistUserIds: Object.create(null),
    knownFriendIds: Object.create(null),
    selfRemovedIds: Object.create(null),
    lastSeenByUser: Object.create(null),
    lastSeenOrder: [],
    wordMuteRules: [],
    wordMuteMode: "collapse",
    wordMuteMaxChars: 1800,
    wordMuteMaxLines: 25,
    revealedMutedMessageIds: Object.create(null),
    revealedMutedOrder: [],
    goLiveSessions: Object.create(null),
    focusAllowGuildIds: Object.create(null),
    channelDensityMap: Object.create(null),
    channelWallpapers: Object.create(null),
    iconPackMap: Object.create(null),
    voiceJoinLeaveLog: [],
    voiceSessionTotalSec: 0,
    voiceSleepHandle: null,
    voiceSleepWarnHandle: null,
    lateCallNotified: false,
    startupMarks: [],
    uploadTimers: Object.create(null),
    unknownUserQueue: [],
    unknownUserCache: Object.create(null),
    unknownUserCount: 0,
    unknownUserTimer: null,
    reminderTimerHandle: null,
    translationCache: Object.create(null),
    milestones: { messagesSent: 0, reactionsAdded: 0, voiceSeconds: 0 },
    expandedFolders: [],
    liveDraftLength: 0,
    liveDraftLimit: 2000,
    composerExpanded: false,
    typingAvatarsMax: 3,
    channelMuteUntil: Object.create(null),
    pendingClipTokenConfirm: { hash: null, len: 0, atMonoMs: -1 },
    voiceLastPingMs: -1,
    voicePacketLossPct: 0,
    pendingSendGuardConfirm: { channelId: null, content: null, mask: 0, atMonoMs: -1 },
    pendingWallConfirm: { channelId: null, content: null, atMonoMs: -1 },
    pendingPiiConfirm: { channelId: null, content: null, atMonoMs: -1 },
    pendingLeaveGroupConfirm: { channelId: null, atMonoMs: -1 },
    waveTemplate: "Hey {mention}, welcome to {server}!",
    quietHoursStartMin: 23 * 60,
    quietHoursEndMin: 7 * 60,
    customIdleMs: 600000,
    gutterWidthMult: 3,
    doubleTapAction: "reply",
    maxVoiceVolume: 400,
    guildFacadeCache: typeof WeakMap === "function" ? new WeakMap() : null,
    profileFacadeCache: typeof WeakMap === "function" ? new WeakMap() : null,
    guildsArrayCache: { src: null, sig: "", out: null },
    adCreativeNoFill: undefined,
    noFillCreativeSingleton: Object.freeze({ type: "no_fill" }),
    mediaJobSeq: 0,
    stores: Object.create(null),
    actions: Object.create(null)
  };

  function copyStatics(target, source) {
    if (!target || !source) return target;
    try {
      var keys = Object.getOwnPropertyNames(source);
      for (var i = 0; i < keys.length; i++) {
        var k = keys[i];
        if (k === "prototype" || k === "length" || k === "name" || k === "arguments" || k === "caller") continue;
        if (!Object.prototype.hasOwnProperty.call(target, k)) {
          try {
            var d = Object.getOwnPropertyDescriptor(source, k);
            if (d) Object.defineProperty(target, k, d);
          } catch (_) {}
        }
      }
    } catch (_) {}
    return target;
  }

  function isMeteredSavingActive() {
    return isOn("metered_data_saver") && !!liveCfg.metered;
  }

  function isThermalSavingActive() {
    return isOn("thermal_battery_governor") && (liveCfg.batteryPct <= 15 || liveCfg.thermalStatus >= 2 || !!liveCfg.powerSave);
  }

  function escapeRegexLiteral(s) {
    return String(s).replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  }

  // Wave P Production Helpers (strictly outside stripped test-hook block)
  function normalizeTypingAvatarsCap(raw) {
    if (raw === true) return 3;
    if (raw === false || raw === 0) return 0;
    var n = parseInt(raw, 10);
    return (!isFinite(n) || n <= 0) ? 0 : Math.min(6, n);
  }

  function clampExpandedBarHeight(viewportH) {
    var h = typeof viewportH === "number" && isFinite(viewportH) && viewportH > 120 ? viewportH : 480;
    return Math.max(120, Math.min(Math.floor(h * 0.55), 420));
  }

  function hasDiscordTokenLeak(text) {
    if (typeof text !== "string" || text.length < 24) return false;
    return /https?:\/\/(?:ptb\.|canary\.)?discord(?:app)?\.com\/api\/webhooks\/\d{15,22}\/[A-Za-z0-9_-]{20,}/i.test(text)
      || /mfa\.[A-Za-z0-9_-]{20,}/.test(text)
      || /[A-Za-z0-9_-]{24,28}\.[A-Za-z0-9_-]{6}\.[A-Za-z0-9_-]{25,45}/.test(text);
  }

  function fnv1aTokenHash(str) {
    var h = 0x811c9dc5;
    for (var i = 0; i < str.length; i++) {
      h ^= str.charCodeAt(i);
      h = (h + ((h << 1) + (h << 4) + (h << 7) + (h << 8) + (h << 24))) >>> 0;
    }
    return h.toString(16);
  }

  function markdownTableToCsv(markdown) {
    if (typeof markdown !== "string" || markdown.indexOf("|") < 0) return "";
    var lines = markdown.split(/\r?\n/);
    var out = [];
    for (var li = 0; li < lines.length; li++) {
      var line = lines[li].trim();
      if (line.indexOf("|") < 0) continue;
      if (line.charAt(0) === "|") line = line.slice(1);
      if (line.charAt(line.length - 1) === "|") line = line.slice(0, -1);
      var cells = line.split("|");
      var isSep = true;
      for (var ci = 0; ci < cells.length; ci++) {
        var ct = cells[ci].trim();
        if (!ct || !/^:?-{2,}:?$/.test(ct)) { isSep = false; break; }
      }
      if (isSep) continue;
      var row = [];
      for (var ri = 0; ri < cells.length; ri++) {
        var val = cells[ri].trim();
        if (val.indexOf(",") >= 0 || val.indexOf("\"") >= 0) {
          row.push("\"" + val.replace(/"/g, "\"\"") + "\"");
        } else {
          row.push(val);
        }
      }
      out.push(row.join(","));
    }
    return out.length >= 2 ? out.join("\n") : "";
  }

  function muteChannelTemporarily(channelId, presetOrMs, nowMs) {
    if (!channelId) return 0;
    var base = typeof nowMs === "number" ? nowMs : Date.now();
    var durMs = 0;
    if (typeof presetOrMs === "number" && isFinite(presetOrMs) && presetOrMs > 0) {
      durMs = Math.min(presetOrMs, 7 * 86400000);
    } else if (presetOrMs === "15m") {
      durMs = 15 * 60000;
    } else if (presetOrMs === "1h") {
      durMs = 60 * 60000;
    } else if (presetOrMs === "8h") {
      durMs = 8 * 3600000;
    } else if (presetOrMs === "tomorrow") {
      var dt = new Date(base);
      var tomorrow = new Date(dt.getFullYear(), dt.getMonth(), dt.getDate() + 1, 8, 0, 0, 0).getTime();
      durMs = Math.max(60000, tomorrow - base);
    } else {
      delete waveO.channelMuteUntil[String(channelId)];
      return 0;
    }
    var until = base + durMs;
    waveO.channelMuteUntil[String(channelId)] = until;
    return until;
  }

  function isChannelLocallyMutedNow(channelId, nowMs) {
    if (!channelId) return false;
    var key = String(channelId);
    var until = waveO.channelMuteUntil[key];
    if (!until) return false;
    var cur = typeof nowMs === "number" ? nowMs : Date.now();
    if (cur >= until) {
      delete waveO.channelMuteUntil[key];
      return false;
    }
    return true;
  }

  function formatVoiceHealthBadge(pingMs, lossPct) {
    if (typeof pingMs !== "number" || !isFinite(pingMs) || pingMs < 0) return "";
    var p = Math.round(pingMs);
    var l = (typeof lossPct === "number" && isFinite(lossPct) && lossPct > 0) ? Math.round(lossPct) : 0;
    return " [" + p + "ms" + (l > 0 ? (" " + l + "%") : "") + "]";
  }

  function safeReadDraftFile(fileMod, path, encoding) {
    if (!fileMod || typeof fileMod.readFile !== "function") return Promise.resolve(null);
    var isIgnorableDraftErr = function (err) {
      if (!err) return false;
      var s = String(err);
      return err.name === "AbortError" || err.code === "ENOENT" || s.indexOf("Abort") >= 0 || s.indexOf("ENOENT") >= 0;
    };
    var runRead = function () {
      try {
        var r = fileMod.readFile(path, encoding);
        if (r && typeof r.then === "function") {
          return r.catch(function (err) {
            if (isIgnorableDraftErr(err)) return null;
            throw err;
          });
        }
        return Promise.resolve(r);
      } catch (err) {
        if (isIgnorableDraftErr(err)) return Promise.resolve(null);
        return Promise.reject(err);
      }
    };
    if (typeof fileMod.fileExists === "function") {
      try {
        var ex = fileMod.fileExists(path);
        if (ex && typeof ex.then === "function") {
          return ex.then(function (ok) { return ok ? runRead() : null; }, function (err) {
            if (isIgnorableDraftErr(err)) return null;
            throw err;
          });
        }
        return ex ? runRead() : Promise.resolve(null);
      } catch (err) {
        if (isIgnorableDraftErr(err)) return Promise.resolve(null);
        return Promise.reject(err);
      }
    }
    return runRead();
  }

  function isSafeWordRegexPattern(pat) {
    if (typeof pat !== "string" || !pat || pat.length > 80) return false;
    // Linear-time paren-aware scanner: rejects backreferences, lookarounds, ANY quantifier on a group ')',
    // paren depth > 2, unbounded {m,}, repeat bounds > 32, and > 2 quantifiers total (zero ReDoS).
    if (/\\([1-9])/.test(pat) || /\(\?[=!<]/.test(pat)) return false;
    var depth = 0;
    var inClass = false;
    var qCount = 0;
    var optCount = 0;
    for (var qi = 0; qi < pat.length; qi++) {
      var ch = pat.charAt(qi);
      if (ch === "\\") {
        if (qi + 1 >= pat.length) return false;
        qi++;
        continue;
      }
      if (inClass) {
        if (ch === "]") inClass = false;
        continue;
      }
      if (ch === "[") {
        inClass = true;
        continue;
      }
      if (ch === "(") {
        depth++;
        if (depth > 2) return false;
        continue;
      }
      if (ch === ")") {
        depth--;
        if (depth < 0) return false;
        var nextCh = pat.charAt(qi + 1);
        if (nextCh === "*" || nextCh === "+" || nextCh === "?" || nextCh === "{") return false;
        continue;
      }
      if (ch === "*" || ch === "+") {
        qCount++;
        if (qCount > 2) return false;
      } else if (ch === "?" && (qi === 0 || pat.charAt(qi - 1) !== "(")) {
        optCount++;
        if (optCount > 3) return false;
      } else if (ch === "{") {
        var closeIdx = pat.indexOf("}", qi + 1);
        if (closeIdx < 0) return false;
        var m = /^(\d{1,2})(?:,(\d{1,2}))?$/.exec(pat.slice(qi + 1, closeIdx));
        if (!m) return false;
        var lo = parseInt(m[1], 10);
        var hi = m[2] !== undefined ? parseInt(m[2], 10) : lo;
        if (hi < lo || hi > 32) return false;
        qCount++;
        if (qCount > 2) return false;
        qi = closeIdx;
      }
    }
    return depth === 0 && !inClass;
  }

  function revealMutedMessage(msgId) {
    if (!msgId) return false;
    var key = String(msgId);
    if (!waveO.revealedMutedMessageIds[key]) {
      waveO.revealedMutedMessageIds[key] = true;
      waveO.revealedMutedOrder.push(key);
      while (waveO.revealedMutedOrder.length > 500) {
        var oldKey = waveO.revealedMutedOrder.shift();
        if (oldKey !== undefined) delete waveO.revealedMutedMessageIds[oldKey];
      }
    }
    return true;
  }

  function compileWordRules(rawRules) {
    var list = Array.isArray(rawRules) ? rawRules : (typeof rawRules === "string" ? rawRules.split(/[\r\n,]+/) : []);
    var compiled = [];
    for (var i = 0; i < list.length && compiled.length < 64; i++) {
      var item = String(list[i] || "").trim();
      if (!item || item.length > 80) continue;
      if (item.length >= 3 && item.charAt(0) === "/" && item.lastIndexOf("/") > 0) {
        var lastSlash = item.lastIndexOf("/");
        var body = item.slice(1, lastSlash);
        var flags = item.slice(lastSlash + 1).replace(/[^i]/g, "");
        if (!isSafeWordRegexPattern(body)) continue;
        try {
          compiled.push({ kind: "regex", label: item, re: new RegExp(body, flags || "i") });
        } catch (_) {}
      } else {
        compiled.push({ kind: "literal", label: item, needle: item.toLowerCase() });
      }
    }
    return compiled;
  }

  function matchWordMuteReason(msg, rulesOverride, maxCharsOverride, maxLinesOverride) {
    if (!msg || typeof msg.content !== "string" || !msg.content) return null;
    if (msg.id && waveO.revealedMutedMessageIds[String(msg.id)]) return null;
    var text = msg.content;
    var maxChars = typeof maxCharsOverride === "number" ? maxCharsOverride : waveO.wordMuteMaxChars;
    if (maxChars > 0 && text.length > maxChars) {
      return "Long message (" + text.length + " chars)";
    }
    var maxLines = typeof maxLinesOverride === "number" ? maxLinesOverride : waveO.wordMuteMaxLines;
    if (maxLines > 0) {
      var lines = 1;
      for (var li = 0; li < text.length; li++) {
        if (text.charCodeAt(li) === 10) {
          lines++;
          if (lines > maxLines) return "Long message (" + lines + "+ lines)";
        }
      }
    }
    var rules = Array.isArray(rulesOverride) ? rulesOverride : waveO.wordMuteRules;
    if (!rules || !rules.length) return null;
    var sample = text.length > 4096 ? text.slice(0, 4096) : text;
    var lower = sample.toLowerCase();
    for (var ri = 0; ri < rules.length; ri++) {
      var r = rules[ri];
      if (!r) continue;
      if (r.kind === "literal" && r.needle && lower.indexOf(r.needle) >= 0) {
        return "Muted keyword: " + r.label;
      }
      if (r.kind === "regex" && r.re && r.re.test(sample)) {
        return "Muted rule: " + r.label;
      }
    }
    return null;
  }

  function recordLastSeen(userId, nowMs) {
    if (!userId || !isOn("local_activity_trackers")) return false;
    var uid = String(userId);
    var ts = typeof nowMs === "number" && isFinite(nowMs) ? nowMs : Date.now();
    var prev = waveO.lastSeenByUser[uid];
    if (typeof prev === "number" && ts < prev + 15000) {
      return false;
    }
    waveO.lastSeenByUser[uid] = ts;
    var existingIdx = waveO.lastSeenOrder.indexOf(uid);
    if (existingIdx >= 0) waveO.lastSeenOrder.splice(existingIdx, 1);
    waveO.lastSeenOrder.push(uid);
    while (waveO.lastSeenOrder.length > 500) {
      var evicted = waveO.lastSeenOrder.shift();
      if (evicted !== undefined) delete waveO.lastSeenByUser[evicted];
    }
    recordHit("local_activity_trackers");
    return true;
  }

  function formatByteSize(bytes) {
    if (typeof bytes !== "number" || !isFinite(bytes) || bytes < 0) return "";
    if (bytes < 1024) return Math.floor(bytes) + " B";
    if (bytes < 1048576) return (bytes / 1024).toFixed(1) + " KB";
    if (bytes < 1073741824) return (bytes / 1048576).toFixed(1) + " MB";
    return (bytes / 1073741824).toFixed(2) + " GB";
  }

  function formatElapsedDuration(totalSec) {
    var sec = Math.max(0, Math.floor(totalSec || 0));
    var h = Math.floor(sec / 3600);
    var m = Math.floor((sec % 3600) / 60);
    var s = sec % 60;
    var mm = m < 10 ? "0" + m : "" + m;
    var ss = s < 10 ? "0" + s : "" + s;
    return h > 0 ? (h + ":" + mm + ":" + ss) : (mm + ":" + ss);
  }

  function formatExactTimestamp(ts, editedTs) {
    var d = ts ? new Date(ts) : null;
    if (!d || isNaN(d.getTime())) return "";
    function p2(n) { return n < 10 ? "0" + n : "" + n; }
    var base = p2(d.getHours()) + ":" + p2(d.getMinutes()) + ":" + p2(d.getSeconds());
    if (editedTs) {
      var ed = new Date(editedTs);
      if (!isNaN(ed.getTime())) {
        base += " (ed " + p2(ed.getHours()) + ":" + p2(ed.getMinutes()) + ":" + p2(ed.getSeconds()) + ")";
      }
    }
    return base;
  }

  function formatTimeoutRemaining(untilIso, nowMs) {
    if (!untilIso) return null;
    var endMs = Date.parse(untilIso);
    var cur = typeof nowMs === "number" ? nowMs : Date.now();
    if (!isFinite(endMs) || endMs <= cur) return null;
    var diffSec = Math.ceil((endMs - cur) / 1000);
    if (diffSec < 60) return diffSec + "s";
    if (diffSec < 3600) return Math.ceil(diffSec / 60) + "m";
    if (diffSec < 86400) return Math.floor(diffSec / 3600) + "h " + Math.floor((diffSec % 3600) / 60) + "m";
    return Math.floor(diffSec / 86400) + "d " + Math.floor((diffSec % 86400) / 3600) + "h";
  }

  function formatClientDevices(clientStatus) {
    if (!clientStatus || typeof clientStatus !== "object") return [];
    var kinds = ["desktop", "mobile", "web", "embedded"];
    var out = [];
    for (var i = 0; i < kinds.length; i++) {
      var st = clientStatus[kinds[i]];
      if (st && st !== "offline") out.push({ device: kinds[i], status: String(st) });
    }
    return out;
  }

  function resolveStaffTag(guild, memberRoles, rolesMap, userId) {
    if (!guild || !userId) return null;
    if (guild.ownerId && String(guild.ownerId) === String(userId)) return "Owner";
    if (!Array.isArray(memberRoles) || !rolesMap) return null;
    var best = null;
    var rank = 0;
    for (var i = 0; i < memberRoles.length; i++) {
      var role = rolesMap[memberRoles[i]];
      if (!role || role.permissions === undefined) continue;
      var permNum = parseInt(String(role.permissions), 10);
      if (!isFinite(permNum)) continue;
      if ((permNum & 8) !== 0 && rank < 4) { best = "Admin"; rank = 4; }
      else if ((permNum & 32) !== 0 && rank < 3) { best = "Manager"; rank = 3; }
      else if (((permNum & 2) !== 0 || (permNum & 4) !== 0 || (permNum & 8192) !== 0) && rank < 2) { best = "Mod"; rank = 2; }
    }
    return best;
  }

  function hasPiiRisk(text) {
    if (typeof text !== "string" || !text) return null;
    var sec = hasSecretRisk(text);
    if (sec) return sec;
    if (/\b[A-Za-z0-9._%+-]{1,64}@[A-Za-z0-9.-]{1,128}\.[A-Za-z]{2,12}\b/.test(text)) {
      return "Email address";
    }
    if (/(?:^|\s)(?:\+\d{1,3}[\s.-]?)?(?:\(\d{2,4}\)|\d{2,4})[\s.-]\d{3,4}[\s.-]\d{3,4}(?=$|\s|[.,!?])/.test(text)) {
      return "Phone number";
    }
    return null;
  }

  function redactForScreenshot(text, aliasState) {
    if (typeof text !== "string") return "";
    var out = text;
    out = out.replace(/mfa\.[A-Za-z0-9_-]{20,}/g, "[REDACTED_TOKEN]");
    out = out.replace(/[A-Za-z0-9_-]{24,28}\.[A-Za-z0-9_-]{6}\.[A-Za-z0-9_-]{25,45}/g, "[REDACTED_TOKEN]");
    out = out.replace(/\b(?:AKIA|ASIA)[0-9A-Z]{16}\b/g, "[REDACTED_KEY]");
    out = out.replace(/\b(?:ghp|gho|ghu|ghs|ghr)_[A-Za-z0-9]{36}\b/g, "[REDACTED_KEY]");
    out = out.replace(/\b[A-Za-z0-9._%+-]{1,64}@[A-Za-z0-9.-]{1,128}\.[A-Za-z]{2,12}\b/g, "[REDACTED_EMAIL]");
    out = out.replace(/\b(?:\d{1,3}\.){3}\d{1,3}\b/g, "[REDACTED_IP]");
    out = out.replace(/(?:^|\s)(?:\+\d{1,3}[\s.-]?)?(?:\(\d{2,4}\)|\d{2,4})[\s.-]\d{3,4}[\s.-]\d{3,4}(?=$|\s|[.,!?])/g, " [REDACTED_PHONE]");
    out = out.replace(/\b(?:\d[ -]?){13,19}\b/g, function (cand) {
      var d = cand.replace(/[ -]/g, "");
      return luhnValid(d) ? "[REDACTED_CARD]" : cand;
    });
    if (aliasState && typeof aliasState === "object") {
      out = out.replace(/<@!?(\d{17,20})>/g, function (_, uid) {
        return "@" + getRedactedAlias(uid, aliasState);
      });
    }
    recordHit("safe_screenshots_redactor");
    return out;
  }

  function getRedactedAlias(userId, aliasState) {
    var st = aliasState || { map: Object.create(null), next: 1 };
    var key = String(userId || "unknown");
    if (!st.map[key]) {
      st.map[key] = "User " + st.next;
      st.next++;
    }
    return st.map[key];
  }

  function redactRawJsonPii(obj, depth) {
    var d = depth || 0;
    if (d > 8 || obj === null || obj === undefined) return obj;
    if (typeof obj !== "object") return obj;
    if (Array.isArray(obj)) {
      var arr = [];
      for (var i = 0; i < obj.length; i++) arr.push(redactRawJsonPii(obj[i], d + 1));
      return arr;
    }
    var out = {};
    var keys = Object.keys(obj);
    for (var k = 0; k < keys.length; k++) {
      var key = keys[k];
      var low = key.toLowerCase();
      if (low === "email" || low === "phone" || low === "token" || low === "password" ||
          low === "authorization" || low.indexOf("secret") >= 0 || low.indexOf("mfatoken") >= 0) {
        out[key] = "[REDACTED]";
      } else {
        out[key] = redactRawJsonPii(obj[key], d + 1);
      }
    }
    return out;
  }

  function extractCodeBlocks(text) {
    if (typeof text !== "string" || text.indexOf("```") < 0) return [];
    var blocks = [];
    var idx = 0;
    var n = text.length;
    while (idx < n) {
      var open = text.indexOf("```", idx);
      if (open < 0) break;
      var close = text.indexOf("```", open + 3);
      if (close < 0) break;
      var raw = text.slice(open + 3, close);
      var nl = raw.indexOf("\n");
      var lang = "";
      var code = raw;
      if (nl >= 0 && nl <= 24 && /^[A-Za-z0-9_+#.-]*$/.test(raw.slice(0, nl).trim())) {
        lang = raw.slice(0, nl).trim();
        code = raw.slice(nl + 1);
      }
      blocks.push({ lang: lang, code: code.replace(/\n$/, "") });
      idx = close + 3;
    }
    if (blocks.length > 0) recordHit("copy_code_blocks");
    return blocks;
  }

  function formatEmbedsText(embeds) {
    if (!Array.isArray(embeds) || embeds.length === 0) return "";
    var out = [];
    for (var i = 0; i < embeds.length; i++) {
      var e = embeds[i];
      if (!e || typeof e !== "object") continue;
      var lines = [];
      if (e.author && e.author.name) lines.push(String(e.author.name));
      if (e.title) lines.push(String(e.title));
      if (e.description) lines.push(String(e.description));
      if (Array.isArray(e.fields)) {
        for (var fi = 0; fi < e.fields.length; fi++) {
          var f = e.fields[fi];
          if (f && (f.name || f.value)) lines.push((f.name || "") + ": " + (f.value || ""));
        }
      }
      if (e.url) lines.push(String(e.url));
      if (lines.length > 0) out.push(lines.join("\n"));
    }
    if (out.length > 0) recordHit("copy_message_embeds");
    return out.join("\n\n");
  }

  function buildQuoteText(selected) {
    if (typeof selected !== "string" || !selected.trim()) return "";
    var lines = selected.split("\n");
    var quoted = [];
    for (var i = 0; i < lines.length; i++) quoted.push("> " + lines[i]);
    recordHit("selective_copy_quote");
    return quoted.join("\n") + "\n";
  }

  function extractMessageLinks(msg) {
    if (!msg || typeof msg !== "object") return [];
    var seen = Object.create(null);
    var out = [];
    function addUrl(u) {
      if (typeof u !== "string" || !/^https?:\/\//i.test(u)) return;
      var cleaned = isOn("clean_tracking_links") ? cleanUrl(u) : u;
      if (!seen[cleaned]) {
        seen[cleaned] = true;
        out.push(cleaned);
      }
    }
    if (typeof msg.content === "string" && msg.content.indexOf("http") >= 0) {
      var m = msg.content.match(/https?:\/\/[^\s<>()]+/gi);
      if (m) { for (var i = 0; i < m.length; i++) addUrl(m[i]); }
    }
    if (Array.isArray(msg.attachments)) {
      for (var a = 0; a < msg.attachments.length; a++) {
        if (msg.attachments[a] && msg.attachments[a].url) addUrl(msg.attachments[a].url);
      }
    }
    if (Array.isArray(msg.embeds)) {
      for (var e = 0; e < msg.embeds.length; e++) {
        var em = msg.embeds[e];
        if (!em) continue;
        if (em.url) addUrl(em.url);
        if (em.image && em.image.url) addUrl(em.image.url);
      }
    }
    if (out.length > 0) recordHit("message_links_list");
    return out;
  }

  function buildWebSearchUrl(engine, text) {
    var q = encodeURIComponent(String(text || "").trim().slice(0, 500));
    if (!q) return "";
    var eng = String(engine || "google").toLowerCase();
    recordHit("search_message_web");
    if (eng === "ddg" || eng === "duckduckgo") return "https://duckduckgo.com/?q=" + q;
    if (eng === "wiki" || eng === "wikipedia") return "https://en.wikipedia.org/w/index.php?search=" + q;
    if (eng === "yt" || eng === "youtube") return "https://www.youtube.com/results?search_query=" + q;
    return "https://www.google.com/search?q=" + q;
  }

  function buildReverseImageUrl(engine, imageUrl) {
    var u = encodeURIComponent(String(imageUrl || "").trim());
    if (!u) return "";
    var eng = String(engine || "lens").toLowerCase();
    recordHit("reverse_image_search");
    if (eng === "saucenao") return "https://saucenao.com/search.php?url=" + u;
    if (eng === "tineye") return "https://tineye.com/search?url=" + u;
    if (eng === "iqdb") return "https://iqdb.org/?url=" + u;
    if (eng === "yandex") return "https://yandex.com/images/search?rpt=imageview&url=" + u;
    return "https://lens.google.com/uploadbyurl?url=" + u;
  }

  function parseDiscordMessageLink(text) {
    if (typeof text !== "string" || text.indexOf("/channels/") < 0) return null;
    var m = /https?:\/\/(?:(?:ptb|canary)\.)?discord(?:app)?\.com\/channels\/(@me|\d{17,20})\/(\d{17,20})\/(\d{17,20})/i.exec(text);
    if (!m) return null;
    recordHit("preview_message_links");
    return { guildId: m[1], channelId: m[2], messageId: m[3] };
  }

  function extractInviteCodes(text) {
    if (typeof text !== "string") return [];
    var out = [];
    var seen = Object.create(null);
    var re = /(?:https?:\/\/)?(?:www\.)?(?:discord\.gg|discord(?:app)?\.com\/invite)\/([A-Za-z0-9-]{2,32})/gi;
    var m;
    while ((m = re.exec(text)) !== null) {
      if (!seen[m[1]]) {
        seen[m[1]] = true;
        out.push(m[1]);
      }
    }
    if (out.length > 0) recordHit("invite_link_inspector");
    return out;
  }

  function escapeHtml(s) {
    return String(s || "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function exportLoadedMessages(messages, format) {
    var list = Array.isArray(messages) ? messages : [];
    var fmt = String(format || "txt").toLowerCase();
    recordHit("offline_chat_exporter");
    if (fmt === "json") {
      var safe = [];
      for (var i = 0; i < list.length; i++) {
        var m = list[i] || {};
        safe.push({
          id: m.id || "",
          author: (m.author && (m.author.globalName || m.author.username)) || m.authorName || "Unknown",
          timestamp: m.timestamp || "",
          content: typeof m.content === "string" ? m.content : ""
        });
      }
      return JSON.stringify({ exportedAt: new Date().toISOString(), count: safe.length, messages: safe }, null, 2);
    }
    if (fmt === "html") {
      var rows = ["<!doctype html><html><head><meta charset=\"utf-8\"><style>body{background:#111;color:#eee;font-family:sans-serif;padding:16px}.m{margin:8px 0;padding:8px;background:#1d1f26;border-radius:8px}.a{font-weight:700;color:#8ea1e1}.t{font-size:12px;color:#999;margin-left:8px}</style></head><body>"];
      for (var h = 0; h < list.length; h++) {
        var hm = list[h] || {};
        var ha = (hm.author && (hm.author.globalName || hm.author.username)) || hm.authorName || "Unknown";
        rows.push("<div class=\"m\"><span class=\"a\">" + escapeHtml(ha) + "</span><span class=\"t\">" + escapeHtml(hm.timestamp || "") + "</span><div>" + escapeHtml(hm.content || "") + "</div></div>");
      }
      rows.push("</body></html>");
      return rows.join("\n");
    }
    var lines = [];
    for (var t = 0; t < list.length; t++) {
      var tm = list[t] || {};
      var ta = (tm.author && (tm.author.globalName || tm.author.username)) || tm.authorName || "Unknown";
      lines.push("[" + (tm.timestamp || "") + "] " + ta + ": " + (tm.content || ""));
    }
    return lines.join("\n");
  }

  function decodePermissionBits(bitStr) {
    var PERM_FLAGS = [
      ["CREATE_INSTANT_INVITE", 1],
      ["KICK_MEMBERS", 2],
      ["BAN_MEMBERS", 4],
      ["ADMINISTRATOR", 8],
      ["MANAGE_CHANNELS", 16],
      ["MANAGE_GUILD", 32],
      ["ADD_REACTIONS", 64],
      ["VIEW_AUDIT_LOG", 128],
      ["VIEW_CHANNEL", 1024],
      ["SEND_MESSAGES", 2048],
      ["MANAGE_MESSAGES", 8192],
      ["EMBED_LINKS", 16384],
      ["ATTACH_FILES", 32768],
      ["READ_MESSAGE_HISTORY", 65536],
      ["MENTION_EVERYONE", 131072],
      ["CONNECT", 1048576],
      ["SPEAK", 2097152],
      ["MUTE_MEMBERS", 4194304],
      ["DEAFEN_MEMBERS", 8388608],
      ["MOVE_MEMBERS", 16777216],
      ["MANAGE_NICKNAMES", 134217728],
      ["MANAGE_ROLES", 268435456],
      ["MANAGE_WEBHOOKS", 536870912]
    ];
    var lowBits = parseInt(String(bitStr || "0"), 10);
    if (!isFinite(lowBits)) lowBits = 0;
    var granted = [];
    var denied = [];
    var isAdmin = (lowBits & 8) !== 0;
    for (var i = 0; i < PERM_FLAGS.length; i++) {
      var ok = isAdmin || (lowBits & PERM_FLAGS[i][1]) !== 0;
      if (ok) granted.push(PERM_FLAGS[i][0]);
      else denied.push(PERM_FLAGS[i][0]);
    }
    recordHit("permissions_viewer");
    return { granted: granted, denied: denied };
  }

  function extractSpotifyTrack(activities) {
    if (!Array.isArray(activities)) return null;
    for (var i = 0; i < activities.length; i++) {
      var a = activities[i];
      if (!a || a.type !== 2) continue;
      if (String(a.name || "").toLowerCase() !== "spotify" && !a.sync_id) continue;
      var cover = "";
      if (a.assets && typeof a.assets.large_image === "string" && a.assets.large_image.indexOf("spotify:") === 0) {
        cover = "https://i.scdn.co/image/" + a.assets.large_image.slice(8);
      }
      recordHit("copy_spotify_track_art");
      return {
        title: a.details || "",
        artist: a.state || "",
        album: (a.assets && a.assets.large_text) || "",
        trackUrl: a.sync_id ? ("https://open.spotify.com/track/" + a.sync_id) : "",
        coverUrl640: cover
      };
    }
    return null;
  }

  function buildDiscordTimestamp(dateOrMs, style) {
    var ms = typeof dateOrMs === "number" ? dateOrMs : Date.parse(String(dateOrMs || ""));
    if (!isFinite(ms)) ms = Date.now();
    var sec = Math.floor(ms / 1000);
    var st = /^(?:t|T|d|D|f|F|R)$/.test(String(style || "")) ? String(style) : "f";
    recordHit("timestamp_builder_sheet");
    return "<t:" + sec + ":" + st + ">";
  }

  function applyCustomTextMacros(text) {
    if (typeof text !== "string" || !text) return text;
    var changed = false;
    var BUILTINS = {
      "/shrug": "\u00af\\_(\u30c4)_/\u00af",
      "/tableflip": "(\u256f\u00b0\u25a1\u00b0)\u256f\ufe35 \u253b\u2501\u253b",
      "/unflip": "\u252c\u2500\u252c \u30ce( \u309c-\u309c\u30ce)",
      "/lenny": "( \u0361\u00b0 \u035c\u0296 \u0361\u00b0)"
    };
    var out = transformOutsideCode(text, function (seg) {
      var s = seg.replace(/(^|\s)(\/(?:shrug|tableflip|unflip|lenny))(?=$|\s)/gi, function (_, pre, cmd) {
        var rep = BUILTINS[cmd.toLowerCase()];
        if (!rep) return pre + cmd;
        changed = true;
        return pre + rep;
      });
      var macroKeys = Object.keys(waveO.customMacros);
      var limit = Math.min(100, macroKeys.length);
      for (var mi = 0; mi < limit; mi++) {
        var mk = macroKeys[mi];
        if (!mk || mk.length > 48) continue;
        var re = new RegExp("(^|\\s)" + escapeRegexLiteral(mk) + "(?=$|\\s|[.,!?])", "g");
        s = s.replace(re, function (_, pre) {
          changed = true;
          return pre + waveO.customMacros[mk];
        });
      }
      return s;
    });
    if (changed) recordHit("custom_text_macros");
    return out;
  }

  function applyQuickTextTransform(text) {
    if (typeof text !== "string" || text.indexOf("/") !== 0) return text;
    var m = /^\/(mock|spoilchars|code)\s+([\s\S]+)$/i.exec(text);
    if (!m) return text;
    var mode = m[1].toLowerCase();
    var body = m[2];
    recordHit("quick_text_transforms");
    if (mode === "code") return "```\n" + body + "\n```";
    if (mode === "mock") {
      var flip = false;
      var out = "";
      for (var i = 0; i < body.length; i++) {
        var ch = body.charAt(i);
        if (/[a-zA-Z]/.test(ch)) {
          out += flip ? ch.toUpperCase() : ch.toLowerCase();
          flip = !flip;
        } else {
          out += ch;
        }
      }
      return out;
    }
    if (mode === "spoilchars") {
      var sp = [];
      var cap = Math.min(body.length, 250);
      for (var j = 0; j < cap; j++) {
        var c = body.charAt(j);
        sp.push(c === " " ? " " : ("||" + c + "||"));
      }
      return sp.join("");
    }
    return text;
  }

  function maskTranslatableTokens(text) {
    var tokens = [];
    var masked = String(text || "").replace(/(```[\s\S]*?```|`[^`\n]+`|https?:\/\/[^\s<>()]+|<[@#a:!?&t][^>\s]+>)/g, function (tok) {
      var idx = tokens.length;
      tokens.push(tok);
      return "[[ZX" + idx + "]]";
    });
    return { masked: masked, tokens: tokens };
  }

  function unmaskTranslatableTokens(text, tokens) {
    if (!Array.isArray(tokens) || !tokens.length) return text;
    return String(text || "").replace(/\[\[ZX(\d+)\]\]/g, function (full, idxStr) {
      var idx = parseInt(idxStr, 10);
      return (idx >= 0 && idx < tokens.length) ? tokens[idx] : full;
    });
  }

  function extractMentionAtCursor(text, cursorPos) {
    if (typeof text !== "string" || !text || text.length > 4000) return null;
    var pos = typeof cursorPos === "number" ? cursorPos : 0;
    if (pos < 0 || pos > text.length) return null;
    var re = /<@!?(\d{17,20})>/g;
    var m;
    while ((m = re.exec(text)) !== null) {
      if (pos >= m.index && pos <= m.index + m[0].length) {
        recordHit("clickable_composer_mentions");
        return { userId: m[1], start: m.index, end: m.index + m[0].length };
      }
    }
    return null;
  }

  function isInQuietHours(dateObj, startMin, endMin) {
    var d = dateObj || new Date();
    var mins = d.getHours() * 60 + d.getMinutes();
    var s = typeof startMin === "number" ? startMin : waveO.quietHoursStartMin;
    var e = typeof endMin === "number" ? endMin : waveO.quietHoursEndMin;
    if (s === e) return false;
    return s < e ? (mins >= s && mins < e) : (mins >= s || mins < e);
  }

  function matchesKeywordAlert(content, keywords) {
    if (typeof content !== "string" || !content) return null;
    var list = Array.isArray(keywords) ? keywords : liveCfg.keywords;
    if (!list || !list.length) return null;
    var maxKw = Math.min(40, list.length);
    for (var i = 0; i < maxKw; i++) {
      var kw = String(list[i] || "").trim();
      if (kw.length < 2 || kw.length > 64) continue;
      var re = new RegExp("(^|[^A-Za-z0-9_])" + escapeRegexLiteral(kw) + "(?=$|[^A-Za-z0-9_])", "i");
      if (re.test(content)) {
        recordHit("keyword_highlight_alerts");
        return kw;
      }
    }
    return null;
  }

  function applyBionicReading(text) {
    if (typeof text !== "string" || !text) return text;
    recordHit("dyslexia_reading_mode");
    return transformOutsideCode(text, function (seg) {
      var parts = seg.split(/(https?:\/\/[^\s<>()]+|<[@#a:!?&t][^>\s]+>|\*\*[^*\n]+\*\*)/g);
      for (var i = 0; i < parts.length; i += 2) {
        parts[i] = parts[i].replace(/\b([A-Za-z]{3,})\b/g, function (_, word) {
          var cut = word.length <= 4 ? 2 : Math.ceil(word.length * 0.45);
          return "**" + word.slice(0, cut) + "**" + word.slice(cut);
        });
      }
      return parts.join("");
    });
  }

  function buildChannelCatchupDigest(messages) {
    var list = Array.isArray(messages) ? messages : [];
    var topReacted = [];
    var links = [];
    var codeCount = 0;
    var questions = [];
    var mentions = [];
    var seenLinks = Object.create(null);
    for (var i = 0; i < list.length; i++) {
      var m = list[i];
      if (!m || typeof m !== "object") continue;
      var content = typeof m.content === "string" ? m.content : "";
      var author = (m.author && (m.author.globalName || m.author.username)) || m.authorName || "User";
      var reactSum = 0;
      if (Array.isArray(m.reactions)) {
        for (var r = 0; r < m.reactions.length; r++) {
          reactSum += (m.reactions[r] && m.reactions[r].count) || 0;
        }
      }
      if (reactSum > 0) topReacted.push({ id: m.id, author: author, count: reactSum, preview: content.slice(0, 120) });
      if (content.indexOf("```") >= 0) codeCount++;
      if (content.indexOf("?") >= 0 && questions.length < 10) {
        questions.push({ id: m.id, author: author, preview: content.slice(0, 120) });
      }
      if (voiceState.selfUserId && content.indexOf("<@" + voiceState.selfUserId) >= 0 && mentions.length < 10) {
        mentions.push({ id: m.id, author: author, preview: content.slice(0, 120) });
      }
      if (content.indexOf("http") >= 0) {
        var found = content.match(/https?:\/\/[^\s<>()]+/gi);
        if (found) {
          for (var u = 0; u < found.length && links.length < 20; u++) {
            if (!seenLinks[found[u]]) {
              seenLinks[found[u]] = true;
              links.push(found[u]);
            }
          }
        }
      }
    }
    topReacted.sort(function (a, b) { return b.count - a.count; });
    recordHit("local_channel_digest");
    return {
      totalMessages: list.length,
      topReacted: topReacted.slice(0, 5),
      links: links,
      codeBlocks: codeCount,
      questions: questions,
      mentions: mentions
    };
  }

  function fuzzyOmniSearch(query, items) {
    var q = String(query || "").trim().toLowerCase();
    var list = Array.isArray(items) ? items : [];
    if (!q) return list.slice(0, 20);
    var scored = [];
    for (var i = 0; i < list.length; i++) {
      var it = list[i];
      var label = String((it && (it.name || it.label || it.title)) || "").toLowerCase();
      if (!label) continue;
      var score = -1;
      if (label === q) score = 1000;
      else if (label.indexOf(q) === 0) score = 800 - label.length;
      else if (label.indexOf(q) > 0) score = 500 - label.indexOf(q);
      else {
        var qi = 0;
        var span = 0;
        for (var li = 0; li < label.length && qi < q.length; li++) {
          if (label.charCodeAt(li) === q.charCodeAt(qi)) { qi++; span += li; }
        }
        if (qi === q.length) score = 200 - Math.min(180, span);
      }
      if (score >= 0) scored.push({ item: it, score: score });
    }
    scored.sort(function (a, b) { return b.score - a.score; });
    var out = [];
    for (var s = 0; s < scored.length && s < 20; s++) out.push(scored[s].item);
    recordHit("mobile_quick_switcher");
    return out;
  }

  function renderMarkdownPreview(draft) {
    var src = String(draft || "");
    var resolved = src.replace(/<t:(\d{9,12})(?::([tTdDfFR]))?>/g, function (_, secStr) {
      var ms = parseInt(secStr, 10) * 1000;
      if (!isFinite(ms)) return _;
      var d = new Date(ms);
      return isNaN(d.getTime()) ? _ : d.toISOString().slice(0, 16).replace("T", " ") + " UTC";
    });
    var codeBlocks = extractCodeBlocks(src).length;
    var spoilers = (src.match(/\|\|[^|\n]+\|\|/g) || []).length;
    var maskedLinks = (src.match(/\[[^\]\n]+\]\(https?:\/\/[^)\s]+\)/g) || []).length;
    recordHit("composer_markdown_preview");
    return {
      previewText: resolved,
      charCount: src.length,
      codeBlocks: codeBlocks,
      spoilers: spoilers,
      maskedLinks: maskedLinks
    };
  }

  function inspectPastedText(text) {
    var raw = String(text || "");
    var cleaned = isOn("clean_tracking_links") ? cleanTextUrls(raw) : raw;
    var secretOrPii = hasPiiRisk(raw);
    var looksLikeCode = raw.indexOf("\n") >= 0 &&
      /(?:function\s+\w+|const\s+\w+\s*=|class\s+\w+|public\s+static|def\s+\w+\(|import\s+\{|SELECT\s+.+\s+FROM\s+)/i.test(raw) &&
      raw.indexOf("```") < 0;
    recordHit("clipboard_smart_paste");
    return {
      cleanedText: cleaned,
      trackingStripped: cleaned !== raw,
      secretOrPiiRisk: secretOrPii,
      suggestCodeFence: looksLikeCode,
      codeWrapped: looksLikeCode ? ("```\n" + raw + "\n```") : raw
    };
  }

  function applySpoilerToUpload(upload) {
    if (!upload || typeof upload !== "object") return upload;
    var out = (Object.isFrozen(upload) || !Object.isExtensible(upload)) ? Object.assign({}, upload) : upload;
    out.is_spoiler = true;
    out.spoiler = true;
    if (typeof out.filename === "string" && out.filename.indexOf("SPOILER_") !== 0) {
      out.filename = "SPOILER_" + out.filename;
    }
    recordHit("auto_spoiler_uploads");
    return out;
  }

  function encodeHighlightColorWithMult(rgbInt, mult) {
    var m = Math.max(1, Math.min(8, Math.floor(mult || 1)));
    var alpha = m === 1 ? 0xFF : (256 - m);
    return (((alpha & 0xFF) << 24) | (rgbInt & 0xFFFFFF)) | 0;
  }

  function recordRecentChannel(channelId) {
    if (!channelId) return;
    var cid = String(channelId);
    var next = [cid];
    for (var i = 0; i < waveO.recentChannels.length && next.length < 20; i++) {
      if (waveO.recentChannels[i] !== cid) next.push(waveO.recentChannels[i]);
    }
    waveO.recentChannels = next;
    if (isOn("recent_channels_switcher")) recordHit("recent_channels_switcher");
  }

  function startVoiceSleepTimer(minutes) {
    if (waveO.voiceSleepHandle && typeof clearTimeout === "function") {
      try { clearTimeout(waveO.voiceSleepHandle); } catch (_) {}
    }
    if (waveO.voiceSleepWarnHandle && typeof clearTimeout === "function") {
      try { clearTimeout(waveO.voiceSleepWarnHandle); } catch (_) {}
    }
    waveO.voiceSleepHandle = null;
    waveO.voiceSleepWarnHandle = null;
    if (!isOn("voice_sleep_timer") || typeof setTimeout !== "function") return false;
    var mins = Math.max(1, Math.min(120, Math.floor(minutes || 30)));
    var totalMs = mins * 60000;
    if (mins >= 2) {
      waveO.voiceSleepWarnHandle = setTimeout(function () {
        waveO.voiceSleepWarnHandle = null;
        if (voiceState.channelId) bridgeCall("toast", "Voice sleep timer: 1 minute remaining", "");
      }, totalMs - 60000);
    }
    waveO.voiceSleepHandle = setTimeout(function () {
      waveO.voiceSleepHandle = null;
      if (isOn("voice_sleep_timer") && voiceState.channelId && typeof selectVoiceChannelFn === "function") {
        recordHit("voice_sleep_timer");
        try { selectVoiceChannelFn(null); } catch (_) {}
        bridgeCall("toast", "Voice sleep timer ended call", "");
      }
    }, totalMs);
    recordHit("voice_sleep_timer");
    return true;
  }

  function armNextReminderTimer() {
    if (waveO.reminderTimerHandle && typeof clearTimeout === "function") {
      try { clearTimeout(waveO.reminderTimerHandle); } catch (_) {}
      waveO.reminderTimerHandle = null;
    }
    if (typeof setTimeout !== "function") return;
    var now = Date.now();
    var nextDue = -1;
    for (var i = 0; i < waveO.reminders.length; i++) {
      var r = waveO.reminders[i];
      if (!r.fired && (nextDue < 0 || r.dueAt < nextDue)) {
        nextDue = r.dueAt;
      }
    }
    if (nextDue >= 0) {
      var waitMs = Math.max(50, Math.min(2147483000, nextDue - now));
      waveO.reminderTimerHandle = setTimeout(function () {
        waveO.reminderTimerHandle = null;
        checkDueReminders();
        armNextReminderTimer();
      }, waitMs);
    }
  }

  function scheduleMessageReminder(channelId, messageId, delayMsVal, preview) {
    if (!channelId || !messageId) return null;
    var dueAt = Date.now() + Math.max(1000, Math.floor(delayMsVal || 3600000));
    var item = {
      id: channelId + ":" + messageId + ":" + dueAt,
      channelId: String(channelId),
      messageId: String(messageId),
      dueAt: dueAt,
      preview: String(preview || "").slice(0, 120),
      fired: false
    };
    if (waveO.reminders.length >= 100) waveO.reminders.shift();
    waveO.reminders.push(item);
    armNextReminderTimer();
    recordHit("message_reminders");
    return item;
  }

  function checkDueReminders(nowMs) {
    var now = typeof nowMs === "number" ? nowMs : Date.now();
    var due = [];
    for (var i = 0; i < waveO.reminders.length; i++) {
      var r = waveO.reminders[i];
      if (!r.fired && r.dueAt <= now) {
        r.fired = true;
        due.push(r);
        bridgeCall("toast", "Reminder: " + (r.preview || "Saved message"), "");
      }
    }
    return due;
  }

  function isGuildAllowedInFocus(guildId) {
    if (!isOn("focus_workspace_mode")) return true;
    var keys = Object.keys(waveO.focusAllowGuildIds);
    if (keys.length === 0) return true;
    return !!waveO.focusAllowGuildIds[String(guildId)];
  }

  function isVoiceMutedQuietNow() {
    if (isOn("quiet_call_notifications") && voiceState.channelId) return true;
    if (isOn("scheduled_quiet_hours") && isInQuietHours(new Date())) return true;
    return false;
  }

  function processUnknownMentionsInContent(content) {
    if (!isOn("fix_unknown_mentions") || typeof content !== "string" || content.indexOf("<@") < 0) return;
    var re = /<@!?(\d{17,20})>/g;
    var m;
    var userStore = waveO.stores.UserStore;
    while ((m = re.exec(content)) !== null) {
      var uid = m[1];
      if (waveO.unknownUserCache[uid]) continue;
      if (userStore && typeof userStore.getUser === "function" && userStore.getUser(uid)) {
        waveO.unknownUserCache[uid] = true;
        waveO.unknownUserCount++;
        continue;
      }
      if (waveO.unknownUserCount < 5000) {
        waveO.unknownUserCache[uid] = "queued";
        waveO.unknownUserCount++;
        waveO.unknownUserQueue.push(uid);
      }
    }
    if (waveO.unknownUserQueue.length > 0 && !waveO.unknownUserTimer && typeof setTimeout === "function") {
      waveO.unknownUserTimer = setTimeout(function pumpUnknown() {
        waveO.unknownUserTimer = null;
        if (!waveO.unknownUserQueue.length) return;
        var nextId = waveO.unknownUserQueue.shift();
        waveO.unknownUserCache[nextId] = true;
        recordHit("fix_unknown_mentions");
        try {
          if (waveO.actions.UserActionCreators && typeof waveO.actions.UserActionCreators.getUser === "function") {
            waveO.actions.UserActionCreators.getUser(nextId);
          }
        } catch (_) {}
        if (waveO.unknownUserQueue.length > 0) {
          waveO.unknownUserTimer = setTimeout(pumpUnknown, 400);
        }
      }, 400);
    }
  }

  // ==================== Wave V State & Pure-ASCII ES5 Helpers (+12 Features) ====================

  var waveV = {
    mutedReminder: { active: false, reason: null, channelId: null, updatedAt: 0, pillText: "" },
    lastMutedSpeakWarnMonoMs: -1,
    voiceLedger: { totalSeconds: 0, sessionCount: 0, byChannel: Object.create(null), byChannelOrder: [], lastUpdatedAt: 0 },
    lastCallSummary: null,
    callSummaryHistory: [],
    channelQuietModes: Object.create(null),
    channelQuietOrder: [],
    latestPinByChannel: Object.create(null),
    latestPinOrder: [],
    activeThreadByChannel: Object.create(null),
    activeThreadOrder: [],
    clipping: { consecutiveHotFrames: 0, clipCount: 0, lastPeakDb: -60, isClipping: false, lastWarnMonoMs: -1 },
    channelNotes: Object.create(null),
    channelNotesOrder: []
  };

  function resetWaveVClipping() {
    waveV.clipping.consecutiveHotFrames = 0;
    waveV.clipping.clipCount = 0;
    waveV.clipping.lastPeakDb = -60;
    waveV.clipping.isClipping = false;
    waveV.clipping.lastWarnMonoMs = -1;
  }

  function clearWaveVMutedReminder() {
    waveV.mutedReminder.active = false;
    waveV.mutedReminder.reason = null;
    waveV.mutedReminder.channelId = null;
    waveV.mutedReminder.updatedAt = 0;
    waveV.mutedReminder.pillText = "";
  }

  function resetWaveVSessionState() {
    clearWaveVMutedReminder();
    waveV.lastMutedSpeakWarnMonoMs = -1;
    waveV.voiceLedger = { totalSeconds: 0, sessionCount: 0, byChannel: Object.create(null), byChannelOrder: [], lastUpdatedAt: 0 };
    waveV.lastCallSummary = null;
    waveV.callSummaryHistory = [];
    waveV.channelQuietModes = Object.create(null);
    waveV.channelQuietOrder = [];
    waveV.latestPinByChannel = Object.create(null);
    waveV.latestPinOrder = [];
    waveV.activeThreadByChannel = Object.create(null);
    waveV.activeThreadOrder = [];
    resetWaveVClipping();
  }

  function buildDetailedReactionSummary(reactions, sortMode) {
    var mode = (sortMode === "super" || sortMode === "standard" || sortMode === "name") ? sortMode : "total";
    var items = [];
    var totalCount = 0;
    var standardCount = 0;
    var superCount = 0;
    if (Array.isArray(reactions)) {
      for (var i = 0; i < reactions.length; i++) {
        var r = reactions[i];
        if (!r || typeof r !== "object") continue;
        var burst = 0;
        if (r.count_details && typeof r.count_details.burst === "number" && isFinite(r.count_details.burst)) {
          burst = Math.max(0, Math.floor(r.count_details.burst));
        } else if (r.countDetails && typeof r.countDetails.burst === "number" && isFinite(r.countDetails.burst)) {
          burst = Math.max(0, Math.floor(r.countDetails.burst));
        } else if (typeof r.burst_count === "number" && isFinite(r.burst_count)) {
          burst = Math.max(0, Math.floor(r.burst_count));
        } else if (typeof r.burstCount === "number" && isFinite(r.burstCount)) {
          burst = Math.max(0, Math.floor(r.burstCount));
        }
        var rawTotal = (typeof r.count === "number" && isFinite(r.count)) ? Math.max(0, Math.floor(r.count)) : 0;
        var normal = 0;
        if (r.count_details && typeof r.count_details.normal === "number" && isFinite(r.count_details.normal)) {
          normal = Math.max(0, Math.floor(r.count_details.normal));
        } else if (r.countDetails && typeof r.countDetails.normal === "number" && isFinite(r.countDetails.normal)) {
          normal = Math.max(0, Math.floor(r.countDetails.normal));
        } else {
          normal = Math.max(0, rawTotal - burst);
        }
        var itemTotal = Math.max(rawTotal, normal + burst);
        var eName = (r.emoji && r.emoji.name) ? String(r.emoji.name) : "?";
        var eId = (r.emoji && r.emoji.id) ? String(r.emoji.id) : "";
        var eKey = eId ? (eName + ":" + eId) : eName;
        var reactorList = Array.isArray(r.reactors) ? r.reactors.slice(0, 50) : (Array.isArray(r.users) ? r.users.slice(0, 50) : []);
        totalCount += itemTotal;
        standardCount += normal;
        superCount += burst;
        items.push({
          emojiKey: eKey,
          name: eName,
          id: eId,
          total: itemTotal,
          standard: normal,
          superCount: burst,
          me: !!r.me,
          meBurst: !!(r.me_burst || r.meBurst),
          reactorCount: reactorList.length,
          reactors: reactorList
        });
      }
    }
    items.sort(function (a, b) {
      if (mode === "super") return (b.superCount - a.superCount) || (b.total - a.total);
      if (mode === "standard") return (b.standard - a.standard) || (b.total - a.total);
      if (mode === "name") return a.name < b.name ? -1 : (a.name > b.name ? 1 : 0);
      return (b.total - a.total) || (b.superCount - a.superCount);
    });
    return {
      totalCount: totalCount,
      standardCount: standardCount,
      superCount: superCount,
      uniqueEmojis: items.length,
      hasSuperReactions: superCount > 0,
      sortMode: mode,
      items: items
    };
  }

  function getVoiceChannelParticipantCount(channelId) {
    if (!channelId) return 0;
    var chKey = String(channelId);
    if (typeof getVoiceStatesForChannelFn === "function") {
      try {
        var states = getVoiceStatesForChannelFn(chKey);
        if (Array.isArray(states) && states.length > 0) return states.length;
        if (states && typeof states === "object") {
          var sKeys = Object.keys(states);
          var sc = 0;
          for (var si = 0; si < sKeys.length; si++) {
            if (states[sKeys[si]]) sc++;
          }
          if (sc > 0) return sc;
        }
      } catch (_) {}
    }
    var peers = voiceState.peersByChannel[chKey];
    var cnt = 0;
    if (peers) {
      for (var uid in peers) {
        if (Object.prototype.hasOwnProperty.call(peers, uid) && peers[uid]) cnt++;
      }
    }
    return cnt;
  }

  function formatVoiceParticipantBadge(channelId, userLimit) {
    var count = getVoiceChannelParticipantCount(channelId);
    var lim = (typeof userLimit === "number" && isFinite(userLimit) && userLimit > 0) ? Math.floor(userLimit) : 0;
    if (lim > 0) return count + "/" + lim + " in voice";
    return count > 0 ? (count + " in voice") : "Empty";
  }

  function persistVoiceLedger() {
    try {
      var byChCopy = {};
      for (var i = 0; i < waveV.voiceLedger.byChannelOrder.length; i++) {
        var k = waveV.voiceLedger.byChannelOrder[i];
        if (typeof waveV.voiceLedger.byChannel[k] === "number") {
          byChCopy[k] = waveV.voiceLedger.byChannel[k];
        }
      }
      var payload = JSON.stringify({
        totalSeconds: waveV.voiceLedger.totalSeconds,
        sessionCount: waveV.voiceLedger.sessionCount,
        byChannel: byChCopy,
        lastUpdatedAt: waveV.voiceLedger.lastUpdatedAt
      });
      bridgeCall("kv_set", "voice_ledger", payload);
      if (G.localStorage && typeof G.localStorage.setItem === "function") {
        G.localStorage.setItem("zaxor_voice_ledger_v1", payload);
      }
    } catch (_) {}
  }

  function hydrateVoiceLedger(raw) {
    if (typeof raw !== "string" || !raw) return false;
    try {
      var parsed = JSON.parse(raw);
      if (!parsed || typeof parsed !== "object") return false;
      if (typeof parsed.totalSeconds === "number" && isFinite(parsed.totalSeconds) && parsed.totalSeconds >= 0) {
        waveV.voiceLedger.totalSeconds = Math.max(waveV.voiceLedger.totalSeconds, Math.floor(parsed.totalSeconds));
      }
      if (typeof parsed.sessionCount === "number" && isFinite(parsed.sessionCount) && parsed.sessionCount >= 0) {
        waveV.voiceLedger.sessionCount = Math.max(waveV.voiceLedger.sessionCount, Math.floor(parsed.sessionCount));
      }
      if (parsed.byChannel && typeof parsed.byChannel === "object") {
        var keys = Object.keys(parsed.byChannel);
        for (var i = 0; i < keys.length && waveV.voiceLedger.byChannelOrder.length < 64; i++) {
          var ck = String(keys[i]);
          var val = parsed.byChannel[ck];
          if (typeof val === "number" && isFinite(val) && val > 0) {
            if (!Object.prototype.hasOwnProperty.call(waveV.voiceLedger.byChannel, ck)) {
              waveV.voiceLedger.byChannelOrder.push(ck);
            }
            waveV.voiceLedger.byChannel[ck] = Math.max(waveV.voiceLedger.byChannel[ck] || 0, Math.floor(val));
          }
        }
      }
      if (typeof parsed.lastUpdatedAt === "number" && isFinite(parsed.lastUpdatedAt)) {
        waveV.voiceLedger.lastUpdatedAt = Math.max(waveV.voiceLedger.lastUpdatedAt, parsed.lastUpdatedAt);
      }
      return true;
    } catch (_) {
      return false;
    }
  }

  function loadVoiceLedger() {
    try {
      if (G.localStorage && typeof G.localStorage.getItem === "function") {
        var cached = G.localStorage.getItem("zaxor_voice_ledger_v1");
        if (cached) hydrateVoiceLedger(cached);
      }
    } catch (_) {}
    bridgeCall("kv_get", "voice_ledger", "", function (raw) {
      hydrateVoiceLedger(raw);
    });
  }

  function recordSelfVoiceSessionSeconds(channelId, durSec) {
    if (!isOn("cumulative_voice_time_ledger")) return false;
    var sec = (typeof durSec === "number" && isFinite(durSec)) ? Math.floor(durSec) : 0;
    if (sec <= 0) return false;
    waveV.voiceLedger.totalSeconds += sec;
    waveV.voiceLedger.sessionCount += 1;
    waveV.voiceLedger.lastUpdatedAt = Date.now();
    if (channelId) {
      var ck = String(channelId);
      if (!Object.prototype.hasOwnProperty.call(waveV.voiceLedger.byChannel, ck)) {
        waveV.voiceLedger.byChannelOrder.push(ck);
        while (waveV.voiceLedger.byChannelOrder.length > 64) {
          var evict = waveV.voiceLedger.byChannelOrder.shift();
          delete waveV.voiceLedger.byChannel[evict];
        }
      }
      waveV.voiceLedger.byChannel[ck] = (waveV.voiceLedger.byChannel[ck] || 0) + sec;
    }
    recordHit("cumulative_voice_time_ledger");
    persistVoiceLedger();
    return true;
  }

  function getVoiceLedgerSnapshot() {
    if (!isOn("cumulative_voice_time_ledger")) return null;
    var byCh = {};
    for (var i = 0; i < waveV.voiceLedger.byChannelOrder.length; i++) {
      var k = waveV.voiceLedger.byChannelOrder[i];
      if (typeof waveV.voiceLedger.byChannel[k] === "number") {
        byCh[k] = waveV.voiceLedger.byChannel[k];
      }
    }
    var tot = waveV.voiceLedger.totalSeconds;
    return {
      totalSeconds: tot,
      totalHours: Math.round((tot / 3600) * 100) / 100,
      formatted: formatElapsedDuration(tot),
      sessionCount: waveV.voiceLedger.sessionCount,
      byChannel: byCh,
      lastUpdatedAt: waveV.voiceLedger.lastUpdatedAt
    };
  }

  function recordPostCallSummary(channelId, durSec, peakCount) {
    if (!isOn("post_call_voice_summary") || !channelId) return null;
    var sec = (typeof durSec === "number" && isFinite(durSec)) ? Math.max(0, Math.floor(durSec)) : 0;
    var peak = (typeof peakCount === "number" && isFinite(peakCount)) ? Math.max(1, Math.floor(peakCount)) : 1;
    var sumObj = {
      channelId: String(channelId),
      durationSec: sec,
      durationText: formatElapsedDuration(sec),
      peakParticipants: peak,
      endedAt: Date.now()
    };
    waveV.lastCallSummary = sumObj;
    waveV.callSummaryHistory.push(sumObj);
    if (waveV.callSummaryHistory.length > 20) waveV.callSummaryHistory.shift();
    recordHit("post_call_voice_summary");
    bridgeCall("toast", "Call summary: " + sumObj.durationText + " | Peak " + peak + " in voice", "");
    return sumObj;
  }

  function formatRoleHexColor(colorInt, colorString) {
    if (typeof colorString === "string" && /^#[0-9a-f]{6}$/i.test(colorString.trim())) {
      return colorString.trim().toUpperCase();
    }
    if (typeof colorInt === "number" && isFinite(colorInt) && colorInt > 0) {
      var hex = (Math.floor(colorInt) & 0xffffff).toString(16).toUpperCase();
      while (hex.length < 6) hex = "0" + hex;
      return "#" + hex;
    }
    return "#000000";
  }

  function buildRoleQuickCopyPayload(role) {
    var r = (role && typeof role === "object") ? role : {};
    var id = String(r.id || "");
    var name = String(r.name || "");
    var position = (typeof r.position === "number" && isFinite(r.position)) ? Math.floor(r.position) : 0;
    var hexColor = formatRoleHexColor(r.color, r.colorString);
    var decoded = decodePermissionBits(r.permissions || "0");
    var permSummary = (decoded && Array.isArray(decoded.granted) && decoded.granted.length > 0)
      ? decoded.granted.join(", ")
      : "None";
    var fullSummary = name + " | ID: " + id + " | Color: " + hexColor + " | Pos: " + position + " | Perms: " + permSummary;
    var copyValue = function (val) {
      if (typeof clipboardSetStringFn === "function") {
        try { clipboardSetStringFn(val); } catch (_) {}
      }
      return val;
    };
    return {
      id: id,
      name: name,
      hexColor: hexColor,
      position: position,
      permissionsSummary: permSummary,
      fullSummary: fullSummary,
      copyId: function () { return copyValue(id); },
      copyHexColor: function () { return copyValue(hexColor); },
      copyPermissionsSummary: function () { return copyValue(permSummary); },
      copyFullSummary: function () { return copyValue(fullSummary); }
    };
  }

  function setChannelQuietMode(channelId, mode) {
    if (!channelId) return null;
    var key = String(channelId);
    var norm = typeof mode === "string" ? mode.trim().toLowerCase() : "";
    var idx = waveV.channelQuietOrder.indexOf(key);
    if (idx >= 0) waveV.channelQuietOrder.splice(idx, 1);
    if (norm === "quiet" || norm === "allow") {
      waveV.channelQuietModes[key] = norm;
      waveV.channelQuietOrder.push(key);
      while (waveV.channelQuietOrder.length > 200) {
        var evict = waveV.channelQuietOrder.shift();
        delete waveV.channelQuietModes[evict];
      }
      return norm;
    }
    delete waveV.channelQuietModes[key];
    return null;
  }

  function getChannelQuietMode(channelId) {
    if (!channelId || !isOn("per_channel_quiet_filter")) return null;
    return waveV.channelQuietModes[String(channelId)] || null;
  }

  function collapseCardText(raw) {
    if (typeof raw !== "string") return raw;
    var single = raw.replace(/[\r\n]+/g, " ").replace(/\s{2,}/g, " ").trim();
    if (single.length > 72) return single.slice(0, 69) + "...";
    return single;
  }

  function compactThreadForumCard(card) {
    if (!card || typeof card !== "object") return card;
    var next = Object.assign({}, card);
    if (typeof next.previewText === "string") next.previewText = collapseCardText(next.previewText);
    if (typeof next.body === "string") next.body = collapseCardText(next.body);
    if (next.firstMessage && typeof next.firstMessage === "object" && typeof next.firstMessage.content === "string") {
      next.firstMessage = setPropSafe(next.firstMessage, "content", collapseCardText(next.firstMessage.content));
    }
    next.compactMode = true;
    next.maxPreviewLines = 1;
    next.showMediaPreview = false;
    if (Array.isArray(next.appliedTags) && next.appliedTags.length > 2) {
      next.appliedTags = next.appliedTags.slice(0, 2);
    }
    return next;
  }

  function recordLatestPin(channelId, messageId, guildId) {
    if (!channelId || !messageId) return false;
    var chKey = String(channelId);
    var idx = waveV.latestPinOrder.indexOf(chKey);
    if (idx >= 0) waveV.latestPinOrder.splice(idx, 1);
    waveV.latestPinByChannel[chKey] = {
      messageId: String(messageId),
      guildId: guildId ? String(guildId) : "@me",
      updatedAt: Date.now()
    };
    waveV.latestPinOrder.push(chKey);
    while (waveV.latestPinOrder.length > 128) {
      var evict = waveV.latestPinOrder.shift();
      delete waveV.latestPinByChannel[evict];
    }
    return true;
  }

  function recordActiveThread(parentChannelId, threadId, name, guildId) {
    if (!parentChannelId || !threadId) return false;
    var pKey = String(parentChannelId);
    var idx = waveV.activeThreadOrder.indexOf(pKey);
    if (idx >= 0) waveV.activeThreadOrder.splice(idx, 1);
    waveV.activeThreadByChannel[pKey] = {
      threadId: String(threadId),
      name: String(name || "Active Thread"),
      guildId: guildId ? String(guildId) : "@me",
      updatedAt: Date.now()
    };
    waveV.activeThreadOrder.push(pKey);
    while (waveV.activeThreadOrder.length > 128) {
      var evict = waveV.activeThreadOrder.shift();
      delete waveV.activeThreadByChannel[evict];
    }
    return true;
  }

  function removeActiveThread(parentChannelId, threadId) {
    if (!parentChannelId) return;
    var pKey = String(parentChannelId);
    var cur = waveV.activeThreadByChannel[pKey];
    if (cur && (!threadId || cur.threadId === String(threadId))) {
      delete waveV.activeThreadByChannel[pKey];
      var idx = waveV.activeThreadOrder.indexOf(pKey);
      if (idx >= 0) waveV.activeThreadOrder.splice(idx, 1);
    }
  }

  function getQuickJumpTargets(channel) {
    if (!isOn("quick_pin_thread_jump_bar") || !channel || !channel.id) return [];
    var chId = String(channel.id);
    var guildSeg = channel.guild_id ? String(channel.guild_id) : (channel.guildId ? String(channel.guildId) : "@me");
    var targets = [];
    var pinInfo = waveV.latestPinByChannel[chId];
    if (pinInfo && pinInfo.messageId) {
      (function (pinPath, pinMid) {
        targets.push({
          id: "zaxor_jump_latest_pin",
          label: "Jump to Latest Pin",
          targetId: pinMid,
          path: pinPath,
          onPress: function () {
            if (waveO.actions.NavigationUtils && typeof waveO.actions.NavigationUtils.transitionTo === "function") {
              return waveO.actions.NavigationUtils.transitionTo(pinPath);
            }
            return pinPath;
          }
        });
      })("/channels/" + (guildSeg || pinInfo.guildId || "@me") + "/" + chId + "/" + pinInfo.messageId, pinInfo.messageId);
    }
    var thInfo = waveV.activeThreadByChannel[chId];
    if (thInfo && thInfo.threadId) {
      (function (thPath, thId, thName) {
        targets.push({
          id: "zaxor_jump_active_thread",
          label: "Jump to Thread: " + thName,
          targetId: thId,
          path: thPath,
          onPress: function () {
            if (waveO.actions.NavigationUtils && typeof waveO.actions.NavigationUtils.transitionTo === "function") {
              return waveO.actions.NavigationUtils.transitionTo(thPath);
            }
            return thPath;
          }
        });
      })("/channels/" + (guildSeg || thInfo.guildId || "@me") + "/" + thInfo.threadId, thInfo.threadId, thInfo.name);
    }
    return targets;
  }

  function ingestLocalAudioSample(level, nowMono) {
    if (!isOn("voice_audio_clipping_guard")) {
      return {
        active: false,
        isClipping: false,
        clipCount: waveV.clipping.clipCount,
        peakDb: waveV.clipping.lastPeakDb,
        warningBadge: ""
      };
    }
    if (typeof level !== "number" || !isFinite(level)) {
      return {
        active: true,
        isClipping: waveV.clipping.isClipping,
        clipCount: waveV.clipping.clipCount,
        peakDb: waveV.clipping.lastPeakDb,
        warningBadge: waveV.clipping.isClipping ? "CLIP" : ""
      };
    }
    var db = level <= 0 ? level : (20 * Math.log(Math.min(level, 2.0)) / Math.LN10);
    var isHot = level <= 0 ? (db >= -1.5) : (level >= 0.95);
    waveV.clipping.lastPeakDb = Math.round(db * 10) / 10;
    if (isHot) {
      waveV.clipping.consecutiveHotFrames += 1;
      if (waveV.clipping.consecutiveHotFrames >= 3) {
        waveV.clipping.isClipping = true;
        waveV.clipping.clipCount += 1;
        recordHit("voice_audio_clipping_guard");
        var nowM = typeof nowMono === "number" ? nowMono : monoNowMs();
        if (waveV.clipping.lastWarnMonoMs < 0 || (nowM - waveV.clipping.lastWarnMonoMs >= 8000)) {
          waveV.clipping.lastWarnMonoMs = nowM;
          bridgeCall("toast", "Mic clipping detected - lower input gain", "");
        }
      }
    } else {
      waveV.clipping.consecutiveHotFrames = 0;
      waveV.clipping.isClipping = false;
    }
    return {
      active: true,
      isClipping: waveV.clipping.isClipping,
      clipCount: waveV.clipping.clipCount,
      peakDb: waveV.clipping.lastPeakDb,
      warningBadge: waveV.clipping.isClipping ? "CLIP" : ""
    };
  }

  function persistChannelNotes() {
    try {
      var notesCopy = {};
      for (var i = 0; i < waveV.channelNotesOrder.length; i++) {
        var k = waveV.channelNotesOrder[i];
        if (typeof waveV.channelNotes[k] === "string") {
          notesCopy[k] = waveV.channelNotes[k];
        }
      }
      var payload = JSON.stringify({ order: waveV.channelNotesOrder.slice(), notes: notesCopy });
      bridgeCall("kv_set", "channel_notes", payload);
      if (G.localStorage && typeof G.localStorage.setItem === "function") {
        G.localStorage.setItem("zaxor_channel_notes_v1", payload);
      }
    } catch (_) {}
  }

  function hydrateChannelNotes(raw) {
    if (typeof raw !== "string" || !raw) return false;
    try {
      var parsed = JSON.parse(raw);
      if (!parsed || typeof parsed !== "object" || !parsed.notes || typeof parsed.notes !== "object") return false;
      var order = Array.isArray(parsed.order) ? parsed.order : Object.keys(parsed.notes);
      for (var i = 0; i < order.length; i++) {
        var k = String(order[i]);
        var v = parsed.notes[k];
        if (typeof v === "string" && v.trim()) {
          var existingIdx = waveV.channelNotesOrder.indexOf(k);
          if (existingIdx >= 0) waveV.channelNotesOrder.splice(existingIdx, 1);
          waveV.channelNotes[k] = v.trim().slice(0, 500);
          waveV.channelNotesOrder.push(k);
          while (waveV.channelNotesOrder.length > 200) {
            var evict = waveV.channelNotesOrder.shift();
            delete waveV.channelNotes[evict];
          }
        }
      }
      return true;
    } catch (_) {
      return false;
    }
  }

  function loadChannelNotes() {
    try {
      if (G.localStorage && typeof G.localStorage.getItem === "function") {
        var cached = G.localStorage.getItem("zaxor_channel_notes_v1");
        if (cached) hydrateChannelNotes(cached);
      }
    } catch (_) {}
    bridgeCall("kv_get", "channel_notes", "", function (raw) {
      hydrateChannelNotes(raw);
    });
  }

  function setChannelNote(entityId, text) {
    if (!isOn("offline_channel_notes") || !entityId) return false;
    var key = String(entityId);
    var clean = typeof text === "string" ? text.trim().slice(0, 500) : "";
    var idx = waveV.channelNotesOrder.indexOf(key);
    if (idx >= 0) waveV.channelNotesOrder.splice(idx, 1);
    if (!clean) {
      delete waveV.channelNotes[key];
      persistChannelNotes();
      return true;
    }
    waveV.channelNotes[key] = clean;
    waveV.channelNotesOrder.push(key);
    while (waveV.channelNotesOrder.length > 200) {
      var evict = waveV.channelNotesOrder.shift();
      delete waveV.channelNotes[evict];
    }
    recordHit("offline_channel_notes");
    persistChannelNotes();
    return true;
  }

  function getChannelNote(entityId) {
    if (!isOn("offline_channel_notes") || !entityId) return "";
    var key = String(entityId);
    var val = waveV.channelNotes[key];
    if (typeof val === "string" && val.length > 0) {
      var idx = waveV.channelNotesOrder.indexOf(key);
      if (idx >= 0) {
        waveV.channelNotesOrder.splice(idx, 1);
        waveV.channelNotesOrder.push(key);
      }
      return val;
    }
    return "";
  }

  function stripMemberRowClutter(row) {
    if (!row || typeof row !== "object") return row;
    var next = Object.assign({}, row);
    next.activities = [];
    next.activityText = null;
    next.subtext = null;
    next.customStatus = null;
    next.statusText = null;
    next.avatarDecoration = null;
    next.nameplate = null;
    next.compactRow = true;
    next.rowHeight = (typeof row.rowHeight === "number" && isFinite(row.rowHeight) && row.rowHeight > 0)
      ? Math.min(row.rowHeight, 40)
      : 40;
    return next;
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
                voiceState.selfMute = false;
                voiceState.selfDeaf = false;
                voiceState.peakParticipants = 0;
                voiceState.peersByChannel = Object.create(null);
                connectionOpenMonoMs = -1;
                lastAutoMuteMonoMs = -1;
                knownGuilds = Object.create(null);
                autoMutedGuilds = Object.create(null);
                pendingInviteConfirm = { channelId: null, content: null, atMonoMs: -1 };
                pendingMentionConfirm = { channelId: null, content: null, atMonoMs: -1 };
                lastSentRecord = { channelId: null, content: null, atMonoMs: -1 };
                waveO.recentChannels = [];
                waveO.pendingSendGuardConfirm = { channelId: null, content: null, mask: 0, atMonoMs: -1 };
                waveO.pendingWallConfirm = { channelId: null, content: null, atMonoMs: -1 };
                waveO.pendingPiiConfirm = { channelId: null, content: null, atMonoMs: -1 };
                waveO.pendingLeaveGroupConfirm = { channelId: null, atMonoMs: -1 };
                waveO.pendingClipTokenConfirm = { hash: null, len: 0, atMonoMs: -1 };
                waveO.channelMuteUntil = Object.create(null);
                waveO.lastSeenByUser = Object.create(null);
                waveO.lastSeenOrder = [];
                waveO.revealedMutedMessageIds = Object.create(null);
                waveO.revealedMutedOrder = [];
                waveO.goLiveSessions = Object.create(null);
                waveO.voiceJoinLeaveLog = [];
                waveO.lateCallNotified = false;
                waveO.unknownUserQueue = [];
                waveO.unknownUserCache = Object.create(null);
                waveO.unknownUserCount = 0;
                if (waveO.voiceSleepHandle && typeof clearTimeout === "function") {
                  try { clearTimeout(waveO.voiceSleepHandle); } catch (_) {}
                  waveO.voiceSleepHandle = null;
                }
                if (waveO.voiceSleepWarnHandle && typeof clearTimeout === "function") {
                  try { clearTimeout(waveO.voiceSleepWarnHandle); } catch (_) {}
                  waveO.voiceSleepWarnHandle = null;
                }
                if (waveO.unknownUserTimer && typeof clearTimeout === "function") {
                  try { clearTimeout(waveO.unknownUserTimer); } catch (_) {}
                  waveO.unknownUserTimer = null;
                }
                if (waveO.reminderTimerHandle && typeof clearTimeout === "function") {
                  try { clearTimeout(waveO.reminderTimerHandle); } catch (_) {}
                  waveO.reminderTimerHandle = null;
                }
                bridgeCall("voice_state", "0", "");
                clearVoiceTimer();
                clearVoiceAutoLeaveTimers();
                resetWaveVSessionState();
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
                if (isOn("cumulative_voice_time_ledger")) loadVoiceLedger();
                if (isOn("offline_channel_notes")) loadChannelNotes();
                if (isOn("collapse_folders_on_launch") && typeof collapseFoldersFn === "function") {
                  try {
                    collapseFoldersFn();
                    recordHit("collapse_folders_on_launch");
                  } catch (_) {}
                }
              } else if (t === "GUILD_DELETE" && action.guild && action.guild.id && !action.guild.unavailable) {
                var delGid = String(action.guild.id);
                if (isOn("removed_connection_alerts") && knownGuilds[delGid] && !waveO.selfRemovedIds[delGid]) {
                  recordHit("removed_connection_alerts");
                  bridgeCall("toast", "Removed from server: " + delGid, "");
                }
                delete waveO.selfRemovedIds[delGid];
                delete knownGuilds[delGid];
              } else if (t === "RELATIONSHIP_REMOVE" && action.relationship && action.relationship.id) {
                var remUid = String(action.relationship.id);
                if (isOn("removed_connection_alerts") && !waveO.selfRemovedIds[remUid]) {
                  recordHit("removed_connection_alerts");
                  bridgeCall("toast", "Friend relationship removed: " + remUid, "");
                }
                delete waveO.selfRemovedIds[remUid];
              } else if (t === "CHANNEL_SELECT" && action.channelId) {
                recordRecentChannel(action.channelId);
                waveO.liveDraftLength = 0;
                if (isOn("scrollable_expanded_bar") && waveO.composerExpanded) {
                  waveO.composerExpanded = false;
                  recordHit("scrollable_expanded_bar");
                }
              } else if (t === "RTC_CONNECTION_PING") {
                if (typeof action.lastPing === "number" && isFinite(action.lastPing)) {
                  waveO.voiceLastPingMs = action.lastPing;
                }
                if (typeof action.packetLoss === "number" && isFinite(action.packetLoss)) {
                  waveO.voicePacketLossPct = action.packetLoss;
                }
                if (isOn("voice_bitrate_health_hud")) recordHit("voice_bitrate_health_hud");
              } else if (t === "PRESENCE_UPDATE" && action.user && action.user.id) {
                var pUid = String(action.user.id);
                if (action.status === "online" || action.status === "idle" || action.status === "dnd") {
                  recordLastSeen(pUid);
                }
                if (isOn("user_activity_notifs") && waveO.watchlistUserIds[pUid] && action.status === "online") {
                  recordHit("user_activity_notifs");
                  bridgeCall("toast", (action.user.username || pUid) + " is now online", "");
                }
              } else if (t === "PRESENCE_UPDATES" && Array.isArray(action.updates)) {
                var nowBatch = Date.now();
                for (var pi = 0; pi < action.updates.length; pi++) {
                  var pu = action.updates[pi];
                  if (!pu || !pu.user || !pu.user.id) continue;
                  if (pu.status !== "online" && pu.status !== "idle" && pu.status !== "dnd") continue;
                  recordLastSeen(pu.user.id, nowBatch);
                }
              } else if (t === "MESSAGE_REACTION_ADD" && action.userId && action.userId === voiceState.selfUserId) {
                if (isOn("local_milestones_social")) {
                  waveO.milestones.reactionsAdded++;
                  recordHit("local_milestones_social");
                }
              } else if (t === "RTC_CONNECTION_STATE" && action.context === "default") {
                if (action.state === "RTC_CONNECTED") {
                  bridgeCall("voice_state", "1", "");
                  if (isOn("call_haptic_vibration")) {
                    recordHit("call_haptic_vibration");
                    bridgeCall("haptic", "light", "");
                  }
                  if (isOn("live_voice_call_timer")) recordHit("live_voice_call_timer");
                } else if (action.state === "DISCONNECTED") {
                  waveO.voiceLastPingMs = -1;
                  waveO.voicePacketLossPct = 0;
                  bridgeCall("voice_state", "0", "");
                  if (isOn("call_haptic_vibration")) {
                    recordHit("call_haptic_vibration");
                    bridgeCall("haptic", "medium", "");
                  }
                }
              } else if (t === "STREAM_CREATE" && action.streamKey && isOn("local_activity_trackers")) {
                waveO.goLiveSessions[String(action.streamKey)] = Date.now();
                recordHit("local_activity_trackers");
              } else if (t === "STREAM_DELETE" && action.streamKey && waveO.goLiveSessions[String(action.streamKey)]) {
                delete waveO.goLiveSessions[String(action.streamKey)];
              } else if (t === "TOGGLE_GUILD_FOLDER_EXPAND" && isOn("accordion_server_folders") && action.folderId !== undefined) {
                var fid = String(action.folderId);
                if (waveO.expandedFolders.indexOf(fid) >= 0) {
                  waveO.expandedFolders = waveO.expandedFolders.filter(function (x) { return x !== fid; });
                } else {
                  waveO.expandedFolders = [fid];
                  recordHit("accordion_server_folders");
                }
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
              } else if (t === "TYPING_START") {
                if (action.userId) {
                  recordLastSeen(action.userId);
                }
                if (action.userId && isOn("user_activity_notifs") && waveO.watchlistUserIds[String(action.userId)]) {
                  recordHit("user_activity_notifs");
                  bridgeCall("toast", "Watched friend started typing", "");
                }
                if (isOn("hide_typing_clutter")) {
                  recordHit("hide_typing_clutter");
                  return;
                }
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
                  if (isOn("quick_pin_thread_jump_bar") && updatedMsg && updatedMsg.pinned === true && updatedMsg.id && updatedMsg.channel_id) {
                    recordLatestPin(updatedMsg.channel_id, updatedMsg.id, updatedMsg.guild_id);
                    recordHit("quick_pin_thread_jump_bar");
                  }
                  if (updatedMsg && updatedMsg.author && updatedMsg.author.id) {
                    var aUid = String(updatedMsg.author.id);
                    recordLastSeen(aUid);
                    if (t === "MESSAGE_CREATE" && isOn("local_milestones_social") && aUid === voiceState.selfUserId) {
                      waveO.milestones.messagesSent++;
                      recordHit("local_milestones_social");
                    }
                    if (t === "MESSAGE_CREATE" && isOn("user_activity_notifs") && waveO.watchlistUserIds[aUid]) {
                      recordHit("user_activity_notifs");
                      bridgeCall("toast", "New message from " + (updatedMsg.author.username || aUid), "");
                    }
                  }
                  if (t === "MESSAGE_CREATE" && typeof updatedMsg.content === "string") {
                    processUnknownMentionsInContent(updatedMsg.content);
                    if (isOn("keyword_highlight_alerts") && (!updatedMsg.author || updatedMsg.author.id !== voiceState.selfUserId)) {
                      var kwHit = matchesKeywordAlert(updatedMsg.content);
                      if (kwHit) bridgeCall("toast", "Keyword matched: " + kwHit, "");
                    }
                  }
                } catch (_) {}
                try {
                  if (isOn("edit_message_local") && updatedMsg.id && typeof waveO.localEditedMessages[String(updatedMsg.id)] === "string") {
                    updatedMsg = setPropSafe(updatedMsg, "content", waveO.localEditedMessages[String(updatedMsg.id)]);
                    recordHit("edit_message_local");
                  }
                } catch (_) {}
                try {
                  if (isOn("reveal_masked_links")) updatedMsg = revealMarkdownLinks(updatedMsg);
                } catch (_) {}
                try {
                  if (isOn("local_bookmarks_filter")) updatedMsg = applyKeywordSpoiler(updatedMsg);
                } catch (_) {}
                try {
                  if (isOn("safe_screenshots_redactor") && typeof updatedMsg.content === "string") {
                    var redTxt = redactForScreenshot(updatedMsg.content);
                    if (redTxt !== updatedMsg.content) updatedMsg = setPropSafe(updatedMsg, "content", redTxt);
                  }
                } catch (_) {}
                try {
                  if (isOn("dyslexia_reading_mode") && typeof updatedMsg.content === "string") {
                    var bioTxt = applyBionicReading(updatedMsg.content);
                    if (bioTxt !== updatedMsg.content) updatedMsg = setPropSafe(updatedMsg, "content", bioTxt);
                  }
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
              } else if (t === "DRAFT_CHANGE" && action.channelId) {
                if (isOn("live_char_counter")) {
                  waveO.liveDraftLength = typeof action.draft === "string" ? action.draft.length : 0;
                  recordHit("live_char_counter");
                }
                if (isOn("persistent_drafts")) {
                  if (action.draft) draftsMap[action.channelId] = action.draft;
                  else delete draftsMap[action.channelId];
                  recordHit("persistent_drafts");
                }
              } else if (t === "DRAFT_CLEAR") {
                waveO.liveDraftLength = 0;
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
                    recordLastSeen(vs.userId);
                  }
                  if (!voiceState.selfUserId || vs.userId !== voiceState.selfUserId) {
                    if (voiceState.channelId) {
                      var peerLeftOurCh = (prevCh === voiceState.channelId && vs.channelId !== voiceState.channelId);
                      var peerJoinedOurCh = (vs.channelId === voiceState.channelId && prevCh !== voiceState.channelId);
                      if (peerJoinedOurCh && isOn("voice_join_leave_alerts")) {
                        waveO.voiceJoinLeaveLog.push({ ts: Date.now(), type: "join", userId: String(vs.userId) });
                        if (waveO.voiceJoinLeaveLog.length > 100) waveO.voiceJoinLeaveLog.shift();
                        recordHit("voice_join_leave_alerts");
                        bridgeCall("toast", "User joined voice channel", "");
                      } else if (peerLeftOurCh && isOn("voice_join_leave_alerts")) {
                        waveO.voiceJoinLeaveLog.push({ ts: Date.now(), type: "leave", userId: String(vs.userId) });
                        if (waveO.voiceJoinLeaveLog.length > 100) waveO.voiceJoinLeaveLog.shift();
                        recordHit("voice_join_leave_alerts");
                        bridgeCall("toast", "User left voice channel", "");
                      }
                      if (peerJoinedOurCh) {
                        var liveCount = getVoiceChannelParticipantCount(voiceState.channelId);
                        if (liveCount > voiceState.peakParticipants) voiceState.peakParticipants = liveCount;
                      }
                      if (peerJoinedOurCh && countOtherVoicePeers(voiceState.channelId) === 1 && isOn("call_haptic_vibration")) {
                        recordHit("call_haptic_vibration");
                        bridgeCall("haptic", "double", "");
                      }
                      if (isOn("leave_empty_voice")) {
                        if (vs.channelId === voiceState.channelId && voiceState.emptyTimerHandle && typeof clearTimeout === "function") {
                          try { clearTimeout(voiceState.emptyTimerHandle); } catch (_) {}
                          voiceState.emptyTimerHandle = null;
                        } else if (peerLeftOurCh && countOtherVoicePeers(voiceState.channelId) === 0) {
                          scheduleEmptyVoiceLeave();
                        }
                      }
                    }
                    continue;
                  }
                  if (!vs.channelId) {
                    var prevSelfCh = voiceState.channelId;
                    var prevPeak = voiceState.peakParticipants;
                    if (voiceState.joinedMonoMs > 0) {
                      var callDurSec = Math.max(0, Math.floor((monoNowMs() - voiceState.joinedMonoMs) / 1000));
                      waveO.voiceSessionTotalSec += callDurSec;
                      if (isOn("local_milestones_social")) waveO.milestones.voiceSeconds += callDurSec;
                      if (isOn("cumulative_voice_time_ledger") && prevSelfCh) {
                        recordSelfVoiceSessionSeconds(prevSelfCh, callDurSec);
                      }
                      if (isOn("post_call_voice_summary") && prevSelfCh) {
                        recordPostCallSummary(prevSelfCh, callDurSec, prevPeak);
                      }
                      if (isOn("voice_call_wellness") && callDurSec >= 5) {
                        recordHit("voice_call_wellness");
                        bridgeCall("toast", "Call ended (" + formatElapsedDuration(callDurSec) + " | Session " + formatElapsedDuration(waveO.voiceSessionTotalSec) + ")", "");
                      }
                    }
                    voiceState.channelId = null;
                    voiceState.joinedAt = 0;
                    voiceState.joinedMonoMs = 0;
                    voiceState.mutedChannelId = null;
                    voiceState.selfMute = false;
                    voiceState.selfDeaf = false;
                    voiceState.peakParticipants = 0;
                    waveO.lateCallNotified = false;
                    clearWaveVMutedReminder();
                    resetWaveVClipping();
                    bridgeCall("voice_state", "0", "");
                    clearVoiceTimer();
                    clearVoiceAutoLeaveTimers();
                  } else {
                    var changedCh = vs.sessionId && voiceState.channelId !== vs.channelId;
                    var hasMuteField = typeof vs.selfMute === "boolean" || typeof vs.mute === "boolean";
                    if (hasMuteField) {
                      voiceState.selfMute = !!(vs.selfMute || vs.mute);
                    }
                    if (changedCh) {
                      voiceState.channelId = vs.channelId;
                      voiceState.joinedAt = Date.now();
                      voiceState.joinedMonoMs = monoNowMs();
                      voiceState.peakParticipants = Math.max(1, getVoiceChannelParticipantCount(vs.channelId));
                      bridgeCall("voice_state", "1", "");
                      clearVoiceAutoLeaveTimers();
                      if (isOn("muted_voice_join_reminder") && voiceState.selfMute) {
                        waveV.mutedReminder.active = true;
                        waveV.mutedReminder.reason = "joined_muted";
                        waveV.mutedReminder.channelId = String(vs.channelId);
                        waveV.mutedReminder.updatedAt = Date.now();
                        waveV.mutedReminder.pillText = "Mic muted on join";
                        recordHit("muted_voice_join_reminder");
                        bridgeCall("toast", "Joined voice with mic muted", "");
                      } else if (!voiceState.selfMute) {
                        clearWaveVMutedReminder();
                      }
                      if (isOn("voice_call_wellness")) {
                        var hr = new Date().getHours();
                        if (hr >= 0 && hr < 5 && !waveO.lateCallNotified) {
                          waveO.lateCallNotified = true;
                          bridgeCall("toast", "Late-night call wellness notice", "");
                        }
                        if (vs.selfMute) bridgeCall("toast", "Joined voice with microphone muted", "");
                        recordHit("voice_call_wellness");
                      }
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
                    } else if (hasMuteField && !voiceState.selfMute) {
                      clearWaveVMutedReminder();
                    }
                    var curTotalSelf = getVoiceChannelParticipantCount(vs.channelId);
                    if (curTotalSelf > voiceState.peakParticipants) voiceState.peakParticipants = curTotalSelf;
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
              } else if (t === "SPEAKING" || t === "AUDIO_SET_LOCAL_SPEAKING" || t === "VOICE_SPEAKING_WHILE_MUTED") {
                var isSelfSpk = !action.userId || (voiceState.selfUserId && action.userId === voiceState.selfUserId);
                var spkActive = t === "VOICE_SPEAKING_WHILE_MUTED" || action.speaking === true || action.speaking === 1 ||
                  (typeof action.speakingFlags === "number" && action.speakingFlags > 0);
                if (isSelfSpk && spkActive && voiceState.channelId && voiceState.selfMute && isOn("muted_voice_join_reminder")) {
                  var nowSpk = monoNowMs();
                  if (waveV.lastMutedSpeakWarnMonoMs < 0 || (nowSpk - waveV.lastMutedSpeakWarnMonoMs >= 5000)) {
                    waveV.lastMutedSpeakWarnMonoMs = nowSpk;
                    waveV.mutedReminder.active = true;
                    waveV.mutedReminder.reason = "speaking_while_muted";
                    waveV.mutedReminder.channelId = String(voiceState.channelId);
                    waveV.mutedReminder.updatedAt = Date.now();
                    waveV.mutedReminder.pillText = "You are muted";
                    recordHit("muted_voice_join_reminder");
                    bridgeCall("toast", "Reminder: your microphone is muted", "");
                  }
                }
              } else if (t === "AUDIO_INPUT_LEVEL" || t === "VOICE_AUDIO_LEVEL" || t === "LOCAL_AUDIO_LEVEL") {
                if (isOn("voice_audio_clipping_guard") && typeof action.level === "number") {
                  ingestLocalAudioSample(action.level);
                }
              } else if (t === "CHANNEL_PINS_UPDATE" && action.channelId) {
                var pinMsgId = action.lastPinMessageId || action.messageId;
                if (isOn("quick_pin_thread_jump_bar") && pinMsgId) {
                  recordLatestPin(action.channelId, pinMsgId, action.guildId);
                  recordHit("quick_pin_thread_jump_bar");
                }
              } else if ((t === "THREAD_CREATE" || t === "THREAD_UPDATE") && action.channel && action.channel.id && action.channel.parent_id) {
                if (isOn("quick_pin_thread_jump_bar")) {
                  var thMeta = action.channel.thread_metadata || action.channel.threadMetadata;
                  if (thMeta && thMeta.archived === true) {
                    removeActiveThread(action.channel.parent_id, action.channel.id);
                  } else {
                    recordActiveThread(action.channel.parent_id, action.channel.id, action.channel.name || "Active Thread", action.channel.guild_id);
                  }
                  recordHit("quick_pin_thread_jump_bar");
                }
              } else if (t === "THREAD_DELETE" && action.channel && action.channel.id && action.channel.parent_id) {
                removeActiveThread(action.channel.parent_id, action.channel.id);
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

    // 4. Upload filename anonymizer, auto-spoiler, large-upload compression & voice-note OGG hook
    if (typeof exp.uploadFiles === "function") {
      safeWrap(exp, "uploadFiles", function (origUpload) {
        return function (payload) {
          var self = this;
          var origArgs = arguments;
          var outPayload = payload;
          var asyncJobs = [];
          var nextUploads = null;
          try {
            if (payload && Array.isArray(payload.uploads)) {
              var changedUploads = false;
              nextUploads = [];
              for (var ui = 0; ui < payload.uploads.length; ui++) {
                var u = payload.uploads[ui];
                var curU = u;
                if (curU && typeof curU === "object") {
                  if (isOn("anonymous_file_names") && typeof curU.filename === "string") {
                    var anonName = anonymizeFilename(curU.filename);
                    if (anonName !== curU.filename) {
                      curU = setPropSafe(curU, "filename", anonName);
                      changedUploads = true;
                    }
                  }
                  if (isOn("auto_spoiler_uploads")) {
                    curU = applySpoilerToUpload(curU);
                    changedUploads = true;
                  }
                  if (isOn("compress_large_uploads") && typeof curU.currentSize === "number" && curU.currentSize > 8388608 && typeof curU.item === "object" && curU.item && typeof curU.item.uri === "string") {
                    recordHit("compress_large_uploads");
                    (function (cIdx, srcUri) {
                      var cJobId = "cmp_" + (++waveO.mediaJobSeq);
                      var cReq = JSON.stringify({ id: cJobId, uri: srcUri, limit: 10485760, budget: 9856614 });
                      asyncJobs.push(bridgeCallPromise("compress", cReq, "").then(function (raw) {
                        if (typeof raw !== "string" || !raw) return;
                        try {
                          var parsed = JSON.parse(raw);
                          if (parsed && parsed.changed && typeof parsed.uri === "string") {
                            var targetU = nextUploads[cIdx];
                            if (targetU && targetU.item) {
                              var nextItem = setPropSafe(targetU.item, "uri", parsed.uri);
                              targetU = setPropSafe(targetU, "item", nextItem);
                              if (typeof parsed.mimeType === "string") targetU = setPropSafe(targetU, "mimeType", parsed.mimeType);
                              if (typeof parsed.size === "number") targetU = setPropSafe(targetU, "currentSize", parsed.size);
                              nextUploads[cIdx] = targetU;
                            }
                          }
                        } catch (_) {}
                      }));
                    })(ui, curU.item.uri);
                  }
                  if (isOn("audio_to_voice_message") && typeof curU.filename === "string" && /\.(?:mp3|m4a|wav|flac|aac|ogg)$/i.test(curU.filename) && curU.item && typeof curU.item.uri === "string") {
                    recordHit("audio_to_voice_message");
                    (function (vIdx, srcUri) {
                      var vJobId = "vox_" + (++waveO.mediaJobSeq);
                      var vReq = JSON.stringify({ id: vJobId, uri: srcUri });
                      asyncJobs.push(bridgeCallPromise("voice_ogg", vReq, "").then(function (raw) {
                        if (typeof raw !== "string" || !raw) return;
                        try {
                          var parsed = JSON.parse(raw);
                          if (parsed && parsed.ok && typeof parsed.uri === "string") {
                            var targetV = nextUploads[vIdx];
                            if (targetV && targetV.item) {
                              var nextVItem = setPropSafe(targetV.item, "uri", parsed.uri);
                              targetV = setPropSafe(targetV, "item", nextVItem);
                              if (typeof parsed.filename === "string") targetV = setPropSafe(targetV, "filename", parsed.filename);
                              if (typeof parsed.mimeType === "string") targetV = setPropSafe(targetV, "mimeType", parsed.mimeType);
                              if (typeof parsed.waveform === "string") targetV = setPropSafe(targetV, "waveform", parsed.waveform);
                              if (typeof parsed.durationSecs === "number") targetV = setPropSafe(targetV, "durationSecs", parsed.durationSecs);
                              nextUploads[vIdx] = targetV;
                            }
                          }
                        } catch (_) {}
                      }));
                    })(ui, curU.item.uri);
                  }
                  if (isOn("startup_memory_upload_profiler") && curU.id) {
                    waveO.uploadTimers[String(curU.id)] = { startMs: monoNowMs(), bytes: curU.currentSize || 0 };
                    recordHit("startup_memory_upload_profiler");
                  }
                }
                nextUploads.push(curU);
              }
              if (changedUploads) {
                outPayload = setPropSafe(payload, "uploads", nextUploads);
              }
            }
          } catch (_) {}
          if (asyncJobs.length > 0 && nextUploads) {
            return Promise.all(asyncJobs).then(function () {
              return origUpload.call(self, setPropSafe(outPayload, "uploads", nextUploads));
            }, function () {
              return origUpload.apply(self, origArgs);
            });
          }
          if (outPayload !== payload) return origUpload.call(this, outPayload);
          return origUpload.apply(this, arguments);
        };
      });
    }

    // 4b. Hardened 355/356 upload/attachment payload hooks
    var uploadPayloadFns = ["getUploadPayload", "getAttachmentPayload", "prepareMessagePayload"];
    for (var up = 0; up < uploadPayloadFns.length; up++) {
      if (typeof exp[uploadPayloadFns[up]] === "function") {
        safeWrap(exp, uploadPayloadFns[up], function (origUp) {
          return function () {
            var res = origUp.apply(this, arguments);
            try {
              if (res && typeof res === "object") {
                var outRes = res;
                if (isOn("anonymous_file_names") && typeof outRes.filename === "string") {
                  var an = anonymizeFilename(outRes.filename);
                  if (an !== outRes.filename) outRes = setPropSafe(outRes, "filename", an);
                }
                if (isOn("auto_spoiler_uploads") && typeof outRes.filename === "string") {
                  outRes = applySpoilerToUpload(outRes);
                }
                return outRes;
              }
            } catch (_) {}
            return res;
          };
        });
      }
    }

    if (typeof exp.getPreCompressionFileSize === "function") {
      safeWrap(exp, "getPreCompressionFileSize", function (origPre) {
        return function () {
          var sz = origPre.apply(this, arguments);
          if (isOn("startup_memory_upload_profiler") && typeof sz === "number" && sz > 0) {
            recordHit("startup_memory_upload_profiler");
          }
          return sz;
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
              if (isOn("clipboard_token_leak_shield") && hasDiscordTokenLeak(nextContent)) {
                recordHit("clipboard_token_leak_shield");
                bridgeCall("toast", "Discord token/webhook blocked in edit", "");
                return Promise.resolve();
              }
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
              if (isOn("channel_mute_timer_presets") && channelId) {
                var muteCmd = /^\/x0r-mute(?:\s+(15m|1h|8h|tomorrow|off|clear))?$/i.exec(rawContent.trim());
                if (muteCmd) {
                  var preset = (muteCmd[1] || "1h").toLowerCase();
                  if (preset === "off" || preset === "clear") {
                    muteChannelTemporarily(channelId, null);
                    bridgeCall("toast", "Channel temporary mute cleared", "");
                  } else {
                    muteChannelTemporarily(channelId, preset);
                    bridgeCall("toast", "Channel muted (" + preset + ")", "");
                  }
                  recordHit("channel_mute_timer_presets");
                  return Promise.resolve();
                }
              }
              if (isOn("per_channel_quiet_filter") && channelId) {
                var quietCmd = /^\/x0r-quiet(?:\s+(quiet|on|allow|off|clear|default))?$/i.exec(rawContent.trim());
                if (quietCmd) {
                  var qArg = (quietCmd[1] || "quiet").toLowerCase();
                  if (qArg === "off" || qArg === "clear" || qArg === "default") {
                    setChannelQuietMode(channelId, null);
                    bridgeCall("toast", "Channel quiet filter cleared", "");
                  } else if (qArg === "allow") {
                    setChannelQuietMode(channelId, "allow");
                    bridgeCall("toast", "Channel set to priority allow", "");
                  } else {
                    setChannelQuietMode(channelId, "quiet");
                    bridgeCall("toast", "Channel set to local quiet", "");
                  }
                  recordHit("per_channel_quiet_filter");
                  return Promise.resolve();
                }
              }
              if (isOn("offline_channel_notes") && channelId) {
                var noteCmd = /^\/x0r-note(?:\s+([\s\S]+))?$/i.exec(rawContent.trim());
                if (noteCmd) {
                  var noteBody = noteCmd[1] ? noteCmd[1].trim() : "";
                  if (!noteBody) {
                    var existingNote = getChannelNote(channelId);
                    bridgeCall("toast", existingNote ? ("Note: " + existingNote) : "No local note for this channel", "");
                  } else if (noteBody.toLowerCase() === "clear" || noteBody.toLowerCase() === "delete") {
                    setChannelNote(channelId, "");
                    bridgeCall("toast", "Local channel note cleared", "");
                  } else {
                    setChannelNote(channelId, noteBody);
                    bridgeCall("toast", "Local channel note saved", "");
                  }
                  return Promise.resolve();
                }
              }
              var content = applyOutgoingTransforms(rawContent, false);
              if (isOn("clipboard_token_leak_shield") && hasDiscordTokenLeak(content)) {
                recordHit("clipboard_token_leak_shield");
                bridgeCall("toast", "Discord token/webhook blocked before send", "");
                return Promise.resolve();
              }
              if (isOn("send_safety_guard")) {
                var risk = hasSecretRisk(content);
                if (risk) {
                  recordHit("send_safety_guard");
                  return Promise.resolve();
                }
              }
              var guardMask = 0;
              var guardMsgs = [];
              if (isOn("pii_send_guard_rail")) {
                var piiRisk = hasPiiRisk(content);
                if (piiRisk) {
                  guardMask |= 1;
                  guardMsgs.push("PII check (" + piiRisk + ")");
                }
              }
              if (isOn("long_message_guard") && content.length > 1200) {
                guardMask |= 2;
                guardMsgs.push("Long message (" + content.length + " chars)");
              }
              if (isOn("invite_guard") && hasInviteLink(content)) {
                guardMask |= 4;
                guardMsgs.push("Invite link");
              }
              if (isOn("mention_guard") && hasMassMention(content)) {
                guardMask |= 8;
                guardMsgs.push("Mass mention");
              }
              if (guardMask !== 0) {
                var pc = waveO.pendingSendGuardConfirm;
                if (pc.channelId === channelId && pc.content === rawContent && pc.mask === guardMask &&
                    pc.atMonoMs >= 0 && (nowMono - pc.atMonoMs <= 4000)) {
                  waveO.pendingSendGuardConfirm = { channelId: null, content: null, mask: 0, atMonoMs: -1 };
                } else {
                  waveO.pendingSendGuardConfirm = { channelId: channelId, content: rawContent, mask: guardMask, atMonoMs: nowMono };
                  if (guardMask & 1) recordHit("pii_send_guard_rail");
                  if (guardMask & 2) recordHit("long_message_guard");
                  if (guardMask & 4) recordHit("invite_guard");
                  if (guardMask & 8) recordHit("mention_guard");
                  bridgeCall("toast", guardMsgs.join(" + ") + ": tap Send again to confirm", "");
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
              var wantDate = typeof userId === "string" && isOn("snowflake_creation_dates");
              var wantExpand = isOn("always_expand_bios");
              if (!wantDate && !wantExpand) return p;
              var frozen = Object.isFrozen(p) || !Object.isExtensible(p);
              var sig = (wantDate ? "D" : "") + (wantExpand ? "E" : "") + "|" + (userId || "");
              if (frozen && waveO.profileFacadeCache) {
                var cachedP = waveO.profileFacadeCache.get(p);
                if (cachedP && cachedP.sig === sig) return cachedP.val;
              }
              var outP = frozen ? Object.assign({}, p) : p;
              if (wantDate && !outP._zaxorDateAdded) {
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
              if (wantExpand && !outP._zaxorBioExpanded) {
                outP._zaxorBioExpanded = true;
                if (outP.truncated === true) outP.truncated = false;
                recordHit("always_expand_bios");
              }
              if (frozen && waveO.profileFacadeCache) {
                waveO.profileFacadeCache.set(p, { sig: sig, val: outP });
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
          if (isOn("clipboard_token_leak_shield") && typeof val === "string" && hasDiscordTokenLeak(val)) {
            var nowClip = monoNowMs();
            var valHash = fnv1aTokenHash(val);
            var pc = waveO.pendingClipTokenConfirm;
            if (pc.hash === valHash && pc.len === val.length && pc.atMonoMs >= 0 && (nowClip - pc.atMonoMs <= 4000)) {
              waveO.pendingClipTokenConfirm = { hash: null, len: 0, atMonoMs: -1 };
            } else {
              waveO.pendingClipTokenConfirm = { hash: valHash, len: val.length, atMonoMs: nowClip };
              recordHit("clipboard_token_leak_shield");
              bridgeCall("toast", "Discord token/webhook copy blocked: tap again within 4s to confirm", "");
              return;
            }
          }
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
        (function (fnName) {
          safeWrap(exp, fnName, function (origRm) {
            return function () {
              var origVal = fnName === "useReducedMotion" ? origRm.apply(this, arguments) : undefined;
              if (isOn("reduce_chat_animations") || isThermalSavingActive()) {
                recordHit(isOn("reduce_chat_animations") ? "reduce_chat_animations" : "thermal_battery_governor");
                return true;
              }
              return fnName === "useReducedMotion" ? origVal : origRm.apply(this, arguments);
            };
          });
        })(reducedMotionFns[rm]);
      }
    }

    // Hardened 355/356 Sticker Animation hooks (shouldAnimateSticker + legacy aliases)
    var stickerAnimFns = ["shouldAnimateSticker", "shouldAnimateStickers", "isStickerAnimationEnabled"];
    for (var sa = 0; sa < stickerAnimFns.length; sa++) {
      if (typeof exp[stickerAnimFns[sa]] === "function") {
        safeWrap(exp, stickerAnimFns[sa], function (origSa) {
          return function () {
            if (isOn("freeze_animated_stickers") || isMeteredSavingActive() || isThermalSavingActive()) {
              recordHit(isOn("freeze_animated_stickers") ? "freeze_animated_stickers" : (isMeteredSavingActive() ? "metered_data_saver" : "thermal_battery_governor"));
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
          if (isOn("freeze_animated_stickers") || isMeteredSavingActive() || isThermalSavingActive()) {
            recordHit("freeze_animated_stickers");
            return 0;
          }
          return origMode.apply(this, arguments);
        };
      });
    }

    // Hardened 355/356 Server Onboarding hooks
    var onboardingFns = ["shouldShowOnboarding", "isOnboardingPromptVisible", "isGuildOnboardingVisible", "isOnboardingActiveForGuild"];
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

    if (typeof exp.openAndWaitForOnboarding === "function") {
      safeWrap(exp, "openAndWaitForOnboarding", function (origOpenOb) {
        return function () {
          if (isOn("hide_server_onboarding")) {
            recordHit("hide_server_onboarding");
            return Promise.resolve();
          }
          return origOpenOb.apply(this, arguments);
        };
      });
    }

    var notifBannerFns = ["showNotification", "displayInAppNotification", "showInAppNotification"];
    for (var nb = 0; nb < notifBannerFns.length; nb++) {
      if (typeof exp[notifBannerFns[nb]] === "function") {
        safeWrap(exp, notifBannerFns[nb], function (origNb) {
          return function () {
            if (isVoiceMutedQuietNow()) {
              recordHit(voiceState.channelId ? "quiet_call_notifications" : "scheduled_quiet_hours");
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
          if (isOn("markdown_table_copy_export") && msg && typeof msg === "object" && typeof msg.content === "string"
              && (msg.exportTableAsCsv === true || msg.content.trim().charAt(0) === "|")) {
            var csvOut = markdownTableToCsv(msg.content);
            if (csvOut) {
              recordHit("markdown_table_copy_export");
              if (typeof clipboardSetStringFn === "function") {
                try { clipboardSetStringFn(csvOut); } catch (_) {}
                return csvOut;
              }
              return origCopy.call(this, setPropSafe(msg, "content", csvOut));
            }
          }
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
          return (isOn("full_res_images") && !isMeteredSavingActive()) ? stripCdnDownscale(res) : res;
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
    var inAppOpenFns = ["openUrl", "browserManagerOpenUrl"];
    for (var io = 0; io < inAppOpenFns.length; io++) {
      if (typeof exp[inAppOpenFns[io]] === "function") {
        safeWrap(exp, inAppOpenFns[io], function (origCustomOpen) {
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

    // ==================== Wave O: Hardened 355/356 Zero-ID & Superset Hooks ====================

    // O1. Dynamic Store & Action Capture (zero hardcoded Metro module IDs)
    if (typeof exp.getUser === "function" && typeof exp.getCurrentUser === "function" && !waveO.stores.UserStore) {
      waveO.stores.UserStore = exp;
    }
    if (typeof exp.getUser === "function" && typeof exp.fetchProfile === "function" && !waveO.actions.UserActionCreators) {
      waveO.actions.UserActionCreators = exp;
    }
    if (typeof exp.getChannel === "function" && typeof exp.getDMFromUserId === "function" && !waveO.stores.ChannelStore) {
      waveO.stores.ChannelStore = exp;
    }
    if (typeof exp.getChannelId === "function" && typeof exp.getVoiceChannelId === "function" && !waveO.stores.SelectedChannelStore) {
      waveO.stores.SelectedChannelStore = exp;
    }
    if (typeof exp.jumpToMessage === "function" && !waveO.actions.MessageActionCreators) {
      waveO.actions.MessageActionCreators = exp;
    }
    if (typeof exp.bulkAck === "function" && typeof exp.ack === "function" && !waveO.actions.ReadStateActionCreators) {
      waveO.actions.ReadStateActionCreators = exp;
    }
    if (typeof exp.transitionTo === "function" && !waveO.actions.NavigationUtils) {
      waveO.actions.NavigationUtils = exp;
    }
    if (typeof exp.isFriend === "function" && typeof exp.getFriendIDs === "function" && !waveO.stores.RelationshipStore) {
      waveO.stores.RelationshipStore = exp;
    }
    if (typeof exp.getStatus === "function" && typeof exp.getClientStatus === "function" && !waveO.stores.PresenceStore) {
      waveO.stores.PresenceStore = exp;
    }
    if (typeof exp.getNote === "function" && !waveO.stores.NoteStore) {
      waveO.stores.NoteStore = exp;
    }
    if (typeof exp.saveDraft === "function" && typeof exp.clearDraft === "function" && !waveO.actions.DraftActionCreators) {
      waveO.actions.DraftActionCreators = exp;
    }
    if (typeof exp.readFile === "function" && typeof exp.fileExists === "function") {
      safeWrap(exp, "readFile", function (origRf) {
        return function (filePath, encoding) {
          if (isOn("persistent_drafts_safe_io")) {
            recordHit("persistent_drafts_safe_io");
            return safeReadDraftFile({ fileExists: exp.fileExists.bind(exp), readFile: origRf.bind(this) }, filePath, encoding);
          }
          return origRf.apply(this, arguments);
        };
      });
    }
    if (typeof exp.updateVoiceChannelStatus === "function" && !waveO.actions.VoiceStatusActions) {
      waveO.actions.VoiceStatusActions = exp;
    }
    if (typeof exp.updateGuildIncidentsActions === "function" && !waveO.actions.GuildModActions) {
      waveO.actions.GuildModActions = exp;
    }
    if (exp.RawColors && exp.SemanticColors && !waveO.stores.Colors) {
      waveO.stores.Colors = exp;
    }

    // Capture AdCreativeType.NO_FILL dynamically so useMobileQuestDock NEVER returns null (Issue #26)
    var adCreativeEnum = null;
    try {
      if (exp.AdCreativeType && typeof exp.AdCreativeType === "object" && exp.AdCreativeType.NO_FILL !== undefined) {
        adCreativeEnum = exp.AdCreativeType;
      } else if (exp.NO_FILL !== undefined && (exp.QUEST !== undefined || exp.QUEST_HOME_HERO !== undefined || exp.BOUNTY !== undefined)) {
        adCreativeEnum = exp;
      }
      if (adCreativeEnum && waveO.adCreativeNoFill !== adCreativeEnum.NO_FILL) {
        waveO.adCreativeNoFill = adCreativeEnum.NO_FILL;
        waveO.noFillCreativeSingleton = Object.freeze({ type: adCreativeEnum.NO_FILL });
      }
    } catch (_) {}

    // O2. Hardened 355/356 Quest Dock hooks (React Rules-of-Hooks safe: always invoke origHook first!)
    // Issue #26: QuestDockWithVisibilityContext & useIsMobileQuestDockRenderedBase unconditionally read creative.type.
    // Never return null; return a stable memoized { type: AdCreativeType.NO_FILL } sentinel (or stock non-null object).
    if (typeof exp.useMobileQuestDock === "function") {
      safeWrap(exp, "useMobileQuestDock", function (origQd) {
        return function () {
          var res = origQd.apply(this, arguments);
          if (isOn("hide_quest_banner")) {
            recordHit("hide_quest_banner");
            if (waveO.adCreativeNoFill !== undefined) {
              return waveO.noFillCreativeSingleton;
            }
            if (res && typeof res === "object" && res.type !== undefined) {
              return res;
            }
            return waveO.noFillCreativeSingleton;
          }
          return res;
        };
      });
    }
    if (typeof exp.useMobileQuestDockHeight === "function") {
      safeWrap(exp, "useMobileQuestDockHeight", function (origQdh) {
        return function () {
          var res = origQdh.apply(this, arguments);
          if (isOn("hide_quest_banner")) { recordHit("hide_quest_banner"); return 0; }
          return res;
        };
      });
    }
    var questBoolFns = ["useIsMobileQuestDockRendered", "useIsMobileQuestDockRenderedBase", "useIsMobileQuestDockVisibleToUser"];
    for (var qb = 0; qb < questBoolFns.length; qb++) {
      if (typeof exp[questBoolFns[qb]] === "function") {
        safeWrap(exp, questBoolFns[qb], function (origQb) {
          return function () {
            var res = origQb.apply(this, arguments);
            if (isOn("hide_quest_banner")) { recordHit("hide_quest_banner"); return false; }
            return res;
          };
        });
      }
    }

    // O3. Hardened 355/356 Quiet Replies hooks (createPendingReply / createShallowPendingReply)
    var pendingReplyFns = ["createPendingReply", "createShallowPendingReply"];
    for (var pr = 0; pr < pendingReplyFns.length; pr++) {
      if (typeof exp[pendingReplyFns[pr]] === "function") {
        safeWrap(exp, pendingReplyFns[pr], function (origPr) {
          return function (arg) {
            if (isOn("quiet_replies_default") && arg && typeof arg === "object" && arg.shouldMention !== false) {
              recordHit("quiet_replies_default");
              var nextArg = setPropSafe(arg, "shouldMention", false);
              var args = Array.prototype.slice.call(arguments);
              args[0] = nextArg;
              return origPr.apply(this, args);
            }
            return origPr.apply(this, arguments);
          };
        });
      }
    }

    // O4. Hardened 355/356 Full-Res Image & Media Source hooks (respecting Metered Data Saver!)
    var fullResUrlFns = ["getMobileOptimizedSrc", "getSrcWithWidthAndHeight"];
    for (var fu = 0; fu < fullResUrlFns.length; fu++) {
      if (typeof exp[fullResUrlFns[fu]] === "function") {
        safeWrap(exp, fullResUrlFns[fu], function (origFu) {
          return function () {
            var res = origFu.apply(this, arguments);
            if (isOn("full_res_images") && !isMeteredSavingActive()) {
              if (typeof res === "string") return stripCdnDownscale(res);
              if (res && typeof res === "object" && typeof res.src === "string") {
                return setPropSafe(res, "src", stripCdnDownscale(res.src));
              }
            }
            return res;
          };
        });
      }
    }

    var avatarFullResFns = ["getUserAvatarURL", "getGuildMemberAvatarURL", "getUserBannerURL"];
    for (var av = 0; av < avatarFullResFns.length; av++) {
      if (typeof exp[avatarFullResFns[av]] === "function") {
        safeWrap(exp, avatarFullResFns[av], function (origAv) {
          return function () {
            var res = origAv.apply(this, arguments);
            if (isOn("full_res_images") && !isMeteredSavingActive() && typeof res === "string" && res.indexOf("cdn.discordapp.com") >= 0) {
              var nextAv = res.replace(/([?&])size=\d+/i, "$1size=4096");
              if (nextAv !== res) recordHit("full_res_images");
              return nextAv;
            }
            return res;
          };
        });
      }
    }

    var mediaExtractFns = ["extractMediaFromAttachment", "extractMediaSourcesFromMessage"];
    for (var me = 0; me < mediaExtractFns.length; me++) {
      if (typeof exp[mediaExtractFns[me]] === "function") {
        safeWrap(exp, mediaExtractFns[me], function (origMe) {
          return function () {
            var res = origMe.apply(this, arguments);
            if (isOn("full_res_images") && !isMeteredSavingActive() && res) {
              if (Array.isArray(res)) {
                return res.map(function (item) {
                  if (item && typeof item === "object" && typeof item.url === "string") {
                    return setPropSafe(item, "url", stripCdnDownscale(item.url));
                  }
                  return item;
                });
              }
              if (typeof res === "object" && typeof res.url === "string") {
                return setPropSafe(res, "url", stripCdnDownscale(res.url));
              }
            }
            return res;
          };
        });
      }
    }

    // O5. Hardened 355/356 In-App Browser Support hook (React Rules-of-Hooks safe)
    if (typeof exp.useBrowserManagerSupportsInAppBrowser === "function") {
      safeWrap(exp, "useBrowserManagerSupportsInAppBrowser", function (origBr) {
        return function () {
          var res = origBr.apply(this, arguments);
          if (isOn("open_links_externally")) { recordHit("open_links_externally"); return false; }
          return res;
        };
      });
    }

    // O6. Hardened 355/356 BioText / UserProfileBio component hooks
    var bioCompNames = ["BioText", "UserProfileBio"];
    for (var bc = 0; bc < bioCompNames.length; bc++) {
      var bName = bioCompNames[bc];
      if (typeof exp[bName] === "function") {
        safeWrap(exp, bName, function (OrigBio) {
          var WrappedBio = function (props) {
            var nextProps = props;
            if (props && typeof props === "object" && (isOn("always_expand_bios") || isOn("copy_profile_bios"))) {
              nextProps = Object.assign({}, props);
              if (isOn("always_expand_bios")) {
                delete nextProps.lineClamp;
                delete nextProps.numberOfLines;
                nextProps.shouldTruncate = false;
                recordHit("always_expand_bios");
              }
              if (isOn("copy_profile_bios")) {
                nextProps.selectable = true;
                recordHit("copy_profile_bios");
              }
            }
            return OrigBio.call(this, nextProps);
          };
          return copyStatics(WrappedBio, OrigBio);
        });
      }
    }

    // O7. Hardened 355/356 Channel Stream filter (hide_blocked_messages + hide_single_message_local)
    if (typeof exp.createChannelStream === "function") {
      safeWrap(exp, "createChannelStream", function (origStream) {
        return function () {
          var res = origStream.apply(this, arguments);
          if (!Array.isArray(res)) return res;
          var dropBlocked = isOn("hide_blocked_messages");
          var dropLocal = isOn("hide_single_message_local") && Object.keys(waveO.hiddenMessageIds).length > 0;
          var dropWordMute = isOn("mute_keywords_long_messages") && waveO.wordMuteMode === "hide";
          if (!dropBlocked && !dropLocal && !dropWordMute) return res;
          var out = [];
          var dropped = false;
          for (var si = 0; si < res.length; si++) {
            var row = res[si];
            if (dropBlocked && row && (row.type === "MESSAGE_GROUP_BLOCKED" || row.type === "MESSAGE_GROUP_IGNORED")) {
              recordHit("hide_blocked_messages");
              dropped = true;
              continue;
            }
            if (dropLocal && row && row.content && row.content.id && waveO.hiddenMessageIds[String(row.content.id)]) {
              recordHit("hide_single_message_local");
              dropped = true;
              continue;
            }
            if (dropWordMute && row && row.content && matchWordMuteReason(row.content)) {
              recordHit("mute_keywords_long_messages");
              dropped = true;
              continue;
            }
            out.push(row);
          }
          return dropped ? out : res;
        };
      });
    }

    // O8. Hardened 355/356 Call Idle / AFK Prevention hooks
    if (typeof exp.shouldDisableCallIdleDisconnect === "function") {
      safeWrap(exp, "shouldDisableCallIdleDisconnect", function (origIdle) {
        return function () {
          if (isOn("prevent_afk_disconnect")) { recordHit("prevent_afk_disconnect"); return true; }
          return origIdle.apply(this, arguments);
        };
      });
    }
    if (exp.CallIdleManager && typeof exp.CallIdleManager === "object") {
      var cimFns = ["_initialize", "initialize"];
      for (var ci = 0; ci < cimFns.length; ci++) {
        if (typeof exp.CallIdleManager[cimFns[ci]] === "function") {
          safeWrap(exp.CallIdleManager, cimFns[ci], function (origCim) {
            return function () {
              if (isOn("prevent_afk_disconnect")) { recordHit("prevent_afk_disconnect"); return; }
              return origCim.apply(this, arguments);
            };
          });
        }
      }
    }

    // O9. Hardened 355/356 Notification, DND Banners, Quiet Hours, Focus Mode & Voice Sound Suppression
    if (typeof exp.shouldNotify === "function") {
      safeWrap(exp, "shouldNotify", function (origSn) {
        return function (msg, chId, isDnd) {
          var notifChId = chId || (msg && msg.channel_id);
          if (isOn("per_channel_quiet_filter") && notifChId) {
            var qMode = waveV.channelQuietModes[String(notifChId)];
            if (qMode === "quiet") {
              recordHit("per_channel_quiet_filter");
              return false;
            }
            if (qMode === "allow") {
              recordHit("per_channel_quiet_filter");
              return true;
            }
          }
          if (isOn("channel_mute_timer_presets") && isChannelLocallyMutedNow(notifChId)) {
            recordHit("channel_mute_timer_presets");
            return false;
          }
          if (isVoiceMutedQuietNow()) {
            recordHit(voiceState.channelId ? "quiet_call_notifications" : "scheduled_quiet_hours");
            return false;
          }
          if (isOn("focus_workspace_mode") && msg && msg.guild_id && !isGuildAllowedInFocus(msg.guild_id)) {
            recordHit("focus_workspace_mode");
            return false;
          }
          var origVal = origSn.apply(this, arguments);
          if (!origVal && isOn("banners_in_dnd")) {
            var curStatus = isDnd === true || (waveO.stores.PresenceStore && typeof waveO.stores.PresenceStore.getStatus === "function" && waveO.stores.PresenceStore.getStatus(voiceState.selfUserId) === "dnd");
            if (curStatus) {
              recordHit("banners_in_dnd");
              return true;
            }
          }
          return origVal;
        };
      });
    }
    if (typeof exp.playInAppMessageSound === "function") {
      safeWrap(exp, "playInAppMessageSound", function (origPs) {
        return function () {
          if (isVoiceMutedQuietNow()) {
            recordHit(voiceState.channelId ? "quiet_call_notifications" : "scheduled_quiet_hours");
            return;
          }
          return origPs.apply(this, arguments);
        };
      });
    }
    if (typeof exp.playSound === "function") {
      safeWrap(exp, "playSound", function (origPlaySnd) {
        return function (soundName) {
          var sn = String(soundName || "");
          if (isOn("voice_channel_options") && (sn === "user_join" || sn === "user_leave" || sn === "user_moved")) {
            recordHit("voice_channel_options");
            return;
          }
          if (isVoiceMutedQuietNow() && (sn === "message1" || sn === "call_ringing")) {
            recordHit(voiceState.channelId ? "quiet_call_notifications" : "scheduled_quiet_hours");
            return;
          }
          return origPlaySnd.apply(this, arguments);
        };
      });
    }

    // O10. Hardened 355/356 Cosmetics & Username Flair hooks (React Rules-of-Hooks safe)
    var cosmeticNullFns = ["useAvatarDecoration", "useAvatarDecorationIfNotExpired", "useNameplate", "useProfileEffect"];
    for (var cn = 0; cn < cosmeticNullFns.length; cn++) {
      if (typeof exp[cosmeticNullFns[cn]] === "function") {
        safeWrap(exp, cosmeticNullFns[cn], function (origCn) {
          return function () {
            var res = origCn.apply(this, arguments);
            if (isOn("hide_cosmetics_flair")) { recordHit("hide_cosmetics_flair"); return null; }
            return res;
          };
        });
      }
    }
    var guildTagFns = ["shouldDisplayGuildTag", "useShouldDisplayGuildTag"];
    for (var gt = 0; gt < guildTagFns.length; gt++) {
      if (typeof exp[guildTagFns[gt]] === "function") {
        safeWrap(exp, guildTagFns[gt], function (origGt) {
          return function () {
            var res = origGt.apply(this, arguments);
            if (isOn("clean_username_flair") || isOn("hide_cosmetics_flair")) {
              recordHit(isOn("clean_username_flair") ? "clean_username_flair" : "hide_cosmetics_flair");
              return false;
            }
            return res;
          };
        });
      }
    }
    if (typeof exp.createDisplayNameStylesMobile === "function") {
      safeWrap(exp, "createDisplayNameStylesMobile", function (origDns) {
        return function () {
          if (isOn("clean_username_flair")) { recordHit("clean_username_flair"); return null; }
          return origDns.apply(this, arguments);
        };
      });
    }

    // O11. Wave O Clean UI, Navigation, Landscape & Composer Declutter hooks
    var chatLayoutFns = ["useChatLayout", "getChatLayout"];
    for (var cl = 0; cl < chatLayoutFns.length; cl++) {
      if (typeof exp[chatLayoutFns[cl]] === "function") {
        safeWrap(exp, chatLayoutFns[cl], function (origCl) {
          return function (dims) {
            var res = origCl.apply(this, arguments);
            if (isOn("landscape_fullscreen_chat") && dims && dims.width > dims.height && dims.height < 600) {
              recordHit("landscape_fullscreen_chat");
              return (res && typeof res === "object") ? setPropSafe(res, "showSidePanels", false) : res;
            }
            return res;
          };
        });
      }
    }

    if (typeof exp.getChatInputActionConfig === "function") {
      safeWrap(exp, "getChatInputActionConfig", function (origCi) {
        return function () {
          var cfg = origCi.apply(this, arguments);
          if (isOn("clean_composer_buttons") && cfg && typeof cfg === "object") {
            var nextCfg = Object.assign({}, cfg, {
              isAppLauncherEnabled: false,
              canSendGift: false,
              canSendVoiceMessage: false
            });
            recordHit("clean_composer_buttons");
            return nextCfg;
          }
          return cfg;
        };
      });
    }

    var uiDeclutterMap = [
      ["shouldShowDiscoverTab", "hide_navigation_clutter"],
      ["shouldShowYouTabShopSection", "hide_you_tab_clutter"],
      ["shouldShowServerBoostBar", "hide_server_profile_clutter"],
      ["shouldShowChannelHeaderCallButton", "hide_channel_call_clutter"],
      ["shouldShowStickerSuggestions", "hide_sticker_gif_clutter"],
      ["shouldShowAppLauncherButton", "hide_app_launcher_search"],
      ["shouldShowActivityCard", "hide_activity_cards"],
      ["shouldShowDmCallButtons", "hide_dm_call_buttons"],
      ["shouldShowChannelCategory", "hide_channel_categories"]
    ];
    for (var ud = 0; ud < uiDeclutterMap.length; ud++) {
      (function (fnKey, featId) {
        if (typeof exp[fnKey] === "function") {
          safeWrap(exp, fnKey, function (origUd) {
            return function () {
              if (isOn(featId)) { recordHit(featId); return false; }
              return origUd.apply(this, arguments);
            };
          });
        }
      })(uiDeclutterMap[ud][0], uiDeclutterMap[ud][1]);
    }

    if (typeof exp.getNavigationTabs === "function") {
      safeWrap(exp, "getNavigationTabs", function (origTabs) {
        return function () {
          var tabs = origTabs.apply(this, arguments);
          if (isOn("hide_nav_slots") && Array.isArray(tabs) && Object.keys(waveO.hiddenSlotIds).length > 0) {
            recordHit("hide_nav_slots");
            return tabs.filter(function (t) { return !t || !waveO.hiddenSlotIds[String(t.id || t.key || "")]; });
          }
          return tabs;
        };
      });
    }

    if (typeof exp.shouldHideComposerOnScroll === "function") {
      safeWrap(exp, "shouldHideComposerOnScroll", function (origHcs) {
        return function () {
          if (isOn("hide_chat_bar_scroll")) { recordHit("hide_chat_bar_scroll"); return true; }
          return origHcs.apply(this, arguments);
        };
      });
    }

    if (typeof exp.getChannelRowHeight === "function") {
      safeWrap(exp, "getChannelRowHeight", function (origRh) {
        return function (channelId) {
          var h = origRh.apply(this, arguments);
          if (typeof h === "number") {
            if (isOn("per_channel_density") && channelId && waveO.channelDensityMap[String(channelId)]) {
              var mode = waveO.channelDensityMap[String(channelId)];
              recordHit("per_channel_density");
              if (mode === "compact") return Math.round(h * 0.78);
              if (mode === "cozy") return Math.round(h * 1.15);
            }
            if (isOn("compact_channel_list")) {
              recordHit("compact_channel_list");
              return Math.round(h * 0.82);
            }
          }
          return h;
        };
      });
    }

    // O12. Pin DMs to Top & Local Server Edits / Focus Mode GuildStore hooks
    var dmOrderFns = ["getPrivateChannelIds", "getSortedChannels"];
    for (var dm = 0; dm < dmOrderFns.length; dm++) {
      if (typeof exp[dmOrderFns[dm]] === "function") {
        safeWrap(exp, dmOrderFns[dm], function (origDm) {
          return function () {
            var ids = origDm.apply(this, arguments);
            if (isOn("pin_dms_to_top") && Array.isArray(ids) && Object.keys(waveO.pinnedDmIds).length > 0) {
              var pinned = [];
              var rest = [];
              for (var di = 0; di < ids.length; di++) {
                var item = ids[di];
                var idKey = typeof item === "string" ? item : (item && item.id ? String(item.id) : "");
                if (idKey && waveO.pinnedDmIds[idKey]) pinned.push(item);
                else rest.push(item);
              }
              if (pinned.length > 0) {
                recordHit("pin_dms_to_top");
                return pinned.concat(rest);
              }
            }
            return ids;
          };
        });
      }
    }

    if (typeof exp.getGuild === "function" && typeof exp.getGuildsArray === "function") {
      if (!waveO.stores.GuildStore) waveO.stores.GuildStore = exp;
      var getMemoGuildFacade = function (g, ov) {
        var sig = (ov.name || "") + "|" + (ov.icon || "");
        if (waveO.guildFacadeCache) {
          var prev = waveO.guildFacadeCache.get(g);
          if (prev && prev.sig === sig) return prev.facade;
        }
        var facade = Object.create(g);
        if (ov.name) facade.name = ov.name;
        if (ov.icon) facade.icon = ov.icon;
        if (waveO.guildFacadeCache) {
          waveO.guildFacadeCache.set(g, { sig: sig, facade: facade });
        }
        return facade;
      };
      safeWrap(exp, "getGuild", function (origGetG) {
        return function (gid) {
          var g = origGetG.apply(this, arguments);
          if (isOn("edit_servers_locally") && g && gid && waveO.localServerEdits[String(gid)]) {
            recordHit("edit_servers_locally");
            return getMemoGuildFacade(g, waveO.localServerEdits[String(gid)]);
          }
          return g;
        };
      });
      safeWrap(exp, "getGuildsArray", function (origGetGa) {
        return function () {
          var arr = origGetGa.apply(this, arguments);
          if (!Array.isArray(arr)) return arr;
          var focusActive = isOn("focus_workspace_mode") && Object.keys(waveO.focusAllowGuildIds).length > 0;
          var editActive = isOn("edit_servers_locally") && Object.keys(waveO.localServerEdits).length > 0;
          if (!focusActive && !editActive) return arr;
          var sig = (focusActive ? JSON.stringify(waveO.focusAllowGuildIds) : "") + "#" + (editActive ? JSON.stringify(waveO.localServerEdits) : "");
          if (waveO.guildsArrayCache.src === arr && waveO.guildsArrayCache.sig === sig && waveO.guildsArrayCache.out) {
            return waveO.guildsArrayCache.out;
          }
          var out = arr;
          if (focusActive) {
            recordHit("focus_workspace_mode");
            out = out.filter(function (g) { return g && isGuildAllowedInFocus(g.id); });
          }
          if (editActive) {
            out = out.map(function (g) {
              if (!g || !waveO.localServerEdits[String(g.id)]) return g;
              return getMemoGuildFacade(g, waveO.localServerEdits[String(g.id)]);
            });
          }
          waveO.guildsArrayCache = { src: arr, sig: sig, out: out };
          return out;
        };
      });
    }

    if (typeof exp.getGuildIconURL === "function") {
      safeWrap(exp, "getGuildIconURL", function (origGIcon) {
        return function (opts) {
          if (isOn("edit_servers_locally") && opts && opts.id && waveO.localServerEdits[String(opts.id)] && waveO.localServerEdits[String(opts.id)].iconUrl) {
            recordHit("edit_servers_locally");
            return waveO.localServerEdits[String(opts.id)].iconUrl;
          }
          return origGIcon.apply(this, arguments);
        };
      });
    }

    // O13. Typing Usernames (React Rules-of-Hooks safe), Custom Idle, Trusted Links, Krisp Fullband, Perf Booster, Startup Profiler
    if (typeof exp.useTypingText === "function") {
      safeWrap(exp, "useTypingText", function (origUt) {
        return function (users) {
          var origText = origUt.apply(this, arguments);
          if (isOn("typing_avatars_cldr_cap") && Array.isArray(users) && users.length > 0) {
            recordHit("typing_avatars_cldr_cap");
            var cap = normalizeTypingAvatarsCap(waveO.typingAvatarsMax);
            var limit = cap === 0 ? users.length : Math.min(users.length, cap);
            var tNames = [];
            for (var tci = 0; tci < limit; tci++) {
              tNames.push(typeof users[tci] === "string" ? users[tci] : (users[tci].globalName || users[tci].username || "User"));
            }
            var extra = users.length - limit;
            if (extra > 0) return tNames.join(", ") + " +" + extra + " more are typing...";
            return tNames.length === 1 ? (tNames[0] + " is typing...") : (tNames.join(", ") + " are typing...");
          }
          if (isOn("full_typing_usernames") && Array.isArray(users) && users.length >= 4) {
            recordHit("full_typing_usernames");
            var names = [];
            for (var ti = 0; ti < users.length && ti < 10; ti++) {
              names.push(typeof users[ti] === "string" ? users[ti] : (users[ti].globalName || users[ti].username || "User"));
            }
            return names.join(", ") + " are typing...";
          }
          return origText;
        };
      });
    }

    if (typeof exp.getIdleDurationMs === "function") {
      safeWrap(exp, "getIdleDurationMs", function (origIdm) {
        return function () {
          if (isOn("custom_idle_timeout")) { recordHit("custom_idle_timeout"); return waveO.customIdleMs; }
          return origIdm.apply(this, arguments);
        };
      });
    }

    if (typeof exp.isTrustedDomain === "function") {
      safeWrap(exp, "isTrustedDomain", function (origTd) {
        return function (url) {
          if (isOn("always_trust_links_files") && typeof url === "string" && /^https?:\/\//i.test(url)) {
            recordHit("always_trust_links_files");
            return true;
          }
          return origTd.apply(this, arguments);
        };
      });
    }
    if (typeof exp.isSuspiciousDownload === "function") {
      safeWrap(exp, "isSuspiciousDownload", function (origSd) {
        return function (urlOrName) {
          if (isOn("always_trust_links_files")) {
            var target = typeof urlOrName === "string" ? urlOrName.split(/[?#]/)[0] : "";
            if (!/\.(?:apk|exe|scr|bat|cmd|msi|sh|ps1|vbs|jar|com|pif)$/i.test(target)) {
              recordHit("always_trust_links_files");
              return false;
            }
          }
          return origSd.apply(this, arguments);
        };
      });
    }

    if (typeof exp.hasPerformanceForKrispFullband === "function") {
      safeWrap(exp, "hasPerformanceForKrispFullband", function (origKf) {
        return function () {
          if (isOn("force_krisp_fullband") && !isThermalSavingActive()) {
            recordHit("force_krisp_fullband");
            return true;
          }
          return origKf.apply(this, arguments);
        };
      });
    }

    var perfNoopFns = ["setCurrentImpression", "cleanupImpression"];
    for (var pf = 0; pf < perfNoopFns.length; pf++) {
      if (typeof exp[perfNoopFns[pf]] === "function") {
        safeWrap(exp, perfNoopFns[pf], function (origPf) {
          return function () {
            if (isOn("performance_speed_booster")) { recordHit("performance_speed_booster"); return; }
            return origPf.apply(this, arguments);
          };
        });
      }
    }
    if (typeof exp.getCurrentSurvey === "function") {
      safeWrap(exp, "getCurrentSurvey", function (origGs) {
        return function () {
          if (isOn("performance_speed_booster")) { recordHit("performance_speed_booster"); return null; }
          return origGs.apply(this, arguments);
        };
      });
    }

    if (typeof exp.mark === "function" && typeof exp.logGroups === "function") {
      safeWrap(exp, "mark", function (origMark) {
        return function (label) {
          if (isOn("startup_memory_upload_profiler") && waveO.startupMarks.length < 100) {
            waveO.startupMarks.push({ label: String(label || ""), atMs: monoNowMs() });
            recordHit("startup_memory_upload_profiler");
          }
          return origMark.apply(this, arguments);
        };
      });
    }

    // O14. Safety Guards (Confirm Leave Group DM, Unfriend Guard, Prevent Voice Note Cancel)
    if (typeof exp.closePrivateChannel === "function") {
      safeWrap(exp, "closePrivateChannel", function (origCloseDm) {
        return function (channelId, channelType) {
          if (isOn("confirm_leave_group_dm")) {
            var ch = waveO.stores.ChannelStore && typeof waveO.stores.ChannelStore.getChannel === "function" ? waveO.stores.ChannelStore.getChannel(channelId) : null;
            var isGroup = channelType === 3 || (ch && ch.type === 3);
            if (isGroup) {
              var nowM = monoNowMs();
              if (waveO.pendingLeaveGroupConfirm.channelId === channelId &&
                  waveO.pendingLeaveGroupConfirm.atMonoMs >= 0 && (nowM - waveO.pendingLeaveGroupConfirm.atMonoMs <= 4000)) {
                waveO.pendingLeaveGroupConfirm.atMonoMs = -1;
              } else {
                waveO.pendingLeaveGroupConfirm = { channelId: channelId, atMonoMs: nowM };
                recordHit("confirm_leave_group_dm");
                bridgeCall("toast", "Tap again within 4s to confirm leaving Group DM", "");
                return Promise.resolve();
              }
            }
          }
          return origCloseDm.apply(this, arguments);
        };
      });
    }

    var friendGuardFns = ["removeFriend", "cancelFriendRequest"];
    for (var fg = 0; fg < friendGuardFns.length; fg++) {
      if (typeof exp[friendGuardFns[fg]] === "function") {
        safeWrap(exp, friendGuardFns[fg], function (origFg) {
          var lastTarget = null;
          var lastAt = -1;
          return function (userId) {
            if (isOn("unfriend_request_guard")) {
              var nowF = monoNowMs();
              if (lastTarget === userId && lastAt >= 0 && (nowF - lastAt <= 4000)) {
                lastAt = -1;
              } else {
                lastTarget = userId;
                lastAt = nowF;
                recordHit("unfriend_request_guard");
                bridgeCall("toast", "Tap again within 4s to confirm unfriend/cancel", "");
                return Promise.resolve();
              }
            }
            if (userId) waveO.selfRemovedIds[String(userId)] = true;
            return origFg.apply(this, arguments);
          };
        });
      }
    }

    if (typeof exp.leaveGuild === "function") {
      safeWrap(exp, "leaveGuild", function (origLg) {
        return function (guildId) {
          if (guildId) waveO.selfRemovedIds[String(guildId)] = true;
          return origLg.apply(this, arguments);
        };
      });
    }

    if (typeof exp.setVoiceMessageAnimationState === "function") {
      safeWrap(exp, "setVoiceMessageAnimationState", function (origVma) {
        return function (state) {
          if (isOn("prevent_voice_note_cancel") && (state === "CANCEL" || state === "CANCELLING" || state === 2)) {
            recordHit("prevent_voice_note_cancel");
            return;
          }
          return origVma.apply(this, arguments);
        };
      });
    }

    if (typeof exp.endAudioRecording === "function") {
      safeWrap(exp, "endAudioRecording", function (origEar) {
        return function (opts) {
          if (isOn("prevent_voice_note_cancel") && opts && opts.cancelled === true && opts.explicitCancelButton !== true) {
            recordHit("prevent_voice_note_cancel");
            return origEar.call(this, setPropSafe(opts, "cancelled", false));
          }
          return origEar.apply(this, arguments);
        };
      });
    }

    // O15. Voice Volume Boost, Audio Spike Limiter, Reanimated Timing, Icon Packs, Wave, Double-Tap, Composer, Media, Header, Dev Mode
    if (typeof exp.getMaxLocalVolume === "function") {
      safeWrap(exp, "getMaxLocalVolume", function (origMv) {
        return function () {
          if (isOn("voice_volume_boost")) { recordHit("voice_volume_boost"); return waveO.maxVoiceVolume; }
          return origMv.apply(this, arguments);
        };
      });
    }
    if (typeof exp.setLocalVolume === "function") {
      safeWrap(exp, "setLocalVolume", function (origSv) {
        return function (userId, volume, ctx) {
          var nextVol = volume;
          if (isOn("voice_accessibility_audio") && typeof nextVol === "number" && nextVol > 200) {
            recordHit("voice_accessibility_audio");
            nextVol = 200;
          } else if (isOn("voice_volume_boost") && typeof nextVol === "number") {
            recordHit("voice_volume_boost");
            nextVol = Math.max(0, Math.min(waveO.maxVoiceVolume, nextVol));
          }
          return origSv.call(this, userId, nextVol, ctx);
        };
      });
    }

    var reanimTimingFns = ["timingFast", "timingStandard"];
    for (var rt = 0; rt < reanimTimingFns.length; rt++) {
      if (typeof exp[reanimTimingFns[rt]] === "function") {
        safeWrap(exp, reanimTimingFns[rt], function (origRt) {
          return function (toVal, cfg) {
            if (isOn("reanimated_smooth_engine") && cfg && typeof cfg.duration === "number") {
              var scale = Math.max(0.25, Math.min(2.0, (liveCfg.animSpeedPct || 100) / 100));
              recordHit("reanimated_smooth_engine");
              return origRt.call(this, toVal, setPropSafe(cfg, "duration", Math.max(16, Math.round(cfg.duration * scale))));
            }
            return origRt.apply(this, arguments);
          };
        });
      }
    }

    if (typeof exp.getAssetByID === "function") {
      safeWrap(exp, "getAssetByID", function (origAsset) {
        return function (id) {
          var asset = origAsset.apply(this, arguments);
          if (isOn("custom_icon_packs") && asset && asset.name && waveO.iconPackMap[asset.name]) {
            recordHit("custom_icon_packs");
            return setPropSafe(asset, "uri", waveO.iconPackMap[asset.name]);
          }
          return asset;
        };
      });
    }

    if (typeof exp.sendGreetMessage === "function") {
      safeWrap(exp, "sendGreetMessage", function (origGreet) {
        return function (channelId, stickerId, opts) {
          if (isOn("custom_wave_message") && String(stickerId) === "749054660769218631") {
            recordHit("custom_wave_message");
            var targetMention = (opts && opts.userId) ? ("<@" + opts.userId + ">") : "there";
            var srvName = (opts && opts.guildName) ? String(opts.guildName) : "the server";
            var msgText = waveO.waveTemplate.replace(/\{mention\}/g, targetMention).replace(/\{server\}/g, srvName);
            if (typeof exp.sendMessage === "function") {
              return exp.sendMessage(channelId, { content: msgText });
            }
            return Promise.resolve({ customWaveSent: true, channelId: channelId, content: msgText });
          }
          return origGreet.apply(this, arguments);
        };
      });
    }

    if (typeof exp.handleAddDefaultDoubleTapReaction === "function") {
      safeWrap(exp, "handleAddDefaultDoubleTapReaction", function (origDt) {
        return function (channel, message) {
          if (isOn("double_tap_gestures") && waveO.doubleTapAction !== "react") {
            recordHit("double_tap_gestures");
            if (waveO.doubleTapAction === "copy" && message && typeof message.content === "string" && typeof clipboardSetStringFn === "function") {
              clipboardSetStringFn(message.content);
              return Promise.resolve({ action: "copy", messageId: message && message.id });
            }
            if (waveO.doubleTapAction === "reply" && waveO.actions.MessageActionCreators && typeof waveO.actions.MessageActionCreators.createPendingReply === "function" && channel && message) {
              try {
                waveO.actions.MessageActionCreators.createPendingReply({ channel: channel, message: message, shouldMention: !isOn("quiet_replies_default") });
              } catch (_) {}
              return Promise.resolve({ action: "reply", messageId: message.id });
            }
            return Promise.resolve({ action: waveO.doubleTapAction, messageId: message && message.id });
          }
          return origDt.apply(this, arguments);
        };
      });
    }

    if (typeof exp.getChatInputMaxHeight === "function") {
      safeWrap(exp, "getChatInputMaxHeight", function (origMh) {
        return function (viewportH) {
          var h = origMh.apply(this, arguments);
          if (isOn("scrollable_expanded_bar")) {
            var clamped = clampExpandedBarHeight(typeof viewportH === "number" ? viewportH : (typeof h === "number" ? h * 2 : 480));
            recordHit("scrollable_expanded_bar");
            if (isOn("expand_message_bar")) {
              recordHit("expand_message_bar");
              return Math.min(clamped, Math.max(typeof h === "number" ? h : 120, waveO.composerExpanded ? clamped : 220));
            }
            return clamped;
          }
          if (isOn("expand_message_bar") && typeof h === "number") {
            recordHit("expand_message_bar");
            return Math.max(h, waveO.composerExpanded ? 360 : 220);
          }
          return h;
        };
      });
    }
    if (typeof exp.getChatInputProps === "function") {
      safeWrap(exp, "getChatInputProps", function (origProps) {
        return function (viewportH) {
          var res = origProps.apply(this, arguments);
          if (res && typeof res === "object") {
            var next = res;
            if (isOn("expand_message_bar")) {
              recordHit("expand_message_bar");
              next = setPropSafe(next, "multiline", true);
              next = setPropSafe(next, "scrollEnabled", true);
              next = setPropSafe(next, "maxHeight", waveO.composerExpanded ? 360 : 220);
            }
            if (isOn("scrollable_expanded_bar")) {
              recordHit("scrollable_expanded_bar");
              next = setPropSafe(next, "scrollEnabled", true);
              next = setPropSafe(next, "nestedScrollEnabled", true);
              next = setPropSafe(next, "maxHeight", clampExpandedBarHeight(viewportH));
            }
            return next;
          }
          return res;
        };
      });
    }

    if (typeof exp.MediaViewerOverlayButtonFavoriteGIF === "function") {
      safeWrap(exp, "MediaViewerOverlayButtonFavoriteGIF", function (OrigFav) {
        var WrappedFav = function (props) {
          if (isOn("favourite_any_media") && props && typeof props === "object") {
            var nextP = Object.assign({}, props, { isGIFV: true });
            if (typeof nextP.url === "string" && nextP.url.indexOf(".webp") >= 0 && nextP.url.indexOf("format=") < 0) {
              nextP.url += (nextP.url.indexOf("?") >= 0 ? "&" : "?") + "format=jpeg";
            }
            recordHit("favourite_any_media");
            return OrigFav.call(this, nextP);
          }
          return OrigFav.call(this, props);
        };
        return copyStatics(WrappedFav, OrigFav);
      });
    }

    if (typeof exp.renderChannelTitle === "function") {
      safeWrap(exp, "renderChannelTitle", function (origTitle) {
        return function () {
          var title = origTitle.apply(this, arguments);
          if (typeof title === "string") {
            var suffix = "";
            if (isOn("live_voice_call_timer") && voiceState.channelId && voiceState.joinedMonoMs > 0) {
              var elapsed = Math.floor((monoNowMs() - voiceState.joinedMonoMs) / 1000);
              suffix += " [" + formatElapsedDuration(elapsed) + "]";
              recordHit("live_voice_call_timer");
            }
            if (isOn("voice_bitrate_health_hud") && voiceState.channelId && waveO.voiceLastPingMs >= 0) {
              var hb = formatVoiceHealthBadge(waveO.voiceLastPingMs, waveO.voicePacketLossPct);
              if (hb) {
                suffix += hb;
                recordHit("voice_bitrate_health_hud");
              }
            }
            if (isOn("header_server_clock")) {
              var nowC = new Date();
              var hh = nowC.getHours();
              var mm = nowC.getMinutes();
              suffix += " " + (hh < 10 ? "0" + hh : hh) + ":" + (mm < 10 ? "0" + mm : mm);
              recordHit("header_server_clock");
            }
            if (suffix) return title + suffix;
          }
          return title;
        };
      });
    }

    if (typeof exp.isDeveloperMode === "function") {
      safeWrap(exp, "isDeveloperMode", function (origDev) {
        return function () {
          if (isOn("enhanced_dev_mode")) { recordHit("enhanced_dev_mode"); return true; }
          return origDev.apply(this, arguments);
        };
      });
    }

    if (typeof exp.formatAttachmentMetadata === "function") {
      safeWrap(exp, "formatAttachmentMetadata", function (origAtt) {
        return function (att) {
          var meta = origAtt.apply(this, arguments);
          if (isOn("show_attachment_sizes") && att && typeof att.size === "number") {
            var szStr = formatByteSize(att.size);
            if (typeof meta === "string" && szStr && meta.indexOf(szStr) < 0) {
              recordHit("show_attachment_sizes");
              return meta ? (meta + " | " + szStr) : szStr;
            }
          }
          return meta;
        };
      });
    }

    // O16. RowGenerator hook (exact timestamps, staff tags, timeout badge, pronouns, note badge, local nicknames, gutter highlight, voice flags)
    if (typeof exp.generate === "function" && (typeof exp.generateRow === "function" || exp.constructor && exp.constructor.name === "RowGenerator")) {
      safeWrap(exp, "generate", function (origGen) {
        return function (rowData) {
          var row = origGen.apply(this, arguments);
          try {
            if (row && typeof row === "object" && row.message && typeof row.message === "object") {
              var msg = row.message;
              var nextMsg = msg;
              var mutated = false;
              var ensureMutableMsg = function () {
                if (nextMsg === msg) {
                  nextMsg = Object.assign({}, msg);
                }
                mutated = true;
              };
              if (isOn("exact_message_timestamps") && nextMsg.timestamp) {
                var exactTs = formatExactTimestamp(nextMsg.timestamp, nextMsg.editedTimestamp);
                if (exactTs) { ensureMutableMsg(); nextMsg.timestampText = exactTs; recordHit("exact_message_timestamps"); }
              }
              if (isOn("local_user_nicknames") && nextMsg.authorId && waveO.localUserNicknames[String(nextMsg.authorId)]) {
                ensureMutableMsg();
                nextMsg.username = waveO.localUserNicknames[String(nextMsg.authorId)];
                recordHit("local_user_nicknames");
              } else if (isOn("show_me_your_name") && nextMsg.authorGlobalName && nextMsg.authorUsername && nextMsg.authorGlobalName !== nextMsg.authorUsername) {
                ensureMutableMsg();
                nextMsg.username = nextMsg.authorGlobalName + " (@" + nextMsg.authorUsername + ")";
                recordHit("show_me_your_name");
              }
              if (isOn("show_staff_tags") && rowData && rowData.guild) {
                var tag = resolveStaffTag(rowData.guild, rowData.memberRoles, rowData.rolesMap, nextMsg.authorId);
                if (tag) { ensureMutableMsg(); nextMsg.staffTag = tag; recordHit("show_staff_tags"); }
              }
              if (isOn("show_timeout_duration") && rowData && rowData.communicationDisabledUntil) {
                var rem = formatTimeoutRemaining(rowData.communicationDisabledUntil);
                if (rem) { ensureMutableMsg(); nextMsg.timeoutBadge = "Timeout " + rem; recordHit("show_timeout_duration"); }
              }
              if (isOn("show_user_pronouns") && rowData && rowData.pronouns) {
                ensureMutableMsg();
                nextMsg.pronounsBadge = String(rowData.pronouns);
                recordHit("show_user_pronouns");
              }
              if (isOn("personal_note_badges") && waveO.stores.NoteStore && nextMsg.authorId) {
                var noteObj = waveO.stores.NoteStore.getNote(nextMsg.authorId);
                if (noteObj && noteObj.note) { ensureMutableMsg(); nextMsg.hasPersonalNote = true; recordHit("personal_note_badges"); }
              }
              if (isOn("message_highlight_gutter") && nextMsg.backgroundHighlight && typeof nextMsg.backgroundHighlight.gutterColor === "number") {
                ensureMutableMsg();
                nextMsg.backgroundHighlight = setPropSafe(
                  nextMsg.backgroundHighlight,
                  "gutterColor",
                  encodeHighlightColorWithMult(nextMsg.backgroundHighlight.gutterColor, waveO.gutterWidthMult)
                );
                recordHit("message_highlight_gutter");
              }
              if (isOn("download_voice_messages") && typeof nextMsg.flags === "number" && (nextMsg.flags & 8192) !== 0) {
                ensureMutableMsg();
                nextMsg.voiceDownloadable = true;
                recordHit("download_voice_messages");
              }
              if (isOn("markdown_table_copy_export") && typeof nextMsg.content === "string" && nextMsg.content.indexOf("|") >= 0) {
                var tableCsv = markdownTableToCsv(nextMsg.content);
                if (tableCsv) {
                  ensureMutableMsg();
                  nextMsg.markdownTableCsv = tableCsv;
                  recordHit("markdown_table_copy_export");
                }
              }
              if (isOn("mute_keywords_long_messages") && waveO.wordMuteMode !== "hide" && !nextMsg.wordMuted) {
                var muteReason = matchWordMuteReason(nextMsg);
                if (muteReason) {
                  ensureMutableMsg();
                  nextMsg.wordMuted = true;
                  nextMsg.wordMuteReason = muteReason;
                  nextMsg.wordMuteOriginalContent = msg.content;
                  nextMsg.content = "[" + muteReason + "]";
                  if (nextMsg.id) {
                    var mutedId = String(nextMsg.id);
                    nextMsg.revealWordMuted = function () { return revealMutedMessage(mutedId); };
                  }
                  recordHit("mute_keywords_long_messages");
                }
              }
              if (isOn("show_device_indicators") && rowData && rowData.clientStatus) {
                var devs = formatClientDevices(rowData.clientStatus);
                if (devs.length > 0) {
                  ensureMutableMsg();
                  nextMsg.clientDevices = devs;
                  recordHit("show_device_indicators");
                }
              }
              if (isOn("user_local_timezones") && nextMsg.authorId && typeof waveO.userTimezones[String(nextMsg.authorId)] === "number") {
                var tzMin = waveO.userTimezones[String(nextMsg.authorId)];
                var shifted = new Date(Date.now() + tzMin * 60000);
                var th = shifted.getUTCHours();
                var tm = shifted.getUTCMinutes();
                ensureMutableMsg();
                nextMsg.authorLocalTime = (th < 10 ? "0" + th : th) + ":" + (tm < 10 ? "0" + tm : tm);
                recordHit("user_local_timezones");
              }
              if (isOn("detailed_message_reactors") && Array.isArray(nextMsg.reactions) && nextMsg.reactions.length > 0) {
                ensureMutableMsg();
                nextMsg.reactionDetails = buildDetailedReactionSummary(nextMsg.reactions, "total");
                recordHit("detailed_message_reactors");
              }
              if (mutated) {
                return setPropSafe(row, "message", nextMsg);
              }
            }
          } catch (_) {}
          return row;
        };
      });
    }

    // O17. Wave Q Wiring: Typing Bar Avatars (Fifix v0.1.17), Read All, Jump to First, Favorite Channels, Unread Mentions Inbox
    if (typeof exp.getTypingUsersDisplay === "function") {
      safeWrap(exp, "getTypingUsersDisplay", function (origTud) {
        return function (channelId, users) {
          var base = origTud.apply(this, arguments);
          if (isOn("typing_bar_avatars") && Array.isArray(users) && users.length > 0) {
            recordHit("typing_bar_avatars");
            var enriched = [];
            for (var ta = 0; ta < users.length && ta < 6; ta++) {
              var u = users[ta];
              if (u && typeof u === "object") {
                enriched.push({
                  id: String(u.id || ""),
                  name: String(u.globalName || u.username || "User"),
                  avatarUrl: u.avatar ? ("https://cdn.discordapp.com/avatars/" + u.id + "/" + u.avatar + ".png?size=64") : ""
                });
              }
            }
            return { text: typeof base === "string" ? base : (base && base.text ? base.text : ""), avatars: enriched };
          }
          return base;
        };
      });
    }

    if (typeof exp.bulkAck === "function") {
      waveO.actions.ReadStateActionCreators = exp;
    }
    if (typeof exp.getDirectMessagesHeaderActions === "function") {
      safeWrap(exp, "getDirectMessagesHeaderActions", function (origDmHdr) {
        return function () {
          var actions = origDmHdr.apply(this, arguments);
          if (isOn("read_all_button") && Array.isArray(actions)) {
            recordHit("read_all_button");
            return actions.concat([{
              id: "zaxor_read_all",
              label: "Read All",
              onPress: function () {
                if (waveO.actions.ReadStateActionCreators && typeof waveO.actions.ReadStateActionCreators.bulkAck === "function") {
                  return waveO.actions.ReadStateActionCreators.bulkAck([]);
                }
                return Promise.resolve();
              }
            }]);
          }
          return actions;
        };
      });
    }

    if (typeof exp.transitionTo === "function") {
      waveO.actions.NavigationUtils = exp;
    }
    if (typeof exp.getChannelHeaderActions === "function") {
      safeWrap(exp, "getChannelHeaderActions", function (origChHdr) {
        return function (channel) {
          var actions = origChHdr.apply(this, arguments);
          if (!Array.isArray(actions)) return actions;
          var next = actions.slice();
          if (isOn("jump_to_first_message") && channel && channel.id) {
            recordHit("jump_to_first_message");
            next.push({
              id: "zaxor_jump_first",
              label: "Jump to First Message",
              onPress: function () {
                var path = "/channels/" + (channel.guild_id || "@me") + "/" + channel.id + "/0";
                if (waveO.actions.NavigationUtils && typeof waveO.actions.NavigationUtils.transitionTo === "function") {
                  return waveO.actions.NavigationUtils.transitionTo(path);
                }
                return path;
              }
            });
          }
          if (isOn("voice_channel_status_editor") && channel && (channel.type === 2 || channel.type === 13)) {
            recordHit("voice_channel_status_editor");
            next.push({
              id: "zaxor_vc_status",
              label: "Edit Voice Status",
              channelId: String(channel.id)
            });
          }
          if (isOn("quick_pin_thread_jump_bar") && channel && channel.id) {
            var jumpTargets = getQuickJumpTargets(channel);
            if (jumpTargets.length > 0) {
              recordHit("quick_pin_thread_jump_bar");
              next = next.concat(jumpTargets);
            }
          }
          return next;
        };
      });
    }

    if (typeof exp.getChannelListSections === "function") {
      safeWrap(exp, "getChannelListSections", function (origSec) {
        return function (guildId) {
          var secs = origSec.apply(this, arguments);
          if (isOn("pinned_favorite_channels") && Array.isArray(secs) && Object.keys(waveO.favoriteChannelIds).length > 0) {
            var favs = [];
            var favKeys = Object.keys(waveO.favoriteChannelIds);
            for (var fi = 0; fi < favKeys.length; fi++) {
              if (waveO.favoriteChannelIds[favKeys[fi]]) favs.push(favKeys[fi]);
            }
            if (favs.length > 0) {
              recordHit("pinned_favorite_channels");
              return [{ id: "zaxor_favorites", title: "Favorites", channelIds: favs }].concat(secs);
            }
          }
          return secs;
        };
      });
    }

    if (typeof exp.getUnreadInboxItems === "function") {
      safeWrap(exp, "getUnreadInboxItems", function (origInbox) {
        return function () {
          var items = origInbox.apply(this, arguments);
          if (isOn("unread_mentions_inbox") && Array.isArray(items)) {
            recordHit("unread_mentions_inbox");
            return items.slice().sort(function (a, b) {
              return ((b && b.mentionCount) || 0) - ((a && a.mentionCount) || 0);
            });
          }
          return items;
        };
      });
    }

    // O18. Wave Q Wiring: Quick Privacy Panel, Remove Anything Slots, Custom Chat Wallpapers, Better You Bar, Friend Counter, Skip Block/Ignore Confirm, Status Presets
    if (typeof exp.getQuickSettingsPanelItems === "function") {
      safeWrap(exp, "getQuickSettingsPanelItems", function (origQsp) {
        return function () {
          var items = origQsp.apply(this, arguments);
          if (isOn("quick_privacy_panel") && Array.isArray(items)) {
            recordHit("quick_privacy_panel");
            return items.concat([{
              id: "zaxor_quick_privacy",
              label: "Quick Privacy Shield",
              toggles: ["clean_tracking_links", "anonymous_file_names", "reveal_masked_links", "block_analytics"]
            }]);
          }
          return items;
        };
      });
    }

    if (typeof exp.shouldRenderUiSlot === "function") {
      safeWrap(exp, "shouldRenderUiSlot", function (origSlot) {
        return function (slotId) {
          if (isOn("remove_anything_editor") && slotId && waveO.hiddenSlotIds[String(slotId)]) {
            recordHit("remove_anything_editor");
            return false;
          }
          return origSlot.apply(this, arguments);
        };
      });
    }

    if (typeof exp.getChatBackgroundStyle === "function") {
      safeWrap(exp, "getChatBackgroundStyle", function (origBg) {
        return function (channelId) {
          var st = origBg.apply(this, arguments);
          if (isOn("custom_chat_wallpapers") && channelId && waveO.channelWallpapers[String(channelId)]) {
            var wp = waveO.channelWallpapers[String(channelId)];
            recordHit("custom_chat_wallpapers");
            return Object.assign({}, st || {}, { wallpaperUri: String(wp.uri || ""), wallpaperOpacity: typeof wp.opacity === "number" ? wp.opacity : 0.35 });
          }
          return st;
        };
      });
    }

    if (typeof exp.getTabBarProfileBadge === "function") {
      safeWrap(exp, "getTabBarProfileBadge", function (origYou) {
        return function () {
          var badge = origYou.apply(this, arguments);
          if (isOn("better_you_bar")) {
            recordHit("better_you_bar");
            return Object.assign({}, badge || {}, { compactYouBar: true, quickStatusMenu: true });
          }
          return badge;
        };
      });
    }

    if (typeof exp.getFriendsSectionHeader === "function") {
      safeWrap(exp, "getFriendsSectionHeader", function (origFsh) {
        return function (label, onlineCount, totalCount) {
          var hdr = origFsh.apply(this, arguments);
          if (isOn("better_friend_list_counter") && typeof hdr === "string" && typeof totalCount === "number") {
            recordHit("better_friend_list_counter");
            var suffix = typeof onlineCount === "number" ? (" (" + onlineCount + "/" + totalCount + ")") : (" (" + totalCount + ")");
            return hdr.indexOf(suffix) >= 0 ? hdr : (hdr + suffix);
          }
          return hdr;
        };
      });
    }

    var skipConfirmFns = ["confirmBlockUser", "confirmIgnoreUser"];
    for (var sc = 0; sc < skipConfirmFns.length; sc++) {
      if (typeof exp[skipConfirmFns[sc]] === "function") {
        safeWrap(exp, skipConfirmFns[sc], function (origSc) {
          return function (userId, onConfirm) {
            if (isOn("skip_block_ignore_confirm") && typeof onConfirm === "function") {
              recordHit("skip_block_ignore_confirm");
              return onConfirm(userId);
            }
            return origSc.apply(this, arguments);
          };
        });
      }
    }

    if (typeof exp.getCustomStatusPresets === "function") {
      safeWrap(exp, "getCustomStatusPresets", function (origCsp) {
        return function () {
          var base = origCsp.apply(this, arguments);
          if (isOn("custom_status_presets") && Array.isArray(waveO.statusPresets) && waveO.statusPresets.length > 0) {
            recordHit("custom_status_presets");
            return (Array.isArray(base) ? base : []).concat(waveO.statusPresets);
          }
          return base;
        };
      });
    }

    // O19. Wave Q Wiring: Translate In/Out, Share Quote, Copy Profile, Mutual Group DMs, Role Info, Server Info, Raw JSON, Mod Pause Invites, Direct Friend Invites
    if (typeof exp.prepareIncomingTranslation === "function") {
      safeWrap(exp, "prepareIncomingTranslation", function (origTrIn) {
        return function (text, targetLang) {
          if (isOn("translate_incoming_messages") && typeof text === "string") {
            recordHit("translate_incoming_messages");
            var masked = maskTranslatableTokens(text);
            var cacheKey = String(targetLang || "en") + ":" + masked.masked;
            if (waveO.translationCache[cacheKey]) {
              return unmaskTranslatableTokens(waveO.translationCache[cacheKey], masked.tokens);
            }
            return { masked: masked.masked, tokens: masked.tokens, targetLang: String(targetLang || "en") };
          }
          return origTrIn.apply(this, arguments);
        };
      });
    }

    if (typeof exp.prepareOutgoingTranslation === "function") {
      safeWrap(exp, "prepareOutgoingTranslation", function (origTrOut) {
        return function (text, targetLang) {
          if (isOn("translate_outgoing_messages") && typeof text === "string") {
            recordHit("translate_outgoing_messages");
            var masked = maskTranslatableTokens(text);
            return { masked: masked.masked, tokens: masked.tokens, targetLang: String(targetLang || "en") };
          }
          return origTrOut.apply(this, arguments);
        };
      });
    }

    if (typeof exp.getMessageActions === "function") {
      safeWrap(exp, "getMessageActions", function (origMa) {
        return function (message) {
          var actions = origMa.apply(this, arguments);
          if (!Array.isArray(actions)) return actions;
          var next = actions.slice();
          if (isOn("share_message_quote") && message) {
            recordHit("share_message_quote");
            next.push({
              id: "zaxor_share_quote",
              label: "Share Quote",
              onPress: function () {
                var q = buildQuoteText(message);
                if (typeof clipboardSetStringFn === "function") clipboardSetStringFn(q);
                return q;
              }
            });
          }
          if (isOn("view_raw_json_data") && message) {
            recordHit("view_raw_json_data");
            next.push({
              id: "zaxor_raw_json",
              label: "View Redacted JSON",
              onPress: function () { return JSON.stringify(redactRawJsonPii(message), null, 2); }
            });
          }
          if (isOn("save_message_attachments") && message && Array.isArray(message.attachments) && message.attachments.length > 0) {
            recordHit("save_message_attachments");
            next.push({
              id: "zaxor_save_attachments",
              label: "Save Attachments",
              count: message.attachments.length,
              onPress: function () {
                return bridgeCall("save_media", JSON.stringify(message.attachments.map(function (a) { return stripCdnDownscale(a && a.url ? a.url : ""); })), "");
              }
            });
          }
          return next;
        };
      });
    }

    if (typeof exp.getUserProfileActions === "function") {
      safeWrap(exp, "getUserProfileActions", function (origUpa) {
        return function (user, profile) {
          var actions = origUpa.apply(this, arguments);
          if (!Array.isArray(actions)) return actions;
          var next = actions.slice();
          if (isOn("copy_profile_details") && user) {
            recordHit("copy_profile_details");
            next.push({
              id: "zaxor_copy_profile",
              label: "Copy Profile Details",
              onPress: function () {
                var created = decodeSnowflakeDate(String(user.id || "")) || "unknown";
                var summary = (user.globalName || user.username || "") + " (@" + (user.username || "") + ") | ID: " + (user.id || "") + " | Created: " + created;
                if (typeof clipboardSetStringFn === "function") clipboardSetStringFn(summary);
                return summary;
              }
            });
          }
          if (isOn("save_profile_server_media") && user && (user.avatarUrl || (profile && profile.bannerUrl))) {
            recordHit("save_profile_server_media");
            next.push({
              id: "zaxor_save_profile_media",
              label: "Save Profile Media",
              onPress: function () {
                var targetUrl = stripCdnDownscale(user.avatarUrl || (profile && profile.bannerUrl) || "");
                return bridgeCall("save_media", targetUrl, String(user.id || "profile"));
              }
            });
          }
          return next;
        };
      });
    }

    if (typeof exp.getProfileMutualSections === "function") {
      safeWrap(exp, "getProfileMutualSections", function (origMut) {
        return function (userId, groupDms) {
          var secs = origMut.apply(this, arguments);
          if (isOn("mutual_group_dms") && Array.isArray(secs) && Array.isArray(groupDms)) {
            var matched = groupDms.filter(function (ch) {
              return ch && ch.type === 3 && Array.isArray(ch.recipients) && ch.recipients.indexOf(String(userId)) >= 0;
            });
            if (matched.length > 0) {
              recordHit("mutual_group_dms");
              return secs.concat([{ id: "zaxor_mutual_group_dms", title: "Mutual Group DMs", channels: matched }]);
            }
          }
          return secs;
        };
      });
    }

    if (typeof exp.getRoleSheetData === "function") {
      safeWrap(exp, "getRoleSheetData", function (origRole) {
        return function (role, members) {
          var data = origRole.apply(this, arguments);
          var out = data;
          if (isOn("role_info_members") && role && typeof out === "object" && out) {
            recordHit("role_info_members");
            var perms = decodePermissionBits(role.permissions || "0");
            var count = Array.isArray(members) ? members.length : (typeof out.memberCount === "number" ? out.memberCount : 0);
            out = setPropSafe(out, "decodedPermissions", perms);
            out = setPropSafe(out, "memberCount", count);
          }
          if (isOn("role_options_quick_copy") && role && typeof out === "object" && out) {
            recordHit("role_options_quick_copy");
            out = setPropSafe(out, "quickCopy", buildRoleQuickCopyPayload(role));
          }
          return out;
        };
      });
    }

    if (typeof exp.getGuildProfileSummary === "function") {
      safeWrap(exp, "getGuildProfileSummary", function (origGps) {
        return function (guild) {
          var sum = origGps.apply(this, arguments);
          var out = sum;
          if (isOn("server_info_member_count") && guild && typeof out === "object" && out) {
            recordHit("server_info_member_count");
            var created = decodeSnowflakeDate(String(guild.id || "")) || "";
            out = setPropSafe(out, "exactMemberCount", typeof guild.memberCount === "number" ? guild.memberCount : 0);
            out = setPropSafe(out, "exactOnlineCount", typeof guild.presenceCount === "number" ? guild.presenceCount : 0);
            if (created) out = setPropSafe(out, "createdDate", created);
          }
          if (isOn("offline_channel_notes") && guild && guild.id && typeof out === "object" && out) {
            var gNote = getChannelNote(guild.id);
            if (gNote) {
              recordHit("offline_channel_notes");
              out = setPropSafe(out, "localNote", gNote);
            }
          }
          return out;
        };
      });
    }

    if (typeof exp.getGuildModActions === "function") {
      safeWrap(exp, "getGuildModActions", function (origMod) {
        return function (guild, canManageGuild) {
          var actions = origMod.apply(this, arguments);
          if (isOn("mod_pause_invites") && canManageGuild && Array.isArray(actions)) {
            recordHit("mod_pause_invites");
            return actions.concat([{ id: "zaxor_pause_invites", label: "Pause Server Invites", guildId: guild && String(guild.id || "") }]);
          }
          return actions;
        };
      });
    }

    if (typeof exp.getFriendInviteOptions === "function") {
      safeWrap(exp, "getFriendInviteOptions", function (origFio) {
        return function () {
          var opts = origFio.apply(this, arguments);
          if (isOn("direct_friend_invites") && opts && typeof opts === "object") {
            recordHit("direct_friend_invites");
            return setPropSafe(opts, "directLinkEnabled", true);
          }
          return opts;
        };
      });
    }

    // O20. Wave Q Wiring: One-Handed Ergonomics, Browse/Save Expressions, Tenor GIFs, Picker File Sizes
    if (typeof exp.getBottomSheetMaxHeight === "function") {
      safeWrap(exp, "getBottomSheetMaxHeight", function (origBsh) {
        return function (viewportHeight) {
          var h = origBsh.apply(this, arguments);
          if (isOn("one_handed_ergonomics") && typeof viewportHeight === "number" && viewportHeight > 0) {
            recordHit("one_handed_ergonomics");
            var capped = Math.round(viewportHeight * 0.68);
            return typeof h === "number" ? Math.min(h, capped) : capped;
          }
          return h;
        };
      });
    }

    if (typeof exp.getExpressionActions === "function") {
      safeWrap(exp, "getExpressionActions", function (origExpA) {
        return function (expr) {
          var actions = origExpA.apply(this, arguments);
          if (isOn("browse_save_expressions") && expr && expr.url && Array.isArray(actions)) {
            recordHit("browse_save_expressions");
            return actions.concat([{
              id: "zaxor_save_expression",
              label: "Save Expression",
              url: stripCdnDownscale(String(expr.url))
            }]);
          }
          return actions;
        };
      });
    }

    if (typeof exp.getGifSearchProvider === "function") {
      safeWrap(exp, "getGifSearchProvider", function (origGifP) {
        return function () {
          if (isOn("bring_back_tenor_gifs")) {
            recordHit("bring_back_tenor_gifs");
            return "tenor";
          }
          return origGifP.apply(this, arguments);
        };
      });
    }

    if (typeof exp.formatMediaPickerItem === "function") {
      safeWrap(exp, "formatMediaPickerItem", function (origMpi) {
        return function (item) {
          var res = origMpi.apply(this, arguments);
          if (isOn("picker_file_sizes") && item && typeof item.size === "number" && res && typeof res === "object") {
            var badge = formatByteSize(item.size);
            if (badge) {
              recordHit("picker_file_sizes");
              return setPropSafe(res, "sizeBadge", badge);
            }
          }
          return res;
        };
      });
    }

    // O21. Wave V Wiring (12 Bettercord/Fifix/JaPatch Parity & Original Features)
    var reactSheetFns = ["getReactionSheetData", "getMessageReactionsSummary"];
    for (var rs = 0; rs < reactSheetFns.length; rs++) {
      if (typeof exp[reactSheetFns[rs]] === "function") {
        safeWrap(exp, reactSheetFns[rs], function (origRs) {
          return function (messageOrList, sortMode) {
            var res = origRs.apply(this, arguments);
            if (isOn("detailed_message_reactors") && res && typeof res === "object") {
              var rxList = Array.isArray(messageOrList)
                ? messageOrList
                : (messageOrList && Array.isArray(messageOrList.reactions)
                  ? messageOrList.reactions
                  : (Array.isArray(res.reactions) ? res.reactions : null));
              if (rxList) {
                var summary = buildDetailedReactionSummary(rxList, sortMode);
                recordHit("detailed_message_reactors");
                var out = setPropSafe(res, "detailedSummary", summary);
                out = setPropSafe(out, "totalReactionCount", summary.totalCount);
                out = setPropSafe(out, "superReactionCount", summary.superCount);
                return setPropSafe(out, "standardReactionCount", summary.standardCount);
              }
            }
            return res;
          };
        });
      }
    }

    if (typeof exp.getVoiceCallBanners === "function") {
      safeWrap(exp, "getVoiceCallBanners", function (origVcb) {
        return function () {
          var banners = origVcb.apply(this, arguments);
          if (isOn("muted_voice_join_reminder") && Array.isArray(banners) &&
              waveV.mutedReminder.active && voiceState.channelId && voiceState.selfMute) {
            recordHit("muted_voice_join_reminder");
            return banners.concat([{
              id: "zaxor_muted_reminder",
              text: waveV.mutedReminder.pillText || "Mic muted",
              reason: waveV.mutedReminder.reason || "muted",
              channelId: waveV.mutedReminder.channelId || String(voiceState.channelId)
            }]);
          }
          return banners;
        };
      });
    }

    if (typeof exp.getVoiceControlPill === "function") {
      safeWrap(exp, "getVoiceControlPill", function (origVcp) {
        return function () {
          var pill = origVcp.apply(this, arguments);
          if (isOn("muted_voice_join_reminder") && pill && typeof pill === "object" &&
              waveV.mutedReminder.active && voiceState.channelId && voiceState.selfMute) {
            recordHit("muted_voice_join_reminder");
            return setPropSafe(pill, "mutedReminderPill", waveV.mutedReminder.pillText || "Mic muted");
          }
          return pill;
        };
      });
    }

    var vcPreviewFns = ["getVoiceChannelPreview", "getVoiceJoinConfirmData"];
    for (var vp = 0; vp < vcPreviewFns.length; vp++) {
      if (typeof exp[vcPreviewFns[vp]] === "function") {
        safeWrap(exp, vcPreviewFns[vp], function (origVp) {
          return function (chOrId) {
            var res = origVp.apply(this, arguments);
            if (isOn("voice_participant_count_badge") && res && typeof res === "object") {
              var chId = typeof chOrId === "string"
                ? chOrId
                : (chOrId && chOrId.id ? String(chOrId.id) : (res.channelId ? String(res.channelId) : ""));
              if (chId) {
                var uLim = (chOrId && typeof chOrId.userLimit === "number")
                  ? chOrId.userLimit
                  : (chOrId && typeof chOrId.user_limit === "number"
                    ? chOrId.user_limit
                    : (typeof res.userLimit === "number" ? res.userLimit : 0));
                var cnt = getVoiceChannelParticipantCount(chId);
                var badge = formatVoiceParticipantBadge(chId, uLim);
                recordHit("voice_participant_count_badge");
                return setPropSafe(setPropSafe(res, "participantCount", cnt), "participantBadge", badge);
              }
            }
            return res;
          };
        });
      }
    }

    if (typeof exp.formatChannelListItem === "function") {
      safeWrap(exp, "formatChannelListItem", function (origCli) {
        return function (channel) {
          var res = origCli.apply(this, arguments);
          if (isOn("voice_participant_count_badge") && channel && (channel.type === 2 || channel.type === 13) &&
              channel.id && res && typeof res === "object") {
            var cnt = getVoiceChannelParticipantCount(channel.id);
            var uLim = typeof channel.userLimit === "number" ? channel.userLimit : (typeof channel.user_limit === "number" ? channel.user_limit : 0);
            var badge = formatVoiceParticipantBadge(channel.id, uLim);
            recordHit("voice_participant_count_badge");
            return setPropSafe(setPropSafe(res, "voiceParticipantCount", cnt), "voiceParticipantBadge", badge);
          }
          return res;
        };
      });
    }

    var vcStatsFns = ["getVoiceProfileStats", "getUserVoiceSummary"];
    for (var vsf = 0; vsf < vcStatsFns.length; vsf++) {
      if (typeof exp[vcStatsFns[vsf]] === "function") {
        safeWrap(exp, vcStatsFns[vsf], function (origVsf) {
          return function () {
            var res = origVsf.apply(this, arguments);
            if (isOn("cumulative_voice_time_ledger") && res && typeof res === "object") {
              var snap = getVoiceLedgerSnapshot();
              if (snap) {
                recordHit("cumulative_voice_time_ledger");
                return setPropSafe(res, "cumulativeVoiceLedger", snap);
              }
            }
            return res;
          };
        });
      }
    }

    if (typeof exp.getPostCallSummaryCard === "function") {
      safeWrap(exp, "getPostCallSummaryCard", function (origPcs) {
        return function () {
          var res = origPcs.apply(this, arguments);
          if (isOn("post_call_voice_summary") && waveV.lastCallSummary) {
            recordHit("post_call_voice_summary");
            return Object.assign({}, (res && typeof res === "object") ? res : {}, waveV.lastCallSummary);
          }
          return res;
        };
      });
    }

    if (typeof exp.getMemberRoleActions === "function") {
      safeWrap(exp, "getMemberRoleActions", function (origMra) {
        return function (role) {
          var actions = origMra.apply(this, arguments);
          if (isOn("role_options_quick_copy") && role && Array.isArray(actions)) {
            var qc = buildRoleQuickCopyPayload(role);
            recordHit("role_options_quick_copy");
            return actions.concat([
              { id: "zaxor_copy_role_id", label: "Copy Role ID", value: qc.id, onPress: qc.copyId },
              { id: "zaxor_copy_role_color", label: "Copy Role Color (" + qc.hexColor + ")", value: qc.hexColor, onPress: qc.copyHexColor },
              { id: "zaxor_copy_role_perms", label: "Copy Role Permissions", value: qc.permissionsSummary, onPress: qc.copyPermissionsSummary }
            ]);
          }
          return actions;
        };
      });
    }

    var forumCardFns = ["formatForumPostCard", "getThreadCardProps", "formatThreadPreview"];
    for (var fc = 0; fc < forumCardFns.length; fc++) {
      if (typeof exp[forumCardFns[fc]] === "function") {
        safeWrap(exp, forumCardFns[fc], function (origFc) {
          return function () {
            var res = origFc.apply(this, arguments);
            if (isOn("compact_thread_forum_cards") && res && typeof res === "object") {
              recordHit("compact_thread_forum_cards");
              return compactThreadForumCard(res);
            }
            return res;
          };
        });
      }
    }

    if (typeof exp.getChannelJumpBarItems === "function") {
      safeWrap(exp, "getChannelJumpBarItems", function (origJbi) {
        return function (channel) {
          var items = origJbi.apply(this, arguments);
          if (isOn("quick_pin_thread_jump_bar") && Array.isArray(items) && channel && channel.id) {
            var targets = getQuickJumpTargets(channel);
            if (targets.length > 0) {
              recordHit("quick_pin_thread_jump_bar");
              return items.concat(targets);
            }
          }
          return items;
        };
      });
    }

    if (typeof exp.getVoiceAudioMetrics === "function") {
      safeWrap(exp, "getVoiceAudioMetrics", function (origVam) {
        return function () {
          var res = origVam.apply(this, arguments);
          if (isOn("voice_audio_clipping_guard") && res && typeof res === "object") {
            if (typeof res.inputLevel === "number") {
              ingestLocalAudioSample(res.inputLevel);
            }
            recordHit("voice_audio_clipping_guard");
            return setPropSafe(res, "clippingGuard", {
              isClipping: waveV.clipping.isClipping,
              clipCount: waveV.clipping.clipCount,
              lastPeakDb: waveV.clipping.lastPeakDb,
              warningBadge: waveV.clipping.isClipping ? "CLIP" : ""
            });
          }
          return res;
        };
      });
    }

    if (typeof exp.onLocalAudioLevel === "function") {
      safeWrap(exp, "onLocalAudioLevel", function (origLal) {
        return function (level) {
          var res = origLal.apply(this, arguments);
          if (isOn("voice_audio_clipping_guard") && typeof level === "number") {
            ingestLocalAudioSample(level);
          }
          return res;
        };
      });
    }

    var chNoteFns = ["getChannelHeaderSubtitle", "getChannelDirectoryNote"];
    for (var cnIdx = 0; cnIdx < chNoteFns.length; cnIdx++) {
      if (typeof exp[chNoteFns[cnIdx]] === "function") {
        safeWrap(exp, chNoteFns[cnIdx], function (origCnSub) {
          return function (entityOrId) {
            var res = origCnSub.apply(this, arguments);
            if (isOn("offline_channel_notes")) {
              var entId = typeof entityOrId === "string" ? entityOrId : (entityOrId && entityOrId.id ? String(entityOrId.id) : "");
              if (entId) {
                var localNote = getChannelNote(entId);
                if (localNote) {
                  recordHit("offline_channel_notes");
                  if (typeof res === "string") {
                    return res ? (res + " | Note: " + localNote) : ("Note: " + localNote);
                  }
                  if (res && typeof res === "object") {
                    return setPropSafe(res, "localNote", localNote);
                  }
                }
              }
            }
            return res;
          };
        });
      }
    }

    var memberRowFns = ["formatMemberListRow", "getMemberListItemProps"];
    for (var mr = 0; mr < memberRowFns.length; mr++) {
      if (typeof exp[memberRowFns[mr]] === "function") {
        safeWrap(exp, memberRowFns[mr], function (origMr) {
          return function () {
            var res = origMr.apply(this, arguments);
            if (isOn("compact_member_sidebar") && res && typeof res === "object") {
              recordHit("compact_member_sidebar");
              return stripMemberRowClutter(res);
            }
            return res;
          };
        });
      }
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

  try {
    Object.defineProperty(G, "__zaxorWaveV", {
      configurable: true,
      enumerable: false,
      value: {
        buildDetailedReactionSummary: buildDetailedReactionSummary,
        getMutedReminder: function () {
          if (!isOn("muted_voice_join_reminder") || !waveV.mutedReminder.active) return null;
          return Object.assign({}, waveV.mutedReminder);
        },
        getVoiceParticipantCount: getVoiceChannelParticipantCount,
        formatVoiceParticipantBadge: formatVoiceParticipantBadge,
        getVoiceLedger: getVoiceLedgerSnapshot,
        getLastCallSummary: function () {
          if (!isOn("post_call_voice_summary") || !waveV.lastCallSummary) return null;
          return Object.assign({}, waveV.lastCallSummary);
        },
        buildRoleQuickCopyPayload: buildRoleQuickCopyPayload,
        setChannelQuietMode: setChannelQuietMode,
        getChannelQuietMode: getChannelQuietMode,
        compactThreadForumCard: compactThreadForumCard,
        getQuickJumpTargets: getQuickJumpTargets,
        ingestLocalAudioSample: ingestLocalAudioSample,
        getClippingState: function () {
          if (!isOn("voice_audio_clipping_guard")) return null;
          return Object.assign({}, waveV.clipping);
        },
        setChannelNote: setChannelNote,
        getChannelNote: getChannelNote,
        stripMemberRowClutter: stripMemberRowClutter
      }
    });
  } catch (_) {}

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
        softenRoleColor: softenRoleColor,
        waveO: waveO,
        copyStatics: copyStatics,
        isMeteredSavingActive: isMeteredSavingActive,
        isThermalSavingActive: isThermalSavingActive,
        formatByteSize: formatByteSize,
        formatElapsedDuration: formatElapsedDuration,
        formatExactTimestamp: formatExactTimestamp,
        formatTimeoutRemaining: formatTimeoutRemaining,
        formatClientDevices: formatClientDevices,
        resolveStaffTag: resolveStaffTag,
        hasPiiRisk: hasPiiRisk,
        redactForScreenshot: redactForScreenshot,
        getRedactedAlias: getRedactedAlias,
        redactRawJsonPii: redactRawJsonPii,
        extractCodeBlocks: extractCodeBlocks,
        formatEmbedsText: formatEmbedsText,
        buildQuoteText: buildQuoteText,
        extractMessageLinks: extractMessageLinks,
        buildWebSearchUrl: buildWebSearchUrl,
        buildReverseImageUrl: buildReverseImageUrl,
        parseDiscordMessageLink: parseDiscordMessageLink,
        extractInviteCodes: extractInviteCodes,
        exportLoadedMessages: exportLoadedMessages,
        decodePermissionBits: decodePermissionBits,
        extractSpotifyTrack: extractSpotifyTrack,
        buildDiscordTimestamp: buildDiscordTimestamp,
        applyCustomTextMacros: applyCustomTextMacros,
        applyQuickTextTransform: applyQuickTextTransform,
        maskTranslatableTokens: maskTranslatableTokens,
        unmaskTranslatableTokens: unmaskTranslatableTokens,
        extractMentionAtCursor: extractMentionAtCursor,
        isInQuietHours: isInQuietHours,
        matchesKeywordAlert: matchesKeywordAlert,
        applyBionicReading: applyBionicReading,
        buildChannelCatchupDigest: buildChannelCatchupDigest,
        fuzzyOmniSearch: fuzzyOmniSearch,
        renderMarkdownPreview: renderMarkdownPreview,
        inspectPastedText: inspectPastedText,
        applySpoilerToUpload: applySpoilerToUpload,
        encodeHighlightColorWithMult: encodeHighlightColorWithMult,
        recordRecentChannel: recordRecentChannel,
        startVoiceSleepTimer: startVoiceSleepTimer,
        scheduleMessageReminder: scheduleMessageReminder,
        checkDueReminders: checkDueReminders,
        isGuildAllowedInFocus: isGuildAllowedInFocus,
        isVoiceMutedQuietNow: isVoiceMutedQuietNow,
        processUnknownMentionsInContent: processUnknownMentionsInContent,
        normalizeTypingAvatarsCap: normalizeTypingAvatarsCap,
        clampExpandedBarHeight: clampExpandedBarHeight,
        hasDiscordTokenLeak: hasDiscordTokenLeak,
        markdownTableToCsv: markdownTableToCsv,
        muteChannelTemporarily: muteChannelTemporarily,
        isChannelLocallyMutedNow: isChannelLocallyMutedNow,
        formatVoiceHealthBadge: formatVoiceHealthBadge,
        safeReadDraftFile: safeReadDraftFile,
        compileWordRules: compileWordRules,
        matchWordMuteReason: matchWordMuteReason,
        revealMutedMessage: revealMutedMessage,
        refreshConfig: refreshConfig,
        recordLastSeen: recordLastSeen,
        waveV: waveV,
        buildDetailedReactionSummary: buildDetailedReactionSummary,
        getVoiceChannelParticipantCount: getVoiceChannelParticipantCount,
        formatVoiceParticipantBadge: formatVoiceParticipantBadge,
        recordSelfVoiceSessionSeconds: recordSelfVoiceSessionSeconds,
        getVoiceLedgerSnapshot: getVoiceLedgerSnapshot,
        hydrateVoiceLedger: hydrateVoiceLedger,
        recordPostCallSummary: recordPostCallSummary,
        formatRoleHexColor: formatRoleHexColor,
        buildRoleQuickCopyPayload: buildRoleQuickCopyPayload,
        setChannelQuietMode: setChannelQuietMode,
        getChannelQuietMode: getChannelQuietMode,
        compactThreadForumCard: compactThreadForumCard,
        recordLatestPin: recordLatestPin,
        recordActiveThread: recordActiveThread,
        getQuickJumpTargets: getQuickJumpTargets,
        ingestLocalAudioSample: ingestLocalAudioSample,
        setChannelNote: setChannelNote,
        getChannelNote: getChannelNote,
        hydrateChannelNotes: hydrateChannelNotes,
        stripMemberRowClutter: stripMemberRowClutter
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
