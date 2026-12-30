---
patch: Lists of painted and tagged users
capture:
  users-painted:
    settings: {"user_paint_ultra": ["sample_hiker###USER_PAINT_ULTRA###-13730510", "sample_baker###USER_PAINT_ULTRA###-3790808", "sample_tinkerer###USER_PAINT_ULTRA###-15374912"], "user_tags": ["sample_gardener###USER_TAG###Grows the best basil", "sample_hiker###USER_TAG###Knows every trail up north"], "user_tags_ultra": ["sample_gardener###USER_TAG_ULTRA###Grows the best basil", "sample_hiker###USER_TAG_ULTRA###Knows every trail up north"]}
    open: sync-settings://26-sync_up_users_painted
    then: ["tap: Painted users"]
    crop: [0, 0, 1, 0.42]
    wait: 4
  users-tagged:
    settings: {"user_paint_ultra": ["sample_hiker###USER_PAINT_ULTRA###-13730510", "sample_baker###USER_PAINT_ULTRA###-3790808", "sample_tinkerer###USER_PAINT_ULTRA###-15374912"], "user_tags": ["sample_gardener###USER_TAG###Grows the best basil", "sample_hiker###USER_TAG###Knows every trail up north"], "user_tags_ultra": ["sample_gardener###USER_TAG_ULTRA###Grows the best basil", "sample_hiker###USER_TAG_ULTRA###Knows every trail up north"]}
    open: sync-settings://26-sync_up_users_tagged
    then: ["tap: Tagged users"]
    crop: [0, 0, 1, 0.42]
    wait: 4
pictures:
  - {shot: users-painted.webp, caption: "Everyone painted, each name in its color"}
  - {shot: users-tagged.webp, caption: "Everyone tagged, each with the tag under their name"}
settings:
  - key: sync_up_users_painted
    where: Settings > Comments
  - key: sync_up_users_tagged
    where: Settings > Comments
---

See everyone you have painted or tagged, and change or remove any of them. Sync has always kept
these lists, but only offered them from its Ultra screen, which is hidden, and from a long press
on a profile's chips that nothing tells you about.

## What it changes

- **Two rows in the settings.** *Painted users* and *Tagged users* are at the end of *Settings >
  Comments*, under *Painted and tagged users*. They are also on *Settings > Sync Up*, and settings
  search finds them.
- **A page like Sync's own list.** A search box at the top, then each user with their avatar,
  their name in their paint's color with the color code under it, or their name with their tag
  under it. On a tablet it opens in the right-hand pane.
- **Change anyone.** Tap a user to change their paint or tag in Sync's own color picker or tag
  box. The ⋮ beside a user offers *Edit*, *Remove*, and *Profile*, and the + adds someone by
  username.
- **Clear the whole list.** The ⋮ in the search box offers *Clear all*, which asks first.
- **The profile's long press still works.** Holding the *Paint user* or *Tag user* chip on a
  profile opens the same list as a sheet. Its menu now offers only *Clear all*, which clears the
  list on this phone; Sync's *Force refresh* and *Import local* are gone, since both only ever
  asked Sync's servers.
- **Kept per account, and backed up.** Each account has its own lists, and both travel in Sync's
  *Backup* and come back with *Restore from backup*.

<!-- settings -->

## Limits

- **The paints list needs [Unlock Sync Ultra](#unlock-sync-ultra).** Without it, paints are
  never drawn on names, so the *Painted users* row is not shown.
