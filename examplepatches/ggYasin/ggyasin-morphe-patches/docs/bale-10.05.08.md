# Bale 10.05.08 compatibility

## Input provenance

Original APK: `ir.nasim`, version `10.05.08 (180792)`, minimum SDK 24, target SDK 35.
Downloaded on 2026-11-30 from the publisher's link `https://bale.ai/apk/bale.apk`.
SHA-256: `5b55839a6a933e53fcd75ef65117bb4020f1df4e8b23e47c6e7629d14a7f6883`.
Publisher certificate SHA-256 (O=Elenoon):
`01e57ffe9c7250e08d804c3e6bdfce097807bf5a9b30577629c9eb1b0422494c`.
`https://download.ble.ir/apk/latest` serves the same version and certificate, but
its DEX files differ, so the patches are tested only against the bale.ai file.

The app is R8-obfuscated. Server calls are protobuf RPCs whose method paths
(`/bale.<service>.v1.<Service>/<Method>`) and `ai.bale.proto.*` classes keep their
names, and each fingerprint is anchored on one of them where the method has one.
Obfuscated class names are pinned to this build.

## Version-specific edits

| Patch | Method | Edit |
|---|---|---|
| (dependency) | `Lir/nasim/bg7;->O(Landroid/content/Context;)Z` | Returns false. Otherwise a non-publisher signature yields `WrongSignature` in `ng8`. |
| Hide read receipts | `Lir/nasim/mk6;->K0(Lir/nasim/ikh;J)V` (`Messaging/MessageRead`, its only sender) | Posts the success message `dk6` to its own actor and returns, so local read state is updated without a request. |
| Hide typing status | `Lir/nasim/axg;->Z(Ljava/lang/Object;)V` | Returns early for start-typing messages (`zwg`). Stop-typing is only scheduled after a start, so it is never sent either. |
| Appear offline | `Lir/nasim/uwg;->Z(Ljava/lang/Object;)V` | The single read of the online flag `l0` before `Presence/SetOnline` becomes `false`. |
| Hide story views | `Lir/nasim/qmp;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;` | Returns `Unit` before building the only `ReactToStory` request with reaction type `View`. Stories are still marked seen locally. |
| Do not count channel post views | `Lir/nasim/eqf;->d(...)` (`Abacus/GetMessagesViews`) | Removes the `setIncrement(true)` call; counts are still fetched. |
| Keep deleted messages | `Lir/nasim/l9p;->o(Lai/bale/proto/MessagingOuterClass$UpdateMessageDelete;)Lir/nasim/hap;` | Hands the parsed update to `BaleMessages.onRemoteDelete` and returns null, the value it already returns for an update without a peer. The update loop (`byf`, `qrl`) skips null updates and still advances its sequence state, so no resync is triggered. Own deletions go through `pte`/`fxe.m1` and remove messages locally first. |
| (marker) | extension | For each message still stored (`o17.V(fxe.q1(peer), date, rid)`) with text or a caption, rebuilds the content with `p0.e(content, text + "🗑 Deleted")` and sends it as a content-changed update (`gap`) through `fxe.d0.k1`, the router that applies server edits. The open chat and quoted copies update as for a real edit. |
| Keep edit history | `Lir/nasim/l9p;->n(...UpdateMessageContentChanged;)Lir/nasim/gap;` | The built `gap` goes through `BaleMessages.onRemoteEdit`, which appends the stored text below the new text. Skipped for your own edits (updater equals `vef.i.b`), unchanged text and non-text content. |
| Allow copy, forward and save | `Lir/nasim/xya;->a(Ljava/lang/Object;Lir/nasim/i96;)Ljava/lang/Object;` | The restricted states `v76.e` (copy, forward, save) and `v76.f` (forward) become `v76.g` (none). This collector feeds both the chat screen and `ng8.G`. |
| Remove ads | `Lir/nasim/zge;->C(ILir/nasim/k96;)Ljava/lang/Object;` (spot `UNDER_PEER`) | Returns null, as on a failed request. |
| Remove ads | `Lir/nasim/zge;->v(ILir/nasim/k96;Z)Ljava/lang/Object;` (spots `BOT`, `SPONSORED_MESSAGE`) | Returns null, as on a failed request. |
| Remove ads | `Lir/nasim/zge;->u(Lir/nasim/k96;)Ljava/io/Serializable;` (spot `DIALOG`, chat list) | Returns the empty list `fe8.s`, as on a failed request. |
| Remove ads | `Lir/nasim/d4m;->x1(Lir/nasim/pi9;)Ljava/lang/Boolean;` | Every remote flag check (`az3.q` → `d4m.O1`) consults this override first. `BaleFlags.override` forces the sponsored-message, chat-list banner, card-to-card banner, go-to-bottom and ad-promotion flags off. |
| Hide my phone number (off by default) | account info composable in `Lir/nasim/jbe;` | The displayed result of `jbe.B(phone)` goes through `BalePhone.mask`. The copy actions in `x7` call `jbe.B` themselves and still copy the full number. |

## Verification

Statically verified only: all patches apply with Morphe CLI 1.19.1, the output
is signed and 16 KB-aligned, and the patched methods were checked by
disassembly. Not yet observed running.

Device checklist, with a second account to watch from:

1. Login works (SMS code autofill may not, as it depends on the signature).
2. Notifications arrive with the app closed. Firebase may reject a re-signed app.
3. No read tick, typing indicator or online status; story and channel post
   views are not counted.
4. A message the other account deletes for everyone stays, also after a restart,
   and a text message gets a "🗑 Deleted" line.
5. When the other account edits a message, the old text shows below the new one.
6. Your own deletions and edits still work, without markers.
7. In a protected group or channel, copy, save and forward are offered.
8. No banner under the chat title, no ads in the chat list, no sponsored messages.
9. With **Hide my phone number**, the account info screen shows dots.

## Known limits

- Using **Mark as read** in the chat list still sends `MarkDialogsAsRead`.
- Unread counts can return after a full resync, because the server never hears
  about reads.
- Deletions from your other devices are ignored too.
- The server can still refuse to forward protected content.
- The deleted line and edit history are added to text and captions only; stickers and
  similar messages are kept without a marker. They are local changes, so they are gone
  after a reinstall or if the app reloads that message from the server.
- Bots that edit their messages often build up a long history.
- Labels are Persian when the phone's language is Persian, English otherwise.

## Not ported from Re:TeleVIP

- **Local Premium:** not done, as it would unlock paid features without paying.
- **Self-destructing media:** Bale's message protocol has no view-once or timer fields.
  The self-destruct strings in the APK belong to the bundled Telegram photo-editor widget.
- **Translate, Hijri and Persian dates, liquid glass:** Bale has no built-in translator,
  already shows Persian dates, and the glass look is a cosmetic theme.
- **Faster downloads:** chunk sizes come from a server-tuned bandwidth optimizer
  (`app.android.file.bandwidth_optimizer_*`); changing them blind risks slower downloads.
- **Settings screen inside the app:** patches are chosen when patching instead.
