package fr.josselinonduty.snapchat.tools;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Content selection for Auto Spotlight. Matches the public trending item's caption/hashtags,
 * tile title, creator name and posting username. Empty topics + empty include keywords means any
 * topic is allowed; otherwise an item must match at least one selected topic keyword or custom
 * include keyword. Blocked keywords and the optional thirst-trap/bait preset always win.
 */
public final class AutoSpotlightFilter {
    public static final class Topic {
        public final String key;
        public final String label;
        public final String blurb;
        public final String[] keywords;

        Topic(String key, String label, String blurb, String... keywords) {
            this.key = key;
            this.label = label;
            this.blurb = blurb;
            this.keywords = keywords;
        }
    }

    public static final class Evaluation {
        public final boolean allowed;
        public final String reason;

        Evaluation(boolean allowed, String reason) {
            this.allowed = allowed;
            this.reason = reason;
        }
    }

    private static final Topic[] TOPICS = new Topic[]{
            new Topic("comedy", "Comedy", "memes, pranks, skits, stand-up", "comedy", "funny", "meme", "memes",
                    "prank", "pranks", "joke", "jokes", "lol", "laugh", "standup", "stand-up", "skit", "skits",
                    "roast", "roasts", "parody", "humor", "hilarious", "pun", "puns", "fail", "fails",
                    "funnyvideo", "funnyvideos", "comedyvideo", "comedyvideos", "dadjoke", "dadjokes"),
            new Topic("gaming", "Gaming", "gameplay, clips, esports", "gaming", "gamer", "gamers", "game", "games",
                    "gameplay", "fortnite", "minecraft", "roblox", "valorant", "call of duty", "cod", "warzone",
                    "league of legends", "apex", "csgo", "cs2", "gta", "fifa", "madden", "nintendo", "xbox",
                    "playstation", "ps5", "streamer", "speedrun", "clutch", "noscope", "no scope", "gamingclips",
                    "gamerlife", "twitch"),
            new Topic("sports", "Sports", "football, basketball, mma, racing", "sports", "sport", "football",
                    "soccer", "basketball", "nba", "nfl", "tennis", "cricket", "baseball", "hockey", "boxing",
                    "ufc", "mma", "f1", "formula 1", "racing", "match", "matches", "goal", "goals", "touchdown",
                    "slam dunk", "homerun", "home run", "athlete", "athletes", "highlights", "world cup",
                    "premier league", "champions league", "motogp", "cycling"),
            new Topic("food", "Food", "recipes, cooking, restaurants", "food", "foodie", "recipe", "recipes",
                    "cooking", "cook", "cooks", "cooked", "baking", "bake", "bakes", "baked", "kitchen", "meal",
                    "meals", "dinner", "lunch", "breakfast", "snack", "snacks", "dessert", "desserts", "cake",
                    "pizza", "pasta", "burger", "burgers", "fries", "chicken wings", "steak", "sushi", "tacos",
                    "ramen", "noodles", "coffee", "smoothie", "eat", "eating", "mukbang", "chef", "grill", "grilling",
                    "bbq", "barbecue", "brunch", "appetizer", "airfryer", "air fryer"),
            new Topic("animals", "Animals", "pets, wildlife, cute animals", "animals", "animal", "dog", "dogs",
                    "doggo", "doggo", "puppy", "puppies", "cat", "cats", "catto", "kitten", "kittens", "pet", "pets",
                    "wildlife", "bird", "birds", "horse", "horses", "cow", "cows", "sheep", "goat", "goats", "rabbit",
                    "rabbits", "bunny", "bunnies", "hamster", "hamsters", "fish", "aquarium", "zoo", "vet", "panda",
                    "pandas", "lion", "lions", "tiger", "tigers", "elephant", "elephants", "monkey", "monkeys", "fox",
                    "foxes", "deer", "squirrel", "squirrels", "raccoon", "raccoons", "animalvideo", "animallover"),
            new Topic("travel", "Travel", "trips, beaches, cities, hiking", "travel", "traveling", "travelling",
                    "trip", "trips", "vacation", "vacations", "holiday", "holidays", "beach", "beaches", "ocean",
                    "sea", "mountain", "mountains", "hiking", "hike", "hikes", "camping", "camp", "road trip",
                    "roadtrip", "flight", "flights", "airport", "hotel", "hotels", "resort", "resorts", "city",
                    "cities", "cityscape", "sunset", "sunsets", "sunrise", "island", "islands", "explore",
                    "exploring", "adventure", "adventures", "backpacking", "tourist", "landmark", "waterfall",
                    "waterfalls", "lake", "lakes", "traveldiaries", "wanderlust"),
            new Topic("nature", "Nature", "landscapes, plants, weather", "nature", "landscape", "landscapes",
                    "scenery", "waterfall", "waterfalls", "river", "rivers", "lake", "lakes", "forest", "forests",
                    "woods", "tree", "trees", "flower", "flowers", "garden", "gardens", "sunset", "sunsets", "sunrise",
                    "clouds", "cloud", "sky", "moon", "stars", "snow", "rain", "storm", "storms", "rainbow", "beach",
                    "ocean", "wildlife", "hiking", "hike", "mountain", "mountains", "naturephotography",
                    "naturelovers", "outdoors"),
            new Topic("music", "Music", "covers, instruments, remixes", "music", "musician", "song", "songs",
                    "sing", "singing", "singer", "singers", "cover", "covers", "guitar", "guitars", "piano", "drums",
                    "drummer", "beat", "beats", "remix", "remixes", "dj", "acoustic", "karaoke", "rap", "rapper",
                    "freestyle", "lyrics", "melody", "concert", "concerts", "producer", "instrumental", "violin",
                    "saxophone", "ukulele", "harmonica", "livemusic", "newmusic", "songcover"),
            new Topic("dance", "Dance", "choreography, trends, routines", "dance", "dancing", "dancer", "dancers",
                    "choreography", "choreo", "ballet", "hiphop", "hip hop", "salsa", "tango", "breakdance", "kpop",
                    "routine", "danceroutine", "dancechallenge", "dancecover", "dancetrend", "dancetutorial",
                    "dancevideo", "dancevideos"),
            new Topic("fitness", "Fitness", "workouts, gym, running", "fitness", "workout", "workouts", "gym",
                    "gyms", "training", "exercise", "exercises", "lifting", "weightlifting", "calisthenics",
                    "running", "runner", "runners", "jogging", "stretching", "yoga", "pilates", "crossfit",
                    "bodybuilding", "bodybuilder", "gains", "squat", "squats", "deadlift", "deadlifts", "bench press",
                    "pull up", "push up", "cardio", "marathon", "nutrition", "protein", "diet", "fitnessmotivation",
                    "homeworkout", "gymtok"),
            new Topic("tech", "Tech", "coding, gadgets, AI, PCs", "tech", "technology", "coding", "code", "coder",
                    "programmer", "programming", "developer", "software", "hardware", "ai", "artificial intelligence",
                    "chatgpt", "gadget", "gadgets", "phone", "phones", "smartphone", "iphone", "android", "computer",
                    "computers", "pc", "laptop", "laptops", "python", "javascript", "java", "linux", "windows", "app",
                    "apps", "robot", "robots", "robotics", "electronics", "3dprinting", "3d printing", "techtok"),
            new Topic("art", "Art & DIY", "drawing, painting, crafts", "art", "arts", "artist", "artists", "drawing",
                    "draw", "painting", "paint", "sketch", "sketching", "illustration", "digitalart", "diy", "craft",
                    "crafts", "crafting", "handmade", "pottery", "clay", "sculpture", "calligraphy", "watercolor",
                    "acrylic", "portrait", "doodle", "doodling", "resin", "crochet", "knitting", "sewing", "woodworking",
                    "origami", "artprocess", "artwork"),
            new Topic("cars", "Cars", "supercars, bikes, car culture", "cars", "car", "supercar", "supercars",
                    "sportscar", "sports car", "classiccar", "classic car", "carmeet", "car meet", "drifting", "drift",
                    "caredit", "car edits", "engine", "turbo", "motorcycle", "motorcycles", "motorbike", "bike",
                    "bikes", "bikelife", "race", "races", "rally", "jdm", "bmw", "mercedes", "audi", "porsche",
                    "ferrari", "lamborghini", "mustang", "corvette", "tesla", "ford", "chevy", "honda", "toyota",
                    "carsofinstagram", "carlifestyle"),
            new Topic("fashion", "Fashion & Beauty", "outfits, makeup, skincare", "fashion", "fashionstyle",
                    "outfit", "outfits", "ootd", "style", "styling", "beauty", "makeup", "makeupartist", "hair",
                    "hairstyle", "hairstyles", "skincare", "skincareroutine", "nails", "nailart", "dress", "dresses",
                    "shoes", "sneakers", "accessories", "grwm", "get ready with me", "transition", "thrift",
                    "thrifting", "makeuptutorial", "makeupideas", "fashiontiktok"),
            new Topic("science", "Science & Learn", "facts, space, tutorials", "science", "scientist", "experiment",
                    "experiments", "facts", "fact", "space", "astronomy", "planet", "planets", "nasa", "physics",
                    "chemistry", "biology", "math", "mathematics", "history", "didyouknow", "did you know", "learn",
                    "learning", "education", "educational", "howto", "how to", "tutorial", "tutorials", "explained",
                    "psychology", "geography", "sciencefacts", "learnontiktok"),
            new Topic("motivation", "Motivation", "mindset, discipline, business", "motivation", "motivational",
                    "mindset", "discipline", "success", "successful", "entrepreneur", "entrepreneurs", "business",
                    "hustle", "selfimprovement", "self improvement", "confidence", "positivity", "quote", "quotes",
                    "lifelesson", "lifelessons", "advice", "goals", "goal", "growth", "inspiration", "inspirational",
                    "study", "studying", "productivity", "motivationdaily", "successmindset"),
            new Topic("home", "Home & Garden", "decor, cleaning, renovations", "home", "homedecor", "home decor",
                    "decor", "interior", "interiordesign", "interior design", "renovation", "renovations",
                    "cleaning", "cleaninghacks", "organization", "organizing", "garden", "gardening", "plants",
                    "houseplants", "furniture", "room", "rooms", "bedroom", "apartment", "cozy", "makeover",
                    "beforeandafter", "before and after", "homeimprovement", "diyhome"),
            new Topic("family", "Family & Parenting", "kids, parents, family life", "parenting", "parent", "parents",
                    "mom", "moms", "momlife", "dad", "dads", "dadlife", "family", "families", "familytime", "kids",
                    "kid", "toddler", "toddlers", "baby", "babies", "newborn", "pregnancy", "fatherhood",
                    "motherhood", "siblings", "brother", "sister", "brothers", "sisters", "familyvlog"),
            new Topic("asmr", "ASMR & Satisfying", "satisfying, slime, restoration", "asmr", "satisfying",
                    "oddlysatisfying", "oddly satisfying", "relaxation", "relax", "sleep", "tingles", "soap cutting",
                    "kinetic sand", "slime", "hydraulic press", "restoration", "power washing", "pressure washing",
                    "satisfyingvideo", "satisfyingvideos", "asmrsounds"),
            new Topic("magic", "Magic", "tricks, illusions, cards", "magic", "magician", "magicians", "magictrick",
                    "magic trick", "magic tricks", "cardtrick", "card trick", "card tricks", "illusion", "illusions",
                    "mentalism", "sleight of hand", "hypnosis", "closeupmagic", "streetmagic"),
    };

