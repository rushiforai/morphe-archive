package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.TextView;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Switches;

/** The ways to start at the top of the settings: what a screen reader reads of their card and row. */
public class StartsTest {
    private Context context;
    private Palette palette;
    private TwitchStyle style;

    @Before
    public void setUp() {
        Switches.reset();
        Resources resources = mock(Resources.class);
        Configuration configuration = new Configuration();
        configuration.uiMode = Configuration.UI_MODE_NIGHT_YES;
        when(resources.getConfiguration()).thenReturn(configuration);
        when(resources.getDisplayMetrics()).thenReturn(new DisplayMetrics());
        context = mock(Context.class);
        when(context.getResources()).thenReturn(resources);
        when(context.getApplicationInfo()).thenReturn(new ApplicationInfo());
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        palette = Palette.of(context);
        style = TwitchStyle.of(context);
    }

    @After
    public void tearDown() {
        Switches.reset();
    }

    /** A ledger with every feature of every way to start applied. */
    private static Patched everyStart() {
        StringBuilder applied = new StringBuilder();
        for (int preset : Features.START_PRESETS) {
            for (int feature : Features.PRESET_FEATURES[preset]) {
                String key = '"' + Features.KEYS[feature] + "\":[]";
                if (applied.indexOf(key) >= 0) continue;
                applied.append(applied.length() == 0 ? "" : ",").append(key);
            }
        }
        return Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{" + applied + "},\"skipped\":{}}");
    }

    private static boolean says(TextView view, String text) {
        return mockingDetails(view).getInvocations().stream()
                .anyMatch(call -> call.getMethod().getName().equals("setText") && text.equals(String.valueOf((Object) call.getArgument(0))));
    }

    @Test
    public void theArrowAtTheEndOfAWayToStartIsNotReadAloud() {
        try (MockedConstruction<TextView> texts = mockConstruction(TextView.class)) {
            Starts starts = new Starts(context, palette, style, false, everyStart());
            assertTrue(starts.any());
            starts.card(preset -> { }, v -> { });
            starts.row(v -> { });
            List<TextView> arrows = texts.constructed().stream().filter(view -> says(view, "›")).collect(Collectors.toList());
            // One at the end of each tile (none is on yet) and one at the end of the row.
            assertEquals(Features.START_PRESETS.length + 1, arrows.size());
            for (TextView arrow : arrows) verify(arrow).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            // The words of a way to start are read.
            for (TextView words : texts.constructed()) {
                if (!arrows.contains(words)) verify(words, never()).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }
        }
    }

    /**
     * A tile is drawn with its own icon, not its group's: with the group's, quiet watching had Home's house and saving
     * data the player's triangle, and the tiles read as the way into those groups (QA 1.1.0, DESIGN-9).
     */
    @Test
    public void eachWayToStartHasItsOwnIconNotItsGroups() {
        assertEquals(Features.START_PRESETS.length, Starts.ICONS.length);
        java.util.List<Integer> drawn = new java.util.ArrayList<>();
        try (MockedConstruction<Glyph> glyphs = mockConstruction(Glyph.class, (glyph, made) -> drawn.add((Integer) made.arguments().get(0)))) {
            new Starts(context, palette, style, true, everyStart()).card(preset -> { }, v -> { });
        }
        assertEquals(java.util.Arrays.asList(Glyph.MOON, Glyph.BATTERY, Glyph.HEART), drawn);
        for (int start = 0; start < Features.START_PRESETS.length; start++) {
            for (int group = 0; group < Features.GROUP_COUNT; group++) assertTrue(Starts.ICONS[start] != Features.GROUP_ICON[group]);
        }
    }
}
