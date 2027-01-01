package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLMData.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.*;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanRepair.CompactUtf8Map;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerLoanRepair.CompactUtf8ValueSet;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * English loanword spelling for Bangla voice dictation output only; typing and paste never call it.
 * Order: curated overrides, then the pruned pronunciation table. Loads once asynchronously.
 */
public final class GboardRamblerLoanSpell {
    private GboardRamblerLoanSpell() {}

    static volatile boolean ENABLED_VOICE = true;
    static volatile int diagFailures, diagHits, diagColdMiss, diagNorm, diagRepairs;
    static volatile CountDownLatch READY = new CountDownLatch(1);
    static volatile long loadMs = -1;
    private static volatile long lastLoadFailureMs;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L, SHARED_COLD_WAIT_BUDGET_NS = 150_000_000L;
    private static final Object LOAD_LOCK = new Object();

    private static void bumpDiagHits() { if (!GboardRamblerScriptFixSettings.isSuppressingSideEffects()) diagHits++; }
    private static void bumpDiagNorm() { if (!GboardRamblerScriptFixSettings.isSuppressingSideEffects()) diagNorm++; }
    private static void bumpDiagRepairs() { if (!GboardRamblerScriptFixSettings.isSuppressingSideEffects()) diagRepairs++; }
    private static void bumpDiagColdMiss() { if (!GboardRamblerScriptFixSettings.isSuppressingSideEffects()) diagColdMiss++; }
    private static void bumpDiagFailures() { if (!GboardRamblerScriptFixSettings.isSuppressingSideEffects()) diagFailures++; }

    static final HashMap<String, String> OVERRIDE = kvMap(
            "tomorrow=টুমরো password=পাসওয়ার্ড whatsapp=হোয়াটসঅ্যাপ message=মেসেজ minute=মিনিট minutes=মিনিট account=অ্যাকাউন্ট email=ইমেইল schedule=শিডিউল doctor=ডক্টর airport=এয়ারপোর্ট chocolate=চকলেট interesting=ইন্টারেস্টিং because=বিকজ always=অলওয়েজ important=ইম্পর্ট্যান্ট question=কোয়েশ্চেন wait=ওয়েট week=উইক call=কল letter=লেটার website=ওয়েবসাইট problem=প্রবলেম project=প্রজেক্ট office=অফিস meeting=মিটিং okay=ওকে ok=ওকে phone=ফোন video=ভিডিও photo=ফটো bus=বাস car=কার file=ফাইল app=অ্যাপ apps=অ্যাপস online=অনলাইন offline=অফলাইন facebook=ফেসবুক youtube=ইউটিউব google=গুগল instagram=ইনস্টাগ্রাম university=ইউনিভার্সিটি class=ক্লাস exam=এক্সাম sorry=সরি thanks=থ্যাংকস thank=থ্যাংক please=প্লিজ really=রিয়েলি actually=অ্যাকচুয়ালি already=অলরেডি anyway=এনিওয়ে weekend=উইকেন্ড water=ওয়াটার work=ওয়ার্ক laptop=ল্যাপটপ charge=চার্জ battery=ব্যাটারি internet=ইন্টারনেট report=রিপোর্ট friday=ফ্রাইডে monday=মানডে tuesday=টিউজডে wednesday=ওয়েডনেসডে thursday=থার্সডে saturday=স্যাটারডে sunday=সানডে today=টুডে birthday=বার্থডে holiday=হলিডে delay=ডিলে appointment=অ্যাপয়েন্টমেন্ট emergency=ইমার্জেন্সি join=জয়েন restaurant=রেস্টুরেন্ট table=টেবিল camera=ক্যামেরা angry=অ্যাংরি month=মান্থ tonight=টুনাইট change=চেঞ্জ busy=বিজি next=নেক্সট january=জানুয়ারি february=ফেব্রুয়ারি march=মার্চ april=এপ্রিল may=মে june=জুন july=জুলাই august=আগস্ট september=সেপ্টেম্বর october=অক্টোবর november=নভেম্বর december=ডিসেম্বর retweet=রিটুইট tweet=টুইট netflix=নেটফ্লিক্স iphone=আইফোন the=দ্য and=অ্যান্ড of=অফ from=ফ্রম your=ইয়োর about=অ্যাবাউট with=উইথ what=হোয়াট there=দেয়ার their=দেয়ার where=হোয়্যার when=হোয়েন which=হুইচ samsung=স্যামসাং uber=উবার read=রিড lead=লিড close=ক্লোজ use=ইউজ wind=উইন্ড tear=টিয়ার wound=উন্ড live=লাইভ record=রেকর্ড present=প্রেজেন্ট object=অবজেক্ট released=রিলিজড details=ডিটেইলস tired=টায়ার্ড going=গোয়িং hmm=হুম here=হিয়ার hear=হিয়ার mail=মেইল bangladesh=বাংলাদেশ keyboard=কিবোর্ড number=নাম্বার degree=ডিগ্রি corporation=কর্পোরেশন prairie=প্রেইরি maryland=মেরিল্যান্ড manila=ম্যানিলা tower=টাওয়ার caffeine=ক্যাফেইন ninja=নিনজা admiral=অ্যাডমিরাল television=টেলিভিশন berlin=বার্লিন license=লাইসেন্স england=ইংল্যান্ড rabbi=রব্বি delaware=ডেলাওয়্যার hydrogen=হাইড্রোজেন cairo=কায়রো database=ডেটাবেজ somalia=সোমালিয়া chancellor=চ্যান্সেলর company=কোম্পানি carbon=কার্বন hardware=হার্ডওয়্যার sudan=সুদান concrete=কংক্রিট");