    // Hashtag terms start with '#' so they only match the hashtag form (e.g. #ginger), not the
    // ingredient in "ginger chicken". Bare terms match any whole word/phrase.
    private static final String[] THIRST_TRAP_TERMS = new String[]{
            "onlyfans", "only fans", "onlyfan", "fanvue", "nsfw", "18+", "xxx", "porn", "pornhub",
            "nudes", "nude", "naked", "sexy", "seductive", "seduction", "thirst trap", "thirsttrap", "thirst",
            "cleavage", "lingerie", "bikini", "boobs", "boob", "tits", "titties", "booty", "gyat", "gyatt",
            "baddie", "baddies", "thicc", "body check", "bodycheck", "mirror selfie", "hot girl", "hot girls",
            "hot chick", "hot chicks", "pretty girl", "pretty girls", "cute girl", "cute girls", "glow up",
            "glowup", "glowuo", "looksmaxx", "looksmaxxing", "rate me", "am i pretty", "am i hot", "am i ugly",
            "would you date", "would u date", "wanna date", "single and ready", "dm me", "hmu", "link in bio",
            "fan link", "spicy link", "spicy content", "exclusive content", "premium snap", "snapchat premium",
            "flirty", "flirting", "teasing", "grwm", "get ready with me", "try on haul", "try-on haul",
            "bikini try on", "gym girl", "fit girl", "ig model", "simp", "simps", "simping", "dtf", "hookup",
            "one night stand", "fwb", "friends with benefits", "of link", "my of", "free of",
            "kiss me", "marry me", "im single", "i'm single", "#ginger", "#gingers", "#blonde", "#blondes",
            "#brunette", "#brunettes", "#redhead", "#redheads", "#baddie", "#baddies", "#prettygirl",
            "#prettygirls", "#cutegirl", "#cutegirls", "#hotgirl", "#hotgirls", "#selfie", "#selfies", "#grwm",
            "#gymgirl", "#fitgirl", "#cleavage", "#bikini", "#lingerie", "#curvy", "#thicc", "#bodygoals",
            "#glowup", "#looksmaxxing", "#onlyfans", "#nsfw", "#thirsttrap"
    };

