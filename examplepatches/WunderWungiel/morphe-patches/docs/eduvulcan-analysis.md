# eduVULCAN analysis

## Supported build
- Package: `pl.edu.vulcan.hebe.ce`, version `26.09.02 (G)` (version code `1042`), ARM64, Android 10 / API 29+, target SDK 36
- Original archive: APKCube APKS (`eduVULCAN_26.09.02-G_apkcube.apks`) with the base APK, ARM64 split and language/density splits, SHA-256 `625039e6b45336909062143089b77f0dd4bde607459929ea57dcf5e75f3059fa`. The APKPure XAPK for this version contains only `armeabi-v7a` and API 24, so it is not this profile.
- `classes.dex` `4eb612ae2bd0a7a8a16b150dc4fa695eb230022ef355d20397d47f2a5329e909`; `classes2.dex` `9075412a8d65396d0e28556affcb21a34fa45289c87ebc9490da62d21b5f499a`.
- APKCube also serves this file name with both the ARM64 and ARMv7 splits (SHA-256 `fd020c63c191f9ed48196ca166f05bd8967731fbae07b21b705f930a819b6912`). Its DEX files and ARM64 `libapp.so` are identical to the ones above. The patches edit the ARM64 library and delete the ARMv7 ones, which they do not cover.
- `lib/arm64-v8a/libapp.so` uses Dart 3.14.0 AOT with compressed pointers and snapshot `6b959e9909a17b8e29b0663a6d99e646`.

RX `p_filesz`, `p_memsz` and `.text` `sh_size` share the size below in every patch order.

| Selection | Size | libapp.so SHA-256 |
| --- | --- | --- |
| Original | `0xb3e930` | `e0214f31826c94f0c34fa4be94066d2503aa811cbde9c567e45b5e2867ff13e7` |
| Premium | `0xb3e930` | `18be9ffdd6d0d1d2e78611405b7198c500ad429d2ac983466ecc52c8fe3dd666` |
| Web portal | `0xb3e954` | `99825e0ef13b431bb128d9d6901ab953d949ad29a7ea85672ddace72d5747d2f` |
| Premium + web portal | `0xb3e954` | `14cdcaf57c5b807dc2406e0f3dd5c4c9ff18b57d9692c4c0d35ba4c754e1bae3` |
| Refresh | `0xb3ff1c` | `92056c9a26c566e4a4d1fa135825ea43419f5f1b1d8a8f0fcf5cd6571aeb058e` |
| Premium + refresh | `0xb3ff1c` | `aaa0aec5b05a8188d4ea9987e2c1dff16cc41b60a3adcf35672826b83ce6d717` |
| Web portal + refresh | `0xb3ff1c` | `b6a48efd9314c7f091a902e389a5f8d2cc21f5866df365365fcdd09d03954b81` |
| All three | `0xb3ff1c` | `8b66af0f0432a27a4c4776744c057bc6c241692083ed3ed99e3346474df48591` |

## Patches

All three are independent and selected by default.

- **Unlock premium** changes local entitlement checks and removes purchase prompts.
- **Load messages from the web portal** requires a saved portal login to use Messages without a subscription.
- **Add pull-to-refresh** uses Flutter’s `RefreshIndicator` to refresh Messages, the regular Attendance week/month/year layouts, School announcements, Grades, Homework, Exams, Praises/remarks, Calendar and the lesson plan through the app’s existing synchronization paths.

