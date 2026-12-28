# v2.6.5-dev.18 private verification candidate

## Scope

The existing central play/pause morph uses a separate native Drawable controller from the shared menu-motion tracks. Its nominal 185 ms rapidly approached the endpoint, and its original one-layer Drawable discovery / one-hop callback check could reject the active Icon beneath a real AmbientCard and ControlRipple (or a fullscreen wrapper). The immediate native playback-command path and the periodic reconciliation path are preserved.

- Use the actual installed playback Icon and exact owner, with weak associations and bounded Drawable ancestry / layer-content checks. Never regard masks, foreign/detached Icons, or a stale background as the active owner.
- Retarget the existing motion over 340 ms with bounded smoothstep easing; preserve the current frame when reversing. Same-state native rebinding and periodic reconciliation no longer replace an already-installed matching playback Icon. Repeated attachment preserves already-installed playback Icons only.
- Propagate actual Drawable invalidation. If callback links no longer reach the verified current root, invalidate that root through the owning View's Drawable callback. Preserve system motion and accessibility guards.
- Preserve the existing path geometry, white play/pause glyph, video-readable soft shadow, native click/transport contracts, queue, Cast, Surface, Glass renderer, resources, and circular straight seek bar. Restore the existing icon-state tag used by the player ripple color resolver without reintroducing the whole-View alpha animation.

## Reproduction and verification

Use `reproduce.py` only with the exact SHA-256 pinned dev.17 MPP. The regular private CI route rebuilds the cumulative candidate and checks the exact app-owned class and archive member census. New mandatory helper descriptors are registered in both JVM and manager DEX, while all existing integrity checks and Patcher API policy are retained. The candidate is not published by this recipe.

The host fixtures exercise ownership, callback routing, lifecycle, reversible timing and native hook scope. Independent checks inspect the actual APK created by Morphe from stock nicoid 6.49. Host tests cannot establish Android physical rendering, screen recording frame cadence, power draw, or hardware FPS; those require device verification.
