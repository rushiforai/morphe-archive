# eduVULCAN analysis

## Supported build
- Package: `pl.edu.vulcan.hebe.ce`, version `26.09.01 (G)` (version code `1037`), ARM64, Android 12L / API 32+, target SDK 36
- Original archive: APKPure XAPK with the base APK plus ARM64, hdpi, English and French splits, SHA-256 `51676ff5b4f52c48fc5d9a8d5888904b83c7f9575d5a2b5e8093e69d34ccad49`.
- `classes.dex` `6c47630a8656be6f5e2a1b17fdc1f1fe3e28632bb3c7bf59759f3d9d00b3dd60`; `classes2.dex` `9075412a8d65396d0e28556affcb21a34fa45289c87ebc9490da62d21b5f499a`.
- `lib/arm64-v8a/libapp.so` uses Dart 3.14.0 AOT with compressed pointers and snapshot `6b959e9909a17b8e29b0663a6d99e646`.

RX `p_filesz`, `p_memsz` and `.text` `sh_size` share the size below in every patch order.

| Selection | Size | libapp.so SHA-256 |
| --- | --- | --- |
| Original | `0xb3e3a0` | `c64f7c56544fc1f908e21924c6db69b673315a0aeabdaf74892832e05d8bf364` |
| Premium | `0xb3e3a0` | `b88c0dc720942a5fd024831bb2a700eb9b2a3fbb11267e1adc2adb6b326e24c1` |
| Web portal | `0xb3e3c4` | `7e45e51bdf5b5767b928db4a2a8aa9e22197004faf5ca8fca04005de547be8ae` |
| Premium + web portal | `0xb3e3c4` | `6e108a734c0a783782488a840aca70ef504c4a1a86d5a8d1cbbb89f5ba77f26f` |
| Refresh | `0xb3f0c0` | `247c2276bd8d82b562007befc9b70638d3ad417e904bf8ccdc365a83ce43e6b9` |
| Premium + refresh | `0xb3f0c0` | `8ee4454cbbba7cbb7e242f177b0fa94340e5cba1867ae94f728de732ae973764` |
| Web portal + refresh | `0xb3f0c0` | `1a0f8be6fd459e2b0a6d97514942e6546c6194fd1015919c15f2c29f610b33ee` |
| All three | `0xb3f0c0` | `1dd0f2f3048acb147908faacc3a7fd73ddd45b4a41ae3a5f3e9509402a90b5a3` |

## Patches

All three are independent and selected by default.

- **Unlock premium** changes local entitlement checks and removes purchase prompts.
- **Load messages from the web portal** requires a saved portal login to use Messages without a subscription.
- **Add pull-to-refresh** uses Flutter’s `RefreshIndicator` to refresh Messages, the regular Attendance week/month/year layouts and School announcements through the app’s existing synchronization paths.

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
| `EvPremiumCapabilityCheck.isSatisfied` | `0xfb1f04` | Returns true |
| `EvPremiumOverrideCapabilityCheck.isSatisfied` | `0xfb1f8c` | Returns false. When it is true, `PremiumLockTapOverrider` sends taps to the purchase screen. |
| `BillingLockVisibilityCheck.isSatisfied` | `0xfb1d5c` | Returns false, which hides the `PaymentRequiredWidget` lock icons |
| `HebeAccount.getCapabilities` | `0xf3caf8` | Calls `Set.add` (`0x10fc808`) instead of `Set.remove` (`0x10f7654`) for the premium capability |
| `BillingVisibilityCapabilityCheck.isSatisfied` | `0xfd6f20` | Branches to its own async false exit, which hides the purchase menu entry and support prompts |

