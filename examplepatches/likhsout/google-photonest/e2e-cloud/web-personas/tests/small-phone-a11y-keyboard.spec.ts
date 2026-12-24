// Persona: Sam — Small-screen keyboard & 200% large-text accessibility user (iPhone SE, reduced motion)
import { test, expect, devices } from "@playwright/test";

test.use({
  ...devices["iPhone SE"],
  locale: "en-US",
  reducedMotion: "reduce",
});

test("small-phone-a11y-keyboard: verifies large-text layout, tablist arrow keys, and lightbox focus management", async ({ page, baseURL }) => {
  const siteUrl = (baseURL || process.env.BASE_URL || "http://127.0.0.1:4173").replace(/\/?$/, "/");

  await test.step("s1: Render showcase at 200% root font size on iPhone SE without horizontal overflow", async () => {
    await page.goto(siteUrl);
    await expect(page.locator("#patch-grid article.patch-card")).toHaveCount(22);
    await page.evaluate(() => {
      document.documentElement.style.fontSize = "32px";
    });
    await page.waitForTimeout(100);

    const overflow = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth + 1);
    expect(overflow, "Page should fit 375px viewport at 200% text scaling without horizontal overflow").toBe(false);
  });

  await test.step("s2: Verify skip link receives initial Tab focus", async () => {
    await page.keyboard.press("Tab");
    await expect(page.locator(".skip-link")).toBeFocused();
  });

  await test.step("s3: Verify tablist responds to ArrowRight keyboard navigation", async () => {
    const firstTab = page.getByRole("tablist", { name: "Filter patches by group" }).locator("button").first();
    const secondTab = page.getByRole("tablist", { name: "Filter patches by group" }).locator("button").nth(1);
    await firstTab.focus();
    await page.keyboard.press("ArrowRight");
    await expect(secondTab).toBeFocused();
  });

  await test.step("s4: Verify poster lightbox captures focus on open and restores focus to trigger on Escape", async () => {
    const trigger = page.locator("#poster-trigger");
    await trigger.focus();
    await page.keyboard.press("Enter");
    await expect(page.locator("#lightbox")).toHaveAttribute("aria-hidden", "false");

    const focusInsideModal = await page.evaluate(() => {
      const lb = document.getElementById("lightbox");
      return Boolean(lb && document.activeElement && lb.contains(document.activeElement));
    });
    expect(focusInsideModal, "Focus should move inside dialog when lightbox opens").toBe(true);

    await page.keyboard.press("Escape");
    await expect(page.locator("#lightbox")).toHaveAttribute("aria-hidden", "true");
    await expect(trigger).toBeFocused();
  });
});
