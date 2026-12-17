package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.containsBengali;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isAsciiLatin;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isBengaliDigit;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isBengaliWordChar;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isHyphen;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.stringMap;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.stringSet;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Process;
import android.util.Log;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime;
import com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime.ActiveKeyboardMode;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

import dev.abotmaker.ramblerenhancements.RamblerTextPipeline.PipelineTrace;
import dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep;

public final class GboardRamblerScriptFix {
    private static final String ANUSVARA = "ং";
    private static final String HASANTA = "্";
    private static final String O_KAR = "ো";
    private static final String TAG = "RamblerScriptFix";
    private static final String CLAUSE_DELIMS = ".?!\u0964\n,;:";
    private static final String SENTENCE_DELIMS = ".?!\u0964\n";

    static volatile Set<String> ENGLISH = null;

    static final Map<String, String> COLLISION_BANGLA = Collections.unmodifiableMap(stringMap(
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
            "jay", "যায়", "hay", "হয়"));

    static final Map<String, String> EXCEPTIONS = stringMap(
            "bhalo", "ভালো", "valo", "ভালো", "bhale", "ভালো", "vale", "ভালো",
            "bhaloi", "ভালোই", "valoi", "ভালোই", "bhalobhabe", "ভালোভাবে", "bhalovabe", "ভালোভাবে",
            "valobhabe", "ভালোভাবে", "valovabe", "ভালোভাবে", "bohalo", "ভালো", "bhasha", "ভাষা",
            "bhalobasha", "ভালোবাসা", "valobasha", "ভালোবাসা", "bhalobashi", "ভালোবাসি", "valobashi", "ভালোবাসি",
            "bojho", "বোঝো", "bojha", "বোঝা", "bujha", "বোঝা", "buja", "বোঝা",
            "buza", "বোঝা", "bujhe", "বুঝে", "buje", "বুঝে", "buze", "বুঝে",
            "buzhe", "বুঝে", "bujhi", "বুঝি", "buji", "বুঝি", "buzi", "বুঝি",
            "buzhi", "বুঝি", "bujhte", "বুঝতে", "bujte", "বুঝতে", "buzte", "বুঝতে",
            "buzhte", "বুঝতে", "bujhlam", "বুঝলাম", "bujlam", "বুঝলাম", "buzlam", "বুঝলাম",
            "bujhbe", "বুঝবে", "bujbe", "বুঝবে", "buzbe", "বুঝবে", "bujhbo", "বুঝব",
            "bujbo", "বুঝব", "buzbo", "বুঝব", "bujhche", "বুঝছে", "bujche", "বুঝছে",
            "buzche", "বুঝছে", "bujhtese", "বুঝতেছে", "bujtese", "বুঝতেছে", "buztese", "বুঝতেছে",
            "bujhen", "বুঝেন", "bujen", "বুঝেন", "buzen", "বুঝেন", "bujhechi", "বুঝেছি",
            "bujechi", "বুঝেছি", "bujheche", "বুঝেছে", "bujeche", "বুঝেছে", "bhor", "ভোর",
            "shob", "সব", "sob", "সব", "shobi", "সবই", "sobi", "সবই",
            "shobai", "সবাই", "sobai", "সবাই", "shobar", "সবার", "sobar", "সবার",
            "shobkichu", "সবকিছু", "sobkichu", "সবকিছু", "shobkisu", "সবকিছু", "sobkisu", "সবকিছু",
            "shobkichui", "সবকিছুই", "sobkichui", "সবকিছুই", "shobsomoy", "সবসময়", "shobshomoy", "সবসময়",
            "sobsomoy", "সবসময়", "shobcheye", "সবচেয়ে", "sobcheye", "সবচেয়ে", "shobgulo", "সবগুলো",
            "sobgulo", "সবগুলো", "shobta", "সবটা", "sobta", "সবটা", "shundor", "সুন্দর",
            "sundor", "সুন্দর", "shundorbhabe", "সুন্দরভাবে", "sundorbhabe", "সুন্দরভাবে", "shundorvabe", "সুন্দরভাবে",
            "sundorvabe", "সুন্দরভাবে", "shomoy", "সময়", "somoy", "সময়", "hoitese", "হচ্ছে",
            "hoiteche", "হচ্ছে", "hocche", "হচ্ছে", "hoitesilo", "হচ্ছিল", "kortese", "করতেছে",
            "boltese", "বলতেছে", "likhtese", "লিখতেছে", "bananta", "বানানটা", "shomoye", "সময়ে",
            "shathe", "সাথে", "sathe", "সাথে", "shomossa", "সমস্যা", "somossa", "সমস্যা",
            "shomosya", "সমস্যা", "shomadhan", "সমাধান", "somadhan", "সমাধান", "shombhob", "সম্ভব",
            "sombhob", "সম্ভব", "shohoj", "সহজ", "sohoj", "সহজ", "shohoje", "সহজে",
            "shompurno", "সম্পূর্ণ", "sompurno", "সম্পূর্ণ", "shomporke", "সম্পর্কে", "somporke", "সম্পর্কে",
            "shorasori", "সরাসরি", "sorasori", "সরাসরি", "shorkar", "সরকার", "sorkar", "সরকার",
            "shadharon", "সাধারণ", "sadharon", "সাধারণ", "shothik", "সঠিক", "sothik", "সঠিক",
            "shudhu", "শুধু", "sudhu", "শুধু", "shobdo", "শব্দ", "shotto", "সত্য",
            "shotti", "সত্যি", "sotti", "সত্যি", "boi", "বই", "koi", "কই",
            "brishti", "বৃষ্টি", "bristi", "বৃষ্টি", "sristi", "সৃষ্টি", "shesh", "শেষ",
            "shono", "শোনো", "shonen", "শোনেন", "ashi", "আসি", "ashe", "আসে",
            "ashbe", "আসবে", "asho", "আসো", "aslo", "আসলো", "asole", "আসলে",
            "asol", "আসল", "ashun", "আসুন", "basha", "বাসা", "borsha", "বর্ষা",
            "tomake", "তোমাকে", "tomar", "তোমার", "tomay", "তোমায়", "tomader", "তোমাদের",
            "kono", "কোনো", "boro", "বড়ো", "chhoto", "ছোট", "choto", "ছোট",
            "koto", "কত", "joto", "যত", "toto", "তত", "oto", "অত",
            "shoto", "শত", "mota", "মোটা", "howa", "হওয়া", "kew", "কেউ",
            "keu", "কেউ", "kothao", "কোথাও", "kothay", "কোথায়", "jodi", "যদি",
            "shokal", "সকাল", "shokale", "সকালে", "jinish", "জিনিস", "ekta", "একটা",
            "ekti", "একটি", "ektu", "একটু", "korchi", "করছি", "korchhe", "করছে",
            "korchho", "করছ", "korchhish", "করছিস", "korchhilam", "করছিলাম", "roj", "রোজ",
            "aschi", "আসছি", "porche", "পড়ছে", "jabo", "যাব", "jak", "যাক",
            "jakh", "যাক", "dekha", "দেখা", "jawa", "যাওয়া", "jawar", "যাওয়ার",
            "jeno", "যেন", "jora", "জোড়া", "jor", "জোর", "jore", "জোরে",
            "jog", "যোগ", "jogajog", "যোগাযোগ", "jonno", "জন্য", "jonne", "জন্য",
            "jothesto", "যথেষ্ট", "jagah", "জাগা", "jatiyo", "জাতীয়", "soja", "সোজা",
            "sojha", "সোজা", "khoj", "খোঁজ", "khoje", "খোঁজে", "khojar", "খোঁজার",
            "khojo", "খোঁজো", "khojen", "খোঁজেন", "roja", "রোজা", "rojar", "রোজার",
            "pathao", "পাঠাও", "patha", "পাঠা", "pathai", "পাঠাই", "pathay", "পাঠায়",
            "pathiye", "পাঠিয়ে", "pathan", "পাঠান", "pathano", "পাঠানো", "pathanor", "পাঠানোর",
            "pathabe", "পাঠাবে", "pathaben", "পাঠাবেন", "pathacchi", "পাঠাচ্ছি", "pathacchhe", "পাঠাচ্ছে",
            "pathachhi", "পাঠাচ্ছি", "pathalam", "পাঠালাম", "pathalo", "পাঠালো", "pathalen", "পাঠালেন",
            "pathale", "পাঠালে", "pathali", "পাঠালি", "pathiechi", "পাঠিয়েছি", "thik", "ঠিক",
            "thikana", "ঠিকানা", "thanda", "ঠান্ডা", "thikthak", "ঠিকঠাক", "thikmoto", "ঠিকমতো",
            "byapar", "ব্যাপার", "bapar", "ব্যাপার", "fatafati", "ফাটাফাটি", "fotafati", "ফাটাফাটি",
            "soboi", "সবই", "shoboi", "সবই", "abostha", "অবস্থা", "obostha", "অবস্থা",
            "ekdam", "একদম", "beshirbhag", "বেশিরভাগ", "beshibhag", "বেশিরভাগ", "likhtesi", "লিখতেছি",
            "likhtechi", "লিখতেছি", "boltesi", "বলতেছি", "kortesi", "করতেছি", "kalke", "কালকে",
            "kintu", "কিন্তু", "monta", "মনটা", "taratari", "তাড়াতাড়ি", "dhonnobad", "ধন্যবাদ",
            "eita", "এটা", "eitar", "এটার", "oita", "ওটা", "seita", "সেটা",
            "tajmahal", "তাজমহল", "ashbo", "আসবো", "asbo", "আসবো", "asbe", "আসবে",
            "asben", "আসবেন", "aste", "আসতে", "asun", "আসুন", "asen", "আসেন",
            "asi", "আসি", "aso", "আসো", "aslam", "আসলাম", "ache", "আছে",
            "achhe", "আছে", "achi", "আছি", "chhele", "ছেলে", "chheler", "ছেলের",
            "chhara", "ছাড়া", "chhilo", "ছিল", "chilo", "ছিল", "chilam", "ছিলাম",
            "chilen", "ছিলেন", "chile", "ছিলে", "diyeche", "দিয়েছে", "diyechi", "দিয়েছি",
            "nieche", "নিয়েছে", "niechi", "নিয়েছি", "giyeche", "গিয়েছে", "giyechi", "গিয়েছি",
            "hoyeche", "হয়েছে", "hoyechi", "হয়েছি", "lagche", "লাগছে", "lagchhe", "লাগছে",
            "lagchi", "লাগছি", "legeche", "লেগেছে", "legechi", "লেগেছি", "dhaka", "ঢাকা",
            "dhakar", "ঢাকার", "dhakay", "ঢাকায়", "office", "অফিস", "maja", "মজা",
            "majar", "মজার", "moja", "মজা", "mojar", "মজার", "bolchi", "বলছি",
            "bolche", "বলছে", "bolchhe", "বলছে", "sunchi", "শুনছি", "sunche", "শুনছে",
            "khachi", "খাচ্ছি", "khache", "খাচ্ছে", "pachi", "পাচ্ছি", "pache", "পাচ্ছে",
            "dekhchi", "দেখছি", "dekhche", "দেখছে", "hoche", "হচ্ছে", "hochhe", "হচ্ছে",
            "hochhi", "হচ্ছি", "uthchi", "উঠছি", "uthche", "উঠছে", "ghumachi", "ঘুমাচ্ছি",
            "ghumache", "ঘুমাচ্ছে", "keyboard", "কিবোর্ড", "now", "নাও", "kisu", "কিছু",
            "kichu", "কিছু", "kichui", "কিছুই", "kisui", "কিছুই", "okkhor", "অক্ষর",
            "asce", "আসছে", "asche", "আসছে", "purota", "পুরোটা", "purotai", "পুরোটাই",
            "purata", "পুরাটা", "puratai", "পুরাটাই", "jache", "যাচ্ছে", "jachhe", "যাচ্ছে",
            "supposed", "সাপোজড", "typing", "টাইপিং", "tokhon", "তখন", "ekhon", "এখন",
            "ekhoni", "এখনই", "ekdom", "একদম", "ekdomi", "একদমই", "deya", "দেওয়া",
            "dewa", "দেওয়া", "neya", "নেওয়া", "newa", "নেওয়া", "bhabe", "ভাবে",
            "vabe", "ভাবে", "kivabe", "কীভাবে", "kibhabe", "কীভাবে", "evabe", "এভাবে",
            "ebhabe", "এভাবে", "likhte", "লিখতে", "dekhte", "দেখতে", "ebong", "এবং",
            "tahole", "তাহলে", "karon", "কারণ", "banglate", "বাংলাতে", "banglay", "বাংলায়",
            "saler", "সালের", "shaler", "সালের", "colabe", "কোল্যাবে", "moto", "মতো",
            "kobe", "কবে", "tor", "তোর", "tate", "তাতে", "ashte", "আস্তে",
            "bolsi", "বলছি", "jani", "জানি", "korsi", "করছি", "khaisi", "খাইছি",
            "gesi", "গেছি", "disi", "দিছি", "nisi", "নিছি", "dekhsi", "দেখছি",
            "parsi", "পারছি", "lagse", "লাগছে", "hoise", "হইছে", "mishai", "মিশাই",
            "mishay", "মিশায়", "sab", "সব", "pare", "পারে", "paare", "পারে",
            "lekha", "লেখা", "lokjon", "লোকজন", "lokzon", "লোকজন", "likhchilam", "লিখছিলাম",
            "jono", "জন্য", "banan", "বানান", "paishi", "পাইছি", "paisi", "পাইছি",
            "asha", "আসা", "allah", "আল্লাহ", "allahr", "আল্লাহর", "rambler", "রাম্বলার",
            "ramlar", "রাম্বলার", "ramlarer", "রাম্বলারের", "outpute", "আউটপুটে", "naam", "নাম",
            "naame", "নামে", "namey", "নামে", "eksho", "একশো", "duisho", "দুইশো",
            "tinsho", "তিনশো", "charsho", "চারশো", "panchsho", "পাঁচশো", "pachsho", "পাঁচশো",
            "choysho", "ছয়শো", "satsho", "সাতশো", "atsho", "আটশো", "noysho", "নয়শো",
            "hajar", "হাজার", "hazar", "হাজার", "poune", "পৌনে", "lakh", "লাখ",
            "koti", "কোটি");

