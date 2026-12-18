// Persona: Tariq — mobile user navigating sections with Back/Forward history and offline resilience.
// Verifies section history, external link rel safety, and zero-JS offline interactivity.
import { test, expect, devices } from "@playwright/test";

const rawBaseUrl = process.env.BASE_URL ?? "http://127.0.0.1:4173/";
const isExplicitHtml = /\.html?(?:[?#].*)?$/i.test(rawBaseUrl);
const baseURL = isExplicitHtml || rawBaseUrl.endsWith("/") ? rawBaseUrl : `${rawBaseUrl}/`;
const entryTarget = isExplicitHtml ? rawBaseUrl : "./";

test.use({
  ...devices["Galaxy S24"],
  locale: "en-US",
  colorScheme: "dark",
  video: "on",
  baseURL,
});

test("tariq: Mobile visitor uses browser back/forward history and interacts offline", async ({ page, context }) => {
  const errors: string[] = [];
  page.on("pageerror", (err) => errors.push(err.message));

  await test.step("Navigate section links and verify back/forward hash history", async () => {
    await page.goto(entryTarget, { waitUntil: "load" });
    await page.locator('nav[aria-label="Sections"] a[href="#install"]').click();
    await expect(page).toHaveURL(/#install$/);
    await page.locator('nav[aria-label="Sections"] a[href="#orb"]').click();
    await expect(page).toHaveURL(/#orb$/);
    await page.locator('nav[aria-label="Sections"] a[href="#faq"]').click();
    await expect(page).toHaveURL(/#faq$/);

    await page.goBack();
    await expect(page).toHaveURL(/#orb$/);
    await page.goForward();
    await expect(page).toHaveURL(/#faq$/);
  });

  await test.step("Verify all target=_blank links include rel noopener and noreferrer", async () => {
    const unsafe = await page.evaluate(() =>
      [...document.querySelectorAll('a[target="_blank"]')].filter((a) => {
        const rel = new Set((a.getAttribute("rel") ?? "").toLowerCase().split(/\s+/));
        return !rel.has("noopener") || !rel.has("noreferrer");
      }).map((a) => a.getAttribute("href"))
    );
    expect(unsafe, `Links missing noopener/noreferrer: ${unsafe.join(", ")}`).toEqual([]);
  });

  await test.step("Go offline and confirm the CSS workbench and FAQ accordions still work", async () => {
    await context.setOffline(true);

    const faqItem = page.locator("#faq details").first();
    await faqItem.locator("summary").click();
    await expect(faqItem).toHaveAttribute("open", "");

    await page.locator("label.wb-tab", { hasText: "Voice commands" }).click();
    await expect(page.locator(".p-m2")).toBeVisible();
    await page.locator("label.wb-tab", { hasText: "Strip and calc" }).click();
    await expect(page.locator(".p-m3")).toBeVisible();

    await context.setOffline(false);
    expect(errors).toEqual([]);
  });
});
