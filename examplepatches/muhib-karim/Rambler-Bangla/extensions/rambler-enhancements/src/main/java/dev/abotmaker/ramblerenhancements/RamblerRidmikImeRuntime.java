/*
 * Rambler Bangla - LatinIme / IImeDelegate bridge for Avro Phonetic & Ridmik fixed Bangla layouts.
 *
 * Hooks com.google.android.apps.inputmethod.libs.latin5.LatinIme so Gboard handles
 * key sounds, haptics, popups, Shift/Caps Lock, ?১২৩/Emoji/Clipboard, Spacebar swipe,
 * and Voice Orb natively while Avro/Fixed composing stays fast, deterministic, and fail-closed.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Runtime engine bridged onto {@code LatinIme} for Avro, Probhat, Jatiya (2018), and Jatiya. */
public final class RamblerRidmikImeRuntime {
    private static final String TYPE_PRIME = "prime";
    private static final int KEYCODE_DEL = KeyEvent.KEYCODE_DEL;
    private static final int KEYCODE_SPACE = KeyEvent.KEYCODE_SPACE;
    private static final int KEYCODE_ENTER = KeyEvent.KEYCODE_ENTER;
    private static final int MAX_COMPOSING_LEN = 48;

    static final class RidmikCandidateTag {
        final String romanKey;
        final String commitText;
        final boolean isRawEnglish;
        final boolean isAvro;
        final boolean isNextWord;

        RidmikCandidateTag(String romanKey, String commitText, boolean isRawEnglish, boolean isAvro, boolean isNextWord) {
            this.romanKey = romanKey;
            this.commitText = commitText;
            this.isRawEnglish = isRawEnglish;
            this.isAvro = isAvro;
            this.isNextWord = isNextWord;
        }
    }

    private static final class Handles {
        final Class<?> imeClass;
        final Field ctxField, delegateField, imeDefField, editorInfoField;
        final Field imeDefGroupField, kbdGroupVariantField;
        final Method setComposing, commitText, finishComposing, textCandidatesUpdated, appendCandidates;
        final Method beforeCursor, afterCursor, replaceText;
        final Class<?> candidateClass, builderClass;
        final Constructor<?> builderCtor;
        final Field bText, bDesc, bDeletable, bRank, bPos, bData, bRenderStyle;
        final Method bBuild;
        final Field gboardPrefsField;
        final Method gboardPrefsGetBool;