    private static final HashSet<String> FORCE_BANGLA = stringSet(
            "aj", "na", "to", "re", "ta", "te", "ke", "je", "se", "bo", "lo",
            "ami", "ki", "bangladesh", "dhaka", "boi", "ek", "de", "dei");
    private static final HashSet<String> JOIN_PAIRS = stringSet(
            "kk", "tt", "dd", "nn", "pp", "mm", "bb", "gg", "jj", "ll", "ss", "cc", "TT", "DD", "NN",
            "chchh", "chch", "cchh", "chhchh", "kr", "gr", "tr", "dr", "pr", "br", "sr", "Sr",
            "ky", "gy", "cy", "ty", "py", "by", "ny", "ly", "tn", "tv", "db", "nd", "ndh", "nt",
            "nT", "nD", "nDh", "nk", "ng", "ns", "nsh", "mp", "mb", "lp", "sk", "st", "sth", "sT",
            "sTh", "sp", "sm", "sn", "ShT", "ShTh", "ShN", "kt", "pt", "bd", "ddh", "gd", "gdh",
            "Ngk", "Ngg", "NYc", "NYch", "NYjh", "NTh", "ND", "NDh", "rn", "rT", "rg");
    private static final HashSet<String> JHA_WORDS = stringSet(
            "aj", "ajke", "ajker", "laj", "kaj", "kaje", "kajer", "kajta", "kajei", "kajgulo",
            "baje", "bajey", "bajano", "sahaj", "sahaje", "nijer", "nijei", "nije", "nij", "nijke",
            "nijeder", "nijera", "taja", "tajar", "sajano", "sajai", "sajiye", "sajan", "dujon",
            "dujone", "dujonke", "bijoy", "bijoyer", "gajor", "jamai", "jani", "jano", "jana",
            "jante", "jantam", "janen", "janbe", "janiye", "janiyechi", "janlam", "janlen",
            "janano", "janai", "januk", "janey", "jiniser", "jinishgulo", "jibon", "jibone",
            "jayga", "jaygay", "jol", "jole", "jal", "jala", "jobab", "jobabe", "jotil", "joruri",
            "jomi", "jomin", "jomir", "jama", "jamar", "janala", "janalay", "joy", "jago", "jaga",
            "jagte", "jagche", "jagiye", "jagchhe", "jaglam", "jorimana", "joriman");
    static final HashSet<String> KEEP_TOKENS = stringSet(
            "melbourne", "sydney", "australia", "london", "dubai", "singapore", "tokyo",
            "paris", "perth", "brisbane", "adelaide", "america", "canada", "victoria");

    private static final String[][] VOWELS = {
            {"aa", "আ", "া"}, {"a", "আ", "া"}, {"ee", "ই", "ি"}, {"ii", "ঈ", "ী"}, {"I", "ঈ", "ী"},
            {"i", "ই", "ি"}, {"uu", "ঊ", "ু"}, {"oo", "উ", "ু"}, {"U", "ঊ", "ূ"}, {"u", "উ", "ু"},
            {"E", "এ", "ে"}, {"e", "এ", "ে"}, {"oi", "ঐ", "ৈ"}, {"OI", "ঐ", "ৈ"}, {"ou", "ঔ", "ৌ"},
            {"OU", "ঔ", "ৌ"}, {"ow", "ঔ", "ৌ"}, {"O", "ও", O_KAR}, {"o", "অ", ""}
    };
    private static final String[][] CONSONANTS = {
            {"kSh", "ক্ষ"}, {"chh", "ছ"}, {"Ng", "ঙ"}, {"kh", "খ"}, {"k", "ক"}, {"gh", "ঘ"},
            {"g", "গ"}, {"sh", "শ"}, {"ch", "চ"}, {"jh", "ঝ"}, {"j", "য"}, {"NY", "ঞ"},
            {"Th", "ঠ"}, {"T", "ট"}, {"Dh", "ঢ"}, {"D", "ড"}, {"N", "ণ"}, {"th", "থ"},
            {"t", "ত"}, {"dh", "ধ"}, {"d", "দ"}, {"n", "ন"}, {"ph", "ফ"}, {"p", "প"},
            {"f", "ফ"}, {"bh", "ভ"}, {"b", "ব"}, {"v", "ভ"}, {"m", "ম"}, {"z", "জ"},
            {"r", "র"}, {"l", "ল"}, {"Sh", "ষ"}, {"S", "শ"}, {"s", "স"}, {"h", "হ"},
            {"Rh", "\u09a2\u09bc"}, {"R", "\u09a1\u09bc"}, {"Y", "\u09af\u09bc"},
            {"y", "\u09af\u09bc"}, {"q", "ক"}, {"w", "ও"}
    };
    private static final String[][] PHRASE_JOINS = {
            {"kal ke", "kalke"}, {"kal-ke", "kalke"}, {"aj ke", "ajke"}, {"aj-ke", "ajke"}
    };

    private static final Map<String, String> NUMERIC_CLITICS = stringMap(
            "jon", "জন", "jone", "জনে", "joner", "জনের", "tk", "টাকা", "taka", "টাকা",
            "tarikh", "তারিখ", "tarikhe", "তারিখে", "gulo", "গুলো", "gula", "গুলা",
            "gulor", "গুলোর", "din", "দিন", "bar", "বার", "bochor", "বছর",
            "mash", "মাস", "mas", "মাস", "ghonta", "ঘণ্টা", "minit", "মিনিট");
    static final Map<String, String> HYPHEN_ENCLITICS = stringMap(
            "i", "\u0987", "o", "\u0993", "e", "\u098f", "a", "\u098f",
            "ta", "\u099f\u09be", "ti", "\u099f\u09bf", "te", "\u09a4\u09c7", "ke", "\u0995\u09c7",
            "er", "\u098f\u09b0", "ra", "\u09b0\u09be", "der", "\u09a6\u09c7\u09b0",
            "tay", "\u099f\u09be\u09af\u09bc", "tar", "\u099f\u09be\u09b0", "tuku", "\u099f\u09c1\u0995\u09c1",
            "take", "\u099f\u09be\u0995\u09c7", "tate", "\u099f\u09be\u09a4\u09c7",
            "gulo", "\u0997\u09c1\u09b2\u09cb", "gula", "\u0997\u09c1\u09b2\u09be",
            "gulor", "\u0997\u09c1\u09b2\u09cb\u09b0", "gulote", "\u0997\u09c1\u09b2\u09cb\u09a4\u09c7",
            "guloke", "\u0997\u09c1\u09b2\u09cb\u0995\u09c7", "to", "\u09a4\u09cb", "na", "\u09a8\u09be");
    private static final HashSet<String> EN_HYPHEN_TO_LEFT = stringSet(
            "up", "go", "how", "one", "day", "face", "end", "peer", "door", "step", "side", "back", "head");
    private static final HashSet<String> EN_HYPHEN_TAKE_LEFT = stringSet("double", "re", "in", "out", "up");
    private static final HashSet<String> EN_HYPHEN_IN_LEFT = stringSet("opt", "log", "sign", "built", "check");
    private static final HashSet<String> TA_DEMONSTRATIVE_NEXT = stringSet(
            "না", "ঠিক", "কিন্তু", "হলে", "হয়", "হবে", "জানি", "নয়");

