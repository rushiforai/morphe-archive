import { chromium, webkit, firefox, devices } from "playwright";
import AxeBuilder from "@axe-core/playwright";
import { mkdirSync, writeFileSync, appendFileSync } from "node:fs";
import { join, resolve } from "node:path";
import { callChatJson, resolveLlmConfig } from "./llm-client.mjs";

const BASE_URL = (process.env.BASE_URL ?? "http://127.0.0.1:4173").replace(/\/$/, "");
const RUN_MODE = process.env.RUN_MODE ?? "pr"; // "pr" | "full"
const ENABLE_LLM = (process.env.ENABLE_LLM_EXPLORER ?? "true").toLowerCase() !== "false";
const OUT_DIR = resolve(process.env.OUT_DIR ?? "e2e-cloud/out/web-agent");
const LLM_CONFIG = resolveLlmConfig();

mkdirSync(OUT_DIR, { recursive: true });

const PERSONAS = [
  {
    id: "new-user-phone-light",
    browser: "chromium",
    deviceName: "Pixel 7",
    locale: "en-US",
    colorScheme: "light",
    dir: "ltr",
    fontScalePx: null,
    reducedMotion: "no-preference",
    degradedNetwork: false,
    modes: ["pr", "full"],
    goal:
      "Check whether Google Photonest preserves unlimited Pixel backup out of the box, filter patches by Ultimate Opt-In (6), search for Storage Rescue, and locate the Morphe Manager Add Source link.",
  },
  {
    id: "power-user-desktop-dark",
    browser: "chromium",
    deviceName: "Desktop Chrome",
    viewport: { width: 1440, height: 900 },
    locale: "en-US",
    colorScheme: "dark",
    dir: "ltr",
    fontScalePx: null,
    reducedMotion: "no-preference",
    degradedNetwork: false,
    modes: ["pr", "full"],
    goal:
      "Test the interactive Full-Speed Network v2 simulator, inspect the live Android 10 emulator screenshot lightbox or architecture poster modal, and verify SHA256SUMS verification instructions.",
  },
  {
    id: "a11y-largetext-keyboard",
    browser: "webkit",
    deviceName: "iPhone SE",
    locale: "en-US",
    colorScheme: "dark",
    dir: "ltr",
    fontScalePx: 32,
    reducedMotion: "reduce",
    degradedNetwork: false,
    modes: ["pr", "full"],
    goal:
      "Test the Google Photonest showcase with 200% root font scaling on a 375px screen, verify zero horizontal overflow, check tablist keyboard navigation, and verify lightbox focus capture and restoration.",
  },
  {
    id: "rtl-flaky-network",
    browser: "chromium",
    deviceName: "iPhone 13",
    locale: "ar-SA",
    colorScheme: "dark",
    dir: "rtl",
    fontScalePx: null,
    reducedMotion: "no-preference",
    degradedNetwork: true,
    modes: ["pr", "full"],
    goal:
      "Open Google Photonest in RTL mode while patches-bundle.json fetch fails, verify fallback metadata stays usable without JS errors or overflow, then recover and test back/forward section navigation.",
  },
  {
    id: "firefox-desktop-light",
    browser: "firefox",
    deviceName: "Desktop Firefox",
    viewport: { width: 1280, height: 800 },
    locale: "fr-FR",
    colorScheme: "light",
    dir: "ltr",
    fontScalePx: null,
    reducedMotion: "no-preference",
    degradedNetwork: false,
    modes: ["full"],
    goal:
      "Explore the 22-patch catalog in Firefox with French locale and light OS preference, test search empty state and group filters, and verify the Full-Speed Network v2 simulator.",
  },
  {
    id: "ipad-tablet-dark",
    browser: "webkit",
    deviceName: "iPad (gen 7)",
    locale: "ja-JP",
    colorScheme: "dark",
    dir: "ltr",
    fontScalePx: null,
    reducedMotion: "no-preference",
    degradedNetwork: false,
    modes: ["full"],
    goal:
      "Verify responsive layout at tablet width in WebKit, open an emulator screenshot in the lightbox, and verify install & footer links.",
  },
];

function browserLauncher(name) {
  if (name === "webkit") return webkit;
  if (name === "firefox") return firefox;
  return chromium;
}

