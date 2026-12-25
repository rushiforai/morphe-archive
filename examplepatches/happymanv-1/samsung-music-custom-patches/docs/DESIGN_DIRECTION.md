# Design Direction

## Visual target

A refined Samsung Music experience that feels current without being visually loud: dark, minimal, calm, and comfortable for long listening sessions.

## Principles

1. **Content first.** Album art, title, artist, lyrics, and playback position remain the focus.
2. **Restrained surfaces.** Use a slight tint or translucent surface only when it separates a control group from its background.
3. **Subtle blur.** Blur is an optional finishing detail, not the main visual effect. Avoid heavy blur, glow, neon outlines, and glossy gradients.
4. **Useful floating controls.** Floating buttons should be compact and visually light, but retain comfortable touch areas and clear pressed states.
5. **Consistent geometry.** Reuse a small set of corner radii, spacing values, icon sizes, and control heights.
6. **Quiet motion.** Use short, purposeful transitions. No looping or decorative animation.
7. **Readable contrast.** Text and controls must remain legible over light and dark album artwork.
8. **Native behaviour first.** Preserve Samsung Music's playback, queue, media-session, accessibility, and navigation behaviour.

## What to avoid

- Oversized glass panels covering album artwork or lyrics.
- Strong bloom, glow, neon, excessive shadows, or multiple competing gradients.
- Too many cards, tabs, switches, presets, or nested settings pages.
- Replacing working Samsung controls just to make them look different.
- Small visual buttons with undersized touch targets.
- Effects that consume battery or reduce scrolling and playback responsiveness.

## Aurora Glass surfaces

- Use a low-resolution, heavily blurred rendering of the current album cover as the background; preserve its real colour variation rather than replacing it with a single average tone.
- Keep the blurred artwork static by default. Slow drift is opt-in, off by default, and disabled while its scene is detached.
- Group adjacent toolbar actions in one compact capsule, not one circle per icon. Keep player controls on one restrained measured capsule and preserve each native button's icon and press feedback. A low-intensity glow may follow the current album's palette; avoid hue cycling, heavy blur, and fast decorative animation.
- Reuse the same colour language across Library and Full Player, but preserve each screen's native hierarchy and hit targets.
## Library surfaces

- Let Samsung's native list and grid layouts remain the foundation; improve their rhythm rather than wrapping every item in a new card.
- Add list/grid gaps only through a method that leaves native item bounds and touch targets unchanged. Do not simulate item decoration by adding margins to clickable rows.
- Round album and artist artwork softly, with a smaller radius in lists than in grids. Do not crop text, selection indicators, or overlay badges.
- Keep the selected tab readable through typography, not oversized pills or bright fills.
- Preserve native checkbox, multi-selection, now-playing, More, sort, filter, and popup-menu behaviour. Do not replace item backgrounds or click handlers.
- Do not apply a global popup theme until the exact Library menu host is verified; menus elsewhere in Samsung Music must not be changed accidentally.

## Settings experience

The Happy Man settings area should remain a single, clear place for the customisations that are actually installed.

- Start with the existing blur and tint controls.
- Keep labels short and values visible beside their controls.
- Keep one small, realistic preview.
- Provide Save, Cancel, and Reset without adding extra navigation.
- Do not show switches for features that are not installed or cannot be safely enabled at runtime.
- Add a new setting only when there is a real implementation behind it.

## Acceptance checklist

Before a visual patch is merged, check:

- Album artwork with both bright and dark colours.
- Short and long song titles and artist names.
- Inline lyrics visible and hidden.
- Player controls, seek bar, queue, and navigation still respond normally.
- Text contrast and touch areas remain comfortable.
- Scrolling and transitions remain smooth.
- No overlap, clipping, black surfaces, flicker, or accidental touch interception.