        Handles(Object ime) throws Exception {
            imeClass = ime.getClass();
            ctxField = findField(imeClass, RamblerDynamicConfig.RIDMIK_IME_CONTEXT_FIELD);
            delegateField = findField(imeClass, RamblerDynamicConfig.RIDMIK_IME_DELEGATE_FIELD);
            imeDefField = findField(imeClass, RamblerDynamicConfig.RIDMIK_IME_DEF_FIELD);
            editorInfoField = findField(imeClass, RamblerDynamicConfig.RIDMIK_IME_EDITOR_INFO_FIELD);
            Class<?> imeDefCls = imeDefField.getType();
            imeDefGroupField = findField(imeDefCls, RamblerDynamicConfig.RIDMIK_IMEDEF_GROUP_FIELD);
            Class<?> grpCls = imeDefGroupField.getType();
            kbdGroupVariantField = findField(grpCls, RamblerDynamicConfig.RIDMIK_KBDGROUP_VARIANT_FIELD);
            Object delegate = delegateField.get(ime);
            Class<?> delCls = delegate != null ? delegate.getClass() : null;
            ClassLoader cl = imeClass.getClassLoader();
            candidateClass = Class.forName(RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS, false, cl);
            builderClass = Class.forName(RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS, false, cl);
            builderCtor = builderClass.getConstructor();
            bText = builderClass.getField("a");
            bDesc = builderClass.getField("c");
            bDeletable = builderClass.getField("f");
            bRank = builderClass.getField("k");
            bPos = builderClass.getField("l");
            bData = builderClass.getField("m");
            bRenderStyle = builderClass.getField("w");
            bBuild = builderClass.getMethod("a");

            setComposing = delCls != null ? findMethod(delCls, RamblerDynamicConfig.RIDMIK_DELEGATE_SET_COMPOSING_METHOD, CharSequence.class, int.class) : null;
            commitText = delCls != null ? findMethod(delCls, RamblerDynamicConfig.RIDMIK_DELEGATE_COMMIT_TEXT_METHOD, CharSequence.class, int.class) : null;
            finishComposing = delCls != null ? findMethod(delCls, RamblerDynamicConfig.RIDMIK_DELEGATE_FINISH_COMPOSING_METHOD) : null;
            textCandidatesUpdated = delCls != null ? findMethod(delCls, RamblerDynamicConfig.RIDMIK_DELEGATE_TEXT_CANDIDATES_UPDATED_METHOD, boolean.class) : null;
            appendCandidates = delCls != null ? findMethod(delCls, RamblerDynamicConfig.RIDMIK_DELEGATE_APPEND_CANDIDATES_METHOD, List.class, candidateClass, boolean.class) : null;
            beforeCursor = delCls != null ? findMethod(delCls, RamblerDynamicConfig.RIDMIK_DELEGATE_BEFORE_CURSOR_METHOD, int.class) : null;
            afterCursor = delCls != null ? findMethod(delCls, RamblerDynamicConfig.RIDMIK_DELEGATE_AFTER_CURSOR_METHOD, int.class) : null;
            replaceText = delCls != null ? findMethod(delCls, RamblerDynamicConfig.RIDMIK_DELEGATE_REPLACE_TEXT_METHOD, int.class, int.class, CharSequence.class, boolean.class, boolean.class) : null;

            Field prefsField = null;
            Method prefsGetBool = null;
            for (Class<?> c = imeClass; c != null && c != Object.class && prefsField == null; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    Class<?> ft = f.getType();
                    if (ft.isPrimitive()) continue;
                    String typeName = ft.getName();
                    if (typeName.startsWith("android.") || typeName.startsWith("java.")) continue;
                    Method getBool = findGboardPrefsBoolMethod(ft);
                    if (getBool != null) {
                        f.setAccessible(true);
                        getBool.setAccessible(true);
                        prefsField = f;
                        prefsGetBool = getBool;
                        break;
                    }
                }
            }
            gboardPrefsField = prefsField;
            gboardPrefsGetBool = prefsGetBool;
        }
    }

    private static volatile Handles cachedHandles;
    private static volatile Field cachedKbdTypeNameField, cachedEvtActionField, cachedEvtKeyDataField, cachedKdCodeField, cachedKdDataField, cachedCandDataField, cachedSelReasonEnumField;

    private static volatile boolean activelyComposing;
    private static volatile boolean showingNextWords;
    private static String activeVariant = "";
    private static boolean activeIsPrime = true;
    private static boolean activeSensitive = true;
    private static boolean activeIncognito;
    private static boolean selfMutating;
    private static long lastSelfMutationUptimeMs;

    private static final StringBuilder romanBuf = new StringBuilder(32);
    private static final RamblerFixedBanglaEngine fixedEngine = new RamblerFixedBanglaEngine();
    private static List<RamblerAvroSuggester.SuggestionItem> activeCandidates = Collections.emptyList();
    private static String prev2BanglaWord;
    private static String lastCommittedBanglaWord;
    private static boolean justInsertedDari;
    private static boolean justInsertedComma;
    private static boolean justCommittedAutoSpace;
    private static boolean justCommittedPunctAutoSpace;

    private RamblerRidmikImeRuntime() {}

    /** Checked by {@code GboardSwiftKeyRuntime} to avoid double-handling while composing. */
    public static boolean isActivelyComposing() {
        return activelyComposing;
    }

    /** Checked by {@code RamblerAtMentionStripRuntime} so composing and next-word strips are preserved. */
    public static boolean hasActiveStripCandidates() {
        return activelyComposing || (showingNextWords && !activeCandidates.isEmpty());
    }

    public static void onActivate(Object ime, EditorInfo info, boolean incognito, Object keyboardType) {
        try {
            if (!RamblerDynamicConfig.FEATURE_BANGLA_RIDMIK_LAYOUTS || ime == null) {
                resetSession(false);
                return;
            }
            Handles h = ensureHandles(ime);
            if (h == null) {
                resetSession(false);
                return;
            }
            String variant = readVariant(h, ime);
            activeVariant = variant == null ? "" : variant;
            activeIsPrime = isPrimeKeyboardType(keyboardType);
            activeIncognito = incognito;
            activeSensitive = isSensitiveField(info);
            clearBuffers();
            justInsertedDari = false;
            justInsertedComma = false;
            justCommittedPunctAutoSpace = false;
            if (RamblerFixedBanglaEngine.isRidmikVariant(activeVariant)) {
                GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", activeVariant);
                RamblerAvroPhoneticParser.preload();
                RamblerAvroAutoCorrect.preload();
                GboardRamblerScriptFix.preloadForTypingAsync();
                GboardRamblerScriptFix.preloadAllEnginesQuietAsync();
            }
        } catch (Throwable ignored) {
            resetSession(false);
        }
    }

    public static void onDeactivate(Object ime) {
        try {
            if (activelyComposing && ime != null) {
                commitActiveSilently(ime);
            }
        } catch (Throwable ignored) {
        } finally {
            resetSession(false);
        }
    }

    public static void onKeyboardActivated(Object ime, Object keyboardType) {
        try {
            if (!RamblerDynamicConfig.FEATURE_BANGLA_RIDMIK_LAYOUTS || ime == null) return;
            boolean nextPrime = isPrimeKeyboardType(keyboardType);
            if (activeIsPrime && !nextPrime) {
                if (activelyComposing) commitActiveSilently(ime);
                else if (showingNextWords) {
                    Handles h = ensureHandles(ime);
                    Object delegate = h != null ? h.delegateField.get(ime) : null;
                    clearNextWordsUi(h, delegate);
                }
            }
            activeIsPrime = nextPrime;
            if (!nextPrime) {
                justInsertedDari = false;
                justInsertedComma = false;
                justCommittedPunctAutoSpace = false;
            }
        } catch (Throwable ignored) {}
    }

    public static void onSelectionChanged(Object ime, Object reason, int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd) {
        try {
            boolean hadActiveStrip = activelyComposing || showingNextWords;
            if ((!hadActiveStrip && !justInsertedDari && !justInsertedComma && !justCommittedAutoSpace && !justCommittedPunctAutoSpace) || selfMutating || ime == null) return;
            String reasonName = readSelectionReasonName(reason);
            // Ignore echoes caused by our own setComposingText / commitText / delete calls.
            if ("IME".equals(reasonName) || "DELETE".equals(reasonName)
                    || "IGNORE".equals(reasonName) || "EXTENSION".equals(reasonName)) {
                return;
            }
            if ((reasonName == null || "UNKNOWN".equals(reasonName))
                    && (nowUptimeMs() - lastSelfMutationUptimeMs) < 250L) {
                return;
            }
            if (hadActiveStrip) {
                Handles h = ensureHandles(ime);
                Object delegate = h != null ? h.delegateField.get(ime) : null;
                clearBuffers();
                if (h != null && delegate != null && h.textCandidatesUpdated != null) {
                    markSelfMutating();
                    try {
                        h.textCandidatesUpdated.invoke(delegate, Boolean.FALSE);
                    } finally {
                        selfMutating = false;
                    }
                }
            }
            justInsertedDari = false;
            justInsertedComma = false;
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
        } catch (Throwable ignored) {}
    }

    public static void onFinishComposing(Object ime) {
        try {
            if (!activelyComposing || ime == null) return;
            commitActiveSilently(ime);
        } catch (Throwable ignored) {
            clearBuffers();
        }
    }

    /** Returns {@code true} if the event was consumed and must not reach stock {@code LatinIme}. */
    public static boolean handleEvent(Object ime, Object event) {
        try {
            if (!RamblerDynamicConfig.FEATURE_BANGLA_RIDMIK_LAYOUTS || ime == null || event == null || activeSensitive) return false;
            String action = readEventActionName(event);
            if (action == null) return false;
            boolean isPress = "PRESS".equals(action);
            boolean isLongPress = "LONG_PRESS".equals(action);
            boolean isSlide = "SLIDE_UP".equals(action) || "SLIDE_DOWN".equals(action)
                    || "SLIDE_LEFT".equals(action) || "SLIDE_RIGHT".equals(action);
            if (!isPress && !isLongPress && !isSlide) return false;

            Object kd = readFirstKeyData(event);
            if (kd == null) return false;
            int code = readKeyCode(kd);
            Object rawData = readKeyDataObj(kd);
            String text = rawData instanceof CharSequence cs && cs.length() > 0 ? cs.toString() : null;

            Handles h = ensureHandles(ime);
            if (h == null) return false;
            Object delegate = h.delegateField.get(ime);
            if (delegate == null) return false;

            if (!RamblerFixedBanglaEngine.isRidmikVariant(activeVariant) || !activeIsPrime) {
                if (justCommittedPunctAutoSpace) {
                    justCommittedPunctAutoSpace = false;
                    if (isPress && code == KEYCODE_SPACE && endsWithSpaceAfterPunct(readBeforeCursor(h, delegate, 2))) {
                        return true;
                    }
                    if ("\u0964".equals(text) && endsWithPair(readBeforeCursor(h, delegate, 2), '\u0964', ' ')) {
                        replaceBeforeCursor(h, delegate, 1, "\u0964");
                        return true;
                    }
                }
                return false;
            }

            Context ctx = (Context) h.ctxField.get(ime);
            RamblerRidmikSettings.Config cfg = RamblerRidmikSettings.read(ctx);

            if (isSlide) {
                if (RamblerFixedBanglaEngine.VARIANT_AVRO.equals(activeVariant)) {
                    if (("SLIDE_UP".equals(action) || "SLIDE_DOWN".equals(action))
                            && text != null && text.length() == 1) {
                        char sc = text.charAt(0);
                        if (isComposableAvroChar(sc, cfg)
                                || sc == '.' || sc == '\u0964' || sc == ','
                                || sc == '?' || sc == '!' || sc == ';') {
                            return handleAvroEvent(ime, h, delegate, ctx, cfg, code, text, false);
                        }
                    }
                    if (code == KEYCODE_DEL) {
                        if (romanBuf.length() > 0) {
                            clearComposingUi(h, delegate);
                            clearBuffers();
                            return true;
                        }
                        if (showingNextWords) clearNextWordsUi(h, delegate);
                        return false;
                    }
                    if (romanBuf.length() > 0) {
                        String top = topCandidateOr(RamblerAvroPhoneticParser.parse(romanBuf.toString(), cfg.avroBengaliDigits, cfg.avroAutoDari));
                        commitAndReset(h, delegate, top, true);
                        advanceLastBanglaWord(top);
                    } else if (showingNextWords) {
                        clearNextWordsUi(h, delegate);
                    }
                    return false;
                }
                if (RamblerFixedBanglaEngine.needsEngine(activeVariant, cfg)) {
                    if (code == KEYCODE_DEL) {
                        if (fixedEngine.isComposing()) {
                            clearComposingUi(h, delegate);
                            clearBuffers();
                            return true;
                        }
                        if (showingNextWords) clearNextWordsUi(h, delegate);
                        return false;
                    }
                    if (fixedEngine.isComposing()) {
                        String word = fixedEngine.flushAndReset(cfg);
                        commitAndReset(h, delegate, word, true);
                        advanceLastBanglaWord(word);
                    } else if (showingNextWords) {
                        clearNextWordsUi(h, delegate);
                    }
                }
                return false;
            }

            if (RamblerFixedBanglaEngine.VARIANT_AVRO.equals(activeVariant)) {
                return handleAvroEvent(ime, h, delegate, ctx, cfg, code, text, isLongPress);
            }
            return handleFixedEvent(ime, h, delegate, ctx, cfg, code, text, isLongPress);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Adds Gboard-synced auto-space after Dari ({@code ।}) for non-Ridmik Bangla layouts and Symbols pages. */
    public static boolean afterStockHandleEvent(Object ime, Object event, boolean stockHandled) {
        try {
            if (!RamblerDynamicConfig.FEATURE_BANGLA_RIDMIK_LAYOUTS || ime == null || event == null || activeSensitive) {
                return stockHandled;
            }
            if (RamblerFixedBanglaEngine.isRidmikVariant(activeVariant) && activeIsPrime) return stockHandled;
            String action = readEventActionName(event);
            if (!isKeyAction(action)) return stockHandled;
            Object kd = readFirstKeyData(event);
            if (kd == null) return stockHandled;
            Object rawData = readKeyDataObj(kd);
            if (!(rawData instanceof CharSequence cs) || cs.length() != 1 || cs.charAt(0) != '\u0964') {
                return stockHandled;
            }
            Handles h = ensureHandles(ime);
            if (h == null) return stockHandled;
            Object delegate = h.delegateField.get(ime);
            if (delegate == null) return stockHandled;
            Context ctx = (Context) h.ctxField.get(ime);
            if (!isAutoSpaceAfterPunctuationEnabled(h, ime, ctx)) return stockHandled;
            if (stockHandled) {
                CharSequence before = readBeforeCursor(h, delegate, 2);
                if (endsWithChar(before, '\u0964') && shouldAppendPunctAutoSpace(h, delegate, true)) {
                    commitRaw(h, delegate, " ");
                    justCommittedPunctAutoSpace = true;
                }
                return true;
            }
            if (shouldAppendPunctAutoSpace(h, delegate, true)) {
                markSelfMutating();
                try {
                    if (h.finishComposing != null) h.finishComposing.invoke(delegate);
                } finally {
                    selfMutating = false;
                }
                commitRaw(h, delegate, "\u0964 ");
                justCommittedPunctAutoSpace = true;
                return true;
            }
            return false;
        } catch (Throwable ignored) {
            return stockHandled;
        }
    }

    /** Supplies Avro, Fixed-layout, or next-word candidate chips directly into Gboard's suggestion strip. */
    public static boolean requestCandidates(Object ime, int maxCount, boolean autoCorrection) {
        try {
            if ((!activelyComposing && !showingNextWords) || activeCandidates.isEmpty() || ime == null) return false;
            Handles h = ensureHandles(ime);
            if (h == null || h.appendCandidates == null) return false;
            Object delegate = h.delegateField.get(ime);
            if (delegate == null) return false;
            boolean isAvro = RamblerFixedBanglaEngine.VARIANT_AVRO.equals(activeVariant);
            boolean isNext = !activelyComposing && showingNextWords;
            String key = isNext ? "" : (isAvro ? romanBuf.toString() : fixedEngine.composingText());
            int limit = maxCount > 0 ? Math.min(maxCount, activeCandidates.size()) : activeCandidates.size();
            List<Object> nativeList = new ArrayList<>(limit);
            for (int i = 0; i < limit; i++) {
                RamblerAvroSuggester.SuggestionItem item = activeCandidates.get(i);
                RidmikCandidateTag tag = new RidmikCandidateTag(key, item.text, item.isRawEnglish, isAvro, isNext);
                Object cand = buildCandidate(h, item.text, i, tag);
                if (cand != null) nativeList.add(cand);
            }
            if (nativeList.isEmpty()) return false;
            Object best = activelyComposing ? nativeList.get(0) : null;
            h.appendCandidates.invoke(delegate, nativeList, best, Boolean.FALSE);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Commits a tapped Avro, Fixed-layout, or next-word candidate chip and learns the user's pick (unless incognito). */
    public static boolean selectTextCandidate(Object ime, Object candidate, boolean commit) {
        try {
            if (ime == null || candidate == null) return false;
            Handles h = ensureHandles(ime);
            if (h == null) return false;
            Field dataField = cachedCandDataField;
            if (dataField == null || dataField.getDeclaringClass() != candidate.getClass()) {
                dataField = candidate.getClass().getField("m");
                cachedCandDataField = dataField;
            }
            if (!(dataField.get(candidate) instanceof RidmikCandidateTag tag)) return false;
            if (!commit) return true;
            Object delegate = h.delegateField.get(ime);
            if (delegate == null) return false;
            Context ctx = (Context) h.ctxField.get(ime);
            CharSequence after = readAfterCursor(h, delegate, 1);
            boolean appendSpace = after.length() == 0 || !Character.isWhitespace(after.charAt(0));
            markSelfMutating();
            try {
                if (h.commitText != null) h.commitText.invoke(delegate, appendSpace ? (tag.commitText + " ") : tag.commitText, 1);
            } finally {
                selfMutating = false;
            }
            if (tag.isAvro && !tag.isRawEnglish && !tag.isNextWord && !activeIncognito && ctx != null && tag.romanKey != null && !tag.romanKey.isEmpty()) {
                RamblerRidmikSettings.recordLearnedPick(ctx, tag.romanKey, tag.commitText);
            }
            advanceLastBanglaWord(tag.commitText);
            clearBuffers();
            justInsertedDari = false;
            justInsertedComma = false;
            justCommittedAutoSpace = appendSpace;
            justCommittedPunctAutoSpace = false;
            RamblerRidmikSettings.Config cfg = RamblerRidmikSettings.read(ctx);
            if (!showNextWordSuggestions(h, delegate, ctx, cfg)) {
                notifyCandidatesUpdated(h, delegate, false);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean handleAvroEvent(
            Object ime,
            Handles h,
            Object delegate,
            Context ctx,
            RamblerRidmikSettings.Config cfg,
            int code,
            String text,
            boolean isLongPress) throws Exception {
        // Backspace pops 1 underlying Roman character while composing; long-press clears active composing word.
        if (code == KEYCODE_DEL) {
            justInsertedDari = false;
            justInsertedComma = false;
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
            if (isLongPress) {
                if (romanBuf.length() > 0) {
                    clearComposingUi(h, delegate);
                    clearBuffers();
                    return true;
                }
                if (showingNextWords) clearNextWordsUi(h, delegate);
                return false;
            }
            if (romanBuf.length() == 0) {
                if (showingNextWords) clearNextWordsUi(h, delegate);
                return false;
            }
            romanBuf.deleteCharAt(romanBuf.length() - 1);
            if (romanBuf.length() == 0) {
                clearComposingUi(h, delegate);
                clearBuffers();
            } else {
                refreshAvroComposing(h, delegate, ctx, cfg);
            }
            return true;
        }

        // Space commits top candidate + space and displays next-word predictions; absorbs single Space after punct auto-space.
        if (code == KEYCODE_SPACE && !isLongPress) {
            boolean hadPunctAutoSpace = justCommittedPunctAutoSpace;
            justInsertedDari = false;
            justInsertedComma = false;
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
            if (romanBuf.length() == 0) {
                if (showingNextWords) clearNextWordsUi(h, delegate);
                if (hadPunctAutoSpace && endsWithSpaceAfterPunct(readBeforeCursor(h, delegate, 2))) {
                    return true;
                }
                return false;
            }
            String top = topCandidateOr(RamblerAvroPhoneticParser.parse(romanBuf.toString(), cfg.avroBengaliDigits, cfg.avroAutoDari));
            commitAndReset(h, delegate, top + " ", false);
            advanceLastBanglaWord(top);
            if (!showNextWordSuggestions(h, delegate, ctx, cfg)) {
                notifyCandidatesUpdated(h, delegate, false);
            }
            return true;
        }

        // Enter commits composing word and returns false so Gboard runs Send/Search/Newline.
        if (code == KEYCODE_ENTER && !isLongPress) {
            justInsertedDari = false;
            justInsertedComma = false;
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
            if (romanBuf.length() > 0) {
                String top = topCandidateOr(RamblerAvroPhoneticParser.parse(romanBuf.toString(), cfg.avroBengaliDigits, cfg.avroAutoDari));
                commitAndReset(h, delegate, top, true);
                advanceLastBanglaWord(top);
            } else if (showingNextWords) {
                clearNextWordsUi(h, delegate);
            }
            return false;
        }

        if (text == null || text.isEmpty()) return false;

        // Long-press emits popup chars: support punctuation auto-space for ?, !, ;, , when enabled; otherwise pass through.
        if (isLongPress) {
            if (text.length() == 1) {
                char lp = text.charAt(0);
                if ((lp == '?' || lp == '!' || lp == ';' || lp == ',')
                        && isAutoSpaceAfterPunctuationEnabled(h, ime, ctx)) {
                    if (romanBuf.length() > 0) {
                        String top = topCandidateOr(RamblerAvroPhoneticParser.parse(romanBuf.toString(), cfg.avroBengaliDigits, cfg.avroAutoDari));
                        boolean numericComma = lp == ',' && !top.isEmpty() && isAnyDigit(top.charAt(top.length() - 1));
                        boolean addSpace = !numericComma && shouldAppendPunctAutoSpace(h, delegate, true);
                        commitAndReset(h, delegate, addSpace ? (top + lp + " ") : (top + lp), true);
                        advanceLastBanglaWord(top);
                        justInsertedDari = false;
                        justInsertedComma = lp == ',';
                        justCommittedAutoSpace = false;
                        justCommittedPunctAutoSpace = addSpace;
                        return true;
                    }
                    if (showingNextWords) clearNextWordsUi(h, delegate);
                    CharSequence before = readBeforeCursor(h, delegate, 2);
                    if (justCommittedAutoSpace && endsWithChar(before, ' ')) {
                        justCommittedAutoSpace = false;
                        boolean prevDigit = before.length() >= 2 && isAnyDigit(before.charAt(before.length() - 2));
                        boolean numericComma = lp == ',' && prevDigit;
                        boolean addSpace = !numericComma && shouldAppendPunctAutoSpace(h, delegate, true);
                        replaceBeforeCursor(h, delegate, 1, addSpace ? (lp + " ") : String.valueOf(lp));
                        justInsertedDari = false;
                        justInsertedComma = lp == ',';
                        justCommittedPunctAutoSpace = addSpace;
                        return true;
                    }
                    justCommittedAutoSpace = false;
                    if (justCommittedPunctAutoSpace && (lp == '?' || lp == '!') && endsWithSpaceAfterPunct(before)) {
                        boolean addSpace = shouldAppendPunctAutoSpace(h, delegate, true);
                        replaceBeforeCursor(h, delegate, 1, addSpace ? (lp + " ") : String.valueOf(lp));
                        justInsertedDari = false;
                        justInsertedComma = false;
                        justCommittedPunctAutoSpace = addSpace;
                        return true;
                    }
                    boolean prevDigit = before != null && before.length() > 0 && isAnyDigit(before.charAt(before.length() - 1));
                    boolean numericComma = lp == ',' && prevDigit;
                    boolean addSpace = !numericComma && shouldAppendPunctAutoSpace(h, delegate, true);
                    commitRaw(h, delegate, addSpace ? (lp + " ") : String.valueOf(lp));
                    justInsertedDari = false;
                    justInsertedComma = lp == ',';
                    justCommittedPunctAutoSpace = addSpace;
                    return true;
                }
            }
            justInsertedDari = false;
            justInsertedComma = false;
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
            if (romanBuf.length() > 0) {
                String top = topCandidateOr(RamblerAvroPhoneticParser.parse(romanBuf.toString(), cfg.avroBengaliDigits, cfg.avroAutoDari));
                commitAndReset(h, delegate, top, true);
                advanceLastBanglaWord(top);
            } else if (showingNextWords) {
                clearNextWordsUi(h, delegate);
            }
            return false;
        }

        char ch = text.length() == 1 ? text.charAt(0) : 0;

        // Period / Dari key: handles auto-dari, double-tap escape, ellipsis/decimal guards, and Gboard auto-space.
        if (ch == '.' || ch == '\u0964') {
            boolean autoSpacePunct = isAutoSpaceAfterPunctuationEnabled(h, ime, ctx);
            justInsertedComma = false;
            if (!cfg.avroAutoDari) {
                justInsertedDari = false;
                if (romanBuf.length() > 0) {
                    justCommittedAutoSpace = false;
                    String top = topCandidateOr(RamblerAvroPhoneticParser.parse(romanBuf.toString(), cfg.avroBengaliDigits, false));
                    boolean endsDigit = !top.isEmpty() && isAnyDigit(top.charAt(top.length() - 1));
                    boolean addSpace = !endsDigit && shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct);
                    commitAndReset(h, delegate, addSpace ? (top + ". ") : (top + "."), true);
                    advanceLastBanglaWord(top);
                    justCommittedPunctAutoSpace = addSpace;
                    return true;
                }
                if (showingNextWords) clearNextWordsUi(h, delegate);
                CharSequence before = readBeforeCursor(h, delegate, 2);
                if (justCommittedAutoSpace && endsWithChar(before, ' ')) {
                    justCommittedAutoSpace = false;
                    boolean prevDigit = before.length() >= 2 && isAnyDigit(before.charAt(before.length() - 2));
                    boolean addSpace = !prevDigit && shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct);
                    replaceBeforeCursor(h, delegate, 1, addSpace ? ". " : ".");
                    justCommittedPunctAutoSpace = addSpace;
                    return true;
                }
                justCommittedAutoSpace = false;
                if (justCommittedPunctAutoSpace && endsWithPair(before, '.', ' ')) {
                    justCommittedPunctAutoSpace = false;
                    replaceBeforeCursor(h, delegate, 2, "..");
                    return true;
                }
                justCommittedPunctAutoSpace = false;
                if (before != null && before.length() > 0
                        && (isAnyDigit(before.charAt(before.length() - 1)) || before.charAt(before.length() - 1) == '.')) {
                    if (ch == '\u0964') {
                        commitRaw(h, delegate, ".");
                        return true;
                    }
                    return false;
                }
                if (shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct)) {
                    commitRaw(h, delegate, ". ");
                    justCommittedPunctAutoSpace = true;
                    return true;
                }
                if (ch == '\u0964') {
                    commitRaw(h, delegate, ".");
                    return true;
                }
                return false;
            }
            if (romanBuf.length() > 0) {
                justCommittedAutoSpace = false;
                String top = topCandidateOr(RamblerAvroPhoneticParser.parse(romanBuf.toString(), cfg.avroBengaliDigits, cfg.avroAutoDari));
                boolean endsDigit = !top.isEmpty() && isAnyDigit(top.charAt(top.length() - 1));
                String suffix = endsDigit ? "." : "\u0964";
                boolean addSpace = !endsDigit && shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct);
                commitAndReset(h, delegate, addSpace ? (top + suffix + " ") : (top + suffix), true);
                advanceLastBanglaWord(top);
                justInsertedDari = !endsDigit;
                justCommittedPunctAutoSpace = addSpace;
                return true;
            }
            if (showingNextWords) clearNextWordsUi(h, delegate);
            CharSequence before = readBeforeCursor(h, delegate, 2);
            if (justCommittedAutoSpace && endsWithChar(before, ' ')) {
                justCommittedAutoSpace = false;
                boolean prevDigit = before.length() >= 2 && isAnyDigit(before.charAt(before.length() - 2));
                String repl = prevDigit ? "." : "\u0964";
                boolean addSpace = !prevDigit && shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct);
                replaceBeforeCursor(h, delegate, 1, addSpace ? (repl + " ") : repl);
                justInsertedDari = !prevDigit;
                justCommittedPunctAutoSpace = addSpace;
                return true;
            }
            justCommittedAutoSpace = false;
            if (justInsertedDari) {
                if (justCommittedPunctAutoSpace && endsWithPair(before, '\u0964', ' ')) {
                    justInsertedDari = false;
                    justCommittedPunctAutoSpace = false;
                    replaceBeforeCursor(h, delegate, 2, ".");
                    return true;
                }
                if (endsWithChar(before, '\u0964')) {
                    justInsertedDari = false;
                    justCommittedPunctAutoSpace = false;
                    replaceBeforeCursor(h, delegate, 1, ".");
                    return true;
                }
            }
            justInsertedDari = false;
            justCommittedPunctAutoSpace = false;
            if (before != null && before.length() > 0
                    && (isAnyDigit(before.charAt(before.length() - 1)) || before.charAt(before.length() - 1) == '.')) {
                if (ch == '\u0964') {
                    commitRaw(h, delegate, ".");
                    return true;
                }
                return false;
            }
            boolean addSpace = shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct);
            commitRaw(h, delegate, addSpace ? "\u0964 " : "\u0964");
            justInsertedDari = true;
            justCommittedPunctAutoSpace = addSpace;
            return true;
        }

        // Comma: single comma respects auto-space (except after digit); double comma (,,) becomes Avro explicit hasanta+ZWNJ (্‌).
        if (ch == ',') {
            boolean autoSpacePunct = isAutoSpaceAfterPunctuationEnabled(h, ime, ctx);
            justInsertedDari = false;
            if (romanBuf.length() > 0) {
                justCommittedAutoSpace = false;
                String top = topCandidateOr(RamblerAvroPhoneticParser.parse(romanBuf.toString(), cfg.avroBengaliDigits, cfg.avroAutoDari));
                boolean endsDigit = !top.isEmpty() && isAnyDigit(top.charAt(top.length() - 1));
                boolean addSpace = !endsDigit && shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct);
                commitAndReset(h, delegate, addSpace ? (top + ", ") : (top + ","), true);
                advanceLastBanglaWord(top);
                justInsertedComma = true;
                justCommittedPunctAutoSpace = addSpace;
                return true;
            }
            if (showingNextWords) clearNextWordsUi(h, delegate);
            CharSequence before = readBeforeCursor(h, delegate, 2);
            if (justCommittedAutoSpace && endsWithChar(before, ' ')) {
                justCommittedAutoSpace = false;
                boolean prevDigit = before.length() >= 2 && isAnyDigit(before.charAt(before.length() - 2));
                boolean addSpace = !prevDigit && shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct);
                replaceBeforeCursor(h, delegate, 1, addSpace ? ", " : ",");
                justInsertedComma = true;
                justCommittedPunctAutoSpace = addSpace;
                return true;
            }
            justCommittedAutoSpace = false;
            if (justInsertedComma) {
                if (justCommittedPunctAutoSpace && endsWithPair(before, ',', ' ')) {
                    justInsertedComma = false;
                    justCommittedPunctAutoSpace = false;
                    replaceBeforeCursor(h, delegate, 2, "\u09CD\u200C");
                    return true;
                }
                if (endsWithChar(before, ',')) {
                    justInsertedComma = false;
                    justCommittedPunctAutoSpace = false;
                    replaceBeforeCursor(h, delegate, 1, "\u09CD\u200C");
                    return true;
                }
            }
            justCommittedPunctAutoSpace = false;
            boolean prevDigit = before != null && before.length() > 0 && isAnyDigit(before.charAt(before.length() - 1));
            if (!prevDigit && shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct)) {
                commitRaw(h, delegate, ", ");
                justInsertedComma = true;
                justCommittedPunctAutoSpace = true;
                return true;
            }
            justInsertedComma = true;
            return false;
        }

        justInsertedDari = false;
        justInsertedComma = false;

        if (ch == '?' || ch == '!' || ch == ';') {
            boolean autoSpacePunct = isAutoSpaceAfterPunctuationEnabled(h, ime, ctx);
            if (romanBuf.length() > 0) {
                justCommittedAutoSpace = false;
                justCommittedPunctAutoSpace = false;
                String top = topCandidateOr(RamblerAvroPhoneticParser.parse(romanBuf.toString(), cfg.avroBengaliDigits, cfg.avroAutoDari));
                if (autoSpacePunct) {
                    boolean addSpace = shouldAppendPunctAutoSpace(h, delegate, true);
                    commitAndReset(h, delegate, addSpace ? (top + ch + " ") : (top + ch), true);
                    advanceLastBanglaWord(top);
                    justCommittedPunctAutoSpace = addSpace;
                    return true;
                }
                commitAndReset(h, delegate, top, true);
                advanceLastBanglaWord(top);
                return false;
            }
            if (showingNextWords) clearNextWordsUi(h, delegate);
            if (justCommittedAutoSpace) {
                CharSequence before = readBeforeCursor(h, delegate, 1);
                justCommittedAutoSpace = false;
                if (endsWithChar(before, ' ')) {
                    boolean addSpace = shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct);
                    replaceBeforeCursor(h, delegate, 1, addSpace ? (ch + " ") : String.valueOf(ch));
                    justCommittedPunctAutoSpace = addSpace;
                    return true;
                }
            }
            justCommittedAutoSpace = false;
            if (justCommittedPunctAutoSpace && (ch == '?' || ch == '!')) {
                CharSequence before = readBeforeCursor(h, delegate, 2);
                if (endsWithSpaceAfterPunct(before)) {
                    boolean addSpace = shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct);
                    replaceBeforeCursor(h, delegate, 1, addSpace ? (ch + " ") : String.valueOf(ch));
                    justCommittedPunctAutoSpace = addSpace;
                    return true;
                }
            }
            justCommittedPunctAutoSpace = false;
            if (shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct)) {
                commitRaw(h, delegate, ch + " ");
                justCommittedPunctAutoSpace = true;
                return true;
            }
            return false;
        }
        justCommittedAutoSpace = false;
        justCommittedPunctAutoSpace = false;

        // Composable Avro characters: ASCII letters, `, ^, :, and digits (when composing or Bengali digits ON).
        boolean isAvroChar = text.length() == 1 && isComposableAvroChar(ch, cfg);
        if (isAvroChar && romanBuf.length() < MAX_COMPOSING_LEN) {
            romanBuf.append(ch);
            refreshAvroComposing(h, delegate, ctx, cfg);
            return true;
        }

        // Any other punctuation/symbol commits the active Avro word cleanly and lets Gboard insert the symbol.
        if (romanBuf.length() > 0) {
            String top = topCandidateOr(RamblerAvroPhoneticParser.parse(romanBuf.toString(), cfg.avroBengaliDigits, cfg.avroAutoDari));
            commitAndReset(h, delegate, top, true);
            advanceLastBanglaWord(top);
        } else if (showingNextWords) {
            clearNextWordsUi(h, delegate);
        }
        return false;
    }

    private static boolean isComposableAvroChar(char ch, RamblerRidmikSettings.Config cfg) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z')
                || ch == '`' || ch == '^' || ch == ':'
                || (ch >= '0' && ch <= '9' && (romanBuf.length() > 0 || cfg.avroBengaliDigits));
    }

    private static boolean handleFixedEvent(
            Object ime,
            Handles h,
            Object delegate,
            Context ctx,
            RamblerRidmikSettings.Config cfg,
            int code,
            String text,
            boolean isLongPress) throws Exception {
        if (!RamblerFixedBanglaEngine.needsEngine(activeVariant, cfg)) return false;
        if (code == KEYCODE_DEL) {
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
            if (isLongPress) {
                if (fixedEngine.isComposing()) {
                    clearComposingUi(h, delegate);
                    clearBuffers();
                    return true;
                }
                if (showingNextWords) clearNextWordsUi(h, delegate);
                return false;
            }
            if (!fixedEngine.isComposing()) {
                if (showingNextWords) clearNextWordsUi(h, delegate);
                return false;
            }
            fixedEngine.backspace();
            if (!fixedEngine.isComposing()) {
                clearComposingUi(h, delegate);
                clearBuffers();
            } else {
                refreshFixedComposing(h, delegate);
            }
            return true;
        }
        if (code == KEYCODE_SPACE && !isLongPress) {
            boolean hadPunctAutoSpace = justCommittedPunctAutoSpace;
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
            if (!fixedEngine.isComposing()) {
                if (showingNextWords) clearNextWordsUi(h, delegate);
                if (hadPunctAutoSpace && endsWithSpaceAfterPunct(readBeforeCursor(h, delegate, 2))) {
                    return true;
                }
                return false;
            }
            String word = fixedEngine.flushAndReset(cfg);
            commitAndReset(h, delegate, word + " ", false);
            advanceLastBanglaWord(word);
            if (!showNextWordSuggestions(h, delegate, ctx, cfg)) {
                notifyCandidatesUpdated(h, delegate, false);
            }
            return true;
        }
        if (code == KEYCODE_ENTER && !isLongPress) {
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
            if (fixedEngine.isComposing()) {
                String word = fixedEngine.flushAndReset(cfg);
                commitAndReset(h, delegate, word, true);
                advanceLastBanglaWord(word);
            } else if (showingNextWords) {
                clearNextWordsUi(h, delegate);
            }
            return false;
        }
        if (text == null || text.isEmpty()) return false;
        if (isLongPress) {
            if (text.length() == 1) {
                char lp = text.charAt(0);
                if ((lp == '?' || lp == '!' || lp == ';' || lp == ',')
                        && isAutoSpaceAfterPunctuationEnabled(h, ime, ctx)) {
                    if (fixedEngine.isComposing()) {
                        String word = fixedEngine.flushAndReset(cfg);
                        boolean numericComma = lp == ',' && !word.isEmpty() && isAnyDigit(word.charAt(word.length() - 1));
                        boolean addSpace = !numericComma && shouldAppendPunctAutoSpace(h, delegate, true);
                        commitAndReset(h, delegate, addSpace ? (word + lp + " ") : (word + lp), true);
                        advanceLastBanglaWord(word);
                        justCommittedAutoSpace = false;
                        justCommittedPunctAutoSpace = addSpace;
                        return true;
                    }
                    if (showingNextWords) clearNextWordsUi(h, delegate);
                    CharSequence before = readBeforeCursor(h, delegate, 2);
                    if (justCommittedAutoSpace && endsWithChar(before, ' ')) {
                        justCommittedAutoSpace = false;
                        boolean prevDigit = before.length() >= 2 && isAnyDigit(before.charAt(before.length() - 2));
                        boolean numericComma = lp == ',' && prevDigit;
                        boolean addSpace = !numericComma && shouldAppendPunctAutoSpace(h, delegate, true);
                        replaceBeforeCursor(h, delegate, 1, addSpace ? (lp + " ") : String.valueOf(lp));
                        justCommittedPunctAutoSpace = addSpace;
                        return true;
                    }
                    justCommittedAutoSpace = false;
                    if (justCommittedPunctAutoSpace && (lp == '?' || lp == '!') && endsWithSpaceAfterPunct(before)) {
                        boolean addSpace = shouldAppendPunctAutoSpace(h, delegate, true);
                        replaceBeforeCursor(h, delegate, 1, addSpace ? (lp + " ") : String.valueOf(lp));
                        justInsertedDari = false;
                        justInsertedComma = false;
                        justCommittedPunctAutoSpace = addSpace;
                        return true;
                    }
                    boolean prevDigit = before != null && before.length() > 0 && isAnyDigit(before.charAt(before.length() - 1));
                    boolean numericComma = lp == ',' && prevDigit;
                    boolean addSpace = !numericComma && shouldAppendPunctAutoSpace(h, delegate, true);
                    commitRaw(h, delegate, addSpace ? (lp + " ") : String.valueOf(lp));
                    justCommittedPunctAutoSpace = addSpace;
                    return true;
                }
            }
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
            if (fixedEngine.isComposing()) {
                String word = fixedEngine.flushAndReset(cfg);
                commitAndReset(h, delegate, word, true);
                advanceLastBanglaWord(word);
            } else if (showingNextWords) {
                clearNextWordsUi(h, delegate);
            }
            return false;
        }
        if (isBengaliTypingInput(text)) {
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
            fixedEngine.input(text, cfg);
            refreshFixedComposing(h, delegate);
            return true;
        }
        char fch = text.length() == 1 ? text.charAt(0) : 0;
        if (isAutoSpacePunctChar(fch)) {
            boolean autoSpacePunct = isAutoSpaceAfterPunctuationEnabled(h, ime, ctx);
            if (fixedEngine.isComposing()) {
                String word = fixedEngine.flushAndReset(cfg);
                justCommittedAutoSpace = false;
                justCommittedPunctAutoSpace = false;
                if (autoSpacePunct) {
                    boolean numericPunct = (fch == '.' || fch == ',') && !word.isEmpty() && isAnyDigit(word.charAt(word.length() - 1));
                    boolean addSpace = !numericPunct && shouldAppendPunctAutoSpace(h, delegate, true);
                    commitAndReset(h, delegate, addSpace ? (word + fch + " ") : (word + fch), true);
                    advanceLastBanglaWord(word);
                    justCommittedPunctAutoSpace = addSpace;
                    return true;
                }
                commitAndReset(h, delegate, word, true);
                advanceLastBanglaWord(word);
                return false;
            }
            if (showingNextWords) clearNextWordsUi(h, delegate);
            CharSequence before = readBeforeCursor(h, delegate, 2);
            if (justCommittedAutoSpace && endsWithChar(before, ' ')) {
                justCommittedAutoSpace = false;
                boolean prevDigit = before.length() >= 2 && isAnyDigit(before.charAt(before.length() - 2));
                boolean numericPunct = (fch == '.' || fch == ',') && prevDigit;
                boolean addSpace = !numericPunct && shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct);
                replaceBeforeCursor(h, delegate, 1, addSpace ? (fch + " ") : String.valueOf(fch));
                justCommittedPunctAutoSpace = addSpace;
                return true;
            }
            justCommittedAutoSpace = false;
            if (justCommittedPunctAutoSpace) {
                if (fch == '.' && endsWithPair(before, '.', ' ')) {
                    justCommittedPunctAutoSpace = false;
                    replaceBeforeCursor(h, delegate, 2, "..");
                    return true;
                }
                if ((fch == '?' || fch == '!') && endsWithSpaceAfterPunct(before)) {
                    boolean addSpace = shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct);
                    replaceBeforeCursor(h, delegate, 1, addSpace ? (fch + " ") : String.valueOf(fch));
                    justCommittedPunctAutoSpace = addSpace;
                    return true;
                }
            }
            justCommittedPunctAutoSpace = false;
            boolean prevDigit = before != null && before.length() > 0 && isAnyDigit(before.charAt(before.length() - 1));
            boolean prevDot = endsWithChar(before, '.');
            boolean blockAutoSpace = (fch == '.' && (prevDigit || prevDot)) || (fch == ',' && prevDigit);
            if (!blockAutoSpace && shouldAppendPunctAutoSpace(h, delegate, autoSpacePunct)) {
                commitRaw(h, delegate, fch + " ");
                justCommittedPunctAutoSpace = true;
                return true;
            }
            return false;
        }
        if (fixedEngine.isComposing()) {
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
            String word = fixedEngine.flushAndReset(cfg);
            commitAndReset(h, delegate, word, true);
            advanceLastBanglaWord(word);
        } else {
            if (showingNextWords) clearNextWordsUi(h, delegate);
            justCommittedAutoSpace = false;
            justCommittedPunctAutoSpace = false;
        }
        return false;
    }

    private static void refreshAvroComposing(Handles h, Object delegate, Context ctx, RamblerRidmikSettings.Config cfg) throws Exception {
        String raw = romanBuf.toString();
        List<RamblerAvroSuggester.SuggestionItem> cands = RamblerAvroSuggester.suggest(ctx, raw, prev2BanglaWord, lastCommittedBanglaWord, cfg);
        activeCandidates = cands;
        showingNextWords = false;
        activelyComposing = true;
        String preview = cfg.avroLivePreview ? (cands.isEmpty() ? raw : cands.get(0).text) : raw;
        markSelfMutating();
        try {
            if (h.setComposing != null) h.setComposing.invoke(delegate, preview, 1);
            if (h.textCandidatesUpdated != null) h.textCandidatesUpdated.invoke(delegate, Boolean.TRUE);
        } finally {
            selfMutating = false;
        }
    }

    private static void refreshFixedComposing(Handles h, Object delegate) throws Exception {
        String comp = fixedEngine.composingText();
        activeCandidates = RamblerAvroSuggester.suggestFixed(comp, prev2BanglaWord, lastCommittedBanglaWord, 6);
        showingNextWords = false;
        activelyComposing = true;
        markSelfMutating();
        try {
            if (h.setComposing != null) h.setComposing.invoke(delegate, comp, 1);
            if (h.textCandidatesUpdated != null) h.textCandidatesUpdated.invoke(delegate, Boolean.TRUE);
        } finally {
            selfMutating = false;
        }
    }

    private static boolean showNextWordSuggestions(Handles h, Object delegate, Context ctx, RamblerRidmikSettings.Config cfg) throws Exception {
        if (activeSensitive || activeIncognito || cfg == null || !cfg.avroSmartSuggestions || lastCommittedBanglaWord == null) {
            showingNextWords = false;
            return false;
        }
        List<RamblerAvroSuggester.SuggestionItem> next = RamblerAvroSuggester.suggestNextWords(ctx, prev2BanglaWord, lastCommittedBanglaWord, 6);
        if (next.isEmpty()) {
            showingNextWords = false;
            return false;
        }
        activeCandidates = next;
        showingNextWords = true;
        activelyComposing = false;
        notifyCandidatesUpdated(h, delegate, true);
        return true;
    }

    private static void clearNextWordsUi(Handles h, Object delegate) throws Exception {
        showingNextWords = false;
        activeCandidates = Collections.emptyList();
        if (h != null && delegate != null) notifyCandidatesUpdated(h, delegate, false);
    }

    private static void notifyCandidatesUpdated(Handles h, Object delegate, boolean hasCandidates) throws Exception {
        if (h == null || delegate == null || h.textCandidatesUpdated == null) return;
        markSelfMutating();
        try {
            h.textCandidatesUpdated.invoke(delegate, Boolean.valueOf(hasCandidates));
        } finally {
            selfMutating = false;
        }
    }

    private static void commitActiveSilently(Object ime) throws Exception {
        Handles h = ensureHandles(ime);
        Object delegate = h != null ? h.delegateField.get(ime) : null;
        if (h == null || delegate == null) {
            clearBuffers();
            return;
        }
        Context ctx = (Context) h.ctxField.get(ime);
        RamblerRidmikSettings.Config cfg = RamblerRidmikSettings.read(ctx);
        String text = "";
        if (romanBuf.length() > 0) {
            text = topCandidateOr(RamblerAvroPhoneticParser.parse(romanBuf.toString(), cfg.avroBengaliDigits, cfg.avroAutoDari));
        } else if (fixedEngine.isComposing()) {
            text = fixedEngine.flushAndReset(cfg);
        }
        if (!text.isEmpty()) commitAndReset(h, delegate, text, true);
        else {
            clearComposingUi(h, delegate);
            clearBuffers();
        }
    }

    private static void commitAndReset(Handles h, Object delegate, String text, boolean notifyClear) throws Exception {
        markSelfMutating();
        try {
            if (h.commitText != null) h.commitText.invoke(delegate, text, 1);
            if (notifyClear && h.textCandidatesUpdated != null) h.textCandidatesUpdated.invoke(delegate, Boolean.FALSE);
        } finally {
            selfMutating = false;
        }
        clearBuffers();
    }

    private static void commitRaw(Handles h, Object delegate, String text) throws Exception {
        markSelfMutating();
        try {
            if (h.commitText != null) h.commitText.invoke(delegate, text, 1);
        } finally {
            selfMutating = false;
        }
    }

    private static void replaceBeforeCursor(Handles h, Object delegate, int delBefore, String text) throws Exception {
        markSelfMutating();
        try {
            if (h.replaceText != null) h.replaceText.invoke(delegate, delBefore, 0, text, Boolean.FALSE, Boolean.FALSE);
        } finally {
            selfMutating = false;
        }
    }

    private static void clearComposingUi(Handles h, Object delegate) throws Exception {
        markSelfMutating();
        try {
            if (h.setComposing != null) h.setComposing.invoke(delegate, "", 1);
            if (h.finishComposing != null) h.finishComposing.invoke(delegate);
            if (h.textCandidatesUpdated != null) h.textCandidatesUpdated.invoke(delegate, Boolean.FALSE);
        } finally {
            selfMutating = false;
        }
    }

    private static CharSequence readBeforeCursor(Handles h, Object delegate, int count) {
        try {
            if (h.beforeCursor == null) return "";
            Object res = h.beforeCursor.invoke(delegate, count);
            return res instanceof CharSequence cs ? cs : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static CharSequence readAfterCursor(Handles h, Object delegate, int count) {
        try {
            if (h.afterCursor == null) return "";
            Object res = h.afterCursor.invoke(delegate, count);
            return res instanceof CharSequence cs ? cs : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static boolean isAutoSpaceAfterPunctuationEnabled(Handles h, Object ime, Context ctx) {
        if (h != null && h.gboardPrefsField != null && h.gboardPrefsGetBool != null && ime != null) {
            try {
                Object prefsObj = h.gboardPrefsField.get(ime);
                if (prefsObj != null) {
                    Object val = h.gboardPrefsGetBool.invoke(
                            prefsObj,
                            RamblerRidmikSettings.GBOARD_PREF_KEY_AUTOSPACE_AFTER_PUNCTUATION,
                            RamblerRidmikSettings.DEFAULT_GBOARD_AUTOSPACE_AFTER_PUNCTUATION);
                    if (val instanceof Boolean b) return b;
                }
            } catch (Throwable ignored) {}
        }
        return RamblerRidmikSettings.readGboardAutoSpaceAfterPunctuation(ctx);
    }

    private static boolean shouldAppendPunctAutoSpace(Handles h, Object delegate, boolean autoSpaceEnabled) {
        if (!autoSpaceEnabled) return false;
        CharSequence after = readAfterCursor(h, delegate, 1);
        return after == null || after.length() == 0 || !Character.isWhitespace(after.charAt(0));
    }

    private static boolean isKeyAction(String action) {
        return "PRESS".equals(action) || "LONG_PRESS".equals(action)
                || "SLIDE_UP".equals(action) || "SLIDE_DOWN".equals(action)
                || "SLIDE_LEFT".equals(action) || "SLIDE_RIGHT".equals(action);
    }

    private static boolean isAutoSpacePunctChar(char c) {
        return c == '.' || c == '\u0964' || c == ',' || c == '?' || c == '!' || c == ';';
    }

    private static boolean endsWithChar(CharSequence cs, char c) {
        return cs != null && cs.length() > 0 && cs.charAt(cs.length() - 1) == c;
    }

    private static boolean endsWithPair(CharSequence cs, char c1, char c2) {
        return cs != null && cs.length() >= 2 && cs.charAt(cs.length() - 2) == c1 && cs.charAt(cs.length() - 1) == c2;
    }

    private static boolean endsWithSpaceAfterPunct(CharSequence cs) {
        return cs != null && cs.length() >= 2 && cs.charAt(cs.length() - 1) == ' ' && isAutoSpacePunctChar(cs.charAt(cs.length() - 2));
    }

    private static Method findGboardPrefsBoolMethod(Class<?> cls) {
        boolean hasSharedPrefsGetter = false;
        Method boolGetter = null;
        for (Method m : cls.getMethods()) {
            if (java.lang.reflect.Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 0 && m.getReturnType() == SharedPreferences.class) {
                hasSharedPrefsGetter = true;
            } else if (p.length == 2 && p[0] == String.class && p[1] == boolean.class && m.getReturnType() == boolean.class) {
                if (boolGetter != null) return null;
                boolGetter = m;
            }
        }
        return hasSharedPrefsGetter ? boolGetter : null;
    }

    private static Object buildCandidate(Handles h, String text, int index, RidmikCandidateTag tag) {
        try {
            Object b = h.builderCtor.newInstance();
            h.bText.set(b, text);
            h.bDesc.set(b, text);
            h.bDeletable.setBoolean(b, false);
            h.bRank.setInt(b, index);
            h.bPos.setInt(b, index);
            h.bData.set(b, tag);
            h.bRenderStyle.setInt(b, 1);
            return h.bBuild.invoke(b);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String topCandidateOr(String fallback) {
        return !activeCandidates.isEmpty() ? activeCandidates.get(0).text : (fallback == null ? "" : fallback);
    }

    private static void advanceLastBanglaWord(String word) {
        if (word == null) return;
        String t = word.trim();
        if (!t.isEmpty() && containsBengali(t)) {
            prev2BanglaWord = lastCommittedBanglaWord;
            lastCommittedBanglaWord = t;
        } else if (!t.isEmpty()) {
            prev2BanglaWord = null;
            lastCommittedBanglaWord = null;
        }
    }

    private static void markSelfMutating() {
        selfMutating = true;
        lastSelfMutationUptimeMs = nowUptimeMs();
    }

    private static long nowUptimeMs() {
        try {
            return SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            return System.nanoTime() / 1_000_000L;
        }
    }

    private static String readSelectionReasonName(Object reason) {
        if (reason == null) return null;
        if (reason instanceof Enum<?> en) return en.name();
        try {
            Field f = cachedSelReasonEnumField;
            if (f == null || f.getDeclaringClass() != reason.getClass()) {
                f = findSingleEnumField(reason.getClass());
                if (f != null) cachedSelReasonEnumField = f;
            }
            if (f != null) {
                Object v = f.get(reason);
                if (v instanceof Enum<?> en) return en.name();
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Field findSingleEnumField(Class<?> cls) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            Field match = null;
            for (Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                if (f.getType().isEnum()) {
                    if (match != null) return null;
                    match = f;
                }
            }
            if (match != null) {
                match.setAccessible(true);
                return match;
            }
        }
        return null;
    }

    private static boolean containsBengali(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '\u0980' && c <= '\u09FF') return true;
        }
        return false;
    }

    private static boolean isBengaliTypingInput(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u09F3' || (c >= '\u09E6' && c <= '\u09EF')) return false;
            if ((c >= '\u0980' && c <= '\u09FF') || c == '\u200C' || c == '\u200D') continue;
            return false;
        }
        return true;
    }

    private static boolean isAnyDigit(char c) {
        return (c >= '0' && c <= '9') || (c >= '\u09E6' && c <= '\u09EF');
    }

    static boolean isSensitiveField(EditorInfo info) {
        if (info == null) return false;
        int inputType = info.inputType;
        int cls = inputType & InputType.TYPE_MASK_CLASS;
        if (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE || cls == InputType.TYPE_CLASS_DATETIME) {
            return true;
        }
        if (cls == InputType.TYPE_CLASS_TEXT) {
            int var = inputType & InputType.TYPE_MASK_VARIATION;
            if (var == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_URI
                    || var == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                    || var == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPrimeKeyboardType(Object keyboardType) {
        if (keyboardType == null) return true;
        try {
            Field f = cachedKbdTypeNameField;
            if (f == null || f.getDeclaringClass() != keyboardType.getClass()) {
                f = findField(keyboardType.getClass(), RamblerDynamicConfig.RIDMIK_KBDTYPE_NAME_FIELD);
                cachedKbdTypeNameField = f;
            }
            Object name = f.get(keyboardType);
            return name == null || TYPE_PRIME.equals(name.toString().toLowerCase(Locale.US));
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static String readVariant(Handles h, Object ime) {
        try {
            Object imeDef = h.imeDefField.get(ime);
            if (imeDef == null) return "";
            Object group = h.imeDefGroupField.get(imeDef);
            if (group == null) return "";
            Object v = h.kbdGroupVariantField.get(group);
            return v instanceof String s ? s : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String readEventActionName(Object event) throws Exception {
        Field f = cachedEvtActionField;
        if (f == null || f.getDeclaringClass() != event.getClass()) {
            f = findField(event.getClass(), RamblerDynamicConfig.SPACEBAR_LP_EVENT_ACTION_FIELD);
            cachedEvtActionField = f;
        }
        Object action = f.get(event);
        return action instanceof Enum<?> en ? en.name() : (action != null ? action.toString() : null);
    }

    private static Object readFirstKeyData(Object event) throws Exception {
        Field f = cachedEvtKeyDataField;
        if (f == null || f.getDeclaringClass() != event.getClass()) {
            f = findField(event.getClass(), RamblerDynamicConfig.OFFLINE_EVENT_KEYDATA_FIELD);
            cachedEvtKeyDataField = f;
        }
        Object arr = f.get(event);
        if (arr == null || !arr.getClass().isArray() || Array.getLength(arr) == 0) return null;
        return Array.get(arr, 0);
    }

    private static int readKeyCode(Object kd) throws Exception {
        Field f = cachedKdCodeField;
        if (f == null || f.getDeclaringClass() != kd.getClass()) {
            f = findField(kd.getClass(), RamblerDynamicConfig.OFFLINE_KEYDATA_CODE_FIELD);
            cachedKdCodeField = f;
        }
        return f.getInt(kd);
    }

    private static Object readKeyDataObj(Object kd) throws Exception {
        Field f = cachedKdDataField;
        if (f == null || f.getDeclaringClass() != kd.getClass()) {
            f = findField(kd.getClass(), RamblerDynamicConfig.SPACEBAR_LP_KEYDATA_DATA_FIELD);
            cachedKdDataField = f;
        }
        return f.get(kd);
    }

    private static Handles ensureHandles(Object ime) {
        Handles h = cachedHandles;
        if (h != null && h.imeClass == ime.getClass() && h.setComposing != null) return h;
        synchronized (RamblerRidmikImeRuntime.class) {
            if (cachedHandles != null && cachedHandles.imeClass == ime.getClass() && cachedHandles.setComposing != null) {
                return cachedHandles;
            }
            try {
                Handles built = new Handles(ime);
                cachedHandles = built;
                return built;
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {}
        }
        throw new NoSuchFieldException("Field " + name + " missing on " + cls.getName());
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {}
        }
        return null;
    }

    private static void clearBuffers() {
        romanBuf.setLength(0);
        fixedEngine.reset();
        activeCandidates = Collections.emptyList();
        activelyComposing = false;
        showingNextWords = false;
        justCommittedAutoSpace = false;
        justCommittedPunctAutoSpace = false;
    }

    private static void resetSession(boolean keepVariant) {
        clearBuffers();
        if (!keepVariant) activeVariant = "";
        activeIsPrime = true;
        activeSensitive = true;
        activeIncognito = false;
        selfMutating = false;
        lastSelfMutationUptimeMs = 0L;
        justInsertedDari = false;
        justInsertedComma = false;
        justCommittedAutoSpace = false;
        justCommittedPunctAutoSpace = false;
        prev2BanglaWord = null;
        lastCommittedBanglaWord = null;
    }

    static void resetForTesting() {
        resetSession(false);
        cachedHandles = null;
        cachedKbdTypeNameField = cachedEvtActionField = cachedEvtKeyDataField = cachedKdCodeField = cachedKdDataField = cachedCandDataField = cachedSelReasonEnumField = null;
        RamblerRidmikSettings.resetForTesting();
    }
}