| `MessageEdits` | Address | Dart function |
| --- | --- | --- |
| Messages tab lock | `0xa08d60` | `HebeNavigationBuilder.getNavigationBar` |
| mailbox filter | `0xc2e608` | Closure in `MessageComponent.getBoxes` |
| Messages sync worker | `0x8b838c` | `MessagesSyncWorker` closure in `VanillaSyncInjector` |
| Messages widget refresh | `0x86d354` | `WidgetSubplugin.onMethodCall` |
| Messages widget action | `0x85dfd4` | `WidgetHandler.onWidgetAction` |
| Messages data sync | `0x120c574` | `HebeDataSync._getDataset` |
| Messages dashboard lock | `0xe0b2cc` | `MessageSection.build` |
| Message notification details | `0xe491dc` | `MessageNotificationTile.build` |
| Messages push deep link | `0x126cb1c` | `MessagePush.getRedirect` |
| Messages widget selector tap | `0xeeb050` | `AccountWidget.build`, shared by all widget types. Calls the added routine at `0x129e3a0`, which unlocks only the Messages type. |
| Shared ELF sizes | `0xd0`, `0xd8`, `0x12a02f8` | Refresh preserves the selector slot. Installing the web portal after refresh requires no further growth. |
| Deleted list sender | `0xe40164` | `_MessageItemContent.build`. Not a gate: Deleted shows the sender instead of the recipients. |

| `RefreshEdits` | Address / range | Effect |
| --- | --- | --- |
| `Messages refresh options` | `0x87c95c` | Sets force on the freshly built default options only for the marked manual caller at `0xb87c7c` |
| `Shared refresh completion` | `0xb3fdb8–0xb3fdc4` | Marked `RefreshIndicator` callbacks get `_Future.catchError` with `FutureExtensions._ignore`; normal completion and other indicators are unchanged |
| `Messages refresh reload` | `0xb87a34` | Detects caller PC `0xe464d4`, saves the selected folder/state and enters the marked blocking path; other callers replay original code |
| `Messages refresh limit` | `0xb87b60` | Forces the marked manual reload to offset zero while preserving limit calculation and arguments |
| `Messages refresh resume` | `0xb87c6c` | After the worker await distinguishes dataset/worker/null phases, keeps the dataset at `-0x18`, and validates state/lifecycle |
| `Messages refresh sync` | `0xb87c78` | Routes only the marked manual path to `blocking`; ordinary reloads use the original `Data.synchronize` |
| `Messages refresh rows` | `0xb87cc0` | After the local await drops stale, closed-cubit or null results before emitting; normal copy path resumes at `0xb87cc4` |
| `Messages refresh empty` | `0xe41b14` | Routes the empty-list branch through the shared RefreshIndicator wrapper without losing the localized empty child |
| `Messages refresh fallback` | `0xe41ba4` | Routes the fallback SizedBox through the same wrapper; scrollable physics set to `AlwaysScrollableScrollPhysics` |
| `Messages refresh allocation` | `0xe41c14` | Frameless stages preserve builder/controller roots across `ListView`, `SingleChildScrollView`, context, closure and indicator allocation |
| `Messages refresh populated` | `0xe41c40` | Sets the populated list physics and keeps the original constructor and Expanded layout |
| `Shared refresh callback` | `0xe46448` | Recognize our closure markers and preserve Timeline’s throttler for ordinary callbacks |
| `Shared refresh invoke` | `0xe464d0` | Dispatch lookup, Messages reload or a school pull through the mapped call site |
| Pull-to-refresh payload | `0x129e3c4–0x129f0c0` | 3,324 bytes. Keep the preceding 36 bytes for the web portal selector |

