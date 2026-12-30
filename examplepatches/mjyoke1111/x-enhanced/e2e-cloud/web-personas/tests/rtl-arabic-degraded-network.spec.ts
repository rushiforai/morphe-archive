// Persona: Tariq — RTL Arabic mobile user experiencing degraded network and back/forward navigation
import { test, expect, devices } from "@playwright/test";

test.use({
  ...devices["iPhone 13"],
  locale: "ar-SA",
  colorScheme: "dark",
});

test("rtl-arabic-degraded-network: handles catalog fetch failure gracefully in RTL and supports back/forward", async ({ page, baseURL }) => {
  const siteUrl = (baseURL || process.env.BASE_URL || "http://127.0.0.1:4173").replace(/\/?$/, "/");
  const pageErrors: string[] = [];
  page.on("pageerror", (err) => pageErrors.push(String(err)));

  await test.step("s1: Abort catalog and bundle JSON requests and render in RTL mode", async () => {
    await page.route("**/patches-list.json", (route) => route.abort("failed"));
    await page.route("**/patches-bundle.json", (route) => route.abort("failed"));

    await page.goto(siteUrl);
    await page.evaluate(() => {
      document.documentElement.dir = "rtl";
      document.documentElement.lang = "ar";
    });

    await expect(page.locator("#patch-count")).toContainText("Patch catalog available at patches-list.json", { timeout: 15000 });
    await expect(page.locator("#rel-download")).toBeVisible();

    const overflow = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth + 1);
    expect(overflow, "RTL layout must not overflow horizontally").toBe(false);
    expect(pageErrors, "Network failures must not throw uncaught page errors").toEqual([]);
  });

  await test.step("s2: Restore network, navigate across sections in RTL, and verify back/forward navigation", async () => {
    await page.unroute("**/patches-list.json");
    await page.unroute("**/patches-bundle.json");

    await page.reload();
    await page.evaluate(() => {
      document.documentElement.dir = "rtl";
    });
    await expect(page.locator("#patch-count")).toContainText("Showing 79 of 79 patches", { timeout: 15000 });

    await expect(page.locator("#nav-toggle")).toBeVisible();
    await page.goto(`${siteUrl}#patches`);
    await expect(page).toHaveURL(/#patches$/);
    await page.goto(`${siteUrl}#install`);
    await expect(page).toHaveURL(/#install$/);

    await page.goBack();
    await expect(page).toHaveURL(/#patches$/);
    await page.goForward();
    await expect(page).toHaveURL(/#install$/);
  });
});
