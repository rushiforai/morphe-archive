package fr.josselinonduty.snapchat;

/** Entry points called directly from patched Snapchat smali. Keep these tiny and crash-free. */
public final class Hooks {
    private Hooks() {}

    /** True when ad insertion gates should report "ads disabled". */
    public static boolean adsBlocked() {
        return Prefs.getBool(Prefs.DISABLE_ADS, true);
    }

    /** Chat-feed sponsored row request only: master ads switch OR the chat-only toggle. */
    public static boolean chatAdsBlocked() {
        return Prefs.getBool(Prefs.DISABLE_ADS, true) || Prefs.getBool(Prefs.CHAT_AD_REQUEST_BLOCK, false);
    }

    /** True when Blizzard analytics uploads should be skipped. Independent of ad blocking. */
    public static boolean analyticsBlocked() {
        return Prefs.getBool(Prefs.BLOCK_ANALYTICS, true);
    }

    /** True when outgoing typing indicators should be dropped. */
    public static boolean hideTyping() {
        return Prefs.getBool(Prefs.HIDE_TYPING, false);
    }

    /** Legacy native typing notification: master switch OR the legacy-only toggle. */
    public static boolean hideTypingLegacy() {
        return Prefs.getBool(Prefs.HIDE_TYPING, false) || Prefs.getBool(Prefs.HIDE_TYPING_LEGACY, false);
    }

    /** Modern Valdi presence typing action: master switch OR the Valdi-only toggle. */
    public static boolean hideTypingValdi() {
        return Prefs.getBool(Prefs.HIDE_TYPING, false) || Prefs.getBool(Prefs.HIDE_TYPING_VALDI, false);
    }

    /** True when outgoing read/opened/viewed receipts should be dropped. */
    public static boolean hideReads() {
        return Prefs.getBool(Prefs.HIDE_READS, false);
    }

    /** Chat read receipts (displayedMessages): master OR chat-only toggle. */
    public static boolean hideReadsChat() {
        return Prefs.getBool(Prefs.HIDE_READS, false) || Prefs.getBool(Prefs.HIDE_READS_CHAT, false);
    }

    /** Media viewed receipts (mediaMessagesDisplayed): master OR media-only toggle. */
    public static boolean hideReadsMedia() {
        return Prefs.getBool(Prefs.HIDE_READS, false) || Prefs.getBool(Prefs.HIDE_READS_MEDIA, false);
    }

    /** True when screenshot / screen-recording detection callbacks should be ignored. */
    public static boolean ghostCapture() {
        return Prefs.getBool(Prefs.HIDE_SAVE_EVENTS, false);
    }

    /** Android screenshot callback: master OR callback-only toggle. */
    public static boolean ghostCaptureScreenshot() {
        return Prefs.getBool(Prefs.HIDE_SAVE_EVENTS, false) || Prefs.getBool(Prefs.HIDE_CAPTURE_SCREENSHOT, false);
    }

    /** Android screen-recording callback: master OR callback-only toggle. */
    public static boolean ghostCaptureRecord() {
        return Prefs.getBool(Prefs.HIDE_SAVE_EVENTS, false) || Prefs.getBool(Prefs.HIDE_CAPTURE_RECORD, false);
    }

    /** True when outgoing "active in chat" enter/exit presence signals should be dropped. */
    public static boolean hidePresence() {
        return Prefs.getBool(Prefs.HIDE_PRESENCE, false);
    }

    /** enterConversation presence: master OR enter-only toggle. */
    public static boolean hideEnterPresence() {
        return Prefs.getBool(Prefs.HIDE_PRESENCE, false) || Prefs.getBool(Prefs.HIDE_PRESENCE_ENTER, false);
    }

    /** exitConversation presence: master OR exit-only toggle. */
    public static boolean hideExitPresence() {
        return Prefs.getBool(Prefs.HIDE_PRESENCE, false) || Prefs.getBool(Prefs.HIDE_PRESENCE_EXIT, false);
    }

    /**
     * Filters a MessageUpdate before it reaches the native ConversationManager.
     * Returns true when the update must not be sent. Master switches and the per-type toggles
     * are OR-ed, so each granular switch works on its own.
     */
    public static boolean filterMessageUpdate(Object update) {
        if (update == null) return false;
        String name = update.toString();
        boolean reads = Prefs.getBool(Prefs.HIDE_READS, false);
        boolean saves = Prefs.getBool(Prefs.HIDE_SAVE_EVENTS, false);
        if ("READ".equals(name)) {
            return reads || Prefs.getBool(Prefs.HIDE_UPD_READ, false);
        }
        if ("RELEASE".equals(name)) {
            return reads || Prefs.getBool(Prefs.HIDE_UPD_RELEASE, false);
        }
        if ("SAVE".equals(name)) {
            return saves || Prefs.getBool(Prefs.HIDE_UPD_SAVE, false);
        }
        if ("UNSAVE".equals(name)) {
            return saves || Prefs.getBool(Prefs.HIDE_UPD_UNSAVE, false);
        }
        if ("SCREENSHOT".equals(name)) {
            return saves || Prefs.getBool(Prefs.HIDE_UPD_SCREENSHOT, false);
        }
        if ("SCREEN_RECORD".equals(name)) {
            return saves || Prefs.getBool(Prefs.HIDE_UPD_SCREENREC, false);
        }
        if ("REPLAY".equals(name)) {
            return saves || Prefs.getBool(Prefs.HIDE_UPD_REPLAY, false);
        }
        return false;
    }

    /** Modern typing path: returning null drops the PlatformTypingAction before it reaches presence. */
    public static Object filterTypingAction(Object action) {
        return hideTypingValdi() ? null : action;
    }

