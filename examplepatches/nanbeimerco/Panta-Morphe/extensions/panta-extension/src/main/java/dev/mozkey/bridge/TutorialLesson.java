package dev.mozkey.bridge;

import java.util.List;

/**
 * The tutorial's lessons and how far one is, told from the open sentence's segments alone: what
 * counts is what was done, not the text. {@code readings} are the segments the sentence is
 * first given in (checked with Mozc, learning off).
 */
final class TutorialLesson {
    static final int TYPE = 0, PICK = 1, SPLIT = 2, WORD = 3;
    static final int DONE = 100, LOST = -1;
    static final String WORD_READING = "こもれびこーひー", WORD_VALUE = "木漏れ日珈琲";
    private static final int ENOUGH = 5;

    final String title, scene, reading, end;
    final int target;
    final String[] steps;

    private TutorialLesson(String title, String scene, String reading, int target, String end, String... steps) {
        this.title = title;
        this.scene = scene;
        this.reading = reading;
        this.target = target;
        this.end = end;
        this.steps = steps;
    }

    static final TutorialLesson[] ALL = {
        new TutorialLesson("打つだけで変換", "打ったそばから、漢字に変わっていきます。", "", 0,
            "変換キーを押す必要はありません。Enterでも決まります。",
            "「きょうはいいてんき」など、好きな文を打ってみましょう", "右のチェックを押すと、文が決まります"),
        new TutorialLesson("候補を選ぶ", "公園で会う約束なのに、「合う」になりました。", "こうえんであう", 1,
            "選ぶと候補は閉じて、そのまま続きを打てます。",
            "直したい「%s」をタップ", "候補から「会う」をタップ"),
        new TutorialLesson("区切りを直す", "脱いでほしいのは、着物ではなく「履物」です。", "ここではきものをぬぐ", 1,
            "「ここで」で区切ったので、「履物」に変わりました。",
            "「では」の後ろの縦線を、左へ1文字ドラッグ"),
        new TutorialLesson("単語を登録", "行きつけの喫茶店は「" + WORD_VALUE + "」。一度登録すれば、次から一発で出せます。",
            WORD_READING, 0,
            "次からは「" + WORD_READING + "」と打つだけで、最初に出ます。",
            "縦線をタップして、1つにつなげる", "つながった語をタップ", "右の本のボタンをタップ",
            "「コーヒー」を1文字ずつ消し、「こーひー」と打って「珈琲」を選んだら、「登録」をタップ"),
    };

    /**
     * The step to do next, DONE, or LOST when the sentence is not the lesson's.
     * [first]: the target segment's value as the sentence was first given.
     */
    int step(int lesson, List<String[]> segs, String first) {
        StringBuilder all = new StringBuilder();
        for (String[] s : segs) all.append(s[1]);
        if (lesson == TYPE) return all.codePointCount(0, all.length()) >= ENOUGH ? 1 : 0;
        if (!all.toString().equals(reading)) return LOST;
        boolean selected = false;
        for (String[] s : segs) selected |= "1".equals(s[2]);
        switch (lesson) {
            case PICK: {
                String[] t = targetOf(segs);
                if (t == null) return LOST;
                if ("1".equals(t[2])) return 1;
                return first != null && !first.equals(t[0]) && !selected ? DONE : 0;
            }
            case SPLIT:
                return segs.get(0)[1].equals("ここで") ? DONE : 0;
            default:
                if (segs.size() > 1) return 0;
                return selected ? 2 : 1;
        }
    }

    /** The segments the lesson begins with, {value, reading}: another phone's words may give others. */
    private static final String[][][] BEGIN = {{},
        {{"公園で", "こうえんで"}, {"合う", "あう"}},
        {{"ここでは", "ここでは"}, {"着物を", "きものを"}, {"脱ぐ", "ぬぐ"}},
        {{"木漏れ日", "こもれび"}, {"コーヒー", "こーひー"}}};

    static boolean begins(int lesson, List<String[]> segs) {
        String[][] b = BEGIN[lesson];
        if (b.length == 0) return true;
        if (segs.size() != b.length) return false;
        for (int i = 0; i < b.length; i++) {
            if (!segs.get(i)[0].equals(b[i][0]) || !segs.get(i)[1].equals(b[i][1])) return false;
        }
        return true;
    }

    /** That beginning, as the engine takes it (MozkeyBridge.requestSegments). */
    static String spec(int lesson) {
        StringBuilder b = new StringBuilder();
        for (String[] s : BEGIN[lesson]) b.append("K\t").append(s[1]).append('\t').append(s[0]).append('\n');
        return b.toString();
    }

    /** PICK's segment, wherever the boundaries are. */
    String[] targetOf(List<String[]> segs) {
        for (String[] s : segs) if (s[1].equals("あう")) return s;
        return null;
    }
}