## Messages through the web portal
- **Bridge.** Dart sends HTTP through Cronet classes in the app's DEX. `BridgeEdits` wraps the engine returned by `CronetEngine$Builder.build()`, so `MessagesEngine` answers Messages requests in Java and passes every other request on, also in background engines without an Activity.
- **Fail closed.** `MessageEdits` renames `mobile/` to `webmsg/` in the nine Messages and address book paths. If the app falls back to `dart:io`, the server sees an unknown path instead of a mobile Messages request. The other native edits open the local Messages gates only.
- **Session.** The portal session expires overnight and no in-app page can renew it, so `WebSession` logs in again with the saved login. Each account has its own cookies, separate from the app's WebView. A read may be repeated after a renewal; a write only after a redirect, 401 or 403, never after a lost answer.
- **Sync.** `FolderSync` walks the whole web folder and returns only messages that are missing from or differ in the app's own `hebe.db`. The web cursor repeats the last row. The app keeps rows that an answer omits, so a message removed permanently on the web stays in the app. After 14 s the run returns what is finished; a large folder goes on from there next time. A message that cannot be mapped is left out silently, unless nothing in the folder is readable. A message whose request fails fails a sync without other news once, so that the app tries again soon; after that it is left out too, but every sync still requests it.
- **Changes.** Each change is confirmed on the web before it reports success. Importance is a toggle on the web. Lookups cover the newest 500 rows of a folder. A removal that the web already shows counts as done, so a lost answer can be retried. A permanent delete counts as done only if Received, Sent and Deleted were all read to their end, so in a mailbox with more than 500 rows in one of them such a retry keeps failing.
- **Sending.** The app generates new IDs on every retry, so `SendReconciliation` records a fingerprint before the POST and looks the message up in Sent afterwards. Only Sent rows newer than the submission are searched. An unconfirmed message is never posted again: the same text to the same recipients keeps failing until it appears in Sent. The receipt is dropped only if the portal certainly did not process the message, or if the owner withdrew the message or moved it to the trash, where its subject and text identify it. After a message was confirmed later than the app's 20 s limit, the same text counts as its retry for ten minutes, because the app showed a failure. Later it is sent as a new message.
- **Widget.** `WidgetLifetime` holds the widget broadcast open until the Flutter callback finishes, because Android otherwise evicts the process during a cold start.

| App request | Web request |
| --- | --- |
| GET `messages/{received,sent,deleted}/byBox` | GET `api/{Odebrane,Wyslane,Usuniete}Skrzynka`, then `api/WiadomoscSzczegoly`; Received also `api/WiadomoscOdpowiedzPrzekaz`, Sent also `api/WiadomoscOdbiorcy` |
| GET `addressbook` | GET `api/Pracownicy`, `api/Uczniowie`, `api/Opiekunowie` |
| POST `messages/status` (1 = read) | PUT `api/WiadomoscSzczegoly` |
| POST `messages/statuses` (2 = trash, 3 = delete) | POST `api/MoveTrash`, `api/Delete` |
| POST `messages/importance` | PUT `api/WiadomoscWazna` |
| POST `message/withdrawn` | PUT `api/WiadomoscWycofaj` |
| POST `messages` | POST `api/WiadomoscNowa`, for replies `api/WiadomoscOdpowiedzPrzekaz` |

The app answers `{"Envelope", "Status": {"Code", "Message"}, …}` and wraps request bodies the same way. Status codes 100, 108, 110 and 111 trigger account events and must never be returned. Web writes carry `X-V-RequestVerificationToken` and `X-V-AppGuid` from the `VParam` block of the `/App` page.

## Native edit map
Addresses are for the original `libapp.so` above, where file offsets equal virtual addresses in the code segment. After an update, find each target by its Dart symbol, then derive the new pattern. The names match the `name` fields in the code.

| `PremiumEdits` | Address | Effect |
| --- | --- | --- |
| `EvPremiumCapabilityCheck.isSatisfied` | `0xfa8c04` | Returns true |
| `EvPremiumOverrideCapabilityCheck.isSatisfied` | `0xfa8c88` | Returns false. When it is true, `PremiumLockTapOverrider` sends taps to the purchase screen. |
| `BillingLockVisibilityCheck.isSatisfied` | `0xfa8a60` | Returns false, which hides the `PaymentRequiredWidget` lock icons |
| `HebeAccount.getCapabilities` | `0x10c8e8c` | Calls `Set.add` (`0x10fdc28`) instead of `Set.remove` (`0x10f60ec`) for the premium capability |
| `BillingVisibilityCapabilityCheck.isSatisfied` | `0xfcd214` | Branches to its own async false exit, which hides the purchase menu entry and support prompts |

