package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.*;

import android.content.Context;
import android.os.Process;
import android.util.Log;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime;
import com.akshaykadam.pixelboard.extension.ramblerlite.GboardRamblerLiteScriptRuntime.ActiveKeyboardMode;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

import dev.abotmaker.ramblerenhancements.RamblerTextPipeline.PipelineTrace;
import dev.abotmaker.ramblerenhancements.RamblerTextPipeline.StageStep;

public final class GboardRamblerScriptFix {
    private static final String ANUSVARA = "ং", HASANTA = "্", O_KAR = "ো", TAG = "RamblerScriptFix";
    private static final String CLAUSE_DELIMS = ".?!\u0964\n,;:", SENTENCE_DELIMS = ".?!\u0964\n";
    private static final String[] ASCII_CHARS = buildAsciiChars();

    static volatile Set<String> ENGLISH = null;

    static final Map<String, String> COLLISION_BANGLA = Collections.unmodifiableMap(packedMap(
            "age=আগে|take=তাকে|tar=তার|din=দিন|rate=রাতে|hate=হাতে|jane=জানে|bose=বসে|dine=দিনে|sore=সরে|bare=বারে|name=নামে|nite=নিতে|er=এর|ta=টা|tai=তাই|pore=পরে|mane=মানে|bole=বলে|kane=কানে|hole=হলে|pare=পারে|ache=আছে|kache=কাছে|ase=আসে|gelo=গেল|dilo=দিল|nilo=নিল|pelo=পেল|"
            + "niche=নিচে|goto=গত|tate=তাতে|taka=টাকা|ek=এক|tin=তিন|char=চার|bar=বার|kal=কাল|rat=রাত|hat=হাত|mat=মাঠ|man=মান|nam=নাম|dam=দাম|kam=কাম|mon=মন|bon=বন|jon=জন|kon=কোন|dal=ডাল|jal=জাল|lal=লাল|mal=মাল|pal=পাল|sal=সাল|tal=তাল|bat=বাত|pat=পাত|sat=সাত|pan=পান|por=পর|"
            + "tor=তোর|kobe=কবে|moto=মতো|ora=ওরা|era=এরা|oi=ওই|ei=এই|or=ওর|ja=যা|je=যে|ke=কে|ki=কি|na=না|se=সে|te=তে|re=রে|ra=রা|ar=আর|rag=রাগ|ore=ওরে|dash=দশ|baba=বাবা|mama=মামা|dada=দাদা|chacha=চাচা|kaka=কাকা|bhat=ভাত|ghat=ঘাট|path=পথ|rath=রথ|sath=সাথ|kor=কর|mor=মর|"
            + "dor=দর|jor=জোর|hor=হর|gor=গড়|bor=বড়|sor=সর|nor=নড়|par=পার|mar=মার|har=হার|kar=কার|sar=সার|kom=কম|dom=দম|jom=জম|ban=বান|dan=দান|gan=গান|jan=জান|kan=কান|ran=রান|tan=টান|van=ভ্যান|chole=চলে|dole=দলে|jole=জ্বলে|kole=কোলে|mole=মলে|pole=পলে|khelo=খেলো|"
            + "pane=পানে|tane=টানে|gane=গানে|dane=দানে|bache=বাঁচে|nache=নাচে|pase=পাশে|base=বাসে|mase=মাসে|ese=এসে|die=দিয়ে|nie=নিয়ে|mas=মাস|mash=মাস|ken=কেন|asi=আসি|ber=বের|dar=দার|dei=দেই|doi=দই|hai=হায়|kara=কারা|mana=মানা|mere=মেরে|pete=পেতে|sara=সারা|ses=শেষ|soho=সহ|"
            + "uni=উনি|val=ভালো|fire=ফিরে|sale=সালে|jay=যায়|hay=হয়|chan=চান"));

    static final Map<String, String> EXCEPTIONS = packedMap(
            "bhalo=ভালো|valo=ভালো|bhale=ভালো|vale=ভালো|bhaloi=ভালোই|valoi=ভালোই|bhalobhabe=ভালোভাবে|bhalovabe=ভালোভাবে|valobhabe=ভালোভাবে|valovabe=ভালোভাবে|bohalo=ভালো|bhasha=ভাষা|bhalobasha=ভালোবাসা|valobasha=ভালোবাসা|bhalobashi=ভালোবাসি|valobashi=ভালোবাসি|bojho=বোঝো|bojha=বোঝা|"
            + "bujha=বোঝা|buja=বোঝা|buza=বোঝা|bujhe=বুঝে|buje=বুঝে|buze=বুঝে|buzhe=বুঝে|bujhi=বুঝি|buji=বুঝি|buzi=বুঝি|buzhi=বুঝি|bujhte=বুঝতে|bujte=বুঝতে|buzte=বুঝতে|buzhte=বুঝতে|bujhlam=বুঝলাম|bujlam=বুঝলাম|buzlam=বুঝলাম|bujhbe=বুঝবে|bujbe=বুঝবে|buzbe=বুঝবে|bujhbo=বুঝব|"
            + "bujbo=বুঝব|buzbo=বুঝব|bujhche=বুঝছে|bujche=বুঝছে|buzche=বুঝছে|bujhtese=বুঝতেছে|bujtese=বুঝতেছে|buztese=বুঝতেছে|bujhen=বুঝেন|bujen=বুঝেন|buzen=বুঝেন|bujhechi=বুঝেছি|bujechi=বুঝেছি|bujheche=বুঝেছে|bujeche=বুঝেছে|bhor=ভোর|shob=সব|sob=সব|shobi=সবই|sobi=সবই|shobai=সবাই|"
            + "sobai=সবাই|shobar=সবার|sobar=সবার|shobkichu=সবকিছু|sobkichu=সবকিছু|shobkisu=সবকিছু|sobkisu=সবকিছু|shobkichui=সবকিছুই|sobkichui=সবকিছুই|shobsomoy=সবসময়|shobshomoy=সবসময়|sobsomoy=সবসময়|shobcheye=সবচেয়ে|sobcheye=সবচেয়ে|shobgulo=সবগুলো|sobgulo=সবগুলো|shobta=সবটা|sobta=সবটা|"
            + "shundor=সুন্দর|sundor=সুন্দর|shundorbhabe=সুন্দরভাবে|sundorbhabe=সুন্দরভাবে|shundorvabe=সুন্দরভাবে|sundorvabe=সুন্দরভাবে|shomoy=সময়|somoy=সময়|hoitese=হচ্ছে|hoiteche=হচ্ছে|hocche=হচ্ছে|hoitesilo=হচ্ছিল|kortese=করতেছে|boltese=বলতেছে|likhtese=লিখতেছে|bananta=বানানটা|shomoye=সময়ে|"
            + "shathe=সাথে|sathe=সাথে|shomossa=সমস্যা|somossa=সমস্যা|shomosya=সমস্যা|shomadhan=সমাধান|somadhan=সমাধান|shombhob=সম্ভব|sombhob=সম্ভব|shohoj=সহজ|sohoj=সহজ|shohoje=সহজে|shompurno=সম্পূর্ণ|sompurno=সম্পূর্ণ|shomporke=সম্পর্কে|somporke=সম্পর্কে|shorasori=সরাসরি|sorasori=সরাসরি|shorkar=সরকার|"
            + "sorkar=সরকার|shadharon=সাধারণ|sadharon=সাধারণ|shothik=সঠিক|sothik=সঠিক|shudhu=শুধু|sudhu=শুধু|shobdo=শব্দ|shotto=সত্য|shotti=সত্যি|sotti=সত্যি|boi=বই|koi=কই|brishti=বৃষ্টি|bristi=বৃষ্টি|sristi=সৃষ্টি|shesh=শেষ|shono=শোনো|shonen=শোনেন|ashi=আসি|ashe=আসে|ashbe=আসবে|"
            + "asho=আসো|aslo=আসলো|asole=আসলে|asol=আসল|ashun=আসুন|basha=বাসা|borsha=বর্ষা|tomake=তোমাকে|tomar=তোমার|tomay=তোমায়|tomader=তোমাদের|kono=কোনো|boro=বড়ো|chhoto=ছোট|choto=ছোট|koto=কত|joto=যত|toto=তত|oto=অত|shoto=শত|mota=মোটা|howa=হওয়া|kew=কেউ|keu=কেউ|kothao=কোথাও|"
            + "kothay=কোথায়|jodi=যদি|shokal=সকাল|shokale=সকালে|jinish=জিনিস|ekta=একটা|ekti=একটি|ektu=একটু|korchi=করছি|korchhe=করছে|korchho=করছ|korchhish=করছিস|korchhilam=করছিলাম|roj=রোজ|aschi=আসছি|porche=পড়ছে|jabo=যাব|jak=যাক|jakh=যাক|dekha=দেখা|jawa=যাওয়া|jawar=যাওয়ার|jeno=যেন|"
            + "jora=জোড়া|jor=জোর|jore=জোরে|jog=যোগ|jogajog=যোগাযোগ|jonno=জন্য|jonne=জন্য|jothesto=যথেষ্ট|jagah=জাগা|jatiyo=জাতীয়|soja=সোজা|sojha=সোজা|khoj=খোঁজ|khoje=খোঁজে|khojar=খোঁজার|khojo=খোঁজো|khojen=খোঁজেন|roja=রোজা|rojar=রোজার|pathao=পাঠাও|patha=পাঠা|pathai=পাঠাই|"
            + "pathay=পাঠায়|pathiye=পাঠিয়ে|pathan=পাঠান|pathano=পাঠানো|pathanor=পাঠানোর|pathabe=পাঠাবে|pathaben=পাঠাবেন|pathacchi=পাঠাচ্ছি|pathacchhe=পাঠাচ্ছে|pathachhi=পাঠাচ্ছি|pathalam=পাঠালাম|pathalo=পাঠালো|pathalen=পাঠালেন|pathale=পাঠালে|pathali=পাঠালি|pathiechi=পাঠিয়েছি|thik=ঠিক|thikana=ঠিকানা|"
            + "thanda=ঠান্ডা|thikthak=ঠিকঠাক|thikmoto=ঠিকমতো|byapar=ব্যাপার|bapar=ব্যাপার|fatafati=ফাটাফাটি|fotafati=ফাটাফাটি|soboi=সবই|shoboi=সবই|abostha=অবস্থা|obostha=অবস্থা|ekdam=একদম|beshirbhag=বেশিরভাগ|beshibhag=বেশিরভাগ|likhtesi=লিখতেছি|likhtechi=লিখতেছি|boltesi=বলতেছি|kortesi=করতেছি|"
            + "kalke=কালকে|kintu=কিন্তু|monta=মনটা|taratari=তাড়াতাড়ি|dhonnobad=ধন্যবাদ|eita=এটা|eitar=এটার|oita=ওটা|seita=সেটা|tajmahal=তাজমহল|ashbo=আসবো|asbo=আসবো|asbe=আসবে|asben=আসবেন|aste=আসতে|asun=আসুন|asen=আসেন|asi=আসি|aso=আসো|aslam=আসলাম|ache=আছে|achhe=আছে|achi=আছি|"
            + "chhele=ছেলে|chheler=ছেলের|chhara=ছাড়া|chhilo=ছিল|chilo=ছিল|chilam=ছিলাম|chilen=ছিলেন|chile=ছিলে|diyeche=দিয়েছে|diyechi=দিয়েছি|nieche=নিয়েছে|niechi=নিয়েছি|giyeche=গিয়েছে|giyechi=গিয়েছি|hoyeche=হয়েছে|hoyechi=হয়েছি|lagche=লাগছে|lagchhe=লাগছে|lagchi=লাগছি|legeche=লেগেছে|"
            + "legechi=লেগেছি|dhaka=ঢাকা|dhakar=ঢাকার|dhakay=ঢাকায়|office=অফিস|maja=মজা|majar=মজার|moja=মজা|mojar=মজার|bolchi=বলছি|bolche=বলছে|bolchhe=বলছে|sunchi=শুনছি|sunche=শুনছে|khachi=খাচ্ছি|khache=খাচ্ছে|pachi=পাচ্ছি|pache=পাচ্ছে|dekhchi=দেখছি|dekhche=দেখছে|hoche=হচ্ছে|hochhe=হচ্ছে|"
            + "hochhi=হচ্ছি|uthchi=উঠছি|uthche=উঠছে|ghumachi=ঘুমাচ্ছি|ghumache=ঘুমাচ্ছে|keyboard=কিবোর্ড|now=নাও|kisu=কিছু|kichu=কিছু|kichui=কিছুই|kisui=কিছুই|okkhor=অক্ষর|asce=আসছে|asche=আসছে|purota=পুরোটা|purotai=পুরোটাই|purata=পুরাটা|puratai=পুরাটাই|jache=যাচ্ছে|jachhe=যাচ্ছে|supposed=সাপোজড|"
            + "typing=টাইপিং|tokhon=তখন|ekhon=এখন|ekhoni=এখনই|ekdom=একদম|ekdomi=একদমই|deya=দেওয়া|dewa=দেওয়া|neya=নেওয়া|newa=নেওয়া|bhabe=ভাবে|vabe=ভাবে|kivabe=কীভাবে|kibhabe=কীভাবে|evabe=এভাবে|ebhabe=এভাবে|likhte=লিখতে|dekhte=দেখতে|ebong=এবং|tahole=তাহলে|karon=কারণ|banglate=বাংলাতে|"
            + "banglay=বাংলায়|saler=সালের|shaler=সালের|colabe=কোল্যাবে|moto=মতো|kobe=কবে|tor=তোর|tate=তাতে|ashte=আস্তে|bolsi=বলছি|jani=জানি|korsi=করছি|khaisi=খাইছি|gesi=গেছি|disi=দিছি|nisi=নিছি|dekhsi=দেখছি|parsi=পারছি|lagse=লাগছে|hoise=হইছে|mishai=মিশাই|mishay=মিশায়|sab=সব|pare=পারে|"
            + "paare=পারে|lekha=লেখা|lokjon=লোকজন|lokzon=লোকজন|likhchilam=লিখছিলাম|jono=জন্য|banan=বানান|paishi=পাইছি|paisi=পাইছি|asha=আসা|allah=আল্লাহ|allahr=আল্লাহর|rambler=রাম্বলার|ramlar=রাম্বলার|ramlarer=রাম্বলারের|outpute=আউটপুটে|naam=নাম|naame=নামে|namey=নামে|eksho=একশো|"
            + "duisho=দুইশো|tinsho=তিনশো|charsho=চারশো|panchsho=পাঁচশো|pachsho=পাঁচশো|choysho=ছয়শো|satsho=সাতশো|atsho=আটশো|noysho=নয়শো|hajar=হাজার|hazar=হাজার|poune=পৌনে|lakh=লাখ|koti=কোটি|ziaur=জিয়াউর|jiaur=জিয়াউর|jiyaur=জিয়াউর|ziaurer=জিয়াউরের|"
            + "appta=অ্যাপটা|appti=অ্যাপটি|apptar=অ্যাপটার|apptir=অ্যাপটির|postta=পোস্টটা|postti=পোস্টটি|keyboardta=কিবোর্ডটা|keyboardti=কিবোর্ডটি");