| `SchoolRefreshEdits` | Hook sites | Effect |
| --- | --- | --- |
| Week portrait | `0xc0fc48`, `0xc106a8`, `0xc113ec` | Wrap the vacation, loaded and loading scroll views inside the Scaffold. Keep the floating action button and horizontal date controls |
| Week landscape | `0xdcf658`, `0xdd0634`, `0xdd1938` | Use each CustomScrollView allocator return and builder epilogue to wrap the existing vertical scrollable |
| Month | `0xdc85c0`, `0xdc85f8`, `0xd673b8` | Give empty content a scroll view and the populated list always-scrollable physics |
| Year portrait | `0xbc6bc0`, `0xdd7d60`, `0xdd7dc4` | Wrap the outer list widget. Make short Padding scrollable and set populated list physics |
| Year landscape | `0xdd6ea8`, `0xdd7248` | Wrap either the short CustomScrollView or full SingleChildScrollView |
| School announcements | `0xc37c24`, `0xc37c28`, `0xc37c3c` | Build the indicator before Screen and pass it as the body. Preserve the existing provider and cubit |
| Account sync | `0xcf4d78`, `0xcf4e10` | Resolve the captured cubit's domain, then validate the pull before dispatching its local reload |
| Week and Year returns | `0xf5f5d0`, `0xf5f618`, `0xf5f624` | Return the Future only to the manual caller at `0xcf4e18`. Preserve the non-HebeCE null return |

- **Dart constants.** `x22` holds null, true is `x22+0x20` and false is `x22+0x30`.
- **Push notifications.** `HebeDomainCallback.onSync` checks premium at `0x11fa6e8` before registering every notification category. Only the premium patch changes the shared predicate.

### School refresh lifecycle

The Polish routes are Frekwencja (regular Attendance) and Informacje (`school_announcements`). Ogłoszenia (`announcements`), Statistics and kindergarten layouts are separate. Wrap only the vertical scrollable within a tab. Keep Flutter’s default gesture handling. SingleChildScrollView stores physics at `0x1f`, while ListView and CustomScrollView use `0x1b`.

Messages uses true as its callback marker. Portrait Week uses false and reads its cubit through the captured BuildContext. Landscape Week and Informacje capture their cubits directly. Month and Year use provider lookup. Their four type-argument markers are in the object pool at `0x40820`, `0x3dad8`, `0x5ccb8` and `0x40830` respectively.

A school pull snapshots the cubit, state and selected account in a fresh Dart Context (class 30). It reuses `SchoolAnnouncementCubit.forceRefresh` at `0xcf4d30`. All four cubits inherit the same domain lookup. The method constructs a single-domain list and forced options, then awaits `DataSynchronizationComponent.synchronize` at `0xcf4e0c`. This can update other datasets in the selected account. Passing no domains would enumerate all synchronizable domains.

Before the second await, discard the reload if the account or state changed or the controller is unavailable or closed. Dispatch by build-specific class ID to Year (4546), Week (4547), Month (4550) or announcements (4492). The original announcements receiver bypasses the snapshot checks. Week keeps its stock `synchronize: false` event path. Its local `getAttendances` alone only queues WorkBus work. The original second await at `0xcf4e20` covers the local reload. The marked callback handles errors through the shared completion hook.

## Disassembly
Blutter commit `fe935fd003462a8e124b99e0c5a5aef5a28de5fc` supports this snapshot. It reports one harmless analysis error near `0x8d3e98`. Search the generated assembly by address and inspect the object pool in `pp.txt`.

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
| `e41c1c` | −8 and −0x18 tracked, −0x28 untracked |
| `e41c40`, `e41c4c` | −0x20 tracked |
| `e464d4`, `e464e0` | −0x10 tracked |
| `b87c60` | −0x18 untracked |
| `b87c6c`, `b87c7c` | −0x18 and −0x20 tracked |
| `b87cb4`, `b87cc0` | −0x20 tracked |
| `87c958` | −0x28 tracked |
| `b3fdc0` | −8 untracked, two tagged outgoing slots |
| `c0fc50`, `c106b0`, `c113f4` | −0x10, −8 and −8 respectively tracked, −0x28 raw |
| `dcf65c`, `dd0638`, `dd193c`, `dd7d64` | −8 tracked, −0x10 raw |
| `c37c28` | −8 and −0x10 tracked, −0x18 raw |
| `bc6bc0`, `dc85c0`, `dc85f8`, `dd6ea8`, `dd7248` | Consumed tagged builder arguments at +0x10, +0x18 and +0x20 hold child, callback and Smi stage |
| `cf4e10` | −0x10 holds the original cubit or the pull snapshot |