| `MessageEdits` | Address | Dart function |
| --- | --- | --- |
| Messages tab lock | `0xaa4bcc` | `HebeNavigationBuilder.getNavigationBar` |
| mailbox filter | `0xce8908` | Closure in `MessageComponent.getBoxes` |
| Messages sync worker | `0x8b4dc0` | `MessagesSyncWorker` closure in `VanillaSyncInjector` |
| Messages widget refresh | `0x869cb4` | `WidgetSubplugin.onMethodCall` |
| Messages widget action | `0x85a934` | `WidgetHandler.onWidgetAction` |
| Messages data sync | `0x120b978` | `HebeDataSync._getDataset` |
| Messages dashboard lock | `0xe0d110` | `MessageSection.build` |
| Message notification details | `0xe4b074` | `MessageNotificationTile.build` |
| Messages push deep link | `0x126ac80` | `MessagePush.getRedirect` |
| Messages widget selector tap | `0xeed238` | `AccountWidget.build`, shared by all widget types. Calls the added routine at `0x129e930`, which unlocks only the Messages type. |
| Shared ELF sizes | `0xd0`, `0xd8`, `0x12a02f8` | Refresh preserves the selector slot. Installing the web portal after refresh requires no further growth. |
| Deleted list sender | `0xe41ff4` | `_MessageItemContent.build`. Not a gate: Deleted shows the sender instead of the recipients. |

The refresh hooks live in `RefreshEdits` (Messages and shared code) and `SchoolRefreshEdits`. Each hook name ends with its address, and `eduvulcan-refresh.S` explains the register and slot use.

| Refresh hooks | Address | Effect |
| --- | --- | --- |
| Messages views | `0xe439a8`, `0xe43a38`, `0xe43aa8`, `0xe43ad4` | Wrap the empty view, the fallback and the list |
| Messages reload | `0x8792b8`, `0xc5575c`, `0xc55888`, `0xc55994`, `0xc559a0`, `0xc559e8` | For a pull only: force a blocking sync from offset zero, then drop stale results |
| Shared callback and call | `0xe482e0`, `0xe48368` | Tell our closures from Timeline’s, whose throttle stays, and run every step of a pull |
| Shared completion | `0xc11cb8` | Attach `catchError` to our callbacks only |
| Attendance week | `0xcca570`, `0xccafd0`, `0xccbd14`; landscape `0xdd0e80`, `0xdd0ed8`, `0xdd1e4c`, `0xdd1ea4`, `0xdd3150`, `0xdd31a8` | Wrap the vacation, loaded and loading bodies |
| Attendance month | `0xd68f88`, `0xdc9de0`, `0xdc9df8`, `0xdc9e18`, `0xdc9e20` | Wrap the empty view and the list |
| Attendance year | `0xc8babc`, `0xc8bac4`, `0xdd9578`, `0xdd9594`, `0xdd95d8`; landscape `0xdd86bc`, `0xdd871c`, `0xdd8a5c`, `0xdd8a94` | Wrap short and full content |
| School announcements | `0xcf1948`, `0xcf194c`, `0xcf1960` | Build the indicator before Screen and pass it as the body |
| Grades | tabs `0xd77efc`, list `0xe1f704`, `0xe1f708`, diagnostic physics `0xe1b910` | Wrap each existing tab and the subject list |
| Praises and remarks | `0xe466fc`, `0xe469f0`, `0xe46a2c` | Wrap both categories, empty or not |
| Homework | `0xe36274`, `0xe362bc`, `0xe362c0`; landscape `0xd78918`, `0xd78a88` | Wrap the empty view and the list |
| Exams | `0xd70c2c`, `0xd70d7c`; landscape `0xce39fc`, `0xce3b5c` | Wrap the body before Screen |
| Calendar views | `0xd91734`, `0xd91738`, `0xd91868`, `0xd91904` | Make the day-name strip pullable and wrap the screen’s Column |
| Calendar sync | `0xd8fa40`, `0xd8fa44`, `0xd8fa50`, `0xd91f7c`, `0xd92000`, `0xd9205c`, `0xd92060` | Make `warmup` wait for a blocking `_refresh`, for a pull only |
| Lesson plan | `0xe525a8`, `0xe52624`, `0xe526d0`, `0xe526ec`, `0xe54038`, `0xe54054`, `0xe5407c`, `0xe540f0`; landscape `0xc67e14`, `0xc67e18` | Wrap both tabs, including empty and vacation views |
| Account sync | `0xb2adf0`, `0xb2ae88` | Sync the pull’s account, validate the pull, then reload its screen |
| Week and Year returns | `0xf529d4`, `0xf52a1c`, `0xf52a28` | Return the reload’s Future to a pull |
| Payload | `0x129e954–0x129ff1c` | 5,576 bytes, 228 left before the bound at `0x12a0000`. Keep the 36 bytes before it for the web portal selector |

