# Zalo Liquid Glass — reversible chat rim

Keep the existing patch targets. Separate the optical rim from style selection so a future chat-only port can attach and remove it without enabling the main dock, text color or voice accessibility. Repeated attachments with the same style reuse the current overlay and layout listener; style changes replace them. Removing an underlay also removes its rim and layout listener.

The Robolectric regression case exercises reattachment, style replacement, repeated removal, resize after removal and the original background remaining unchanged. It does not establish that other changes in `ChatScreenGlass` are reversible; in particular the separate strip code changes host padding, backgrounds and scrolling. It does not port the Zalo `261202903` screen hooks. No change to signing, catalog targets or supported patch count.

The direct-surface path now also snapshots the host elevation and restores it when turning Glass off, rather than clearing the search bar's elevation to zero. The regression fixture starts with nonzero stock elevation, checks that Glass overrides it while active, and checks restoration of both elevation and background when disabled. The separate strip path is unaffected.
