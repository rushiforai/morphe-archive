package com.akshaykadam.pixelboard.extension.rambler;

public final class GboardRamblerScriptFix {
    private static final java.lang.String ANUSVARA = "ং";
    private static final java.lang.String[][] CONSONANTS;
    static java.util.HashSet<java.lang.String> ENGLISH = null;
    private static final java.util.Map<java.lang.String, java.lang.String> EXCEPTIONS;
    private static final java.util.HashSet<java.lang.String> FORCE_BANGLA = new java.util.HashSet<>(java.util.Arrays.asList("aj", "na", "to", "re", "ta", "te", "ke", "je", "se", "bo", "lo", "ami", "ki", "rat", "bangladesh", "dhaka", "boi", "ek", "do", "de", "dei", "office"));
    private static final java.lang.String HASANTA = "্";
    private static final java.util.HashSet<java.lang.String> JHA_WORDS;
    private static final java.util.HashSet<java.lang.String> JOIN_PAIRS;
    static final java.util.HashSet<java.lang.String> KEEP_TOKENS;
    private static final java.lang.String O_KAR = "ো";
    private static final java.lang.String[][] PHRASE_JOINS;
    private static final java.lang.String TAG = "RamblerScriptFix";
    static final java.util.regex.Pattern URL_SPAN;
    private static final java.lang.String[][] VOWELS;
    private static java.util.ArrayList<java.lang.String> diagBuffer;
    private static java.text.SimpleDateFormat diagSdf;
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