If the payload space runs out, a throwaway build showed that program header 7 (`PT_GNU_PROPERTY`) can become a `PT_LOAD` at `0x12b0000`.

- **Dart constants.** `x22` holds null, true is `x22+0x20` and false is `x22+0x30`. Class ids are two lower than 26.09.01; the script subtracts `TimetableCubit` `4484`.
- **Push notifications.** `HebeDomainCallback.onSync` checks premium at `0x11f95e8` before registering every notification category. Only the premium patch changes the shared predicate.

### School refresh lifecycle

Informacje is the `school_announcements` route. Ogłoszenia (`announcements`), Attendance statistics and kindergarten layouts are separate and unpatched.

- **Drawing.** Every indicator goes around the vertical scrollable inside a tab, so sideways gestures stay with the app. One stage machine, `wrapper`, makes one allocation at a time and returns through a call site of the original function. Only slots in that site’s stack map survive an allocation, and a stale reference left in one breaks the collector. Where the frame no longer tracks the cubit or `BuildContext`, the hook takes it from a callback inside the finished body.
- **Pulling.** The callback reuses Timeline’s closure. Our Context holds the cubit’s type argument and the pull target, which is the cubit itself or a `BuildContext` for the provider lookup. Each pull gets a fresh snapshot Context with the cubit and account, so nothing carries over to the next one. If garbage collections during a provider lookup move that Context to old space, the pull is dropped, because the stores have no write barrier.
- **Syncing.** A pull runs `SchoolAnnouncementCubit.forceRefresh` (`0xb2ada8`), whose domain lookup every school cubit inherits. It awaits a forced sync of one account, then a sync of the visible range where the screen needs one, then the local reload.
- **Stale pulls.** After every await the pull stops if the account changed, the cubit closed, or a Grades tab and `GradesCubit` disagree on the period. Other state changes do not matter, because the reloads read the current date or period themselves. A Grades tab without a period is skipped too, as its reload would only emit an empty state.

### Range sync

`HebeDataSync._getDataset` (`0x120b850`) fetches Attendance and timetables only for Monday plus five days of the previous, current and next week, and Grades, Homework and Exams only for the current semester. The reloads of other ranges only queue a sync, and the Attendance week reload requests nothing.

So a pull on one of these screens calls the same query as its reload, with the domain from `domain()` (`0x9e6f98`) and the component at `0x2b` of the cubit, and passes the result to `synchronizeBlocking` (`0x8791c8`):

| Screen | Class | Query |
| --- | --- | --- |
| Attendance week | 4545 | `0x9e3840` |
| Homework | 4504 | `0xd7a108` |
| Exams | 4513 | `0xd710b0` |
| Grades, current | 4507 | `0xd76438` |
| Grades, summary | 4506 | `0xd73d98` |
| Grades, subject list | 4508 | `0xe1eb20` |

`forceRefresh` has only two awaits, so each step returns to the first one's resume point `0xb2ae88`, whose map keeps the snapshot. The phase is a Smi at `0x1f` of the snapshot. The options hook forces the sync for this return address. A pull on a loading week, or on a list without a subject or period, goes straight to the reload. Attendance month and year and the diagnostic Grades tab have no range sync.

### Calendar sync window

Changing the selected week calls `_refresh` (`0xd91f1c`), which queues a sync without waiting.

