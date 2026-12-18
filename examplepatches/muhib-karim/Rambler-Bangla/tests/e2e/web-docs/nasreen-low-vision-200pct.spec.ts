// Persona: Nasreen — low-vision mobile user on iPhone 14 at 200% text zoom and increased contrast.
// Verifies reflow without horizontal overflow, non-overlapping CTAs, interactive tabs, and scrollable table region.
import { test, expect, devices } from "@playwright/test";

const rawBaseUrl = process.env.BASE_URL ?? "http://127.0.0.1:4173/";
const isExplicitHtml = /\.html?(?:[?#].*)?$/i.test(rawBaseUrl);
const baseURL = isExplicitHtml || rawBaseUrl.endsWith("/") ? rawBaseUrl : `${rawBaseUrl}/`;
const entryTarget = isExplicitHtml ? rawBaseUrl : "./";

test.use({
  ...devices["iPhone 14"],
  locale: "en-GB",
  video: "on",
  baseURL,
});

test("nasreen: Low-vision user reads the site at 200% text zoom without clipping or overlap", async ({ page }) => {
  await page.emulateMedia({ contrast: "more" });

  await test.step("Open the page and zoom root typography to 200%", async () => {
    await page.goto(entryTarget, { waitUntil: "load" });
    await page.evaluate(() => {
      document.documentElement.style.fontSize = "200%";
    });
    await page.waitForTimeout(150);
  });

  await test.step("Verify page reflows cleanly at 200% zoom with no document horizontal overflow", async () => {
    const metrics = await page.evaluate(() => ({
      scrollWidth: document.documentElement.scrollWidth,
      clientWidth: document.documentElement.clientWidth,
    }));
    expect(metrics.scrollWidth).toBeLessThanOrEqual(metrics.clientWidth + 2);
  });

  await test.step("Verify hero action links stay inside viewport and do not overlap", async () => {
    const boxes = await page.locator(".hero-action a").evaluateAll((els) =>
      els.map((el) => {
        const r = el.getBoundingClientRect();
        return { text: (el.textContent ?? "").trim(), left: r.left, right: r.right, top: r.top, bottom: r.bottom };
      })
    );
    const vw = await page.evaluate(() => document.documentElement.clientWidth);
    expect(boxes.length).toBeGreaterThanOrEqual(2);
    for (const b of boxes) {
      expect(b.left).toBeGreaterThanOrEqual(0);
      expect(b.right).toBeLessThanOrEqual(vw + 2);
    }
    for (let i = 0; i < boxes.length; i++) {
      for (let j = i + 1; j < boxes.length; j++) {
        const a = boxes[i];
        const b = boxes[j];
        const overlapX = Math.max(0, Math.min(a.right, b.right) - Math.max(a.left, b.left));
        const overlapY = Math.max(0, Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top));
        expect(overlapX * overlapY, `Hero CTAs overlap: ${a.text} vs ${b.text}`).toBe(0);
      }
    }
  });

  await test.step("Switch to Mixed Bangla in the workbench and focus the modes table at 200% zoom", async () => {
    await page.locator("label.wb-tab", { hasText: "Mixed Bangla" }).click();
    await expect(page.locator(".p-m1")).toBeVisible();
    await expect(page.locator(".p-m1")).toContainText("99.73%");

    const tableRegion = page.locator('div.table[role="region"][tabindex="0"]');
    await tableRegion.scrollIntoViewIfNeeded();
    await tableRegion.focus();
    await expect(tableRegion).toBeFocused();
  });
});
