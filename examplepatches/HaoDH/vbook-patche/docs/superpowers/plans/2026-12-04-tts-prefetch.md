# TTS prefetch implementation plan

Goal: reduce pauses within chapters and across chapters on vBook1.3.3.

Use the existing native speech queue and source caches. Native TTS queues current plus three following segments instead of current plus one. Plugin TTS that advertises positive prefetch gets 3–6 segments; zero/negative stays disabled, parallel mode remains unchanged. Start the existing one-next-chapter audio warmup at20% instead of70%, retaining one-shot/end-of-book guards and native coroutine cancellation/cache invalidation. No new AI translation queue or forced provider capability.

- [x] Regression: demonstrate missing lookahead on AI12.3; verify native generation/dedup guards retained; policy tests0/negative/small/large.
- [x] Apply four guarded method deltas plus one small policy helper; preserve all existing AI/Premium/Explore changes.
- [x] Build, sign same key, decode signed APK and compare all changed DEX classes; run host/reference checks; apply actual Morphe and compare all stock methods/resources.
- [ ] Install over previous APK if phone connected; publish APK/source/Morphe and state actual runtime coverage.

Limits: provider/network delays can still exceed buffering. Native Android synthesis scheduling is controlled by the TTS engine; next-chapter audio warming only works for providers supporting the stock warmup method. Existing configured paragraph silence remains unchanged. Skipping buffered speech may still consume provider requests.
