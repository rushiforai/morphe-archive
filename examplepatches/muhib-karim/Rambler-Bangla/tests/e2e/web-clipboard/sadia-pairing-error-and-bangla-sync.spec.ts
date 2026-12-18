// Persona: Sadia — desktop user pairing, recovering from a wrong PIN, syncing Bengali + English
// clipboard text, canceling/confirming Clear All, and logging out cleanly.
import { test, expect, devices } from "@playwright/test";

test.use({
  ...devices["Desktop Chrome"],
  locale: "en-US",
  colorScheme: "dark",
  video: "on",
  baseURL: process.env.BASE_URL ?? "http://127.0.0.1:4174",
});

test("sadia: Desktop user recovers from wrong pairing code, sends Bangla text, clears history, and logs out", async ({ page }) => {
  const pageErrors: string[] = [];
  page.on("pageerror", (err) => pageErrors.push(err.message));

  await test.step("Open Web Clipboard portal and hit the pairing code gate", async () => {
    await page.goto("/", { waitUntil: "domcontentloaded" });
    await expect(page.getByRole("heading", { name: "Pairing code" })).toBeVisible();
  });

  await test.step("Submit a wrong pairing code and verify clear rejection feedback", async () => {
    const codeInput = page.getByPlaceholder("0000");
    await codeInput.fill("1111");
    await page.getByRole("button", { name: "Continue" }).click();
    await expect(page.getByText("Code not accepted. Check the phone and try again.")).toBeVisible();
  });

  await test.step("Enter the valid pairing code 4242 and reach the empty workspace", async () => {
    const codeInput = page.getByPlaceholder("0000");
    await codeInput.fill("4242");
    await page.getByRole("button", { name: "Continue" }).click();
    await expect(page.getByTestId("clipboard-workspace-connection-chip")).toContainText("Connected");
    await expect(page.getByTestId("clipboard-thread-empty")).toContainText("No messages yet");
  });

  await test.step("Send Bengali + English text to phone and verify delivery status", async () => {
    const composer = page.getByPlaceholder("Type a message to send to phone");
    const sample = "আমি ঢাকা যাচ্ছি — test 42";
    await composer.fill(sample);
    await page.getByRole("button", { name: "Send to phone" }).click();

    await expect(page.getByTestId("clipboard-thread-messages")).toContainText(sample);
    await expect(page.getByTestId("message-status-indicator").first()).toHaveAttribute("aria-label", "Sent to phone endpoint");
  });

  await test.step("Cancel Clear All first, then confirm Clear All to restore empty state", async () => {
    await page.getByRole("button", { name: "Clear all messages" }).click();
    await page.getByRole("button", { name: "Cancel", exact: true }).click();
    await expect(page.getByTestId("clipboard-thread-messages")).toContainText("আমি ঢাকা যাচ্ছি — test 42");

    await page.getByRole("button", { name: "Clear all messages" }).click();
    await page.getByRole("button", { name: "Clear", exact: true }).click();
    await expect(page.getByTestId("clipboard-thread-empty")).toBeVisible();
  });

  await test.step("Log out back to the pairing gate with zero uncaught errors", async () => {
    await page.getByRole("button", { name: "Log out" }).click();
    await expect(page.getByRole("heading", { name: "Pairing code" })).toBeVisible();
    expect(pageErrors).toEqual([]);
  });
});