    private static final HashSet<String> FORCE_BANGLA = packedSet("aj|na|to|re|ta|te|ke|je|se|bo|lo|ami|ki|bangladesh|dhaka|boi|ek|de|dei");
    private static final HashSet<String> JOIN_PAIRS = packedSet(
            "kk|tt|dd|nn|pp|mm|bb|gg|jj|ll|ss|cc|TT|DD|NN|chchh|chch|cchh|chhchh|kr|gr|tr|dr|pr|br|sr|Sr|ky|gy|cy|ty|py|by|ny|ly|tn|tv|db|nd|ndh|nt|nT|nD|nDh|"
            + "nk|ng|ns|nsh|mp|mb|lp|sk|st|sth|sT|sTh|sp|sm|sn|ShT|ShTh|ShN|kt|pt|bd|ddh|gd|gdh|Ngk|Ngg|NYc|NYch|NYjh|NTh|ND|NDh|rn|rT|rg");
    private static final HashSet<String> JHA_WORDS = packedSet(
            "aj|ajke|ajker|laj|kaj|kaje|kajer|kajta|kajei|kajgulo|baje|bajey|bajano|sahaj|sahaje|nijer|nijei|nije|nij|nijke|nijeder|nijera|taja|tajar|sajano|sajai|sajiye|"
            + "sajan|dujon|dujone|dujonke|bijoy|bijoyer|gajor|jamai|jani|jano|jana|jante|jantam|janen|janbe|janiye|janiyechi|janlam|janlen|janano|janai|januk|janey|jiniser|"
            + "jinishgulo|jibon|jibone|jayga|jaygay|jol|jole|jal|jala|jobab|jobabe|jotil|joruri|jomi|jomin|jomir|jama|jamar|janala|janalay|joy|jago|jaga|jagte|jagche|jagiye|jagchhe|jaglam|jorimana|joriman");
    static final HashSet<String> KEEP_TOKENS = packedSet("melbourne|sydney|australia|london|dubai|singapore|tokyo|paris|perth|brisbane|adelaide|america|canada|victoria");
    private static final String[][] VOWELS = {
            {"aa","আ","া"}, {"a","আ","া"}, {"ee","ই","ি"}, {"ii","ঈ","ী"}, {"I","ঈ","ী"}, {"i","ই","ি"}, {"uu","ঊ","ু"}, {"oo","উ","ু"},
            {"U","ঊ","ূ"}, {"u","উ","ু"}, {"E","এ","ে"}, {"e","এ","ে"}, {"oi","ঐ","ৈ"}, {"OI","ঐ","ৈ"}, {"ou","ঔ","ৌ"}, {"OU","ঔ","ৌ"}, {"ow","ঔ","ৌ"}, {"O","ও",O_KAR}, {"o","অ",""}};
    private static final String[][] CONSONANTS = {
            {"kSh","ক্ষ"}, {"chh","ছ"}, {"Ng","ঙ"}, {"kh","খ"}, {"k","ক"}, {"gh","ঘ"}, {"g","গ"}, {"sh","শ"}, {"ch","চ"}, {"jh","ঝ"}, {"j","য"}, {"NY","ঞ"}, {"Th","ঠ"}, {"T","ট"},
            {"Dh","ঢ"}, {"D","ড"}, {"N","ণ"}, {"th","থ"}, {"t","ত"}, {"dh","ধ"}, {"d","দ"}, {"n","ন"}, {"ph","ফ"}, {"p","প"}, {"f","ফ"}, {"bh","ভ"}, {"b","ব"}, {"v","ভ"}, {"m","ম"},
            {"z","জ"}, {"r","র"}, {"l","ল"}, {"Sh","ষ"}, {"S","শ"}, {"s","স"}, {"h","হ"}, {"Rh","\u09a2\u09bc"}, {"R","\u09a1\u09bc"}, {"Y","\u09af\u09bc"}, {"y","\u09af\u09bc"}, {"q","ক"}, {"w","ও"}};
    private static final String[][] PHRASE_JOINS = {{"kal ke","kalke"}, {"kal-ke","kalke"}, {"aj ke","ajke"}, {"aj-ke","ajke"}};
    private static final Map<String, String> NUMERIC_CLITICS = packedMap(
            "jon=জন|jone=জনে|joner=জনের|tk=টাকা|taka=টাকা|tarikh=তারিখ|tarikhe=তারিখে|gulo=গুলো|gula=গুলা|gulor=গুলোর|din=দিন|bar=বার|bochor=বছর|mash=মাস|mas=মাস|ghonta=ঘণ্টা|minit=মিনিট");
    static final Map<String, String> HYPHEN_ENCLITICS = packedMap(
            "i=ই|o=ও|e=এ|a=এ|ta=টা|ti=টি|te=তে|ke=কে|er=এর|ra=রা|der=দের|tay=টায়|tar=টার|tuku=টুকু|take=টাকে|tate=টাতে|gulo=গুলো|gula=গুলা|gulor=গুলোর|gulote=গুলোতে|guloke=গুলোকে|to=তো|na=না");
    private static final HashSet<String> EN_HYPHEN_TO_LEFT = packedSet("up|go|how|one|day|face|end|peer|door|step|side|back|head"),
            EN_HYPHEN_TAKE_LEFT = packedSet("double|re|in|out|up"), EN_HYPHEN_IN_LEFT = packedSet("opt|log|sign|built|check"),
            TA_DEMONSTRATIVE_NEXT = packedSet("না|ঠিক|কিন্তু|হলে|হয়|হবে|জানি|নয়");

    static final Pattern URL_SPAN = Pattern.compile("(?i:https?://)\\S+|(?i:www\\.)[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+(?:[/?#]\\S*)?|[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|(?<![A-Za-z0-9])(?:[A-Za-z0-9-]+\\.)+(?:com|org|net|io|dev|ai|co|edu|gov|bd|uk|in|app|me|tv|gg|xyz|info|biz|sh|to|ly|gl|be|de|fr|jp|cn|ru|us|ca|au|nl|se|ch|es|it|br|kr|sg|my|pk|np|lk|ae|sa|qa|page|site|cloud|tech|store|shop|online|news|blog|pro|int|mil|ac|COM|ORG|NET|IO|DEV|AI|CO|EDU|GOV|BD|UK|IN|APP)(?![A-Za-z0-9])(?:[/?#]\\S*)?");
    static final Pattern EMAIL_SPAN = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern HASHTAG_SPAN = Pattern.compile("(?<![A-Za-z0-9_])#[A-Za-z0-9_]+"),
            DIGIT_TIME_SPAN = Pattern.compile("(?i)\\b\\d{1,2}(?::\\d{2})?\\s*[ap]m\\b");
    static final Pattern SEMVER_OR_IP_SPAN = Pattern.compile("\\b\\d+\\.\\d+\\.\\d+(?:\\.\\d+(?::\\d{1,5})?)?\\b"),
            ALPHANUM_CODE_SPAN = Pattern.compile("\\b[A-Za-z]+\\d+[A-Za-z0-9]*(?:\\.\\d+)*\\b|\\b\\d+\\.\\d+\\.\\d+(?:\\.\\d+(?::\\d{1,5})?)?\\b|\\b\\d+(?!(?:ta|ti|tar|tay)\\b)[A-Za-z][A-Za-z0-9]*\\b"),
            GARBLED_BANGLA_YEAR_SPAN = Pattern.compile("(?i)(?<![A-Za-z0-9_./@#])(?:(?:du|dui)[0o](?:du|dui)|দু[0০]দু)([0-9০-৯])(?![A-Za-z0-9_./@#])");
    private static final HashSet<String> VOWELLESS_NON_ACRONYMS = packedSet(
            "hmm|mmm|hm|mm|shh|shhh|psst|brr|grr|zzz|tsk|plz|pls|thx|msg|txt|nth|kkr|src|tmp|cfg|pkg|cmd|dir|usr|lib|bin|dev|var|sys|err|dbg|log|doc|ref|val|btn|img|lbl|idx|len|buf|mem|reg|str|chr|ptr|std|ver|rev");
    private static final Pattern BANGLA_NUMERIC_CLITIC_SPAN = Pattern.compile("(?i)(?<![A-Za-z0-9_.\\-])(\\d+)(jon|jone|joner|tk|taka|tarikh|tarikhe|gulo|gula|gulor|din|bar|bochor|mash|mas|ghonta|minit)(?![A-Za-z0-9_])");