    /** High-frequency modern Bengali loanword spellings overriding raw CMUdict phoneme artifacts. */
    static final HashMap<String, String> CURATED_BANGLA_LOANS = kvMap(
            "english=ইংলিশ bangla=বাংলা bengali=বেঙ্গলি understand=আন্ডারস্ট্যান্ড understands=আন্ডারস্ট্যান্ডস understood=আন্ডারস্টুড understanding=আন্ডারস্ট্যান্ডিং clearly=ক্লিয়ারলি clear=ক্লিয়ার nearly=নিয়ারলি mixture=মিক্সচার voice=ভয়েস choice=চয়েস noise=নয়েজ point=পয়েন্ট enjoy=এনজয় language=ল্যাঙ্গুয়েজ languages=ল্যাঙ্গুয়েজেস messages=মেসেজেস package=প্যাকেজ packages=প্যাকেজেস manage=ম্যানেজ manager=ম্যানেজার settings=সেটিংস buttons=বাটনস clipboard=ক্লিপবোর্ড example=এক্সাম্পল exactly=এক্স্যাক্টলি definitely=ডেফিনিটলি usually=ইউজুয়ালি simply=সিম্পলি possible=পসিবল available=অ্যাভেইলেবল comfortable=কমফোর্টেবল everyone=এভরিওয়ান anyone=এনিওয়ান someone=সামওয়ান together=টুগেদার problems=প্রবলেমস questions=কোয়েশ্চেনস answers=অ্যান্সারস version=ভার্সন options=অপশনস function=ফাংশন connection=কানেকশন information=ইনফরমেশন uninstall=আনইনস্টল delete=ডিলিট changes=চেঞ্জেস friends=ফ্রেন্ডস words=ওয়ার্ডস things=থিংস times=টাইমস years=ইয়ার্স hours=আওয়ার্স seconds=সেকেন্ডস works=ওয়ার্কস checked=চেকড fixed=ফিক্সড mixed=মিক্সড white=হোয়াইট colors=কালারস sentence=সেন্টেন্স sentences=সেন্টেন্সেস text=টেক্সট toggle=টগল dictation=ডিক্টেশন spelling=স্পেলিং spellings=স্পেলিংস narration=ন্যারেশন whatever=হোয়াটেভার whenever=হোয়েনেভার wherever=হোয়্যারেভার whoever=হুএভার however=হাউএভার phonetic=ফোনেটিক phonetics=ফোনেটিকস saying=সেয়িং written=রিটেন should=শুড would=উড could=কুড well=ওয়েল right=রাইট now=নাও as=অ্যাজ so=সো be=বি in=ইন on=অন supposed=সাপোজড accurate=অ্যাকিউরেট properly=প্রপারলি update=আপডেট updates=আপডেটস feature=ফিচার features=ফিচারস section=সেকশন option=অপশন button=বাটন patch=প্যাচ patches=প্যাচেস release=রিলিজ github=গিটহাব it=ইট client=ক্লায়েন্ট clients=ক্লায়েন্টস everything=এভরিথিং everybody=এভরিবডি everyday=এভরিডে anything=এনিথিং something=সামথিং nothing=নাথিং android=অ্যান্ড্রয়েড fluency=ফ্লুয়েন্সি fluent=ফ্লুয়েন্ট accuracy=অ্যাকিউরেসি mobile=মোবাইল software=সফটওয়্যার network=নেটওয়ার্ক business=বিজনেস multilingual=মাল্টিলিঙ্গুয়াল management=ম্যানেজমেন্ট experience=এক্সপেরিয়েন্স performance=পারফরম্যান্স difference=ডিফারেন্স decision=ডিসিশন discussion=ডিসকাশন popup=পপ-আপ annoying=অ্যানয়িং figure=ফিগার between=বিটুইন automatically=অটোমেটিক্যালি basically=বেসিক্যালি literally=লিটারালি immediately=ইমিডিয়েটলি probably=প্রবাবলি technology=টেকনোলজি normal=নরমাল implement=ইমপ্লিমেন্ট installed=ইনস্টলড updated=আপডেটেড downloaded=ডাউনলোডেড deadline=ডেডলাইন feedback=ফিডব্যাক delivery=ডেলিভারি presentation=প্রেজেন্টেশন notification=নোটিফিকেশন conversation=কনভারসেশন application=অ্যাপ্লিকেশন development=ডেভেলপমেন্ট environment=এনভায়রনমেন্ট international=ইন্টারন্যাশনাল professional=প্রফেশনাল communication=কমিউনিকেশন solution=সল্যুশন keyboard=কিবোর্ড instant=ইনস্ট্যান্ট resolve=রিজলভ better=বেটার search=সার্চ eventually=ইভেনচুয়ালি climate=ক্লাইমেট clicked=ক্লিকড these=দিজ those=দোজ them=দেম such=সাচ each=ইচ another=অ্যানাদার same=সেম even=ইভেন often=অফেন sometimes=সামটাইমস why=হোয়াই who=হু whose=হুজ will=উইল might=মাইট more=মোর short=শর্ট sure=শিওর real=রিয়েল half=হাফ year=ইয়ার vow=ভাউ wrong=রং lot=লট clean=ক্লিন thing=থিং thingy=থিংগি up=আপ whereas=হোয়্যারঅ্যাজ phonetical=ফোনেটিক্যাল alphabet=অ্যালফাবেট alphabets=অ্যালফাবেটস rambler=রাম্বলার translate=ট্রান্সলেট translated=ট্রান্সলেটেড translation=ট্রান্সলেশন expected=এক্সপেক্টেড don't=ডোন্ট can't=কান্ট won't=ওন্ট it's=ইটস i'm=আইম doesn't=ডাজন্ট didn't=ডিডন্ট isn't=ইজন্ট that's=দ্যাটস allah=আল্লাহ not=নট are=আর hundred=হান্ড্রেড thousand=থাউজ্যান্ড million=মিলিয়ন typed=টাইপড numbers=নাম্বারস number=নাম্বার accurately=অ্যাকিউরেটলি four=ফোর support=সাপোর্ট supports=সাপোর্টস supported=সাপোর্টেড onto=অনটু output=আউটপুট outputs=আউটপুটস use=ইউজ ramblers=রাম্বলারস keyboards=কিবোর্ডস profile=প্রোফাইল career=ক্যারিয়ার target=টার্গেট star=স্টার stars=স্টারস block=ব্লক mix=মিক্স pronunciation=প্রোনাউন্সিয়েশন interestingly=ইন্টারেস্টিংলি proper=প্রপার percent=পার্সেন্ট percentage=পার্সেন্টেজ solutions=সল্যুশনস appropriate=অ্যাপ্রোপ্রিয়েট excellent=এক্সিলেন্ট gboard=জিবোর্ড colab=কোল্যাব ready=রেডি gemini=জেমিনি gemma=জেমা claude=ক্লড chatgpt=চ্যাটজিপিটি openai=ওপেনএআই deepseek=ডিপসিক pixel=পিক্সেল python=পাইথন kotlin=কটলিন java=জাভা docker=ডকার linux=লিনাক্স morphe=মর্ফি pull=পুল request=রিকোয়েস্ট deploy=ডিপ্লয় deploying=ডিপ্লয়িং paragraph=প্যারাগ্রাফ switching=সুইচিং completely=কমপ্লিটলি phonetically=ফোনেটিক্যালি improvement=ইমপ্রুভমেন্ট was=ওয়াজ has=হ্যাজ does=ডাজ goes=গোজ days=ডেজ ways=ওয়েজ shows=শোজ knows=নোজ shoes=শুজ key=কি array=অ্যারে arrays=অ্যারেস pour=পোর teen=টিন corps=কোর cane=কেইন coder=কোডার embed=এমবেড pagination=প্যাজিনেশন perfect=পারফেক্ট if=ইফ save=সেভ saved=সেভড saving=সেভিং git=গিট repo=রেপো standup=স্ট্যান্ডআপ bake=বেক bits=বিটস bets=বেটস aims=এইমস pea=পি ions=আয়নস ifs=ইফস unable=আনএবল equation=ইকুয়েশন tiktok=টিকটক discord=ডিসকর্ড linkedin=লিংকডইন copilot=কোপাইলট hotfix=হটফিক্স light=লাইট scorer=স্কোরার chaldal=চালডাল bkash=বিকাশ nagad=নগদ foodpanda=ফুডপান্ডা daraz=দারাজ whatsapp=হোয়াটসঅ্যাপ instagram=ইনস্টাগ্রাম telegram=টেলিগ্রাম kubernetes=কুবারনেটিস typescript=টাইপস্ক্রিপ্ট pytorch=পাইটর্চ webhook=ওয়েবহুক webhooks=ওয়েবহুকস otp=ওটিপি upi=ইউপিআই vpn=ভিপিএন sim=সিম nid=এনআইডি rokomari=রকমারি grameenphone=গ্রামীণফোন banglalink=বাংলালিংক teletalk=টেলিটক airtel=এয়ারটেল spotify=স্পটিফাই snapchat=স্ন্যাপচ্যাট reddit=রেডিট messenger=মেসেঞ্জার slack=স্ল্যাক notion=নোশন figma=ফিগমা zoom=জুম netflix=নেটফ্লিক্স javascript=জাভাস্ক্রিপ্ট nextjs=নেক্সটজেএস nodejs=নোডজেএস graphql=গ্রাফকিউএল postgres=পোস্টগ্রেস mongodb=মঙ্গোডিবি redis=রেডিস firebase=ফায়ারবেস supabase=সুপাবেস vercel=ভার্সেল cloudflare=ক্লাউডফ্লেয়ার endpoint=এন্ডপয়েন্ট payload=পেলোড podcast=পডকাস্ট wifi=ওয়াইফাই hotspot=হটস্পট bluetooth=ব্লুটুথ screenshot=স্ক্রিনশট emoji=ইমোজি sticker=স্টিকার api=এপিআই sdk=এসডিকে apk=এপিকে pdf=পিডিএফ url=ইউআরএল atm=এটিএম json=জেসন mastercard=মাস্টারকার্ড parallel=প্যারালেল aggressive=অ্যাগ্রেসিভ ambitious=অ্যাম্বিশাস multiple=মাল্টিপল powerful=পাওয়ারফুল bunch=বাঞ্চ autonomous=অটোনোমাস autonomously=অটোনোমাসলি advanced=অ্যাডভান্সড methods=মেথডস resources=রিসোর্সেস factory=ফ্যাক্টরি review=রিভিউ resume=রিজিউম implemented=ইমপ্লিমেন্টেড issue=ইস্যু issues=ইস্যুজ improve=ইমপ্রুভ improved=ইমপ্রুভড improving=ইমপ্রুভিং videos=ভিডিওস dictate=ডিক্টেট dictating=ডিক্টেটিং dictated=ডিক্টেটেড swarm=সোয়ার্ম swarms=সোয়ার্মস pretty=প্রিটি podcasts=পডকাস্টস conversations=কনভারসেশনস continuously=কন্টিনিউয়াসলি customize=কাস্টমাইজ customized=কাস্টমাইজড critique=ক্রিটিক permission=পারমিশন permissions=পারমিশনস priority=প্রায়োরিটি utilize=ইউটিলাইজ utilized=ইউটিলাইজড instantly=ইনস্ট্যান্টলি flawless=ফ্ললেস flawlessly=ফ্ললেসলি garbled=গার্বলড garbles=গার্বলস banglish=বাংলিশ standard=স্ট্যান্ডার্ড buffered=বাফার্ড mode=মোড modes=মোডস latency=ল্যাটেন্সি faster=ফাস্টার speed=স্পিড outputted=আউটপুটেড outputting=আউটপুটিং hypothesis=হাইপোথিসিস waveform=ওয়েভফর্ম waveforms=ওয়েভফর্মস");