    static void addDiag(java.lang.String str) {
        if (com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings.isDiagArmed()) {
            try {
                java.util.ArrayList<java.lang.String> arrayList = diagBuffer;
                if (arrayList == null) {
                    arrayList = new java.util.ArrayList<>();
                    diagBuffer = arrayList;
                }
                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                java.text.SimpleDateFormat simpleDateFormat = diagSdf;
                if (simpleDateFormat == null) {
                    simpleDateFormat = new java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.US);
                    diagSdf = simpleDateFormat;
                }
                sb.append(simpleDateFormat.format(new java.util.Date()));
                sb.append(" ");
                sb.append(str);
                java.lang.String sb2 = sb.toString();
                if (arrayList.size() >= 400) {
                    arrayList.remove(0);
                }
                arrayList.add(sb2);
            } catch (java.lang.Throwable th) {
            }
        }
    }

    static void addDiag2(java.lang.String str, java.lang.String str2) {
        if (com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings.isDiagArmed()) {
            try {
                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                sb.append(str);
                sb.append(":");
                if (str2 == null) {
                    str2 = "null";
                }
                sb.append(str2);
                addDiag(sb.toString());
            } catch (java.lang.Throwable th) {
            }
        }
    }

    private static void appendProbe(java.lang.StringBuilder sb, android.view.inputmethod.InputMethodSubtype inputMethodSubtype, java.lang.String str) {
        try {
            sb.append(" ");
            sb.append(str);
            sb.append("=");
            java.lang.String extraValueOf = inputMethodSubtype.getExtraValueOf(str);
            if (extraValueOf == null) {
                extraValueOf = "null";
            }
            sb.append(extraValueOf);
        } catch (java.lang.Throwable th) {
        }
    }

    private static void appendSubtype(java.lang.StringBuilder sb, android.view.inputmethod.InputMethodSubtype inputMethodSubtype, android.content.Context context) {
        if (inputMethodSubtype != null) {
            try {
                sb.append("  [locale=");
                java.lang.String locale = inputMethodSubtype.getLocale();
                if (locale == null) {
                    locale = "null";
                }
                sb.append(locale);
                sb.append(" extras=");
                java.lang.String extraValue = inputMethodSubtype.getExtraValue();
                if (extraValue == null) {
                    extraValue = "null";
                }
                sb.append(extraValue);
                sb.append(" hash=");
                sb.append(inputMethodSubtype.hashCode());
                sb.append(" mode=");
                java.lang.String mode = inputMethodSubtype.getMode();
                if (mode == null) {
                    mode = "null";
                }
                sb.append(mode);
                if (android.os.Build.VERSION.SDK_INT >= 34) {
                    sb.append(" tag=");
                    java.lang.String languageTag = inputMethodSubtype.getLanguageTag();
                    if (languageTag == null) {
                        languageTag = "null";
                    }
                    sb.append(languageTag);
                }
                sb.append(" name=");
                java.lang.CharSequence displayName = inputMethodSubtype.getDisplayName(context, context.getPackageName(), context.getApplicationInfo());
                if (displayName == null) {
                    displayName = "null";
                }
                sb.append(displayName);
                appendProbe(sb, inputMethodSubtype, "KeyboardLayoutSet");
                appendProbe(sb, inputMethodSubtype, "pk");
                appendProbe(sb, inputMethodSubtype, "pk_language_tag");
                appendProbe(sb, inputMethodSubtype, "languageTag");
                appendProbe(sb, inputMethodSubtype, "layout");
                sb.append("]\n");
            } catch (java.lang.Throwable th) {
            }
        }
    }

    static int classifyLayout3(java.lang.String str, java.lang.String str2, int i) {
        if ((str == null ? "" : str.toLowerCase(java.util.Locale.US)).startsWith("bn")) {
            return ((str2 == null ? "" : str2.toLowerCase(java.util.Locale.US)).startsWith("en") || i == -486158728) ? 2 : 1;
        }
        return 3;
    }

    static java.lang.String convertToken(java.lang.String str, java.lang.String str2) {
        return com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.token(str, str2);
    }

    static java.lang.String convertTokenLoan(java.lang.String str, java.lang.String str2) {
        java.lang.String voice2 = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.voice2(str, str2);
        if (voice2 != null) {
            return voice2;
        }
        java.util.HashSet<java.lang.String> hashSet = ENGLISH;
        if (hashSet == null || !hashSet.contains(str2)) {
            return convertToken(str, str2);
        }
        java.lang.String replaceAll = str.toLowerCase().replaceAll("([bcdfgklmnprstz])\\1", "$1").replaceAll("t(?!h)", "T").replaceAll("d(?!h)", "D");
        return convertToken(replaceAll, replaceAll.toLowerCase());
    }

    private static void dumpDiagToDownloads(android.content.Context context) {
        java.io.OutputStream openOutputStream;
        java.util.List<android.view.inputmethod.InputMethodSubtype> enabledInputMethodSubtypeList;
        if (context != null) {
            try {
                if (android.os.Build.VERSION.SDK_INT >= 29) {
                    java.lang.StringBuilder sb = new java.lang.StringBuilder();
                    sb.append("Rambler Bangla diag ");
                    sb.append(new java.util.Date().toString());
                    sb.append("\npkg=");
                    sb.append(context.getPackageName());
                    sb.append(" sdk=");
                    sb.append(android.os.Build.VERSION.SDK_INT);
                    sb.append("\n");
                    android.view.inputmethod.InputMethodManager inputMethodManager = (android.view.inputmethod.InputMethodManager) context.getSystemService("input_method");
                    if (inputMethodManager != null) {
                        sb.append("current subtype:\n");
                        appendSubtype(sb, inputMethodManager.getCurrentInputMethodSubtype(), context);
                        sb.append("all enabled subtypes for this IME:\n");
                        java.lang.String packageName = context.getPackageName();
                        java.util.List<android.view.inputmethod.InputMethodInfo> inputMethodList = inputMethodManager.getInputMethodList();
                        if (inputMethodList != null) {
                            int size = inputMethodList.size();
                            int i = 0;
                            while (true) {
                                if (i >= size) {
                                    break;
                                }
                                android.view.inputmethod.InputMethodInfo inputMethodInfo = inputMethodList.get(i);
                                if (inputMethodInfo == null || !packageName.equals(inputMethodInfo.getPackageName())) {
                                    i++;
                                } else if (inputMethodInfo != null && (enabledInputMethodSubtypeList = inputMethodManager.getEnabledInputMethodSubtypeList(inputMethodInfo, true)) != null) {
                                    int size2 = enabledInputMethodSubtypeList.size();
                                    for (int i2 = 0; i2 < size2; i2++) {
                                        appendSubtype(sb, enabledInputMethodSubtypeList.get(i2), context);
                                    }
                                }
                            }
                        }
                    }
                    sb.append("--- ring buffer ---\n");
                    java.util.ArrayList<java.lang.String> arrayList = diagBuffer;
                    if (arrayList != null) {
                        int size3 = arrayList.size();
                        for (int i3 = 0; i3 < size3; i3++) {
                            sb.append(arrayList.get(i3));
                            sb.append("\n");
                        }
                    }
                    java.lang.String str = "RamblerBangla-diag-" + new java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US).format(new java.util.Date()) + ".txt";
                    android.content.ContentValues contentValues = new android.content.ContentValues();
                    contentValues.put("_display_name", str);
                    contentValues.put("mime_type", "text/plain");
                    contentValues.put("relative_path", "Download/");
                    android.content.ContentResolver contentResolver = context.getContentResolver();
                    android.net.Uri insert = contentResolver.insert(android.provider.MediaStore.Downloads.getContentUri("external_primary"), contentValues);
                    if (insert == null || (openOutputStream = contentResolver.openOutputStream(insert)) == null) {
                        return;
                    }
                    openOutputStream.write(sb.toString().getBytes("UTF-8"));
                    openOutputStream.close();
                    android.widget.Toast.makeText(context, "Rambler diag saved to Downloads", 0).show();
                }
            } catch (java.lang.Throwable th) {
            }
        }
    }

    private static void logSubtype3(java.lang.String str, java.lang.String str2, java.lang.String str3, int i, int i2) {
        if (com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings.isDiagArmed()) {
            try {
                java.lang.StringBuilder sb = new java.lang.StringBuilder("subtype locale=");
                if (str == null) {
                    str = "null";
                }
                sb.append(str);
                sb.append(" extras=");
                if (str2 == null) {
                    str2 = "null";
                }
                sb.append(str2);
                sb.append(" tag=");
                if (str3 == null) {
                    str3 = "null";
                }
                sb.append(str3);
                sb.append(" hash=");
                sb.append(i);
                sb.append(" -> k");
                sb.append(i2);
                addDiag(sb.toString());
            } catch (java.lang.Throwable th) {
            }
        }
    }

    public static void onDiagToggled(boolean z) {
        if (z) {
            java.util.ArrayList<java.lang.String> arrayList = diagBuffer;
            if (arrayList != null) {
                arrayList.clear();
                return;
            }
            return;
        }
        android.content.Context currentApplication = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings.currentApplication();
        if (currentApplication != null) {
            dumpDiagToDownloads(currentApplication);
        }
    }

    public static java.lang.String processVoice(java.lang.String str) {
        com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.enterVoice();
        try {
            return com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.exitText(str, process(str, null, true));
        } finally {
            com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.exitVoice();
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
        hashMap.put("kortesi", "করতেছি");
        hashMap.put("boltesi", "বলতেছি");
        hashMap.put("boltese", "বলতেছে");
        hashMap.put("likhtese", "লিখতেছে");
        hashMap.put("thikmoto", "ঠিকমতো");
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
        hashMap.put("asben", "আসবেন");
        hashMap.put("asho", "আসো");
        hashMap.put("aslo", "আসলো");
        hashMap.put("asole", "আসলে");
        hashMap.put("asol", "আসল");
        hashMap.put("ashun", "আসুন");
        hashMap.put("basha", "বাসা");
        hashMap.put("borsha", "বর্ষা");
        hashMap.put("tomake", "তোমাকে");
        hashMap.put("tomar", "তোমার");
        hashMap.put("tomay", "তোমায়");
        hashMap.put("tomader", "তোমাদের");
        hashMap.put("kono", "কোনো");
        hashMap.put("boro", "বড়ো");
        hashMap.put("chhoto", "ছোট");
        hashMap.put("choto", "ছোট");
        hashMap.put("koto", "কত");
        hashMap.put("joto", "যত");
        hashMap.put("toto", "তত");
        hashMap.put("oto", "অত");
        hashMap.put("shoto", "শত");
        hashMap.put("mota", "মত");
        hashMap.put("howa", "হওয়া");
        hashMap.put("kew", "কেউ");
        hashMap.put("keu", "কেউ");
        hashMap.put("kothao", "কোথাও");
        hashMap.put("kothay", "কোথায়");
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
        hashMap.put("porche", "পড়ছে");
        hashMap.put("jabo", "যাব");
        hashMap.put("jawa", "যাওয়া");
        hashMap.put("jawar", "যাওয়ার");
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
        hashMap.put("ekdom", "একদম");
        hashMap.put("beshirbhag", "বেশিরভাগ");
        hashMap.put("beshibhag", "বেশিরভাগ");
        hashMap.put("purata", "পুরাটা");
        hashMap.put("purota", "পুরোটা");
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
        hashMap.put("moto", "মতো");
        hashMap.put("kobe", "কবে");
        hashMap.put("tor", "তোর");
        hashMap.put("tate", "তাতে");
        hashMap.put("ashte", "আস্তে");
        hashMap.put("bolsi", "বলছি");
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
        JOIN_PAIRS = new java.util.HashSet<>(java.util.Arrays.asList("kk", "tt", "dd", "nn", "pp", "mm", "bb", "gg", "jj", "ll", "ss", "cc", "TT", "DD", "NN", "chchh", "chch", "cchh", "chhchh", "kr", "gr", "tr", "dr", "pr", "br", "sr", "Sr", "ky", "gy", "cy", "ty", "py", "by", "ny", "ly", "tn", "tv", "db", "nd", "ndh", "nt", "nT", "nD", "nDh", "nk", "ng", "ns", "nsh", "mp", "mb", "lp", "sk", "st", "sth", "sT", "sTh", "sp", "sm", "sn", "ShT", "ShTh", "ShN", "kt", "pt", "bd", "ddh", "gd", "gdh", "Ngk", "Ngg", "NYc", "NYch", "NYjh", "NTh", "ND", "NDh", "rn", "rT", "rg"));
        JHA_WORDS = new java.util.HashSet<>(java.util.Arrays.asList("aj", "ajke", "ajker", "laj", "kaj", "kaje", "kajer", "kajta", "kajei", "kajgulo", "baje", "bajey", "bajano", "sahaj", "sahaje", "nijer", "nijei", "nije", "nij", "nijke", "nijeder", "nijera", "taja", "tajar", "sajano", "sajai", "sajiye", "sajan", "dujon", "dujone", "dujonke", "bijoy", "bijoyer", "gajor", "jamai", "jani", "jano", "jana", "jante", "jantam", "janen", "janbe", "janiye", "janiyechi", "janlam", "janlen", "janano", "janai", "januk", "janey", "jiniser", "jinishgulo", "jibon", "jibone", "jayga", "jaygay", "jol", "jole", "jal", "jala", "jobab", "jobabe", "jotil", "joruri", "jomi", "jomin", "jomir", "jama", "jamar", "janala", "janalay", "joy", "jago", "jaga", "jagte", "jagche", "jagiye", "jagchhe", "jaglam", "jorimana", "joriman"));
        KEEP_TOKENS = new java.util.HashSet<>(java.util.Arrays.asList("melbourne", "sydney", "australia", "london", "dubai", "singapore", "tokyo", "paris", "perth", "brisbane", "adelaide", "america", "canada", "victoria"));
        VOWELS = new java.lang.String[][]{new java.lang.String[]{"aa", "আ", "া"}, new java.lang.String[]{"a", "আ", "া"}, new java.lang.String[]{"ee", "ই", "ি"}, new java.lang.String[]{"ii", "ঈ", "ী"}, new java.lang.String[]{"I", "ঈ", "ী"}, new java.lang.String[]{"i", "ই", "ি"}, new java.lang.String[]{"uu", "ঊ", "ু"}, new java.lang.String[]{"oo", "উ", "ু"}, new java.lang.String[]{"U", "ঊ", "ূ"}, new java.lang.String[]{"u", "উ", "ু"}, new java.lang.String[]{"E", "এ", "ে"}, new java.lang.String[]{"e", "এ", "ে"}, new java.lang.String[]{"oi", "ঐ", "ৈ"}, new java.lang.String[]{"OI", "ঐ", "ৈ"}, new java.lang.String[]{"ou", "ঔ", "ৌ"}, new java.lang.String[]{"OU", "ঔ", "ৌ"}, new java.lang.String[]{"ow", "ঔ", "ৌ"}, new java.lang.String[]{"O", "ও", O_KAR}, new java.lang.String[]{"o", "অ", ""}};
        CONSONANTS = new java.lang.String[][]{new java.lang.String[]{"kSh", "ক্ষ"}, new java.lang.String[]{"chh", "ছ"}, new java.lang.String[]{"Ng", "ঙ"}, new java.lang.String[]{"kh", "খ"}, new java.lang.String[]{"k", "ক"}, new java.lang.String[]{"gh", "ঘ"}, new java.lang.String[]{"g", "গ"}, new java.lang.String[]{"sh", "শ"}, new java.lang.String[]{"ch", "চ"}, new java.lang.String[]{"jh", "ঝ"}, new java.lang.String[]{"j", "য"}, new java.lang.String[]{"NY", "ঞ"}, new java.lang.String[]{"Th", "ঠ"}, new java.lang.String[]{"T", "ট"}, new java.lang.String[]{"Dh", "ঢ"}, new java.lang.String[]{"D", "ড"}, new java.lang.String[]{"N", "ণ"}, new java.lang.String[]{"th", "থ"}, new java.lang.String[]{"t", "ত"}, new java.lang.String[]{"dh", "ধ"}, new java.lang.String[]{"d", "দ"}, new java.lang.String[]{"n", "ন"}, new java.lang.String[]{"ph", "ফ"}, new java.lang.String[]{"p", "প"}, new java.lang.String[]{"f", "ফ"}, new java.lang.String[]{"bh", "ভ"}, new java.lang.String[]{"b", "ব"}, new java.lang.String[]{"v", "ভ"}, new java.lang.String[]{"m", "ম"}, new java.lang.String[]{"z", "জ"}, new java.lang.String[]{"r", "র"}, new java.lang.String[]{"l", "ল"}, new java.lang.String[]{"Sh", "ষ"}, new java.lang.String[]{"S", "শ"}, new java.lang.String[]{"s", "স"}, new java.lang.String[]{"h", "হ"}, new java.lang.String[]{"Rh", "ঢ়"}, new java.lang.String[]{"R", "ড়"}, new java.lang.String[]{"Y", "য়"}, new java.lang.String[]{"y", "য়"}, new java.lang.String[]{"q", "ক"}, new java.lang.String[]{"w", "ও"}};
        URL_SPAN = java.util.regex.Pattern.compile("https?://\\S+|\\S+@\\S+\\.[A-Za-z]{2,}|(?:[A-Za-z0-9-]+\\.)+[A-Za-z]{2,}(?:[/?#]\\S*)?");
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
        java.lang.String processInternal = processInternal(str, locale, z);
        if (str != null && processInternal != null) {
            com.akshaykadam.pixelboard.extension.rambler.GboardRamblerDiag.bump(processInternal.equals(str) ? "diag_process_unchanged" : "diag_process_changed");
        }
        return processInternal;
    }

    private static java.lang.String processInternal(java.lang.String input, java.util.Locale locale, boolean isVoice) {
        if (input != null && "ramblerdiag".equals(input)) {
            if (GboardRamblerScriptFixSettings.isDiagArmed()) {
                dumpDiagToDownloads(GboardRamblerScriptFixSettings.currentApplication());
                GboardRamblerScriptFixSettings.setDiagArmed(false);
            } else {
                GboardRamblerScriptFixSettings.setDiagArmed(true);
                if (diagBuffer != null) {
                    diagBuffer.clear();
                }
                android.content.Context app = GboardRamblerScriptFixSettings.currentApplication();
                if (app != null) {
                    android.widget.Toast.makeText(app, "Rambler diag armed - reproduce now, then type ramblerdiag again", android.widget.Toast.LENGTH_LONG).show();
                }
            }
        }
        addDiag2(isVoice ? "voice-in" : "typing-in", input);
        if (input == null || input.isEmpty()) {
            return input;
        }
        java.lang.String text = input;
        try {
            int layout = currentLayout3();
            if (isVoice) {
                if (!GboardRamblerScriptFixSettings.isEnabled()) {
                    addDiag("gate:mod-disabled");
                    return input;
                }
                if (layout == 3) {
                    addDiag("gate:voice-k3");
                    return input;
                }
            } else if (!gateOpen(locale)) {
                addDiag("gate:closed-typing");
                return input;
            }
            boolean banglaOnlyLayout = (layout == 1);
            boolean voiceMultilingual = isVoice && (layout == 2);
            if (!containsLatin(input)) {
                if (containsBengali(input) && (banglaOnlyLayout || voiceMultilingual)) {
                    java.lang.String normalizedBn = GboardRamblerBanglaNormalizer.normalize(input, banglaOnlyLayout);
                    if (!normalizedBn.equals(input)) {
                        addDiag2("out-bn-normalized", normalizedBn);
                        GboardRamblerScriptFixSettings.incrementConverted();
                    }
                    return normalizedBn;
                }
                addDiag("skip:no-latin");
                return input;
            }
            if (ensureDictionary() == 0) {
                addDiag("skip:dict-fail");
                return input;
            }
            text = joinSplitPhrases(input);
            if (voiceMultilingual) {
                return GboardRamblerBanglaNormalizer.normalize(GboardRamblerSegmentLock.process(text), false);
            }

            int len = text.length();
            boolean[] protectedChar = new boolean[len];
            java.util.regex.Matcher urlMatcher = URL_SPAN.matcher(text);
            while (urlMatcher.find()) {
                for (int p = urlMatcher.start(); p < urlMatcher.end() && p < len; p++) {
                    protectedChar[p] = true;
                }
            }
            java.util.regex.Matcher timeMatcher = GboardRamblerSegmentLock.TIME_SUFFIX.matcher(text);
            while (timeMatcher.find()) {
                for (int p = timeMatcher.start(); p < timeMatcher.end() && p < len; p++) {
                    protectedChar[p] = true;
                }
            }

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
                            java.lang.String curatedContraction =
                                    com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(lo);
                            if (curatedContraction != null) {
                                conv = curatedContraction;
                                k = 1;
                            }
                        } else if (!hasInternalUpper(tok)) {
                            boolean apostropheBefore = idx > 0 && (text.charAt(idx - 1) == '\'' || text.charAt(idx - 1) == '\u2019');
                            boolean apostropheAfter = end < len && (text.charAt(end) == '\'' || text.charAt(end) == '\u2019');
                            if (!apostropheBefore && !apostropheAfter) {
                                if (banglaOnlyLayout && FORCE_BANGLA.contains(lo)) {
                                    conv = convertToken(isVoice ? lo : tok, lo);
                                    k = conv != null ? 1 : 0;
                                } else if (ENGLISH.contains(lo)) {
                                    if (KEEP_TOKENS.contains(lo)) {
                                        k = FORCE_BANGLA.contains(lo) ? 3 : 2;
                                    } else {
                                        k = 2;
                                    }
                                } else if (KEEP_TOKENS.contains(lo)) {
                                    k = FORCE_BANGLA.contains(lo) ? 3 : 2;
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
                if (!text.equals(input)) {
                    GboardRamblerDiag.bump("diag_join_only");
                }
                addDiag("out-unchanged");
                return input;
            }

            java.lang.StringBuilder sb = new java.lang.StringBuilder(len + 16);
            int convertedCount = 0;
            for (int i = 0; i < tokens.size(); i++) {
                java.lang.String tok = tokens.get(i);
                int k = kind.get(i);
                if (k == 6 || (tok.length() <= 1 && !isLatinLetter(tok.charAt(0)))) {
                    sb.append(tok);
                    continue;
                }
                java.lang.String outTok;
                if (tok.length() == 1) {
                    java.lang.String lo = tok.toLowerCase(java.util.Locale.US);
                    boolean afterHyphen = i > 0 && "-".equals(tokens.get(i - 1));
                    if (lo.equals("a")) {
                        outTok = "\u0986";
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
                } else {
                    java.lang.String lo = tok.toLowerCase(java.util.Locale.US).replace('\u2019', '\'');
                    // Pure Bangla priority: curated Bengali EXCEPTIONS -> curated loan overrides -> LoanSpell OVERRIDE -> 2,265-word Avro Tier-1 -> mapped -> LoanTable/transliterator
                    outTok = EXCEPTIONS.get(lo);
                    if (outTok == null) {
                        outTok = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(lo);
                    }
                    if (outTok == null) {
                        outTok = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.OVERRIDE.get(lo);
                    }
                    if (outTok == null) {
                        outTok = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerTier1.get(lo);
                    }
                    if (outTok == null) {
                        outTok = mapped.get(i);
                    }
                    if (outTok == null) {
                        outTok = convertTokenLoan(tok, lo);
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
                    sb.append(outTok);
                    convertedCount++;
                } else {
                    sb.append(tok);
                }
            }
            if (convertedCount == 0) {
                if (!text.equals(input)) {
                    GboardRamblerDiag.bump("diag_join_only");
                }
                if (containsBengali(input) && banglaOnlyLayout) {
                    return GboardRamblerBanglaNormalizer.normalize(input, true);
                }
                addDiag("out-unchanged");
                return input;
            }
            java.lang.String result = GboardRamblerBanglaNormalizer.normalize(sb.toString(), banglaOnlyLayout);
            logi("converted=" + convertedCount + " in=[" + abbrev(text) + "] out=[" + abbrev(result) + "]");
            addDiag2("out-converted", result);
            GboardRamblerScriptFixSettings.incrementConverted();
            return result;
        } catch (java.lang.Throwable th) {
            logw(th);
            return text;
        }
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
            java.lang.String extraValue = currentInputMethodSubtype.getExtraValue();
            i = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLayoutPair.adjust(classifyLayout3(locale, languageTag, hashCode), locale, languageTag);
            logSubtype3(locale, extraValue, languageTag, hashCode, i);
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
        com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.preload();
        int voiceLockKind = voiceLockKind();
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

    private static boolean packTagStartsWith(java.lang.Object obj, java.lang.String str) {
        if (obj == null) {
            return false;
        }
        try {
            java.lang.Object obj2 = obj.getClass().getField("n").get(obj);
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

    static java.lang.String abbrev(java.lang.String str) {
        return str.length() <= 120 ? str : java.lang.String.valueOf(str.substring(0, 120)) + "...";
    }

    private static java.lang.String joinSplitPhrases(java.lang.String str) {
        for (java.lang.String[] strArr : PHRASE_JOINS) {
            str = replaceWordIgnoreCase(str, strArr[0], strArr[1]);
        }
        return str;
    }

    private static java.lang.String replaceWordIgnoreCase(java.lang.String str, java.lang.String str2, java.lang.String str3) {
        boolean z;
        java.lang.String lowerCase = str.toLowerCase();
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

    static int ensureDictionary() {
        com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.preload();
        if (ENGLISH == null) {
            ENGLISH = new java.util.HashSet<>(java.util.Arrays.asList(com.akshaykadam.pixelboard.extension.rambler.GboardRamblerEnglishWords.join().split(" ")));
        }
        return ENGLISH.size();
    }

    static java.lang.String convertTokenOrig(java.lang.String str, java.lang.String str2) {
        java.lang.String str3 = EXCEPTIONS.get(str2);
        if (str3 != null) {
            return str3;
        }
        java.lang.String bnDict = com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanSpell.banglish(str2);
        if (bnDict != null) {
            return bnDict;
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
            } else if (matchAt(str, i, "ri") && (i == 0 || z)) {
                if (z) {
                    sb.append("ৃ");
                } else {
                    sb.append("ঋ");
                }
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
