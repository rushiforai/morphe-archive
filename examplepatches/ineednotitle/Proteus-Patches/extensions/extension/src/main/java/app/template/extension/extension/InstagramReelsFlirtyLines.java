/*
 * Copyright (C) 2026 Proteus Patches
 *
 * GPL-3.0-only. See LICENSE for details.
 */

package app.template.extension.extension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Generates reel-aware flirty comment suggestions from a girl's POV.
 *
 * <p>Kept Android-free so the category matching and line generation can be
 * compiled and tested with plain {@code javac}.</p>
 */
@SuppressWarnings("unused")
public final class InstagramReelsFlirtyLines {

    public enum Category {
        FITNESS("Fitness & Gym"),
        MUSIC_DANCE("Music & Dance"),
        FOOD_COFFEE("Food & Coffee"),
        TRAVEL_VIEW("Travel & Views"),
        FASHION_STYLE("Style & GRWM"),
        CAR_RIDE("Cars & Drives"),
        COMEDY_POV("Funny & POV"),
        ART_PHOTO("Art & Aesthetic"),
        PET_CUTE("Pets & Cute"),
        GENERAL("Playful & Sweet");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public static final class LineOption {
        private final String text;
        private final Category category;
        private final String tone;

        public LineOption(String text, Category category, String tone) {
            this.text = text;
            this.category = category;
            this.tone = tone;
        }

        public String getText() {
            return text;
        }

        public Category getCategory() {
            return category;
        }

        public String getTone() {
            return tone;
        }
    }

    public static final String TONE_ALL = "all";
    public static final String TONE_SWEET = "sweet";
    public static final String TONE_PLAYFUL = "playful";
    public static final String TONE_BOLD = "bold";

    private static final String[] FITNESS_KEYWORDS = {
        "gym", "workout", "fitness", "lift", "lifting", "gains", "cardio",
        "running", "marathon", "yoga", "pilates", "abs", "pump", "bicep",
        "squat", "athlete", "training", "legday", "chestday", "physique"
    };

    private static final String[] MUSIC_DANCE_KEYWORDS = {
        "dance", "dancing", "choreo", "song", "sing", "singing", "music",
        "guitar", "piano", "dj", "beat", "lyrics", "concert", "acoustic",
        "remix", "vocals", "melody", "vibe"
    };

    private static final String[] FOOD_COFFEE_KEYWORDS = {
        "cook", "cooking", "chef", "food", "recipe", "pasta", "bake",
        "baking", "coffee", "latte", "matcha", "brunch", "dinner", "dessert",
        "pizza", "sushi", "kitchen", "espresso", "cafe"
    };

    private static final String[] TRAVEL_VIEW_KEYWORDS = {
        "travel", "beach", "sunset", "sunrise", "ocean", "sea", "mountain",
        "view", "trip", "vacation", "roadtrip", "paris", "italy", "explore",
        "nature", "island", "flight", "wanderlust"
    };

    private static final String[] FASHION_STYLE_KEYWORDS = {
        "ootd", "grwm", "outfit", "fit", "fitcheck", "style", "drip",
        "suit", "dress", "mirror", "fashion", "aesthetic", "jacket",
        "sneakers", "heels", "wardrobe"
    };

    private static final String[] CAR_RIDE_KEYWORDS = {
        "car", "bike", "ride", "drive", "driving", "nightdrive", "porsche",
        "bmw", "audi", "mercedes", "ducati", "motorcycle", "whip", "cruising",
        "convertible", "supercar"
    };

    private static final String[] COMEDY_POV_KEYWORDS = {
        "pov", "funny", "lol", "meme", "comedy", "joke", "humor",
        "chaotic", "unhinged", "relatable", "mood", "skit"
    };

    private static final String[] ART_PHOTO_KEYWORDS = {
        "art", "draw", "drawing", "paint", "painting", "photo", "photography",
        "camera", "film", "portrait", "sketch", "cinematic", "editing"
    };

    private static final String[] PET_CUTE_KEYWORDS = {
        "dog", "puppy", "cat", "kitten", "pet", "golden", "retriever",
        "meow", "woof", "paw", "paws"
    };

    private InstagramReelsFlirtyLines() {
    }

