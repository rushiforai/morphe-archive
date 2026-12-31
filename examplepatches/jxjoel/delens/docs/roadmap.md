# Roadmap by release gate

1. Reproduce installation and launch on arm64 Android and GrapheneOS.
   Trace stock and strict variants with generated fixtures. Verify redirects,
   browser selection, session cleanup and loss of network permission. Correct
   any early transfer before expanding compatibility.
2. Obtain the missing Google app base and any required splits for the exact
   revision. Trace camera, live frames, gallery and result ownership. Look for
   a reliable pre-transmission hook isolated to Lens and confirm re-signing
   viability without weakening OS protections. If none exists, retain the
   launcher boundary and document the unsupported flow.
3. Verify camera rotation and memory use across vendors. Evaluate Camera2,
   additional accessible crop controls, translations and size feedback.
   Require provider-term review and live response tests before promoting Bing.
   Consider TinEye only under a suitable authorized integration.
4. Evaluate opt-in OCR and translation separately, including model licences,
   language coverage, accuracy, per-ABI size, storage, CPU and offline operation.
   Shopping, promotional, account and result cleanup require proven UI ownership.
   Do not repurpose unrelated Google app hooks.
5. After device and privacy review, prepare a signed candidate with retained
   keys and corresponding source. Re-check upstream patcher compatibility,
   tag one target at a time and publish only with maintainer authorization.