    static final HashMap<String, String> COLLISION_ENGLISH_LOAN = map("or", "অর");
    static String collisionEnglishLoan(String lo) { return lo == null ? null : COLLISION_ENGLISH_LOAN.get(lo); }

    private static final HashSet<String> NATIVE_BN_HOMOGRAPHS = wordSet("আর নাও রং কার বাস কল ইট মে হুম কি গত মত কাজ জানেন ব্যবহার আমার তোমার বারি জর্জ ডিন সাব নেম এটি এসে ফেলে গেল গণ পাস লট হাফ রাত দিন নাম সব বিকাশ নগদ");
    static final HashMap<String, String> CONTRACTIONS = kvMap(
            "don't=ডোন্ট can't=কান্ট won't=ওন্ট it's=ইটস i'm=আইম doesn't=ডাজন্ট didn't=ডিডন্ট isn't=ইজন্ট that's=দ্যাটস wouldn't=উডন্ট shouldn't=শুডন্ট couldn't=কুডন্ট haven't=হ্যাভন্ট hasn't=হ্যাজন্ট hadn't=হ্যাডন্ট aren't=আরন্ট weren't=ওয়ারন্ট wasn't=ওয়াজন্ট mustn't=মাস্টন্ট needn't=নিডন্ট ain't=এইন্ট let's=লেটস we're=উইয়ার they're=দেয়ার you're=ইউআর we've=উইভ they've=দেভ you've=ইউভ i've=আইভ i'd=আইড you'd=ইউড he'd=হিড she'd=শিড we'd=উইড they'd=দেড i'll=আইল you'll=ইউইল he'll=হিল she'll=শিল we'll=উইল they'll=দেল he's=হিজ she's=শিজ there's=দেয়ার্স here's=হিয়ার্স what's=হোয়াটস who's=হুজ where's=হোয়্যার্স when's=হোয়েন্স how's=হাউস y'all=ইয়ল o'clock=ও'ক্লক");
    private static final HashMap<String, String> CONTRACTION_TAILS = kvMap("s=স ll=ল ve=ভ d=ড re=আর");
    private static final HashSet<String> NON_ACRONYM_ALL_CAPS_SHORT = wordSet("up on to of by so do if as at an my me we he");
    static final HashSet<String> BRAND = wordSet("whatsapp facebook youtube instagram iphone netflix");
    private static final String[] LOAN_BN_INFLECT_SUFFIXES = {
        "গুলোতে", "গুলোকে", "গুলোর", "গুলো", "গুলা", "টাকে", "টাতে", "টার", "টায়", "টাই", "টাও", "টা", "টি",
        "দের", "য়ের", "য়ে", "তে", "কে", "ের", "েই", "ে", "র", "য়", "ও", "ই"
    };
    private static final String[] BAD_ED_PAIRS = {"শট", "শড", "চট", "চড", "ফট", "ফড", "সট", "সড", "পট", "পড", "কট", "কড", "ক্সট", "ক্সড", "ষ্ট", "শড", "শ্ট", "শড", "চ্ট", "চড", "ফ্ট", "ফড", "স্ট", "সড"};

