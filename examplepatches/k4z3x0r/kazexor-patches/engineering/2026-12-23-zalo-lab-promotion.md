# Zalo 26.12.01 Lab promotion

Source 71cc45cd moves all 14 [Lab selections](zalo-901-preview/README.md) from the affcf375 research build into the regular Morphe catalog. The preceding 65 declarations and defaults remain intact. The new 79-entry catalog has 72 recommended selections and seven opt-ins. Runtime switches remain gated. No separate preview build or duplicate bundle import is needed. The Android host remains com.zing.zalo 26.12.01, API 32 or newer.

The earlier CI artifact was used to reproduce the exported metadata. Existing attribution is retained. Eleven entries select shared patches. The two profile image actions and OCR use gated host hooks. Missing OCR anchors leave those controls hidden. The standalone Maps setting rejects conflicting credential inputs. Keep any supplied key restricted to the signed app.

Focused Kotlin compilation, catalog tests, provenance, feature gap, portfolio, bytecode, localization and documentation checks PASS locally. Full Gradle tests and actual MPP verification run in CI. Fresh stock validation BLOCKED pending the 26.12.01 input. Device test NOT_RUN for this bundle. No replacement install or account activity. For rollback use the verified v1.162.0 bundle on a clean input and revert the promotion through dev.
