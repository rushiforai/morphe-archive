# Zalo AI chat replies (source checkpoint)

Base: origin/dev 46694b3a. Part of the Smart Auto-Reply patch; off per chat until picked in Chat info.

- PASS: AiChatCoreTest, 8 tests, plain javac.
- PASS: AiChatCore against a local OpenAI-compatible proxy (reply, history, 401, 503).
- BLOCKED: Gemini reply (HTTP 403, project has no billing).
- PASS: javac of changed extension classes against android.jar.
- NOT_RUN: Gradle tests, patch Kotlin compile, MPP build (CI only), device.
- REAL_DEVICE_TEST_REQUIRED: notification text in groups, Chat info row, cleartext http://localhost
  (needs `adb reverse`, Zalo network security config may refuse it).

Auto-mute of new groups and new friends: not started. No join or friend-accept hook is bound; see
2026-12-24-zalo-261202903-source-checkpoint.md for the stock mute writer trace.

## Auto-mute new groups and friends (supersedes "not started" above)

Part of Block @All in muted chats. Groups: stored tsJoinGroup newer than the switch. Friends: uid in the
friend list but not in the snapshot taken when the switch was turned on. Mute goes through the stock
notification-mute call with duration -1; each chat is muted at most once.

- PASS: AutoMuteCoreTest (2), javac against android.jar, fingerprint layout checked with dexdump on 261202911.
- NOT_RUN: Kotlin patch compile, patch application, device.
- REAL_DEVICE_TEST_REQUIRED: tsJoinGroup is set before the first notification of a new group (also when
  added by someone else); friend list is complete when the switch is turned on; stock call succeeds.
