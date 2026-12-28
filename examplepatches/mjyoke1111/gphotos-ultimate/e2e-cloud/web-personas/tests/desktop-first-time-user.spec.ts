// Persona: Alex — Desktop user visiting GPhotos Ultimate for the first time (1440x900, en-US, dark)
import { test, expect, devices } from "@playwright/test";

test.use({
  ...devices["Desktop Chrome"],
  viewport: { width: 1440, height: 900 },
  locale: "en-US",
  colorScheme: "dark",
});

test("desktop-first-time-user: explores 22 patches, Full-Speed Network v2 simulator, lightbox, and install flow", async ({ page, baseURL }) => {
  const siteUrl = (baseURL || process.env.BASE_URL || "http://127.0.0.1:4173").replace(/\/?$/, "/");
  const pageErrors = [];
  const consoleErrors = [];
  page.on("pageerror", (err) => pageErrors.push(String(err)));
  page.on("console", (msg) => {
    // Chromium keeps the failing URL out of the message text; record it so the
    // third-party filter below can match it and failures name the resource.
    if (msg.type() === "error") consoleErrors.push(`${msg.text()} ${msg.location().url}`);
  });

  await test.step("s1: Open showcase and verify hero, Morphe CTA, and local brand/emulator images", async () => {
    await page.goto(siteUrl);
    await expect(page).toHaveTitle(/GPhotos Ultimate/);
    await expect(page.getByRole("heading", { level: 1 })).toBeVisible();

    const cta = page.getByRole("link", { name: "One-Click Add to Morphe Manager" });
    await expect(cta).toBeVisible();
    await expect(cta).toHaveAttribute("href", /morphe\.software\/add-source\?github=mjyoke1111\/gphotos-ultimate/);

    const brokenLocalImgs = await page.evaluate(() =>
      Array.from(document.querySelectorAll("img"))
        .filter((img) => {
          const src = (img.getAttribute("src") || "").trim();
          const style = window.getComputedStyle(img);
          const rect = img.getBoundingClientRect();
          const visible = style.display !== "none" && style.visibility !== "hidden" && rect.width > 0 && rect.height > 0;
          if (!visible && !src) return false;
          return !src.startsWith("https://img.shields.io") && img.complete && img.naturalWidth === 0;
        })
        .map((img) => img.getAttribute("src"))
    );
    expect(brokenLocalImgs, "All local brand & emulator screenshots should decode cleanly").toEqual([]);
  });

  await test.step("s2: Browse all 22 patches, filter groups, test empty search state, and recover", async () => {
    const cards = page.locator("#patch-grid article.patch-card");
    await expect(cards).toHaveCount(22);

    const tabs = page.getByRole("tablist", { name: "Filter patches by group" });
    for (const [label, expected] of [
      ["Ultimate Opt-In (6)", 6],
      ["Backup & Core (6)", 6],
      ["Toolkit & AI (5)", 5],
      ["Privacy & UI (5)", 5],
      ["All (22)", 22],
    ]) {
      await tabs.locator("button", { hasText: label }).click();
      await expect(cards).toHaveCount(expected);
    }

    const search = page.locator("#patch-search");
    await search.fill("Storage Rescue");
    await expect(page.locator("#patch-grid")).toContainText("Storage Rescue Planner");

    await search.fill("zzz-nonexistent-patch-query");
    await expect(cards).toHaveCount(0);
    await expect(page.getByText("No matching patches.")).toBeVisible();

    await search.fill("");
    await expect(cards).toHaveCount(22);
  });

  await test.step("s3: Exercise interactive Full-Speed Network v2 simulator and Thermal Governor", async () => {
    const stateEl = page.locator("#sim-state");
    await expect(stateEl).toHaveText("Full Active");

    await page.locator("#sim-temp").fill("44");
    await page.locator("#sim-temp").dispatchEvent("change");
    await expect(stateEl).toHaveText("Thermal Pause");

    await page.locator("#sim-temp").fill("36.5");
    await page.locator("#sim-temp").dispatchEvent("change");
    await page.locator("#sim-wifi-now").uncheck();
    await expect(stateEl).toHaveText("Standby");

    await page.locator("#sim-enabled").uncheck();
    await expect(stateEl).toHaveText("Off (Stock-First)");
  });

  await test.step("s4: Inspect live emulator screenshot lightbox and architecture poster modal", async () => {
    await page.locator('button.shot-card[data-shot-index="0"]').click();
    const lb = page.locator("#lightbox");
    await expect(lb).toHaveAttribute("aria-hidden", "false");
    await expect(lb).toBeVisible();
    await expect(page.locator("#lightbox-counter")).toHaveText("1 / 8");

    await page.locator("#lightbox-next").click();
    await expect(page.locator("#lightbox-counter")).toHaveText("2 / 8");

    await page.locator("#lightbox-close").click();
    await expect(lb).toHaveAttribute("aria-hidden", "true");

    await page.locator("#poster-trigger").click();
    await expect(lb).toHaveAttribute("aria-hidden", "false");
    await expect(page.locator("#lightbox-counter")).toHaveText("Architecture");
    await page.keyboard.press("Escape");
    await expect(lb).toHaveAttribute("aria-hidden", "true");
  });

  await test.step("s5: Verify release download metadata and copy-button feedback", async () => {
    await expect(page.locator("#download-mpp-btn")).toHaveAttribute("href", /patches-.*\.mpp$/);
    await expect(page.locator("#release-version-link")).toContainText(/^v\d+\.\d+\.\d+/);

    await page.locator("#copy-bundle-btn").click();
    await expect(page.locator("#copy-bundle-btn")).toContainText(/Copied|Select & Copy/);
    await page.locator("#copy-sha-btn").click();
    await expect(page.locator("#copy-sha-btn")).toContainText(/Copied|Select & Copy/);

    expect(pageErrors, "No uncaught page errors").toEqual([]);
    const nonExternalConsoleErrors = consoleErrors.filter(
      (e) =>
        !e.includes("fonts.googleapis.com") &&
        !e.includes("fonts.gstatic.com") &&
        !e.includes("img.shields.io") &&
        // The raw.githubusercontent fallback is a third-party origin the page only
        // touches when its same-origin bundle is unavailable; a transient 5xx there
        // is handled by the page's own fallback and must not fail the run.
        !(
          e.includes("Failed to load resource") &&
          /status of 5\d\d/.test(e) &&
          e.includes("raw.githubusercontent.com/mjyoke1111/gphotos-ultimate/main/patches-bundle.json")
        )
    );
    expect(nonExternalConsoleErrors, "No runtime console errors").toEqual([]);
  });
});