## App behavior
- **Success.** `EnvelopeResponseVerifierInterceptor` (`0xfec674`) accepts only status code 0. The app retries only GET requests.
- **Paging.** `SyncListWorker.makeRemoteSync` (`0xf50b78`) starts with `lastId=-2147483648` and asks for another page only after exactly 500 rows. There is no details request, so every row needs its body and attachments.
- **Message** (`Message.fromJson`, `0x869220`). Required: `Id`, `GlobalKey`, `ThreadKey`, `Subject`, `Content`, `SentAt`, `Status` and `Sender`, plus the lists `Receiver` and `Attachments`. `Folder` is 1 received, 2 sent, 3 deleted.
- **Stored rows.** `id` is the only primary key, so a moved message replaces its old row. `MessagesSyncWorker.doPostProcess` (`0xac6b24`) overwrites `Folder` and `Owner`.
- **Recipients.** A sent message without recipients breaks the list (`Message.initials`, `0xe40f40`). In Deleted, `doPostProcess` drops recipients with another mailbox key unless the sender has the owner's key, and the preview fails when none remain (`Message.receiversSummary`, `0xb9ddec`).
- **Contacts.** `ContactsSyncWorker.doPostProcess` (`0xac6690`) stores `Id` as `<mailbox key>-<GlobalKey>`. Only `GlobalKey` is the web recipient key. Groups are `P` employees, `U` pupils and `O` guardians.
- **Sending.** `MessageComponent.sendMessage` (`0xc30e8c`) uses the new `GlobalKey` as the `ThreadKey` of a new message. A reply passes on the stored `ThreadKey`, which the bridge sets to the web list row's key.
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
- **Keeping the login cookies.** Skipping the cookie clear after registration (`0xe7f284`) worked only until the session expired overnight. This is why the patch saves the login.

## Validation

- **Automated checks** cover hook bytes and branch destinations. Archive tests verify the original DEX hashes, all native patch orders, ELF sizes, unrelated bytes and rejection of modified inputs. These tests do not execute Dart.
- **School wrappers.** ARM64 emulation at two image bases covered the 13 wrapper paths with simulated allocators, moved roots, reload dispatch and stale account, state and controller checks. This does not exercise a live Dart collector or network.
- **Device coverage.** The earlier Week portrait prototype preserved the selected date and tab on straight and diagonal pulls on a Galaxy S25. Horizontal swipes still changed tabs and weeks. Repeat on the current payload. Month and Year were unavailable on that profile. All school layouts still need live sync, offline retry, navigation during sync, repeated pulls and empty-to-populated checks.
- **Earlier checks** included Unicorn simulations at two image bases with moved references. Morphe Desktop 1.19.1 produced the expected native hashes for all seven selections. Only web portal builds included `webmsg/` and the Java helper.
- **Galaxy S25** (API 37, Polish, no subscription) with the web portal and refresh, with and without Premium, showed the spinner settling in all folders on repeated pulls under 60 seconds apart. Overlapping swipes showed one spinner. Pagination, offline cache, reconnect, tab switches, backgrounding and memory pressure passed. Refresh alone preserved the locked screen.
- **Earlier device checks** before runtime refactoring covered contacts, composer, attachments, read, star, trash, delete, withdrawal, account switching, rejected passwords, overnight renewal, reboot and the background widget.
- **Still unverified** are request counts and folder isolation, empty folders, timeouts, partial progress, the current widget, subscribed accounts, live sending and replies, push delivery and links, saved login removal, 2FA, consent, proof of work, folder moves, recipient-side withdrawal, other languages, API 32 and fresh installs.

## Testing an update

```bash
EDUVULCAN_TEST_ARCHIVE=/absolute/path/to/original.xapk ./gradlew build generatePatchesList --no-daemon
```