    public static int jvmLayoutKind;
    private static volatile String activeGboardLocale, activeGboardLayout, lastVoiceEngine;
    private static volatile boolean englishLoading;
    private static final Object ENGLISH_LOAD_LOCK = new Object();
    private static final AtomicBoolean QUIET_PRELOAD_RUNNING = new AtomicBoolean(false);
    private static final AtomicBoolean TYPING_PRELOAD_RUNNING = new AtomicBoolean(false);
    private static volatile CachedPackTagField cachedPackTagField;

    private static final class CachedPackTagField { final Class<?> ownerClass; final Field field; CachedPackTagField(Class<?> o, Field f) { this.ownerClass = o; this.field = f; } }
    private static final class LatinPassResult { final String output; final int convertedCount; LatinPassResult(String o, int c) { this.output = o; this.convertedCount = c; } }
    private GboardRamblerScriptFix() {}
    private static String[] buildAsciiChars() { String[] a = new String[128]; for (int i = 0; i < 128; i++) a[i] = String.valueOf((char) i); return a; }

    public static void setActiveGboardLocale(String localeTag) { setActiveGboardKeyboard(localeTag, null); }
    public static void setActiveGboardKeyboard(String localeTag, String layoutDescriptor) {
        String nextLocale = (localeTag == null || localeTag.trim().isEmpty()) ? null : localeTag.trim();
        String nextLayout = (layoutDescriptor == null || layoutDescriptor.trim().isEmpty()) ? null : layoutDescriptor.trim();
        boolean changed = !Objects.equals(activeGboardLocale, nextLocale) || !Objects.equals(activeGboardLayout, nextLayout);
        activeGboardLocale = nextLocale;
        activeGboardLayout = nextLayout;
        refreshVoiceScriptPolicy();
        if (changed) {
            try { dev.abotmaker.ramblerenhancements.RamblerAtMentionStripRuntime.onActiveKeyboardChanged(); } catch (Throwable ignored) {}
        }
    }

    static void refreshVoiceScriptPolicy() {
        try {
            int k = voiceScriptLayout(classifyActiveKeyboard(activeGboardLocale, activeGboardLayout));
            GboardRamblerLiteScriptRuntime.setActiveKeyboardMode(k == 1 ? ActiveKeyboardMode.ALL_BANGLA : k == 2 ? ActiveKeyboardMode.MIXED_BN_EN : k == 3 ? ActiveKeyboardMode.ENGLISH_LATIN : ActiveKeyboardMode.UNSET);
        } catch (Throwable ignored) {}
    }

    public static int classifyActiveKeyboard(String localeTag, String layoutDescriptor) {
        String loc = localeTag == null ? "" : localeTag.trim().toLowerCase(Locale.US).replace('_', '-'), lay = layoutDescriptor == null ? "" : layoutDescriptor.trim().toLowerCase(Locale.US);
        if (loc.isEmpty() && lay.isEmpty()) return 0;
        if (lay.contains("bengali_avro") || lay.contains("bengali_probhat") || lay.contains("bengali_jatiya") || lay.contains("bengali_akkhor")) return 1;
        if (loc.equals("bn-xa") || loc.startsWith("bn-xa-") || loc.contains("-latn") || lay.contains("bengali_latin") || lay.contains("bangla_latin")) return 3;
        if (loc.equals("bn-xu") || loc.startsWith("bn-xu-") || lay.contains("transliteration") || lay.contains("translit") || lay.contains("phonetic")) return 2;
        if (loc.startsWith("bn") || lay.contains("bengali") || lay.contains("bangla")) return (lay.equals("qwerty") || lay.contains("|qwerty") || lay.contains("qwerty|")) ? 2 : 1;
        return loc.startsWith("en") ? GboardRamblerLayoutPair.adjust(3, loc, loc) : 3;
    }

    public static boolean hasExplicitActiveKeyboard() { return (activeGboardLocale != null && !activeGboardLocale.isEmpty()) || (activeGboardLayout != null && !activeGboardLayout.isEmpty()); }
    public static String getActiveLocaleTag() { return activeGboardLocale; }
    public static String getActiveLayoutDescriptor() { return activeGboardLayout; }

    public static boolean isEnglishUsKeyboard() {
        String tag = activeGboardLocale;
        if (tag == null) return false;
        Locale locale = Locale.forLanguageTag(tag.replace('_', '-'));
        return "en".equals(locale.getLanguage()) && "US".equals(locale.getCountry());
    }

    /** Physical keyboard for voice routing, independent of dictation output preferences. */
    public static int activeVoiceKeyboard() {
        if (isEnglishUsKeyboard()) return 3;
        String tag = activeGboardLocale;
        if (tag == null || !(tag.equalsIgnoreCase("bn") || tag.regionMatches(true, 0, "bn-", 0, 3)
                || tag.regionMatches(true, 0, "bn_", 0, 3))) return 0;
        int kind = classifyActiveKeyboard(tag, activeGboardLayout);
        return kind == 3 ? 0 : kind;
    }

    private static int voiceScriptLayout(int kind) {
        if (kind != 2 || activeVoiceKeyboard() != 2) return kind;
        Context ctx = GboardRamblerScriptFixSettings.currentApplication();
        return GboardRamblerScriptFixSettings.isPureOnMixed(ctx) && GboardRamblerScriptFixSettings.isEnabled(ctx) ? 1 : kind;
    }
    public static String activeModeSummary() {
        int k = currentLayout3(); String m = k == 1 ? "All Bangla (বাংলা)" : k == 2 ? "Mixed Bangla + English (abc → বাংলা)" : "English / Phonetic Latin";
        return m + " [" + (activeGboardLocale == null ? "auto" : activeGboardLocale) + (activeGboardLayout == null ? "" : (" / " + activeGboardLayout)) + "]";
    }

    public static String activeEngineMetricsSummary() {
        try { preloadAllEnginesQuietAsync(); } catch (Throwable ignored) {}
        int lex = GboardRamblerBanglaLexicon.loadedValidWordCount(), loan = GboardRamblerLoanSpell.loadedLoanTableSize(), cur = GboardRamblerLoanSpell.curatedLoanCount(), bl = GboardRamblerLoanSpell.loadedBanglishTableSize();
        return "Lexicon: " + (lex >= 0 ? String.format(Locale.US, "%,d", lex) : "loading (" + String.format(Locale.US, "%,d", GboardRamblerBanglaLexiconData.VALID_COUNT) + ")")
                + " · LM: " + String.format(Locale.US, "%,d vocab / %,d bigrams / %,d skip / %,d trigrams / %,d merges%s",
                        GboardRamblerBanglaLM.vocabCount(), GboardRamblerBanglaLM.bigramCount(), GboardRamblerBanglaLM.skipBigramCount(), GboardRamblerBanglaLM.trigramCount(), GboardRamblerBanglaLM.mergeCount(), GboardRamblerBanglaLM.isLoaded() ? "" : " (loading…)")
                + " · Loans: " + (loan >= 0 ? String.format(Locale.US, "%,d (+%d curated)", loan, cur) : String.format(Locale.US, "loading… (+%d curated)", cur))
                + " · Banglish: " + (bl >= 0 ? String.format(Locale.US, "%,d", bl) : "loading…")
                + " · RBLR:" + (GboardRamblerLoanRepair.isLoaded() ? String.format(Locale.US, "%,d", GboardRamblerLoanRepair.entryCount()) : "lazy")
                + " · CS-CRF:" + (GboardRamblerCodeSwitchModel.isLoaded() ? "ready" : "lazy") + " · Punct:" + (GboardRamblerPunctuation.isLoaded() ? "ready" : "lazy");
    }

    public static int classifyLayout3(String locale, String tag, int subtypeId) {
        String loc = locale == null ? "" : locale.toLowerCase(Locale.US).replace('_', '-');
        String lang = tag == null ? "" : tag.toLowerCase(Locale.US).replace('_', '-');
        if (!loc.startsWith("bn") && !lang.startsWith("bn")) return 3;
        if (loc.startsWith("bn-xa") || lang.startsWith("bn-xa") || lang.startsWith("bn-latn")) return 3;
        return loc.startsWith("bn-xu") || lang.startsWith("bn-xu") || lang.startsWith("en") || subtypeId == -486158728 ? 2 : 1;
    }
    static String convertToken(String str, String str2) { return GboardRamblerLoanSpell.token(str, str2, null, null); }
    static String convertToken(String str, String str2, String prevBn, String nextBn) { return GboardRamblerLoanSpell.token(str, str2, prevBn, nextBn); }
    static String convertTokenLoan(String str, String str2) {
        String v2 = GboardRamblerLoanSpell.voice2(str, str2); if (v2 != null) return v2;
        if (GboardRamblerEnglishG2P.isEnglishOrInflected(str2, ENGLISH) || GboardRamblerEnglishG2P.looksLikeEnglishMorphology(str2)) {
            String g2p = GboardRamblerEnglishG2P.transliterate(str2, ENGLISH); if (g2p != null && !g2p.isEmpty()) return g2p;
        }
        return convertToken(str, str2);
    }

    public static String processVoice(String str) { return processVoice(null, str); }
    public static String processVoice(Context ctx, String str) { return processVoice(ctx, str, 0); }
    public static String processVoice(Context ctx, String str, int layout) {
        GboardRamblerLoanSpell.enterVoice(); try { return GboardRamblerLoanSpell.exitText(str, process(str, null, true, ctx, layout)); } finally { GboardRamblerLoanSpell.exitVoice(); }
    }
    public static PipelineTrace traceVoice(String input, int forcedLayout3, boolean banglaDigits) {
        return traceVoice(input, forcedLayout3, banglaDigits, GboardRamblerScriptFixSettings.isBanglaItnEnabled(), GboardRamblerScriptFixSettings.isAutoPunctuationEnabled(), GboardRamblerScriptFixSettings.getAutoPunctuationMode());
    }
    public static PipelineTrace traceVoice(String input, int forcedLayout3, boolean banglaDigits, boolean banglaItnEnabled, boolean autoPunctEnabled, String autoPunctMode) {
        ArrayList<StageStep> steps = new ArrayList<>(); String raw = input == null ? "" : input;
        String finalText = runUnifiedPipeline(raw, null, true, null, forcedLayout3, true, banglaDigits, banglaItnEnabled, autoPunctEnabled, autoPunctMode, steps);
        long totalUs = 0L; for (int i = 0; i < steps.size(); i++) totalUs += steps.get(i).durationUs;
        return new PipelineTrace(raw, finalText, "", totalUs, 0, steps);
    }

