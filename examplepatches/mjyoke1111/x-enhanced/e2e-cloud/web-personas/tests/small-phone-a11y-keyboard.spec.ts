// Persona: Sam — Small-screen keyboard & 200% large-text accessibility user (iPhone SE, reduced motion)
import { test, expect, devices } from "@playwright/test";

test.use({
  ...devices["iPhone SE"],
  locale: "en-US",
  reducedMotion: "reduce",
});

test("small-phone-a11y-keyboard: verifies large-text layout, tablist arrow keys, and modal focus management", async ({ page, baseURL }) => {
  const siteUrl = (baseURL || process.env.BASE_URL || "http://127.0.0.1:4173").replace(/\/?$/, "/");
  await test.step("s1: Render showcase at 200% root font size on iPhone SE without horizontal overflow", async () => {
    await page.goto(siteUrl);
    await expect(page.locator("#patch-count")).toContainText("of 79 patches", { timeout: 15000 });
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

  await test.step("s3: Verify WAI-ARIA tablist responds to ArrowRight keyboard navigation", async () => {
    const firstTab = page.getByRole("tablist", { name: "Translation surface" }).getByRole("tab").first();
    const secondTab = page.getByRole("tablist", { name: "Translation surface" }).getByRole("tab").nth(1);
    await firstTab.focus();
    await page.keyboard.press("ArrowRight");
    await expect(secondTab).toBeFocused();
  });

  await test.step("s4: Verify poster modal captures focus on open and restores focus to trigger on Escape", async () => {
    const trigger = page.locator("#poster-trigger");
    await trigger.focus();
    await page.keyboard.press("Enter");
    await expect(page.locator("#poster-modal")).toHaveAttribute("aria-hidden", "false");

    const focusInsideModal = await page.evaluate(() => {
      const modal = document.getElementById("poster-modal");
      return Boolean(modal && document.activeElement && modal.contains(document.activeElement));
    });
    expect(focusInsideModal, "Focus should move inside dialog when modal opens").toBe(true);

    await page.keyboard.press("Escape");
    await expect(page.locator("#poster-modal")).toHaveAttribute("aria-hidden", "true");
    await expect(trigger).toBeFocused();
  });
});
