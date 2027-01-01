/*
 * [INPUT]: TTML 文件與 XmlPullParser
 * [OUTPUT]: 含時間偏移的字幕片段
 * [POS]: 下載器的 XML 字幕解析器
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

/**
 * Pure-Java TTML parser using XmlPullParser supporting Netflix dfxp-ls-sdh and imsc1.1:
 * ttp:tickRate (t), ttp:frameRate (HH:MM:SS:ff), clock time (HH:MM:SS.mmm), offset time (s/ms/m/h/f),
 * begin/end/dur, nested div offsets, nested spans, CDATA sections, &lt;br/&gt; line breaks,
 * and Japanese furigana (tts:ruby="text") filtering.
 */
public final class TtmlParser {
    private static final double DEFAULT_TICK_RATE = 1.0;
    private static final double DEFAULT_FRAME_RATE = 30.0;

    private TtmlParser() {}

    public static SubtitleTimeline parse(String xml) {
        if (xml == null || xml.isEmpty()) {
            return SubtitleTimeline.EMPTY;
        }
        if (xml.charAt(0) == '\uFEFF') {
            xml = xml.substring(1);
        }
        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(new StringReader(xml));
            return parseWith(parser);
        } catch (XmlPullParserException | IOException e) {
            DualSubsLog.w("TTML parse failed", e);
            return SubtitleTimeline.EMPTY;
        }
    }

    static SubtitleTimeline parseWith(XmlPullParser parser) throws XmlPullParserException, IOException {
        double tickRate = DEFAULT_TICK_RATE;
        double frameRate = DEFAULT_FRAME_RATE;
        int frameRateNum = 1;
        int frameRateDen = 1;

        List<SubtitleCue> cues = new ArrayList<SubtitleCue>();
        Deque<String> tagStack = new ArrayDeque<String>();
        Deque<Long> divBeginStack = new ArrayDeque<Long>();
        Deque<String> rubyRoleStack = new ArrayDeque<String>();

        boolean inCue = false;
        int cueDepth = 0;
        long cueStartMs = -1L;
        long cueEndMs = -1L;
        int rubyTextDepth = 0;
        StringBuilder cueText = new StringBuilder();

        long bodyBeginMs = 0L;
        long currentDivBeginMs = 0L;

        int eventType = parser.getEventType();
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG) {
                String local = localName(parser.getName());
                tagStack.push(local);
                double effFr = effectiveFrameRate(frameRate, frameRateNum, frameRateDen);

                if ("tt".equals(local)) {
                    double parsedTick = parsePositiveDouble(getAttrByLocal(parser, "tickRate"));
                    if (parsedTick > 0) {
                        tickRate = parsedTick;
                    }
                    double parsedFrame = parsePositiveDouble(getAttrByLocal(parser, "frameRate"));
                    if (parsedFrame > 0) {
                        frameRate = parsedFrame;
                    }
                    String multiplier = getAttrByLocal(parser, "frameRateMultiplier");
                    if (multiplier != null) {
                        String[] parts = multiplier.trim().split("\\s+");
                        if (parts.length == 2) {
                            int n = parsePositiveInt(parts[0]);
                            int d = parsePositiveInt(parts[1]);
                            if (n > 0 && d > 0) {
                                frameRateNum = n;
                                frameRateDen = d;
                            }
                        }
                    }
                } else if ("body".equals(local)) {
                    long b = parseTimeMs(getAttrByLocal(parser, "begin"), tickRate, effFr);
                    bodyBeginMs = b >= 0 ? b : 0L;
                    currentDivBeginMs = bodyBeginMs;
                    divBeginStack.clear();
                } else if ("div".equals(local)) {
                    divBeginStack.push(Long.valueOf(currentDivBeginMs));
                    long b = parseTimeMs(getAttrByLocal(parser, "begin"), tickRate, effFr);
                    if (b >= 0) {
                        currentDivBeginMs = currentDivBeginMs + b;
                    }
                } else if ("p".equals(local)) {
                    long rawBegin = parseTimeMs(getAttrByLocal(parser, "begin"), tickRate, effFr);
                    long rawEnd = parseTimeMs(getAttrByLocal(parser, "end"), tickRate, effFr);
                    long rawDur = parseTimeMs(getAttrByLocal(parser, "dur"), tickRate, effFr);
                    inCue = true;
                    cueDepth = tagStack.size();
                    rubyTextDepth = 0;
                    rubyRoleStack.clear();
                    cueText.setLength(0);
                    cueStartMs = rawBegin >= 0 ? currentDivBeginMs + rawBegin : -1L;
                    if (rawEnd >= 0) {
                        cueEndMs = currentDivBeginMs + rawEnd;
                    } else if (cueStartMs >= 0 && rawDur >= 0) {
                        cueEndMs = cueStartMs + rawDur;
                    } else {
                        cueEndMs = -1L;
                    }
                } else if (inCue) {
                    if ("br".equals(local)) {
                        if (rubyTextDepth == 0) {
                            cueText.append('\n');
                        }
                    } else if ("span".equals(local)) {
                        String ruby = getAttrByLocal(parser, "ruby");
                        String role = ruby == null ? "" : ruby.trim().toLowerCase(Locale.US);
                        rubyRoleStack.push(role);
                        if ("text".equals(role) || "textcontainer".equals(role) || rubyTextDepth > 0) {
                            rubyTextDepth++;
                        }
                    }
                }
            } else if (eventType == XmlPullParser.TEXT || eventType == XmlPullParser.CDSECT) {
                if (inCue && rubyTextDepth == 0) {
                    String text = parser.getText();
                    if (text != null) {
                        String topRole = rubyRoleStack.isEmpty() ? "" : rubyRoleStack.peek();
                        boolean skipContainerWs = ("container".equals(topRole) || "basecontainer".equals(topRole))
                                && text.trim().isEmpty();
                        if (!skipContainerWs) {
                            cueText.append(text);
                        }
                    }
                }
            } else if (eventType == XmlPullParser.END_TAG) {
                String local = localName(parser.getName());
                if (inCue && "span".equals(local)) {
                    if (rubyTextDepth > 0) {
                        rubyTextDepth--;
                    }
                    if (!rubyRoleStack.isEmpty()) {
                        rubyRoleStack.pop();
                    }
                } else if (inCue && "p".equals(local) && tagStack.size() == cueDepth) {
                    String cleaned = normalizeCueText(cueText.toString());
                    if (cueStartMs >= 0 && cueEndMs > cueStartMs && !cleaned.isEmpty()) {
                        cues.add(new SubtitleCue(cueStartMs, cueEndMs, cleaned));
                    }
                    inCue = false;
                    cueDepth = 0;
                    rubyTextDepth = 0;
                    rubyRoleStack.clear();
                } else if ("div".equals(local)) {
                    currentDivBeginMs = divBeginStack.isEmpty() ? bodyBeginMs : divBeginStack.pop().longValue();
                }
                if (!tagStack.isEmpty()) {
                    tagStack.pop();
                }
            }
            eventType = parser.next();
        }
        return new SubtitleTimeline(cues);
    }

    private static double effectiveFrameRate(double frameRate, int num, int den) {
        return frameRate * ((double) num / (double) den);
    }

    private static String localName(String name) {
        if (name == null) {
            return "";
        }
        int colon = name.indexOf(':');
        return colon >= 0 ? name.substring(colon + 1) : name;
    }

    private static String getAttrByLocal(XmlPullParser parser, String targetLocal) {
        int count = parser.getAttributeCount();
        for (int i = 0; i < count; i++) {
            if (targetLocal.equals(localName(parser.getAttributeName(i)))) {
                return parser.getAttributeValue(i);
            }
        }
        return null;
    }

    static String normalizeCueText(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String[] lines = raw.split("\\r?\\n", -1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].replaceAll("[ \\t\\x0B\\f]+", " ").trim();
            if (!line.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(line);
            }
        }
        return sb.toString();
    }

    static long parseTimeMs(String raw, double tickRate, double frameRate) {
        if (raw == null) {
            return -1L;
        }
        String s = raw.trim();
        if (s.isEmpty()) {
            return -1L;
        }
        try {
            if (s.endsWith("ms")) {
                return Math.round(Double.parseDouble(s.substring(0, s.length() - 2)));
            }
            char last = s.charAt(s.length() - 1);
            if (last == 't') {
                double ticks = Double.parseDouble(s.substring(0, s.length() - 1));
                double rate = tickRate > 0 ? tickRate : DEFAULT_TICK_RATE;
                return Math.round((ticks / rate) * 1000.0);
            }
            if (last == 's') {
                return Math.round(Double.parseDouble(s.substring(0, s.length() - 1)) * 1000.0);
            }
            if (last == 'm') {
                return Math.round(Double.parseDouble(s.substring(0, s.length() - 1)) * 60_000.0);
            }
            if (last == 'h') {
                return Math.round(Double.parseDouble(s.substring(0, s.length() - 1)) * 3_600_000.0);
            }
            if (last == 'f') {
                double frames = Double.parseDouble(s.substring(0, s.length() - 1));
                double fr = frameRate > 0 ? frameRate : DEFAULT_FRAME_RATE;
                return Math.round((frames / fr) * 1000.0);
            }
            String[] parts = s.split(":");
            if (parts.length == 3) {
                long h = Long.parseLong(parts[0]);
                long m = Long.parseLong(parts[1]);
                double sec = Double.parseDouble(parts[2].replace(',', '.'));
                return Math.round(((h * 3600L) + (m * 60L) + sec) * 1000.0);
            }
            if (parts.length == 4) {
                long h = Long.parseLong(parts[0]);
                long m = Long.parseLong(parts[1]);
                long sec = Long.parseLong(parts[2]);
                double fr = frameRate > 0 ? frameRate : DEFAULT_FRAME_RATE;
                double frames = Double.parseDouble(parts[3]);
                return Math.round((((h * 3600L) + (m * 60L) + sec) + (frames / fr)) * 1000.0);
            }
        } catch (NumberFormatException e) {
            return -1L;
        }
        return -1L;
    }

    private static double parsePositiveDouble(String raw) {
        if (raw == null) {
            return -1.0;
        }
        try {
            double v = Double.parseDouble(raw.trim());
            return v > 0 ? v : -1.0;
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }

    private static int parsePositiveInt(String raw) {
        if (raw == null) {
            return -1;
        }
        try {
            int v = Integer.parseInt(raw.trim());
            return v > 0 ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
