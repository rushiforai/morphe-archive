# Android 10 WebView TLS follow-up (v2.6.7-dev.2)

## Result

A new independent observation confirms that the exact reported leaf is being served for `blog.nicovideo.jp`, under the previously identified GlobalSign R46 intermediate, with **no R3 cross-certificate in the transmitted chain**. OpenSSL reproduces failure with the unmodified AOSP Android 10 public CA inventory and success with either the official R46 root or the independently authenticated R46→R3 cross-certificate as an additional *untrusted intermediate* (the latter uses the *same* AOSP29 CA inventory). The problem is thus demonstrated for the observed server chain and Android 10 AOSP trust snapshot, not yet conclusively diagnosed on a particular OEM/Google WebView installation. No application TLS trust settings or certificate verification have been weakened. The existing diagnostic and refusal logic remains byte-identical in this revision.

## Actual server observation and cryptography

* Independent [SSL Labs API observation](https://api.ssllabs.com/api/v3/analyze?host=blog.nicovideo.jp&fromCache=on&all=done&maxAge=24) returned `READY`, started 2026-12-28T11:15:01.049Z and ended 11:16:19.181Z, at IPv4 `210.131.237.243`, `noSni=false`. Response SHA-256 `799fc09976978aff0cbe384648a5e48203cec93a2380886950d7bf853587e989` (41,462 bytes). This is a dated, independent anonymous SNI observation, not a claim of live socket success from this environment. The same IP was found through independent Google and Cloudflare HTTPS DNS; both returned no AAAA on this check. Direct IPv4 SNI and hostname sockets remained unavailable (network unreachable before TLS); the environment's normal HTTPS proxy may terminate TLS, so its certificate is not used as origin evidence. Other IPs/regions, rotating chains and the exact affected device path remain unconfirmed.
* The observation's `certChains[0].certIds` contains exactly the two transmitted certificates below. The self-signed R46 appears only in the observer's `trustPaths` and is not in the server-provided list. The observer's generic current Android trust result cannot be extrapolated to API29.

| Certificate | SHA-256 DER | Evidence |
|---|---|---|
| Leaf, SAN `blog.nicovideo.jp` | `4a17711e99bc0b2491ea60557e4d9cf9c96ed1f9c05f0bdc851a54ac7bd84c41` | Exact reporter fingerprint; validity 2026-11-17 05:30:20Z to 2027-06-04 05:30:20Z; issuer X.500 DER hash `59734058c327d9fe01499131710c94061b6edf91b86f6a8c430672403683337f` also exactly matches reporter |
| GlobalSign GCC R46 DV TLS CA 2025 | `b59410f367b986e98e53a9789a6580553a74be515211d9f6ecb6e8a11e83aeaa` | Exact [official DomainSSL intermediate](https://support.globalsign.com/ca-certificates/intermediate-certificates/domainssl-intermediate-certificates), signed by R46 |
| GlobalSign Root R46 | `4fa3126d8d3a11d1c4855a4f807cbad6cf919d3a5a88b03bea2c6372d93c40c9` | Exact [official root](https://support.globalsign.com/ca-certificates/globalsign-root-certificates); not sent by observed endpoint |
| R46→R3 signed cross-certificate | `a63c1398b5f8dd2d432fbe4c2c19142bea6d5d0221fae794718ae7597acca96d` | [Public distributor copy](https://docs.trustasia.com/kb/certificates/globalsign-r46-r3/cross-chain.pem), verified exact subject and public SPKI of official R46 and direct signature by official R3; validity 2019-11-20 to 2029-03-18. Not included in observed transmission. |
| GlobalSign Root R3 | `cbb522d7b7f127ad6a0113865bdf1cd4102e7d0759af635a7cf4720dc963c53b` | Exact official root and Android 10 AOSP entry |

The full official [AOSP Android 10 r47 inventory](https://android.googlesource.com/platform/system/ca-certificates/+/refs/tags/android-10.0.0_r47/files/) was already retrieved and hash-verified (archive SHA-256 `c61ff442d4491ac61b7b2d70c5239e31a7db040641c0a06ab24ba3a9c92233d2`, 138 certificates). The following verification uses OpenSSL 3.5.10, only explicit CA input (`-no-CApath -no-CAstore`), `-purpose sslserver`, exact hostname, and observation Unix time 1798456579. The server certificates and cross are public; the test does not send account information, install a custom CA or use a lax verifier.

```sh
# leaf.pem and intermediate.pem are PEM-decoded certIds from the matching SSL
# Labs response, r46.pem and r3.pem are the official upstream roots, and ca29.pem
# is the concatenated, independently verified AOSP android-10.0.0_r47 root store.
# cross.pem is first checked to match the listed DER fingerprint, subject
# and SPKI of r46.pem, and verified as a certificate issued by r3.pem.
openssl verify -no-CApath -no-CAstore -CAfile r3.pem -attime 1798456579 cross.pem
cat intermediate.pem cross.pem > with-cross.pem
openssl verify -no-CApath -no-CAstore -CAfile ca29.pem -untrusted intermediate.pem \
  -attime 1798456579 -purpose sslserver -verify_hostname blog.nicovideo.jp leaf.pem
openssl verify -no-CApath -no-CAstore -CAfile r46.pem -untrusted intermediate.pem \
  -attime 1798456579 -purpose sslserver -verify_hostname blog.nicovideo.jp leaf.pem
openssl verify -no-CApath -no-CAstore -CAfile ca29.pem -untrusted with-cross.pem \
  -attime 1798456579 -purpose sslserver -verify_hostname blog.nicovideo.jp leaf.pem
# Repeat successful chain/anchor combinations with a mismatched hostname or
# an expired leaf time, which must fail rather than silently permit the request.
```

Observed chain against AOSP29 fails at depth 1 (`error 20`, unable to get local issuer). With official R46 it passes. With the verified cross appended to the untrusted intermediate list, **the original unmodified AOSP29 CA store passes legitimate host and server-purpose certification**; wrong hostname rejects (`error 62` for both valid paths), and expired leaf rejects (`error 10`, both valid paths). All 8 positive/negative cryptographic checks had their expected results. OpenSSL path building is not Android WebView runtime or CT validation, and its supplied intermediates simulate the missing chain, not an instruction to change application trust.

## Android store versions: corrected public documentation

The November [GlobalSign advisory](https://www.info-globalsign.com/news/20261105) identifies the R3/R46 issuance migration and transitional compatibility risk; its Android version guidance should be read with the later [official December 18 R46 environment table](https://jp.globalsign.com/support/ssl/environment-r46.html), which now describes standard Android **14+** support. Independently inspect the AOSP [`system/ca-certificates`](https://android.googlesource.com/platform/system/ca-certificates/) public `files/` tree for the tagged versions, the R46 alias `1b0f7e5c.0` and R3 alias `1e8e7201.0`: the presence matches the table.

| API (AOSP snapshot) | Count | R46 exact SHA | R3 exact SHA |
|---|---:|---|---|
| 26 (`android-8.0.0_r1`) |156|Absent|Present|
| 27 (`android-8.1.0_r1`) |135|Absent|Present|
| 28 (`android-9.0.0_r1`) |137|Absent|Present|
| 29 (`android-10.0.0_r47`) |138|Absent|Present|
| 30 (`android-11.0.0_r1`) |138|Absent|Present|
| 31 (`android-12.0.0_r1`) |129|Absent|Present|
| 32 (`android-12.1.0_r1`) |129|Absent|Present|
| 33 (`android-13.0.0_r1`) |129|Absent|Present|
| 34 (`android-14.0.0_r1`) |134|Present|Present|
| 35 (`android-15.0.0_r1`) |145|Present|Present|
| 36 (`android-16.0.0_r1`) |149|Present|Present|

OEM-modified CA stores, disabled trust entries, security updates and WebView verifier paths can differ. API31+ must remain unmodified as specified by the owner; the newly discovered Android12/13 AOSP gap is not authorization to extend any workaround to those versions. The user's modern device result remains distinct from the affected device.

## Application-side and server-side alternatives

Stock and current APK were previously decoded using the official Patcher's ARSCLib implementation. Both target API29 and point at `@xml/network_security_config`; they inherit standard system trust, without custom anchors, pins, user roots or debug overrides. Exact dev.1 resource bytes and TLS/security owners are checked by `verify.py` (see below). The only current change is this source-only investigation; the diagnostic remains opt-in and its refusal remains first.

A packaged, exact-domain `blog.nicovideo.jp` only, `includeSubdomains=false`, system+authentic R46 `trust-anchors` NSC for API<=30 with parent byte-identical `xml-v31` modern config is technically plausible via existing compiled-resource merge. It would affect all app network requests to that host, not only the public news screen. However, Android's [official Network Security Configuration guide](https://developer.android.com/privacy-and-security/security-config) states that CT verification is not performed for custom trust anchors. Its platform-native CT feature arrived at API36. The exact [Chromium 159.0.8154.107 Android certificate verifier](https://chromium.googlesource.com/chromium/src/+/refs/tags/159.0.8154.107/net/cert/cert_verify_proc_android.cc) additionally identifies known public roots by SPKI after successful Android path building. The exact [generated table](https://chromium.googlesource.com/chromium/src/+/refs/tags/159.0.8154.107/net/cert/root_cert_list_generated.h) contains R46 SPKI SHA-256 `ae7f962cb9e6a7dbf7b833fb18fa9b71a89175df949c232b6a9ef7cb3df2bbfc` (known-root ID 525). The [require-CT delegate](https://chromium.googlesource.com/chromium/src/+/refs/tags/159.0.8154.107/net/cert/require_ct_delegate.cc) distinguishes known public roots for CT requirements. This is encouraging source evidence, but does not by itself establish the actual installed WebView verifier, its effective CT configuration, certificate rejection parity or exit criteria of the proposed NSC. No real API29 WebView CT negative test is available, and no such custom root is added, even conditionally, in this candidate. This avoids a silent trust/CT weakening or bypass.

The public [Niconico portal](https://www.nicovideo.jp/) explicitly links its ニコニコインフォ links and categories to `blog.nicovideo.jp/niconews/`. Unauthenticated official-link survey found `/news`, `/notice`, `/niconews/` on www host returned 404; `blog.nicovideo.jp/` redirects to the same `/niconews/` host and the tested `index.rdf` returned 404 (later feed attempts timed out). `news.nicovideo.jp` is linked separately as news, not a verified equivalent feed (fetch returned 403); `inform.nicovideo.jp/oshirase/list` is a distinct お知らせ service, not equivalent content, and may cross the user's profile/account boundary. No equivalent official HTTPS route/API on a separately trusted host was verified. Do not redirect automatically, scrape a substitute or transfer credentials. The TLS finding is specific to the public blog chain; it does not establish the separate campaign/gacha failure.

**Preferred remediation:** the official server operator can supply the valid R46→R3 cross-certificate chain while the CA's compatibility guidance supports it. This is proven to repair the observed chain in the unchanged AOSP29 host test, unlike shipping an app-only trust store. The public GlobalSign November guidance identifies a 2027-04-15 transition deadline; recheck CA policy and the client's trust/distrust dates rather than treating the cross as a permanent guarantee. Official OS CA security updates are preferable when available. No external contact or submission was made. Future app-side scoped trust changes would require a reproducible actual affected WebView positive and negative test matrix (valid chain, wrong host, expired/untrusted leaf, cross/unknown CA, effective CT parity, no extra credential access), resource qualifier and Morphe output validation, explicit retirement/update plan, and review before shipping. No trust-all, proceed, hostname-verification disable, plaintext downgrade, user CA inclusion or global CA change is acceptable.

## Regression and reporter steps

`verify.py BASE CANDIDATE CACHE` pins either the reviewed approved dev.1 compressed MPP or independently reconstructed raw MPP; requires exact identity of both material DEXs and complete resource archive. SHA-256 of manifest, resource table and NSC, and the absence of any new NSC qualifier are explicitly checked. This preserves original resource semantics for both legacy and modern Android, all TLS/credential/navigation owners and the prior reviewed `cancel()`-first refusal and opt-in safe diagnostics. The verifier has no network requests and adds no product bytes or runtime cost. Local verifier regression: 1 positive (distinct byte-identical approved MPP copy) and 5 negative cases (three tampered protected members, unverified parent and private-candidate cache placement) passed. Its evidence complements — not replaces — full-app verification by the integration owner.

1. On affected API29 (Android 10), apply the new test MPP, confirm patch version, auto date/time and installed WebView version. Open official `https://blog.nicovideo.jp/niconews/` and campaign separately. If an error occurs, long-press status → diagnostic reload → long-press → explicit Copy within two minutes. Share the sanitized text containing the exact leaf, issuer hash, time, R46/R3 public-system alias status, security-patch date and error classification. Do not export user roots or account/session data.
2. Open the same official blog URL using Chrome on the same phone and if possible an unmodified stock WebView/default HTTPS client. Record each success/failure and time separately. Do not trust a prompt accepting invalid certificates or install extra CA certificates. Note known prior AdGuard-OFF failure; repeating is only useful if environment changes.
3. After an official server-chain correction, capture a fresh independent SNI observation (allow rotation) and repeat the affected device check. If the same reporter leaf or successor remains untrusted despite a complete trusted path, investigate the device store/WebView path and CT separately; modern API37 results should continue to be checked. A successful host test alone is not confirmation of reporter recovery.
