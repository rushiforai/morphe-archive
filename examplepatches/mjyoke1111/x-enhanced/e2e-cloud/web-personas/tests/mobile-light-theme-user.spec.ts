// Persona: Lucia — Mobile Android user in Spanish preferring light theme (Pixel 7, es-ES, light)
import { test, expect, devices } from "@playwright/test";

test.use({
  ...devices["Pixel 7"],
  locale: "es-ES",
  colorScheme: "light",
});

test("mobile-light-theme-user: checks mobile drawer, patch search, light theme persistence, and overflow", async ({ page, baseURL }) => {
  const siteUrl = (baseURL || process.env.BASE_URL || "http://127.0.0.1:4173").replace(/\/?$/, "/");
  await test.step("s1: Open showcase on Pixel 7 and verify zero horizontal overflow", async () => {
    await page.goto(siteUrl);
    await expect(page.getByRole("heading", { level: 1 })).toBeVisible();

    const overflow = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth + 1);
    expect(overflow, "Mobile layout must not overflow horizontally").toBe(false);
  });

  await test.step("s2: Open mobile navigation drawer, navigate to Patches, and verify drawer closes", async () => {
    const navBtn = page.locator("#nav-toggle");
    await expect(navBtn).toBeVisible();
    await navBtn.click();
    await expect(navBtn).toHaveAttribute("aria-expanded", "true");

    await page.locator("#mobile-drawer").getByRole("link", { name: "Patches" }).click();
    await expect(navBtn).toHaveAttribute("aria-expanded", "false");
  });

  await test.step("s3: Search for Clone patch on mobile without overflow", async () => {
    await expect(page.locator("#patch-count")).toContainText("of 79 patches", { timeout: 15000 });
    await page.locator("#patch-search").fill("Clone");
    await expect(page.locator("#patch-list")).toContainText("NewX: Clone");

    const overflowAfterSearch = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth + 1);
    expect(overflowAfterSearch, "Mobile patch list must not overflow horizontally").toBe(false);
  });

  await test.step("s4: Verify OS light theme is honored and manual theme toggle persists across reload", async () => {
    await expect(page.locator("html")).toHaveAttribute("data-theme", "light");

    await page.locator("#theme-toggle").click();
    await expect(page.locator("html")).toHaveAttribute("data-theme", "dark");
    await page.reload();
    await expect(page.locator("html")).toHaveAttribute("data-theme", "dark");

    await page.locator("#theme-toggle").click();
    await expect(page.locator("html")).toHaveAttribute("data-theme", "light");
    await page.reload();
    await expect(page.locator("html")).toHaveAttribute("data-theme", "light");
  });
});
