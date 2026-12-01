# RVZO6 Patches

My [Morphe](https://morphe.software) patches.

## Use

**Morphe Manager:** add this repo as a patch source:
`https://github.com/RVZO6/rvzo-patches`. To combine these patches with another bundle
(for example [Piko](https://github.com/crimera/piko)), turn on expert mode and select
patches from both bundles.

**Morphe CLI:**

```sh
java -jar morphe-cli.jar patch --patches=piko.mpp --patches=rvzo-patches.mpp x.apkm
```

## Patches

### X (Twitter)

Supported version: `12.46.1-prod.01`, the new X app (Piko calls it "NewX"; use it with
Piko 3.12.0-dev or newer).

**Settings:** open the sidebar and tap **RVZO6 settings** (right after Settings, and after
Piko's row if you use Piko). A launcher shortcut (long-press the X icon) opens the same screen.

#### Limit home timeline refreshes

Read the home timeline once, then take a break before you can get new posts.

- **Refresh cooldown** (default 30 minutes). After the home timeline gets new posts, more
  refreshes are blocked until the cooldown ends.
  - Pull to refresh does nothing and shows a toast, for example "Next refresh in 18 min".
  - Automatic refreshes (on app open, the "new posts" check) are dropped silently.
- **Older pages per refresh** (default 5). Scrolling down loads older posts, about 40 at a
  time. After the limit, loading stops and you see "You are caught up".
- 0 turns a limit off.
- The timer is saved, so restarting the app does not reset it.
- Only home timelines (For You, Following, Subscriptions) are affected. Profiles, lists,
  search and notifications are not changed. An empty timeline always loads.

How it works: the patch hooks the URT timeline repository method that starts each request.
For home timelines it asks the extension whether the request is allowed. A blocked request
returns before the repository sets its loading state, so no spinner starts. It works with
Piko's "NewX: Disable automatic timeline refresh" patch.

## Layout

- `patches/src/main/kotlin/app/rvzo/patches/<app>/<patch>/`: patches.
- `extensions/extension/src/main/java/app/rvzo/extension/<app>/`: extension code that runs in the app.

## License

GPLv3. Based on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
See [NOTICE](NOTICE).
