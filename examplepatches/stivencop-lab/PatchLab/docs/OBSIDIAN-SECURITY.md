# Security & Privacy Architecture

- **Android Keystore (`AES/GCM/NoPadding`, 256-bit):** Protects AI keys, sync tokens, and MCP bearer tokens (`E2E-PAT-05 PASS`).
- **Standard Cryptography Only:** Backup and per-note encryption use JCA `AES/GCM/NoPadding` + `PBKDF2WithHmacSHA256` (310,000 iterations, random salt & IV, AAD-bound `PLENC1` header) — verified against wrong passphrase and ciphertext tampering (`JAVA-UT-03`, `JAVA-UT-04`, `E2E-PAT-06 PASS`).
- **TLS Integrity:** `PatchLabHttpClient` enforces HTTPS for all remote endpoints (plain HTTP restricted to localhost/RFC1918 LAN for Ollama/LM Studio) and never disables certificate/hostname verification.
- **Biometric Lock vs Encryption:** Clearly distinguishes `BiometricPrompt` UI access lock (`#10`) from real AES-256-GCM file encryption (`#27`/`#48`).
- **Private Vault Mode:** Dynamically sets `WindowManager.LayoutParams.FLAG_SECURE` (`E2E-PAT-08 PASS`).
- **Redacted Logging:** Strips Bearer, `sk-*`, `AIza*`, `ghp_*`, `plmcp_*` tokens (`UT-02 PASS`).