A Calendar pull therefore runs the account sync, then `warmup` (class 4484, with the config from `TimetableConfigCubit`’s state). The state itself is a smaller object: passing it makes `warmup` read a day count beyond its end. `warmup` computes the visible span. Its hooks keep cubit, start and end in a Context at `-0x10`, wait for the blocking `_refresh`, then reload through `warmupSpan`. `_refresh` recognises the pull by return address `0xd8fa50` and marks it with a fourth Context slot. Other callers keep the stock path. `TimetableConfigCubit` is looked up with `0x3d308`.

### Lesson plan sync

`PlanCubit` (class 4492) shows one selected day in both tabs and orientations. Its own reloads (`getLessonPlan` at `0xaf4080`, `getSubstitutions` at `0xaf2c2c`) queue a sync and return the cached rows, and the account sync covers only the three weeks above. A lesson plan pull therefore has three awaits:

1. The account sync, as on the other screens.
2. The Calendar's `_refresh` at `0xd91f48` for the selected day. It works on `PlanCubit` because both classes keep the same `TimetableComponent` at `0x2b`. `_refresh` recognises this caller by return address `0xb2ae88`.
3. The local reload of the visible tab, chosen by the state's tab index at `0xb`. Switching tabs reloads the other one anyway.

The second step is the last phase of the range sync above. The sync re-emits the plan state, so the pull does not compare states. `getLessonPlan` and `getSubstitutions` compare the date before they emit.

In landscape only −8 and −0x18 are tracked at `0xc67e18`, and −0x18 holds the title. The wrapper parks the title in the scroll view's `restorationId` (`0x4b`), which the app leaves null, and clears that field afterwards.

## Disassembly
Blutter commit `fe935fd003462a8e124b99e0c5a5aef5a28de5fc` supports this snapshot. It reports one harmless analysis error near `0x8d0894`. Search the generated assembly by address and inspect the object pool in `pp.txt`.

### Rebuild the refresh hooks

From the repository root with Android NDK LLVM 21 on PATH, run the following for analysis only.

```bash
work="$(mktemp -d)"
clang --target=aarch64-linux-android32 -c docs/eduvulcan-refresh.S -o "$work/refresh.o"
ld.lld -T docs/eduvulcan-refresh.ld "$work/refresh.o" -o "$work/refresh.elf"
llvm-readelf -r "$work/refresh.elf"
llvm-objdump -d "$work/refresh.elf"
llvm-objcopy --dump-section .payload="$work/payload.bin" "$work/refresh.elf" "$work/copy.elf"
```

Expect no relocations. Compare each section with `RefreshEdits` and `SchoolRefreshEdits` using its linker address. Use PC-relative `adrp` and `add` for mapped return addresses. A relocation-free file can still contain invalid absolute addresses. Keep the payload frameless and free of calls and safepoints. Preserve Dart SP (x15), FP (x29), LR (x30), pool (x27), heap (x28), thread (x26) and null (x22). Check caller PCs before suspension.

In Blutter after `app.LoadInfo()`, use `ReversePc::FindStackMap` at each relocated return PC. Resolve the entry with `CompressedStackMaps` at PC minus code start. Read `IsObject(i)` from FP−8 downwards. Unlisted outgoing argument slots are tagged.