    private static final HashSet<String> CURATED_OUTPUTS = buildCuratedOutputs();
    private static final ThreadLocal<Boolean> COLD_WAITED = new ThreadLocal<>();
    private static final ThreadLocal<Long> COLD_WAIT_DEADLINE_NS = new ThreadLocal<>();
    static final ThreadLocal<Boolean> IN_VOICE = new ThreadLocal<>();
    private static volatile Snapshot snapshot; private static volatile HashSet<String> bangla; private static volatile boolean loading;

    private static final class Snapshot {
        final CompactUtf8Map loanTable, banglishTable; final CompactUtf8ValueSet loanOutputs;
        Snapshot(CompactUtf8Map lt, CompactUtf8ValueSet lo, CompactUtf8Map bt) { loanTable = lt; loanOutputs = lo; banglishTable = bt; }
    }

    private static HashSet<String> buildCuratedOutputs() {
        HashSet<String> set = wordSet("এমএল এআই জিপিইউ এলএলএম এনপিইউ টিপিইউ সিএডি এসএসডি এনপিএম এডাব্লিউএস সিপিইউ এপিআই এসডিকে ওটিএ ইউআই ইউএক্স পিআর সিআই সিডি ডিবি ওএস আইপি র‍্যাম রম এইচডি");
        set.addAll(OVERRIDE.values()); set.addAll(CURATED_BANGLA_LOANS.values()); set.addAll(CONTRACTIONS.values()); return set;
    }

    public static boolean isCuratedLoanOutput(String word) { return word != null && CURATED_OUTPUTS.contains(word) && !NATIVE_BN_HOMOGRAPHS.contains(word); }

    // Only reverse unambiguous work/tech terms. The full pronunciation table also
    // contains ordinary Bangla words (কল, বাস, কার) and names; never invert it.
    private static final class MixedLoans {
        static final Pattern WORD = Pattern.compile("[\u0980-\u09ff]+");
        static final HashMap<String, String> EN = kvMap("ফাইনাল=final ইমেল=email মেইল=mail ডাউনলোড=download আপলোড=upload লিংক=link লিঙ্ক=link সার্ভার=server পিকনিক=picnic");
        static {
            for (String en : ("password message account email schedule website project office meeting phone video photo file app apps online offline "
                    + "laptop battery internet report camera keyboard voice package settings clipboard version connection uninstall delete "
                    + "text dictation spelling update updates feature features option options button patch patches release software network "
                    + "mobile manager client business enjoy screenshot wifi bluetooth telegram discord linkedin notion figma zoom slack "
                    + "netflix spotify reddit snapchat tiktok instagram podcast review issue hardware company database endpoint payload webhook "
                    + "javascript typescript pytorch kubernetes nextjs nodejs graphql postgres mongodb redis firebase supabase vercel cloudflare "
                    + "GitHub Android WhatsApp Facebook YouTube Google").split(" ")) {
                String key = en.toLowerCase(Locale.US);
                String bn = OVERRIDE.getOrDefault(key, CURATED_BANGLA_LOANS.get(key));
                if (bn != null && !NATIVE_BN_HOMOGRAPHS.contains(bn)) EN.put(bn, en);
            }
        }
    }

    public static String mixedSuffix(String suffix) {
        return switch (suffix) {
            case "ে", "য়ে" -> "এ";
            case "েই" -> "এই";
            case "ের", "য়ের" -> "এর";
            default -> suffix;
        };
    }