    static final Pattern URL_SPAN = Pattern.compile(
            "(?i:https?://)\\S+|(?i:www\\.)[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+(?:[/?#]\\S*)?|[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|(?<![A-Za-z0-9])(?:[A-Za-z0-9-]+\\.)+(?:com|org|net|io|dev|ai|co|edu|gov|bd|uk|in|app|me|tv|gg|xyz|info|biz|sh|to|ly|gl|be|de|fr|jp|cn|ru|us|ca|au|nl|se|ch|es|it|br|kr|sg|my|pk|np|lk|ae|sa|qa|page|site|cloud|tech|store|shop|online|news|blog|pro|int|mil|ac|COM|ORG|NET|IO|DEV|AI|CO|EDU|GOV|BD|UK|IN|APP)(?![A-Za-z0-9])(?:[/?#]\\S*)?");
    static final Pattern EMAIL_SPAN = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern HASHTAG_SPAN = Pattern.compile("(?<![A-Za-z0-9_])#[A-Za-z0-9_]+");
    private static final Pattern DIGIT_TIME_SPAN = Pattern.compile("(?i)\\b\\d{1,2}(?::\\d{2})?\\s*[ap]m\\b");
    static final Pattern SEMVER_OR_IP_SPAN = Pattern.compile("\\b\\d+\\.\\d+\\.\\d+(?:\\.\\d+(?::\\d{1,5})?)?\\b");
    static final Pattern ALPHANUM_CODE_SPAN = Pattern.compile(
            "\\b[A-Za-z]+\\d+[A-Za-z0-9]*(?:\\.\\d+)*\\b"
            + "|\\b\\d+\\.\\d+\\.\\d+(?:\\.\\d+(?::\\d{1,5})?)?\\b"
            + "|\\b\\d+(?!(?:ta|ti|tar|tay)\\b)[A-Za-z][A-Za-z0-9]*\\b");
    private static final Pattern BANGLA_NUMERIC_CLITIC_SPAN = Pattern.compile(
            "(?i)(?<![A-Za-z0-9_.\\-])(\\d+)(jon|jone|joner|tk|taka|tarikh|tarikhe|gulo|gula|gulor|din|bar|bochor|mash|mas|ghonta|minit)(?![A-Za-z0-9_])");

    public static int jvmLayoutKind;
    private static volatile String activeGboardLocale;
    private static volatile String activeGboardLayout;
    private static volatile String lastVoiceEngine;
    private static volatile boolean englishLoading;
    private static final Object ENGLISH_LOAD_LOCK = new Object();
    private static final AtomicBoolean QUIET_PRELOAD_RUNNING = new AtomicBoolean(false);
    private static volatile CachedPackTagField cachedPackTagField;

    private static final class CachedPackTagField {
        final Class<?> ownerClass;
        final Field field;

        CachedPackTagField(Class<?> ownerClass, Field field) {
            this.ownerClass = ownerClass;
            this.field = field;
        }
    }

    private static final class LatinPassResult {
        final String output;
        final int convertedCount;

        LatinPassResult(String output, int convertedCount) {
            this.output = output;
            this.convertedCount = convertedCount;
        }
    }

    private GboardRamblerScriptFix() {}

    public static void setActiveGboardLocale(String localeTag) {
        setActiveGboardKeyboard(localeTag, null);
    }

    /**
     * Records the active Gboard keyboard language tag and layout descriptor and immediately syncs
     * the on-device Rambler Lite LLM prompt policy.
     */
    public static void setActiveGboardKeyboard(String localeTag, String layoutDescriptor) {
        activeGboardLocale = (localeTag == null || localeTag.trim().isEmpty()) ? null : localeTag.trim();
        activeGboardLayout = (layoutDescriptor == null || layoutDescriptor.trim().isEmpty()) ? null : layoutDescriptor.trim();
        syncLiteRuntimeMode();
    }

    private static void syncLiteRuntimeMode() {
        try {
            int k = classifyActiveKeyboard(activeGboardLocale, activeGboardLayout);
            ActiveKeyboardMode mode = (k == 1) ? ActiveKeyboardMode.ALL_BANGLA
                    : (k == 2) ? ActiveKeyboardMode.MIXED_BN_EN
                    : (k == 3) ? ActiveKeyboardMode.ENGLISH_LATIN
                    : ActiveKeyboardMode.UNSET;
            GboardRamblerLiteScriptRuntime.setActiveKeyboardMode(mode);
        } catch (Throwable ignored) {}
    }

    /** Classifies Gboard's active keyboard into 1 (All Bangla), 2 (Mixed), 3 (English/Latin), or 0 (Unknown). */
    public static int classifyActiveKeyboard(String localeTag, String layoutDescriptor) {
        String loc = localeTag == null ? "" : localeTag.trim().toLowerCase(Locale.US).replace('_', '-');
        String lay = layoutDescriptor == null ? "" : layoutDescriptor.trim().toLowerCase(Locale.US);
        if (loc.isEmpty() && lay.isEmpty()) return 0;
        if (loc.equals("bn-xa") || loc.startsWith("bn-xa-") || loc.contains("-latn")
                || lay.contains("bengali_latin") || lay.contains("bangla_latin")) return 3;
        if (loc.equals("bn-xu") || loc.startsWith("bn-xu-")
                || lay.contains("transliteration") || lay.contains("translit") || lay.contains("phonetic")) return 2;
        if (loc.startsWith("bn") || lay.contains("bengali") || lay.contains("bangla")) {
            return (lay.equals("qwerty") || lay.contains("|qwerty") || lay.contains("qwerty|")) ? 2 : 1;
        }
        if (loc.startsWith("en")) return GboardRamblerLayoutPair.adjust(3, loc, loc);
        return 3;
    }

    public static boolean hasExplicitActiveKeyboard() {
        return (activeGboardLocale != null && !activeGboardLocale.isEmpty())
                || (activeGboardLayout != null && !activeGboardLayout.isEmpty());
    }

    public static String activeModeSummary() {
        int k = currentLayout3();
        String mode = (k == 1) ? "All Bangla (বাংলা)"
                : (k == 2) ? "Mixed Bangla + English (abc → বাংলা)" : "English / Phonetic Latin";
        String loc = activeGboardLocale == null ? "auto" : activeGboardLocale;
        String lay = activeGboardLayout == null ? "" : (" / " + activeGboardLayout);
        return mode + " [" + loc + lay + "]";
    }

    /** Returns a non-blocking live formatted engine metrics summary. */
    public static String activeEngineMetricsSummary() {
        try { preloadAllEnginesQuietAsync(); } catch (Throwable ignored) {}
        int lexLoaded = GboardRamblerBanglaLexicon.loadedValidWordCount();
        String lexPart = lexLoaded >= 0
                ? String.format(Locale.US, "%,d", lexLoaded)
                : ("loading (" + String.format(Locale.US, "%,d", GboardRamblerBanglaLexiconData.VALID_COUNT) + ")");
        String lmPart = String.format(Locale.US,
                "%,d vocab / %,d bigrams / %,d skip / %,d trigrams / %,d merges%s",
                GboardRamblerBanglaLM.vocabCount(), GboardRamblerBanglaLM.bigramCount(),
                GboardRamblerBanglaLM.skipBigramCount(), GboardRamblerBanglaLM.trigramCount(),
                GboardRamblerBanglaLM.mergeCount(), GboardRamblerBanglaLM.isLoaded() ? "" : " (loading…)");
        int loanLoaded = GboardRamblerLoanSpell.loadedLoanTableSize();
        int curatedLoans = GboardRamblerLoanSpell.curatedLoanCount();
        String loanPart = loanLoaded >= 0
                ? String.format(Locale.US, "%,d (+%d curated)", loanLoaded, curatedLoans)
                : String.format(Locale.US, "loading… (+%d curated)", curatedLoans);
        int banglishLoaded = GboardRamblerLoanSpell.loadedBanglishTableSize();
        String banglishPart = banglishLoaded >= 0 ? String.format(Locale.US, "%,d", banglishLoaded) : "loading…";
        String mlPart = "RBLR:" + (GboardRamblerLoanRepair.isLoaded()
                ? String.format(Locale.US, "%,d", GboardRamblerLoanRepair.entryCount()) : "lazy")
                + " · CS-CRF:" + (GboardRamblerCodeSwitchModel.isLoaded() ? "ready" : "lazy")
                + " · Punct:" + (GboardRamblerPunctuation.isLoaded() ? "ready" : "lazy");
        return "Lexicon: " + lexPart + " · LM: " + lmPart + " · Loans: " + loanPart
                + " · Banglish: " + banglishPart + " · " + mlPart;
    }

    static int classifyLayout3(String str, String str2, int i) {
        if ((str == null ? "" : str.toLowerCase(Locale.US)).startsWith("bn")) {
            return ((str2 == null ? "" : str2.toLowerCase(Locale.US)).startsWith("en") || i == -486158728) ? 2 : 1;
        }
        return 3;
    }

    static String convertToken(String str, String str2) {
        return convertToken(str, str2, null, null);
    }

    static String convertToken(String str, String str2, String prevBn, String nextBn) {
        return GboardRamblerLoanSpell.token(str, str2, prevBn, nextBn);
    }

    static String convertTokenLoan(String str, String str2) {
        String voice2 = GboardRamblerLoanSpell.voice2(str, str2);
        if (voice2 != null) return voice2;
        if (GboardRamblerEnglishG2P.isEnglishOrInflected(str2, ENGLISH)
                || GboardRamblerEnglishG2P.looksLikeEnglishMorphology(str2)) {
            String g2p = GboardRamblerEnglishG2P.transliterate(str2, ENGLISH);
            if (g2p != null && !g2p.isEmpty()) return g2p;
        }
        return convertToken(str, str2);
    }

    public static String processVoice(String str) {
        return processVoice(null, str);
    }

    public static String processVoice(Context ctx, String str) {
        GboardRamblerLoanSpell.enterVoice();
        try {
            return GboardRamblerLoanSpell.exitText(str, process(str, null, true, ctx));
        } finally {
            GboardRamblerLoanSpell.exitVoice();
        }
    }

    /** Side-effect-free voice pipeline trace for Playground and diagnostics UI. */
    public static PipelineTrace traceVoice(String input, int forcedLayout3, boolean banglaDigits) {
        return traceVoice(input, forcedLayout3, banglaDigits,
                GboardRamblerScriptFixSettings.isBanglaItnEnabled(),
                GboardRamblerScriptFixSettings.isAutoPunctuationEnabled(),
                GboardRamblerScriptFixSettings.getAutoPunctuationMode());
    }