    /**
     * Detects the best matching category for a reel's caption, audio title, or visible text.
     */
    public static Category detectCategory(String reelContext) {
        String matchedKeyword = findBestKeyword(reelContext);
        if (matchedKeyword == null) {
            return Category.GENERAL;
        }
        return categoryForKeyword(matchedKeyword);
    }

    /**
     * Returns the first strong topic keyword found in {@code reelContext}, or {@code null}.
     */
    public static String findBestKeyword(String reelContext) {
        if (reelContext == null || reelContext.trim().isEmpty()) {
            return null;
        }
        String normalized = normalizeText(reelContext);
        String[] tokens = normalized.split("\\s+");

        Category[] order = {
            Category.FITNESS,
            Category.MUSIC_DANCE,
            Category.FOOD_COFFEE,
            Category.CAR_RIDE,
            Category.TRAVEL_VIEW,
            Category.FASHION_STYLE,
            Category.ART_PHOTO,
            Category.PET_CUTE,
            Category.COMEDY_POV,
        };

        for (Category category : order) {
            String[] keywords = keywordsFor(category);
            for (String token : tokens) {
                if (token.isEmpty()) {
                    continue;
                }
                for (String keyword : keywords) {
                    if (token.equals(keyword)) {
                        return keyword;
                    }
                }
            }
        }

        // Secondary substring pass for compound hashtags like #nightdrive or #gymrat
        for (Category category : order) {
            for (String keyword : keywordsFor(category)) {
                if (keyword.length() >= 4 && normalized.contains(keyword)) {
                    return keyword;
                }
            }
        }
        return null;
    }

    /**
     * Extracts a clean {@code @handle} from the reel context if present, or {@code null}.
     */
    public static String extractCreatorHandle(String reelContext) {
        if (reelContext == null || reelContext.isEmpty()) {
            return null;
        }
        String[] parts = reelContext.split("\\s+");
        for (String part : parts) {
            if (part.startsWith("@") && part.length() > 2) {
                String cleaned = part.replaceAll("[^@A-Za-z0-9._]", "");
                if (cleaned.length() > 2) {
                    return cleaned;
                }
            }
        }
        return null;
    }

    /**
     * Builds a prioritized list of flirty comment options tailored to the reel.
     */
    public static List<LineOption> suggestForReel(String reelContext, String toneFilter) {
        Category detected = detectCategory(reelContext);
        String keyword = findBestKeyword(reelContext);
        String creator = extractCreatorHandle(reelContext);
        String normalizedTone = normalizeTone(toneFilter);

        List<LineOption> candidates = new ArrayList<>();

        // 1. Dynamic reel-specific lines when we know a keyword or creator handle
        if (keyword != null) {
            candidates.add(new LineOption(
                    "Okay wait, how are you making " + keyword + " look this attractive? \uD83D\uDC40\u2728",
                    detected,
                    TONE_PLAYFUL));
        }
        if (creator != null) {
            candidates.add(new LineOption(
                    "Okay " + creator + ", you didn't have to look that good doing this \uD83D\uDE2D\u2728",
                    detected,
                    TONE_BOLD));
        }

        // 2. Category-specific flirty lines
        candidates.addAll(linesForCategory(detected));

        // 3. Always include a few general flirty lines so there are plenty of options
        if (detected != Category.GENERAL) {
            candidates.addAll(linesForCategory(Category.GENERAL));
        }

        List<LineOption> filtered = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (LineOption option : candidates) {
            if (!TONE_ALL.equals(normalizedTone) && !normalizedTone.equals(option.getTone())) {
                continue;
            }
            if (seen.add(option.getText())) {
                filtered.add(option);
            }
        }

        // If tone filtering left fewer than 3 lines, top up from all tones in the detected category
        if (filtered.size() < 3) {
            for (LineOption option : candidates) {
                if (seen.add(option.getText())) {
                    filtered.add(option);
                }
            }
        }

        return Collections.unmodifiableList(filtered);
    }

