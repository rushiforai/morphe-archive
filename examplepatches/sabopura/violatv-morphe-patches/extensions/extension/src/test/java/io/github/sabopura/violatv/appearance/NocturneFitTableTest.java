package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

import android.widget.TextView;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/**
 * NocturneFit's own code on every text of Twitch's that Roobert holds and Inter cuts, in every view of the table, as
 * gates/inter_fit.py found them in the Twitch versions ViolaTV supports (inter-fit-cuts.json, written by the tool with
 * the table: gate F1 fails while either differs from what the APKs make). For each: the room NocturneFit reads from
 * the view is the room the gate worked out from the layout, and with the spacing NocturneFit sets the text fits it,
 * closer than Twitch's by no more than the most; or it keeps Twitch's spacing and is one of the cuts
 * inter-fit-left-cut.txt lists (a form too wide for the most, or letters spacing can't close): no more, no fewer.
 * Each text measures as the gate measured it with the APK's fonts: its width without spacing and its spacings.
 */
public class NocturneFitTableTest {
    private FitBench bench;

    @Before
    public void start() throws ReflectiveOperationException {
        Switches.reset();
        FitBench.reset();
        NocturneFitTest.laid(true);
    }

    @After
    public void stop() throws ReflectiveOperationException {
        if (bench != null) bench.close();
        NocturneFitTest.laid(false);
        FitBench.reset();
    }

    static String resource(String name) {
        try (InputStream in = NocturneFitTableTest.class.getResourceAsStream(name);
             Scanner all = new Scanner(in, StandardCharsets.UTF_8.name()).useDelimiter("\\A")) {
            return all.next();
        } catch (Exception unreadable) {
            throw new AssertionError(unreadable);
        }
    }

    static JSONObject cuts() {
        try {
            return new JSONObject(resource("inter-fit-cuts.json"));
        } catch (Exception unreadable) {
            throw new AssertionError(unreadable);
        }
    }

    /** The cuts NocturneFit leaves as Twitch draws them: one "view \"text\" scale" a line ("#" begins a note). */
    static Set<String> leftCut() {
        Set<String> listed = new TreeSet<>();
        for (String line : resource("inter-fit-left-cut.txt").split("\r?\n")) {
            if (!line.isEmpty() && !line.startsWith("#")) listed.add(line);
        }
        return listed;
    }

    /** What the gate measured for [cut]: each text's width without spacing and its spacings, and its digits'. */
    static FitBench.Model model(JSONObject cut) throws Exception {
        JSONObject widths = cut.getJSONObject("widths");
        JSONObject digits = cut.getJSONObject("digits");
        String view = cut.getString("view");
        return (text, size) -> {
            String key = text.toString();
            try {
                if (widths.has(key)) return new float[] {(float) widths.getJSONArray(key).getDouble(0), widths.getJSONArray(key).getInt(1)};
                if (digits.has(key)) return new float[] {(float) digits.getDouble(key), 0};
            } catch (Exception unreadable) {
                throw new AssertionError(unreadable);
            }
            throw new AssertionError("NocturneFit measured " + key + " for " + view + ", which the gate didn't: they measure differently");
        };
    }

    /** Twitch's view for [cut], its width fixed the way the layout fixes it. */
    FitBench.Text view(JSONObject cut) throws Exception {
        String kind = cut.getString("kind");
        FitBench.Text text = bench.new Text(TextView.class, FitBench.id(cut.getString("id")), bench.inter, (float) cut.getDouble("size"), cut.getString("text"));
        text.spacing = (float) cut.getDouble("spacing");
        JSONArray padding = cut.getJSONArray("padding");
        when(text.view.getCompoundPaddingLeft()).thenReturn(padding.getInt(0));
        when(text.view.getCompoundPaddingRight()).thenReturn(padding.getInt(1));
        when(text.view.getMaxLines()).thenReturn(cut.getInt("maxLines") == 1 ? 1 : Integer.MAX_VALUE);
        when(text.view.getLineHeight()).thenReturn(cut.getInt("line"));
        if (cut.getInt("height") > 0) text.place.height = cut.getInt("height");
        switch (kind) {
            case "ems":
                when(text.view.getMaxEms()).thenReturn(cut.getInt("ems"));
                break;
            case "maxWidth":
                when(text.view.getMaxWidth()).thenReturn(cut.getInt("maxWidth"));
                break;
            case "width":
                text.place.width = cut.getInt("width");
                break;
            default:
                throw new AssertionError("a kind of width NocturneFit doesn't read: " + kind);
        }
        return text;
    }

    /** The error that stopped Nocturne, as Guard keeps it. */
    private static String failure() throws ReflectiveOperationException {
        java.lang.reflect.Field errors = Guard.class.getDeclaredField("ERROR");
        errors.setAccessible(true);
        return ((String[]) errors.get(null))[Features.INTERFACE_NOCTURNE];
    }

    @Test
    public void everyCutTheGateFoundFitsWithNocturneFitsOwnCodeButTheListedOnes() throws Exception {
        JSONArray cuts = cuts().getJSONArray("cuts");
        assertTrue("the gate found the cuts it is written for", cuts.length() > 0);
        List<String> failed = new ArrayList<>();
        Set<String> left = new TreeSet<>();
        Set<String> views = new HashSet<>();
        for (int i = 0; i < cuts.length(); i++) {
            JSONObject cut = cuts.getJSONObject(i);
            views.add(cut.getString("id"));
            FitBench.reset();
            if (bench != null) bench.close();
            bench = new FitBench(model(cut));
            FitBench.Text text = view(cut);
            float twitch = text.spacing;
            String kind = cut.getString("kind");
            String what = cut.getString("view") + " \"" + cut.getString("text") + "\" " + cut.getDouble("scale");
            assertEquals(what + ": the room", cut.getInt("room"), NocturneFit.room(text.view, kind));
            NocturneFit.look(FitBench.activity(), FitBench.decor(bench.resources, text.view));
            // A failure stops the fit and gives Twitch's spacing back: the test would read that as a text left cut.
            if (Guard.failed(Features.INTERFACE_NOCTURNE)) {
                failed.add(what + ": the fit failed (" + Guard.class.getSimpleName() + "): " + failure());
                Switches.reset();
                continue;
            }
            if (!cut.getBoolean("spaceable") && text.spacing != twitch) failed.add(what + ": set closer, though its letters can't be");
            if (text.drawn() > cut.getInt("room")) {
                left.add(what);
                if (text.spacing != twitch) failed.add(what + ": set closer and still cut (" + text.drawn() + " in " + cut.getInt("room") + ")");
            }
            if (text.spacing < twitch - NocturneFit.MOST_STEPS * NocturneFit.STEP - 1e-6f) failed.add(what + ": closer than the most");
        }
        assertEquals("" + failed, 0, failed.size());
        assertEquals("the cuts NocturneFit leaves (inter-fit-left-cut.txt)", leftCut(), left);
        // Every view in the table has its cuts here, and only those.
        Set<String> table = new HashSet<>();
        for (int i = 0; i < InterFitTable.VIEWS.length; i += 2) table.add(InterFitTable.VIEWS[i]);
        assertEquals(table, views);
    }
}