    /** Side-effect-free voice pipeline trace with explicit ITN and Auto-Punctuation toggles. */
    public static PipelineTrace traceVoice(
            String input, int forcedLayout3, boolean banglaDigits,
            boolean banglaItnEnabled, boolean autoPunctEnabled, String autoPunctMode) {
        long totalStartNs = System.nanoTime();
        String raw = input == null ? "" : input;
        ArrayList<StageStep> steps = new ArrayList<>();
        int layout = (forcedLayout3 >= 1 && forcedLayout3 <= 3) ? forcedLayout3 : currentLayout3();
        String layoutLabel = (layout == 1)
                ? ("All Bangla (বাংলা)" + (banglaDigits ? " · ০-৯" : " · 0-9"))
                : (layout == 2) ? "Mixed Bangla + English (abc → বাংলা)" : "English / Phonetic Latin";

        if (raw.isEmpty() || layout == 3) {
            long us = (System.nanoTime() - totalStartNs) / 1000L;
            steps.add(new StageStep("Keyboard Mode", raw, raw,
                    layoutLabel + (layout == 3 ? " (pass-through)" : " (empty)"), false, us));
            return new PipelineTrace(raw, raw, "", us, 0, steps);
        }

        boolean prevSuppress = GboardRamblerScriptFixSettings.isSuppressingSideEffects();
        GboardRamblerScriptFixSettings.setSuppressSideEffectsForCurrentThread(true);
        GboardRamblerLoanSpell.enterVoice();
        try {
            boolean banglaOnly = (layout == 1);
            boolean voiceMultilingual = (layout == 2);
            String curr = raw;
            steps.add(new StageStep("Keyboard Mode", raw, raw, layoutLabel, false, 0L));

            if (containsLatin(curr) && ensureDictionary() > 0) {
                long t0 = System.nanoTime();
                String pre = curr;
                curr = joinSplitPhrases(curr);
                boolean cliticExpanded = false;
                if (banglaOnly) {
                    String afterClitic = expandBanglaNumericClitics(curr);
                    cliticExpanded = !afterClitic.equals(curr);
                    curr = afterClitic;
                }
                steps.add(new StageStep("Phrase Join & Numeric Clitics", pre, curr,
                        cliticExpanded ? "Expanded Bangla numeric clitics"
                                : (curr.equals(pre) ? "Unchanged" : "Joined split phrase"),
                        !curr.equals(pre), (System.nanoTime() - t0) / 1000L));

                long tConv = System.nanoTime();
                String beforeConv = curr;
                if (voiceMultilingual) {
                    curr = GboardRamblerSegmentLock.process(curr);
                    steps.add(new StageStep("Mixed SegmentLock", beforeConv, curr,
                            curr.equals(beforeConv) ? "English/protected kept" : "Converted Bangla spans",
                            !curr.equals(beforeConv), (System.nanoTime() - tConv) / 1000L));
                } else {
                    LatinPassResult pass = convertLatinTokens(curr, true, true);
                    if (pass.convertedCount > 0) curr = pass.output;
                    else if (!cliticExpanded) curr = raw;
                    steps.add(new StageStep("Script & Loanword Conversion", beforeConv, curr,
                            pass.convertedCount > 0 ? ("Converted " + pass.convertedCount + " token(s)") : "No Latin converted",
                            !curr.equals(beforeConv), (System.nanoTime() - tConv) / 1000L));
                }
            }

            if (containsBengali(curr)) {
                long tNorm = System.nanoTime();
                String beforeNorm = curr;
                curr = GboardRamblerBanglaNormalizer.normalizeInternal(curr, banglaOnly, false);
                steps.add(new StageStep("Orthography & Context LM", beforeNorm, curr,
                        curr.equals(beforeNorm) ? "Clean" : "Repaired spelling / LM context",
                        !curr.equals(beforeNorm), (System.nanoTime() - tNorm) / 1000L));

                long tItn = System.nanoTime();
                String beforeItn = curr;
                if (banglaItnEnabled) curr = GboardRamblerBanglaITN.normalize(curr, banglaOnly && banglaDigits);
                steps.add(new StageStep("Bangla ITN", beforeItn, curr,
                        !banglaItnEnabled ? "Disabled"
                                : (curr.equals(beforeItn) ? "No spoken currency/time/OTP" : "Normalized spoken numbers"),
                        !curr.equals(beforeItn), (System.nanoTime() - tItn) / 1000L));
            }

            if (banglaOnly && banglaDigits && containsAsciiDigit(curr)) {
                long tDig = System.nanoTime();
                String beforeDig = curr;
                curr = applyDigitsAndDari(curr);
                steps.add(new StageStep("Bengali Numerals & Dari", beforeDig, curr,
                        curr.equals(beforeDig) ? "Protected spans kept ASCII" : "Converted digits to ০-৯",
                        !curr.equals(beforeDig), (System.nanoTime() - tDig) / 1000L));
            }

            if (containsBengali(curr)) {
                long tPunct = System.nanoTime();
                String beforePunct = curr;
                String mode = GboardRamblerScriptFixSettings.normalizeAutoPunctuationMode(autoPunctMode);
                boolean punctActive = autoPunctEnabled && !GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(mode);
                if (punctActive) {
                    curr = GboardRamblerBanglaNormalizer.runAutoPunctuationUnchecked(curr, mode);
                    if (curr.indexOf('.') >= 0) curr = GboardRamblerBanglaNormalizer.normalizeSentencePeriodsToDari(curr);
                }
                steps.add(new StageStep("Auto-Punctuation", beforePunct, curr,
                        !punctActive ? "Off" : ("Mode: " + mode + (curr.equals(beforePunct) ? " (unchanged)" : " (applied)")),
                        !curr.equals(beforePunct), (System.nanoTime() - tPunct) / 1000L));
            }

            long tExit = System.nanoTime();
            String beforeExit = curr;
            curr = GboardRamblerLoanSpell.exitText(raw, curr);
            if (curr == null) curr = beforeExit;
            if (!curr.equals(beforeExit)) {
                steps.add(new StageStep("NFC & Tag Restore", beforeExit, curr,
                        "Restored NFC / #tags / @handles", true, (System.nanoTime() - tExit) / 1000L));
            }
            return new PipelineTrace(raw, curr, "", (System.nanoTime() - totalStartNs) / 1000L, 0, steps);
        } catch (Throwable err) {
            long totalUs = (System.nanoTime() - totalStartNs) / 1000L;
            steps.add(new StageStep("Voice Pipeline Error", raw, raw, err.getClass().getSimpleName(), false, totalUs));
            return new PipelineTrace(raw, raw, "", totalUs, 0, steps);
        } finally {
            GboardRamblerLoanSpell.exitVoice();
            GboardRamblerScriptFixSettings.setSuppressSideEffectsForCurrentThread(prevSuppress);
        }
    }

    public static String process(String str) {
        return process(str, null);
    }

    public static String process(String str, Locale locale) {
        return process(str, locale, false, null);
    }

    private static String process(String str, Locale locale, boolean isVoice, Context ctx) {
        String out = processInternal(str, locale, isVoice, ctx);
        if (str != null && out != null) {
            GboardRamblerDiag.bump(out.equals(str) ? "diag_process_unchanged" : "diag_process_changed");
        }
        return out;
    }

    private static void incrementConverted(Context ctx) {
        if (ctx == null) {
            GboardRamblerScriptFixSettings.incrementConverted();
            return;
        }
        if (GboardRamblerScriptFixSettings.isSuppressingSideEffects()) return;
        SharedPreferences prefs = GboardRamblerScriptFixSettings.prefsOrNull(ctx);
        if (prefs == null) return;
        try {
            int next = prefs.getInt(GboardRamblerScriptFixSettings.PREF_KEY_CONVERTED_COUNT, 0) + 1;
            prefs.edit().putInt(GboardRamblerScriptFixSettings.PREF_KEY_CONVERTED_COUNT, next).apply();
        } catch (Throwable ignored) {}
    }

    private static String applyDigitsAndDari(String s) {
        String out = convertAsciiDigitsToBengali(s);
        return out.indexOf('.') >= 0 ? GboardRamblerBanglaNormalizer.normalizeSentencePeriodsToDari(out) : out;
    }

    private static String applyBanglaPostPass(
            String text, boolean doNormalize, boolean banglaOnly, boolean itnEnabled,
            boolean alwaysItn, boolean banglaDigitsOn) {
        String out = doNormalize ? GboardRamblerBanglaNormalizer.normalize(text, banglaOnly) : text;
        if (itnEnabled && (alwaysItn || containsBengali(out))) {
            out = GboardRamblerBanglaITN.normalize(out, banglaDigitsOn);
        }
        if (banglaDigitsOn && containsAsciiDigit(out)) {
            out = applyDigitsAndDari(out);
        }
        return out;
    }

    private static String processInternal(String input, Locale locale, boolean isVoice, Context ctx) {
        if (input == null || input.isEmpty()) return input;
        String text = input;
        try {
            int layout = currentLayout3();
            if (isVoice) {
                boolean enabled = ctx != null
                        ? GboardRamblerScriptFixSettings.isEnabled(ctx)
                        : GboardRamblerScriptFixSettings.isEnabled();
                if (!enabled || layout == 3) return input;
            } else if (!gateOpen(locale)) {
                return input;
            }
            boolean banglaOnly = (layout == 1);
            boolean voiceMultilingual = isVoice && (layout == 2);
            boolean banglaDigitsOn = banglaOnly && (ctx != null
                    ? GboardRamblerScriptFixSettings.isBanglaDigitsEnabled(ctx)
                    : GboardRamblerScriptFixSettings.isBanglaDigitsEnabled());
            boolean itnEnabled = isVoice && (ctx != null
                    ? GboardRamblerScriptFixSettings.isBanglaItnEnabled(ctx)
                    : GboardRamblerScriptFixSettings.isBanglaItnEnabled());

            if (!containsLatin(input)) {
                if (containsBengali(input) && (banglaOnly || voiceMultilingual)) {
                    String out = applyBanglaPostPass(input, true, banglaOnly, itnEnabled, true, banglaDigitsOn);
                    if (!out.equals(input)) incrementConverted(ctx);
                    return out;
                }
                if (banglaDigitsOn && containsAsciiDigit(input)) {
                    String digitConverted = convertAsciiDigitsToBengali(input);
                    if (!digitConverted.equals(input)) {
                        incrementConverted(ctx);
                        return digitConverted;
                    }
                }
                return input;
            }
            if (ensureDictionary() == 0) return input;
            text = joinSplitPhrases(input);
            if (voiceMultilingual) {
                String mixedOut = GboardRamblerBanglaNormalizer.normalize(GboardRamblerSegmentLock.process(text), false);
                if (itnEnabled && containsBengali(mixedOut)) {
                    mixedOut = GboardRamblerBanglaITN.normalize(mixedOut, false);
                }
                return mixedOut;
            }
            boolean numericCliticExpanded = false;
            if (banglaOnly) {
                String expanded = expandBanglaNumericClitics(text);
                numericCliticExpanded = !expanded.equals(text);
                text = expanded;
            }

            LatinPassResult pass = convertLatinTokens(text, banglaOnly, isVoice);
            if (pass.convertedCount == 0 && !numericCliticExpanded) {
                if (!text.equals(input)) GboardRamblerDiag.bump("diag_join_only");
                if (banglaOnly && (containsBengali(input) || containsAsciiDigit(input))) {
                    String out = applyBanglaPostPass(input, containsBengali(input), true, itnEnabled, false, banglaDigitsOn);
                    if (!out.equals(input)) incrementConverted(ctx);
                    return out;
                }
                return input;
            }
            String rawOut = pass.convertedCount > 0 ? pass.output : text;
            String result = applyBanglaPostPass(rawOut, true, banglaOnly, itnEnabled, false, banglaDigitsOn);
            logi("converted=" + pass.convertedCount + " inLen=" + text.length() + " outLen=" + result.length());
            incrementConverted(ctx);
            return result;
        } catch (Throwable th) {
            logw(th);
            return text;
        }
    }