    /**
     * Returns all curated lines for a specific category (used when switching tabs in the picker).
     */
    public static List<LineOption> linesForCategory(Category category) {
        if (category == null) {
            category = Category.GENERAL;
        }
        switch (category) {
            case FITNESS:
                return Arrays.asList(
                        new LineOption("Suddenly I need a gym partner \uD83D\uDC40", Category.FITNESS, TONE_PLAYFUL),
                        new LineOption("Okay, who gave you permission to look that good mid-workout?", Category.FITNESS, TONE_BOLD),
                        new LineOption("I'm only watching for the form... obviously \uD83D\uDE0C\uD83D\uDD25", Category.FITNESS, TONE_PLAYFUL),
                        new LineOption("Spot me next time? Asking for a friend \uD83D\uDE09", Category.FITNESS, TONE_SWEET),
                        new LineOption("Is this my sign to switch gyms? \u2728", Category.FITNESS, TONE_SWEET)
                );
            case MUSIC_DANCE:
                return Arrays.asList(
                        new LineOption("Play that again, I got distracted by the person on screen \uD83D\uDE09", Category.MUSIC_DANCE, TONE_BOLD),
                        new LineOption("Not me replaying this three times for the 'music' \uD83C\uDFB6\uD83D\uDC40", Category.MUSIC_DANCE, TONE_PLAYFUL),
                        new LineOption("Teach me this? Strictly for research purposes \uD83D\uDE0C\u2728", Category.MUSIC_DANCE, TONE_PLAYFUL),
                        new LineOption("Your vibe is dangerously attractive tbh", Category.MUSIC_DANCE, TONE_BOLD),
                        new LineOption("Okay, this soundtrack + you = instant favorite \uD83D\uDC97", Category.MUSIC_DANCE, TONE_SWEET)
                );
            case FOOD_COFFEE:
                return Arrays.asList(
                        new LineOption("Tell me you're cooking for two next time \uD83D\uDE09", Category.FOOD_COFFEE, TONE_PLAYFUL),
                        new LineOption("Okay chef, when's my dinner invite? \uD83C\uDF5D\u2728", Category.FOOD_COFFEE, TONE_BOLD),
                        new LineOption("I volunteer as your official taste tester \uD83D\uDC40", Category.FOOD_COFFEE, TONE_PLAYFUL),
                        new LineOption("Coffee date when? Just checking the schedule \u2615\uD83D\uDE0C", Category.FOOD_COFFEE, TONE_SWEET),
                        new LineOption("The way to my heart is apparently through this reel \u2728", Category.FOOD_COFFEE, TONE_SWEET)
                );
            case TRAVEL_VIEW:
                return Arrays.asList(
                        new LineOption("The view is nice, but I'm definitely looking at you \uD83D\uDC40\uD83C\uDF05", Category.TRAVEL_VIEW, TONE_BOLD),
                        new LineOption("Next trip, save me a window seat? \u2708\uFE0F\uD83D\uDE09", Category.TRAVEL_VIEW, TONE_SWEET),
                        new LineOption("Can I be your plus-one on the next adventure? \u2728", Category.TRAVEL_VIEW, TONE_SWEET),
                        new LineOption("Okay, you + this view is actually unfair \uD83D\uDE0C", Category.TRAVEL_VIEW, TONE_PLAYFUL)
                );
            case FASHION_STYLE:
                return Arrays.asList(
                        new LineOption("Fit check passed. Now when are you taking me out? \uD83D\uDE09\u2728", Category.FASHION_STYLE, TONE_BOLD),
                        new LineOption("Save some good looks for the rest of us \uD83D\uDE2D\uD83D\uDD25", Category.FASHION_STYLE, TONE_PLAYFUL),
                        new LineOption("I'm obsessed with this look on you\u2014not that I'm biased \uD83D\uDC40", Category.FASHION_STYLE, TONE_SWEET),
                        new LineOption("10/10 outfit, 11/10 the person wearing it \uD83D\uDE0C", Category.FASHION_STYLE, TONE_SWEET)
                );
            case CAR_RIDE:
                return Arrays.asList(
                        new LineOption("Passenger princess application: where do I sign? \uD83D\uDE97\u2728", Category.CAR_RIDE, TONE_PLAYFUL),
                        new LineOption("If you need someone to control the aux, I'm available \uD83D\uDE09", Category.CAR_RIDE, TONE_PLAYFUL),
                        new LineOption("Late night drives hit different when you're driving \uD83D\uDC40", Category.CAR_RIDE, TONE_BOLD),
                        new LineOption("Pick me up at 8? \uD83D\uDE0C\u2728", Category.CAR_RIDE, TONE_BOLD)
                );
            case COMEDY_POV:
                return Arrays.asList(
                        new LineOption("Why is this actually so attractive though \uD83D\uDE2D\uD83D\uDC40", Category.COMEDY_POV, TONE_PLAYFUL),
                        new LineOption("Okay, funny AND cute? Pick a struggle \uD83D\uDE09", Category.COMEDY_POV, TONE_PLAYFUL),
                        new LineOption("I shouldn't be smiling at my phone like this \uD83D\uDE0C", Category.COMEDY_POV, TONE_SWEET),
                        new LineOption("You're dangerously my type, just saying \u2728", Category.COMEDY_POV, TONE_BOLD)
                );
            case ART_PHOTO:
                return Arrays.asList(
                        new LineOption("Can I be your next muse or is there a waitlist? \uD83C\uDFA8\uD83D\uDE09", Category.ART_PHOTO, TONE_BOLD),
                        new LineOption("You make literally everything look aesthetic \u2728\uD83D\uDC40", Category.ART_PHOTO, TONE_SWEET),
                        new LineOption("Talented AND fine? Unfair combo \uD83D\uDE2D", Category.ART_PHOTO, TONE_PLAYFUL),
                        new LineOption("Frame this\u2014actually frame yourself in my DMs \uD83D\uDE0C", Category.ART_PHOTO, TONE_BOLD)
                );
            case PET_CUTE:
                return Arrays.asList(
                        new LineOption("The pet is adorable, but you're competing for my attention \uD83D\uDE09\uD83D\uDC3E", Category.PET_CUTE, TONE_PLAYFUL),
                        new LineOption("Can I pet them... and maybe steal you for coffee after? \u2615\uD83D\uDE0C", Category.PET_CUTE, TONE_SWEET),
                        new LineOption("Green flag energy right here \u2728\uD83D\uDC40", Category.PET_CUTE, TONE_SWEET)
                );
            case GENERAL:
            default:
                return Arrays.asList(
                        new LineOption("Not me smiling at my phone like an idiot rn \uD83D\uDE0C\u2728", Category.GENERAL, TONE_SWEET),
                        new LineOption("Okay, you can't just drop this on my feed without warning \uD83D\uDC40\uD83D\uDD25", Category.GENERAL, TONE_BOLD),
                        new LineOption("Wait... are you always this fine or is today special? \uD83D\uDE09", Category.GENERAL, TONE_BOLD),
                        new LineOption("I was going to scroll, then you happened \u2728", Category.GENERAL, TONE_SWEET),
                        new LineOption("Respectfully, you're very distracting \uD83D\uDE0C", Category.GENERAL, TONE_PLAYFUL),
                        new LineOption("Consider this my formal excuse to say hi \uD83D\uDC4B\uD83D\uDE09", Category.GENERAL, TONE_PLAYFUL)
                );
        }
    }

