// Persona: Alex — Desktop user visiting X Enhanced for the first time (1440x900, en-US, dark)
import { test, expect, devices } from "@playwright/test";

test.use({
  ...devices["Desktop Chrome"],
  viewport: { width: 1440, height: 900 },
  locale: "en-US",
  colorScheme: "dark",
});

test("desktop-first-time-user: explores translation stage, patch catalog, poster modal, and install flow", async ({ page, baseURL }) => {
  const siteUrl = (baseURL || process.env.BASE_URL || "http://127.0.0.1:4173").replace(/\/?$/, "/");
  const pageErrors: string[] = [];
  const consoleErrors: string[] = [];
  page.on("pageerror", (err) => pageErrors.push(String(err)));
  page.on("console", (msg) => {
    if (msg.type() === "error") consoleErrors.push(msg.text());
  });

  await test.step("s1: Open showcase and verify hero, CTA, and brand images", async () => {
    await page.goto(siteUrl);
    await expect(page).toHaveTitle(/X Enhanced/);
    await expect(page.getByRole("heading", { level: 1 })).toBeVisible();

    const cta = page.getByRole("link", { name: "Add to Morphe Manager" });
    await expect(cta).toBeVisible();
    await expect(cta).toHaveAttribute(
      "href",
      "https://morphe.software/add-source?github=mjyoke1111/x-enhanced&name=X%20Enhanced"
    );

    const brokenImgs = await page.evaluate(() =>
      Array.from(document.querySelectorAll("img"))
        .filter((img) => img.complete && img.naturalWidth === 0)
        .map((img) => img.getAttribute("src"))
    );
    expect(brokenImgs, "All visible images should decode cleanly").toEqual([]);
  });

  await test.step("s2: Exercise interactive Translation stage across surfaces, providers, and 450ms hold toggle", async () => {
    const execCell = page.locator("#pipe-exec");
    const batchCell = page.locator("#pipe-batch");
    const initialExec = (await execCell.textContent()) ?? "";
    expect(initialExec.length).toBeGreaterThan(20);

    await page.getByRole("tab", { name: "Photo & video captions" }).click();
    await expect(execCell).toContainText("com.x.media");

    await page.getByRole("tab", { name: "X Articles WebView" }).click();
    await expect(execCell).toContainText("ArticleBody.Web");

    await page.getByRole("tab", { name: "Bing Edge" }).click();
    await expect(batchCell).toContainText("Edge JSON batch");

    await page.getByRole("tab", { name: "Custom LLM" }).click();
    await expect(batchCell).toContainText("OpenAI-compatible");

    const beforeToggle = await execCell.textContent();
    await page.locator("#hold-toggle").click();
    const afterToggle = await execCell.textContent();
    expect(afterToggle).not.toEqual(beforeToggle);
  });

  await test.step("s3: Browse all 79 patches, filter categories, test empty search state, and recover", async () => {
    const countEl = page.locator("#patch-count");
    await expect(countEl).toContainText("Showing 79 of 79 patches", { timeout: 15000 });

    for (const catName of ["Translation", "Timeline", "Media", "UI", "Privacy", "Operations"]) {
      await page.getByRole("tablist", { name: "Patch domain filter" }).getByRole("tab", { name: catName, exact: true }).click();
      await expect(countEl).toContainText(/Showing [1-9]\d* of 79 patches/);
    }
    await page.getByRole("tablist", { name: "Patch domain filter" }).getByRole("tab", { name: "All", exact: true }).click();
    await expect(countEl).toContainText("Showing 79 of 79 patches");

    const search = page.locator("#patch-search");
    await search.fill("video captions");
    await expect(page.locator("#patch-list")).toContainText("NewX: Translator");

    await search.fill("zzz-nonexistent-patch-query");
    await expect(countEl).toContainText("Showing 0 of 79 patches");
    await expect(page.getByText("No matching patches found.")).toBeVisible();

    await search.fill("");
    await expect(countEl).toContainText("Showing 79 of 79 patches");
  });

  await test.step("s4: Inspect architecture poster modal and close via button and Escape", async () => {
    await page.locator("#poster-trigger").click();
    const modal = page.locator("#poster-modal");
    await expect(modal).toHaveAttribute("aria-hidden", "false");
    await expect(modal).toBeVisible();

    await page.locator("#modal-close").click();
    await expect(modal).toHaveAttribute("aria-hidden", "true");

    await page.locator("#poster-trigger").click();
    await expect(modal).toHaveAttribute("aria-hidden", "false");
    await page.keyboard.press("Escape");
    await expect(modal).toHaveAttribute("aria-hidden", "true");
  });

  await test.step("s5: Verify release box hydration and copy-button feedback", async () => {
    const dlLink = page.locator("#rel-download");
    await expect(dlLink).toHaveAttribute("href", /patches-.*\.mpp$/);
    await expect(page.locator("#rel-tag")).toContainText(/^v\d+\.\d+\.\d+/);

    await page.locator("#copy-url-btn").click();
    await expect(page.locator("#copy-url-btn")).toContainText(/Copied|Copy manually/);
    await page.locator("#copy-verify-btn").click();
    await expect(page.locator("#copy-verify-btn")).toContainText(/Copied|Copy manually/);

    expect(pageErrors, "No uncaught page errors").toEqual([]);
    const nonExternalConsoleErrors = consoleErrors.filter((e) => !e.includes("fonts.googleapis.com") && !e.includes("fonts.gstatic.com"));
    expect(nonExternalConsoleErrors, "No runtime console errors").toEqual([]);
  });
});
