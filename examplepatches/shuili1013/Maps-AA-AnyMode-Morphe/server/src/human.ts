/** Whether Cloudflare Turnstile takes the sender for a person. Nobody gets by without an answer: "unsure" is not a yes. */
export async function human(token: unknown, secret: string | undefined, address: string | null, load: typeof fetch = fetch): Promise<"yes" | "no" | "unsure"> {
  if (typeof token !== "string" || !token || token.length > 2048) return "no";
  if (!secret) return "unsure";
  try {
    const answer = await load("https://challenges.cloudflare.com/turnstile/v0/siteverify", {
      method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ secret, response: token, ...address && { remoteip: address } }), signal: AbortSignal.timeout(8000),
    });
    const said = await answer.json() as { success?: boolean; "error-codes"?: string[] };
    if (said.success === true) return "yes";
    // Our own mistake or theirs, not the sender's.
    return said["error-codes"]?.some(c => c.includes("secret") || c === "internal-error") ? "unsure" : "no";
  } catch {
    return "unsure";
  }
}