    public static String normalizeTone(String tone) {
        if (tone == null) {
            return TONE_ALL;
        }
        String lower = tone.trim().toLowerCase(Locale.US);
        if (TONE_SWEET.equals(lower) || TONE_PLAYFUL.equals(lower) || TONE_BOLD.equals(lower)) {
            return lower;
        }
        return TONE_ALL;
    }

    private static String normalizeText(String text) {
        return text.toLowerCase(Locale.US).replaceAll("[^a-z0-9@#\\s]", " ");
    }

    private static String[] keywordsFor(Category category) {
        switch (category) {
            case FITNESS:
                return FITNESS_KEYWORDS;
            case MUSIC_DANCE:
                return MUSIC_DANCE_KEYWORDS;
            case FOOD_COFFEE:
                return FOOD_COFFEE_KEYWORDS;
            case TRAVEL_VIEW:
                return TRAVEL_VIEW_KEYWORDS;
            case FASHION_STYLE:
                return FASHION_STYLE_KEYWORDS;
            case CAR_RIDE:
                return CAR_RIDE_KEYWORDS;
            case COMEDY_POV:
                return COMEDY_POV_KEYWORDS;
            case ART_PHOTO:
                return ART_PHOTO_KEYWORDS;
            case PET_CUTE:
                return PET_CUTE_KEYWORDS;
            case GENERAL:
            default:
                return new String[0];
        }
    }

    private static Category categoryForKeyword(String keyword) {
        for (Category category : Category.values()) {
            for (String candidate : keywordsFor(category)) {
                if (candidate.equals(keyword)) {
                    return category;
                }
            }
        }
        return Category.GENERAL;
    }
}