    /** Recover exact Zipformer loan spellings when the English decoder missed or stuttered on a switch. */
    public static String restoreOfflineMixedLoans(String text) {
        Matcher m = MixedLoans.WORD.matcher(text);
        StringBuffer out = null;
        while (m.find()) {
            String word = m.group(), en = MixedLoans.EN.get(word);
            if (en == null) {
                for (String suffix : LOAN_BN_INFLECT_SUFFIXES) {
                    if (!word.endsWith(suffix)) continue;
                    String stem = MixedLoans.EN.get(word.substring(0, word.length() - suffix.length()));
                    if (stem != null) { en = stem + " " + mixedSuffix(suffix); break; }
                }
            }
            if (en == null) continue;
            if (out == null) out = new StringBuffer(text.length());
            m.appendReplacement(out, en);
        }
        return out == null ? text : m.appendTail(out).toString();
    }

    public static boolean isKnownLoanOutput(String word) {
        if (word == null || NATIVE_BN_HOMOGRAPHS.contains(word)) return false;
        if (CURATED_OUTPUTS.contains(word)) return true;
        for (String suf : LOAN_BN_INFLECT_SUFFIXES) {
            if (word.length() > suf.length() + 2 && word.endsWith(suf)) {
                String stem = word.substring(0, word.length() - suf.length());
                if (CURATED_OUTPUTS.contains(stem) && !NATIVE_BN_HOMOGRAPHS.contains(stem) && GboardRamblerBanglaLexicon.isSuffixCompatible(stem, suf)) return true;
            }
        }
        Snapshot snap = snapshot; CompactUtf8ValueSet out = snap == null ? null : snap.loanOutputs;
        return out != null && out.contains(word) && !GboardRamblerBanglaLexicon.isValid(word);
    }

    static boolean isEnglishContraction(String lo, Collection<?> english) {
        if (lo == null || lo.indexOf('\'') < 0) return false;
        if (CONTRACTIONS.containsKey(lo)) return true;
        int ap = lo.indexOf('\''); if (ap <= 0 || ap + 1 >= lo.length()) return false;
        String base = lo.substring(0, ap), tail = lo.substring(ap + 1);
        if (CONTRACTION_TAILS.containsKey(tail) || "m".equals(tail)) {
            if ((english != null && english.contains(base)) || CURATED_BANGLA_LOANS.containsKey(base) || OVERRIDE.containsKey(base) || loanTableDirect(base) != null) return true;
            return "s".equals(tail) && base.length() >= 3 && !GboardRamblerSentenceLang.bnWord(base);
        }
        return "t".equals(tail) && base.endsWith("n") && base.length() >= 3 && english != null && english.contains(base.substring(0, base.length() - 1));
    }

    private static String normApos(String lo) { return lo.indexOf('\u2019') >= 0 ? lo.replace('\u2019', '\'') : lo; }

    static String convertEnglishContraction(String lo) {
        if (lo == null || lo.indexOf('\'') < 0) return null;
        String key = normApos(lo), exact = CONTRACTIONS.get(key);
        if (exact != null || (exact = CURATED_BANGLA_LOANS.get(key)) != null) return exact;
        int ap = key.indexOf('\''); if (ap <= 0 || ap + 1 >= key.length()) return null;
        String base = key.substring(0, ap), tail = key.substring(ap + 1);
        if ("t".equals(tail) && base.endsWith("n") && base.length() >= 3) {
            String stem = base.substring(0, base.length() - 1), stemBn = GboardRamblerScriptFix.convertTokenLoan(stem, stem);
            return (stemBn != null && !stemBn.isEmpty()) ? (stemBn + "ন্ট") : null;
        }
        String sufBn = CONTRACTION_TAILS.get(tail), baseBn = sufBn == null ? null : GboardRamblerScriptFix.convertTokenLoan(base, base);
        return (baseBn == null || baseBn.isEmpty()) ? null : (baseBn + sufBn);
    }

    static HashMap<String, String> map(String... a) { return stringMap(a); }

    private static boolean tryBeginLoad() {
        if (snapshot != null || loading || inCooldown(lastLoadFailureMs, LOAD_RETRY_COOLDOWN_MS)) return false;
        synchronized (GboardRamblerLoanSpell.class) {
            if (snapshot != null || loading || inCooldown(lastLoadFailureMs, LOAD_RETRY_COOLDOWN_MS)) return false;
            if (READY.getCount() == 0L) READY = new CountDownLatch(1); loading = true; return true;
        }
    }

    public static void preload() {
        GboardRamblerBanglaLexicon.preload();
        try {
            if (!tryBeginLoad()) return;
            spawnDaemon("rambler-loan", GboardRamblerLoanSpell::loadNow, () -> {
                bumpDiagFailures(); synchronized (GboardRamblerLoanSpell.class) { loading = false; lastLoadFailureMs = System.currentTimeMillis(); READY.countDown(); }
            });
        } catch (Throwable e) { bumpDiagFailures(); }
    }

    static void loadQuietlyIfNeeded() { if (tryBeginLoad()) loadNow(); }

    static void loadNow() {
        if (snapshot != null) { loading = false; READY.countDown(); return; }
        synchronized (LOAD_LOCK) {
            if (snapshot != null) { READY.countDown(); return; }
            long t0 = System.nanoTime();
            try {
                CompactUtf8Map loanMap = CompactUtf8Map.fromGzipTsvAsset(GboardRamblerLoanTableData.assetName(), 20700, 620000);
                CompactUtf8Map bnMap = CompactUtf8Map.fromGzipTsvAsset(GboardRamblerBanglishData.assetName(), 25200, 700000);
                snapshot = new Snapshot(loanMap, loanMap.buildValueSet(), bnMap); loadMs = (System.nanoTime() - t0) / 1000000L; lastLoadFailureMs = 0L;
            } catch (Throwable e) { bumpDiagFailures(); lastLoadFailureMs = System.currentTimeMillis(); }
            finally { loading = false; READY.countDown(); }
        }
    }

