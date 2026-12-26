/* PatchLab Obsidian Advanced Pre-Boot (runs before app.js) */
(function () {
  "use strict";
  window.__patchlabBootStart = performance.now();
  window.__patchlabErrors = [];
  window.__patchlabConsoleErrors = [];

  var nativeInfo = null;
  try {
    if (window.PatchLabNative && typeof window.PatchLabNative.getEnvironmentInfo === "function") {
      var parsed = JSON.parse(window.PatchLabNative.getEnvironmentInfo());
      if (parsed && parsed.ok) nativeInfo = parsed.data;
    }
  } catch (e) {}

  window.__patchlabInitInfo = nativeInfo || { compiledFeatures: {}, prefs: {} };
  var compiled = (window.__patchlabInitInfo.compiledFeatures) || {};
  var prefs = (window.__patchlabInitInfo.prefs) || {};

  // 1. Pre-paint AMOLED & Hide Commercial Promotions before first paint
  if (compiled.custom_amoled_theme && prefs.amoled_theme_enabled !== false) {
    document.documentElement.classList.add("patchlab-amoled");
  }
  if (compiled.hide_commercial_promotions && prefs.hide_promos_enabled !== false) {
    document.documentElement.classList.add("patchlab-hide-promos");
  }

  // 2. Force Tablet Layout: wrap matchMedia("(min-width: 600px) and (min-height: 600px)") before app.js reads it!
  if (compiled.force_tablet_layout && prefs.force_tablet_enabled === true && typeof window.matchMedia === "function") {
    var origMatchMedia = window.matchMedia.bind(window);
    window.__patchlabOrigMatchMedia = origMatchMedia;
    window.matchMedia = function (query) {
      var mql = origMatchMedia(query);
      if (typeof query === "string" && query.indexOf("min-width: 600px") !== -1 && query.indexOf("min-height: 600px") !== -1) {
        return {
          matches: true,
          media: query,
          onchange: null,
          addEventListener: function () {},
          removeEventListener: function () {},
          addListener: function () {},
          removeListener: function () {},
          dispatchEvent: function () { return false; }
        };
      }
      return mql;
    };
  }

  // 3. Advanced WebView Controls: capture redacted runtime errors without weakening CSP/TLS
  function redact(s) {
    return String(s || "")
      .replace(/(Bearer\s+)[A-Za-z0-9._\-]{8,}/gi, "$1[REDACTED]")
      .replace(/sk-[A-Za-z0-9_\-]{12,}/gi, "[REDACTED_KEY]")
      .replace(/plmcp_[a-f0-9]{16,}/gi, "[REDACTED_MCP]");
  }
  window.addEventListener("error", function (ev) {
    window.__patchlabErrors.push({ ts: Date.now(), msg: redact(ev.message), src: ev.filename, line: ev.lineno });
    if (window.__patchlabErrors.length > 100) window.__patchlabErrors.shift();
  });
  window.addEventListener("unhandledrejection", function (ev) {
    window.__patchlabErrors.push({ ts: Date.now(), msg: redact(ev.reason) });
    if (window.__patchlabErrors.length > 100) window.__patchlabErrors.shift();
  });
  var origErr = console.error;
  console.error = function () {
    try {
      var parts = Array.prototype.slice.call(arguments).map(redact).join(" ");
      window.__patchlabConsoleErrors.push({ ts: Date.now(), msg: parts.slice(0, 500) });
      if (window.__patchlabConsoleErrors.length > 100) window.__patchlabConsoleErrors.shift();
    } catch (e) {}
    return origErr.apply(console, arguments);
  };
})();