    private static LatinPassResult convertLatinTokens(String text, boolean banglaOnlyLayout, boolean isVoice) {
        int len = text.length();
        boolean[] protectedChar = markProtectedSpans(text, GboardRamblerSegmentLock.TIME_SUFFIX, ALPHANUM_CODE_SPAN);

        ArrayList<String> tokens = new ArrayList<>();
        ArrayList<String> mapped = new ArrayList<>();
        ArrayList<Integer> kind = new ArrayList<>();
        int idx = 0;
        while (idx < len) {
            char ch = text.charAt(idx);
            if (isLatinLetter(ch)) {
                int end = idx + 1;
                while (end < len) {
                    char nc = text.charAt(end);
                    if (isLatinLetter(nc) || ((nc == '\'' || nc == '\u2019')
                            && end + 1 < len && isLatinLetter(text.charAt(end + 1)))) {
                        end++;
                    } else {
                        break;
                    }
                }
                String tok = text.substring(idx, end);
                tokens.add(tok);
                String conv = null;
                int k = 0;
                if (protectedChar[idx]) {
                    k = 6;
                } else if (tok.length() == 1) {
                    k = 4;
                } else {
                    String lo = tok.toLowerCase(Locale.US).replace('\u2019', '\'');
                    if (lo.indexOf('\'') >= 0) {
                        String contrBn = GboardRamblerLoanSpell.convertEnglishContraction(lo);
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
                            } else if (ENGLISH.contains(lo) || KEEP_TOKENS.contains(lo)) {
                                k = (KEEP_TOKENS.contains(lo) && FORCE_BANGLA.contains(lo) && !"to".equals(lo)) ? 3 : 2;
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
                tokens.add(String.valueOf(ch));
                mapped.add(null);
                kind.add(protectedChar[idx] ? 6 : 0);
                idx++;
            }
        }

        if (!banglaOnlyLayout) {
            int bnCount = 0, enCount = 0, forceCount = 0;
            for (int i = 0; i < tokens.size(); i++) {
                int k = kind.get(i);
                if (k == 1) bnCount++;
                else if (k == 2) enCount++;
                else if (k == 3 && tokens.get(i).length() >= 3) forceCount++;
            }
            int bnTotal = bnCount + forceCount;
            if (!(bnTotal >= 1 && bnTotal >= enCount)) return new LatinPassResult(text, 0);
        }

        StringBuilder sb = new StringBuilder(len + 16);
        int convertedCount = 0;
        String prevBn = null;
        int prevConvertedLoanEndIdx = -1;
        for (int i = 0; i < tokens.size(); i++) {
            String tok = tokens.get(i);
            int k = kind.get(i);
            if (k == 6 || (tok.length() <= 1 && !isLatinLetter(tok.charAt(0)))) {
                sb.append(tok);
                if (containsBengali(tok)) prevBn = extractLastBengaliWord(tok);
                else if (!isHorizontalWhitespace(tok)) prevBn = null;
                continue;
            }
            String outTok = null;
            boolean attachNoSpace = false;
            boolean wasLoanConverted = false;
            String nextBn = banglaOnlyLayout ? peekNextBanglaWord(tokens, kind, i) : null;
            if (banglaOnlyLayout && isPureBanglaHyphenEnclitic(tokens, i)) {
                outTok = HYPHEN_ENCLITICS.get(tok.toLowerCase(Locale.US));
            }
            if (outTok == null && tok.length() == 1) {
                String lo = tok.toLowerCase(Locale.US);
                boolean afterHyphen = i > 0 && isHyphenOrDashToken(tokens.get(i - 1));
                if ("a".equals(lo)) {
                    outTok = (isFollowedByDigitToken(tokens, i)
                            || (banglaOnlyLayout && isEnglishDominantSpan(tokens, kind, i, CLAUSE_DELIMS)))
                            ? "\u098f" : "\u0986";
                } else if ("e".equals(lo)) {
                    outTok = "\u098f";
                } else if ("i".equals(lo)) {
                    outTok = afterHyphen ? "\u0987" : "\u0986\u0987";
                } else if ("o".equals(lo)) {
                    outTok = "\u0993";
                } else {
                    outTok = convertTokenLoan(tok, lo);
                }
            } else if (outTok == null) {
                String lo = tok.toLowerCase(Locale.US).replace('\u2019', '\'');
                if (lo.indexOf('\'') >= 0) {
                    String contrOut = mapped.get(i);
                    if (contrOut == null) contrOut = GboardRamblerLoanSpell.convertEnglishContraction(lo);
                    if (contrOut != null) {
                        outTok = contrOut;
                        wasLoanConverted = true;
                    }
                }
                if (outTok == null && banglaOnlyLayout && "to".equals(lo)) {
                    if (hasImmediateBanglaNeighborLeft(tokens, kind, i)) {
                        outTok = "\u09a4\u09cb";
                    } else {
                        outTok = (hasImmediatePureEnglishLeft(tokens, kind, i)
                                || (isEnglishDominantSpan(tokens, kind, i, CLAUSE_DELIMS)
                                        && hasAdjacentEnglishToken(tokens, kind, i)))
                                ? "\u099f\u09c1" : "\u09a4\u09cb";
                    }
                }
                if (banglaOnlyLayout && ("ta".equals(lo) || "ti".equals(lo)) && i > 0) {
                    String enclOut = "ti".equals(lo) ? "\u099f\u09bf" : "\u099f\u09be";
                    if ("টা".equals(enclOut) && nextBn != null && TA_DEMONSTRATIVE_NEXT.contains(nextBn)) {
                        outTok = "\u09a4\u09be";
                    } else if (i >= 2 && " ".equals(tokens.get(i - 1)) && prevConvertedLoanEndIdx == i - 2) {
                        outTok = enclOut;
                        attachNoSpace = true;
                    }
                }
                if (banglaOnlyLayout && "er".equals(lo) && prevBn != null) outTok = "\u098f\u09b0";
                if (outTok == null) outTok = EXCEPTIONS.get(lo);
                if (outTok == null) {
                    outTok = GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(lo);
                    if (outTok != null) wasLoanConverted = true;
                }
                if (outTok == null) {
                    outTok = GboardRamblerLoanSpell.OVERRIDE.get(lo);
                    if (outTok != null) wasLoanConverted = true;
                }
                if (outTok == null && banglaOnlyLayout
                        && isAllCapsAcronymToken(tok, lo) && !isAllCapsBanglishClause(tokens, kind, i)) {
                    outTok = convertTokenLoan(tok, lo);
                    if (outTok != null) wasLoanConverted = true;
                }
                if (outTok == null) {
                    outTok = GboardRamblerTier1.get(lo);
                    if (outTok != null && ENGLISH.contains(lo) && !COLLISION_BANGLA.containsKey(lo)) {
                        wasLoanConverted = true;
                    }
                }
                if (outTok == null && banglaOnlyLayout) {
                    String collBn = COLLISION_BANGLA.get(lo);
                    boolean knownEnglishOrLoan = ENGLISH.contains(lo)
                            || GboardRamblerLoanSpell.hasLoanEntry(lo)
                            || GboardRamblerEnglishG2P.isEnglishOrInflected(lo, ENGLISH)
                            || (GboardRamblerEnglishG2P.looksLikeEnglishMorphology(lo)
                                    && !EXCEPTIONS.containsKey(lo)
                                    && !COLLISION_BANGLA.containsKey(lo)
                                    && GboardRamblerLoanSpell.banglish(lo) == null
                                    && GboardRamblerPhoneticDecoder.decode(lo, prevBn, nextBn) == null)
                            || (hasInternalUpper(tok)
                                    && !EXCEPTIONS.containsKey(lo)
                                    && GboardRamblerLoanSpell.banglish(lo) == null);
                    if (collBn != null && ENGLISH.contains(lo) && !FORCE_BANGLA.contains(lo)) {
                        outTok = pickCollisionWord(tokens, kind, i, tok, lo, collBn, prevBn, nextBn);
                        if (outTok != null && !outTok.equals(collBn)) wasLoanConverted = true;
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
                String normDisp = replaceCxToKs(tok, false);
                String normLo = replaceCxToKs(tok, true);
                outTok = convertTokenLoan(normDisp, normLo);
            }
            if (outTok != null && !GboardRamblerSentenceLang.wellFormed(outTok)) {
                outTok = GboardRamblerSentenceLang.repair(outTok);
            }
            if (outTok != null) {
                if (attachNoSpace && sb.length() > 0 && sb.charAt(sb.length() - 1) == ' ') {
                    sb.setLength(sb.length() - 1);
                }
                if (banglaOnlyLayout && !attachNoSpace
                        && i + 2 < tokens.size() && isHyphenOrDashToken(tokens.get(i + 1))
                        && tokens.get(i + 2).length() == 1 && isBengaliWordChar(tokens.get(i + 2).charAt(0))) {
                    StringBuilder sufSb = new StringBuilder();
                    int j = i + 2;
                    while (j < tokens.size() && tokens.get(j).length() == 1 && isBengaliWordChar(tokens.get(j).charAt(0))) {
                        sufSb.append(tokens.get(j).charAt(0));
                        j++;
                    }
                    boolean followedByHyphen = j < tokens.size() && isHyphenOrDashToken(tokens.get(j));
                    if (!followedByHyphen && sufSb.length() > 0) {
                        String morphJoined = GboardRamblerBanglaNormalizer.tryJoinBanglaOnlyLoanCaseSuffix(outTok, sufSb.toString());
                        if (morphJoined != null) {
                            outTok = morphJoined;
                            i = j - 1;
                        }
                    }
                }
                sb.append(outTok);
                convertedCount++;
                String bnLast = extractLastBengaliWord(outTok);
                prevBn = bnLast != null ? bnLast : prevBn;
                if (!attachNoSpace) prevConvertedLoanEndIdx = wasLoanConverted ? i : -1;
            } else {
                sb.append(tok);
                prevBn = null;
                prevConvertedLoanEndIdx = -1;
            }
        }
        return new LatinPassResult(sb.toString(), convertedCount);
    }

    private static boolean gateOpen(Locale locale) {
        if (!GboardRamblerScriptFixSettings.isEnabled()) return false;
        if (locale != null) {
            String lang = locale.getLanguage();
            return lang != null && lang.toLowerCase(Locale.US).startsWith("bn");
        }
        return isMultilingualBnActive();
    }

    private static InputMethodSubtype currentSubtypeOrNull() {
        Context app = GboardRamblerScriptFixSettings.currentApplication();
        if (app == null) return null;
        InputMethodManager imm = (InputMethodManager) app.getSystemService("input_method");
        return imm == null ? null : imm.getCurrentInputMethodSubtype();
    }

    private static boolean isMultilingualBnActive() {
        try {
            Context app = GboardRamblerScriptFixSettings.currentApplication();
            if (app == null) return true;
            InputMethodManager imm = (InputMethodManager) app.getSystemService("input_method");
            InputMethodSubtype sub = imm == null ? null : imm.getCurrentInputMethodSubtype();
            String loc = sub == null ? null : sub.getLocale();
            return loc != null && loc.toLowerCase(Locale.US).startsWith("bn");
        } catch (Throwable ignored) {
            return false;
        }
    }

    static int classifyLayout(String str, String str2) {
        if (str != null && str.toLowerCase(Locale.US).startsWith("bn")) {
            return (str2 == null || !str2.contains("TrySuppressingImeSwitcher")) ? 1 : 2;
        }
        return 2;
    }

    public static int currentLayout3() {
        try {
            if (jvmLayoutKind != 0) return jvmLayoutKind;
            int active = classifyActiveKeyboard(activeGboardLocale, activeGboardLayout);
            if (active != 0) return active;
            InputMethodSubtype sub = currentSubtypeOrNull();
            if (sub == null) return 2;
            String loc = sub.getLocale();
            String tag = sub.getLanguageTag();
            return GboardRamblerLayoutPair.adjust(classifyLayout3(loc, tag, sub.hashCode()), loc, tag);
        } catch (Throwable ignored) {
            return 2;
        }
    }

    public static int voiceLockKind() {
        int k = currentLayout3();
        return k == 1 ? 1 : (k == 3 ? 2 : 0);
    }

    public static List<Object> lockVoiceCandidates(List<Object> list, Object fallback) {
        int lockKind = voiceLockKind();
        if (lockKind != 2) preloadAllEnginesQuietAsync();
        if (lockKind == 0 || list == null || list.isEmpty()) return list;
        String prefix = lockKind == 1 ? "bn" : "en";
        Object match = null;
        for (Object item : list) {
            if (packTagStartsWith(item, prefix)) {
                match = item;
                break;
            }
        }
        if (match == null && fallback != null && packTagStartsWith(fallback, prefix)) match = fallback;
        if (match == null) return list;
        ArrayList<Object> out = new ArrayList<>(1);
        out.add(match);
        return out;
    }

    private static boolean packTagStartsWith(Object obj, String prefix) {
        if (obj == null) return false;
        try {
            Class<?> cls = obj.getClass();
            CachedPackTagField cached = cachedPackTagField;
            Field field;
            if (cached != null && cached.ownerClass == cls) {
                field = cached.field;
            } else {
                field = cls.getField("n");
                cachedPackTagField = new CachedPackTagField(cls, field);
            }
            if (field == null) return false;
            Object val = field.get(obj);
            return val instanceof String && ((String) val).toLowerCase(Locale.US).startsWith(prefix);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String voiceDiagString() {
        int l = currentLayout3();
        String layout = l == 1 ? "bn-only" : l == 2 ? "multilingual" : l == 3 ? "english" : "unknown";
        int lk = voiceLockKind();
        String lock = lk == 1 ? "bn" : lk == 2 ? "en" : "none";
        return "layout=" + layout + ", lock=" + lock + ", fallbackTag=" + voiceLanguageTagFallback();
    }

    public static String voiceLanguageTagFallback() {
        try {
            InputMethodSubtype sub = currentSubtypeOrNull();
            String loc = sub == null ? null : sub.getLocale();
            if (loc != null && !loc.isEmpty()) {
                return Locale.forLanguageTag(loc.replace('_', '-')).toLanguageTag();
            }
        } catch (Throwable ignored) {}
        return Locale.getDefault().toLanguageTag();
    }

    public static String subtypeDiagString() {
        try {
            Context app = GboardRamblerScriptFixSettings.currentApplication();
            if (app == null) return "ctx=null (jvm)";
            InputMethodManager imm = (InputMethodManager) app.getSystemService("input_method");
            if (imm == null) return "imm=null";
            InputMethodSubtype sub = imm.getCurrentInputMethodSubtype();
            return sub == null ? "subtype=null"
                    : "locale=" + sub.getLocale() + " mode=" + sub.getMode() + " extras=" + sub.getExtraValue();
        } catch (Throwable th) {
            return "error: " + th.getClass().getSimpleName();
        }
    }

    static boolean hasInternalUpper(String str) {
        for (int i = 1; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c >= 'A' && c <= 'Z') return true;
        }
        return false;
    }

    static boolean isLatinLetter(char c) {
        return isAsciiLatin(c);
    }

    private static boolean containsLatin(String str) {
        for (int i = 0; i < str.length(); i++) {
            if (isAsciiLatin(str.charAt(i))) return true;
        }
        return false;
    }

    static void logi(String str) {
        try {
            Log.i(TAG, str);
        } catch (Throwable ignored) {
            System.out.println("RamblerScriptFix: " + str);
        }
    }

    private static void logw(Throwable th) {
        try {
            Log.w(TAG, "process failed, returning original", th);
        } catch (Throwable ignored) {
            th.printStackTrace();
        }
    }

    private static boolean isHorizontalWhitespace(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != ' ' && c != '\t') return false;
        }
        return true;
    }

    private static String extractLastBengaliWord(String s) {
        if (s == null || s.isEmpty()) return null;
        int end = s.length() - 1;
        while (end >= 0 && !isBengaliWordChar(s.charAt(end))) end--;
        if (end < 0) return null;
        int start = end;
        while (start > 0 && isBengaliWordChar(s.charAt(start - 1))) start--;
        return s.substring(start, end + 1);
    }

    private static String joinSplitPhrases(String str) {
        String lower = str.toLowerCase(Locale.US);
        for (String[] pair : PHRASE_JOINS) {
            if (lower.indexOf(pair[0]) < 0) continue;
            String next = replaceWordIgnoreCase(str, lower, pair[0], pair[1]);
            if (next != str) {
                str = next;
                lower = str.toLowerCase(Locale.US);
            }
        }
        return str;
    }

    private static String replaceWordIgnoreCase(String str, String lower, String needle, String rep) {
        int nLen = needle.length();
        StringBuilder sb = null;
        int i = 0, copied = 0;
        while (true) {
            int hit = lower.indexOf(needle, i);
            if (hit < 0) break;
            int end = hit + nLen;
            boolean leftOk = hit == 0 || !isAsciiLatin(str.charAt(hit - 1));
            boolean rightOk = end >= str.length() || !isAsciiLatin(str.charAt(end));
            if (leftOk && rightOk) {
                if (sb == null) sb = new StringBuilder(str.length());
                sb.append(str, copied, hit).append(rep);
                copied = end;
            }
            i = end;
        }
        return sb == null ? str : sb.append(str, copied, str.length()).toString();
    }

    static void setBackgroundThreadPrioritySafely() {
        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
        } catch (Throwable ignored) {}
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

    /** Warms all offline Bangla engines sequentially on a single background daemon thread. */
    public static void preloadAllEnginesQuietAsync() {
        if (areAllBanglaEnginesLoaded() || !QUIET_PRELOAD_RUNNING.compareAndSet(false, true)) return;
        try {
            Thread t = new Thread(() -> {
                try {
                    setBackgroundThreadPrioritySafely();
                    ensureEnglishDictionaryOnly(); Thread.yield();
                    GboardRamblerLoanRepair.loadQuietlyIfNeeded(); Thread.yield();
                    GboardRamblerCodeSwitchModel.loadQuietlyIfNeeded(); Thread.yield();
                    GboardRamblerPunctuation.loadQuietlyIfNeeded(); Thread.yield();
                    GboardRamblerLoanSpell.loadQuietlyIfNeeded(); Thread.yield();
                    GboardRamblerBanglaLexicon.loadQuietlyIfNeeded(); Thread.yield();
                    GboardRamblerBanglaLM.loadQuietlyIfNeeded();
                } catch (Throwable ignored) {
                } finally {
                    QUIET_PRELOAD_RUNNING.set(false);
                }
            }, "rambler-bn-warm");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        } catch (Throwable ignored) {
            QUIET_PRELOAD_RUNNING.set(false);
        }
    }

    public static void preloadDictionary() {
        if (ENGLISH != null || englishLoading) return;
        synchronized (GboardRamblerScriptFix.class) {
            if (ENGLISH != null || englishLoading) return;
            englishLoading = true;
        }
        try {
            Thread t = new Thread(() -> {
                try {
                    setBackgroundThreadPrioritySafely();
                    ensureEnglishDictionaryOnly();
                } catch (Throwable ignored) {}
            }, "rambler-en-dict");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        } catch (Throwable ignored) {
            synchronized (GboardRamblerScriptFix.class) { englishLoading = false; }
        }
    }

    private static final class CompactAsciiWordSet extends AbstractSet<String> {
        private final byte[] blob;
        private final int[] offsets;
        private final int count;

        CompactAsciiWordSet(byte[] blob, int[] offsets, int count) {
            this.blob = blob;
            this.offsets = offsets;
            this.count = count;
        }

        @Override public int size() { return count; }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof String)) return false;
            String s = (String) o;
            int sLen = s.length();
            if (sLen == 0) return false;
            int lo = 0, hi = count - 1;
            while (lo <= hi) {
                int mid = (lo + hi) >>> 1;
                int start = offsets[mid], len = offsets[mid + 1] - start;
                int min = Math.min(len, sLen), cmp = 0;
                for (int k = 0; k < min; k++) {
                    int diff = (blob[start + k] & 0xFF) - s.charAt(k);
                    if (diff != 0) { cmp = diff; break; }
                }
                if (cmp == 0) cmp = len - sLen;
                if (cmp < 0) lo = mid + 1;
                else if (cmp > 0) hi = mid - 1;
                else return true;
            }
            return false;
        }

        @Override
        public Iterator<String> iterator() {
            return new Iterator<String>() {
                private int idx;
                @Override public boolean hasNext() { return idx < count; }
                @Override
                public String next() {
                    if (idx >= count) throw new NoSuchElementException();
                    int start = offsets[idx], len = offsets[idx + 1] - start;
                    idx++;
                    return new String(blob, start, len, StandardCharsets.US_ASCII);
                }
                @Override public void remove() { throw new UnsupportedOperationException(); }
            };
        }
    }

