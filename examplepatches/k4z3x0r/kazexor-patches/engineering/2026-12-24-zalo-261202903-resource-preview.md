# Zalo 26.12.02 / 261202903: resource-only compatibility preview

Stock `com.zing.zalo` base SHA-256: `2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444`. Manifest declares API 29 minimum; the audited set includes the ARM64 and both density splits.

- `Accessible Share Actions`: `share_view.xml` still has one share container, an unlabeled 48dp send image, an unlabeled hidden retry image button, and a direct Continue text child with 14dp text.
- `Readable Chat Resume Button`: `chat_btn_jump_where_left.xml` still has the wrapping native button, decorative image and 36dp text label, with no pre-existing minimum dimensions.
- `Readable Mention Jump Buttons`: both mention layouts still use the matching directional drawables, wrapping root text views and the same `f0` text size.

Observed with Android SDK `aapt2 dump resources` and `aapt2 dump xmltree`, resolving references to resource names. Keep the original XML guards and the previous `26.12.01` target. Add only `26.12.02` ARM64 version code `261202903` as an experimental, opt-in target for these three patches. Other Zalo patches must not inherit this target. No APK or user data is included in Git.

Acceptance: regenerate the catalog and check only the named patches advertise the exact experimental target, apply each one independently to the full stock set, and compare each edited layout against stock. On device, check labels with TalkBack, 48dp touch areas, large font scaling, and unchanged controls when omitted. Static XML checks do not replace Morphe application or device testing.
