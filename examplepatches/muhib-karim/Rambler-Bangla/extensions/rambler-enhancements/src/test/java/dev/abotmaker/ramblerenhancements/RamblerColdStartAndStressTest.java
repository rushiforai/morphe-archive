package dev.abotmaker.ramblerenhancements;

import com.akshaykadam.pixelboard.extension.rambler.*;
import org.junit.*;

public class RamblerColdStartAndStressTest {

    @Test
    public void coldStartAndBroadRealSpeechGate() {
        try {
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;
            String cold = GboardRamblerScriptFix.processVoice("আমি যদি বাংলা-ইংলিশ সবাই বুঝে এবং যেমনে বলব তেমনে বুঝতে পারে তাহলে তো ভালোই হয়। আজকে কাল-কে client meeting and everything.");
            Assert.assertTrue(cold.contains("বাংলা-ইংলিশ") && cold.contains("কালকে") && !cold.contains("কাল-কে")
                    && cold.contains("ক্লায়েন্ট মিটিং অ্যান্ড এভরিথিং") && !cold.contains("কলিএনত") && !cold.contains("এভেরয়থিং"));
            Assert.assertTrue(GboardRamblerLoanSpell.loanTableSize() >= 20000);
            Assert.assertTrue(GboardRamblerLoanSpell.banglishTableSize() >= 24000);
            Assert.assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= 85000);

            String[][] loans = {
                    {"client", "ক্লায়েন্ট"}, {"clients", "ক্লায়েন্টস"}, {"everything", "এভরিথিং"}, {"everyone", "এভরিওয়ান"},
                    {"everybody", "এভরিবডি"}, {"everyday", "এভরিডে"}, {"anything", "এনিথিং"}, {"something", "সামথিং"}, {"nothing", "নাথিং"},
                    {"android", "অ্যান্ড্রয়েড"}, {"fluency", "ফ্লুয়েন্সি"}, {"fluent", "ফ্লুয়েন্ট"}, {"accuracy", "অ্যাকিউরেসি"},
                    {"accurate", "অ্যাকিউরেট"}, {"mobile", "মোবাইল"}, {"software", "সফটওয়্যার"}, {"network", "নেটওয়ার্ক"},
                    {"business", "বিজনেস"}, {"multilingual", "মাল্টিলিঙ্গুয়াল"}, {"management", "ম্যানেজমেন্ট"},
                    {"experience", "এক্সপেরিয়েন্স"}, {"performance", "পারফরম্যান্স"}, {"difference", "ডিফারেন্স"},
                    {"decision", "ডিসিশন"}, {"discussion", "ডিসকাশন"}, {"popup", "পপ-আপ"}, {"annoying", "অ্যানয়িং"},
                    {"automatically", "অটোমেটিক্যালি"}, {"basically", "বেসিক্যালি"}, {"literally", "লিটারালি"},
                    {"immediately", "ইমিডিয়েটলি"}, {"probably", "প্রবাবলি"}, {"technology", "টেকনোলজি"}, {"normal", "নরমাল"},
                    {"natural", "ন্যাচারাল"}, {"perfect", "পারফেক্ট"}, {"implement", "ইমপ্লিমেন্ট"}, {"installed", "ইনস্টলড"},
                    {"updated", "আপডেটেড"}, {"downloaded", "ডাউনলোডেড"}, {"deadline", "ডেডলাইন"}, {"feedback", "ফিডব্যাক"},
                    {"delivery", "ডেলিভারি"}, {"presentation", "প্রেজেন্টেশন"}, {"notification", "নোটিফিকেশন"},
                    {"conversation", "কনভারসেশন"}, {"application", "অ্যাপ্লিকেশন"}, {"development", "ডেভেলপমেন্ট"},
                    {"environment", "এনভায়রনমেন্ট"}, {"international", "ইন্টারন্যাশনাল"}, {"professional", "প্রফেশনাল"},
                    {"communication", "কমিউনিকেশন"}, {"solution", "সল্যুশন"}, {"keyboard", "কিবোর্ড"}, {"instant", "ইনস্ট্যান্ট"},
                    {"resolve", "রিজলভ"}, {"eventually", "ইভেনচুয়ালি"}, {"browser", "ব্রাউজার"}, {"schedule", "শিডিউল"},
                    {"sentence", "সেন্টেন্স"}, {"meeting", "মিটিং"}, {"whatever", "হোয়াটেভার"}, {"phonetics", "ফোনেটিকস"},
                    {"understand", "আন্ডারস্ট্যান্ড"}, {"understands", "আন্ডারস্ট্যান্ডস"}, {"company", "কোম্পানি"}, {"clearly", "ক্লিয়ারলি"},
                    {"whatsapp", "হোয়াটসঅ্যাপ"}, {"youtube", "ইউটিউব"}, {"facebook", "ফেসবুক"}, {"instagram", "ইনস্টাগ্রাম"},
                    {"google", "গুগল"}, {"samsung", "স্যামসাং"}, {"email", "ইমেইল"}, {"password", "পাসওয়ার্ড"},
                    {"message", "মেসেজ"}, {"account", "অ্যাকাউন্ট"}, {"tomorrow", "টুমরো"}
            };
            StringBuilder fail = new StringBuilder();
            for (String[] p : loans) {
                String o = GboardRamblerScriptFix.processVoice("আমাদের " + p[0] + " ভালো.");
                if (!o.contains(p[1])) fail.append("LOAN[").append(p[0]).append("]:exp=").append(p[1]).append(" got=").append(o).append('\n');
            }
            String[][] banglish = {
                    {"fatafati", "ফাটাফাটি"}, {"byapar", "ব্যাপার"}, {"kalke", "কালকে"}, {"ajke", "আজকে"}, {"soboi", "সবই"},
                    {"ekdom", "একদম"}, {"beshirbhag", "বেশিরভাগ"}, {"valo", "ভালো"}, {"taratari", "তাড়াতাড়ি"}, {"motamuti", "মোটামুটি"},
                    {"purota", "পুরোটা"}, {"purata", "পুরাটা"}, {"mishti", "মিষ্টি"}, {"bolbo", "বলব"}, {"bujhte", "বুঝতে"},
                    {"likhte", "লিখতে"}, {"korte", "করতে"}, {"bolte", "বলতে"}, {"amader", "আমাদের"}, {"tomader", "তোমাদের"},
                    {"apnader", "আপনাদের"}, {"kemon", "কেমন"}, {"thikmoto", "ঠিকমতো"}, {"obostha", "অবস্থা"},
                    {"shobkichui", "সবকিছুই"}, {"dhonnobad", "ধন্যবাদ"}, {"likhtesi", "লিখতেছি"}, {"boltesi", "বলতেছি"},
                    {"kortesi", "করতেছি"}, {"bujhtese", "বুঝতেছে"}
            };
            for (String[] p : banglish) {
                String o = GboardRamblerScriptFix.processVoice(p[0] + " ভালো.");
                if (!o.contains(p[1])) fail.append("BN[").append(p[0]).append("]:exp=").append(p[1]).append(" got=").append(o).append('\n');
            }
            Assert.assertEquals(fail.toString(), 0, fail.length());

            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration");
            GboardRamblerScriptFix.jvmLayoutKind = 2;
            Assert.assertEquals("আজকে কালকে client meeting and everything.", GboardRamblerScriptFix.processVoice("Ajke kalke client meeting and everything."));
            Assert.assertEquals("আজকে কালকে client meeting and everything.", GboardRamblerScriptFix.processVoice("আজকে কাল-কে client meeting and everything."));
            String m3 = GboardRamblerScriptFix.processVoice("Amader client meeting ache, so please update everything.");
            Assert.assertTrue(m3.contains("আমাদের") && m3.contains("client meeting") && m3.contains("আছে") && m3.contains("so please update everything."));
            Assert.assertEquals("Today we have a client meeting and everything.", GboardRamblerScriptFix.processVoice("Today we have a client meeting and everything."));

            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;
            String validBn = "আমি যদি বাংলা-ইংলিশ সবাই বুঝে এবং যেমনে বলব তেমনে বুঝতে পারে তাহলে তো ভালোই হয়। দরকার অনেক পৃথিবী ব্যবহার শিক্ষক উপস্থিত জিনিস শুনতে শবদেহ শব্দ।";
            Assert.assertEquals(validBn, GboardRamblerScriptFix.processVoice(validBn));

            String v323 = GboardRamblerScriptFix.processVoice("এখান দেখি পুরোটা বাংলায় বলতেছি। এখান দেখা যাক। বাংলাতে টাইপ করছি এই আনশতুকু। মনচচে তো বাংলা পুরাপুরি বুঝতেছে এখন। মনেহ হচছে তো বাংলা পুরো পুরি বুঝতেছে এখন। এখান থেকে যাই।");
            Assert.assertTrue(v323.contains("এখন দেখি") && v323.contains("এখন দেখা যাক") && v323.contains("এখান থেকে")
                    && v323.contains("অংশটুকু") && v323.contains("মনে হচ্ছে তো বাংলা পুরাপুরি") && v323.contains("মনে হচ্ছে তো বাংলা পুরোপুরি")
                    && !v323.contains("মনচচে") && !v323.contains("হচছে") && !v323.contains("মনেহ"));
            String conj = GboardRamblerScriptFix.processVoice("যাচছে খাচছে কিনতু বলতেশি করতেশি লিখতেশি hochchhe.");
            for (String w : new String[]{"যাচ্ছে", "খাচ্ছে", "কিন্তু", "বলতেছি", "করতেছি", "লিখতেছি", "হচ্ছে"}) Assert.assertTrue(conj.contains(w));

            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration");
            GboardRamblerScriptFix.jvmLayoutKind = 2;
            String mx1 = GboardRamblerScriptFix.processVoice("তারপর বাংলাতে convert করে দেখি. বাংলায় বলতেশি দেখি বাংলা টা পুরা লেখে নাকি.");
            Assert.assertTrue(mx1.contains("convert") && mx1.contains("বলতেছি") && mx1.contains("বাংলাটা"));
            String mx2 = GboardRamblerScriptFix.processVoice("So, mix language to motamuti ভালোই কাজ করতেছে ja দেখতেছি.");
            Assert.assertTrue(mx2.contains("So, mix language") && mx2.contains("মোটামুটি") && mx2.contains("যা দেখতেছি"));

            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;
            String v324 = GboardRamblerScriptFix.processVoice("এবার তো মনে হচ্ছে আগের চে বেটার। বাংলা কিবোর্ড এ পৌশ মাশ, ফালগুন মাশ, চৈত্রো মাশ। So these options and those words will show who whose each another.");
            Assert.assertTrue(v324.contains("আগের চেয়ে বেটার") && v324.contains("কিবোর্ডে") && v324.contains("পৌষ মাস")
                    && v324.contains("ফাল্গুন মাস") && v324.contains("চৈত্র মাস") && v324.contains("দিজ অপশনস")
                    && v324.contains("দোজ") && v324.contains("উইল") && v324.contains("হু") && v324.contains("হুজ")
                    && !v324.contains("ঠেসে") && !v324.contains("বলল") && !v324.contains("বেশী"));
            for (String[] lex : new String[][]{{"চৈত্রো", "চৈত্র"}, {"পৌশ", "পৌষ"}, {"ফালগুন", "ফাল্গুন"}, {"শ্রাবন", "শ্রাবণ"}, {"কারতিক", "কার্তিক"}})
                Assert.assertEquals(lex[1], GboardRamblerBanglaLexicon.correctWord(lex[0]));
        } finally { GboardRamblerScriptFix.jvmLayoutKind = 0; GboardRamblerScriptFix.setActiveGboardKeyboard(null, null); }
    }
}