    private static Set<String> buildCompactEnglishWordSet() {
        byte[] blob = new byte[Math.max(1024, GboardRamblerEnglishWords.PACKED_BYTES)];
        int[] offsets = new int[Math.max(64, GboardRamblerEnglishWords.WORD_COUNT) + 1];
        int blobPos = 0, count = 0;
        boolean inWord = false;
        byte[] ioBuf = new byte[16384];
        try (GZIPInputStream gis = GboardRamblerPayloadCodec.openGzipAsset(
                GboardRamblerEnglishWords.assetName(), 16384)) {
            int n;
            while ((n = gis.read(ioBuf)) >= 0) {
                for (int i = 0; i < n; i++) {
                    byte b = ioBuf[i];
                    if (b == '\n' || b == '\r' || b == ' ') {
                        if (inWord) { count++; inWord = false; }
                    } else {
                        if (!inWord) {
                            if (count >= offsets.length - 1) offsets = Arrays.copyOf(offsets, offsets.length * 2);
                            offsets[count] = blobPos;
                            inWord = true;
                        }
                        if (blobPos >= blob.length) blob = Arrays.copyOf(blob, Math.max(blob.length * 2, blobPos + 1024));
                        blob[blobPos++] = b;
                    }
                }
            }
        } catch (Throwable ignored) {}
        if (inWord) count++;
        if (count >= offsets.length) offsets = Arrays.copyOf(offsets, count + 1);
        offsets[count] = blobPos;
        if (blobPos != blob.length) blob = Arrays.copyOf(blob, blobPos);
        if (count + 1 != offsets.length) offsets = Arrays.copyOf(offsets, count + 1);
        return new CompactAsciiWordSet(blob, offsets, count);
    }