    private static final Pattern[] THIRST_TRAP_PATTERNS = new Pattern[]{
            // #im22, "i am 23", #iam23yearsold, "bin 15" (age-bait declarations).
            Pattern.compile("(?<![a-z0-9])#?i(?:'m|m|\\s*am)?\\s*\\d{2}(?:\\s*(?:years?|jahre|yo|y/o)\\s*old)?(?![a-z0-9])"),
            Pattern.compile("(?<![a-z0-9])#?bin\\s*\\d{2}(?![0-9])"),
            // Captions made only of repeated #fyp variants.
            Pattern.compile("(?:#?fyp[^\\s#]*\\s*){2,}"),
    };

    private AutoSpotlightFilter() {}

    public static List<Topic> topics() {
        return Collections.unmodifiableList(Arrays.asList(TOPICS));
    }

    public static Topic topicByKey(String key) {
        if (key == null) return null;
        for (Topic t : TOPICS) if (t.key.equals(key)) return t;
        return null;
    }

    public static Set<String> selectedTopics() {
        Set<String> out = new LinkedHashSet<>();
        String raw = Prefs.getString(Prefs.AUTO_SPOTLIGHT_TOPICS, "");
        if (raw != null) {
            for (String part : raw.split(",")) {
                String k = part.trim();
                if (!k.isEmpty() && topicByKey(k) != null) out.add(k);
            }
        }
        return out;
    }

