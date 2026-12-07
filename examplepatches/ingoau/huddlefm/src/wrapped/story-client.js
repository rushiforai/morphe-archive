// The story player: progress, tap/hold/keys navigation, and copying or saving each page as a PNG.
// Runs after fit.js and modern-screenshot in the same self-contained page.
(() => {
  const frame = document.querySelector(".frame");
  const slides = [...frame.querySelectorAll(":scope > .slide")]; // not the share card's own page
  const prog = frame.querySelector(".prog");
  slides.forEach(() => {
    const s = document.createElement("span");
    s.appendChild(document.createElement("i"));
    prog.appendChild(s);
  });
  const fills = [...prog.querySelectorAll("i")];
  const pauseBtn = frame.querySelector(".pause");
  const live = frame.querySelector("[aria-live]");
  let i = 0,
    elapsed = 0,
    paused = false,
    last = performance.now();
  const params = new URLSearchParams(location.hash.slice(1));
  const still = params.has("still");
  if (still) frame.classList.add("still");
  function show(n) {
    n = Math.max(0, Math.min(slides.length - 1, n));
    slides[i].classList.remove("on");
    i = n;
    elapsed = 0;
    void slides[i].offsetWidth;
    slides[i].classList.add("on");
    fills.forEach((f, k) => (f.style.width = k < i ? "100%" : "0"));
    frame.style.setProperty(
      "--paper",
      getComputedStyle(slides[i]).getPropertyValue("--bg"),
    );
    live.textContent = `${i + 1} of ${slides.length}: ${slides[i].dataset.label}`;
  }
  function setPaused(p) {
    paused = p;
    pauseBtn.setAttribute("aria-label", p ? "Play" : "Pause");
    pauseBtn.innerHTML = p
      ? '<svg viewBox="0 0 20 20"><path d="M5 3l12 7-12 7z"/></svg>'
      : '<svg viewBox="0 0 20 20"><path d="M4 3h4v14H4zM12 3h4v14h-4z"/></svg>';
  }
  function tick(now) {
    const dt = now - last;
    last = now;
    if (!paused && !still) {
      elapsed += dt;
      const d = +slides[i].dataset.d;
      if (d > 0) {
        fills[i].style.width = Math.min(100, (elapsed / d) * 100) + "%";
        if (elapsed >= d && i < slides.length - 1) show(i + 1);
      }
    }
    requestAnimationFrame(tick);
  }
  let holdTimer = null,
    held = false;
  frame.addEventListener("pointerdown", (e) => {
    if (e.target.closest("a,button")) return;
    held = false;
    holdTimer = setTimeout(() => {
      held = true;
      paused = true;
    }, 220);
  });
  frame.addEventListener("pointerup", (e) => {
    if (e.target.closest("a,button")) return;
    clearTimeout(holdTimer);
    if (held) {
      held = false;
      paused = pauseBtn.getAttribute("aria-label") === "Play";
      return;
    }
    const r = frame.getBoundingClientRect();
    e.clientX - r.left < r.width / 3 ? show(i - 1) : show(i + 1);
  });
  frame.addEventListener("pointercancel", () => {
    clearTimeout(holdTimer);
    if (held) {
      held = false;
      paused = pauseBtn.getAttribute("aria-label") === "Play";
    }
  });
  pauseBtn.addEventListener("click", () => setPaused(!paused));
  document.addEventListener("keydown", (e) => {
    if (e.key === "ArrowRight") {
      show(i + 1);
      e.preventDefault();
    } else if (e.key === "ArrowLeft") {
      show(i - 1);
      e.preventDefault();
    } else if (e.key === " " && !e.target.closest("a,button")) {
      setPaused(!paused);
      e.preventDefault();
    }
  });
  const toast = frame.querySelector(".toast");
  function say(t) {
    toast.textContent = t;
    toast.classList.add("show");
    clearTimeout(say.t);
    say.t = setTimeout(() => toast.classList.remove("show"), 2200);
  }
  // The share card on the last page is the real 1080x1920 card, scaled down to fit.
  const cardBox = frame.querySelector(".card-img");
  function placeCard() {
    if (!cardBox) return;
    const card = cardBox.querySelector(".card");
    const k = Math.min(cardBox.clientHeight / 1920, cardBox.clientWidth / 1080);
    card.style.transform = `scale(${k})`;
    cardBox.style.setProperty("--cw", 1080 * k + "px");
  }
  // Lay the page out again off screen at a fixed 9:16 size (phones aren't 9:16), then draw it at 1080x1920.
  async function pngFor(k) {
    const host = document.createElement("div");
    host.className = "capture";
    const defs = document.querySelector("svg.defs");
    if (defs) host.appendChild(defs.cloneNode(true));
    let node, scale;
    if (slides[k].classList.contains("outro")) {
      node = cardBox.querySelector(".card").cloneNode(true);
      node.style.transform = "none";
      scale = 1;
    } else {
      node = frame.cloneNode(false);
      node.classList.add("still", "export");
      node.style.width = "540px";
      node.style.height = "960px";
      node.appendChild(frame.querySelector(".chrome").cloneNode(true));
      const page = slides[k].cloneNode(true);
      page.classList.add("on");
      node.appendChild(page);
      scale = 2;
    }
    node.classList.add("still");
    host.appendChild(node);
    document.body.appendChild(host);
    try {
      fitAll(node);
      return await modernScreenshot.domToBlob(node, {
        scale,
        type: "image/png",
        filter: (n) =>
          !(
            n.classList &&
            (n.classList.contains("prog") || n.classList.contains("tools"))
          ),
      });
    } finally {
      host.remove();
    }
  }
  function fileName(k) {
    const l = slides[k].dataset.label
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, "-")
      .replace(/^-|-$/g, "");
    return `huddlefm-wrapped-${frame.dataset.who}-${String(k + 1).padStart(2, "0")}-${l}.png`;
  }
  async function copyImg(k) {
    try {
      if (!navigator.clipboard || !window.ClipboardItem)
        throw new Error("no clipboard");
      await navigator.clipboard.write([
        new ClipboardItem({ "image/png": pngFor(k) }),
      ]);
      say("Image copied");
    } catch (e) {
      say("This browser can't copy images. Use Save image.");
    }
  }
  async function saveImg(k) {
    try {
      const b = await pngFor(k);
      const a = document.createElement("a");
      a.href = URL.createObjectURL(b);
      a.download = fileName(k);
      document.body.appendChild(a);
      a.click();
      a.remove();
      setTimeout(() => URL.revokeObjectURL(a.href), 5000);
      say("Image saved");
    } catch (e) {
      say("Couldn't make the image. Try again.");
    }
  }
  frame.addEventListener("click", (e) => {
    const b = e.target.closest("[data-act]");
    if (!b) return;
    const k = i;
    b.dataset.act === "copy" ? copyImg(k) : saveImg(k);
  });
  frame.querySelector("[data-replay]")?.addEventListener("click", () => {
    setPaused(false);
    show(0);
  });
  setPaused(false);
  const parsed = Number(params.get("s") || 1);
  const go = Number.isFinite(parsed) ? Math.trunc(parsed) - 1 : 0;
  document.fonts.ready.then(() => {
    fitAll(frame);
    placeCard();
    slides[0].classList.add("on");
    show(go);
    requestAnimationFrame((t) => {
      last = t;
      tick(t);
    });
  });
  addEventListener("resize", () => {
    fitAll(frame);
    placeCard();
  });
})();
