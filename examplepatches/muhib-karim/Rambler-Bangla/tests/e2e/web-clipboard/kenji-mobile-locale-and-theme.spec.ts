// Persona: Kenji — mobile visitor on Pixel 7 testing mobile header actions, theme toggle,
// and live i18n language switching (Traditional Chinese, French, English) without overflow.
import { test, expect, devices } from "@playwright/test";

test.use({
  ...devices["Pixel 7"],
  locale: "en-US",
  colorScheme: "light",
  video: "on",
  baseURL: process.env.BASE_URL ?? "http://127.0.0.1:4174",
});

test("kenji: Mobile user toggles theme and switches portal locales cleanly on Pixel 7", async ({ page }) => {
  test.setTimeout(90_000);
  const pageErrors: string[] = [];
  page.on("pageerror", (err) => pageErrors.push(err.message));

  await test.step("Open portal and pair with code 4242 on mobile viewport", async () => {
    await page.goto("/", { waitUntil: "domcontentloaded" });
    await page.getByPlaceholder("0000").fill("4242");
    await page.getByRole("button", { name: "Continue" }).tap();
    await expect(page.getByTestId("clipboard-workspace-connection-chip")).toContainText("Connected");
  });

  await test.step("Verify mobile workspace fits Pixel 7 width with zero horizontal overflow", async () => {
    const overflow = await page.evaluate(() => ({
      scrollWidth: document.documentElement.scrollWidth,
      clientWidth: document.documentElement.clientWidth,
    }));
    expect(overflow.scrollWidth).toBeLessThanOrEqual(overflow.clientWidth + 2);
  });

  await test.step("Toggle light/dark theme via mobile Header actions menu", async () => {
    const aurora = page.getByTestId("aurora-background");
    const initialThemeClass = await aurora.getAttribute("class") ?? "";
    const initiallyDark = /(?:^|\s)dark(?:\s|$)/.test(initialThemeClass);
    await page.getByRole("button", { name: "Header actions" }).tap();
    await expect(page.getByTestId("clipboard-workspace-mobile-actions-panels")).toBeVisible();
    const themeItem = page.getByRole("menuitem", { name: /Switch to (dark|light) mode/ });
    await expect(themeItem).toBeVisible();
    await themeItem.tap();
    expect(pageErrors, "Uncaught JS error when toggling theme").toEqual([]);
    await expect(page.getByTestId("clipboard-workspace-mobile-actions-panels")).toBeHidden();

    if (initiallyDark) {
      await expect(aurora).not.toHaveClass(/(?:^|\s)dark(?:\s|$)/);
    } else {
      await expect(aurora).toHaveClass(/(?:^|\s)dark(?:\s|$)/);
    }
  });

  await test.step("Switch language to Traditional Chinese and verify localized copy without raw placeholders", async () => {
    await page.getByRole("button", { name: "Header actions" }).tap();
    await expect(page.getByTestId("clipboard-workspace-mobile-actions-panels")).toBeVisible();
    await page.getByRole("menuitem", { name: "Language" }).tap();
    await page.getByRole("menuitemradio", { name: "繁體中文" }).tap();
    await expect(page.getByTestId("clipboard-workspace-mobile-actions-panels")).toBeHidden();

    await expect(page.getByTestId("clipboard-workspace-connection-chip")).toContainText("已連線");
    await expect(page.getByPlaceholder("輸入要送到手機的內容")).toBeVisible();
    const bodyText = await page.locator("body").innerText();
    expect(bodyText).not.toContain("{seconds}");
  });

  await test.step("Switch language to French and then back to English", async () => {
    await page.getByRole("button", { name: "頁首操作" }).tap();
    await expect(page.getByTestId("clipboard-workspace-mobile-actions-panels")).toBeVisible();
    await page.getByRole("menuitem", { name: "語言" }).tap();
    await page.getByRole("menuitemradio", { name: "Français" }).tap();
    await expect(page.getByTestId("clipboard-workspace-mobile-actions-panels")).toBeHidden();
    await expect(page.getByTestId("clipboard-workspace-connection-chip")).toContainText("Connecté");

    await page.getByRole("button", { name: "Actions de l'en-tête" }).tap();
    await expect(page.getByTestId("clipboard-workspace-mobile-actions-panels")).toBeVisible();
    await page.getByRole("menuitem", { name: "Langue" }).tap();
    await page.getByRole("menuitemradio", { name: "English" }).tap();
    await expect(page.getByTestId("clipboard-workspace-mobile-actions-panels")).toBeHidden();
    await expect(page.getByTestId("clipboard-workspace-connection-chip")).toContainText("Connected");
    expect(pageErrors).toEqual([]);
  });
});