async function captureDomSnapshot(page) {
  return await page.evaluate(() => {
    const interactiveSelector = [
      "a[href]",
      "button",
      "input",
      "select",
      "textarea",
      "[role='tab']",
      "[role='button']",
      "label",
    ].join(",");

    const elements = [];
    const seen = new Set();
    let idx = 1;
    for (const el of document.querySelectorAll(interactiveSelector)) {
      if (seen.has(el)) continue;
      seen.add(el);
      const rect = el.getBoundingClientRect();
      const style = window.getComputedStyle(el);
      const visible =
        rect.width > 0 &&
        rect.height > 0 &&
        style.display !== "none" &&
        style.visibility !== "hidden" &&
        style.opacity !== "0" &&
        style.pointerEvents !== "none" &&
        !el.classList.contains("skip-link") &&
        !el.closest('[aria-hidden="true"]');
      if (!visible) continue;

      const href = el.getAttribute("href") || null;
      const isExternal = Boolean(href && /^https?:\/\//i.test(href) && !href.startsWith(location.origin));
      const inModal = Boolean(el.closest("#poster-modal, #preview-modal, #lightbox"));
      const ref = `e${idx++}`;
      el.setAttribute("data-qa-ref", ref);
      elements.push({
        ref,
        tag: el.tagName.toLowerCase(),
        id: el.id || null,
        role: el.getAttribute("role") || null,
        type: el.getAttribute("type") || null,
        text: (el.textContent || "").replace(/\s+/g, " ").trim().slice(0, 90),
        ariaLabel: el.getAttribute("aria-label") || null,
        ariaSelected: el.getAttribute("aria-selected") || null,
        ariaExpanded: el.getAttribute("aria-expanded") || null,
        href,
        isExternal,
        inModal,
        placeholder: el.getAttribute("placeholder") || null,
        rect: {
          x: Math.round(rect.x),
          y: Math.round(rect.y),
          w: Math.round(rect.width),
          h: Math.round(rect.height),
        },
      });
      if (elements.length >= 65) break;
    }

    const imgs = Array.from(document.querySelectorAll("img"));
    const brokenImages = imgs
      .filter((i) => {
        const src = (i.getAttribute("src") || "").trim();
        const st = window.getComputedStyle(i);
        const r = i.getBoundingClientRect();
        const visible = st.display !== "none" && st.visibility !== "hidden" && r.width > 0 && r.height > 0;
        if (!visible && !src) return false;
        if (src.startsWith("https://img.shields.io")) return false;
        return i.complete && i.naturalWidth === 0;
      })
      .map((i) => i.getAttribute("src"));

    return {
      url: location.href,
      title: document.title,
      theme: document.documentElement.getAttribute("data-theme"),
      dir: document.documentElement.dir || "ltr",
      scrollWidth: document.documentElement.scrollWidth,
      innerWidth: window.innerWidth,
      horizontalOverflow: document.documentElement.scrollWidth > window.innerWidth + 1,
      scrollY: Math.round(window.scrollY),
      patchCardsCount: document.querySelectorAll("#patch-grid article.patch-card").length,
      simStateText: document.getElementById("sim-state")?.textContent?.trim() || "",
      modalHidden: document.getElementById("lightbox")?.getAttribute("aria-hidden") || "",
      brokenImages,
      elements,
    };
  });
}

async function ensureOnSiteOrigin(page, persona, log, reason) {
  const cur = page.url();
  if (!cur.startsWith(BASE_URL)) {
    log({ event: "off_origin_recovery", reason, from: cur, to: BASE_URL });
    await page.goto(BASE_URL.replace(/\/?$/, "/"), { waitUntil: "domcontentloaded", timeout: 30_000 });
    await page.waitForTimeout(300);
    if (persona.dir === "rtl") {
      await page.evaluate(() => {
        document.documentElement.dir = "rtl";
        document.documentElement.lang = "ar";
      });
    }
    if (persona.fontScalePx) {
      await page.evaluate((px) => {
        document.documentElement.style.fontSize = `${px}px`;
      }, persona.fontScalePx);
    }
  }
}

async function runUxAndA11yChecks(page, persona, logFn) {
  const checks = [];
  const findings = [];

  // 1. Axe-core WCAG 2.0 / 2.1 A+AA check
  let axeSummary = { violations: [], passesCount: 0, error: null };
  try {
    const results = await new AxeBuilder({ page })
      .withTags(["wcag2a", "wcag2aa", "wcag21a", "wcag21aa"])
      .analyze();
    axeSummary = {
      passesCount: results.passes.length,
      violations: results.violations.map((v) => ({
        id: v.id,
        impact: v.impact,
        help: v.help,
        helpUrl: v.helpUrl,
        nodesCount: v.nodes.length,
        targets: v.nodes.slice(0, 3).map((n) => n.target.join(" ")),
      })),
      error: null,
    };
    for (const v of axeSummary.violations) {
      findings.push({
        source: "axe-core",
        severity: v.impact === "critical" || v.impact === "serious" ? "high" : "medium",
        category: "accessibility",
        title: `WCAG ${v.impact || "moderate"} violation: ${v.id} (${v.nodesCount} node(s))`,
        details: `${v.help} — targets: ${v.targets.join(", ")}`,
      });
    }
    checks.push({ name: "axe_wcag_audit", ok: true, detail: `${axeSummary.violations.length} violations` });
  } catch (err) {
    axeSummary.error = err?.message || String(err);
    checks.push({ name: "axe_wcag_audit", ok: false, detail: axeSummary.error });
  }

  // 2. Horizontal overflow check
  const overflowInfo = await page.evaluate(() => ({
    scrollWidth: document.documentElement.scrollWidth,
    innerWidth: window.innerWidth,
  }));
  const hasOverflow = overflowInfo.scrollWidth > overflowInfo.innerWidth + 1;
  checks.push({
    name: "no_horizontal_overflow",
    ok: !hasOverflow,
    detail: `scrollWidth=${overflowInfo.scrollWidth}, innerWidth=${overflowInfo.innerWidth}`,
  });
  if (hasOverflow) {
    findings.push({
      source: "experience-probe",
      severity: "high",
      category: "layout",
      title: "Horizontal layout overflow",
      details: `scrollWidth (${overflowInfo.scrollWidth}px) exceeds viewport (${overflowInfo.innerWidth}px) on ${persona.deviceName} (fontScalePx=${persona.fontScalePx || "default"}, dir=${persona.dir})`,
    });
  }

  // 3. Touch target minimum size (WCAG 2.2 AA >= 24x24) on mobile/tablet
  const isTouchDevice = Boolean(persona.deviceName && !persona.deviceName.startsWith("Desktop"));
  if (isTouchDevice) {
    const undersized = await page.evaluate(() => {
      const els = document.querySelectorAll("a[href], button, input[type='checkbox']");
      const bad = [];
      for (const el of els) {
        const style = window.getComputedStyle(el);
        const r = el.getBoundingClientRect();
        if (r.width === 0 || r.height === 0 || style.display === "none" || style.visibility === "hidden") continue;
        if (el.classList.contains("skip-link")) continue;
        if (r.width < 24 || r.height < 24) {
          bad.push({
            id: el.id || null,
            tag: el.tagName.toLowerCase(),
            text: (el.textContent || "").trim().slice(0, 40),
            w: Math.round(r.width),
            h: Math.round(r.height),
          });
        }
      }
      return bad;
    });
    checks.push({
      name: "mobile_touch_target_size_24px",
      ok: undersized.length === 0,
      detail: undersized.length ? JSON.stringify(undersized.slice(0, 5)) : "all >= 24x24px",
    });
    if (undersized.length > 0) {
      findings.push({
        source: "experience-probe",
        severity: "medium",
        category: "accessibility",
        title: `Small touch targets (<24x24px) on ${persona.deviceName}`,
        details: `${undersized.length} interactive control(s) smaller than 24x24px: ${JSON.stringify(undersized.slice(0, 4))}`,
      });
    }
  }

  // 4. Light-theme OS respect & theme toggle persistence across reload
  if (persona.colorScheme === "light") {
    const initialTheme = await page.getAttribute("html", "data-theme");
    if (initialTheme !== "light") {
      findings.push({
        source: "experience-probe",
        severity: "medium",
        category: "theming",
        title: "OS light color-scheme preference ignored on initial load",
        details: `Browser prefers-color-scheme=light, but <html data-theme="${initialTheme}"> hardcoded dark on first load.`,
      });
    }
    try {
      if (initialTheme !== "light") {
        await page.locator("#theme-toggle").click();
      }
      const toggledTheme = await page.getAttribute("html", "data-theme");
      await page.reload({ waitUntil: "domcontentloaded" });
      if (persona.dir === "rtl") {
        await page.evaluate(() => { document.documentElement.dir = "rtl"; });
      }
      const afterReloadTheme = await page.getAttribute("html", "data-theme");
      const persisted = toggledTheme === "light" && afterReloadTheme === "light";
      checks.push({
        name: "theme_toggle_persists_across_reload",
        ok: persisted,
        detail: `beforeReload=${toggledTheme}, afterReload=${afterReloadTheme}`,
      });
      if (!persisted) {
        findings.push({
          source: "experience-probe",
          severity: "medium",
          category: "theming",
          title: "Theme toggle resets on page reload",
          details: `User toggled theme to "${toggledTheme}", reloaded, and site reverted to "${afterReloadTheme}" (no localStorage or prefers-color-scheme persistence).`,
        });
      }
    } catch (err) {
      logFn({ event: "theme_probe_error", error: String(err) });
    }
  }

  // 5. Keyboard tablist ArrowRight navigation + lightbox focus capture/restore
  if (persona.id === "a11y-largetext-keyboard" || persona.id === "power-user-desktop-dark") {
    try {
      const firstTab = page.locator('[role="tablist"] button, [role="tablist"] [role="tab"]').first();
      const secondTab = page.locator('[role="tablist"] button, [role="tablist"] [role="tab"]').nth(1);
      await firstTab.focus();
      await page.keyboard.press("ArrowRight");
      const secondFocused = await secondTab.evaluate((el) => el === document.activeElement);
      checks.push({
        name: "aria_tablist_arrow_navigation",
        ok: secondFocused,
        detail: secondFocused ? "ArrowRight moved focus to second tab" : "ArrowRight did not move focus across role=tablist",
      });
      if (!secondFocused) {
        findings.push({
          source: "experience-probe",
          severity: "medium",
          category: "accessibility",
          title: "WAI-ARIA tablist ignores ArrowRight/ArrowLeft keyboard navigation",
          details: `Filter container uses role="tablist" in docs/site/index.html, so screen-reader and keyboard users expect ArrowRight to move between tabs, but focus stayed on the first button.`,
        });
      }

      const trigger = page.locator("#poster-trigger");
      await trigger.focus();
      await page.keyboard.press("Enter");
      await page.waitForTimeout(150);
      const modalOpen = (await page.locator("#lightbox").getAttribute("aria-hidden")) === "false";
      const focusInsideModal = await page.evaluate(() => {
        const lb = document.getElementById("lightbox");
        return Boolean(lb && document.activeElement && lb.contains(document.activeElement));
      });
      await page.keyboard.press("Escape");
      await page.waitForTimeout(150);
      const modalClosed = (await page.locator("#lightbox").getAttribute("aria-hidden")) === "true";
      const focusRestored = await trigger.evaluate((el) => el === document.activeElement);

      checks.push({
        name: "modal_focus_management",
        ok: modalOpen && focusInsideModal && modalClosed && focusRestored,
        detail: `open=${modalOpen}, focusInside=${focusInsideModal}, closedOnEsc=${modalClosed}, focusRestored=${focusRestored}`,
      });
      if (modalOpen && !focusInsideModal) {
        findings.push({
          source: "experience-probe",
          severity: "high",
          category: "accessibility",
          title: "Lightbox dialog opens without moving focus into the modal",
          details: `#lightbox (role="dialog", aria-modal="true") leaves document.activeElement behind the backdrop on #poster-trigger when opened via keyboard.`,
        });
      }
    } catch (err) {
      logFn({ event: "keyboard_probe_error", error: String(err) });
    }
  }

  // 6. Back/forward hash navigation probe
  if (persona.degradedNetwork) {
    try {
      await page.goto(`${BASE_URL}/#patches`, { waitUntil: "domcontentloaded" });
      await page.goto(`${BASE_URL}/#install`, { waitUntil: "domcontentloaded" });
      await page.goBack({ waitUntil: "domcontentloaded" });
      const backUrl = page.url();
      await page.goForward({ waitUntil: "domcontentloaded" });
      const fwdUrl = page.url();
      const navOk = backUrl.endsWith("#patches") && fwdUrl.endsWith("#install");
      checks.push({
        name: "back_forward_hash_navigation",
        ok: navOk,
        detail: `back=${backUrl}, forward=${fwdUrl}`,
      });
      if (!navOk) {
        findings.push({
          source: "experience-probe",
          severity: "high",
          category: "navigation",
          title: "Browser back/forward navigation failed between showcase sections",
          details: `Expected #patches -> #install roundtrip, got back=${backUrl}, forward=${fwdUrl}`,
        });
      }
    } catch (err) {
      logFn({ event: "back_forward_probe_error", error: String(err) });
    }
  }

  return { checks, findings, axeSummary };
}

async function runFallbackPersonaJourney(page, persona, pDir, log) {
  const steps = [];
  if (persona.id === "new-user-phone-light") {
    steps.push(
      { label: "filter_ultimate", run: () => page.locator('[data-filter="ultimate"]').click() },
      { label: "search_rescue", run: () => page.locator("#patch-search").fill("Storage Rescue") },
      { label: "scroll_install", run: () => page.locator("#install").scrollIntoViewIfNeeded() },
    );
  } else if (persona.id === "power-user-desktop-dark") {
    steps.push(
      { label: "trigger_thermal", run: async () => { await page.locator("#sim-temp").fill("44"); await page.locator("#sim-temp").dispatchEvent("change"); } },
      { label: "open_and_close_poster", run: async () => { await page.locator("#poster-trigger").click(); await page.waitForTimeout(200); await page.locator("#lightbox-close").click(); } },
    );
  } else if (persona.id === "a11y-largetext-keyboard") {
    steps.push(
      { label: "open_mobile_drawer", run: () => page.locator("#nav-toggle").click() },
      { label: "navigate_patches_drawer", run: () => page.locator("#mobile-drawer a[href='#patches']").click() },
      { label: "search_empty_state", run: () => page.locator("#patch-search").fill("nonexistent-xyz") },
      { label: "clear_search", run: () => page.locator("#patch-search").fill("") },
    );
  } else if (persona.id === "rtl-flaky-network") {
    steps.push(
      { label: "inspect_offline_fallback", run: () => page.locator("#download-mpp-btn").scrollIntoViewIfNeeded() },
      { label: "restore_network_reload", run: async () => {
        await page.unroute("**/patches-bundle.json");
        await page.reload({ waitUntil: "domcontentloaded" });
        await page.evaluate(() => { document.documentElement.dir = "rtl"; });
        await page.waitForTimeout(700);
      }},
    );
  } else {
    steps.push(
      { label: "filter_toolkit", run: () => page.locator('[data-filter="toolkit"]').click() },
      { label: "open_shot_lightbox", run: async () => { await page.locator('[data-shot-index="0"]').click(); await page.waitForTimeout(200); await page.locator("#lightbox-close").click(); } },
    );
  }

  let stepNum = 2;
  for (const s of steps) {
    try {
      await s.run();
      await page.waitForTimeout(300);
      await page.screenshot({ path: join(pDir, `step-${stepNum++}.jpg`), type: "jpeg", quality: 65 });
      log({ event: "fallback_journey_step", step: s.label, ok: true });
    } catch (err) {
      log({ event: "fallback_journey_step", step: s.label, ok: false, error: err?.message || String(err) });
    }
  }
}

async function runPersona(persona) {
  const pDir = join(OUT_DIR, persona.id);
  const videoDir = join(pDir, "video");
  mkdirSync(pDir, { recursive: true });
  mkdirSync(videoDir, { recursive: true });

  const actionLogPath = join(pDir, "action-log.jsonl");
  writeFileSync(actionLogPath, "");
  const log = (entry) => appendFileSync(actionLogPath, JSON.stringify({ ts: new Date().toISOString(), ...entry }) + "\n");

  const launcher = browserLauncher(persona.browser);
  const browser = await launcher.launch({ headless: true });

  const descriptor = devices[persona.deviceName] ? { ...devices[persona.deviceName] } : {};
  delete descriptor.defaultBrowserType;
  const context = await browser.newContext({
    ...descriptor,
    ...(persona.viewport ? { viewport: persona.viewport } : {}),
    locale: persona.locale,
    colorScheme: persona.colorScheme,
    reducedMotion: persona.reducedMotion,
    recordVideo: { dir: videoDir },
  });

  const page = await context.newPage();
  const pageErrors = [];
  const consoleErrors = [];
  page.on("pageerror", (err) => pageErrors.push(String(err)));
  page.on("console", (msg) => {
    if (msg.type() === "error") consoleErrors.push(msg.text());
  });

  let abortedRoutes = false;
  if (persona.degradedNetwork) {
    abortedRoutes = true;
    await page.route("**/patches-bundle.json", (route) => route.abort("failed"));
  }

  const findings = [];
  const history = [];
  let llmStatus = ENABLE_LLM ? "not_called" : "disabled";
  let llmProvider = LLM_CONFIG?.provider || "none";
  let llmModelUsed = LLM_CONFIG?.model || null;
  let llmTurns = 0;
  let goalCompleted = false;
  let confusionReason = null;
  let lastActionSig = "";

  try {
    await page.goto(BASE_URL.replace(/\/?$/, "/"), { waitUntil: "domcontentloaded", timeout: 30_000 });
    await page.waitForTimeout(800);

    if (persona.dir === "rtl") {
      await page.evaluate(() => {
        document.documentElement.dir = "rtl";
        document.documentElement.lang = "ar";
      });
    }
    if (persona.fontScalePx) {
      await page.evaluate((px) => {
        document.documentElement.style.fontSize = `${px}px`;
      }, persona.fontScalePx);
      await page.waitForTimeout(150);
    }

    const isOllama = llmProvider === "ollama";
    const maxTurns = isOllama ? 4 : 6;

    for (let turn = 1; turn <= maxTurns; turn++) {
      const snap = await captureDomSnapshot(page);
      const shotPath = join(pDir, `step-${turn}.jpg`);
      const shotBuf = await page.screenshot({ path: shotPath, type: "jpeg", quality: 65 });
      const b64 = shotBuf.toString("base64");

      if (!ENABLE_LLM) {
        llmStatus = "disabled";
        await runFallbackPersonaJourney(page, persona, pDir, log);
        if (persona.degradedNetwork) abortedRoutes = false;
        break;
      }

      const isFinalTurn = turn === maxTurns;
      const inOriginElements = snap.elements.filter((e) => !e.isExternal);
      const modalEls = snap.modalHidden === "false" ? inOriginElements.filter((e) => e.inModal) : [];
      const prioritizedElements =
        snap.modalHidden === "false"
          ? (modalEls.length ? modalEls : inOriginElements)
          : inOriginElements;

      const elementsForLlm = isOllama
        ? prioritizedElements.slice(0, 22).map((e) => ({
            ref: e.ref,
            tag: e.tag,
            id: e.id,
            role: e.role,
            text: e.text ? e.text.slice(0, 48) : "",
            ariaLabel: e.ariaLabel,
            ariaExpanded: e.ariaExpanded,
          }))
        : prioritizedElements.slice(0, 55);

      const systemPrompt =
        'You are an autonomous human QA tester operating a live web showcase. Inspect the DOM elements and telemetry. Return ONLY one JSON object: {"thought": string, "action": "click"|"fill"|"press"|"scroll"|"go_back"|"finish", "ref": string|null, "value": string|null, "goal_completed": boolean, "confusion_reason": string|null, "findings": [{"severity": "high"|"medium", "category": string, "title": string, "details": string}]}. Only add items to findings[] if you directly observe a real defect in telemetry (e.g. horizontalOverflow:true, brokenImages non-empty, pageErrors non-empty, or a broken action); leave findings: [] otherwise. Never click the same ref twice in a row. When turn === maxTurns (or once you verified the main goal), you MUST return action: "finish" with goal_completed: true (or false + confusion_reason if stuck).';

      const userText = JSON.stringify({
        persona: persona.id,
        device: persona.deviceName,
        locale: persona.locale,
        colorScheme: persona.colorScheme,
        dir: persona.dir,
        fontScalePx: persona.fontScalePx,
        degradedNetworkActive: abortedRoutes,
        goal: persona.goal,
        turn,
        maxTurns,
        finalTurnInstruction: isFinalTurn
          ? 'FINAL TURN: Exploration budget reached. Do NOT pick an element. Return action: "finish" with honest goal_completed (true/false) and confusion_reason.'
          : null,
        previousActions: history,
        telemetry: {
          url: snap.url,
          theme: snap.theme,
          horizontalOverflow: snap.horizontalOverflow,
          scrollWidth: snap.scrollWidth,
          innerWidth: snap.innerWidth,
          patchCardsCount: snap.patchCardsCount,
          simStateText: snap.simStateText,
          modalHidden: snap.modalHidden,
          brokenImages: snap.brokenImages,
          pageErrors,
        },
        interactiveElements: isFinalTurn ? [] : elementsForLlm,
      });

      const resp = await callChatJson({
        systemPrompt,
        userText,
        imageBase64Jpeg: LLM_CONFIG?.supportsVision ? b64 : null,
        maxTokens: isOllama ? 260 : 500,
        temperature: 0.1,
      });

      llmProvider = resp.provider || llmProvider;
      llmModelUsed = resp.model || llmModelUsed;

      if (resp.status !== "ok" || !resp.data) {
        llmStatus = resp.status;
        log({ turn, event: "llm_unavailable", provider: llmProvider, status: resp.status, error: resp.error });
        if (llmTurns === 0) {
          await runFallbackPersonaJourney(page, persona, pDir, log);
          if (persona.degradedNetwork) abortedRoutes = false;
        }
        break;
      }

      llmTurns += 1;
      llmStatus = "ok";
      const decision = resp.data;
      log({ turn, provider: llmProvider, model: llmModelUsed, decision });

      if (Array.isArray(decision.findings)) {
        for (const f of decision.findings) {
          if (!f || !f.title) continue;
          const title = String(f.title);
          const details = String(f.details || "");
          let severity = ["high", "medium", "low"].includes(f.severity) ? f.severity : "medium";
          if (llmProvider === "ollama") {
            const combined = `${title} ${details}`;
            if (/horizontal\s+overflow/i.test(combined) && !snap.horizontalOverflow) continue;
            if (/modal\s+not\s+open/i.test(combined) && snap.modalHidden === "false") continue;
            if (severity === "high" || severity === "critical") severity = "medium";
          }
          findings.push({
            source: "llm-explorer",
            severity,
            category: f.category || "ux",
            title,
            details,
          });
        }
      }

      if (decision.action === "finish") {
        history.push({ turn, action: "finish", ref: null, value: null, outcome: "finished" });
        goalCompleted = Boolean(decision.goal_completed);
        confusionReason = decision.confusion_reason || null;
        break;
      }

      const sig = `${decision.action}:${decision.ref || ""}:${decision.value || ""}`;
      let actionOutcome = "ok";
      try {
        if (decision.action === "click" && decision.ref && sig !== lastActionSig) {
          const targetLoc = page.locator(`[data-qa-ref="${decision.ref}"]`).first();
          const targetHref = await targetLoc.getAttribute("href");
          const isExternalClick = Boolean(targetHref && /^https?:\/\//i.test(targetHref) && !targetHref.startsWith(BASE_URL));
          if (isExternalClick) {
            actionOutcome = "verified_external_link_without_leaving_site";
          } else {
            await targetLoc.click({ timeout: 5000 });
          }
        } else if (decision.action === "fill" && decision.ref) {
          await page.locator(`[data-qa-ref="${decision.ref}"]`).first().fill(String(decision.value ?? ""), { timeout: 5000 });
        } else if (decision.action === "press") {
          await page.keyboard.press(String(decision.value || "Escape"));
        } else if (decision.action === "scroll" || sig === lastActionSig) {
          const dy = Number(decision.value) || 500;
          await page.evaluate((y) => window.scrollBy(0, y), dy);
          if (sig === lastActionSig && decision.action !== "scroll") {
            actionOutcome = "skipped_duplicate_scroll";
          }
        } else if (decision.action === "go_back") {
          if (page.url().includes("#")) {
            await page.goBack({ timeout: 5000 });
          } else {
            actionOutcome = "skipped_at_root_no_history";
          }
        }
      } catch (actErr) {
        const errMsg = actErr?.message || String(actErr);
        actionOutcome = `error: ${errMsg}`;
        log({ turn, event: "action_error", error: errMsg });
      }
      await ensureOnSiteOrigin(page, persona, log, "post_action");
      history.push({ turn, action: decision.action, ref: decision.ref || null, value: decision.value || null, outcome: actionOutcome });
      lastActionSig = sig;

      if (persona.degradedNetwork && abortedRoutes && turn >= 2) {
        await page.unroute("**/patches-bundle.json");
        abortedRoutes = false;
        await page.reload({ waitUntil: "domcontentloaded" });
        await page.evaluate(() => {
          document.documentElement.dir = "rtl";
          document.documentElement.lang = "ar";
        });
      }

      await page.waitForTimeout(350);
    }

    await ensureOnSiteOrigin(page, persona, log, "pre_audit");
    const modalStillOpen = await page.evaluate(() =>
      ["poster-modal", "preview-modal", "lightbox"].some(
        (id) => document.getElementById(id)?.getAttribute("aria-hidden") === "false"
      )
    );
    if (modalStillOpen) {
      await page.keyboard.press("Escape");
      await page.waitForTimeout(150);
    }

    const audit = await runUxAndA11yChecks(page, persona, log);
    findings.push(...audit.findings);
    writeFileSync(join(pDir, "axe-report.json"), JSON.stringify(audit.axeSummary, null, 2));
    await page.screenshot({ path: join(pDir, "final.png"), fullPage: false });

    const nonFontConsoleErrors = consoleErrors.filter(
      (msg) =>
        !msg.includes("fonts.googleapis.com") &&
        !msg.includes("fonts.gstatic.com") &&
        !msg.includes("img.shields.io") &&
        !(persona.degradedNetwork && msg.includes("ERR_FAILED"))
    );
    if (pageErrors.length > 0 || nonFontConsoleErrors.length > 0) {
      findings.push({
        source: "runtime-telemetry",
        severity: "high",
        category: "runtime-error",
        title: "Uncaught runtime JS or console errors",
        details: JSON.stringify({ pageErrors, consoleErrors: nonFontConsoleErrors }),
      });
    }

    const deterministicOk = audit.checks.every((c) => c.ok) && pageErrors.length === 0;
    if (llmTurns === 0 && llmStatus !== "ok") {
      goalCompleted = false;
      confusionReason = `LLM explorer unavailable (${llmStatus}); deterministic UX & axe-core probes ran (ok=${deterministicOk})`;
    } else if (llmStatus === "ok" && !goalCompleted && !confusionReason) {
      goalCompleted = false;
      confusionReason = "Explorer exhausted maxTurns without emitting an explicit finish decision";
    }

    return {
      persona: persona.id,
      browser: persona.browser,
      device: persona.deviceName,
      locale: persona.locale,
      colorScheme: persona.colorScheme,
      dir: persona.dir,
      fontScalePx: persona.fontScalePx,
      degradedNetwork: persona.degradedNetwork,
      llmProvider,
      llmStatus,
      llmModelUsed,
      goalCompleted,
      confusionReason,
      turnsExecuted: llmTurns,
      checks: audit.checks,
      axeViolationsCount: audit.axeSummary.violations.length,
      findings,
      pageErrors,
      consoleErrors: nonFontConsoleErrors,
      artifactDir: pDir,
    };
  } finally {
    await context.close();
    await browser.close();
  }
}

async function main() {
  const activePersonas = PERSONAS.filter((p) => p.modes.includes(RUN_MODE === "full" ? "full" : "pr"));
  console.log(`Running web-explorer-agent (${RUN_MODE}) against ${BASE_URL} across ${activePersonas.length} personas (provider=${LLM_CONFIG?.provider || "none"}, model=${LLM_CONFIG?.model || "none"})`);

  const results = [];
  for (const persona of activePersonas) {
    console.log(`-> Persona ${persona.id} (${persona.browser} / ${persona.deviceName})`);
    const res = await runPersona(persona);
    results.push(res);
    console.log(
      `   llm=${res.llmProvider}/${res.llmStatus} turns=${res.turnsExecuted} goalCompleted=${res.goalCompleted} axeViolations=${res.axeViolationsCount} findings=${res.findings.length}`
    );
  }

  const outSummary = {
    generatedAt: new Date().toISOString(),
    baseUrl: BASE_URL,
    runMode: RUN_MODE,
    llmProvider: LLM_CONFIG?.provider || "none",
    llmBaseUrl: LLM_CONFIG?.baseUrl || null,
    llmModel: LLM_CONFIG?.model || null,
    personas: results,
  };

  writeFileSync(join(OUT_DIR, "results.json"), JSON.stringify(outSummary, null, 2));
  console.log(`Wrote ${join(OUT_DIR, "results.json")}`);
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