    public static String process(String str) { return process(str, null); }
    public static String process(String str, Locale locale) { return process(str, locale, false, null, 0); }
    private static String process(String str, Locale locale, boolean isVoice, Context ctx, int layout) {
        String out = runUnifiedPipeline(str, locale, isVoice, ctx, layout, false, false, false, false, null, null);
        if (str != null && out != null) GboardRamblerDiag.bump(out.equals(str) ? "diag_process_unchanged" : "diag_process_changed");
        return out;
    }

    private static void addStep(List<StageStep> steps, String name, String before, String after, String note, long t0) {
        steps.add(new StageStep(name, before, after, note, !after.equals(before), (System.nanoTime() - t0) / 1000L));
    }

    private static String runUnifiedPipeline(String input, Locale locale, boolean isVoice, Context ctx, int forcedLayout3,
            boolean explicitToggles, boolean banglaDigitsVal, boolean itnVal, boolean autoPunctVal, String autoPunctMode, List<StageStep> traceSteps) {
        boolean trace = traceSteps != null; long totalStartNs = trace ? System.nanoTime() : 0L;
        if (!trace && (input == null || input.isEmpty())) return input;
        String raw = input == null ? "" : input, curr = raw; boolean prevSuppress = false, voiceEntered = false;
        try {
            int layout = (forcedLayout3 >= 1 && forcedLayout3 <= 3) ? forcedLayout3 : (isVoice ? currentLayout3() : keyboardLayout3());
            if (trace) {
                String label = layout == 1 ? ("All Bangla (বাংলা)" + (banglaDigitsVal ? " · ০-৯" : " · 0-9")) : layout == 2 ? "Mixed Bangla + English (abc → বাংলা)" : "English / Phonetic Latin";
                if (raw.isEmpty() || layout == 3) {
                    traceSteps.add(new StageStep("Keyboard Mode", raw, raw, label + (layout == 3 ? " (pass-through)" : " (empty)"), false, (System.nanoTime() - totalStartNs) / 1000L));
                    return raw;
                }
                prevSuppress = GboardRamblerScriptFixSettings.isSuppressingSideEffects();
                GboardRamblerScriptFixSettings.setSuppressSideEffectsForCurrentThread(true); GboardRamblerLoanSpell.enterVoice(); voiceEntered = true;
                traceSteps.add(new StageStep("Keyboard Mode", raw, raw, label, false, 0L));
            } else if (isVoice) {
                if (!(ctx != null ? GboardRamblerScriptFixSettings.isEnabled(ctx) : GboardRamblerScriptFixSettings.isEnabled()) || layout == 3) return input;
            } else if (!gateOpen(locale)) return input;

            boolean banglaOnly = layout == 1, voiceMultilingual = isVoice && layout == 2;
            boolean banglaDigitsOn = banglaOnly && (explicitToggles ? banglaDigitsVal : (ctx != null ? GboardRamblerScriptFixSettings.isBanglaDigitsEnabled(ctx) : GboardRamblerScriptFixSettings.isBanglaDigitsEnabled()));
            boolean itnEnabled = isVoice && (explicitToggles ? itnVal : (ctx != null ? GboardRamblerScriptFixSettings.isBanglaItnEnabled(ctx) : GboardRamblerScriptFixSettings.isBanglaItnEnabled()));
            curr = repairGarbledBanglaYearTokens(curr);
            boolean hasLatin = containsLatin(curr), shouldLogAndInc = false, alwaysItn = !hasLatin;
            if (!hasLatin) {
                if (!trace && !containsBengali(curr)) {
                    if (banglaDigitsOn && containsAsciiDigit(curr)) { String dc = convertAsciiDigitsToBengali(curr); if (!dc.equals(curr)) { GboardRamblerScriptFixSettings.incrementConverted(ctx); return dc; } }
                    return input;
                }
                if (!trace && !banglaOnly && !voiceMultilingual) return input;
            } else {
                int dictSize = ensureDictionary(); if (!trace && dictSize == 0) return input;
                if (dictSize > 0) {
                    long t0 = trace ? System.nanoTime() : 0L; String pre = curr; curr = joinSplitPhrases(curr); boolean cliticExpanded = false;
                    if (banglaOnly) { String ac = expandBanglaNumericClitics(curr); cliticExpanded = !ac.equals(curr); curr = ac; }
                    if (trace) addStep(traceSteps, "Phrase Join & Numeric Clitics", pre, curr, cliticExpanded ? "Expanded Bangla numeric clitics" : (curr.equals(pre) ? "Unchanged" : "Joined split phrase"), t0);
                    long tConv = trace ? System.nanoTime() : 0L; String beforeConv = curr;
                    if (voiceMultilingual) {
                        curr = convertRemainingBanglishLatin(GboardRamblerSegmentLock.process(repairReportedZiaurRahmanName(curr)));
                        if (trace) addStep(traceSteps, "Mixed SegmentLock", beforeConv, curr, curr.equals(beforeConv) ? "English/protected kept" : "Converted Bangla spans", tConv);
                    } else {
                        LatinPassResult pass = convertLatinTokens(curr, banglaOnly, isVoice);
                        if (trace) {
                            if (pass.convertedCount > 0) curr = pass.output; else if (!cliticExpanded) curr = raw;
                            addStep(traceSteps, "Script & Loanword Conversion", beforeConv, curr, pass.convertedCount > 0 ? ("Converted " + pass.convertedCount + " token(s)") : "No Latin converted", tConv);
                        } else if (pass.convertedCount == 0 && !cliticExpanded) {
                            if (!curr.equals(input)) GboardRamblerDiag.bump("diag_join_only");
                            if (!banglaOnly || (!containsBengali(input) && !containsAsciiDigit(input))) return input;
                            curr = input;
                        } else { curr = pass.convertedCount > 0 ? pass.output : curr; shouldLogAndInc = true; }
                    }
                }
            }
            if (containsBengali(curr)) {
                long tNorm = trace ? System.nanoTime() : 0L; String beforeNorm = curr; curr = GboardRamblerBanglaNormalizer.normalizeInternal(curr, banglaOnly, false);
                if (trace) addStep(traceSteps, "Orthography & Context LM", beforeNorm, curr, curr.equals(beforeNorm) ? "Clean" : "Repaired spelling / LM context", tNorm);
                long tItn = trace ? System.nanoTime() : 0L; String beforeItn = curr;
                if (itnEnabled && (trace || alwaysItn || !voiceMultilingual || containsBengali(curr))) curr = GboardRamblerBanglaITN.normalize(curr, banglaDigitsOn);
                if (trace) addStep(traceSteps, "Bangla ITN", beforeItn, curr, !itnEnabled ? "Disabled" : (curr.equals(beforeItn) ? "No spoken currency/time/OTP" : "Normalized spoken numbers"), tItn);
            } else if (itnEnabled && alwaysItn && !voiceMultilingual) curr = GboardRamblerBanglaITN.normalize(curr, banglaDigitsOn);

            if (banglaDigitsOn && containsAsciiDigit(curr)) {
                long tDig = trace ? System.nanoTime() : 0L; String beforeDig = curr; curr = convertAsciiDigitsToBengali(curr);
                if (curr.indexOf('.') >= 0) curr = GboardRamblerBanglaNormalizer.normalizeSentencePeriodsToDari(curr);
                if (trace) addStep(traceSteps, "Bengali Numerals & Dari", beforeDig, curr, curr.equals(beforeDig) ? "Protected spans kept ASCII" : "Converted digits to ০-৯", tDig);
            }
            if (trace) {
                if (containsBengali(curr)) {
                    long tPunct = System.nanoTime(); String beforePunct = curr, mode = GboardRamblerScriptFixSettings.normalizeAutoPunctuationMode(autoPunctMode);
                    boolean punctActive = autoPunctVal && !GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(mode);
                    if (punctActive) { curr = GboardRamblerBanglaNormalizer.runAutoPunctuationUnchecked(curr, mode); if (curr.indexOf('.') >= 0) curr = GboardRamblerBanglaNormalizer.normalizeSentencePeriodsToDari(curr); }
                    addStep(traceSteps, "Auto-Punctuation", beforePunct, curr, !punctActive ? "Off" : ("Mode: " + mode + (curr.equals(beforePunct) ? " (unchanged)" : " (applied)")), tPunct);
                }
                long tExit = System.nanoTime(); String beforeExit = curr, exited = GboardRamblerLoanSpell.exitText(raw, curr); if (exited != null) curr = exited;
                if (!curr.equals(beforeExit)) addStep(traceSteps, "NFC & Tag Restore", beforeExit, curr, "Restored NFC / #tags / @handles", tExit);
            } else if (!voiceMultilingual && (shouldLogAndInc || !curr.equals(input))) {
                if (shouldLogAndInc) logi("converted inLen=" + raw.length() + " outLen=" + curr.length());
                GboardRamblerScriptFixSettings.incrementConverted(ctx);
            }
            return curr;
        } catch (Throwable th) {
            if (trace) { traceSteps.add(new StageStep("Voice Pipeline Error", raw, raw, th.getClass().getSimpleName(), false, (System.nanoTime() - totalStartNs) / 1000L)); return raw; }
            logw(th); return curr;
        } finally { if (voiceEntered) { GboardRamblerLoanSpell.exitVoice(); GboardRamblerScriptFixSettings.setSuppressSideEffectsForCurrentThread(prevSuppress); } }
    }

    static String repairGarbledBanglaYearTokens(String text) {
        if (text == null || text.isEmpty() || (text.indexOf('0') < 0 && text.indexOf('o') < 0 && text.indexOf('O') < 0 && text.indexOf('\u09e6') < 0)) {
            return text;
        }
        Matcher m = GARBLED_BANGLA_YEAR_SPAN.matcher(text);
        if (!m.find()) return text;
        StringBuilder sb = new StringBuilder(text.length());
        int last = 0;
        do {
            char d = m.group(1).charAt(0);
            char asciiD = (d >= '\u09e6' && d <= '\u09ef') ? (char) ('0' + (d - '\u09e6')) : d;
            sb.append(text, last, m.start()).append("202").append(asciiD);
            last = m.end();
        } while (m.find());
        return sb.append(text, last, text.length()).toString();
    }

    static String repairReportedZiaurRahmanName(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.replaceAll("(?i)\\bPresident\\s+Ziaur\\s+Rahman\\b", "প্রেসিডেন্ট জিয়াউর রহমান");
    }

    /** Converts leftover Banglish tokens that mixed-mode kept as Latin, and the reported Ziaur Rahman name phrase. */
    static String convertRemainingBanglishLatin(String text) {
        if (text == null || text.isEmpty() || !containsLatin(text)) return text;
        String named = repairReportedZiaurRahmanName(text);
        if (!containsBengali(named) && named.equals(text)) return text;
        StringBuilder out = null; int last = 0;
        for (int i = 0; i < named.length(); ) {
            if (!isLatinLetter(named.charAt(i))) { i++; continue; }
            int end = i + 1; while (end < named.length() && isLatinLetter(named.charAt(end))) end++;
            String tok = named.substring(i, end), lo = fastLowerAscii(tok, true);
            String mapped = "bangladesher".equals(lo) ? "বাংলাদেশের"
                    : (("ziaur".equals(lo) || "jiaur".equals(lo) || "jiyaur".equals(lo) || "ziaurer".equals(lo)) ? EXCEPTIONS.get(lo)
                    : ((ENGLISH != null && ENGLISH.contains(lo)) ? null : GboardRamblerLoanSpell.banglish(lo)));
            if (mapped != null && !mapped.isEmpty()) {
                if (out == null) out = new StringBuilder(named.length() + 8);
                out.append(named, last, i).append(mapped); last = end;
            }
            i = end;
        }
        return out == null ? named : out.append(named, last, named.length()).toString();
    }

