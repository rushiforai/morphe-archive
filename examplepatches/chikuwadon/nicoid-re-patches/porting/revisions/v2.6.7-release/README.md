# 2.6.7 stable promotion

The accepted and explicitly authorized development parent is 2.6.7-dev.4 at
`f6a95d8af8bd2bdaff7d3c2198be48f1ae7a808d`. The earlier dev.3-derived stable
preparation was superseded and is never a release input. The accepted dev.4
MPP is only the independent local promotion reference; the release source
recipe composes the final reviewed owners and the approved domain-scoped
TLS resources directly from public v2.6.6.

    python3 -B porting/patcher-compat/ci/current_build.py --build /absolute/verified/public-input-cache
    python3 -B porting/revisions/v2.6.7-release/test_promotion.py

The independent local promotion is
`reproduce.py --base-dev4 ... --cache ... --output ...`. It must match the
direct public-source output byte for byte, both raw and compressed, using
the independently pinned candidate contract. The accepted development
source-owner defaults and locks remain unchanged. The independent parity
verifier is `verify.py DEV4 STABLE --cache /absolute/verified/public-input-cache`;
optional `--applied DEV_APK STABLE_APK` verifies actual stock-applied parity.
Do not save private MPPs or APKs in public build caches/artifacts.

The notes contract records the explicit approved 26-item notes and actual
JST publication date. Publication is still gated on the newest same-SHA main
push successes for all four required workflows, an absent tag/release, an
explicit manual confirmation, and exact draft asset/content verification.
The Morphe feed is updated only after downloading and verifying the
published asset, then main and dev are synchronized without rewriting.

The WebView configuration retains the accepted dev.4 scope exactly: the
official GlobalSign R46 root alongside existing system trust for
nicovideo.jp and its subdomains only on API26–33, and unchanged trust
configurations outside that scope. The affected report's Android10
Info/lottery restoration and physical CT/revocation/OEM parity remain
unverified; see the dev.4 TLS report. The user's accepted device is not
the affected report device.
