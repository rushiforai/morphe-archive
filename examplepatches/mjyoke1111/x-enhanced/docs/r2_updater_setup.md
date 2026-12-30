# Cloudflare R2 Auto-Builder & In-App Updater Setup

Keep all GitHub repositories (`mjyoke-morphe-patches`, `x-enhanced`, `gphotos-ultimate`) **100% patches-only** (`.mpp` bundles, zero X APK binaries on GitHub) while giving X Enhanced users 1-tap in-app updates backed by Cloudflare R2.

---

## 1. Cloudflare R2 buckets

Create two R2 buckets in your Cloudflare dashboard:

1. **Public distribution bucket** — e.g. `x-enhanced-updates`
   - Expose publicly via an `r2.dev` subdomain or custom domain (for example `https://updates.yourdomain.com`).
   - Serves:
     - `/update.json` (version metadata, cert fingerprint, SHA-256, APK URL)
     - `/releases/v<version>/x-enhanced-v<version>-clone-arm64.apk`
     - `/releases/v<version>/x-enhanced-v<version>-standard-arm64.apk`
2. **Private stock APKM bucket** — e.g. `x-enhanced-private` (no public access)
   - Upload the verified complete stock X APKM bundle (base + ABI/density splits) once at:
     - `stock/x-latest.apkm`

Create an **R2 API Token** with **Object Read & Write** permissions covering both buckets.

---

## 2. Dedicated Android release keystore

Generate one consistent keystore once and keep a secure offline backup (losing it breaks in-place updates for existing users):

```bash
keytool -genkeypair -v \
  -keystore x-enhanced-release.jks \
  -alias xenhanced \
  -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 x-enhanced-release.jks > x-enhanced-release.jks.b64
```

---

## 3. GitHub repository secrets (`mjyoke1111/mjyoke-morphe-patches`)

Add these **Actions Secrets** under **Settings → Secrets and variables → Actions**:

| Secret | Value |
| --- | --- |
| `R2_ENDPOINT` | `https://<CLOUDFLARE_ACCOUNT_ID>.r2.cloudflarestorage.com` |
| `R2_ACCESS_KEY_ID` | R2 S3 Access Key ID |
| `R2_SECRET_ACCESS_KEY` | R2 S3 Secret Access Key |
| `R2_BUCKET` | Public bucket name (`x-enhanced-updates`) |
| `R2_PRIVATE_BUCKET` | Private bucket name (`x-enhanced-private`, defaults to `R2_BUCKET` if omitted) |
| `R2_PUBLIC_URL` | Public HTTPS base URL (e.g. `https://updates.yourdomain.com`) |
| `X_ENHANCED_KEYSTORE_B64` | Single-line base64 contents of `x-enhanced-release.jks` |
| `X_ENHANCED_KEYSTORE_PASSWORD` | Keystore password |
| `X_ENHANCED_KEY_ALIAS` | Key alias (`xenhanced`) |
| `X_ENHANCED_KEY_PASSWORD` | Key entry password |
| `X_ENHANCED_SYNC_TOKEN` | Fine-grained PAT with `contents: write` on `mjyoke1111/x-enhanced` (for automatic cross-repo sync on release) |

Once configured, run **Actions → Build Prebuilt X Enhanced to Cloudflare R2 → Run workflow** (or publish any new release).

---

## 4. `update.json` schema (v1)

```json
{
  "schemaVersion": 1,
  "patchVersion": "3.8.0",
  "appVersion": "12.51.0-prod.01",
  "publishedAt": "2026-12-16T09:00:00Z",
  "changelog": "Release notes markdown...",
  "releaseUrl": "https://github.com/mjyoke1111/mjyoke-morphe-patches/releases/tag/v3.8.0",
  "artifacts": [
    {
      "id": "clone-arm64-v8a",
      "flavor": "clone",
      "packageName": "com.twitter.android.xenhanced",
      "abi": "arm64-v8a",
      "versionCode": 2147483647,
      "certSha256": "<64-char-hex>",
      "apkUrl": "https://updates.yourdomain.com/releases/v3.8.0/x-enhanced-v3.8.0-clone-arm64.apk",
      "sha256": "<64-char-hex>",
      "sizeBytes": 123456789
    }
  ]
}
```