| Return PC | Relevant FP offsets |
| --- | --- |
| `e43ab0` | −8 and −0x18 tracked, −0x28 untracked |
| `e43ad4`, `e43ae0` | −0x20 tracked |
| `e4836c`, `e48378` | −0x10 tracked |
| `c55988` | −0x18 untracked |
| `c55994`, `c559a4` | −0x18 and −0x20 tracked |
| `c559dc`, `c559e8` | −0x20 tracked |
| `8792b4` | −0x28 tracked |
| `c11cc0` | −8 untracked, two tagged outgoing slots |
| `cca578`, `ccafd8`, `ccbd1c` | −0x10, −8 and −8 respectively tracked, −0x28 raw |
| `dd0e80`, `dd1e4c`, `dd3150`, `dd9578` | −8 tracked, −0x10 raw |
| `cf194c` | −8 and −0x10 tracked, −0x18 raw |
| `e362c0` | −8 (child) tracked; callback and stage in tagged argument slots |
| `d78918` | 7 spill slots, −8, −0x10 and −0x18 tracked |
| `d70c2c` | 10 spill slots, −8, −0x10, −0x18, −0x20, −0x28 and −0x30 tracked |
| `ce39fc` | 7 spill slots, −8, −0x18, −0x20 and −0x28 tracked |
| `c8babc`, `dc9de0`, `dc9e18`, `dd86bc`, `dd8a5c` | Consumed tagged builder arguments at +0x10, +0x18 and +0x20 hold child, callback and Smi stage |
| `b2ae88` | −0x10 holds the original cubit or the pull snapshot |
| `d8fa44` | Only −8 tracked. The three pushed arguments are tagged outgoing slots |
| `d8fa50` | −8 and −0x10 tracked |
| `d92000` | −8, −0x10 and −0x28 tracked |
| `d92048` | −8, −0x10 and −0x18 tracked |
| `d92060` | Only −8 tracked. The options object is read from the outgoing slot |
| `e526d0`, `e54038` | −8 and −0x10 tracked. The builder arguments at +0x10, +0x18 and +0x20 hold child, callback and stage |
| `c67e18` | −8 and −0x18 tracked, −0x10 raw |
| `d91738` | −8, −0x10, −0x20, −0x28 and −0x30 tracked |
| `d91868` | −8 to −0x20 tracked, −0x30 raw |

## App behavior
- **Success.** `EnvelopeResponseVerifierInterceptor` (`0x1019fb0`) accepts only status code 0. The app retries only GET requests.
- **Paging.** `SyncListWorker.makeRemoteSync` (`0xa8f3f0`) starts with `lastId=-2147483648` and asks for another page only after exactly 500 rows. There is no details request, so every row needs its body and attachments.
- **Message** (`Message.fromJson`, `0x865b80`). Required: `Id`, `GlobalKey`, `ThreadKey`, `Subject`, `Content`, `SentAt`, `Status` and `Sender`, plus the lists `Receiver` and `Attachments`. `Folder` is 1 received, 2 sent, 3 deleted.
- **Stored rows.** `id` is the only primary key, so a moved message replaces its old row. `MessagesSyncWorker.doPostProcess` (`0xf5dd28`) overwrites `Folder` and `Owner`.
- **Recipients.** A sent message without recipients breaks the list (`Message.initials`, `0xe42dd0`). In Deleted, `doPostProcess` drops recipients with another mailbox key unless the sender has the owner's key, and the preview fails when none remain (`Message.receiversSummary`, `0xc676b8`).
- **Contacts.** `ContactsSyncWorker.doPostProcess` (`0xf5daa4`) stores `Id` as `<mailbox key>-<GlobalKey>`. Only `GlobalKey` is the web recipient key. Groups are `P` employees, `U` pupils and `O` guardians.
- **Sending.** `MessageComponent.sendMessage` (`0xceb18c`) uses the new `GlobalKey` as the `ThreadKey` of a new message. A reply passes on the stored `ThreadKey`, which the bridge sets to the web list row's key.
- **Failures.** While Messages is open, the app repeats a failed request about once a second. `WebSession` therefore fails without contacting the portal when there are neither cookies nor a usable login.
- **Databases.** The app opens `credentials.db` and `hebe.db` with `sqflite`, so it shares Android's SQLite with the helper. `AppDatabase` still replaces the default error handler, which deletes a database that looks corrupt.