    public static void setSelectedTopics(Set<String> keys) {
        StringBuilder sb = new StringBuilder();
        for (Topic t : TOPICS) {
            if (keys != null && keys.contains(t.key)) {
                if (sb.length() > 0) sb.append(',');
                sb.append(t.key);
            }
        }
        Prefs.setString(Prefs.AUTO_SPOTLIGHT_TOPICS, sb.toString());
    }

    public static List<String> parseKeywords(String raw) {
        List<String> out = new ArrayList<>();
        if (raw == null) return out;
        String[] parts = raw.split("[,\\n;]+");
        for (String p : parts) {
            String s = p.trim().toLowerCase(Locale.ROOT);
            if (!s.isEmpty() && !out.contains(s)) out.add(s);
            if (out.size() >= 40) break;
        }
        return out;
    }

    public static List<String> includeKeywords() {
        return parseKeywords(Prefs.getString(Prefs.AUTO_SPOTLIGHT_INCLUDE_KEYWORDS, ""));
    }

    public static List<String> excludeKeywords() {
        return parseKeywords(Prefs.getString(Prefs.AUTO_SPOTLIGHT_EXCLUDE_KEYWORDS, ""));
    }

    public static String formatKeywords(List<String> list) {
        if (list == null || list.isEmpty()) return "None";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size() && i < 5; i++) {
            if (i > 0) sb.append(", ");
            sb.append(list.get(i));
        }
        if (list.size() > 5) sb.append(" +").append(list.size() - 5).append(" more");
        return sb.toString();
    }

    public static boolean avoidThirstTraps() {
        return Prefs.getBool(Prefs.AUTO_SPOTLIGHT_AVOID_THIRST_TRAPS, true);
    }

    public static void setAvoidThirstTraps(boolean on) {
        Prefs.setBool(Prefs.AUTO_SPOTLIGHT_AVOID_THIRST_TRAPS, on);
    }

    public static boolean hasAllowList() {
        return !selectedTopics().isEmpty() || !includeKeywords().isEmpty();
    }

    public static String summary() {
        Set<String> topics = selectedTopics();
        List<String> inc = includeKeywords();
        List<String> exc = excludeKeywords();
        StringBuilder sb = new StringBuilder();
        if (topics.isEmpty() && inc.isEmpty()) {
            sb.append("Any topic");
        } else {
            if (!topics.isEmpty()) {
                sb.append("Topics: ");
                boolean first = true;
                for (Topic t : TOPICS) {
                    if (!topics.contains(t.key)) continue;
                    if (!first) sb.append(", ");
                    sb.append(t.label);
                    first = false;
                }
            }
            if (!inc.isEmpty()) {
                if (sb.length() > 0) sb.append("  ·  ");
                sb.append("Keywords: ").append(formatKeywords(inc));
            }
        }
        if (!exc.isEmpty()) sb.append("  ·  Never: ").append(formatKeywords(exc));
        sb.append("  ·  Bait block: ").append(avoidThirstTraps() ? "On" : "Off");
        return sb.toString();
    }

    public static void reset() {
        Prefs.setString(Prefs.AUTO_SPOTLIGHT_TOPICS, "");
        Prefs.setString(Prefs.AUTO_SPOTLIGHT_INCLUDE_KEYWORDS, "");
        Prefs.setString(Prefs.AUTO_SPOTLIGHT_EXCLUDE_KEYWORDS, "");
        Prefs.setBool(Prefs.AUTO_SPOTLIGHT_AVOID_THIRST_TRAPS, true);
    }

    public static Evaluation evaluate(SpotlightTrends.Item item) {
        if (item == null) return new Evaluation(false, "no item");
        String text = normalize(buildSearchText(item));
        if (avoidThirstTraps()) {
            for (String term : THIRST_TRAP_TERMS) {
                if (matchesTerm(text, term, false)) {
                    return new Evaluation(false, "bait block: " + term);
                }
            }
            for (Pattern p : THIRST_TRAP_PATTERNS) {
                if (p.matcher(text).find()) {
                    return new Evaluation(false, "bait pattern");
                }
            }
        }
        for (String term : excludeKeywords()) {
            if (matchesTerm(text, term, false)) {
                return new Evaluation(false, "blocked keyword: " + term);
            }
        }
        Set<String> topics = selectedTopics();
        List<String> inc = includeKeywords();
        boolean needsMatch = !topics.isEmpty() || !inc.isEmpty();
        if (!needsMatch) return new Evaluation(true, "any topic");
        for (Topic t : TOPICS) {
            if (!topics.contains(t.key)) continue;
            for (String kw : t.keywords) {
                if (matchesTerm(text, kw, true)) {
                    return new Evaluation(true, "topic:" + t.label + " (" + kw + ")");
                }
            }
        }
        for (String kw : inc) {
            if (matchesTerm(text, kw, true)) {
                return new Evaluation(true, "keyword:" + kw);
            }
        }
        return new Evaluation(false, "no topic/keyword match");
    }

    public static String buildSearchText(SpotlightTrends.Item item) {
        return (item.caption == null ? "" : item.caption) + " "
                + (item.title == null ? "" : item.title) + " "
                + (item.creator == null ? "" : item.creator) + " "
                + (item.username == null ? "" : item.username);
    }

    private static String normalize(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        n = n.toLowerCase(Locale.ROOT).replace('_', ' ').replaceAll("\\s+", " ").trim();
        return n;
    }

    private static boolean isAsciiAlnum(char c) {
        return (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9');
    }

    private static boolean isPlainAsciiWord(String s) {
        if (s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!isAsciiAlnum(s.charAt(i))) return false;
        }
        return true;
    }

    private static boolean matchesTerm(String haystack, String rawTerm, boolean allowStem) {
        if (haystack.isEmpty() || rawTerm == null) return false;
        String term = normalize(rawTerm);
        if (term.isEmpty()) return false;
        boolean hashtagOnly = term.startsWith("#");
        String core = hashtagOnly ? term.substring(1) : term;
        if (core.isEmpty()) return false;
        if (core.contains(" ")) {
            if (haystack.contains(term)) return true;
            String compactHay = haystack.replace(" ", "");
            return compactHay.contains(term.replace(" ", ""));
        }
        if (isPlainAsciiWord(core)) {
            String needle = hashtagOnly ? "#" + core : core;
            String suffix;
            if (!allowStem) {
                suffix = "(?:s|es)?(?![a-z0-9])";
            } else if (core.length() >= 5) {
                suffix = "[a-z0-9]*";
            } else {
                suffix = "(?:s|es)?(?![a-z0-9])";
            }
            Pattern p = Pattern.compile("(?<![a-z0-9])" + Pattern.quote(needle) + suffix);
            return p.matcher(haystack).find();
        }
        return haystack.contains(term);
    }
}