    static String banglish(String lo) {
        if (lo == null || lo.length() < 2) return null;
        try {
            Snapshot snap = snapshot; if (snap == null) { if (!awaitColdLoadOnce()) preload(); if ((snap = snapshot) == null) return null; }
            return snap.banglishTable.get(lo);
        } catch (Throwable e) { bumpDiagFailures(); return null; }
    }

    static boolean hasLoanEntry(String lo) {
        if (lo == null || lo.length() < 2 || GboardRamblerScriptFix.EXCEPTIONS.containsKey(lo) || GboardRamblerScriptFix.COLLISION_BANGLA.containsKey(lo) || banglish(lo) != null) return false;
        return CURATED_BANGLA_LOANS.containsKey(lo) || OVERRIDE.containsKey(lo) || loanTableDirect(lo) != null;
    }

    static String loanTableDirect(String lo) {
        if (lo == null || lo.length() < 2) return null;
        try { Snapshot snap = snapshot; if (snap == null) { awaitColdLoadOnce(); snap = snapshot; } return snap == null ? null : snap.loanTable.get(lo); }
        catch (Throwable e) { return null; }
    }

    public static int loanTableSize() { Snapshot s = snapshot; if (s == null) { loadNow(); s = snapshot; } return s == null ? 0 : s.loanTable.size(); }
    public static int banglishTableSize() { Snapshot s = snapshot; if (s == null) { loadNow(); s = snapshot; } return s == null ? 0 : s.banglishTable.size(); }
    static int loadedLoanTableSize() { Snapshot s = snapshot; return s == null ? -1 : s.loanTable.size(); }
    static int loadedBanglishTableSize() { Snapshot s = snapshot; return s == null ? -1 : s.banglishTable.size(); }
    static int curatedLoanCount() { return CURATED_BANGLA_LOANS.size(); }

    static HashSet<String> banglaWords() {
        HashSet<String> b = bangla; if (b != null) return b;
        HashSet<String> s = new HashSet<>();
        try {
            addAll(s, GboardRamblerSentenceLang.BN_GRAM); addAll(s, GboardRamblerSentenceLang.CONTEXT); addAll(s, GboardRamblerSentenceLang.COLLISION);
            addAll(s, GboardRamblerSentenceLang.BN_CONTENT); addAll(s, GboardRamblerSentenceLang.DEMOTION_EXEMPT); addAll(s, GboardRamblerSentenceLang.RETRO);
            addAll(s, GboardRamblerSegmentLock.BANGLA_FUNC); addAll(s, GboardRamblerSegmentLock.PROTECT_BN);
        } catch (Throwable e) { bumpDiagFailures(); return null; }
        return bangla = s;
    }

    static void addAll(HashSet<String> s, Collection<?> c) { for (Object o : c) s.add(String.valueOf(o).toLowerCase(Locale.US)); }

    public static long remainingColdWaitMs() {
        Long dl = COLD_WAIT_DEADLINE_NS.get(); if (dl == null) return 0L;
        long rem = dl - System.nanoTime(); return rem <= 0L ? 0L : (rem + 999_999L) / 1_000_000L;
    }

