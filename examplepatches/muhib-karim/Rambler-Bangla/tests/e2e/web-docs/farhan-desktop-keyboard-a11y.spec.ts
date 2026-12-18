// Persona: Farhan — keyboard-only & accessibility user on Desktop (light mode, reduced motion).
// Verifies skip link, sticky nav sections, FAQ accordions, zero-cookie promise, and cross-section copy consistency.
import { test, expect, devices } from "@playwright/test";

const rawBaseUrl = process.env.BASE_URL ?? "http://127.0.0.1:4173/";
const isExplicitHtml = /\.html?(?:[?#].*)?$/i.test(rawBaseUrl);
const baseURL = isExplicitHtml || rawBaseUrl.endsWith("/") ? rawBaseUrl : `${rawBaseUrl}/`;
const entryTarget = isExplicitHtml ? rawBaseUrl : "./";

test.use({
  ...devices["Desktop Chrome"],
  locale: "en-US",
  video: "on",
  baseURL,
});

test("farhan: Keyboard-only visitor checks accessibility, FAQ accordions, privacy claims, and version consistency", async ({ page }) => {
  await page.emulateMedia({ colorScheme: "light", reducedMotion: "reduce" });

  await test.step("Open the page and jump to main content via the keyboard skip link", async () => {
    await page.goto(entryTarget, { waitUntil: "load" });
    const skip = page.locator("a.skip");
    await skip.focus();
    await expect(skip).toBeFocused();
    const box = await skip.boundingBox();
    expect(box?.y ?? -1).toBeGreaterThanOrEqual(0);
    await page.keyboard.press("Enter");
    await expect(page).toHaveURL(/#main$/);
  });

  await test.step("Verify every sticky navigation anchor resolves to a real section", async () => {
    const navLinks = page.locator('nav[aria-label="Sections"] a[href^="#"]');
    const count = await navLinks.count();
    expect(count).toBeGreaterThanOrEqual(6);
    for (let i = 0; i < count; i++) {
      const href = await navLinks.nth(i).getAttribute("href");
      expect(href).toBeTruthy();
      await expect(page.locator(href!)).toBeAttached();
    }
    await page.locator('nav[aria-label="Sections"] a[href="#faq"]').click();
    await expect(page.locator("#faq")).toBeVisible();
  });

  await test.step("Expand and collapse every FAQ accordion item", async () => {
    const detailsList = page.locator("#faq details");
    const count = await detailsList.count();
    expect(count).toBeGreaterThanOrEqual(5);
    for (let i = 0; i < count; i++) {
      const item = detailsList.nth(i);
      const summary = item.locator("summary");
      await summary.click();
      await expect(item).toHaveAttribute("open", "");
      await expect(item.locator("p")).toBeVisible();
      await summary.click();
      await expect(item).not.toHaveAttribute("open", "");
    }
  });

  await test.step("Verify semantic landmarks, Bengali lang tags, reduced motion, and zero-cookie promise", async () => {
    const structure = await page.evaluate(() => ({
      h1Count: document.querySelectorAll("h1").length,
      hasHeader: !!document.querySelector("header"),
      hasMain: !!document.querySelector("main#main"),
      hasFooter: !!document.querySelector("footer"),
      bnCount: document.querySelectorAll('[lang="bn"]').length,
      cookies: document.cookie,
      title: document.title,
    }));
    expect(structure.h1Count).toBe(1);
    expect(structure.hasHeader).toBe(true);
    expect(structure.hasMain).toBe(true);
    expect(structure.hasFooter).toBe(true);
    expect(structure.bnCount).toBeGreaterThanOrEqual(3);
    expect(structure.cookies).toBe("");

    const transitionDuration = await page.locator("a.btn").evaluate((el) => getComputedStyle(el).transitionDuration);
    expect(["0s", "0ms"]).toContain(transitionDuration);
  });

  await test.step("Check cross-section version and feature count consistency", async () => {
    const copyAudit = await page.evaluate(() => {
      const titleMatch = document.title.match(/v(\d+\.\d+\.\d+)/);
      const ctaMatch = (document.querySelector("a.btn")?.textContent ?? "").match(/v(\d+\.\d+\.\d+)/);
      const wbMatch = (document.querySelector(".wb-title")?.textContent ?? "").match(/v(\d+\.\d+\.\d+)/);
      const footerMatch = (document.querySelector("footer")?.textContent ?? "").match(/v(\d+\.\d+\.\d+)/);

      const mainEl = document.querySelector("main");
      const roadmapEl = document.querySelector("section#roadmap");
      let activeText = "";
      if (mainEl) {
        for (const el of mainEl.children) {
          if (el !== roadmapEl) activeText += " " + (el.textContent ?? "");
        }
      }
      return {
        titleVer: titleMatch?.[1] ?? null,
        ctaVer: ctaMatch?.[1] ?? null,
        wbVer: wbMatch?.[1] ?? null,
        footerVer: footerMatch?.[1] ?? null,
        has56Waveforms: /\b56\s+(?:total\s+visualizer\s+styles|zero-alloc(?:ation)?\s+waveforms)/i.test(activeText),
        hasStale26Waveforms: /\b26\s+waveforms\b/i.test(activeText),
      };
    });

    expect(copyAudit.titleVer).toBeTruthy();
    expect(copyAudit.ctaVer).toBe(copyAudit.titleVer);
    expect(copyAudit.wbVer).toBe(copyAudit.titleVer);
    expect(copyAudit.footerVer).toBe(copyAudit.titleVer);
    if (copyAudit.has56Waveforms) {
      expect(
        copyAudit.hasStale26Waveforms,
        "Active section copy contradicts itself: advertises 56 waveforms in Features while #how still says '26 waveforms'"
      ).toBe(false);
    }
  });
});