## Portal behavior
- **Two keys per message.** `apiGlobalKey` from `WiadomoscOdpowiedzPrzekaz` differs from the one in the folder list and in `WiadomoscSzczegoly`. Match the reply context by numeric `id` and mailbox. In a reply, `odpowiedziana` is the list row's key and `watekGlobalKey` is the reply context's key.
- **Missing list fields.** Folder rows have no body, thread key or sender mailbox key, and the portal does not say when a received message was read.
- **Reading.** GET `WiadomoscSzczegoly` does not mark a message as read. The PUT does.
- **Read counter.** `nieprzeczytanePrzeczytanePrzez` is unread, then read, as `x/y`.
- **Login page.** An expired session can end in HTTP 200 with login HTML, so a status check alone is not enough.
- **Rejected login.** The wording of the wrong-password page was never captured. A saved login is deleted only when a visible error mentions `hasł`. Any other returned login form, and any 4xx answer except 408 and 429, counts as a failure and is retried after a pause, three times at most.

## Approaches that failed
- **Reusing an app session.** The authenticated "Add access" page, its cookies, and opening Messages in that same WebView all ended at the login form. The app's bearer token was not sent to other addresses.
- **Keeping the login cookies.** Skipping the cookie clear after registration (`0xe81044`) worked only until the session expired overnight. This is why the patch saves the login.

## Validation

- **Automated.** Tests cover hook bytes, branch targets and payload hashes. With the original archive they also check the DEX hashes, all native patch orders, ELF sizes, unrelated bytes and rejection of modified inputs. On 26.09.02 (1042), the complete APKS fixture and all seven patch selections passed, and Morphe Desktop 1.19.1 applied all three patches to produce the expected all-three `libapp.so` hash (`8b66af0f0432a27a4c4776744c057bc6c241692083ed3ed99e3346474df48591`).
- **Pending, 26.09.02.** Device installation, startup and pull-to-refresh checks were not run for 1042 because no device was attached. The emulator, Galaxy S25 and web portal results below were recorded on 26.09.01 (1037) and remain the reference behavior.
- **Emulated.** An ARM64 emulator with a moving collector, driven by the app’s own stack maps, ran every wrapper and pull path at two image bases. It is not in the repository and does not run Flutter or the network. It missed one Calendar crash (`code_descriptors.cc: 825`), because its test filled a frame slot by hand that the app had just reused. Emulate the app’s own code up to a hook.
- **On a Galaxy S25** (API 37, Polish, no subscription, two registers, 2026-12-23), with scripted drags, no crash. This was the build before the range sync, which has only been emulated:

| Screen | Checked |
| --- | --- |
| Messages | Pulls in all folders, folder change during a pull, unread state, overlapping pulls, pagination, offline cache and reconnect. Refresh alone keeps the locked screen |
| Attendance week | Populated and holiday pages, sideways drift and swipe, day change during a pull, landscape |
| Grades | Current, summary, empty semester, subject list, semester and register change during a pull |
| Praises and remarks | Both categories, swipe, drift |
| School announcements | Empty list only |
| Homework, Exams | Empty and populated weeks, week change during a pull, a week across two months, landscape (Exams empty) |
| Calendar | Week tab, backgrounding during a pull. Portrait only, as in the app |
| Lesson plan | Both tabs, tab change and rotation during a pull, landscape, overlapping pulls, an empty day six weeks back |
| Dashboard, Timeline | Own indicators still work |
| Web portal, before the runtime refactoring | Contacts, composer, attachments, read, star, trash, delete, withdrawal, account switching, rejected password, overnight renewal, reboot, background widget |

- **Short pages.** On holiday Attendance, Exams and empty Homework pages a pull must start on the text, not in the blank area below. A Calendar pull starts on the day names.
- **Not verified, refresh.** Attendance month and year and the diagnostic Grades tab, which neither register offers (its empty and loading views have no indicator); offline pulls, timeouts and retry on school screens; a controlled server change; sync counts; populated announcements; an empty praises or remarks category; editing during a pull; the mobile Messages backend; real-finger drags.
- **Not verified, web portal.** Request counts, empty folders, timeouts, partial progress, the current widget, subscribed accounts, live sending and replies, push delivery and links, saved login removal, 2FA, consent, proof of work, folder moves, recipient-side withdrawal, other languages, API 32 and fresh installs.

## Testing an update

```bash
EDUVULCAN_TEST_ARCHIVE=/absolute/path/to/original.xapk ./gradlew build generatePatchesList --no-daemon
```