    private static LatinPassResult convertLatinTokens(String text, boolean banglaOnlyLayout, boolean isVoice) {
        int len = text.length(), tokCount = 0; boolean[] protectedChar = markProtectedSpans(text, GboardRamblerSegmentLock.TIME_SUFFIX, ALPHANUM_CODE_SPAN);
        String[] tokens = new String[len], lowers = new String[len], mapped = new String[len]; byte[] kinds = new byte[len];
        for (int idx = 0; idx < len; ) {
            char ch = text.charAt(idx); boolean isProt = protectedChar != null && protectedChar[idx];
            if (isLatinLetter(ch)) {
                int end = idx + 1; while (end < len && (isLatinLetter(text.charAt(end)) || ((text.charAt(end) == '\'' || text.charAt(end) == '\u2019') && end + 1 < len && isLatinLetter(text.charAt(end + 1))))) end++;
                String tok = text.substring(idx, end), lo = fastLowerAscii(tok, true), conv = null; byte k = 0;
                if (isProt) k = 6;
                else if (tok.length() == 1) k = 4;
                else if (lo.indexOf('\'') >= 0) { if ((conv = GboardRamblerLoanSpell.convertEnglishContraction(lo)) != null) k = 2; }
                else if (!hasInternalUpper(tok) && !(idx > 0 && (text.charAt(idx - 1) == '\'' || text.charAt(idx - 1) == '\u2019')) && !(end < len && (text.charAt(end) == '\'' || text.charAt(end) == '\u2019'))) {
                    boolean forceBn = banglaOnlyLayout && FORCE_BANGLA.contains(lo) && !"to".equals(lo);
                    if (!forceBn && (ENGLISH.contains(lo) || KEEP_TOKENS.contains(lo))) k = (byte) ((KEEP_TOKENS.contains(lo) && FORCE_BANGLA.contains(lo) && !"to".equals(lo)) ? 3 : 2);
                    else { conv = convertToken(isVoice ? lo : tok, lo); k = (byte) (conv != null ? 1 : 0); }
                }
                tokens[tokCount] = tok; lowers[tokCount] = lo; mapped[tokCount] = conv; kinds[tokCount++] = k; idx = end;
            } else { tokens[tokCount] = ch < 128 ? ASCII_CHARS[ch] : String.valueOf(ch); kinds[tokCount++] = (byte) (isProt ? 6 : 0); idx++; }
        }
        if (!banglaOnlyLayout) {
            int bn = 0, en = 0; for (int i = 0; i < tokCount; i++) { byte k = kinds[i]; if (k == 1 || (k == 3 && tokens[i].length() >= 3)) bn++; else if (k == 2) en++; }
            if (!(bn >= 1 && bn >= en)) return new LatinPassResult(text, 0);
        }
        StringBuilder sb = new StringBuilder(len + 16); int convertedCount = 0, prevLoanEnd = -1; String prevBn = null;
        for (int i = 0; i < tokCount; i++) {
            String tok = tokens[i];
            if (kinds[i] == 6 || (tok.length() <= 1 && !isLatinLetter(tok.charAt(0)))) {
                sb.append(tok); if (containsBengali(tok)) prevBn = extractLastBengaliWord(tok); else if (!isHorizontalWhitespace(tok)) prevBn = null; continue;
            }
            String lo = lowers[i], outTok = null; boolean attachNoSpace = false, wasLoan = false;
            String nextBn = banglaOnlyLayout ? peekNextBanglaWord(tokens, lowers, kinds, tokCount, i) : null;
            if (banglaOnlyLayout && isPureBanglaHyphenEnclitic(tokens, lowers, tokCount, i)) outTok = HYPHEN_ENCLITICS.get(lo);
            if (outTok == null && tok.length() == 1) {
                outTok = switch (lo) {
                    case "a" -> (isFollowedByDigitToken(tokens, tokCount, i) || (banglaOnlyLayout && isEnglishDominantSpan(tokens, lowers, kinds, tokCount, i, CLAUSE_DELIMS))) ? "\u098f" : "\u0986";
                    case "e" -> "\u098f"; case "i" -> (i > 0 && isHyphenOrDashToken(tokens[i - 1])) ? "\u0987" : "\u0986\u0987";
                    case "o" -> "\u0993"; default -> convertTokenLoan(tok, lo);
                };
            } else if (outTok == null) {
                if (lo.indexOf('\'') >= 0) { String c = mapped[i] != null ? mapped[i] : GboardRamblerLoanSpell.convertEnglishContraction(lo); if (c != null) { outTok = c; wasLoan = true; } }
                if (outTok == null && banglaOnlyLayout && "to".equals(lo)) {
                    outTok = hasImmediateBanglaNeighborLeft(tokens, kinds, i) ? "\u09a4\u09cb" : (hasImmediatePureEnglishLeft(tokens, lowers, kinds, i)
                            || (isEnglishDominantSpan(tokens, lowers, kinds, tokCount, i, CLAUSE_DELIMS) && hasAdjacentEnglishToken(tokens, lowers, kinds, tokCount, i))) ? "\u099f\u09c1" : "\u09a4\u09cb";
                }
                if (banglaOnlyLayout && ("ta".equals(lo) || "ti".equals(lo)) && i > 0) {
                    String enclOut = "ti".equals(lo) ? "\u099f\u09bf" : "\u099f\u09be";
                    if ("টা".equals(enclOut) && nextBn != null && TA_DEMONSTRATIVE_NEXT.contains(nextBn)) outTok = "\u09a4\u09be";
                    else if (i >= 2 && " ".equals(tokens[i - 1]) && prevLoanEnd == i - 2) { outTok = enclOut; attachNoSpace = true; }
                }
                if (banglaOnlyLayout && "er".equals(lo) && prevBn != null) outTok = "\u098f\u09b0";
                if (outTok == null) outTok = EXCEPTIONS.get(lo);
                if (outTok == null && (outTok = GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(lo)) != null) wasLoan = true;
                if (outTok == null && (outTok = GboardRamblerLoanSpell.OVERRIDE.get(lo)) != null) wasLoan = true;
                if (outTok == null && banglaOnlyLayout && isAllCapsAcronymToken(tok, lo) && !isAllCapsBanglishClause(tokens, lowers, kinds, tokCount, i) && (outTok = convertTokenLoan(tok, lo)) != null) wasLoan = true;
                if (outTok == null && banglaOnlyLayout && isVowellessLowerAcronym(lo) && !ENGLISH.contains(lo) && GboardRamblerLoanSpell.banglish(lo) == null && !GboardRamblerLoanSpell.hasLoanEntry(lo) && (outTok = convertTokenLoan(tok.toUpperCase(Locale.US), lo)) != null) wasLoan = true;
                boolean inEn = ENGLISH.contains(lo);
                if (outTok == null && (outTok = GboardRamblerTier1.get(lo)) != null && inEn && !COLLISION_BANGLA.containsKey(lo)) wasLoan = true;
                if (outTok == null && banglaOnlyLayout) {
                    String collBn = COLLISION_BANGLA.get(lo);
                    boolean knownEnOrLoan = inEn || GboardRamblerLoanSpell.hasLoanEntry(lo) || GboardRamblerEnglishG2P.isEnglishOrInflected(lo, ENGLISH)
                            || (GboardRamblerEnglishG2P.looksLikeEnglishMorphology(lo) && collBn == null && GboardRamblerLoanSpell.banglish(lo) == null && GboardRamblerPhoneticDecoder.decode(lo, prevBn, nextBn) == null)
                            || (hasInternalUpper(tok) && GboardRamblerLoanSpell.banglish(lo) == null);
                    if (collBn != null && inEn && !FORCE_BANGLA.contains(lo)) { outTok = pickCollisionWord(tokens, lowers, kinds, tokCount, i, tok, lo, collBn, prevBn, nextBn); if (outTok != null && !outTok.equals(collBn)) wasLoan = true; }
                    else if (FORCE_BANGLA.contains(lo) || !knownEnOrLoan) outTok = convertToken(isVoice ? lo : tok, lo, prevBn, nextBn);
                    else { outTok = convertTokenLoan(tok, lo); wasLoan = true; }
                } else if (outTok == null) outTok = mapped[i];
                if (outTok == null) { outTok = convertTokenLoan(tok, lo); wasLoan = true; }
            }
            if (outTok == null) outTok = convertTokenLoan(replaceCxToKs(tok, false), replaceCxToKs(tok, true));
            if (outTok != null && !GboardRamblerSentenceLang.wellFormed(outTok)) outTok = GboardRamblerSentenceLang.repair(outTok);
            if (outTok != null) {
                if (attachNoSpace && sb.length() > 0 && sb.charAt(sb.length() - 1) == ' ') sb.setLength(sb.length() - 1);
                if (banglaOnlyLayout && !attachNoSpace && i + 2 < tokCount && isHyphenOrDashToken(tokens[i + 1]) && tokens[i + 2].length() == 1 && isBengaliWordChar(tokens[i + 2].charAt(0))) {
                    StringBuilder sufSb = new StringBuilder(); int j = i + 2;
                    while (j < tokCount && tokens[j].length() == 1 && isBengaliWordChar(tokens[j].charAt(0))) sufSb.append(tokens[j++].charAt(0));
                    if (!(j < tokCount && isHyphenOrDashToken(tokens[j])) && sufSb.length() > 0) {
                        String mj = GboardRamblerBanglaNormalizer.tryJoinBanglaOnlyLoanCaseSuffix(outTok, sufSb.toString()); if (mj != null) { outTok = mj; i = j - 1; }
                    }
                }
                sb.append(outTok); convertedCount++; String bnLast = extractLastBengaliWord(outTok); if (bnLast != null) prevBn = bnLast;
                if (!attachNoSpace) prevLoanEnd = wasLoan ? i : -1;
            } else { sb.append(tok); prevBn = null; prevLoanEnd = -1; }
        }
        return new LatinPassResult(sb.toString(), convertedCount);
    }

    private static boolean gateOpen(Locale locale) {
        if (!GboardRamblerScriptFixSettings.isEnabled()) return false;
        if (locale != null) { String l = locale.getLanguage(); return l != null && l.toLowerCase(Locale.US).startsWith("bn"); }
        try {
            if (GboardRamblerScriptFixSettings.currentApplication() == null) return true;
            InputMethodSubtype sub = currentSubtypeOrNull(); String loc = sub == null ? null : sub.getLocale();
            return loc != null && loc.toLowerCase(Locale.US).startsWith("bn");
        } catch (Throwable ignored) { return false; }
    }

    private static InputMethodSubtype currentSubtypeOrNull() {
        Context app = GboardRamblerScriptFixSettings.currentApplication();
        InputMethodManager imm = app == null ? null : (InputMethodManager) app.getSystemService("input_method");
        return imm == null ? null : imm.getCurrentInputMethodSubtype();
    }

    static int classifyLayout(String str, String str2) {
        return (str != null && str.toLowerCase(Locale.US).startsWith("bn")) ? ((str2 == null || !str2.contains("TrySuppressingImeSwitcher")) ? 1 : 2) : 2;
    }