    private static int ensureEnglishDictionaryOnly() {
        Set<String> existing = ENGLISH;
        if (existing != null) return existing.size();
        synchronized (GboardRamblerScriptFix.class) {
            existing = ENGLISH;
            if (existing != null) return existing.size();
            englishLoading = true;
        }
        try {
            synchronized (ENGLISH_LOAD_LOCK) {
                existing = ENGLISH;
                if (existing == null) {
                    existing = buildCompactEnglishWordSet();
                    ENGLISH = existing;
                }
            }
            return existing.size();
        } finally {
            synchronized (GboardRamblerScriptFix.class) { englishLoading = false; }
        }
    }

    static int ensureDictionary() {
        int size = ensureEnglishDictionaryOnly();
        GboardRamblerLoanSpell.preload();
        GboardRamblerCodeSwitchModel.preload();
        return size;
    }

    static String convertTokenOrig(String str, String str2) {
        return convertTokenOrig(str, str2, null, null);
    }

    static String convertTokenOrig(String str, String str2, String prevBn, String nextBn) {
        String hit = EXCEPTIONS.get(str2);
        if (hit != null) return hit;
        hit = GboardRamblerLoanSpell.banglish(str2);
        if (hit != null) return hit;
        hit = GboardRamblerPhoneticDecoder.decode(str2, prevBn, nextBn);
        if (hit != null) return hit;
        hit = GboardRamblerLoanSpell.loanTableDirect(str2);
        if (hit != null) return hit;
        if (GboardRamblerEnglishG2P.isEnglishOrInflected(str2, ENGLISH)
                || GboardRamblerEnglishG2P.looksLikeEnglishMorphology(str2)) {
            String g2p = GboardRamblerEnglishG2P.transliterate(str2, ENGLISH);
            if (g2p != null && !g2p.isEmpty()) return g2p;
        }
        if (JHA_WORDS.contains(str2)) str = replaceCharsJZ(str);
        return transliterate(str);
    }

    private static String replaceCxToKs(String tok, boolean lowercase) {
        int n = tok.length();
        if (lowercase) {
            for (int i = 0; i < n; i++) {
                char ch = tok.charAt(i);
                if (ch >= 128) {
                    return replaceCxToKs(tok.toLowerCase(Locale.US), false);
                }
            }
        }
        int first = -1;
        for (int i = 0; i < n; i++) {
            char ch = tok.charAt(i);
            if (ch == 'c' || ch == 'C' || ch == 'x' || ch == 'X'
                    || (lowercase && ch >= 'A' && ch <= 'Z')) {
                first = i;
                break;
            }
        }
        if (first < 0) return tok;
        StringBuilder sb = new StringBuilder(n + 4);
        sb.append(tok, 0, first);
        for (int i = first; i < n; i++) {
            char ch = tok.charAt(i);
            if (ch == 'c') sb.append('k');
            else if (ch == 'C') sb.append(lowercase ? 'k' : 'K');
            else if (ch == 'x') sb.append("ks");
            else if (ch == 'X') sb.append(lowercase ? "ks" : "Ks");
            else if (lowercase && ch >= 'A' && ch <= 'Z') sb.append((char) (ch + 32));
            else sb.append(ch);
        }
        return sb.toString();
    }

    private static String replaceCharsJZ(String str) {
        int n = str.length(), first = -1;
        for (int i = 0; i < n; i++) {
            char ch = str.charAt(i);
            if (ch == 'j' || ch == 'J') { first = i; break; }
        }
        if (first < 0) return str;
        StringBuilder sb = new StringBuilder(n);
        sb.append(str, 0, first);
        for (int i = first; i < n; i++) {
            char ch = str.charAt(i);
            sb.append(ch == 'j' ? 'z' : (ch == 'J' ? 'Z' : ch));
        }
        return sb.toString();
    }

    private static String transliterate(String str) {
        StringBuilder sb = new StringBuilder(str.length() * 3);
        int length = str.length(), i = 0;
        boolean prevCons = false;
        String prevConsKey = null;
        while (i < length) {
            if (matchAt(str, i, "ng")) {
                i += 2;
                boolean followedByVowel = i < length && startsVowel(str, i);
                if (prevCons) sb.append(HASANTA);
                if (followedByVowel) {
                    boolean pluralGulo = matchAt(str, i, "ulo") || matchAt(str, i, "ula");
                    sb.append(pluralGulo ? "নগ" : "\u0999\u09cd\u0997");
                    prevCons = true;
                } else {
                    sb.append(ANUSVARA);
                    prevCons = false;
                }
                prevConsKey = null;
            } else if (i == 0 && matchAt(str, i, "ri")) {
                sb.append("ঋ");
                i += 2;
                prevCons = false;
                prevConsKey = null;
            } else if (matchAt(str, i, "cchh") || matchAt(str, i, "cch")) {
                if (prevCons) sb.append(HASANTA);
                sb.append("চ্ছ");
                i += matchAt(str, i, "cchh") ? 4 : 3;
                prevCons = true;
                prevConsKey = "chh";
            } else {
                String[] v = matchTable(VOWELS, str, i);
                if (v != null) {
                    if (prevCons) {
                        sb.append(v[0].equals("o") && i + 1 == length ? O_KAR : v[2]);
                    } else {
                        sb.append(v[0].equals("o") && i > 0 ? "ও" : v[1]);
                    }
                    i += v[0].length();
                    prevCons = false;
                    prevConsKey = null;
                } else {
                    String[] c = matchTable(CONSONANTS, str, i);
                    if (c == null) return null;
                    boolean appendedHasanta = false;
                    if (prevCons && prevConsKey != null) {
                        if (prevConsKey.equals("c") && c[0].equals("ch")) {
                            sb.append("্ছ");
                            i += 2;
                            prevCons = true;
                            prevConsKey = "chh";
                        } else if (JOIN_PAIRS.contains(prevConsKey + c[0])) {
                            sb.append(HASANTA);
                            appendedHasanta = true;
                        }
                    }
                    String consText = c[1];
                    if (appendedHasanta && ("\u09df".equals(consText) || "\u09af\u09bc".equals(consText))) {
                        consText = "\u09af";
                    }
                    sb.append(consText);
                    prevConsKey = c[0];
                    i += prevConsKey.length();
                    prevCons = true;
                }
            }
        }
        return sb.toString();
    }

    private static boolean startsVowel(String str, int i) {
        return matchTable(VOWELS, str, i) != null
                || (i + 1 < str.length() && str.charAt(i) == 'r' && str.charAt(i + 1) == 'i');
    }

    private static boolean matchAt(String str, int i, String pat) {
        return str.regionMatches(false, i, pat, 0, pat.length());
    }

    private static String[] matchTable(String[][] table, String str, int i) {
        int len = str.length();
        char first = i < len ? str.charAt(i) : 0;
        String[] best = null;
        for (String[] row : table) {
            String pat = row[0];
            int plen = pat.length();
            if (plen == 0 || (i < len && pat.charAt(0) == first)) {
                if (matchAt(str, i, pat) && (best == null || plen > best[0].length())) best = row;
            }
        }
        if (best == null && i < len) {
            if (first >= 'A' && first <= 'Z') {
                char lo = (char) (first + ' ');
                for (String[] row : table) {
                    if (row[0].length() == 1 && row[0].charAt(0) == lo) return row;
                }
            }
        }
        return best;
    }

    /** Expands Bangla numeric-clitic hybrids (e.g. {@code 5jon -> 5 জন}) in Pure Bangla mode. */
    static String expandBanglaNumericClitics(String text) {
        if (text == null || text.isEmpty() || !containsAsciiDigit(text)) return text;
        Matcher m = BANGLA_NUMERIC_CLITIC_SPAN.matcher(text);
        if (!m.find()) return text;
        int n = text.length();
        boolean[] prot = markProtectedSpans(text, SEMVER_OR_IP_SPAN);
        StringBuilder sb = null;
        int last = 0;
        do {
            if (prot[m.start()]) continue;
            String cliticBn = NUMERIC_CLITICS.get(m.group(2).toLowerCase(Locale.US));
            if (cliticBn == null) continue;
            if (sb == null) sb = new StringBuilder(n + 16);
            sb.append(text, last, m.start()).append(m.group(1)).append(' ').append(cliticBn);
            last = m.end();
        } while (m.find());
        return sb == null ? text : sb.append(text, last, n).toString();
    }