    private static boolean awaitColdLoadOnce() {
        if (!inVoice() || COLD_WAITED.get() == Boolean.TRUE) return false;
        COLD_WAITED.set(Boolean.TRUE); preload(); if (!loading || snapshot != null) return true;
        long rem = remainingColdWaitMs(); if (rem > 0L) { try { READY.await(rem, TimeUnit.MILLISECONDS); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); } }
        return true;
    }

    static void enterVoice() {
        try { COLD_WAITED.remove(); COLD_WAIT_DEADLINE_NS.set(System.nanoTime() + SHARED_COLD_WAIT_BUDGET_NS); GboardRamblerBanglaLexicon.resetColdWaitForVoice(); GboardRamblerLoanRepair.resetColdWaitForVoice(); IN_VOICE.set(Boolean.TRUE); preload(); GboardRamblerLoanRepair.preload(); }
        catch (Throwable e) { bumpDiagFailures(); }
    }

    static void exitVoice() {
        try { IN_VOICE.remove(); COLD_WAITED.remove(); COLD_WAIT_DEADLINE_NS.remove(); GboardRamblerBanglaLexicon.resetColdWaitForVoice(); GboardRamblerLoanRepair.resetColdWaitForVoice(); }
        catch (Throwable e) { bumpDiagFailures(); }
    }

    static boolean isNonAcronymAllCapsShort(String low) { return low != null && NON_ACRONYM_ALL_CAPS_SHORT.contains(low); }

    static String voice2(String disp, String lo) {
        if (!inVoice()) return null;
        try {
            if (disp != null && disp.length() >= 2 && disp.length() <= 5 && disp.equals(disp.toUpperCase(Locale.US))) {
                String low = disp.toLowerCase(Locale.US);
                if (!low.equals(disp) && !GboardRamblerSentenceLang.bnWord(low) && !NON_ACRONYM_ALL_CAPS_SHORT.contains(low)) {
                    String t1 = ("cad".equals(low) || "ml".equals(low) || "brb".equals(low)) ? null : GboardRamblerTier1.get(low); if (t1 != null) return t1;
                    boolean vowel = false; for (int k = 0; k < disp.length(); k++) if ("AEIOU".indexOf(disp.charAt(k)) >= 0) vowel = true;
                    if (!(vowel && disp.length() >= 4)) {
                        StringBuilder sb = new StringBuilder();
                        for (int k = 0; k < disp.length(); k++) { char c = disp.charAt(k); if (c < 'A' || c > 'Z') return voice(lo); sb.append(GboardRamblerSentenceLang.LETTER[c - 'A']); }
                        bumpDiagHits(); return sb.toString();
                    }
                }
            }
        } catch (Throwable e) { bumpDiagFailures(); }
        return voice(lo);
    }

    static String voice(String lo) { return inVoice() ? spell(lo) : null; }
    static String tier1(String k, String r) { if (r == null || !inVoice()) return r; try { String o = OVERRIDE.get(k); if (o != null) return o; } catch (Throwable e) { bumpDiagFailures(); } return r; }
    static String exitText(String in, String out) { return nfc(in, hashtags(in, out)); }

    static String nfc(String in, String out) {
        try {
            if (out == null || !containsBengali(out) || Normalizer.isNormalized(out, Normalizer.Form.NFC)) return out;
            HashSet<String> keep = new HashSet<>();
            if (in != null) for (int idx = 0, len = in.length(); idx < len; ) {
                while (idx < len && Character.isWhitespace(in.charAt(idx))) idx++;
                int st = idx; boolean bn = false;
                while (idx < len && !Character.isWhitespace(in.charAt(idx))) { if (isBengali(in.charAt(idx))) bn = true; idx++; }
                if (bn && idx > st) keep.add(in.substring(st, idx));
            }
            StringBuilder sb = new StringBuilder(out.length() + 8);
            for (int i = 0, n = out.length(), j; i < n; i = j) {
                j = i;
                if (Character.isWhitespace(out.charAt(i))) { while (j < n && Character.isWhitespace(out.charAt(j))) j++; sb.append(out, i, j); continue; }
                while (j < n && !Character.isWhitespace(out.charAt(j))) j++;
                String t = out.substring(i, j);
                if (!keep.contains(t) && !Normalizer.isNormalized(t, Normalizer.Form.NFC)) { t = Normalizer.normalize(t, Normalizer.Form.NFC); bumpDiagNorm(); }
                sb.append(t);
            }
            return sb.toString();
        } catch (Throwable e) { bumpDiagFailures(); return out; }
    }

    static String hashtags(String in, String out) { return tags(in, tags(in, out, '#'), '@'); }

    static String tags(String in, String out, char mark) {
        try {
            if (in == null || out == null || in.indexOf(mark) < 0) return out;
            String[] found = new String[16]; int fCount = 0;
            for (int i = 0; i < in.length(); i++) {
                if (in.charAt(i) != mark) continue;
                char p = i > 0 ? in.charAt(i - 1) : ' '; boolean att = isTagChar(p) || isBengali(p), lat = false; int j = i + 1;
                while (j < in.length()) { char c = in.charAt(j); if (isAsciiLatin(c)) lat = true; else if (!((c >= '0' && c <= '9') || c == '_' || (mark == '@' && c == '.' && j + 1 < in.length() && isTagChar(in.charAt(j + 1))))) break; j++; }
                if (fCount == found.length) found = Arrays.copyOf(found, fCount * 2); found[fCount++] = lat && !att ? in.substring(i + 1, j) : null;
            }
            int n = 0; for (int i = 0; i < out.length(); i++) if (out.charAt(i) == mark) n++;
            if (n != fCount) return out;
            StringBuilder sb = new StringBuilder(out.length() + 16);
            for (int k = 0, i = 0; i < out.length(); ) {
                char c = out.charAt(i++); sb.append(c); if (c != mark) continue;
                String t = found[k++]; if (t == null) continue;
                int j = i;
                while (j < out.length()) { char d = out.charAt(j); if (isBengali(d) || isTagChar(d) || d == '\u200c' || d == '\u200d' || (mark == '@' && d == '.' && j + 1 < out.length() && (isTagChar(out.charAt(j + 1)) || isBengali(out.charAt(j + 1))))) j++; else break; }
                sb.append(t); i = j;
            }
            return sb.toString();
        } catch (Throwable e) { bumpDiagFailures(); return out; }
    }

    static boolean isTagChar(char d) { return isAsciiLatin(d) || (d >= '0' && d <= '9') || d == '_'; }
    static boolean inVoice() { try { return ENABLED_VOICE && IN_VOICE.get() == Boolean.TRUE; } catch (Throwable e) { return false; } }
    static String token(String disp, String lo) { return token(disp, lo, null, null); }

    static String token(String disp, String lo, String prevBn, String nextBn) {
        boolean v = inVoice();
        if (v) { try { String k = lo == null ? null : lo.toLowerCase(Locale.US); if (k != null && BRAND.contains(k)) { String r = OVERRIDE.get(k); if (r != null) { bumpDiagHits(); return r; } } } catch (Throwable e) { bumpDiagFailures(); } }
        String r = GboardRamblerScriptFix.convertTokenOrig(disp, lo, prevBn, nextBn);
        if (!v || r == null) return r;
        try { if (!GboardRamblerSentenceLang.wellFormed(r)) { String f = glide(r); if (!GboardRamblerSentenceLang.wellFormed(f)) f = GboardRamblerSentenceLang.repair(f); if (GboardRamblerSentenceLang.wellFormed(f)) { bumpDiagRepairs(); return f; } } } catch (Throwable e) { bumpDiagFailures(); }
        return r;
    }

    static String glide(String w) {
        StringBuilder o = new StringBuilder(w.length() + 4);
        for (int k = 0; k < w.length(); k++) { char c = w.charAt(k); o.append(c); if ((c == '\u0993' || c == '\u0987') && k + 1 < w.length() && GboardRamblerSentenceLang.sign(w.charAt(k + 1))) o.append("\u09af\u09bc"); }
        return o.toString();
    }

    static String spell(String lo) {
        try {
            if (lo == null || lo.length() < 2) return null;
            String key = normApos(lo), curated = CURATED_BANGLA_LOANS.get(key);
            if (curated != null) { bumpDiagHits(); return curated; }
            if (key.indexOf('\'') >= 0) { String contr = CONTRACTIONS.get(key); if (contr != null) { bumpDiagHits(); return contr; } return null; }
            for (int i = 0; i < key.length(); i++) { char c = key.charAt(i); if (c < 'a' || c > 'z') return null; }
            HashSet<String> bn = banglaWords(); if (bn == null || bn.contains(key)) return null;
            String r = OVERRIDE.get(key);
            if (r == null) {
                String t1 = GboardRamblerTier1.get(key); if (t1 != null && GboardRamblerSentenceLang.wellFormed(t1)) { bumpDiagHits(); return t1; }
                Snapshot snap = snapshot; if (snap == null) { awaitColdLoadOnce(); if ((snap = snapshot) == null) { bumpDiagColdMiss(); return null; } }
                if ((r = snap.loanTable.get(key)) != null) r = cleanCmuLoanSpelling(key, r);
            }
            if (r == null || !GboardRamblerSentenceLang.wellFormed(r)) return null;
            bumpDiagHits(); return r;
        } catch (Throwable e) { bumpDiagFailures(); return null; }
    }

    static String cleanCmuLoanSpelling(String lo, String bn) {
        if (lo == null || bn == null || bn.isEmpty()) return bn;
        String s = bn;
        if ((lo.startsWith("under") || (lo.startsWith("un") && lo.length() >= 4)) && s.startsWith("অ") && !s.startsWith("অ্যা")) s = "আ" + s.substring(1);
        if (lo.startsWith("up") && lo.length() >= 4 && s.startsWith("অপ")) s = "আপ" + s.substring(2);
        if (lo.startsWith("multi") && s.startsWith("মল্টি")) s = "মাল্টি" + s.substring(5);
        if (lo.startsWith("exp") && s.startsWith("ইক্স্প")) s = "এক্সপ" + s.substring(6);
        if (s.contains("ির্লি")) s = s.replace("ির্লি", "িয়ারলি");
        if (lo.contains("ear") || lo.contains("eer") || lo.contains("ier")) s = s.replace("ির্স", "িয়ারস").replace("ির্ড", "িয়ার্ড").replace("ির্ল", "িয়ার্ল");
        if (lo.endsWith("ed") && s.length() >= 3 && !lo.endsWith("sted") && !lo.endsWith("fted") && !lo.endsWith("cted") && !lo.endsWith("pted")) {
            for (int i = 0; i < BAD_ED_PAIRS.length; i += 2) if (s.endsWith(BAD_ED_PAIRS[i])) { s = s.substring(0, s.length() - BAD_ED_PAIRS[i].length()) + BAD_ED_PAIRS[i + 1]; break; }
        }
        if (s.contains("াইঅন্ট")) s = s.replace("াইঅন্ট", "ায়েন্ট");
        if (lo.endsWith("body") && s.endsWith("বোডি")) s = s.substring(0, s.length() - 4) + "বডি";
        if (lo.endsWith("one") && s.endsWith("ওয়ন")) s = s.substring(0, s.length() - 4) + "ওয়ান";
        if (s.contains("ন্চওয়")) s = s.replace("ন্চওয়", "নচুয়া");
        if ((lo.startsWith("transl") || lo.startsWith("transm")) && s.startsWith("ট্রানজ")) s = "ট্রান্স" + s.substring(6);
        if (lo.endsWith("ted") && s.endsWith("টিড")) s = s.substring(0, s.length() - 3) + "টেড"; else if (lo.endsWith("ted") && s.endsWith("্টড")) s = s.substring(0, s.length() - 1) + "েড";
        else if (lo.endsWith("ded") && s.endsWith("ডিড")) s = s.substring(0, s.length() - 3) + "ডেড"; else if (lo.endsWith("ded") && s.endsWith("্ডড")) s = s.substring(0, s.length() - 1) + "েড";
        if ((lo.endsWith("nce") || lo.endsWith("nse")) && s.endsWith("নস")) s = s.substring(0, s.length() - 2) + "ন্স";
        if ((lo.endsWith("ear") || lo.endsWith("eer")) && s.endsWith("ির")) s = s.substring(0, s.length() - 2) + "িয়ার";
        if (lo.endsWith("board") && s.endsWith("বর্ড")) s = s.substring(0, s.length() - 4) + "বোর্ড";
        if (lo.contains("oi") || lo.contains("oy")) s = s.replace("য়স", "য়েস").replace("য়ন্ট", "য়েন্ট");
        s = s.replace("ক্স্চ", "ক্সচ").replace("ক্স্ট", "ক্সট").replace("ন্চ", "ঞ্চ").replace("ন্জ", "ঞ্জ");
        if (s.endsWith("জজ")) s = s.substring(0, s.length() - 2) + "জেস"; else if (s.endsWith("সজ") && lo.endsWith("ses")) s = s.substring(0, s.length() - 2) + "সেস";
        boolean voicedS = lo.endsWith("s") && !lo.endsWith("ss") && !lo.endsWith("se") && !lo.endsWith("ze") && !lo.endsWith("ge") && !lo.endsWith("ges") && !lo.endsWith("ays") && !lo.endsWith("eys") && !lo.endsWith("oys");
        if (voicedS && ((s.endsWith("র্জ") && s.length() >= 3) || (s.endsWith("জ") && s.length() >= 2 && "ডংনমলবগরভদটকপ".indexOf(s.charAt(s.length() - 2)) >= 0))) s = s.substring(0, s.length() - 1) + "স";
        if (lo.startsWith("number") && s.contains("নামবার")) s = s.replace("নামবার", "নাম্বার");
        if (lo.endsWith("ped") && s.endsWith("প্ট")) s = s.substring(0, s.length() - 1) + "ড"; else if (lo.endsWith("ked") && s.endsWith("ক্ট")) s = s.substring(0, s.length() - 1) + "ড";
        if (s.contains("আউআ")) s = s.replace("আউআ", "আওয়া"); if (s.contains("াউআ")) s = s.replace("াউআ", "াওয়া");
        if (lo.endsWith("ire") || lo.endsWith("ires") || lo.endsWith("ired")) s = s.replace("াইআর", "ায়ার").replace("াইর", "ায়ার");
        String vchars = "ািীুূৃেৈোৌঅআইঈউঊএঐওঔয়";
        if ((lo.endsWith("ore") || lo.endsWith("oor")) && s.endsWith("র") && s.length() >= 2 && vchars.indexOf(s.charAt(s.length() - 2)) < 0) s = s.substring(0, s.length() - 1) + "োর";
        else if ((lo.endsWith("ores") || lo.endsWith("oors")) && (s.endsWith("র্জ") || s.endsWith("র্স")) && s.length() >= 4 && vchars.indexOf(s.charAt(s.length() - 4)) < 0) s = s.substring(0, s.length() - 3) + "োরস";
        return s;
    }
}
