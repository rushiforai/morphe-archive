# Verified obsolete Commons implementation retirement

This is an exact late compatibility cleanup, not a new text parser or a claimed upgrade of the already-current 3.22.0 source-derived vendor implementation.

The original app class inventory and the baseline's fully patched result contain a stock Commons closure of 45 types. Its only external callable method is the existing `StringEscapeUtils.unescapeHtml4(String)`, delegating to the preserved isolated Commons 3.22.0 code (20 types). Recognize the exact 19 unique external caller methods, all old and current types, declaration/annotation/encoded/reflection/actual instruction references. Keep the original implementation of that one method verbatim. Remove exactly the confirmed obsolete MemberClasses annotation referring to two deleted inner classes. Inspect the reduced root itself and all surviving classes; do not leave a removed type reference.

The outer manager and desktop hook each run after successful audited pruning and Cast installation. No original input hash, compatibility policy, app data, resource, signing, or trust policy changes. If the reviewed closed inventory does not match, keep the previous closure. A partial modification is restored on error. A supported 6.49 actual patch application must log the 44 removals, then independently verify the applied APK's one remaining root facade (one method, zero fields, zero annotations), 20 unchanged vendor types, exact native caller set and text behavior.

Fixture source `CommonsGateFixture.java` runs the production closure against real baseline class definitions with an explicit Patcher-capability host fixture; it does not stand in for the actual Morphe entry point. The separate original-stock Morphe apply and exact final APK verification are required.
