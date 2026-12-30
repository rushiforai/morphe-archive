---
settings:
  - key: sync_up_style
    where: Settings > Style
  - key: sync_up_menus_dropdowns
    where: Settings > Style
notes:
  sync_up_style: >-
    Only the styles in the build are offered. Choosing a style never rewrites a color, so going
    back to Stock gives Sync's own theme exactly as it was.
  sync_up_menus_dropdowns: >-
    Comes with *Expressive look*, and works in every style. Held on while Expressive's *Use the
    style's choices* is on. Confirmations, boxes to type in, searchable lists, and the Explore
    panel stay sheets.
defaults:
  sync_up_style: Stock
capture:
  style-stock: {settings: {sync_up_style: stock}, open: "https://www.reddit.com/r/SampleTrails/"}
  style-glass: {settings: {sync_up_style: glass}, open: "https://www.reddit.com/r/SampleTrails/"}
  style-expressive: {settings: {sync_up_style: expressive}, open: "https://www.reddit.com/r/SampleTrails/"}
  style-stock-dark: {settings: {sync_up_style: stock}, dark: true, open: "https://www.reddit.com/r/SampleTrails/"}
  style-glass-dark: {settings: {sync_up_style: glass}, dark: true, open: "https://www.reddit.com/r/SampleTrails/"}
  style-expressive-dark: {settings: {sync_up_style: expressive}, dark: true, open: "https://www.reddit.com/r/SampleTrails/"}
screens:
  sync_up_style:
    - {shot: style-stock.webp, caption: Stock}
    - {shot: style-glass.webp, caption: Glass}
    - {shot: style-expressive.webp, caption: Expressive}
    - {shot: style-stock-dark.webp, caption: Stock in dark mode}
    - {shot: style-glass-dark.webp, caption: Glass in dark mode}
    - {shot: style-expressive-dark.webp, caption: Expressive in dark mode}
---
A style is a whole look for Sync, chosen under *Settings > Style*, which takes the place of
Theme management on the root of the settings. Each style has a page of its own settings, and
switching between them changes nothing else.

<!-- settings -->

## The styles

### Stock

<div class="su-badges"><span class="su-badge su-on">Default</span></div>

Sync's own look. Its colors are set in Sync's own *Theme management*, reached from *Stock* on the
Style page, which is left exactly as Sync has it. Stock is always there, with or without either
patch below.

### Glass and Expressive

Each is a patch of its own, so either can be applied without the other.
