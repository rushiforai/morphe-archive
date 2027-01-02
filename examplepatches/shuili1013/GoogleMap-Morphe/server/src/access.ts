/**
 * Whether Cloudflare Access let this person in: its signature is checked here as well, so that an address that Access
 * was forgotten for does not lie open. See https://developers.cloudflare.com/cloudflare-one/identity/authorization-cookie/validating-json/
 */
type Key = JsonWebKey & { kid: string };
let keys: { team: string; until: number; keys: Key[] } | null = null;

const bytes = (s: string) => Uint8Array.from(atob(s.replace(/-/g, "+").replace(/_/g, "/")), c => c.charCodeAt(0));
const json = (s: string) => JSON.parse(new TextDecoder().decode(bytes(s)));

export async function allowed(request: Request, team: string, audience: string, load: typeof fetch = fetch, now = Date.now()): Promise<boolean> {
  const token = request.headers.get("Cf-Access-Jwt-Assertion");
  if (!token || !team || !audience) return false;
  try {
    const [head, body, signature, ...rest] = token.split(".");
    if (!signature || rest.length) return false;
    const { alg, kid } = json(head), claims = json(body), issuer = `https://${team}.cloudflareaccess.com`;
    if (alg !== "RS256" || claims.iss !== issuer || ![claims.aud].flat().includes(audience)) return false;
    if (typeof claims.exp !== "number" || claims.exp * 1000 <= now || (claims.nbf ?? 0) * 1000 > now + 60_000) return false;
    if (keys?.team !== team || keys.until < now || !keys.keys.some(k => k.kid === kid)) {
      const answer = await load(`${issuer}/cdn-cgi/access/certs`);
      if (!answer.ok) return false;
      keys = { team, until: now + 3600_000, keys: ((await answer.json()) as { keys: Key[] }).keys };
    }
    const key = keys.keys.find(k => k.kid === kid);
    if (!key) return false;
    const rsa = { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" };
    return await crypto.subtle.verify(rsa, await crypto.subtle.importKey("jwk", key, rsa, false, ["verify"]), bytes(signature), new TextEncoder().encode(`${head}.${body}`));
  } catch {
    return false;
  }
}
