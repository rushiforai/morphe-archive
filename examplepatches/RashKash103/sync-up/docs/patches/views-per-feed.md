---
patch: Views per feed
settings:
  - key: sync_up_view_editing
    where: Change view > Customize view
  - key: sync_up_view_default
    where: Change view > Customize view
  - key: sync_up_view_feed
    where: Change view > Customize view
  - key: sync_up_view_feeds
    where: Change view > Customize view
capture:
  view-for-a-feed:
    open: "https://www.reddit.com/r/SampleTrails/"
    settings: {ui_mode_new: 0, per_sub_views_: "sampletrails###3"}
    then: ["input tap 1194 125", "tap: Change"]
    crop: [0, 0.45, 1, 0.985]
  customize-a-feeds-view:
    open: "https://www.reddit.com/r/SampleTrails/"
    settings: {ui_mode_new: 0, per_sub_views_: "sampletrails###3"}
    then: ["input tap 1194 125", "tap: Change", "tap: Customize view", "sleep 2"]
pictures:
  - {shot: view-for-a-feed.webp, caption: "Change view on a feed with a view of its own"}
  - {shot: customize-a-feeds-view.webp, caption: "Customize view, opened on that feed's view"}
---
Makes *Change view* and *Customize view* about the feed they are opened on, so a feed with a
view of its own can be changed and customized without touching the default.

## What it changes

- **Change view knows the feed.** On a feed with a view of its own (List, Compact, Smaller
  cards, Small cards, Cards, or Slides), it says *View for r/all*, shows that view as chosen,
  and a pick changes that feed alone. Sync showed the default there and changed it for every
  feed. On any other feed it changes the default, as before.
- **Customize view opens on the feed's view**, rather than always on the default's settings.
- **The View type chips** on that page show any view's settings without making it the default.
- **Every change applies at once**, to the feed underneath as well, with no restart.
- **Views travel in a backup**, as Sync's own per-feed views always did.

<!-- settings -->
