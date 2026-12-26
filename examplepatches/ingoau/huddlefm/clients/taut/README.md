# HuddleFM for Taut

Control HuddleFM from Slack’s huddle toolbar with [Taut](https://github.com/jeremy46231/taut). The plugin uses Slack’s own components and the huddle’s [Chime data channel](../../docs/data-channel.md). No extra server setup required.

## What it does

The player sits next to the thread button in the huddle window, or at the bottom of Slack when that window is closed. It shows artwork, the current song, play/pause and next. In narrow windows it shrinks to a music note, then disappears when Slack hides screen sharing.

Click the player or music note to open the controls.

- Drag the seek bar, hover to preview a time or adjust the volume. When idle, choose **Play something** or **Load a saved session**.
- Search or paste a link. Click the sparkle for **Recommended**, **Recently added** and **Discover**. With Jellyfin linked, you can also search your library, pick episodes and resume films.
- Drag songs to reorder them or double-click to play now. Each song’s menu lets you move it up, down, first or last, remove it or keep an autoplay pick with **Add to queue**.
- In music mode, **Lyrics** follows the current line. Click a line to jump to it.
- Choose **Take over** if there’s no host.
- **Settings** shows the same options you can change in Slack, grouped under **Session**, **Host** and **You**. Open **Accounts and more in Slack** to link accounts. **End session** lets you save before leaving.
- **Start HuddleFM** invites the bot. The plugin searches for names containing HuddleFM and defaults to the last bot it heard. If several match, you can choose one and change it later.
- Hover over a disabled control to see who can use it. If the bot declines a request, the player tells you why.
- Use media keys to play, pause, skip or go back.

The bot applies the same HuddleFM permissions as the Slack player and records your actions in the audit log as data channel events.

### Options

Find these under **Preferences → Taut → HuddleFM** in Slack.

- **Shrink HuddleFM’s message** collapses the thread player to one line while the toolbar player is visible. On by default.
- **Hide HuddleFM’s tile** hides the bot in the grid. Video mode still shows the screen share. Off by default.
- **Hide music captions** filters the bot out of the huddle overlay and Captions tab. On by default.
- **Media keys** enables keyboard controls and shows the song in your system’s media controls. On by default.

## Build and install

[Download `HuddleFM.js` or copy its link](https://ingoau.github.io/huddlefm/#plugins) for the latest build from `main`. For branches and PRs that change the plugin, get `huddlefm-taut-plugin` from the **Client plugins** workflow.

For a local build, run `npm install` in a Taut checkout, followed by the build command below.

```sh
npm run build:user-plugin -- /path/to/huddlefm/clients/taut/HuddleFM.tsx
```

The build writes `HuddleFM.js` next to the source. Install and enable it in **Preferences → Taut**, then join a huddle with HuddleFM. Look for `[Taut] [HuddleFM]` in DevTools (`Ctrl`+`Alt`+`I` or `Cmd`+`Option`+`I`).

For live rebuilds, link `HuddleFM.tsx` to `plugins/HuddleFM.tsx` and `../core` to `core` beside `plugins/` in a Taut checkout. Start Taut’s dev server.

## How it's put together

- `../core/` has no Taut in it, and the [Slick plugin](../slick/) shares all of it: the protocol client (`protocol.ts`), the bar and popover (`panel.tsx`), which draw with a kit of Slack components (`kit.ts`), the media keys (`media-keys.ts`), and `mod.tsx`, which has the data channel, the kit made of Slack's components, and the patches that place the bar and hide the tile, the captions and the player message.
- `HuddleFM.tsx` is the Taut side: its options, and the `Host` it hands `mod.tsx`, Taut's way of reaching Slack's components, store, members and messages.

### Reaching the data channel

Slack's huddle session (from `HuddleConnectionManager.getInstance().getHuddlesSdk()`) takes data channel subscribers through `addDataChannelSubscriber`, and hands each one Chime's `AudioVideoFacade` once audio connects. The plugin adds one to every session, which it catches by wrapping `setHuddlesSdk`. A new session gets its subscriber list from `initialize`, which runs after that, so the plugin adds itself only once `initialize` has started. Then it uses the facade's `realtimeSendDataMessage` and `realtimeSubscribeToReceiveDataMessage` on its own topic. Slack's own messages use other topics, so it doesn't notice.

### Slack's pieces it relies on

These are Slack's internals, so any Slack release can change them:

- `HuddleToolbarThreadButton`, to place the bar after it, and its `className` and `buttonToggledOnClassName` for the toolbar's look
- for the tile, the views that lay out the huddle's tiles (`HuddleCompactVideoPane`, `HuddleCompactAudioPane`, `HuddleGridContainer`, `GridPicker`, `MiniSideBySideLayoutComponent`, `MinimizedSelfLayoutComponent` and `HuddleVideoStrip`), rendered with Taut's `StateView` over state where the bot's peers in `peers.byId` have no `isConnected` and it's left out of each call's `pendingUsers` in `allCalls.byId` and each huddle's `lastInviteStatusByUser` in `huddlesCanvas.byHuddleId`, as Slack counts, sizes and pages tiles from only connected peers; and `HuddleGridComponent`'s `participantsAndScreenshares` in case a view is missed
- `HuddleClosedCaptionEvent` and `HuddleTranscribeEvent`'s `memberId`, for the captions
- `MessageBlocks`, for the player message
- the `sendActions` thunk, for **Accounts and more in Slack** and linking Jellyfin, and `openModal`, for its confirmations, both run with the thunk contexts (`ThunkContextProvider`) above the bar, so they open in the huddle's window; `fetchAndUpsertMembersWithQuery`, to find HuddleFM; and `rooms.notifyMember`, for **Start HuddleFM**
- the main window's huddle bar opening the huddle's window on a click, which the bar keeps its clicks from
- `TabsWithWindow`, beside the components Taut's own API offers
