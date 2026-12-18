// Persona: Nadia — low-vision iPhone 14 user at 175% font zoom experiencing offline drop and recovery.
import { test, expect, devices } from "@playwright/test";

test.use({
  ...devices["iPhone 14"],
  locale: "en-GB",
  video: "on",
  baseURL: process.env.BASE_URL ?? "http://127.0.0.1:4174",
});

test("nadia: Low-vision mobile user recovers from network loss at 175% zoom without overlapping controls", async ({ page, context }) => {
  await page.emulateMedia({ contrast: "more" });
  const pageErrors: string[] = [];
  page.on("pageerror", (err) => pageErrors.push(err.message));

  await test.step("Open portal at 175% typography scale and verify pairing gate does not overlap", async () => {
    await page.goto("/", { waitUntil: "domcontentloaded" });
    await page.evaluate(() => {
      document.documentElement.style.fontSize = "175%";
    });
    const codeInput = page.getByPlaceholder("0000");
    const submitBtn = page.getByRole("button", { name: "Continue" });
    await expect(codeInput).toBeVisible();
    await expect(submitBtn).toBeVisible();

    const inBox = await codeInput.boundingBox();
    const btnBox = await submitBtn.boundingBox();
    expect(inBox).toBeTruthy();
    expect(btnBox).toBeTruthy();
    const overlapX = Math.max(0, Math.min(inBox!.x + inBox!.width, btnBox!.x + btnBox!.width) - Math.max(inBox!.x, btnBox!.x));
    const overlapY = Math.max(0, Math.min(inBox!.y + inBox!.height, btnBox!.y + btnBox!.height) - Math.max(inBox!.y, btnBox!.y));
    expect(overlapX * overlapY).toBe(0);

    await codeInput.fill("4242");
    await submitBtn.click();
    await expect(page.getByTestId("clipboard-workspace-connection-chip")).toContainText("Connected");
  });

  await test.step("Drop network offline, attempt a send, and verify graceful failure feedback", async () => {
    await context.setOffline(true);
    await page.getByPlaceholder("Type a message to send to phone").fill("offline test message");
    await page.getByRole("button", { name: "Send to phone" }).click();

    await expect(page.getByTestId("clipboard-thread-messages")).toContainText("offline test message");
    await expect(page.getByTestId("message-status-indicator").first()).toHaveAttribute("aria-label", "Send failed", { timeout: 10000 });
  });

  await test.step("Restore network connectivity and successfully deliver a new message", async () => {
    await context.setOffline(false);
    await page.getByPlaceholder("Type a message to send to phone").fill("back online বাংলা");
    await page.getByRole("button", { name: "Send to phone" }).click();

    await expect(page.getByTestId("clipboard-thread-messages")).toContainText("back online বাংলা");
    await expect(page.getByTestId("message-status-indicator").last()).toHaveAttribute("aria-label", "Sent to phone endpoint");
    expect(pageErrors).toEqual([]);
  });
});
