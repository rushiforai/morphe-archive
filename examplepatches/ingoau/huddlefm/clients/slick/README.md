# HuddleFM for Slick

Control HuddleFM from Slack’s huddle toolbar with [Slick](https://github.com/3kh0/slick). It shares the [Taut plugin’s features](../taut/README.md#what-it-does) and [core code](../core/). Only the [Slack integration](../taut/README.md#how-its-put-together) differs. Both use the huddle’s [Chime data channel](../../docs/data-channel.md) and need no extra server setup.

### Options

Find these under **Slick Settings → Plugins → HuddleFM**.

- **Shrink HuddleFM’s message** collapses the thread player to one line while the toolbar player is visible. On by default.
- **Hide HuddleFM’s tile** hides the bot in the grid. Video mode still shows the screen share. Off by default.
- **Hide HuddleFM’s music captions** filters the bot out of the huddle overlay and Captions tab. On by default.
- **Media keys** enables keyboard controls and shows the song in your system’s media controls. On by default.

## Build and install

[Download the latest build from `main` or copy its link](https://ingoau.github.io/huddlefm/#plugins). For branches and PRs that change the plugin, get `huddlefm-slick-plugin` from the **Client plugins** workflow.

- **Desktop** — Open **Slick Settings → Plugins → Install plugin…** and select `HuddleFM.js`.
- **Browser extension** — Open **Plugins** from Slick’s toolbar button. Click **Allow user plugins**, then **Install plugin file…** and select `HuddleFM.js`. On Chromium, enable **Allow User Scripts** in the extension details. On Firefox, use Slick’s self-hosted `.xpi` because the Add-ons version blocks user plugins. Reload Slack.
- **Userscript** — Install `HuddleFM.user.js` alongside Slick in Violentmonkey.

Turn it on and join a huddle with HuddleFM. In DevTools (`Ctrl`+`Alt`+`I`, `Cmd`+`Option`+`I`), the plugin logs with `[slick] [HuddleFM]`.

Slick plugins can only import their own files. To build locally, put the plugin and `../core` in one folder in a Slick checkout.

```sh
mkdir -p src/plugins/HuddleFM/slick
cp /path/to/huddlefm/clients/slick/HuddleFM.tsx src/plugins/HuddleFM/slick/
cp -r /path/to/huddlefm/clients/core src/plugins/HuddleFM/core
rm src/plugins/HuddleFM/core/*.test.ts
echo 'export { default } from "./slick/HuddleFM.tsx";' > src/plugins/HuddleFM/index.tsx
bun run build:plugin src/plugins/HuddleFM
```

That writes `dist/plugins/HuddleFM.js` and `HuddleFM.user.js`. With the folder there, `bun run desktop:dev` also runs it as one of Slick's own plugins, reloading it on every change.

## How it differs from Taut's

`HuddleFM.tsx` is the Slick side: its settings, and the `Host` it hands `../core/mod.tsx`. Where Taut has something Slick doesn't, it does without Taut:

- Slack's components Slick doesn't offer, like `Popover`, `Checkbox` and `TabsWithWindow`, it finds itself, by name and, for names other components share, by the markup they draw, as Taut does.
- **Hide HuddleFM's tile** leaves the bot out of the grid, but Slack's views still count it when they size and page the tiles, so its place stays empty: Taut renders those views over state without the bot, and Slick has no way to.
- The bot it remembers is kept in Slick's plugin storage, by the user you are in each workspace, as Slick's storage is shared by all of them.
- **Start HuddleFM** finds the huddle you're in from Slack's `allCalls` state: the huddle that hasn't ended with you among its active participants. Taut asks its own huddles API instead. Should a Slack release move that state, it falls back to Slack's `getActiveHuddleChannelId` selector, found by its name, which some releases don't give; with neither, **Start HuddleFM** says it couldn't invite HuddleFM, and the rest works as ever.
