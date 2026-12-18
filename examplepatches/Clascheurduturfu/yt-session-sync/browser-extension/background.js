"use strict";

const DEFAULT_CONFIG = {
  enabled: true,
  syncUrl: "",
  syncAuth: "",
  deviceName: "pc",
  localUpdatedAt: 0,
  dismissedUpdatedAt: 0,
  lastPullStatus: "never",
  lastPushStatus: "never",
  lastRemoteSession: null
};

async function getConfig() {
  const stored = await chrome.storage.local.get(Object.keys(DEFAULT_CONFIG));
  return { ...DEFAULT_CONFIG, ...stored };
}

function buildAuthHeader(rawAuth) {
  const trimmed = (rawAuth || "").trim();
  if (!trimmed) return "";
  return trimmed.includes(" ") ? trimmed : `Bearer ${trimmed}`;
}

function formatSeconds(totalSec) {
  const s = Math.max(0, Math.floor(totalSec || 0));
  const h = Math.floor(s / 3600);
  const m = Math.floor((s % 3600) / 60);
  const sec = s % 60;
  const pad = (n) => String(n).padStart(2, "0");
  return h > 0 ? `${h}:${pad(m)}:${pad(sec)}` : `${m}:${pad(sec)}`;
}

// Re-inject content.js into already-open YouTube tabs when the extension installs or reloads,
// so existing tabs do not sit orphaned with "Extension context invalidated".
chrome.runtime.onInstalled.addListener(async () => {
  try {
    const tabs = await chrome.tabs.query({ url: "https://www.youtube.com/*" });
    for (const tab of tabs) {
      if (tab.id) {
        await chrome.scripting.executeScript({
          target: { tabId: tab.id },
          files: ["content.js"]
        }).catch(() => {});
      }
    }
  } catch {
    // Ignore restricted tabs.
  }
});

async function fetchRemoteSession() {
  const cfg = await getConfig();
  const url = (cfg.syncUrl || "").trim();
  if (!cfg.enabled || !url) {
    return { ok: false, reason: "not configured" };
  }
  const headers = { Accept: "application/json" };
  const auth = buildAuthHeader(cfg.syncAuth);
  if (auth) headers.Authorization = auth;

  try {
    const resp = await fetch(url, { method: "GET", headers, cache: "no-store" });
    if (resp.status === 204 || resp.status === 404) {
      await chrome.storage.local.set({
        lastPullStatus: `empty (${resp.status})`,
        lastRemoteSession: null
      });
      return { ok: true, session: null, status: resp.status };
    }
    if (!resp.ok) {
      await chrome.storage.local.set({ lastPullStatus: `HTTP ${resp.status}` });
      return { ok: false, reason: `HTTP ${resp.status}`, status: resp.status };
    }
    const session = await resp.json();
    const label = session.cleared
      ? `cleared (${session.device || "remote"})`
      : `${session.video || "?"} @${formatSeconds((session.position || 0) / 1000)} (${session.device || "remote"})`;
    await chrome.storage.local.set({
      lastPullStatus: `ok: ${label}`,
      lastRemoteSession: session
    });
    return { ok: true, session, status: resp.status };
  } catch (err) {
    const msg = err?.message || "network error";
    await chrome.storage.local.set({ lastPullStatus: `err: ${msg}` });
    return { ok: false, reason: msg };
  }
}

async function pushSession(payload) {
  const cfg = await getConfig();
  const url = (cfg.syncUrl || "").trim();
  if (!cfg.enabled || !url) {
    return { ok: false, reason: "not configured" };
  }
  const now = Date.now();
  const body = {
    version: 1,
    account: "*",
    ...payload,
    device: (cfg.deviceName || "pc").trim() || "pc",
    updatedAt: payload.updatedAt || now
  };
  const headers = { "Content-Type": "application/json" };
  const auth = buildAuthHeader(cfg.syncAuth);
  if (auth) headers.Authorization = auth;

  try {
    const resp = await fetch(url, {
      method: "PUT",
      headers,
      body: JSON.stringify(body),
      keepalive: true
    });
    if (!resp.ok) {
      await chrome.storage.local.set({ lastPushStatus: `HTTP ${resp.status}` });
      return { ok: false, reason: `HTTP ${resp.status}`, status: resp.status };
    }
    const saved = await resp.json().catch(() => body);
    const label = body.cleared
      ? "cleared"
      : `${body.video} @${formatSeconds((body.position || 0) / 1000)}`;
    await chrome.storage.local.set({
      localUpdatedAt: body.updatedAt,
      lastPushStatus: `ok: ${label}`,
      lastRemoteSession: saved
    });
    return { ok: true, session: saved };
  } catch (err) {
    const msg = err?.message || "network error";
    await chrome.storage.local.set({ lastPushStatus: `err: ${msg}` });
    return { ok: false, reason: msg };
  }
}

async function pushActiveYouTubeTab() {
  const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
  if (!tab?.id || !tab.url || !tab.url.startsWith("https://www.youtube.com/watch")) {
    return { ok: false, reason: "Active tab is not a YouTube video" };
  }
  const results = await chrome.scripting.executeScript({
    target: { tabId: tab.id },
    func: () => {
      const params = new URLSearchParams(location.search);
      const vid = params.get("v") || "";
      if (!/^[A-Za-z0-9_-]{11}$/.test(vid)) return null;
      const video = document.querySelector("video.html5-main-video");
      if (!video || !Number.isFinite(video.currentTime)) return null;
      const h1 = document.querySelector("ytd-watch-metadata h1 yt-formatted-string, h1.ytd-video-primary-info-renderer");
      const title = (h1?.textContent || document.title || "").replace(/\s*-\s*YouTube\s*$/, "").trim();
      const dur = Number.isFinite(video.duration) && video.duration > 0 ? Math.floor(video.duration * 1000) : 0;
      return {
        video: vid,
        position: Math.floor(video.currentTime * 1000),
        kind: dur > 0 ? "VIDEO" : "LIVE",
        playlist: params.get("list") || "",
        keptQueue: false,
        title: title || vid,
        duration: dur,
        updatedAt: Date.now()
      };
    }
  });
  const payload = results?.[0]?.result;
  if (!payload) {
    return { ok: false, reason: "No active <video> found on tab" };
  }
  return await pushSession(payload);
}

chrome.runtime.onMessage.addListener((message, _sender, sendResponse) => {
  (async () => {
    try {
      switch (message?.type) {
        case "GET_CONFIG": {
          sendResponse({ ok: true, config: await getConfig() });
          break;
        }
        case "PULL_SESSION": {
          const result = await fetchRemoteSession();
          const config = await getConfig();
          sendResponse({ ...result, config });
          break;
        }
        case "PUSH_SESSION": {
          sendResponse(await pushSession(message.payload || {}));
          break;
        }
        case "PUSH_ACTIVE_TAB": {
          const result = await pushActiveYouTubeTab();
          const config = await getConfig();
          sendResponse({ ...result, config });
          break;
        }
        case "DISMISS_LOCAL": {
          const ts = Number(message.updatedAt || Date.now());
          await chrome.storage.local.set({ dismissedUpdatedAt: ts });
          sendResponse({ ok: true });
          break;
        }
        case "CLEAR_REMOTE": {
          const now = Date.now();
          await chrome.storage.local.set({ dismissedUpdatedAt: now });
          sendResponse(await pushSession({ cleared: true, updatedAt: now }));
          break;
        }
        default:
          sendResponse({ ok: false, reason: "unknown message" });
      }
    } catch (err) {
      sendResponse({ ok: false, reason: err?.message || "internal error" });
    }
  })();
  return true;
});
