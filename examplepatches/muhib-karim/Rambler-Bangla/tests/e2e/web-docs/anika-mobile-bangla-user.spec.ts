// Persona: Anika — mobile Bangla user on Pixel 7 (bn-BD, dark mode).
// Verifies mobile responsiveness, image loading, hero CTAs, and all 4 CSS dictation workbench tabs.
import { test, expect, devices } from "@playwright/test";

const rawBaseUrl = process.env.BASE_URL ?? "http://127.0.0.1:4173/";
const isExplicitHtml = /\.html?(?:[?#].*)?$/i.test(rawBaseUrl);
const baseURL = isExplicitHtml || rawBaseUrl.endsWith("/") ? rawBaseUrl : `${rawBaseUrl}/`;
const entryTarget = isExplicitHtml ? rawBaseUrl : "./";

test.use({
  ...devices["Pixel 7"],
  locale: "bn-BD",
  colorScheme: "dark",
  video: "on",
  baseURL,
});

test("anika: Mobile Bangla visitor explores the dictation workbench and release links on Pixel 7", async ({ page }) => {
  const errors: string[] = [];
  const failedRequests: string[] = [];

  page.on("pageerror", (err) => errors.push(`pageerror: ${err.message}`));
  page.on("console", (msg) => {
    if (msg.type() === "error") errors.push(`console.error: ${msg.text()}`);
  });
  page.on("response", (res) => {
    if (res.status() >= 400) {
      failedRequests.push(`${res.status()} ${res.url()}`);
    }
  });

  await test.step("Open the product landing page", async () => {
    await page.goto(entryTarget, { waitUntil: "load" });
    await expect(page.getByRole("heading", { level: 1 })).toContainText("Dictate in Bangla.");
  });

  await test.step("Verify mobile layout fits viewport with zero horizontal overflow", async () => {
    const overflow = await page.evaluate(() => ({
      scrollWidth: document.documentElement.scrollWidth,
      clientWidth: document.documentElement.clientWidth,
    }));
    expect(overflow.scrollWidth).toBeLessThanOrEqual(overflow.clientWidth + 1);
  });

  await test.step("Verify all showcase images load cleanly with alt attributes", async () => {
    const imgs = await page.evaluate(() =>
      [...document.querySelectorAll("img")].map((img) => ({
        src: img.getAttribute("src") ?? "",
        complete: img.complete,
        naturalWidth: img.naturalWidth,
        hasAlt: img.hasAttribute("alt"),
      }))
    );
    expect(imgs.length).toBeGreaterThanOrEqual(5);
    for (const img of imgs) {
      expect(img.complete, `Image not complete: ${img.src}`).toBe(true);
      expect(img.naturalWidth, `Image failed to load: ${img.src}`).toBeGreaterThan(0);
      expect(img.hasAlt, `Image missing alt attribute: ${img.src}`).toBe(true);
    }
  });

  await test.step("Switch through all 4 dictation workbench tabs and verify live outputs", async () => {
    const tabs: Array<[string, string, string]> = [
      ["Pure Bangla", ".p-m0", "সে সকালে চলে যায়, দুপুরে ঘুমাইতে যায় আর ভিডিওটা একসাথে দেখব।"],
      ["Mixed Bangla", ".p-m1", "আমি একটা black hat দেখি আর আমার হাতে time নাই।"],
      ["Voice commands", ".p-m2", "5:45টায় 2500 টাকা আর 100% রেডি।"],
      ["Strip and calc", ".p-m3", "37.5  ·  1024  ·  ৭৫০"],
    ];

    for (const [labelText, panelSelector, expectedOutput] of tabs) {
      await page.locator(`label.wb-tab`, { hasText: labelText }).click();
      const activePanel = page.locator(panelSelector);
      await expect(activePanel).toBeVisible();
      await expect(activePanel).toContainText(expectedOutput);
    }
  });

  await test.step("Verify primary download CTA and Morphe install link meet touch target and HTTPS rules", async () => {
    const downloadBtn = page.locator("a.btn");
    await expect(downloadBtn).toBeVisible();
    await expect(downloadBtn).toContainText(/Download v\d+\.\d+\.\d+ APK/);
    const dlHref = await downloadBtn.getAttribute("href");
    expect(dlHref).toMatch(/^https:\/\/github\.com\/muhib-karim\/Rambler-Bangla\/releases\/latest$/);
    const dlBox = await downloadBtn.boundingBox();
    expect(dlBox?.height ?? 0).toBeGreaterThanOrEqual(44);

    const morpheLink = page.getByRole("link", { name: "Add to Morphe" });
    await expect(morpheLink).toBeVisible();
    expect(await morpheLink.getAttribute("href")).toMatch(/^https:\/\/morphe\.software\/add-source\?/);

    expect(failedRequests, `Failed HTTP responses: ${failedRequests.join("; ")}`).toEqual([]);
    expect(errors, `Uncaught page/console errors: ${errors.join("; ")}`).toEqual([]);
  });
});
