/* Live status for the BlazeFTL mirror source.
 *
 * Same job as hoodles-status.js, for the other mirror. The site is static, so whether his patches can
 * be added is asked of GitLab when the page loads instead of being written into the HTML. The file
 * checked is the one Morphe's one-tap add link resolves to: patches-bundle.json at the root of the
 * mirror project, which the sync job writes only after it has downloaded his bundle into the same
 * repository and hashed it.
 *
 * GitLab's raw URLs send no CORS headers; its API does, so the same file is read through the API.
 *
 *   live     the metadata resolves, so the add link works and the button keeps its href
 *   pending  404, so the metadata is missing and the button loses its href
 *   unknown  network failure or an unexpected answer: the page says it could not check
 *
 * The markup ships with the live href, so the button works with JavaScript off; the script only
 * takes it away when the metadata is actually gone.
 */
(function () {
  "use strict";

  var API =
    "https://gitlab.com/api/v4/projects/XiONDiGiTaL%2Fblazeftl-morphe-patches/repository/files/" +
    "patches-bundle.json/raw?ref=main";
  var PROJECT = "https://gitlab.com/XiONDiGiTaL/blazeftl-morphe-patches";

  function each(selector, fn) {
    Array.prototype.forEach.call(document.querySelectorAll(selector), fn);
  }

  function setText(selector, value) {
    each(selector, function (el) {
      el.textContent = value;
    });
  }

  function render(state, data) {
    var live = state === "live";
    var version = live && data && data.version ? String(data.version) : "";

    setText(
      "[data-blazeftl-note]",
      live
        ? "The add link resolves" +
            (version ? ", v" + version : "") +
            ", so his patches can be added as their own source." +
            (data && data.sha256
              ? " SHA-256 " + data.sha256 + "."
              : " The SHA-256 sits beside the bundle in the mirror.")
        : state === "pending"
          ? "The mirror metadata returned 404, so the one-tap link cannot resolve right now."
          : "GitLab did not answer, so this is not a status: open " +
            PROJECT +
            " to see whether the metadata is there."
    );

    each("[data-blazeftl-add]", function (el) {
      if (live) {
        el.removeAttribute("aria-disabled");
        el.classList.remove("is-disabled");
      } else {
        el.removeAttribute("href");
        el.setAttribute("aria-disabled", "true");
        el.classList.add("is-disabled");
      }
    });
  }

  if (!window.fetch) {
    render("unknown");
    return;
  }

  var controller = window.AbortController ? new AbortController() : null;
  var timer = controller
    ? setTimeout(function () {
        controller.abort();
      }, 8000)
    : null;

  fetch(API, { cache: "no-store", signal: controller ? controller.signal : undefined })
    .then(function (response) {
      if (timer) clearTimeout(timer);
      if (response.status === 200) {
        return response.json().then(
          function (data) {
            render("live", data);
          },
          function () {
            render("unknown");
          }
        );
      }
      render(response.status === 404 ? "pending" : "unknown");
    })
    .catch(function () {
      if (timer) clearTimeout(timer);
      render("unknown");
    });
})();