    private static boolean containsAsciiDigit(String text) {
        if (text == null) return false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '0' && c <= '9') return true;
        }
        return false;
    }

    /** Converts ASCII digits 0-9 to Bengali ০-৯ while protecting URLs, emails, handles, hashtags, am/pm times, and codes. */
    public static String convertAsciiDigitsToBengali(String text) {
        if (text == null || text.isEmpty() || !containsAsciiDigit(text)) return text;
        int n = text.length();
        boolean[] prot = markProtectedSpans(text, DIGIT_TIME_SPAN, ALPHANUM_CODE_SPAN);
        StringBuilder sb = null;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c >= '0' && c <= '9' && !prot[i]) {
                if (sb == null) {
                    sb = new StringBuilder(n);
                    sb.append(text, 0, i);
                }
                sb.append((char) ('\u09e6' + (c - '0')));
            } else if (sb != null) {
                sb.append(c);
            }
        }
        return sb == null ? text : sb.toString();
    }

    private static boolean[] markProtectedSpans(String text, Pattern... extra) {
        int n = text.length();
        boolean[] prot = new boolean[n];
        boolean hasDot = false, hasColon = false, hasAt = false, hasHash = false;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c == '.') hasDot = true;
            else if (c == ':') hasColon = true;
            else if (c == '@') hasAt = true;
            else if (c == '#') hasHash = true;
        }
        if (hasDot || hasColon) markSpan(prot, URL_SPAN.matcher(text), n);
        if (hasAt && hasDot) markSpan(prot, EMAIL_SPAN.matcher(text), n);
        if (hasAt) markSpan(prot, GboardRamblerSegmentLock.HANDLE_SPAN.matcher(text), n);
        if (hasHash) markSpan(prot, HASHTAG_SPAN.matcher(text), n);
        for (Pattern p : extra) markSpan(prot, p.matcher(text), n);
        return prot;
    }

    private static void markSpan(boolean[] prot, Matcher m, int n) {
        while (m.find()) {
            for (int i = m.start(), end = Math.min(m.end(), n); i < end; i++) prot[i] = true;
        }
    }

    private static int findAdjacentNonHorizontalWs(ArrayList<String> tokens, int idx, int step) {
        for (int j = idx + step; j >= 0 && j < tokens.size(); j += step) {
            if (!isHorizontalWhitespace(tokens.get(j))) return j;
        }
        return -1;
    }

    private static boolean hasImmediateBanglaNeighborLeft(ArrayList<String> tokens, ArrayList<Integer> kind, int idx) {
        int j = findAdjacentNonHorizontalWs(tokens, idx, -1);
        if (j < 0) return false;
        String t = tokens.get(j);
        if (containsBengali(t)) {
            String lastBn = extractLastBengaliWord(t);
            return lastBn != null && !GboardRamblerLoanSpell.isKnownLoanOutput(lastBn);
        }
        int k = kind.get(j);
        return k == 1 || k == 3;
    }

    private static boolean hasImmediatePureEnglishLeft(ArrayList<String> tokens, ArrayList<Integer> kind, int idx) {
        int j = findAdjacentNonHorizontalWs(tokens, idx, -1);
        return j >= 0 && isPureEnglishNeighbor(tokens.get(j), kind.get(j));
    }

    private static boolean isEnglishDominantSpan(
            ArrayList<String> tokens, ArrayList<Integer> kind, int idx, String delims) {
        int start = idx;
        while (start > 0) {
            String t = tokens.get(start - 1);
            if (t.length() == 1 && delims.indexOf(t.charAt(0)) >= 0) break;
            start--;
        }
        int end = idx;
        while (end < tokens.size()) {
            String t = tokens.get(end);
            if (t.length() == 1 && delims.indexOf(t.charAt(0)) >= 0) break;
            end++;
        }
        int en = 0, bn = 0;
        for (int j = start; j < end; j++) {
            String t = tokens.get(j);
            int k = kind.get(j);
            if (containsBengali(t) || k == 1 || k == 3) {
                bn++;
            } else if (k == 2) {
                String lo = t.toLowerCase(Locale.US).replace('\u2019', '\'');
                if (lo.indexOf('\'') >= 0 || (!COLLISION_BANGLA.containsKey(lo) && !EXCEPTIONS.containsKey(lo))) en++;
            } else if (k == 4 && "i".equalsIgnoreCase(t)) {
                en++;
            }
        }
        return bn == 0 && en >= 2;
    }

    private static boolean hasAdjacentEnglishToken(ArrayList<String> tokens, ArrayList<Integer> kind, int idx) {
        for (int step : new int[]{-1, 1}) {
            for (int j = idx + step; j >= 0 && j < tokens.size(); j += step) {
                String t = tokens.get(j);
                if (t.length() == 1 && Character.isWhitespace(t.charAt(0))) continue;
                if (isPureEnglishNeighbor(t, kind.get(j))) return true;
                break;
            }
        }
        return false;
    }

    private static boolean isPureEnglishNeighbor(String t, int k) {
        if (k != 2) return false;
        String lo = t.toLowerCase(Locale.US).replace('\u2019', '\'');
        return !FORCE_BANGLA.contains(lo) && !COLLISION_BANGLA.containsKey(lo) && !EXCEPTIONS.containsKey(lo);
    }

    private static String peekNextBanglaWord(ArrayList<String> tokens, ArrayList<Integer> kind, int idx) {
        int j = findAdjacentNonHorizontalWs(tokens, idx, 1);
        if (j < 0) return null;
        String t = tokens.get(j);
        if (containsBengali(t)) return extractLastBengaliWord(t);
        if (t.isEmpty() || !isAsciiLatin(t.charAt(0)) || kind.get(j) == 6) return null;
        String lo = t.toLowerCase(Locale.US).replace('\u2019', '\'');
        String hit = EXCEPTIONS.get(lo);
        if (hit != null) return hit;
        hit = GboardRamblerTier1.get(lo);
        if (hit != null) return hit;
        hit = COLLISION_BANGLA.get(lo);
        if (hit != null) {
            if (!hasPureEnglishNeighborsOnBothSides(tokens, kind, j)) return hit;
            String collLoan = GboardRamblerLoanSpell.collisionEnglishLoan(lo);
            if (collLoan != null) return collLoan;
        }
        hit = GboardRamblerLoanSpell.banglish(lo);
        if (hit != null) return hit;
        return !ENGLISH.contains(lo) ? convertTokenLoan(t, lo) : GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(lo);
    }

    private static boolean hasPureEnglishNeighborsOnBothSides(
            ArrayList<String> tokens, ArrayList<Integer> kind, int idx) {
        int l = findAdjacentNonHorizontalWs(tokens, idx, -1);
        int r = findAdjacentNonHorizontalWs(tokens, idx, 1);
        return l >= 0 && r >= 0
                && isPureEnglishNeighbor(tokens.get(l), kind.get(l))
                && isPureEnglishNeighbor(tokens.get(r), kind.get(r));
    }

    private static String pickCollisionWord(
            ArrayList<String> tokens, ArrayList<Integer> kind, int idx,
            String tok, String lo, String bnCand, String prevBn, String nextBn) {
        String loanCand = GboardRamblerLoanSpell.collisionEnglishLoan(lo);
        if (loanCand == null) loanCand = GboardRamblerLoanSpell.loanTableDirect(lo);
        if (loanCand == null) loanCand = convertTokenLoan(tok, lo);
        if (loanCand == null) return bnCand;

        int l = findAdjacentNonHorizontalWs(tokens, idx, -1);
        int r = findAdjacentNonHorizontalWs(tokens, idx, 1);
        boolean leftBn = l >= 0 && (containsBengali(tokens.get(l)) || kind.get(l) == 1 || kind.get(l) == 3);
        boolean leftPureEn = l >= 0 && !leftBn && isPureEnglishNeighbor(tokens.get(l), kind.get(l));
        boolean rightBn = r >= 0 && (containsBengali(tokens.get(r)) || kind.get(r) == 1 || kind.get(r) == 3);
        boolean rightPureEn = r >= 0 && !rightBn && isPureEnglishNeighbor(tokens.get(r), kind.get(r));
        if (leftPureEn && rightPureEn) return loanCand;

        int clauseBn = 0;
        for (int step : new int[]{-1, 1}) {
            for (int j = idx + step; j >= 0 && j < tokens.size(); j += step) {
                String t = tokens.get(j);
                if (t.length() == 1 && CLAUSE_DELIMS.indexOf(t.charAt(0)) >= 0) break;
                if (containsBengali(t) || kind.get(j) == 1 || kind.get(j) == 3) clauseBn++;
            }
        }
        if (clauseBn == 0 && (leftPureEn || rightPureEn
                || isEnglishDominantSpan(tokens, kind, idx, CLAUSE_DELIMS)
                || isEnglishDominantSpan(tokens, kind, idx, SENTENCE_DELIMS))) {
            return loanCand;
        }
        if (!leftPureEn && !rightPureEn) return bnCand;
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

    private static boolean isFollowedByDigitToken(ArrayList<String> tokens, int idx) {
        int j = findAdjacentNonHorizontalWs(tokens, idx, 1);
        if (j < 0 || tokens.get(j).isEmpty()) return false;
        char c = tokens.get(j).charAt(0);
        return (c >= '0' && c <= '9') || isBengaliDigit(c);
    }

    private static boolean isHyphenOrDashToken(String s) {
        return s != null && s.length() == 1 && isHyphen(s.charAt(0));
    }

    private static boolean isPureBanglaHyphenEnclitic(ArrayList<String> tokens, int idx) {
        if (idx < 2 || !isHyphenOrDashToken(tokens.get(idx - 1))) return false;
        if (idx + 1 < tokens.size() && isHyphenOrDashToken(tokens.get(idx + 1))) return false;
        String prev = tokens.get(idx - 2);
        if (prev == null || prev.isEmpty()) return false;
        char last = prev.charAt(prev.length() - 1);
        if (!(isAsciiLatin(last) || (last >= '0' && last <= '9') || (last >= '\u0980' && last <= '\u09ff'))) {
            return false;
        }
        String tok = tokens.get(idx);
        String lo = tok.toLowerCase(Locale.US);
        if (!HYPHEN_ENCLITICS.containsKey(lo)) return false;
        if (isEnglishHyphenCompound(prev.toLowerCase(Locale.US), lo)) return false;
        if (("a".equals(lo) || "e".equals(lo)) && !tok.equals(lo)) return false;
        if (("i".equals(lo) || "o".equals(lo)) && (!tok.equals(lo) || prev.length() < 3)) return false;
        return true;
    }

    static boolean isEnglishHyphenCompound(String left, String right) {
        if ("to".equals(right) && EN_HYPHEN_TO_LEFT.contains(left)) return true;
        if ("take".equals(right) && EN_HYPHEN_TAKE_LEFT.contains(left)) return true;
        if ("in".equals(right) && EN_HYPHEN_IN_LEFT.contains(left)) return true;
        return ("e".equals(left) && "mail".equals(right))
                || ("wi".equals(left) && "fi".equals(right))
                || ("add".equals(left) && "on".equals(right))
                || ("co".equals(left) && "op".equals(right));
    }

    private static boolean isAllCapsAcronymToken(String tok, String lo) {
        if (tok == null || tok.length() < 2 || tok.length() > 5) return false;
        for (int i = 0; i < tok.length(); i++) {
            char c = tok.charAt(i);
            if (c < 'A' || c > 'Z') return false;
        }
        return !GboardRamblerSentenceLang.bnWord(lo);
    }

    private static boolean isAllCapsBanglishClause(ArrayList<String> tokens, ArrayList<Integer> kind, int idx) {
        int start = idx;
        while (start > 0) {
            String t = tokens.get(start - 1);
            if (t.length() == 1 && CLAUSE_DELIMS.indexOf(t.charAt(0)) >= 0) break;
            start--;
        }
        int end = idx + 1;
        while (end < tokens.size()) {
            String t = tokens.get(end);
            if (t.length() == 1 && CLAUSE_DELIMS.indexOf(t.charAt(0)) >= 0) break;
            end++;
        }
        int multiLatin = 0;
        boolean hasLongBangla = false;
        Set<String> enDict = ENGLISH;
        for (int j = start; j < end; j++) {
            if (kind.get(j) == 6) continue;
            String t = tokens.get(j);
            if (t.length() < 2 || !isAsciiLatin(t.charAt(0))) continue;
            multiLatin++;
            String lo = t.toLowerCase(Locale.US).replace('\u2019', '\'');
            if (!t.equals(t.toUpperCase(Locale.US)) || lo.equals(t)) return false;
            if (GboardRamblerSentenceLang.EN_GRAM.contains(lo) || GboardRamblerSentenceLang.EN_SLANG.contains(lo)) {
                return false;
            }
            boolean isBnCore = GboardRamblerSentenceLang.BN_GRAM.contains(lo)
                    || GboardRamblerSentenceLang.BN_CONTENT.contains(lo)
                    || GboardRamblerSentenceLang.DEMOTION_EXEMPT.contains(lo)
                    || EXCEPTIONS.containsKey(lo);
            if (enDict != null && enDict.contains(lo) && !isBnCore
                    && !GboardRamblerSentenceLang.COLLISION.contains(lo)
                    && !GboardRamblerSentenceLang.CONTEXT.contains(lo)) {
                return false;
            }
            if (lo.length() >= 4 && isBnCore) hasLongBangla = true;
        }
        return multiLatin >= 2 && hasLongBangla;
    }

    public static void recordEngine(Object obj) {
        if (obj == null) {
            lastVoiceEngine = "null";
            return;
        }
        try {
            lastVoiceEngine = obj.toString();
        } catch (Throwable ignored) {
            lastVoiceEngine = "error";
        }
    }

    public static String engineDiagString() {
        String s = lastVoiceEngine;
        return "engine=" + (s == null ? "none-yet" : s);
    }
}