    /** Physical system subtype layout (1=Bangla, 2=mixed bn-XU, 3=English/Latin, 0=unknown) without EN/BN pairing adjustment. */
    public static int physicalSubtypeLayout3() {
        try {
            if (jvmLayoutKind != 0) return jvmLayoutKind;
            InputMethodSubtype sub = currentSubtypeOrNull();
            if (sub == null) return 0;
            return classifyLayout3(sub.getLocale(), sub.getLanguageTag(), sub.hashCode());
        } catch (Throwable ignored) { return 0; }
    }

    public static int currentLayout3() { return voiceScriptLayout(keyboardLayout3()); }

    private static int keyboardLayout3() {
        try {
            if (jvmLayoutKind != 0) return jvmLayoutKind;
            int active = classifyActiveKeyboard(activeGboardLocale, activeGboardLayout); if (active != 0) return active;
            InputMethodSubtype sub = currentSubtypeOrNull(); if (sub == null) return 2;
            String loc = sub.getLocale(), tag = sub.getLanguageTag();
            return GboardRamblerLayoutPair.adjust(classifyLayout3(loc, tag, sub.hashCode()), loc, tag);
        } catch (Throwable ignored) { return 2; }
    }

    public static int voiceLockKind() { int k = currentLayout3(); return k == 1 ? 1 : (k == 3 ? 2 : 0); }

    public static List<Object> lockVoiceCandidates(List<Object> list, Object fallback) {
        int lk = voiceLockKind(); if (lk != 2) preloadAllEnginesQuietAsync();
        if (lk == 0 || list == null || list.isEmpty()) return list;
        String prefix = lk == 1 ? "bn" : "en"; Object match = null;
        for (Object item : list) if (packTagStartsWith(item, prefix)) { match = item; break; }
        if (match == null && fallback != null && packTagStartsWith(fallback, prefix)) match = fallback;
        if (match == null) return list; ArrayList<Object> out = new ArrayList<>(1); out.add(match); return out;
    }

    private static boolean packTagStartsWith(Object obj, String prefix) {
        if (obj == null) return false;
        try {
            Class<?> cls = obj.getClass(); CachedPackTagField c = cachedPackTagField;
            Field f = (c != null && c.ownerClass == cls) ? c.field : cls.getField("n");
            if (c == null || c.ownerClass != cls) cachedPackTagField = new CachedPackTagField(cls, f);
            Object val = f.get(obj); return val instanceof String && ((String) val).toLowerCase(Locale.US).startsWith(prefix);
        } catch (Throwable ignored) { return false; }
    }

    public static String voiceDiagString() {
        int l = currentLayout3(), lk = voiceLockKind();
        return "layout=" + (l == 1 ? "bn-only" : l == 2 ? "multilingual" : l == 3 ? "english" : "unknown") + ", lock=" + (lk == 1 ? "bn" : lk == 2 ? "en" : "none") + ", fallbackTag=" + voiceLanguageTagFallback();
    }

    public static String voiceLanguageTagFallback() {
        try { InputMethodSubtype sub = currentSubtypeOrNull(); String loc = sub == null ? null : sub.getLocale(); if (loc != null && !loc.isEmpty()) return Locale.forLanguageTag(loc.replace('_', '-')).toLanguageTag(); }
        catch (Throwable ignored) {} return Locale.getDefault().toLanguageTag();
    }

    public static String subtypeDiagString() {
        try {
            Context app = GboardRamblerScriptFixSettings.currentApplication(); if (app == null) return "ctx=null (jvm)";
            InputMethodManager imm = (InputMethodManager) app.getSystemService("input_method"); if (imm == null) return "imm=null";
            InputMethodSubtype sub = imm.getCurrentInputMethodSubtype(); return sub == null ? "subtype=null" : "locale=" + sub.getLocale() + " mode=" + sub.getMode() + " extras=" + sub.getExtraValue();
        } catch (Throwable th) { return "error: " + th.getClass().getSimpleName(); }
    }

    static boolean hasInternalUpper(String str) { for (int i = 1, n = str.length(); i < n; i++) { char c = str.charAt(i); if (c >= 'A' && c <= 'Z') return true; } return false; }
    static boolean isLatinLetter(char c) { return isAsciiLatin(c); }
    private static boolean containsLatin(String str) { for (int i = 0, n = str.length(); i < n; i++) if (isAsciiLatin(str.charAt(i))) return true; return false; }
    static void logi(String str) { try { Log.i(TAG, str); } catch (Throwable ignored) { System.out.println("RamblerScriptFix: " + str); } }
    private static void logw(Throwable th) { try { Log.w(TAG, "process failed, returning original", th); } catch (Throwable ignored) { th.printStackTrace(); } }
    private static boolean isHorizontalWhitespace(String s) { if (s == null || s.isEmpty()) return false; for (int i = 0, n = s.length(); i < n; i++) if (s.charAt(i) != ' ' && s.charAt(i) != '\t') return false; return true; }

    private static String extractLastBengaliWord(String s) {
        if (s == null || s.isEmpty()) return null;
        int end = s.length() - 1; while (end >= 0 && !isBengaliWordChar(s.charAt(end))) end--; if (end < 0) return null;
        int start = end; while (start > 0 && isBengaliWordChar(s.charAt(start - 1))) start--; return s.substring(start, end + 1);
    }

    private static String joinSplitPhrases(String str) { for (String[] p : PHRASE_JOINS) str = replaceWordIgnoreCase(str, p[0], p[1]); return str; }
    private static String replaceWordIgnoreCase(String str, String needle, String rep) {
        int nLen = needle.length(), sLen = str.length(), copied = 0; StringBuilder sb = null;
        for (int i = 0, limit = sLen - nLen; i <= limit; ) {
            if (str.regionMatches(true, i, needle, 0, nLen) && (i == 0 || !isAsciiLatin(str.charAt(i - 1))) && (i + nLen >= sLen || !isAsciiLatin(str.charAt(i + nLen)))) {
                if (sb == null) sb = new StringBuilder(sLen); sb.append(str, copied, i).append(rep); copied = i = i + nLen;
            } else i++;
        }
        return sb == null ? str : sb.append(str, copied, sLen).toString();
    }

