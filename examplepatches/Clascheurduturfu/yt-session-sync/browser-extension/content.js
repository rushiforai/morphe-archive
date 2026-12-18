"use strict";

(() => {
  // Clean up any previous content script instance if extension was reloaded in-place.
  if (typeof window.__ytSessionSyncCleanup === "function") {
    try { window.__ytSessionSyncCleanup(); } catch {}
  }

  const PUSH_INTERVAL_MS = 10000;
  const PULL_COOLDOWN_MS = 6000;
  const MIN_POS_SEC = 3;
  const MIN_REMAINING_SEC = 15;
  const HOST_ID = "yt-session-sync-host";

  let lastPushTime = 0;
  let lastPushedKey = "";
  let lastPullTime = 0;
  let boundVideo = null;
  let currentCardUpdatedAt = 0;

  function getWatchParams() {
    if (location.pathname !== "/watch") return null;
    const params = new URLSearchParams(location.search);
    const videoId = params.get("v") || "";
    if (!/^[A-Za-z0-9_-]{11}$/.test(videoId)) return null;
    return {
      videoId,
      playlistId: params.get("list") || ""
    };
  }

  function isAdPlaying() {
    const player = document.querySelector("#movie_player");
    return Boolean(player && player.classList.contains("ad-showing"));
  }

  function isLiveVideo(video) {
    if (!video || !Number.isFinite(video.duration) || video.duration <= 0) return true;
    return Boolean(document.querySelector("#movie_player.ytp-live"));
  }

  function getVideoTitle() {
    const h1 = document.querySelector("ytd-watch-metadata h1 yt-formatted-string, h1.ytd-video-primary-info-renderer");
    return (h1?.textContent || document.title || "").replace(/\s*-\s*YouTube\s*$/, "").trim();
  }

  function formatSeconds(totalSec) {
    const s = Math.max(0, Math.floor(totalSec || 0));
    const h = Math.floor(s / 3600);
    const m = Math.floor((s % 3600) / 60);
    const sec = s % 60;
    const pad = (n) => String(n).padStart(2, "0");
    return h > 0 ? `${h}:${pad(m)}:${pad(sec)}` : `${m}:${pad(sec)}`;
  }

  async function pushCurrentProgress(force = false) {
    const wp = getWatchParams();
    if (!wp) return;
    if (isAdPlaying()) return;
    const video = document.querySelector("video.html5-main-video");
    if (!video) return;

    const pos = video.currentTime;
    const dur = video.duration;
    if (!Number.isFinite(pos) || pos < MIN_POS_SEC) return;

    const live = isLiveVideo(video);
    if (!live && Number.isFinite(dur) && dur > 0 && dur - pos < MIN_REMAINING_SEC) {
      return;
    }

    const now = Date.now();
    const posMs = Math.floor(pos * 1000);
    const bucketKey = `${wp.videoId}:${Math.floor(pos / 2)}`;
    if (!force && (now - lastPushTime < PUSH_INTERVAL_MS || bucketKey === lastPushedKey)) {
      return;
    }

    lastPushTime = now;
    lastPushedKey = bucketKey;

    try {
      await chrome.runtime.sendMessage({
        type: "PUSH_SESSION",
        payload: {
          video: wp.videoId,
          position: posMs,
          kind: live ? "LIVE" : "VIDEO",
          playlist: wp.playlistId,
          keptQueue: false,
          title: getVideoTitle() || wp.videoId,
          duration: Number.isFinite(dur) && dur > 0 ? Math.floor(dur * 1000) : 0,
          updatedAt: now
        }
      });
    } catch {
      // Extension context may be invalidated during reload.
    }
  }

  function removeCard() {
    currentCardUpdatedAt = 0;
    const existing = document.getElementById(HOST_ID);
    if (existing) existing.remove();
  }

  function renderCard(session) {
    if (!session || session.cleared || !session.video) {
      removeCard();
      return;
    }
    if (currentCardUpdatedAt === session.updatedAt && document.getElementById(HOST_ID)) {
      return;
    }
    currentCardUpdatedAt = session.updatedAt || Date.now();

    requestAnimationFrame(() => {
      let host = document.getElementById(HOST_ID);
      if (host) host.remove();

      host = document.createElement("div");
      host.id = HOST_ID;
      host.style.cssText = "position:fixed;left:20px;bottom:20px;z-index:2147483640;";
      const shadow = host.attachShadow({ mode: "open" });

      const posSec = Math.floor((session.position || 0) / 1000);
      const durSec = Math.floor((session.duration || 0) / 1000);
      const pct = durSec > 0 ? Math.min(100, Math.max(2, Math.round((posSec / durSec) * 100))) : 0;
      const thumbUrl = `https://i.ytimg.com/vi/${encodeURIComponent(session.video)}/mqdefault.jpg`;
      const deviceLabel = session.device ? ` · ${session.device}` : "";
      const titleText = session.title || session.video;

      const style = document.createElement("style");
      style.textContent = `
        .card {
          font-family: "Roboto", system-ui, -apple-system, sans-serif;
          background: rgba(18, 18, 18, 0.96);
          color: #f1f1f1;
          border: 1px solid rgba(255, 255, 255, 0.14);
          border-radius: 14px;
          box-shadow: 0 12px 32px rgba(0, 0, 0, 0.55);
          width: 340px;
          overflow: hidden;
          backdrop-filter: blur(12px);
          animation: slideUp 0.18s ease-out;
        }
        @keyframes slideUp {
          from { opacity: 0; transform: translateY(10px); }
          to { opacity: 1; transform: translateY(0); }
        }
        .top {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 8px 12px 4px;
          font-size: 11px;
          color: #aaaaaa;
          letter-spacing: 0.02em;
        }
        .badge {
          display: inline-flex;
          align-items: center;
          gap: 6px;
          font-weight: 600;
          color: #f1f1f1;
        }
        .dot {
          width: 7px;
          height: 7px;
          border-radius: 50%;
          background: #ff0033;
        }
        .close {
          background: none;
          border: none;
          color: #aaa;
          font-size: 16px;
          cursor: pointer;
          padding: 2px 6px;
          border-radius: 6px;
        }
        .close:hover { background: rgba(255, 255, 255, 0.1); color: #fff; }
        .body {
          display: flex;
          gap: 10px;
          padding: 6px 12px 12px;
          align-items: center;
        }
        .thumb-wrap {
          position: relative;
          width: 112px;
          height: 63px;
          border-radius: 8px;
          overflow: hidden;
          flex-shrink: 0;
          background: #000;
        }
        .thumb {
          width: 100%;
          height: 100%;
          object-fit: cover;
          display: block;
        }
        .time-pill {
          position: absolute;
          right: 4px;
          bottom: 5px;
          background: rgba(0, 0, 0, 0.82);
          color: #fff;
          font-size: 10px;
          font-weight: 600;
          padding: 1px 4px;
          border-radius: 4px;
        }
        .prog-bg {
          position: absolute;
          left: 0; right: 0; bottom: 0;
          height: 3px;
          background: rgba(255, 255, 255, 0.25);
        }
        .prog-fg {
          height: 100%;
          background: #ff0033;
        }
        .meta {
          min-width: 0;
          flex: 1;
          display: flex;
          flex-direction: column;
          gap: 8px;
        }
        .title {
          font-size: 13px;
          font-weight: 500;
          line-height: 1.3;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
          overflow: hidden;
        }
        .actions {
          display: flex;
          gap: 6px;
        }
        .btn-resume {
          background: #ff0033;
          color: #fff;
          border: none;
          border-radius: 18px;
          padding: 5px 12px;
          font-size: 12px;
          font-weight: 600;
          cursor: pointer;
        }
        .btn-resume:hover { background: #e0002d; }
        .btn-clear {
          background: rgba(255, 255, 255, 0.1);
          color: #ccc;
          border: none;
          border-radius: 18px;
          padding: 5px 10px;
          font-size: 11px;
          cursor: pointer;
        }
        .btn-clear:hover { background: rgba(255, 255, 255, 0.18); color: #fff; }
      `;

      const card = document.createElement("div");
      card.className = "card";

      const top = document.createElement("div");
      top.className = "top";
      const badge = document.createElement("span");
      badge.className = "badge";
      const dot = document.createElement("span");
      dot.className = "dot";
      badge.appendChild(dot);
      badge.appendChild(document.createTextNode(`Continue watching${deviceLabel}`));
      const closeBtn = document.createElement("button");
      closeBtn.className = "close";
      closeBtn.textContent = "×";
      closeBtn.title = "Hide on this browser";
      top.appendChild(badge);
      top.appendChild(closeBtn);

      const body = document.createElement("div");
      body.className = "body";

      const thumbWrap = document.createElement("div");
      thumbWrap.className = "thumb-wrap";
      const img = document.createElement("img");
      img.className = "thumb";
      img.src = thumbUrl;
      img.alt = "";
      thumbWrap.appendChild(img);
      const pill = document.createElement("span");
      pill.className = "time-pill";
      pill.textContent = formatSeconds(posSec);
      thumbWrap.appendChild(pill);
      if (pct > 0) {
        const bg = document.createElement("div");
        bg.className = "prog-bg";
        const fg = document.createElement("div");
        fg.className = "prog-fg";
        fg.style.width = `${pct}%`;
        bg.appendChild(fg);
        thumbWrap.appendChild(bg);
      }

      const meta = document.createElement("div");
      meta.className = "meta";
      const title = document.createElement("div");
      title.className = "title";
      title.textContent = titleText;
      title.title = titleText;

      const actions = document.createElement("div");
      actions.className = "actions";
      const resumeBtn = document.createElement("button");
      resumeBtn.className = "btn-resume";
      resumeBtn.textContent = `▶ Resume ${formatSeconds(posSec)}`;
      const clearBtn = document.createElement("button");
      clearBtn.className = "btn-clear";
      clearBtn.textContent = "Clear";
      clearBtn.title = "Clear synced session on all devices";
      actions.appendChild(resumeBtn);
      actions.appendChild(clearBtn);

      meta.appendChild(title);
      meta.appendChild(actions);
      body.appendChild(thumbWrap);
      body.appendChild(meta);

      card.appendChild(top);
      card.appendChild(body);
      shadow.appendChild(style);
      shadow.appendChild(card);

      resumeBtn.addEventListener("click", async () => {
        removeCard();
        await chrome.runtime.sendMessage({
          type: "DISMISS_LOCAL",
          updatedAt: session.updatedAt || Date.now()
        }).catch(() => {});
        const url = new URL("https://www.youtube.com/watch");
        url.searchParams.set("v", session.video);
        if (session.playlist) url.searchParams.set("list", session.playlist);
        if (posSec > 0) url.searchParams.set("t", `${posSec}s`);
        location.href = url.toString();
      });

      closeBtn.addEventListener("click", async () => {
        removeCard();
        await chrome.runtime.sendMessage({
          type: "DISMISS_LOCAL",
          updatedAt: session.updatedAt || Date.now()
        }).catch(() => {});
      });

      clearBtn.addEventListener("click", async () => {
        removeCard();
        await chrome.runtime.sendMessage({ type: "CLEAR_REMOTE" }).catch(() => {});
      });

      document.documentElement.appendChild(host);
    });
  }

  async function pullAndMaybeShow(force = false) {
    const now = Date.now();
    if (!force && now - lastPullTime < PULL_COOLDOWN_MS) return;
    lastPullTime = now;

    // Do not interrupt an actively playing watch page.
    const wp = getWatchParams();
    const video = document.querySelector("video.html5-main-video");
    if (wp && video && !video.paused) return;

    try {
      const resp = await chrome.runtime.sendMessage({ type: "PULL_SESSION" });
      if (!resp?.ok || !resp.session || resp.session.cleared || !resp.session.video) {
        removeCard();
        return;
      }
      const s = resp.session;
      const cfg = resp.config || {};
      const remTs = Number(s.updatedAt || 0);
      if (remTs <= Number(cfg.dismissedUpdatedAt || 0)) return;
      if (wp && wp.videoId === s.video) {
        removeCard();
        return;
      }
      const isFromOtherDevice = s.device && cfg.deviceName && s.device !== cfg.deviceName;
      const isNewer = remTs > Number(cfg.localUpdatedAt || 0);
      if (isNewer || (!wp && isFromOtherDevice)) {
        renderCard(s);
      }
    } catch {
      // Ignore transient errors.
    }
  }

  const onVideoPause = () => {
    pushCurrentProgress(true);
  };
  const onVideoPlay = () => {
    const wp = getWatchParams();
    if (wp) removeCard();
  };

  function bindVideoElement() {
    const video = document.querySelector("video.html5-main-video");
    if (!video || video === boundVideo) return;
    if (boundVideo) {
      boundVideo.removeEventListener("pause", onVideoPause);
      boundVideo.removeEventListener("play", onVideoPlay);
    }
    boundVideo = video;
    video.addEventListener("pause", onVideoPause);
    video.addEventListener("play", onVideoPlay);
  }

  const pollTimer = setInterval(() => {
    bindVideoElement();
    const video = document.querySelector("video.html5-main-video");
    if (video && !video.paused) {
      pushCurrentProgress(false);
    }
  }, 5000);

  const onNavStart = () => { pushCurrentProgress(true); };
  const onNavFinish = () => {
    bindVideoElement();
    const wp = getWatchParams();
    if (wp) {
      removeCard();
    } else {
      pullAndMaybeShow(false);
    }
  };
  const onVisChange = () => {
    if (document.visibilityState === "hidden") {
      pushCurrentProgress(true);
    } else if (document.visibilityState === "visible") {
      pullAndMaybeShow(false);
    }
  };
  const onPageHide = () => { pushCurrentProgress(true); };

  window.addEventListener("yt-navigate-start", onNavStart);
  window.addEventListener("yt-navigate-finish", onNavFinish);
  document.addEventListener("visibilitychange", onVisChange);
  window.addEventListener("pagehide", onPageHide);

  window.__ytSessionSyncCleanup = () => {
    clearInterval(pollTimer);
    if (boundVideo) {
      boundVideo.removeEventListener("pause", onVideoPause);
      boundVideo.removeEventListener("play", onVideoPlay);
      boundVideo = null;
    }
    window.removeEventListener("yt-navigate-start", onNavStart);
    window.removeEventListener("yt-navigate-finish", onNavFinish);
    document.removeEventListener("visibilitychange", onVisChange);
    window.removeEventListener("pagehide", onPageHide);
  };

  bindVideoElement();
  const initialVideo = document.querySelector("video.html5-main-video");
  if (initialVideo && !initialVideo.paused) {
    pushCurrentProgress(false);
  }
  pullAndMaybeShow(true);
})();
