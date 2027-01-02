/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.messenger;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.ReplacementSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.text.style.UpdateAppearance;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * multi-layer runtime engine for Messenger X0R Recalled Message Vault.
 *
 * <p>Covers all 4 layers independently without any hardcoded obfuscated class/field names:
 * <ol>
 *   <li><b>Universal ThreadView Marshaller</b> ({@link #onMessageMarshalled}): intercepts every
 *       MSYS / Armadillo / E2EE / ModularSync message built for display, caches live {@code Vsb}
 *       instances + persistent snapshots, and restores recalled text, photo, video, audio,
 *       sticker, file, and link bubbles natively in-chat with crimson {@code [Đã thu hồi]} spans.</li>
 *   <li><b>ModularSync Delete Delta</b> ({@link #shouldBlockModularUnsend}): captures pre-delete
 *       message state and blocks remote unsend-for-everyone overwrites in ModularSync chats.</li>
 *   <li><b>Inbox Last-Message Snippet</b> ({@link #onInboxSnippetBuilt}): caches live chat snippets
 *       and rewrites unsent tombstones in the inbox list with crimson {@code [Đã thu hồi]} badges.</li>
 *   <li><b>Background Push Capture &amp; Guard</b> ({@link #onNewMessageNotification},
 *       {@link #shouldKeepRecalledNotification}): captures incoming messages while backgrounded
 *       and preserves recall notifications.</li>
 * </ol>
 * All host DEX class/method/field names are resolved structurally at patch time and injected via
 * {@link #configureBridge(String)}. Zero root dependencies, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerRecalledMessageKeeper {
    private static final int MAX_LIVE_VSB_CACHE = 300;
    private static final int BADGE_CRIMSON = 0xFFE11D48;
    private static final int BADGE_AMBER = 0xFFD97706;
    private static final int BADGE_TEAL = 0xFF0EA5E9;
    private static final int BADGE_SLATE = 0xFF64748B;
    private static final String RECALL_ALERT_CHANNEL_ID = "zaxor_recalled_alerts";
    private static final java.util.Set<String> NOTIFIED_RECALL_KEYS =
            java.util.Collections.newSetFromMap(new ConcurrentHashMap<>());

    private static final Map<String, String> BRIDGE = new ConcurrentHashMap<>();

    private static final Map<String, Object> LIVE_VSB_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, Object>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
                    return size() > MAX_LIVE_VSB_CACHE;
                }
            });

    private static final Map<Object, Boolean> RESTORED_INSTANCES =
            Collections.synchronizedMap(new WeakHashMap<>());

    // Cached reflection handles (lazy initialized once per classloader)
    private static volatile boolean reflectionReady = false;
    private static volatile Class<?> clsTextMsg;
    private static volatile Class<?> clsPhotoMsg;
    private static volatile Class<?> clsVideoMsg;
    private static volatile Class<?> clsAudioMsg;
    private static volatile Class<?> clsStickerMsg;
    private static volatile Class<?> clsStickerAssetMsg;
    private static volatile Class<?> clsAttachmentMsg;
    private static volatile Class<?> clsXmaMsg;
    private static volatile Class<?> clsTombstoneMsg;
    private static volatile Class<?> clsTextBuilder;
    private static volatile Class<?> clsAudioBuilder;
    private static volatile Class<?> clsPhotoBuilder;
    private static volatile Class<?> clsVideoBuilder;
    private static volatile Class<?> clsPhotoModel;
    private static volatile Class<?> clsPhotoItemBuilder;
    private static volatile Class<?> clsVideoAttachment;
    private static volatile Class<?> clsVideoDataSource;
    private static volatile Class<?> clsVdsBuilder;
    private static volatile Class<?> clsImmutableList;
    private static volatile Class<?> clsT6mBase;
    private static volatile Class<?> clsT6nBase;
    private static volatile Class<?> clsSpanKey;
    private static volatile Class<?> clsSpanVal;
    private static volatile Class<?> clsMustacheKey;
    private static volatile Class<?> clsMustacheVal;
    private static volatile Class<?> clsSnippetBox;
    private static volatile Constructor<?> ctorTextBuilderEmpty;
    private static volatile Constructor<?> ctorTextBuilderCopy;
    private static volatile Constructor<?> ctorAudioBuilderEmpty;
    private static volatile Constructor<?> ctorPhotoBuilderEmpty;
    private static volatile Constructor<?> ctorPhotoItemBuilderEmpty;
    private static volatile Constructor<?> ctorPhotoFromBuilder;
    private static volatile Constructor<?> ctorVideoBuilderEmpty;
    private static volatile Constructor<?> ctorVideoAttachment;
    private static volatile Constructor<?> ctorVdsBuilderEmpty;
    private static volatile Constructor<?> ctorVdsFromBuilder;
    private static volatile Method mImmutableListOfOne;
    private static volatile Field fPhotoBuilderList;
    private static volatile Field fVideoBuilderAttachment;
    private static volatile Field fVdsUri;
    private static volatile Field fVdsStreamType;
    private static volatile Field fVideoAttachmentDuration;
    private static volatile int vaThumbIdx = -1;
    private static volatile int vaIdIdx = -1;
    private static volatile int vaHeightIdx = -1;
    private static volatile int vaWidthIdx = -1;
    private static volatile int vaDurIdx = -1;
    private static volatile int vaEndPosIdx = -1;
    private static volatile int vaStartPosIdx = -1;
    private static volatile int vaFileSizeIdx = -1;
    private static volatile Field fPhotoItemId;
    private static volatile Field fPhotoItemMsgId;
    private static volatile Field fPhotoItemMime;
    private static volatile Field fPhotoItemUri;
    private static volatile Field fPhotoItemThumbUri;
    private static volatile Field fPhotoItemW;
    private static volatile Field fPhotoItemH;
    private static volatile Field fPhotoItemThumbW;
    private static volatile Field fPhotoItemThumbH;
    private static volatile Constructor<?> ctorSpanVal;
    private static volatile Constructor<?> ctorMustacheVal;
    private static volatile Constructor<?> ctorSnippetBox;
    private static volatile Object spanKeySingleton;
    private static volatile Object mustacheKeySingleton;
    private static volatile Method mT6mBuild;
    private static volatile Method mT6mMetaPut;
    private static volatile Method mT6nWithMeta;
    private static volatile Method mT6nGetId;
    private static volatile Method mT6nOfflineId;
    private static volatile Method mT6nSender;
    private static volatile Method mT6nTimestamp;
    private static volatile Method mT6nIsSelf;
    private static volatile Field fTextBuilderCharSeq;
    private static volatile Field fTextMsgString;
    private static volatile Field fTextMsgCharSeq;
    private static volatile Field fTombstoneText;
    private static volatile Field fAudioBuilderDur;
    private static volatile Field fAudioBuilderUri;
    private static volatile Field fAudioMsgDur;
    private static volatile Field fAudioMsgUri;
    private static volatile Field fSenderName;
    private static volatile Field fSenderId;
    private static volatile Field fSnippetCharSeq;
    private static volatile Field fSummaryThreadKey;
    private static volatile List<FieldPair> t6nToT6mCopyPairs = Collections.emptyList();

    private static final class FieldPair {
        final Field src;
        final Field dst;
        final boolean copyList;

        FieldPair(Field src, Field dst, boolean copyList) {
            this.src = src;
            this.dst = dst;
            this.copyList = copyList;
        }
    }

    private MessengerRecalledMessageKeeper() {}

    /**
     * Configures structurally resolved host DEX symbols at application startup.
     * Format: {@code key=value;key2=value2;...}.
     */
    public static void configureBridge(String spec) {
        if (spec == null || spec.isEmpty()) return;
        String[] parts = spec.split(";");
        for (String part : parts) {
            int eq = part.indexOf('=');
            if (eq > 0 && eq < part.length() - 1) {
                BRIDGE.put(part.substring(0, eq).trim(), part.substring(eq + 1).trim());
            }
        }
        reflectionReady = false;
    }

    private static String cfg(String key) {
        String v = BRIDGE.get(key);
        return v != null ? v : "";
    }

    private static void ensureReflection(ClassLoader cl) {
        if (reflectionReady || BRIDGE.isEmpty()) return;
        synchronized (MessengerRecalledMessageKeeper.class) {
            if (reflectionReady) return;
            ClassLoader loader = cl != null ? cl : MessengerRecalledMessageKeeper.class.getClassLoader();
            clsTextMsg = loadCls(loader, cfg("textMsg"));
            clsPhotoMsg = loadCls(loader, cfg("photoMsg"));
            clsVideoMsg = loadCls(loader, cfg("videoMsg"));
            clsAudioMsg = loadCls(loader, cfg("audioMsg"));
            clsStickerMsg = loadCls(loader, cfg("stickerMsg"));
            clsStickerAssetMsg = loadCls(loader, cfg("stickerAssetMsg"));
            clsAttachmentMsg = loadCls(loader, cfg("attachmentMsg"));
            clsXmaMsg = loadCls(loader, cfg("xmaMsg"));
            clsTombstoneMsg = loadCls(loader, cfg("tombstoneMsg"));
            clsTextBuilder = loadCls(loader, cfg("textBuilder"));
            clsAudioBuilder = loadCls(loader, cfg("audioBuilder"));
            clsPhotoBuilder = loadCls(loader, cfg("photoBuilder"));
            clsVideoBuilder = loadCls(loader, cfg("videoBuilder"));
            clsPhotoModel = loadCls(loader, "com.facebook.xapp.messaging.threadview.model.photo.Photo");
            clsPhotoItemBuilder = loadCls(loader, cfg("photoItemBuilder"));
            clsVideoAttachment = loadCls(loader, "com.facebook.xapp.messaging.threadview.model.video.VideoAttachment");
            clsVideoDataSource = loadCls(loader, "com.facebook.video.engine.api.VideoDataSource");
            clsVdsBuilder = loadCls(loader, cfg("vdsBuilder"));
            clsImmutableList = loadCls(loader, "com.google.common.collect.ImmutableList");
            clsT6mBase = loadCls(loader, cfg("t6mBase"));
            clsT6nBase = loadCls(loader, cfg("t6nBase"));
            clsSpanKey = loadCls(loader, cfg("spanKey"));
            clsSpanVal = loadCls(loader, cfg("spanVal"));
            clsMustacheKey = loadCls(loader, cfg("mustacheKey"));
            clsMustacheVal = loadCls(loader, cfg("mustacheVal"));
            clsSnippetBox = loadCls(loader, cfg("snippetBox"));

            if (clsTextBuilder != null) {
                ctorTextBuilderEmpty = findCtor(clsTextBuilder);
                if (clsTextMsg != null) {
                    ctorTextBuilderCopy = findCtor(clsTextBuilder, clsTextMsg);
                }
                fTextBuilderCharSeq = findFieldByNameOrType(clsTextBuilder, cfg("textBuilderCharSeq"), CharSequence.class);
            }
            if (clsTextMsg != null) {
                fTextMsgString = findFieldByNameOrType(clsTextMsg, cfg("textMsgStr"), String.class);
                fTextMsgCharSeq = findFieldByNameOrType(clsTextMsg, cfg("textMsgCharSeq"), CharSequence.class);
            }
            if (clsTombstoneMsg != null) {
                fTombstoneText = findFieldByNameOrType(clsTombstoneMsg, cfg("tombstoneText"), String.class);
            }
            if (clsAudioBuilder != null) {
                ctorAudioBuilderEmpty = findCtor(clsAudioBuilder);
                fAudioBuilderDur = findFieldByNameOrType(clsAudioBuilder, "", long.class);
                fAudioBuilderUri = findFieldByNameOrType(clsAudioBuilder, "", Uri.class);
            }
            if (clsAudioMsg != null) {
                fAudioMsgDur = findFieldByNameOrType(clsAudioMsg, "", long.class);
                fAudioMsgUri = findFieldByNameOrType(clsAudioMsg, "", Uri.class);
            }
            if (clsPhotoBuilder != null && clsPhotoModel != null && clsPhotoItemBuilder != null && clsImmutableList != null) {
                ctorPhotoBuilderEmpty = findCtor(clsPhotoBuilder);
                ctorPhotoItemBuilderEmpty = findCtor(clsPhotoItemBuilder);
                ctorPhotoFromBuilder = findCtor(clsPhotoModel, clsPhotoItemBuilder);
                fPhotoBuilderList = findFieldByNameOrType(clsPhotoBuilder, "", clsImmutableList);
                try {
                    mImmutableListOfOne = clsImmutableList.getMethod("of", Object.class);
                } catch (Throwable ignored) {}
                fPhotoItemId = findFieldByName(clsPhotoItemBuilder, cfg("pId"));
                fPhotoItemMsgId = findFieldByName(clsPhotoItemBuilder, cfg("pMsgId"));
                fPhotoItemMime = findFieldByName(clsPhotoItemBuilder, cfg("pMime"));
                fPhotoItemUri = findFieldByName(clsPhotoItemBuilder, cfg("pUri"));
                fPhotoItemThumbUri = findFieldByName(clsPhotoItemBuilder, cfg("pThumbUri"));
                fPhotoItemW = findFieldByName(clsPhotoItemBuilder, cfg("pW"));
                fPhotoItemH = findFieldByName(clsPhotoItemBuilder, cfg("pH"));
                fPhotoItemThumbW = findFieldByName(clsPhotoItemBuilder, cfg("pThumbW"));
                fPhotoItemThumbH = findFieldByName(clsPhotoItemBuilder, cfg("pThumbH"));
            }
            if (clsVideoBuilder != null && clsVideoAttachment != null && clsVideoDataSource != null
                    && clsVdsBuilder != null && clsImmutableList != null) {
                ctorVideoBuilderEmpty = findCtor(clsVideoBuilder);
                fVideoBuilderAttachment = findFieldByNameOrType(clsVideoBuilder, "", clsVideoAttachment);
                ctorVdsBuilderEmpty = findCtor(clsVdsBuilder);
                ctorVdsFromBuilder = findCtor(clsVideoDataSource, clsVdsBuilder);
                fVdsUri = findFieldByNameOrType(clsVdsBuilder, cfg("vdsUriField"), Uri.class);
                fVdsStreamType = findFieldByName(clsVdsBuilder, cfg("vdsStreamTypeField"));
                fVideoAttachmentDuration = findFieldByName(clsVideoAttachment, cfg("vaDurField"));
                if (mImmutableListOfOne == null) {
                    try {
                        mImmutableListOfOne = clsImmutableList.getMethod("of", Object.class);
                    } catch (Throwable ignored) {}
                }
                Constructor<?> bestVaCtor = null;
                for (Constructor<?> c : clsVideoAttachment.getDeclaredConstructors()) {
                    if (c.getParameterTypes().length >= 15
                            && (bestVaCtor == null || c.getParameterTypes().length > bestVaCtor.getParameterTypes().length)) {
                        bestVaCtor = c;
                    }
                }
                if (bestVaCtor != null) {
                    bestVaCtor.setAccessible(true);
                    ctorVideoAttachment = bestVaCtor;
                }
                vaThumbIdx = parseIntCfg("vaThumbIdx");
                vaIdIdx = parseIntCfg("vaIdIdx");
                vaHeightIdx = parseIntCfg("vaHeightIdx");
                vaWidthIdx = parseIntCfg("vaWidthIdx");
                vaDurIdx = parseIntCfg("vaDurIdx");
                vaEndPosIdx = parseIntCfg("vaEndPosIdx");
                vaStartPosIdx = parseIntCfg("vaStartPosIdx");
                vaFileSizeIdx = parseIntCfg("vaFileSizeIdx");
            }
            if (clsSpanKey != null) {
                Field skf = findStaticFieldByNameOrType(clsSpanKey, cfg("spanKeyField"), clsSpanKey);
                if (skf != null) {
                    try { spanKeySingleton = skf.get(null); } catch (Throwable ignored) {}
                }
            }
            if (clsSpanVal != null) {
                ctorSpanVal = findCtor(clsSpanVal, Spannable.class);
            }
            if (clsMustacheKey != null) {
                Field mkf = findStaticFieldByNameOrType(clsMustacheKey, cfg("mustacheKeyField"), clsMustacheKey);
                if (mkf != null) {
                    try { mustacheKeySingleton = mkf.get(null); } catch (Throwable ignored) {}
                }
            }
            if (clsMustacheVal != null) {
                ctorMustacheVal = findCtor(clsMustacheVal, String.class, String.class, boolean.class);
            }
            if (clsSnippetBox != null) {
                ctorSnippetBox = findCtor(clsSnippetBox, CharSequence.class);
                fSnippetCharSeq = findFieldByNameOrType(clsSnippetBox, cfg("snippetField"), CharSequence.class);
            }
            if (clsT6mBase != null) {
                mT6mBuild = findMethodByName(clsT6mBase, cfg("t6mBuild"), 0);
                mT6mMetaPut = findMethodByName(clsT6mBase, cfg("t6mMetaPut"), 2);
            }
            if (clsT6nBase != null) {
                mT6nGetId = findMethodByName(clsT6nBase, cfg("t6nGetId"), 0);
                mT6nOfflineId = findMethodByName(clsT6nBase, cfg("t6nOfflineId"), 0);
                mT6nSender = findMethodByName(clsT6nBase, cfg("t6nSender"), 0);
                mT6nTimestamp = findMethodByName(clsT6nBase, cfg("t6nTimestamp"), 0);
                mT6nIsSelf = findMethodByName(clsT6nBase, cfg("t6nIsSelf"), 0);
                mT6nWithMeta = findMethodByName(clsT6nBase, cfg("t6nWithMeta"), 2);
            }
            Class<?> senderCls = mT6nSender != null ? mT6nSender.getReturnType() : null;
            if (senderCls != null && senderCls != Object.class) {
                fSenderName = findFieldByName(senderCls, cfg("senderNameField"));
                fSenderId = findFieldByName(senderCls, cfg("senderIdField"));
            }
            if (clsT6nBase != null && clsT6mBase != null) {
                t6nToT6mCopyPairs = parseCopyPairs(clsT6nBase, clsT6mBase, cfg("copyPairs"));
            }
            reflectionReady = true;
        }
    }

    // ── Layer 1: Universal ThreadView Message Marshaller ────────────────────

    /** Single-argument hot-path entrypoint invoked at {@code MailboxMessageListAdapter} return. */
    public static Object onMessageMarshalled(Object vsb) {
        return onMessageMarshalled(vsb, null, null, 0);
    }

    /**
     * Hooked right before {@code MailboxMessageListAdapter} returns each marshalled {@code Vsb}.
     * Captures live messages and replaces tombstones with their preserved/restored original content.
     */
    public static Object onMessageMarshalled(Object vsb, Object c8Me, Object c6kn, int rowIdx) {
        if (vsb == null) return null;
        try {
            ensureReflection(vsb.getClass().getClassLoader());
            if (Boolean.TRUE.equals(RESTORED_INSTANCES.get(vsb))) {
                return vsb;
            }
            boolean isTombstone = isTombstoneLikeVsb(vsb);
            if (!isTombstone) {
                return captureLiveVsb(vsb);
            }
            return handleTombstoneVsb(vsb);
        } catch (Throwable t) {
            MessengerLogger.w("onMessageMarshalled skipped: " + t.getMessage());
            return vsb;
        }
    }

    private static Object captureLiveVsb(Object vsb) {
        String msgId = invokeString(mT6nGetId, vsb);
        String offlineId = invokeString(mT6nOfflineId, vsb);
        if (msgId.isEmpty() && offlineId.isEmpty()) return vsb;

        // Avoid re-capturing an already-badged recalled/edited bubble or unsent placeholder if recycled by Messenger
        boolean isText = isInstance(clsTextMsg, vsb);
        String rawText = "";
        if (isText) {
            rawText = readTextMsgContent(vsb);
            if (containsRecalledBadge(rawText) || containsEditedBadge(rawText) || isUnsentSnippetText(rawText)) {
                return vsb;
            }
        }

        if (!msgId.isEmpty()) LIVE_VSB_CACHE.put(msgId, vsb);
        if (MessengerRecalledVaultStore.isUsableOfflineId(offlineId)) {
            LIVE_VSB_CACHE.put("ot:" + offlineId, vsb);
        }

        MessengerRecalledVaultStore.VaultEntry snap = extractEntryFromVsb(vsb, msgId, offlineId, false);

        // Edit History Vault detection: compare against prior snapshot with strict identity + text normalization
        MessengerRecalledVaultStore.VaultEntry editedEntry = null;
        if (isText && !rawText.isEmpty() && snap != null
                && MessengerSettings.isActive(MessengerPatchFeature.RECALLED_MESSAGE_VAULT)
                && MessengerSettings.isRecalledEditHistoryEnabled()) {
            MessengerRecalledVaultStore.VaultEntry prior =
                    MessengerRecalledVaultStore.findRecalledOrSnapshot(msgId, offlineId);
            boolean isSelf = invokeBoolean(mT6nIsSelf, vsb);
            if (prior != null
                    && MessengerRecalledVaultStore.sameMessageIdentity(prior, snap)
                    && (MessengerRecalledVaultStore.TYPE_TEXT.equals(prior.contentType)
                    || MessengerRecalledVaultStore.TYPE_EDITED.equals(prior.contentType))
                    && !prior.text.isEmpty()
                    && !MessengerRecalledVaultStore.isEquivalentTextForEdit(prior.text, rawText)
                    && (!isSelf || MessengerSettings.isRecalledKeepOwnEnabled())) {
                editedEntry = MessengerRecalledVaultStore.recordEdited(prior, rawText, System.currentTimeMillis());
            } else {
                MessengerRecalledVaultStore.VaultEntry existingEdited =
                        MessengerRecalledVaultStore.findEdited(msgId, offlineId);
                if (existingEdited != null
                        && MessengerRecalledVaultStore.sameMessageIdentity(existingEdited, snap)
                        && !MessengerRecalledVaultStore.isEquivalentTextForEdit(
                                existingEdited.originalTextBeforeEdit(), rawText)) {
                    editedEntry = existingEdited;
                }
            }
        }

        if (snap != null) {
            if (editedEntry == null) {
                MessengerRecalledVaultStore.recordSnapshot(snap);
            }
            if (!snap.isSelf) {
                long nowMs = System.currentTimeMillis();
                if (!snap.threadId.isEmpty()) {
                    MessengerWave9Helpers.recordVipActivity(snap.threadId, nowMs);
                }
                if (!snap.senderName.isEmpty()) {
                    MessengerWave9Helpers.recordVipActivity(snap.senderName, nowMs);
                }
                if (snap.sentTimestampMs > 0L && (nowMs - snap.sentTimestampMs) <= 15_000L
                        && MessengerWave9Helpers.shouldPlaySoundInOpenChat()
                        && MessengerWave9Helpers.markFreshIncomingMessageId(msgId)) {
                    MessengerWave9Helpers.playCustomChatChime(MessengerSettings.getAppContext());
                }
            }
            // Opportunistically pre-archive local media files (and short-lived voice/sticker files)
            // when the feature + media archiving are enabled so deletion of local temp cache never loses them.
            if (MessengerSettings.isActive(MessengerPatchFeature.RECALLED_MESSAGE_VAULT)
                    && MessengerSettings.isRecalledMediaArchiveEnabled()
                    && !MessengerRecalledVaultStore.TYPE_TEXT.equals(snap.contentType)
                    && (!snap.mediaUrl.isEmpty() || !snap.thumbUrl.isEmpty())) {
                String primary = !snap.mediaUrl.isEmpty() ? snap.mediaUrl : snap.thumbUrl;
                boolean isLocal = isLocalMediaUri(primary) || isLocalMediaUri(snap.thumbUrl);
                boolean isRemotePhoto = MessengerRecalledVaultStore.TYPE_PHOTO.equals(snap.contentType)
                        && (isHttpUri(primary) || isHttpUri(snap.thumbUrl));
                boolean isRemoteViewOnceVideo = MessengerRecalledVaultStore.TYPE_VIDEO.equals(snap.contentType)
                        && isViewOnceEntry(snap)
                        && (isHttpUri(primary) || isHttpUri(snap.thumbUrl));
                if (isLocal || isRemotePhoto || isRemoteViewOnceVideo) {
                    MessengerRecalledVaultStore.archiveMediaAsync(snap, isRemotePhoto || isRemoteViewOnceVideo);
                }
            }
        }

        // Resurrect View-Once ("Đã xem" / "Viewed" or ephemeral) photo & video bubbles from our archived copy
        // when Unlimited View-Once Replay is active, turning them into permanently viewable media!
        if (!isText && MessengerSettings.isActive(MessengerPatchFeature.X0R_EPHEMERAL_CAPTURE)) {
            MessengerRecalledVaultStore.VaultEntry storedVo =
                    MessengerRecalledVaultStore.findRecalledOrSnapshot(msgId, offlineId);
            if (storedVo != null && isViewOnceEntry(storedVo) && hasSurvivingFile(storedVo.archivedPath)) {
                Object restoredVo = MessengerRecalledVaultStore.TYPE_VIDEO.equals(storedVo.contentType)
                        ? buildArchivedVideoVsb(vsb, storedVo, formatViewOnceReplayBadge(storedVo))
                        : buildArchivedPhotoVsb(vsb, storedVo, formatViewOnceReplayBadge(storedVo));
                if (restoredVo != null) {
                    RESTORED_INSTANCES.put(restoredVo, Boolean.TRUE);
                    return restoredVo;
                }
            }
        }

        // Keyword Message Shield: mask live text messages matching user's shielded keyword list
        if (isText && !rawText.isEmpty() && MessengerWave9Helpers.shouldMaskMessageText(rawText)) {
            Object masked = buildKeywordShieldedTextFromLive(vsb);
            if (masked != null) {
                RESTORED_INSTANCES.put(masked, Boolean.TRUE);
                return masked;
            }
        }

        boolean exactTsActive = MessengerSettings.isActive(MessengerPatchFeature.EXACT_MESSAGE_TIMESTAMPS);
        String sentBadge = (exactTsActive && snap != null && snap.sentTimestampMs > 0L)
                ? MessengerTimestampHelper.formatSentBadge(snap.sentTimestampMs, snap.threadId)
                : "";

        // Render inline amber [Đã sửa · Gốc: "..."] directly in TextMessage Spannable body
        // (guaranteed visible even when Messenger's native "Đã chỉnh sửa" header occupies the mustache slot!)
        if (editedEntry != null && editedEntry.isEdited() && MessengerSettings.isRecalledBadgeEnabled()) {
            Object withEditBadge = buildBadgedEditedTextFromLive(vsb, rawText, editedEntry);
            if (withEditBadge == null) {
                withEditBadge = attachCustomMustacheToLiveVsb(vsb, formatEditedMustacheBadge(editedEntry));
            }
            if (withEditBadge != null) {
                Object finalEdited = withEditBadge;
                if (!sentBadge.isEmpty()) {
                    Object withTs = attachCustomMustacheToLiveVsb(withEditBadge, sentBadge);
                    if (withTs != null) finalEdited = withTs;
                }
                RESTORED_INSTANCES.put(finalEdited, Boolean.TRUE);
                return finalEdited;
            }
        }

        // Render inline teal [Dịch: "..."] mustache badge if user pinned a translation for this message
        if (isText && MessengerSettings.isActive(MessengerPatchFeature.INLINE_TRANSLATE)
                && MessengerSettings.isTranslatePinBadgeEnabled()) {
            String pinnedTr = MessengerTranslatorEngine.getPinnedTranslation(msgId);
            if (pinnedTr != null && !pinnedTr.isEmpty()) {
                String trBadge = formatTranslatedMustacheBadge(pinnedTr);
                String combined = sentBadge.isEmpty() ? trBadge : (trBadge + " · " + sentBadge);
                Object withTrBadge = attachCustomMustacheToLiveVsb(vsb, combined);
                if (withTrBadge != null) {
                    RESTORED_INSTANCES.put(withTrBadge, Boolean.TRUE);
                    return withTrBadge;
                }
            }
        }

        // Render exact sent timestamp (HH:mm:ss & optional contact timezone) under live messages
        if (!sentBadge.isEmpty()) {
            Object withTsBadge = attachCustomMustacheToLiveVsb(vsb, sentBadge);
            if (withTsBadge != null) {
                RESTORED_INSTANCES.put(withTsBadge, Boolean.TRUE);
                return withTsBadge;
            }
        }
        return vsb;
    }

    /**
     * Extracts {@code [msgId, text]} from any host {@code Vsb} instance for cross-helper features
     * (such as Inline Message Translator) using the already structurally resolved TextMessage bridge.
     */
    public static String[] extractTextAndIdFromVsb(Object vsb) {
        if (vsb == null) return null;
        try {
            ensureReflection(vsb.getClass().getClassLoader());
            String msgId = invokeString(mT6nGetId, vsb);
            String text = "";
            if (isInstance(clsTextMsg, vsb)) {
                text = readStringField(fTextMsgString, vsb);
                if (text.isEmpty() && fTextMsgCharSeq != null) {
                    Object cs = fTextMsgCharSeq.get(vsb);
                    if (cs != null) text = cs.toString();
                }
            } else {
                // Fallback scan for any non-ID String field if called on caption/XMA/custom text Vsb
                for (Field f : vsb.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    if (f.getType() == String.class || f.getType() == CharSequence.class) {
                        f.setAccessible(true);
                        Object v = f.get(vsb);
                        if (v != null) {
                            String s = v.toString().trim();
                            if (!s.isEmpty() && !s.equals(msgId) && !s.startsWith("m_")
                                    && !s.startsWith("mid.$") && !isAllDigits(s)
                                    && !s.startsWith("http") && s.length() > text.length()) {
                                text = s;
                            }
                        }
                    }
                }
            }
            text = stripRecalledSuffix(text);
            if (text.isEmpty()) return null;
            return new String[]{msgId, text};
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String stripRecalledSuffix(String s) {
        if (s == null) return "";
        String t = s.trim();
        int idx = t.indexOf("\nGỐC");
        if (idx < 0) idx = t.indexOf("\nORIG");
        if (idx < 0) idx = t.indexOf("\nĐÃ SỬA");
        if (idx < 0) idx = t.indexOf("\nEDITED");
        if (idx < 0) idx = t.indexOf("\nĐÃ THU HỒI");
        if (idx < 0) idx = t.indexOf("\nRECALLED");
        if (idx < 0) idx = t.indexOf("\n⊘ ");
        if (idx < 0) idx = t.indexOf("\n✎ ");
        if (idx < 0) idx = t.indexOf("\n[Đã thu hồi");
        if (idx < 0) idx = t.indexOf("\n[Recalled");
        if (idx > 0) t = t.substring(0, idx).trim();
        return t;
    }

    private static Object handleTombstoneVsb(Object tombstoneVsb) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.RECALLED_MESSAGE_VAULT)) {
            return tombstoneVsb;
        }
        String msgId = invokeString(mT6nGetId, tombstoneVsb);
        String offlineId = invokeString(mT6nOfflineId, tombstoneVsb);
        boolean isSelf = invokeBoolean(mT6nIsSelf, tombstoneVsb);
        if (isSelf && !MessengerSettings.isRecalledKeepOwnEnabled()) {
            return tombstoneVsb;
        }

        String senderHint = extractSenderNameFromVsbOrTombstone(tombstoneVsb);
        String senderIdHint = extractSenderIdFromVsb(tombstoneVsb);

        Object liveVsb = lookupLiveVsb(msgId, offlineId);
        if (liveVsb != null && !isCompatibleLiveVsb(liveVsb, msgId, isSelf, senderIdHint, senderHint)) {
            liveVsb = null;
        }
        MessengerRecalledVaultStore.VaultEntry stored =
                MessengerRecalledVaultStore.findRecalledOrSnapshot(msgId, offlineId);
        if (stored != null && !isCompatibleVaultEntry(stored, msgId, isSelf, senderIdHint, senderHint)) {
            stored = null;
        }

        if (liveVsb == null && stored == null) {
            String claimId = !msgId.isEmpty() ? msgId : offlineId;
            stored = MessengerRecalledVaultStore.claimInboxFallbackForThread(
                    safeCurrentThreadKey(), senderHint, isSelf, claimId);
        }

        if (liveVsb == null && stored == null) {
            MessengerLogger.w("Recall miss in ThreadView: msgId="
                    + (!msgId.isEmpty()) + ", offlineId=" + (!offlineId.isEmpty())
                    + ", isSelf=" + isSelf
                    + ", thread=" + (!safeCurrentThreadKey().isEmpty())
                    + ", vaultCount=" + MessengerRecalledVaultStore.getCount());
            return tombstoneVsb;
        }

        // Build or enrich permanent Vault record
        MessengerRecalledVaultStore.VaultEntry recallRecord;
        if (liveVsb != null) {
            MessengerRecalledVaultStore.VaultEntry fromLive = extractEntryFromVsb(liveVsb, msgId, offlineId, true);
            if (fromLive != null && stored != null && !stored.archivedPath.isEmpty()
                    && fromLive.archivedPath.isEmpty()) {
                fromLive = fromLive.withArchivedPath(stored.archivedPath);
            }
            recallRecord = fromLive != null ? fromLive : stored;
        } else {
            recallRecord = stored;
        }
        if (recallRecord != null) {
            String fallbackSender = extractSenderNameFromVsbOrTombstone(tombstoneVsb);
            if (recallRecord.senderName.isEmpty() && !fallbackSender.isEmpty()) {
                recallRecord = new MessengerRecalledVaultStore.VaultEntry(
                        !recallRecord.messageId.isEmpty() ? recallRecord.messageId : msgId,
                        !recallRecord.offlineId.isEmpty() ? recallRecord.offlineId : offlineId,
                        recallRecord.threadId.isEmpty() ? safeCurrentThreadKey() : recallRecord.threadId,
                        recallRecord.senderId,
                        fallbackSender,
                        isSelf || recallRecord.isSelf,
                        recallRecord.contentType,
                        recallRecord.text,
                        recallRecord.mediaUrl,
                        recallRecord.thumbUrl,
                        recallRecord.archivedPath,
                        recallRecord.durationMs,
                        recallRecord.sentTimestampMs > 0L ? recallRecord.sentTimestampMs : invokeLong(mT6nTimestamp, tombstoneVsb),
                        recallRecord.editedTimestampMs,
                        System.currentTimeMillis(),
                        "threadview",
                        recallRecord.editHistory);
            }
            boolean alreadyRecalled = MessengerRecalledVaultStore.findRecalled(msgId, offlineId) != null;
            if (!alreadyRecalled || recallRecord.recalledTimestampMs <= 0L) {
                recallRecord = recallRecord.withRecalledTimestamp(System.currentTimeMillis(), "threadview");
            }
            if (MessengerSettings.isRecalledVaultLogEnabled()) {
                recallRecord = MessengerRecalledVaultStore.recordRecalled(recallRecord);
            }
            if (!alreadyRecalled && recallRecord != null && !recallRecord.isSelf) {
                fireInstantRecallNotification(recallRecord);
            }
            if (MessengerSettings.isRecalledMediaArchiveEnabled()
                    && recallRecord != null
                    && !MessengerRecalledVaultStore.TYPE_TEXT.equals(recallRecord.contentType)) {
                if (!hasSurvivingFile(recallRecord.archivedPath)) {
                    String localUri = isLocalMediaUri(recallRecord.mediaUrl) ? recallRecord.mediaUrl
                            : (isLocalMediaUri(recallRecord.thumbUrl) ? recallRecord.thumbUrl : "");
                    if (!localUri.isEmpty()) {
                        File localArchived = MessengerRecalledVaultStore.archiveUriBlocking(
                                recallRecord.primaryKey(), recallRecord.contentType, localUri, false);
                        if (localArchived != null && localArchived.isFile() && localArchived.length() > 0L) {
                            recallRecord = recallRecord.withArchivedPath(localArchived.getAbsolutePath());
                            if (MessengerSettings.isRecalledVaultLogEnabled()) {
                                recallRecord = MessengerRecalledVaultStore.recordRecalled(recallRecord);
                            }
                        }
                    }
                }
                if (!hasSurvivingFile(recallRecord.archivedPath)) {
                    MessengerRecalledVaultStore.archiveMediaAsync(recallRecord, true);
                }
            }
        }

        // Case A: Live Vsb in memory (same session) -> native restoration!
        if (liveVsb != null) {
            if (isInstance(clsTextMsg, liveVsb)) {
                Object badged = buildBadgedTextFromLive(liveVsb, recallRecord);
                if (badged != null) {
                    RESTORED_INSTANCES.put(badged, Boolean.TRUE);
                    return badged;
                }
            }
            if (isInstance(clsAudioMsg, liveVsb) && recallRecord != null && hasSurvivingFile(recallRecord.archivedPath)) {
                Object rebuiltAudio = buildArchivedAudioVsb(tombstoneVsb, recallRecord);
                if (rebuiltAudio != null) {
                    RESTORED_INSTANCES.put(rebuiltAudio, Boolean.TRUE);
                    return rebuiltAudio;
                }
            }
            if (isInstance(clsVideoMsg, liveVsb) && recallRecord != null && hasSurvivingFile(recallRecord.archivedPath)) {
                Object rebuiltVideo = buildArchivedVideoVsb(tombstoneVsb, recallRecord);
                if (rebuiltVideo != null) {
                    RESTORED_INSTANCES.put(rebuiltVideo, Boolean.TRUE);
                    return rebuiltVideo;
                }
            }
            if ((isInstance(clsPhotoMsg, liveVsb) || isInstance(clsStickerMsg, liveVsb)
                    || isInstance(clsStickerAssetMsg, liveVsb))
                    && recallRecord != null && hasSurvivingFile(recallRecord.archivedPath)) {
                Object rebuiltPhoto = buildArchivedPhotoVsb(tombstoneVsb, recallRecord);
                if (rebuiltPhoto != null) {
                    RESTORED_INSTANCES.put(rebuiltPhoto, Boolean.TRUE);
                    return rebuiltPhoto;
                }
            }
            // Photos, Videos, Audio, Stickers, Files, Links: keep live native Vsb intact AND attach crimson [Recalled] mustache badge!
            Object badgedLive = attachMustacheToLiveVsb(liveVsb, recallRecord);
            Object resultLive = badgedLive != null ? badgedLive : liveVsb;
            RESTORED_INSTANCES.put(resultLive, Boolean.TRUE);
            return resultLive;
        }

        // Case B: Cold restart / background-captured -> reconstruct native Vsb from persistent Vault!
        if (recallRecord != null) {
            if (MessengerRecalledVaultStore.TYPE_AUDIO.equals(recallRecord.contentType)
                    && hasSurvivingFile(recallRecord.archivedPath)) {
                Object rebuiltAudio = buildArchivedAudioVsb(tombstoneVsb, recallRecord);
                if (rebuiltAudio != null) {
                    RESTORED_INSTANCES.put(rebuiltAudio, Boolean.TRUE);
                    return rebuiltAudio;
                }
            }
            if (MessengerRecalledVaultStore.TYPE_VIDEO.equals(recallRecord.contentType)
                    && hasSurvivingFile(recallRecord.archivedPath)) {
                Object rebuiltVideo = buildArchivedVideoVsb(tombstoneVsb, recallRecord);
                if (rebuiltVideo != null) {
                    RESTORED_INSTANCES.put(rebuiltVideo, Boolean.TRUE);
                    return rebuiltVideo;
                }
            }
            if ((MessengerRecalledVaultStore.TYPE_PHOTO.equals(recallRecord.contentType)
                    || MessengerRecalledVaultStore.TYPE_STICKER.equals(recallRecord.contentType))
                    && hasSurvivingFile(recallRecord.archivedPath)) {
                Object rebuiltPhoto = buildArchivedPhotoVsb(tombstoneVsb, recallRecord);
                if (rebuiltPhoto != null) {
                    RESTORED_INSTANCES.put(rebuiltPhoto, Boolean.TRUE);
                    return rebuiltPhoto;
                }
            }
            Object rebuiltText = buildRestoredTextFromEntry(tombstoneVsb, recallRecord);
            if (rebuiltText != null) {
                RESTORED_INSTANCES.put(rebuiltText, Boolean.TRUE);
                return rebuiltText;
            }
        }
        return tombstoneVsb;
    }

    private static Object buildKeywordShieldedTextFromLive(Object liveTextMsg) {
        if (ctorTextBuilderCopy == null || mT6mBuild == null || fTextBuilderCharSeq == null) return null;
        try {
            String placeholder = MessengerWave9Helpers.formatShieldedPlaceholder();
            SpannableStringBuilder ssb = new SpannableStringBuilder(placeholder);
            ssb.setSpan(new ForegroundColorSpan(BADGE_SLATE), 0, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ssb.setSpan(new StyleSpan(Typeface.ITALIC), 0, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            Object builder = ctorTextBuilderCopy.newInstance(liveTextMsg);
            fTextBuilderCharSeq.set(builder, ssb);
            attachSpannableMetadata(builder, ssb);
            return mT6mBuild.invoke(builder);
        } catch (Throwable t) {
            MessengerLogger.w("buildKeywordShieldedTextFromLive failed: " + t.getMessage());
            return null;
        }
    }

    private static Object buildBadgedTextFromLive(Object liveTextMsg, MessengerRecalledVaultStore.VaultEntry entry) {
        if (ctorTextBuilderCopy == null || mT6mBuild == null || fTextBuilderCharSeq == null) return null;
        try {
            String raw = readStringField(fTextMsgString, liveTextMsg);
            if (raw.isEmpty() && fTextMsgCharSeq != null) {
                Object cs = fTextMsgCharSeq.get(liveTextMsg);
                if (cs != null) raw = cs.toString();
            }
            if (raw.isEmpty()) return null;
            CharSequence styled = MessengerSettings.isRecalledBadgeEnabled()
                    ? buildBadgedText(raw, entry)
                    : raw;
            Object builder = ctorTextBuilderCopy.newInstance(liveTextMsg);
            fTextBuilderCharSeq.set(builder, styled);
            attachSpannableMetadata(builder, styled);
            return mT6mBuild.invoke(builder);
        } catch (Throwable t) {
            MessengerLogger.w("buildBadgedTextFromLive failed: " + t.getMessage());
            return null;
        }
    }

    private static Object buildBadgedEditedTextFromLive(
            Object liveTextMsg, String currentText, MessengerRecalledVaultStore.VaultEntry editedEntry) {
        if (ctorTextBuilderCopy == null || mT6mBuild == null || fTextBuilderCharSeq == null) return null;
        if (currentText == null || currentText.isEmpty() || editedEntry == null) return null;
        try {
            CharSequence styled = buildEditedBadgedText(currentText, editedEntry);
            Object builder = ctorTextBuilderCopy.newInstance(liveTextMsg);
            fTextBuilderCharSeq.set(builder, styled);
            attachSpannableMetadata(builder, styled);
            return mT6mBuild.invoke(builder);
        } catch (Throwable t) {
            MessengerLogger.w("buildBadgedEditedTextFromLive failed: " + t.getMessage());
            return null;
        }
    }

    private static final int META_TIME_COLOR = 0xFF8A94A6;
    private static final int OLD_TEXT_COLOR = 0xFF64748B;
    private static final int PILL_ORIG_BG = 0x2A38BDF8;
    private static final int PILL_ORIG_STROKE = 0xD938BDF8;
    private static final int PILL_ORIG_DOT = 0xFF38BDF8;
    private static final int PILL_ORIG_TEXT = 0xFFF0F9FF;
    private static final int PILL_EDIT_BG = 0x2AFBBF24;
    private static final int PILL_EDIT_STROKE = 0xD9FBBF24;
    private static final int PILL_EDIT_DOT = 0xFFFBBF24;
    private static final int PILL_EDIT_TEXT = 0xFFFFFBEB;
    private static final int PILL_RECALL_BG = 0x2AFB7185;
    private static final int PILL_RECALL_STROKE = 0xD9FB7185;
    private static final int PILL_RECALL_DOT = 0xFFFB7185;
    private static final int PILL_RECALL_TEXT = 0xFFFFF1F2;
    private static final int PILL_TIME_BG = 0x2294A3B8;
    private static final int PILL_TIME_STROKE = 0xB338BDF8;
    private static final int PILL_TIME_DOT = 0xFF38BDF8;
    private static final int PILL_TIME_TEXT = 0xFFF1F5F9;

    /**
     * Futuristic translucent Liquid Glass Neon stadium pill rendered directly inside Messenger bubbles.
     * Combines genuine frosted translucency, top-edge glass specular sheen, soft neon bloom + crisp
     * permanent rim, glowing status dot, and adaptive text contrast for both Light & Dark chat bubbles.
     * Expands FontMetricsInt so top/bottom neon rims are NEVER clipped across stacked lines.
     * Scales proportionally with text size (zero Resources dependency, 100% API 26+ & pure-JVM safe).
     */
    static final class CapsulePillSpan extends ReplacementSpan {
        private final int bgColor;
        private final int strokeColor;
        private final int dotColor;
        private final int textColor;
        private final float sizeRatio;

        CapsulePillSpan(int bgColor, int strokeColor, int dotColor, int textColor, float sizeRatio) {
            this.bgColor = bgColor;
            this.strokeColor = strokeColor;
            this.dotColor = dotColor;
            this.textColor = textColor;
            this.sizeRatio = sizeRatio;
        }

        private float scaledTextSize(Paint paint) {
            return Math.max(16f, paint.getTextSize() * sizeRatio);
        }

        private static boolean isHostDarkTheme() {
            try {
                Context ctx = MessengerSettings.getAppContext();
                if (ctx != null && ctx.getResources() != null && ctx.getResources().getConfiguration() != null) {
                    int night = ctx.getResources().getConfiguration().uiMode
                            & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
                    return night == android.content.res.Configuration.UI_MODE_NIGHT_YES;
                }
            } catch (Throwable ignored) {}
            return false;
        }

        private static int adaptiveLightSurfaceText(int strokeArgb) {
            int r = Math.round(((strokeArgb >> 16) & 0xFF) * 0.48f);
            int g = Math.round(((strokeArgb >> 8) & 0xFF) * 0.42f);
            int b = Math.round((strokeArgb & 0xFF) * 0.54f);
            return 0xFF000000 | (r << 16) | (g << 8) | b;
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            if (end - start > 2 && text.charAt(start) == '[' && text.charAt(end - 1) == ']') {
                start++;
                end--;
            }
            float origSize = paint.getTextSize();
            Typeface origTf = paint.getTypeface();
            float sz = scaledTextSize(paint);
            paint.setTextSize(sz);
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            float textW = paint.measureText(text, start, end);
            float padH = sz * 0.68f;
            float dotSpace = sz * 0.62f;
            int padVPx = Math.max(6, Math.round(sz * 0.36f));
            if (fm != null) {
                Paint.FontMetricsInt sfm = paint.getFontMetricsInt();
                if (sfm != null) {
                    fm.ascent = Math.min(fm.ascent, sfm.ascent - padVPx);
                    fm.descent = Math.max(fm.descent, sfm.descent + padVPx);
                    fm.top = Math.min(fm.top, fm.ascent - 3);
                    fm.bottom = Math.max(fm.bottom, fm.descent + 3);
                }
            }
            int total = Math.round(textW + padH * 2f + dotSpace);
            paint.setTextSize(origSize);
            paint.setTypeface(origTf);
            return total;
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end,
                         float x, int top, int y, int bottom, Paint paint) {
            if (end - start > 2 && text.charAt(start) == '[' && text.charAt(end - 1) == ']') {
                start++;
                end--;
            }
            float origSize = paint.getTextSize();
            int origColor = paint.getColor();
            Paint.Style origStyle = paint.getStyle();
            float origStroke = paint.getStrokeWidth();
            Typeface origTf = paint.getTypeface();
            Shader origShader = paint.getShader();
            boolean origAa = paint.isAntiAlias();

            int hostR = (origColor >> 16) & 0xFF;
            int hostG = (origColor >> 8) & 0xFF;
            int hostB = origColor & 0xFF;
            int lum = hostR * 299 + hostG * 587 + hostB * 114;
            boolean useLightTextOnDark = (lum >= 225_000) || (isHostDarkTheme() && lum >= 110_000);
            boolean hostIsDarkText = !useLightTextOnDark;

            float sz = scaledTextSize(paint);
            paint.setAntiAlias(true);
            paint.setTextSize(sz);
            paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));

            Paint.FontMetrics pf = paint.getFontMetrics();
            float textH = pf.descent - pf.ascent;
            float padH = sz * 0.68f;
            float padV = sz * 0.28f;
            float dotR = Math.max(2.8f, sz * 0.16f);
            float dotSpace = sz * 0.62f;
            float textW = paint.measureText(text, start, end);
            float pillW = textW + padH * 2f + dotSpace;
            float pillH = textH + padV * 2f;
            float centerY = (top + bottom) * 0.5f;
            float strokeW = Math.max(1.8f, sz * 0.068f);
            float inset = strokeW * 1.1f;
            float rectTop = centerY - pillH * 0.5f + inset;
            float rectBottom = centerY + pillH * 0.5f - inset;
            float radius = Math.max(1f, (rectBottom - rectTop) * 0.5f);

            RectF rect = new RectF(x + inset, rectTop, x + pillW - inset, rectBottom);

            // 1. True translucent tinted glass body
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(bgColor);
            canvas.drawRoundRect(rect, radius, radius, paint);

            // 2. Liquid Glass top-to-bottom crystal specular sheen
            int sheenTop = hostIsDarkText ? 0x52FFFFFF : 0x33FFFFFF;
            int sheenBot = hostIsDarkText ? 0x10FFFFFF : 0x06FFFFFF;
            paint.setShader(new LinearGradient(0f, rectTop, 0f, rectBottom,
                    sheenTop, sheenBot, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, paint);
            paint.setShader(null);

            // 3. Soft outer neon bloom halo
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokeW * 2.2f);
            paint.setColor((strokeColor & 0x00FFFFFF) | 0x34000000);
            canvas.drawRoundRect(rect, radius, radius, paint);

            // 4. Crisp permanent neon rim
            paint.setStrokeWidth(strokeW);
            paint.setColor(strokeColor);
            canvas.drawRoundRect(rect, radius, radius, paint);

            // 5. Inner delicate glass highlight edge
            float innerInset = strokeW * 0.75f;
            RectF innerRect = new RectF(
                    rect.left + innerInset, rect.top + innerInset,
                    rect.right - innerInset, rect.bottom - innerInset);
            float innerRadius = Math.max(1f, (innerRect.bottom - innerRect.top) * 0.5f);
            paint.setStrokeWidth(Math.max(1f, strokeW * 0.45f));
            paint.setColor(hostIsDarkText ? 0x66FFFFFF : 0x3DFFFFFF);
            canvas.drawRoundRect(innerRect, innerRadius, innerRadius, paint);

            // 6. Glowing status dot (soft bloom + solid core + pinpoint glint)
            float dotCx = x + padH + dotR;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor((dotColor & 0x00FFFFFF) | 0x48000000);
            canvas.drawCircle(dotCx, centerY, dotR * 1.8f, paint);
            paint.setColor(dotColor);
            canvas.drawCircle(dotCx, centerY, dotR, paint);
            paint.setColor(0xCCFFFFFF);
            canvas.drawCircle(dotCx - dotR * 0.28f, centerY - dotR * 0.28f, dotR * 0.34f, paint);

            // 7. Adaptive razor-sharp pill label (dark jewel tone on light bubbles, luminous white on dark/blue bubbles)
            paint.setColor(hostIsDarkText ? adaptiveLightSurfaceText(strokeColor) : textColor);
            float textX = x + padH + dotSpace;
            float textBaseline = centerY - (pf.ascent + pf.descent) * 0.5f;
            canvas.drawText(text, start, end, textX, textBaseline, paint);

            paint.setTextSize(origSize);
            paint.setColor(origColor);
            paint.setStyle(origStyle);
            paint.setStrokeWidth(origStroke);
            paint.setTypeface(origTf);
            paint.setShader(origShader);
            paint.setAntiAlias(origAa);
        }
    }

    private static void appendPill(SpannableStringBuilder ssb, String label, int bg, int stroke, int dot, int fg, float ratio) {
        int s = ssb.length();
        ssb.append(label);
        int e = ssb.length();
        ssb.setSpan(new CapsulePillSpan(bg, stroke, dot, fg, ratio), s, e, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    static SpannableStringBuilder buildEditedBadgedText(
            String currentText, MessengerRecalledVaultStore.VaultEntry editedEntry) {
        SpannableStringBuilder ssb = new SpannableStringBuilder();
        String cur = currentText != null ? currentText : "";
        ssb.append(cur);

        String orig = editedEntry != null ? formatOriginalEditChain(editedEntry) : "";
        String editTime = (editedEntry != null && editedEntry.editedTimestampMs > 0L)
                ? MessengerTimestampHelper.formatSingleExactTime(editedEntry.editedTimestampMs, editedEntry.threadId) : "";
        String sentTime = (editedEntry != null && editedEntry.sentTimestampMs > 0L)
                ? MessengerTimestampHelper.formatSingleExactTime(editedEntry.sentTimestampMs, editedEntry.threadId) : "";

        // Below bubble — Layer 1: Original message pill + original content
        if (!orig.isEmpty()) {
            if (ssb.length() > 0) ssb.append('\n');
            String origPill = MessengerI18n.t("GỐC", "ORIG") + (sentTime.isEmpty() ? "" : (" · " + sentTime));
            appendPill(ssb, origPill, PILL_ORIG_BG, PILL_ORIG_STROKE, PILL_ORIG_DOT, PILL_ORIG_TEXT, 0.58f);
            ssb.append("  ");
            int os = ssb.length();
            ssb.append(orig);
            int oe = ssb.length();
            ssb.setSpan(new ForegroundColorSpan(OLD_TEXT_COLOR), os, oe, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ssb.setSpan(new RelativeSizeSpan(0.84f), os, oe, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        // Below bubble — Layer 2: Changed message pill + changed content
        if (ssb.length() > 0) ssb.append('\n');
        String editPill = MessengerI18n.t("ĐÃ SỬA", "EDITED") + (editTime.isEmpty() ? "" : (" · " + editTime));
        appendPill(ssb, editPill, PILL_EDIT_BG, PILL_EDIT_STROKE, PILL_EDIT_DOT, PILL_EDIT_TEXT, 0.58f);
        if (!cur.isEmpty()) {
            ssb.append("  ");
            int cs = ssb.length();
            ssb.append(cur);
            int ce = ssb.length();
            ssb.setSpan(new ForegroundColorSpan(BADGE_AMBER), cs, ce, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ssb.setSpan(new RelativeSizeSpan(0.84f), cs, ce, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return ssb;
    }

    private static Object buildRestoredTextFromEntry(Object tombstoneVsb, MessengerRecalledVaultStore.VaultEntry entry) {
        if (ctorTextBuilderEmpty == null || mT6mBuild == null || fTextBuilderCharSeq == null) return null;
        try {
            Object builder = ctorTextBuilderEmpty.newInstance();
            copyT6nFieldsToBuilder(tombstoneVsb, builder);
            String body = formatRestoredEntryBody(entry);
            CharSequence styled = MessengerSettings.isRecalledBadgeEnabled()
                    ? buildBadgedText(body, entry)
                    : body;
            fTextBuilderCharSeq.set(builder, styled);
            attachSpannableMetadata(builder, styled);
            return mT6mBuild.invoke(builder);
        } catch (Throwable t) {
            MessengerLogger.w("buildRestoredTextFromEntry failed: " + t.getMessage());
            return null;
        }
    }

    private static Object buildArchivedAudioVsb(Object tombstoneVsb, MessengerRecalledVaultStore.VaultEntry entry) {
        if (ctorAudioBuilderEmpty == null || mT6mBuild == null || fAudioBuilderUri == null) return null;
        try {
            File f = new File(entry.archivedPath);
            if (!f.isFile() || f.length() <= 0L) return null;
            Object builder = ctorAudioBuilderEmpty.newInstance();
            copyT6nFieldsToBuilder(tombstoneVsb, builder);
            fAudioBuilderUri.set(builder, Uri.fromFile(f));
            if (fAudioBuilderDur != null && entry.durationMs > 0L) {
                fAudioBuilderDur.setLong(builder, entry.durationMs);
            }
            attachRecalledMustache(builder, entry);
            return mT6mBuild.invoke(builder);
        } catch (Throwable t) {
            MessengerLogger.w("buildArchivedAudioVsb failed: " + t.getMessage());
            return null;
        }
    }

    private static Object buildArchivedPhotoVsb(Object tombstoneVsb, MessengerRecalledVaultStore.VaultEntry entry) {
        return buildArchivedPhotoVsb(tombstoneVsb, entry, null);
    }

    private static Object buildArchivedPhotoVsb(
            Object tombstoneVsb, MessengerRecalledVaultStore.VaultEntry entry, String customMustache) {
        if (ctorPhotoBuilderEmpty == null || ctorPhotoItemBuilderEmpty == null || ctorPhotoFromBuilder == null
                || mImmutableListOfOne == null || fPhotoBuilderList == null || mT6mBuild == null
                || fPhotoItemUri == null) {
            return null;
        }
        try {
            File f = new File(entry.archivedPath);
            if (!f.isFile() || f.length() <= 0L) return null;
            int w = 720;
            int h = 720;
            try {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
                if (opts.outWidth > 0 && opts.outHeight > 0) {
                    w = opts.outWidth;
                    h = opts.outHeight;
                }
            } catch (Throwable ignored) {}

            String fileUri = Uri.fromFile(f).toString();
            String mime = f.getName().endsWith(".png") ? "image/png"
                    : f.getName().endsWith(".webp") ? "image/webp"
                    : f.getName().endsWith(".gif") ? "image/gif"
                    : "image/jpeg";
            String id = !entry.messageId.isEmpty() ? entry.messageId : entry.primaryKey();

            Object pb = ctorPhotoItemBuilderEmpty.newInstance();
            if (fPhotoItemId != null && fPhotoItemId.getType() == String.class) fPhotoItemId.set(pb, id);
            if (fPhotoItemMsgId != null && fPhotoItemMsgId.getType() == String.class) fPhotoItemMsgId.set(pb, id);
            if (fPhotoItemMime != null && fPhotoItemMime.getType() == String.class) fPhotoItemMime.set(pb, mime);
            if (fPhotoItemUri.getType() == String.class) fPhotoItemUri.set(pb, fileUri);
            if (fPhotoItemThumbUri != null && fPhotoItemThumbUri.getType() == String.class) fPhotoItemThumbUri.set(pb, fileUri);
            if (fPhotoItemW != null && fPhotoItemW.getType() == int.class) fPhotoItemW.setInt(pb, w);
            if (fPhotoItemH != null && fPhotoItemH.getType() == int.class) fPhotoItemH.setInt(pb, h);
            if (fPhotoItemThumbW != null && fPhotoItemThumbW.getType() == int.class) fPhotoItemThumbW.setInt(pb, w);
            if (fPhotoItemThumbH != null && fPhotoItemThumbH.getType() == int.class) fPhotoItemThumbH.setInt(pb, h);

            Object photo = ctorPhotoFromBuilder.newInstance(pb);
            Object immList = mImmutableListOfOne.invoke(null, photo);
            Object msgBuilder = ctorPhotoBuilderEmpty.newInstance();
            copyT6nFieldsToBuilder(tombstoneVsb, msgBuilder);
            fPhotoBuilderList.set(msgBuilder, immList);
            if (customMustache != null && !customMustache.isEmpty()) {
                attachCustomMustacheToBuilder(msgBuilder, customMustache);
            } else {
                attachRecalledMustache(msgBuilder, entry);
            }
            return mT6mBuild.invoke(msgBuilder);
        } catch (Throwable t) {
            MessengerLogger.w("buildArchivedPhotoVsb failed: " + t.getMessage());
            return null;
        }
    }

    private static Object buildArchivedVideoVsb(Object tombstoneVsb, MessengerRecalledVaultStore.VaultEntry entry) {
        return buildArchivedVideoVsb(tombstoneVsb, entry, null);
    }

    private static Object buildArchivedVideoVsb(
            Object tombstoneVsb, MessengerRecalledVaultStore.VaultEntry entry, String customMustache) {
        if (ctorVideoBuilderEmpty == null || fVideoBuilderAttachment == null || ctorVideoAttachment == null
                || ctorVdsBuilderEmpty == null || ctorVdsFromBuilder == null || fVdsUri == null
                || mImmutableListOfOne == null || mT6mBuild == null) {
            return null;
        }
        try {
            File videoFile = new File(entry.archivedPath);
            if (!videoFile.isFile() || videoFile.length() <= 0L) return null;

            int width = 720;
            int height = 1280;
            long durMs = entry.durationMs;
            File thumbFile = ensureVideoThumbnailFile(videoFile);

            MediaMetadataRetriever mmr = null;
            try {
                mmr = new MediaMetadataRetriever();
                mmr.setDataSource(videoFile.getAbsolutePath());
                String ws = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
                String hs = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
                String rs = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
                String ds = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                int w = ws != null ? Integer.parseInt(ws.trim()) : 0;
                int h = hs != null ? Integer.parseInt(hs.trim()) : 0;
                int rot = rs != null ? Integer.parseInt(rs.trim()) : 0;
                if (w > 0 && h > 0) {
                    if (rot == 90 || rot == 270) {
                        width = h;
                        height = w;
                    } else {
                        width = w;
                        height = h;
                    }
                }
                if (durMs <= 0L && ds != null) {
                    long parsed = Long.parseLong(ds.trim());
                    if (parsed > 0L) durMs = parsed;
                }
            } catch (Throwable ignored) {
            } finally {
                if (mmr != null) {
                    try { mmr.release(); } catch (Throwable ignored) {}
                }
            }
            if (durMs <= 0L) durMs = 1000L;

            Uri videoUri = Uri.fromFile(videoFile);
            Uri thumbUri = (thumbFile != null && thumbFile.isFile() && thumbFile.length() > 0L)
                    ? Uri.fromFile(thumbFile)
                    : null;

            Object vdsBuilder = ctorVdsBuilderEmpty.newInstance();
            fVdsUri.set(vdsBuilder, videoUri);
            if (fVdsStreamType != null && fVdsStreamType.getType().isEnum()) {
                Object streamEnum = resolveEnumConstant(
                        fVdsStreamType.getType(), "FROM_LOCAL_STORAGE", "FROM_SAVED_OFFLINE_LOCAL_FILE", "FROM_STREAM");
                if (streamEnum != null) {
                    fVdsStreamType.set(vdsBuilder, streamEnum);
                }
            }
            Object vds = ctorVdsFromBuilder.newInstance(vdsBuilder);
            Object sourcesList = mImmutableListOfOne.invoke(null, vds);

            Class<?>[] paramTypes = ctorVideoAttachment.getParameterTypes();
            Object[] args = new Object[paramTypes.length];
            for (int i = 0; i < paramTypes.length; i++) {
                Class<?> pt = paramTypes[i];
                if (pt == int.class) args[i] = 0;
                else if (pt == long.class) args[i] = 0L;
                else if (pt == boolean.class) args[i] = Boolean.FALSE;
                else if (pt.isEnum()) {
                    args[i] = resolveEnumConstant(pt, "VIDEO_ATTACHMENT", "RECORDED_VIDEO");
                } else if (pt == clsImmutableList) {
                    args[i] = sourcesList;
                } else if (java.util.Set.class.isAssignableFrom(pt)) {
                    args[i] = Collections.singleton("videoSources");
                }
            }

            String id = !entry.messageId.isEmpty() ? entry.messageId : entry.primaryKey();
            if (vaIdIdx >= 0 && vaIdIdx < args.length && paramTypes[vaIdIdx] == String.class) {
                args[vaIdIdx] = id;
            } else {
                for (int i = 0; i < paramTypes.length; i++) {
                    if (paramTypes[i] == String.class && args[i] == null) {
                        args[i] = id;
                        break;
                    }
                }
            }
            if (vaThumbIdx >= 0 && vaThumbIdx < args.length && paramTypes[vaThumbIdx] == Uri.class && thumbUri != null) {
                args[vaThumbIdx] = thumbUri;
            }
            if (vaHeightIdx >= 0 && vaHeightIdx < args.length && paramTypes[vaHeightIdx] == int.class) {
                args[vaHeightIdx] = height;
            }
            if (vaWidthIdx >= 0 && vaWidthIdx < args.length && paramTypes[vaWidthIdx] == int.class) {
                args[vaWidthIdx] = width;
            }
            if (vaDurIdx >= 0 && vaDurIdx < args.length && paramTypes[vaDurIdx] == long.class) {
                args[vaDurIdx] = durMs;
            }
            if (vaEndPosIdx >= 0 && vaEndPosIdx < args.length && paramTypes[vaEndPosIdx] == long.class) {
                args[vaEndPosIdx] = -1L;
            }
            if (vaStartPosIdx >= 0 && vaStartPosIdx < args.length && paramTypes[vaStartPosIdx] == long.class) {
                args[vaStartPosIdx] = 0L;
            }
            if (vaFileSizeIdx >= 0 && vaFileSizeIdx < args.length && paramTypes[vaFileSizeIdx] == long.class) {
                args[vaFileSizeIdx] = videoFile.length();
            }

            Object videoAttachment = ctorVideoAttachment.newInstance(args);
            Object msgBuilder = ctorVideoBuilderEmpty.newInstance();
            copyT6nFieldsToBuilder(tombstoneVsb, msgBuilder);
            fVideoBuilderAttachment.set(msgBuilder, videoAttachment);
            if (customMustache != null && !customMustache.isEmpty()) {
                attachCustomMustacheToBuilder(msgBuilder, customMustache);
            } else {
                attachRecalledMustache(msgBuilder, entry);
            }
            return mT6mBuild.invoke(msgBuilder);
        } catch (Throwable t) {
            MessengerLogger.w("buildArchivedVideoVsb failed: " + t.getMessage());
            return null;
        }
    }

    static File ensureVideoThumbnailFile(File videoFile) {
        if (videoFile == null || !videoFile.isFile() || videoFile.length() <= 0L) return null;
        File thumb = new File(videoFile.getParentFile(), videoFile.getName() + ".thumb.jpg");
        if (thumb.isFile() && thumb.length() > 0L) return thumb;
        MediaMetadataRetriever mmr = null;
        Bitmap frame = null;
        try {
            mmr = new MediaMetadataRetriever();
            mmr.setDataSource(videoFile.getAbsolutePath());
            frame = mmr.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            if (frame == null) frame = mmr.getFrameAtTime(-1L);
            if (frame == null) return null;
            File tmp = new File(videoFile.getParentFile(), videoFile.getName() + ".thumb.tmp");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                frame.compress(Bitmap.CompressFormat.JPEG, 82, fos);
                fos.flush();
            }
            if (tmp.isFile() && tmp.length() > 0L && tmp.renameTo(thumb)) {
                return thumb;
            }
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        } catch (Throwable ignored) {
        } finally {
            if (frame != null) {
                try { frame.recycle(); } catch (Throwable ignored) {}
            }
            if (mmr != null) {
                try { mmr.release(); } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    private static int parseIntCfg(String key) {
        String s = cfg(key);
        if (s.isEmpty()) return -1;
        try {
            return Integer.parseInt(s);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static Object resolveEnumConstant(Class<?> enumCls, String... preferredNames) {
        if (enumCls == null || !enumCls.isEnum()) return null;
        Object[] constants = enumCls.getEnumConstants();
        if (constants == null || constants.length == 0) return null;
        for (String name : preferredNames) {
            for (Object c : constants) {
                if (c instanceof Enum && name.equals(((Enum<?>) c).name())) {
                    return c;
                }
            }
        }
        return constants[0];
    }

    private static void copyT6nFieldsToBuilder(Object t6nObj, Object t6mBuilder) {
        for (FieldPair p : t6nToT6mCopyPairs) {
            try {
                Object val = p.src.get(t6nObj);
                if (p.copyList && val instanceof List) {
                    val = new ArrayList<>((List<?>) val);
                }
                p.dst.set(t6mBuilder, val);
            } catch (Throwable ignored) {}
        }
    }

    private static void attachSpannableMetadata(Object builder, CharSequence styled) {
        if (mT6mMetaPut == null || spanKeySingleton == null || ctorSpanVal == null) return;
        if (!(styled instanceof Spannable)) return;
        try {
            Object spanVal = ctorSpanVal.newInstance((Spannable) styled);
            mT6mMetaPut.invoke(builder, spanKeySingleton, spanVal);
        } catch (Throwable ignored) {}
    }

    private static void attachRecalledMustache(Object builder, MessengerRecalledVaultStore.VaultEntry entry) {
        if (builder == null || entry == null || !MessengerSettings.isRecalledBadgeEnabled()) return;
        if (mT6mMetaPut == null || mustacheKeySingleton == null || ctorMustacheVal == null) return;
        try {
            String badge = formatMediaMustacheBadge(entry);
            Object val = ctorMustacheVal.newInstance(badge, null, Boolean.FALSE);
            mT6mMetaPut.invoke(builder, mustacheKeySingleton, val);
        } catch (Throwable t) {
            MessengerLogger.w("attachRecalledMustache skipped: " + t.getMessage());
        }
    }

    private static Object attachMustacheToLiveVsb(Object liveVsb, MessengerRecalledVaultStore.VaultEntry entry) {
        if (liveVsb == null || entry == null || !MessengerSettings.isRecalledBadgeEnabled()) return null;
        return attachCustomMustacheToLiveVsb(liveVsb, formatMediaMustacheBadge(entry));
    }

    private static Object attachCustomMustacheToLiveVsb(Object liveVsb, String badgeText) {
        if (liveVsb == null || badgeText == null || badgeText.isEmpty()) return null;
        if (mT6nWithMeta == null || mustacheKeySingleton == null || ctorMustacheVal == null) return null;
        try {
            Object val = ctorMustacheVal.newInstance(badgeText, null, Boolean.FALSE);
            return mT6nWithMeta.invoke(liveVsb, mustacheKeySingleton, val);
        } catch (Throwable t) {
            MessengerLogger.w("attachCustomMustacheToLiveVsb skipped: " + t.getMessage());
            return null;
        }
    }

    private static void attachCustomMustacheToBuilder(Object builder, String badgeText) {
        if (builder == null || badgeText == null || badgeText.isEmpty()) return;
        if (mT6mMetaPut == null || mustacheKeySingleton == null || ctorMustacheVal == null) return;
        try {
            Object val = ctorMustacheVal.newInstance(badgeText, null, Boolean.FALSE);
            mT6mMetaPut.invoke(builder, mustacheKeySingleton, val);
        } catch (Throwable t) {
            MessengerLogger.w("attachCustomMustacheToBuilder skipped: " + t.getMessage());
        }
    }

    private static String formatViewOnceReplayBadge(MessengerRecalledVaultStore.VaultEntry entry) {
        boolean isVid = entry != null && MessengerRecalledVaultStore.TYPE_VIDEO.equals(entry.contentType);
        String base = isVid
                ? MessengerI18n.t("Video xem 1 lần · Đã mở khóa xem lại", "View-Once Video · Unlimited Replay")
                : MessengerI18n.t("Ảnh xem 1 lần · Đã mở khóa xem lại", "View-Once · Unlimited Replay");
        if (entry != null && entry.sentTimestampMs > 0L
                && MessengerSettings.isActive(MessengerPatchFeature.EXACT_MESSAGE_TIMESTAMPS)) {
            String ts = MessengerTimestampHelper.formatSingleExactTime(entry.sentTimestampMs, entry.threadId);
            if (!ts.isEmpty()) {
                return "[" + base + " · " + ts + "]";
            }
        }
        return "[" + base + "]";
    }

    static boolean containsViewOnceReplayBadge(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.contains("Ảnh xem 1 lần · Đã mở khóa")
                || s.contains("Video xem 1 lần · Đã mở khóa")
                || s.contains("View-Once · Unlimited Replay")
                || s.contains("View-Once Video · Unlimited Replay");
    }

    /**
     * Hooked into Messenger's MustacheMetadata renderer ({@code A2m.CZy}): prevents Meta's
     * killswitch from suppressing X0R's recalled/edited/translated badges while preserving stock behavior.
     */
    public static boolean shouldSuppressMustache(String text, boolean stockSuppressed) {
        if (text != null && (containsRecalledBadge(text)
                || containsEditedBadge(text)
                || containsTranslatedBadge(text)
                || containsViewOnceReplayBadge(text)
                || MessengerTimestampHelper.containsTimestampBadge(text))) {
            return false;
        }
        return stockSuppressed;
    }

    /**
     * Hooked into Messenger's MustacheMetadata renderer ({@code A2m.CZy}): styles X0R's
     * recalled (crimson), edited (amber), translated/view-once (cyan), and exact timestamp (slate) badges
     * while leaving stock labels untouched.
     */
    public static CharSequence styleMustacheText(CharSequence raw) {
        if (raw == null || raw.length() == 0) return raw;
        String s = raw.toString();
        SpannableStringBuilder ssb = new SpannableStringBuilder(raw);
        if (containsRecalledBadge(s)) {
            ssb.setSpan(new CapsulePillSpan(PILL_RECALL_BG, PILL_RECALL_STROKE, PILL_RECALL_DOT, PILL_RECALL_TEXT, 0.80f),
                    0, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return ssb;
        } else if (containsEditedBadge(s)) {
            ssb.setSpan(new CapsulePillSpan(PILL_EDIT_BG, PILL_EDIT_STROKE, PILL_EDIT_DOT, PILL_EDIT_TEXT, 0.80f),
                    0, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return ssb;
        } else if (containsViewOnceReplayBadge(s) || containsTranslatedBadge(s)) {
            ssb.setSpan(new CapsulePillSpan(PILL_ORIG_BG, PILL_ORIG_STROKE, PILL_ORIG_DOT, PILL_ORIG_TEXT, 0.80f),
                    0, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return ssb;
        } else if (MessengerTimestampHelper.containsTimestampBadge(s)) {
            ssb.setSpan(new CapsulePillSpan(PILL_TIME_BG, PILL_TIME_STROKE, PILL_TIME_DOT, PILL_TIME_TEXT, 0.78f),
                    0, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return ssb;
        } else {
            return raw;
        }
    }

    static String formatEditedMustacheBadge(MessengerRecalledVaultStore.VaultEntry entry) {
        String orig = entry != null ? formatOriginalEditChain(entry) : "";
        String editTime = (entry != null && entry.editedTimestampMs > 0L)
                ? MessengerTimestampHelper.formatSingleExactTime(entry.editedTimestampMs, entry.threadId)
                : "";
        String sentTime = (entry != null && entry.sentTimestampMs > 0L)
                ? MessengerTimestampHelper.formatSingleExactTime(entry.sentTimestampMs, entry.threadId)
                : "";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        sb.append(MessengerI18n.t("Đã sửa", "Edited"));
        if (!editTime.isEmpty()) sb.append(' ').append(editTime);
        if (!sentTime.isEmpty()) {
            sb.append(" · ").append(MessengerI18n.t("Gửi ", "Sent ")).append(sentTime);
        }
        if (!orig.isEmpty()) {
            sb.append(" · ").append(MessengerI18n.t("Tin cũ: \"", "Old: \"")).append(orig).append('"');
        }
        sb.append(']');
        return sb.toString();
    }

    private static String formatOriginalEditChain(MessengerRecalledVaultStore.VaultEntry entry) {
        if (entry == null) return "";
        if (entry.editHistory.size() >= 2) {
            StringBuilder chain = new StringBuilder();
            // Include all prior versions before the final current text
            int priorCount = entry.editHistory.size() - 1;
            for (int i = 0; i < priorCount; i++) {
                String v = entry.editHistory.get(i).replace('\n', ' ').trim();
                if (v.isEmpty()) continue;
                if (chain.length() > 0) chain.append(" → ");
                chain.append(v);
            }
            String res = chain.toString();
            if (res.length() > 140) res = res.substring(0, 139) + "…";
            return res;
        }
        String orig = entry.originalTextBeforeEdit().replace('\n', ' ').trim();
        if (orig.length() > 140) orig = orig.substring(0, 139) + "…";
        return orig;
    }

    static String formatTranslatedMustacheBadge(String translated) {
        String clean = translated != null ? translated.trim().replace('\n', ' ') : "";
        if (clean.length() > 140) clean = clean.substring(0, 139) + "…";
        return MessengerI18n.t("[Dịch: " + clean + "]", "[Translated: " + clean + "]");
    }

    static boolean containsEditedBadge(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.contains("ĐÃ SỬA") || s.contains("EDITED")
                || s.contains("✎ Đã sửa") || s.contains("✎ Edited")
                || s.contains("[Đã sửa") || s.contains("[Edited");
    }

    static boolean containsTranslatedBadge(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.contains("[Dịch:") || s.contains("[Translated:");
    }

    /**
     * Fires a local non-root Android notification when another user recalls a message,
     * deep-linking directly to {@code zaxor-messenger://recalled-vault?thread=...}.
     */
    static void fireInstantRecallNotification(MessengerRecalledVaultStore.VaultEntry entry) {
        if (entry == null || entry.isSelf) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.RECALLED_MESSAGE_VAULT)
                || !MessengerSettings.isRecalledInstantAlertEnabled()) {
            return;
        }
        String key = entry.primaryKey();
        if (key.isEmpty() || !NOTIFIED_RECALL_KEYS.add(key)) return;
        if (NOTIFIED_RECALL_KEYS.size() > 500) {
            NOTIFIED_RECALL_KEYS.clear();
            NOTIFIED_RECALL_KEYS.add(key);
        }
        try {
            Context ctx = MessengerSettings.getAppContext();
            if (ctx == null) return;
            if (Build.VERSION.SDK_INT >= 33
                    && ctx.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                return;
            }
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(
                        RECALL_ALERT_CHANNEL_ID,
                        MessengerI18n.t("Cảnh báo thu hồi tin nhắn (X0R)", "Recalled Message Alerts (X0R)"),
                        NotificationManager.IMPORTANCE_HIGH);
                ch.setDescription(MessengerI18n.t(
                        "Thông báo ngay khi ai đó thu hồi tin nhắn trong Messenger",
                        "Notifies immediately when someone unsends a message in Messenger"));
                nm.createNotificationChannel(ch);
            }
            String sender = !entry.senderName.isEmpty()
                    ? entry.senderName
                    : MessengerI18n.t("Ai đó", "Someone");
            String title = MessengerI18n.t(
                    sender + " vừa thu hồi tin nhắn",
                    sender + " just unsent a message");
            String body = entry.displayPreview();
            if (body.length() > 140) body = body.substring(0, 139) + "…";

            Intent openVault = new Intent(ctx, MessengerSettingsActivity.class);
            openVault.setAction(Intent.ACTION_VIEW);
            openVault.setData(Uri.parse("zaxor-messenger://recalled-vault?thread="
                    + Uri.encode(entry.threadFilterKey())));
            openVault.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) {
                piFlags |= PendingIntent.FLAG_IMMUTABLE;
            }
            PendingIntent pi = PendingIntent.getActivity(ctx, Math.abs(key.hashCode()) & 0x7FFF, openVault, piFlags);

            Notification.Builder nb = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(ctx, RECALL_ALERT_CHANNEL_ID)
                    : new Notification.Builder(ctx);
            int smallIcon = ctx.getApplicationInfo().icon != 0
                    ? ctx.getApplicationInfo().icon
                    : android.R.drawable.ic_dialog_info;
            nb.setSmallIcon(smallIcon)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(new Notification.BigTextStyle().bigText(body))
                    .setAutoCancel(true)
                    .setContentIntent(pi);
            nm.notify(0x5A090000 | (Math.abs(key.hashCode()) & 0xFFFF), nb.build());
        } catch (Throwable t) {
            MessengerLogger.w("fireInstantRecallNotification skipped: " + t.getMessage());
        }
    }

    static boolean isViewOnceEntry(MessengerRecalledVaultStore.VaultEntry entry) {
        if (entry == null || entry.text.isEmpty()) return false;
        String f = MessengerI18n.fold(entry.text);
        return f.contains("tam thoi")
                || f.contains("xem mot lan")
                || f.contains("xem 1 lan")
                || f.contains("view once")
                || f.contains("ephemeral")
                || f.contains("disappearing");
    }

    static String formatMediaMustacheBadge(MessengerRecalledVaultStore.VaultEntry entry) {
        if (entry == null) return MessengerI18n.t("[Đã thu hồi]", "[Recalled]");
        String base;
        if (MessengerRecalledVaultStore.TYPE_PHOTO.equals(entry.contentType)) {
            base = isViewOnceEntry(entry)
                    ? MessengerI18n.t("Đã thu hồi · Ảnh xem 1 lần", "Recalled · View-once photo")
                    : MessengerI18n.t("Đã thu hồi · Hình ảnh", "Recalled · Photo");
        } else if (MessengerRecalledVaultStore.TYPE_VIDEO.equals(entry.contentType)) {
            base = isViewOnceEntry(entry)
                    ? MessengerI18n.t("Đã thu hồi · Video xem 1 lần", "Recalled · View-once video")
                    : MessengerI18n.t("Đã thu hồi · Video", "Recalled · Video");
        } else if (MessengerRecalledVaultStore.TYPE_AUDIO.equals(entry.contentType)) {
            base = MessengerI18n.t("Đã thu hồi · Tin nhắn thoại", "Recalled · Voice");
        } else if (MessengerRecalledVaultStore.TYPE_STICKER.equals(entry.contentType)) {
            base = MessengerI18n.t("Đã thu hồi · Nhãn dán", "Recalled · Sticker");
        } else if (MessengerRecalledVaultStore.TYPE_FILE.equals(entry.contentType)) {
            base = MessengerI18n.t("Đã thu hồi · Tệp", "Recalled · File");
        } else if (MessengerRecalledVaultStore.TYPE_LINK.equals(entry.contentType)) {
            base = MessengerI18n.t("Đã thu hồi · Liên kết", "Recalled · Link");
        } else {
            base = MessengerI18n.t("Đã thu hồi", "Recalled");
        }
        if (MessengerSettings.isActive(MessengerPatchFeature.EXACT_MESSAGE_TIMESTAMPS)) {
            String tsInfo = MessengerTimestampHelper.formatRecalledInlineTime(
                    entry.recalledTimestampMs, entry.sentTimestampMs, entry.threadId);
            if (!tsInfo.isEmpty()) {
                return "[" + base + " · " + tsInfo + "]";
            }
        }
        return "[" + base + "]";
    }

    // ── Layer 2: ModularSync Delete Delta Applicator ────────────────────────

    /**
     * Intercepts {@code FbnDeleteMessageDeltaApplicator.CcT(syncState, currentUserId)}.
     * Captures the original message before deletion and returns {@code true} to keep it in-chat.
     */
    public static boolean shouldBlockModularUnsend(Object applicator, Object syncState, String currentUserId) {
        if (applicator == null || syncState == null) return false;
        try {
            ensureReflection(applicator.getClass().getClassLoader());
            Object dli = readFieldByName(applicator, cfg("deltaPayloadField"));
            if (dli == null) return false;
            // Only intercept unsend-for-everyone (replacement tombstone != null), NEVER local Delete-for-Me!
            Object replacement = readFieldByName(dli, cfg("deltaReplacementField"));
            if (replacement == null) return false;

            String threadId = readStringByName(dli, cfg("deltaThreadField"));
            String msgId = readStringByName(dli, cfg("deltaMsgIdField"));
            String senderId = readStringByName(dli, cfg("deltaSenderField"));
            boolean isSelf = currentUserId != null && !currentUserId.isEmpty() && currentUserId.equals(senderId);

            if (!MessengerSettings.isActive(MessengerPatchFeature.RECALLED_MESSAGE_VAULT)) {
                return false;
            }
            if (isSelf && !MessengerSettings.isRecalledKeepOwnEnabled()) {
                return false;
            }

            // Capture original message snapshot from ModularSync state map
            String origText = extractModularMessageText(syncState, threadId, msgId);
            MessengerRecalledVaultStore.VaultEntry snap =
                    MessengerRecalledVaultStore.findRecalledOrSnapshot(msgId, "");
            if ((origText != null && !origText.isEmpty()) || snap != null) {
                MessengerRecalledVaultStore.VaultEntry entry = new MessengerRecalledVaultStore.VaultEntry(
                        msgId,
                        snap != null ? snap.offlineId : "",
                        !threadId.isEmpty() ? threadId : (snap != null ? snap.threadId : ""),
                        senderId,
                        snap != null ? snap.senderName : "",
                        isSelf,
                        snap != null ? snap.contentType : MessengerRecalledVaultStore.TYPE_TEXT,
                        (origText != null && !origText.isEmpty()) ? origText : (snap != null ? snap.text : ""),
                        snap != null ? snap.mediaUrl : "",
                        snap != null ? snap.thumbUrl : "",
                        snap != null ? snap.archivedPath : "",
                        snap != null ? snap.durationMs : 0L,
                        snap != null ? snap.sentTimestampMs : System.currentTimeMillis(),
                        System.currentTimeMillis(),
                        "modular_delta");
                boolean alreadyInVault = MessengerRecalledVaultStore.findRecalled(msgId, "") != null;
                if (MessengerSettings.isRecalledVaultLogEnabled()) {
                    MessengerRecalledVaultStore.recordRecalled(entry);
                }
                if (!alreadyInVault && !isSelf) {
                    fireInstantRecallNotification(entry);
                }
            }
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("shouldBlockModularUnsend skipped: " + t.getMessage());
            return false;
        }
    }

    private static String extractModularMessageText(Object syncState, String threadId, String msgId) {
        if (threadId.isEmpty() || msgId.isEmpty()) return "";
        try {
            Object threadMapObj = readFieldByName(syncState, cfg("deltaThreadMapField"));
            if (!(threadMapObj instanceof Map)) return "";
            Object threadRec = ((Map<?, ?>) threadMapObj).get(threadId);
            if (threadRec == null) return "";
            Object msgMapObj = readFieldByName(threadRec, cfg("deltaMsgMapField"));
            if (!(msgMapObj instanceof Map)) return "";
            Object msgObj = ((Map<?, ?>) msgMapObj).get(msgId);
            if (msgObj == null) return "";
            // Scan safe non-ID String fields / toString() fallback
            String best = "";
            for (Field f : msgObj.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (f.getType() == String.class) {
                    f.setAccessible(true);
                    String val = (String) f.get(msgObj);
                    if (val != null && !val.isEmpty() && !val.equals(msgId) && !val.equals(threadId)
                            && !isUnsentSnippetText(val) && val.length() > best.length()) {
                        best = val;
                    }
                }
            }
            return best;
        } catch (Throwable ignored) {
            return "";
        }
    }

    // ── Layer 3: Inbox Last-Message Snippet Restoration ─────────────────────

    /**
     * Hooked at return of {@code LastMessageSnippetImpl.A01(ThreadSummary)}.
     * Passively caches live snippets and rewrites unsent tombstones into crimson-badged previews.
     */
    public static Object onInboxSnippetBuilt(Object threadSummary, Object snippetBox) {
        if (threadSummary == null || snippetBox == null) return snippetBox;
        try {
            if (!MessengerSettings.isActive(MessengerPatchFeature.RECALLED_MESSAGE_VAULT)
                    || !MessengerSettings.isRecalledInboxSnippetEnabled()) return snippetBox;
            ensureReflection(snippetBox.getClass().getClassLoader());
            String threadKey = MessengerRecalledVaultStore.checkedThreadKey(extractThreadKeyFromSummary(threadSummary));
            if (threadKey.isEmpty()) return snippetBox;

            CharSequence rawCs = readSnippetCharSeq(snippetBox);
            if (rawCs == null || rawCs.length() == 0) return snippetBox;
            String rawStr = rawCs.toString().trim();
            if (rawStr.isEmpty() || containsRecalledBadge(rawStr)) return snippetBox;

            if (!isUnsentSnippetText(rawStr)) {
                MessengerRecalledVaultStore.recordLiveThreadSnippet(threadKey, rawStr);
                return snippetBox;
            }

            String restoredPreview = "";
            MessengerRecalledVaultStore.VaultEntry latest =
                    MessengerRecalledVaultStore.findLatestRecalledForThread(threadKey);
            if (latest != null) {
                restoredPreview = latest.displayPreview();
            }
            if (restoredPreview.isEmpty()) {
                restoredPreview = MessengerRecalledVaultStore.getLastLiveThreadSnippet(threadKey);
                // If recalled while chat was closed (no ThreadView marshaller hit yet), persist into Vault (#245)
                if (!restoredPreview.isEmpty() && MessengerSettings.isRecalledVaultLogEnabled()) {
                    long nowMs = System.currentTimeMillis();
                    String syntheticId = "inbox:" + threadKey + ":" + restoredPreview.hashCode();
                    if (MessengerRecalledVaultStore.findRecalled(syntheticId, "") == null) {
                        String sender = parseSenderFromTombstoneText(rawStr);
                        MessengerRecalledVaultStore.VaultEntry inboxEntry = new MessengerRecalledVaultStore.VaultEntry(
                                syntheticId,
                                "",
                                threadKey,
                                "",
                                sender,
                                false,
                                MessengerRecalledVaultStore.TYPE_TEXT,
                                restoredPreview,
                                "",
                                "",
                                "",
                                0L,
                                nowMs,
                                nowMs,
                                "inbox_snippet");
                        MessengerRecalledVaultStore.recordRecalled(inboxEntry);
                    }
                }
            }
            if (restoredPreview.isEmpty()) return snippetBox;
            if (restoredPreview.length() > 96) {
                restoredPreview = restoredPreview.substring(0, 95) + "…";
            }

            CharSequence styled = buildInboxRecalledSnippet(restoredPreview);
            if (ctorSnippetBox != null) {
                return ctorSnippetBox.newInstance(styled);
            }
            if (fSnippetCharSeq != null) {
                fSnippetCharSeq.set(snippetBox, styled);
            }
            return snippetBox;
        } catch (Throwable t) {
            MessengerLogger.w("onInboxSnippetBuilt skipped: " + t.getClass().getSimpleName());
            return snippetBox;
        }
    }

    // ── Layer 4: Background Notification Capture & Guard ────────────────────

    /**
     * Hooked at exit of {@code NewMessageNotification.<init>}. Captures incoming messages even
     * when Messenger is closed/backgrounded so fast recalls before opening chat are still saved.
     */
    public static void onNewMessageNotification(Object notif) {
        if (notif == null) return;
        try {
            Object msgObj = findFieldObjectByTypeSuffix(notif, ".Message");
            Object summaryObj = findFieldObjectByTypeSuffix(notif, ".ThreadSummary");
            String threadKey = summaryObj != null ? extractThreadKeyFromSummary(summaryObj) : "";
            String msgId = "";
            String offlineId = "";
            String senderName = "";
            String text = "";
            long ts = System.currentTimeMillis();

            if (msgObj != null) {
                if (threadKey.isEmpty()) {
                    Object tk = findFieldObjectByTypeSuffix(msgObj, ".ThreadKey");
                    if (tk != null) threadKey = tk.toString();
                }
                for (Field f : msgObj.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    String tn = f.getType().getName();
                    f.setAccessible(true);
                    Object v = f.get(msgObj);
                    if (v == null) continue;
                    if (tn.endsWith(".SecretString")) {
                        String s = extractSecretString(v);
                        if (!s.isEmpty() && s.length() > text.length()) {
                            text = s;
                        }
                    } else if (tn.endsWith(".ParticipantInfo")) {
                        String sn = extractParticipantDisplayName(v);
                        if (!sn.isEmpty()) senderName = sn;
                    } else if (f.getType() == String.class) {
                        String s = (String) v;
                        if (s.startsWith("m_") || s.startsWith("mid.")) {
                            if (msgId.isEmpty()) msgId = s;
                        } else if (s.length() >= 14 && s.length() <= 24 && isAllDigits(s)) {
                            if (offlineId.isEmpty()) offlineId = s;
                        }
                    } else if (f.getType() == long.class) {
                        long lv = (Long) v;
                        if (lv > 1_600_000_000_000L && lv < 4_000_000_000_000L) {
                            ts = lv;
                        }
                    }
                }
            }
            if (text.isEmpty()) {
                // Fallback to notification preview string fields (skipping generic E2EE placeholders like "sent a message" / "đã gửi 1 tin nhắn")
                for (Field f : notif.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) || f.getType() != String.class) continue;
                    f.setAccessible(true);
                    String s = (String) f.get(notif);
                    if (s != null && s.length() > text.length() && !s.startsWith("http")
                            && !s.contains("com.facebook.") && !isUnsentSnippetText(s)
                            && !isGenericNotificationPlaceholder(s)) {
                        text = s;
                    }
                }
            }
            if (msgId.isEmpty() && offlineId.isEmpty()) return;
            if (text.isEmpty() || isUnsentSnippetText(text) || isGenericNotificationPlaceholder(text)) return;

            MessengerRecalledVaultStore.VaultEntry snap = new MessengerRecalledVaultStore.VaultEntry(
                    msgId, offlineId, threadKey, "", senderName, false,
                    MessengerRecalledVaultStore.TYPE_TEXT, text, "", "", "",
                    0L, ts, 0L, "notification");
            MessengerRecalledVaultStore.recordSnapshot(snap);
            if (!threadKey.isEmpty()) {
                MessengerRecalledVaultStore.recordLiveThreadSnippet(threadKey, text);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean shouldKeepRecalledNotification() {
        return MessengerSettings.isActive(MessengerPatchFeature.RECALLED_MESSAGE_VAULT);
    }

    // ── Content Extraction Helpers ──────────────────────────────────────────

    private static MessengerRecalledVaultStore.VaultEntry extractEntryFromVsb(
            Object vsb, String msgId, String offlineId, boolean isRecall) {
        String threadId = safeCurrentThreadKey();
        Object sender = invokeObject(mT6nSender, vsb);
        String senderName = sender != null ? readStringField(fSenderName, sender) : "";
        String senderId = sender != null ? readStringField(fSenderId, sender) : "";
        boolean isSelf = invokeBoolean(mT6nIsSelf, vsb);
        long sentTs = invokeLong(mT6nTimestamp, vsb);
        long recalledTs = isRecall ? System.currentTimeMillis() : 0L;

        String type = MessengerRecalledVaultStore.TYPE_OTHER;
        String text = "";
        String mediaUrl = "";
        String thumbUrl = "";
        long durationMs = 0L;

        if (isInstance(clsTextMsg, vsb)) {
            type = MessengerRecalledVaultStore.TYPE_TEXT;
            text = readStringField(fTextMsgString, vsb);
            if (text.isEmpty() && fTextMsgCharSeq != null) {
                try {
                    Object cs = fTextMsgCharSeq.get(vsb);
                    if (cs != null) text = cs.toString();
                } catch (Throwable ignored) {}
            }
        } else if (isInstance(clsPhotoMsg, vsb)) {
            type = MessengerRecalledVaultStore.TYPE_PHOTO;
            String[] urls = extractPhotoUrls(vsb);
            mediaUrl = urls[0];
            thumbUrl = urls[1];
            text = urls[2];
        } else if (isInstance(clsVideoMsg, vsb)) {
            type = MessengerRecalledVaultStore.TYPE_VIDEO;
            String[] urls = extractVideoInfo(vsb);
            mediaUrl = urls[0];
            thumbUrl = urls[1];
            text = urls[2];
            if (fVideoAttachmentDuration != null) {
                try {
                    Object va = findFieldObjectByTypeSuffix(vsb, ".VideoAttachment");
                    if (va != null && fVideoAttachmentDuration.getType() == long.class) {
                        long dv = fVideoAttachmentDuration.getLong(va);
                        if (dv > 0L) durationMs = dv;
                    }
                } catch (Throwable ignored) {}
            }
        } else if (isInstance(clsAudioMsg, vsb)) {
            type = MessengerRecalledVaultStore.TYPE_AUDIO;
            if (fAudioMsgDur != null) {
                try { durationMs = fAudioMsgDur.getLong(vsb); } catch (Throwable ignored) {}
            }
            if (fAudioMsgUri != null) {
                try {
                    Object u = fAudioMsgUri.get(vsb);
                    if (u != null) mediaUrl = u.toString();
                } catch (Throwable ignored) {}
            }
        } else if (isInstance(clsStickerMsg, vsb) || isInstance(clsStickerAssetMsg, vsb)) {
            type = MessengerRecalledVaultStore.TYPE_STICKER;
            String[] info = extractStickerInfo(vsb);
            mediaUrl = info[0];
            thumbUrl = info[1];
            text = info[2];
        } else if (isInstance(clsAttachmentMsg, vsb)) {
            type = MessengerRecalledVaultStore.TYPE_FILE;
            String[] info = extractGenericObjectUrlsAndText(vsb, 2);
            mediaUrl = info[0];
            text = info[1];
        } else if (isInstance(clsXmaMsg, vsb)) {
            type = MessengerRecalledVaultStore.TYPE_LINK;
            String[] info = extractGenericObjectUrlsAndText(vsb, 1);
            mediaUrl = info[0];
            text = info[1];
        } else {
            return null; // Skip AdminMessage / ThreadHeader / Presence / unknown system rows
        }

        if (text.isEmpty() && mediaUrl.isEmpty() && thumbUrl.isEmpty()
                && MessengerRecalledVaultStore.TYPE_TEXT.equals(type)) {
            return null;
        }
        return new MessengerRecalledVaultStore.VaultEntry(
                msgId, offlineId, threadId, senderId, senderName, isSelf,
                type, text, mediaUrl, thumbUrl, "", durationMs, sentTs, recalledTs, "threadview");
    }

    private static String[] extractPhotoUrls(Object photoMsg) {
        String bestUrl = "";
        String thumb = "";
        String caption = "";
        try {
            for (Field f : photoMsg.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object v = f.get(photoMsg);
                if (v instanceof List && !((List<?>) v).isEmpty()) {
                    Object firstPhoto = ((List<?>) v).get(0);
                    if (firstPhoto != null) {
                        List<String> uris = new ArrayList<>();
                        collectUrisAndStrings(firstPhoto, 2, uris, null);
                        for (String u : uris) {
                            if (isLocalMediaUri(u)) {
                                if (!isLocalMediaUri(bestUrl)) {
                                    if (thumb.isEmpty() && !bestUrl.isEmpty() && !bestUrl.equals(u)) {
                                        thumb = bestUrl;
                                    }
                                    bestUrl = u;
                                } else if (thumb.isEmpty() && !u.equals(bestUrl)) {
                                    thumb = u;
                                }
                            } else if (bestUrl.isEmpty()) {
                                bestUrl = u;
                            } else if (thumb.isEmpty() && !u.equals(bestUrl)) {
                                thumb = u;
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return new String[]{bestUrl, thumb, caption};
    }

    private static String[] extractVideoInfo(Object videoMsg) {
        String bestUrl = "";
        String thumb = "";
        String caption = "";
        try {
            Object va = findFieldObjectByTypeSuffix(videoMsg, ".VideoAttachment");
            if (va != null) {
                List<String> uris = new ArrayList<>();
                collectUrisAndStrings(va, 2, uris, null);
                for (String u : uris) {
                    if (u.contains(".mp4") || u.startsWith("file://") || u.startsWith("/")) {
                        if (bestUrl.isEmpty()) bestUrl = u;
                    } else if (thumb.isEmpty()) {
                        thumb = u;
                    }
                }
                if (bestUrl.isEmpty() && !uris.isEmpty()) bestUrl = uris.get(0);
            }
        } catch (Throwable ignored) {}
        return new String[]{bestUrl, thumb, caption};
    }

    private static String[] extractStickerInfo(Object stickerMsg) {
        String bestUrl = "";
        String thumb = "";
        String label = "";
        try {
            List<String> uris = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            // Support BOTH MSYS 590 StickerAssetMessage (holds Photo field!) and legacy StickerMessage (holds Sticker field!)
            Object photoObj = findFieldObjectByTypeSuffix(stickerMsg, ".Photo");
            if (photoObj != null) {
                collectUrisAndStrings(photoObj, 1, uris, labels);
            }
            Object st = findFieldObjectByTypeSuffix(stickerMsg, ".Sticker");
            if (st != null) {
                collectUrisAndStrings(st, 1, uris, labels);
            }
            if (uris.isEmpty()) {
                collectUrisAndStrings(stickerMsg, 1, uris, labels);
            }
            for (String u : uris) {
                if (u.startsWith("file://") || u.startsWith("/") || u.startsWith("content://")) {
                    bestUrl = u;
                    break;
                }
                if (bestUrl.isEmpty()) bestUrl = u;
                else if (thumb.isEmpty() && !u.equals(bestUrl)) thumb = u;
            }
            for (String l : labels) {
                if (l.length() >= 2 && l.length() <= 80 && !isAllDigits(l)
                        && !l.startsWith("m_") && !l.startsWith("mid.$")) {
                    label = l;
                    break;
                }
            }
        } catch (Throwable ignored) {}
        return new String[]{bestUrl, thumb, label};
    }

    private static String[] extractGenericObjectUrlsAndText(Object obj, int depth) {
        List<String> uris = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        collectUrisAndStrings(obj, depth, uris, texts);
        String url = uris.isEmpty() ? "" : uris.get(0);
        StringBuilder sb = new StringBuilder();
        for (String t : texts) {
            if (t.length() < 2 || t.length() > 240 || isAllDigits(t) || t.startsWith("m_") || t.startsWith("mid.$")) {
                continue;
            }
            if (sb.length() > 0) sb.append(" · ");
            sb.append(t);
            if (sb.length() > 200) break;
        }
        return new String[]{url, sb.toString()};
    }

    private static void collectUrisAndStrings(Object obj, int depth, List<String> uris, List<String> texts) {
        if (obj == null || depth < 0) return;
        for (Field f : obj.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object v = f.get(obj);
                if (v == null) continue;
                if (v instanceof Uri) {
                    String s = v.toString().trim();
                    if (isPlausibleMediaUri(s) && !uris.contains(s)) uris.add(s);
                } else if (v instanceof String) {
                    String s = ((String) v).trim();
                    if (isPlausibleMediaUri(s)) {
                        if (!uris.contains(s)) uris.add(s);
                    } else if (texts != null && !s.isEmpty() && !texts.contains(s)) {
                        texts.add(s);
                    }
                } else if (depth > 0 && v instanceof List) {
                    List<?> list = (List<?>) v;
                    for (int i = 0; i < Math.min(3, list.size()); i++) {
                        collectUrisAndStrings(list.get(i), depth - 1, uris, texts);
                    }
                } else if (depth > 0 && !v.getClass().isPrimitive()
                        && !v.getClass().getName().startsWith("java.")
                        && !v.getClass().getName().startsWith("android.")) {
                    collectUrisAndStrings(v, depth - 1, uris, texts);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static boolean isPlausibleMediaUri(String s) {
        if (s == null || s.length() < 6) return false;
        return s.startsWith("https://") || s.startsWith("http://")
                || s.startsWith("file://") || s.startsWith("content://")
                || (s.startsWith("/") && (s.contains("/cache/") || s.contains("/files/")
                || s.contains("/storage/") || s.contains("/data/")));
    }

    // ── Styling & Detection Utilities (Package-Visible for Unit Tests) ──────

    static SpannableStringBuilder buildBadgedText(String originalText) {
        return buildBadgedText(originalText, null);
    }

    static SpannableStringBuilder buildBadgedText(String originalText, MessengerRecalledVaultStore.VaultEntry entry) {
        String custom = MessengerSettings.getRecalledCustomLabel();
        String base = (custom != null && !custom.isEmpty()) ? custom.toUpperCase(java.util.Locale.ROOT)
                : MessengerI18n.t("ĐÃ THU HỒI", "RECALLED");
        boolean showExact = entry != null && MessengerSettings.isActive(MessengerPatchFeature.EXACT_MESSAGE_TIMESTAMPS);
        String sentStr = showExact && entry.sentTimestampMs > 0L
                ? MessengerTimestampHelper.formatSingleExactTime(entry.sentTimestampMs, entry.threadId) : "";
        String editStr = showExact && entry.editedTimestampMs > 0L
                ? MessengerTimestampHelper.formatSingleExactTime(entry.editedTimestampMs, entry.threadId) : "";
        String recallStr = showExact && entry.recalledTimestampMs > 0L
                ? MessengerTimestampHelper.formatSingleExactTime(entry.recalledTimestampMs, entry.threadId) : "";

        SpannableStringBuilder ssb = new SpannableStringBuilder();
        String cur = originalText != null ? originalText : "";
        ssb.append(cur);
        int bodyEnd = ssb.length();
        int bodyColor = getRecalledBodyColorInt();
        String effect = MessengerSettings.getRecalledTextEffect();
        if (bodyEnd > 0) {
            if (bodyColor != 0) {
                applyRecalledStyleSpans(ssb, 0, bodyEnd, bodyColor, effect, false);
            }
            if (MessengerSettings.isRecalledStrikeBodyEnabled()) {
                ssb.setSpan(new StrikethroughSpan(), 0, bodyEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }

        float pillScale = Math.max(0.54f, Math.min(0.64f, (MessengerSettings.getRecalledBadgeScalePercent() / 100f) * 0.64f));

        if (entry != null && entry.isEdited()) {
            // Futuristic 3-row breakdown below bubble:
            // Row 1: [● GỐC · HH:mm:ss]  <original text>
            String priorChain = formatOriginalEditChain(entry);
            if (!priorChain.isEmpty()) {
                if (ssb.length() > 0) ssb.append('\n');
                String origPill = MessengerI18n.t("GỐC", "ORIG") + (sentStr.isEmpty() ? "" : (" · " + sentStr));
                appendPill(ssb, origPill, PILL_ORIG_BG, PILL_ORIG_STROKE, PILL_ORIG_DOT, PILL_ORIG_TEXT, pillScale);
                ssb.append("  ");
                int os = ssb.length();
                ssb.append(priorChain);
                int oe = ssb.length();
                ssb.setSpan(new ForegroundColorSpan(OLD_TEXT_COLOR), os, oe, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ssb.setSpan(new RelativeSizeSpan(0.84f), os, oe, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            // Row 2: [● ĐÃ SỬA · HH:mm:ss]  <edited text>
            if (ssb.length() > 0) ssb.append('\n');
            String editPill = MessengerI18n.t("ĐÃ SỬA", "EDITED") + (editStr.isEmpty() ? "" : (" · " + editStr));
            appendPill(ssb, editPill, PILL_EDIT_BG, PILL_EDIT_STROKE, PILL_EDIT_DOT, PILL_EDIT_TEXT, pillScale);
            if (!cur.isEmpty()) {
                ssb.append("  ");
                int es = ssb.length();
                ssb.append(cur);
                int ee = ssb.length();
                ssb.setSpan(new ForegroundColorSpan(BADGE_AMBER), es, ee, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ssb.setSpan(new RelativeSizeSpan(0.84f), es, ee, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            // Row 3: [● ĐÃ THU HỒI · HH:mm:ss]
            if (ssb.length() > 0) ssb.append('\n');
            String recallPill = base + (recallStr.isEmpty() ? "" : (" · " + recallStr));
            appendPill(ssb, recallPill, PILL_RECALL_BG, PILL_RECALL_STROKE, PILL_RECALL_DOT, PILL_RECALL_TEXT, pillScale);
        } else {
            // Non-edited recalled message: compact dual pills on one clean futuristic row below bubble
            if (ssb.length() > 0) ssb.append('\n');
            if (!sentStr.isEmpty()) {
                appendPill(ssb, MessengerI18n.t("GỐC", "ORIG") + " · " + sentStr,
                        PILL_ORIG_BG, PILL_ORIG_STROKE, PILL_ORIG_DOT, PILL_ORIG_TEXT, pillScale);
                ssb.append("  ");
            }
            String recallPill = base + (recallStr.isEmpty() ? "" : (" · " + recallStr));
            appendPill(ssb, recallPill, PILL_RECALL_BG, PILL_RECALL_STROKE, PILL_RECALL_DOT, PILL_RECALL_TEXT, pillScale);
        }
        return ssb;
    }

    static SpannableStringBuilder buildInboxRecalledSnippet(String preview) {
        String custom = MessengerSettings.getRecalledCustomLabel();
        String base = (custom != null && !custom.isEmpty()) ? custom : MessengerI18n.t("Đã thu hồi", "Recalled");
        String badge = "[" + base + "] ";
        SpannableStringBuilder ssb = new SpannableStringBuilder();
        ssb.append(badge);
        int badgeEnd = ssb.length();
        ssb.append(preview != null ? preview : "");
        String effect = MessengerSettings.getRecalledTextEffect();
        int badgeColor = getRecalledBadgeColorInt();
        applyRecalledStyleSpans(ssb, 0, badgeEnd, badgeColor, effect, true);
        int tfStyle = resolveFontTypefaceStyle(MessengerSettings.getRecalledFontStyle());
        if (tfStyle != Typeface.NORMAL) {
            ssb.setSpan(new StyleSpan(tfStyle), 0, badgeEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        int bodyColor = getRecalledBodyColorInt();
        if (bodyColor != 0 && ssb.length() > badgeEnd) {
            applyRecalledStyleSpans(ssb, badgeEnd, ssb.length(), bodyColor, effect, false);
        }
        if (MessengerSettings.isRecalledStrikeBodyEnabled() && ssb.length() > badgeEnd) {
            ssb.setSpan(new StrikethroughSpan(), badgeEnd, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return ssb;
    }

    private static int resolveFontTypefaceStyle(String fontStyle) {
        if ("italic".equals(fontStyle)) return Typeface.ITALIC;
        if ("bold_italic".equals(fontStyle)) return Typeface.BOLD_ITALIC;
        if ("normal".equals(fontStyle)) return Typeface.NORMAL;
        return Typeface.BOLD;
    }

    public static int getRecalledBadgeColorInt() {
        return MessengerWave13Helpers.parseHexColorOrDefault(
                MessengerSettings.getRecalledBadgeHex(), BADGE_CRIMSON);
    }

    public static int getRecalledBodyColorInt() {
        String hex = MessengerSettings.getRecalledBodyHex();
        if (hex == null || hex.trim().isEmpty()) return 0;
        return MessengerWave13Helpers.parseHexColorOrDefault(hex, 0);
    }

    public static void applyRecalledStyleSpans(
            SpannableStringBuilder ssb,
            int start,
            int end,
            int primaryColor,
            String effect,
            boolean isBadge
    ) {
        if (ssb == null || start < 0 || end <= start || end > ssb.length()) return;
        String eff = effect != null ? effect : "none";
        if ("pill".equals(eff) && isBadge) {
            ssb.setSpan(new RecalledPillSpan(primaryColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return;
        }
        if ("gradient".equals(eff) || "rainbow".equals(eff) || "glow".equals(eff)
                || "shimmer".equals(eff) || "pulse".equals(eff)
                || "fire".equals(eff) || "ice".equals(eff)
                || "matrix".equals(eff) || "glitch_shadow".equals(eff)) {
            ssb.setSpan(new RecalledEffectSpan(primaryColor, eff), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return;
        }
        ssb.setSpan(new ForegroundColorSpan(primaryColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private static final class RecalledEffectSpan extends CharacterStyle implements UpdateAppearance {
        private final int baseColor;
        private final String effect;

        RecalledEffectSpan(int baseColor, String effect) {
            this.baseColor = baseColor;
            this.effect = effect;
        }

        @Override
        public void updateDrawState(TextPaint tp) {
            if (tp == null) return;
            long now = SystemClock.uptimeMillis();
            if ("glow".equals(effect)) {
                tp.setColor(baseColor);
                tp.setShadowLayer(10f, 0f, 0f, baseColor);
                return;
            }
            if ("glitch_shadow".equals(effect)) {
                tp.setColor(baseColor);
                tp.setShadowLayer(2f, 4f, 4f, 0xFF06B6D4);
                return;
            }
            if ("matrix".equals(effect)) {
                int[] colors = new int[]{0xFF16A34A, 0xFF22C55E, 0xFF86EFAC, 0xFF22C55E, 0xFF16A34A};
                LinearGradient lg = new LinearGradient(0f, 0f, 220f, 0f, colors, null, Shader.TileMode.REPEAT);
                Matrix m = new Matrix();
                m.setTranslate((now * 0.18f) % 220f, 0f);
                lg.setLocalMatrix(m);
                tp.setShader(lg);
                tp.setShadowLayer(6f, 0f, 0f, 0xFF22C55E);
                return;
            }
            if ("fire".equals(effect)) {
                int[] colors = new int[]{0xFFDC2626, 0xFFF97316, 0xFFFACC15, 0xFFF97316, 0xFFDC2626};
                LinearGradient lg = new LinearGradient(0f, 0f, 240f, 0f, colors, null, Shader.TileMode.REPEAT);
                Matrix m = new Matrix();
                m.setTranslate((now * 0.20f) % 240f, 0f);
                lg.setLocalMatrix(m);
                tp.setShader(lg);
                tp.setShadowLayer(6f, 0f, 0f, 0xFFEF4444);
                return;
            }
            if ("ice".equals(effect)) {
                int[] colors = new int[]{0xFF0284C7, 0xFF38BDF8, 0xFFE0F2FE, 0xFF38BDF8, 0xFF0284C7};
                LinearGradient lg = new LinearGradient(0f, 0f, 240f, 0f, colors, null, Shader.TileMode.REPEAT);
                Matrix m = new Matrix();
                m.setTranslate((now * 0.16f) % 240f, 0f);
                lg.setLocalMatrix(m);
                tp.setShader(lg);
                tp.setShadowLayer(6f, 0f, 0f, 0xFF38BDF8);
                return;
            }
            if ("pulse".equals(effect)) {
                double phase = (Math.sin(now / 260.0) + 1.0) * 0.5;
                int alpha = (int) (135 + 120 * phase);
                tp.setColor((baseColor & 0x00FFFFFF) | (alpha << 24));
                tp.setShadowLayer((float) (4.0 + 6.0 * phase), 0f, 0f, baseColor);
                return;
            }
            if ("rainbow".equals(effect)) {
                int[] colors = new int[]{0xFFFF4D6D, 0xFFF59E0B, 0xFF10B981, 0xFF38BDF8, 0xFFA855F7, 0xFFFF4D6D};
                LinearGradient lg = new LinearGradient(0f, 0f, 280f, 0f, colors, null, Shader.TileMode.REPEAT);
                Matrix m = new Matrix();
                m.setTranslate((now * 0.14f) % 280f, 0f);
                lg.setLocalMatrix(m);
                tp.setShader(lg);
                return;
            }
            if ("shimmer".equals(effect)) {
                int bright = lightenColor(baseColor, 0.72f);
                int[] colors = new int[]{baseColor, bright, 0xFFFFFFFF, bright, baseColor};
                LinearGradient lg = new LinearGradient(0f, 0f, 240f, 0f, colors, null, Shader.TileMode.REPEAT);
                Matrix m = new Matrix();
                m.setTranslate((now * 0.22f) % 240f, 0f);
                lg.setLocalMatrix(m);
                tp.setShader(lg);
                return;
            }
            // "gradient"
            int accent = MessengerWave13Helpers.getCustomAccentColorInt();
            int endColor = (accent != baseColor) ? accent : lightenColor(baseColor, 0.45f);
            LinearGradient lg = new LinearGradient(0f, 0f, 220f, 0f, baseColor, endColor, Shader.TileMode.MIRROR);
            tp.setShader(lg);
        }

        private static int lightenColor(int color, float factor) {
            int a = Color.alpha(color);
            int r = Math.min(255, (int) (Color.red(color) + (255 - Color.red(color)) * factor));
            int g = Math.min(255, (int) (Color.green(color) + (255 - Color.green(color)) * factor));
            int b = Math.min(255, (int) (Color.blue(color) + (255 - Color.blue(color)) * factor));
            return Color.argb(a, r, g, b);
        }
    }

    private static final class RecalledPillSpan extends ReplacementSpan {
        private final int color;
        private static final float PAD_X = 14f;
        private static final float PAD_Y = 4f;

        RecalledPillSpan(int color) {
            this.color = color;
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            return Math.round(paint.measureText(text, start, end) + PAD_X * 2f);
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
            float width = paint.measureText(text, start, end) + PAD_X * 2f;
            Paint.FontMetrics fm = paint.getFontMetrics();
            float rectTop = y + fm.ascent - PAD_Y;
            float rectBottom = y + fm.descent + PAD_Y;
            RectF rect = new RectF(x, rectTop, x + width, rectBottom);
            float radius = (rectBottom - rectTop) * 0.5f;

            int savedColor = paint.getColor();
            Paint.Style savedStyle = paint.getStyle();
            float savedStroke = paint.getStrokeWidth();

            paint.setStyle(Paint.Style.FILL);
            paint.setColor((color & 0x00FFFFFF) | 0x33000000);
            canvas.drawRoundRect(rect, radius, radius, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2f);
            paint.setColor((color & 0x00FFFFFF) | 0xCC000000);
            canvas.drawRoundRect(rect, radius, radius, paint);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawText(text, start, end, x + PAD_X, y, paint);

            paint.setColor(savedColor);
            paint.setStyle(savedStyle);
            paint.setStrokeWidth(savedStroke);
        }
    }

    static String formatRestoredEntryBody(MessengerRecalledVaultStore.VaultEntry entry) {
        if (MessengerRecalledVaultStore.TYPE_TEXT.equals(entry.contentType) && !entry.text.isEmpty()) {
            return entry.text;
        }
        String label;
        if (MessengerRecalledVaultStore.TYPE_PHOTO.equals(entry.contentType)) {
            label = MessengerI18n.t("📷 Ảnh đã thu hồi (Xem trong Kho Aurora)", "📷 Recalled photo (View in Aurora Vault)");
        } else if (MessengerRecalledVaultStore.TYPE_VIDEO.equals(entry.contentType)) {
            label = MessengerI18n.t("🎬 Video đã thu hồi (Xem trong Kho Aurora)", "🎬 Recalled video (View in Aurora Vault)");
        } else if (MessengerRecalledVaultStore.TYPE_AUDIO.equals(entry.contentType)) {
            String dur = MessengerRecalledVaultStore.formatDuration(entry.durationMs);
            label = dur.isEmpty()
                    ? MessengerI18n.t("🎤 Tin nhắn thoại đã thu hồi (Nghe trong Kho Aurora)", "🎤 Recalled voice note (Play in Aurora Vault)")
                    : MessengerI18n.t("🎤 Tin nhắn thoại (" + dur + ") đã thu hồi (Nghe trong Kho Aurora)",
                            "🎤 Recalled voice note (" + dur + ") (Play in Aurora Vault)");
        } else if (MessengerRecalledVaultStore.TYPE_STICKER.equals(entry.contentType)) {
            label = MessengerI18n.t("🎨 Nhãn dán đã thu hồi", "🎨 Recalled sticker");
        } else if (MessengerRecalledVaultStore.TYPE_FILE.equals(entry.contentType)) {
            label = MessengerI18n.t("📎 Tệp đã thu hồi", "📎 Recalled attachment");
        } else if (MessengerRecalledVaultStore.TYPE_LINK.equals(entry.contentType)) {
            label = MessengerI18n.t("🔗 Liên kết đã thu hồi", "🔗 Recalled link");
        } else {
            label = MessengerI18n.t("💬 Tin nhắn đã thu hồi", "💬 Recalled message");
        }
        if (!entry.text.isEmpty()) {
            return label + "\n" + entry.text;
        }
        return label;
    }

    static boolean containsRecalledBadge(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.contains("ĐÃ THU HỒI") || s.contains("RECALLED")
                || s.contains("⊘ Đã thu hồi") || s.contains("⊘ Recalled") || s.contains("⊘ Geri alındı")
                || s.contains("[Đã thu hồi") || s.contains("[Recalled") || s.contains("[Geri alındı");
    }

    /**
     * Issue #279: Messenger 590.x E2EE notifications emit generic placeholders ("<Sender> đã gửi 1 tin nhắn",
     * "<Sender> sent a message", "New message") before decryption. Never store or promote these placeholders
     * over real decrypted message text.
     */
    public static boolean isGenericNotificationPlaceholder(String text) {
        if (text == null || text.trim().isEmpty()) return true;
        String low = text.trim().toLowerCase(Locale.ROOT);
        if (low.equals("new message")
                || low.equals("you have a new message")
                || low.equals("tin nhắn mới")
                || low.equals("bạn có tin nhắn mới")
                || low.endsWith("sent a message")
                || low.endsWith("sent a message.")
                || low.endsWith("sent you a message")
                || low.endsWith("sent you a message.")
                || low.endsWith("sent 1 message")
                || low.endsWith("đã gửi 1 tin nhắn")
                || low.endsWith("đã gửi 1 tin nhắn.")
                || low.endsWith("đã gửi một tin nhắn")
                || low.endsWith("đã gửi một tin nhắn.")
                || low.endsWith("đã gửi tin nhắn")
                || low.endsWith("đã gửi tin nhắn.")) {
            return true;
        }
        String folded = MessengerI18n.fold(low);
        return folded.endsWith("da gui 1 tin nhan")
                || folded.endsWith("da gui 1 tin nhan.")
                || folded.endsWith("da gui mot tin nhan")
                || folded.endsWith("da gui mot tin nhan.")
                || folded.endsWith("da gui tin nhan")
                || folded.equals("tin nhan moi")
                || folded.equals("ban co tin nhan moi");
    }

    public static boolean isUnsentSnippetText(String text) {
        if (text == null || text.trim().isEmpty()) return false;
        String low = text.trim().toLowerCase(Locale.ROOT);
        if (low.contains("unsent a message")
                || low.contains("unsent this message")
                || low.contains("this message was unsent")
                || low.equals("message unsent")
                || low.contains("removed a message")
                || low.contains("đã thu hồi một tin nhắn")
                || low.contains("đã thu hồi tin nhắn")
                || low.contains("tin nhắn đã bị thu hồi")
                || low.contains("tin nhắn này đã bị thu hồi")
                || low.contains("đã xóa một tin nhắn")
                || low.contains("đã xoá một tin nhắn")
                || low.contains("đã gỡ một tin nhắn")
                || low.contains("bir mesajı geri aldı")
                || low.contains("mesaj geri alındı")) {
            return true;
        }
        String folded = MessengerI18n.fold(low);
        return folded.contains("da thu hoi mot tin nhan")
                || folded.contains("da thu hoi tin nhan")
                || folded.contains("tin nhan da bi thu hoi")
                || folded.contains("tin nhan nay da bi thu hoi")
                || folded.contains("da xoa mot tin nhan")
                || folded.contains("da go mot tin nhan")
                || folded.contains("bir mesaji geri aldi");
    }

    static String parseSenderFromTombstoneText(String tombstoneText) {
        if (tombstoneText == null || tombstoneText.trim().isEmpty()) return "";
        String t = tombstoneText.trim();
        String[] markers = {
                " đã thu hồi một tin nhắn",
                " đã xóa một tin nhắn",
                " đã xoá một tin nhắn",
                " đã gỡ một tin nhắn",
                " unsent a message",
                " removed a message",
                " bir mesajı geri aldı"
        };
        String low = t.toLowerCase(Locale.ROOT);
        for (String m : markers) {
            int idx = low.indexOf(m);
            if (idx > 0) {
                String name = t.substring(0, idx).trim();
                if (!"you".equalsIgnoreCase(name) && !"bạn".equalsIgnoreCase(name)) {
                    return name;
                }
            }
        }
        return "";
    }

    // ── Reflection Utilities ────────────────────────────────────────────────

    static boolean isTombstoneTextPayload(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) return false;
        return !containsRecalledBadge(rawText) && isUnsentSnippetText(rawText);
    }

    private static String readTextMsgContent(Object textVsb) {
        String raw = readStringField(fTextMsgString, textVsb);
        if (raw.isEmpty() && fTextMsgCharSeq != null) {
            try {
                Object cs = fTextMsgCharSeq.get(textVsb);
                if (cs != null) raw = cs.toString();
            } catch (Throwable ignored) {}
        }
        return raw;
    }

    private static boolean isTombstoneLikeVsb(Object vsb) {
        if (isInstance(clsTombstoneMsg, vsb)) return true;
        if (isInstance(clsTextMsg, vsb)) {
            return isTombstoneTextPayload(readTextMsgContent(vsb));
        }
        return false;
    }

    private static Object lookupLiveVsb(String msgId, String offlineId) {
        if (!msgId.isEmpty()) {
            Object hit = LIVE_VSB_CACHE.get(msgId);
            if (hit != null) return hit;
            hit = LIVE_VSB_CACHE.get("ot:" + msgId);
            if (hit != null) return hit;
        }
        if (!offlineId.isEmpty()) {
            Object hit = LIVE_VSB_CACHE.get("ot:" + offlineId);
            if (hit != null) return hit;
            hit = LIVE_VSB_CACHE.get(offlineId);
            if (hit != null) return hit;
        }
        return null;
    }

    private static String extractSenderNameFromVsbOrTombstone(Object tombstoneVsb) {
        Object sender = invokeObject(mT6nSender, tombstoneVsb);
        String name = sender != null ? readStringField(fSenderName, sender) : "";
        if (!name.isEmpty()) return name;
        String tombStr = readStringField(fTombstoneText, tombstoneVsb);
        return parseSenderFromTombstoneText(tombStr);
    }

    private static String extractSenderIdFromVsb(Object vsb) {
        if (vsb == null) return "";
        Object sender = invokeObject(mT6nSender, vsb);
        return sender != null ? readStringField(fSenderId, sender) : "";
    }

    private static boolean isCompatibleLiveVsb(
            Object liveVsb, String msgId, boolean isSelf, String senderIdHint, String senderHint) {
        if (liveVsb == null) return false;
        if (invokeBoolean(mT6nIsSelf, liveVsb) != isSelf) return false;
        String liveId = invokeString(mT6nGetId, liveVsb);
        if (!msgId.isEmpty() && !liveId.isEmpty() && !msgId.equals(liveId)) return false;
        String liveSenderId = extractSenderIdFromVsb(liveVsb);
        if (!senderIdHint.isEmpty() && !liveSenderId.isEmpty() && !senderIdHint.equals(liveSenderId)) return false;
        Object liveSender = invokeObject(mT6nSender, liveVsb);
        String liveSenderName = liveSender != null ? readStringField(fSenderName, liveSender) : "";
        if (!senderHint.isEmpty() && !liveSenderName.isEmpty()
                && !senderNamesCompatible(senderHint, liveSenderName)) {
            return false;
        }
        return true;
    }

    private static boolean isCompatibleVaultEntry(
            MessengerRecalledVaultStore.VaultEntry entry,
            String msgId,
            boolean isSelf,
            String senderIdHint,
            String senderHint) {
        if (entry == null) return false;
        if (entry.isSelf != isSelf) return false;
        if (!msgId.isEmpty() && !entry.messageId.isEmpty() && !msgId.equals(entry.messageId)) return false;
        if (!senderIdHint.isEmpty() && !entry.senderId.isEmpty() && !senderIdHint.equals(entry.senderId)) return false;
        if (!senderHint.isEmpty() && !entry.senderName.isEmpty()
                && !senderNamesCompatible(senderHint, entry.senderName)) {
            return false;
        }
        return true;
    }

    private static boolean senderNamesCompatible(String a, String b) {
        String na = a.trim().toLowerCase(Locale.ROOT);
        String nb = b.trim().toLowerCase(Locale.ROOT);
        return na.equals(nb) || na.contains(nb) || nb.contains(na);
    }

    private static boolean isLocalMediaUri(String u) {
        return u != null && (u.startsWith("file://") || u.startsWith("/") || u.startsWith("content://"));
    }

    private static boolean isHttpUri(String u) {
        return u != null && (u.startsWith("https://") || u.startsWith("http://"));
    }

    private static String safeCurrentThreadKey() {
        try {
            String k = MessengerPrivacySafetyHelpers.getLastOpenedChatThreadKey();
            return k != null ? k : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static boolean hasSurvivingFile(String path) {
        if (path == null || path.isEmpty()) return false;
        File f = new File(path);
        return f.isFile() && f.length() > 0L;
    }

    private static CharSequence readSnippetCharSeq(Object snippetBox) {
        if (fSnippetCharSeq != null) {
            try {
                Object v = fSnippetCharSeq.get(snippetBox);
                if (v instanceof CharSequence) return (CharSequence) v;
            } catch (Throwable ignored) {}
        }
        try {
            Method m = snippetBox.getClass().getMethod("getText");
            Object v = m.invoke(snippetBox);
            if (v instanceof CharSequence) return (CharSequence) v;
        } catch (Throwable ignored) {}
        return null;
    }

    private static String extractThreadKeyFromSummary(Object summary) {
        if (summary == null) return "";
        Field tkField = fSummaryThreadKey;
        if (tkField == null) {
            String configured = cfg("summaryThreadKeyField");
            if (!configured.isEmpty()) {
                tkField = findFieldByName(summary.getClass(), configured);
                if (tkField != null) {
                    fSummaryThreadKey = tkField;
                }
            }
        }
        if (tkField != null) {
            try {
                Object tk = tkField.get(summary);
                if (tk != null) return tk.toString();
            } catch (Throwable ignored) {}
        }
        Object tk = findFieldObjectByTypeSuffix(summary, ".ThreadKey");
        return tk != null ? tk.toString() : "";
    }

    private static String extractSecretString(Object secretStr) {
        if (secretStr == null) return "";
        for (Field f : secretStr.getClass().getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && f.getType() == String.class) {
                try {
                    f.setAccessible(true);
                    String s = (String) f.get(secretStr);
                    if (s != null && !s.isEmpty()) return s;
                } catch (Throwable ignored) {}
            }
        }
        return "";
    }

    private static String extractParticipantDisplayName(Object participantInfo) {
        if (participantInfo == null) return "";
        for (Field f : participantInfo.getClass().getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && f.getType().getName().endsWith(".SecretString")) {
                try {
                    f.setAccessible(true);
                    String s = MessengerRecalledVaultStore.sanitizeSenderName(extractSecretString(f.get(participantInfo)));
                    if (!s.isEmpty() && !s.contains("@") && !isAllDigits(s)) return s;
                } catch (Throwable ignored) {}
            }
        }
        return "";
    }

    private static Object findFieldObjectByTypeSuffix(Object owner, String suffix) {
        if (owner == null) return null;
        for (Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (f.getType().getName().endsWith(suffix)) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(owner);
                        if (v != null) return v;
                    } catch (Throwable ignored) {}
                }
            }
        }
        return null;
    }

    private static List<FieldPair> parseCopyPairs(Class<?> srcCls, Class<?> dstCls, String spec) {
        if (spec == null || spec.isEmpty()) return Collections.emptyList();
        List<FieldPair> list = new ArrayList<>();
        for (String token : spec.split(",")) {
            int arrow = token.indexOf('>');
            if (arrow <= 0 || arrow >= token.length() - 1) continue;
            String srcName = token.substring(0, arrow).trim();
            String dstName = token.substring(arrow + 1).trim();
            Field sf = findFieldByName(srcCls, srcName);
            Field df = findFieldByName(dstCls, dstName);
            if (sf != null && df != null && sf.getType() == df.getType()) {
                list.add(new FieldPair(sf, df, List.class.isAssignableFrom(sf.getType())));
            }
        }
        return list;
    }

    private static Class<?> loadCls(ClassLoader cl, String name) {
        return app.zaxor.aurora.AuroraReflectCache.findClass(cl, name);
    }

    private static boolean isInstance(Class<?> cls, Object obj) {
        return cls != null && obj != null && cls.isInstance(obj);
    }

    private static Constructor<?> findCtor(Class<?> cls, Class<?>... params) {
        return app.zaxor.aurora.AuroraReflectCache.findConstructor(cls, params);
    }

    private static Method findMethodByName(Class<?> cls, String name, int paramCount) {
        if (cls == null || name == null || name.isEmpty()) return null;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == paramCount) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }

    private static Field findFieldByName(Class<?> cls, String name) {
        Field f = app.zaxor.aurora.AuroraReflectCache.findField(cls, name);
        if (f != null && !Modifier.isStatic(f.getModifiers())) {
            return f;
        }
        return null;
    }

    private static Field findFieldByNameOrType(Class<?> cls, String name, Class<?> type) {
        Field byName = findFieldByName(cls, name);
        if (byName != null) return byName;
        if (cls == null || type == null) return null;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && f.getType() == type) {
                    f.setAccessible(true);
                    return f;
                }
            }
        }
        return null;
    }

    private static Field findStaticFieldByNameOrType(Class<?> cls, String name, Class<?> type) {
        if (cls == null) return null;
        if (name != null && !name.isEmpty()) {
            Field f = app.zaxor.aurora.AuroraReflectCache.findField(cls, name);
            if (f != null && Modifier.isStatic(f.getModifiers())) {
                return f;
            }
        }
        for (Field f : cls.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && f.getType() == type) {
                f.setAccessible(true);
                return f;
            }
        }
        return null;
    }

    private static Object readFieldByName(Object obj, String name) {
        if (obj == null || name == null || name.isEmpty()) return null;
        Field f = findFieldByName(obj.getClass(), name);
        if (f == null) return null;
        try { return f.get(obj); } catch (Throwable ignored) { return null; }
    }

    private static String readStringByName(Object obj, String name) {
        Object v = readFieldByName(obj, name);
        return v instanceof String ? (String) v : "";
    }

    private static String readStringField(Field f, Object obj) {
        if (f == null || obj == null) return "";
        try {
            Object v = f.get(obj);
            return v != null ? v.toString() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static Object invokeObject(Method m, Object target) {
        if (m == null || target == null) return null;
        try { return m.invoke(target); } catch (Throwable ignored) { return null; }
    }

    private static String invokeString(Method m, Object target) {
        Object v = invokeObject(m, target);
        return v != null ? v.toString().trim() : "";
    }

    private static long invokeLong(Method m, Object target) {
        Object v = invokeObject(m, target);
        return v instanceof Number ? ((Number) v).longValue() : 0L;
    }

    private static boolean invokeBoolean(Method m, Object target) {
        Object v = invokeObject(m, target);
        return Boolean.TRUE.equals(v);
    }

    private static boolean isAllDigits(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    static void resetForTest() {
        LIVE_VSB_CACHE.clear();
        RESTORED_INSTANCES.clear();
        BRIDGE.clear();
        fSummaryThreadKey = null;
        reflectionReady = false;
    }
}