    static void setBackgroundThreadPrioritySafely() { try { Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND); } catch (Throwable ignored) {} }
    public static boolean areAllBanglaEnginesLoaded() {
        return ENGLISH != null && GboardRamblerBanglaLexicon.loadedValidWordCount() >= 0 && GboardRamblerBanglaLM.isLoaded()
                && GboardRamblerLoanSpell.loadedLoanTableSize() >= 0 && GboardRamblerLoanRepair.isLoaded() && GboardRamblerPunctuation.isLoaded() && GboardRamblerCodeSwitchModel.isLoaded();
    }

    public static String lookupBanglishForTyping(String lower) {
        if (lower == null || lower.isEmpty()) return null;
        String hit = EXCEPTIONS.get(lower);
        if (hit != null) return hit;
        hit = GboardRamblerTier1.get(lower);
        if (hit != null) return hit;
        return GboardRamblerLoanSpell.banglish(lower);
    }

    public static void preloadForTypingAsync() {
        if (TYPING_PRELOAD_RUNNING.get() || (GboardRamblerBanglaLexicon.loadedValidWordCount() >= 0
                && GboardRamblerBanglaLM.isLoaded()
                && GboardRamblerLoanSpell.loadedBanglishTableSize() >= 0
                && ENGLISH != null)) return;
        if (!TYPING_PRELOAD_RUNNING.compareAndSet(false, true)) return;
        try {
            Thread t = new Thread(() -> {
                try {
                    GboardRamblerBanglaLM.loadQuietlyIfNeeded();
                    GboardRamblerBanglaLM.warmPrefixIndex();
                    GboardRamblerBanglaLexicon.loadQuietlyIfNeeded();
                    GboardRamblerLoanSpell.loadQuietlyIfNeeded();
                    ensureEnglishDictionaryOnly();
                } catch (Throwable ignored) {
                } finally {
                    TYPING_PRELOAD_RUNNING.set(false);
                }
            }, "rambler-typing-warm");
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY);
            t.start();
        } catch (Throwable ignored) {
            TYPING_PRELOAD_RUNNING.set(false);
        }
    }

    public static void preloadAllEnginesQuietAsync() {
        if (areAllBanglaEnginesLoaded() || !QUIET_PRELOAD_RUNNING.compareAndSet(false, true)) return;
        startDaemon("rambler-bn-warm", () -> {
            try {
                setBackgroundThreadPrioritySafely(); ensureEnglishDictionaryOnly(); Thread.yield(); GboardRamblerLoanRepair.loadQuietlyIfNeeded(); Thread.yield();
                GboardRamblerCodeSwitchModel.loadQuietlyIfNeeded(); Thread.yield(); GboardRamblerPunctuation.loadQuietlyIfNeeded(); Thread.yield();
                GboardRamblerLoanSpell.loadQuietlyIfNeeded(); Thread.yield(); GboardRamblerBanglaLexicon.loadQuietlyIfNeeded(); Thread.yield(); GboardRamblerBanglaLM.loadQuietlyIfNeeded();
            } catch (Throwable ignored) {} finally { QUIET_PRELOAD_RUNNING.set(false); }
        });
    }

    public static void preloadDictionary() {
        if (ENGLISH != null || englishLoading) return;
        synchronized (GboardRamblerScriptFix.class) { if (ENGLISH != null || englishLoading) return; englishLoading = true; }
        if (!startDaemon("rambler-en-dict", () -> { try { setBackgroundThreadPrioritySafely(); ensureEnglishDictionaryOnly(); } catch (Throwable ignored) {} }))
            synchronized (GboardRamblerScriptFix.class) { englishLoading = false; }
    }

    private static boolean startDaemon(String name, Runnable task) {
        try { Thread t = new Thread(task, name); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start(); return true; } catch (Throwable ignored) { return false; }
    }

    private static final class CompactAsciiWordSet extends AbstractSet<String> {
        private final byte[] blob; private final int[] offsets; private final int count;
        CompactAsciiWordSet(byte[] b, int[] o, int c) { this.blob = b; this.offsets = o; this.count = c; }
        @Override public int size() { return count; }
        @Override public boolean contains(Object o) {
            if (!(o instanceof String s) || s.isEmpty()) return false; int sLen = s.length(), lo = 0, hi = count - 1;
            while (lo <= hi) {
                int mid = (lo + hi) >>> 1, start = offsets[mid], len = offsets[mid + 1] - start, min = Math.min(len, sLen), cmp = 0;
                for (int k = 0; k < min; k++) { int d = (blob[start + k] & 0xFF) - s.charAt(k); if (d != 0) { cmp = d; break; } }
                if (cmp == 0) cmp = len - sLen; if (cmp < 0) lo = mid + 1; else if (cmp > 0) hi = mid - 1; else return true;
            }
            return false;
        }
        @Override public Iterator<String> iterator() {
            return new Iterator<>() {
                private int idx; @Override public boolean hasNext() { return idx < count; }
                @Override public String next() { if (idx >= count) throw new NoSuchElementException(); int s = offsets[idx], l = offsets[idx + 1] - s; idx++; return new String(blob, s, l, StandardCharsets.US_ASCII); }
            };
        }
    }

    private static Set<String> buildCompactEnglishWordSet() {
        byte[] blob = new byte[Math.max(1024, GboardRamblerEnglishWords.PACKED_BYTES)], ioBuf = new byte[16384];
        int[] offsets = new int[Math.max(64, GboardRamblerEnglishWords.WORD_COUNT) + 1]; int blobPos = 0, count = 0; boolean inWord = false;
        try (GZIPInputStream gis = openGzipAsset(GboardRamblerEnglishWords.assetName(), 16384)) {
            for (int n; (n = gis.read(ioBuf)) >= 0; ) {
                for (int i = 0; i < n; i++) {
                    byte b = ioBuf[i];
                    if (b == '\n' || b == '\r' || b == ' ') { if (inWord) { count++; inWord = false; } }
                    else {
                        if (!inWord) { if (count >= offsets.length - 1) offsets = Arrays.copyOf(offsets, offsets.length * 2); offsets[count] = blobPos; inWord = true; }
                        if (blobPos >= blob.length) blob = Arrays.copyOf(blob, Math.max(blob.length * 2, blobPos + 1024));
                        blob[blobPos++] = b;
                    }
                }
            }
        } catch (Throwable ignored) {}
        if (inWord) count++; if (count >= offsets.length) offsets = Arrays.copyOf(offsets, count + 1); offsets[count] = blobPos;
        return new CompactAsciiWordSet(blobPos != blob.length ? Arrays.copyOf(blob, blobPos) : blob, count + 1 != offsets.length ? Arrays.copyOf(offsets, count + 1) : offsets, count);
    }

    private static int ensureEnglishDictionaryOnly() {
        Set<String> existing = ENGLISH; if (existing != null) return existing.size();
        synchronized (GboardRamblerScriptFix.class) { if ((existing = ENGLISH) != null) return existing.size(); englishLoading = true; }
        try { synchronized (ENGLISH_LOAD_LOCK) { if ((existing = ENGLISH) == null) ENGLISH = existing = buildCompactEnglishWordSet(); } return existing.size(); }
        finally { synchronized (GboardRamblerScriptFix.class) { englishLoading = false; } }
    }

    public static boolean isEnglishWord(String lo) {
        if (lo == null || lo.isEmpty()) return false;
        ensureDictionary();
        return GboardRamblerEnglishG2P.isEnglishOrInflected(lo, ENGLISH);
    }

    public static String englishToPhoneticBangla(String lo) {
        if (lo == null || lo.isEmpty()) return null;
        ensureDictionary();
        String hit = GboardRamblerLoanSpell.loanTableDirect(lo);
        if (hit != null && !hit.isEmpty()) return hit;
        return GboardRamblerEnglishG2P.transliterate(lo, ENGLISH);
    }

    static int ensureDictionary() { int s = ensureEnglishDictionaryOnly(); GboardRamblerLoanSpell.preload(); GboardRamblerCodeSwitchModel.preload(); return s; }
    static String convertTokenOrig(String str, String str2) { return convertTokenOrig(str, str2, null, null); }
    static String convertTokenOrig(String str, String str2, String prevBn, String nextBn) {
        String hit = EXCEPTIONS.get(str2); if (hit != null) return hit;
        if ((hit = GboardRamblerLoanSpell.banglish(str2)) != null) return hit;
        if ((hit = GboardRamblerPhoneticDecoder.decode(str2, prevBn, nextBn)) != null) return hit;
        if ((hit = GboardRamblerLoanSpell.loanTableDirect(str2)) != null) return hit;
        if (GboardRamblerEnglishG2P.isEnglishOrInflected(str2, ENGLISH) || GboardRamblerEnglishG2P.looksLikeEnglishMorphology(str2)) {
            String g2p = GboardRamblerEnglishG2P.transliterate(str2, ENGLISH); if (g2p != null && !g2p.isEmpty()) return g2p;
        }
        return transliterate(JHA_WORDS.contains(str2) ? replaceCharsJZ(str) : str);
    }

    private static String replaceCxToKs(String tok, boolean lowercase) {
        if (lowercase) tok = fastLowerAscii(tok, false); int n = tok.length(), first = -1;
        for (int i = 0; i < n; i++) { char ch = tok.charAt(i); if (ch == 'c' || ch == 'C' || ch == 'x' || ch == 'X') { first = i; break; } }
        if (first < 0) return tok; StringBuilder sb = new StringBuilder(n + 4).append(tok, 0, first);
        for (int i = first; i < n; i++) {
            char ch = tok.charAt(i);
            if (ch == 'c') sb.append('k'); else if (ch == 'C') sb.append(lowercase ? 'k' : 'K');
            else if (ch == 'x') sb.append("ks"); else if (ch == 'X') sb.append(lowercase ? "ks" : "Ks"); else sb.append(ch);
        }
        return sb.toString();
    }

    private static String replaceCharsJZ(String str) {
        int n = str.length(), first = -1; for (int i = 0; i < n; i++) { char ch = str.charAt(i); if (ch == 'j' || ch == 'J') { first = i; break; } }
        if (first < 0) return str; char[] out = str.toCharArray();
        for (int i = first; i < n; i++) if (out[i] == 'j') out[i] = 'z'; else if (out[i] == 'J') out[i] = 'Z';
        return new String(out);
    }

    private static String transliterate(String str) {
        StringBuilder sb = new StringBuilder(str.length() * 3); int length = str.length(), i = 0; boolean prevCons = false; String prevConsKey = null;
        while (i < length) {
            if (matchAt(str, i, "ng")) {
                i += 2; if (prevCons) sb.append(HASANTA);
                if (i < length && startsVowel(str, i)) { sb.append((matchAt(str, i, "ulo") || matchAt(str, i, "ula")) ? "নগ" : "\u0999\u09cd\u0997"); prevCons = true; }
                else { sb.append(ANUSVARA); prevCons = false; } prevConsKey = null;
            } else if (i == 0 && matchAt(str, i, "ri")) { sb.append("ঋ"); i += 2; prevCons = false; prevConsKey = null; }
            else if (matchAt(str, i, "cchh") || matchAt(str, i, "cch")) {
                if (prevCons) sb.append(HASANTA); sb.append("চ্ছ"); i += matchAt(str, i, "cchh") ? 4 : 3; prevCons = true; prevConsKey = "chh";
            } else {
                String[] v = matchTable(VOWELS, str, i);
                if (v != null) {
                    sb.append(prevCons ? (v[0].equals("o") && i + 1 == length ? O_KAR : v[2]) : (v[0].equals("o") && i > 0 ? "ও" : v[1]));
                    i += v[0].length(); prevCons = false; prevConsKey = null;
                } else {
                    String[] c = matchTable(CONSONANTS, str, i); if (c == null) return null; boolean hasHasanta = false;
                    if (prevCons && prevConsKey != null) {
                        if (prevConsKey.equals("c") && c[0].equals("ch")) { sb.append("্ছ"); i += 2; prevCons = true; prevConsKey = "chh"; }
                        else if (JOIN_PAIRS.contains(prevConsKey + c[0])) { sb.append(HASANTA); hasHasanta = true; }
                    }
                    String consText = c[1]; if (hasHasanta && ("\u09df".equals(consText) || "\u09af\u09bc".equals(consText))) consText = "\u09af";
                    sb.append(consText); prevConsKey = c[0]; i += prevConsKey.length(); prevCons = true;
                }
            }
        }
        return sb.toString();
    }

    private static boolean startsVowel(String str, int i) { return matchTable(VOWELS, str, i) != null || (i + 1 < str.length() && str.charAt(i) == 'r' && str.charAt(i + 1) == 'i'); }
    private static boolean matchAt(String str, int i, String pat) { return str.regionMatches(false, i, pat, 0, pat.length()); }

    private static String[] matchTable(String[][] table, String str, int i) {
        int len = str.length(); char first = i < len ? str.charAt(i) : 0; String[] best = null;
        for (String[] row : table) { String pat = row[0]; int pl = pat.length(); if ((pl == 0 || (i < len && pat.charAt(0) == first)) && matchAt(str, i, pat) && (best == null || pl > best[0].length())) best = row; }
        if (best == null && i < len && first >= 'A' && first <= 'Z') { char lo = (char) (first + ' '); for (String[] row : table) if (row[0].length() == 1 && row[0].charAt(0) == lo) return row; }
        return best;
    }

    static String expandBanglaNumericClitics(String text) {
        if (text == null || text.isEmpty() || !containsAsciiDigit(text)) return text;
        Matcher m = BANGLA_NUMERIC_CLITIC_SPAN.matcher(text); if (!m.find()) return text;
        int n = text.length(), last = 0; boolean[] prot = markProtectedSpans(text, SEMVER_OR_IP_SPAN); StringBuilder sb = null;
        do {
            if (prot != null && prot[m.start()]) continue;
            String cliticBn = NUMERIC_CLITICS.get(fastLowerAscii(m.group(2), false)); if (cliticBn == null) continue;
            if (sb == null) sb = new StringBuilder(n + 16); sb.append(text, last, m.start()).append(m.group(1)).append(' ').append(cliticBn); last = m.end();
        } while (m.find());
        return sb == null ? text : sb.append(text, last, n).toString();
    }

    private static boolean containsAsciiDigit(String text) { if (text == null) return false; for (int i = 0, n = text.length(); i < n; i++) { char c = text.charAt(i); if (c >= '0' && c <= '9') return true; } return false; }

    public static String convertAsciiDigitsToBengali(String text) {
        if (text == null || text.isEmpty() || !containsAsciiDigit(text)) return text;
        int n = text.length(); boolean[] prot = markProtectedSpans(text, DIGIT_TIME_SPAN, ALPHANUM_CODE_SPAN); StringBuilder sb = null;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c >= '0' && c <= '9' && (prot == null || !prot[i])) { if (sb == null) sb = new StringBuilder(n).append(text, 0, i); sb.append((char) ('\u09e6' + (c - '0'))); }
            else if (sb != null) sb.append(c);
        }
        return sb == null ? text : sb.toString();
    }

    static boolean[] markProtectedSpans(String text, Pattern... extra) {
        int n = text.length(), mask = 0;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c == '.') mask |= 1; else if (c == ':') mask |= 2; else if (c == '@') mask |= 4; else if (c == '#') mask |= 8; else if (c >= '0' && c <= '9') mask |= 16;
        }
        if (mask == 0) return null; boolean[] prot = new boolean[n];
        if ((mask & 3) != 0) markSpan(prot, URL_SPAN.matcher(text), n);
        if ((mask & 5) == 5) markSpan(prot, EMAIL_SPAN.matcher(text), n);
        if ((mask & 4) != 0) markSpan(prot, GboardRamblerSegmentLock.HANDLE_SPAN.matcher(text), n);
        if ((mask & 8) != 0) markSpan(prot, HASHTAG_SPAN.matcher(text), n);
        for (Pattern p : extra) { int req = p == GboardRamblerSegmentLock.HANDLE_SPAN ? 4 : (p == HASHTAG_SPAN || p == GboardRamblerSentenceLang.HASHTAG) ? 8 : 16; if ((mask & req) != 0) markSpan(prot, p.matcher(text), n); }
        return prot;
    }

    private static void markSpan(boolean[] prot, Matcher m, int n) { while (m.find()) for (int i = m.start(), e = Math.min(m.end(), n); i < e; i++) prot[i] = true; }
    private static int findAdjacentNonHorizontalWs(String[] tokens, int tokCount, int idx, int step) { for (int j = idx + step; j >= 0 && j < tokCount; j += step) if (!isHorizontalWhitespace(tokens[j])) return j; return -1; }
    private static int clauseStart(String[] tokens, int idx, String delims) { int s = idx; while (s > 0 && !(tokens[s - 1].length() == 1 && delims.indexOf(tokens[s - 1].charAt(0)) >= 0)) s--; return s; }
    private static int clauseEnd(String[] tokens, int tokCount, int idx, String delims) { int e = idx; while (e < tokCount && !(tokens[e].length() == 1 && delims.indexOf(tokens[e].charAt(0)) >= 0)) e++; return e; }
    private static boolean isBnToken(String[] tokens, byte[] kinds, int j) { return containsBengali(tokens[j]) || kinds[j] == 1 || kinds[j] == 3; }

    private static boolean hasImmediateBanglaNeighborLeft(String[] tokens, byte[] kinds, int idx) {
        int j = findAdjacentNonHorizontalWs(tokens, tokens.length, idx, -1); if (j < 0) return false;
        if (containsBengali(tokens[j])) { String lb = extractLastBengaliWord(tokens[j]); return lb != null && !GboardRamblerLoanSpell.isKnownLoanOutput(lb); }
        return kinds[j] == 1 || kinds[j] == 3;
    }

    private static boolean hasImmediatePureEnglishLeft(String[] tokens, String[] lowers, byte[] kinds, int idx) {
        int j = findAdjacentNonHorizontalWs(tokens, tokens.length, idx, -1); return j >= 0 && isPureEnglishNeighbor(lowers[j], kinds[j]);
    }

    private static boolean isEnglishDominantSpan(String[] tokens, String[] lowers, byte[] kinds, int tokCount, int idx, String delims) {
        int en = 0, bn = 0, start = clauseStart(tokens, idx, delims), end = clauseEnd(tokens, tokCount, idx, delims);
        for (int j = start; j < end; j++) {
            if (isBnToken(tokens, kinds, j)) bn++;
            else if (kinds[j] == 2) { String lo = lowers[j]; if (lo.indexOf('\'') >= 0 || (!COLLISION_BANGLA.containsKey(lo) && !EXCEPTIONS.containsKey(lo))) en++; }
            else if (kinds[j] == 4 && "i".equals(lowers[j])) en++;
        }
        return bn == 0 && en >= 2;
    }

    private static boolean hasAdjacentEnglishToken(String[] tokens, String[] lowers, byte[] kinds, int tokCount, int idx) {
        for (int step = -1; step <= 1; step += 2) {
            for (int j = idx + step; j >= 0 && j < tokCount; j += step) { String t = tokens[j]; if (t.length() == 1 && Character.isWhitespace(t.charAt(0))) continue; if (isPureEnglishNeighbor(lowers[j], kinds[j])) return true; break; }
        }
        return false;
    }

    private static boolean isPureEnglishNeighbor(String lo, byte k) { return k == 2 && lo != null && !FORCE_BANGLA.contains(lo) && !COLLISION_BANGLA.containsKey(lo) && !EXCEPTIONS.containsKey(lo); }

    private static String peekNextBanglaWord(String[] tokens, String[] lowers, byte[] kinds, int tokCount, int idx) {
        int j = findAdjacentNonHorizontalWs(tokens, tokCount, idx, 1); if (j < 0) return null;
        String t = tokens[j]; if (containsBengali(t)) return extractLastBengaliWord(t); if (t.isEmpty() || !isAsciiLatin(t.charAt(0)) || kinds[j] == 6) return null;
        String lo = lowers[j], hit = EXCEPTIONS.get(lo); if (hit != null) return hit; if ((hit = GboardRamblerTier1.get(lo)) != null) return hit;
        if ((hit = COLLISION_BANGLA.get(lo)) != null) {
            int l = findAdjacentNonHorizontalWs(tokens, tokCount, j, -1), r = findAdjacentNonHorizontalWs(tokens, tokCount, j, 1);
            if (!(l >= 0 && r >= 0 && isPureEnglishNeighbor(lowers[l], kinds[l]) && isPureEnglishNeighbor(lowers[r], kinds[r]))) return hit;
            String collLoan = GboardRamblerLoanSpell.collisionEnglishLoan(lo); if (collLoan != null) return collLoan;
        }
        if ((hit = GboardRamblerLoanSpell.banglish(lo)) != null) return hit;
        return !ENGLISH.contains(lo) ? convertTokenLoan(t, lo) : GboardRamblerLoanSpell.CURATED_BANGLA_LOANS.get(lo);
    }

    private static String pickCollisionWord(String[] tokens, String[] lowers, byte[] kinds, int tokCount, int idx, String tok, String lo, String bnCand, String prevBn, String nextBn) {
        String loanCand = GboardRamblerLoanSpell.collisionEnglishLoan(lo);
        if (loanCand == null) loanCand = GboardRamblerLoanSpell.loanTableDirect(lo);
        if (loanCand == null) loanCand = convertTokenLoan(tok, lo);
        if (loanCand == null) return bnCand;
        int l = findAdjacentNonHorizontalWs(tokens, tokCount, idx, -1), r = findAdjacentNonHorizontalWs(tokens, tokCount, idx, 1);
        boolean leftBn = l >= 0 && isBnToken(tokens, kinds, l), leftEn = l >= 0 && !leftBn && isPureEnglishNeighbor(lowers[l], kinds[l]);
        boolean rightBn = r >= 0 && isBnToken(tokens, kinds, r), rightEn = r >= 0 && !rightBn && isPureEnglishNeighbor(lowers[r], kinds[r]);
        if (leftEn && rightEn) return loanCand;
        int clauseBn = 0, cStart = clauseStart(tokens, idx, CLAUSE_DELIMS), cEnd = clauseEnd(tokens, tokCount, idx, CLAUSE_DELIMS);
        for (int j = cStart; j < cEnd; j++) if (j != idx && isBnToken(tokens, kinds, j)) clauseBn++;
        if (clauseBn == 0 && (leftEn || rightEn || isEnglishDominantSpan(tokens, lowers, kinds, tokCount, idx, CLAUSE_DELIMS) || isEnglishDominantSpan(tokens, lowers, kinds, tokCount, idx, SENTENCE_DELIMS))) return loanCand;
        if (!leftEn && !rightEn) return bnCand;
        if (leftBn || rightBn || clauseBn >= 1) return GboardRamblerBanglaLM.isLoaded() && GboardRamblerBanglaLM.contextScore(prevBn, bnCand, nextBn) < GboardRamblerBanglaLM.contextScore(prevBn, loanCand, nextBn) - 0.50 ? loanCand : bnCand;
        return loanCand;
    }

    private static boolean isFollowedByDigitToken(String[] tokens, int tokCount, int idx) {
        int j = findAdjacentNonHorizontalWs(tokens, tokCount, idx, 1); if (j < 0 || tokens[j].isEmpty()) return false;
        char c = tokens[j].charAt(0); return (c >= '0' && c <= '9') || isBengaliDigit(c);
    }
    private static boolean isHyphenOrDashToken(String s) { return s != null && s.length() == 1 && isHyphen(s.charAt(0)); }

    private static boolean isPureBanglaHyphenEnclitic(String[] tokens, String[] lowers, int tokCount, int idx) {
        if (idx < 2 || !isHyphenOrDashToken(tokens[idx - 1]) || (idx + 1 < tokCount && isHyphenOrDashToken(tokens[idx + 1]))) return false;
        String prev = tokens[idx - 2]; if (prev == null || prev.isEmpty()) return false; char last = prev.charAt(prev.length() - 1);
        if (!(isAsciiLatin(last) || (last >= '0' && last <= '9') || (last >= '\u0980' && last <= '\u09ff'))) return false;
        String tok = tokens[idx], lo = lowers[idx];
        if (!HYPHEN_ENCLITICS.containsKey(lo) || isEnglishHyphenCompound(fastLowerAscii(prev, false), lo)) return false;
        if (("a".equals(lo) || "e".equals(lo)) && !tok.equals(lo)) return false;
        return !(("i".equals(lo) || "o".equals(lo)) && (!tok.equals(lo) || prev.length() < 3));
    }

    static boolean isEnglishHyphenCompound(String left, String right) {
        return ("to".equals(right) && EN_HYPHEN_TO_LEFT.contains(left)) || ("take".equals(right) && EN_HYPHEN_TAKE_LEFT.contains(left))
                || ("in".equals(right) && EN_HYPHEN_IN_LEFT.contains(left)) || ("e".equals(left) && "mail".equals(right))
                || ("wi".equals(left) && "fi".equals(right)) || ("add".equals(left) && "on".equals(right)) || ("co".equals(left) && "op".equals(right));
    }

    private static boolean isVowellessLowerAcronym(String lo) {
        if (lo == null || lo.length() < 2 || lo.length() > 4 || VOWELLESS_NON_ACRONYMS.contains(lo)) return false;
        for (int i = 0; i < lo.length(); i++) {
            char c = lo.charAt(i);
            if (c < 'a' || c > 'z' || c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u' || c == 'y') return false;
        }
        return true;
    }

    private static boolean isAllCapsAcronymToken(String tok, String lo) {
        if (tok == null || tok.length() < 2 || tok.length() > 5) return false;
        for (int i = 0; i < tok.length(); i++) { char c = tok.charAt(i); if (c < 'A' || c > 'Z') return false; }
        return !GboardRamblerSentenceLang.bnWord(lo);
    }

    private static boolean isAllCapsBanglishClause(String[] tokens, String[] lowers, byte[] kinds, int tokCount, int idx) {
        int multiLatin = 0, start = clauseStart(tokens, idx, CLAUSE_DELIMS), end = clauseEnd(tokens, tokCount, idx + 1, CLAUSE_DELIMS);
        boolean hasLongBangla = false; Set<String> enDict = ENGLISH;
        for (int j = start; j < end; j++) {
            if (kinds[j] == 6) continue; String t = tokens[j]; if (t.length() < 2 || !isAsciiLatin(t.charAt(0))) continue;
            multiLatin++; String lo = lowers[j]; if (!t.equals(t.toUpperCase(Locale.US)) || lo.equals(t)) return false;
            if (GboardRamblerSentenceLang.EN_GRAM.contains(lo) || GboardRamblerSentenceLang.EN_SLANG.contains(lo)) return false;
            boolean isBnCore = GboardRamblerSentenceLang.BN_GRAM.contains(lo) || GboardRamblerSentenceLang.BN_CONTENT.contains(lo)
                    || GboardRamblerSentenceLang.DEMOTION_EXEMPT.contains(lo) || EXCEPTIONS.containsKey(lo);
            if (enDict != null && enDict.contains(lo) && !isBnCore && !GboardRamblerSentenceLang.COLLISION.contains(lo) && !GboardRamblerSentenceLang.CONTEXT.contains(lo)) return false;
            if (lo.length() >= 4 && isBnCore) hasLongBangla = true;
        }
        return multiLatin >= 2 && hasLongBangla;
    }

    public static void recordEngine(Object obj) { if (obj == null) { lastVoiceEngine = "null"; return; } try { lastVoiceEngine = obj.toString(); } catch (Throwable ignored) { lastVoiceEngine = "error"; } }
    public static String engineDiagString() { String s = lastVoiceEngine; return "engine=" + (s == null ? "none-yet" : s); }
}
