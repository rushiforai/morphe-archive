package com.akshaykadam.pixelboard.extension.rambler;

public final class GboardRamblerScriptFix {
    private static final java.lang.String ANUSVARA = "ং";
    private static final java.lang.String[][] CONSONANTS;
    static volatile java.util.Set<java.lang.String> ENGLISH = null;
    static final java.util.Map<java.lang.String, java.lang.String> EXCEPTIONS;
    static final java.util.Map<java.lang.String, java.lang.String> COLLISION_BANGLA = buildCollisionBangla();

    private static java.util.Map<java.lang.String, java.lang.String> buildCollisionBangla() {
        java.util.HashMap<java.lang.String, java.lang.String> m = new java.util.HashMap<>(192);
        java.lang.String[] kv = new java.lang.String[] {
            "age", "আগে", "take", "তাকে", "tar", "তার", "din", "দিন",
            "rate", "রাতে", "hate", "হাতে", "jane", "জানে", "bose", "বসে",
            "dine", "দিনে", "sore", "সরে", "bare", "বারে", "name", "নামে",
            "nite", "নিতে", "er", "এর", "ta", "টা", "tai", "তাই",
            "pore", "পরে", "mane", "মানে", "bole", "বলে", "kane", "কানে",
            "hole", "হলে", "pare", "পারে", "ache", "আছে", "kache", "কাছে",
            "ase", "আসে", "gelo", "গেল", "dilo", "দিল", "nilo", "নিল",
            "pelo", "পেল", "niche", "নিচে", "goto", "গত", "tate", "তাতে",
            "taka", "টাকা", "ek", "এক", "tin", "তিন", "char", "চার",
            "bar", "বার", "kal", "কাল", "rat", "রাত", "hat", "হাত",
            "mat", "মাঠ", "man", "মান", "nam", "নাম", "dam", "দাম",
            "kam", "কাম", "mon", "মন", "bon", "বন", "jon", "জন",
            "kon", "কোন", "dal", "ডাল", "jal", "জাল", "lal", "লাল",
            "mal", "মাল", "pal", "পাল", "sal", "সাল", "tal", "তাল",
            "bat", "বাত", "pat", "পাত", "sat", "সাত", "pan", "পান",
            "por", "পর", "tor", "তোর", "kobe", "কবে", "moto", "মতো",
            "ora", "ওরা", "era", "এরা", "oi", "ওই", "ei", "এই",
            "or", "ওর", "ja", "যা", "je", "যে", "ke", "কে",
            "ki", "কি", "na", "না", "se", "সে", "te", "তে",
            "re", "রে", "ra", "রা", "ar", "আর", "rag", "রাগ",
            "ore", "ওরে", "dash", "দশ", "baba", "বাবা", "mama", "মামা",
            "dada", "দাদা", "chacha", "চাচা", "kaka", "কাকা", "bhat", "ভাত",
            "ghat", "ঘাট", "path", "পথ", "rath", "রথ", "sath", "সাথ",
            "kor", "কর", "mor", "মর", "dor", "দর", "jor", "জোর",
            "hor", "হর", "gor", "গড়", "bor", "বড়", "sor", "সর",
            "nor", "নড়", "par", "পার", "mar", "মার", "har", "হার",
            "kar", "কার", "sar", "সার", "kom", "কম", "dom", "দম",
            "jom", "জম", "ban", "বান", "dan", "দান", "gan", "গান",
            "jan", "জান", "kan", "কান", "ran", "রান", "tan", "টান",
            "van", "ভ্যান", "chole", "চলে", "dole", "দলে", "jole", "জ্বলে",
            "kole", "কোলে", "mole", "মলে", "pole", "পলে", "khelo", "খেলো",
            "pane", "পানে", "tane", "টানে", "gane", "গানে", "dane", "দানে",
            "bache", "বাঁচে", "nache", "নাচে", "pase", "পাশে", "base", "বাসে",
            "mase", "মাসে", "ese", "এসে", "die", "দিয়ে", "nie", "নিয়ে",
            "mas", "মাস", "mash", "মাস", "ken", "কেন", "asi", "আসি",
            "ber", "বের", "dar", "দার", "dei", "দেই", "doi", "দই",
            "hai", "হায়", "kara", "কারা", "mana", "মানা", "mere", "মেরে",
            "pete", "পেতে", "sara", "সারা", "ses", "শেষ", "soho", "সহ",
            "uni", "উনি", "val", "ভালো", "fire", "ফিরে", "sale", "সালে",
            "jay", "যায়", "hay", "হয়"
        };
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(kv[i], kv[i + 1]);
        }
        return java.util.Collections.unmodifiableMap(m);
    }

    private static final java.util.HashSet<java.lang.String> FORCE_BANGLA = new java.util.HashSet<>(java.util.Arrays.asList("aj", "na", "to", "re", "ta", "te", "ke", "je", "se", "bo", "lo", "ami", "ki", "bangladesh", "dhaka", "boi", "ek", "de", "dei"));
    private static final java.lang.String HASANTA = "্";
    private static final java.util.HashSet<java.lang.String> JHA_WORDS;
    private static final java.util.HashSet<java.lang.String> JOIN_PAIRS;
    static final java.util.HashSet<java.lang.String> KEEP_TOKENS;
    private static final java.lang.String O_KAR = "ো";
    private static final java.lang.String[][] PHRASE_JOINS;
    private static final java.lang.String TAG = "RamblerScriptFix";
    static final java.util.regex.Pattern URL_SPAN;
    private static final java.lang.String[][] VOWELS;
    public static int jvmLayoutKind;
    private static volatile java.lang.String activeGboardLocale;
    private static volatile java.lang.String activeGboardLayout;
    private static volatile java.lang.String lastVoiceEngine;

    public static void setActiveGboardLocale(java.lang.String localeTag) {
        setActiveGboardKeyboard(localeTag, null);
    }

    /**
     * Records the active Gboard keyboard language tag (e.g. {@code bn-BD}, {@code bn-XU},
     * {@code bn-XA}, {@code en-US}) and layout descriptor (e.g. {@code ime_bengali_bangladesh},
     * {@code ime_bengali_india_transliteration}, {@code qwerty}) and immediately syncs the
     * on-device Rambler Lite LLM prompt policy.
     */
    public static void setActiveGboardKeyboard(java.lang.String localeTag, java.lang.String layoutDescriptor) {
        activeGboardLocale = (localeTag == null || localeTag.trim().isEmpty())
                ? null
                : localeTag.trim();
        activeGboardLayout = (layoutDescriptor == null || layoutDescriptor.trim().isEmpty())
                ? null
                : layoutDescriptor.trim();
        syncLiteRuntimeMode();
    }

    private static void syncLiteRuntimeMode() {
        try {
            int k = classifyActiveKeyboard(activeGboardLocale, activeGboardLayout);
            if (k == 1) {
                com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime
                        .setActiveKeyboardMode(
                                com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime.ActiveKeyboardMode.ALL_BANGLA);
            } else if (k == 2) {
                com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime
                        .setActiveKeyboardMode(
                                com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime.ActiveKeyboardMode.MIXED_BN_EN);
            } else if (k == 3) {
                com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime
                        .setActiveKeyboardMode(
                                com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime.ActiveKeyboardMode.ENGLISH_LATIN);
            } else {
                com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime
                        .setActiveKeyboardMode(
                                com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime.ActiveKeyboardMode.UNSET);
            }
        } catch (java.lang.Throwable ignored) {
        }
    }

    /**
     * Classifies Gboard's active keyboard into the 3 Rambler Bangla dictation modes:
     * <ul>
     *   <li>{@code 1} — All Bangla ({@code bn-BD} / {@code bn-IN} / {@code bn-Beng} native layout)</li>
     *   <li>{@code 2} — Mixed Bangla + English ({@code bn-XU} or {@code abc -> বাংলা} transliteration/phonetic layout)</li>
     *   <li>{@code 3} — All English / Phonetic Latin ({@code en*}, {@code bn-XA}, {@code bn-Latn}, or other Latin layouts)</li>
     *   <li>{@code 0} — Unknown (fall back to subtype inspection)</li>
     * </ul>
     */
    public static int classifyActiveKeyboard(java.lang.String localeTag, java.lang.String layoutDescriptor) {
        java.lang.String loc = localeTag == null ? "" : localeTag.trim().toLowerCase(java.util.Locale.US).replace('_', '-');
        java.lang.String lay = layoutDescriptor == null ? "" : layoutDescriptor.trim().toLowerCase(java.util.Locale.US);
        if (loc.isEmpty() && lay.isEmpty()) {
            return 0;
        }
        // Explicit Latin Bangla (Gboard 18.5.4 uses bn-XA / ime_bengali_latin or bn-Latn)
        if (loc.equals("bn-xa") || loc.startsWith("bn-xa-")
                || loc.contains("-latn")
                || lay.contains("bengali_latin") || lay.contains("bangla_latin")) {
            return 3;
        }
        // Explicit Bangla transliteration / abc -> বাংলা (Gboard 18.5.4 uses bn-XU / ime_bengali_*_transliteration)
        if (loc.equals("bn-xu") || loc.startsWith("bn-xu-")
                || lay.contains("transliteration")
                || lay.contains("translit")
                || lay.contains("phonetic")) {
            return 2;
        }
        // Native Bangla layout (bn-BD, bn-IN, bn-Beng) vs qwerty variant on bn*
        if (loc.startsWith("bn") || lay.contains("bengali") || lay.contains("bangla")) {
            if (lay.equals("qwerty") || lay.contains("|qwerty") || lay.contains("qwerty|")) {
                return 2;
            }
            return 1;
        }
        // English or any non-Bengali layout -> pure English / phonetic Latin (unless legacy opt-in pair toggle is ON)
        if (loc.startsWith("en")) {
            return com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLayoutPair.adjust(3, loc, loc);
        }
        return 3;
    }

    public static boolean hasExplicitActiveKeyboard() {
        return (activeGboardLocale != null && !activeGboardLocale.isEmpty())
                || (activeGboardLayout != null && !activeGboardLayout.isEmpty());
    }

    public static java.lang.String activeModeSummary() {
        int k = currentLayout3();
        java.lang.String mode = (k == 1) ? "All Bangla (বাংলা)"
                : (k == 2) ? "Mixed Bangla + English (abc → বাংলা)"
                : "English / Phonetic Latin";
        java.lang.String loc = activeGboardLocale == null ? "auto" : activeGboardLocale;
        java.lang.String lay = activeGboardLayout == null ? "" : (" / " + activeGboardLayout);
        return mode + " [" + loc + lay + "]";
    }

    /**
     * Returns a live formatted engine metrics summary (lexicon count, LM vocab/bigrams/
     * skip-bigrams/trigrams, loan table count, banglish count) without blocking the caller.
     */
    public static java.lang.String activeEngineMetricsSummary() {
        try {
            preloadAllEnginesQuietAsync();
        } catch (java.lang.Throwable ignored) {
        }
        int lexLoaded = GboardRamblerBanglaLexicon.loadedValidWordCount();
        java.lang.String lexPart = lexLoaded >= 0
                ? java.lang.String.format(java.util.Locale.US, "%,d", lexLoaded)
                : ("loading (" + java.lang.String.format(java.util.Locale.US, "%,d", GboardRamblerBanglaLexiconData.VALID_COUNT) + ")");

        java.lang.String lmPart = java.lang.String.format(
                java.util.Locale.US,
                "%,d vocab / %,d bigrams / %,d skip / %,d trigrams / %,d merges%s",
                GboardRamblerBanglaLM.vocabCount(),
                GboardRamblerBanglaLM.bigramCount(),
                GboardRamblerBanglaLM.skipBigramCount(),
                GboardRamblerBanglaLM.trigramCount(),
                GboardRamblerBanglaLM.mergeCount(),
                GboardRamblerBanglaLM.isLoaded() ? "" : " (loading…)");

        int loanLoaded = GboardRamblerLoanSpell.loadedLoanTableSize();
        int curatedLoans = GboardRamblerLoanSpell.curatedLoanCount();
        java.lang.String loanPart = loanLoaded >= 0
                ? java.lang.String.format(java.util.Locale.US, "%,d (+%d curated)", loanLoaded, curatedLoans)
                : java.lang.String.format(java.util.Locale.US, "loading… (+%d curated)", curatedLoans);

        int banglishLoaded = GboardRamblerLoanSpell.loadedBanglishTableSize();
        java.lang.String banglishPart = banglishLoaded >= 0
                ? java.lang.String.format(java.util.Locale.US, "%,d", banglishLoaded)
                : "loading…";

        java.lang.String mlPart = "RBLR:"
                + (GboardRamblerLoanRepair.isLoaded()
                        ? java.lang.String.format(java.util.Locale.US, "%,d", GboardRamblerLoanRepair.entryCount())
                        : "lazy")
                + " · CS-CRF:" + (GboardRamblerCodeSwitchModel.isLoaded() ? "ready" : "lazy")
                + " · Punct:" + (GboardRamblerPunctuation.isLoaded() ? "ready" : "lazy");

        return "Lexicon: " + lexPart
                + " · LM: " + lmPart
                + " · Loans: " + loanPart
                + " · Banglish: " + banglishPart
                + " · " + mlPart;
    }

    static int classifyLayout3(java.lang.String str, java.lang.String str2, int i) {
        if ((str == null ? "" : str.toLowerCase(java.util.Locale.US)).startsWith("bn")) {
            return ((str2 == null ? "" : str2.toLowerCase(java.util.Locale.US)).startsWith("en") || i == -486158728) ? 2 : 1;
        }
        return 3;
    }

    static java.lang.String convertToken(java.lang.String str, java.lang.String str2) {
        return convertToken(str, str2, null, null);
    }

    static java.lang.String convertToken(
            java.lang.String str,
            java.lang.String str2,
            java.lang.String prevBn,
            java.lang.String nextBn) {
        return com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.token(str, str2, prevBn, nextBn);
    }

    static java.lang.String convertTokenLoan(java.lang.String str, java.lang.String str2) {
        java.lang.String voice2 = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.voice2(str, str2);
        if (voice2 != null) {
            return voice2;
        }
        if (GboardRamblerEnglishG2P.isEnglishOrInflected(str2, ENGLISH)
                || GboardRamblerEnglishG2P.looksLikeEnglishMorphology(str2)) {
            java.lang.String g2p = GboardRamblerEnglishG2P.transliterate(str2, ENGLISH);
            if (g2p != null && !g2p.isEmpty()) {
                return g2p;
            }
        }
        return convertToken(str, str2);
    }

    public static java.lang.String processVoice(java.lang.String str) {
        return processVoice(null, str);
    }

    public static java.lang.String processVoice(android.content.Context ctx, java.lang.String str) {
        com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.enterVoice();
        try {
            return com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.exitText(
                    str, process(str, null, true, ctx));
        } finally {
            com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.exitVoice();
        }
    }

    /**
     * Pure, 100% side-effect-free voice pipeline trace for the Playground and diagnostics UI.
     * Never increments counters, never bumps diag metrics, and never mutates global layout state.
     */
    public static dev.abotmaker.ramblerenhancements.RamblerTextPipeline.PipelineTrace traceVoice(
            java.lang.String input, int forcedLayout3, boolean banglaDigits) {
        return traceVoice(
                input,
                forcedLayout3,
                banglaDigits,
                GboardRamblerScriptFixSettings.isBanglaItnEnabled(),
                GboardRamblerScriptFixSettings.isAutoPunctuationEnabled(),
                GboardRamblerScriptFixSettings.getAutoPunctuationMode());
    }

    /**
     * Pure, 100% side-effect-free voice pipeline trace with explicit ITN and Auto-Punctuation toggles.
     */
    public static dev.abotmaker.ramblerenhancements.RamblerTextPipeline.PipelineTrace traceVoice(
            java.lang.String input,
            int forcedLayout3,
            boolean banglaDigits,
            boolean banglaItnEnabled,
            boolean autoPunctEnabled,
            java.lang.String autoPunctMode) {
        long totalStartNs = java.lang.System.nanoTime();
        java.lang.String raw = input == null ? "" : input;
        java.util.ArrayList<dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep> steps =
                new java.util.ArrayList<>();
        int layout = (forcedLayout3 >= 1 && forcedLayout3 <= 3) ? forcedLayout3 : currentLayout3();
        java.lang.String layoutLabel = (layout == 1)
                ? ("All Bangla (বাংলা)" + (banglaDigits ? " · ০-৯" : " · 0-9"))
                : (layout == 2) ? "Mixed Bangla + English (abc → বাংলা)"
                : "English / Phonetic Latin";

        if (raw.isEmpty() || layout == 3) {
            steps.add(new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep(
                    "Keyboard Mode", raw, raw,
                    layout == 3 ? (layoutLabel + " (pass-through)") : (layoutLabel + " (empty)"),
                    false, (java.lang.System.nanoTime() - totalStartNs) / 1000L));
            return new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.PipelineTrace(
                    raw, raw, "", (java.lang.System.nanoTime() - totalStartNs) / 1000L, 0, steps);
        }

        boolean prevSuppress = GboardRamblerScriptFixSettings.isSuppressingSideEffects();
        GboardRamblerScriptFixSettings.setSuppressSideEffectsForCurrentThread(true);
        GboardRamblerLoanSpell.enterVoice();
        try {
            boolean banglaOnly = (layout == 1);
            boolean voiceMultilingual = (layout == 2);
            java.lang.String curr = raw;

            steps.add(new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep(
                    "Keyboard Mode", raw, raw, layoutLabel, false, 0L));

            boolean hasLatin = containsLatin(curr);
            if (hasLatin && ensureDictionary() > 0) {
                long t0 = java.lang.System.nanoTime();
                java.lang.String pre = curr;
                curr = joinSplitPhrases(curr);
                boolean cliticExpanded = false;
                if (banglaOnly) {
                    java.lang.String afterClitic = expandBanglaNumericClitics(curr);
                    cliticExpanded = !afterClitic.equals(curr);
                    curr = afterClitic;
                }
                steps.add(new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep(
                        "Phrase Join & Numeric Clitics", pre, curr,
                        cliticExpanded ? "Expanded Bangla numeric clitics" : (curr.equals(pre) ? "Unchanged" : "Joined split phrase"),
                        !curr.equals(pre), (java.lang.System.nanoTime() - t0) / 1000L));

                long tConv = java.lang.System.nanoTime();
                java.lang.String beforeConv = curr;
                if (voiceMultilingual) {
                    curr = GboardRamblerSegmentLock.process(curr);
                    steps.add(new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep(
                            "Mixed SegmentLock", beforeConv, curr,
                            curr.equals(beforeConv) ? "English/protected kept" : "Converted Bangla spans",
                            !curr.equals(beforeConv), (java.lang.System.nanoTime() - tConv) / 1000L));
                } else {
                    LatinPassResult pass = convertLatinTokens(curr, true, true);
                    if (pass.convertedCount > 0) {
                        curr = pass.output;
                    } else if (!cliticExpanded) {
                        curr = raw;
                    }
                    steps.add(new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep(
                            "Script & Loanword Conversion", beforeConv, curr,
                            pass.convertedCount > 0 ? ("Converted " + pass.convertedCount + " token(s)") : "No Latin converted",
                            !curr.equals(beforeConv), (java.lang.System.nanoTime() - tConv) / 1000L));
                }
            }

            if (containsBengali(curr)) {
                long tNorm = java.lang.System.nanoTime();
                java.lang.String beforeNorm = curr;
                curr = GboardRamblerBanglaNormalizer.normalizeInternal(curr, banglaOnly, false);
                steps.add(new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep(
                        "Orthography & Context LM", beforeNorm, curr,
                        curr.equals(beforeNorm) ? "Clean" : "Repaired spelling / LM context",
                        !curr.equals(beforeNorm), (java.lang.System.nanoTime() - tNorm) / 1000L));

                long tItn = java.lang.System.nanoTime();
                java.lang.String beforeItn = curr;
                if (banglaItnEnabled) {
                    curr = GboardRamblerBanglaITN.normalize(curr, banglaOnly && banglaDigits);
                }
                steps.add(new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep(
                        "Bangla ITN", beforeItn, curr,
                        !banglaItnEnabled ? "Disabled" : (curr.equals(beforeItn) ? "No spoken currency/time/OTP" : "Normalized spoken numbers"),
                        !curr.equals(beforeItn), (java.lang.System.nanoTime() - tItn) / 1000L));
            }

            if (banglaOnly && banglaDigits && containsAsciiDigit(curr)) {
                long tDig = java.lang.System.nanoTime();
                java.lang.String beforeDig = curr;
                curr = convertAsciiDigitsToBengali(curr);
                if (curr.indexOf('.') >= 0) {
                    curr = GboardRamblerBanglaNormalizer.normalizeSentencePeriodsToDari(curr);
                }
                steps.add(new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep(
                        "Bengali Numerals & Dari", beforeDig, curr,
                        curr.equals(beforeDig) ? "Protected spans kept ASCII" : "Converted digits to ০-৯",
                        !curr.equals(beforeDig), (java.lang.System.nanoTime() - tDig) / 1000L));
            }

            if (containsBengali(curr)) {
                long tPunct = java.lang.System.nanoTime();
                java.lang.String beforePunct = curr;
                java.lang.String mode = GboardRamblerScriptFixSettings.normalizeAutoPunctuationMode(autoPunctMode);
                boolean punctActive = autoPunctEnabled && !GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(mode);
                if (punctActive) {
                    curr = GboardRamblerBanglaNormalizer.runAutoPunctuationUnchecked(curr, mode);
                    if (curr.indexOf('.') >= 0) {
                        curr = GboardRamblerBanglaNormalizer.normalizeSentencePeriodsToDari(curr);
                    }
                }
                steps.add(new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep(
                        "Auto-Punctuation", beforePunct, curr,
                        !punctActive
                                ? "Off"
                                : (curr.equals(beforePunct) ? ("Mode: " + mode + " (unchanged)") : ("Mode: " + mode + " (applied)")),
                        !curr.equals(beforePunct), (java.lang.System.nanoTime() - tPunct) / 1000L));
            }

            long tExit = java.lang.System.nanoTime();
            java.lang.String beforeExit = curr;
            curr = GboardRamblerLoanSpell.exitText(raw, curr);
            if (curr == null) {
                curr = beforeExit;
            }
            if (!curr.equals(beforeExit)) {
                steps.add(new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep(
                        "NFC & Tag Restore", beforeExit, curr,
                        "Restored NFC / #tags / @handles", true,
                        (java.lang.System.nanoTime() - tExit) / 1000L));
            }

            long totalUs = (java.lang.System.nanoTime() - totalStartNs) / 1000L;
            return new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.PipelineTrace(
                    raw, curr, "", totalUs, 0, steps);
        } catch (java.lang.Throwable err) {
            long totalUs = (java.lang.System.nanoTime() - totalStartNs) / 1000L;
            steps.add(new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep(
                    "Voice Pipeline Error", raw, raw, err.getClass().getSimpleName(), false, totalUs));
            return new dev.abotmaker.ramblerenhancements.RamblerTextPipeline.PipelineTrace(
                    raw, raw, "", totalUs, 0, steps);
        } finally {
            GboardRamblerLoanSpell.exitVoice();
            GboardRamblerScriptFixSettings.setSuppressSideEffectsForCurrentThread(prevSuppress);
        }
    }

    static {
        java.util.HashMap<java.lang.String, java.lang.String> hashMap = new java.util.HashMap<>();
        EXCEPTIONS = hashMap;
        hashMap.put("bhalo", "ভালো");
        hashMap.put("valo", "ভালো");
        hashMap.put("bhale", "ভালো");
        hashMap.put("vale", "ভালো");
        hashMap.put("bhaloi", "ভালোই");
        hashMap.put("valoi", "ভালোই");
        hashMap.put("bhalobhabe", "ভালোভাবে");
        hashMap.put("bhalovabe", "ভালোভাবে");
        hashMap.put("valobhabe", "ভালোভাবে");
        hashMap.put("valovabe", "ভালোভাবে");
        hashMap.put("bohalo", "ভালো");
        hashMap.put("bhasha", "ভাষা");
        hashMap.put("bhalobasha", "ভালোবাসা");
        hashMap.put("valobasha", "ভালোবাসা");
        hashMap.put("bhalobashi", "ভালোবাসি");
        hashMap.put("valobashi", "ভালোবাসি");
        hashMap.put("bojho", "বোঝো");
        hashMap.put("bojha", "বোঝা");
        hashMap.put("bujha", "বোঝা");
        hashMap.put("buja", "বোঝা");
        hashMap.put("buza", "বোঝা");
        hashMap.put("bujhe", "বুঝে");
        hashMap.put("buje", "বুঝে");
        hashMap.put("buze", "বুঝে");
        hashMap.put("buzhe", "বুঝে");
        hashMap.put("bujhi", "বুঝি");
        hashMap.put("buji", "বুঝি");
        hashMap.put("buzi", "বুঝি");
        hashMap.put("buzhi", "বুঝি");
        hashMap.put("bujhte", "বুঝতে");
        hashMap.put("bujte", "বুঝতে");
        hashMap.put("buzte", "বুঝতে");
        hashMap.put("buzhte", "বুঝতে");
        hashMap.put("bujhlam", "বুঝলাম");
        hashMap.put("bujlam", "বুঝলাম");
        hashMap.put("buzlam", "বুঝলাম");
        hashMap.put("bujhbe", "বুঝবে");
        hashMap.put("bujbe", "বুঝবে");
        hashMap.put("buzbe", "বুঝবে");
        hashMap.put("bujhbo", "বুঝব");
        hashMap.put("bujbo", "বুঝব");
        hashMap.put("buzbo", "বুঝব");
        hashMap.put("bujhche", "বুঝছে");
        hashMap.put("bujche", "বুঝছে");
        hashMap.put("buzche", "বুঝছে");
        hashMap.put("bujhtese", "বুঝতেছে");
        hashMap.put("bujtese", "বুঝতেছে");
        hashMap.put("buztese", "বুঝতেছে");
        hashMap.put("bujhen", "বুঝেন");
        hashMap.put("bujen", "বুঝেন");
        hashMap.put("buzen", "বুঝেন");
        hashMap.put("bujhechi", "বুঝেছি");
        hashMap.put("bujechi", "বুঝেছি");
        hashMap.put("bujheche", "বুঝেছে");
        hashMap.put("bujeche", "বুঝেছে");
        hashMap.put("bhor", "ভোর");
        hashMap.put("shob", "সব");
        hashMap.put("sob", "সব");
        hashMap.put("shobi", "সবই");
        hashMap.put("sobi", "সবই");
        hashMap.put("shobai", "সবাই");
        hashMap.put("sobai", "সবাই");
        hashMap.put("shobar", "সবার");
        hashMap.put("sobar", "সবার");
        hashMap.put("shobkichu", "সবকিছু");
        hashMap.put("sobkichu", "সবকিছু");
        hashMap.put("shobkisu", "সবকিছু");
        hashMap.put("sobkisu", "সবকিছু");
        hashMap.put("shobkichui", "সবকিছুই");
        hashMap.put("sobkichui", "সবকিছুই");
        hashMap.put("shobsomoy", "সবসময়");
        hashMap.put("shobshomoy", "সবসময়");
        hashMap.put("sobsomoy", "সবসময়");
        hashMap.put("shobcheye", "সবচেয়ে");
        hashMap.put("sobcheye", "সবচেয়ে");
        hashMap.put("shobgulo", "সবগুলো");
        hashMap.put("sobgulo", "সবগুলো");
        hashMap.put("shobta", "সবটা");
        hashMap.put("sobta", "সবটা");
        hashMap.put("shundor", "সুন্দর");
        hashMap.put("sundor", "সুন্দর");
        hashMap.put("shundorbhabe", "সুন্দরভাবে");
        hashMap.put("sundorbhabe", "সুন্দরভাবে");
        hashMap.put("shundorvabe", "সুন্দরভাবে");
        hashMap.put("sundorvabe", "সুন্দরভাবে");
        hashMap.put("shomoy", "সময়");
        hashMap.put("somoy", "সময়");
        hashMap.put("hoitese", "হচ্ছে");
        hashMap.put("hoiteche", "হচ্ছে");
        hashMap.put("hocche", "হচ্ছে");
        hashMap.put("hoitesilo", "হচ্ছিল");
        hashMap.put("kortese", "করতেছে");
        hashMap.put("boltese", "বলতেছে");
        hashMap.put("likhtese", "লিখতেছে");
        hashMap.put("bananta", "বানানটা");
        hashMap.put("shomoye", "সময়ে");
        hashMap.put("shathe", "সাথে");
        hashMap.put("sathe", "সাথে");
        hashMap.put("shomossa", "সমস্যা");
        hashMap.put("somossa", "সমস্যা");
        hashMap.put("shomosya", "সমস্যা");
        hashMap.put("shomadhan", "সমাধান");
        hashMap.put("somadhan", "সমাধান");
        hashMap.put("shombhob", "সম্ভব");
        hashMap.put("sombhob", "সম্ভব");
        hashMap.put("shohoj", "সহজ");
        hashMap.put("sohoj", "সহজ");
        hashMap.put("shohoje", "সহজে");
        hashMap.put("shompurno", "সম্পূর্ণ");
        hashMap.put("sompurno", "সম্পূর্ণ");
        hashMap.put("shomporke", "সম্পর্কে");
        hashMap.put("somporke", "সম্পর্কে");
        hashMap.put("shorasori", "সরাসরি");
        hashMap.put("sorasori", "সরাসরি");
        hashMap.put("shorkar", "সরকার");
        hashMap.put("sorkar", "সরকার");
        hashMap.put("shadharon", "সাধারণ");
        hashMap.put("sadharon", "সাধারণ");
        hashMap.put("shothik", "সঠিক");
        hashMap.put("sothik", "সঠিক");
        hashMap.put("shudhu", "শুধু");
        hashMap.put("sudhu", "শুধু");
        hashMap.put("shobdo", "শব্দ");
        hashMap.put("shotto", "সত্য");
        hashMap.put("shotti", "সত্যি");
        hashMap.put("sotti", "সত্যি");
        hashMap.put("boi", "বই");
        hashMap.put("koi", "কই");
        hashMap.put("brishti", "বৃষ্টি");
        hashMap.put("bristi", "বৃষ্টি");
        hashMap.put("sristi", "সৃষ্টি");
        hashMap.put("shesh", "শেষ");
        hashMap.put("shono", "শোনো");
        hashMap.put("shonen", "শোনেন");
        hashMap.put("ashi", "আসি");
        hashMap.put("ashe", "আসে");
        hashMap.put("ashbe", "আসবে");
        hashMap.put("asho", "আসো");
        hashMap.put("aslo", "আসলো");
        hashMap.put("asole", "আসলে");
        hashMap.put("asol", "আসল");
        hashMap.put("ashun", "আসুন");
        hashMap.put("basha", "বাসা");
        hashMap.put("borsha", "বর্ষা");
        hashMap.put("tomake", "তোমাকে");
        hashMap.put("tomar", "তোমার");
        hashMap.put("tomay", "তোমায়");
        hashMap.put("tomader", "তোমাদের");
        hashMap.put("kono", "কোনো");
        hashMap.put("boro", "বড়ো");
        hashMap.put("chhoto", "ছোট");
        hashMap.put("choto", "ছোট");
        hashMap.put("koto", "কত");
        hashMap.put("joto", "যত");
        hashMap.put("toto", "তত");
        hashMap.put("oto", "অত");
        hashMap.put("shoto", "শত");
        hashMap.put("mota", "মোটা");
        hashMap.put("howa", "হওয়া");
        hashMap.put("kew", "কেউ");
        hashMap.put("keu", "কেউ");
        hashMap.put("kothao", "কোথাও");
        hashMap.put("kothay", "কোথায়");
        hashMap.put("jodi", "যদি");
        hashMap.put("shokal", "সকাল");
        hashMap.put("shokale", "সকালে");
        hashMap.put("jinish", "জিনিস");
        hashMap.put("ekta", "একটা");
        hashMap.put("ekti", "একটি");
        hashMap.put("ektu", "একটু");
        hashMap.put("korchi", "করছি");
        hashMap.put("korchhe", "করছে");
        hashMap.put("korchho", "করছ");
        hashMap.put("korchhish", "করছিস");
        hashMap.put("korchhilam", "করছিলাম");
        hashMap.put("roj", "রোজ");
        hashMap.put("aschi", "আসছি");
        hashMap.put("porche", "পড়ছে");
        hashMap.put("jabo", "যাব");
        hashMap.put("jak", "যাক");
        hashMap.put("jakh", "যাক");
        hashMap.put("dekha", "দেখা");
        hashMap.put("jawa", "যাওয়া");
        hashMap.put("jawar", "যাওয়ার");
        hashMap.put("jeno", "যেন");
        hashMap.put("jora", "জোড়া");
        hashMap.put("jor", "জোর");
        hashMap.put("jore", "জোরে");
        hashMap.put("jog", "যোগ");
        hashMap.put("jogajog", "যোগাযোগ");
        hashMap.put("jonno", "জন্য");
        hashMap.put("jonne", "জন্য");
        hashMap.put("jothesto", "যথেষ্ট");
        hashMap.put("jagah", "জাগা");
        hashMap.put("jatiyo", "জাতীয়");
        hashMap.put("soja", "সোজা");
        hashMap.put("sojha", "সোজা");
        hashMap.put("khoj", "খোঁজ");
        hashMap.put("khoje", "খোঁজে");
        hashMap.put("khojar", "খোঁজার");
        hashMap.put("khojo", "খোঁজো");
        hashMap.put("khojen", "খোঁজেন");
        hashMap.put("roja", "রোজা");
        hashMap.put("rojar", "রোজার");
        hashMap.put("pathao", "পাঠাও");
        hashMap.put("patha", "পাঠা");
        hashMap.put("pathai", "পাঠাই");
        hashMap.put("pathay", "পাঠায়");
        hashMap.put("pathiye", "পাঠিয়ে");
        hashMap.put("pathan", "পাঠান");
        hashMap.put("pathano", "পাঠানো");
        hashMap.put("pathanor", "পাঠানোর");
        hashMap.put("pathabe", "পাঠাবে");
        hashMap.put("pathaben", "পাঠাবেন");
        hashMap.put("pathacchi", "পাঠাচ্ছি");
        hashMap.put("pathacchhe", "পাঠাচ্ছে");
        hashMap.put("pathachhi", "পাঠাচ্ছি");
        hashMap.put("pathalam", "পাঠালাম");
        hashMap.put("pathalo", "পাঠালো");
        hashMap.put("pathalen", "পাঠালেন");
        hashMap.put("pathale", "পাঠালে");
        hashMap.put("pathali", "পাঠালি");
        hashMap.put("pathiechi", "পাঠিয়েছি");
        hashMap.put("thik", "ঠিক");
        hashMap.put("thikana", "ঠিকানা");
        hashMap.put("thanda", "ঠান্ডা");
        hashMap.put("thikthak", "ঠিকঠাক");
        hashMap.put("thikmoto", "ঠিকমতো");
        hashMap.put("byapar", "ব্যাপার");
        hashMap.put("bapar", "ব্যাপার");
        hashMap.put("fatafati", "ফাটাফাটি");
        hashMap.put("fotafati", "ফাটাফাটি");
        hashMap.put("soboi", "সবই");
        hashMap.put("shoboi", "সবই");
        hashMap.put("abostha", "অবস্থা");
        hashMap.put("obostha", "অবস্থা");
        hashMap.put("ekdam", "একদম");
        hashMap.put("beshirbhag", "বেশিরভাগ");
        hashMap.put("beshibhag", "বেশিরভাগ");
        hashMap.put("likhtesi", "লিখতেছি");
        hashMap.put("likhtechi", "লিখতেছি");
        hashMap.put("boltesi", "বলতেছি");
        hashMap.put("kortesi", "করতেছি");
        hashMap.put("kalke", "কালকে");
        hashMap.put("kintu", "কিন্তু");
        hashMap.put("monta", "মনটা");
        hashMap.put("taratari", "তাড়াতাড়ি");
        hashMap.put("dhonnobad", "ধন্যবাদ");
        hashMap.put("eita", "এটা");
        hashMap.put("eitar", "এটার");
        hashMap.put("oita", "ওটা");
        hashMap.put("seita", "সেটা");
        hashMap.put("tajmahal", "তাজমহল");
        hashMap.put("ashbo", "আসবো");
        hashMap.put("asbo", "আসবো");
        hashMap.put("asbe", "আসবে");
        hashMap.put("asben", "আসবেন");
        hashMap.put("aste", "আসতে");
        hashMap.put("asun", "আসুন");
        hashMap.put("asen", "আসেন");
        hashMap.put("asi", "আসি");
        hashMap.put("aso", "আসো");
        hashMap.put("aslam", "আসলাম");
        hashMap.put("ache", "আছে");
        hashMap.put("achhe", "আছে");
        hashMap.put("achi", "আছি");
        hashMap.put("chhele", "ছেলে");
        hashMap.put("chheler", "ছেলের");
        hashMap.put("chhara", "ছাড়া");
        hashMap.put("chhilo", "ছিল");
        hashMap.put("chilo", "ছিল");
        hashMap.put("chilam", "ছিলাম");
        hashMap.put("chilen", "ছিলেন");
        hashMap.put("chile", "ছিলে");
        hashMap.put("diyeche", "দিয়েছে");
        hashMap.put("diyechi", "দিয়েছি");
        hashMap.put("nieche", "নিয়েছে");
        hashMap.put("niechi", "নিয়েছি");
        hashMap.put("giyeche", "গিয়েছে");
        hashMap.put("giyechi", "গিয়েছি");
        hashMap.put("hoyeche", "হয়েছে");
        hashMap.put("hoyechi", "হয়েছি");
        hashMap.put("lagche", "লাগছে");
        hashMap.put("lagchhe", "লাগছে");
        hashMap.put("lagchi", "লাগছি");
        hashMap.put("legeche", "লেগেছে");
        hashMap.put("legechi", "লেগেছি");
        hashMap.put("dhaka", "ঢাকা");
        hashMap.put("dhakar", "ঢাকার");
        hashMap.put("dhakay", "ঢাকায়");
        hashMap.put("office", "অফিস");
        hashMap.put("maja", "মজা");
        hashMap.put("majar", "মজার");
        hashMap.put("moja", "মজা");
        hashMap.put("mojar", "মজার");
        hashMap.put("bolchi", "বলছি");
        hashMap.put("bolche", "বলছে");
        hashMap.put("bolchhe", "বলছে");
        hashMap.put("sunchi", "শুনছি");
        hashMap.put("sunche", "শুনছে");
        hashMap.put("khachi", "খাচ্ছি");
        hashMap.put("khache", "খাচ্ছে");
        hashMap.put("pachi", "পাচ্ছি");
        hashMap.put("pache", "পাচ্ছে");
        hashMap.put("dekhchi", "দেখছি");
        hashMap.put("dekhche", "দেখছে");
        hashMap.put("hoche", "হচ্ছে");
        hashMap.put("hochhe", "হচ্ছে");
        hashMap.put("hochhi", "হচ্ছি");
        hashMap.put("uthchi", "উঠছি");
        hashMap.put("uthche", "উঠছে");
        hashMap.put("ghumachi", "ঘুমাচ্ছি");
        hashMap.put("ghumache", "ঘুমাচ্ছে");
        hashMap.put("keyboard", "কিবোর্ড");
        hashMap.put("now", "নাও");
        hashMap.put("kisu", "কিছু");
        hashMap.put("kichu", "কিছু");
        hashMap.put("kichui", "কিছুই");
        hashMap.put("kisui", "কিছুই");
        hashMap.put("okkhor", "অক্ষর");
        hashMap.put("asce", "আসছে");
        hashMap.put("asche", "আসছে");
        hashMap.put("purota", "পুরোটা");
        hashMap.put("purotai", "পুরোটাই");
        hashMap.put("purata", "পুরাটা");
        hashMap.put("puratai", "পুরাটাই");
        hashMap.put("jache", "যাচ্ছে");
        hashMap.put("jachhe", "যাচ্ছে");
        hashMap.put("supposed", "সাপোজড");
        hashMap.put("typing", "টাইপিং");
        hashMap.put("tokhon", "তখন");
        hashMap.put("ekhon", "এখন");
        hashMap.put("ekhoni", "এখনই");
        hashMap.put("ekdom", "একদম");
        hashMap.put("ekdomi", "একদমই");
        hashMap.put("deya", "দেওয়া");
        hashMap.put("dewa", "দেওয়া");
        hashMap.put("neya", "নেওয়া");
        hashMap.put("newa", "নেওয়া");
        hashMap.put("bhabe", "ভাবে");
        hashMap.put("vabe", "ভাবে");
        hashMap.put("kivabe", "কীভাবে");
        hashMap.put("kibhabe", "কীভাবে");
        hashMap.put("evabe", "এভাবে");
        hashMap.put("ebhabe", "এভাবে");
        hashMap.put("likhte", "লিখতে");
        hashMap.put("dekhte", "দেখতে");
        hashMap.put("ebong", "এবং");
        hashMap.put("tahole", "তাহলে");
        hashMap.put("karon", "কারণ");
        hashMap.put("banglate", "বাংলাতে");
        hashMap.put("banglay", "বাংলায়");
        hashMap.put("saler", "সালের");
        hashMap.put("shaler", "সালের");
        hashMap.put("colabe", "কোল্যাবে");
        hashMap.put("moto", "মতো");
        hashMap.put("kobe", "কবে");
        hashMap.put("tor", "তোর");
        hashMap.put("tate", "তাতে");
        hashMap.put("ashte", "আস্তে");
        hashMap.put("bolsi", "বলছি");
        hashMap.put("jani", "জানি");
        hashMap.put("korsi", "করছি");
        hashMap.put("khaisi", "খাইছি");
        hashMap.put("gesi", "গেছি");
        hashMap.put("disi", "দিছি");
        hashMap.put("nisi", "নিছি");
        hashMap.put("dekhsi", "দেখছি");
        hashMap.put("parsi", "পারছি");
        hashMap.put("lagse", "লাগছে");
        hashMap.put("hoise", "হইছে");
        hashMap.put("mishai", "মিশাই");
        hashMap.put("mishay", "মিশায়");
        hashMap.put("sab", "সব");
        hashMap.put("pare", "পারে");
        hashMap.put("paare", "পারে");
        hashMap.put("lekha", "লেখা");
        hashMap.put("lokjon", "লোকজন");
        hashMap.put("lokzon", "লোকজন");
        hashMap.put("likhchilam", "লিখছিলাম");
        hashMap.put("jono", "জন্য");
        hashMap.put("banan", "বানান");
        hashMap.put("paishi", "পাইছি");
        hashMap.put("paisi", "পাইছি");
        hashMap.put("asha", "আসা");
        hashMap.put("allah", "আল্লাহ");
        hashMap.put("allahr", "আল্লাহর");
        hashMap.put("rambler", "রাম্বলার");
        hashMap.put("ramlar", "রাম্বলার");
        hashMap.put("ramlarer", "রাম্বলারের");
        hashMap.put("outpute", "আউটপুটে");
        hashMap.put("naam", "নাম");
        hashMap.put("naame", "নামে");
        hashMap.put("namey", "নামে");
        hashMap.put("eksho", "একশো");
        hashMap.put("duisho", "দুইশো");
        hashMap.put("tinsho", "তিনশো");
        hashMap.put("charsho", "চারশো");
        hashMap.put("panchsho", "পাঁচশো");
        hashMap.put("pachsho", "পাঁচশো");
        hashMap.put("choysho", "ছয়শো");
        hashMap.put("satsho", "সাতশো");
        hashMap.put("atsho", "আটশো");
        hashMap.put("noysho", "নয়শো");
        hashMap.put("hajar", "হাজার");
        hashMap.put("hazar", "হাজার");
        hashMap.put("poune", "পৌনে");
        hashMap.put("lakh", "লাখ");
        hashMap.put("koti", "কোটি");
        JOIN_PAIRS = new java.util.HashSet<>(java.util.Arrays.asList("kk", "tt", "dd", "nn", "pp", "mm", "bb", "gg", "jj", "ll", "ss", "cc", "TT", "DD", "NN", "chchh", "chch", "cchh", "chhchh", "kr", "gr", "tr", "dr", "pr", "br", "sr", "Sr", "ky", "gy", "cy", "ty", "py", "by", "ny", "ly", "tn", "tv", "db", "nd", "ndh", "nt", "nT", "nD", "nDh", "nk", "ng", "ns", "nsh", "mp", "mb", "lp", "sk", "st", "sth", "sT", "sTh", "sp", "sm", "sn", "ShT", "ShTh", "ShN", "kt", "pt", "bd", "ddh", "gd", "gdh", "Ngk", "Ngg", "NYc", "NYch", "NYjh", "NTh", "ND", "NDh", "rn", "rT", "rg"));
        JHA_WORDS = new java.util.HashSet<>(java.util.Arrays.asList("aj", "ajke", "ajker", "laj", "kaj", "kaje", "kajer", "kajta", "kajei", "kajgulo", "baje", "bajey", "bajano", "sahaj", "sahaje", "nijer", "nijei", "nije", "nij", "nijke", "nijeder", "nijera", "taja", "tajar", "sajano", "sajai", "sajiye", "sajan", "dujon", "dujone", "dujonke", "bijoy", "bijoyer", "gajor", "jamai", "jani", "jano", "jana", "jante", "jantam", "janen", "janbe", "janiye", "janiyechi", "janlam", "janlen", "janano", "janai", "januk", "janey", "jiniser", "jinishgulo", "jibon", "jibone", "jayga", "jaygay", "jol", "jole", "jal", "jala", "jobab", "jobabe", "jotil", "joruri", "jomi", "jomin", "jomir", "jama", "jamar", "janala", "janalay", "joy", "jago", "jaga", "jagte", "jagche", "jagiye", "jagchhe", "jaglam", "jorimana", "joriman"));
        KEEP_TOKENS = new java.util.HashSet<>(java.util.Arrays.asList("melbourne", "sydney", "australia", "london", "dubai", "singapore", "tokyo", "paris", "perth", "brisbane", "adelaide", "america", "canada", "victoria"));
        VOWELS = new java.lang.String[][]{new java.lang.String[]{"aa", "আ", "া"}, new java.lang.String[]{"a", "আ", "া"}, new java.lang.String[]{"ee", "ই", "ি"}, new java.lang.String[]{"ii", "ঈ", "ী"}, new java.lang.String[]{"I", "ঈ", "ী"}, new java.lang.String[]{"i", "ই", "ি"}, new java.lang.String[]{"uu", "ঊ", "ু"}, new java.lang.String[]{"oo", "উ", "ু"}, new java.lang.String[]{"U", "ঊ", "ূ"}, new java.lang.String[]{"u", "উ", "ু"}, new java.lang.String[]{"E", "এ", "ে"}, new java.lang.String[]{"e", "এ", "ে"}, new java.lang.String[]{"oi", "ঐ", "ৈ"}, new java.lang.String[]{"OI", "ঐ", "ৈ"}, new java.lang.String[]{"ou", "ঔ", "ৌ"}, new java.lang.String[]{"OU", "ঔ", "ৌ"}, new java.lang.String[]{"ow", "ঔ", "ৌ"}, new java.lang.String[]{"O", "ও", O_KAR}, new java.lang.String[]{"o", "অ", ""}};
        CONSONANTS = new java.lang.String[][]{new java.lang.String[]{"kSh", "ক্ষ"}, new java.lang.String[]{"chh", "ছ"}, new java.lang.String[]{"Ng", "ঙ"}, new java.lang.String[]{"kh", "খ"}, new java.lang.String[]{"k", "ক"}, new java.lang.String[]{"gh", "ঘ"}, new java.lang.String[]{"g", "গ"}, new java.lang.String[]{"sh", "শ"}, new java.lang.String[]{"ch", "চ"}, new java.lang.String[]{"jh", "ঝ"}, new java.lang.String[]{"j", "য"}, new java.lang.String[]{"NY", "ঞ"}, new java.lang.String[]{"Th", "ঠ"}, new java.lang.String[]{"T", "ট"}, new java.lang.String[]{"Dh", "ঢ"}, new java.lang.String[]{"D", "ড"}, new java.lang.String[]{"N", "ণ"}, new java.lang.String[]{"th", "থ"}, new java.lang.String[]{"t", "ত"}, new java.lang.String[]{"dh", "ধ"}, new java.lang.String[]{"d", "দ"}, new java.lang.String[]{"n", "ন"}, new java.lang.String[]{"ph", "ফ"}, new java.lang.String[]{"p", "প"}, new java.lang.String[]{"f", "ফ"}, new java.lang.String[]{"bh", "ভ"}, new java.lang.String[]{"b", "ব"}, new java.lang.String[]{"v", "ভ"}, new java.lang.String[]{"m", "ম"}, new java.lang.String[]{"z", "জ"}, new java.lang.String[]{"r", "র"}, new java.lang.String[]{"l", "ল"}, new java.lang.String[]{"Sh", "ষ"}, new java.lang.String[]{"S", "শ"}, new java.lang.String[]{"s", "স"}, new java.lang.String[]{"h", "হ"}, new java.lang.String[]{"Rh", "\u09a2\u09bc"}, new java.lang.String[]{"R", "\u09a1\u09bc"}, new java.lang.String[]{"Y", "\u09af\u09bc"}, new java.lang.String[]{"y", "\u09af\u09bc"}, new java.lang.String[]{"q", "ক"}, new java.lang.String[]{"w", "ও"}};
        URL_SPAN = java.util.regex.Pattern.compile(
                "(?i:https?://)\\S+|(?i:www\\.)[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+(?:[/?#]\\S*)?|[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|(?<![A-Za-z0-9])(?:[A-Za-z0-9-]+\\.)+(?:com|org|net|io|dev|ai|co|edu|gov|bd|uk|in|app|me|tv|gg|xyz|info|biz|sh|to|ly|gl|be|de|fr|jp|cn|ru|us|ca|au|nl|se|ch|es|it|br|kr|sg|my|pk|np|lk|ae|sa|qa|page|site|cloud|tech|store|shop|online|news|blog|pro|int|mil|ac|COM|ORG|NET|IO|DEV|AI|CO|EDU|GOV|BD|UK|IN|APP)(?![A-Za-z0-9])(?:[/?#]\\S*)?");
        jvmLayoutKind = 0;
        PHRASE_JOINS = new java.lang.String[][]{
                new java.lang.String[]{"kal ke", "kalke"},
                new java.lang.String[]{"kal-ke", "kalke"},
                new java.lang.String[]{"aj ke", "ajke"},
                new java.lang.String[]{"aj-ke", "ajke"}
        };
        lastVoiceEngine = null;
    }

    private GboardRamblerScriptFix() {
    }

    public static java.lang.String process(java.lang.String str) {
        return process(str, null);
    }

    public static java.lang.String process(java.lang.String str, java.util.Locale locale) {
        return process(str, locale, false);
    }

    private static java.lang.String process(java.lang.String str, java.util.Locale locale, boolean z) {
        return process(str, locale, z, null);
    }

    private static java.lang.String process(
            java.lang.String str, java.util.Locale locale, boolean z, android.content.Context ctx) {
        java.lang.String processInternal = processInternal(str, locale, z, ctx);
        if (str != null && processInternal != null) {
            com.akshaykadam.pixelboard.extension.rambler.GboardRamblerDiag.bump(processInternal.equals(str) ? "diag_process_unchanged" : "diag_process_changed");
        }
        return processInternal;
    }

    private static void incrementConverted(android.content.Context ctx) {
        if (ctx == null) {
            GboardRamblerScriptFixSettings.incrementConverted();
            return;
        }
        if (GboardRamblerScriptFixSettings.isSuppressingSideEffects()) {
            return;
        }
        android.content.SharedPreferences prefs = GboardRamblerScriptFixSettings.prefsOrNull(ctx);
        if (prefs == null) {
            return;
        }
        try {
            int next = prefs.getInt(GboardRamblerScriptFixSettings.PREF_KEY_CONVERTED_COUNT, 0) + 1;
            prefs.edit().putInt(GboardRamblerScriptFixSettings.PREF_KEY_CONVERTED_COUNT, next).apply();
        } catch (java.lang.Throwable ignored) {
        }
    }

    private static final class LatinPassResult {
        final java.lang.String output;
        final int convertedCount;

        LatinPassResult(java.lang.String output, int convertedCount) {
            this.output = output;
            this.convertedCount = convertedCount;
        }
    }

    private static java.lang.String processInternal(
            java.lang.String input, java.util.Locale locale, boolean isVoice, android.content.Context ctx) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        java.lang.String text = input;
        try {
            int layout = currentLayout3();
            if (isVoice) {
                boolean enabled = (ctx != null)
                        ? GboardRamblerScriptFixSettings.isEnabled(ctx)
                        : GboardRamblerScriptFixSettings.isEnabled();
                if (!enabled) {
                    return input;
                }
                if (layout == 3) {
                    return input;
                }
            } else if (!gateOpen(locale)) {
                return input;
            }
            boolean banglaOnlyLayout = (layout == 1);
            boolean voiceMultilingual = isVoice && (layout == 2);
            boolean banglaDigitsOn = banglaOnlyLayout && ((ctx != null)
                    ? GboardRamblerScriptFixSettings.isBanglaDigitsEnabled(ctx)
                    : GboardRamblerScriptFixSettings.isBanglaDigitsEnabled());
            boolean itnEnabled = isVoice && ((ctx != null)
                    ? GboardRamblerScriptFixSettings.isBanglaItnEnabled(ctx)
                    : GboardRamblerScriptFixSettings.isBanglaItnEnabled());

            if (!containsLatin(input)) {
                if (containsBengali(input) && (banglaOnlyLayout || voiceMultilingual)) {
                    java.lang.String normalizedBn = GboardRamblerBanglaNormalizer.normalize(input, banglaOnlyLayout);
                    if (itnEnabled) {
                        normalizedBn = GboardRamblerBanglaITN.normalize(normalizedBn, banglaDigitsOn);
                    }
                    if (banglaDigitsOn && containsAsciiDigit(normalizedBn)) {
                        normalizedBn = convertAsciiDigitsToBengali(normalizedBn);
                        if (normalizedBn.indexOf('.') >= 0) {
                            normalizedBn = GboardRamblerBanglaNormalizer.normalizeSentencePeriodsToDari(normalizedBn);
                        }
                    }
                    if (!normalizedBn.equals(input)) {
                        incrementConverted(ctx);
                    }
                    return normalizedBn;
                }
                if (banglaDigitsOn && containsAsciiDigit(input)) {
                    java.lang.String digitConverted = convertAsciiDigitsToBengali(input);
                    if (!digitConverted.equals(input)) {
                        incrementConverted(ctx);
                        return digitConverted;
                    }
                }
                return input;
            }
            if (ensureDictionary() == 0) {
                return input;
            }
            text = joinSplitPhrases(input);
            if (voiceMultilingual) {
                java.lang.String mixedOut = GboardRamblerBanglaNormalizer.normalize(
                        GboardRamblerSegmentLock.process(text), false);
                if (itnEnabled && containsBengali(mixedOut)) {
                    mixedOut = GboardRamblerBanglaITN.normalize(mixedOut, false);
                }
                return mixedOut;
            }
            boolean numericCliticExpanded = false;
            if (banglaOnlyLayout) {
                java.lang.String expanded = expandBanglaNumericClitics(text);
                numericCliticExpanded = !expanded.equals(text);
                text = expanded;
            }

            LatinPassResult pass = convertLatinTokens(text, banglaOnlyLayout, isVoice);
            if (pass.convertedCount == 0 && !numericCliticExpanded) {
                if (!text.equals(input)) {
                    GboardRamblerDiag.bump("diag_join_only");
                }
                if (banglaOnlyLayout && (containsBengali(input) || containsAsciiDigit(input))) {
                    java.lang.String out = containsBengali(input)
                            ? GboardRamblerBanglaNormalizer.normalize(input, true)
                            : input;
                    if (itnEnabled && containsBengali(out)) {
                        out = GboardRamblerBanglaITN.normalize(out, banglaDigitsOn);
                    }
                    if (banglaDigitsOn && containsAsciiDigit(out)) {
                        out = convertAsciiDigitsToBengali(out);
                        if (out.indexOf('.') >= 0) {
                            out = GboardRamblerBanglaNormalizer.normalizeSentencePeriodsToDari(out);
                        }
                    }
                    if (!out.equals(input)) {
                        incrementConverted(ctx);
                    }
                    return out;
                }
                return input;
            }
            java.lang.String rawOut = pass.convertedCount > 0 ? pass.output : text;
            java.lang.String result = GboardRamblerBanglaNormalizer.normalize(rawOut, banglaOnlyLayout);
            if (itnEnabled && containsBengali(result)) {
                result = GboardRamblerBanglaITN.normalize(result, banglaDigitsOn);
            }
            if (banglaDigitsOn && containsAsciiDigit(result)) {
                result = convertAsciiDigitsToBengali(result);
                if (result.indexOf('.') >= 0) {
                    result = GboardRamblerBanglaNormalizer.normalizeSentencePeriodsToDari(result);
                }
            }
            logi("converted=" + pass.convertedCount + " inLen=" + text.length() + " outLen=" + result.length());
            incrementConverted(ctx);
            return result;
        } catch (java.lang.Throwable th) {
            logw(th);
            return text;
        }
    }

    private static LatinPassResult convertLatinTokens(
            java.lang.String text, boolean banglaOnlyLayout, boolean isVoice) {
            int len = text.length();
            boolean[] protectedChar = new boolean[len];
            markSpan(protectedChar, URL_SPAN.matcher(text), len);
            markSpan(protectedChar, EMAIL_SPAN.matcher(text), len);
            markSpan(protectedChar, GboardRamblerSegmentLock.HANDLE_SPAN.matcher(text), len);
            markSpan(protectedChar, HASHTAG_SPAN.matcher(text), len);
            markSpan(protectedChar, GboardRamblerSegmentLock.TIME_SUFFIX.matcher(text), len);
            markSpan(protectedChar, ALPHANUM_CODE_SPAN.matcher(text), len);

            java.util.ArrayList<java.lang.String> tokens = new java.util.ArrayList<>();
            java.util.ArrayList<java.lang.String> mapped = new java.util.ArrayList<>();
            java.util.ArrayList<java.lang.Integer> kind = new java.util.ArrayList<>();
            int idx = 0;
            while (idx < len) {
                char ch = text.charAt(idx);
                if (isLatinLetter(ch)) {
                    int end = idx + 1;
                    while (end < len) {
                        char nc = text.charAt(end);
                        if (isLatinLetter(nc)) {
                            end++;
                        } else if ((nc == '\'' || nc == '\u2019')
                                && end + 1 < len
                                && isLatinLetter(text.charAt(end + 1))) {
                            end++;
                        } else {
                            break;
                        }
                    }
                    java.lang.String tok = text.substring(idx, end);
                    tokens.add(tok);
                    java.lang.String conv = null;
                    int k = 0;
                    if (protectedChar[idx]) {
                        k = 6;
                    } else if (tok.length() == 1) {
                        k = 4;
                    } else {
                        java.lang.String lo = tok.toLowerCase(java.util.Locale.US).replace('\u2019', '\'');
                        if (lo.indexOf('\'') >= 0) {
                            java.lang.String contrBn =
                                    com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.convertEnglishContraction(lo);
                            if (contrBn != null) {
                                conv = contrBn;
                                k = 2;
                            }
                        } else if (!hasInternalUpper(tok)) {
                            boolean apostropheBefore = idx > 0 && (text.charAt(idx - 1) == '\'' || text.charAt(idx - 1) == '\u2019');
                            boolean apostropheAfter = end < len && (text.charAt(end) == '\'' || text.charAt(end) == '\u2019');
                            if (!apostropheBefore && !apostropheAfter) {
                                if (banglaOnlyLayout && FORCE_BANGLA.contains(lo) && !"to".equals(lo)) {
                                    conv = convertToken(isVoice ? lo : tok, lo);
                                    k = conv != null ? 1 : 0;
                                } else if (ENGLISH.contains(lo)) {
                                    if (KEEP_TOKENS.contains(lo)) {
                                        k = FORCE_BANGLA.contains(lo) && !"to".equals(lo) ? 3 : 2;
                                    } else {
                                        k = 2;
                                    }
                                } else if (KEEP_TOKENS.contains(lo)) {
                                    k = FORCE_BANGLA.contains(lo) && !"to".equals(lo) ? 3 : 2;
                                } else {
                                    conv = convertToken(isVoice ? lo : tok, lo);
                                    k = conv != null ? 1 : 0;
                                }
                            }
                        }
                    }
                    mapped.add(conv);
                    kind.add(k);
                    idx = end;
                } else {
                    tokens.add(java.lang.String.valueOf(ch));
                    mapped.add(null);
                    kind.add(protectedChar[idx] ? 6 : 0);
                    idx++;
                }
            }

            boolean shouldConvert = banglaOnlyLayout;
            if (!shouldConvert) {
                int bnCount = 0;
                int enCount = 0;
                int forceCount = 0;
                for (int i = 0; i < tokens.size(); i++) {
                    int k = kind.get(i);
                    if (k == 1) {
                        bnCount++;
                    } else if (k == 2) {
                        enCount++;
                    } else if (k == 3 && tokens.get(i).length() >= 3) {
                        forceCount++;
                    }
                }
                int bnTotal = bnCount + forceCount;
                shouldConvert = bnTotal >= 1 && bnTotal >= enCount;
            }
            if (!shouldConvert) {
                return new LatinPassResult(text, 0);
            }

            java.lang.StringBuilder sb = new java.lang.StringBuilder(len + 16);
            int convertedCount = 0;
            java.lang.String prevBn = null;
            int prevConvertedLoanEndIdx = -1;
            for (int i = 0; i < tokens.size(); i++) {
                java.lang.String tok = tokens.get(i);
                int k = kind.get(i);
                if (k == 6 || (tok.length() <= 1 && !isLatinLetter(tok.charAt(0)))) {
                    sb.append(tok);
                    if (containsBengali(tok)) {
                        prevBn = extractLastBengaliWord(tok);
                    } else if (!isHorizontalWhitespace(tok)) {
                        prevBn = null;
                    }
                    continue;
                }
                java.lang.String outTok = null;
                boolean attachNoSpace = false;
                boolean wasLoanConverted = false;
                java.lang.String nextBn = banglaOnlyLayout ? peekNextBanglaWord(tokens, kind, i) : null;
                boolean isHyphenEnclitic = banglaOnlyLayout && isPureBanglaHyphenEnclitic(tokens, i);
                if (isHyphenEnclitic) {
                    outTok = renderPureBanglaHyphenEnclitic(tok);
                }
                if (outTok == null && tok.length() == 1) {
                    java.lang.String lo = tok.toLowerCase(java.util.Locale.US);
                    boolean afterHyphen = i > 0 && isHyphenOrDashToken(tokens.get(i - 1));
                    if (lo.equals("a")) {
                        outTok = (isFollowedByDigitToken(tokens, i) || (banglaOnlyLayout && isEnglishDominantClause(tokens, kind, i)))
                                ? "\u098f" : "\u0986";
                    } else if (lo.equals("e")) {
                        outTok = "\u098f";
                    } else if (lo.equals("i")) {
                        // Hyphenated "-i" is Bengali emphatic enclitic ই (e.g. সবকিছু-ই -> সবকিছুই), never English pronoun আই
                        outTok = afterHyphen ? "\u0987" : "\u0986\u0987";
                    } else if (lo.equals("o")) {
                        outTok = "\u0993";
                    } else {
                        outTok = convertTokenLoan(tok, lo);
                    }
                } else if (outTok == null) {
                    java.lang.String lo = tok.toLowerCase(java.util.Locale.US).replace('\u2019', '\'');
                    if (lo.indexOf('\'') >= 0) {
                        java.lang.String contrOut = mapped.get(i);
                        if (contrOut == null) {
                            contrOut = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.convertEnglishContraction(lo);
                        }
                        if (contrOut != null) {
                            outTok = contrOut;
                            wasLoanConverted = true;
                        }
                    }
                    if (outTok == null && banglaOnlyLayout && "to".equals(lo)) {
                        boolean prevIsBn = hasImmediateBanglaNeighborLeft(tokens, kind, i);
                        if (prevIsBn) {
                            outTok = "\u09a4\u09cb";
                        } else {
                            outTok = (hasImmediatePureEnglishLeft(tokens, kind, i)
                                    || (isEnglishDominantClause(tokens, kind, i) && hasAdjacentEnglishToken(tokens, kind, i)))
                                    ? "\u099f\u09c1" : "\u09a4\u09cb";
                        }
                    }
                    if (banglaOnlyLayout && ("ta".equals(lo) || "ti".equals(lo)) && i > 0) {
                        java.lang.String enclOut = "\u099f\u09be";
                        if ("ti".equals(lo)) {
                            enclOut = "\u099f\u09bf";
                        }
                        boolean isTaDemonstrativeNext = "টা".equals(enclOut)
                                && ("না".equals(nextBn) || "ঠিক".equals(nextBn)
                                        || "কিন্তু".equals(nextBn) || "হলে".equals(nextBn)
                                        || "হয়".equals(nextBn) || "হবে".equals(nextBn)
                                        || "জানি".equals(nextBn) || "নয়".equals(nextBn));
                        if (isTaDemonstrativeNext) {
                            outTok = "\u09a4\u09be";
                        } else if (i >= 2 && " ".equals(tokens.get(i - 1)) && (prevConvertedLoanEndIdx == i - 2)) {
                            outTok = enclOut;
                            attachNoSpace = true;
                        }
                    }
                    if (banglaOnlyLayout && "er".equals(lo) && prevBn != null) {
                        outTok = "\u098f\u09b0";
                    }
                    // Pure Bangla priority: curated Bengali EXCEPTIONS -> curated loan overrides -> LoanSpell OVERRIDE -> 2,265-word Avro Tier-1 -> collision LM disambiguation -> context/decoder -> LoanTable/G2P
                    if (outTok == null) {
                        outTok = EXCEPTIONS.get(lo);
                    }
                    if (outTok == null) {
                        outTok = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(lo);
                        if (outTok != null) {
                            wasLoanConverted = true;
                        }
                    }
                    if (outTok == null) {
                        outTok = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.OVERRIDE.get(lo);
                        if (outTok != null) {
                            wasLoanConverted = true;
                        }
                    }
                    if (outTok == null && banglaOnlyLayout
                            && isAllCapsAcronymToken(tok, lo)
                            && !isAllCapsBanglishClause(tokens, kind, i)) {
                        outTok = convertTokenLoan(tok, lo);
                        if (outTok != null) {
                            wasLoanConverted = true;
                        }
                    }
                    if (outTok == null) {
                        outTok = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerTier1.get(lo);
                        if (outTok != null && ENGLISH.contains(lo) && !COLLISION_BANGLA.containsKey(lo)) {
                            wasLoanConverted = true;
                        }
                    }
                    if (outTok == null && banglaOnlyLayout) {
                        java.lang.String collBn = COLLISION_BANGLA.get(lo);
                        boolean knownEnglishOrLoan = ENGLISH.contains(lo)
                                || com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.hasLoanEntry(lo)
                                || GboardRamblerEnglishG2P.isEnglishOrInflected(lo, ENGLISH)
                                || (GboardRamblerEnglishG2P.looksLikeEnglishMorphology(lo)
                                        && !EXCEPTIONS.containsKey(lo)
                                        && !COLLISION_BANGLA.containsKey(lo)
                                        && com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.banglish(lo) == null
                                        && GboardRamblerPhoneticDecoder.decode(lo, prevBn, nextBn) == null)
                                || (hasInternalUpper(tok)
                                        && !EXCEPTIONS.containsKey(lo)
                                        && com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.banglish(lo) == null);
                        if (collBn != null && ENGLISH.contains(lo) && !FORCE_BANGLA.contains(lo)) {
                            outTok = pickCollisionWord(tokens, kind, i, tok, lo, collBn, prevBn, nextBn);
                            if (outTok != null && !outTok.equals(collBn)) {
                                wasLoanConverted = true;
                            }
                        } else if (FORCE_BANGLA.contains(lo) || !knownEnglishOrLoan) {
                            outTok = convertToken(isVoice ? lo : tok, lo, prevBn, nextBn);
                        } else {
                            outTok = convertTokenLoan(tok, lo);
                            wasLoanConverted = true;
                        }
                    } else if (outTok == null) {
                        outTok = mapped.get(i);
                    }
                    if (outTok == null) {
                        outTok = convertTokenLoan(tok, lo);
                        wasLoanConverted = true;
                    }
                }
                if (outTok == null) {
                    java.lang.String normDisp = tok.replace("c", "k").replace("C", "K").replace("x", "ks").replace("X", "Ks");
                    java.lang.String normLo = tok.toLowerCase(java.util.Locale.US).replace("c", "k").replace("x", "ks");
                    outTok = convertTokenLoan(normDisp, normLo);
                }
                if (outTok != null && !com.akshaykadam.pixelboard.extension.rambler.GboardRamblerSentenceLang.wellFormed(outTok)) {
                    outTok = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerSentenceLang.repair(outTok);
                }
                if (outTok != null) {
                    if (attachNoSpace && sb.length() > 0 && sb.charAt(sb.length() - 1) == ' ') {
                        sb.setLength(sb.length() - 1);
                    }
                    // Pure Bangla morphophonemic hyphen join ONLY when the left stem was Latin
                    // (e.g. YouTube-এর -> ইউটিউবের, podcast-এ -> পডকাস্টে, issue-টা -> ইস্যুটা),
                    // keeping Bengali-left hyphens like অফিস-e -> অফিস-এ and বাংলা-ইংলিশ untouched.
                    if (banglaOnlyLayout && !attachNoSpace
                            && i + 2 < tokens.size()
                            && isHyphenOrDashToken(tokens.get(i + 1))
                            && tokens.get(i + 2).length() == 1
                            && isBnLetterOrSign(tokens.get(i + 2).charAt(0))) {
                        java.lang.StringBuilder sufSb = new java.lang.StringBuilder();
                        int j = i + 2;
                        while (j < tokens.size()
                                && tokens.get(j).length() == 1
                                && isBnLetterOrSign(tokens.get(j).charAt(0))) {
                            sufSb.append(tokens.get(j).charAt(0));
                            j++;
                        }
                        boolean followedByHyphen = j < tokens.size() && isHyphenOrDashToken(tokens.get(j));
                        if (!followedByHyphen && sufSb.length() > 0) {
                            java.lang.String morphJoined =
                                    com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaNormalizer
                                            .tryJoinBanglaOnlyLoanCaseSuffix(outTok, sufSb.toString());
                            if (morphJoined != null) {
                                outTok = morphJoined;
                                i = j - 1;
                            }
                        }
                    }
                    sb.append(outTok);
                    convertedCount++;
                    java.lang.String bnLast = extractLastBengaliWord(outTok);
                    prevBn = bnLast != null ? bnLast : prevBn;
                    if (wasLoanConverted && !attachNoSpace) {
                        prevConvertedLoanEndIdx = i;
                    } else if (!attachNoSpace) {
                        prevConvertedLoanEndIdx = -1;
                    }
                } else {
                    sb.append(tok);
                    prevBn = null;
                    prevConvertedLoanEndIdx = -1;
                }
            }
            return new LatinPassResult(sb.toString(), convertedCount);
    }

    private static boolean gateOpen(java.util.Locale locale) {
        if (!com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings.isEnabled()) {
            return false;
        }
        if (locale != null) {
            java.lang.String language = locale.getLanguage();
            return language != null && language.toLowerCase(java.util.Locale.US).startsWith("bn");
        }
        return isMultilingualBnActive();
    }

    private static boolean isMultilingualBnActive() {
        android.view.inputmethod.InputMethodSubtype currentInputMethodSubtype;
        java.lang.String locale;
        try {
            android.content.Context currentApplication = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings.currentApplication();
            if (currentApplication == null) {
                return true;
            }
            android.view.inputmethod.InputMethodManager inputMethodManager = (android.view.inputmethod.InputMethodManager) currentApplication.getSystemService("input_method");
            if (inputMethodManager != null && (currentInputMethodSubtype = inputMethodManager.getCurrentInputMethodSubtype()) != null && (locale = currentInputMethodSubtype.getLocale()) != null) {
                if (locale.toLowerCase(java.util.Locale.US).startsWith("bn")) {
                    return true;
                }
            }
            return false;
        } catch (java.lang.Throwable th) {
            return false;
        }
    }

    static int classifyLayout(java.lang.String str, java.lang.String str2) {
        if (str != null && str.toLowerCase(java.util.Locale.US).startsWith("bn")) {
            return (str2 == null || !str2.contains("TrySuppressingImeSwitcher")) ? 1 : 2;
        }
        return 2;
    }

    public static int currentLayout3() {
        android.view.inputmethod.InputMethodManager inputMethodManager;
        android.view.inputmethod.InputMethodSubtype currentInputMethodSubtype;
        int i = 2;
        try {
            int i2 = jvmLayoutKind;
            if (i2 != 0) {
                return i2;
            }
            int activeClassified = classifyActiveKeyboard(activeGboardLocale, activeGboardLayout);
            if (activeClassified != 0) {
                return activeClassified;
            }
            android.content.Context currentApplication = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings.currentApplication();
            if (currentApplication == null || (inputMethodManager = (android.view.inputmethod.InputMethodManager) currentApplication.getSystemService("input_method")) == null || (currentInputMethodSubtype = inputMethodManager.getCurrentInputMethodSubtype()) == null) {
                return 2;
            }
            java.lang.String locale = currentInputMethodSubtype.getLocale();
            java.lang.String languageTag = currentInputMethodSubtype.getLanguageTag();
            int hashCode = currentInputMethodSubtype.hashCode();
            i = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLayoutPair.adjust(classifyLayout3(locale, languageTag, hashCode), locale, languageTag);
            return i;
        } catch (java.lang.Throwable th) {
            return i;
        }
    }

    public static int voiceLockKind() {
        int currentLayout3 = currentLayout3();
        if (currentLayout3 == 1) {
            return 1;
        }
        return currentLayout3 == 3 ? 2 : 0;
    }

    public static java.util.List<java.lang.Object> lockVoiceCandidates(java.util.List<java.lang.Object> list, java.lang.Object obj) {
        java.lang.Object obj2;
        int voiceLockKind = voiceLockKind();
        if (voiceLockKind != 2) {
            preloadAllEnginesQuietAsync();
        }
        if (voiceLockKind == 0 || list == null || list.isEmpty()) {
            return list;
        }
        java.lang.String str = voiceLockKind == 1 ? "bn" : "en";
        java.util.Iterator<java.lang.Object> it = list.iterator();
        while (true) {
            if (!it.hasNext()) {
                obj2 = null;
                break;
            }
            java.lang.Object next = it.next();
            if (packTagStartsWith(next, str)) {
                obj2 = next;
                break;
            }
        }
        if (obj2 != null || obj == null || !packTagStartsWith(obj, str)) {
            obj = obj2;
        }
        if (obj == null) {
            return list;
        }
        java.util.ArrayList<java.lang.Object> arrayList = new java.util.ArrayList<>(1);
        arrayList.add(obj);
        return arrayList;
    }

    private static volatile java.lang.Class<?> cachedPackTagClass;
    private static volatile java.lang.reflect.Field cachedPackTagField;

    private static boolean packTagStartsWith(java.lang.Object obj, java.lang.String str) {
        if (obj == null) {
            return false;
        }
        try {
            java.lang.Class<?> cls = obj.getClass();
            java.lang.reflect.Field field = cachedPackTagField;
            if (cachedPackTagClass != cls) {
                field = cls.getField("n");
                cachedPackTagField = field;
                cachedPackTagClass = cls;
            }
            if (field == null) {
                return false;
            }
            java.lang.Object obj2 = field.get(obj);
            if (obj2 instanceof java.lang.String) {
                if (((java.lang.String) obj2).toLowerCase(java.util.Locale.US).startsWith(str)) {
                    return true;
                }
            }
            return false;
        } catch (java.lang.Throwable th) {
            return false;
        }
    }

    public static java.lang.String voiceDiagString() {
        java.lang.String str;
        java.lang.String str2;
        int currentLayout3 = currentLayout3();
        if (currentLayout3 == 1) {
            str = "bn-only";
        } else {
            str = currentLayout3 == 2 ? "multilingual" : currentLayout3 == 3 ? "english" : "unknown";
        }
        int voiceLockKind = voiceLockKind();
        if (voiceLockKind == 1) {
            str2 = "bn";
        } else {
            str2 = voiceLockKind == 2 ? "en" : "none";
        }
        return "layout=" + str + ", lock=" + str2 + ", fallbackTag=" + voiceLanguageTagFallback();
    }

    public static java.lang.String voiceLanguageTagFallback() {
        android.view.inputmethod.InputMethodManager inputMethodManager;
        android.view.inputmethod.InputMethodSubtype currentInputMethodSubtype;
        java.lang.String locale;
        try {
            android.content.Context currentApplication = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings.currentApplication();
            if (currentApplication != null && (inputMethodManager = (android.view.inputmethod.InputMethodManager) currentApplication.getSystemService("input_method")) != null && (currentInputMethodSubtype = inputMethodManager.getCurrentInputMethodSubtype()) != null && (locale = currentInputMethodSubtype.getLocale()) != null && !locale.isEmpty()) {
                return java.util.Locale.forLanguageTag(locale.replace('_', '-')).toLanguageTag();
            }
        } catch (java.lang.Throwable th) {
        }
        return java.util.Locale.getDefault().toLanguageTag();
    }

    public static java.lang.String subtypeDiagString() {
        try {
            android.content.Context currentApplication = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings.currentApplication();
            if (currentApplication == null) {
                return "ctx=null (jvm)";
            }
            android.view.inputmethod.InputMethodManager inputMethodManager = (android.view.inputmethod.InputMethodManager) currentApplication.getSystemService("input_method");
            if (inputMethodManager == null) {
                return "imm=null";
            }
            android.view.inputmethod.InputMethodSubtype currentInputMethodSubtype = inputMethodManager.getCurrentInputMethodSubtype();
            return currentInputMethodSubtype == null ? "subtype=null" : "locale=" + currentInputMethodSubtype.getLocale() + " mode=" + currentInputMethodSubtype.getMode() + " extras=" + currentInputMethodSubtype.getExtraValue();
        } catch (java.lang.Throwable th) {
            return "error: " + th.getClass().getSimpleName();
        }
    }

    static boolean hasInternalUpper(java.lang.String str) {
        for (int i = 1; i < str.length(); i++) {
            if (str.charAt(i) >= 'A' && str.charAt(i) <= 'Z') {
                return true;
            }
        }
        return false;
    }

    static boolean isLatinLetter(char c) {
        if (c < 'a' || c > 'z') {
            return c >= 'A' && c <= 'Z';
        }
        return true;
    }

    private static boolean containsLatin(java.lang.String str) {
        for (int i = 0; i < str.length(); i++) {
            if (isLatinLetter(str.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsBengali(java.lang.String str) {
        for (int i = 0; i < str.length(); i++) {
            char charAt = str.charAt(i);
            if (charAt >= 2432 && charAt <= 2559) {
                return true;
            }
        }
        return false;
    }

    static void logi(java.lang.String str) {
        try {
            android.util.Log.i(TAG, str);
        } catch (java.lang.Throwable th) {
            java.lang.System.out.println("RamblerScriptFix: " + str);
        }
    }

    private static void logw(java.lang.Throwable th) {
        try {
            android.util.Log.w(TAG, "process failed, returning original", th);
        } catch (java.lang.Throwable th2) {
            th.printStackTrace();
        }
    }

    private static boolean isHorizontalWhitespace(java.lang.String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != ' ' && c != '\t') {
                return false;
            }
        }
        return true;
    }

    private static java.lang.String extractLastBengaliWord(java.lang.String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        int end = s.length() - 1;
        while (end >= 0 && !isBnLetterOrSign(s.charAt(end))) {
            end--;
        }
        if (end < 0) {
            return null;
        }
        int start = end;
        while (start > 0 && isBnLetterOrSign(s.charAt(start - 1))) {
            start--;
        }
        return s.substring(start, end + 1);
    }

    private static boolean isBnLetterOrSign(char c) {
        return (c >= '\u0980' && c <= '\u09ff'
                && !(c >= '\u09e6' && c <= '\u09ef')
                && c != '\u0964' && c != '\u0965' && c != '\u09f7')
                || c == '\u200c'
                || c == '\u200d';
    }

    private static java.lang.String joinSplitPhrases(java.lang.String str) {
        java.lang.String lower = str.toLowerCase(java.util.Locale.US);
        for (java.lang.String[] strArr : PHRASE_JOINS) {
            if (lower.indexOf(strArr[0]) < 0) {
                continue;
            }
            java.lang.String next = replaceWordIgnoreCase(str, lower, strArr[0], strArr[1]);
            if (next != str) {
                str = next;
                lower = str.toLowerCase(java.util.Locale.US);
            }
        }
        return str;
    }

    private static java.lang.String replaceWordIgnoreCase(java.lang.String str, java.lang.String lowerCase, java.lang.String str2, java.lang.String str3) {
        boolean z;
        int length = str2.length();
        java.lang.StringBuilder sb = null;
        int i = 0;
        int i2 = 0;
        while (true) {
            int indexOf = lowerCase.indexOf(str2, i);
            if (indexOf < 0) {
                break;
            }
            boolean z2 = true;
            if (indexOf != 0 && isLatinLetter(str.charAt(indexOf - 1))) {
                z = false;
            } else {
                z = true;
            }
            int i3 = indexOf + length;
            if (i3 < str.length() && isLatinLetter(str.charAt(i3))) {
                z2 = false;
            }
            if (z && z2) {
                if (sb == null) {
                    sb = new java.lang.StringBuilder(str.length());
                }
                sb.append((java.lang.CharSequence) str, i2, indexOf).append(str3);
                i = i3;
                i2 = i;
            } else {
                i = i3;
            }
        }
        if (sb == null) {
            return str;
        }
        sb.append(str.substring(i2));
        return sb.toString();
    }

    private static volatile boolean englishLoading;
    private static final Object ENGLISH_LOAD_LOCK = new Object();
    private static final java.util.concurrent.atomic.AtomicBoolean QUIET_PRELOAD_RUNNING =
            new java.util.concurrent.atomic.AtomicBoolean(false);

    static void setBackgroundThreadPrioritySafely() {
        try {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
        } catch (java.lang.Throwable ignored) {
            // Pure JVM unit tests lack android.os.Process native implementation.
        }
    }

    /** Returns true once all offline Bangla engines are warm in memory (O(1), zero allocations). */
    public static boolean areAllBanglaEnginesLoaded() {
        return ENGLISH != null
                && GboardRamblerBanglaLexicon.loadedValidWordCount() >= 0
                && GboardRamblerBanglaLM.isLoaded()
                && GboardRamblerLoanSpell.loadedLoanTableSize() >= 0
                && GboardRamblerLoanRepair.isLoaded()
                && GboardRamblerPunctuation.isLoaded()
                && GboardRamblerCodeSwitchModel.isLoaded();
    }

    /**
     * Warms all offline Bangla engines sequentially on a single {@code THREAD_PRIORITY_BACKGROUND}
     * daemon thread instead of spawning 6+ simultaneous normal-priority threads that contend with
     * Gboard's keyboard open animation and RenderThread.
     */
    public static void preloadAllEnginesQuietAsync() {
        if (areAllBanglaEnginesLoaded()) {
            return;
        }
        if (!QUIET_PRELOAD_RUNNING.compareAndSet(false, true)) {
            return;
        }
        try {
            Thread t = new Thread(() -> {
                try {
                    setBackgroundThreadPrioritySafely();
                    ensureEnglishDictionaryOnly();
                    Thread.yield();
                    GboardRamblerLoanRepair.loadQuietlyIfNeeded();
                    Thread.yield();
                    GboardRamblerCodeSwitchModel.loadQuietlyIfNeeded();
                    Thread.yield();
                    GboardRamblerPunctuation.loadQuietlyIfNeeded();
                    Thread.yield();
                    GboardRamblerLoanSpell.loadQuietlyIfNeeded();
                    Thread.yield();
                    GboardRamblerBanglaLexicon.loadQuietlyIfNeeded();
                    Thread.yield();
                    GboardRamblerBanglaLM.loadQuietlyIfNeeded();
                } catch (java.lang.Throwable ignored) {
                } finally {
                    QUIET_PRELOAD_RUNNING.set(false);
                }
            }, "rambler-bn-warm");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        } catch (java.lang.Throwable ignored) {
            QUIET_PRELOAD_RUNNING.set(false);
        }
    }

    public static void preloadDictionary() {
        if (ENGLISH != null || englishLoading) {
            return;
        }
        synchronized (GboardRamblerScriptFix.class) {
            if (ENGLISH != null || englishLoading) {
                return;
            }
            englishLoading = true;
        }
        try {
            Thread t = new Thread(() -> {
                try {
                    setBackgroundThreadPrioritySafely();
                    ensureEnglishDictionaryOnly();
                } catch (Throwable ignored) {
                }
            }, "rambler-en-dict");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        } catch (Throwable ignored) {
            synchronized (GboardRamblerScriptFix.class) {
                englishLoading = false;
            }
        }
    }

    private static final class CompactAsciiWordSet extends java.util.AbstractSet<java.lang.String> {
        private final byte[] blob;
        private final int[] offsets;
        private final int count;

        CompactAsciiWordSet(byte[] blob, int[] offsets, int count) {
            this.blob = blob;
            this.offsets = offsets;
            this.count = count;
        }

        @Override
        public int size() {
            return count;
        }

        @Override
        public boolean contains(java.lang.Object o) {
            if (!(o instanceof java.lang.String)) {
                return false;
            }
            java.lang.String s = (java.lang.String) o;
            int sLen = s.length();
            if (sLen == 0) {
                return false;
            }
            int lo = 0;
            int hi = count - 1;
            byte[] b = blob;
            int[] offs = offsets;
            while (lo <= hi) {
                int mid = (lo + hi) >>> 1;
                int start = offs[mid];
                int len = offs[mid + 1] - start;
                int min = len < sLen ? len : sLen;
                int cmp = 0;
                for (int k = 0; k < min; k++) {
                    int diff = (b[start + k] & 0xFF) - s.charAt(k);
                    if (diff != 0) {
                        cmp = diff;
                        break;
                    }
                }
                if (cmp == 0) {
                    cmp = len - sLen;
                }
                if (cmp < 0) {
                    lo = mid + 1;
                } else if (cmp > 0) {
                    hi = mid - 1;
                } else {
                    return true;
                }
            }
            return false;
        }

        @Override
        public java.util.Iterator<java.lang.String> iterator() {
            return new java.util.Iterator<java.lang.String>() {
                private int idx = 0;

                @Override
                public boolean hasNext() {
                    return idx < count;
                }

                @Override
                public java.lang.String next() {
                    if (idx >= count) {
                        throw new java.util.NoSuchElementException();
                    }
                    int start = offsets[idx];
                    int len = offsets[idx + 1] - start;
                    idx++;
                    return new java.lang.String(blob, start, len, java.nio.charset.StandardCharsets.US_ASCII);
                }

                @Override
                public void remove() {
                    throw new java.lang.UnsupportedOperationException();
                }
            };
        }
    }

    private static java.util.Set<java.lang.String> buildCompactEnglishWordSet() {
        byte[] gz = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLexicon
                .decodeBase64Chunks(
                        com.akshaykadam.pixelboard.extension.rambler.GboardRamblerEnglishWords.GZIP_BASE64_CHUNKS);
        int initBytes = java.lang.Math.max(1024, com.akshaykadam.pixelboard.extension.rambler.GboardRamblerEnglishWords.PACKED_BYTES);
        int initWords = java.lang.Math.max(64, com.akshaykadam.pixelboard.extension.rambler.GboardRamblerEnglishWords.WORD_COUNT);
        byte[] blob = new byte[initBytes];
        int[] offsets = new int[initWords + 1];
        int blobPos = 0;
        int count = 0;
        boolean inWord = false;
        byte[] ioBuf = new byte[16384];
        try (java.util.zip.GZIPInputStream gis = new java.util.zip.GZIPInputStream(
                new java.io.ByteArrayInputStream(gz), 16384)) {
            int n;
            while ((n = gis.read(ioBuf)) >= 0) {
                for (int i = 0; i < n; i++) {
                    byte b = ioBuf[i];
                    if (b == '\n' || b == '\r' || b == ' ') {
                        if (inWord) {
                            count++;
                            inWord = false;
                        }
                    } else {
                        if (!inWord) {
                            if (count >= offsets.length - 1) {
                                offsets = java.util.Arrays.copyOf(offsets, offsets.length * 2);
                            }
                            offsets[count] = blobPos;
                            inWord = true;
                        }
                        if (blobPos >= blob.length) {
                            blob = java.util.Arrays.copyOf(blob, java.lang.Math.max(blob.length * 2, blobPos + 1024));
                        }
                        blob[blobPos++] = b;
                    }
                }
            }
        } catch (java.lang.Throwable ignored) {
            // Preserve decoded prefix on unexpected decompression error.
        }
        if (inWord) {
            count++;
        }
        if (count >= offsets.length) {
            offsets = java.util.Arrays.copyOf(offsets, count + 1);
        }
        offsets[count] = blobPos;
        if (blobPos != blob.length) {
            blob = java.util.Arrays.copyOf(blob, blobPos);
        }
        if (count + 1 != offsets.length) {
            offsets = java.util.Arrays.copyOf(offsets, count + 1);
        }
        return new CompactAsciiWordSet(blob, offsets, count);
    }

    private static int ensureEnglishDictionaryOnly() {
        java.util.Set<java.lang.String> existing = ENGLISH;
        if (existing != null) {
            return existing.size();
        }
        synchronized (GboardRamblerScriptFix.class) {
            existing = ENGLISH;
            if (existing != null) {
                return existing.size();
            }
            englishLoading = true;
        }
        try {
            synchronized (ENGLISH_LOAD_LOCK) {
                existing = ENGLISH;
                if (existing == null) {
                    java.util.Set<java.lang.String> frozen = buildCompactEnglishWordSet();
                    ENGLISH = frozen;
                    existing = frozen;
                }
            }
            return existing.size();
        } finally {
            synchronized (GboardRamblerScriptFix.class) {
                englishLoading = false;
            }
        }
    }

    static int ensureDictionary() {
        int size = ensureEnglishDictionaryOnly();
        com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.preload();
        com.akshaykadam.pixelboard.extension.rambler.GboardRamblerCodeSwitchModel.preload();
        return size;
    }

    static java.lang.String convertTokenOrig(java.lang.String str, java.lang.String str2) {
        return convertTokenOrig(str, str2, null, null);
    }

    static java.lang.String convertTokenOrig(
            java.lang.String str,
            java.lang.String str2,
            java.lang.String prevBn,
            java.lang.String nextBn) {
        java.lang.String str3 = EXCEPTIONS.get(str2);
        if (str3 != null) {
            return str3;
        }
        java.lang.String bnDict = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.banglish(str2);
        if (bnDict != null) {
            return bnDict;
        }
        java.lang.String decoded = GboardRamblerPhoneticDecoder.decode(str2, prevBn, nextBn);
        if (decoded != null) {
            return decoded;
        }
        java.lang.String loanHit = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.loanTableDirect(str2);
        if (loanHit != null) {
            return loanHit;
        }
        if (GboardRamblerEnglishG2P.isEnglishOrInflected(str2, ENGLISH)
                || GboardRamblerEnglishG2P.looksLikeEnglishMorphology(str2)) {
            java.lang.String g2p = GboardRamblerEnglishG2P.transliterate(str2, ENGLISH);
            if (g2p != null && !g2p.isEmpty()) {
                return g2p;
            }
        }
        if (JHA_WORDS.contains(str2)) {
            str = str.replace('j', 'z').replace('J', 'Z');
        }
        return transliterate(str);
    }

    private static java.lang.String transliterate(java.lang.String str) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder(str.length() * 3);
        int length = str.length();
        int i = 0;
        boolean z = false;
        java.lang.String str2 = null;
        while (i < length) {
            if (matchAt(str, i, "ng")) {
                i += 2;
                boolean z2 = i < length && startsVowel(str, i);
                if (z) {
                    sb.append(HASANTA);
                }
                if (z2) {
                    boolean pluralGulo = matchAt(str, i, "ulo") || matchAt(str, i, "ula");
                    sb.append(pluralGulo ? "নগ" : "\u0999\u09cd\u0997");
                    z = true;
                } else {
                    sb.append(ANUSVARA);
                    z = false;
                }
                str2 = null;
            } else if (matchAt(str, i, "ri") && i == 0) {
                sb.append("ঋ");
                i += 2;
                z = false;
                str2 = null;
            } else if (matchAt(str, i, "cchh")) {
                if (z) {
                    sb.append(HASANTA);
                }
                sb.append("চ্ছ");
                i += 4;
                z = true;
                str2 = "chh";
            } else if (matchAt(str, i, "cch")) {
                if (z) {
                    sb.append(HASANTA);
                }
                sb.append("চ্ছ");
                i += 3;
                z = true;
                str2 = "chh";
            } else {
                java.lang.String[] matchVowel = matchVowel(str, i);
                if (matchVowel != null) {
                    if (z) {
                        if (matchVowel[0].equals("o") && i + 1 == length) {
                            sb.append(O_KAR);
                        } else {
                            sb.append(matchVowel[2]);
                        }
                    } else if (matchVowel[0].equals("o") && i > 0) {
                        sb.append("ও");
                    } else {
                        sb.append(matchVowel[1]);
                    }
                    i += matchVowel[0].length();
                    z = false;
                    str2 = null;
                } else {
                    java.lang.String[] matchConsonant = matchConsonant(str, i);
                    if (matchConsonant == null) {
                        return null;
                    }
                    boolean appendedHasanta = false;
                    if (z && str2 != null) {
                        if (!str2.equals("c") || !matchConsonant[0].equals("ch")) {
                            if (JOIN_PAIRS.contains(java.lang.String.valueOf(str2) + matchConsonant[0])) {
                                sb.append(HASANTA);
                                appendedHasanta = true;
                            }
                        } else {
                            sb.append("্ছ");
                            i += 2;
                            z = true;
                            str2 = "chh";
                        }
                    }
                    // Bengali jofola is ALWAYS ্ + য (\u09AF), NEVER ্ + য় (\u09DF) (fixes byapar -> ব্যাপার)
                    java.lang.String consText = matchConsonant[1];
                    if (appendedHasanta && ("\u09df".equals(consText) || "\u09af\u09bc".equals(consText))) {
                        consText = "\u09af";
                    }
                    sb.append(consText);
                    str2 = matchConsonant[0];
                    i += str2.length();
                    z = true;
                }
            }
        }
        return sb.toString();
    }

    private static boolean startsVowel(java.lang.String str, int i) {
        if (matchVowel(str, i) != null) {
            return true;
        }
        int i2 = i + 1;
        return i2 < str.length() && str.charAt(i) == 'r' && str.charAt(i2) == 'i';
    }

    private static boolean matchAt(java.lang.String str, int i, java.lang.String str2) {
        return str.regionMatches(false, i, str2, 0, str2.length());
    }

    private static java.lang.String[] matchVowel(java.lang.String str, int i) {
        char charAt;
        java.lang.String[] strArr = null;
        for (java.lang.String[] strArr2 : VOWELS) {
            if (matchAt(str, i, strArr2[0]) && (strArr == null || strArr2[0].length() > strArr[0].length())) {
                strArr = strArr2;
            }
        }
        if (strArr == null && i < str.length() && (charAt = str.charAt(i)) >= 'A' && charAt <= 'Z') {
            java.lang.String valueOf = java.lang.String.valueOf((char) (charAt + ' '));
            for (java.lang.String[] strArr3 : VOWELS) {
                if (strArr3[0].length() == 1 && strArr3[0].equals(valueOf)) {
                    return strArr3;
                }
            }
        }
        return strArr;
    }

    private static java.lang.String[] matchConsonant(java.lang.String str, int i) {
        char charAt;
        java.lang.String[] strArr = null;
        for (java.lang.String[] strArr2 : CONSONANTS) {
            if (matchAt(str, i, strArr2[0]) && (strArr == null || strArr2[0].length() > strArr[0].length())) {
                strArr = strArr2;
            }
        }
        if (strArr == null && i < str.length() && (charAt = str.charAt(i)) >= 'A' && charAt <= 'Z') {
            java.lang.String valueOf = java.lang.String.valueOf((char) (charAt + ' '));
            for (java.lang.String[] strArr3 : CONSONANTS) {
                if (strArr3[0].length() == 1 && strArr3[0].equals(valueOf)) {
                    return strArr3;
                }
            }
        }
        return strArr;
    }

    static final java.util.regex.Pattern EMAIL_SPAN =
            java.util.regex.Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final java.util.regex.Pattern HASHTAG_SPAN =
            java.util.regex.Pattern.compile("(?<![A-Za-z0-9_])#[A-Za-z0-9_]+");
    private static final java.util.regex.Pattern DIGIT_TIME_SPAN =
            java.util.regex.Pattern.compile("(?i)\\b\\d{1,2}(?::\\d{2})?\\s*[ap]m\\b");
    static final java.util.regex.Pattern SEMVER_OR_IP_SPAN =
            java.util.regex.Pattern.compile("\\b\\d+\\.\\d+\\.\\d+(?:\\.\\d+(?::\\d{1,5})?)?\\b");
    static final java.util.regex.Pattern ALPHANUM_CODE_SPAN =
            java.util.regex.Pattern.compile(
                    "\\b[A-Za-z]+\\d+[A-Za-z0-9]*(?:\\.\\d+)*\\b"
                    + "|\\b\\d+\\.\\d+\\.\\d+(?:\\.\\d+(?::\\d{1,5})?)?\\b"
                    + "|\\b\\d+(?!(?:ta|ti|tar|tay)\\b)[A-Za-z][A-Za-z0-9]*\\b");
    private static final java.util.regex.Pattern BANGLA_NUMERIC_CLITIC_SPAN =
            java.util.regex.Pattern.compile(
                    "(?i)(?<![A-Za-z0-9_.\\-])(\\d+)(jon|jone|joner|tk|taka|tarikh|tarikhe|gulo|gula|gulor|din|bar|bochor|mash|mas|ghonta|minit)(?![A-Za-z0-9_])");

    /**
     * Expands Bangla numeric-clitic hybrids (e.g. {@code 5jon -> 5 জন}, {@code 500tk -> 500 টাকা},
     * {@code 3tarikh -> 3 তারিখ}, {@code 2gulo -> 2 গুলো}) in Pure Bangla mode while protecting
     * URLs, emails, handles, hashtags, semver/IP spans, and technical codes ({@code 500mg},
     * {@code mp3}, {@code v37.0.1}).
     */
    static java.lang.String expandBanglaNumericClitics(java.lang.String text) {
        if (text == null || text.isEmpty() || !containsAsciiDigit(text)) {
            return text;
        }
        java.util.regex.Matcher m = BANGLA_NUMERIC_CLITIC_SPAN.matcher(text);
        if (!m.find()) {
            return text;
        }
        int n = text.length();
        boolean[] prot = new boolean[n];
        markSpan(prot, URL_SPAN.matcher(text), n);
        markSpan(prot, EMAIL_SPAN.matcher(text), n);
        markSpan(prot, GboardRamblerSegmentLock.HANDLE_SPAN.matcher(text), n);
        markSpan(prot, HASHTAG_SPAN.matcher(text), n);
        markSpan(prot, SEMVER_OR_IP_SPAN.matcher(text), n);

        java.lang.StringBuilder sb = null;
        int last = 0;
        do {
            if (prot[m.start()]) {
                continue;
            }
            java.lang.String cliticBn = renderNumericClitic(m.group(2));
            if (cliticBn == null) {
                continue;
            }
            if (sb == null) {
                sb = new java.lang.StringBuilder(n + 16);
            }
            sb.append(text, last, m.start()).append(m.group(1)).append(' ').append(cliticBn);
            last = m.end();
        } while (m.find());

        if (sb == null) {
            return text;
        }
        sb.append(text, last, n);
        return sb.toString();
    }

    private static java.lang.String renderNumericClitic(java.lang.String raw) {
        java.lang.String lo = raw.toLowerCase(java.util.Locale.US);
        switch (lo) {
            case "jon": return "জন";
            case "jone": return "জনে";
            case "joner": return "জনের";
            case "tk":
            case "taka": return "টাকা";
            case "tarikh": return "তারিখ";
            case "tarikhe": return "তারিখে";
            case "gulo": return "গুলো";
            case "gula": return "গুলা";
            case "gulor": return "গুলোর";
            case "din": return "দিন";
            case "bar": return "বার";
            case "bochor": return "বছর";
            case "mash":
            case "mas": return "মাস";
            case "ghonta": return "ঘণ্টা";
            case "minit": return "মিনিট";
            default: return null;
        }
    }

    private static boolean containsAsciiDigit(java.lang.String text) {
        if (text == null) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '0' && c <= '9') {
                return true;
            }
        }
        return false;
    }

    /** Converts ASCII digits 0-9 to Bengali ০-৯ while protecting URLs, emails, handles, hashtags, am/pm times, and alphanumeric codes. */
    public static java.lang.String convertAsciiDigitsToBengali(java.lang.String text) {
        if (text == null || text.isEmpty() || !containsAsciiDigit(text)) {
            return text;
        }
        int n = text.length();
        boolean[] prot = new boolean[n];
        markSpan(prot, URL_SPAN.matcher(text), n);
        markSpan(prot, EMAIL_SPAN.matcher(text), n);
        markSpan(prot, GboardRamblerSegmentLock.HANDLE_SPAN.matcher(text), n);
        markSpan(prot, HASHTAG_SPAN.matcher(text), n);
        markSpan(prot, DIGIT_TIME_SPAN.matcher(text), n);
        markSpan(prot, ALPHANUM_CODE_SPAN.matcher(text), n);
        java.lang.StringBuilder sb = null;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c >= '0' && c <= '9' && !prot[i]) {
                if (sb == null) {
                    sb = new java.lang.StringBuilder(n);
                    sb.append(text, 0, i);
                }
                sb.append((char) ('\u09e6' + (c - '0')));
            } else if (sb != null) {
                sb.append(c);
            }
        }
        return sb == null ? text : sb.toString();
    }

    private static void markSpan(boolean[] prot, java.util.regex.Matcher m, int n) {
        while (m.find()) {
            for (int i = m.start(); i < m.end() && i < n; i++) {
                prot[i] = true;
            }
        }
    }

    private static boolean hasImmediateBanglaNeighborLeft(
            java.util.ArrayList<java.lang.String> tokens,
            java.util.ArrayList<java.lang.Integer> kind,
            int idx) {
        for (int j = idx - 1; j >= 0; j--) {
            java.lang.String t = tokens.get(j);
            if (isHorizontalWhitespace(t)) {
                continue;
            }
            if (containsBengali(t)) {
                java.lang.String lastBn = extractLastBengaliWord(t);
                return lastBn != null && !com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.isKnownLoanOutput(lastBn);
            }
            int k = kind.get(j);
            if (k == 1 || k == 3) {
                return true;
            }
            return false;
        }
        return false;
    }

    private static boolean hasImmediatePureEnglishLeft(
            java.util.ArrayList<java.lang.String> tokens,
            java.util.ArrayList<java.lang.Integer> kind,
            int idx) {
        for (int j = idx - 1; j >= 0; j--) {
            java.lang.String t = tokens.get(j);
            if (isHorizontalWhitespace(t)) {
                continue;
            }
            return isPureEnglishNeighbor(t, kind.get(j));
        }
        return false;
    }

    private static boolean isEnglishDominantClause(
            java.util.ArrayList<java.lang.String> tokens,
            java.util.ArrayList<java.lang.Integer> kind,
            int idx) {
        int en = 0;
        int bn = 0;
        int start = idx;
        while (start > 0) {
            java.lang.String t = tokens.get(start - 1);
            if (t.length() == 1 && ".?!\u0964\n,;:".indexOf(t.charAt(0)) >= 0) {
                break;
            }
            start--;
        }
        int end = idx;
        while (end < tokens.size()) {
            java.lang.String t = tokens.get(end);
            if (t.length() == 1 && ".?!\u0964\n,;:".indexOf(t.charAt(0)) >= 0) {
                break;
            }
            end++;
        }
        for (int j = start; j < end; j++) {
            java.lang.String t = tokens.get(j);
            int k = kind.get(j);
            if (containsBengali(t)) {
                bn++;
            } else if (k == 1 || k == 3) {
                bn++;
            } else if (k == 2) {
                java.lang.String lo = t.toLowerCase(java.util.Locale.US).replace('\u2019', '\'');
                if (lo.indexOf('\'') >= 0 || (!COLLISION_BANGLA.containsKey(lo) && !EXCEPTIONS.containsKey(lo))) {
                    en++;
                }
            } else if (k == 4 && "i".equalsIgnoreCase(t)) {
                en++;
            }
        }
        return bn == 0 && en >= 2;
    }

    /** Sentence-scoped English check (crosses commas, stops at sentence boundaries .?!।\n). */
    private static boolean isEnglishDominantSentence(
            java.util.ArrayList<java.lang.String> tokens,
            java.util.ArrayList<java.lang.Integer> kind,
            int idx) {
        int en = 0;
        int bn = 0;
        int start = idx;
        while (start > 0) {
            java.lang.String t = tokens.get(start - 1);
            if (t.length() == 1 && ".?!\u0964\n".indexOf(t.charAt(0)) >= 0) {
                break;
            }
            start--;
        }
        int end = idx;
        while (end < tokens.size()) {
            java.lang.String t = tokens.get(end);
            if (t.length() == 1 && ".?!\u0964\n".indexOf(t.charAt(0)) >= 0) {
                break;
            }
            end++;
        }
        for (int j = start; j < end; j++) {
            java.lang.String t = tokens.get(j);
            int k = kind.get(j);
            if (containsBengali(t)) {
                bn++;
            } else if (k == 1 || k == 3) {
                bn++;
            } else if (k == 2) {
                java.lang.String lo = t.toLowerCase(java.util.Locale.US).replace('\u2019', '\'');
                if (lo.indexOf('\'') >= 0 || (!COLLISION_BANGLA.containsKey(lo) && !EXCEPTIONS.containsKey(lo))) {
                    en++;
                }
            } else if (k == 4 && "i".equalsIgnoreCase(t)) {
                en++;
            }
        }
        return bn == 0 && en >= 2;
    }

    private static boolean hasAdjacentEnglishToken(
            java.util.ArrayList<java.lang.String> tokens,
            java.util.ArrayList<java.lang.Integer> kind,
            int idx) {
        for (int j = idx - 1; j >= 0; j--) {
            java.lang.String t = tokens.get(j);
            if (t.length() == 1 && java.lang.Character.isWhitespace(t.charAt(0))) {
                continue;
            }
            if (isPureEnglishNeighbor(t, kind.get(j))) {
                return true;
            }
            break;
        }
        for (int j = idx + 1; j < tokens.size(); j++) {
            java.lang.String t = tokens.get(j);
            if (t.length() == 1 && java.lang.Character.isWhitespace(t.charAt(0))) {
                continue;
            }
            if (isPureEnglishNeighbor(t, kind.get(j))) {
                return true;
            }
            break;
        }
        return false;
    }

    private static boolean isPureEnglishNeighbor(java.lang.String t, int k) {
        if (k != 2) {
            return false;
        }
        java.lang.String lo = t.toLowerCase(java.util.Locale.US).replace('\u2019', '\'');
        return !FORCE_BANGLA.contains(lo)
                && !COLLISION_BANGLA.containsKey(lo)
                && !EXCEPTIONS.containsKey(lo);
    }

    private static java.lang.String peekNextBanglaWord(
            java.util.ArrayList<java.lang.String> tokens,
            java.util.ArrayList<java.lang.Integer> kind,
            int idx) {
        for (int j = idx + 1; j < tokens.size(); j++) {
            java.lang.String t = tokens.get(j);
            if (isHorizontalWhitespace(t)) {
                continue;
            }
            if (containsBengali(t)) {
                return extractLastBengaliWord(t);
            }
            if (t.isEmpty() || !isLatinLetter(t.charAt(0)) || kind.get(j) == 6) {
                return null;
            }
            java.lang.String lo = t.toLowerCase(java.util.Locale.US).replace('\u2019', '\'');
            java.lang.String hit = EXCEPTIONS.get(lo);
            if (hit != null) {
                return hit;
            }
            hit = GboardRamblerTier1.get(lo);
            if (hit != null) {
                return hit;
            }
            hit = COLLISION_BANGLA.get(lo);
            if (hit != null) {
                if (!hasPureEnglishNeighborsOnBothSides(tokens, kind, j)) {
                    return hit;
                }
                java.lang.String collLoan =
                        com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.collisionEnglishLoan(lo);
                if (collLoan != null) {
                    return collLoan;
                }
            }
            hit = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.banglish(lo);
            if (hit != null) {
                return hit;
            }
            if (!ENGLISH.contains(lo)) {
                return convertTokenLoan(t, lo);
            }
            return GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(lo);
        }
        return null;
    }

    private static boolean hasPureEnglishNeighborsOnBothSides(
            java.util.ArrayList<java.lang.String> tokens,
            java.util.ArrayList<java.lang.Integer> kind,
            int idx) {
        boolean leftEn = false;
        for (int j = idx - 1; j >= 0; j--) {
            java.lang.String t = tokens.get(j);
            if (isHorizontalWhitespace(t)) {
                continue;
            }
            leftEn = isPureEnglishNeighbor(t, kind.get(j));
            break;
        }
        boolean rightEn = false;
        for (int j = idx + 1; j < tokens.size(); j++) {
            java.lang.String t = tokens.get(j);
            if (isHorizontalWhitespace(t)) {
                continue;
            }
            rightEn = isPureEnglishNeighbor(t, kind.get(j));
            break;
        }
        return leftEn && rightEn;
    }

    private static java.lang.String pickCollisionWord(
            java.util.ArrayList<java.lang.String> tokens,
            java.util.ArrayList<java.lang.Integer> kind,
            int idx,
            java.lang.String tok,
            java.lang.String lo,
            java.lang.String bnCand,
            java.lang.String prevBn,
            java.lang.String nextBn) {
        java.lang.String loanCand = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.collisionEnglishLoan(lo);
        if (loanCand == null) {
            loanCand = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.loanTableDirect(lo);
        }
        if (loanCand == null) {
            loanCand = convertTokenLoan(tok, lo);
        }
        if (loanCand == null) {
            return bnCand;
        }
        boolean leftPureEn = false;
        boolean leftBn = false;
        for (int j = idx - 1; j >= 0; j--) {
            java.lang.String t = tokens.get(j);
            if (isHorizontalWhitespace(t)) {
                continue;
            }
            if (containsBengali(t) || kind.get(j) == 1 || kind.get(j) == 3) {
                leftBn = true;
            } else if (isPureEnglishNeighbor(t, kind.get(j))) {
                leftPureEn = true;
            }
            break;
        }
        boolean rightPureEn = false;
        boolean rightBn = false;
        for (int j = idx + 1; j < tokens.size(); j++) {
            java.lang.String t = tokens.get(j);
            if (isHorizontalWhitespace(t)) {
                continue;
            }
            if (containsBengali(t) || kind.get(j) == 1 || kind.get(j) == 3) {
                rightBn = true;
            } else if (isPureEnglishNeighbor(t, kind.get(j))) {
                rightPureEn = true;
            }
            break;
        }
        if (leftPureEn && rightPureEn) {
            return loanCand;
        }
        // Check if current clause has definite Bangla/Banglish evidence
        int clauseBn = 0;
        for (int j = idx - 1; j >= 0; j--) {
            java.lang.String t = tokens.get(j);
            if (t.length() == 1 && ".?!\u0964\n,;:".indexOf(t.charAt(0)) >= 0) {
                break;
            }
            if (containsBengali(t) || kind.get(j) == 1 || kind.get(j) == 3) {
                clauseBn++;
            }
        }
        for (int j = idx + 1; j < tokens.size(); j++) {
            java.lang.String t = tokens.get(j);
            if (t.length() == 1 && ".?!\u0964\n,;:".indexOf(t.charAt(0)) >= 0) {
                break;
            }
            if (containsBengali(t) || kind.get(j) == 1 || kind.get(j) == 3) {
                clauseBn++;
            }
        }
        if (clauseBn == 0
                && (leftPureEn
                        || rightPureEn
                        || isEnglishDominantClause(tokens, kind, idx)
                        || isEnglishDominantSentence(tokens, kind, idx))) {
            return loanCand;
        }
        if (!leftPureEn && !rightPureEn) {
            return bnCand;
        }
        if (leftBn || rightBn || clauseBn >= 1) {
            if (GboardRamblerBanglaLM.isLoaded()) {
                double bnScore = GboardRamblerBanglaLM.contextScore(prevBn, bnCand, nextBn);
                double loanScore = GboardRamblerBanglaLM.contextScore(prevBn, loanCand, nextBn);
                return bnScore >= loanScore - 0.50 ? bnCand : loanCand;
            }
            return bnCand;
        }
        return loanCand;
    }

    private static boolean isFollowedByDigitToken(
            java.util.ArrayList<java.lang.String> tokens,
            int idx) {
        for (int j = idx + 1; j < tokens.size(); j++) {
            java.lang.String t = tokens.get(j);
            if (isHorizontalWhitespace(t)) {
                continue;
            }
            if (t.isEmpty()) {
                return false;
            }
            char c = t.charAt(0);
            return (c >= '0' && c <= '9') || (c >= '\u09e6' && c <= '\u09ef');
        }
        return false;
    }

    private static boolean isHyphenOrDashToken(java.lang.String s) {
        if (s == null || s.length() != 1) {
            return false;
        }
        char ch = s.charAt(0);
        return ch == '-' || ch == '\u2010' || ch == '\u2011' || ch == '\u2012'
                || ch == '\u2013' || ch == '\u2014' || ch == '\u2212';
    }

    private static boolean isPureBanglaHyphenEnclitic(java.util.ArrayList<java.lang.String> tokens, int idx) {
        if (idx < 2 || !isHyphenOrDashToken(tokens.get(idx - 1))) {
            return false;
        }
        if (idx + 1 < tokens.size() && isHyphenOrDashToken(tokens.get(idx + 1))) {
            return false;
        }
        java.lang.String prev = tokens.get(idx - 2);
        if (prev == null || prev.isEmpty()) {
            return false;
        }
        char last = prev.charAt(prev.length() - 1);
        if (!(isLatinLetter(last) || (last >= '0' && last <= '9') || (last >= '\u0980' && last <= '\u09ff'))) {
            return false;
        }
        java.lang.String tok = tokens.get(idx);
        java.lang.String lo = tok.toLowerCase(java.util.Locale.US);
        if (isEnglishHyphenCompound(prev.toLowerCase(java.util.Locale.US), lo)) {
            return false;
        }
        if (("a".equals(lo) || "e".equals(lo)) && !tok.equals(lo)) {
            return false;
        }
        if (("i".equals(lo) || "o".equals(lo)) && (!tok.equals(lo) || prev.length() < 3)) {
            return false;
        }
        return "i".equals(lo) || "o".equals(lo) || "e".equals(lo) || "a".equals(lo)
                || "ta".equals(lo) || "ti".equals(lo) || "te".equals(lo) || "ke".equals(lo)
                || "er".equals(lo) || "ra".equals(lo) || "der".equals(lo)
                || "tay".equals(lo) || "tar".equals(lo) || "tuku".equals(lo)
                || "take".equals(lo) || "tate".equals(lo)
                || "gulo".equals(lo) || "gula".equals(lo)
                || "gulor".equals(lo) || "gulote".equals(lo) || "guloke".equals(lo)
                || "to".equals(lo) || "na".equals(lo);
    }

    private static boolean isEnglishHyphenCompound(java.lang.String left, java.lang.String right) {
        if (("up".equals(left) || "go".equals(left) || "how".equals(left) || "one".equals(left) || "day".equals(left)
                || "face".equals(left) || "end".equals(left) || "peer".equals(left) || "door".equals(left)
                || "step".equals(left) || "side".equals(left) || "back".equals(left) || "head".equals(left))
                && "to".equals(right)) {
            return true;
        }
        if (("double".equals(left) || "re".equals(left) || "in".equals(left) || "out".equals(left) || "up".equals(left))
                && "take".equals(right)) {
            return true;
        }
        return ("e".equals(left) && "mail".equals(right))
                || ("wi".equals(left) && "fi".equals(right))
                || ("add".equals(left) && "on".equals(right))
                || ("opt".equals(left) && "in".equals(right))
                || ("log".equals(left) && "in".equals(right))
                || ("sign".equals(left) && "in".equals(right))
                || ("built".equals(left) && "in".equals(right))
                || ("check".equals(left) && "in".equals(right))
                || ("co".equals(left) && "op".equals(right));
    }

    private static java.lang.String renderPureBanglaHyphenEnclitic(java.lang.String tok) {
        java.lang.String lo = tok.toLowerCase(java.util.Locale.US);
        if ("i".equals(lo)) return "\u0987";
        if ("o".equals(lo)) return "\u0993";
        if ("e".equals(lo) || "a".equals(lo)) return "\u098f";
        if ("ta".equals(lo)) return "\u099f\u09be";
        if ("ti".equals(lo)) return "\u099f\u09bf";
        if ("te".equals(lo)) return "\u09a4\u09c7";
        if ("ke".equals(lo)) return "\u0995\u09c7";
        if ("er".equals(lo)) return "\u098f\u09b0";
        if ("ra".equals(lo)) return "\u09b0\u09be";
        if ("der".equals(lo)) return "\u09a6\u09c7\u09b0";
        if ("tay".equals(lo)) return "\u099f\u09be\u09af\u09bc";
        if ("tar".equals(lo)) return "\u099f\u09be\u09b0";
        if ("tuku".equals(lo)) return "\u099f\u09c1\u0995\u09c1";
        if ("take".equals(lo)) return "\u099f\u09be\u0995\u09c7";
        if ("tate".equals(lo)) return "\u099f\u09be\u09a4\u09c7";
        if ("gulo".equals(lo)) return "\u0997\u09c1\u09b2\u09cb";
        if ("gula".equals(lo)) return "\u0997\u09c1\u09b2\u09be";
        if ("gulor".equals(lo)) return "\u0997\u09c1\u09b2\u09cb\u09b0";
        if ("gulote".equals(lo)) return "\u0997\u09c1\u09b2\u09cb\u09a4\u09c7";
        if ("guloke".equals(lo)) return "\u0997\u09c1\u09b2\u09cb\u0995\u09c7";
        if ("to".equals(lo)) return "\u09a4\u09cb";
        if ("na".equals(lo)) return "\u09a8\u09be";
        return null;
    }

    private static boolean isAllCapsAcronymToken(java.lang.String tok, java.lang.String lo) {
        if (tok == null || tok.length() < 2 || tok.length() > 5) {
            return false;
        }
        for (int i = 0; i < tok.length(); i++) {
            char c = tok.charAt(i);
            if (c < 'A' || c > 'Z') {
                return false;
            }
        }
        return !GboardRamblerSentenceLang.bnWord(lo);
    }

    private static boolean isAllCapsBanglishClause(
            java.util.ArrayList<java.lang.String> tokens,
            java.util.ArrayList<java.lang.Integer> kind,
            int idx) {
        int start = idx;
        while (start > 0) {
            java.lang.String t = tokens.get(start - 1);
            if (t.length() == 1 && ".?!\u0964\n,;:".indexOf(t.charAt(0)) >= 0) {
                break;
            }
            start--;
        }
        int end = idx + 1;
        while (end < tokens.size()) {
            java.lang.String t = tokens.get(end);
            if (t.length() == 1 && ".?!\u0964\n,;:".indexOf(t.charAt(0)) >= 0) {
                break;
            }
            end++;
        }
        int multiLatin = 0;
        boolean hasLongBangla = false;
        java.util.Set<java.lang.String> enDict = ENGLISH;
        for (int j = start; j < end; j++) {
            if (kind.get(j) == 6) {
                continue;
            }
            java.lang.String t = tokens.get(j);
            if (t.length() < 2 || !isLatinLetter(t.charAt(0))) {
                continue;
            }
            multiLatin++;
            java.lang.String lo = t.toLowerCase(java.util.Locale.US).replace('\u2019', '\'');
            if (!t.equals(t.toUpperCase(java.util.Locale.US)) || lo.equals(t)) {
                return false;
            }
            if (GboardRamblerSentenceLang.EN_GRAM.contains(lo)
                    || GboardRamblerSentenceLang.EN_SLANG.contains(lo)) {
                return false;
            }
            boolean isBnCore = GboardRamblerSentenceLang.BN_GRAM.contains(lo)
                    || GboardRamblerSentenceLang.BN_CONTENT.contains(lo)
                    || GboardRamblerSentenceLang.DEMOTION_EXEMPT.contains(lo)
                    || EXCEPTIONS.containsKey(lo);
            if (enDict != null && enDict.contains(lo)
                    && !isBnCore
                    && !GboardRamblerSentenceLang.COLLISION.contains(lo)
                    && !GboardRamblerSentenceLang.CONTEXT.contains(lo)) {
                return false;
            }
            if (lo.length() >= 4 && isBnCore) {
                hasLongBangla = true;
            }
        }
        return multiLatin >= 2 && hasLongBangla;
    }

    public static void recordEngine(java.lang.Object obj) {
        java.lang.String obj2;
        if (obj == null) {
            obj2 = "null";
        } else {
            try {
                obj2 = obj.toString();
            } catch (java.lang.Throwable th) {
                lastVoiceEngine = "error";
                return;
            }
        }
        lastVoiceEngine = obj2;
    }

    public static java.lang.String engineDiagString() {
        java.lang.String str = lastVoiceEngine;
        java.lang.StringBuilder sb = new java.lang.StringBuilder("engine=");
        if (str == null) {
            str = "none-yet";
        }
        return sb.append(str).toString();
    }
}