    /** Generic 14.37-safe setter on the Valdi presence model (replaces hardcoded uqi0/lrj0 iput). */
    public static void setTypingAction(Object model, Object action) {
        if (model == null) return;
        try {
            Object filtered = filterTypingAction(action);
            for (Class<?> c = model.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField("_typingAction");
                    f.setAccessible(true);
                    f.set(model, filtered);
                    return;
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Screen-recording callback drop check; reads the synthetic selector field without a hardcoded class. */
    public static boolean blockRecordingCallback(Object callback) {
        if (callback == null || !ghostCaptureRecord()) return false;
        try {
            for (Class<?> c = callback.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField("a");
                    f.setAccessible(true);
                    Class<?> t = f.getType();
                    if (t == int.class) return f.getInt(callback) != 0;
                    if (t == byte.class) return f.getByte(callback) != 0;
                    Object v = f.get(callback);
                    return v instanceof Number && ((Number) v).intValue() != 0;
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Hollowify port: Prevent forced logout. Hooked at ForcedLogoutBroadcastReceiver.onReceive.
     * Returns true when a "forced" logout broadcast must be dropped (the receiver returns early).
     */
    public static boolean filterForcedLogout(android.content.Intent intent) {
        if (intent == null) return false;
        try {
            if (!Prefs.getBool(Prefs.PREVENT_FORCED_LOGOUT, true)) return false;
            if (!intent.getBooleanExtra("forced", false)) return false;
            android.util.Log.i("SnapTweaks", "Blocked forced logout broadcast (reason="
                    + intent.getStringExtra("reason") + ")");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static volatile java.lang.reflect.Field streakExpiredField;
    private static volatile boolean streakFieldTried;

    /**
     * Hollowify port: Hide streak restore. Hooked at the end of StreakMetadata.<init>.
     * Drops the expired-streak metadata so Snapchat does not surface the restore prompt.
     */
    public static void onStreakMetadataBuilt(Object streak) {
        if (streak == null) return;
        try {
            if (!Prefs.getBool(Prefs.HIDE_STREAK_RESTORE, true)) return;
            if (!streakFieldTried) {
                streakFieldTried = true;
                java.lang.reflect.Field f = streak.getClass().getDeclaredField("mExpiredStreak");
                f.setAccessible(true);
                streakExpiredField = f;
            }
            if (streakExpiredField != null) streakExpiredField.set(streak, null);
        } catch (Throwable ignored) {
        }
    }

    private static volatile java.lang.reflect.Field snapModeDurationField;
    private static volatile boolean snapModeFieldTried;

    /**
     * Hollowify port: Disable snap mode restrictions. Hooked at the end of SnapModeInfo.<init>.
     * Nulls mSelfDestructSnapDurationMs so the custom snap timer restriction is lifted.
     */
    public static void onSnapModeInfoBuilt(Object info) {
        if (info == null) return;
        try {
            if (!Prefs.getBool(Prefs.DISABLE_SNAP_MODE_RESTRICTIONS, false)) return;
            if (!snapModeFieldTried) {
                snapModeFieldTried = true;
                java.lang.reflect.Field f = info.getClass().getDeclaredField("mSelfDestructSnapDurationMs");
                f.setAccessible(true);
                snapModeDurationField = f;
            }
            if (snapModeDurationField != null) snapModeDurationField.set(info, null);
        } catch (Throwable ignored) {
        }
    }

    private static volatile java.lang.reflect.Field convLockedField;
    private static volatile Object convLockedUnlocked;
    private static volatile boolean convFieldTried;

    /**
     * Hollowify port: Remove groups locked status. Hooked at the end of Conversation.<init>.
     * Sets mLockedState to ConversationLockedState.UNLOCKED.
     */
    public static void onConversationBuilt(Object conversation) {
        if (conversation == null) return;
        try {
            fr.josselinonduty.snapchat.tools.ChatWallpaperSaver.onConversationBuilt(conversation);
        } catch (Throwable ignored) {
        }
        try {
            if (!Prefs.getBool(Prefs.REMOVE_GROUPS_LOCKED, true)) return;
            if (!convFieldTried) {
                convFieldTried = true;
                Class<?> cls = conversation.getClass();
                java.lang.reflect.Field f = cls.getDeclaredField("mLockedState");
                f.setAccessible(true);
                convLockedField = f;
                Class<?> enumCls = Class.forName("com.snapchat.client.messaging.ConversationLockedState");
                @SuppressWarnings({"unchecked", "rawtypes"})
                Object e = Enum.valueOf((Class<Enum>) enumCls, "UNLOCKED");
                convLockedUnlocked = e;
            }
            if (convLockedField != null && convLockedUnlocked != null) {
                convLockedField.set(conversation, convLockedUnlocked);
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Snapchat+ client-side subscription state (Valdi SubscriptionInfo record nmg0) ----

    /**
     * Hooked at the end of nmg0.&lt;init&gt;(Z, I) (SubscriptionInfo(isSubscribed, ...) built in
     * fpq.m for Valdi views). When the runtime switch is enabled, forces isSubscribed (field a) true.
     */
    private static volatile boolean plusForcedLogged;

    public static void onSubscriptionInfoBuilt(Object info) {
        if (info == null) return;
        try {
            if (!Prefs.getBool(Prefs.SNAP_PLUS_ENTITLEMENT, false)) return;
            java.lang.reflect.Field f = info.getClass().getDeclaredField("a");
            f.setAccessible(true);
            boolean was = f.getBoolean(info);
            f.setBoolean(info, true);
            if (!was && !plusForcedLogged) {
                plusForcedLogged = true;
                android.util.Log.i("SnapTweaksPlus", "SubscriptionInfo isSubscribed forced true");
            }
        } catch (Throwable ignored) {
        }
    }

    private static volatile boolean plusStateLogged;

    /**
     * Hooked at the end of x7j0.&lt;init&gt;(mw01) - PlusSubscriptionState. Its field b is what
     * eux0.q0 returns when dx01.a() builds the Valdi isSnapchatPlusObservable. Forces b=true.
     */
    public static void onPlusStateBuilt(Object state) {
        if (state == null) return;
        try {
            if (!Prefs.getBool(Prefs.SNAP_PLUS_ENTITLEMENT, false)) return;
            java.lang.reflect.Field f = state.getClass().getDeclaredField("b");
            f.setAccessible(true);
            boolean was = f.getBoolean(state);
            f.setBoolean(state, true);
            // "all tiers enabled": force the remaining boolean state flags (b..g) true as well.
            for (String name : new String[]{"c", "d", "e", "f", "g"}) {
                try {
                    java.lang.reflect.Field ff = state.getClass().getDeclaredField(name);
                    if (ff.getType() == boolean.class) {
                        ff.setAccessible(true);
                        ff.setBoolean(state, true);
                    }
                } catch (Throwable ignored) {
                }
            }
            if (!was && !plusStateLogged) {
                plusStateLogged = true;
                android.util.Log.i("SnapTweaksPlus", "x7j0 PlusSubscriptionState forced subscribed (isSnapchatPlusObservable=true)");
            }
        } catch (Throwable ignored) {
        }
    }

    /** Hooked at the end of every com.snap.plus.FeatureCatalog constructor. */
    public static void onFeatureCatalogBuilt(Object catalog) {
        if (catalog == null) return;
        try {
            if (!Prefs.getBool(Prefs.PLUS_FEATURES, false)) return;
            int forced = 0;
            for (java.lang.reflect.Field f : catalog.getClass().getDeclaredFields()) {
                if (f.getType() != Boolean.class || java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                try {
                    f.setAccessible(true);
                    f.set(catalog, Boolean.TRUE);
                    forced++;
                } catch (Throwable ignored) {
                }
            }
            if (forced > 0 && !plusCatalogLogged) {
                plusCatalogLogged = true;
                android.util.Log.i("SnapTweaksPlus", "FeatureCatalog Boolean fields forced true: " + forced);
            }
        } catch (Throwable ignored) {
        }
    }

    private static volatile boolean plusCatalogLogged;

    // ---- Native messaging session wrapper (lee0) bootstrap for background auto-send ----

    /** Hooked at lee0.&lt;init&gt;(Session) tail: forces creation of ConversationManager for the session. */
    public static void onNativeSessionWrapperBuilt(Object wrapper) {
        if (wrapper == null) return;
        try {
            android.util.Log.i("SnapTweaksNativeSend", "lee0 session wrapper built");
            java.lang.reflect.Field f = wrapper.getClass().getDeclaredField("a");
            f.setAccessible(true);
            Object session = f.get(wrapper);
            if (session == null) return;
            Object cm = session.getClass().getMethod("getConversationManager").invoke(session);
            if (cm != null) {
                fr.josselinonduty.snapchat.tools.NativeSender.captureManager(cm);
            }
        } catch (Throwable t) {
            android.util.Log.w("SnapTweaksNativeSend", "lee0 bootstrap failed: " + t);
        }
    }

    /** Hooked at y6f0.&lt;init&gt;(Session) tail (14.37): forces ConversationManager creation. */
    public static void onNativeSessionWrapperBuilt1437(Object wrapper) {
        if (wrapper == null) return;
        try {
            android.util.Log.i("SnapTweaksNativeSend", "y6f0 session wrapper built (14.37)");
            java.lang.reflect.Field f = wrapper.getClass().getDeclaredField("a");
            f.setAccessible(true);
            Object session = f.get(wrapper);
            if (session == null) return;
            Object cm = session.getClass().getMethod("getConversationManager").invoke(session);
            if (cm != null) {
                fr.josselinonduty.snapchat.tools.NativeSender.captureManager(cm);
            }
        } catch (Throwable t) {
            android.util.Log.w("SnapTweaksNativeSend", "y6f0 bootstrap failed: " + t);
        }
    }

    // ---- Snapchat internal app appearance controller (mv2 + xu2 theme enum) ----

    private static volatile java.lang.ref.WeakReference<Object> appearanceController;

    /** Hooked at the tail of mv2.&lt;init&gt; (AppAppearanceStateController). */
    public static void onAppearanceControllerBuilt(Object controller) {
        if (controller != null) appearanceController = new java.lang.ref.WeakReference<>(controller);
        try {
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                try {
                    if (fr.josselinonduty.snapchat.tools.LookRepair.isRestoreLightPending()) {
                        // xu2.p0 = LIGHT_YELLOW: restore Snapchat's bright default after the
                        // one-time forced-dark repair in LookRepair.
                        boolean ok = applySnapchatAppearance("p0");
                        if (ok) {
                            fr.josselinonduty.snapchat.tools.LookRepair.clearRestoreLightPending();
                            android.util.Log.i("ChapChapLookRepair", "restored Snapchat appearance to Light Yellow");
                        }
                    }
                } catch (Throwable ignored) {
                }
            }, 1600L);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Writes Snapchat's own appearance/theme value through mv2.c(xu2) and subscribes the returned
     * Completable so the write executes. enumField is a static field of xu2 (a = ALWAYS_LIGHT,
     * b = ALWAYS_DARK, c = MATCH_SYSTEM, t/I/X/Y = dark colour themes, Z/m0/n0/o0/p0 = light ones).
     */
    public static boolean applySnapchatAppearance(String enumField) {
        try {
            Object controller = appearanceController == null ? null : appearanceController.get();
            if (controller == null) {
                android.util.Log.w("SnapTweaksNight", "no appearance controller captured yet");
                return false;
            }
            Class<?> xu2 = Class.forName("xu2");
            Object theme = xu2.getField(enumField).get(null);
            Object completable = controller.getClass().getMethod("c", xu2).invoke(controller, theme);
            if (completable != null) {
                Class<?> comp = Class.forName("io.reactivex.rxjava3.core.Completable");
                comp.getMethod("subscribe").invoke(completable);
                return true;
            }
            return false;
        } catch (Throwable t) {
            android.util.Log.w("SnapTweaksNight", "applySnapchatAppearance(" + enumField + ") failed: " + t);
            return false;
        }
    }

    // ---- Snapchat StackDrawLayout text layer (j321.a0) custom emoji image rendering ----

    /**
     * Hooked at j321.a0(CharSequence) entry. j321 is StackDrawLayout's text drawable used by the
     * custom-drawn chat list rows; F0 is q221 whose field h holds the text size. Renders matching
     * emoji as ImageSpans so they participate in StaticLayout/BoringLayout drawing.
     */
    public static CharSequence filterStackText(Object drawable, Object value) {
        if (!(value instanceof CharSequence)) return (CharSequence) value;
        CharSequence out = (CharSequence) value;
        try {
            if (drawable != null && Prefs.getBool(Prefs.CUSTOM_EMOJI_IMAGES_ON, false)) {
                float size = 42f;
                try {
                    java.lang.reflect.Field fq = drawable.getClass().getDeclaredField("F0");
                    fq.setAccessible(true);
                    Object q = fq.get(drawable);
                    if (q != null) {
                        java.lang.reflect.Field fh = q.getClass().getDeclaredField("h");
                        fh.setAccessible(true);
                        float px = fh.getFloat(q);
                        if (px > 0f) size = px;
                    }
                } catch (Throwable ignored) {
                }
                out = fr.josselinonduty.snapchat.tools.EmojiImages.render(out, size);
            }
        } catch (Throwable ignored) {
        }
        try {
            out = fr.josselinonduty.snapchat.tools.FriendExtras.applyFeedTitleAlias(out);
        } catch (Throwable ignored) {
        }
        try {
            out = fr.josselinonduty.snapchat.tools.MessageTools.applyLiveSpoilerMask(out);
        } catch (Throwable ignored) {
        }
        try {
            out = fr.josselinonduty.snapchat.tools.MessageTools.applyLiveKeywordHighlights(out);
        } catch (Throwable ignored) {
        }
        return out;
    }

    // ---- Native "Patch menu" row in Snapchat's Chat three-dot options sheet ----

    /** Recognises the chat options action sheet in both English and native Turkish resources. */
    private static boolean isChatSheetIdentity(String t) {
        if (t == null) return false;
        String s = t.trim();
        return "New Chat".equalsIgnoreCase(s) || "New Group".equalsIgnoreCase(s)
                || "New voice note".equalsIgnoreCase(s) || "New Voice Note".equalsIgnoreCase(s)
                || "Manage Chats".equalsIgnoreCase(s)
                || "Yeni Sohbet".equalsIgnoreCase(s) || "Yeni Grup".equalsIgnoreCase(s)
                || "Yeni Sesli Not".equalsIgnoreCase(s) || "Sohbetleri Y\u00f6net".equalsIgnoreCase(s);
    }

    private static boolean isChatOptionRow(String t) {
        if (t == null) return false;
        String s = t.trim();
        return isChatSheetIdentity(s)
                || "New Shortcut".equalsIgnoreCase(s) || "Manage Friendships".equalsIgnoreCase(s)
                || "Yeni K\u0131sayol".equalsIgnoreCase(s) || "Arkada\u015fl\u0131klar\u0131 Y\u00f6net".equalsIgnoreCase(s);
    }

    /**
     * Hooked at the end of e5u0.&lt;init&gt; (the action-sheet model built in ybc0.accept case 6:
     * New Chat / New Group / New voice note / New Group with My AI / New Shortcut / Manage Chats /
     * Manage Friendships / Customise Best Friend Emojis). Prepends a native item whose tap opens
     * the SnapTweaks panel. Works regardless of which window the sheet is rendered in.
     */
    public static void onChatOptionsSheetBuilt(Object sheet) {
        if (sheet == null) return;
        final String TAG = "SnapTweaksNativeMenu";
        try {
            java.lang.reflect.Field listField = sheet.getClass().getDeclaredField("a");
            listField.setAccessible(true);
            Object value = listField.get(sheet);
            if (!(value instanceof java.util.List)) return;
            @SuppressWarnings("unchecked")
            java.util.List<Object> list = (java.util.List<Object>) value;
            // Snapshot titles before mutation. Every native action sheet model (e5u0) goes through
            // this constructor hook, including the Friend primary action sheet opened by long-press.
            java.util.ArrayList<String> titles = new java.util.ArrayList<>();
            for (Object item : new java.util.ArrayList<>(list)) {
                String t = actionSheetItemTitle(item);
                if (t != null) titles.add(t);
            }
            boolean looksLikeChatOptions = false;
            for (String t : titles) {
                if (isChatSheetIdentity(t)) {
                    looksLikeChatOptions = true;
                    break;
                }
            }
            String pendingConv = fr.josselinonduty.snapchat.tools.AutoStreak.pendingLongPressConv();
            long pendingAt = fr.josselinonduty.snapchat.tools.AutoStreak.pendingLongPressAt();
            if (pendingConv != null && pendingAt > 0 && System.currentTimeMillis() - pendingAt < 120000L
                    && !titles.isEmpty() && !looksLikeChatOptions) {
                boolean already = false;
                for (String t : titles) {
                    if ("Auto Snap Streak".equalsIgnoreCase(t) || Loc.t("Auto Snap Streak").equalsIgnoreCase(t)) {
                        already = true;
                        break;
                    }
                }
                if (!already) {
                    final String fconv = pendingConv;
                    final String ftitle = fr.josselinonduty.snapchat.tools.AutoStreak.pendingLongPressTitle();
                    Object nativeStreakItem = buildMenuItem(Loc.t("Auto Snap Streak"), () -> {
                        fr.josselinonduty.snapchat.tools.AutoStreak.clearPendingLongPress();
                        android.app.Activity a = ModOverlay.getCurrentActivity();
                        if (a != null) a.runOnUiThread(() -> {
                            try {
                                fr.josselinonduty.snapchat.tools.AutoStreak.ensureTarget(fconv, ftitle);
                                new fr.josselinonduty.snapchat.tools.AutoStreakDialog(a, fconv).show();
                            } catch (Throwable ignored) {
                            }
                        });
                    });
                    if (nativeStreakItem != null) {
                        boolean ok = prependActionSheetCells(sheet, listField, list, java.util.Collections.singletonList(nativeStreakItem));
                        if (ok) {
                            fr.josselinonduty.snapchat.tools.AutoStreak.clearPendingLongPress();
                            android.util.Log.i(TAG, "injected Auto Snap Streak cell into native action sheet cells=" + list.size() + " titles=" + titles);
                            return;
                        } else {
                            android.util.Log.w(TAG, "failed to prepend Auto Snap Streak cell; list=" + list.getClass().getName() + " titles=" + titles);
                        }
                    }
                }
            }
            if (list.size() < 3) return;
            int optionMatches = 0;
            for (Object item : new java.util.ArrayList<>(list)) {
                String title = actionSheetItemTitle(item);
                if (title == null) continue;
                String t = title.trim();
                if ("Patch menu".equalsIgnoreCase(t) || Loc.t("Patch menu").equalsIgnoreCase(t)) return;
                if (isChatOptionRow(t)) {
                    optionMatches++;
                }
            }
            if (optionMatches < 2) return;
            Object patchItem = buildMenuItem(Loc.t("Patch menu"), () -> {
                android.app.Activity a = ModOverlay.getCurrentActivity();
                if (a != null) a.runOnUiThread(() -> ModOverlay.openPanel(a, "home"));
            });
            Object travelItem = buildMenuItem(Loc.t("Fake Traveler"), () -> {
                android.app.Activity a = ModOverlay.getCurrentActivity();
                if (a != null) a.runOnUiThread(() -> ModOverlay.openTraveler(a));
            });
            Object vaultItem = buildMenuItem(Loc.t("Message vault"), () -> {
                android.app.Activity a = ModOverlay.getCurrentActivity();
                if (a != null) a.runOnUiThread(() -> {
                    try {
                        new fr.josselinonduty.snapchat.tools.MessageVaultDialog(a).show();
                    } catch (Throwable ignored) {
                    }
                });
            });
            Object streakItem = buildMenuItem(Loc.t("Auto Snap Streak"), () -> {
                android.app.Activity a = ModOverlay.getCurrentActivity();
                if (a != null) a.runOnUiThread(() -> {
                    try {
                        new fr.josselinonduty.snapchat.tools.AutoStreakDialog(a).show();
                    } catch (Throwable ignored) {
                    }
                });
            });
            java.util.ArrayList<Object> prepend = new java.util.ArrayList<>();
            if (patchItem != null) prepend.add(patchItem);
            if (travelItem != null) prepend.add(travelItem);
            if (vaultItem != null) prepend.add(vaultItem);
            if (streakItem != null) prepend.add(streakItem);
            if (!prepend.isEmpty()) {
                boolean ok = prependActionSheetCells(sheet, listField, list, prepend);
                android.util.Log.i(TAG, "injected chat-options cells=" + prepend.size() + " ok=" + ok + " before=" + titles);
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "actionSheet inject failed", t);
        }
    }

    /** Prepend native action-sheet cells, mutating the list or replacing final field `a` with a mutable copy. */
    private static boolean prependActionSheetCells(Object sheet, java.lang.reflect.Field listField, java.util.List<Object> list, java.util.List<Object> cells) {
        try {
            list.addAll(0, cells);
            return true;
        } catch (Throwable ignored) {
            // immutable list (Arrays.asList / Collections.singletonList): replace the model's field
        }
        try {
            java.util.ArrayList<Object> copy = new java.util.ArrayList<>(list.size() + cells.size());
            copy.addAll(cells);
            copy.addAll(list);
            listField.setAccessible(true);
            try {
                listField.set(sheet, copy);
                return true;
            } catch (Throwable t) {
                try {
                    java.lang.reflect.Field mods = java.lang.reflect.Field.class.getDeclaredField("modifiers");
                    mods.setAccessible(true);
                    mods.setInt(listField, listField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
                    listField.set(sheet, copy);
                    return true;
                } catch (Throwable ignored2) {
                    return false;
                }
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static volatile String friendMenuConv;
    private static volatile String friendMenuTitle;
    private static final String FRIEND_MENU_SENTINEL = "SnapTweaksAutoStreak";

    /**
     * Valdi core_action_sheet list hook (g9b1.b(List)): the friend action sheet built by zwu (case 28)
     * holds Snapchat's own `to` ActionMenuOptionItemViewModel cells. When a chat row was long-pressed,
     * prepend a native `to` cell labelled from the snaptweaks_auto_streak string resource whose action
     * is an i8g0 action model intercepted by onFriendActionMenuAction.
     */
    public static void onNativeActionSheetList(Object listObj) {
        final String TAG = "SnapTweaksNativeMenu";
        try {
            if (!(listObj instanceof java.util.List)) return;
            @SuppressWarnings("unchecked")
            java.util.List<Object> list = (java.util.List<Object>) listObj;
            String pendingConv = fr.josselinonduty.snapchat.tools.AutoStreak.pendingLongPressConv();
            long pendingAt = fr.josselinonduty.snapchat.tools.AutoStreak.pendingLongPressAt();
            if (pendingConv == null || pendingAt <= 0 || System.currentTimeMillis() - pendingAt > 120000L) return;
            boolean friendSheet = false;
            boolean already = false;
            for (Object item : new java.util.ArrayList<>(list)) {
                if (item == null || !"to".equals(item.getClass().getName())) continue;
                Object so = field(item, "I");
                if (so == null) continue;
                int textId = 0;
                try { textId = so.getClass().getField("a").getInt(so); } catch (Throwable ignored) {}
                if (textId == 0x7f13004e || textId == 0x7f1300d6 || textId == 0x7f13005d
                        || textId == 0x7f1300e2 || textId == 0x7f13009b) friendSheet = true;
            }
            if (!friendSheet) return;
            android.app.Activity a = ModOverlay.getCurrentActivity();
            if (a == null) return;
            int strId = a.getResources().getIdentifier("snaptweaks_auto_streak", "string", a.getPackageName());
            if (strId == 0) {
                android.util.Log.w(TAG, "snaptweaks_auto_streak string resource not found; friend sheet not injected");
                return;
            }
            Object row = buildValdiFriendMenuRow(strId);
            if (row == null) {
                android.util.Log.w(TAG, "could not build native Valdi friend-menu row");
                return;
            }
            try {
                list.add(0, row);
            } catch (Throwable t) {
                android.util.Log.w(TAG, "friend sheet list not mutable: " + list.getClass().getName());
                return;
            }
            friendMenuConv = pendingConv;
            friendMenuTitle = fr.josselinonduty.snapchat.tools.AutoStreak.pendingLongPressTitle();
            fr.josselinonduty.snapchat.tools.AutoStreak.clearPendingLongPress();
            android.util.Log.i(TAG, "injected Auto Snap Streak cell into Valdi friend action sheet cells=" + list.size());
        } catch (Throwable t) {
            android.util.Log.w(TAG, "Valdi action sheet inject failed", t);
        }
    }

    private static Object buildValdiFriendMenuRow(int textId) {
        try {
            Class<?> soCls = Class.forName("so");
            Object so = null;
            for (java.lang.reflect.Constructor<?> c : soCls.getDeclaredConstructors()) {
                if (c.getParameterCount() == 4) {
                    c.setAccessible(true);
                    so = c.newInstance(textId, 62, null, null);
                    break;
                }
            }
            if (so == null) return null;
            Class<?> wdCls = Class.forName("wd41");
            Object settingsClick = null;
            for (Object constant : wdCls.getEnumConstants()) {
                if (constant == null) continue;
                if ("SETTINGS_CLICK".equals(constant.toString())) { settingsClick = constant; break; }
            }
            if (settingsClick == null) {
                // Enum constant field names are obfuscated (X etc); match @SerializedName("SETTINGS_CLICK").
                for (java.lang.reflect.Field f : wdCls.getDeclaredFields()) {
                    if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    for (java.lang.annotation.Annotation ann : f.getAnnotations()) {
                        try {
                            Object val = ann.annotationType().getMethod("value").invoke(ann);
                            if ("SETTINGS_CLICK".equals(val)) { f.setAccessible(true); settingsClick = f.get(null); break; }
                        } catch (Throwable ignored) {}
                    }
                    if (settingsClick != null) break;
                }
            }
            if (settingsClick == null) return null;
            Class<?> actionCls = Class.forName("i8g0");
            Object action = null;
            for (java.lang.reflect.Constructor<?> c : actionCls.getDeclaredConstructors()) {
                if (c.getParameterCount() == 2) {
                    c.setAccessible(true);
                    action = c.newInstance(FRIEND_MENU_SENTINEL, settingsClick);
                    break;
                }
            }
            if (action == null) {
                // R8 omitted the constructor in some builds; allocate and fill yrk0 fields directly.
                Object u = unsafe();
                if (u != null) {
                    java.lang.reflect.Method alloc = u.getClass().getMethod("allocateInstance", Class.class);
                    action = alloc.invoke(u, actionCls);
                    java.lang.reflect.Field fa = Class.forName("yrk0").getDeclaredField("a");
                    java.lang.reflect.Field fb = Class.forName("yrk0").getDeclaredField("b");
                    fa.setAccessible(true);
                    fb.setAccessible(true);
                    fa.set(action, FRIEND_MENU_SENTINEL);
                    fb.set(action, settingsClick);
                }
            }
            if (action == null) return null;
            Class<?> hmCls = Class.forName("hm");
            Object hm = hmCls.getConstructor(Object.class).newInstance(action);
            Class<?> toCls = Class.forName("to");
            for (java.lang.reflect.Constructor<?> c : toCls.getDeclaredConstructors()) {
                if (c.getParameterCount() == 8) {
                    c.setAccessible(true);
                    return c.newInstance(so, hm, null, null, null, null, null, 1020);
                }
            }
            return null;
        } catch (Throwable t) {
            android.util.Log.w("SnapTweaksNativeMenu", "buildValdiFriendMenuRow failed: " + t);
            return null;
        }
    }

    private static Object unsafe() {
        try {
            Class<?> uc = Class.forName("sun.misc.Unsafe");
            java.lang.reflect.Field uf = uc.getDeclaredField("theUnsafe");
            uf.setAccessible(true);
            return uf.get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    /** tap0.w / xap0.w tail hook: decorate live chat rows for ChapChap Section 1/6A. */
    public static void onLiveMessageRowBind(Object binder, Object model) {
        try {
            fr.josselinonduty.snapchat.tools.DeletedItems.onLiveMessageRowBind(binder, model);
        } catch (Throwable ignored) {
        }
    }

    /** 3-register overload from the 2-param w() binder hook: also passes the binder's second arg. */
    public static void onLiveMessageRowBind(Object binder, Object model, Object holder) {
        try {
            fr.josselinonduty.snapchat.tools.DeletedItems.onLiveMessageRowBind(binder, model, holder);
        } catch (Throwable ignored) {
        }
    }

    /** ChatFragment.r1(View,Bundle) entry hook: attach BC13 chat jump bar. */
    public static void onChatFragmentView(Object fragment, android.view.View view) {
        try {
            android.util.Log.i("SnapTweaksChatJump", "ChatFragment view hook fragment=" + (fragment == null ? "null" : fragment.getClass().getName()) + " view=" + (view == null ? "null" : view.getClass().getName()));
            fr.josselinonduty.snapchat.tools.ChatJump.attach(fragment, view);
        } catch (Throwable t) {
            android.util.Log.w("SnapTweaksChatJump", "hook failed: " + t);
        }
    }

    private static volatile boolean allowNextCallAction = false;

    /** sgk0.d(yrk0) entry hook: sentinel opens Auto Snap Streak; native call actions confirm (BC53). */
    public static boolean onFriendActionMenuAction(Object dispatcher, Object actionModel) {
        try {
            if (actionModel == null) return false;
            if ("i8g0".equals(actionModel.getClass().getName())) {
                Object data = field(actionModel, "a");
                if (!FRIEND_MENU_SENTINEL.equals(data)) return false;
                final String conv = friendMenuConv;
                final String title = friendMenuTitle;
                friendMenuConv = null;
                friendMenuTitle = null;
                android.util.Log.i("SnapTweaksNativeMenu", "friend sheet row tapped -> Auto Snap Streak conv=" + conv);
                android.app.Activity a = ModOverlay.getCurrentActivity();
                if (a != null && conv != null) {
                    a.runOnUiThread(() -> {
                        try {
                            fr.josselinonduty.snapchat.tools.AutoStreak.ensureTarget(conv, title);
                            new fr.josselinonduty.snapchat.tools.AutoStreakDialog(a, conv).show();
                        } catch (Throwable ignored) {
                        }
                    });
                }
                return true;
            }
            if ("dcr0".equals(actionModel.getClass().getName())) {
                if (!Prefs.getBool(Prefs.BC_CONFIRM_CALL, false)) return false;
                if (allowNextCallAction) {
                    allowNextCallAction = false;
                    return false;
                }
                return confirmNativeCall(dispatcher, actionModel);
            }
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean onFriendActionMenuAction(Object actionModel) {
        return onFriendActionMenuAction(null, actionModel);
    }

    /** e59.c(f79) chat-header call callback hook: confirm StartCall/JoinCall before launch (BC53). */
    public static boolean onCallButtonsPresenterAction(final Object presenter, final Object action) {
        try {
            if (presenter == null || action == null) return false;
            String cls = action.getClass().getSimpleName();
            if (!"e79".equals(cls) && !"b79".equals(cls)) return false;
            if (!Prefs.getBool(Prefs.BC_CONFIRM_CALL, false)) return false;
            if (allowNextCallAction) {
                allowNextCallAction = false;
                return false;
            }
            Object media = field(action, "b");
            boolean video = media != null && String.valueOf(media).toUpperCase(java.util.Locale.US).contains("VIDEO");
            Object ctx = field(presenter, "b");
            String convId = ctx == null ? null : String.valueOf(field(ctx, "b"));
            boolean isGroup = ctx != null && Boolean.TRUE.equals(field(ctx, "c"));
            String title = null;
            try { title = fr.josselinonduty.snapchat.tools.AutoStreak.titleFor(convId); } catch (Throwable ignored) {}
            if ((title == null || title.trim().isEmpty()) && convId != null) {
                try { title = fr.josselinonduty.snapchat.tools.MessageVault.titleForConversationHex(convId); } catch (Throwable ignored) {}
            }
            if (title == null || title.trim().isEmpty()) title = isGroup ? "this group" : "this contact";
            final String msg = fr.josselinonduty.snapchat.tools.CallGuard.message(title, video);
            android.app.Activity a = ModOverlay.getCurrentActivity();
            if (a == null) a = ModOverlay.getResumedActivity();
            if (a == null) return true;
            final android.app.Activity host = a;
            host.runOnUiThread(() -> {
                try {
                    new android.app.AlertDialog.Builder(host, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Confirm before calling"))
                            .setMessage(Loc.t(msg))
                            .setPositiveButton(Loc.t("Start call"), (d, w) -> {
                                allowNextCallAction = true;
                                try {
                                    for (java.lang.reflect.Method m : presenter.getClass().getDeclaredMethods()) {
                                        if (m.getName().equals("c") && m.getParameterTypes().length == 1
                                                && m.getParameterTypes()[0].isInstance(action)) {
                                            m.setAccessible(true);
                                            m.invoke(presenter, action);
                                            return;
                                        }
                                    }
                                    allowNextCallAction = false;
                                } catch (Throwable t) {
                                    allowNextCallAction = false;
                                    android.util.Log.w("SnapTweaksCallGuard", "header call dispatch failed: " + t);
                                }
                            })
                            .setNegativeButton(Loc.t("Cancel"), null)
                            .show();
                } catch (Throwable t) {
                    android.util.Log.w("SnapTweaksCallGuard", "confirm dialog failed: " + t);
                }
            });
            return true;
        } catch (Throwable t) {
            android.util.Log.w("SnapTweaksCallGuard", "call header inspection failed: " + t);
            return false;
        }
    }

    private static boolean confirmNativeCall(final Object dispatcher, final Object actionModel) {
        try {
            Object c = field(actionModel, "c");
            Object ctx = field(c, "a");
            Object act = field(c, "b");
            String typeName = String.valueOf(field(act, "b"));
            boolean video = typeName.toUpperCase(java.util.Locale.US).contains("VIDEO");
            String convId = String.valueOf(field(ctx, "a"));
            boolean isGroup = Boolean.TRUE.equals(field(ctx, "b"));
            String title = null;
            try { title = fr.josselinonduty.snapchat.tools.AutoStreak.titleFor(convId); } catch (Throwable ignored) {}
            if ((title == null || title.trim().isEmpty()) && convId != null) {
                try { title = fr.josselinonduty.snapchat.tools.MessageVault.titleForConversationHex(convId); } catch (Throwable ignored) {}
            }
            if (title == null || title.trim().isEmpty()) title = isGroup ? "this group" : "this contact";
            final String msg = fr.josselinonduty.snapchat.tools.CallGuard.message(title, video);
            android.app.Activity a = ModOverlay.getCurrentActivity();
            if (a == null) a = ModOverlay.getResumedActivity();
            if (a == null) return true;
            final android.app.Activity host = a;
            host.runOnUiThread(() -> {
                try {
                    new android.app.AlertDialog.Builder(host, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle(Loc.t("Confirm before calling"))
                            .setMessage(Loc.t(msg))
                            .setPositiveButton(Loc.t("Start call"), (d, w) -> {
                                allowNextCallAction = true;
                                try {
                                    java.lang.reflect.Method m = null;
                                    for (java.lang.reflect.Method cand : dispatcher.getClass().getDeclaredMethods()) {
                                        if (cand.getName().equals("d") && cand.getParameterTypes().length == 1) { m = cand; break; }
                                    }
                                    if (m == null) return;
                                    m.setAccessible(true);
                                    m.invoke(dispatcher, actionModel);
                                } catch (Throwable t) {
                                    allowNextCallAction = false;
                                    android.util.Log.w("SnapTweaksCallGuard", "native call dispatch failed: " + t);
                                }
                            })
                            .setNegativeButton(Loc.t("Cancel"), null)
                            .show();
                } catch (Throwable t) {
                    android.util.Log.w("SnapTweaksCallGuard", "confirm dialog failed: " + t);
                }
            });
            return true;
        } catch (Throwable t) {
            android.util.Log.w("SnapTweaksCallGuard", "call inspection failed: " + t);
            return false;
        }
    }

    private static Object field(Object obj, String name) {
        if (obj == null) return null;
        for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static String actionSheetItemTitle(Object item) {
        if (item == null) return null;
        try {
            java.lang.reflect.Field f = item.getClass().getDeclaredField("a");
            f.setAccessible(true);
            Object v = f.get(item);
            return v instanceof String ? (String) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object buildMenuItem(final String title, final Runnable action) {
        try {
            Class<?> itemCls = Class.forName("j4u0");
            Class<?> fn0 = Class.forName("kotlin.jvm.functions.Function0");
            Object unit = null;
            try {
                unit = Class.forName("kotlin.Unit").getField("INSTANCE").get(null);
            } catch (Throwable ignored) {
            }
            final Object unitValue = unit;
            Object fn = java.lang.reflect.Proxy.newProxyInstance(
                    fn0.getClassLoader(), new Class<?>[]{fn0}, (proxy, method, args) -> {
                        String n = method.getName();
                        if ("invoke".equals(n)) {
                            try {
                                action.run();
                            } catch (Throwable ignored) {
                            }
                            return unitValue;
                        }
                        if ("equals".equals(n)) {
                            return args != null && args.length > 0 && proxy == args[0];
                        }
                        if ("hashCode".equals(n)) return System.identityHashCode(proxy);
                        if ("toString".equals(n)) return "SnapTweaksAction:" + title;
                        return null;
                    });
            java.lang.reflect.Constructor<?> ctor = itemCls.getConstructor(String.class, fn0);
            return ctor.newInstance(title, fn);
        } catch (Throwable t) {
            // 14.37+ action-sheet item classes: Plain/SendTo models with (String, Function0).
            for (String className : new String[]{"ymv0", "cnv0"}) {
                try {
                    Class<?> itemCls = Class.forName(className);
                    Class<?> fn0 = Class.forName("kotlin.jvm.functions.Function0");
                    Object unit = null;
                    try {
                        unit = Class.forName("kotlin.Unit").getField("INSTANCE").get(null);
                    } catch (Throwable ignored) {
                    }
                    final Object unitValue = unit;
                    Object fn = java.lang.reflect.Proxy.newProxyInstance(
                            fn0.getClassLoader(), new Class<?>[]{fn0}, (proxy, method, args) -> {
                                String n = method.getName();
                                if ("invoke".equals(n)) {
                                    try {
                                        action.run();
                                    } catch (Throwable ignored) {
                                    }
                                    return unitValue;
                                }
                                if ("equals".equals(n)) {
                                    return args != null && args.length > 0 && proxy == args[0];
                                }
                                if ("hashCode".equals(n)) return System.identityHashCode(proxy);
                                if ("toString".equals(n)) return "SnapTweaksAction:" + title;
                                return null;
                            });
                    java.lang.reflect.Constructor<?> ctor = itemCls.getConstructor(String.class, fn0);
                    return ctor.newInstance(title, fn);
                } catch (Throwable ignored) {
                }
            }
            return null;
        }
    }

    // ---- Fake Snapscore (visual override of the displayed score on the own profile / score dialog) ----

    private static volatile java.lang.reflect.Field valdiTextViewField;
    private static volatile boolean valdiFieldTried;
    private static volatile String cachedScoreRaw;
    private static volatile String cachedScoreFormatted;

    private static String formattedFakeScore() {
        try {
            String raw = Prefs.getString(Prefs.FAKE_SNAP_SCORE, "");
            if (raw == null) return null;
            raw = raw.trim();
            if (raw.isEmpty()) return null;
            if (raw.equals(cachedScoreRaw)) return cachedScoreFormatted;
            StringBuilder digits = new StringBuilder();
            for (int i = 0; i < raw.length(); i++) {
                char c = raw.charAt(i);
                if (c >= '0' && c <= '9') digits.append(c);
            }
            if (digits.length() == 0) return null;
            long value;
            try {
                value = Long.parseLong(digits.toString());
            } catch (Throwable t) {
                value = 9999999L;
            }
            if (value < 0) value = 0;
            if (value > 9999999L) value = 9999999L;
            String plain = Long.toString(value);
            StringBuilder out = new StringBuilder();
            int len = plain.length();
            for (int i = 0; i < len; i++) {
                out.append(plain.charAt(i));
                int remaining = len - 1 - i;
                if (remaining > 0 && remaining % 3 == 0) out.append(',');
            }
            String formatted = out.toString();
            cachedScoreRaw = raw;
            cachedScoreFormatted = formatted;
            return formatted;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Score-like strings only: 4+ digits (optionally comma/dot/space grouped), short. */
    private static boolean looksLikeScore(String text) {
        if (text == null) return false;
        String t = text.trim();
        if (t.length() < 4 || t.length() > 24) return false;
        int digits = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c >= '0' && c <= '9') digits++;
            else if (c != ',' && c != '.' && c != ' ') return false;
        }
        return digits >= 4;
    }

    private static boolean isOwnProfileOrScoreDialog(android.view.View view) {
        try {
            android.view.ViewParent parent = view.getParent();
            int depth = 0;
            while (parent != null && depth < 40) {
                if (parent instanceof android.view.View) {
                    String name = parent.getClass().getName().toLowerCase(java.util.Locale.US);
                    if (name.contains("mysnapscore")) return true;
                    if (name.contains("friendsnapscore")) return false;
                    if (name.contains("friendprofile")) return false;
                    if (name.contains("myprofile3rootcomponent") || name.contains("myprofile")) return true;
                }
                parent = parent.getParent();
                depth++;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Hooked at the start of defpackage.g721.A(Object) (Valdi text attribute setter in 14.33.1.0).
     * Replaces the displayed Snapscore string with the user's fake score only when the text view
     * lives inside the own-profile root (MyProfile3RootComponent) or the MySnapScore pill dialog.
     */
    private static String applyUiEmoji(String s) {
        if (s == null) return null;
        try {
            String out = s;
            if (Prefs.getBool(Prefs.SNAP_UI_EMOJI_ON, false)) {
                out = fr.josselinonduty.snapchat.tools.NativeSender.applyCustomEmojiMap(out);
            }
            if (Prefs.getBool(Prefs.SNAP_UI_EMOJI_STRIP, false)) {
                out = fr.josselinonduty.snapchat.tools.NativeSender.stripEmoji(out);
            }
            return out;
        } catch (Throwable t) {
            return s;
        }
    }

    public static Object filterValdiText(Object helper, Object value) {
        if (helper == null || value == null || !(value instanceof CharSequence)) return value;
        try {
            String origText = value.toString();
            String uiText = applyUiEmoji(origText);
            Object outValue = (uiText != null && !uiText.equals(origText)) ? uiText : value;
            boolean uiChanged = outValue != value;
            boolean scoreOn = Prefs.getBool(Prefs.FAKE_SNAP_SCORE_ON, false);
            boolean streakOn = Prefs.getBool(Prefs.FAKE_SNAPSTREAK_ON, false);
            if (!scoreOn && !streakOn) return outValue;
            String text = origText;
            boolean scoreLike = scoreOn && looksLikeScore(text);
            boolean streakLike = streakOn && looksLikeStreakNumber(text);
            if (!scoreLike && !streakLike) return outValue;
            android.view.View tv = null;
            if (!valdiFieldTried) {
                valdiFieldTried = true;
                try {
                    java.lang.reflect.Field f = helper.getClass().getDeclaredField("a");
                    f.setAccessible(true);
                    valdiTextViewField = f;
                } catch (Throwable ignored) {
                }
            }
            if (valdiTextViewField != null) {
                Object o = valdiTextViewField.get(helper);
                if (o instanceof android.view.View) tv = (android.view.View) o;
            }
            if (tv == null || !isOwnProfileOrScoreDialog(tv)) return outValue;
            if (scoreLike) {
                String fake = formattedFakeScore();
                if (fake != null) return fake;
            }
            if (streakLike && isNearStreakLabel(tv)) {
                String fs = formattedFakeStreak();
                if (fs != null) return fs;
            }
            return outValue;
        } catch (Throwable t) {
            return value;
        }
    }

    /** Hooked at ValdiTextView.setText(CharSequence): same filter when text is set directly. */
    public static CharSequence filterValdiTextForView(Object view, Object value) {
        if (!(value instanceof CharSequence)) return (CharSequence) value;
        try {
            if (!(view instanceof android.view.View)) return (CharSequence) value;
            String origText = value.toString();
            String uiText = applyUiEmoji(origText);
            CharSequence outValue = (uiText != null && !uiText.equals(origText)) ? uiText : (CharSequence) value;
            boolean scoreOn = Prefs.getBool(Prefs.FAKE_SNAP_SCORE_ON, false);
            boolean streakOn = Prefs.getBool(Prefs.FAKE_SNAPSTREAK_ON, false);
            if (!scoreOn && !streakOn) return outValue;
            boolean scoreLike = scoreOn && looksLikeScore(origText);
            boolean streakLike = streakOn && looksLikeStreakNumber(origText);
            if (!scoreLike && !streakLike) return outValue;
            if (!isOwnProfileOrScoreDialog((android.view.View) view)) return outValue;
            if (scoreLike) {
                String fake = formattedFakeScore();
                if (fake != null) return fake;
            }
            if (streakLike && isNearStreakLabel((android.view.View) view)) {
                String fs = formattedFakeStreak();
                if (fs != null) return fs;
            }
            return outValue;
        } catch (Throwable t) {
            return (CharSequence) value;
        }
    }

    private static String formattedFakeStreak() {
        try {
            String raw = Prefs.getString(Prefs.FAKE_SNAPSTREAK, "");
            if (raw == null) return null;
            StringBuilder digits = new StringBuilder();
            for (int i = 0; i < raw.length(); i++) {
                char c = raw.charAt(i);
                if (c >= '0' && c <= '9') digits.append(c);
            }
            if (digits.length() == 0) return null;
            long v;
            try {
                v = Long.parseLong(digits.toString());
            } catch (Throwable t) {
                v = 9999L;
            }
            if (v < 0) v = 0;
            if (v > 9999L) v = 9999L;
            return Long.toString(v);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean looksLikeStreakNumber(String text) {
        if (text == null) return false;
        String t = text.trim();
        if (t.length() < 1 || t.length() > 4) return false;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    private static boolean isNearStreakLabel(android.view.View v) {
        try {
            android.view.ViewParent cur = v.getParent();
            for (int up = 0; up < 3 && cur != null; up++) {
                if (cur instanceof android.view.ViewGroup && containsStreakText((android.view.ViewGroup) cur, 0)) {
                    return true;
                }
                cur = cur.getParent();
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean containsStreakText(android.view.ViewGroup g, int depth) {
        if (g == null || depth > 6) return false;
        int n = Math.min(g.getChildCount(), 40);
        for (int i = 0; i < n; i++) {
            android.view.View c = g.getChildAt(i);
            if (c instanceof android.widget.TextView) {
                CharSequence t = ((android.widget.TextView) c).getText();
                if (t != null) {
                    String s = t.toString().toLowerCase(java.util.Locale.US);
                    if (s.contains("streak") || s.contains("\uD83D\uDD25")) return true;
                }
            }
            if (c instanceof android.view.ViewGroup && containsStreakText((android.view.ViewGroup) c, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static volatile Object savePolicyProhibited;

    /**
     * Hollowify port: Unsaveable Messages. Hooked at ConversationManager.CppProxy.sendMessageWithContent;
     * flips the outgoing LocalMessageContent's mSavePolicy to PROHIBITED so friends cannot save it.
     */
    private static volatile byte[] recentOutgoingChat;
    private static volatile long recentOutgoingAt;

    /** Called from MessageVault.onMessageBuilt: learns the account's own sender id and detects self. */
    public static boolean noteOwnSenderIfMatches(byte[] bytes, String senderHex) {
        try {
            String own = Prefs.getString(Prefs.OWN_SENDER_HEX, "");
            if (own != null && !own.isEmpty() && own.equalsIgnoreCase(senderHex)) return true;
            byte[] recent = recentOutgoingChat;
            if (recent != null && bytes != null && senderHex != null
                    && System.currentTimeMillis() - recentOutgoingAt < 30_000L
                    && java.util.Arrays.equals(recent, bytes)) {
                Prefs.setString(Prefs.OWN_SENDER_HEX, senderHex.toLowerCase(java.util.Locale.US));
                recentOutgoingChat = null;
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void onSendMessageContent(Object localMessageContent) {
        if (localMessageContent == null) return;
        try {
            fr.josselinonduty.snapchat.tools.HeadlessSnapRunner.onOutgoingContent(localMessageContent);
        } catch (Throwable ignored) {
        }
        try {
            Object ct = localMessageContent.getClass().getMethod("getContentType").invoke(localMessageContent);
            if (ct instanceof Enum && "CHAT".equals(((Enum<?>) ct).name())) {
                byte[] bytes = (byte[]) localMessageContent.getClass().getMethod("getContent").invoke(localMessageContent);
                if (bytes != null) {
                    recentOutgoingChat = bytes.clone();
                    recentOutgoingAt = System.currentTimeMillis();
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            if (Prefs.getBool(Prefs.UNSAVEABLE_MESSAGES, false)) {
                if (savePolicyProhibited == null) {
                    Class<?> sp = Class.forName("com.snapchat.client.messaging.SavePolicy");
                    @SuppressWarnings({"unchecked", "rawtypes"})
                    Object e = Enum.valueOf((Class<Enum>) sp, "PROHIBITED");
                    savePolicyProhibited = e;
                }
                java.lang.reflect.Field f = localMessageContent.getClass().getDeclaredField("mSavePolicy");
                f.setAccessible(true);
                f.set(localMessageContent, savePolicyProhibited);
            }
        } catch (Throwable ignored) {
        }
        try {
            if (Prefs.getBool(Prefs.SEND_OVERRIDE, false)) {
                Object ct = localMessageContent.getClass().getMethod("getContentType").invoke(localMessageContent);
                String name = ct instanceof Enum ? ((Enum<?>) ct).name() : String.valueOf(ct);
                if ("CHAT".equals(name)) {
                    byte[] bytes = (byte[]) localMessageContent.getClass().getMethod("getContent").invoke(localMessageContent);
                    String text = fr.josselinonduty.snapchat.tools.MessageVault.decodeChatText(bytes);
                    if (text != null) {
                        String out = fr.josselinonduty.snapchat.tools.NativeSender.transformOutgoing(text);
                        if (out != null && !out.equals(text)) {
                            byte[] edited = fr.josselinonduty.snapchat.tools.ProtoEdit.replaceChatText(bytes, out);
                            if (edited != null) {
                                java.lang.reflect.Field fc = localMessageContent.getClass().getDeclaredField("mContent");
                                fc.setAccessible(true);
                                fc.set(localMessageContent, edited);
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Hooked at the end of n1a0.<init> (media package manager) for the headless engine. */
    public static void onMediaPackageManagerBuilt(Object manager) {
        try {
            fr.josselinonduty.snapchat.tools.HeadlessSnapRunner.captureMediaPackageManager(manager);
        } catch (Throwable ignored) {
        }
    }

    /** Hooked at the end of ak4.<init> (call-site context) for the headless media package builder. */
    public static void onCallSiteBuilt(Object site, Object context) {
        try {
            fr.josselinonduty.snapchat.tools.HeadlessSnapRunner.captureCallSite(site, context);
        } catch (Throwable ignored) {
        }
    }

    /** Hooked at the end of c35.<init> (14.37 call-site context) for the headless media package builder. */
    public static void onCallSiteBuilt1437(Object site) {
        try {
            fr.josselinonduty.snapchat.tools.HeadlessSnapRunner.captureCallSite(site, null);
        } catch (Throwable ignored) {
        }
    }

    /** Hooked at the end of yba0.<init> (MediaResolver) for headless MessageMediaRef persistence. */
    public static void onMediaResolverBuilt(Object resolver) {
        try {
            fr.josselinonduty.snapchat.tools.HeadlessSnapRunner.captureMediaResolver(resolver);
        } catch (Throwable ignored) {
        }
    }

    /** Hooked at g051.uploadMedia entry: logs what the native messaging SDK asks to upload. */
    public static void onUploadMedia(Object content, Object destinations, Object callback) {
        try {
            fr.josselinonduty.snapchat.tools.HeadlessSnapRunner.logUploadMedia(content, destinations, callback);
        } catch (Throwable ignored) {
        }
    }

    /** Hooked at g051.n(Throwable, SendStatus): upload pipeline error handler. */
    public static void onUploadError(Object throwable, Object status) {
        try {
            fr.josselinonduty.snapchat.tools.HeadlessSnapRunner.logUploadError(throwable, status);
        } catch (Throwable ignored) {
        }
    }

    /** Hooked at g051.i(LocalMessageContent, SendStatus, UploadCallback): immediate upload abort. */
    public static void onUploadAbort(Object content, Object status) {
        try {
            fr.josselinonduty.snapchat.tools.HeadlessSnapRunner.logUploadAbort(content, status);
        } catch (Throwable ignored) {
        }
    }

    // ---- Extra feature hooks (hollowify/PurrfectSnap port batch) ----

    public static boolean disableCustomTabs() {
        return Prefs.getBool(Prefs.DISABLE_CUSTOM_TABS, false);
    }

    public static boolean disableGmsDialogs() {
        return Prefs.getBool(Prefs.DISABLE_GMS_DIALOGS, false);
    }

    /** mk.n(bje0): case index 11 is the Camera -> Memories Snap feed subscriber. */
    public static boolean blockMemoriesSnapFeed(Object subscriber) {
        if (subscriber == null || !Prefs.getBool(Prefs.DISABLE_MEMORIES_FEED, false)) return false;
        try {
            java.lang.reflect.Field f = subscriber.getClass().getDeclaredField("a");
            f.setAccessible(true);
            return f.getInt(subscriber) == 11;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean blockVolumeKey(int keyCode) {
        try {
            return (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP
                    || keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN)
                    && Prefs.getBool(Prefs.DEFAULT_VOLUME_CONTROLS, false);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean filterMusicActive(android.media.AudioManager audioManager) {
        try {
            if (Prefs.getBool(Prefs.HIDE_ACTIVE_MUSIC, false)) return false;
            return audioManager != null && audioManager.isMusicActive();
        } catch (Throwable t) {
            return false;
        }
    }

    /** Post-call wrapper used by the global isMusicActive call-site scan. */
    public static boolean filterMusicActiveResult(boolean original) {
        try {
            return Prefs.getBool(Prefs.HIDE_ACTIVE_MUSIC, false) ? false : original;
        } catch (Throwable t) {
            return original;
        }
    }

    public static boolean meoBypass() {
        return Prefs.getBool(Prefs.MEO_BYPASS, false);
    }

    public static void onInteractionInfoBuilt(Object info) {
        if (info == null || !Prefs.getBool(Prefs.DISABLE_REPLAY_FF, false)) return;
        try {
            java.lang.reflect.Field f = info.getClass().getDeclaredField("mLongPressActionState");
            f.setAccessible(true);
            Object cur = f.get(info);
            if (cur instanceof Enum && "REQUEST_SNAP_REPLAY".equals(((Enum<?>) cur).name())) {
                @SuppressWarnings({"unchecked", "rawtypes"})
                Object replacement = Enum.valueOf((Class<Enum>) f.getType(), "SHOW_CONVERSATION_ACTION_MENU");
                f.set(info, replacement);
            }
        } catch (Throwable ignored) {
        }
    }

    /** yiz0(StoryBoostState): expire boost banners older than 24h by zeroing start/end. */
    public static void onStoryBoostStateBuilt(Object state) {
        if (state == null || !Prefs.getBool(Prefs.INFINITE_STORY_BOOST, false)) return;
        try {
            java.lang.reflect.Field fb = state.getClass().getDeclaredField("b");
            java.lang.reflect.Field fc = state.getClass().getDeclaredField("c");
            fb.setAccessible(true);
            fc.setAccessible(true);
            long start = fb.getLong(state);
            if (start > 0L && System.currentTimeMillis() - start > 86_400_000L) {
                fb.setLong(state, 0L);
                fc.setLong(state, 0L);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Memories picker video duration config: null the three duration caps. */
    public static void onVideoDurationConfig(Object cfg) {
        if (cfg == null || !Prefs.getBool(Prefs.BYPASS_VIDEO_LENGTH, false)) return;
        try {
            Class<?> cls = cfg.getClass();
            for (String name : new String[]{"_maxSingleItemDurationMs", "_maxTotalDurationMs", "_maxSnapLengthMs"}) {
                try {
                    java.lang.reflect.Field f = cls.getDeclaredField(name);
                    f.setAccessible(true);
                    f.set(cfg, null);
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** zda(CameraRollMediaId): force durationMs (field c) to 10s for split mode. */
    public static void onCameraRollMediaIdBuilt(Object item) {
        if (item == null || !Prefs.getBool(Prefs.BYPASS_VIDEO_LENGTH, false)) return;
        try {
            java.lang.reflect.Field f = item.getClass().getDeclaredField("c");
            f.setAccessible(true);
            f.setLong(item, 10000L);
        } catch (Throwable ignored) {
        }
    }

    /**
     * cpa1.d(StreaksResult, conversationId, now) entry hook: when the Custom streak format
     * toggle is on, replaces Snapchat's hourglass emoji with a readable "5ðŸ”¥ 2h 15m" countdown.
     * Returns null to let Snapchat's original formatter handle missing/expired/unrecognised data.
     */
    public static String customStreakText(Object streaksResult, String conversationId, long now) {
        if (streaksResult == null || conversationId == null) return null;
        try {
            Object data = null;
            for (String methodName : new String[]{"b", "a"}) {
                try {
                    java.lang.reflect.Method b = streaksResult.getClass().getMethod(methodName);
                    Object mapObj = b.invoke(streaksResult);
                    if (mapObj instanceof java.util.Map) {
                        data = ((java.util.Map<?, ?>) mapObj).get(conversationId);
                        if (data != null) break;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (data == null) return null;
            Class<?> dc = data.getClass();
            java.lang.reflect.Field fa = dc.getDeclaredField("a");
            java.lang.reflect.Field fb = dc.getDeclaredField("b");
            fa.setAccessible(true);
            fb.setAccessible(true);
            int count = fa.getInt(data);
            long expiry = fb.getLong(data);
            boolean frozen = false;
            try {
                java.lang.reflect.Field fg = dc.getDeclaredField("g");
                fg.setAccessible(true);
                frozen = fg.getBoolean(data);
            } catch (Throwable ignored) {
            }
            if (count <= 0) return null;
            try {
                fr.josselinonduty.snapchat.tools.StreakAlert.onStreakSeen(conversationId, count, expiry, frozen, now);
            } catch (Throwable ignored) {
            }
            if (!Prefs.getBool(Prefs.STREAK_FORMAT, false)) return null;
            if (!frozen && now > expiry) return null;
            String countText = count == 100 ? "\uD83D\uDCAF" : Integer.toString(count);
            if (frozen) return countText + "\uD83D\uDD25 \u2744 frozen";
            long rem = Math.max(0L, expiry - now);
            String span;
            long h = rem / 3_600_000L;
            long m = (rem % 3_600_000L) / 60_000L;
            long s = (rem % 60_000L) / 1000L;
            if (h > 0) span = m > 0 ? (h + "h " + m + "m") : (h + "h");
            else if (m > 0) span = s > 0 ? (m + "m " + s + "s") : (m + "m");
            else span = s + "s";
            return countText + "\uD83D\uDD25 " + span;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Hooked at z620.run(): case 1 is the forced chat:showKeyboard runnable. */
    public static boolean blockForcedKeyboardRunnable(Object runnable) {
        if (runnable == null || !Prefs.getBool(Prefs.PREVENT_FORCED_KEYBOARD, false)) return false;
        try {
            for (Class<?> c = runnable.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField("a");
                    f.setAccessible(true);
                    if (f.getType() == byte.class) return f.getByte(runnable) == 1;
                    return f.getInt(runnable) == 1;
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable t) {
        }
        return false;
    }

    public static boolean telecomDisabled() {
        return Prefs.getBool(Prefs.DISABLE_TELECOM, false);
    }

    public static boolean blockOutgoingSend(Object localMessageContent) {
        try {
            return Prefs.getBool(Prefs.PREVENT_SEND, false);
        } catch (Throwable t) {
            return false;
        }
    }

    /** tw.j replacement: either request normally or auto-report all permissions granted. */
    public static void handlePermissionRequest(android.app.Activity activity, String[] permissions, int requestCode) {
        if (activity == null) return;
        try {
            if (!Prefs.getBool(Prefs.AUTO_GRANT_PERMISSIONS, false)) {
                activity.requestPermissions(permissions == null ? new String[0] : permissions, requestCode);
                return;
            }
            String[] perms = permissions == null ? new String[0] : permissions;
            int[] result = new int[perms.length];
            java.util.Arrays.fill(result, android.content.pm.PackageManager.PERMISSION_GRANTED);
            android.util.Log.i("SnapTweaksPerm", "activity auto-granted " + java.util.Arrays.toString(perms) + " code=" + requestCode);
            activity.onRequestPermissionsResult(requestCode, perms, result);
        } catch (Throwable ignored) {
        }
    }

    /** androidx.fragment.app.Fragment.requestPermissions entry hook: auto-report granted and skip the real request. */
    public static boolean handleFragmentPermissionRequest(Object fragment, String[] permissions, int requestCode) {
        if (fragment == null) return false;
        try {
            if (!Prefs.getBool(Prefs.AUTO_GRANT_PERMISSIONS, false)) return false;
            String[] perms = permissions == null ? new String[0] : permissions;
            int[] result = new int[perms.length];
            java.util.Arrays.fill(result, android.content.pm.PackageManager.PERMISSION_GRANTED);
            java.lang.reflect.Method callback = null;
            Class<?> c = fragment.getClass();
            while (c != null && c != Object.class && callback == null) {
                try {
                    callback = c.getDeclaredMethod("onRequestPermissionsResult", int.class, String[].class, int[].class);
                } catch (NoSuchMethodException ignored) {
                    c = c.getSuperclass();
                }
            }
            if (callback != null) {
                callback.setAccessible(true);
                callback.invoke(fragment, requestCode, perms, result);
            }
            android.util.Log.i("SnapTweaksPerm", "fragment auto-granted " + java.util.Arrays.toString(perms)
                    + " code=" + requestCode + " fragment=" + fragment.getClass().getName());
            return true;
        } catch (Throwable t) {
            android.util.Log.w("SnapTweaksPerm", "fragment auto-grant failed: " + t);
            return true;
        }
    }

    /** s4h.a / xla1.b app permission-check shortcut: true when auto-grant is on (caller returns 0 = granted). */
    public static boolean permissionCheckShortcut(String permission) {
        try {
            if (!Prefs.getBool(Prefs.AUTO_GRANT_PERMISSIONS, false)) return false;
            if (PERM_LOG_COUNT.getAndIncrement() < 20) {
                android.util.Log.i("SnapTweaksPerm", "check shortcut GRANTED for " + permission);
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Direct Context.checkSelfPermission call sites (l8m0/qyl0/e721): force GRANTED when auto-grant is on. */
    public static int autoGrantPermissionResult(int original) {
        if (original == 0) return 0;
        try {
            if (Prefs.getBool(Prefs.AUTO_GRANT_PERMISSIONS, false)) {
                if (PERM_LOG_COUNT.getAndIncrement() < 25) {
                    android.util.Log.i("SnapTweaksPerm", "checkSelfPermission override " + original + " -> GRANTED");
                }
                return 0;
            }
        } catch (Throwable ignored) {
        }
        return original;
    }

    /** Device Spoofer app-side Android ID reader hook (ojp/oq7/xic). */
    public static String spoofAndroidId(String original) {
        try {
            return fr.josselinonduty.snapchat.tools.DeviceSpoofer.spoofAndroidId(original);
        } catch (Throwable t) {
            return original;
        }
    }

    /** Device Spoofer app-side installer package reader hook (el81/hdb0/iz00/m3u0/pzb/BuildInfo). */
    public static String spoofInstallerPackage(String original) {
        try {
            return fr.josselinonduty.snapchat.tools.DeviceSpoofer.spoofInstallerPackage(original);
        } catch (Throwable t) {
            return original;
        }
    }

    /** ContentResult$CppProxy.getFilePath tail hook: save decrypted/resolved media to SnapVault. */
    public static void onContentResultPath(String path) {
        try {
            fr.josselinonduty.snapchat.vault.MediaVault.onResolvedPath(path, "ContentResult");
        } catch (Throwable ignored) {
        }
    }

    /** ContentResult$CppProxy.getZipEntryFilePath tail hook: save extracted story/chat media entries. */
    public static void onContentResultZipEntryPath(String path) {
        try {
            fr.josselinonduty.snapchat.vault.MediaVault.onResolvedPath(path, "ContentResultZip");
        } catch (Throwable ignored) {
        }
    }

    /** ContentResult$CppProxy.retrieveIfSingleFile tail hook: save single-file decrypted media bytes. */
    public static void onContentResultBuffer(java.nio.ByteBuffer buffer) {
        try {
            fr.josselinonduty.snapchat.vault.MediaVault.onResolvedBuffer(buffer, "ContentResultBuffer");
        } catch (Throwable ignored) {
        }
    }

    /** plw.onItemLongPress(rsw) entry hook: open Auto Snap Streak multi-select for that feed row. */
    public static boolean onFeedItemLongPressed(Object event) {
        try {
            if (event == null) return false;
            java.lang.reflect.Field fa = event.getClass().getDeclaredField("a");
            fa.setAccessible(true);
            Object u0w = fa.get(event);
            if (u0w == null) return false;
            Object xcu = null;
            for (Class<?> c = u0w.getClass(); c != null && c != Object.class && xcu == null; c = c.getSuperclass()) {
                for (String fieldName : new String[]{"n0", "o0"}) {
                    if (xcu != null) break;
                    try {
                        java.lang.reflect.Field fn = c.getDeclaredField(fieldName);
                        fn.setAccessible(true);
                        xcu = fn.get(u0w);
                    } catch (NoSuchFieldException ignored) {
                    }
                }
            }
            if (xcu == null) return false;
            fr.josselinonduty.snapchat.tools.AutoStreak.record(xcu);
            String conv = fr.josselinonduty.snapchat.tools.AutoStreak.convFor(xcu);
            if (conv == null) return false;
            String title = fr.josselinonduty.snapchat.tools.AutoStreak.titleFor(conv);
            if (title == null) {
                try {
                    Object ugm = null;
                    for (Class<?> c = xcu.getClass(); c != null && c != Object.class && ugm == null; c = c.getSuperclass()) {
                        try {
                            java.lang.reflect.Field fa2 = c.getDeclaredField("a");
                            fa2.setAccessible(true);
                            ugm = fa2.get(xcu);
                        } catch (NoSuchFieldException ignored) {
                        }
                    }
                    if (ugm != null) {
                        Object b = ugm.getClass().getField("b").get(ugm);
                        if (b instanceof String) title = ((String) b).trim();
                    }
                } catch (Throwable ignored) {
                }
            }
            fr.josselinonduty.snapchat.tools.AutoStreak.ensureTarget(conv, title);
            // Let Snapchat render its own long-press action sheet; the native-row injector adds
            // an "Auto Snap Streak" row to that sheet and pre-selects this conversation.
            fr.josselinonduty.snapchat.tools.AutoStreak.setPendingLongPress(conv, title);
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** wdc.onChatItemLongClicked entry hook: open Auto Snap Streak multi-select for that chat. */
    public static boolean onChatRowLongPressed(Object event) {
        try {
            if (event == null) return false;
            java.lang.reflect.Field fa = event.getClass().getDeclaredField("a");
            fa.setAccessible(true);
            Object s2d = fa.get(event);
            if (s2d == null) return false;
            Object p471 = null;
            for (Class<?> c = s2d.getClass(); c != null && c != Object.class && p471 == null; c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Field fy = c.getDeclaredField("Y");
                    fy.setAccessible(true);
                    p471 = fy.get(s2d);
                } catch (NoSuchFieldException ignored) {
                }
            }
            String conv = null;
            if (p471 != null) {
                try {
                    Object cid = p471.getClass().getMethod("getConversationId").invoke(p471);
                    conv = fr.josselinonduty.snapchat.tools.AutoStreak.normalizeHex(String.valueOf(cid));
                } catch (Throwable ignored) {
                }
            }
            String title = conv == null ? null : fr.josselinonduty.snapchat.tools.AutoStreak.titleFor(conv);
            if (title == null) {
                try {
                    java.lang.reflect.Field fb = event.getClass().getDeclaredField("b");
                    fb.setAccessible(true);
                    Object v = fb.get(event);
                    if (v instanceof android.view.View) {
                        title = findTitleInView((android.view.View) v, conv);
                    }
                } catch (Throwable ignored) {
                }
            }
            if (conv == null && title != null) {
                conv = fr.josselinonduty.snapchat.tools.MessageVault.findConversationHex(title);
            }
            if (conv == null) return false;
            fr.josselinonduty.snapchat.tools.AutoStreak.ensureTarget(conv, title);
            // Let Snapchat render its own long-press action sheet; the native-row injector adds
            // an "Auto Snap Streak" row to that sheet and pre-selects this conversation.
            fr.josselinonduty.snapchat.tools.AutoStreak.setPendingLongPress(conv, title);
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String findTitleInView(android.view.View v, String knownConv) {
        try {
            java.util.ArrayList<String> texts = new java.util.ArrayList<>();
            collectViewTexts(v, texts, 0);
            if (knownConv != null) {
                String known = fr.josselinonduty.snapchat.tools.AutoStreak.titleFor(knownConv);
                if (known != null) return known;
            }
            for (String s : texts) {
                if (s != null && s.length() >= 2 && s.length() <= 100
                        && !s.matches("[0-9]+") && !s.contains("ðŸ”¥") && !s.equalsIgnoreCase("Unread")) {
                    String hex = fr.josselinonduty.snapchat.tools.MessageVault.findConversationHex(s);
                    if (hex != null) return s;
                    if (fr.josselinonduty.snapchat.tools.AutoStreak.titleFor(hex) != null) return s;
                }
            }
            for (String s : texts) {
                if (s != null && s.length() >= 2 && s.length() <= 100 && !s.matches("[0-9]+")) return s;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void collectViewTexts(android.view.View v, java.util.List<String> out, int depth) {
        if (v == null || depth > 6 || out.size() > 24) return;
        if (v instanceof android.widget.TextView) {
            CharSequence cs = ((android.widget.TextView) v).getText();
            if (cs != null) {
                String s = cs.toString().trim();
                if (!s.isEmpty()) out.add(s);
            }
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collectViewTexts(g.getChildAt(i), out, depth + 1);
        }
    }

    /** Double tap chat item: copy text to clipboard + mark read; true suppresses reply camera. */
    public static boolean onChatItemDoubleTap(Object payload) {
        try {
            if (payload == null || !Prefs.getBool(Prefs.DOUBLE_TAP_ACTION, false)) return false;
            java.lang.reflect.Field fa = payload.getClass().getDeclaredField("a");
            fa.setAccessible(true);
            Object s2d = fa.get(payload);
            if (s2d == null) return false;
            Object vm = null;
            try {
                java.lang.reflect.Field fy = s2d.getClass().getDeclaredField("Y");
                fy.setAccessible(true);
                vm = fy.get(s2d);
            } catch (Throwable ignored) {
            }
            String text = "";
            String conv = null;
            long mid = 0L;
            if (vm != null) {
                for (String mn : new String[]{"P", "d", "K", "S", "u"}) {
                    try {
                        Object v = vm.getClass().getMethod(mn).invoke(vm);
                        if (v instanceof String) {
                            String s = ((String) v).trim();
                            if (!s.isEmpty() && s.length() < 2000 && !s.contains("UUID{")) {
                                text = s;
                                break;
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
                try {
                    Object v = vm.getClass().getMethod("getConversationId").invoke(vm);
                    if (v instanceof String) conv = (String) v;
                } catch (Throwable ignored) {
                }
                for (String mn : new String[]{"b0", "g", "c"}) {
                    try {
                        Object v = vm.getClass().getMethod(mn).invoke(vm);
                        if (v instanceof Long || v instanceof Integer) {
                            mid = ((Number) v).longValue();
                            if (mid != 0L) break;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            final String ftext = text;
            final String fconv = conv;
            final long fmid = mid;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                try {
                    android.content.Context app = fr.josselinonduty.snapchat.ModOverlay.getAppContext();
                    if (app != null && ftext != null && !ftext.isEmpty()) {
                        android.content.ClipboardManager cm = (android.content.ClipboardManager) app.getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(android.content.ClipData.newPlainText("Chat message", ftext));
                    }
                    if (fconv != null && fmid != 0L && fconv.matches("[0-9a-fA-F]{16,64}")) {
                        fr.josselinonduty.snapchat.tools.NativeSender.markRead(fconv, fmid, true, false);
                    }
                    if (app != null) {
                        android.widget.Toast.makeText(app, ftext == null || ftext.isEmpty() ? Loc.t("Marked read") : Loc.t("Copied message"), android.widget.Toast.LENGTH_SHORT).show();
                    }
                } catch (Throwable ignored) {
                }
            });
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Old Bitmoji Selfie: rewrite 3D Bitmoji render URLs to the old 3D/2D selfie endpoints. */
    public static String oldBitmojiUrl(String url) {
        if (url == null) return null;
        try {
            int mode = Prefs.getInt(Prefs.OLD_BITMOJI_SELFIE, 0);
            if (mode == 0) return url;
            if (!url.startsWith("https://images.bitmoji.com/3d/render/")
                    && !url.startsWith("https://cf-st.sc-cdn.net/3d/render/")) return url;
            String out = url.replace("ua=1", "");
            if (mode == 2) {
                if (out.contains("ua=")) out = out.replaceAll("ua=[^&]+", "ua=0");
                if (out.contains("trim=circle")) {
                    int slash = out.lastIndexOf('/');
                    String path = slash >= 0 ? out.substring(slash + 1) : out;
                    int q = path.indexOf('?');
                    if (q >= 0) path = path.substring(0, q);
                    out = "https://sdk.bitmoji.com/render/panel/" + path + "?transparent=1&trim=circle";
                }
            }
            while (out.endsWith("?") || out.endsWith("&")) out = out.substring(0, out.length() - 1);
            if (!out.equals(url) && BITMOJI_LOG_COUNT.getAndIncrement() < 5) {
                android.util.Log.i("SnapTweaksBitmoji", "mode=" + mode + " " + url + " -> " + out);
            }
            return out;
        } catch (Throwable ignored) {
            return url;
        }
    }

    private static final java.util.concurrent.atomic.AtomicInteger BITMOJI_LOG_COUNT = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger COF_LOG_COUNT = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger COF_SEEN_COUNT = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger CFG_HIT_COUNT = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger PERM_LOG_COUNT = new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger METRICS_LOG_COUNT = new java.util.concurrent.atomic.AtomicInteger();

    /** gy61.p tail hook: view binder finished binding prevModel to its item view. */
    public static void onViewItemBound(Object binder, Object prevModel) {
        try {
            fr.josselinonduty.snapchat.tools.SpotlightCommentsUsernames.onBound(binder, prevModel);
        } catch (Throwable ignored) {
        }
    }

    /** h010.<init> tail hook: capture the IdentityDelegate used for Snapchatter lookups. */
    public static void onIdentityDelegateBuilt(Object delegate) {
        try {
            fr.josselinonduty.snapchat.tools.SpotlightCommentsUsernames.captureDelegate(delegate);
        } catch (Throwable ignored) {
        }
    }

    /** gfh.<init> tail hook: capture the ConversationManagerDelegate for local message updates. */
    public static void onConversationManagerDelegateBuilt(Object delegate) {
        try {
            fr.josselinonduty.snapchat.tools.LocalMessageConverter.captureDelegate(delegate);
        } catch (Throwable ignored) {
        }
    }

    private static String configKeyName(Object key) {
        if (key == null) return "";
        try {
            Object n = key.getClass().getMethod("getName").invoke(key);
            return n == null ? "" : String.valueOf(n);
        } catch (Throwable ignored) {
            return String.valueOf(key);
        }
    }

    /**
     * COF override value for a config ID: TRUE when listed, FALSE when listed with a leading '!'
     * (e.g. "!ANDROID_SOME_EXPERIMENT"), null when not listed.
     */
    public static Boolean cofOverrideValue(String name) {
        if (name == null || name.isEmpty()) return null;
        try {
            if (!Prefs.getBool(Prefs.COF_OVERRIDE, false)) return null;
            String list = Prefs.getString(Prefs.COF_EXPERIMENTS, "");
            if (list == null || list.isEmpty()) return null;
            for (String part : list.split("[,\\s]+")) {
                String id = part.trim();
                if (id.isEmpty()) continue;
                boolean forceFalse = id.startsWith("!");
                String key = forceFalse ? id.substring(1).trim() : id;
                if (!key.isEmpty() && key.equalsIgnoreCase(name)) {
                    if (COF_LOG_COUNT.getAndIncrement() < 5) {
                        android.util.Log.i("SnapTweaksCof", "forced " + (!forceFalse) + " for config " + name);
                    }
                    return forceFalse ? Boolean.FALSE : Boolean.TRUE;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** True when the COF experiment list contains the given config ID (case-insensitive). */
    public static boolean cofExperimentForced(String name) {
        return Boolean.TRUE.equals(cofOverrideValue(name));
    }

    /**
     * fqh.A/a(i9g) + hxf.A/a(i9g) override: returns Boolean override or null to keep the original.
     * Boolean getters call this at their tail via configOverrideBooleanResult.
     */
    public static Boolean configOverrideBoolean(Object key) {
        try {
            String name = configKeyName(key);
            if (Prefs.getBool(Prefs.COF_OVERRIDE, false) && COF_SEEN_COUNT.getAndIncrement() < 25) {
                android.util.Log.i("SnapTweaksCof", "config query seen: " + name);
            }
            Boolean cof = cofOverrideValue(name);
            if (cof != null) return cof;
            if (!Prefs.getBool(Prefs.CONFIG_OVERRIDE, false)) return null;
            boolean hit = "BYPASS_AD_FEATURE_GATE".equals(name)
                    || "EARLY_CAMERA_HARDWARE_START".equals(name)
                    || "FORCE_CAMERA_HIGHEST_FPS".equals(name)
                    || "ANDROID_MEDIA_RECORDER_SURFACE_RECORDING_ENABLED".equals(name)
                    || "POPULATE_TAKE_PICTURE_API_JPEG_ORIENTATION".equals(name)
                    || "CAMERA_FEATURE_CONTINUITY".equals(name)
                    || "CAMERA2_CAPTURE_SESSION_WITH_SESSION_CONFIGURATION".equals(name)
                    || "CAMERA_USE_SCOPED_CONFIG_PROVIDER".equals(name)
                    || "CAMERA_ENABLE_LEGACY_BATCH_CAPTURE".equals(name)
                    || "CAMERA_ENABLE_CAMERA_SESSIONS".equals(name)
                    || "ALLOW_CAMERA1_ULTRAWIDE".equals(name)
                    || "CAMERA_ANDROID_ENABLE_IMAGE_READER_FOR_FRONT_CAMERA".equals(name)
                    || "CAMERA_ENABLE_TP_METHOD_DECISION_MAKER_FOR_HD_MODE".equals(name)
                    || "CAMERA_ANDROID_HD_MODE_STACKED_CAMERA".equals(name)
                    || "CAMERA_ANDROID_HD_MODE_PERSISTENCE".equals(name);
            if (hit) {
                if (CFG_HIT_COUNT.getAndIncrement() < 20) {
                    android.util.Log.i("SnapTweaksCfg", "config override true for " + name);
                }
                return Boolean.TRUE;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Tail hook for boolean config getters: replaces the returned value when overridden. */
    public static boolean configOverrideBooleanResult(boolean original, Object key) {
        Boolean override = configOverrideBoolean(key);
        return override != null ? override.booleanValue() : original;
    }

    /** Tail hook for int config getters: replaces the returned value when overridden. */
    public static int configOverrideIntResult(int original, Object key) {
        Integer override = configOverrideInt(key);
        return override != null ? override.intValue() : original;
    }

    /** fqh.E/u(i9g) override: returns Integer override or null to fall back. */
    public static Integer configOverrideInt(Object key) {
        try {
            if (!Prefs.getBool(Prefs.CONFIG_OVERRIDE, false)) return null;
            String name = configKeyName(key);
            if ("LIBJPEG_IMAGE_ENCODING_QUALITY".equals(name)
                    || "LIBJPEG_IMAGE_ENCODING_QUALITY_V2".equals(name)) {
                return Integer.valueOf(100);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** DisableMetrics: redirect HTTP analytics/tracking endpoint constants to loopback while blocking is on. */
    public static String filterAnalyticsUrl(String url) {
        if (url == null) return null;
        try {
            if (!Prefs.getBool(Prefs.BLOCK_ANALYTICS, true)) return url;
            String replacement = null;
            boolean gcpAnalyticsBase = url.equals("https://gcp.api.snapchat.com") || url.equals("https://gcp.api.snapchat.com/")
                    || url.contains("gcp.api.snapchat.com/track/");
            if (url.contains("app-analytics") || gcpAnalyticsBase
                    || url.contains("google-analytics.com") || url.contains("analytics.snapchat.com")
                    || url.contains("snap_token/api/blizzard")
                    || url.contains("/events_batch") || url.contains("/adtracker/")
                    || url.contains("snapads.com/v2/batch_track")) {
                if (url.contains("/analytics/bz")) replacement = "http://127.0.0.1/analytics/bz";
                else if (url.contains("/events_batch")) replacement = "http://127.0.0.1/events_batch";
                else if (url.contains("/adtracker/")) replacement = "http://127.0.0.1/adtracker";
                else if (url.contains("/v2/batch_track")) replacement = "http://127.0.0.1/batch_track";
                else if (url.contains("gcp.api.snapchat.com/track/")) replacement = "http://127.0.0.1/track";
                else if (url.contains("snap_token/api/blizzard")) replacement = "http://127.0.0.1/blizzard";
                else replacement = "http://127.0.0.1";
            }
            if (replacement != null) {
                if (METRICS_LOG_COUNT.getAndIncrement() < 15) {
                    android.util.Log.i("SnapTweaksMetrics", "blocked analytics url: " + url + " -> " + replacement);
                }
                return replacement;
            }
        } catch (Throwable ignored) {
        }
        return url;
    }

    private static String uuidHex(Object uuid) {
        if (uuid == null) return null;
        try {
            Object id = uuid.getClass().getMethod("getId").invoke(uuid);
            if (id instanceof byte[]) {
                byte[] b = (byte[]) id;
                StringBuilder sb = new StringBuilder(b.length * 2);
                for (byte x : b) sb.append(String.format(java.util.Locale.US, "%02x", x & 0xff));
                return sb.toString();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isPinnedConversation(String hex, String title) {
        try {
            String raw = Prefs.getString(Prefs.PINNED_CONVERSATIONS, "");
            if (raw == null || raw.isEmpty()) return false;
            for (String part : raw.split("[,\\n;]+")) {
                String token = part.trim();
                if (token.isEmpty()) continue;
                if (hex != null && token.equalsIgnoreCase(hex)) return true;
                if (title != null && !title.isEmpty() && token.equalsIgnoreCase(title)) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void onFeedEntryBuilt(Object entry) {
        if (entry == null || !Prefs.getBool(Prefs.PIN_CONVERSATIONS, false)) return;
        try {
            java.lang.reflect.Field fc = entry.getClass().getDeclaredField("mConversationId");
            fc.setAccessible(true);
            Object uuid = fc.get(entry);
            String hex = uuidHex(uuid);
            String title = null;
            try {
                java.lang.reflect.Field ft = entry.getClass().getDeclaredField("mConversationTitle");
                ft.setAccessible(true);
                Object t = ft.get(entry);
                title = t == null ? null : String.valueOf(t);
            } catch (Throwable ignored) {
            }
            if (!isPinnedConversation(hex, title)) return;
            java.lang.reflect.Field fp = entry.getClass().getDeclaredField("mPinnedTimestampMs");
            fp.setAccessible(true);
            fp.set(entry, Long.valueOf(1893456000000L));
        } catch (Throwable ignored) {
        }
    }

    public static void onPinnedConversationStatusChanged(Object uuid, Object status) {
        try {
            if (!Prefs.getBool(Prefs.PIN_CONVERSATIONS, false)) return;
            String hex = uuidHex(uuid);
            if (hex == null || status == null) return;
            String st = String.valueOf(status);
            String raw = Prefs.getString(Prefs.PINNED_CONVERSATIONS, "");
            java.util.List<String> parts = new java.util.ArrayList<>();
            if (raw != null && !raw.isEmpty()) {
                for (String p : raw.split("[,\\n;]+")) {
                    String t = p.trim();
                    if (!t.isEmpty()) parts.add(t);
                }
            }
            if ("UNPINNED".equals(st)) {
                parts.removeIf(p -> p.equalsIgnoreCase(hex));
            } else if ("PINNED".equals(st)) {
                boolean exists = false;
                for (String p : parts) if (p.equalsIgnoreCase(hex)) { exists = true; break; }
                if (!exists) parts.add(hex);
            }
            Prefs.setString(Prefs.PINNED_CONVERSATIONS, String.join(",", parts));
        } catch (Throwable ignored) {
        }
    }

    /** VoiceML asrTranscribe entry: override BaseASRConfig language model / UI language. */
    public static void overrideAsrConfig(Object asrConfig) {
        if (asrConfig == null || !Prefs.getBool(Prefs.BETTER_TRANSCRIPT, false)) return;
        try {
            String lang = Prefs.getString(Prefs.TRANSCRIPT_LANGUAGE, "en-US");
            if (lang == null) lang = "en-US";
            lang = lang.trim();
            if (lang.isEmpty()) return;
            java.lang.reflect.Field fb = asrConfig.getClass().getDeclaredField("mBaseConfig");
            fb.setAccessible(true);
            Object base = fb.get(asrConfig);
            if (base == null) return;
            for (String name : new String[]{"mLanguageModel", "mUiLanguage"}) {
                try {
                    java.lang.reflect.Field f = base.getClass().getDeclaredField(name);
                    if (f.getType() == String.class) {
                        f.setAccessible(true);
                        f.set(base, lang);
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** OperaViewerParams override: keeps stories/snaps playing instead of auto-advancing. */
    public static Object overrideOperaParam(Object keyObj, Object current) {
        try {
            if (keyObj == null || !Prefs.getBool(Prefs.UNLIMITED_SNAP_VIEW, false)) return null;
            java.lang.reflect.Field f = keyObj.getClass().getDeclaredField("a");
            f.setAccessible(true);
            Object n = f.get(keyObj);
            String name = n == null ? "" : n.toString();
            if ("auto_advance_mode".equals(name)) {
                Class<?> k65 = Class.forName("k65");
                return k65.getField("c").get(null); // NO_AUTO_ADVANCE
            }
            if ("auto_advance_max_loop_number".equals(name)) {
                return Integer.valueOf(Integer.MAX_VALUE);
            }
            if ("media_playback_mode".equals(name)) {
                Class<?> xxi0 = Class.forName("xxi0");
                return xxi0.getField("a").get(null); // LOOPING
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** FoldingLayoutManager.onLayoutCompleted: clear shouldScrollToBottom when pref on. */
    public static void beforeLayoutCompleted(Object layoutManager) {
        if (layoutManager == null || !Prefs.getBool(Prefs.PREVENT_SCROLL, false)) return;
        try {
            java.lang.reflect.Field f = layoutManager.getClass().getDeclaredField("L");
            f.setAccessible(true);
            f.setBoolean(layoutManager, false);
        } catch (Throwable ignored) {
        }
    }

    /** g0p.a() tail: add a cache buster + bigger limit to friend suggestion requests. */
    public static void patchSuggestMap(Object map) {
        if (!(map instanceof java.util.Map)) return;
        try {
            if (!Prefs.getBool(Prefs.SUGGESTIONS_REFRESH, false)) return;
            @SuppressWarnings("unchecked")
            java.util.Map<Object, Object> m = (java.util.Map<Object, Object>) map;
            m.put("_t", String.valueOf(System.currentTimeMillis()));
            m.put("limit", "100");
        } catch (Throwable ignored) {
        }
    }

    /** m9w friend-score query ctor: zero a duration threshold between 30 min and 10 days. */
    public static void onScoreUpdateQueryBuilt(Object query) {
        if (query == null || !Prefs.getBool(Prefs.NO_FRIEND_SCORE_DELAY, false)) return;
        try {
            Class<?> cls = query.getClass();
            for (String name : new String[]{"t", "X"}) {
                try {
                    java.lang.reflect.Field f = cls.getDeclaredField(name);
                    if (f.getType() != long.class) continue;
                    f.setAccessible(true);
                    long v = f.getLong(query);
                    if (v > 1_800_000L && v < 864_000_000L) f.setLong(query, 0L);
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- ChapChap Section 2: Settings V3 footer hook ----

    /**
     * Settings V3 native rows are hydration hooks for rows already declared in Snapchat's Valdi
     * settings hierarchy (NativeRowPopulator replaces matching navigation rows); appending a new
     * RowID there is silently ignored by the JS layer, so no native rows are injected. The footer
     * callback below is the only Settings hook; the old overlay injector was removed because its
     * scroll-height rewriting caused the large blank gaps in Settings.
     */
    /** Tail hook on xaq0.c(): provide the RootSettingsScreen footer's presentTweaks callback. */
    public static void onSettingsViewModelReady(Object vm) {
        if (vm == null) return;
        try {
            java.lang.reflect.Field f = vm.getClass().getDeclaredField("_presentTweaks");
            f.setAccessible(true);
            if (f.get(vm) != null) return;
            Class<?> fn0Cls = Class.forName("kotlin.jvm.functions.Function0");
            final Object unit = Class.forName("kotlin.Unit").getField("INSTANCE").get(null);
            Object tap = java.lang.reflect.Proxy.newProxyInstance(
                    fn0Cls.getClassLoader(), new Class<?>[]{fn0Cls},
                    (proxy, method, args) -> {
                        if ("invoke".equals(method.getName())) {
                            try {
                                android.app.Activity a = ModOverlay.getCurrentActivity();
                                if (a == null) a = ModOverlay.getResumedActivity();
                                if (a != null) ModOverlay.openPanel(a, "home");
                            } catch (Throwable ignored) {
                            }
                            return unit;
                        }
                        if ("toString".equals(method.getName())) return "ChapChapSettingsFooterTap";
                        if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                        return null;
                    });
            f.set(vm, tap);
            android.util.Log.i("ChapChapSettings", "presentTweaks footer callback installed");
        } catch (Throwable t) {
            android.util.Log.w("ChapChapSettings", "presentTweaks hook failed: " + t);
        }
    }

    // ---- ChapChap Section 2: Valdi host runtime capture for in-host Valdi subscreen routing ----

    private static volatile Object chapchapValdiRuntime;
    private static volatile Object chapchapMapValdiRuntime;

    /**
     * Entry hook on Valdi runtime p(ValdiRootView,...): captures the host Valdi runtime when
     * Settings mounts (for the settings subscreen host) and when Snap Map's MapChrome mounts
     * (for the Valdi-rendered Location Spoofer right-rail button).
     */
    public static void onValdiRootAttach(Object runtime, Object rootView, Object componentPath) {
        try {
            if (!(componentPath instanceof String)) return;
            String path = (String) componentPath;
            if (path.startsWith("RootSettingsComponent@")) {
                if (runtime != null) chapchapValdiRuntime = runtime;
                return;
            }
            if (path.startsWith("MapChrome@") || path.contains("map_chrome/")) {
                if (runtime != null && runtime != chapchapMapValdiRuntime) {
                    chapchapMapValdiRuntime = runtime;
                    android.util.Log.i("ChapChapValdiHost", "map chrome runtime captured component="
                            + path + " runtime=" + runtime.getClass().getName());
                }
            }
        } catch (Throwable t) {
            android.util.Log.w("ChapChapValdiHost", "attach hook failed: " + t);
        }
    }

    public static Object getChapchapValdiRuntime() {
        return chapchapValdiRuntime;
    }

    public static Object getMapValdiRuntime() {
        return chapchapMapValdiRuntime;
    }

    // ---- Valdi model hooks for Fake Snapscore / Fake Snapstreak (own profile pills + score dialog) ----

    public static void onValdiOwnProfilePillsBuilt(Object pillsContext) {
        try {
            fr.josselinonduty.snapchat.tools.ValdiFakeScore.onOwnProfilePillsBuilt(pillsContext);
        } catch (Throwable ignored) {
        }
    }

    public static void onValdiProfileSnapshotBuilt(Object snapshot) {
        try {
            fr.josselinonduty.snapchat.tools.ValdiFakeScore.onProfileSnapshotBuilt(snapshot);
        } catch (Throwable ignored) {
        }
    }

    public static void onValdiSnapScoreDialogModelBuilt(Object model) {
        try {
            fr.josselinonduty.snapchat.tools.ValdiFakeScore.onSnapScoreDialogModelBuilt(model);
        } catch (Throwable ignored) {
        }
    }

    public static void onValdiProfileStreakDataBuilt(Object streakData) {
        try {
            fr.josselinonduty.snapchat.tools.ValdiFakeScore.onProfileStreakDataBuilt(streakData);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Hooked at tgs0.&lt;init&gt; entry (Settings row view model, p7 = OnClickListener). When the
     * listener is Snapchat's logout click (isd0 case 24 for the hms0 logout item), replace it with
     * a ChapChap proxy that opens the custom account switcher instead of running logout.
     */
    public static android.view.View.OnClickListener filterSettingsRowClickListener(
            final android.view.View.OnClickListener original) {
        try {
            if (original == null) return null;
            Class<?> cls = original.getClass();
            if (!cls.getName().endsWith("isd0")) return original;
            java.lang.reflect.Field fa = cls.getDeclaredField("a");
            fa.setAccessible(true);
            if (fa.getInt(original) != 24) return original;
            java.lang.reflect.Field fb = cls.getDeclaredField("b");
            fb.setAccessible(true);
            Object target = fb.get(original);
            if (target == null) return original;
            String name = target.getClass().getName();
            if (!(name.equals("hms0") || name.endsWith(".hms0"))) return original;
            Object proxy = java.lang.reflect.Proxy.newProxyInstance(
                    android.view.View.OnClickListener.class.getClassLoader(),
                    new Class<?>[]{android.view.View.OnClickListener.class},
                    (p, method, args) -> {
                        String m = method.getName();
                        if ("onClick".equals(m)) {
                            android.app.Activity a = null;
                            if (args != null && args.length > 0 && args[0] instanceof android.view.View) {
                                android.content.Context c = ((android.view.View) args[0]).getContext();
                                if (c instanceof android.app.Activity) a = (android.app.Activity) c;
                            }
                            if (a == null) a = ModOverlay.getCurrentActivity();
                            if (a != null && !a.isFinishing()) {
                                android.util.Log.i("ChapChapAcctSwitch", "Settings logout row -> ChapChap account switcher");
                                fr.josselinonduty.snapchat.ui.AccountSwitcherDialog.show(a);
                            }
                            return null;
                        }
                        if ("equals".equals(m)) return p == (args != null && args.length > 0 ? args[0] : null);
                        if ("hashCode".equals(m)) return System.identityHashCode(p);
                        if ("toString".equals(m)) return "ChapChapLogoutClickProxy";
                        return null;
                    });
            android.util.Log.i("ChapChapAcctSwitch", "replaced Settings logout click listener with ChapChap switcher proxy");
            return (android.view.View.OnClickListener) proxy;
        } catch (Throwable t) {
            android.util.Log.w("ChapChapAcctSwitch", "logout listener filter failed: " + t);
            return original;
        }
    }

    /** Custom account switcher: uncheck LoginFragment's official "Save Login Info on your device" checkbox. */
    public static void forceDisableOneTapOptIn(final Object fragment) {
        if (fragment == null) return;
        try {
            // Zero-delay post: runs right after LoginFragment.t1/r1 returns, before the next UI draw.
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                try {
                    tryUncheckOneTapOptIn(fragment);
                } catch (Throwable t) {
                    android.util.Log.w("ChapChapAcctSwitch", "one-tap step failed: " + t);
                }
                try {
                    customiseLoginFragment(fragment);
                } catch (Throwable t) {
                    android.util.Log.w("ChapChapAcctSwitch", "login cleanup step failed: " + t);
                }
                try {
                    fr.josselinonduty.snapchat.tools.AccountSwitcher.onLoginFragmentReady(fragment);
                } catch (Throwable t) {
                    android.util.Log.w("ChapChapAcctSwitch", "login vault step failed: " + t);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    /** ChapChap landing screen branding hook (SplashFragmentV2.t1/r1). */
    public static void customiseSplashScreen(final Object fragment) {
        if (fragment == null) return;
        try {
            // Zero-delay post: runs right after SplashFragmentV2.r1 returns, before the next UI draw.
            android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
            Runnable apply = () -> {
                try {
                    customiseSplashNow(fragment);
                } catch (Throwable t) {
                    android.util.Log.w("ChapChapAcctSwitch", "splash customise failed: " + t);
                }
            };
            h.post(apply);
            h.postDelayed(apply, 220L);
        } catch (Throwable ignored) {
        }
    }

    private static android.view.View hookFragmentView(Object fragment) {
        try {
            if (fragment == null) return null;
            Object v = fragment.getClass().getMethod("getView").invoke(fragment);
            return v instanceof android.view.View ? (android.view.View) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void hideResId(android.content.Context ctx, android.view.View root, String name) {
        try {
            if (ctx == null || root == null || name == null) return;
            int id = ctx.getResources().getIdentifier(name, "id", ctx.getPackageName());
            if (id == 0) return;
            android.view.View v = root.findViewById(id);
            if (v != null) v.setVisibility(android.view.View.GONE);
        } catch (Throwable ignored) {
        }
    }

    private static void hideFragmentField(Object fragment, String fieldName) {
        try {
            if (fragment == null) return;
            java.lang.reflect.Field f = fragment.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object v = f.get(fragment);
            if (v instanceof android.view.View) ((android.view.View) v).setVisibility(android.view.View.GONE);
        } catch (Throwable ignored) {
        }
    }

    private static android.graphics.Bitmap loadBrandAsset(android.content.Context ctx, String name) {
        try {
            if (ctx == null) return null;
            try (java.io.InputStream in = ctx.getAssets().open(name)) {
                return android.graphics.BitmapFactory.decodeStream(in);
            }
        } catch (Throwable t) {
            android.util.Log.w("ChapChapAcctSwitch", "brand asset missing " + name + ": " + t);
            return null;
        }
    }

    private static android.view.View findLargestImageView(android.view.View v, int depth) {
        if (v == null || depth > 24) return null;
        android.view.View best = null;
        long bestArea = 0;
        if (v instanceof android.widget.ImageView) {
            int w = v.getWidth() > 0 ? v.getWidth() : v.getLayoutParams() != null ? v.getLayoutParams().width : 0;
            int h = v.getHeight() > 0 ? v.getHeight() : v.getLayoutParams() != null ? v.getLayoutParams().height : 0;
            best = v;
            bestArea = Math.max(0, w) * (long) Math.max(0, h);
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            int n = Math.min(g.getChildCount(), 80);
            for (int i = 0; i < n; i++) {
                android.view.View c = g.getChildAt(i);
                if (c instanceof android.widget.ImageView) {
                    int w = c.getWidth() > 0 ? c.getWidth() : c.getLayoutParams() != null ? c.getLayoutParams().width : 0;
                    int h = c.getHeight() > 0 ? c.getHeight() : c.getLayoutParams() != null ? c.getLayoutParams().height : 0;
                    long area = Math.max(0, w) * (long) Math.max(0, h);
                    if (best == null || area > bestArea) { best = c; bestArea = area; }
                }
                android.view.View deeper = findLargestImageView(c, depth + 1);
                if (deeper != null) {
                    int w = deeper.getWidth() > 0 ? deeper.getWidth() : deeper.getLayoutParams() != null ? deeper.getLayoutParams().width : 0;
                    int h = deeper.getHeight() > 0 ? deeper.getHeight() : deeper.getLayoutParams() != null ? deeper.getLayoutParams().height : 0;
                    long area = Math.max(0, w) * (long) Math.max(0, h);
                    if (best == null || area > bestArea) { best = deeper; bestArea = area; }
                }
            }
        }
        return best;
    }

    private static android.graphics.drawable.Drawable buildLoginButtonBackground(android.content.Context ctx, android.graphics.Bitmap mark) {
        float d = ctx.getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable base = new android.graphics.drawable.GradientDrawable();
        base.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        base.setCornerRadius(28f * d);
        base.setColor(0xFFFFFC00);
        base.setStroke(Math.max(2, Math.round(2f * d)), 0xFF111111);
        if (mark == null) return base;
        android.graphics.drawable.BitmapDrawable icon = new android.graphics.drawable.BitmapDrawable(ctx.getResources(), mark);
        icon.setAlpha(55);
        android.graphics.drawable.LayerDrawable layer = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{base, icon});
        layer.setLayerGravity(1, android.view.Gravity.CENTER);
        layer.setLayerWidth(1, Math.round(52f * d));
        layer.setLayerHeight(1, Math.round(52f * d));
        return layer;
    }

    private static void styleLoginTextView(android.content.Context ctx, android.widget.TextView tv) {
        float d = ctx.getResources().getDisplayMetrics().density;
        tv.setText(Loc.t("Log in"));
        tv.setTextColor(0xFF111111);
        tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 18f);
        tv.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        tv.setGravity(android.view.Gravity.CENTER);
        tv.setIncludeFontPadding(false);
        tv.setMinHeight(Math.round(56f * d));
        tv.setPadding(Math.round(16f * d), 0, Math.round(16f * d), 0);
        tv.setBackground(buildLoginButtonBackground(ctx, loadBrandAsset(ctx, "chapchap_login_mark.png")));
        try {
            android.view.ViewGroup.LayoutParams lp = tv.getLayoutParams();
            if (lp != null) {
                lp.height = Math.round(56f * d);
                if (lp instanceof android.widget.LinearLayout.LayoutParams) {
                    ((android.widget.LinearLayout.LayoutParams) lp).weight = 0f;
                }
                tv.setLayoutParams(lp);
            }
        } catch (Throwable ignored) {
        }
        tv.setClickable(true);
        tv.setFocusable(true);
        tv.setVisibility(android.view.View.VISIBLE);
    }

    private static void styleLoginButtonView(android.content.Context ctx, android.view.View login) {
        if (login instanceof android.widget.TextView) {
            styleLoginTextView(ctx, (android.widget.TextView) login);
            return;
        }
        if (login instanceof android.view.ViewGroup) {
            java.util.ArrayList<android.widget.TextView> texts = new java.util.ArrayList<>();
            collectTextViews(login, texts, 0);
            for (android.widget.TextView tv : texts) {
                styleLoginTextView(ctx, tv);
                break;
            }
        }
    }

    private static void hideFragmentFieldIfType(Object fragment, String fieldName, Class<?> type) {
        try {
            if (fragment == null) return;
            java.lang.reflect.Field f = fragment.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            Object v = f.get(fragment);
            if (v instanceof android.view.View && (type == null || type.isInstance(v))) {
                ((android.view.View) v).setVisibility(android.view.View.GONE);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void customiseSplashNow(Object fragment) {
        android.view.View root = hookFragmentView(fragment);
        if (root == null) return;
        final android.content.Context ctx = root.getContext();
        // Remove official Google sign-in and Sign Up buttons; leave only the login button.
        hideResId(ctx, root, "bottom_button");
        hideResId(ctx, root, "id_0x7f0b0c53");
        hideResId(ctx, root, "id_0x7f0b0c77");
        // 14.37: X0 is the Sign Up button, Y0 is the Google button; W0 is the login button.
        hideFragmentFieldIfType(fragment, "X0", android.view.View.class);
        hideFragmentFieldIfType(fragment, "Y0", android.view.View.class);

        // Replace Snapchat ghost logo with the ChapChap logo image.
        android.view.View logoView = findLargestImageView(root, 0);
        if (logoView instanceof android.widget.ImageView) {
            android.graphics.Bitmap logo = loadBrandAsset(ctx, "chapchap_login_logo.png");
            if (logo != null) {
                android.widget.ImageView iv = (android.widget.ImageView) logoView;
                iv.setImageBitmap(logo);
                iv.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                iv.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                iv.setAdjustViewBounds(false);
                iv.setScaleX(1.65f);
                iv.setScaleY(1.65f);
                if (iv.getParent() instanceof android.view.ViewGroup) {
                    ((android.view.ViewGroup) iv.getParent()).setClipChildren(false);
                    ((android.view.ViewGroup) iv.getParent()).setClipToPadding(false);
                }
                iv.setVisibility(android.view.View.VISIBLE);
            }
        }

        // Style the remaining login button as the single ChapChap Log in button.
        android.view.View login = null;
        try {
            int id = ctx.getResources().getIdentifier("login_text", "id", ctx.getPackageName());
            if (id != 0) login = root.findViewById(id);
        } catch (Throwable ignored) {
        }
        if (login == null) {
            try {
                java.lang.reflect.Field f = fragment.getClass().getDeclaredField("W0");
                f.setAccessible(true);
                Object v = f.get(fragment);
                if (v instanceof android.view.View) login = (android.view.View) v;
            } catch (Throwable ignored) {
            }
        }
        if (login != null) styleLoginButtonView(ctx, login);
        android.util.Log.i("ChapChapAcctSwitch", "customised landing page: Google/Sign Up hidden, logo replaced, Log in button styled");
    }

    private static void customiseLoginFragment(Object fragment) {
        android.view.View root = hookFragmentView(fragment);
        if (root == null) return;
        android.content.Context ctx = root.getContext();
        // Remove non-working Google and passkey buttons on patched builds; keep password + Log in only.
        hideResId(ctx, root, "id_0x7f0b0c52");
        hideResId(ctx, root, "id_0x7f0b0c76");
        hideResId(ctx, root, "id_0x7f0b1365");
        // 14.37: h1 = Google SnapButtonView, i1 = passkey SnapButtonView. Older builds: g1/h1 buttons.
        hideFragmentFieldIfType(fragment, "g1", android.widget.Button.class);
        hideFragmentFieldIfType(fragment, "h1", android.view.View.class);
        hideFragmentFieldIfType(fragment, "i1", android.view.View.class);
        // Official Snapchat save-login opt-in is replaced by the encrypted local vault; hide its checkbox/row.
        hideResId(ctx, root, "one_tap_login_opt_in_checkmark");
        hideFragmentFieldIfType(fragment, "a1", android.view.View.class);
        hideFragmentFieldIfType(fragment, "b1", android.view.View.class);
        try {
            java.util.ArrayList<android.widget.TextView> allTexts = new java.util.ArrayList<>();
            collectTextViews(root, allTexts, 0);
            for (android.widget.TextView tv : allTexts) {
                CharSequence cs = tv.getText();
                if (cs != null && cs.toString().toLowerCase(java.util.Locale.US).contains("save login info")) {
                    tv.setVisibility(android.view.View.GONE);
                }
            }
        } catch (Throwable ignored) {
        }
        // Hide the now-empty OR divider row if it does not contain the login fields/button.
        try {
            int navId = ctx.getResources().getIdentifier("nav_button", "id", ctx.getPackageName());
            java.util.ArrayList<android.widget.TextView> texts = new java.util.ArrayList<>();
            collectTextViews(root, texts, 0);
            for (android.widget.TextView tv : texts) {
                CharSequence cs = tv.getText();
                if (cs != null && "OR".equalsIgnoreCase(cs.toString().trim())) {
                    android.view.ViewParent p = tv.getParent();
                    if (p instanceof android.view.ViewGroup) {
                        android.view.ViewGroup pg = (android.view.ViewGroup) p;
                        android.view.View pv = (android.view.View) pg;
                        boolean holdsNav = navId != 0 && pg.findViewById(navId) != null;
                        if (!holdsNav && pg.getChildCount() <= 8 && pv.getHeight() < (int) (120 * ctx.getResources().getDisplayMetrics().density)) {
                            pv.setVisibility(android.view.View.GONE);
                        } else {
                            tv.setVisibility(android.view.View.GONE);
                        }
                    } else {
                        tv.setVisibility(android.view.View.GONE);
                    }
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
        android.util.Log.i("ChapChapAcctSwitch", "customised login form: Google/passkey buttons hidden");
    }

    private static void collectTextViews(android.view.View v, java.util.List<android.widget.TextView> out, int depth) {
        if (v == null || depth > 24 || out.size() > 160) return;
        if (v instanceof android.widget.TextView) out.add((android.widget.TextView) v);
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            int n = Math.min(g.getChildCount(), 80);
            for (int i = 0; i < n; i++) collectTextViews(g.getChildAt(i), out, depth + 1);
        }
    }

    private static void tryUncheckOneTapOptIn(Object fragment) {
        try {
            if (fragment == null) return;
            // 14.37.0.56: b1 is the CheckBox, a1 is the hide-password icon; 14.33 used b1 too, older builds a1.
            for (String fieldName : new String[]{"b1", "a1"}) {
                try {
                    java.lang.reflect.Field f = fragment.getClass().getDeclaredField(fieldName);
                    f.setAccessible(true);
                    Object box = f.get(fragment);
                    if (box instanceof android.widget.CheckBox) {
                        android.widget.CheckBox cb = (android.widget.CheckBox) box;
                        if (cb.isChecked()) {
                            cb.setChecked(false);
                            android.util.Log.i("ChapChapAcctSwitch", "official one-tap opt-in checkbox forced off (" + fieldName + ")");
                        }
                        return;
                    }
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable t) {
            android.util.Log.w("ChapChapAcctSwitch", "one-tap opt-in uncheck failed: " + t);
        }
    }
}
