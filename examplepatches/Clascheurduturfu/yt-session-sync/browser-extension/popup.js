"use strict";

function formatSeconds(totalSec) {
  const s = Math.max(0, Math.floor(totalSec || 0));
  const h = Math.floor(s / 3600);
  const m = Math.floor((s % 3600) / 60);
  const sec = s % 60;
  const pad = (n) => String(n).padStart(2, "0");
  return h > 0 ? `${h}:${pad(m)}:${pad(sec)}` : `${m}:${pad(sec)}`;
}

let latestSession = null;

function renderRemote(session) {
  latestSession = session;
  const titleEl = document.getElementById("remoteTitle");
  const metaEl = document.getElementById("remoteMeta");
  const resumeBtn = document.getElementById("resumeBtn");

  if (!session || session.cleared || !session.video) {
    titleEl.textContent = "No active synced video";
    metaEl.textContent = session?.cleared
      ? `Cleared by ${session.device || "remote"}`
      : "Watch a video on any synced device to populate.";
    resumeBtn.style.display = "none";
    return;
  }

  const posSec = Math.floor((session.position || 0) / 1000);
  titleEl.textContent = session.title || session.video;
  const when = session.updatedAt ? new Date(session.updatedAt).toLocaleTimeString() : "";
  metaEl.textContent = `At ${formatSeconds(posSec)} · from ${session.device || "remote"}${when ? " · " + when : ""}`;
  resumeBtn.textContent = `▶ Open at ${formatSeconds(posSec)}`;
  resumeBtn.style.display = "inline-block";
}

function renderStatus(cfg, note) {
  const parts = [];
  if (note) parts.push(note);
  const authLen = (cfg.syncAuth || "").trim().length;
  parts.push(`Token: ${authLen ? authLen + " chars" : "EMPTY"}`);
  parts.push(`Pull: ${cfg.lastPullStatus || "never"}`);
  parts.push(`Push: ${cfg.lastPushStatus || "never"}`);
  document.getElementById("statusLine").textContent = parts.join(" · ");
}

async function init() {
  const manifest = chrome.runtime.getManifest();
  document.getElementById("verBadge").textContent = `v${manifest.version}`;

  const resp = await chrome.runtime.sendMessage({ type: "GET_CONFIG" });
  const cfg = resp?.config || {};
  document.getElementById("enabledChk").checked = cfg.enabled !== false;
  document.getElementById("syncUrl").value = cfg.syncUrl || "";
  document.getElementById("syncAuth").value = cfg.syncAuth || "";
  document.getElementById("deviceName").value = cfg.deviceName || "pc";

  renderRemote(cfg.lastRemoteSession);
  renderStatus(cfg);

  if (cfg.syncUrl) {
    const pulled = await chrome.runtime.sendMessage({ type: "PULL_SESSION" });
    if (pulled?.config) {
      renderRemote(pulled.session || pulled.config.lastRemoteSession);
      renderStatus(pulled.config);
    }
  }
}

async function saveForm() {
  const syncUrl = document.getElementById("syncUrl").value.trim();
  const syncAuth = document.getElementById("syncAuth").value.trim();
  const deviceName = document.getElementById("deviceName").value.trim() || "pc";
  const enabled = document.getElementById("enabledChk").checked;

  // Request optional host permission for the configured endpoint origin inside the click gesture.
  if (syncUrl) {
    try {
      const origin = new URL(syncUrl).origin + "/*";
      const alreadyGranted = await chrome.permissions.contains({ origins: [origin] });
      if (!alreadyGranted) {
        await chrome.permissions.request({ origins: [origin] });
      }
    } catch {
      // Invalid URL or user declined permission; surface failure on next request.
    }
  }

  await chrome.storage.local.set({ enabled, syncUrl, syncAuth, deviceName });
}

document.getElementById("saveBtn").addEventListener("click", async () => {
  await saveForm();
  const resp = await chrome.runtime.sendMessage({ type: "GET_CONFIG" });
  renderStatus(resp?.config || {}, "Saved!");
});

async function runPull(notePrefix) {
  await saveForm();
  document.getElementById("statusLine").textContent = "Syncing...";
  const resp = await chrome.runtime.sendMessage({ type: "PULL_SESSION" });
  if (resp?.config) {
    renderRemote(resp.session);
    renderStatus(resp.config, resp.ok ? null : `${notePrefix}: ${resp.reason}`);
  }
}

document.getElementById("testBtn").addEventListener("click", () => runPull("Test"));
document.getElementById("pullBtn").addEventListener("click", () => runPull("Pull"));
document.getElementById("pushNowBtn").addEventListener("click", async () => {
  await saveForm();
  document.getElementById("statusLine").textContent = "Pushing active tab...";
  const resp = await chrome.runtime.sendMessage({ type: "PUSH_ACTIVE_TAB" });
  if (resp?.config) {
    renderRemote(resp.session || resp.config.lastRemoteSession);
    renderStatus(resp.config, resp.ok ? "Pushed!" : `Push failed: ${resp.reason}`);
  }
});

document.getElementById("resumeBtn").addEventListener("click", async () => {
  if (!latestSession?.video) return;
  const posSec = Math.floor((latestSession.position || 0) / 1000);
  const url = new URL("https://www.youtube.com/watch");
  url.searchParams.set("v", latestSession.video);
  if (latestSession.playlist) url.searchParams.set("list", latestSession.playlist);
  if (posSec > 0) url.searchParams.set("t", `${posSec}s`);
  await chrome.tabs.create({ url: url.toString() });
});

init();
